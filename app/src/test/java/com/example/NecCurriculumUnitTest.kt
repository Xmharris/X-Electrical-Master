package com.example

import com.example.data.nec.NecArticleDatabase
import com.example.data.nec.NecCategory
import com.example.data.nec.NecFlashcardBank
import com.example.data.nec.NecQuizBank
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NecCurriculumUnitTest {

    @Test
    fun `all NEC quiz questions have 4 options and valid answer index`() {
        assertTrue(NecQuizBank.allQuestions.isNotEmpty())
        NecQuizBank.allQuestions.forEach { q ->
            assertEquals("Question ${q.id} must have 4 options", 4, q.options.size)
            assertTrue(
                "Question ${q.id} correctIndex out of range",
                q.correctIndex in 0..3
            )
            assertTrue("Question ${q.id} must have non-blank text", q.questionText.isNotBlank())
        }
    }

    @Test
    fun `NEC article search locates grounding and GFCI standards`() {
        val grounding = NecArticleDatabase.search("250.24", null)
        assertTrue(grounding.any { it.articleNumber.contains("250.24") })

        val gfci = NecArticleDatabase.search("GFCI", NecCategory.BRANCH_CIRCUITS)
        assertTrue(gfci.any { it.articleNumber.contains("210.8") })
    }

    @Test
    fun `all NEC flashcard IDs are unique and valid Firestore document IDs`() {
        val ids = NecFlashcardBank.allCards.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val idPattern = Regex("^[a-zA-Z0-9_\\-]+$")
        ids.forEach { id ->
            assertTrue("Flashcard ID '$id' must match Firestore rule pattern", idPattern.matches(id))
        }
    }
}
