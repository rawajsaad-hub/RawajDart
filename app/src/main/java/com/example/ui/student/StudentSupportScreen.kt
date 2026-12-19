package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.GoogleSignInButton
import com.example.data.model.DiplomaStudent
import com.example.data.model.SupportTicket
import com.example.data.model.SupportTicketCategory
import com.example.data.model.SupportTicketStatus
import com.example.data.model.UiState
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajError
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import java.text.SimpleDateFormat
import java.util.Locale

private enum class StudentTicketFilter(val labelAr: String) {
    ALL("الكل"),
    OPEN("مفتوحة"),
    ANSWERED("تم الرد"),
    CLOSED("مغلقة")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudentSupportScreen(
    isGuest: Boolean,
    diplomaProfile: DiplomaStudent?,
    ticketsState: UiState<List<SupportTicket>>,
    actionLoading: Boolean,
    onCreateTicket: (
        category: SupportTicketCategory,
        subject: String,
        message: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onAddFollowUp: (ticketId: String, followUp: String, onSuccess: () -> Unit) -> Unit,
    onCloseTicket: (ticketId: String) -> Unit,
    onAuthError: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedFilter by remember { mutableStateOf(StudentTicketFilter.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var followUpTarget by remember { mutableStateOf<SupportTicket?>(null) }

    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    val filteredTickets = remember(tickets, selectedFilter) {
        when (selectedFilter) {
            StudentTicketFilter.ALL -> tickets
            StudentTicketFilter.OPEN -> tickets.filter { it.statusEnum == SupportTicketStatus.OPEN }
            StudentTicketFilter.ANSWERED -> tickets.filter { it.statusEnum == SupportTicketStatus.ANSWERED }
            StudentTicketFilter.CLOSED -> tickets.filter { it.statusEnum == SupportTicketStatus.CLOSED }
        }
    }
    val openCount = remember(tickets) { tickets.count { it.statusEnum == SupportTicketStatus.OPEN } }
    val answeredCount = remember(tickets) { tickets.count { it.statusEnum == SupportTicketStatus.ANSWERED } }
    val closedCount = remember(tickets) { tickets.count { it.statusEnum == SupportTicketStatus.CLOSED } }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "مركز الدعم والتواصل الأكاديمي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "تواصل مباشر مع إدارة ومدربي رواج كود",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("student_support_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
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
            if (isGuest) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .testTag("student_support_guest_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = RawajCyanContainer
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SupportAgent,
                                    contentDescription = null,
                                    tint = RawajCyan,
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .size(38.dp)
                                )
                            }
                            Text(
                                text = "مركز الدعم الأكاديمي للطلاب",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "سجّل الدخول بحساب Google لفتح تذاكر دعم خاصة للاستفسارات الأكاديمية، مراجعة المشاريع، الشهادات والقيد، ومتابعة ردود الإدارة الرسمية مباشرة داخل التطبيق.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            GoogleSignInButton(
                                label = "تسجيل الدخول بحساب Google",
                                onAuthSuccess = {},
                                onAuthError = onAuthError
                            )
                        }
                    }

                    com.example.ui.components.RawajContactChannelsCard(
                        modifier = Modifier.widthIn(max = 520.dp),
                        testTagPrefix = "support_guest_contact"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .testTag("student_support_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Direct Contact Icons Card (Email + Management & Customer Service WhatsApp)
                    item {
                        com.example.ui.components.RawajContactChannelsCard(
                            testTagPrefix = "support_contact"
                        )
                    }

                    // Hero Banner with live counters + Create Ticket CTA
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(RawajPlumDeep, RawajPlum)
                                        )
                                    )
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SupportAgent,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .size(26.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "مرحباً ${diplomaProfile?.fullName?.takeIf { it.isNotBlank() } ?: "بك"} 👋",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "أرسل استفسارك للإدارة وستصلك الإجابة الرسمية هنا وفي صندوق التنبيهات.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SupportStatPill(
                                        label = "مفتوحة",
                                        count = openCount,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SupportStatPill(
                                        label = "تم الرد",
                                        count = answeredCount,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SupportStatPill(
                                        label = "مغلقة",
                                        count = closedCount,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Button(
                                    onClick = { showCreateDialog = true },
                                    enabled = !actionLoading,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("student_create_ticket_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "فتح تذكرة دعم جديدة",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Filter Chips
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(StudentTicketFilter.entries) { filter ->
                                val count = when (filter) {
                                    StudentTicketFilter.ALL -> tickets.size
                                    StudentTicketFilter.OPEN -> openCount
                                    StudentTicketFilter.ANSWERED -> answeredCount
                                    StudentTicketFilter.CLOSED -> closedCount
                                }
                                FilterChip(
                                    selected = selectedFilter == filter,
                                    onClick = { selectedFilter = filter },
                                    label = { Text("${filter.labelAr} ($count)") },
                                    modifier = Modifier.testTag("student_support_filter_${filter.name.lowercase(Locale.US)}")
                                )
                            }
                        }
                    }

                    // Tickets Content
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
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                                ) {
                                    Text(
                                        text = ticketsState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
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
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Forum,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                                modifier = Modifier.size(38.dp)
                                            )
                                            Text(
                                                text = if (tickets.isEmpty()) "لا توجد تذاكر دعم بعد" else "لا توجد تذاكر في هذا التصنيف",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "هل لديك استفسار حول درس، مشروع تطبيقي، أو اعتماد الشهادة؟ افتح تذكرة الآن وسيرد عليك فريق الأكاديمية.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(filteredTickets, key = { it.id }) { ticket ->
                                    StudentTicketCard(
                                        ticket = ticket,
                                        actionLoading = actionLoading,
                                        onAddFollowUpClick = { followUpTarget = ticket },
                                        onCloseClick = { onCloseTicket(ticket.id) }
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateSupportTicketDialog(
            actionLoading = actionLoading,
            onDismiss = { showCreateDialog = false },
            onSubmit = { category, subject, message ->
                onCreateTicket(category, subject, message) {
                    showCreateDialog = false
                }
            }
        )
    }

    followUpTarget?.let { ticket ->
        StudentFollowUpDialog(
            ticket = ticket,
            actionLoading = actionLoading,
            onDismiss = { followUpTarget = null },
            onSubmit = { followUpText ->
                onAddFollowUp(ticket.id, followUpText) {
                    followUpTarget = null
                }
            }
        )
    }
}

@Composable
private fun SupportStatPill(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun StudentTicketCard(
    ticket: SupportTicket,
    actionLoading: Boolean,
    onAddFollowUpClick: () -> Unit,
    onCloseClick: () -> Unit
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
            .testTag("student_ticket_card_${ticket.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (ticket.statusEnum == SupportTicketStatus.ANSWERED) {
                RawajSuccess.copy(alpha = 0.45f)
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RawajCyanContainer
                ) {
                    Text(
                        text = ticket.categoryEnum.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = RawajCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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

            // Admin official reply card
            val reply = ticket.adminReply?.trim().orEmpty()
            if (reply.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RawajSuccessContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, RawajSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = RawajSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "رد إدارة رواج كود الرسمي",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = RawajSuccess
                            )
                        }
                        Text(
                            text = reply,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Student follow-up note if present
            val followUp = ticket.studentFollowUp?.trim().orEmpty()
            if (followUp.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "متابعتك الإضافية:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = followUp,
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
                Text(
                    text = "آخر تحديث: $dateText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onAddFollowUpClick,
                        enabled = !actionLoading,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("student_ticket_followup_button_${ticket.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Reply,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (ticket.statusEnum == SupportTicketStatus.CLOSED) "إعادة فتح" else "متابعة",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    if (ticket.statusEnum != SupportTicketStatus.CLOSED) {
                        TextButton(
                            onClick = onCloseClick,
                            enabled = !actionLoading,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("student_ticket_close_button_${ticket.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "إغلاق",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateSupportTicketDialog(
    actionLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (SupportTicketCategory, String, String) -> Unit
) {
    var category by remember { mutableStateOf(SupportTicketCategory.ACADEMIC) }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "فتح تذكرة دعم جديدة",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "اختر تصنيف الطلب:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupportTicketCategory.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.labelAr) },
                            modifier = Modifier.testTag("ticket_category_${item.raw}")
                        )
                    }
                }

                OutlinedTextField(
                    value = subject,
                    onValueChange = {
                        if (it.length <= 120) {
                            subject = it
                            validationError = null
                        }
                    },
                    label = { Text("عنوان التذكرة") },
                    placeholder = { Text("مثال: استفسار حول مشروع المستوى المتوسط") },
                    singleLine = true,
                    supportingText = { Text("${subject.trim().length}/120 حرف") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ticket_subject_input")
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = {
                        if (it.length <= 1500) {
                            message = it
                            validationError = null
                        }
                    },
                    label = { Text("تفاصيل الاستفسار أو المشكلة") },
                    placeholder = { Text("اشرح طلبك بوضوح ليتمكن الفريق من مساعدتك بسرعة...") },
                    minLines = 4,
                    maxLines = 7,
                    supportingText = { Text("${message.trim().length}/1500 حرف (10 أحرف على الأقل)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ticket_message_input")
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = RawajError
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanSubject = subject.trim()
                    val cleanMessage = message.trim()
                    when {
                        cleanSubject.length < 3 -> validationError = "يرجى كتابة عنوان واضح (3 أحرف على الأقل)."
                        cleanMessage.length < 10 -> validationError = "يرجى كتابة تفاصيل الطلب (10 أحرف على الأقل)."
                        else -> onSubmit(category, cleanSubject, cleanMessage)
                    }
                },
                enabled = !actionLoading,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("submit_ticket_confirm_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("إرسال التذكرة")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun StudentFollowUpDialog(
    ticket: SupportTicket,
    actionLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var followUp by remember { mutableStateOf(ticket.studentFollowUp.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "إضافة متابعة على التذكرة",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "التذكرة: ${ticket.subject}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "عند إرسال المتابعة ستُعاد التذكرة إلى حالة «مفتوحة» ليراجعها المشرف.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = followUp,
                    onValueChange = {
                        if (it.length <= 1000) {
                            followUp = it
                            error = null
                        }
                    },
                    label = { Text("نص المتابعة") },
                    minLines = 3,
                    maxLines = 6,
                    supportingText = { Text("${followUp.trim().length}/1000 حرف") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_followup_input")
                )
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
                    val clean = followUp.trim()
                    if (clean.length < 3) {
                        error = "يرجى كتابة 3 أحرف على الأقل."
                    } else {
                        onSubmit(clean)
                    }
                },
                enabled = !actionLoading,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("student_followup_submit_button")
            ) {
                Text("إرسال المتابعة")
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
