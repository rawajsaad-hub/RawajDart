package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.LiveLabMode
import com.example.data.curriculum.PythonRunResult
import com.example.data.curriculum.PythonSandboxRunner
import com.example.data.curriculum.WebPreviewSandboxEngine
import com.example.ui.components.LiveWebPreviewPane
import com.example.ui.components.PreviewConsoleEntry
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebAndPythonPreviewLabScreen(
    initialMode: LiveLabMode = LiveLabMode.WEB_LIVE,
    initialWebTemplateId: String? = null,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeMode by remember(initialMode) { mutableStateOf(initialMode) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    // Web Live Preview State
    val initialWebIndex = remember(initialWebTemplateId) {
        WebPreviewSandboxEngine.templates.indexOfFirst { it.id == initialWebTemplateId }.takeIf { it >= 0 } ?: 0
    }
    var selectedWebTemplateIdx by remember(initialWebIndex) { mutableIntStateOf(initialWebIndex) }
    var htmlCode by remember(initialWebIndex) { mutableStateOf(WebPreviewSandboxEngine.templates[initialWebIndex].html) }
    var cssCode by remember(initialWebIndex) { mutableStateOf(WebPreviewSandboxEngine.templates[initialWebIndex].css) }
    var jsCode by remember(initialWebIndex) { mutableStateOf(WebPreviewSandboxEngine.templates[initialWebIndex].js) }
    var includeBootstrap by remember(initialWebIndex) { mutableStateOf(WebPreviewSandboxEngine.templates[initialWebIndex].includeBootstrap5) }
    var rtlPreview by remember { mutableStateOf(true) }
    var activeWebTab by remember { mutableIntStateOf(0) } // 0=HTML, 1=CSS, 2=JS
    var mobileViewMode by remember { mutableIntStateOf(0) } // 0=Both, 1=Code, 2=Preview
    var refreshNonce by remember { mutableIntStateOf(0) }
    val consoleLogs = remember { mutableStateListOf<PreviewConsoleEntry>() }

    var debouncedHtmlDoc by remember {
        mutableStateOf(
            WebPreviewSandboxEngine.buildSandboxedDocument(
                html = htmlCode,
                css = cssCode,
                js = jsCode,
                includeBootstrap5 = includeBootstrap,
                rtl = rtlPreview
            )
        )
    }

    LaunchedEffect(htmlCode, cssCode, jsCode, includeBootstrap, rtlPreview) {
        delay(260L)
        debouncedHtmlDoc = WebPreviewSandboxEngine.buildSandboxedDocument(
            html = htmlCode,
            css = cssCode,
            js = jsCode,
            includeBootstrap5 = includeBootstrap,
            rtl = rtlPreview
        )
    }

    // Python Interactive Lab State
    var selectedPyTemplateIdx by remember { mutableIntStateOf(0) }
    var pythonCode by remember { mutableStateOf(PythonSandboxRunner.templates.first().code) }
    var pythonResult by remember {
        mutableStateOf<PythonRunResult?>(PythonSandboxRunner.run(PythonSandboxRunner.templates.first().code))
    }

    var copiedFlag by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = activeMode.titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeMode.badgeAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("live_lab_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val textToCopy = if (activeMode == LiveLabMode.WEB_LIVE) {
                                debouncedHtmlDoc
                            } else {
                                pythonCode
                            }
                            clipboard.setText(AnnotatedString(textToCopy))
                            copiedFlag = true
                            scope.launch {
                                snackbarHostState.showSnackbar("تم نسخ الكود إلى الحافظة ✓")
                            }
                        },
                        modifier = Modifier.testTag("live_lab_copy_button")
                    ) {
                        Icon(
                            imageVector = if (copiedFlag) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "نسخ الكود",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RawajPlumDeep,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1120.dp)
            ) {
                val isWideSplit = maxWidth >= 780.dp

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("live_lab_scroll_container"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Mode Switcher (Web Live Preview vs Python Interactive Lab)
                    item(key = "live_lab_mode_switcher") {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            LiveLabMode.entries.forEachIndexed { idx, mode ->
                                SegmentedButton(
                                    selected = activeMode == mode,
                                    onClick = {
                                        activeMode = mode
                                        copiedFlag = false
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = LiveLabMode.entries.size
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = if (mode == LiveLabMode.WEB_LIVE) Icons.Default.Web else Icons.Default.Terminal,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("live_lab_mode_${mode.id}")
                                ) {
                                    Text(
                                        text = if (mode == LiveLabMode.WEB_LIVE) "معاينة الويب الحية" else "مختبر بايثون",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (activeMode == LiveLabMode.WEB_LIVE) {
                        // 2a. Web Starter Templates & Options Card
                        item(key = "web_templates_card") {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "قوالب ويب جاهزة للمعاينة الفورية:",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(WebPreviewSandboxEngine.templates) { idx, tpl ->
                                            FilterChip(
                                                selected = selectedWebTemplateIdx == idx,
                                                onClick = {
                                                    selectedWebTemplateIdx = idx
                                                    htmlCode = tpl.html
                                                    cssCode = tpl.css
                                                    jsCode = tpl.js
                                                    includeBootstrap = tpl.includeBootstrap5
                                                    consoleLogs.clear()
                                                    refreshNonce++
                                                    copiedFlag = false
                                                },
                                                label = { Text(tpl.titleAr) },
                                                modifier = Modifier.testTag("web_lab_template_${tpl.id}")
                                            )
                                        }
                                    }

                                    // Bootstrap 5 RTL + RTL direction toggles
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            FilterChip(
                                                selected = includeBootstrap,
                                                onClick = { includeBootstrap = !includeBootstrap },
                                                label = { Text(if (includeBootstrap) "Bootstrap 5 مفعّل ✓" else "تفعيل Bootstrap 5") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = Color(0xFF7952B3).copy(alpha = 0.16f),
                                                    selectedLabelColor = Color(0xFF7952B3)
                                                ),
                                                modifier = Modifier.testTag("web_lab_toggle_bootstrap")
                                            )
                                        }
                                        item {
                                            FilterChip(
                                                selected = rtlPreview,
                                                onClick = { rtlPreview = !rtlPreview },
                                                label = { Text(if (rtlPreview) "الاتجاه: عربي (RTL)" else "الاتجاه: LTR") },
                                                modifier = Modifier.testTag("web_lab_toggle_rtl")
                                            )
                                        }
                                        item {
                                            FilterChip(
                                                selected = false,
                                                onClick = {
                                                    val tpl = WebPreviewSandboxEngine.templates[selectedWebTemplateIdx]
                                                    htmlCode = tpl.html
                                                    cssCode = tpl.css
                                                    jsCode = tpl.js
                                                    includeBootstrap = tpl.includeBootstrap5
                                                    consoleLogs.clear()
                                                    refreshNonce++
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.RestartAlt,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                label = { Text("استعادة القالب") },
                                                modifier = Modifier.testTag("web_lab_reset_template")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Phone View Mode Switcher (Both / Code / Preview)
                        if (!isWideSplit) {
                            item(key = "web_phone_layout_switch") {
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                    val modes = listOf("معاينة + كود", "المحرر فقط", "المعاينة فقط")
                                    modes.forEachIndexed { idx, label ->
                                        SegmentedButton(
                                            selected = mobileViewMode == idx,
                                            onClick = { mobileViewMode = idx },
                                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                                            modifier = Modifier.testTag("web_lab_view_mode_$idx")
                                        ) {
                                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }

                        // 2b. Editor + Live Preview Workspace
                        item(key = "web_workspace") {
                            val editorPane: @Composable (Modifier) -> Unit = { mod ->
                                WebCodeEditorCard(
                                    activeTab = activeWebTab,
                                    onSelectTab = { activeWebTab = it },
                                    htmlCode = htmlCode,
                                    cssCode = cssCode,
                                    jsCode = jsCode,
                                    onHtmlChange = { htmlCode = it; copiedFlag = false },
                                    onCssChange = { cssCode = it; copiedFlag = false },
                                    onJsChange = { jsCode = it; copiedFlag = false },
                                    modifier = mod
                                )
                            }
                            val previewPane: @Composable (Modifier) -> Unit = { mod ->
                                LiveWebPreviewPane(
                                    htmlDocument = debouncedHtmlDoc,
                                    refreshNonce = refreshNonce,
                                    consoleLogs = consoleLogs,
                                    onConsoleMessage = { entry ->
                                        if (consoleLogs.size >= 25) consoleLogs.removeAt(0)
                                        consoleLogs.add(entry)
                                    },
                                    onClearConsole = { consoleLogs.clear() },
                                    onForceRefresh = {
                                        consoleLogs.clear()
                                        debouncedHtmlDoc = WebPreviewSandboxEngine.buildSandboxedDocument(
                                            html = htmlCode,
                                            css = cssCode,
                                            js = jsCode,
                                            includeBootstrap5 = includeBootstrap,
                                            rtl = rtlPreview
                                        )
                                        refreshNonce++
                                    },
                                    previewHeight = if (isWideSplit) 400.dp else if (mobileViewMode == 2) 440.dp else 290.dp,
                                    modifier = mod
                                )
                            }

                            if (isWideSplit) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    editorPane(Modifier.weight(1f))
                                    previewPane(Modifier.weight(1f))
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    if (mobileViewMode != 1) {
                                        previewPane(Modifier.fillMaxWidth())
                                    }
                                    if (mobileViewMode != 2) {
                                        editorPane(Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    } else {
                        // 3. Python Interactive Lab Mode
                        item(key = "python_templates_card") {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, Color(0xFF3776AB).copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "قوالب بايثون 3 جاهزة للتشغيل الفوري:",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF3776AB)
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(PythonSandboxRunner.templates) { idx, tpl ->
                                            FilterChip(
                                                selected = selectedPyTemplateIdx == idx,
                                                onClick = {
                                                    selectedPyTemplateIdx = idx
                                                    pythonCode = tpl.code
                                                    pythonResult = PythonSandboxRunner.run(tpl.code)
                                                    copiedFlag = false
                                                },
                                                label = { Text(tpl.titleAr) },
                                                modifier = Modifier.testTag("python_lab_template_${tpl.id}")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "python_editor_and_console") {
                            val pyEditorCard: @Composable (Modifier) -> Unit = { mod ->
                                Card(
                                    modifier = mod,
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFF3776AB).copy(alpha = 0.28f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Code,
                                                    contentDescription = null,
                                                    tint = Color(0xFF3776AB),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = "محرر Python 3 (main.py)",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    val tpl = PythonSandboxRunner.templates[selectedPyTemplateIdx]
                                                    pythonCode = tpl.code
                                                    pythonResult = PythonSandboxRunner.run(tpl.code)
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("python_lab_reset_button"),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.RestartAlt,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("استعادة")
                                            }
                                        }

                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                            OutlinedTextField(
                                                value = pythonCode,
                                                onValueChange = {
                                                    pythonCode = it
                                                    copiedFlag = false
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 210.dp)
                                                    .testTag("python_lab_code_input"),
                                                textStyle = TextStyle(
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 13.5.sp,
                                                    lineHeight = 20.sp,
                                                    color = Color(0xFFF8FAFC)
                                                ),
                                                shape = RoundedCornerShape(14.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedContainerColor = Color(0xFF181422),
                                                    unfocusedContainerColor = Color(0xFF181422),
                                                    focusedBorderColor = Color(0xFF3776AB),
                                                    unfocusedBorderColor = Color(0xFF3776AB).copy(alpha = 0.45f),
                                                    cursorColor = RawajGold
                                                )
                                            )
                                        }

                                        Button(
                                            onClick = { pythonResult = PythonSandboxRunner.run(pythonCode) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp)
                                                .testTag("python_lab_run_button"),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF3776AB),
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("تشغيل كود بايثون وعرض المخرجات")
                                        }
                                    }
                                }
                            }

                            val pyOutputCard: @Composable (Modifier) -> Unit = { mod ->
                                PythonConsoleOutputCard(
                                    result = pythonResult,
                                    modifier = mod
                                )
                            }

                            if (isWideSplit) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    pyEditorCard(Modifier.weight(1.1f))
                                    pyOutputCard(Modifier.weight(0.9f))
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    pyEditorCard(Modifier.fillMaxWidth())
                                    pyOutputCard(Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun WebCodeEditorCard(
    activeTab: Int,
    onSelectTab: (Int) -> Unit,
    htmlCode: String,
    cssCode: String,
    jsCode: String,
    onHtmlChange: (String) -> Unit,
    onCssChange: (String) -> Unit,
    onJsChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("HTML", "CSS", "JS")
    val activeValue = when (activeTab) {
        0 -> htmlCode
        1 -> cssCode
        else -> jsCode
    }
    val activeSetter: (String) -> Unit = when (activeTab) {
        0 -> onHtmlChange
        1 -> onCssChange
        else -> onJsChange
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "محرر الكود المباشر",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "يتحدث التصميم تلقائياً",
                    style = MaterialTheme.typography.labelSmall,
                    color = RawajSuccess,
                    fontWeight = FontWeight.SemiBold
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = activeTab == idx,
                        onClick = { onSelectTab(idx) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                        modifier = Modifier.testTag("web_editor_tab_${label.lowercase()}")
                    ) {
                        Text(label, fontWeight = FontWeight.Bold)
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = activeValue,
                    onValueChange = activeSetter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp)
                        .testTag("web_editor_code_input"),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFFF8FAFC)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF181422),
                        unfocusedContainerColor = Color(0xFF181422),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        cursorColor = RawajGold
                    )
                )
            }
        }
    }
}

@Composable
private fun PythonConsoleOutputCard(
    result: PythonRunResult?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("python_lab_console_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF15101F),
        border = BorderStroke(
            1.dp,
            when {
                result == null -> Color(0xFF3776AB).copy(alpha = 0.4f)
                result.success -> RawajSuccess.copy(alpha = 0.65f)
                else -> RawajError.copy(alpha = 0.7f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = null,
                    tint = RawajGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "مخرجات بايثون (Python Output)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            if (result == null) {
                Text(
                    text = "اضغط «تشغيل كود بايثون» لعرض النتائج هنا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f)
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (result.success) RawajSuccessContainer.copy(alpha = 0.22f) else RawajError.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = result.statusMessageAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (result.success) Color(0xFF86EFAC) else Color(0xFFFCA5A5),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                if (result.outputLines.isNotEmpty()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0E0A16), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            result.outputLines.forEach { line ->
                                Text(
                                    text = ">>> $line",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFA7F3D0)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
