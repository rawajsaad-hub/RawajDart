package com.example.ui.student

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.tutor.AiTutorEngine
import com.example.data.tutor.TutorLessonContext
import com.example.data.tutor.TutorMode
import com.example.data.tutor.TutorStudentSnapshot
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "AiTutorViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TUTOR_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val TUTOR_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TUTOR_TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class TutorMessageRole {
    USER,
    ASSISTANT
}

data class TutorChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: TutorMessageRole,
    val text: String,
    val mode: TutorMode? = null,
    val hasImageAttachment: Boolean = false,
    val isStreaming: Boolean = false
)

sealed interface TutorGenerationState {
    data object Idle : TutorGenerationState
    data object Loading : TutorGenerationState
    data class Streaming(val text: String) : TutorGenerationState
    data class Error(val message: String, val canRetry: Boolean = true) : TutorGenerationState
}

data class AiTutorUiState(
    val selectedMode: TutorMode = TutorMode.CONCEPT,
    val messages: List<TutorChatMessage> = emptyList(),
    val generationState: TutorGenerationState = TutorGenerationState.Idle,
    val activeLessonContext: TutorLessonContext? = null
)

class AiTutorViewModel : ViewModel() {

    private var studentSnapshot: TutorStudentSnapshot = TutorStudentSnapshot()
    private var lessonContext: TutorLessonContext? = null
    private var lastSystemInstructionKey: String = ""

    private var cachedPrimaryModel: GenerativeModel? = null
    private var cachedFallbackModel: GenerativeModel? = null

    private val conversationHistory = mutableListOf<Content>()
    private var activeJob: Job? = null
    private var lastPromptText: String = ""
    private var lastPromptMode: TutorMode = TutorMode.CONCEPT
    private var lastPromptBitmap: Bitmap? = null

    private val _uiState = MutableStateFlow(AiTutorUiState())
    val uiState: StateFlow<AiTutorUiState> = _uiState.asStateFlow()

    fun syncContext(
        snapshot: TutorStudentSnapshot,
        activeLesson: TutorLessonContext?
    ) {
        val lessonChanged = lessonContext?.lessonId != activeLesson?.lessonId
        studentSnapshot = snapshot
        lessonContext = activeLesson
        _uiState.update { it.copy(activeLessonContext = activeLesson) }
        if (lessonChanged) {
            cachedPrimaryModel = null
            cachedFallbackModel = null
            lastSystemInstructionKey = ""
        }
    }

    fun selectMode(mode: TutorMode) {
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun clearLessonContext() {
        lessonContext = null
        cachedPrimaryModel = null
        cachedFallbackModel = null
        lastSystemInstructionKey = ""
        _uiState.update { it.copy(activeLessonContext = null) }
    }

    fun clearConversation() {
        activeJob?.cancel()
        activeJob = null
        conversationHistory.clear()
        lastPromptText = ""
        lastPromptBitmap = null
        _uiState.update {
            it.copy(
                messages = emptyList(),
                generationState = TutorGenerationState.Idle
            )
        }
    }

    fun stopGeneration() {
        activeJob?.cancel()
        activeJob = null
        _uiState.update { state ->
            val updatedMessages = state.messages.mapNotNull { msg ->
                if (msg.isStreaming && msg.text.isBlank()) null
                else msg.copy(isStreaming = false)
            }
            state.copy(
                messages = updatedMessages,
                generationState = TutorGenerationState.Idle
            )
        }
    }

    fun sendMessage(
        rawText: String,
        attachedBitmap: Bitmap? = null,
        modeOverride: TutorMode? = null
    ) {
        val cleaned = AiTutorEngine.sanitizePromptInput(rawText)
        if (cleaned.isBlank() && attachedBitmap == null) return

        val effectiveMode = modeOverride ?: _uiState.value.selectedMode
        if (modeOverride != null) {
            _uiState.update { it.copy(selectedMode = modeOverride) }
        }

        lastPromptText = cleaned
        lastPromptMode = effectiveMode
        lastPromptBitmap = attachedBitmap

        val visibleUserText = cleaned.ifBlank { "تحليل الصورة المرفقة للكود أو الخطأ البرمجي" }
        val userMsg = TutorChatMessage(
            role = TutorMessageRole.USER,
            text = visibleUserText,
            mode = effectiveMode,
            hasImageAttachment = attachedBitmap != null
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val assistantPlaceholder = TutorChatMessage(
            id = assistantMsgId,
            role = TutorMessageRole.ASSISTANT,
            text = "",
            mode = effectiveMode,
            isStreaming = true
        )

        activeJob?.cancel()
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg + assistantPlaceholder,
                generationState = TutorGenerationState.Loading
            )
        }

        executeTurn(
            promptText = cleaned,
            mode = effectiveMode,
            attachedBitmap = attachedBitmap,
            assistantMsgId = assistantMsgId
        )
    }

    fun retryLastMessage() {
        if (lastPromptText.isBlank() && lastPromptBitmap == null) return
        val assistantMsgId = UUID.randomUUID().toString()
        _uiState.update { state ->
            val cleanedMessages = state.messages.dropLastWhile {
                it.role == TutorMessageRole.ASSISTANT && it.text.isBlank()
            }
            state.copy(
                messages = cleanedMessages + TutorChatMessage(
                    id = assistantMsgId,
                    role = TutorMessageRole.ASSISTANT,
                    text = "",
                    mode = lastPromptMode,
                    isStreaming = true
                ),
                generationState = TutorGenerationState.Loading
            )
        }
        executeTurn(
            promptText = lastPromptText,
            mode = lastPromptMode,
            attachedBitmap = lastPromptBitmap,
            assistantMsgId = assistantMsgId
        )
    }

    private fun ensureModels(): Pair<GenerativeModel, GenerativeModel> {
        val instructionText = AiTutorEngine.buildSystemInstruction(studentSnapshot, lessonContext)
        if (cachedPrimaryModel != null && cachedFallbackModel != null && instructionText == lastSystemInstructionKey) {
            return cachedPrimaryModel!! to cachedFallbackModel!!
        }
        val sysContent = content { text(instructionText) }
        val primary = Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = sysContent
        )
        val fallback = Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = sysContent
        )
        cachedPrimaryModel = primary
        cachedFallbackModel = fallback
        lastSystemInstructionKey = instructionText
        return primary to fallback
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || TUTOR_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TUTOR_TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TUTOR_TRANSIENT_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary tutor model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary tutor model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun executeTurn(
        promptText: String,
        mode: TutorMode,
        attachedBitmap: Bitmap?,
        assistantMsgId: String
    ) {
        val composedPrompt = AiTutorEngine.composeTurnPrompt(
            userText = promptText,
            mode = mode,
            hasAttachedImage = attachedBitmap != null
        )
        val historySnapshot = AiTutorEngine.trimHistoryWindow(conversationHistory.toList())

        activeJob = viewModelScope.launch {
            try {
                val (primary, fallback) = ensureModels()
                val fullReply = runWithFallback(primary, fallback) { model ->
                    _uiState.update { it.copy(generationState = TutorGenerationState.Loading) }
                    updateAssistantMessage(assistantMsgId, "", isStreaming = true)

                    val chat = model.startChat(history = historySnapshot)
                    val turnContent = content("user") {
                        if (attachedBitmap != null) {
                            image(attachedBitmap)
                        }
                        text(composedPrompt)
                    }
                    val accumulated = StringBuilder()
                    chat.sendMessageStream(turnContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            val currentText = accumulated.toString()
                            _uiState.update {
                                it.copy(generationState = TutorGenerationState.Streaming(currentText))
                            }
                            updateAssistantMessage(assistantMsgId, currentText, isStreaming = true)
                        }
                    }
                    accumulated.toString()
                }

                if (fullReply.isNotBlank()) {
                    conversationHistory.add(
                        content("user") {
                            text(
                                if (attachedBitmap != null) {
                                    "$composedPrompt\n[أرفق الطالب صورة كود/خطأ]"
                                } else {
                                    composedPrompt
                                }
                            )
                        }
                    )
                    conversationHistory.add(content("model") { text(fullReply) })
                    if (conversationHistory.size > AiTutorEngine.MAX_HISTORY_TURNS * 2) {
                        val overflow = conversationHistory.size - AiTutorEngine.MAX_HISTORY_TURNS * 2
                        repeat(overflow) { conversationHistory.removeAt(0) }
                    }
                    updateAssistantMessage(assistantMsgId, fullReply, isStreaming = false)
                    _uiState.update { it.copy(generationState = TutorGenerationState.Idle) }
                } else {
                    removeEmptyAssistantPlaceholder(assistantMsgId)
                    _uiState.update {
                        it.copy(
                            generationState = TutorGenerationState.Error(
                                "أعاد المعلّم الذكي استجابة فارغة. جرّب إعادة الإرسال."
                            )
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor streaming timed out after fallback", e)
                removeEmptyAssistantPlaceholder(assistantMsgId)
                _uiState.update {
                    it.copy(
                        generationState = TutorGenerationState.Error(
                            "انتهت مهلة الاتصال بالمعلّم الذكي. يرجى المحاولة مرة أخرى."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor generation failed", e)
                removeEmptyAssistantPlaceholder(assistantMsgId)
                _uiState.update {
                    it.copy(
                        generationState = TutorGenerationState.Error(
                            e.localizedMessage ?: "تعذر الاتصال بالمعلّم الذكي حالياً."
                        )
                    )
                }
            }
        }
    }

    private fun updateAssistantMessage(id: String, text: String, isStreaming: Boolean) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == id) msg.copy(text = text, isStreaming = isStreaming) else msg
                }
            )
        }
    }

    private fun removeEmptyAssistantPlaceholder(id: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.mapNotNull { msg ->
                    if (msg.id == id && msg.text.isBlank()) null
                    else if (msg.id == id) msg.copy(isStreaming = false)
                    else msg
                }
            )
        }
    }
}
