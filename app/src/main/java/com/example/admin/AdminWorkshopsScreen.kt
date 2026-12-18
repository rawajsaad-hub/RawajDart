package com.example.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AcademyWorkshop
import com.example.data.model.UiState
import com.example.data.model.WorkshopRegistration
import com.example.data.model.WorkshopStatus
import com.example.data.model.WorkshopTrack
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
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWorkshopsScreen(
    workshopsState: UiState<List<AcademyWorkshop>>,
    actionLoading: Boolean,
    observeRegistrations: (workshopId: String) -> Flow<UiState<List<WorkshopRegistration>>>,
    onSaveWorkshop: (
        workshopId: String?,
        title: String,
        description: String,
        instructorName: String,
        track: WorkshopTrack,
        scheduleLabel: String,
        durationMinutes: Int,
        maxSeats: Int,
        meetingUrl: String,
        status: WorkshopStatus,
        active: Boolean
    ) -> Unit,
    onToggleActive: (AcademyWorkshop) -> Unit,
    onDeleteWorkshop: (workshopId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var statusFilter by remember { mutableStateOf("all") }
    var showEditorDialog by remember { mutableStateOf(false) }
    var editingWorkshop by remember { mutableStateOf<AcademyWorkshop?>(null) }
    var attendeesDialogWorkshop by remember { mutableStateOf<AcademyWorkshop?>(null) }
    var deleteTarget by remember { mutableStateOf<AcademyWorkshop?>(null) }

    val workshops = (workshopsState as? UiState.Success)?.data.orEmpty()
    val activeUpcomingOrLive = remember(workshops) {
        workshops.count { it.active && it.statusEnum != WorkshopStatus.COMPLETED }
    }
    val totalRsvps = remember(workshops) { workshops.sumOf { it.attendeesCount } }

    val filtered = remember(workshops, statusFilter) {
        if (statusFilter == "all") workshops else workshops.filter { it.status == statusFilter }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "إدارة الورش المباشرة والفعاليات",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${workshops.size} ورشة • $totalRsvps مقعد محجوز",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_workshops_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة للوحة الإدارة"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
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
                    .widthIn(max = 720.dp)
                    .testTag("admin_workshops_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary KPI Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminWorkshopMetricCard("إجمالي الورش", workshops.size.toString(), AdminPrimary, Modifier.weight(1f))
                        AdminWorkshopMetricCard("مباشرة / قادمة", activeUpcomingOrLive.toString(), RawajGold, Modifier.weight(1f))
                        AdminWorkshopMetricCard("إجمالي الحجوزات", totalRsvps.toString(), AdminAccent, Modifier.weight(1f))
                    }
                }

                // Add Workshop CTA
                item {
                    Button(
                        onClick = {
                            editingWorkshop = null
                            showEditorDialog = true
                        },
                        enabled = !actionLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_add_workshop_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("نشر ورشة مباشرة جديدة", fontWeight = FontWeight.Bold)
                    }
                }

                // Status Filter Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val filters = listOf(
                            "all" to "الكل (${workshops.size})",
                            "live" to "مباشر الآن",
                            "upcoming" to "قادمة",
                            "completed" to "منتهية"
                        )
                        items(filters) { (raw, label) ->
                            FilterChip(
                                selected = statusFilter == raw,
                                onClick = { statusFilter = raw },
                                label = { Text(label) },
                                modifier = Modifier.testTag("admin_workshops_filter_$raw")
                            )
                        }
                    }
                }

                when (workshopsState) {
                    UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = RawajErrorContainer)
                            ) {
                                Text(
                                    text = workshopsState.message,
                                    color = RawajError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (filtered.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            tint = AdminPrimary.copy(alpha = 0.6f),
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = "لا توجد ورش في هذا التصنيف حالياً",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { workshop ->
                                AdminWorkshopCard(
                                    workshop = workshop,
                                    actionLoading = actionLoading,
                                    onViewAttendees = { attendeesDialogWorkshop = workshop },
                                    onEdit = {
                                        editingWorkshop = workshop
                                        showEditorDialog = true
                                    },
                                    onToggleActive = { onToggleActive(workshop) },
                                    onDelete = { deleteTarget = workshop }
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showEditorDialog) {
        AdminWorkshopEditorDialog(
            initial = editingWorkshop,
            actionLoading = actionLoading,
            onDismiss = { showEditorDialog = false },
            onSave = { title, desc, instructor, track, schedule, duration, maxSeats, url, status, active ->
                onSaveWorkshop(
                    editingWorkshop?.id,
                    title,
                    desc,
                    instructor,
                    track,
                    schedule,
                    duration,
                    maxSeats,
                    url,
                    status,
                    active
                )
                showEditorDialog = false
            }
        )
    }

    attendeesDialogWorkshop?.let { ws ->
        AdminWorkshopAttendeesDialog(
            workshop = ws,
            registrationsFlow = remember(ws.id) { observeRegistrations(ws.id) },
            onDismiss = { attendeesDialogWorkshop = null }
        )
    }

    deleteTarget?.let { ws ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف الورشة؟", fontWeight = FontWeight.Bold) },
            text = { Text("سيتم حذف ورشة «${ws.title}» من الجدول بشكل نهائي.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteWorkshop(ws.id)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RawajError),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("حذف نهائي")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteTarget = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun AdminWorkshopMetricCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdminWorkshopCard(
    workshop: AcademyWorkshop,
    actionLoading: Boolean,
    onViewAttendees: () -> Unit,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    val (statusBg, statusFg) = when (workshop.statusEnum) {
        WorkshopStatus.LIVE -> RawajErrorContainer to RawajError
        WorkshopStatus.UPCOMING -> RawajGoldContainer to RawajGold
        WorkshopStatus.COMPLETED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_workshop_card_${workshop.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = statusBg) {
                        Text(
                            text = workshop.statusEnum.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = RawajCyanContainer) {
                        Text(
                            text = workshop.trackEnum.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = RawajCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (workshop.active) RawajSuccessContainer else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = if (workshop.active) "منشورة" else "مخفية",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (workshop.active) RawajSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = workshop.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = workshop.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = AdminPrimary, modifier = Modifier.size(15.dp))
                    Text(workshop.instructorName, style = MaterialTheme.typography.labelSmall)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = RawajGold, modifier = Modifier.size(15.dp))
                    Text("${workshop.scheduleLabel} (${workshop.durationMinutes} د)", style = MaterialTheme.typography.labelSmall)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onViewAttendees,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_workshop_attendees_${workshop.id}")
                ) {
                    Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("المسجلون (${workshop.attendeesCount}/${workshop.maxSeats})")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleActive,
                        enabled = !actionLoading
                    ) {
                        Icon(
                            imageVector = if (workshop.active) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (workshop.active) "إخفاء الورشة" else "نشر الورشة",
                            tint = AdminAccent
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        enabled = !actionLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "تعديل الورشة",
                            tint = AdminPrimary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        enabled = !actionLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "حذف الورشة",
                            tint = RawajError
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminWorkshopEditorDialog(
    initial: AcademyWorkshop?,
    actionLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        instructorName: String,
        track: WorkshopTrack,
        scheduleLabel: String,
        durationMinutes: Int,
        maxSeats: Int,
        meetingUrl: String,
        status: WorkshopStatus,
        active: Boolean
    ) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var instructor by remember(initial) { mutableStateOf(initial?.instructorName.orEmpty()) }
    var track by remember(initial) { mutableStateOf(initial?.trackEnum ?: WorkshopTrack.FLUTTER) }
    var schedule by remember(initial) { mutableStateOf(initial?.scheduleLabel.orEmpty()) }
    var durationText by remember(initial) { mutableStateOf((initial?.durationMinutes ?: 60L).toString()) }
    var maxSeatsText by remember(initial) { mutableStateOf((initial?.maxSeats ?: 50L).toString()) }
    var meetingUrl by remember(initial) { mutableStateOf(initial?.meetingUrl.orEmpty()) }
    var status by remember(initial) { mutableStateOf(initial?.statusEnum ?: WorkshopStatus.UPCOMING) }
    var active by remember(initial) { mutableStateOf(initial?.active ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "نشر ورشة مباشرة جديدة" else "تعديل بيانات الورشة",
                fontWeight = FontWeight.Bold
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
                    onValueChange = { if (it.length <= 120) { title = it; error = null } },
                    label = { Text("عنوان الورشة") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_workshop_title_input")
                )
                OutlinedTextField(
                    value = instructor,
                    onValueChange = { if (it.length <= 80) { instructor = it; error = null } },
                    label = { Text("اسم المدرب / المحاضر") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = schedule,
                    onValueChange = { if (it.length <= 80) { schedule = it; error = null } },
                    label = { Text("الموعد والتوقيت") },
                    placeholder = { Text("الخميس 25 ديسمبر • 8:00 مساءً") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { ch -> ch.isDigit() }.take(3); error = null },
                        label = { Text("المدة (دقيقة)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxSeatsText,
                        onValueChange = { maxSeatsText = it.filter { ch -> ch.isDigit() }.take(3); error = null },
                        label = { Text("الحد الأقصى للمقاعد") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 1000) { description = it; error = null } },
                    label = { Text("محاور ووصف الورشة") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = meetingUrl,
                    onValueChange = { if (it.length <= 300) { meetingUrl = it; error = null } },
                    label = { Text("رابط البث المباشر (اختياري • https://)") },
                    placeholder = { Text("https://meet.google.com/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("المسار:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WorkshopTrack.entries.forEach { t ->
                        FilterChip(
                            selected = track == t,
                            onClick = { track = t },
                            label = { Text(t.labelAr) }
                        )
                    }
                }

                Text("حالة الورشة:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WorkshopStatus.entries.forEach { s ->
                        FilterChip(
                            selected = status == s,
                            onClick = { status = s },
                            label = { Text(s.labelAr) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("إظهار الورشة للطلاب مباشرة", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = active, onCheckedChange = { active = it })
                }

                if (error != null) {
                    Text(
                        text = error!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = RawajError
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanDesc = description.trim()
                    val cleanInst = instructor.trim()
                    val cleanSched = schedule.trim()
                    val cleanUrl = meetingUrl.trim()
                    val duration = durationText.toIntOrNull() ?: 0
                    val maxSeats = maxSeatsText.toIntOrNull() ?: 0
                    val minSeatsAllowed = (initial?.attendeesCount ?: 0L).toInt().coerceAtLeast(5)
                    when {
                        cleanTitle.length !in 4..120 -> error = "العنوان يجب أن يكون بين 4 و120 حرفاً."
                        cleanInst.length !in 2..80 -> error = "اسم المدرب مطلوب (حرفان على الأقل)."
                        cleanSched.length !in 3..80 -> error = "يرجى إدخال موعد واضح للورشة."
                        cleanDesc.length !in 10..1000 -> error = "الوصف يجب أن يكون 10 أحرف على الأقل."
                        duration !in 15..300 -> error = "المدة يجب أن تكون بين 15 و300 دقيقة."
                        maxSeats !in minSeatsAllowed..500 -> error = "عدد المقاعد يجب أن يكون بين $minSeatsAllowed و500."
                        cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://") -> error = "رابط الجلسة يجب أن يبدأ بـ https://"
                        else -> onSave(cleanTitle, cleanDesc, cleanInst, track, cleanSched, duration, maxSeats, cleanUrl, status, active)
                    }
                },
                enabled = !actionLoading,
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_save_workshop_confirm_button")
            ) {
                Text(if (initial == null) "نشر الورشة" else "حفظ التعديلات")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun AdminWorkshopAttendeesDialog(
    workshop: AcademyWorkshop,
    registrationsFlow: Flow<UiState<List<WorkshopRegistration>>>,
    onDismiss: () -> Unit
) {
    val state by registrationsFlow.collectAsStateWithLifecycle(initialValue = UiState.Loading)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("المسجلون في الورشة", fontWeight = FontWeight.Bold)
                Text(
                    text = workshop.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = AdminPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            when (val current = state) {
                UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Text(current.message, color = RawajError, style = MaterialTheme.typography.bodySmall)
                }
                is UiState.Success -> {
                    if (current.data.isEmpty()) {
                        Text(
                            text = "لا يوجد طلاب مسجلون في هذه الورشة حتى الآن.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "إجمالي الحجوزات المؤكدة: ${current.data.size} / ${workshop.maxSeats}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = AdminAccent
                            )
                            current.data.forEachIndexed { idx, reg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${reg.studentName}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (reg.studentUsername.isNotBlank()) {
                                            Text(
                                                text = "@${reg.studentUsername}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AdminPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("إغلاق")
            }
        }
    )
}
