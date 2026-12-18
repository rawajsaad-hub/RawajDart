package com.example.admin

import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AcademyWorkshop
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.model.ProjectReviewStatus
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketStatus
import com.example.data.model.WorkshopStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class SpecializationStat(
    val nameAr: String,
    val count: Int,
    val sharePercent: Int
)

data class ProgressTierStat(
    val labelAr: String,
    val count: Int,
    val sharePercent: Int
)

data class TopStudentPerformance(
    val fullName: String,
    val username: String,
    val specialization: String,
    val completedLessons: Int,
    val completedProjects: Int,
    val streakDays: Int,
    val score: Int
)

data class AdminAcademyAnalyticsReport(
    val generatedDateLabel: String,
    val academyHealthScore: Int,
    val totalStudents: Int,
    val approvedStudents: Int,
    val pendingStudents: Int,
    val rejectedOrDuplicateStudents: Int,
    val approvalRatePercent: Int,
    val totalCurriculumLessons: Int,
    val avgLessonsPerStudent: Double,
    val avgProjectsPerStudent: Double,
    val activeStreakStudentsCount: Int,
    val graduationReadyCount: Int,
    val specializations: List<SpecializationStat>,
    val progressTiers: List<ProgressTierStat>,
    val topStudents: List<TopStudentPerformance>,
    val totalProjects: Int,
    val featuredProjects: Int,
    val needsRevisionProjects: Int,
    val publicProjects: Int,
    val totalTickets: Int,
    val openTickets: Int,
    val answeredOrClosedTickets: Int,
    val supportResolutionRatePercent: Int,
    val totalWorkshops: Int,
    val liveOrUpcomingWorkshops: Int,
    val totalWorkshopRsvps: Long,
    val totalWorkshopCapacity: Long,
    val workshopOccupancyPercent: Int,
    val activeAnnouncementsCount: Int,
    val totalAssessmentsCount: Int
)

object AdminAnalyticsEngine {

    fun compute(
        students: List<DiplomaStudent>,
        projects: List<StudentProject>,
        tickets: List<SupportTicket>,
        workshops: List<AcademyWorkshop>,
        totalLessonsCount: Int,
        activeAnnouncementsCount: Int,
        totalAssessmentsCount: Int,
        generatedDateLabel: String = SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date())
    ): AdminAcademyAnalyticsReport {
        val totalStudents = students.size
        val approved = students.count { it.statusEnum == ApprovalStatus.APPROVED }
        val pending = students.count { it.statusEnum == ApprovalStatus.PENDING }
        val rejectedOrDup = students.count {
            it.statusEnum == ApprovalStatus.REJECTED || it.statusEnum == ApprovalStatus.DUPLICATE
        }
        val approvalRate = if (totalStudents > 0) ((approved * 100.0) / totalStudents).roundToInt() else 0

        val safeTotalLessons = totalLessonsCount.coerceAtLeast(1)
        val avgLessons = if (totalStudents > 0) {
            students.sumOf { it.completedLessons.size }.toDouble() / totalStudents
        } else 0.0
        val avgProjects = if (totalStudents > 0) {
            students.sumOf { it.completedProjects.size }.toDouble() / totalStudents
        } else 0.0
        val activeStreakCount = students.count { it.streakDays > 0 }
        val graduationReadyCount = students.count {
            it.statusEnum == ApprovalStatus.APPROVED &&
                it.completedLessons.size >= safeTotalLessons &&
                it.completedProjects.size >= 4
        }

        // Specialization breakdown
        val specGroups = students
            .groupBy { it.specialization.trim().ifBlank { "مسار عام (غير محدد)" } }
            .entries
            .sortedByDescending { it.value.size }
            .take(6)
            .map { (name, list) ->
                val pct = if (totalStudents > 0) ((list.size * 100.0) / totalStudents).roundToInt() else 0
                SpecializationStat(nameAr = name, count = list.size, sharePercent = pct)
            }

        // Progress tiers
        var tierNew = 0
        var tierProgressing = 0
        var tierAdvanced = 0
        var tierCompleted = 0
        students.forEach { st ->
            val ratio = st.completedLessons.size.toDouble() / safeTotalLessons
            when {
                ratio >= 0.90 -> tierCompleted++
                ratio >= 0.50 -> tierAdvanced++
                ratio >= 0.15 -> tierProgressing++
                else -> tierNew++
            }
        }
        val progressTiers = listOf(
            ProgressTierStat("متفوق / خريج (90%+)", tierCompleted, percentOf(tierCompleted, totalStudents)),
            ProgressTierStat("متقدم (50% - 89%)", tierAdvanced, percentOf(tierAdvanced, totalStudents)),
            ProgressTierStat("قيد التقدم (15% - 49%)", tierProgressing, percentOf(tierProgressing, totalStudents)),
            ProgressTierStat("بداية المسار (<15%)", tierNew, percentOf(tierNew, totalStudents))
        )

        // Top 5 performers
        val topStudents = students
            .map { st ->
                val score = (st.completedLessons.size * 10) +
                    (st.completedProjects.size * 35) +
                    (st.passedLevelQuizzes.size * 25) +
                    (st.completedChallenges.size * 8) +
                    (st.streakDays.toInt().coerceAtMost(30) * 3)
                TopStudentPerformance(
                    fullName = st.fullName.ifBlank { "طالب" },
                    username = st.username,
                    specialization = st.specialization.ifBlank { "Dart & Flutter" },
                    completedLessons = st.completedLessons.size,
                    completedProjects = st.completedProjects.size,
                    streakDays = st.streakDays.toInt(),
                    score = score
                )
            }
            .sortedByDescending { it.score }
            .take(5)

        // Projects metrics
        val totalProjects = projects.size
        val featuredProjects = projects.count { it.reviewEnum == ProjectReviewStatus.FEATURED }
        val needsRevisionProjects = projects.count { it.reviewEnum == ProjectReviewStatus.NEEDS_REVISION }
        val publicProjects = projects.count { it.visibility == "public" }

        // Support tickets SLA metrics
        val totalTickets = tickets.size
        val openTickets = tickets.count { it.statusEnum == SupportTicketStatus.OPEN }
        val resolvedTickets = tickets.count {
            it.statusEnum == SupportTicketStatus.ANSWERED || it.statusEnum == SupportTicketStatus.CLOSED
        }
        val supportResolutionRate = if (totalTickets > 0) {
            ((resolvedTickets * 100.0) / totalTickets).roundToInt()
        } else 100

        // Workshops engagement
        val totalWorkshops = workshops.size
        val liveOrUpcoming = workshops.count { it.active && it.statusEnum != WorkshopStatus.COMPLETED }
        val totalRsvps = workshops.sumOf { it.attendeesCount.coerceAtLeast(0L) }
        val totalCapacity = workshops.sumOf { it.maxSeats.coerceAtLeast(0L) }
        val occupancyPercent = if (totalCapacity > 0L) {
            ((totalRsvps * 100.0) / totalCapacity).roundToInt().coerceIn(0, 100)
        } else 0

        // Composite Academy Health Score (0..100)
        val approvalFactor = if (totalStudents == 0) 80 else approvalRate
        val progressFactor = ((avgLessons / safeTotalLessons) * 100.0).roundToInt().coerceIn(0, 100)
        val supportFactor = supportResolutionRate
        val workshopFactor = if (totalWorkshops == 0) 75 else occupancyPercent.coerceAtLeast(40)
        val healthScore = (
            approvalFactor * 0.25 +
                progressFactor * 0.30 +
                supportFactor * 0.30 +
                workshopFactor * 0.15
            ).roundToInt().coerceIn(0, 100)

        return AdminAcademyAnalyticsReport(
            generatedDateLabel = generatedDateLabel,
            academyHealthScore = healthScore,
            totalStudents = totalStudents,
            approvedStudents = approved,
            pendingStudents = pending,
            rejectedOrDuplicateStudents = rejectedOrDup,
            approvalRatePercent = approvalRate,
            totalCurriculumLessons = totalLessonsCount,
            avgLessonsPerStudent = (avgLessons * 10.0).roundToInt() / 10.0,
            avgProjectsPerStudent = (avgProjects * 10.0).roundToInt() / 10.0,
            activeStreakStudentsCount = activeStreakCount,
            graduationReadyCount = graduationReadyCount,
            specializations = specGroups,
            progressTiers = progressTiers,
            topStudents = topStudents,
            totalProjects = totalProjects,
            featuredProjects = featuredProjects,
            needsRevisionProjects = needsRevisionProjects,
            publicProjects = publicProjects,
            totalTickets = totalTickets,
            openTickets = openTickets,
            answeredOrClosedTickets = resolvedTickets,
            supportResolutionRatePercent = supportResolutionRate,
            totalWorkshops = totalWorkshops,
            liveOrUpcomingWorkshops = liveOrUpcoming,
            totalWorkshopRsvps = totalRsvps,
            totalWorkshopCapacity = totalCapacity,
            workshopOccupancyPercent = occupancyPercent,
            activeAnnouncementsCount = activeAnnouncementsCount,
            totalAssessmentsCount = totalAssessmentsCount
        )
    }

    fun buildReportPdfFileName(dateLabel: String): String {
        val safeDate = dateLabel.replace("/", "-").replace(Regex("[^0-9\\-]"), "")
        return "RawajDart_Executive_Report_${safeDate.ifBlank { "latest" }}.pdf"
    }

    fun buildExecutiveSummaryText(report: AdminAcademyAnalyticsReport): String = buildString {
        appendLine("📊 التقرير التنفيذي لأكاديمية Rawaj Dart (${report.generatedDateLabel})")
        appendLine("مؤشر صحة الأكاديمية العام: ${report.academyHealthScore}%")
        appendLine("")
        appendLine("👥 الطلاب والتسجيل:")
        appendLine("• الإجمالي: ${report.totalStudents} | المعتمدون: ${report.approvedStudents} (${report.approvalRatePercent}%) | قيد الانتظار: ${report.pendingStudents}")
        appendLine("• متوسط الدروس المنجزة: ${report.avgLessonsPerStudent} من ${report.totalCurriculumLessons} | المؤهلون للتخرج: ${report.graduationReadyCount}")
        appendLine("")
        appendLine("🚀 المشاريع والدعم والورش:")
        appendLine("• المشاريع: ${report.totalProjects} (متميزة: ${report.featuredProjects} | تحتاج تعديل: ${report.needsRevisionProjects})")
        appendLine("• تذاكر الدعم: ${report.totalTickets} (مفتوحة: ${report.openTickets} | نسبة الاستجابة: ${report.supportResolutionRatePercent}%)")
        appendLine("• الورش المباشرة: ${report.totalWorkshops} (الحجوزات: ${report.totalWorkshopRsvps}/${report.totalWorkshopCapacity} — إشغال ${report.workshopOccupancyPercent}%)")
    }.trim()

    private fun percentOf(part: Int, total: Int): Int =
        if (total > 0) ((part * 100.0) / total).roundToInt() else 0
}
