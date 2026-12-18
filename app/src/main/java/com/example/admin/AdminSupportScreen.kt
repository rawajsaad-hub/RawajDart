package com.example.admin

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketCategory
import com.example.data.model.SupportTicketStatus
import com.example.data.model.UiState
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
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSupportScreen(
    ticketsState: UiState<List<SupportTicket>>,
    actionLoading: Boolean,
    onReplyTicket: (ticketId: String, replyText: String, status: SupportTicketStatus) -> Unit,
    onDeleteTicket: (ticketId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var statusFilter by remember { mutableStateOf("open") }
    var categoryFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<SupportTicket?>(null) }
    var deleteTarget by remember { mutableStateOf<SupportTicket?>(null) }

    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    val openCount = remember(tickets) { tickets.count { it.statusEnum == SupportTicketStatus.OPEN } }
    val answeredCount = remember(tickets) { tickets.count { it.statusEnum == SupportTicketStatus.ANSWERED } }
    val closedCount = remember(tickets) { tickets.count { it.statusEnum == SupportTicketStatus.CLOSED } }

    val filteredTickets = remember(tickets, statusFilter, categoryFilter, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        tickets.filter { ticket ->
            val matchesStatus = statusFilter == "all" || ticket.status == statusFilter
            val matchesCategory = categoryFilter == "all" || ticket.category == categoryFilter
            val matchesQuery = q.isBlank() ||
                ticket.subject.lowercase(Locale.US).contains(q) ||
                ticket.message.lowercase(Locale.US).contains(q) ||
                ticket.studentName.lowercase(Locale.US).contains(q) ||
                ticket.studentUsername.lowercase(Locale.US).contains(q)
            matchesStatus && matchesCategory && matchesQuery
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "إدارة تذاكر الدعم الأكاديمي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$openCount مفتوحة بانتظار الرد • إجمالي ${tickets.size} تذكرة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_support_back_button")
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
                    .testTag("admin_support_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summary KPI Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminSupportMetricCard(
                            label = "مفتوحة",
                            value = openCount.toString(),
                            accent = RawajGold,
                            modifier = Modifier.weight(1f)
                        )
                        AdminSupportMetricCard(
                            label = "تم الرد",
                            value = answeredCount.toString(),
                            accent = AdminAccent,
                            modifier = Modifier.weight(1f)
                        )
                        AdminSupportMetricCard(
                            label = "مغلقة",
                            value = closedCount.toString(),
                            accent = AdminPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Search bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث باسم الطالب، اليوزر، أو عنوان التذكرة...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_support_search_input")
                    )
                }

                // Status Filter Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val statuses = listOf(
                            "open" to "مفتوحة ($openCount)",
                            "answered" to "تم الرد ($answeredCount)",
                            "closed" to "مغلقة ($closedCount)",
                            "all" to "الكل (${tickets.size})"
                        )
                        items(statuses) { (raw, label) ->
                            FilterChip(
                                selected = statusFilter == raw,
                                onClick = { statusFilter = raw },
                                label = { Text(label) },
                                modifier = Modifier.testTag("admin_support_status_$raw")
                            )
                        }
                    }
                }

                // Category Filter Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = categoryFilter == "all",
                                onClick = { categoryFilter = "all" },
                                label = { Text("كل التصنيفات") }
                            )
                        }
                        items(SupportTicketCategory.entries) { cat ->
                            FilterChip(
                                selected = categoryFilter == cat.raw,
                                onClick = { categoryFilter = cat.raw },
                                label = { Text(cat.labelAr) }
                            )
                        }
                    }
                }

                when (ticketsState) {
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
                                    text = ticketsState.message,
                                    color = RawajError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (filteredTickets.isEmpty()) {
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
                                            imageVector = Icons.Default.Forum,
                                            contentDescription = null,
                                            tint = AdminPrimary.copy(alpha = 0.6f),
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = "لا توجد تذاكر مطابقة للتصفية الحالية",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredTickets, key = { it.id }) { ticket ->
                                AdminTicketCard(
                                    ticket = ticket,
                                    actionLoading = actionLoading,
                                    onReplyClick = { replyTarget = ticket },
                                    onDeleteClick = { deleteTarget = ticket }
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    replyTarget?.let { ticket ->
        AdminReplyTicketDialog(
            ticket = ticket,
            actionLoading = actionLoading,
            onDismiss = { replyTarget = null },
            onConfirm = { replyText, status ->
                onReplyTicket(ticket.id, replyText, status)
                replyTarget = null
            }
        )
    }

    deleteTarget?.let { ticket ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف تذكرة الدعم؟", fontWeight = FontWeight.Bold) },
            text = { Text("سيتم حذف تذكرة «${ticket.subject}» نهائياً من السجل.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTicket(ticket.id)
                        deleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RawajError),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_confirm_delete_ticket_button")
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
private fun AdminSupportMetricCard(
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
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AdminTicketCard(
    ticket: SupportTicket,
    actionLoading: Boolean,
    onReplyClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd • HH:mm", Locale.US) }
    val dateText = remember(ticket.updatedAt, ticket.createdAt) {
        val date = (ticket.updatedAt ?: ticket.createdAt)?.toDate()
        if (date != null) dateFormatter.format(date) else "الآن"
    }
    val (statusBg, statusFg) = when (ticket.statusEnum) {
        SupportTicketStatus.OPEN -> RawajGoldContainer to RawajGold
        SupportTicketStatus.ANSWERED -> RawajSuccessContainer to RawajSuccess
        SupportTicketStatus.CLOSED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_ticket_card_${ticket.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = 1.dp,
            color = if (ticket.statusEnum == SupportTicketStatus.OPEN) {
                RawajGold.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = AdminPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = buildString {
                            append(ticket.studentName.ifBlank { "طالب" })
                            if (ticket.studentUsername.isNotBlank()) {
                                append(" (@${ticket.studentUsername})")
                            }
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AdminPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBg
                ) {
                    Text(
                        text = ticket.statusEnum.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RawajCyanContainer
                ) {
                    Text(
                        text = ticket.categoryEnum.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = RawajCyan,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = ticket.subject,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = ticket.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val followUp = ticket.studentFollowUp?.trim().orEmpty()
            if (followUp.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RawajGoldContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "متابعة الطالب الإضافية:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = RawajGold
                        )
                        Text(
                            text = followUp,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            val existingReply = ticket.adminReply?.trim().orEmpty()
            if (existingReply.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RawajSuccessContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = RawajSuccess,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "رد الإدارة الحالي:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = RawajSuccess
                            )
                        }
                        Text(
                            text = existingReply,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onReplyClick,
                    enabled = !actionLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_reply_ticket_button_${ticket.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Reply,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (existingReply.isBlank()) "الرد على التذكرة" else "تحديث الرد / الحالة")
                }

                IconButton(
                    onClick = onDeleteClick,
                    enabled = !actionLoading,
                    modifier = Modifier.testTag("admin_delete_ticket_button_${ticket.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف التذكرة",
                        tint = RawajError
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminReplyTicketDialog(
    ticket: SupportTicket,
    actionLoading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, SupportTicketStatus) -> Unit
) {
    var replyText by remember(ticket.id) { mutableStateOf(ticket.adminReply.orEmpty()) }
    var targetStatus by remember(ticket.id) {
        mutableStateOf(
            if (ticket.statusEnum == SupportTicketStatus.CLOSED) {
                SupportTicketStatus.CLOSED
            } else {
                SupportTicketStatus.ANSWERED
            }
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SupportAgent,
                    contentDescription = null,
                    tint = AdminPrimary
                )
                Text("الرد الرسمي على التذكرة", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${ticket.studentName} • ${ticket.subject}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AdminPrimary
                )
                OutlinedTextField(
                    value = replyText,
                    onValueChange = {
                        if (it.length <= 1500) {
                            replyText = it
                            error = null
                        }
                    },
                    label = { Text("رد الإدارة") },
                    placeholder = { Text("اكتب إجابة واضحة ومفيدة للطالب...") },
                    minLines = 4,
                    maxLines = 7,
                    supportingText = { Text("${replyText.trim().length}/1500 حرف") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_reply_ticket_input")
                )

                Text(
                    text = "حالة التذكرة بعد الرد:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = targetStatus == SupportTicketStatus.ANSWERED,
                        onClick = { targetStatus = SupportTicketStatus.ANSWERED },
                        label = { Text("تم الرد") },
                        modifier = Modifier.testTag("admin_reply_status_answered")
                    )
                    FilterChip(
                        selected = targetStatus == SupportTicketStatus.CLOSED,
                        onClick = { targetStatus = SupportTicketStatus.CLOSED },
                        label = { Text("تم الرد وإغلاق") },
                        modifier = Modifier.testTag("admin_reply_status_closed")
                    )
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
                    val clean = replyText.trim()
                    if (clean.length < 3) {
                        error = "يرجى كتابة رد واضح (3 أحرف على الأقل)."
                    } else {
                        onConfirm(clean, targetStatus)
                    }
                },
                enabled = !actionLoading,
                colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("admin_reply_ticket_confirm_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("إرسال الرد")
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
