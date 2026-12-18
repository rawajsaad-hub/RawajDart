package com.example

import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.LevelId
import com.example.data.local.SavedStudentCode
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AcademyWorkshop
import com.example.data.model.AnnouncementActionType
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.model.ProjectReviewStatus
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketStatus
import com.example.data.model.WorkshopStatus
import com.example.notifications.AcademyNotificationsEngine
import com.example.notifications.DailyReminderScheduler
import com.example.notifications.DailyReminderSettings
import com.example.notifications.InboxFilter
import com.example.notifications.NotificationActionTarget
import com.example.notifications.NotificationCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AcademyNotificationsEngineTest {

    private fun sampleGamification(streakDays: Int = 5, activeToday: Boolean = false) = GamificationSummary(
        totalXp = 420,
        rankTitleAr = "مبرمج صاعد",
        effectiveStreakDays = streakDays,
        storedStreakDays = streakDays,
        lastActivityEpochDay = 20_500L,
        isActiveToday = activeToday,
        unlockedBadgesCount = 3,
        totalBadgesCount = 8,
        badges = emptyList()
    )

    @Test
    fun buildInbox_includesApprovalProjectsCodeNotesAnnouncementsAndStudyAlerts() {
        val profile = DiplomaStudent(
            id = "s1",
            userId = "u1",
            fullName = "أحمد منصور",
            username = "FL-2026-1001",
            approvalStatus = ApprovalStatus.APPROVED.raw,
            adminNote = "أداء ممتاز في المستوى المبتدئ!"
        )
        val projects = listOf(
            StudentProject(
                id = "p1",
                title = "تطبيق مهام Flutter",
                reviewStatus = ProjectReviewStatus.FEATURED.raw,
                adminFeedback = "تصميم نظيف ومعمارية واضحة"
            )
        )
        val savedCodes = listOf(
            SavedStudentCode(
                entryId = "lesson_dart_1",
                category = "lesson",
                targetId = "dart_1",
                titleAr = "المتغيرات والأنواع",
                code = "void main() {}",
                passed = true,
                lastOutput = "ok",
                updatedAtMillis = 1_000L,
                adminNote = "استخدم final بدلاً من var حيثما أمكن."
            )
        )
        val announcements = listOf(
            AcademyAnnouncement(
                id = "ann1",
                tag = "جديد",
                title = "انطلاق دفعة Flutter المتقدمة",
                subtitle = "افتح المستوى المتقدم الآن",
                actionType = AnnouncementActionType.OPEN_ADVANCED.raw,
                active = true,
                priority = 1L
            )
        )

        val items = AcademyNotificationsEngine.buildInbox(
            diplomaProfile = profile,
            myProjects = projects,
            savedCodes = savedCodes,
            announcements = announcements,
            gamificationSummary = sampleGamification(streakDays = 6, activeToday = false),
            isTodayChallengeSolved = false,
            dueFlashcardsCount = 7,
            todayFocusMinutes = 15,
            dailyFocusTargetMinutes = 45,
            readNotificationIds = emptySet()
        )

        assertTrue(items.any { it.actionTarget == NotificationActionTarget.OpenStudentIdCard })
        assertTrue(items.any { it.titleAr.contains("ملاحظة جديدة من إدارة الأكاديمية") })
        assertTrue(items.any { it.actionTarget == NotificationActionTarget.OpenProjectsBoard })
        assertTrue(items.any { it.actionTarget == NotificationActionTarget.OpenSavedCodes })
        assertTrue(items.any { it.actionTarget == NotificationActionTarget.OpenFlashcards })
        assertTrue(items.any { it.actionTarget == NotificationActionTarget.OpenStudyPlanner })
        assertTrue(items.any { it.actionTarget == NotificationActionTarget.OpenLevel(LevelId.ADVANCED) })
        assertEquals(items.size, AcademyNotificationsEngine.unreadCount(items))
    }

    @Test
    fun buildInbox_marksReadItemsAndResurfacesWhenAdminFeedbackChanges() {
        val projectV1 = StudentProject(
            id = "p1",
            title = "مشروع Dart",
            reviewStatus = ProjectReviewStatus.NEEDS_REVISION.raw,
            adminFeedback = "أضف معالجة الأخطاء"
        )
        val initialItems = AcademyNotificationsEngine.buildInbox(
            diplomaProfile = null,
            myProjects = listOf(projectV1),
            savedCodes = emptyList(),
            announcements = emptyList(),
            gamificationSummary = sampleGamification(streakDays = 0, activeToday = true),
            isTodayChallengeSolved = true,
            dueFlashcardsCount = 0,
            todayFocusMinutes = 45,
            dailyFocusTargetMinutes = 45,
            readNotificationIds = emptySet()
        )
        assertEquals(1, initialItems.size)
        val readIds = setOf(initialItems.first().id)

        val afterRead = AcademyNotificationsEngine.buildInbox(
            diplomaProfile = null,
            myProjects = listOf(projectV1),
            savedCodes = emptyList(),
            announcements = emptyList(),
            gamificationSummary = sampleGamification(streakDays = 0, activeToday = true),
            isTodayChallengeSolved = true,
            dueFlashcardsCount = 0,
            todayFocusMinutes = 45,
            dailyFocusTargetMinutes = 45,
            readNotificationIds = readIds
        )
        assertEquals(0, AcademyNotificationsEngine.unreadCount(afterRead))

        // Admin updates project status to FEATURED -> new fingerprint -> unread again
        val projectV2 = projectV1.copy(
            reviewStatus = ProjectReviewStatus.FEATURED.raw,
            adminFeedback = "ممتاز بعد التعديل!"
        )
        val afterUpdate = AcademyNotificationsEngine.buildInbox(
            diplomaProfile = null,
            myProjects = listOf(projectV2),
            savedCodes = emptyList(),
            announcements = emptyList(),
            gamificationSummary = sampleGamification(streakDays = 0, activeToday = true),
            isTodayChallengeSolved = true,
            dueFlashcardsCount = 0,
            todayFocusMinutes = 45,
            dailyFocusTargetMinutes = 45,
            readNotificationIds = readIds
        )
        assertEquals(1, AcademyNotificationsEngine.unreadCount(afterUpdate))
        assertFalse(afterUpdate.first().isRead)
    }

    @Test
    fun filterItems_filtersByCategoryAndUnread() {
        val items = AcademyNotificationsEngine.buildInbox(
            diplomaProfile = DiplomaStudent(approvalStatus = ApprovalStatus.PENDING.raw),
            myProjects = emptyList(),
            savedCodes = emptyList(),
            announcements = listOf(
                AcademyAnnouncement(id = "a1", title = "إعلان", subtitle = "تفاصيل", active = true)
            ),
            gamificationSummary = sampleGamification(streakDays = 4, activeToday = false),
            isTodayChallengeSolved = true,
            dueFlashcardsCount = 3,
            todayFocusMinutes = 45,
            dailyFocusTargetMinutes = 45,
            readNotificationIds = emptySet()
        )
        val adminOnly = AcademyNotificationsEngine.filterItems(items, InboxFilter.ADMIN_FEEDBACK)
        val studyOnly = AcademyNotificationsEngine.filterItems(items, InboxFilter.STUDY_STREAK)
        val annOnly = AcademyNotificationsEngine.filterItems(items, InboxFilter.ANNOUNCEMENTS)

        assertTrue(adminOnly.all { it.category == NotificationCategory.ADMIN_FEEDBACK })
        assertTrue(studyOnly.all { it.category == NotificationCategory.STUDY_STREAK })
        assertTrue(annOnly.all { it.category == NotificationCategory.ANNOUNCEMENTS })
        assertEquals(1, adminOnly.size)
        assertEquals(2, studyOnly.size)
        assertEquals(1, annOnly.size)
    }

    @Test
    fun dailyReminderSettings_adjustByMinutesWrapsAroundMidnight() {
        val settings = DailyReminderSettings(enabled = true, hour = 23, minute = 50)
        val plus15 = settings.adjustByMinutes(15)
        assertEquals(0, plus15.hour)
        assertEquals(5, plus15.minute)

        val minus15 = plus15.adjustByMinutes(-15)
        assertEquals(23, minus15.hour)
        assertEquals(50, minus15.minute)
    }

    @Test
    fun buildNotificationContent_includesFlashcardsAlertWhenActiveAndChallengeSolved() {
        val copy = DailyReminderScheduler.buildNotificationContent(
            effectiveStreakDays = 4,
            isActiveToday = true,
            isTodayChallengeSolved = true,
            isRescueReminder = false,
            dueFlashcardsCount = 6,
            flashcardsAlertEnabled = true
        )
        assertNotNull(copy)
        assertEquals(DailyReminderScheduler.DESTINATION_FLASHCARDS, copy?.destination)
        assertTrue(copy?.titleAr?.contains("6") == true)
    }

    @Test
    fun buildInbox_surfacesAnsweredSupportTicketTargetingSupportCenter() {
        val openTicket = SupportTicket(
            id = "t_open",
            subject = "تذكرة بدون رد",
            message = "استفسار حول الشهادة",
            status = SupportTicketStatus.OPEN.raw,
            adminReply = null
        )
        val answeredTicket = SupportTicket(
            id = "t_answered",
            subject = "مراجعة مشروع التخرج",
            message = "هل يمكن رفع المشروع على GitHub؟",
            status = SupportTicketStatus.ANSWERED.raw,
            adminReply = "نعم بالتأكيد، أرفق الرابط في لوحة المشاريع وسنراجعه."
        )

        val items = AcademyNotificationsEngine.buildInbox(
            diplomaProfile = null,
            myProjects = emptyList(),
            savedCodes = emptyList(),
            announcements = emptyList(),
            gamificationSummary = sampleGamification(streakDays = 0, activeToday = true),
            isTodayChallengeSolved = true,
            dueFlashcardsCount = 0,
            todayFocusMinutes = 45,
            dailyFocusTargetMinutes = 45,
            readNotificationIds = emptySet(),
            supportTickets = listOf(openTicket, answeredTicket)
        )

        assertEquals(1, items.size)
        val item = items.first()
        assertEquals(NotificationCategory.ADMIN_FEEDBACK, item.category)
        assertEquals(NotificationActionTarget.OpenSupportCenter, item.actionTarget)
        assertTrue(item.titleAr.contains("مراجعة مشروع التخرج"))
        assertTrue(item.bodyAr.contains("GitHub") || item.bodyAr.contains("لوحة المشاريع"))
    }

    @Test
    fun buildInbox_surfacesLiveAndRegisteredUpcomingWorkshopsTargetingWorkshops() {
        val liveWs = AcademyWorkshop(
            id = "ws_live",
            title = "ورشة State Management في Flutter",
            instructorName = "م. سعد رواج",
            scheduleLabel = "الآن • بث مباشر",
            durationMinutes = 60L,
            status = WorkshopStatus.LIVE.raw,
            active = true
        )
        val registeredUpcoming = AcademyWorkshop(
            id = "ws_up_reg",
            title = "ساعات مكتبية لمراجعة مشاريع Dart",
            instructorName = "فريق الأكاديمية",
            scheduleLabel = "الجمعة 8:00 مساءً",
            durationMinutes = 90L,
            status = WorkshopStatus.UPCOMING.raw,
            active = true
        )
        val unregisteredUpcoming = AcademyWorkshop(
            id = "ws_up_other",
            title = "ورشة غير محجوزة",
            instructorName = "مدرب",
            scheduleLabel = "الأحد 7:00 مساءً",
            durationMinutes = 45L,
            status = WorkshopStatus.UPCOMING.raw,
            active = true
        )

        val items = AcademyNotificationsEngine.buildInbox(
            diplomaProfile = null,
            myProjects = emptyList(),
            savedCodes = emptyList(),
            announcements = emptyList(),
            gamificationSummary = sampleGamification(streakDays = 0, activeToday = true),
            isTodayChallengeSolved = true,
            dueFlashcardsCount = 0,
            todayFocusMinutes = 45,
            dailyFocusTargetMinutes = 45,
            readNotificationIds = emptySet(),
            workshops = listOf(liveWs, registeredUpcoming, unregisteredUpcoming),
            registeredWorkshopIds = setOf("ws_up_reg")
        )

        assertEquals(2, items.size)
        assertTrue(items.all { it.actionTarget == NotificationActionTarget.OpenWorkshops })
        assertTrue(items.first().titleAr.contains("بدأت الآن"))
        assertTrue(items.any { it.titleAr.contains("تذكير بورشتك القادمة") })
    }
}
