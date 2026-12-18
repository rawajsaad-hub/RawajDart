package com.example.notifications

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

enum class NotificationCategory(val labelAr: String) {
    ADMIN_FEEDBACK("الإدارة والمشاريع"),
    STUDY_STREAK("الدراسة والسلسلة"),
    ANNOUNCEMENTS("الإعلانات")
}

enum class NotificationUrgency(val priorityWeight: Int) {
    HIGH(3),
    MEDIUM(2),
    NORMAL(1)
}

sealed class NotificationActionTarget {
    data object OpenDiplomaPortal : NotificationActionTarget()
    data object OpenStudentIdCard : NotificationActionTarget()
    data object OpenProjectsBoard : NotificationActionTarget()
    data object OpenSavedCodes : NotificationActionTarget()
    data object OpenDailyChallenges : NotificationActionTarget()
    data object OpenFlashcards : NotificationActionTarget()
    data object OpenStudyPlanner : NotificationActionTarget()
    data object OpenSupportCenter : NotificationActionTarget()
    data object OpenWorkshops : NotificationActionTarget()
    data class OpenLevel(val levelId: LevelId) : NotificationActionTarget()
    data object None : NotificationActionTarget()
}

data class AcademyNotificationItem(
    val id: String,
    val category: NotificationCategory,
    val urgency: NotificationUrgency,
    val badgeAr: String,
    val titleAr: String,
    val bodyAr: String,
    val actionLabelAr: String?,
    val actionTarget: NotificationActionTarget,
    val isRead: Boolean = false
)

enum class InboxFilter(val labelAr: String) {
    ALL("الكل"),
    UNREAD("غير مقروء"),
    ADMIN_FEEDBACK("الإدارة والمشاريع"),
    STUDY_STREAK("الدراسة والسلسلة"),
    ANNOUNCEMENTS("الإعلانات")
}

object AcademyNotificationsEngine {

    fun buildInbox(
        diplomaProfile: DiplomaStudent?,
        myProjects: List<StudentProject>,
        savedCodes: Collection<SavedStudentCode>,
        announcements: List<AcademyAnnouncement>,
        gamificationSummary: GamificationSummary,
        isTodayChallengeSolved: Boolean,
        dueFlashcardsCount: Int,
        todayFocusMinutes: Int,
        dailyFocusTargetMinutes: Int,
        readNotificationIds: Set<String>,
        supportTickets: List<SupportTicket> = emptyList(),
        workshops: List<AcademyWorkshop> = emptyList(),
        registeredWorkshopIds: Set<String> = emptySet()
    ): List<AcademyNotificationItem> {
        val rawItems = mutableListOf<AcademyNotificationItem>()

        // 1. Registration / Diploma Status & Admin Note
        if (diplomaProfile != null) {
            val statusFingerprint = "${diplomaProfile.statusEnum.raw}_${diplomaProfile.username}_${diplomaProfile.duplicateReason.orEmpty().hashCode()}"
            when (diplomaProfile.statusEnum) {
                ApprovalStatus.APPROVED -> {
                    rawItems += AcademyNotificationItem(
                        id = "diploma_status_$statusFingerprint",
                        category = NotificationCategory.ADMIN_FEEDBACK,
                        urgency = NotificationUrgency.HIGH,
                        badgeAr = "اعتماد رسمي",
                        titleAr = "تم اعتماد تسجيلك في دبلوم Rawaj Dart ✓",
                        bodyAr = "مرحباً ${diplomaProfile.fullName}! حسابك مفعل باسم المستخدم (${diplomaProfile.username}). يمكنك الآن استعراض بطاقتك الجامعية الموثقة وملفك الأكاديمي.",
                        actionLabelAr = if (diplomaProfile.username.isNotBlank()) "عرض بطاقة الطالب" else "فتح بوابة الدبلوم",
                        actionTarget = if (diplomaProfile.username.isNotBlank()) {
                            NotificationActionTarget.OpenStudentIdCard
                        } else {
                            NotificationActionTarget.OpenDiplomaPortal
                        }
                    )
                }
                ApprovalStatus.PENDING -> {
                    rawItems += AcademyNotificationItem(
                        id = "diploma_status_$statusFingerprint",
                        category = NotificationCategory.ADMIN_FEEDBACK,
                        urgency = NotificationUrgency.MEDIUM,
                        badgeAr = "حالة التسجيل",
                        titleAr = "طلب التحاقك بالدبلوم قيد المراجعة",
                        bodyAr = "تم استلام طلبك بنجاح وسيتم تفعيل حسابك فور مراجعة الإدارة. يمكنك متابعة دروسك وتحدياتك الآن وسيُحفظ تقدمك تلقائياً.",
                        actionLabelAr = "متابعة حالة الطلب",
                        actionTarget = NotificationActionTarget.OpenDiplomaPortal
                    )
                }
                ApprovalStatus.DUPLICATE -> {
                    val reason = diplomaProfile.duplicateReason?.takeIf { it.isNotBlank() }
                        ?: "تم رصد تسجيل سابق مطابق لبياناتك."
                    rawItems += AcademyNotificationItem(
                        id = "diploma_status_$statusFingerprint",
                        category = NotificationCategory.ADMIN_FEEDBACK,
                        urgency = NotificationUrgency.HIGH,
                        badgeAr = "تنبيه تسجيل",
                        titleAr = "تنبيه: طلب التسجيل مُصنّف كمكرر",
                        bodyAr = "$reason يرجى مراجعة بوابة الدبلوم أو التواصل مع الإدارة لتحديث بياناتك.",
                        actionLabelAr = "مراجعة بوابة الدبلوم",
                        actionTarget = NotificationActionTarget.OpenDiplomaPortal
                    )
                }
                ApprovalStatus.REJECTED -> {
                    rawItems += AcademyNotificationItem(
                        id = "diploma_status_$statusFingerprint",
                        category = NotificationCategory.ADMIN_FEEDBACK,
                        urgency = NotificationUrgency.HIGH,
                        badgeAr = "تنبيه تسجيل",
                        titleAr = "لم يتم اعتماد طلب التسجيل",
                        bodyAr = diplomaProfile.adminNote?.takeIf { it.isNotBlank() }
                            ?: "يرجى مراجعة بيانات التسجيل في بوابة الدبلوم وإعادة التقديم بالبيانات الصحيحة.",
                        actionLabelAr = "مراجعة الطلب",
                        actionTarget = NotificationActionTarget.OpenDiplomaPortal
                    )
                }
            }

            val adminNote = diplomaProfile.adminNote?.trim().orEmpty()
            if (adminNote.isNotBlank() && diplomaProfile.statusEnum != ApprovalStatus.REJECTED) {
                rawItems += AcademyNotificationItem(
                    id = "admin_profile_note_${adminNote.hashCode()}",
                    category = NotificationCategory.ADMIN_FEEDBACK,
                    urgency = NotificationUrgency.HIGH,
                    badgeAr = "رسالة الإدارة",
                    titleAr = "ملاحظة جديدة من إدارة الأكاديمية",
                    bodyAr = adminNote,
                    actionLabelAr = "فتح بوابة الدبلوم",
                    actionTarget = NotificationActionTarget.OpenDiplomaPortal
                )
            }
        }

        // 2. Project Review Feedback from Admin
        myProjects.forEach { project ->
            val feedback = project.adminFeedback?.trim().orEmpty()
            val status = project.reviewEnum
            if (status == ProjectReviewStatus.FEATURED || status == ProjectReviewStatus.NEEDS_REVISION || feedback.isNotBlank()) {
                val fingerprint = "${project.id}_${status.raw}_${feedback.hashCode()}"
                val (badge, title, urgency) = when (status) {
                    ProjectReviewStatus.FEATURED -> Triple(
                        "مشروع متميز ⭐",
                        "تم اختيار مشروعك «${project.title}» كمشروع متميز!",
                        NotificationUrgency.HIGH
                    )
                    ProjectReviewStatus.NEEDS_REVISION -> Triple(
                        "ملاحظة مراجعة",
                        "مشروعك «${project.title}» يحتاج إلى تعديل بسيط",
                        NotificationUrgency.HIGH
                    )
                    ProjectReviewStatus.SUBMITTED -> Triple(
                        "تعليق المدرب",
                        "تقييم جديد على مشروعك «${project.title}»",
                        NotificationUrgency.MEDIUM
                    )
                }
                val body = feedback.ifBlank {
                    when (status) {
                        ProjectReviewStatus.FEATURED -> "أحسنت! تميز مشروعك في التقييم الأكاديمي وأصبح ملهماً لزملائك في الدبلوم."
                        ProjectReviewStatus.NEEDS_REVISION -> "راجع ملاحظات التقييم في لوحة المشاريع وحدّث الكود لإعادة الاعتماد."
                        ProjectReviewStatus.SUBMITTED -> "توجد تحديثات جديدة على مشروعك في لوحة المشاريع."
                    }
                }
                rawItems += AcademyNotificationItem(
                    id = "project_review_$fingerprint",
                    category = NotificationCategory.ADMIN_FEEDBACK,
                    urgency = urgency,
                    badgeAr = badge,
                    titleAr = title,
                    bodyAr = body,
                    actionLabelAr = "عرض المشروع",
                    actionTarget = NotificationActionTarget.OpenProjectsBoard
                )
            }
        }

        // 3. Instructor Notes on Saved Code Solutions
        savedCodes
            .filter { it.adminNote.isNotBlank() }
            .sortedByDescending { it.updatedAtMillis }
            .take(5)
            .forEach { codeEntry ->
                rawItems += AcademyNotificationItem(
                    id = "code_note_${codeEntry.entryId}_${codeEntry.adminNote.hashCode()}",
                    category = NotificationCategory.ADMIN_FEEDBACK,
                    urgency = NotificationUrgency.MEDIUM,
                    badgeAr = "توجيه برمجي",
                    titleAr = "ملاحظة المدرب على كود «${codeEntry.titleAr.ifBlank { "حل محفوظ" }}»",
                    bodyAr = codeEntry.adminNote,
                    actionLabelAr = "فتح سجل أكوادي",
                    actionTarget = NotificationActionTarget.OpenSavedCodes
                )
            }

        // 3.5 Official Admin Replies on Student Support Tickets
        supportTickets
            .filter { !it.adminReply.isNullOrBlank() }
            .take(8)
            .forEach { ticket ->
                val replyText = ticket.adminReply?.trim().orEmpty()
                val statusLabel = if (ticket.statusEnum == SupportTicketStatus.CLOSED) "تم الحل والإغلاق" else "رد الإدارة"
                rawItems += AcademyNotificationItem(
                    id = "support_reply_${ticket.id}_${ticket.statusEnum.raw}_${replyText.hashCode()}",
                    category = NotificationCategory.ADMIN_FEEDBACK,
                    urgency = NotificationUrgency.HIGH,
                    badgeAr = statusLabel,
                    titleAr = "رد الإدارة على تذكرتك «${ticket.subject}»",
                    bodyAr = replyText,
                    actionLabelAr = "عرض رد الإدارة",
                    actionTarget = NotificationActionTarget.OpenSupportCenter
                )
            }

        // 3.6 Live Workshops & Student's Registered Upcoming Sessions
        workshops
            .filter { it.active && (it.statusEnum == WorkshopStatus.LIVE || (it.statusEnum == WorkshopStatus.UPCOMING && it.id in registeredWorkshopIds)) }
            .take(5)
            .forEach { ws ->
                val isLive = ws.statusEnum == WorkshopStatus.LIVE
                rawItems += AcademyNotificationItem(
                    id = "workshop_${ws.id}_${ws.statusEnum.raw}_${ws.scheduleLabel.hashCode()}",
                    category = NotificationCategory.ANNOUNCEMENTS,
                    urgency = if (isLive) NotificationUrgency.HIGH else NotificationUrgency.MEDIUM,
                    badgeAr = if (isLive) "مباشر الآن 🔴" else "ورشة محجوزة ✓",
                    titleAr = if (isLive) "بدأت الآن: ${ws.title}" else "تذكير بورشتك القادمة: ${ws.title}",
                    bodyAr = "المدرب: ${ws.instructorName} • الموعد: ${ws.scheduleLabel} (${ws.durationMinutes} دقيقة).",
                    actionLabelAr = if (isLive) "افتح رابط البث" else "عرض جدول الورش",
                    actionTarget = NotificationActionTarget.OpenWorkshops
                )
            }

        // 4. Smart Study & Streak Alerts
        if (gamificationSummary.effectiveStreakDays > 0 && !gamificationSummary.isActiveToday) {
            rawItems += AcademyNotificationItem(
                id = "study_streak_rescue_${gamificationSummary.effectiveStreakDays}_${gamificationSummary.lastActivityEpochDay}",
                category = NotificationCategory.STUDY_STREAK,
                urgency = NotificationUrgency.HIGH,
                badgeAr = "حماية السلسلة 🔥",
                titleAr = "سلسلتك (${gamificationSummary.effectiveStreakDays} يوم) بحاجة لنشاط اليوم",
                bodyAr = "أتمم تحدي Dart السريع أو درساً واحداً اليوم قبل منتصف الليل حتى لا تنقطع سلسلتك المتتالية.",
                actionLabelAr = "حل تحدي اليوم الآن",
                actionTarget = NotificationActionTarget.OpenDailyChallenges
            )
        }

        if (dueFlashcardsCount > 0) {
            rawItems += AcademyNotificationItem(
                id = "study_due_flashcards_$dueFlashcardsCount",
                category = NotificationCategory.STUDY_STREAK,
                urgency = if (dueFlashcardsCount >= 5) NotificationUrgency.MEDIUM else NotificationUrgency.NORMAL,
                badgeAr = "مراجعة ذكية",
                titleAr = "لديك $dueFlashcardsCount بطاقة مراجعة مستحقة اليوم",
                bodyAr = "مراجعة 3 دقائق بنظام التكرار المتباعد تضاعف تثبيت مفاهيم Dart و Flutter في الذاكرة.",
                actionLabelAr = "ابدأ مراجعة البطاقات",
                actionTarget = NotificationActionTarget.OpenFlashcards
            )
        }

        if (!isTodayChallengeSolved) {
            rawItems += AcademyNotificationItem(
                id = "study_daily_challenge_${gamificationSummary.lastActivityEpochDay}",
                category = NotificationCategory.STUDY_STREAK,
                urgency = NotificationUrgency.NORMAL,
                badgeAr = "تحدي اليوم ⚡",
                titleAr = "تحدي Rawaj Dart اليومي بانتظارك",
                bodyAr = "اختبر مهارتك في البرمجة واكسب نقاط XP إضافية لرفع ترتيبك في لوحة المتصدرين.",
                actionLabelAr = "افتح تحدي اليوم",
                actionTarget = NotificationActionTarget.OpenDailyChallenges
            )
        }

        if (dailyFocusTargetMinutes > 0 && todayFocusMinutes < dailyFocusTargetMinutes) {
            val remaining = (dailyFocusTargetMinutes - todayFocusMinutes).coerceAtLeast(1)
            rawItems += AcademyNotificationItem(
                id = "study_focus_goal_${todayFocusMinutes / 10}_$dailyFocusTargetMinutes",
                category = NotificationCategory.STUDY_STREAK,
                urgency = NotificationUrgency.NORMAL,
                badgeAr = "هدف التركيز",
                titleAr = "متبقٍ $remaining دقيقة لإتمام هدف تركيزك اليومي",
                bodyAr = "أنجزت $todayFocusMinutes من أصل $dailyFocusTargetMinutes دقيقة اليوم. شغّل مؤقت Pomodoro لإكمال خطتك.",
                actionLabelAr = "فتح مؤقت التركيز",
                actionTarget = NotificationActionTarget.OpenStudyPlanner
            )
        }

        // 5. Active Academy Announcements from Admin
        announcements
            .filter { it.active }
            .sortedBy { it.priority }
            .forEach { ann ->
                val target = when (ann.actionEnum) {
                    AnnouncementActionType.OPEN_BEGINNER -> NotificationActionTarget.OpenLevel(LevelId.BEGINNER)
                    AnnouncementActionType.OPEN_INTERMEDIATE -> NotificationActionTarget.OpenLevel(LevelId.INTERMEDIATE)
                    AnnouncementActionType.OPEN_ADVANCED -> NotificationActionTarget.OpenLevel(LevelId.ADVANCED)
                    AnnouncementActionType.OPEN_DIPLOMA -> NotificationActionTarget.OpenDiplomaPortal
                    AnnouncementActionType.OPEN_PROJECTS -> NotificationActionTarget.OpenProjectsBoard
                    AnnouncementActionType.NONE -> NotificationActionTarget.None
                }
                val actionLabel = ann.ctaLabel.ifBlank { ann.actionEnum.defaultCtaAr }.ifBlank { null }
                rawItems += AcademyNotificationItem(
                    id = "announcement_${ann.id}_${ann.title.hashCode()}_${ann.subtitle.hashCode()}",
                    category = NotificationCategory.ANNOUNCEMENTS,
                    urgency = NotificationUrgency.NORMAL,
                    badgeAr = ann.tag.ifBlank { "إعلان الأكاديمية" },
                    titleAr = ann.title,
                    bodyAr = ann.subtitle,
                    actionLabelAr = if (target != NotificationActionTarget.None) actionLabel else null,
                    actionTarget = target
                )
            }

        return rawItems
            .map { it.copy(isRead = it.id in readNotificationIds) }
            .sortedWith(
                compareBy<AcademyNotificationItem> { it.isRead }
                    .thenByDescending { it.urgency.priorityWeight }
            )
    }

    fun filterItems(items: List<AcademyNotificationItem>, filter: InboxFilter): List<AcademyNotificationItem> =
        when (filter) {
            InboxFilter.ALL -> items
            InboxFilter.UNREAD -> items.filter { !it.isRead }
            InboxFilter.ADMIN_FEEDBACK -> items.filter { it.category == NotificationCategory.ADMIN_FEEDBACK }
            InboxFilter.STUDY_STREAK -> items.filter { it.category == NotificationCategory.STUDY_STREAK }
            InboxFilter.ANNOUNCEMENTS -> items.filter { it.category == NotificationCategory.ANNOUNCEMENTS }
        }

    fun unreadCount(items: List<AcademyNotificationItem>): Int = items.count { !it.isRead }
}
