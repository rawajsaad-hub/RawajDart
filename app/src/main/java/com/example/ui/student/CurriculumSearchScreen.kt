package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumSearchEngine
import com.example.data.curriculum.CurriculumSearchResult
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.LessonStudyNote
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.SearchResultType
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

private val QUICK_SEARCH_TOPICS = listOf(
    "Null Safety",
    "Stream",
    "Isolate",
    "Sliver",
    "Riverpod",
    "BLoC",
    "CustomPainter",
    "MethodChannel",
    "RTL",
    "Keys"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CurriculumSearchScreen(
    dartLessonsByLevel: Map<LevelId, List<DartLesson>>,
    studyNotes: Collection<LessonStudyNote> = emptyList(),
    onOpenLesson: (DartLesson) -> Unit,
    onOpenInterviewQuestion: (String) -> Unit,
    onOpenFlashcard: (String) -> Unit,
    onOpenCheatSheet: (String) -> Unit,
    onOpenNoteLesson: (String) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<SearchResultType?>(null) }

    val allDartLessons = remember(dartLessonsByLevel) {
        dartLessonsByLevel.values.flatten()
    }

    val results = remember(query, selectedType, allDartLessons, studyNotes) {
        CurriculumSearchEngine.search(
            query = query,
            dartLessons = allDartLessons,
            flutterLessons = FlutterCurriculum.allLessons,
            studyNotes = studyNotes,
            filterType = selectedType
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "البحث الشامل في المنهج",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("curriculum_search_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "الرجوع",
                            tint = MaterialTheme.colorScheme.primary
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .testTag("curriculum_search_screen")
            ) {
            // Search bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن درس، Widget، كود، سؤال مقابلة أو بطاقة...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.testTag("clear_search_query_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "مسح البحث"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("curriculum_search_input")
            )

            // Type Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text("الكل") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("search_filter_all")
                )
                SearchResultType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                        label = { Text(type.labelAr) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("search_filter_${type.id}")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (query.trim().length < 2) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "مواضيع شائعة للبحث السريع",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QUICK_SEARCH_TOPICS.forEach { topic ->
                                    AssistChip(
                                        onClick = { query = topic },
                                        label = { Text(topic) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("quick_search_chip_$topic")
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "اكتب حرفين على الأقل للبحث الفوري عبر 38 درساً في Dart و Flutter، و 24 سؤال مقابلة، و 30 بطاقة مراجعة، و 24 مرجع Widget سريع.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (results.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "لا توجد نتائج مطابقة لـ «$query»",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "جرّب مصطلحاً أقصر مثل Stream أو BLoC أو Sliver أو Null Safety.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "عُثر على ${results.size} نتيجة",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(results, key = { it.resultId }) { result ->
                        SearchResultCard(
                            result = result,
                            onClick = {
                                when (result) {
                                    is CurriculumSearchResult.LessonMatch -> onOpenLesson(result.lesson)
                                    is CurriculumSearchResult.InterviewMatch -> onOpenInterviewQuestion(result.question.id)
                                    is CurriculumSearchResult.FlashcardMatch -> onOpenFlashcard(result.card.id)
                                    is CurriculumSearchResult.CheatSheetMatch -> onOpenCheatSheet(result.item.id)
                                    is CurriculumSearchResult.NoteMatch -> onOpenNoteLesson(result.note.lessonId)
                                }
                            }
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    result: CurriculumSearchResult,
    onClick: () -> Unit
) {
    val (icon, badgeContainer, badgeContent) = when (result.type) {
        SearchResultType.DART_LESSON -> Triple(
            Icons.AutoMirrored.Filled.MenuBook,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary
        )
        SearchResultType.FLUTTER_LESSON -> Triple(
            Icons.AutoMirrored.Filled.MenuBook,
            RawajCyanContainer,
            RawajCyan
        )
        SearchResultType.INTERVIEW -> Triple(
            Icons.Default.WorkOutline,
            RawajGoldContainer,
            RawajGold
        )
        SearchResultType.FLASHCARD -> Triple(
            Icons.Default.Style,
            RawajSuccessContainer,
            RawajSuccess
        )
        SearchResultType.CHEAT_SHEET -> Triple(
            Icons.Default.Widgets,
            RawajCyanContainer,
            RawajCyan
        )
        SearchResultType.NOTE -> Triple(
            Icons.Default.EditNote,
            RawajGoldContainer,
            RawajGold
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("search_result_${result.resultId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusBadge(
                text = result.badgeAr,
                containerColor = badgeContainer,
                contentColor = badgeContent,
                icon = icon
            )
            Text(
                text = result.titleAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = result.matchSnippetAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
