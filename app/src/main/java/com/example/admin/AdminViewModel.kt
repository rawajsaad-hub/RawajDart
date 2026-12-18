package com.example.admin

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumMerger
import com.example.data.curriculum.DailyChallenge
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DeepDiveSection
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.LevelQuizQuestion
import com.example.data.firebase.AdminRepository
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AcademyWorkshop
import com.example.data.model.AnnouncementActionType
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.model.ProjectReviewStatus
import com.example.data.model.StudentCodeSubmission
import com.example.data.model.StudentProject
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketStatus
import com.example.data.model.UiState
import com.example.data.model.WorkshopRegistration
import com.example.data.model.WorkshopStatus
import com.example.data.model.WorkshopTrack
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminLessonItem(
    val lesson: DartLesson,
    val isBuiltin: Boolean,
    val hasCloudOverride: Boolean,
    val cloudActive: Boolean,
    val cloudUpdatedAt: Timestamp?
)

data class AdminChallengeItem(
    val challenge: DailyChallenge,
    val isBuiltin: Boolean,
    val hasCloudOverride: Boolean,
    val cloudActive: Boolean,
    val cloudUpdatedAt: Timestamp?
)

data class AdminQuizQuestionItem(
    val question: LevelQuizQuestion,
    val levelId: LevelId,
    val orderInLevel: Int,
    val isBuiltin: Boolean,
    val hasCloudOverride: Boolean,
    val cloudActive: Boolean,
    val cloudUpdatedAt: Timestamp?
)

sealed interface AdminAccessState {
    data object Checking : AdminAccessState
    data object Authorized : AdminAccessState
    data class Denied(val email: String?, val uid: String) : AdminAccessState
}

class AdminViewModel(
    private val repository: AdminRepository,
    val adminUid: String
) : ViewModel() {

    private val _accessState = MutableStateFlow<AdminAccessState>(AdminAccessState.Checking)
    val accessState: StateFlow<AdminAccessState> = _accessState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _actionLoading = MutableStateFlow(false)
    val actionLoading: StateFlow<Boolean> = _actionLoading.asStateFlow()

    val studentsState: StateFlow<UiState<List<DiplomaStudent>>> =
        repository.observeAllDiplomaStudents(adminUid)
            .map<List<DiplomaStudent>, UiState<List<DiplomaStudent>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin students stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل قائمة الطلاب"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val projectsState: StateFlow<UiState<List<StudentProject>>> =
        repository.observeAllStudentProjects(adminUid)
            .map<List<StudentProject>, UiState<List<StudentProject>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin projects stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل قائمة المشاريع"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val announcementsState: StateFlow<UiState<List<AcademyAnnouncement>>> =
        repository.observeAllAnnouncements(adminUid)
            .map<List<AcademyAnnouncement>, UiState<List<AcademyAnnouncement>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin announcements stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل الإعلانات"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val supportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeAllSupportTickets(adminUid)
            .map<List<SupportTicket>, UiState<List<SupportTicket>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin support tickets stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل تذاكر الدعم"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val workshopsState: StateFlow<UiState<List<AcademyWorkshop>>> =
        repository.observeAllWorkshops(adminUid)
            .map<List<AcademyWorkshop>, UiState<List<AcademyWorkshop>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin workshops stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل الورش المباشرة"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val lessonsState: StateFlow<UiState<List<AdminLessonItem>>> =
        repository.observeAllLessons(adminUid)
            .map<List<com.example.data.model.CloudLesson>, UiState<List<AdminLessonItem>>> { cloudLessons ->
                val builtinList = DartCurriculum.allLessons
                val builtinIds = builtinList.map { it.id }.toSet()
                val cloudById = cloudLessons.associateBy { it.id }

                val items = mutableListOf<AdminLessonItem>()
                builtinList.forEach { base ->
                    val override = cloudById[base.id]
                    if (override != null) {
                        items.add(
                            AdminLessonItem(
                                lesson = CurriculumMerger.toDartLesson(override),
                                isBuiltin = true,
                                hasCloudOverride = true,
                                cloudActive = override.active,
                                cloudUpdatedAt = override.updatedAt
                            )
                        )
                    } else {
                        items.add(
                            AdminLessonItem(
                                lesson = base,
                                isBuiltin = true,
                                hasCloudOverride = false,
                                cloudActive = true,
                                cloudUpdatedAt = null
                            )
                        )
                    }
                }
                cloudLessons
                    .filter { it.id !in builtinIds }
                    .forEach { custom ->
                        items.add(
                            AdminLessonItem(
                                lesson = CurriculumMerger.toDartLesson(custom),
                                isBuiltin = false,
                                hasCloudOverride = true,
                                cloudActive = custom.active,
                                cloudUpdatedAt = custom.updatedAt
                            )
                        )
                    }

                UiState.Success(
                    items.sortedWith(
                        compareBy<AdminLessonItem> { it.lesson.levelId.order }
                            .thenBy { it.lesson.orderInLevel }
                            .thenBy { it.lesson.id }
                    )
                )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin lessons stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل دروس المنهج"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val dailyChallengesState: StateFlow<UiState<List<AdminChallengeItem>>> =
        repository.observeAllDailyChallenges(adminUid)
            .map<List<com.example.data.model.CloudDailyChallenge>, UiState<List<AdminChallengeItem>>> { cloudList ->
                val builtinList = DartAssessments.dailyChallenges
                val builtinIds = builtinList.map { it.id }.toSet()
                val cloudById = cloudList.associateBy { it.id }

                val items = mutableListOf<AdminChallengeItem>()
                builtinList.forEach { base ->
                    val override = cloudById[base.id]
                    if (override != null) {
                        items.add(
                            AdminChallengeItem(
                                challenge = CurriculumMerger.toDailyChallenge(override),
                                isBuiltin = true,
                                hasCloudOverride = true,
                                cloudActive = override.active,
                                cloudUpdatedAt = override.updatedAt
                            )
                        )
                    } else {
                        val taskSpec = DartPracticeEvaluator.taskForDailyChallenge(base)
                        items.add(
                            AdminChallengeItem(
                                challenge = base.copy(
                                    promptAr = taskSpec.promptAr,
                                    codeSnippet = taskSpec.starterCode,
                                    hintAr = taskSpec.hintAr
                                ),
                                isBuiltin = true,
                                hasCloudOverride = false,
                                cloudActive = true,
                                cloudUpdatedAt = null
                            )
                        )
                    }
                }
                cloudList
                    .filter { it.id !in builtinIds }
                    .forEach { custom ->
                        items.add(
                            AdminChallengeItem(
                                challenge = CurriculumMerger.toDailyChallenge(custom),
                                isBuiltin = false,
                                hasCloudOverride = true,
                                cloudActive = custom.active,
                                cloudUpdatedAt = custom.updatedAt
                            )
                        )
                    }

                UiState.Success(
                    items.sortedWith(
                        compareBy<AdminChallengeItem> { it.challenge.levelId.order }
                            .thenBy { !it.isBuiltin }
                            .thenBy { it.challenge.id }
                    )
                )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin daily challenges stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل التحديات اليومية"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val quizQuestionsState: StateFlow<UiState<List<AdminQuizQuestionItem>>> =
        repository.observeAllQuizQuestions(adminUid)
            .map<List<com.example.data.model.CloudQuizQuestion>, UiState<List<AdminQuizQuestionItem>>> { cloudList ->
                val builtinPairs = DartAssessments.levelQuizzes.entries.flatMap { (lvl, quiz) ->
                    quiz.questions.mapIndexed { idx, q -> Triple(lvl, idx + 1, q) }
                }
                val builtinIds = builtinPairs.map { it.third.id }.toSet()
                val cloudById = cloudList.associateBy { it.id }

                val items = mutableListOf<AdminQuizQuestionItem>()
                builtinPairs.forEach { (defaultLvl, defaultOrder, baseQ) ->
                    val override = cloudById[baseQ.id]
                    if (override != null) {
                        val lvl = LevelId.entries.firstOrNull { it.id == override.levelId } ?: defaultLvl
                        val mapped = CurriculumMerger.toLevelQuizQuestion(override)
                        items.add(
                            AdminQuizQuestionItem(
                                question = mapped,
                                levelId = lvl,
                                orderInLevel = mapped.orderInLevel,
                                isBuiltin = true,
                                hasCloudOverride = true,
                                cloudActive = override.active,
                                cloudUpdatedAt = override.updatedAt
                            )
                        )
                    } else {
                        val taskSpec = DartPracticeEvaluator.taskForLevelQuestion(baseQ)
                        items.add(
                            AdminQuizQuestionItem(
                                question = baseQ.copy(
                                    questionAr = taskSpec.promptAr,
                                    codeSnippet = taskSpec.starterCode,
                                    explanationAr = taskSpec.hintAr,
                                    orderInLevel = defaultOrder
                                ),
                                levelId = defaultLvl,
                                orderInLevel = defaultOrder,
                                isBuiltin = true,
                                hasCloudOverride = false,
                                cloudActive = true,
                                cloudUpdatedAt = null
                            )
                        )
                    }
                }
                cloudList
                    .filter { it.id !in builtinIds }
                    .forEach { custom ->
                        val lvl = LevelId.entries.firstOrNull { it.id == custom.levelId } ?: LevelId.BEGINNER
                        val mapped = CurriculumMerger.toLevelQuizQuestion(custom)
                        items.add(
                            AdminQuizQuestionItem(
                                question = mapped,
                                levelId = lvl,
                                orderInLevel = mapped.orderInLevel,
                                isBuiltin = false,
                                hasCloudOverride = true,
                                cloudActive = custom.active,
                                cloudUpdatedAt = custom.updatedAt
                            )
                        )
                    }

                UiState.Success(
                    items.sortedWith(
                        compareBy<AdminQuizQuestionItem> { it.levelId.order }
                            .thenBy { it.orderInLevel }
                            .thenBy { it.question.id }
                    )
                )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin quiz questions stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل مهام الاختبارات"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    init {
        verifyAccess(null)
    }

    fun verifyAccess(userEmail: String?) {
        viewModelScope.launch {
            _accessState.value = AdminAccessState.Checking
            val ok = repository.isCurrentUserAuthorizedAdmin()
            _accessState.value = if (ok) {
                AdminAccessState.Authorized
            } else {
                AdminAccessState.Denied(email = userEmail, uid = adminUid)
            }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun approveOrRejectStudent(studentUid: String, status: ApprovalStatus, note: String?) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.updateStudentApproval(studentUid, status, note)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (status == ApprovalStatus.APPROVED) {
                    "تم تفعيل واعتماد حساب الطالب بنجاح."
                } else {
                    "تم تحديث حالة الطلب."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر تحديث حالة الطالب"
            }
        }
    }

    fun moderateProject(
        projectId: String,
        reviewStatus: ProjectReviewStatus,
        visibility: String,
        feedback: String?
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.reviewStudentProject(projectId, reviewStatus, visibility, feedback)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = "تم حفظ تقييم المشروع بنجاح."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر تحديث المشروع"
            }
        }
    }

    fun saveAnnouncement(
        editingId: String?,
        tag: String,
        title: String,
        subtitle: String,
        ctaLabel: String,
        actionType: AnnouncementActionType,
        active: Boolean,
        priority: Int
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = if (editingId.isNullOrBlank()) {
                repository.createAnnouncement(tag, title, subtitle, ctaLabel, actionType, active, priority)
            } else {
                repository.updateAnnouncement(editingId, tag, title, subtitle, ctaLabel, actionType, active, priority)
            }
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (editingId.isNullOrBlank()) {
                    "تم نشر الإعلان الجديد بنجاح."
                } else {
                    "تم تحديث الإعلان بنجاح."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حفظ الإعلان"
            }
        }
    }

    fun toggleAnnouncementActive(announcement: AcademyAnnouncement) {
        saveAnnouncement(
            editingId = announcement.id,
            tag = announcement.tag,
            title = announcement.title,
            subtitle = announcement.subtitle,
            ctaLabel = announcement.ctaLabel,
            actionType = announcement.actionEnum,
            active = !announcement.active,
            priority = announcement.priority.toInt().coerceIn(1, 100)
        )
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.deleteAnnouncement(announcementId)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = "تم حذف الإعلان."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حذف الإعلان"
            }
        }
    }

    fun saveLesson(
        editingItem: AdminLessonItem?,
        levelId: LevelId,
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
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val isBuiltin = editingItem?.isBuiltin == true
            val sourceType = if (isBuiltin) "builtin_override" else "custom"
            val effectiveActive = if (isBuiltin) true else active
            val res = repository.upsertLesson(
                lessonId = editingItem?.lesson?.id,
                sourceType = sourceType,
                levelId = levelId.id,
                orderInLevel = orderInLevel,
                title = title,
                subtitle = subtitle,
                durationMinutes = durationMinutes,
                coreConcept = coreConcept,
                deepDiveSections = deepDiveSections,
                codeExample = codeExample,
                expectedOutput = expectedOutput,
                quizQuestion = quizQuestion,
                quizOptions = quizOptions,
                quizCorrectIndex = quizCorrectIndex,
                quizExplanationAr = quizExplanationAr,
                active = effectiveActive,
                videoUrl = videoUrl
            )
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (editingItem == null) {
                    "تم إضافة الدرس الجديد إلى المنهج بنجاح."
                } else {
                    "تم حفظ تعديلات الدرس بنجاح."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حفظ الدرس"
            }
        }
    }

    fun toggleCustomLessonActive(item: AdminLessonItem) {
        if (item.isBuiltin) return
        val l = item.lesson
        saveLesson(
            editingItem = item,
            levelId = l.levelId,
            orderInLevel = l.orderInLevel,
            title = l.title,
            subtitle = l.subtitle,
            durationMinutes = l.durationMinutes,
            coreConcept = l.coreConcept,
            deepDiveSections = l.deepDiveSections,
            codeExample = l.codeExample,
            expectedOutput = l.expectedOutput,
            quizQuestion = l.quiz.question,
            quizOptions = l.quiz.options,
            quizCorrectIndex = l.quiz.correctIndex,
            quizExplanationAr = l.quiz.explanationAr,
            active = !item.cloudActive,
            videoUrl = l.videoUrl.orEmpty()
        )
    }

    fun deleteOrRevertLesson(item: AdminLessonItem) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.deleteCloudLesson(item.lesson.id)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (item.isBuiltin) {
                    "تمت استعادة النسخة الأصلية للدرس."
                } else {
                    "تم حذف الدرس المضاف من المنهج."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر تنفيذ العملية"
            }
        }
    }

    fun observeStudentCodeSubmissions(studentUid: String): Flow<UiState<List<StudentCodeSubmission>>> =
        repository.observeStudentCodeSubmissions(studentUid)
            .map<List<StudentCodeSubmission>, UiState<List<StudentCodeSubmission>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin student code stream error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل أكواد الطالب"))
            }

    fun saveStudentCodeFeedback(
        studentUid: String,
        entryId: String,
        adminNote: String
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.saveCodeSubmissionFeedback(studentUid, entryId, adminNote)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = "تم إرسال ملاحظة المراجعة إلى الطالب بنجاح."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حفظ الملاحظة"
            }
        }
    }

    fun saveDailyChallenge(
        editingItem: AdminChallengeItem?,
        titleAr: String,
        levelId: LevelId,
        difficultyAr: String,
        xpReward: Int,
        promptAr: String,
        codeSnippet: String,
        hintAr: String,
        explanationAr: String,
        active: Boolean
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val isBuiltin = editingItem?.isBuiltin == true
            val sourceType = if (isBuiltin) "builtin_override" else "custom"
            val effectiveActive = if (isBuiltin) true else active
            val res = repository.upsertDailyChallenge(
                challengeId = editingItem?.challenge?.id,
                sourceType = sourceType,
                titleAr = titleAr,
                levelId = levelId.id,
                difficultyAr = difficultyAr,
                xpReward = xpReward,
                promptAr = promptAr,
                codeSnippet = codeSnippet,
                hintAr = hintAr,
                explanationAr = explanationAr.ifBlank { hintAr },
                active = effectiveActive
            )
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (editingItem == null) {
                    "تم إضافة التحدي اليومي الجديد بنجاح."
                } else {
                    "تم حفظ تعديلات التحدي بنجاح."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حفظ التحدي"
            }
        }
    }

    fun toggleCustomChallengeActive(item: AdminChallengeItem) {
        if (item.isBuiltin) return
        val ch = item.challenge
        saveDailyChallenge(
            editingItem = item,
            titleAr = ch.titleAr,
            levelId = ch.levelId,
            difficultyAr = ch.difficultyAr,
            xpReward = ch.xpReward,
            promptAr = ch.promptAr,
            codeSnippet = ch.codeSnippet,
            hintAr = ch.hintAr,
            explanationAr = ch.explanationAr,
            active = !item.cloudActive
        )
    }

    fun deleteOrRevertChallenge(item: AdminChallengeItem) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.deleteDailyChallenge(item.challenge.id)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (item.isBuiltin) {
                    "تمت استعادة النسخة الأصلية للتحدي."
                } else {
                    "تم حذف التحدي المضاف."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر تنفيذ العملية"
            }
        }
    }

    fun saveQuizQuestion(
        editingItem: AdminQuizQuestionItem?,
        levelId: LevelId,
        orderInLevel: Int,
        questionAr: String,
        codeSnippet: String,
        explanationAr: String,
        active: Boolean
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val isBuiltin = editingItem?.isBuiltin == true
            val sourceType = if (isBuiltin) "builtin_override" else "custom"
            val effectiveActive = if (isBuiltin) true else active
            val res = repository.upsertQuizQuestion(
                questionId = editingItem?.question?.id,
                sourceType = sourceType,
                levelId = levelId.id,
                orderInLevel = orderInLevel,
                questionAr = questionAr,
                codeSnippet = codeSnippet,
                explanationAr = explanationAr,
                active = effectiveActive
            )
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (editingItem == null) {
                    "تم إضافة مهمة الاختبار الجديدة بنجاح."
                } else {
                    "تم حفظ تعديلات مهمة الاختبار بنجاح."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حفظ مهمة الاختبار"
            }
        }
    }

    fun toggleCustomQuizQuestionActive(item: AdminQuizQuestionItem) {
        if (item.isBuiltin) return
        saveQuizQuestion(
            editingItem = item,
            levelId = item.levelId,
            orderInLevel = item.orderInLevel,
            questionAr = item.question.questionAr,
            codeSnippet = item.question.codeSnippet.orEmpty(),
            explanationAr = item.question.explanationAr,
            active = !item.cloudActive
        )
    }

    fun deleteOrRevertQuizQuestion(item: AdminQuizQuestionItem) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.deleteQuizQuestion(item.question.id)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (item.isBuiltin) {
                    "تمت استعادة النسخة الأصلية لمهمة الاختبار."
                } else {
                    "تم حذف مهمة الاختبار المضافة."
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر تنفيذ العملية"
            }
        }
    }

    fun replyToSupportTicket(
        ticketId: String,
        replyText: String,
        status: SupportTicketStatus
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.replyToSupportTicket(ticketId, replyText, status)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = "تم إرسال رد الإدارة على التذكرة بنجاح ✓"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر إرسال رد الإدارة"
            }
        }
    }

    fun deleteSupportTicket(ticketId: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.deleteSupportTicket(ticketId)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = "تم حذف التذكرة."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حذف التذكرة"
            }
        }
    }

    fun saveWorkshop(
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
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.upsertWorkshop(
                workshopId = workshopId,
                title = title,
                description = description,
                instructorName = instructorName,
                track = track,
                scheduleLabel = scheduleLabel,
                durationMinutes = durationMinutes,
                maxSeats = maxSeats,
                meetingUrl = meetingUrl,
                status = status,
                active = active
            )
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = if (workshopId.isNullOrBlank()) {
                    "تم نشر الورشة المباشرة بنجاح ✓"
                } else {
                    "تم تحديث بيانات الورشة بنجاح ✓"
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حفظ بيانات الورشة"
            }
        }
    }

    fun toggleWorkshopActive(workshop: AcademyWorkshop) {
        saveWorkshop(
            workshopId = workshop.id,
            title = workshop.title,
            description = workshop.description,
            instructorName = workshop.instructorName,
            track = workshop.trackEnum,
            scheduleLabel = workshop.scheduleLabel,
            durationMinutes = workshop.durationMinutes.toInt(),
            maxSeats = workshop.maxSeats.toInt(),
            meetingUrl = workshop.meetingUrl,
            status = workshop.statusEnum,
            active = !workshop.active
        )
    }

    fun deleteWorkshop(workshopId: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = repository.deleteWorkshop(workshopId)
            _actionLoading.value = false
            res.onSuccess {
                _actionMessage.value = "تم حذف الورشة من الجدول."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "تعذر حذف الورشة"
            }
        }
    }

    fun observeWorkshopRegistrations(workshopId: String): Flow<UiState<List<WorkshopRegistration>>> =
        repository.observeWorkshopRegistrations(workshopId)
            .map<List<WorkshopRegistration>, UiState<List<WorkshopRegistration>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Admin workshop registrations error", root)
                emit(UiState.Error(root.localizedMessage ?: "تعذر تحميل قائمة المسجلين"))
            }

    private companion object {
        const val TAG = "AdminViewModel"
    }
}
