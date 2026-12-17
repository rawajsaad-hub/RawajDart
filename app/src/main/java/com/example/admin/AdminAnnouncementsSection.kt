package com.example.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AcademyAnnouncement
import com.example.data.model.AnnouncementActionType
import com.example.data.model.UiState
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AdminAccent
import com.example.ui.theme.AdminPrimary
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

fun LazyListScope.adminAnnouncementsTabItems(
    announcementsState: UiState<List<AcademyAnnouncement>>,
    actionLoading: Boolean,
    onCreateNew: () -> Unit,
    onEdit: (AcademyAnnouncement) -> Unit,
    onToggleActive: (AcademyAnnouncement) -> Unit,
    onDelete: (AcademyAnnouncement) -> Unit
) {
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "إعلانات السلايدر ومواعيد الدبلوم",
                    style = MaterialTheme.typography.titleMedium,
                    color = AdminPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "تظهر الإعلانات المفعلة تلقائياً في سلايدر الشاشة الرئيسية للطلاب",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onCreateNew,
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("admin_add_announcement_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("إعلان جديد")
            }
        }
    }

    when (announcementsState) {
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
            Text(announcementsState.message, color = RawajError)
        }
        is UiState.Success -> {
            if (announcementsState.data.isEmpty()) {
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
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = AdminPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "لا توجد إعلانات إدارية منشورة بعد",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "أضف أول إعلان لتحديث سلايدر الإعلانات بمواعيد الدفعات والتنبيهات المباشرة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(announcementsState.data, key = { it.id }) { item ->
                    AdminAnnouncementCard(
                        announcement = item,
                        actionLoading = actionLoading,
                        onEdit = { onEdit(item) },
                        onToggleActive = { onToggleActive(item) },
                        onDelete = { onDelete(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminAnnouncementCard(
    announcement: AcademyAnnouncement,
    actionLoading: Boolean,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_announcement_card_${announcement.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            1.dp,
            if (announcement.active) AdminAccent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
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
                        text = announcement.tag,
                        containerColor = AdminPrimary.copy(alpha = 0.12f),
                        contentColor = AdminPrimary
                    )
                    StatusBadge(
                        text = if (announcement.active) "مفعّل" else "متوقف",
                        containerColor = if (announcement.active) RawajSuccessContainer else RawajWarningContainer,
                        contentColor = if (announcement.active) RawajSuccess else RawajWarning
                    )
                }
                Text(
                    text = "أولوية #${announcement.priority}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = announcement.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = announcement.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Text(
                    text = "الإجراء عند النقر: ${announcement.actionEnum.labelAr}" +
                        if (announcement.ctaLabel.isNotBlank()) " • زر: \"${announcement.ctaLabel}\"" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = AdminPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleActive,
                    enabled = !actionLoading,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (announcement.active) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (announcement.active) "إيقاف العرض" else "تفعيل العرض")
                }

                IconButton(
                    onClick = onEdit,
                    enabled = !actionLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "تعديل الإعلان",
                        tint = AdminPrimary
                    )
                }

                IconButton(
                    onClick = onDelete,
                    enabled = !actionLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "حذف الإعلان",
                        tint = RawajError
                    )
                }
            }
        }
    }
}

@Composable
fun AdminAnnouncementEditorDialog(
    existing: AcademyAnnouncement?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        editingId: String?,
        tag: String,
        title: String,
        subtitle: String,
        ctaLabel: String,
        actionType: AnnouncementActionType,
        active: Boolean,
        priority: Int
    ) -> Unit
) {
    var tag by remember(existing) { mutableStateOf(existing?.tag ?: "إعلان إداري") }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var subtitle by remember(existing) { mutableStateOf(existing?.subtitle.orEmpty()) }
    var actionType by remember(existing) { mutableStateOf(existing?.actionEnum ?: AnnouncementActionType.OPEN_DIPLOMA) }
    var ctaLabel by remember(existing) {
        mutableStateOf(existing?.ctaLabel ?: AnnouncementActionType.OPEN_DIPLOMA.defaultCtaAr)
    }
    var priority by remember(existing) { mutableIntStateOf(existing?.priority?.toInt()?.coerceIn(1, 100) ?: 1) }
    var active by remember(existing) { mutableStateOf(existing?.active ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "نشر إعلان جديد في السلايدر" else "تعديل الإعلان")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = tag,
                    onValueChange = { if (it.length <= 30) tag = it },
                    label = { Text("وسم الإعلان (مثال: موعد الدفعة)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("announcement_tag_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 90) title = it },
                    label = { Text("عنوان الإعلان الرئيسي") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("announcement_title_input")
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { if (it.length <= 240) subtitle = it },
                    label = { Text("نص التفاصيل والموعد") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("announcement_subtitle_input")
                )

                Text("الوجهة عند النقر:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AnnouncementActionType.entries) { option ->
                        FilterChip(
                            selected = actionType == option,
                            onClick = {
                                val prevDefault = actionType.defaultCtaAr
                                actionType = option
                                if (ctaLabel.isBlank() || ctaLabel == prevDefault) {
                                    ctaLabel = option.defaultCtaAr
                                }
                            },
                            label = { Text(option.labelAr) }
                        )
                    }
                }

                if (actionType != AnnouncementActionType.NONE) {
                    OutlinedTextField(
                        value = ctaLabel,
                        onValueChange = { if (it.length <= 32) ctaLabel = it },
                        label = { Text("نص زر الإجراء") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("announcement_cta_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ترتيب الظهور (الأصغر أولاً):", style = MaterialTheme.typography.bodySmall)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (priority > 1) priority-- },
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("-") }
                        Text(
                            text = priority.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = { if (priority < 100) priority++ },
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("+") }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("إظهار في السلايدر للطلاب", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = active, onCheckedChange = { active = it })
                }

                validationError?.let { err ->
                    Text(err, color = RawajError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tTag = tag.trim()
                    val tTitle = title.trim()
                    val tSub = subtitle.trim()
                    val tCta = if (actionType == AnnouncementActionType.NONE) "" else ctaLabel.trim()
                    when {
                        tTag.length < 2 -> validationError = "الوسم يجب أن يكون حرفين على الأقل"
                        tTitle.length < 3 -> validationError = "العنوان يجب أن يكون 3 أحرف على الأقل"
                        tSub.length < 5 -> validationError = "التفاصيل يجب أن تكون 5 أحرف على الأقل"
                        else -> {
                            validationError = null
                            onSave(existing?.id, tTag, tTitle, tSub, tCta, actionType, active, priority)
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.testTag("save_announcement_button")
            ) {
                Text(if (existing == null) "نشر الإعلان" else "حفظ التعديلات")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
