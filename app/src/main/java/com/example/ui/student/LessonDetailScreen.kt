package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.curriculum.CodeEvaluationResult
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DeepDiveSection
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.LessonResourceLink
import com.example.data.curriculum.LessonStudyNote
import com.example.data.curriculum.YouTubeLinkHelper
import com.example.data.local.SavedStudentCode
import com.example.ui.components.DartAiReviewerSheet
import com.example.ui.components.DartCodeLab
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudyNoteEditorBottomSheet
import com.example.ui.components.TrainerFeedbackNoteBanner
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajCodeBg
import com.example.ui.theme.RawajCodeString
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: DartLesson,
    isCompleted: Boolean,
    savedCode: SavedStudentCode? = null,
    studyNote: LessonStudyNote? = null,
    onSaveCodeDraft: (code: String, passed: Boolean, output: String, syncCloud: Boolean) -> Unit = { _, _, _, _ -> },
    onSaveStudyNote: (content: String, isPinned: Boolean) -> Unit = { _, _ -> },
    onDeleteStudyNote: () -> Unit = {},
    onAskAiTutor: (DartLesson) -> Unit = {},
    onBack: () -> Unit,
    onCompleteLesson: () -> Unit
) {
    BackHandler { onBack() }

    val aiViewModel: DartCodeAiViewModel = viewModel()
    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val practiceGradeState by aiViewModel.practiceGradeState.collectAsStateWithLifecycle()
    LaunchedEffect(lesson.id) {
        aiViewModel.resetState()
    }

    val expandedSections = remember(lesson.id) { mutableStateMapOf<Int, Boolean>(0 to true) }
    val practiceTask = remember(lesson.id, lesson.quiz.question, lesson.quiz.explanationAr) {
        DartPracticeEvaluator.taskForLesson(lesson)
    }
    var hasUserEdited by remember(lesson.id) { mutableStateOf(false) }
    val initialText = savedCode?.code ?: practiceTask.starterCode
    var studentCodeValue by remember(lesson.id) {
        mutableStateOf(TextFieldValue(initialText, TextRange(initialText.length)))
    }
    LaunchedEffect(lesson.id, savedCode?.code) {
        val cloudOrLocalCode = savedCode?.code
        if (!hasUserEdited && !cloudOrLocalCode.isNullOrBlank() && studentCodeValue.text != cloudOrLocalCode) {
            studentCodeValue = TextFieldValue(cloudOrLocalCode, TextRange(cloudOrLocalCode.length))
        }
    }
    LaunchedEffect(lesson.id, studentCodeValue.text, hasUserEdited) {
        if (hasUserEdited &&
            studentCodeValue.text.isNotBlank() &&
            studentCodeValue.text.trim() != practiceTask.starterCode.trim()
        ) {
            delay(700L)
            onSaveCodeDraft(studentCodeValue.text, false, "", false)
        }
    }
    var localEvalResult by remember(lesson.id) { mutableStateOf<CodeEvaluationResult?>(null) }
    var showHint by remember(lesson.id) { mutableStateOf(false) }
    var showAiSheet by remember(lesson.id) { mutableStateOf(false) }
    var showNoteSheet by remember(lesson.id) { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${lesson.track.shortTitleAr} • ${lesson.levelId.titleAr} • الدرس ${lesson.orderInLevel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onAskAiTutor(lesson) },
                        modifier = Modifier.testTag("lesson_ask_ai_tutor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "اسأل المعلّم الذكي عن هذا الدرس",
                            tint = RawajCyan
                        )
                    }
                    IconButton(
                        onClick = { showNoteSheet = true },
                        modifier = Modifier.testTag("lesson_note_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = if (studyNote != null) "تعديل ملاحظتي على الدرس" else "إضافة ملاحظة شخصية على الدرس",
                            tint = if (studyNote != null) RawajGold else MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // YouTube Video Lesson Card (when attached to lesson)
                val validVideoUrl = lesson.videoUrl?.takeIf { YouTubeLinkHelper.isValidYouTubeUrl(it) }
                if (validVideoUrl != null) {
                    item {
                        YouTubeVideoLessonCard(
                            lessonTitle = lesson.title,
                            videoUrl = validVideoUrl,
                            onOpenYouTube = {
                                if (YouTubeLinkHelper.isValidYouTubeUrl(validVideoUrl)) {
                                    runCatching {
                                        uriHandler.openUri(validVideoUrl)
                                    }.onFailure {
                                        clipboard.setText(AnnotatedString(validVideoUrl))
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح يوتيوب مباشرة، تم نسخ الرابط: $validVideoUrl")
                                        }
                                    }
                                }
                            },
                            onCopyUrl = {
                                clipboard.setText(AnnotatedString(validVideoUrl))
                                scope.launch {
                                    snackbarHostState.showSnackbar("تم نسخ رابط درس الفيديو على يوتيوب")
                                }
                            }
                        )
                    }
                }

                // Core Concept Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "الفكرة الجوهرية للدرس",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = lesson.coreConcept,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Expandable Deep Dive Explanations
                item {
                    Text(
                        text = "توسعة الشرح والفهم العميق (اضغط للتوسيع)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                itemsIndexed(lesson.deepDiveSections) { idx, section ->
                    val expanded = expandedSections[idx] ?: false
                    ExpandableDeepDiveCard(
                        index = idx + 1,
                        section = section,
                        expanded = expanded,
                        onToggle = { expandedSections[idx] = !expanded }
                    )
                }

                if (lesson.resourceLinks.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Build,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "روابط تثبيت أدوات بيئة عمل Flutter (${lesson.resourceLinks.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Text(
                                text = "اضغط لفتح صفحة التحميل الرسمية لكل أداة أو انسخ الرابط مباشرة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    itemsIndexed(lesson.resourceLinks) { idx, link ->
                        ResourceToolLinkCard(
                            index = idx,
                            link = link,
                            onOpenUrl = {
                                runCatching {
                                    uriHandler.openUri(link.url)
                                }.onFailure {
                                    clipboard.setText(AnnotatedString(link.url))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("تعذر فتح المتصفح مباشرة، تم نسخ الرابط: ${link.url}")
                                    }
                                }
                            },
                            onCopyUrl = {
                                clipboard.setText(AnnotatedString(link.url))
                                scope.launch {
                                    snackbarHostState.showSnackbar("تم نسخ رابط ${link.title}")
                                }
                            }
                        )
                    }
                }

                // Interactive Dart Code Lab
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = when (lesson.track) {
                                DiplomaTrack.FLUTTER -> "مختبر التطبيق العملي بـ Flutter & Dart"
                                DiplomaTrack.HTML -> "مختبر التطبيق العملي بلغة HTML5"
                                DiplomaTrack.CSS -> "مختبر التطبيق العملي بلغة CSS3"
                                DiplomaTrack.BOOTSTRAP -> "مختبر التطبيق العملي بإطار Bootstrap 5"
                                DiplomaTrack.JAVASCRIPT -> "مختبر التطبيق العملي بلغة JavaScript"
                                DiplomaTrack.KOTLIN -> "مختبر التطبيق العملي بلغة Kotlin"
                                DiplomaTrack.PYTHON -> "مختبر التطبيق العملي بلغة Python 3"
                                DiplomaTrack.DART -> "مختبر التطبيق العملي بلغة Dart"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        DartCodeLab(
                            code = lesson.codeExample,
                            expectedOutput = lesson.expectedOutput,
                            onAskAi = { showAiSheet = true }
                        )
                    }
                }

                // Hands-on Coding Challenge (Write Code Yourself)
                item {
                    val quickTokens = remember(lesson.track) {
                        when (lesson.track) {
                            DiplomaTrack.FLUTTER -> listOf(
                                "StatelessWidget", "StatefulWidget", "Widget build(", "Scaffold(",
                                "Column(", "Row(", "Expanded(", "setState(() {", "const ", "final ", "=> ", "{", "}"
                            )
                            DiplomaTrack.HTML -> listOf(
                                "<!DOCTYPE html>", "<html lang=\"ar\" dir=\"rtl\">", "<header>", "<main>",
                                "<section>", "<article>", "<h1></h1>", "<p></p>", "<a href=\"\"></a>", "<form>", "<input required>"
                            )
                            DiplomaTrack.CSS -> listOf(
                                "display: grid;", "display: flex;", "grid-template-columns: ", "gap: 16px;",
                                "padding: 16px;", "border-radius: 16px;", "@media (max-width: 600px)", ":root {", "var(--", "transition: "
                            )
                            DiplomaTrack.BOOTSTRAP -> listOf(
                                "<div class=\"container\">", "<div class=\"row g-4\">", "<div class=\"col-md-6\">",
                                "class=\"btn btn-primary\"", "class=\"card h-100\"", "class=\"d-flex gap-2\"",
                                "data-bs-toggle=\"modal\"", "data-bs-theme=\"dark\"", "--bs-primary: ", "bootstrap.Modal.getOrCreateInstance("
                            )
                            DiplomaTrack.JAVASCRIPT -> listOf(
                                "const ", "let ", "async function ", "await fetch(", "=> ", "console.log(",
                                "document.querySelector(", "addEventListener(", "try {", "} catch (e) {", ".map(", ".filter("
                            )
                            DiplomaTrack.KOTLIN -> listOf(
                                "fun main() {", "val ", "var ", "data class ", "sealed interface ", "suspend fun ",
                                "when (", "println(", "?: ", "?.", "listOf(", "{", "}"
                            )
                            DiplomaTrack.PYTHON -> listOf(
                                "def ", "async def ", "class ", "@dataclass", "match ", "case ",
                                "with open(", "for x in ", "print(f\"", "try:", "except ", "return ", "yield "
                            )
                            DiplomaTrack.DART -> listOf(
                                "void main() {", "print('');", "final ", "var ", "class ", "if () {", "for () {", "=> ", ";", "{", "}"
                            )
                        }
                    }
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Code,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "التطبيق البرمجي: اكتب الكود بنفسك",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (isCompleted) {
                                    StatusBadge(
                                        text = "تم الإنجاز",
                                        containerColor = RawajSuccessContainer,
                                        contentColor = RawajSuccess,
                                        icon = Icons.Default.CheckCircle
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = practiceTask.promptAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            val savedStatusText = when {
                                savedCode?.passed == true || localEvalResult?.passed == true -> "الحل المعتمد محفوظ تلقائياً ✓"
                                savedCode != null || (hasUserEdited && studentCodeValue.text.trim() != practiceTask.starterCode.trim()) ->
                                    "المسودة محفوظة تلقائياً ✓"
                                else -> null
                            }
                            if (savedStatusText != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.testTag("lesson_saved_status")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (savedCode?.passed == true || localEvalResult?.passed == true) {
                                            RawajSuccess
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = savedStatusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (savedCode?.passed == true || localEvalResult?.passed == true) {
                                            RawajSuccess
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        }
                                    )
                                }
                            }

                            val trainerNote = savedCode?.adminNote?.takeIf { it.isNotBlank() }
                            if (trainerNote != null) {
                                TrainerFeedbackNoteBanner(
                                    note = trainerNote,
                                    testTag = "lesson_trainer_feedback"
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { showHint = !showHint },
                                    modifier = Modifier.testTag("toggle_practice_hint_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = RawajGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (showHint) "إخفاء التلميح" else "تلميح الحل")
                                }
                                TextButton(
                                    onClick = {
                                        hasUserEdited = true
                                        studentCodeValue = TextFieldValue(
                                            practiceTask.starterCode,
                                            TextRange(practiceTask.starterCode.length)
                                        )
                                        localEvalResult = null
                                        aiViewModel.resetPracticeGrade()
                                    },
                                    modifier = Modifier.testTag("reset_student_code_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("إعادة القالب")
                                }
                            }

                            AnimatedVisibility(visible = showHint) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = RawajGoldContainer.copy(alpha = 0.65f)
                                ) {
                                    Text(
                                        text = practiceTask.hintAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    )
                                }
                            }

                            // Quick Dart Symbol Chips for Mobile Typing
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(quickTokens) { idx, token ->
                                    SuggestionChip(
                                        onClick = {
                                            hasUserEdited = true
                                            val text = studentCodeValue.text
                                            val start = studentCodeValue.selection.start.coerceIn(0, text.length)
                                            val end = studentCodeValue.selection.end.coerceIn(0, text.length)
                                            val minIdx = minOf(start, end)
                                            val maxIdx = maxOf(start, end)
                                            val updated = text.substring(0, minIdx) + token + text.substring(maxIdx)
                                            studentCodeValue = TextFieldValue(
                                                text = updated,
                                                selection = TextRange(minIdx + token.length)
                                            )
                                            localEvalResult = null
                                        },
                                        label = {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = token.trim(),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("dart_token_chip_$idx")
                                    )
                                }
                            }

                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                OutlinedTextField(
                                    value = studentCodeValue,
                                    onValueChange = {
                                        hasUserEdited = true
                                        studentCodeValue = it
                                        localEvalResult = null
                                    },
                                    label = { Text("main.dart — اكتب الكود هنا") },
                                    textStyle = TextStyle(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp
                                    ),
                                    minLines = 6,
                                    maxLines = 14,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("student_code_editor")
                                )
                            }

                            // AI or Local Evaluation Result Feedback
                            when (val aiGrade = practiceGradeState) {
                                PracticeGradeUiState.Evaluating -> {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                            Text(
                                                text = "جاري تحليل وفحص الكود عبر المساعد الذكي AI...",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                                is PracticeGradeUiState.Result -> {
                                    PracticeFeedbackCard(
                                        passed = aiGrade.passed,
                                        feedbackAr = aiGrade.feedbackAr,
                                        simulatedOutput = aiGrade.simulatedOutput
                                    )
                                }
                                is PracticeGradeUiState.Error -> {
                                    PracticeFeedbackCard(
                                        passed = false,
                                        feedbackAr = aiGrade.message,
                                        simulatedOutput = ""
                                    )
                                }
                                PracticeGradeUiState.Idle -> {
                                    localEvalResult?.let { res ->
                                        PracticeFeedbackCard(
                                            passed = res.passed,
                                            feedbackAr = res.feedbackAr,
                                            simulatedOutput = res.simulatedOutput
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    aiViewModel.resetPracticeGrade()
                                    val result = DartPracticeEvaluator.evaluateCode(lesson, studentCodeValue.text)
                                    localEvalResult = result
                                    onSaveCodeDraft(
                                        studentCodeValue.text,
                                        result.passed,
                                        result.simulatedOutput,
                                        result.passed
                                    )
                                    if (result.passed && !isCompleted) {
                                        onCompleteLesson()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("complete_lesson_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isCompleted) RawajSuccess else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isCompleted) "إعادة فحص الكود" else "فحص الكود وإتمام الدرس لفتح التالي",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    localEvalResult = null
                                    val snapshotCode = studentCodeValue.text
                                    aiViewModel.gradePracticeCode(
                                        lessonTitle = lesson.title,
                                        taskPrompt = practiceTask.promptAr,
                                        studentCode = snapshotCode,
                                        onPassed = {
                                            if (!isCompleted) {
                                                onCompleteLesson()
                                            }
                                        },
                                        onEvaluated = { passed, simOut ->
                                            onSaveCodeDraft(snapshotCode, passed, simOut, passed)
                                        }
                                    )
                                },
                                enabled = practiceGradeState !is PracticeGradeUiState.Evaluating,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("ai_grade_code_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("تقييم وتصحيح الكود بالمساعد الذكي AI")
                            }

                            if (isCompleted) {
                                OutlinedButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("lesson_done_back_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("الدرس مكتمل ✓ • العودة للمنهج")
                                }
                            }
                        }
                    }
                }

                // Personal Study Note Quick Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showNoteSheet = true }
                            .testTag("lesson_personal_note_card"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (studyNote != null) RawajGoldContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (studyNote != null) RawajGold.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = null,
                                        tint = if (studyNote != null) RawajGold else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (studyNote != null) "ملاحظتي الشخصية على هذا الدرس" else "أضف ملاحظة شخصية لهذا الدرس",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (studyNote != null) RawajGold else MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (studyNote?.isPinned == true) {
                                    Icon(
                                        imageVector = Icons.Default.PushPin,
                                        contentDescription = "ملاحظة مثبتة",
                                        tint = RawajGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = studyNote?.content ?: "دوّن خلاصة الدرس أو نقطة مهمة للعودة إليها لاحقاً من دفتر الملاحظات.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showAiSheet) {
        DartAiReviewerSheet(
            initialCode = lesson.codeExample,
            contextTitle = lesson.title,
            uiState = aiUiState,
            onAnalyze = { code, mode, question ->
                aiViewModel.analyzeCode(
                    code = code,
                    contextTitle = "${lesson.track.shortTitleAr} - ${lesson.levelId.titleAr} - ${lesson.title}",
                    mode = mode,
                    customQuestion = question
                )
            },
            onDismiss = { showAiSheet = false }
        )
    }

    if (showNoteSheet) {
        StudyNoteEditorBottomSheet(
            lessonTitleAr = lesson.title,
            initialContent = studyNote?.content.orEmpty(),
            initialPinned = studyNote?.isPinned ?: false,
            hasExistingNote = studyNote != null,
            onSave = { content, pinned ->
                onSaveStudyNote(content, pinned)
            },
            onDelete = { onDeleteStudyNote() },
            onDismiss = { showNoteSheet = false }
        )
    }
}

@Composable
private fun ExpandableDeepDiveCard(
    index: Int,
    section: DeepDiveSection,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("deep_dive_$index"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$index. ${section.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "طي الشرح" else "توسيع الشرح",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = section.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "نصيحة عملية: ${section.tip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YouTubeVideoLessonCard(
    lessonTitle: String,
    videoUrl: String,
    onOpenYouTube: () -> Unit,
    onCopyUrl: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_youtube_video_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, RawajError.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = "درس فيديو • يوتيوب",
                    containerColor = RawajErrorContainer,
                    contentColor = RawajError,
                    icon = Icons.Default.OndemandVideo
                )
                Text(
                    text = "يُفتح في يوتيوب",
                    style = MaterialTheme.typography.labelSmall,
                    color = RawajError,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RawajError
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(28.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "شاهد شرح الدرس على يوتيوب",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = lessonTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                onClick = onOpenYouTube,
                shape = RoundedCornerShape(12.dp),
                color = RawajErrorContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("youtube_lesson_link_pill")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = videoUrl,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                            color = RawajError,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "فتح الرابط في يوتيوب",
                        tint = RawajError,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onOpenYouTube,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RawajError),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("open_youtube_lesson_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircleFilled,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("مشاهدة الدرس على يوتيوب", style = MaterialTheme.typography.labelLarge)
                }

                IconButton(
                    onClick = onCopyUrl,
                    modifier = Modifier.testTag("copy_youtube_lesson_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "نسخ رابط الفيديو",
                        tint = RawajError,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ResourceToolLinkCard(
    index: Int,
    link: LessonResourceLink,
    onOpenUrl: () -> Unit,
    onCopyUrl: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tool_link_card_$index"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RawajCyan.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = link.category,
                    containerColor = RawajCyanContainer,
                    contentColor = RawajCyan
                )
                Text(
                    text = "أداة #${index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = link.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = link.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = link.url,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpenUrl,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("open_tool_link_$index")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("فتح صفحة التحميل")
                }

                IconButton(
                    onClick = onCopyUrl,
                    modifier = Modifier.testTag("copy_tool_link_$index")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "نسخ الرابط",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeFeedbackCard(
    passed: Boolean,
    feedbackAr: String,
    simulatedOutput: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("practice_feedback_card"),
        shape = RoundedCornerShape(14.dp),
        color = if (passed) RawajSuccessContainer else RawajErrorContainer,
        border = BorderStroke(
            width = 1.dp,
            color = (if (passed) RawajSuccess else RawajError).copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (passed) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                    contentDescription = if (passed) "الكود صحيح" else "ملاحظات على الكود",
                    tint = if (passed) RawajSuccess else RawajError,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = feedbackAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (passed) RawajSuccess else RawajError,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }

            if (simulatedOutput.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RawajCodeBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = RawajCodeString,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "مخرجات التشغيل المتوقعة:",
                                style = MaterialTheme.typography.labelSmall,
                                color = RawajCodeString
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = simulatedOutput,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    lineHeight = 18.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

