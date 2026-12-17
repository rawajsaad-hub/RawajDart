package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.GamificationSummary
import com.example.data.curriculum.LeaderboardRankingEngine
import com.example.data.curriculum.LeaderboardSortMode
import com.example.data.curriculum.MyLeaderboardPosition
import com.example.data.curriculum.RankedLeaderboardRow
import com.example.data.model.DiplomaStudent
import com.example.data.model.LeaderboardEntry
import com.example.data.model.UiState
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    isGuest: Boolean,
    currentUserId: String?,
    diplomaProfile: DiplomaStudent?,
    gamificationSummary: GamificationSummary,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    myEntry: LeaderboardEntry?,
    cheeredUserIds: Set<String>,
    actionLoading: Boolean,
    onBack: () -> Unit,
    onGoToDiploma: () -> Unit,
    onJoinOrUpdate: (displayName: String, visible: Boolean) -> Unit,
    onToggleCheer: (targetUserId: String) -> Unit
) {
    BackHandler { onBack() }

    var sortMode by remember { mutableStateOf(LeaderboardSortMode.XP) }
    var showEditDialog by remember { mutableStateOf(false) }

    val suggestedName = remember(myEntry, diplomaProfile) {
        myEntry?.displayName?.takeIf { it.isNotBlank() }
            ?: diplomaProfile?.username?.takeIf { it.isNotBlank() }
            ?: diplomaProfile?.fullName?.takeIf { it.isNotBlank() }
            ?: Firebase.auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: "طالب_رواج"
    }

    val rawEntries = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val xpRanked = remember(rawEntries) {
        LeaderboardRankingEngine.sortAndRank(rawEntries, LeaderboardSortMode.XP)
    }
    val displayRows = remember(rawEntries, sortMode) {
        LeaderboardRankingEngine.sortAndRank(rawEntries, sortMode)
    }
    val myPosition = remember(xpRanked, currentUserId) {
        currentUserId?.let { LeaderboardRankingEngine.evaluateMyPosition(xpRanked, it) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "لوحة المتصدرين والتحفيز",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isGuest) {
                                "منافسة إيجابية بين طلاب دبلوم Rawaj Dart"
                            } else {
                                "${rawEntries.size} متعلم نشط في الترتيب العام"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("leaderboard_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة"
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isGuest) {
                    item {
                        GuestLeaderboardInviteCard(
                            summary = gamificationSummary,
                            onGoToDiploma = onGoToDiploma
                        )
                    }
                } else {
                    // My Rank / Join Card
                    item {
                        MyLeaderboardPositionCard(
                            summary = gamificationSummary,
                            myEntry = myEntry,
                            myPosition = myPosition,
                            actionLoading = actionLoading,
                            onOpenEdit = { showEditDialog = true },
                            onQuickJoin = {
                                onJoinOrUpdate(suggestedName, true)
                            },
                            onToggleVisibility = {
                                val targetVisible = !(myEntry?.visible ?: true)
                                onJoinOrUpdate(suggestedName, targetVisible)
                            }
                        )
                    }

                    // Sort Mode Filter Chips
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LeaderboardSortMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = sortMode == mode,
                                    onClick = { sortMode = mode },
                                    label = { Text(mode.labelAr) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("leaderboard_sort_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }

                    when (leaderboardState) {
                        UiState.Loading -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(36.dp),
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
                                        text = leaderboardState.message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                        is UiState.Success -> {
                            if (displayRows.isEmpty()) {
                                item {
                                    EmptyLeaderboardCard(
                                        onJoin = { onJoinOrUpdate(suggestedName, true) }
                                    )
                                }
                            } else {
                                item {
                                    LeaderboardPodiumCard(
                                        topRows = displayRows.take(3),
                                        sortMode = sortMode
                                    )
                                }

                                item {
                                    Text(
                                        text = "الترتيب العام للطلاب (${displayRows.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                items(displayRows, key = { it.entry.userId }) { row ->
                                    val isMe = row.entry.userId == currentUserId
                                    val isCheered = row.entry.userId in cheeredUserIds
                                    LeaderboardStudentRowCard(
                                        row = row,
                                        isMe = isMe,
                                        isCheered = isCheered,
                                        onToggleCheer = { onToggleCheer(row.entry.userId) }
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showEditDialog) {
        EditLeaderboardProfileDialog(
            initialName = suggestedName,
            initialVisible = myEntry?.visible ?: true,
            isLoading = actionLoading,
            onDismiss = { showEditDialog = false },
            onConfirm = { newName, visible ->
                onJoinOrUpdate(newName, visible)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun GuestLeaderboardInviteCard(
    summary: GamificationSummary,
    onGoToDiploma: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RawajGold.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = RawajGoldContainer) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = RawajGold,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(32.dp)
                )
            }
            Text(
                text = "نافس زملاءك في دبلوم Rawaj Dart",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "لديك حالياً ${summary.totalXp} XP وسلسلة ${summary.effectiveStreakDays} يوم. سجّل الدخول بحساب Google لعرض ترتيبك ومشاركة تقدمك وتحفيز زملائك.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onGoToDiploma,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("leaderboard_guest_signin_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("الانتقال لبوابة الدبلوم وتسجيل الدخول")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyLeaderboardPositionCard(
    summary: GamificationSummary,
    myEntry: LeaderboardEntry?,
    myPosition: MyLeaderboardPosition?,
    actionLoading: Boolean,
    onOpenEdit: () -> Unit,
    onQuickJoin: () -> Unit,
    onToggleVisibility: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("my_leaderboard_position_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Default.Leaderboard,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Column {
                        Text(
                            text = when {
                                myEntry == null -> "لم تنضم إلى لوحة المتصدرين بعد"
                                !myEntry.visible -> "ظهورك مخفي حالياً"
                                myPosition != null -> "مركزك الحالي: #${myPosition.rank} من ${myPosition.totalParticipants}"
                                else -> "مرتبتك: ${summary.rankTitleAr}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = myEntry?.displayName ?: summary.rankTitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (myEntry != null) {
                    IconButton(
                        onClick = onOpenEdit,
                        modifier = Modifier.testTag("leaderboard_edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "تعديل اسم العرض في لوحة المتصدرين",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusBadge(
                    text = "${summary.totalXp} XP",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    icon = Icons.Default.Bolt
                )
                StatusBadge(
                    text = "${summary.effectiveStreakDays} يوم Streak",
                    containerColor = RawajGoldContainer,
                    contentColor = RawajGold,
                    icon = Icons.Default.LocalFireDepartment
                )
                if (myEntry != null) {
                    StatusBadge(
                        text = "${myEntry.cheersCount} تشجيع من الزملاء",
                        containerColor = RawajCyanContainer,
                        contentColor = RawajCyan,
                        icon = Icons.Default.Favorite
                    )
                }
            }

            if (myEntry == null) {
                Text(
                    text = "انضم الآن باسم عرض يناسبك ليظهر تقدمك وتحصل على تحفيز زملائك في الدبلوم.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onQuickJoin,
                    enabled = !actionLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("leaderboard_join_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("انضم للوحة المتصدرين الآن")
                }
            } else if (!myEntry.visible) {
                Text(
                    text = "تم إخفاء بطاقتك من القائمة العامة. يمكنك تفعيل الظهور في أي وقت للمنافسة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onToggleVisibility,
                    enabled = !actionLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("leaderboard_toggle_visibility_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("إظهار ترتيبي للزملاء")
                }
            } else {
                if (myPosition != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RawajGoldContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = RawajGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = myPosition.motivationMessageAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenEdit,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تعديل الاسم")
                    }
                    OutlinedButton(
                        onClick = onToggleVisibility,
                        enabled = !actionLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("leaderboard_toggle_visibility_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إخفاء ظهوري")
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardPodiumCard(
    topRows: List<RankedLeaderboardRow>,
    sortMode: LeaderboardSortMode
) {
    val first = topRows.getOrNull(0)
    val second = topRows.getOrNull(1)
    val third = topRows.getOrNull(2)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_podium_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = RawajPlumDeep)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(RawajPlumDeep, RawajPlum)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = RawajGold
                        )
                        Text(
                            text = "منصة التتويج — ${sortMode.labelAr}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (second != null) {
                        PodiumColumn(
                            row = second,
                            sortMode = sortMode,
                            accent = RawajCyan,
                            elevated = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (first != null) {
                        PodiumColumn(
                            row = first,
                            sortMode = sortMode,
                            accent = RawajGold,
                            elevated = true,
                            modifier = Modifier.weight(1.12f)
                        )
                    }
                    if (third != null) {
                        PodiumColumn(
                            row = third,
                            sortMode = sortMode,
                            accent = Color(0xFFE0B4FF),
                            elevated = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumColumn(
    row: RankedLeaderboardRow,
    sortMode: LeaderboardSortMode,
    accent: Color,
    elevated: Boolean,
    modifier: Modifier = Modifier
) {
    val metricText = when (sortMode) {
        LeaderboardSortMode.XP -> "${row.entry.totalXp} XP"
        LeaderboardSortMode.STREAK -> "${row.entry.streakDays} يوم"
        LeaderboardSortMode.CHEERS -> "${row.entry.cheersCount} 👏"
        LeaderboardSortMode.BADGES -> "${row.entry.unlockedBadgesCount} شارة"
    }
    Surface(
        modifier = modifier.heightIn(min = if (elevated) 144.dp else 118.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = if (elevated) 0.16f else 0.10f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(shape = CircleShape, color = accent) {
                Text(
                    text = "#${row.rank}",
                    style = MaterialTheme.typography.labelMedium,
                    color = RawajPlumDeep,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = row.entry.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = metricText,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = row.entry.rankTitleAr,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeaderboardStudentRowCard(
    row: RankedLeaderboardRow,
    isMe: Boolean,
    isCheered: Boolean,
    onToggleCheer: () -> Unit
) {
    val entry = row.entry
    val rankColor = when (row.rank) {
        1 -> RawajGold
        2 -> RawajCyan
        3 -> RawajPlum
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leaderboard_row_${entry.userId}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMe) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isMe) 1.5.dp else 1.dp,
            color = if (isMe) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = rankColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "#${row.rank}",
                            style = MaterialTheme.typography.titleSmall,
                            color = rankColor,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = entry.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (entry.approvedStudent) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "طالب دبلوم معتمد",
                                    tint = RawajSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (isMe) {
                                StatusBadge(
                                    text = "أنت",
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                )
                            }
                        }
                        Text(
                            text = entry.rankTitleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (isMe) {
                    StatusBadge(
                        text = "${entry.cheersCount} تشجيع",
                        containerColor = RawajCyanContainer,
                        contentColor = RawajCyan,
                        icon = Icons.Default.Favorite
                    )
                } else {
                    OutlinedButton(
                        onClick = onToggleCheer,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("leaderboard_cheer_${entry.userId}"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCheered) RawajGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isCheered) RawajGoldContainer.copy(alpha = 0.65f) else Color.Transparent,
                            contentColor = if (isCheered) RawajGold else MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = if (isCheered) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isCheered) "تم التحفيز" else "شجّع زميلك",
                            tint = if (isCheered) RawajGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isCheered) "حُفّز (${entry.cheersCount})" else "شجّع (${entry.cheersCount})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusBadge(
                    text = "${entry.totalXp} XP",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    icon = Icons.Default.Bolt
                )
                StatusBadge(
                    text = "${entry.streakDays} يوم",
                    containerColor = RawajGoldContainer,
                    contentColor = RawajGold,
                    icon = Icons.Default.LocalFireDepartment
                )
                StatusBadge(
                    text = "${entry.completedLessonsCount} درس",
                    containerColor = RawajCyanContainer,
                    contentColor = RawajCyan,
                    icon = Icons.Default.MenuBook
                )
                StatusBadge(
                    text = "${entry.unlockedBadgesCount} شارة",
                    containerColor = RawajSuccessContainer,
                    contentColor = RawajSuccess,
                    icon = Icons.Default.MilitaryTech
                )
            }
        }
    }
}

@Composable
private fun EmptyLeaderboardCard(onJoin: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = RawajGold,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "كن أول المتصدرين في دفعتك!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "شارك تقدمك الآن ليظهر اسمك ونقاطك في لوحة الشرف التحفيزية.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onJoin,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("أضفني إلى لوحة المتصدرين")
            }
        }
    }
}

@Composable
private fun EditLeaderboardProfileDialog(
    initialName: String,
    initialVisible: Boolean,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (displayName: String, visible: Boolean) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var visible by remember(initialVisible) { mutableStateOf(initialVisible) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بطاقتك في لوحة المتصدرين") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "يظهر هذا الاسم العام ونقاطك فقط للزملاء دون عرض بريدك أو رقمك الشخصي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("اسم العرض في اللوحة") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_display_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الظهور لبقية طلاب الدبلوم",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = visible,
                        onCheckedChange = { visible = it },
                        modifier = Modifier.testTag("leaderboard_visibility_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, visible) },
                enabled = !isLoading && name.trim().length in 2..40,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("leaderboard_save_profile_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("حفظ")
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
