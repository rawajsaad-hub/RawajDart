package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AcademyWorkshop
import com.example.data.model.ApprovalStatus
import com.example.data.model.CloudDailyChallenge
import com.example.data.model.CloudLesson
import com.example.data.model.CloudQuizQuestion
import com.example.data.model.DiplomaStudent
import com.example.data.model.DiplomaTrackAccessConfig
import com.example.data.model.LeaderboardEntry
import com.example.data.model.ProjectComment
import com.example.data.model.SavedCodeCategory
import com.example.data.model.StudentCodeSubmission
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketCategory
import com.example.data.model.SupportTicketStatus
import com.example.data.model.WorkshopStatus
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

class RawajRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول عبر Google أولاً.")

    fun observeMyDiplomaProfile(userId: String): Flow<DiplomaStudent?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val docRef = db.collection("diploma_students").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(DiplomaStudent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitDiplomaRegistration(
        fullNameAr: String,
        fullNameEn: String,
        email: String,
        whatsapp: String,
        telegram: String,
        specialization: String,
        password: String,
        initialLessons: List<String>,
        initialProjects: List<String>,
        initialPassedQuizzes: List<String> = emptyList(),
        initialChallenges: List<String> = emptyList(),
        streakDays: Int = 0,
        lastActivityEpochDay: Long = 0L
    ): Result<com.example.data.registration.RegistrationSubmissionResult> {
        var docPath = "diploma_students/unauthenticated"
        return try {
            val uid = requireUserId()
            val cleanNameAr = fullNameAr.trim()
            val cleanNameEn = fullNameEn.trim()
            val cleanEmail = email.trim()
            val cleanWhatsapp = whatsapp.trim()
            val cleanTelegram = telegram.trim()
            val cleanSpec = specialization.trim()

            require(cleanNameAr.length in 2..100) { "الاسم الرباعي بالعربي يجب أن يكون بين حرفين و100 حرف" }
            require(cleanNameEn.length <= 100) { "الاسم بالإنجليزي يجب أن لا يتجاوز 100 حرف" }
            require(cleanEmail.length in 5..160 && cleanEmail.contains("@")) { "يرجى إدخال بريد إلكتروني صحيح" }
            require(cleanWhatsapp.length in 6..30) { "يرجى إدخال رقم واتساب فعال مع رمز البلد" }
            require(cleanTelegram.length <= 50) { "معرف التليجرام طويل جداً" }
            require(cleanSpec.length in 2..80) { "يرجى اختيار أو كتابة التخصص" }
            require(password.length >= 6) { "كلمة المرور يجب أن تكون 6 أحرف على الأقل" }

            val (hash, salt) = PasswordHasher.hashPassword(password)
            val studentDocRef = db.collection("diploma_students").document(uid)
            docPath = studentDocRef.path

            val specCode = com.example.data.registration.RegistrationEngine.getSpecializationPrefix(cleanSpec)
            val year = com.example.data.registration.RegistrationEngine.currentYear()
            val counterRef = db.collection("registration_counters").document("seq_$year")

            val keysToCheck = buildList {
                com.example.data.registration.RegistrationEngine.buildRegistryKeyId(
                    com.example.data.registration.DuplicateField.EMAIL,
                    com.example.data.registration.RegistrationEngine.normalizeEmail(cleanEmail)
                )?.let { add(com.example.data.registration.DuplicateField.EMAIL to it) }

                com.example.data.registration.RegistrationEngine.buildRegistryKeyId(
                    com.example.data.registration.DuplicateField.WHATSAPP,
                    com.example.data.registration.RegistrationEngine.normalizePhone(cleanWhatsapp)
                )?.let { add(com.example.data.registration.DuplicateField.WHATSAPP to it) }

                com.example.data.registration.RegistrationEngine.buildRegistryKeyId(
                    com.example.data.registration.DuplicateField.FULL_NAME_AR,
                    com.example.data.registration.RegistrationEngine.normalizeName(cleanNameAr)
                )?.let { add(com.example.data.registration.DuplicateField.FULL_NAME_AR to it) }

                if (cleanNameEn.isNotBlank()) {
                    com.example.data.registration.RegistrationEngine.buildRegistryKeyId(
                        com.example.data.registration.DuplicateField.FULL_NAME_EN,
                        com.example.data.registration.RegistrationEngine.normalizeName(cleanNameEn)
                    )?.let { add(com.example.data.registration.DuplicateField.FULL_NAME_EN to it) }
                }
            }.distinctBy { it.second }

            val result = db.runTransaction { tx ->
                // 1. READ PHASE: Check all uniqueness keys & annual counter before any write
                var detectedDuplicate: com.example.data.registration.DuplicateField? = null
                val unownedKeys = mutableListOf<Pair<com.example.data.registration.DuplicateField, String>>()

                for ((field, keyId) in keysToCheck) {
                    val keyRef = db.collection("registration_keys").document(keyId)
                    val snap = tx.get(keyRef)
                    if (snap.exists()) {
                        val existingOwner = snap.getString("userId")
                        if (existingOwner != uid && detectedDuplicate == null) {
                            detectedDuplicate = field
                        }
                    } else {
                        unownedKeys.add(field to keyId)
                    }
                }

                val counterSnap = tx.get(counterRef)

                // 2. WRITE PHASE
                if (detectedDuplicate != null) {
                    val duplicatePayload = mapOf(
                        "userId" to uid,
                        "fullName" to cleanNameAr,
                        "fullNameEn" to cleanNameEn,
                        "email" to cleanEmail,
                        "whatsapp" to cleanWhatsapp,
                        "telegram" to cleanTelegram,
                        "specialization" to cleanSpec,
                        "specializationCode" to specCode,
                        "username" to "",
                        "passwordHash" to hash,
                        "passwordSalt" to salt,
                        "approvalStatus" to ApprovalStatus.DUPLICATE.raw,
                        "duplicateReason" to detectedDuplicate.labelAr,
                        "completedLessons" to initialLessons.take(100),
                        "completedProjects" to initialProjects.take(20),
                        "passedLevelQuizzes" to initialPassedQuizzes.distinct().take(10),
                        "completedChallenges" to initialChallenges.distinct().take(50),
                        "streakDays" to streakDays.coerceIn(0, 10000).toLong(),
                        "lastActivityEpochDay" to lastActivityEpochDay.coerceIn(0L, 100000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(studentDocRef, duplicatePayload)
                    com.example.data.registration.RegistrationSubmissionResult(
                        isDuplicate = true,
                        duplicateField = detectedDuplicate,
                        generatedUsername = "",
                        specialization = cleanSpec,
                        fullNameAr = cleanNameAr,
                        email = cleanEmail
                    )
                } else {
                    val assignedSeq: Long
                    if (counterSnap.exists()) {
                        val currentNext = (counterSnap.get("nextSequence") as? Number)?.toLong()
                            ?: com.example.data.registration.RegistrationEngine.START_SEQUENCE.toLong()
                        assignedSeq = currentNext
                        tx.update(
                            counterRef,
                            mapOf(
                                "year" to year.toLong(),
                                "nextSequence" to (currentNext + 1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        assignedSeq = com.example.data.registration.RegistrationEngine.START_SEQUENCE.toLong()
                        tx.set(
                            counterRef,
                            mapOf(
                                "year" to year.toLong(),
                                "nextSequence" to (assignedSeq + 1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    val uniqueUsername = com.example.data.registration.RegistrationEngine.formatUniqueUsername(
                        specialization = cleanSpec,
                        sequenceNumber = assignedSeq,
                        year = year
                    )

                    for ((field, keyId) in unownedKeys) {
                        val keyRef = db.collection("registration_keys").document(keyId)
                        tx.set(
                            keyRef,
                            mapOf(
                                "userId" to uid,
                                "keyType" to field.keyPrefix,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }

                    val acceptedPayload = mapOf(
                        "userId" to uid,
                        "fullName" to cleanNameAr,
                        "fullNameEn" to cleanNameEn,
                        "email" to cleanEmail,
                        "whatsapp" to cleanWhatsapp,
                        "telegram" to cleanTelegram,
                        "specialization" to cleanSpec,
                        "specializationCode" to specCode,
                        "username" to uniqueUsername,
                        "passwordHash" to hash,
                        "passwordSalt" to salt,
                        "approvalStatus" to ApprovalStatus.PENDING.raw,
                        "completedLessons" to initialLessons.take(100),
                        "completedProjects" to initialProjects.take(20),
                        "passedLevelQuizzes" to initialPassedQuizzes.distinct().take(10),
                        "completedChallenges" to initialChallenges.distinct().take(50),
                        "streakDays" to streakDays.coerceIn(0, 10000).toLong(),
                        "lastActivityEpochDay" to lastActivityEpochDay.coerceIn(0L, 100000L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(studentDocRef, acceptedPayload)
                    com.example.data.registration.RegistrationSubmissionResult(
                        isDuplicate = false,
                        duplicateField = null,
                        generatedUsername = uniqueUsername,
                        specialization = cleanSpec,
                        fullNameAr = cleanNameAr,
                        email = cleanEmail
                    )
                }
            }.await()

            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncCurriculumProgress(
        userId: String,
        completedLessons: List<String>,
        completedProjects: List<String>,
        passedLevelQuizzes: List<String>,
        completedChallenges: List<String>,
        streakDays: Int,
        lastActivityEpochDay: Long
    ): Result<Unit> {
        var docPath = "diploma_students/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "عدم تطابق هوية المستخدم" }
            val docRef = db.collection("diploma_students").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "completedLessons" to completedLessons.distinct().take(100),
                    "completedProjects" to completedProjects.distinct().take(20),
                    "passedLevelQuizzes" to passedLevelQuizzes.distinct().take(10),
                    "completedChallenges" to completedChallenges.distinct().take(50),
                    "streakDays" to streakDays.coerceIn(0, 10000).toLong(),
                    "lastActivityEpochDay" to lastActivityEpochDay.coerceIn(0L, 100000L),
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

    fun observeMyProjects(userId: String): Flow<List<StudentProject>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "student_projects"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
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
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicProjects(currentUserId: String): Flow<List<StudentProject>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "student_projects"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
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
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProject(
        authorUsername: String,
        title: String,
        description: String,
        levelId: String,
        projectType: String,
        codeSnippet: String,
        repoUrl: String?,
        publishToPublic: Boolean
    ): Result<Unit> {
        var docPath = "student_projects"
        return try {
            val uid = requireUserId()
            require(authorUsername.trim().length in 2..40) { "اسم المؤلف غير صالح" }
            require(title.trim().length in 3..80) { "عنوان المشروع يجب أن يكون بين 3 و80 حرفاً" }
            require(description.trim().length in 10..600) { "وصف المشروع يجب أن يكون بين 10 و600 حرف" }
            require(codeSnippet.trim().length in 5..4000) { "كود Dart يجب أن يكون بين 5 و4000 حرف" }

            val cleanUrl = repoUrl?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanUrl != null) {
                require(cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
                    "رابط المستودع يجب أن يبدأ بـ https:// أو http://"
                }
            }

            val docRef = db.collection("student_projects").document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "authorUsername" to authorUsername.trim(),
                "title" to title.trim(),
                "description" to description.trim(),
                "levelId" to levelId,
                "projectType" to projectType,
                "codeSnippet" to codeSnippet.trim(),
                "visibility" to if (publishToPublic) "public" else "private",
                "reviewStatus" to "submitted",
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanUrl != null) {
                payload["repoUrl"] = cleanUrl
            }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var docPath = "student_projects/$projectId"
        return try {
            requireUserId()
            require(projectId.isNotBlank()) { "معرف المشروع غير صالح" }
            val docRef = db.collection("student_projects").document(projectId)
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

    fun observeActiveAnnouncements(currentUserId: String): Flow<List<AcademyAnnouncement>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "announcements"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AcademyAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<AcademyAnnouncement> { it.priority }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun fetchLikedProjectIds(userId: String, projectIds: List<String>): Set<String> {
        if (userId.isBlank() || projectIds.isEmpty()) return emptySet()
        val liked = mutableSetOf<String>()
        for (pid in projectIds) {
            if (pid.isBlank()) continue
            val docPath = "student_projects/$pid/likes/$userId"
            try {
                val snap = db.collection("student_projects")
                    .document(pid)
                    .collection("likes")
                    .document(userId)
                    .get()
                    .await()
                if (snap.exists()) {
                    liked.add(pid)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, docPath)
            }
        }
        return liked
    }

    suspend fun toggleProjectLike(projectId: String): Result<Boolean> {
        var docPath = "student_projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "معرف المشروع غير صالح" }
            val projectRef = db.collection("student_projects").document(projectId)
            val likeRef = projectRef.collection("likes").document(uid)
            docPath = projectRef.path

            val nowLiked = db.runTransaction { tx ->
                val projectSnap = tx.get(projectRef)
                val likeSnap = tx.get(likeRef)
                val currentLikes = (projectSnap.getLong("likesCount") ?: 0L).coerceAtLeast(0L)
                if (!likeSnap.exists()) {
                    tx.set(
                        likeRef,
                        mapOf(
                            "userId" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        projectRef,
                        mapOf(
                            "likesCount" to currentLikes + 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    true
                } else {
                    tx.delete(likeRef)
                    tx.update(
                        projectRef,
                        mapOf(
                            "likesCount" to (currentLikes - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    false
                }
            }.await()
            Result.success(nowLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeProjectComments(
        projectId: String,
        projectVisibility: String,
        projectOwnerUid: String,
        currentUserId: String
    ): Flow<List<ProjectComment>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        require(projectId.isNotBlank()) { "Project ID must not be blank" }
        val path = "student_projects/$projectId/comments"
        val baseCollection = db.collection("student_projects").document(projectId).collection("comments")
        val query = if (projectVisibility == "public") {
            baseCollection.whereEqualTo("projectVisibility", "public")
        } else {
            baseCollection.whereEqualTo("projectOwnerUid", currentUserId)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ProjectComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addProjectComment(
        project: StudentProject,
        authorName: String,
        text: String
    ): Result<Unit> {
        var docPath = "student_projects/${project.id}/comments"
        return try {
            val uid = requireUserId()
            require(project.id.isNotBlank()) { "معرف المشروع غير صالح" }
            val cleanAuthor = authorName.trim().take(40).ifBlank { "طالب_رواج" }
            val cleanText = text.trim()
            require(cleanAuthor.length in 2..40) { "اسم المعلق غير صالح" }
            require(cleanText.length in 2..400) { "التعليق يجب أن يكون بين حرفين و400 حرف" }

            val docRef = db.collection("student_projects")
                .document(project.id)
                .collection("comments")
                .document()
            docPath = docRef.path

            val payload = mapOf(
                "projectId" to project.id,
                "projectOwnerUid" to project.userId,
                "projectVisibility" to project.visibility,
                "authorUid" to uid,
                "authorName" to cleanAuthor,
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun deleteProjectComment(projectId: String, commentId: String): Result<Unit> {
        var docPath = "student_projects/$projectId/comments/$commentId"
        return try {
            requireUserId()
            require(projectId.isNotBlank() && commentId.isNotBlank()) { "معرف التعليق غير صالح" }
            val docRef = db.collection("student_projects")
                .document(projectId)
                .collection("comments")
                .document(commentId)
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

    fun observeActiveLessons(currentUserId: String): Flow<List<CloudLesson>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "curriculum_lessons"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CloudLesson> { it.orderInLevel }.thenBy { it.id })
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeActiveDailyChallenges(currentUserId: String): Flow<List<CloudDailyChallenge>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "daily_challenges"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudDailyChallenge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeActiveQuizQuestions(currentUserId: String): Flow<List<CloudQuizQuestion>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "level_quiz_questions"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudQuizQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<CloudQuizQuestion> { it.orderInLevel }.thenBy { it.id })
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyCodeSubmissions(userId: String): Flow<List<StudentCodeSubmission>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "diploma_students/$userId/code_submissions"
        emitAll(
            db.collection("diploma_students")
                .document(userId)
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
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCodeSubmission(
        entryId: String,
        category: String,
        targetId: String,
        titleAr: String,
        code: String,
        passed: Boolean,
        lastOutput: String
    ): Result<Unit> {
        var docPath = "diploma_students/unauthenticated/code_submissions/$entryId"
        return try {
            val uid = requireUserId()
            val cleanEntryId = entryId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val cleanTargetId = targetId.trim().take(100)
            val cleanTitle = titleAr.trim().take(160).ifBlank { cleanTargetId }
            val cleanCode = code.take(6000)
            val cleanOutput = lastOutput.take(1000)
            require(cleanEntryId.isNotEmpty() && cleanTargetId.isNotEmpty()) { "معرف الكود غير صالح" }
            require(cleanCode.isNotBlank()) { "الكود فارغ" }
            require(category in SavedCodeCategory.entries.map { it.raw }) { "تصنيف الكود غير صالح" }

            val docRef = db.collection("diploma_students")
                .document(uid)
                .collection("code_submissions")
                .document(cleanEntryId)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "category" to category,
                        "targetId" to cleanTargetId,
                        "titleAr" to cleanTitle,
                        "code" to cleanCode,
                        "passed" to passed,
                        "lastOutput" to cleanOutput,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "entryId" to cleanEntryId,
                        "category" to category,
                        "targetId" to cleanTargetId,
                        "titleAr" to cleanTitle,
                        "code" to cleanCode,
                        "passed" to passed,
                        "lastOutput" to cleanOutput,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCodeSubmission(entryId: String): Result<Unit> {
        var docPath = "diploma_students/unauthenticated/code_submissions/$entryId"
        return try {
            val uid = requireUserId()
            val cleanEntryId = entryId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            val docRef = db.collection("diploma_students")
                .document(uid)
                .collection("code_submissions")
                .document(cleanEntryId)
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

    fun observeLeaderboard(currentUserId: String): Flow<List<LeaderboardEntry>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "leaderboard_entries"
        emitAll(
            db.collection(path)
                .whereEqualTo("visible", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.totalXp }
                                .thenByDescending { it.streakDays }
                                .thenByDescending { it.cheersCount }
                                .thenBy { it.displayName }
                        )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyLeaderboardEntry(userId: String): Flow<LeaderboardEntry?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val docRef = db.collection("leaderboard_entries").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertMyLeaderboardEntry(
        displayName: String,
        rankTitleAr: String,
        totalXp: Int,
        streakDays: Int,
        unlockedBadgesCount: Int,
        completedLessonsCount: Int,
        completedChallengesCount: Int,
        completedProjectsCount: Int,
        approvedStudent: Boolean,
        visible: Boolean
    ): Result<Unit> {
        var docPath = "leaderboard_entries/unauthenticated"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(40).ifBlank { "طالب_رواج" }
            val safeName = if (cleanName.length < 2) "طالب_رواج" else cleanName
            val cleanRank = rankTitleAr.trim().take(40).ifBlank { "مبتدئ طموح" }
            val safeRank = if (cleanRank.length < 2) "مبتدئ طموح" else cleanRank

            val docRef = db.collection("leaderboard_entries").document(uid)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "rankTitleAr" to safeRank,
                        "totalXp" to totalXp.coerceIn(0, 50000).toLong(),
                        "streakDays" to streakDays.coerceIn(0, 10000).toLong(),
                        "unlockedBadgesCount" to unlockedBadgesCount.coerceIn(0, 20).toLong(),
                        "completedLessonsCount" to completedLessonsCount.coerceIn(0, 150).toLong(),
                        "completedChallengesCount" to completedChallengesCount.coerceIn(0, 100).toLong(),
                        "completedProjectsCount" to completedProjectsCount.coerceIn(0, 30).toLong(),
                        "approvedStudent" to approvedStudent,
                        "visible" to visible,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "rankTitleAr" to safeRank,
                        "totalXp" to totalXp.coerceIn(0, 50000).toLong(),
                        "streakDays" to streakDays.coerceIn(0, 10000).toLong(),
                        "unlockedBadgesCount" to unlockedBadgesCount.coerceIn(0, 20).toLong(),
                        "completedLessonsCount" to completedLessonsCount.coerceIn(0, 150).toLong(),
                        "completedChallengesCount" to completedChallengesCount.coerceIn(0, 100).toLong(),
                        "completedProjectsCount" to completedProjectsCount.coerceIn(0, 30).toLong(),
                        "approvedStudent" to approvedStudent,
                        "cheersCount" to 0L,
                        "visible" to visible,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchCheeredUserIds(currentUserId: String, targetUserIds: List<String>): Set<String> {
        if (currentUserId.isBlank() || targetUserIds.isEmpty()) return emptySet()
        val cheered = mutableSetOf<String>()
        for (targetUid in targetUserIds) {
            if (targetUid.isBlank() || targetUid == currentUserId) continue
            val docPath = "leaderboard_entries/$targetUid/cheers/$currentUserId"
            try {
                val snap = db.collection("leaderboard_entries")
                    .document(targetUid)
                    .collection("cheers")
                    .document(currentUserId)
                    .get()
                    .await()
                if (snap.exists()) {
                    cheered.add(targetUid)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, docPath)
            }
        }
        return cheered
    }

    suspend fun togglePeerCheer(targetUserId: String): Result<Boolean> {
        var docPath = "leaderboard_entries/$targetUserId"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank() && targetUserId != uid) { "لا يمكنك تشجيع نفسك" }
            val entryRef = db.collection("leaderboard_entries").document(targetUserId)
            val cheerRef = entryRef.collection("cheers").document(uid)
            docPath = entryRef.path

            val nowCheered = db.runTransaction { tx ->
                val entrySnap = tx.get(entryRef)
                val cheerSnap = tx.get(cheerRef)
                val currentCheers = (entrySnap.getLong("cheersCount") ?: 0L).coerceAtLeast(0L)
                if (!cheerSnap.exists()) {
                    tx.set(
                        cheerRef,
                        mapOf(
                            "userId" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        entryRef,
                        mapOf(
                            "cheersCount" to currentCheers + 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    true
                } else {
                    tx.delete(cheerRef)
                    tx.update(
                        entryRef,
                        mapOf(
                            "cheersCount" to (currentCheers - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    false
                }
            }.await()
            Result.success(nowCheered)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMySupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val path = "support_tickets"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createSupportTicket(
        studentName: String,
        studentUsername: String,
        category: SupportTicketCategory,
        subject: String,
        message: String
    ): Result<String> {
        var docPath = "support_tickets/new"
        return try {
            val uid = requireUserId()
            val cleanName = studentName.trim().ifBlank { "طالب Rawaj Dart" }.take(100)
            val cleanUsername = studentUsername.trim().take(40)
            val cleanSubject = subject.trim()
            val cleanMessage = message.trim()

            require(cleanName.length in 2..100) { "اسم الطالب غير صالح" }
            require(cleanSubject.length in 3..120) { "عنوان الطلب يجب أن يكون بين 3 و120 حرفاً" }
            require(cleanMessage.length in 10..1500) { "تفاصيل الطلب يجب أن تكون بين 10 و1500 حرف" }

            val docRef = db.collection("support_tickets").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "studentName" to cleanName,
                "studentUsername" to cleanUsername,
                "category" to category.raw,
                "subject" to cleanSubject,
                "message" to cleanMessage,
                "status" to SupportTicketStatus.OPEN.raw,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStudentTicketFollowUp(
        ticketId: String,
        followUp: String
    ): Result<Unit> {
        var docPath = "support_tickets/$ticketId"
        return try {
            val uid = requireUserId()
            check(uid.isNotBlank())
            require(ticketId.isNotBlank()) { "معرف التذكرة غير صالح" }
            val cleanFollowUp = followUp.trim()
            require(cleanFollowUp.length in 3..1000) { "نص المتابعة يجب أن يكون بين 3 و1000 حرف" }

            val docRef = db.collection("support_tickets").document(ticketId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "studentFollowUp" to cleanFollowUp,
                    "status" to SupportTicketStatus.OPEN.raw,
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

    suspend fun closeMySupportTicket(ticketId: String): Result<Unit> {
        var docPath = "support_tickets/$ticketId"
        return try {
            val uid = requireUserId()
            check(uid.isNotBlank())
            require(ticketId.isNotBlank()) { "معرف التذكرة غير صالح" }
            val docRef = db.collection("support_tickets").document(ticketId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to SupportTicketStatus.CLOSED.raw,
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

    fun observeActiveWorkshops(currentUserId: String): Flow<List<AcademyWorkshop>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "academy_workshops"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AcademyWorkshop::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun fetchRegisteredWorkshopIds(
        currentUserId: String,
        workshopIds: List<String>
    ): Set<String> {
        if (currentUserId.isBlank() || workshopIds.isEmpty()) return emptySet()
        val registered = mutableSetOf<String>()
        for (workshopId in workshopIds) {
            if (workshopId.isBlank()) continue
            val docPath = "academy_workshops/$workshopId/registrations/$currentUserId"
            try {
                val snap = db.collection("academy_workshops")
                    .document(workshopId)
                    .collection("registrations")
                    .document(currentUserId)
                    .get()
                    .await()
                if (snap.exists()) {
                    registered.add(workshopId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, docPath)
            }
        }
        return registered
    }

    suspend fun toggleWorkshopRsvp(
        workshopId: String,
        studentName: String,
        studentUsername: String
    ): Result<Boolean> {
        var docPath = "academy_workshops/$workshopId"
        return try {
            val uid = requireUserId()
            require(workshopId.isNotBlank()) { "معرف الورشة غير صالح" }
            val cleanName = studentName.trim().ifBlank { "طالب Rawaj Dart" }.take(100)
            val safeName = if (cleanName.length < 2) "طالب Rawaj Dart" else cleanName
            val cleanUsername = studentUsername.trim().take(40)

            val workshopRef = db.collection("academy_workshops").document(workshopId)
            val regRef = workshopRef.collection("registrations").document(uid)
            docPath = workshopRef.path

            val nowRegistered = db.runTransaction { tx ->
                val wsSnap = tx.get(workshopRef)
                val regSnap = tx.get(regRef)
                val currentAttendees = (wsSnap.getLong("attendeesCount") ?: 0L).coerceAtLeast(0L)
                val maxSeats = (wsSnap.getLong("maxSeats") ?: 50L).coerceAtLeast(1L)
                if (!regSnap.exists()) {
                    if (currentAttendees >= maxSeats) {
                        throw IllegalStateException("اكتملت المقاعد المتاحة لهذه الورشة حالياً.")
                    }
                    tx.set(
                        regRef,
                        mapOf(
                            "userId" to uid,
                            "studentName" to safeName,
                            "studentUsername" to cleanUsername,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        workshopRef,
                        mapOf(
                            "attendeesCount" to currentAttendees + 1L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    true
                } else {
                    tx.delete(regRef)
                    tx.update(
                        workshopRef,
                        mapOf(
                            "attendeesCount" to (currentAttendees - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    false
                }
            }.await()
            Result.success(nowRegistered)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun isCurrentUserAuthorizedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.isEmailVerified && user.email == AdminRepository.BOOTSTRAPPED_ADMIN_EMAIL) {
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

    fun observeUnrestrictedTrackIds(currentUserId: String): Flow<Set<String>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "track_access_configs"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DiplomaTrackAccessConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .filter { it.unrestricted }
                        .map { it.trackId.ifBlank { it.id } }
                        .filter { it.isNotBlank() }
                        .toSet()
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setTrackUnrestricted(
        trackId: String,
        unrestricted: Boolean
    ): Result<Boolean> {
        val allowedTrackIds = setOf("dart", "flutter", "html", "css", "javascript", "kotlin")
        val cleanTrackId = trackId.trim().lowercase()
        var docPath = "track_access_configs/$cleanTrackId"
        return try {
            val uid = requireUserId()
            require(cleanTrackId in allowedTrackIds) { "معرف المسار غير صالح" }
            val docRef = db.collection("track_access_configs").document(cleanTrackId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "trackId" to cleanTrackId,
                        "unrestricted" to unrestricted,
                        "updatedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "unrestricted" to unrestricted,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(unrestricted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
