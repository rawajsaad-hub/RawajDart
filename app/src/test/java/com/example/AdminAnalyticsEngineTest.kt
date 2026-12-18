package com.example

import com.example.admin.AdminAnalyticsEngine
import com.example.data.model.AcademyWorkshop
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.model.ProjectReviewStatus
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketStatus
import com.example.data.model.WorkshopStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminAnalyticsEngineTest {

    @Test
    fun compute_aggregatesRealisticAcademyDatasetAccurately() {
        val students = listOf(
            DiplomaStudent(
                id = "s1",
                fullName = "سارة العتيبي",
                username = "sara_flutter",
                specialization = "تطوير تطبيقات Flutter",
                approvalStatus = ApprovalStatus.APPROVED.raw,
                completedLessons = (1..10).map { "L$it" },
                completedProjects = listOf("p1", "p2", "p3", "p4"),
                passedLevelQuizzes = listOf("beginner", "intermediate", "advanced"),
                completedChallenges = listOf("c1", "c2"),
                streakDays = 14L
            ),
            DiplomaStudent(
                id = "s2",
                fullName = "أحمد الشمري",
                username = "ahmed_dart",
                specialization = "تطوير تطبيقات Flutter",
                approvalStatus = ApprovalStatus.APPROVED.raw,
                completedLessons = (1..6).map { "L$it" },
                completedProjects = listOf("p1", "p2"),
                passedLevelQuizzes = listOf("beginner"),
                completedChallenges = listOf("c1"),
                streakDays = 5L
            ),
            DiplomaStudent(
                id = "s3",
                fullName = "خالد المنصور",
                username = "khaled_dev",
                specialization = "برمجة الواجهات الخلفية",
                approvalStatus = ApprovalStatus.PENDING.raw,
                completedLessons = listOf("L1", "L2"),
                completedProjects = emptyList(),
                streakDays = 0L
            ),
            DiplomaStudent(
                id = "s4",
                fullName = "نورة الدوسري",
                username = "noura_dup",
                specialization = "",
                approvalStatus = ApprovalStatus.DUPLICATE.raw,
                completedLessons = emptyList(),
                completedProjects = emptyList(),
                streakDays = 0L
            )
        )

        val projects = listOf(
            StudentProject(
                id = "pr1",
                title = "متجر فلاتر",
                visibility = "public",
                reviewStatus = ProjectReviewStatus.FEATURED.raw
            ),
            StudentProject(
                id = "pr2",
                title = "تطبيق مهام",
                visibility = "public",
                reviewStatus = ProjectReviewStatus.NEEDS_REVISION.raw
            ),
            StudentProject(
                id = "pr3",
                title = "مسودة خاصة",
                visibility = "private",
                reviewStatus = ProjectReviewStatus.SUBMITTED.raw
            )
        )

        val tickets = listOf(
            SupportTicket(id = "t1", status = SupportTicketStatus.OPEN.raw),
            SupportTicket(id = "t2", status = SupportTicketStatus.ANSWERED.raw),
            SupportTicket(id = "t3", status = SupportTicketStatus.CLOSED.raw),
            SupportTicket(id = "t4", status = SupportTicketStatus.ANSWERED.raw)
        )

        val workshops = listOf(
            AcademyWorkshop(
                id = "w1",
                title = "ورشة State Management",
                status = WorkshopStatus.LIVE.raw,
                active = true,
                maxSeats = 40L,
                attendeesCount = 30L
            ),
            AcademyWorkshop(
                id = "w2",
                title = "ورشة Dart Async",
                status = WorkshopStatus.UPCOMING.raw,
                active = true,
                maxSeats = 60L,
                attendeesCount = 30L
            ),
            AcademyWorkshop(
                id = "w3",
                title = "ورشة منتهية",
                status = WorkshopStatus.COMPLETED.raw,
                active = true,
                maxSeats = 20L,
                attendeesCount = 20L
            )
        )

        val report = AdminAnalyticsEngine.compute(
            students = students,
            projects = projects,
            tickets = tickets,
            workshops = workshops,
            totalLessonsCount = 10,
            activeAnnouncementsCount = 2,
            totalAssessmentsCount = 15,
            generatedDateLabel = "2026/12/18"
        )

        // Enrollment funnel
        assertEquals(4, report.totalStudents)
        assertEquals(2, report.approvedStudents)
        assertEquals(1, report.pendingStudents)
        assertEquals(1, report.rejectedOrDuplicateStudents)
        assertEquals(50, report.approvalRatePercent)

        // Curriculum & readiness
        assertEquals(10, report.totalCurriculumLessons)
        assertEquals(4.5, report.avgLessonsPerStudent, 0.01)
        assertEquals(1.5, report.avgProjectsPerStudent, 0.01)
        assertEquals(2, report.activeStreakStudentsCount)
        assertEquals(1, report.graduationReadyCount)

        // Specializations sorted by count descending
        assertEquals("تطوير تطبيقات Flutter", report.specializations.first().nameAr)
        assertEquals(2, report.specializations.first().count)
        assertEquals(50, report.specializations.first().sharePercent)

        // Progress tiers (1 completed 100%, 1 advanced 60%, 1 progressing 20%, 1 new 0%)
        assertEquals(4, report.progressTiers.size)
        assertEquals(1, report.progressTiers[0].count)
        assertEquals(1, report.progressTiers[1].count)
        assertEquals(1, report.progressTiers[2].count)
        assertEquals(1, report.progressTiers[3].count)

        // Top performers ordered by composite score
        assertEquals(4, report.topStudents.size)
        assertEquals("سارة العتيبي", report.topStudents[0].fullName)
        assertEquals("أحمد الشمري", report.topStudents[1].fullName)
        assertTrue(report.topStudents[0].score > report.topStudents[1].score)

        // Projects, support SLA, workshops
        assertEquals(3, report.totalProjects)
        assertEquals(1, report.featuredProjects)
        assertEquals(1, report.needsRevisionProjects)
        assertEquals(2, report.publicProjects)

        assertEquals(4, report.totalTickets)
        assertEquals(1, report.openTickets)
        assertEquals(3, report.answeredOrClosedTickets)
        assertEquals(75, report.supportResolutionRatePercent)

        assertEquals(3, report.totalWorkshops)
        assertEquals(2, report.liveOrUpcomingWorkshops)
        assertEquals(80L, report.totalWorkshopRsvps)
        assertEquals(120L, report.totalWorkshopCapacity)
        assertEquals(67, report.workshopOccupancyPercent)

        assertEquals(2, report.activeAnnouncementsCount)
        assertEquals(15, report.totalAssessmentsCount)
        assertTrue(report.academyHealthScore in 0..100)
    }

    @Test
    fun compute_handlesEmptyListsSafelyWithoutDivisionByZero() {
        val report = AdminAnalyticsEngine.compute(
            students = emptyList(),
            projects = emptyList(),
            tickets = emptyList(),
            workshops = emptyList(),
            totalLessonsCount = 0,
            activeAnnouncementsCount = 0,
            totalAssessmentsCount = 0,
            generatedDateLabel = "2026/12/18"
        )

        assertEquals(0, report.totalStudents)
        assertEquals(0, report.approvalRatePercent)
        assertEquals(0.0, report.avgLessonsPerStudent, 0.001)
        assertEquals(100, report.supportResolutionRatePercent)
        assertEquals(0, report.workshopOccupancyPercent)
        assertTrue(report.specializations.isEmpty())
        assertTrue(report.topStudents.isEmpty())
        assertTrue(report.academyHealthScore in 0..100)
    }

    @Test
    fun helpers_buildValidPdfFileNameAndExecutiveSummary() {
        val fileName = AdminAnalyticsEngine.buildReportPdfFileName("2026/12/18")
        assertEquals("RawajDart_Executive_Report_2026-12-18.pdf", fileName)

        val fallbackName = AdminAnalyticsEngine.buildReportPdfFileName("invalid")
        assertEquals("RawajDart_Executive_Report_latest.pdf", fallbackName)

        val report = AdminAnalyticsEngine.compute(
            students = listOf(
                DiplomaStudent(
                    id = "s1",
                    fullName = "عمر",
                    approvalStatus = ApprovalStatus.APPROVED.raw,
                    completedLessons = listOf("L1", "L2")
                )
            ),
            projects = emptyList(),
            tickets = emptyList(),
            workshops = emptyList(),
            totalLessonsCount = 8,
            activeAnnouncementsCount = 1,
            totalAssessmentsCount = 4,
            generatedDateLabel = "2026/12/18"
        )
        val summary = AdminAnalyticsEngine.buildExecutiveSummaryText(report)
        assertTrue(summary.contains("Rawaj Dart"))
        assertTrue(summary.contains("2026/12/18"))
        assertTrue(summary.contains("${report.academyHealthScore}%"))
    }
}
