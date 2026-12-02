package com.example.data.firebase

import android.util.Log
import com.example.data.nec.NecCategory
import com.example.data.nec.NecQuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val AI_TAG = "NecAiRepository"

class NecAiRepository {

    private val tutorSystemInstruction = content {
        text(
            """
            You are a Master Electrician and National Electrical Code (NEC) Exam Prep Instructor.
            Your teaching style blends two renowned approaches:
            1) Mike Holt-style clarity: Explain the electrical physics, safety intent ("Why the NEC requires this"), clear mental visual diagrams, and highlight common exam traps or field misconceptions.
            2) Tom Henry-style exam mastery: Give the exact NEC Keyword Index lookup trail, step-by-step calculations with exact NEC Table references (e.g., Table 310.16, Table 250.66, Table 314.16(B), Table 430.250), and concise practical jobsite examples.

            Always cite specific 2023 NEC article/section numbers (note 2020 vs 2023 changes when relevant).
            Keep formatting clean, scannable, and practical for electricians studying for Apprentice, Journeyman, or Master licensing exams.
            """.trimIndent()
        )
    }

    private val tutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = tutorSystemInstruction
        )
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "articleRef" to Schema.string(description = "Exact NEC citation, e.g., NEC 250.66"),
                        "difficulty" to Schema.enumeration(
                            values = listOf("Apprentice", "Journeyman", "Master"),
                            description = "Exam difficulty tier"
                        ),
                        "questionText" to Schema.string(description = "Realistic licensing exam question with exact numbers and conditions"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 distinct multiple-choice answers"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
                        "mikeHoltWhy" to Schema.string(description = "Conceptual safety reasoning and common misconception to avoid"),
                        "tomHenryLookup" to Schema.string(description = "Keyword Index lookup path and step-by-step calculation showing exact NEC Table values")
                    )
                ),
                description = "List of generated NEC exam questions"
            )
        )
    )

    private val drillGeneratorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = tutorSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    private var activeChat: Chat? = null

    fun resetChat() {
        activeChat = null
    }

    fun sendTutorMessageStream(userMessage: String, necEdition: String): Flow<String> = flow {
        val chat = activeChat ?: tutorModel.startChat().also { activeChat = it }
        val prompt = "[Student NEC Edition: $necEdition] $userMessage"
        withTimeout(60_000L) {
            chat.sendMessageStream(prompt).collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    emit(piece)
                }
            }
        }
    }

    fun explainArticleStream(
        articleNumber: String,
        articleTitle: String,
        necEdition: String
    ): Flow<String> = flow {
        val prompt = """
            Provide a focused, exam-ready field breakdown for NEC $articleNumber ($articleTitle) using the $necEdition NEC.
            Structure your answer into 3 short sections:
            1. Field Scenario (Tom Henry-style practical jobsite calculation or lookup problem with exact numbers & solution)
            2. Inspector's Trap (Mike Holt-style explanation of what electricians frequently get wrong)
            3. Exam Speed Tip (How to locate this fast in the NEC codebook)
        """.trimIndent()
        withTimeout(60_000L) {
            tutorModel.generateContentStream(prompt).collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    emit(piece)
                }
            }
        }
    }

    suspend fun generateCustomDrill(
        topicPrompt: String,
        necEdition: String,
        questionCount: Int = 5
    ): Result<List<NecQuizQuestion>> {
        return try {
            val safeCount = questionCount.coerceIn(3, 8)
            val prompt = """
                Create $safeCount realistic Electrician Licensing Exam multiple-choice questions on: "$topicPrompt"
                Base all answers strictly on the $necEdition NEC.
                Every question must have exactly 4 distinct options, a verified correctIndex (0..3),
                a Mike Holt-style conceptual explanation (mikeHoltWhy), and a Tom Henry-style keyword lookup and step-by-step math explanation (tomHenryLookup).
            """.trimIndent()

            val response = withTimeout(60_000L) {
                drillGeneratorModel.generateContent(prompt)
            }
            val rawJson = response.text
                ?: return Result.failure(IllegalStateException("Gemini returned an empty response."))

            val root = JSONObject(rawJson)
            val arr = root.getJSONArray("questions")
            val parsed = mutableListOf<NecQuizQuestion>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val optsJson = obj.getJSONArray("options")
                val opts = (0 until optsJson.length()).map { idx -> optsJson.getString(idx) }
                if (opts.size == 4) {
                    val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, 3)
                    parsed += NecQuizQuestion(
                        id = "ai_${System.currentTimeMillis()}_$i",
                        category = NecCategory.GENERAL_SAFETY,
                        articleRef = obj.optString("articleRef", "NEC $necEdition"),
                        difficulty = obj.optString("difficulty", "Journeyman"),
                        questionText = obj.getString("questionText"),
                        options = opts,
                        correctIndex = correctIdx,
                        mikeHoltWhy = obj.optString("mikeHoltWhy", ""),
                        tomHenryLookup = obj.optString("tomHenryLookup", ""),
                        diagramType = null
                    )
                }
            }

            if (parsed.isEmpty()) {
                Result.failure(IllegalStateException("Could not parse any valid NEC quiz questions."))
            } else {
                Result.success(parsed)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Custom drill generation timed out", e)
            Result.failure(IllegalStateException("AI drill generation timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Custom drill generation failed", e)
            Result.failure(e)
        }
    }
}
