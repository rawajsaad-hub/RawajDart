package com.example.data.registration

import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.MultiTrackCurriculum
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import java.util.Locale

data class DiplomaCertificateSummary(
    val track: DiplomaTrack,
    val serialPrefix: String,
    val certificateSerial: String,
    val completedLessonsCount: Int,
    val totalLessonsCount: Int,
    val completedProjectsCount: Int,
    val totalProjectsCount: Int,
    val isCurriculumCompleted: Boolean,
    val isAdminApproved: Boolean,
    val isOfficialCertified: Boolean,
    val progressPercent: Int,
    val certificateHeadingAr: String,
    val certificateStatementAr: String,
    val pngBodyStatementAr: String,
    val shareTrackTitleAr: String,
    val pngFileName: String,
    val accentColorHex: Long
)

object DiplomaCertificateEngine {

    fun serialPrefixFor(track: DiplomaTrack): String = when (track) {
        DiplomaTrack.DART -> "RD"
        DiplomaTrack.FLUTTER -> "RF"
        DiplomaTrack.HTML -> "RH"
        DiplomaTrack.CSS -> "RC"
        DiplomaTrack.BOOTSTRAP -> "RB"
        DiplomaTrack.JAVASCRIPT -> "RJ"
        DiplomaTrack.KOTLIN -> "RK"
        DiplomaTrack.PYTHON -> "RP"
    }

    fun buildCertificateSerial(
        track: DiplomaTrack,
        userId: String?
    ): String {
        val prefix = serialPrefixFor(track)
        val suffix = userId
            ?.trim()
            ?.filter { it.isLetterOrDigit() }
            ?.take(8)
            ?.uppercase(Locale.US)
            ?.ifBlank { null }
            ?: "PREVIEW"
        return "$prefix-$suffix"
    }

    fun certificateHeadingAr(track: DiplomaTrack): String = when (track) {
        DiplomaTrack.DART -> "شهادة إتمام الدبلوم المتكامل في Dart"
        DiplomaTrack.FLUTTER -> "شهادة إتمام الدبلوم المتكامل في Flutter"
        DiplomaTrack.HTML -> "شهادة إتمام الدبلوم المتكامل في HTML5"
        DiplomaTrack.CSS -> "شهادة إتمام الدبلوم المتكامل في CSS3"
        DiplomaTrack.BOOTSTRAP -> "شهادة إتمام الدبلوم المتكامل في Bootstrap 5"
        DiplomaTrack.JAVASCRIPT -> "شهادة إتمام الدبلوم المتكامل في JavaScript"
        DiplomaTrack.KOTLIN -> "شهادة إتمام الدبلوم المتكامل في Kotlin"
        DiplomaTrack.PYTHON -> "شهادة إتمام الدبلوم المتكامل في Python"
    }

    fun certificateStatementAr(track: DiplomaTrack): String = when (track) {
        DiplomaTrack.DART ->
            "قد أتم بنجاح كامل متطلبات دبلوم لغة البرمجة Dart شاملةً المستويات الثلاثة (المبتدئ، المتوسط، المتقدم) وكافة المشاريع العملية ومشروع التخرج المتكامل."
        DiplomaTrack.FLUTTER ->
            "قد أتم بنجاح كامل متطلبات دبلوم إطار عمل Flutter لتطوير تطبيقات الموبايل شاملةً المستويات الثلاثة (المبتدئ، المتوسط، المتقدم) وكافة المشاريع العملية ومشروع التخرج المتكامل."
        DiplomaTrack.HTML ->
            "قد أتم بنجاح كامل متطلبات دبلوم لغة HTML5 وهيكلة صفحات الويب الحديثة والدلالية شاملةً المستويات الثلاثة وكافة المشاريع العملية ومشروع التخرج المتكامل."
        DiplomaTrack.CSS ->
            "قد أتم بنجاح كامل متطلبات دبلوم تصميم CSS3 والتخطيطات المتجاوبة والرسوميات الحركية شاملةً المستويات الثلاثة وكافة المشاريع العملية ومشروع التخرج المتكامل."
        DiplomaTrack.BOOTSTRAP ->
            "قد أتم بنجاح كامل متطلبات دبلوم إطار Bootstrap 5 لبناء واجهات الويب المتجاوبة السريعة ودعم RTL شاملةً المستويات الثلاثة وكافة المشاريع العملية ومشروع التخرج المتكامل."
        DiplomaTrack.JAVASCRIPT ->
            "قد أتم بنجاح كامل متطلبات دبلوم لغة JavaScript الحديثة (ES6+) والتفاعل مع DOM والبرمجة غير المتزامنة شاملةً المستويات الثلاثة وكافة المشاريع العملية ومشروع التخرج المتكامل."
        DiplomaTrack.KOTLIN ->
            "قد أتم بنجاح كامل متطلبات دبلوم لغة Kotlin الحديثة لتطوير تطبيقات أندرويد شاملةً Null Safety و OOP و Coroutines وكافة المشاريع العملية ومشروع التخرج المتكامل."
        DiplomaTrack.PYTHON ->
            "قد أتم بنجاح كامل متطلبات دبلوم لغة Python 3 الاحترافي شاملةً الأساسيات و OOP و AsyncIO وبناء الواجهات البرمجية وتحليل البيانات وكافة المشاريع العملية ومشروع التخرج المتكامل."
    }

    fun shareTrackTitleAr(track: DiplomaTrack): String = when (track) {
        DiplomaTrack.DART -> "رواج كود — دبلوم Dart"
        DiplomaTrack.FLUTTER -> "رواج كود — دبلوم Flutter"
        DiplomaTrack.HTML -> "رواج كود — دبلوم HTML5"
        DiplomaTrack.CSS -> "رواج كود — دبلوم CSS3"
        DiplomaTrack.BOOTSTRAP -> "رواج كود — دبلوم Bootstrap 5"
        DiplomaTrack.JAVASCRIPT -> "رواج كود — دبلوم JavaScript"
        DiplomaTrack.KOTLIN -> "رواج كود — دبلوم Kotlin"
        DiplomaTrack.PYTHON -> "رواج كود — دبلوم Python"
    }

    fun accentColorHexFor(track: DiplomaTrack): Long = when (track) {
        DiplomaTrack.DART -> 0xFF0175C2L
        DiplomaTrack.FLUTTER -> 0xFF0288D1L
        DiplomaTrack.HTML -> 0xFFE34F26L
        DiplomaTrack.CSS -> 0xFF1572B6L
        DiplomaTrack.BOOTSTRAP -> 0xFF7952B3L
        DiplomaTrack.JAVASCRIPT -> 0xFFD99B00L
        DiplomaTrack.KOTLIN -> 0xFF7F52FFL
        DiplomaTrack.PYTHON -> 0xFF3776ABL
    }

    fun buildSummaryForTrack(
        track: DiplomaTrack,
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        diplomaProfile: DiplomaStudent?,
        liveDartLessons: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel
    ): DiplomaCertificateSummary {
        val lessonsByLevel = MultiTrackCurriculum.lessonsByLevel(track, liveDartLessons)
        val allLessons = LevelId.entries.flatMap { lessonsByLevel[it].orEmpty() }
        val levelProjects = MultiTrackCurriculum.levelProjects(track)
        val capstone = MultiTrackCurriculum.diplomaCapstone(track)
        val allProjectIds = levelProjects.values.map { it.id } + capstone.id

        val totalLessonsCount = allLessons.size
        val completedLessonsCount = allLessons.count { it.id in completedLessons }
        val totalProjectsCount = allProjectIds.size
        val completedProjectsCount = allProjectIds.count { it in completedProjects }

        val isCurriculumCompleted = CurriculumGate.isDiplomaCompleted(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = lessonsByLevel,
            levelProjects = levelProjects,
            capstoneId = capstone.id
        )
        val isAdminApproved = diplomaProfile?.statusEnum == ApprovalStatus.APPROVED
        val isOfficialCertified = isAdminApproved && isCurriculumCompleted

        val totalUnits = (totalLessonsCount + totalProjectsCount).coerceAtLeast(1)
        val progressPercent = (((completedLessonsCount + completedProjectsCount) * 100) / totalUnits)
            .coerceIn(0, 100)

        val pngBodyStatement =
            "قد أتم بنجاح جميع متطلبات ${track.shortTitleAr} عبر المستويات الثلاثة (المبتدئ، المتوسط، المتقدم) " +
                "وأنجز $completedLessonsCount/$totalLessonsCount درساً و$completedProjectsCount/$totalProjectsCount مشاريع عملية متكاملة."

        return DiplomaCertificateSummary(
            track = track,
            serialPrefix = serialPrefixFor(track),
            certificateSerial = buildCertificateSerial(track, diplomaProfile?.userId),
            completedLessonsCount = completedLessonsCount,
            totalLessonsCount = totalLessonsCount,
            completedProjectsCount = completedProjectsCount,
            totalProjectsCount = totalProjectsCount,
            isCurriculumCompleted = isCurriculumCompleted,
            isAdminApproved = isAdminApproved,
            isOfficialCertified = isOfficialCertified,
            progressPercent = progressPercent,
            certificateHeadingAr = certificateHeadingAr(track),
            certificateStatementAr = certificateStatementAr(track),
            pngBodyStatementAr = pngBodyStatement,
            shareTrackTitleAr = shareTrackTitleAr(track),
            pngFileName = "rawaj_code_${track.id}_certificate.png",
            accentColorHex = accentColorHexFor(track)
        )
    }

    fun buildAllTrackSummaries(
        completedLessons: Set<String>,
        completedProjects: Set<String>,
        diplomaProfile: DiplomaStudent?,
        liveDartLessons: Map<LevelId, List<DartLesson>> = DartCurriculum.lessonsByLevel
    ): List<DiplomaCertificateSummary> = DiplomaTrack.entries.map { track ->
        buildSummaryForTrack(
            track = track,
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            diplomaProfile = diplomaProfile,
            liveDartLessons = liveDartLessons
        )
    }
}
