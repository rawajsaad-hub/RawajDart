package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.curriculum.DeepDiveSection
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AcademyWorkshop
import com.example.data.model.AnnouncementActionType
import com.example.data.model.ApprovalStatus
import com.example.data.model.CloudDailyChallenge
import com.example.data.model.CloudLesson
import com.example.data.model.CloudQuizQuestion
import com.example.data.model.DiplomaStudent
import com.example.data.model.ProjectReviewStatus
import com.example.data.model.StudentCodeSubmission
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketStatus
import com.example.data.model.WorkshopRegistration
import com.example.data.model.WorkshopStatus
import com.example.data.model.WorkshopTrack
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "saad@yem-acad.org"
    }

    suspend fun isCurrentUserAuthorizedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.isEmailVerified && user.email == BOOTSTRAPPED_ADMIN_EMAIL) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    fun observeAllDiplomaStudents(adminUid: String): Flow<List<DiplomaStudent>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "diploma_students"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DiplomaStudent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllStudentProjects(adminUid: String): Flow<List<StudentProject>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "student_projects"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateStudentApproval(
        studentUid: String,
        status: ApprovalStatus,
        adminNote: String?
    ): Result<Unit> {
        var docPath = "diploma_students/$studentUid"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(studentUid.isNotBlank()) { "معرف الطالب غير صالح" }
            val docRef = db.collection("diploma_students").document(studentUid)
            docPath = docRef.path
            val cleanNote = adminNote?.trim()?.take(300)
            val year = com.example.data.registration.RegistrationEngine.currentYear()
            val counterRef = db.collection("registration_counters").document("seq_$year")

            db.runTransaction { tx ->
                val studentSnap = tx.get(docRef)
                val existingUsername = studentSnap.getString("username").orEmpty().trim()
                val existingSpec = studentSnap.getString("specialization").orEmpty().trim()
                val needsUsername = status == ApprovalStatus.APPROVED && existingUsername.length < 3

                val counterSnap = if (needsUsername) tx.get(counterRef) else null

                val payload = mutableMapOf<String, Any>(
                    "approvalStatus" to status.raw,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!cleanNote.isNullOrEmpty()) {
                    payload["adminNote"] = cleanNote
                }
                if (needsUsername) {
                    val assignedSeq = if (counterSnap != null && counterSnap.exists()) {
                        val nextSeq = (counterSnap.get("nextSequence") as? Number)?.toLong()
                            ?: com.example.data.registration.RegistrationEngine.START_SEQUENCE.toLong()
                        tx.update(
                            counterRef,
                            mapOf(
                                "year" to year.toLong(),
                                "nextSequence" to (nextSeq + 1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        nextSeq
                    } else {
                        val firstSeq = com.example.data.registration.RegistrationEngine.START_SEQUENCE.toLong()
                        tx.set(
                            counterRef,
                            mapOf(
                                "year" to year.toLong(),
                                "nextSequence" to (firstSeq + 1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        firstSeq
                    }
                    payload["username"] = com.example.data.registration.RegistrationEngine.formatUniqueUsername(
                        specialization = existingSpec,
                        sequenceNumber = assignedSeq,
                        year = year
                    )
                }
                tx.update(docRef, payload)
            }.await()
            try {
                val lbRef = db.collection("leaderboard_entries").document(studentUid)
                if (lbRef.get().await().exists()) {
                    lbRef.update(
                        mapOf(
                            "approvedStudent" to (status == ApprovalStatus.APPROVED),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Leaderboard entry may not exist or belong to a student who opted out.
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewStudentProject(
        projectId: String,
        reviewStatus: ProjectReviewStatus,
        visibility: String,
        adminFeedback: String?
    ): Result<Unit> {
        var docPath = "student_projects/$projectId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(projectId.isNotBlank()) { "معرف المشروع غير صالح" }
            require(visibility in listOf("public", "private")) { "حالة الظهور غير صالحة" }

            val docRef = db.collection("student_projects").document(projectId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "reviewStatus" to reviewStatus.raw,
                "visibility" to visibility,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanFeedback = adminFeedback?.trim()?.take(400)
            if (!cleanFeedback.isNullOrEmpty()) {
                payload["adminFeedback"] = cleanFeedback
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllAnnouncements(adminUid: String): Flow<List<AcademyAnnouncement>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "announcements"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AcademyAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<AcademyAnnouncement> { !it.active }
                                .thenBy { it.priority }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createAnnouncement(
        tag: String,
        title: String,
        subtitle: String,
        ctaLabel: String,
        actionType: AnnouncementActionType,
        active: Boolean,
        priority: Int
    ): Result<Unit> {
        var docPath = "announcements"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            val cleanTag = tag.trim()
            val cleanTitle = title.trim()
            val cleanSubtitle = subtitle.trim()
            val cleanCta = ctaLabel.trim()
            require(cleanTag.length in 2..30) { "وسم الإعلان يجب أن يكون بين حرفين و30 حرفاً" }
            require(cleanTitle.length in 3..90) { "عنوان الإعلان يجب أن يكون بين 3 و90 حرفاً" }
            require(cleanSubtitle.length in 5..240) { "تفاصيل الإعلان يجب أن تكون بين 5 و240 حرفاً" }
            require(cleanCta.length <= 32) { "نص الزر يجب ألا يتجاوز 32 حرفاً" }
            require(priority in 1..100) { "الأولوية يجب أن تكون بين 1 و100" }

            val docRef = db.collection("announcements").document()
            docPath = docRef.path
            val payload = mapOf(
                "createdBy" to uid,
                "tag" to cleanTag,
                "title" to cleanTitle,
                "subtitle" to cleanSubtitle,
                "ctaLabel" to cleanCta,
                "actionType" to actionType.raw,
                "active" to active,
                "priority" to priority.toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateAnnouncement(
        announcementId: String,
        tag: String,
        title: String,
        subtitle: String,
        ctaLabel: String,
        actionType: AnnouncementActionType,
        active: Boolean,
        priority: Int
    ): Result<Unit> {
        var docPath = "announcements/$announcementId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(announcementId.isNotBlank()) { "معرف الإعلان غير صالح" }
            val cleanTag = tag.trim()
            val cleanTitle = title.trim()
            val cleanSubtitle = subtitle.trim()
            val cleanCta = ctaLabel.trim()
            require(cleanTag.length in 2..30) { "وسم الإعلان يجب أن يكون بين حرفين و30 حرفاً" }
            require(cleanTitle.length in 3..90) { "عنوان الإعلان يجب أن يكون بين 3 و90 حرفاً" }
            require(cleanSubtitle.length in 5..240) { "تفاصيل الإعلان يجب أن تكون بين 5 و240 حرفاً" }
            require(cleanCta.length <= 32) { "نص الزر يجب ألا يتجاوز 32 حرفاً" }
            require(priority in 1..100) { "الأولوية يجب أن تكون بين 1 و100" }

            val docRef = db.collection("announcements").document(announcementId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "tag" to cleanTag,
                    "title" to cleanTitle,
                    "subtitle" to cleanSubtitle,
                    "ctaLabel" to cleanCta,
                    "actionType" to actionType.raw,
                    "active" to active,
                    "priority" to priority.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        var docPath = "announcements/$announcementId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(announcementId.isNotBlank()) { "معرف الإعلان غير صالح" }
            val docRef = db.collection("announcements").document(announcementId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllLessons(adminUid: String): Flow<List<CloudLesson>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "curriculum_lessons"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CloudLesson> { it.levelId }.thenBy { it.orderInLevel }.thenBy { it.id })
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertLesson(
        lessonId: String?,
        sourceType: String,
        levelId: String,
        orderInLevel: Int,
        title: String,
        subtitle: String,
        durationMinutes: Int,
        coreConcept: String,
        deepDiveSections: List<DeepDiveSection>,
        codeExample: String,
        expectedOutput: String,
        quizQuestion: String,
        quizOptions: List<String>,
        quizCorrectIndex: Int,
        quizExplanationAr: String,
        active: Boolean,
        videoUrl: String = ""
    ): Result<Unit> {
        var docPath = "curriculum_lessons"
        var op = OperationType.CREATE
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(levelId in listOf("beginner", "intermediate", "advanced")) { "المستوى غير صالح" }
            require(orderInLevel in 1..100) { "ترتيب الدرس يجب أن يكون بين 1 و100" }
            val cleanTitle = title.trim()
            val cleanSubtitle = subtitle.trim()
            val cleanConcept = coreConcept.trim()
            val cleanCode = codeExample.trim()
            val cleanOutput = expectedOutput.trim()
            val cleanQuestion = quizQuestion.trim()
            val cleanExplanation = quizExplanationAr.trim()
            val cleanVideoUrl = com.example.data.curriculum.YouTubeLinkHelper.normalizeYouTubeUrl(videoUrl)

            require(cleanTitle.length in 3..120) { "عنوان الدرس يجب أن يكون بين 3 و120 حرفاً" }
            require(cleanSubtitle.length in 3..240) { "الوصف المختصر يجب أن يكون بين 3 و240 حرفاً" }
            require(durationMinutes in 1..240) { "المدة بالدقائق يجب أن تكون بين 1 و240" }
            require(cleanConcept.length in 10..2000) { "الفكرة الجوهرية يجب أن تكون بين 10 و2000 حرف" }
            require(cleanCode.length in 5..5000) { "كود Dart يجب أن يكون بين 5 و5000 حرف" }
            require(cleanOutput.length <= 2000) { "المخرجات المتوقعة طويلة جداً" }
            require(cleanQuestion.length in 5..300) { "سؤال الاختبار يجب أن يكون بين 5 و300 حرف" }
            require(cleanExplanation.length in 5..500) { "شرح إجابة الاختبار يجب أن يكون بين 5 و500 حرف" }
            require(sourceType in listOf("builtin_override", "custom")) { "مصدر الدرس غير صالح" }
            if (cleanVideoUrl.isNotEmpty()) {
                require(com.example.data.curriculum.YouTubeLinkHelper.isValidYouTubeUrl(cleanVideoUrl)) {
                    "رابط الفيديو يجب أن يكون رابط يوتيوب صحيحاً (youtube.com أو youtu.be)"
                }
            }

            val cleanSections = deepDiveSections
                .map {
                    mapOf(
                        "title" to it.title.trim().take(120),
                        "explanation" to it.explanation.trim().take(1500),
                        "tip" to it.tip.trim().take(400)
                    )
                }
                .filter { it["title"]!!.length >= 2 && it["explanation"]!!.length >= 5 }
                .take(10)
            require(cleanSections.isNotEmpty()) { "أضف قسماً واحداً على الأقل من الشرح العميق (عنوان وشرح)" }

            val cleanOptions = quizOptions.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
            require(cleanOptions.size in 2..6) { "يجب إدخال خيارين على الأقل (وحتى 6 خيارات) لسؤال الاختبار" }
            require(quizCorrectIndex in cleanOptions.indices) { "مؤشر الإجابة الصحيحة خارج نطاق الخيارات" }

            val targetRef = if (lessonId.isNullOrBlank()) {
                db.collection("curriculum_lessons").document()
            } else {
                db.collection("curriculum_lessons").document(lessonId)
            }
            docPath = targetRef.path
            val alreadyExists = if (!lessonId.isNullOrBlank()) {
                targetRef.get().await().exists()
            } else false

            if (alreadyExists) {
                op = OperationType.UPDATE
                targetRef.update(
                    mapOf(
                        "levelId" to levelId,
                        "orderInLevel" to orderInLevel.toLong(),
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "durationMinutes" to durationMinutes.toLong(),
                        "coreConcept" to cleanConcept,
                        "deepDiveSections" to cleanSections,
                        "codeExample" to cleanCode,
                        "expectedOutput" to cleanOutput,
                        "quizQuestion" to cleanQuestion,
                        "quizOptions" to cleanOptions,
                        "quizCorrectIndex" to quizCorrectIndex.toLong(),
                        "quizExplanationAr" to cleanExplanation,
                        "videoUrl" to cleanVideoUrl,
                        "sourceType" to sourceType,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                op = OperationType.CREATE
                targetRef.set(
                    mapOf(
                        "createdBy" to uid,
                        "levelId" to levelId,
                        "orderInLevel" to orderInLevel.toLong(),
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "durationMinutes" to durationMinutes.toLong(),
                        "coreConcept" to cleanConcept,
                        "deepDiveSections" to cleanSections,
                        "codeExample" to cleanCode,
                        "expectedOutput" to cleanOutput,
                        "quizQuestion" to cleanQuestion,
                        "quizOptions" to cleanOptions,
                        "quizCorrectIndex" to quizCorrectIndex.toLong(),
                        "quizExplanationAr" to cleanExplanation,
                        "videoUrl" to cleanVideoUrl,
                        "sourceType" to sourceType,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudLesson(lessonId: String): Result<Unit> {
        var docPath = "curriculum_lessons/$lessonId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(lessonId.isNotBlank()) { "معرف الدرس غير صالح" }
            val docRef = db.collection("curriculum_lessons").document(lessonId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeStudentCodeSubmissions(studentUid: String): Flow<List<StudentCodeSubmission>> = flow {
        require(studentUid.isNotBlank()) { "معرف الطالب مطلوب" }
        val path = "diploma_students/$studentUid/code_submissions"
        emitAll(
            db.collection("diploma_students")
                .document(studentUid)
                .collection("code_submissions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        StudentCodeSubmission::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCodeSubmissionFeedback(
        studentUid: String,
        entryId: String,
        adminNote: String
    ): Result<Unit> {
        var docPath = "diploma_students/$studentUid/code_submissions/$entryId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(studentUid.isNotBlank() && entryId.isNotBlank()) { "معرف السجل غير صالح" }
            val cleanNote = adminNote.trim().take(400)
            require(cleanNote.length >= 2) { "يرجى كتابة ملاحظة من حرفين على الأقل" }

            val docRef = db.collection("diploma_students")
                .document(studentUid)
                .collection("code_submissions")
                .document(entryId)
            docPath = docRef.path

            docRef.update(
                mapOf(
                    "adminNote" to cleanNote,
                    "reviewedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllDailyChallenges(adminUid: String): Flow<List<CloudDailyChallenge>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "daily_challenges"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudDailyChallenge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CloudDailyChallenge> { it.levelId }.thenBy { it.id })
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertDailyChallenge(
        challengeId: String?,
        sourceType: String,
        titleAr: String,
        levelId: String,
        difficultyAr: String,
        xpReward: Int,
        promptAr: String,
        codeSnippet: String,
        hintAr: String,
        explanationAr: String,
        active: Boolean
    ): Result<Unit> {
        var docPath = "daily_challenges"
        var op = OperationType.CREATE
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            val cleanTitle = titleAr.trim()
            val cleanPrompt = promptAr.trim()
            val cleanCode = codeSnippet.trim()
            val cleanHint = hintAr.trim()
            val cleanExplanation = explanationAr.trim()

            require(cleanTitle.length in 3..100) { "عنوان التحدي يجب أن يكون بين 3 و100 حرف" }
            require(levelId in listOf("beginner", "intermediate", "advanced")) { "المستوى غير صالح" }
            require(difficultyAr in listOf("سهل", "متوسط", "متقدم")) { "مستوى الصعوبة غير صالح" }
            require(xpReward in 10..300) { "نقاط XP يجب أن تكون بين 10 و300" }
            require(cleanPrompt.length in 5..400) { "نص المهمة يجب أن يكون بين 5 و400 حرف" }
            require(cleanCode.length <= 3000) { "الكود الابتدائي طويل جداً (الحد الأقصى 3000 حرف)" }
            require(cleanHint.length in 3..400) { "التلميح يجب أن يكون بين 3 و400 حرف" }
            require(cleanExplanation.length in 5..500) { "الشرح يجب أن يكون بين 5 و500 حرف" }
            require(sourceType in listOf("builtin_override", "custom")) { "مصدر التحدي غير صالح" }

            val targetRef = if (challengeId.isNullOrBlank()) {
                db.collection("daily_challenges").document()
            } else {
                db.collection("daily_challenges").document(challengeId)
            }
            docPath = targetRef.path
            val alreadyExists = if (!challengeId.isNullOrBlank()) {
                targetRef.get().await().exists()
            } else false

            if (alreadyExists) {
                op = OperationType.UPDATE
                targetRef.update(
                    mapOf(
                        "titleAr" to cleanTitle,
                        "levelId" to levelId,
                        "difficultyAr" to difficultyAr,
                        "xpReward" to xpReward.toLong(),
                        "promptAr" to cleanPrompt,
                        "codeSnippet" to cleanCode,
                        "hintAr" to cleanHint,
                        "explanationAr" to cleanExplanation,
                        "sourceType" to sourceType,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                op = OperationType.CREATE
                targetRef.set(
                    mapOf(
                        "createdBy" to uid,
                        "titleAr" to cleanTitle,
                        "levelId" to levelId,
                        "difficultyAr" to difficultyAr,
                        "xpReward" to xpReward.toLong(),
                        "promptAr" to cleanPrompt,
                        "codeSnippet" to cleanCode,
                        "hintAr" to cleanHint,
                        "explanationAr" to cleanExplanation,
                        "sourceType" to sourceType,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDailyChallenge(challengeId: String): Result<Unit> {
        var docPath = "daily_challenges/$challengeId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(challengeId.isNotBlank()) { "معرف التحدي غير صالح" }
            val docRef = db.collection("daily_challenges").document(challengeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllQuizQuestions(adminUid: String): Flow<List<CloudQuizQuestion>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "level_quiz_questions"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudQuizQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CloudQuizQuestion> { it.levelId }.thenBy { it.orderInLevel }.thenBy { it.id })
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertQuizQuestion(
        questionId: String?,
        sourceType: String,
        levelId: String,
        orderInLevel: Int,
        questionAr: String,
        codeSnippet: String,
        explanationAr: String,
        active: Boolean
    ): Result<Unit> {
        var docPath = "level_quiz_questions"
        var op = OperationType.CREATE
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            val cleanQuestion = questionAr.trim()
            val cleanCode = codeSnippet.trim()
            val cleanExplanation = explanationAr.trim()

            require(levelId in listOf("beginner", "intermediate", "advanced")) { "المستوى غير صالح" }
            require(orderInLevel in 1..50) { "ترتيب المهمة يجب أن يكون بين 1 و50" }
            require(cleanQuestion.length in 5..400) { "وصف المهمة يجب أن يكون بين 5 و400 حرف" }
            require(cleanCode.length <= 3000) { "الكود الابتدائي طويل جداً (الحد الأقصى 3000 حرف)" }
            require(cleanExplanation.length in 5..500) { "التلميح والشرح يجب أن يكون بين 5 و500 حرف" }
            require(sourceType in listOf("builtin_override", "custom")) { "مصدر المهمة غير صالح" }

            val targetRef = if (questionId.isNullOrBlank()) {
                db.collection("level_quiz_questions").document()
            } else {
                db.collection("level_quiz_questions").document(questionId)
            }
            docPath = targetRef.path
            val alreadyExists = if (!questionId.isNullOrBlank()) {
                targetRef.get().await().exists()
            } else false

            if (alreadyExists) {
                op = OperationType.UPDATE
                targetRef.update(
                    mapOf(
                        "levelId" to levelId,
                        "orderInLevel" to orderInLevel.toLong(),
                        "questionAr" to cleanQuestion,
                        "codeSnippet" to cleanCode,
                        "explanationAr" to cleanExplanation,
                        "sourceType" to sourceType,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                op = OperationType.CREATE
                targetRef.set(
                    mapOf(
                        "createdBy" to uid,
                        "levelId" to levelId,
                        "orderInLevel" to orderInLevel.toLong(),
                        "questionAr" to cleanQuestion,
                        "codeSnippet" to cleanCode,
                        "explanationAr" to cleanExplanation,
                        "sourceType" to sourceType,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteQuizQuestion(questionId: String): Result<Unit> {
        var docPath = "level_quiz_questions/$questionId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(questionId.isNotBlank()) { "معرف المهمة غير صالح" }
            val docRef = db.collection("level_quiz_questions").document(questionId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllSupportTickets(adminUid: String): Flow<List<SupportTicket>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "support_tickets"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<SupportTicket> { it.statusEnum != SupportTicketStatus.OPEN }
                                .thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun replyToSupportTicket(
        ticketId: String,
        replyText: String,
        status: SupportTicketStatus
    ): Result<Unit> {
        var docPath = "support_tickets/$ticketId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(ticketId.isNotBlank()) { "معرف التذكرة غير صالح" }
            val cleanReply = replyText.trim()
            require(cleanReply.length in 3..1500) { "نص الرد يجب أن يكون بين 3 و1500 حرف" }

            val docRef = db.collection("support_tickets").document(ticketId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.raw,
                    "adminReply" to cleanReply,
                    "repliedBy" to uid,
                    "repliedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSupportTicket(ticketId: String): Result<Unit> {
        var docPath = "support_tickets/$ticketId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(ticketId.isNotBlank()) { "معرف التذكرة غير صالح" }
            val docRef = db.collection("support_tickets").document(ticketId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeAllWorkshops(adminUid: String): Flow<List<AcademyWorkshop>> = flow {
        require(adminUid.isNotBlank()) { "Admin UID required" }
        val path = "academy_workshops"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AcademyWorkshop::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<AcademyWorkshop> {
                                when (it.statusEnum) {
                                    WorkshopStatus.LIVE -> 0
                                    WorkshopStatus.UPCOMING -> 1
                                    WorkshopStatus.COMPLETED -> 2
                                }
                            }.thenByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == adminUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertWorkshop(
        workshopId: String?,
        title: String,
        description: String,
        instructorName: String,
        track: WorkshopTrack,
        scheduleLabel: String,
        durationMinutes: Int,
        maxSeats: Int,
        meetingUrl: String,
        status: WorkshopStatus,
        active: Boolean
    ): Result<Unit> {
        var docPath = "academy_workshops"
        var op = OperationType.CREATE
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())

            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanInstructor = instructorName.trim()
            val cleanSchedule = scheduleLabel.trim()
            val cleanUrl = meetingUrl.trim()

            require(cleanTitle.length in 4..120) { "عنوان الورشة يجب أن يكون بين 4 و120 حرفاً" }
            require(cleanDesc.length in 10..1000) { "وصف الورشة يجب أن يكون بين 10 و1000 حرف" }
            require(cleanInstructor.length in 2..80) { "اسم المدرب يجب أن يكون بين حرفين و80 حرفاً" }
            require(cleanSchedule.length in 3..80) { "موعد الورشة يجب أن يكون بين 3 و80 حرفاً" }
            require(durationMinutes in 15..300) { "المدة يجب أن تكون بين 15 و300 دقيقة" }
            require(maxSeats in 5..500) { "عدد المقاعد يجب أن يكون بين 5 و500 مقعد" }
            require(cleanUrl.length <= 300) { "رابط الجلسة طويل جداً" }
            require(cleanUrl.isEmpty() || cleanUrl.startsWith("https://")) {
                "رابط الجلسة يجب أن يبدأ بـ https:// أو يُترك فارغاً"
            }

            if (workshopId.isNullOrBlank()) {
                op = OperationType.CREATE
                val docRef = db.collection("academy_workshops").document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "createdBy" to uid,
                        "title" to cleanTitle,
                        "description" to cleanDesc,
                        "instructorName" to cleanInstructor,
                        "track" to track.raw,
                        "scheduleLabel" to cleanSchedule,
                        "durationMinutes" to durationMinutes.toLong(),
                        "maxSeats" to maxSeats.toLong(),
                        "attendeesCount" to 0L,
                        "meetingUrl" to cleanUrl,
                        "status" to status.raw,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                op = OperationType.UPDATE
                val docRef = db.collection("academy_workshops").document(workshopId)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "description" to cleanDesc,
                        "instructorName" to cleanInstructor,
                        "track" to track.raw,
                        "scheduleLabel" to cleanSchedule,
                        "durationMinutes" to durationMinutes.toLong(),
                        "maxSeats" to maxSeats.toLong(),
                        "meetingUrl" to cleanUrl,
                        "status" to status.raw,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkshop(workshopId: String): Result<Unit> {
        var docPath = "academy_workshops/$workshopId"
        return try {
            val uid = auth.currentUser?.uid ?: error("يجب تسجيل الدخول كإدارة أولاً")
            check(uid.isNotBlank())
            require(workshopId.isNotBlank()) { "معرف الورشة غير صالح" }
            val docRef = db.collection("academy_workshops").document(workshopId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeWorkshopRegistrations(workshopId: String): Flow<List<WorkshopRegistration>> = flow {
        require(workshopId.isNotBlank()) { "Workshop ID required" }
        val path = "academy_workshops/$workshopId/registrations"
        emitAll(
            db.collection("academy_workshops")
                .document(workshopId)
                .collection("registrations")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkshopRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }
}
