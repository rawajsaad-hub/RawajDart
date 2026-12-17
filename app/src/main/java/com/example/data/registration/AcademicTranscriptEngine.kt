package com.example.data.registration

import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.StudyAnalyticsSummary
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import java.util.Locale

data class TranscriptLevelSummary(
    val track: DiplomaTrack,
    val levelId: LevelId,
    val titleAr: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val projectCompleted: Boolean,
    val quizPassed: Boolean
) {
    val completionPercent: Int
        get() = if (totalLessons <= 0) 0 else ((completedLessons * 100f) / totalLessons).toInt().coerceIn(0, 100)
}

data class AcademicTranscriptReport(
    val transcriptSerial: String,
    val issueDateLabel: String,
    val studentNameAr: String,
    val studentNameEn: String,
    val username: String,
    val email: String,
    val specialization: String,
    val approvalStatus: ApprovalStatus,
    val honorStandingAr: String,
    val overallPercent: Int,
    val dartLevels: List<TranscriptLevelSummary>,
    val flutterLevels: List<TranscriptLevelSummary>,
    val dartCapstoneCompleted: Boolean,
    val flutterCapstoneCompleted: Boolean,
    val totalCompletedLessons: Int,
    val totalLessons: Int,
    val totalCompletedProjects: Int,
    val totalProjects: Int,
    val passedQuizzesCount: Int,
    val totalQuizzesCount: Int,
    val totalXp: Int,
    val rankTitleAr: String,
    val streakDays: Int,
    val unlockedBadgesCount: Int,
    val totalBadgesCount: Int,
    val masteredInterviewCount: Int,
    val overallReadinessPercent: Int,
    val verificationQrPayload: String
)

object AcademicTranscriptEngine {

    fun buildReport(
        profile: DiplomaStudent?,
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        passedLevelQuizzes: Set<String>,
        dartLessonsByLevel: Map<LevelId, List<DartLesson>>,
        flutterLessonsByLevel: Map<LevelId, List<DartLesson>> = FlutterCurriculum.lessonsByLevel,
        gamificationSummary: GamificationSummary,
        analyticsSummary: StudyAnalyticsSummary,
        masteredInterviewCount: Int,
        issueDateLabel: String
    ): AcademicTranscriptReport {
        val dartLevels = LevelId.entries.map { level ->
            val lessons = dartLessonsByLevel[level].orEmpty()
            val done = lessons.count { it.id in completedLessons }
            val projId = DartCurriculum.levelProjects[level]?.id
            val quizId = DartAssessments.levelQuizzes[level]?.id
            TranscriptLevelSummary(
                track = DiplomaTrack.DART,
                levelId = level,
                titleAr = "Dart • ${level.titleAr}",
                completedLessons = done,
                totalLessons = lessons.size,
                projectCompleted = projId != null && projId in completedProjects,
                quizPassed = quizId != null && quizId in passedLevelQuizzes
            )
        }

        val flutterLevels = LevelId.entries.map { level ->
            val lessons = flutterLessonsByLevel[level].orEmpty()
            val done = lessons.count { it.id in completedLessons }
            val projId = FlutterCurriculum.levelProjects[level]?.id
            val quizId = FlutterCurriculum.levelQuizzes[level]?.id
            TranscriptLevelSummary(
                track = DiplomaTrack.FLUTTER,
                levelId = level,
                titleAr = "Flutter • ${level.titleAr}",
                completedLessons = done,
                totalLessons = lessons.size,
                projectCompleted = projId != null && projId in completedProjects,
                quizPassed = quizId != null && quizId in passedLevelQuizzes
            )
        }

        val dartCapstoneDone = DartCurriculum.diplomaCapstone.id in completedProjects
        val flutterCapstoneDone = FlutterCurriculum.diplomaCapstone.id in completedProjects

        val totalLessons = dartLevels.sumOf { it.totalLessons } + flutterLevels.sumOf { it.totalLessons }
        val totalDoneLessons = dartLevels.sumOf { it.completedLessons } + flutterLevels.sumOf { it.completedLessons }

        val allProjectIds = (
            DartCurriculum.levelProjects.values.map { it.id } +
                DartCurriculum.diplomaCapstone.id +
                FlutterCurriculum.levelProjects.values.map { it.id } +
                FlutterCurriculum.diplomaCapstone.id
            ).toSet()
        val totalDoneProjects = completedProjects.count { it in allProjectIds }

        val allQuizIds = (
            DartAssessments.levelQuizzes.values.map { it.id } +
                FlutterCurriculum.levelQuizzes.values.map { it.id }
            ).toSet()
        val passedQuizzes = passedLevelQuizzes.count { it in allQuizIds }

        val lessonScore = if (totalLessons > 0) (totalDoneLessons.toFloat() / totalLessons) * 55f else 0f
        val projectScore = if (allProjectIds.isNotEmpty()) (totalDoneProjects.toFloat() / allProjectIds.size) * 25f else 0f
        val quizScore = if (allQuizIds.isNotEmpty()) (passedQuizzes.toFloat() / allQuizIds.size) * 20f else 0f
        val overallPercent = (lessonScore + projectScore + quizScore).toInt().coerceIn(0, 100)

        val standing = computeHonorStanding(
            overallPercent = overallPercent,
            isApproved = profile?.statusEnum == ApprovalStatus.APPROVED
        )

        val cleanUsername = profile?.username?.trim()?.ifBlank { "GUEST" } ?: "GUEST"
        val serialBase = cleanUsername.replace(Regex("[^A-Za-z0-9]"), "").take(12).ifBlank { "STUDENT" }
        val transcriptSerial = "TR-$serialBase"
        val qrPayload = StudentIdCardEngine.buildCertificateQrPayload(
            serial = transcriptSerial,
            username = cleanUsername,
            trackCode = "TRANSCRIPT"
        )

        return AcademicTranscriptReport(
            transcriptSerial = transcriptSerial,
            issueDateLabel = issueDateLabel,
            studentNameAr = profile?.fullName?.ifBlank { "طالب أكاديمية Rawaj Dart" } ?: "زائر أكاديمية Rawaj Dart",
            studentNameEn = profile?.fullNameEn.orEmpty(),
            username = cleanUsername,
            email = profile?.email.orEmpty(),
            specialization = profile?.specialization?.ifBlank { "Dart & Flutter" } ?: "Dart & Flutter",
            approvalStatus = profile?.statusEnum ?: ApprovalStatus.PENDING,
            honorStandingAr = standing,
            overallPercent = overallPercent,
            dartLevels = dartLevels,
            flutterLevels = flutterLevels,
            dartCapstoneCompleted = dartCapstoneDone,
            flutterCapstoneCompleted = flutterCapstoneDone,
            totalCompletedLessons = totalDoneLessons,
            totalLessons = totalLessons,
            totalCompletedProjects = totalDoneProjects,
            totalProjects = allProjectIds.size,
            passedQuizzesCount = passedQuizzes,
            totalQuizzesCount = allQuizIds.size,
            totalXp = gamificationSummary.totalXp,
            rankTitleAr = gamificationSummary.rankTitleAr,
            streakDays = gamificationSummary.effectiveStreakDays,
            unlockedBadgesCount = gamificationSummary.unlockedBadgesCount,
            totalBadgesCount = gamificationSummary.totalBadgesCount,
            masteredInterviewCount = masteredInterviewCount,
            overallReadinessPercent = analyticsSummary.overallReadinessPercent,
            verificationQrPayload = qrPayload
        )
    }

    fun computeHonorStanding(overallPercent: Int, isApproved: Boolean): String = when {
        overallPercent >= 90 && isApproved -> "امتياز مع مرتبة الشرف"
        overallPercent >= 85 -> "امتياز"
        overallPercent >= 70 -> "جيد جداً"
        overallPercent >= 50 -> "جيد"
        overallPercent >= 20 -> "تقدّم نشط"
        else -> "في بداية المسار"
    }

    fun buildPortfolioCvSummary(report: AcademicTranscriptReport): String = buildString {
        appendLine("🎓 ملف التطوير الأكاديمي — أكاديمية Rawaj Dart")
        appendLine("الاسم: ${report.studentNameAr}${if (report.studentNameEn.isNotBlank()) " (${report.studentNameEn})" else ""}")
        appendLine("المعرّف الأكاديمي: ${report.username} | التخصص: ${report.specialization}")
        appendLine("التقدير العام: ${report.honorStandingAr} (${report.overallPercent}%) • الجاهزية المهنية: ${report.overallReadinessPercent}%")
        appendLine("• الدروس المنجزة: ${report.totalCompletedLessons} / ${report.totalLessons} (Dart & Flutter)")
        appendLine("• المشاريع العملية المنجزة: ${report.totalCompletedProjects} / ${report.totalProjects}")
        appendLine("• اختبارات المستويات المجتازة: ${report.passedQuizzesCount} / ${report.totalQuizzesCount}")
        appendLine("• أسئلة مقابلات العمل المتقنة: ${report.masteredInterviewCount} • نقاط الخبرة: ${report.totalXp} XP (${report.rankTitleAr})")
        appendLine("• رقم توثيق الكشف: ${report.transcriptSerial} | تاريخ الإصدار: ${report.issueDateLabel}")
        append("رمز التحقق الرقمي: ${report.verificationQrPayload}")
    }

    fun buildTranscriptPdfFileName(username: String): String {
        val safe = username.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9_\\-]"), "_")
            .ifBlank { "student" }
        return "rawaj_transcript_$safe.pdf"
    }
}
