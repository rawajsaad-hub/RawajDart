package com.example.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.curriculum.PracticalProjectSpec
import com.example.data.model.ApprovalStatus
import com.example.data.model.DiplomaStudent
import com.example.data.model.ProjectComment
import com.example.data.model.StudentProject
import com.example.data.model.UiState
import com.example.ui.components.DartAiReviewerSheet
import com.example.ui.components.DartCodeLab
import com.example.ui.components.ProjectReviewBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import kotlinx.coroutines.flow.Flow

private data class LevelFilterOption(val id: String, val label: String)

private val projectLevelFilters = listOf(
    LevelFilterOption("all", "الكل"),
    LevelFilterOption("beginner", "المبتدئ"),
    LevelFilterOption("intermediate", "المتوسط"),
    LevelFilterOption("advanced", "المتقدم"),
    LevelFilterOption("capstone", "مشروع الدبلوم"),
    LevelFilterOption("practice", "تطبيق حر")
)

private val projectSortOptions = listOf(
    LevelFilterOption("newest", "الأحدث"),
    LevelFilterOption("most_liked", "الأكثر إعجاباً"),
    LevelFilterOption("featured", "المميزة أولاً")
)

@Composable
fun ProjectsBoardScreen(
    isGuest: Boolean,
    currentUserId: String?,
    diplomaProfile: DiplomaStudent?,
    myProjectsState: UiState<List<StudentProject>>,
    publicProjectsState: UiState<List<StudentProject>>,
    likedProjectIds: Set<String>,
    actionLoading: Boolean,
    prefillProjectSpec: PracticalProjectSpec?,
    prefillProjectCode: String? = null,
    onClearPrefill: () -> Unit,
    onSaveProject: (
        title: String,
        description: String,
        levelId: String,
        projectType: String,
        codeSnippet: String,
        repoUrl: String?,
        publishToPublic: Boolean
    ) -> Unit,
    onDeleteProject: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    observeComments: (StudentProject) -> Flow<UiState<List<ProjectComment>>>,
    onAddComment: (StudentProject, String) -> Unit,
    onDeleteComment: (projectId: String, commentId: String) -> Unit,
    onGoToDiploma: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = My Projects, 1 = Showcase
    var selectedLevelFilter by remember { mutableStateOf("all") }
    var sortMode by remember { mutableStateOf("newest") }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember(prefillProjectSpec) { mutableStateOf(prefillProjectSpec != null) }
    var inspectedProjectId by remember { mutableStateOf<String?>(null) }

    val canPublishPublic = diplomaProfile?.statusEnum == ApprovalStatus.APPROVED
    val liveInspectedProject = inspectedProjectId?.let { id ->
        (myProjectsState as? UiState.Success)?.data?.firstOrNull { it.id == id }
            ?: (publicProjectsState as? UiState.Success)?.data?.firstOrNull { it.id == id }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = RawajPlumDeep)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_projects_banner_1797067336954),
                            contentDescription = "لوحة مشاريع طلاب Rawaj Dart",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            RawajPlumDeep.copy(alpha = 0.92f),
                                            RawajPlum.copy(alpha = 0.55f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "لوحة مشاريع الطلاب",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "احفظ مشاريع نهاية المستويات ومشروع التخرج واعرضها أمام الإدارة والطلاب",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            if (isGuest) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FolderSpecial,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "حفظ وعرض المشاريع السحابي",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "أنت تتصفح الآن كزائر. لحفظ مشاريعك العملية ومشاركتها في لوحة المشاريع والحصول على تقييم الإدارة، سجّل الدخول وأنشئ حساب الدبلوم.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = onGoToDiploma,
                                modifier = Modifier.testTag("projects_guest_enroll_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("الانتقال لتسجيل الدبلوم")
                            }
                        }
                    }
                }
            } else {
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("tab_my_projects")
                        ) {
                            Text("مشاريعي المحفوظة")
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("tab_public_projects")
                        ) {
                            Text("معرض مشاريع الطلاب")
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث بالعنوان أو الكود أو @اسم_المستخدم...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("clear_projects_search")
                                ) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("projects_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(projectLevelFilters, key = { it.id }) { filter ->
                            FilterChip(
                                selected = selectedLevelFilter == filter.id,
                                onClick = { selectedLevelFilter = filter.id },
                                label = { Text(filter.label) },
                                modifier = Modifier.testTag("filter_level_${filter.id}")
                            )
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(projectSortOptions, key = { it.id }) { option ->
                            FilterChip(
                                selected = sortMode == option.id,
                                onClick = { sortMode = option.id },
                                label = { Text(option.label) },
                                modifier = Modifier.testTag("sort_projects_${option.id}")
                            )
                        }
                    }
                }

                val activeState = if (selectedTab == 0) myProjectsState else publicProjectsState
                when (activeState) {
                    UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = activeState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        val queryLower = searchQuery.trim().lowercase()
                        val filtered = activeState.data.filter { project ->
                            val matchesLevel = selectedLevelFilter == "all" || project.levelId == selectedLevelFilter
                            val matchesQuery = queryLower.isBlank() ||
                                project.title.lowercase().contains(queryLower) ||
                                project.description.lowercase().contains(queryLower) ||
                                project.authorUsername.lowercase().contains(queryLower) ||
                                project.codeSnippet.lowercase().contains(queryLower)
                            matchesLevel && matchesQuery
                        }.let { list ->
                            when (sortMode) {
                                "most_liked" -> list.sortedWith(
                                    compareByDescending<StudentProject> { it.likesCount }
                                        .thenByDescending { it.createdAt?.seconds ?: 0L }
                                )
                                "featured" -> list.sortedWith(
                                    compareByDescending<StudentProject> { it.reviewStatus == "featured" }
                                        .thenByDescending { it.likesCount }
                                )
                                else -> list
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Code,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = when {
                                                queryLower.isNotBlank() -> "لا توجد مشاريع مطابقة لبحثك"
                                                selectedTab == 0 -> "لم تحفظ أي مشاريع بعد"
                                                else -> "لا توجد مشاريع منشورة في هذا التصنيف حالياً"
                                            },
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = if (queryLower.isNotBlank()) {
                                                "جرّب كلمات أخرى أو امسح مربع البحث."
                                            } else {
                                                "اضغط على زر (+ حفظ مشروع) لإضافة كود مشروعك ومشاركته."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { project ->
                                StudentProjectCard(
                                    project = project,
                                    isOwner = project.userId == currentUserId,
                                    isLiked = project.id in likedProjectIds,
                                    onInspect = { inspectedProjectId = project.id },
                                    onToggleLike = if (project.visibility == "public") {
                                        { onToggleLike(project.id) }
                                    } else null,
                                    onDelete = { onDeleteProject(project.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!isGuest) {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_project_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة مشروع")
                    Spacer(Modifier.width(6.dp))
                    Text("حفظ مشروع", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showCreateDialog && !isGuest) {
        CreateProjectDialog(
            prefillSpec = prefillProjectSpec,
            prefillCode = prefillProjectCode,
            canPublishPublic = canPublishPublic,
            isLoading = actionLoading,
            onDismiss = {
                showCreateDialog = false
                onClearPrefill()
            },
            onSubmit = { title, desc, levelId, projType, code, url, isPublic ->
                onSaveProject(title, desc, levelId, projType, code, url, isPublic)
                showCreateDialog = false
                onClearPrefill()
            }
        )
    }

    liveInspectedProject?.let { proj ->
        InspectProjectSheet(
            project = proj,
            currentUserId = currentUserId,
            isLiked = proj.id in likedProjectIds,
            onToggleLike = { onToggleLike(proj.id) },
            observeComments = observeComments,
            onAddComment = { text -> onAddComment(proj, text) },
            onDeleteComment = { commentId -> onDeleteComment(proj.id, commentId) },
            onDismiss = { inspectedProjectId = null }
        )
    }
}

@Composable
private fun StudentProjectCard(
    project: StudentProject,
    isOwner: Boolean,
    isLiked: Boolean,
    onInspect: () -> Unit,
    onToggleLike: (() -> Unit)?,
    onDelete: () -> Unit
) {
    val levelLabel = projectLevelFilters.firstOrNull { it.id == project.levelId }?.label ?: project.levelId
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
            .testTag("student_project_card_${project.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = levelLabel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                    ProjectReviewBadge(status = project.reviewEnum)
                    StatusBadge(
                        text = if (project.visibility == "public") "عام" else "خاص",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = if (project.visibility == "public") Icons.Default.Public else Icons.Default.Lock
                    )
                }

                if (isOwner) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "حذف المشروع",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = project.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            if (!project.adminFeedback.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "ملاحظة الإدارة: ${project.adminFeedback}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "@${project.authorUsername}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onToggleLike != null) {
                        FilledTonalButton(
                            onClick = onToggleLike,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (isLiked) {
                                    RawajError.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (isLiked) {
                                    RawajError
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            ),
                            modifier = Modifier.testTag("like_project_${project.id}")
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isLiked) "إلغاء الإعجاب" else "إعجاب",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = project.likesCount.toString(),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Text(
                        text = "التفاصيل والكود",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateProjectDialog(
    prefillSpec: PracticalProjectSpec?,
    prefillCode: String? = null,
    canPublishPublic: Boolean,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        description: String,
        levelId: String,
        projectType: String,
        codeSnippet: String,
        repoUrl: String?,
        publishToPublic: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(prefillSpec?.title ?: "") }
    var description by remember { mutableStateOf(prefillSpec?.summary ?: "") }
    var selectedLevel by remember {
        mutableStateOf(prefillSpec?.let { it.levelId?.id ?: "capstone" } ?: "practice")
    }
    var codeSnippet by remember {
        mutableStateOf(
            prefillCode?.takeIf { it.isNotBlank() }
                ?: prefillSpec?.starterCode
                ?: "void main() {\n  print('مشروعي في Rawaj Dart');\n}"
        )
    }
    var repoUrl by remember { mutableStateOf("") }
    var publishToPublic by remember { mutableStateOf(canPublishPublic) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "حفظ مشروع Dart جديد",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; localError = null },
                    label = { Text("عنوان المشروع (3 أحرف على الأقل)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("project_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; localError = null },
                    label = { Text("وصف المشروع وما ينفذه (10 أحرف فأكثر)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("project_desc_input")
                )

                Text(
                    text = "تصنيف المستوى:",
                    style = MaterialTheme.typography.labelMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(projectLevelFilters.drop(1)) { opt ->
                        FilterChip(
                            selected = selectedLevel == opt.id,
                            onClick = { selectedLevel = opt.id },
                            label = { Text(opt.label) }
                        )
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = codeSnippet,
                        onValueChange = { codeSnippet = it; localError = null },
                        label = { Text("كود Dart") },
                        minLines = 4,
                        maxLines = 8,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier.fillMaxWidth().testTag("project_code_input")
                    )
                }

                OutlinedTextField(
                    value = repoUrl,
                    onValueChange = { repoUrl = it; localError = null },
                    label = { Text("رابط GitHub (اختياري - https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نشر في معرض الطلاب العام",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = if (canPublishPublic) "حسابك مفعل ويمكنك النشر للجميع" else "يتطلب موافقة الإدارة على حساب الدبلوم؛ يُحفظ الآن كمسودة خاصة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = publishToPublic && canPublishPublic,
                        onCheckedChange = { if (canPublishPublic) publishToPublic = it },
                        enabled = canPublishPublic
                    )
                }

                if (localError != null) {
                    Text(
                        text = localError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        title.trim().length < 3 -> localError = "عنوان المشروع قصير جداً"
                        description.trim().length < 10 -> localError = "يرجى كتابة وصف من 10 أحرف على الأقل"
                        codeSnippet.trim().length < 5 -> localError = "يرجى إدخال كود Dart للمشروع"
                        repoUrl.isNotBlank() && !repoUrl.trim().startsWith("http") ->
                            localError = "الرابط يجب أن يبدأ بـ https:// أو http://"
                        else -> {
                            val type = when (selectedLevel) {
                                "capstone" -> "capstone"
                                "practice" -> "custom"
                                else -> "level_project"
                            }
                            onSubmit(
                                title,
                                description,
                                selectedLevel,
                                type,
                                codeSnippet,
                                repoUrl.takeIf { it.isNotBlank() },
                                publishToPublic && canPublishPublic
                            )
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.testTag("confirm_save_project_button")
            ) {
                Text("حفظ المشروع")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InspectProjectSheet(
    project: StudentProject,
    currentUserId: String?,
    isLiked: Boolean,
    onToggleLike: () -> Unit,
    observeComments: (StudentProject) -> Flow<UiState<List<ProjectComment>>>,
    onAddComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val aiViewModel: DartCodeAiViewModel = viewModel()
    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(project.id) {
        aiViewModel.resetState()
    }

    var showAiSheet by remember(project.id) { mutableStateOf(false) }
    var commentDraft by remember(project.id) { mutableStateOf("") }

    val commentsState by remember(project.id) { observeComments(project) }
        .collectAsStateWithLifecycle(initialValue = UiState.Loading)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "بواسطة @${project.authorUsername}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_project_sheet")
                ) {
                    Text("إغلاق")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProjectReviewBadge(status = project.reviewEnum)
                    StatusBadge(
                        text = if (project.visibility == "public") "عام" else "خاص",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = if (project.visibility == "public") Icons.Default.Public else Icons.Default.Lock
                    )
                }

                if (project.visibility == "public") {
                    FilledTonalButton(
                        onClick = onToggleLike,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (isLiked) {
                                RawajError.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            },
                            contentColor = if (isLiked) RawajError else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("sheet_like_project_${project.id}")
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isLiked) "إلغاء الإعجاب" else "إعجاب",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("${project.likesCount} إعجاب")
                    }
                }
            }

            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!project.repoUrl.isNullOrBlank()) {
                Text(
                    text = "رابط المستودع: ${project.repoUrl}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (!project.adminFeedback.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RawajGold.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "ملاحظة الإدارة: ${project.adminFeedback}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            DartCodeLab(
                code = project.codeSnippet,
                onAskAi = { showAiSheet = true }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "التعليقات والملاحظات",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentDraft,
                    onValueChange = { commentDraft = it },
                    placeholder = { Text("اكتب تعليقاً أو نصيحة بناءة (حرفان على الأقل)...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("project_comment_input")
                )
                IconButton(
                    onClick = {
                        val trimmed = commentDraft.trim()
                        if (trimmed.length >= 2) {
                            onAddComment(trimmed)
                            commentDraft = ""
                        }
                    },
                    enabled = commentDraft.trim().length >= 2,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_comment_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال التعليق",
                        tint = if (commentDraft.trim().length >= 2) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        }
                    )
                }
            }

            when (val st = commentsState) {
                UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
                is UiState.Error -> {
                    Text(
                        text = st.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                is UiState.Success -> {
                    if (st.data.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = "لا توجد تعليقات بعد. كن أول من يشجع زميلك أو يضيف ملاحظة مفيدة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            st.data.forEach { comment ->
                                val canDelete = comment.authorUid == currentUserId ||
                                    project.userId == currentUserId
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.testTag("comment_card_${comment.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "@${comment.authorName}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = comment.text,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        if (canDelete) {
                                            IconButton(
                                                onClick = { onDeleteComment(comment.id) },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("delete_comment_${comment.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "حذف التعليق",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showAiSheet) {
        DartAiReviewerSheet(
            initialCode = project.codeSnippet,
            contextTitle = "مشروع: ${project.title}",
            uiState = aiUiState,
            onAnalyze = { code, mode, question ->
                aiViewModel.analyzeCode(
                    code = code,
                    contextTitle = "${project.title} (@${project.authorUsername})",
                    mode = mode,
                    customQuestion = question
                )
            },
            onDismiss = { showAiSheet = false }
        )
    }
}
