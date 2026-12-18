package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ApprovalStatus(val raw: String, val labelAr: String) {
    PENDING("pending", "قيد المراجعة"),
    APPROVED("approved", "مفعل ومعتمد"),
    REJECTED("rejected", "مرفوض"),
    DUPLICATE("duplicate", "مكرر");

    companion object {
        fun fromRaw(value: String?): ApprovalStatus =
            entries.firstOrNull { it.raw == value } ?: PENDING
    }
}

enum class ProjectReviewStatus(val raw: String, val labelAr: String) {
    SUBMITTED("submitted", "تم الإرسال"),
    FEATURED("featured", "مشروع متميز"),
    NEEDS_REVISION("needs_revision", "يحتاج تعديل");

    companion object {
        fun fromRaw(value: String?): ProjectReviewStatus =
            entries.firstOrNull { it.raw == value } ?: SUBMITTED
    }
}

@Keep
@IgnoreExtraProperties
data class DiplomaStudent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val fullNameEn: String = "",
    val email: String = "",
    val whatsapp: String = "",
    val telegram: String = "",
    val specialization: String = "",
    val specializationCode: String = "",
    val username: String = "",
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val approvalStatus: String = ApprovalStatus.PENDING.raw,
    val duplicateReason: String? = null,
    val adminNote: String? = null,
    val completedLessons: List<String> = emptyList(),
    val completedProjects: List<String> = emptyList(),
    val passedLevelQuizzes: List<String> = emptyList(),
    val completedChallenges: List<String> = emptyList(),
    val streakDays: Long = 0L,
    val lastActivityEpochDay: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: ApprovalStatus
        get() = ApprovalStatus.fromRaw(approvalStatus)
}

@Keep
@IgnoreExtraProperties
data class StudentProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorUsername: String = "",
    val title: String = "",
    val description: String = "",
    val levelId: String = "practice",
    val projectType: String = "custom",
    val codeSnippet: String = "",
    val repoUrl: String? = null,
    val visibility: String = "private",
    val reviewStatus: String = ProjectReviewStatus.SUBMITTED.raw,
    val adminFeedback: String? = null,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val reviewEnum: ProjectReviewStatus
        get() = ProjectReviewStatus.fromRaw(reviewStatus)
}

enum class AnnouncementActionType(val raw: String, val labelAr: String, val defaultCtaAr: String) {
    NONE("none", "إعلان إعلامي فقط", ""),
    OPEN_BEGINNER("open_beginner", "المستوى المبتدئ", "ادخل المبتدئ"),
    OPEN_INTERMEDIATE("open_intermediate", "المستوى المتوسط", "ادخل المتوسط"),
    OPEN_ADVANCED("open_advanced", "المستوى المتقدم", "ادخل المتقدم"),
    OPEN_DIPLOMA("open_diploma", "بوابة الدبلوم", "بوابة الدبلوم"),
    OPEN_PROJECTS("open_projects", "لوحة المشاريع", "استعرض المشاريع");

    companion object {
        fun fromRaw(value: String?): AnnouncementActionType =
            entries.firstOrNull { it.raw == value } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class AcademyAnnouncement(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val tag: String = "",
    val title: String = "",
    val subtitle: String = "",
    val ctaLabel: String = "",
    val actionType: String = AnnouncementActionType.NONE.raw,
    val active: Boolean = true,
    val priority: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val actionEnum: AnnouncementActionType
        get() = AnnouncementActionType.fromRaw(actionType)
}

@Keep
@IgnoreExtraProperties
data class ProjectComment(
    @DocumentId val id: String = "",
    val projectId: String = "",
    val projectOwnerUid: String = "",
    val projectVisibility: String = "public",
    val authorUid: String = "",
    val authorName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudDeepDiveSection(
    val title: String = "",
    val explanation: String = "",
    val tip: String = ""
)

@Keep
@IgnoreExtraProperties
data class CloudLesson(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val levelId: String = "beginner",
    val orderInLevel: Long = 1L,
    val title: String = "",
    val subtitle: String = "",
    val durationMinutes: Long = 10L,
    val coreConcept: String = "",
    val deepDiveSections: List<CloudDeepDiveSection> = emptyList(),
    val codeExample: String = "",
    val expectedOutput: String = "",
    val quizQuestion: String = "",
    val quizOptions: List<String> = emptyList(),
    val quizCorrectIndex: Long = 0L,
    val quizExplanationAr: String = "",
    val videoUrl: String? = null,
    val sourceType: String = "custom",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class SavedCodeCategory(val raw: String, val labelAr: String) {
    LESSON("lesson", "الدروس"),
    CHALLENGE("challenge", "التحديات"),
    QUIZ("quiz", "الاختبارات"),
    PROJECT("project", "المشاريع"),
    SANDBOX("sandbox", "المختبر الحر");

    companion object {
        fun fromRaw(value: String?): SavedCodeCategory =
            entries.firstOrNull { it.raw == value } ?: LESSON
    }
}

@Keep
@IgnoreExtraProperties
data class StudentCodeSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val entryId: String = "",
    val category: String = SavedCodeCategory.LESSON.raw,
    val targetId: String = "",
    val titleAr: String = "",
    val code: String = "",
    val passed: Boolean = false,
    val lastOutput: String = "",
    val adminNote: String? = null,
    val reviewedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: SavedCodeCategory
        get() = SavedCodeCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class CloudDailyChallenge(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val titleAr: String = "",
    val levelId: String = "beginner",
    val difficultyAr: String = "سهل",
    val xpReward: Long = 50L,
    val promptAr: String = "",
    val codeSnippet: String = "",
    val hintAr: String = "",
    val explanationAr: String = "",
    val sourceType: String = "custom",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudQuizQuestion(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val levelId: String = "beginner",
    val orderInLevel: Long = 1L,
    val questionAr: String = "",
    val codeSnippet: String = "",
    val explanationAr: String = "",
    val sourceType: String = "custom",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val rankTitleAr: String = "مبتدئ طموح",
    val totalXp: Long = 0L,
    val streakDays: Long = 0L,
    val unlockedBadgesCount: Long = 0L,
    val completedLessonsCount: Long = 0L,
    val completedChallengesCount: Long = 0L,
    val completedProjectsCount: Long = 0L,
    val approvedStudent: Boolean = false,
    val cheersCount: Long = 0L,
    val visible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class SupportTicketCategory(val raw: String, val labelAr: String) {
    ACADEMIC("academic", "استفسار أكاديمي"),
    PROJECT_REVIEW("project_review", "مراجعة مشروع"),
    CERTIFICATE("certificate", "الشهادات والقيد"),
    TECHNICAL("technical", "دعم تقني");

    companion object {
        fun fromRaw(value: String?): SupportTicketCategory =
            entries.firstOrNull { it.raw == value } ?: ACADEMIC
    }
}

enum class SupportTicketStatus(val raw: String, val labelAr: String) {
    OPEN("open", "مفتوحة"),
    ANSWERED("answered", "تم الرد"),
    CLOSED("closed", "مغلقة");

    companion object {
        fun fromRaw(value: String?): SupportTicketStatus =
            entries.firstOrNull { it.raw == value } ?: OPEN
    }
}

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentUsername: String = "",
    val category: String = SupportTicketCategory.ACADEMIC.raw,
    val subject: String = "",
    val message: String = "",
    val status: String = SupportTicketStatus.OPEN.raw,
    val adminReply: String? = null,
    val repliedBy: String? = null,
    val studentFollowUp: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val repliedAt: Timestamp? = null
) {
    val categoryEnum: SupportTicketCategory
        get() = SupportTicketCategory.fromRaw(category)

    val statusEnum: SupportTicketStatus
        get() = SupportTicketStatus.fromRaw(status)
}

enum class WorkshopTrack(val raw: String, val labelAr: String) {
    DART("dart", "مسار Dart"),
    FLUTTER("flutter", "مسار Flutter"),
    CAREER("career", "المسار المهني"),
    GENERAL("general", "جلسة عامة");

    companion object {
        fun fromRaw(value: String?): WorkshopTrack =
            entries.firstOrNull { it.raw == value } ?: GENERAL
    }
}

enum class WorkshopStatus(val raw: String, val labelAr: String) {
    UPCOMING("upcoming", "قادمة"),
    LIVE("live", "مباشر الآن"),
    COMPLETED("completed", "منتهية");

    companion object {
        fun fromRaw(value: String?): WorkshopStatus =
            entries.firstOrNull { it.raw == value } ?: UPCOMING
    }
}

@Keep
@IgnoreExtraProperties
data class AcademyWorkshop(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val title: String = "",
    val description: String = "",
    val instructorName: String = "",
    val track: String = WorkshopTrack.GENERAL.raw,
    val scheduleLabel: String = "",
    val durationMinutes: Long = 60L,
    val maxSeats: Long = 50L,
    val attendeesCount: Long = 0L,
    val meetingUrl: String = "",
    val status: String = WorkshopStatus.UPCOMING.raw,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val trackEnum: WorkshopTrack
        get() = WorkshopTrack.fromRaw(track)

    val statusEnum: WorkshopStatus
        get() = WorkshopStatus.fromRaw(status)

    val seatsRemaining: Int
        get() = (maxSeats - attendeesCount).coerceAtLeast(0L).toInt()

    val isFull: Boolean
        get() = attendeesCount >= maxSeats
}

@Keep
@IgnoreExtraProperties
data class WorkshopRegistration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentUsername: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DiplomaTrackAccessConfig(
    @DocumentId val id: String = "",
    val trackId: String = "",
    val unrestricted: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
