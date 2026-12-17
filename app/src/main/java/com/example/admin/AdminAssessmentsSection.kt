package com.example.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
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
import com.example.data.curriculum.LevelId
import com.example.data.model.UiState
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

fun LazyListScope.adminAssessmentsTabItems(
    challengesState: UiState<List<AdminChallengeItem>>,
    quizQuestionsState: UiState<List<AdminQuizQuestionItem>>,
    assessmentSubTab: Int,
    searchQuery: String,
    levelFilter: String,
    actionLoading: Boolean,
    onSubTabChange: (Int) -> Unit,
    onSearchChange: (String) -> Unit,
    onLevelFilterChange: (String) -> Unit,
    onCreateChallenge: (LevelId) -> Unit,
    onEditChallenge: (AdminChallengeItem) -> Unit,
    onToggleChallengeActive: (AdminChallengeItem) -> Unit,
    onRequestDeleteOrRevertChallenge: (AdminChallengeItem) -> Unit,
    onCreateQuizQuestion: (LevelId, Int) -> Unit,
    onEditQuizQuestion: (AdminQuizQuestionItem) -> Unit,
    onToggleQuizQuestionActive: (AdminQuizQuestionItem) -> Unit,
    onRequestDeleteOrRevertQuizQuestion: (AdminQuizQuestionItem) -> Unit
) {
    val currentChallenges = (challengesState as? UiState.Success)?.data.orEmpty()
    val currentQuestions = (quizQuestionsState as? UiState.Success)?.data.orEmpty()
    val targetLevel = LevelId.entries.firstOrNull { it.id == levelFilter } ?: LevelId.BEGINNER
    val nextQuestionOrder = (currentQuestions
        .filter { it.levelId == targetLevel }
        .maxOfOrNull { it.orderInLevel } ?: 0) + 1

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "إدارة التحديات واختبارات المستويات",
                    style = MaterialTheme.typography.titleMedium,
                    color = AdminPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "أضف أو عدّل مهام الكود للتحديات اليومية واختبارات المستويات مباشرة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = {
                    if (assessmentSubTab == 0) {
                        onCreateChallenge(targetLevel)
                    } else {
                        onCreateQuizQuestion(targetLevel, nextQuestionOrder.coerceIn(1, 50))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(if (assessmentSubTab == 0) "admin_add_challenge_button" else "admin_add_quiz_question_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (assessmentSubTab == 0) "تحدي جديد" else "مهمة اختبار")
            }
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = assessmentSubTab == 0,
                onClick = { onSubTabChange(0) },
                label = { Text("التحديات اليومية (${currentChallenges.size})") },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("admin_assessments_subtab_challenges")
            )
            FilterChip(
                selected = assessmentSubTab == 1,
                onClick = { onSubTabChange(1) },
                label = { Text("اختبارات المستويات (${currentQuestions.size})") },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("admin_assessments_subtab_quizzes")
            )
        }
    }

    item {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    if (assessmentSubTab == 0) {
                        "ابحث بعنوان التحدي أو نص المهمة..."
                    } else {
                        "ابحث في مهام اختبارات المستويات..."
                    }
                )
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.testTag("clear_admin_assessments_search")
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = "مسح البحث")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_assessments_search")
        )
    }

    item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val opts = listOf("all" to "الكل") +
                LevelId.entries.map { lvl ->
                    val count = if (assessmentSubTab == 0) {
                        currentChallenges.count { it.challenge.levelId == lvl }
                    } else {
                        currentQuestions.count { it.levelId == lvl }
                    }
                    lvl.id to "${lvl.badgeLabel} ($count)"
                }
            items(opts) { (key, label) ->
                FilterChip(
                    selected = levelFilter == key,
                    onClick = { onLevelFilterChange(key) },
                    label = { Text(label) },
                    modifier = Modifier.testTag("admin_assessment_filter_$key")
                )
            }
        }
    }

    val q = searchQuery.trim().lowercase()
    if (assessmentSubTab == 0) {
        when (challengesState) {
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
                Text(challengesState.message, color = RawajError)
            }
            is UiState.Success -> {
                val filtered = challengesState.data.filter { item ->
                    val ch = item.challenge
                    val matchesLevel = levelFilter == "all" || ch.levelId.id == levelFilter
                    val matchesQuery = q.isBlank() ||
                        ch.titleAr.lowercase().contains(q) ||
                        ch.promptAr.lowercase().contains(q) ||
                        ch.id.lowercase().contains(q)
                    matchesLevel && matchesQuery
                }
                if (filtered.isEmpty()) {
                    item {
                        AssessmentsEmptyCard("لا توجد تحديات يومية مطابقة للتصفية الحالية")
                    }
                } else {
                    items(filtered, key = { it.challenge.id }) { item ->
                        AdminChallengeCard(
                            item = item,
                            actionLoading = actionLoading,
                            onEdit = { onEditChallenge(item) },
                            onToggleCustomActive = { onToggleChallengeActive(item) },
                            onDeleteOrRevert = { onRequestDeleteOrRevertChallenge(item) }
                        )
                    }
                }
            }
        }
    } else {
        when (quizQuestionsState) {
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
                Text(quizQuestionsState.message, color = RawajError)
            }
            is UiState.Success -> {
                val filtered = quizQuestionsState.data.filter { item ->
                    val matchesLevel = levelFilter == "all" || item.levelId.id == levelFilter
                    val matchesQuery = q.isBlank() ||
                        item.question.questionAr.lowercase().contains(q) ||
                        item.question.explanationAr.lowercase().contains(q) ||
                        item.question.id.lowercase().contains(q)
                    matchesLevel && matchesQuery
                }
                if (filtered.isEmpty()) {
                    item {
                        AssessmentsEmptyCard("لا توجد مهام اختبارات مطابقة للتصفية الحالية")
                    }
                } else {
                    items(filtered, key = { it.question.id }) { item ->
                        AdminQuizQuestionCard(
                            item = item,
                            actionLoading = actionLoading,
                            onEdit = { onEditQuizQuestion(item) },
                            onToggleCustomActive = { onToggleQuizQuestionActive(item) },
                            onDeleteOrRevert = { onRequestDeleteOrRevertQuizQuestion(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssessmentsEmptyCard(message: String) {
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
                imageVector = Icons.Default.Quiz,
                contentDescription = null,
                tint = AdminPrimary,
                modifier = Modifier.size(36.dp)
            )
            Text(text = message, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminChallengeCard(
    item: AdminChallengeItem,
    actionLoading: Boolean,
    onEdit: () -> Unit,
    onToggleCustomActive: () -> Unit,
    onDeleteOrRevert: () -> Unit
) {
    val ch = item.challenge
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_challenge_card_${ch.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            1.dp,
            if (item.hasCloudOverride) AdminAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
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
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusBadge(
                        text = ch.levelId.badgeLabel,
                        containerColor = AdminPrimary.copy(alpha = 0.1f),
                        contentColor = AdminPrimary
                    )
                    StatusBadge(
                        text = ch.difficultyAr,
                        containerColor = RawajCyanContainer,
                        contentColor = RawajCyan
                    )
                    when {
                        !item.isBuiltin -> {
                            StatusBadge(
                                text = "تحدي مضاف",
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
                                text = "أساسي",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                StatusBadge(
                    text = "+${ch.xpReward} XP",
                    containerColor = RawajGoldContainer,
                    contentColor = RawajGold,
                    icon = Icons.Default.Bolt
                )
            }

            Text(
                text = ch.titleAr,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = ch.promptAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
                        .heightIn(min = 48.dp)
                        .testTag("admin_edit_challenge_${ch.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تعديل التحدي")
                }

                if (!item.isBuiltin) {
                    OutlinedButton(
                        onClick = onToggleCustomActive,
                        enabled = !actionLoading,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_toggle_challenge_${ch.id}")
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
                        modifier = Modifier.testTag("admin_delete_challenge_${ch.id}")
                    ) {
                        Icon(
                            imageVector = if (item.isBuiltin) Icons.Default.Restore else Icons.Default.Delete,
                            contentDescription = if (item.isBuiltin) "استعادة الأصلي" else "حذف التحدي",
                            tint = if (item.isBuiltin) RawajGold else RawajError
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminQuizQuestionCard(
    item: AdminQuizQuestionItem,
    actionLoading: Boolean,
    onEdit: () -> Unit,
    onToggleCustomActive: () -> Unit,
    onDeleteOrRevert: () -> Unit
) {
    val q = item.question
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_quiz_card_${q.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            1.dp,
            if (item.hasCloudOverride) AdminAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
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
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusBadge(
                        text = item.levelId.titleAr,
                        containerColor = AdminPrimary.copy(alpha = 0.1f),
                        contentColor = AdminPrimary
                    )
                    when {
                        !item.isBuiltin -> {
                            StatusBadge(
                                text = "مهمة مضافة",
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
                                text = "معدّلة سحابياً",
                                containerColor = RawajGoldContainer,
                                contentColor = RawajGold
                            )
                        }
                        else -> {
                            StatusBadge(
                                text = "أساسية",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = "مهمة #${item.orderInLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = q.questionAr,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "التلميح: ${q.explanationAr}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
                        .heightIn(min = 48.dp)
                        .testTag("admin_edit_quiz_${q.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تعديل المهمة")
                }

                if (!item.isBuiltin) {
                    OutlinedButton(
                        onClick = onToggleCustomActive,
                        enabled = !actionLoading,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("admin_toggle_quiz_${q.id}")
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
                        modifier = Modifier.testTag("admin_delete_quiz_${q.id}")
                    ) {
                        Icon(
                            imageVector = if (item.isBuiltin) Icons.Default.Restore else Icons.Default.Delete,
                            contentDescription = if (item.isBuiltin) "استعادة الأصلية" else "حذف المهمة",
                            tint = if (item.isBuiltin) RawajGold else RawajError
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDailyChallengeEditorDialog(
    editingItem: AdminChallengeItem?,
    defaultLevelId: LevelId,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val base = editingItem?.challenge
    val isBuiltin = editingItem?.isBuiltin == true

    var titleAr by remember(editingItem) { mutableStateOf(base?.titleAr.orEmpty()) }
    var levelId by remember(editingItem) { mutableStateOf(base?.levelId ?: defaultLevelId) }
    var difficultyAr by remember(editingItem) { mutableStateOf(base?.difficultyAr ?: "متوسط") }
    var xpReward by remember(editingItem) { mutableIntStateOf((base?.xpReward ?: 60).coerceIn(10, 300)) }
    var promptAr by remember(editingItem) { mutableStateOf(base?.promptAr.orEmpty()) }
    var codeSnippet by remember(editingItem) {
        mutableStateOf(
            base?.codeSnippet?.takeIf { it.isNotBlank() }
                ?: "void main() {\n  // اكتب كود الحل هنا\n  \n}"
        )
    }
    var hintAr by remember(editingItem) { mutableStateOf(base?.hintAr.orEmpty()) }
    var explanationAr by remember(editingItem) { mutableStateOf(base?.explanationAr.orEmpty()) }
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
                .widthIn(max = 680.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                                editingItem == null -> "إضافة تحدي يومي جديد"
                                isBuiltin -> "تعديل التحدي الأساسي"
                                else -> "تعديل التحدي المضاف"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = AdminPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (isBuiltin) {
                            Text(
                                text = "سيتم حفظ نسخة معدلة ويمكن استعادة التحدي الأصلي لاحقاً",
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

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = titleAr,
                        onValueChange = { if (it.length <= 100) titleAr = it },
                        label = { Text("عنوان التحدي *") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("challenge_title_input")
                    )

                    Text("المستوى الدراسي:", style = MaterialTheme.typography.labelMedium, color = AdminPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LevelId.entries) { lvl ->
                            FilterChip(
                                selected = levelId == lvl,
                                onClick = { levelId = lvl },
                                label = { Text(lvl.titleAr) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("مستوى الصعوبة:", style = MaterialTheme.typography.labelSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("سهل", "متوسط", "متقدم")) { diff ->
                                    FilterChip(
                                        selected = difficultyAr == diff,
                                        onClick = { difficultyAr = diff },
                                        label = { Text(diff) }
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("نقاط XP", style = MaterialTheme.typography.labelSmall)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { xpReward = (xpReward - 5).coerceAtLeast(10) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("-5") }
                                Text(
                                    text = "$xpReward",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                OutlinedButton(
                                    onClick = { xpReward = (xpReward + 5).coerceAtMost(300) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text("+5") }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = promptAr,
                        onValueChange = { if (it.length <= 400) promptAr = it },
                        label = { Text("وصف المهمة البرمجية للطالب *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("challenge_prompt_input")
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = codeSnippet,
                            onValueChange = { if (it.length <= 3000) codeSnippet = it },
                            label = { Text("Starter Code (كود البداية في المحرر)") },
                            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                            minLines = 3,
                            maxLines = 8,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("challenge_code_input")
                        )
                    }

                    OutlinedTextField(
                        value = hintAr,
                        onValueChange = { if (it.length <= 400) hintAr = it },
                        label = { Text("تلميح الحل للطالب *") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("challenge_hint_input")
                    )

                    OutlinedTextField(
                        value = explanationAr,
                        onValueChange = { if (it.length <= 500) explanationAr = it },
                        label = { Text("الشرح التفصيلي للحل *") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("challenge_explanation_input")
                    )

                    if (!isBuiltin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تفعيل ونشر التحدي للطلاب", style = MaterialTheme.typography.bodyMedium)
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("إلغاء") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val cleanTitle = titleAr.trim()
                            val cleanPrompt = promptAr.trim()
                            val cleanCode = codeSnippet.trim()
                            val cleanHint = hintAr.trim()
                            val cleanExplanation = explanationAr.trim().ifBlank { cleanHint }
                            when {
                                cleanTitle.length < 3 -> validationError = "عنوان التحدي يجب أن يكون 3 أحرف على الأقل."
                                cleanPrompt.length < 5 -> validationError = "وصف المهمة يجب أن يكون 5 أحرف على الأقل."
                                cleanHint.length < 3 -> validationError = "التلميح يجب أن يكون 3 أحرف على الأقل."
                                cleanExplanation.length < 5 -> validationError = "الشرح يجب أن يكون 5 أحرف على الأقل."
                                else -> {
                                    validationError = null
                                    onSave(
                                        editingItem,
                                        cleanTitle,
                                        levelId,
                                        difficultyAr,
                                        xpReward,
                                        cleanPrompt,
                                        cleanCode,
                                        cleanHint,
                                        cleanExplanation,
                                        active
                                    )
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                        modifier = Modifier.testTag("save_challenge_button")
                    ) {
                        Text(if (editingItem == null) "إضافة التحدي" else "حفظ التعديلات")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminQuizQuestionEditorDialog(
    editingItem: AdminQuizQuestionItem?,
    defaultLevelId: LevelId,
    suggestedOrder: Int,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        editingItem: AdminQuizQuestionItem?,
        levelId: LevelId,
        orderInLevel: Int,
        questionAr: String,
        codeSnippet: String,
        explanationAr: String,
        active: Boolean
    ) -> Unit
) {
    val base = editingItem?.question
    val isBuiltin = editingItem?.isBuiltin == true

    var levelId by remember(editingItem) { mutableStateOf(editingItem?.levelId ?: defaultLevelId) }
    var orderInLevel by remember(editingItem) {
        mutableIntStateOf((editingItem?.orderInLevel ?: suggestedOrder).coerceIn(1, 50))
    }
    var questionAr by remember(editingItem) { mutableStateOf(base?.questionAr.orEmpty()) }
    var codeSnippet by remember(editingItem) {
        mutableStateOf(
            base?.codeSnippet?.takeIf { it.isNotBlank() }
                ?: "void main() {\n  // اكتب الكود المطلوب هنا\n  \n}"
        )
    }
    var explanationAr by remember(editingItem) { mutableStateOf(base?.explanationAr.orEmpty()) }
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
                .widthIn(max = 680.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                                editingItem == null -> "إضافة مهمة اختبار للمستوى"
                                isBuiltin -> "تعديل مهمة الاختبار الأساسية"
                                else -> "تعديل مهمة الاختبار المضافة"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = AdminPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (isBuiltin) {
                            Text(
                                text = "سيتم حفظ التعديلات سحابياً مع إمكانية استعادة الأصل",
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

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("المستوى:", style = MaterialTheme.typography.labelMedium, color = AdminPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LevelId.entries) { lvl ->
                            FilterChip(
                                selected = levelId == lvl,
                                onClick = { levelId = lvl },
                                enabled = !isBuiltin,
                                label = { Text(lvl.titleAr) }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("ترتيب المهمة في الاختبار:", style = MaterialTheme.typography.labelMedium)
                        OutlinedButton(
                            onClick = { if (orderInLevel > 1) orderInLevel-- },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("-") }
                        Text(
                            text = orderInLevel.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { if (orderInLevel < 50) orderInLevel++ },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("+") }
                    }

                    OutlinedTextField(
                        value = questionAr,
                        onValueChange = { if (it.length <= 400) questionAr = it },
                        label = { Text("نص المهمة البرمجية المطلوبة *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_question_input")
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = codeSnippet,
                            onValueChange = { if (it.length <= 3000) codeSnippet = it },
                            label = { Text("Starter Code (كود البداية في المحرر)") },
                            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                            minLines = 3,
                            maxLines = 8,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_code_input")
                        )
                    }

                    OutlinedTextField(
                        value = explanationAr,
                        onValueChange = { if (it.length <= 500) explanationAr = it },
                        label = { Text("تلميح وإرشاد الحل للطالب *") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_explanation_input")
                    )

                    if (!isBuiltin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تفعيل المهمة ضمن اختبار المستوى", style = MaterialTheme.typography.bodyMedium)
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("إلغاء") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val cleanQuestion = questionAr.trim()
                            val cleanCode = codeSnippet.trim()
                            val cleanExplanation = explanationAr.trim()
                            when {
                                cleanQuestion.length < 5 -> validationError = "نص المهمة يجب أن يكون 5 أحرف على الأقل."
                                cleanExplanation.length < 5 -> validationError = "التلميح والإرشاد يجب أن يكون 5 أحرف على الأقل."
                                else -> {
                                    validationError = null
                                    onSave(
                                        editingItem,
                                        levelId,
                                        orderInLevel,
                                        cleanQuestion,
                                        cleanCode,
                                        cleanExplanation,
                                        active
                                    )
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                        modifier = Modifier.testTag("save_quiz_question_button")
                    ) {
                        Text(if (editingItem == null) "إضافة المهمة" else "حفظ التعديلات")
                    }
                }
            }
        }
    }
}
