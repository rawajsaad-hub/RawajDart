package com.example.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DiplomaStudent
import com.example.data.model.SavedCodeCategory
import com.example.data.model.StudentCodeSubmission
import com.example.data.model.UiState
import com.example.ui.components.ApprovalStatusBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RawajCodeBg
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStudentCodeSheet(
    student: DiplomaStudent,
    observeSubmissions: (String) -> Flow<UiState<List<StudentCodeSubmission>>>,
    isLoading: Boolean,
    onSaveFeedback: (entryId: String, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val submissionsState by remember(student.userId) { observeSubmissions(student.userId) }
        .collectAsStateWithLifecycle(initialValue = UiState.Loading)

    var selectedCategory by remember(student.userId) { mutableStateOf<SavedCodeCategory?>(null) }
    var feedbackTarget by remember(student.userId) { mutableStateOf<StudentCodeSubmission?>(null) }
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "سجل أكواد الطالب: ${student.fullName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = AdminPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${student.username} • ${student.completedLessons.size} دروس • ${student.completedProjects.size} مشاريع • ${student.completedChallenges.size} تحديات",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                ApprovalStatusBadge(status = student.statusEnum)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_admin_student_codes_sheet")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق")
                }
            }

            HorizontalDivider()

            when (val st = submissionsState) {
                UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Text(
                        text = st.message,
                        color = RawajError,
                        modifier = Modifier.padding(20.dp)
                    )
                }
                is UiState.Success -> {
                    val allSubs = st.data
                    val filteredSubs = remember(allSubs, selectedCategory) {
                        if (selectedCategory == null) allSubs
                        else allSubs.filter { it.category == selectedCategory?.raw }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 560.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedCategory == null,
                                        onClick = { selectedCategory = null },
                                        label = { Text("الكل (${allSubs.size})") },
                                        modifier = Modifier.testTag("admin_codes_filter_all")
                                    )
                                }
                                items(SavedCodeCategory.entries) { cat ->
                                    val count = allSubs.count { it.category == cat.raw }
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text("${cat.labelAr} ($count)") },
                                        modifier = Modifier.testTag("admin_codes_filter_${cat.raw}")
                                    )
                                }
                            }
                        }

                        if (filteredSubs.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = AdminPrimary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                        Text(
                                            text = "لا توجد أكواد مزامنة في هذا القسم بعد",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "تظهر هنا تلقائياً حلول الطالب المعتمدة في الدروس والتحديات والاختبارات والمشاريع.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredSubs, key = { it.entryId }) { sub ->
                                val cat = sub.categoryEnum
                                val updatedText = remember(sub.updatedAt) {
                                    sub.updatedAt?.toDate()?.let { dateFormatter.format(it) } ?: "حديث"
                                }

                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF9FE)),
                                    border = BorderStroke(
                                        1.dp,
                                        if (sub.passed) RawajSuccess.copy(alpha = 0.4f) else AdminPrimary.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier.testTag("admin_submission_card_${sub.entryId}")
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
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                StatusBadge(
                                                    text = cat.labelAr,
                                                    containerColor = RawajCyanContainer,
                                                    contentColor = RawajCyan,
                                                    icon = Icons.Default.Code
                                                )
                                                StatusBadge(
                                                    text = if (sub.passed) "معتمد ✓" else "مسودة",
                                                    containerColor = if (sub.passed) RawajSuccessContainer else RawajGoldContainer,
                                                    contentColor = if (sub.passed) RawajSuccess else RawajGold,
                                                    icon = if (sub.passed) Icons.Default.CheckCircle else Icons.Default.Edit
                                                )
                                            }
                                            Text(
                                                text = updatedText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = sub.titleAr.ifBlank { sub.targetId },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = RawajCodeBg
                                        ) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = sub.code,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        lineHeight = 18.sp
                                                    ),
                                                    color = Color.White,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp)
                                                )
                                            }
                                        }

                                        if (sub.lastOutput.isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Terminal,
                                                    contentDescription = null,
                                                    tint = RawajSuccess,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = sub.lastOutput.lineSequence().firstOrNull().orEmpty(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = RawajSuccess,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        if (!sub.adminNote.isNullOrBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = RawajGoldContainer.copy(alpha = 0.7f)
                                            ) {
                                                Text(
                                                    text = "ملاحظتك للطالب: ${sub.adminNote}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp)
                                                )
                                            }
                                        }

                                        FilledTonalButton(
                                            onClick = { feedbackTarget = sub },
                                            enabled = !isLoading,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("feedback_btn_${sub.entryId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.RateReview,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                if (sub.adminNote.isNullOrBlank()) "إضافة ملاحظة توجيهية للطالب"
                                                else "تعديل ملاحظة المراجعة"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    feedbackTarget?.let { target ->
        var noteText by remember(target.entryId) { mutableStateOf(target.adminNote.orEmpty()) }
        var localError by remember(target.entryId) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { feedbackTarget = null },
            title = { Text("ملاحظة المدرب على الكود") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = target.titleAr.ifBlank { target.targetId },
                        style = MaterialTheme.typography.labelMedium,
                        color = AdminPrimary
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it; localError = null },
                        label = { Text("التوجيه أو الملاحظة (حرفان إلى 400)") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_code_feedback_input")
                    )
                    if (localError != null) {
                        Text(localError!!, color = RawajError, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = noteText.trim()
                        if (trimmed.length < 2) {
                            localError = "يرجى كتابة ملاحظة من حرفين على الأقل"
                        } else {
                            onSaveFeedback(target.entryId, trimmed)
                            feedbackTarget = null
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.testTag("confirm_admin_code_feedback_button")
                ) {
                    Text("حفظ وإرسال")
                }
            },
            dismissButton = {
                TextButton(onClick = { feedbackTarget = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
