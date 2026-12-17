package com.example.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DeepDiveSection
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.YouTubeLinkHelper
import com.example.data.model.UiState
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajErrorContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

fun LazyListScope.adminLessonsTabItems(
    lessonsState: UiState<List<AdminLessonItem>>,
    lessonSearch: String,
    levelFilter: String,
    actionLoading: Boolean,
    onSearchChange: (String) -> Unit,
    onLevelFilterChange: (String) -> Unit,
    onCreateNew: (LevelId, Int) -> Unit,
    onCreateNewVideo: (LevelId, Int) -> Unit,
    onEdit: (AdminLessonItem) -> Unit,
    onToggleCustomActive: (AdminLessonItem) -> Unit,
    onRequestDeleteOrRevert: (AdminLessonItem) -> Unit
) {
    val currentLessons = (lessonsState as? UiState.Success)?.data.orEmpty()
    val targetLevel = LevelId.entries.firstOrNull { it.id == levelFilter } ?: LevelId.BEGINNER
    val nextOrderForLevel = (currentLessons
        .filter { it.lesson.levelId == targetLevel }
        .maxOfOrNull { it.lesson.orderInLevel } ?: 0) + 1
    val videoLessonCount = currentLessons.count { YouTubeLinkHelper.isValidYouTubeUrl(it.lesson.videoUrl) }

    item {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = "إدارة دروس المنهج والفيديو",
                    style = MaterialTheme.typography.titleMedium,
                    color = AdminPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "عدّل الدروس الحالية أو أضف دروساً نصية أو دروس فيديو مرتبطة بيوتيوب لتظهر فوراً للطلاب",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onCreateNewVideo(targetLevel, nextOrderForLevel.coerceIn(1, 100)) },
                    colors = ButtonDefaults.buttonColors(containerColor = RawajError),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_add_video_lesson_button")
                ) {
                    Icon(Icons.Default.OndemandVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("إضافة درس فيديو")
                }
                OutlinedButton(
                    onClick = { onCreateNew(targetLevel, nextOrderForLevel.coerceIn(1, 100)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("admin_add_lesson_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("درس جديد")
                }
            }
        }
    }

    item {
        OutlinedTextField(
            value = lessonSearch,
            onValueChange = onSearchChange,
            placeholder = { Text("ابحث بعنوان الدرس أو رابط الفيديو أو المفهوم...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (lessonSearch.isNotBlank()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.testTag("clear_admin_lessons_search")
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "مسح البحث")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_lessons_search")
        )
    }

    item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val opts = listOf(
                "all" to "الكل (${currentLessons.size})",
                "video" to "فيديو يوتيوب ($videoLessonCount)"
            ) +
                LevelId.entries.map { lvl ->
                    lvl.id to "${lvl.badgeLabel} (${currentLessons.count { it.lesson.levelId == lvl }})"
                }
            items(opts) { (key, label) ->
                FilterChip(
                    selected = levelFilter == key,
                    onClick = { onLevelFilterChange(key) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("admin_lesson_filter_$key")
                )
            }
        }
    }

    when (lessonsState) {
        UiState.Loading -> item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> item {
            Text(lessonsState.message, color = RawajError)
        }
        is UiState.Success -> {
            val q = lessonSearch.trim().lowercase()
            val filtered = lessonsState.data.filter { item ->
                val matchesLevel = when (levelFilter) {
                    "all" -> true
                    "video" -> YouTubeLinkHelper.isValidYouTubeUrl(item.lesson.videoUrl)
                    else -> item.lesson.levelId.id == levelFilter
                }
                val matchesQuery = q.isBlank() ||
                    item.lesson.title.lowercase().contains(q) ||
                    item.lesson.subtitle.lowercase().contains(q) ||
                    item.lesson.coreConcept.lowercase().contains(q) ||
                    item.lesson.videoUrl.orEmpty().lowercase().contains(q) ||
                    item.lesson.id.lowercase().contains(q)
                matchesLevel && matchesQuery
            }
            if (filtered.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = AdminPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "لا توجد دروس مطابقة للتصفية الحالية",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.lesson.id }) { item ->
                    AdminLessonCard(
                        item = item,
                        actionLoading = actionLoading,
                        onEdit = { onEdit(item) },
                        onToggleCustomActive = { onToggleCustomActive(item) },
                        onDeleteOrRevert = { onRequestDeleteOrRevert(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminLessonCard(
    item: AdminLessonItem,
    actionLoading: Boolean,
    onEdit: () -> Unit,
    onToggleCustomActive: () -> Unit,
    onDeleteOrRevert: () -> Unit
) {
    val lesson = item.lesson
    val validVideoUrl = lesson.videoUrl?.takeIf { YouTubeLinkHelper.isValidYouTubeUrl(it) }
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_lesson_card_${lesson.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            1.dp,
            when {
                !item.isBuiltin && !item.cloudActive -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                item.hasCloudOverride -> AdminAccent.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            }
        )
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = lesson.levelId.badgeLabel,
                        containerColor = AdminPrimary.copy(alpha = 0.1f),
                        contentColor = AdminPrimary
                    )
                    if (validVideoUrl != null) {
                        StatusBadge(
                            text = "فيديو يوتيوب",
                            containerColor = RawajErrorContainer,
                            contentColor = RawajError,
                            icon = Icons.Default.OndemandVideo
                        )
                    }
                    when {
                        !item.isBuiltin -> {
                            StatusBadge(
                                text = "درس مضاف",
                                containerColor = RawajCyanContainer,
                                contentColor = RawajCyan
                            )
                            StatusBadge(
                                text = if (item.cloudActive) "منشور" else "مسودة",
                                containerColor = if (item.cloudActive) RawajSuccessContainer else RawajWarningContainer,
                                contentColor = if (item.cloudActive) RawajSuccess else RawajWarning
                            )
                        }
                        item.hasCloudOverride -> {
                            StatusBadge(
                                text = "معدّل سحابياً",
                                containerColor = RawajGoldContainer,
                                contentColor = RawajGold
                            )
                        }
                        else -> {
                            StatusBadge(
                                text = "منهج أساسي",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = "ترتيب #${lesson.orderInLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = lesson.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (validVideoUrl != null) {
                Surface(
                    onClick = {
                        if (YouTubeLinkHelper.isValidYouTubeUrl(validVideoUrl)) {
                            runCatching { uriHandler.openUri(validVideoUrl) }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = RawajErrorContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_open_video_${lesson.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OndemandVideo,
                            contentDescription = null,
                            tint = RawajError,
                            modifier = Modifier.size(18.dp)
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = YouTubeLinkHelper.displayLabel(validVideoUrl),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                color = RawajError,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "فتح الفيديو على يوتيوب",
                            tint = RawajError,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = "${lesson.durationMinutes} دقيقة • ${lesson.deepDiveSections.size} أقسام شرح" +
                    if (validVideoUrl != null) " • مرتبط بفيديو يوتيوب" else "",
                style = MaterialTheme.typography.labelSmall,
                color = AdminPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    enabled = !actionLoading,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_edit_lesson_${lesson.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تعديل الدرس")
                }

                if (!item.isBuiltin) {
                    OutlinedButton(
                        onClick = onToggleCustomActive,
                        enabled = !actionLoading,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("admin_toggle_lesson_${lesson.id}")
                    ) {
                        Icon(
                            imageVector = if (item.cloudActive) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (item.cloudActive) "إخفاء" else "نشر")
                    }
                }

                if (!item.isBuiltin || item.hasCloudOverride) {
                    IconButton(
                        onClick = onDeleteOrRevert,
                        enabled = !actionLoading,
                        modifier = Modifier.testTag("admin_delete_lesson_${lesson.id}")
                    ) {
                        Icon(
                            imageVector = if (item.isBuiltin) Icons.Default.Restore else Icons.Default.Delete,
                            contentDescription = if (item.isBuiltin) "استعادة الأصلي" else "حذف الدرس",
                            tint = if (item.isBuiltin) RawajGold else RawajError
                        )
                    }
                }
            }
        }
    }
}

private data class EditableSectionState(
    val title: String = "",
    val explanation: String = "",
    val tip: String = ""
)

@Composable
fun AdminLessonEditorDialog(
    editingItem: AdminLessonItem?,
    defaultLevelId: LevelId,
    suggestedOrder: Int,
    initialVideoMode: Boolean = false,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
        videoUrl: String
    ) -> Unit
) {
    val baseLesson: DartLesson? = editingItem?.lesson
    val isBuiltin = editingItem?.isBuiltin == true
    val isNewVideoMode = editingItem == null && initialVideoMode
    val uriHandler = LocalUriHandler.current

    var levelId by remember(editingItem) { mutableStateOf(baseLesson?.levelId ?: defaultLevelId) }
    var orderInLevel by remember(editingItem) {
        mutableIntStateOf((baseLesson?.orderInLevel ?: suggestedOrder).coerceIn(1, 100))
    }
    var durationMinutes by remember(editingItem) {
        mutableIntStateOf((baseLesson?.durationMinutes ?: 15).coerceIn(1, 240))
    }
    var title by remember(editingItem) { mutableStateOf(baseLesson?.title.orEmpty()) }
    var subtitle by remember(editingItem) { mutableStateOf(baseLesson?.subtitle.orEmpty()) }
    var videoUrl by remember(editingItem, initialVideoMode) {
        mutableStateOf(baseLesson?.videoUrl.orEmpty())
    }
    var coreConcept by remember(editingItem, initialVideoMode) {
        mutableStateOf(
            baseLesson?.coreConcept
                ?: if (isNewVideoMode) {
                    "شاهد شرح الدرس بالفيديو على يوتيوب ثم طبّق المثال العملي بلغة Dart في المختبر أدناه."
                } else {
                    ""
                }
        )
    }

    val sections = remember(editingItem, initialVideoMode) {
        mutableStateListOf<EditableSectionState>().apply {
            val existing = baseLesson?.deepDiveSections.orEmpty()
            if (existing.isEmpty()) {
                if (isNewVideoMode) {
                    add(
                        EditableSectionState(
                            title = "ملخص درس الفيديو",
                            explanation = "تابع الشرح المرئي على يوتيوب خطوة بخطوة وطبّق الأمثلة العملية لترسيخ المفهوم.",
                            tip = "أوقف الفيديو عند كل مثال وجرّب كتابة الكود بنفسك."
                        )
                    )
                } else {
                    add(EditableSectionState(title = "مفهوم أساسي", explanation = "", tip = ""))
                }
            } else {
                existing.forEach { sec ->
                    add(EditableSectionState(title = sec.title, explanation = sec.explanation, tip = sec.tip))
                }
            }
        }
    }

    var codeExample by remember(editingItem) {
        mutableStateOf(
            baseLesson?.codeExample
                ?: "void main() {\n  print('مرحباً بك في Rawaj Dart');\n}"
        )
    }
    var expectedOutput by remember(editingItem) {
        mutableStateOf(baseLesson?.expectedOutput ?: "مرحباً بك في Rawaj Dart")
    }

    var quizQuestion by remember(editingItem, initialVideoMode) {
        mutableStateOf(
            baseLesson?.quiz?.question
                ?: if (isNewVideoMode) {
                    "طبّق الفكرة الأساسية التي شاهدتها في درس الفيديو داخل دالة main() واطبع النتيجة باستخدام print()."
                } else {
                    ""
                }
        )
    }
    val preservedOptions = remember(editingItem) {
        baseLesson?.quiz?.options?.map { it.trim() }?.filter { it.isNotEmpty() }?.takeIf { it.size in 2..6 }
            ?: listOf("تطبيق عملي بالكود", "تقييم برمجي")
    }
    val preservedCorrectIndex = remember(editingItem, preservedOptions) {
        (baseLesson?.quiz?.correctIndex ?: 0).coerceIn(0, preservedOptions.lastIndex)
    }
    var quizExplanationAr by remember(editingItem, initialVideoMode) {
        mutableStateOf(
            baseLesson?.quiz?.explanationAr
                ?: if (isNewVideoMode) {
                    "راجع الشرح في الفيديو ثم تأكد من كتابة دالة main() وجملة print() بشكل صحيح."
                } else {
                    ""
                }
        )
    }
    var active by remember(editingItem) {
        mutableStateOf(if (isBuiltin) true else (editingItem?.cloudActive ?: true))
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 700.dp)
                .heightIn(max = 780.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isNewVideoMode -> "إضافة درس فيديو (يوتيوب)"
                                editingItem == null -> "إضافة درس جديد للمنهج"
                                isBuiltin -> "تعديل درس المنهج: ${editingItem.lesson.title}"
                                else -> "تعديل الدرس المضاف"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isNewVideoMode) RawajError else AdminPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isNewVideoMode) {
                            Text(
                                text = "أدخل عنوان الدرس ورابط يوتيوب ليتمكن الطلاب من فتح الفيديو مباشرة، مع إمكانية تعديل الملخص والكود",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (isBuiltin) {
                            Text(
                                text = "سيتم حفظ التعديلات كنسخة مخصصة ويمكنك استعادة الأصل في أي وقت",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق")
                    }
                }

                HorizontalDivider()

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("المستوى الدراسي:", style = MaterialTheme.typography.labelMedium, color = AdminPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LevelId.entries) { lvl ->
                            FilterChip(
                                selected = levelId == lvl,
                                onClick = { levelId = lvl },
                                enabled = !isBuiltin,
                                label = { Text(lvl.titleAr) },
                                modifier = Modifier.testTag("lesson_editor_level_${lvl.id}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("ترتيب الدرس في المستوى", style = MaterialTheme.typography.labelSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { if (orderInLevel > 1) orderInLevel-- },
                                    shape = RoundedCornerShape(8.dp)
                                ) { Text("-") }
                                Text(
                                    text = orderInLevel.toString(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = { if (orderInLevel < 100) orderInLevel++ },
                                    shape = RoundedCornerShape(8.dp)
                                ) { Text("+") }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("المدة التقديرية (دقيقة)", style = MaterialTheme.typography.labelSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { durationMinutes = (durationMinutes - 5).coerceAtLeast(1) },
                                    shape = RoundedCornerShape(8.dp)
                                ) { Text("-5") }
                                Text(
                                    text = "$durationMinutes د",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = { durationMinutes = (durationMinutes + 5).coerceAtMost(240) },
                                    shape = RoundedCornerShape(8.dp)
                                ) { Text("+5") }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 120) title = it },
                        label = { Text("عنوان الدرس *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_title_input")
                    )

                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { if (it.length <= 240) subtitle = it },
                        label = { Text("الوصف المختصر *") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_subtitle_input")
                    )

                    // YouTube Video Lesson URL Section
                    val normalizedPreviewUrl = YouTubeLinkHelper.normalizeYouTubeUrl(videoUrl)
                    val isVideoUrlEntered = normalizedPreviewUrl.isNotEmpty()
                    val isVideoUrlValid = !isVideoUrlEntered || YouTubeLinkHelper.isValidYouTubeUrl(normalizedPreviewUrl)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isNewVideoMode || isVideoUrlEntered) {
                                RawajErrorContainer.copy(alpha = 0.42f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (!isVideoUrlValid) {
                                RawajError
                            } else if (isNewVideoMode || isVideoUrlEntered) {
                                RawajError.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        imageVector = Icons.Default.OndemandVideo,
                                        contentDescription = null,
                                        tint = RawajError,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (isNewVideoMode) {
                                            "رابط درس الفيديو على يوتيوب *"
                                        } else {
                                            "رابط فيديو يوتيوب للدرس (اختياري)"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RawajError,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (isVideoUrlEntered && isVideoUrlValid) {
                                    TextButton(
                                        onClick = {
                                            if (YouTubeLinkHelper.isValidYouTubeUrl(normalizedPreviewUrl)) {
                                                runCatching { uriHandler.openUri(normalizedPreviewUrl) }
                                            }
                                        },
                                        modifier = Modifier.testTag("test_youtube_link_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("تجربة الرابط")
                                    }
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                OutlinedTextField(
                                    value = videoUrl,
                                    onValueChange = { if (it.length <= YouTubeLinkHelper.MAX_URL_LENGTH) videoUrl = it },
                                    placeholder = { Text("https://youtu.be/... أو https://www.youtube.com/watch?v=...") },
                                    singleLine = true,
                                    isError = !isVideoUrlValid,
                                    supportingText = {
                                        Text(
                                            text = when {
                                                !isVideoUrlValid -> "يرجى إدخال رابط يوتيوب صحيح (youtube.com أو youtu.be)"
                                                isVideoUrlEntered -> "رابط يوتيوب صالح ✓ سيُوجَّه الطالب إلى الدرس على يوتيوب عند النقر"
                                                else -> "عند إضافة رابط، سيظهر زر مشاهدة مباشر يفتح الدرس على يوتيوب"
                                            },
                                            color = when {
                                                !isVideoUrlValid -> RawajError
                                                isVideoUrlEntered -> RawajSuccess
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    },
                                    trailingIcon = {
                                        if (videoUrl.isNotBlank()) {
                                            IconButton(
                                                onClick = { videoUrl = "" },
                                                modifier = Modifier.testTag("clear_lesson_video_url_button")
                                            ) {
                                                Icon(Icons.Default.Clear, contentDescription = "مسح الرابط")
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("lesson_video_url_input")
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = coreConcept,
                        onValueChange = { if (it.length <= 2000) coreConcept = it },
                        label = { Text("الفكرة الجوهرية للدرس (10 أحرف على الأقل) *") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_concept_input")
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "أقسام الشرح العميق (${sections.size}/10)",
                            style = MaterialTheme.typography.labelLarge,
                            color = AdminPrimary
                        )
                        if (sections.size < 10) {
                            TextButton(
                                onClick = {
                                    sections.add(EditableSectionState(title = "قسم إضافي ${sections.size + 1}"))
                                },
                                modifier = Modifier.testTag("add_deep_dive_section_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إضافة قسم شرح")
                            }
                        }
                    }

                    sections.forEachIndexed { idx, sec ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "قسم الشرح #${idx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AdminPrimary
                                    )
                                    if (sections.size > 1) {
                                        IconButton(onClick = { sections.removeAt(idx) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "حذف القسم",
                                                tint = RawajError,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = sec.title,
                                    onValueChange = {
                                        if (it.length <= 120) sections[idx] = sec.copy(title = it)
                                    },
                                    label = { Text("عنوان القسم *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = sec.explanation,
                                    onValueChange = {
                                        if (it.length <= 1500) sections[idx] = sec.copy(explanation = it)
                                    },
                                    label = { Text("الشرح التفصيلي *") },
                                    minLines = 2,
                                    maxLines = 5,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = sec.tip,
                                    onValueChange = {
                                        if (it.length <= 400) sections[idx] = sec.copy(tip = it)
                                    },
                                    label = { Text("نصيحة عملية (اختياري)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text("مختبر كود Dart:", style = MaterialTheme.typography.labelLarge, color = AdminPrimary)

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = codeExample,
                            onValueChange = { if (it.length <= 5000) codeExample = it },
                            label = { Text("Dart Code Example *") },
                            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                            minLines = 4,
                            maxLines = 10,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_code_input")
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedTextField(
                            value = expectedOutput,
                            onValueChange = { if (it.length <= 2000) expectedOutput = it },
                            label = { Text("Expected Console Output") },
                            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                            minLines = 2,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_output_input")
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "التطبيق العملي (يكتب الطالب الكود بنفسه):",
                        style = MaterialTheme.typography.labelLarge,
                        color = AdminPrimary
                    )

                    OutlinedTextField(
                        value = quizQuestion,
                        onValueChange = { if (it.length <= 300) quizQuestion = it },
                        label = { Text("وصف المهمة البرمجية المطلوبة من الطالب *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_quiz_question_input")
                    )

                    OutlinedTextField(
                        value = quizExplanationAr,
                        onValueChange = { if (it.length <= 500) quizExplanationAr = it },
                        label = { Text("تلميح أو إرشاد لحل المهمة *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_quiz_explanation_input")
                    )

                    if (!isBuiltin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("نشر الدرس للطلاب فوراً", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = active, onCheckedChange = { active = it })
                        }
                    }

                    validationError?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = err,
                                color = RawajError,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }
                }

                HorizontalDivider()

                // Sticky Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            val cleanSubtitle = subtitle.trim()
                            val cleanVideoUrl = YouTubeLinkHelper.normalizeYouTubeUrl(videoUrl)
                            val cleanConcept = coreConcept.trim()
                            val cleanCode = codeExample.trim()
                            val cleanOutput = expectedOutput.trim()
                            val cleanQuestion = quizQuestion.trim()
                            val cleanExplanation = quizExplanationAr.trim()
                            val cleanedSections = sections.map {
                                DeepDiveSection(
                                    title = it.title.trim(),
                                    explanation = it.explanation.trim(),
                                    tip = it.tip.trim()
                                )
                            }
                            val hasInvalidSection = cleanedSections.isEmpty() ||
                                cleanedSections.any { it.title.length < 2 || it.explanation.length < 5 }

                            when {
                                cleanTitle.length < 3 ->
                                    validationError = "عنوان الدرس يجب أن يكون 3 أحرف على الأقل."
                                cleanSubtitle.length < 3 ->
                                    validationError = "الوصف المختصر يجب أن يكون 3 أحرف على الأقل."
                                isNewVideoMode && cleanVideoUrl.isEmpty() ->
                                    validationError = "يرجى إدخال رابط الدرس على يوتيوب."
                                cleanVideoUrl.isNotEmpty() && !YouTubeLinkHelper.isValidYouTubeUrl(cleanVideoUrl) ->
                                    validationError = "رابط الفيديو غير صالح؛ استخدم رابط يوتيوب رسمي (youtube.com أو youtu.be)."
                                cleanConcept.length < 10 ->
                                    validationError = "الفكرة الجوهرية يجب أن تكون 10 أحرف على الأقل."
                                hasInvalidSection ->
                                    validationError = "تأكد أن لكل قسم شرح عنواناً (حرفان+) وشرحاً تفصيلياً (5 أحرف+)."
                                cleanCode.length < 5 ->
                                    validationError = "كود Dart يجب أن يكون 5 أحرف على الأقل."
                                cleanQuestion.length < 5 ->
                                    validationError = "وصف المهمة البرمجية يجب أن يكون 5 أحرف على الأقل."
                                cleanExplanation.length < 5 ->
                                    validationError = "تلميح الحل يجب أن يكون 5 أحرف على الأقل."
                                else -> {
                                    validationError = null
                                    onSave(
                                        editingItem,
                                        levelId,
                                        orderInLevel,
                                        cleanTitle,
                                        cleanSubtitle,
                                        durationMinutes,
                                        cleanConcept,
                                        cleanedSections,
                                        cleanCode,
                                        cleanOutput,
                                        cleanQuestion,
                                        preservedOptions,
                                        preservedCorrectIndex,
                                        cleanExplanation,
                                        active,
                                        cleanVideoUrl
                                    )
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNewVideoMode) RawajError else AdminPrimary
                        ),
                        modifier = Modifier.testTag("save_lesson_button")
                    ) {
                        Text(
                            when {
                                isNewVideoMode -> "إضافة درس الفيديو"
                                editingItem == null -> "إضافة الدرس"
                                else -> "حفظ التعديلات"
                            }
                        )
                    }
                }
            }
        }
    }
}
