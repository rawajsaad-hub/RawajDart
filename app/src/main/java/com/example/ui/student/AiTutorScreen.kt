package com.example.ui.student

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.tutor.AiTutorEngine
import com.example.data.tutor.TutorLessonContext
import com.example.data.tutor.TutorStudentSnapshot
import com.example.ui.theme.RawajError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    studentSnapshot: TutorStudentSnapshot,
    initialLessonContext: TutorLessonContext? = null,
    onTryCodeInSandbox: (String) -> Unit,
    onBack: () -> Unit,
    tutorViewModel: AiTutorViewModel = viewModel()
) {
    BackHandler { onBack() }

    val uiState by tutorViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(studentSnapshot, initialLessonContext?.lessonId) {
        tutorViewModel.syncContext(studentSnapshot, initialLessonContext)
    }

    val quickPrompts = remember(uiState.selectedMode, uiState.activeLessonContext, studentSnapshot) {
        AiTutorEngine.quickPromptsFor(
            mode = uiState.selectedMode,
            lessonContext = uiState.activeLessonContext,
            snapshot = studentSnapshot
        )
    }

    val isBusy = uiState.generationState is TutorGenerationState.Loading ||
        uiState.generationState is TutorGenerationState.Streaming

    // Zero-permission Android Photo Picker for analyzing Dart/Flutter code or error screenshots
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) { decodeScaledTutorBitmap(context, uri) }
                if (decoded != null) {
                    attachedBitmap = decoded
                } else {
                    snackbarHostState.showSnackbar("تعذر قراءة الصورة المحددة. جرّب صورة أخرى.")
                }
            }
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text?.length) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "المعلّم الذكي التفاعلي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "مساعد Dart & Flutter المباشر • ${uiState.selectedMode.labelAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ai_tutor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                actions = {
                    if (uiState.messages.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                tutorViewModel.clearConversation()
                                attachedBitmap = null
                            },
                            modifier = Modifier.testTag("ai_tutor_clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "بدء محادثة جديدة",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            TutorComposerBar(
                inputText = inputText,
                onInputTextChange = { inputText = it },
                attachedBitmap = attachedBitmap,
                onRemoveAttachment = { attachedBitmap = null },
                onPickImage = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                isBusy = isBusy,
                onSend = {
                    val textToSend = inputText
                    val bitmapToSend = attachedBitmap
                    if (textToSend.isNotBlank() || bitmapToSend != null) {
                        inputText = ""
                        attachedBitmap = null
                        tutorViewModel.sendMessage(
                            rawText = textToSend,
                            attachedBitmap = bitmapToSend
                        )
                    }
                },
                onStop = tutorViewModel::stopGeneration
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
            ) {
                TutorModeSelectorStrip(
                    selectedMode = uiState.selectedMode,
                    onSelectMode = tutorViewModel::selectMode
                )

                uiState.activeLessonContext?.let { activeLesson ->
                    TutorLessonContextBanner(
                        lessonContext = activeLesson,
                        onClearLessonContext = tutorViewModel::clearLessonContext
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("ai_tutor_messages_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.messages.isEmpty()) {
                        item(key = "welcome") {
                            TutorWelcomeHeroCard(
                                snapshot = studentSnapshot,
                                selectedMode = uiState.selectedMode,
                                lessonContext = uiState.activeLessonContext,
                                quickPrompts = quickPrompts,
                                onPickQuickPrompt = { quickPrompt ->
                                    tutorViewModel.sendMessage(
                                        rawText = quickPrompt.promptAr,
                                        modeOverride = quickPrompt.mode
                                    )
                                }
                            )
                        }
                    } else {
                        items(
                            items = uiState.messages,
                            key = { it.id }
                        ) { msg ->
                            TutorMessageBubble(
                                message = msg,
                                onCopyCode = { code ->
                                    clipboard.setText(AnnotatedString(code))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("تم نسخ الكود بنجاح ✓")
                                    }
                                },
                                onTryInSandbox = { code ->
                                    onTryCodeInSandbox(code)
                                }
                            )
                        }
                    }

                    val errorState = uiState.generationState as? TutorGenerationState.Error
                    if (errorState != null) {
                        item(key = "error_banner") {
                            TutorErrorBanner(
                                message = errorState.message,
                                canRetry = errorState.canRetry,
                                onRetry = tutorViewModel::retryLastMessage
                            )
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorComposerBar(
    inputText: String,
    onInputTextChange: (String) -> Unit,
    attachedBitmap: Bitmap?,
    onRemoveAttachment: () -> Unit,
    onPickImage: () -> Unit,
    isBusy: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (attachedBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            bitmap = attachedBitmap.asImageBitmap(),
                            contentDescription = "صورة الكود المرفقة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "صورة كود / خطأ جاهزة للتحليل",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "أضف سؤالاً اختيارياً أو اضغط إرسال مباشرة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onRemoveAttachment,
                            modifier = Modifier.testTag("ai_tutor_remove_attachment_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إزالة الصورة المرفقة",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onPickImage,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("ai_tutor_attach_image_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "إرفاق صورة كود أو خطأ",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputTextChange,
                    placeholder = {
                        Text(
                            text = "اسأل في Dart أو Flutter أو الصق كوداً هنا...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_tutor_input_field")
                )

                if (isBusy) {
                    FilledIconButton(
                        onClick = onStop,
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = RawajError,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.testTag("ai_tutor_stop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.StopCircle,
                            contentDescription = "إيقاف التوليد"
                        )
                    }
                } else {
                    val canSend = inputText.isNotBlank() || attachedBitmap != null
                    FilledIconButton(
                        onClick = onSend,
                        enabled = canSend,
                        shape = CircleShape,
                        modifier = Modifier.testTag("ai_tutor_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "إرسال السؤال"
                        )
                    }
                }
            }
        }
    }
}

private fun decodeScaledTutorBitmap(context: Context, uri: Uri, maxDimension: Int = 1280): Bitmap? {
    return runCatching {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origMax = max(boundsOpts.outWidth, boundsOpts.outHeight)
        if (origMax <= 0) return null

        var sampleSize = 1
        while (origMax / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }.getOrNull()
}
