package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.curriculum.CodeEvaluationResult
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.LiveLabMode
import com.example.data.local.SavedStudentCode
import com.example.ui.components.DartAiReviewerSheet
import com.example.ui.components.DartCodePracticeEditor
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SandboxTemplate(
    val titleAr: String,
    val code: String
)

private val sandboxTemplates = listOf(
    SandboxTemplate(
        titleAr = "برنامج ترحيب",
        code = "void main() {\n  final academy = 'رواج كود';\n  print('أهلاً بك في مختبر \$academy الحر!');\n}"
    ),
    SandboxTemplate(
        titleAr = "قوائم و Map",
        code = "void main() {\n  final skills = ['Dart', 'Flutter', 'OOP'];\n  for (final skill in skills) {\n    print('مهارة: \$skill');\n  }\n}"
    ),
    SandboxTemplate(
        titleAr = "صنف OOP",
        code = "class Developer {\n  final String name;\n  Developer(this.name);\n  void greet() => print('المطور: \$name');\n}\n\nvoid main() {\n  Developer('سعد').greet();\n}"
    ),
    SandboxTemplate(
        titleAr = "Null Safety",
        code = "void main() {\n  String? track;\n  final active = track ?? 'مسار Flutter الشامل';\n  print(active);\n}"
    ),
    SandboxTemplate(
        titleAr = "Async & Future",
        code = "Future<String> fetchStatus() async => 'المختبر متصل بنجاح';\n\nFuture<void> main() async {\n  final status = await fetchStatus();\n  print(status);\n}"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DartSandboxScreen(
    savedCode: SavedStudentCode? = null,
    initialCodeOverride: String? = null,
    onSaveCodeDraft: (code: String, passed: Boolean, output: String, syncCloud: Boolean) -> Unit = { _, _, _, _ -> },
    onOpenWebAndPythonLab: (LiveLabMode) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val aiViewModel: DartCodeAiViewModel = viewModel()
    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val practiceGradeState by aiViewModel.practiceGradeState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        aiViewModel.resetState()
    }

    var selectedTemplateIndex by remember { mutableIntStateOf(0) }
    var hasUserEdited by remember { mutableStateOf(false) }
    val defaultCode = initialCodeOverride?.takeIf { it.isNotBlank() }
        ?: savedCode?.code
        ?: sandboxTemplates.first().code
    var codeValue by remember(initialCodeOverride) {
        mutableStateOf(TextFieldValue(defaultCode, TextRange(defaultCode.length)))
    }

    LaunchedEffect(savedCode?.entryId, savedCode?.code, initialCodeOverride) {
        if (!hasUserEdited && initialCodeOverride.isNullOrBlank() && savedCode != null && savedCode.code != codeValue.text) {
            codeValue = TextFieldValue(savedCode.code, TextRange(savedCode.code.length))
        }
    }

    LaunchedEffect(codeValue.text, hasUserEdited) {
        if (hasUserEdited && codeValue.text.isNotBlank()) {
            delay(700L)
            onSaveCodeDraft(codeValue.text, false, "", false)
        }
    }

    var showHint by remember { mutableStateOf(false) }
    var localEvalResult by remember { mutableStateOf<CodeEvaluationResult?>(null) }
    var showAiSheet by remember { mutableStateOf(false) }
    var copiedCode by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    val isSandboxPassed = savedCode?.passed == true ||
        localEvalResult?.passed == true ||
        (practiceGradeState as? PracticeGradeUiState.Result)?.passed == true

    val savedStatusLabel = when {
        savedCode?.passed == true -> "تم حفظ آخر تجربة ناجحة تلقائياً ✓"
        savedCode != null -> "تم حفظ مسودتك في المختبر الحر تلقائياً"
        else -> null
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "مختبر Dart الحر",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "مساحة حرة لكتابة وتجربة أي كود Dart مع حفظ تلقائي",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("sandbox_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(codeValue.text))
                            copiedCode = true
                            scope.launch {
                                snackbarHostState.showSnackbar("تم نسخ كود المختبر إلى الحافظة")
                            }
                        },
                        modifier = Modifier.testTag("sandbox_copy_code_button")
                    ) {
                        Icon(
                            imageVector = if (copiedCode) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "نسخ الكود",
                            tint = if (copiedCode) RawajSuccess else MaterialTheme.colorScheme.primary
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
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "sandbox_web_python_switcher") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "هل تريد معاينة صفحات الويب أو تشغيل بايثون؟",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { onOpenWebAndPythonLab(LiveLabMode.WEB_LIVE) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sandbox_switch_to_web_live"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("معاينة الويب الحية")
                                }
                                OutlinedButton(
                                    onClick = { onOpenWebAndPythonLab(LiveLabMode.PYTHON_LAB) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("sandbox_switch_to_python_lab"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Terminal,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("مختبر بايثون")
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, RawajCyan.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RawajCyan.copy(alpha = 0.14f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Terminal,
                                        contentDescription = null,
                                        tint = RawajCyan,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                                Text(
                                    text = "قوالب انطلاق سريعة للتجربة:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(sandboxTemplates) { idx, template ->
                                    FilterChip(
                                        selected = selectedTemplateIndex == idx,
                                        onClick = {
                                            selectedTemplateIndex = idx
                                            hasUserEdited = true
                                            copiedCode = false
                                            codeValue = TextFieldValue(
                                                template.code,
                                                TextRange(template.code.length)
                                            )
                                            localEvalResult = null
                                            aiViewModel.resetPracticeGrade()
                                        },
                                        label = { Text(template.titleAr) },
                                        modifier = Modifier.testTag("sandbox_template_$idx")
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isSandboxPassed) RawajSuccess.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DartCodePracticeEditor(
                                taskPromptAr = "اكتب أو عدّل أي كود Dart تريده بحرية هنا، وافحص البنية والمخرجات فوراً أو نفّذه بالذكاء الاصطناعي.",
                                hintAr = "تأكد من وجود void main() { ... } أو Future<void> main() async { ... } مع أمر print(...) لطباعة المخرجات.",
                                starterCode = sandboxTemplates[selectedTemplateIndex].code,
                                codeValue = codeValue,
                                onCodeValueChange = { updated ->
                                    hasUserEdited = true
                                    copiedCode = false
                                    codeValue = updated
                                    localEvalResult = null
                                    if (practiceGradeState !is PracticeGradeUiState.Idle) {
                                        aiViewModel.resetPracticeGrade()
                                    }
                                },
                                showHint = showHint,
                                onToggleHint = { showHint = !showHint },
                                onResetCode = {
                                    hasUserEdited = true
                                    copiedCode = false
                                    val template = sandboxTemplates[selectedTemplateIndex].code
                                    codeValue = TextFieldValue(template, TextRange(template.length))
                                    localEvalResult = null
                                    aiViewModel.resetPracticeGrade()
                                },
                                localEvalResult = localEvalResult,
                                practiceGradeState = practiceGradeState,
                                primaryButtonLabel = "فحص البنية وتشغيل المعاينة",
                                onCheckLocal = {
                                    aiViewModel.resetPracticeGrade()
                                    val result = DartPracticeEvaluator.evaluateSandboxCode(codeValue.text)
                                    localEvalResult = result
                                    onSaveCodeDraft(
                                        codeValue.text,
                                        result.passed,
                                        result.simulatedOutput,
                                        result.passed
                                    )
                                },
                                onGradeWithAi = {
                                    localEvalResult = null
                                    aiViewModel.gradePracticeCode(
                                        lessonTitle = "مختبر Dart الحر",
                                        taskPrompt = "افحص كود Dart التالي في المختبر الحر، وتحقق من خلوه من الأخطاء التركيبية والمنطقية، وتوقع مخرجاته الدقيقة.",
                                        studentCode = codeValue.text,
                                        onPassed = {},
                                        onEvaluated = { passed, simOutput ->
                                            onSaveCodeDraft(
                                                codeValue.text,
                                                passed,
                                                simOutput,
                                                passed
                                            )
                                        }
                                    )
                                },
                                isTaskPassed = isSandboxPassed,
                                savedStatusLabel = savedStatusLabel,
                                trainerFeedbackNote = savedCode?.adminNote?.takeIf { it.isNotBlank() },
                                testTagPrefix = "sandbox"
                            )

                            FilledTonalButton(
                                onClick = { showAiSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("sandbox_open_ai_sheet_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("شرح وتحسين الكود خطوة بخطوة مع المساعد الذكي")
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showAiSheet) {
        DartAiReviewerSheet(
            initialCode = codeValue.text,
            contextTitle = "مختبر Dart الحر",
            uiState = aiUiState,
            onAnalyze = { code, mode, question ->
                aiViewModel.analyzeCode(
                    code = code,
                    contextTitle = "مختبر Dart الحر",
                    mode = mode,
                    customQuestion = question
                )
            },
            onDismiss = { showAiSheet = false }
        )
    }
}
