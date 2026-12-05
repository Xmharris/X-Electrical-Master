package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ExamGoal(val label: String, val passingTarget: Int) {
    APPRENTICE("Apprentice Year 1–4", 75),
    JOURNEYMAN("Journeyman Exam", 75),
    MASTER("Master Electrician", 80),
    INSPECTOR("Electrical Inspector", 85);

    companion object {
        fun fromRaw(raw: String): ExamGoal =
            entries.firstOrNull { it.name == raw } ?: JOURNEYMAN
    }
}

enum class MasteryLevel(val label: String) {
    NEW("New"),
    LEARNING("Learning"),
    REVIEWING("Reviewing"),
    MASTERED("Mastered");

    companion object {
        fun fromRaw(raw: String): MasteryLevel =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

enum class ExamMode(val label: String) {
    PRACTICE("Practice"),
    TIMED_EXAM("Timed Exam"),
    AI_DRILL("AI Custom Drill");

    companion object {
        fun fromRaw(raw: String): ExamMode =
            entries.firstOrNull { it.name == raw } ?: PRACTICE
    }
}

enum class FeedbackCategory(val label: String) {
    BUG("Bug Report"),
    FEATURE("Suggestion"),
    CODE_CORRECTION("NEC Correction"),
    CONTACT("Contact Dev");

    companion object {
        fun fromRaw(raw: String): FeedbackCategory =
            entries.firstOrNull { it.name == raw } ?: BUG
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Electrician",
    val examGoal: String = ExamGoal.JOURNEYMAN.name,
    val necEdition: String = "2023",
    val targetScorePercent: Long = 80L,
    val studyStreakDays: Long = 1L,
    val totalQuestionsAnswered: Long = 0L,
    val totalCorrectAnswers: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedGoal: ExamGoal get() = ExamGoal.fromRaw(examGoal)
    val overallAccuracyPercent: Int
        get() = if (totalQuestionsAnswered <= 0L) 0
        else ((totalCorrectAnswers * 100L) / totalQuestionsAnswered).toInt().coerceIn(0, 100)
}

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "",
    val articleFocus: String = "",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val scorePercent: Long = 0L,
    val durationSeconds: Long = 0L,
    val examMode: String = ExamMode.PRACTICE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedMode: ExamMode get() = ExamMode.fromRaw(examMode)
}

@Keep
@IgnoreExtraProperties
data class FlashcardProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val articleRef: String = "",
    val category: String = "",
    val masteryLevel: String = MasteryLevel.NEW.name,
    val correctStreak: Long = 0L,
    val reviewCount: Long = 0L,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedMastery: MasteryLevel get() = MasteryLevel.fromRaw(masteryLevel)
}

@Keep
@IgnoreExtraProperties
data class CodeBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val articleNumber: String = "",
    val title: String = "",
    val category: String = "",
    val personalNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedbackReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reporterName: String = "",
    val category: String = FeedbackCategory.BUG.name,
    val subject: String = "",
    val message: String = "",
    val screenContext: String = "General",
    val appVersion: String = "",
    val deviceInfo: String = "",
    val contactEmail: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCategory: FeedbackCategory get() = FeedbackCategory.fromRaw(category)
}
