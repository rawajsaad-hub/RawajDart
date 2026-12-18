package com.example.ui.student

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlashcardCategory
import com.example.data.curriculum.FlashcardDeck
import com.example.data.curriculum.FlashcardRating
import com.example.data.curriculum.FlashcardReviewState
import com.example.data.curriculum.SpacedRepetitionEngine
import com.example.data.curriculum.StreakCalculator
import com.example.data.curriculum.StudyFlashcard
import com.example.ui.components.DartCodeLab
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlum
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajPlumVibrant
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer
import com.example.ui.theme.RawajWarning
import com.example.ui.theme.RawajWarningContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsReviewScreen(
    reviews: Map<String, FlashcardReviewState>,
    initialCardId: String? = null,
    onRateCard: (cardId: String, rating: FlashcardRating) -> Unit,
    onResetReviews: () -> Unit,
    onOpenLinkedLesson: (lessonId: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val todayEpochDay = remember { StreakCalculator.localEpochDay() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Study Session, 1 = Browse All
    var trackFilter by remember { mutableStateOf<DiplomaTrack?>(null) }
    var onlyDueFilter by remember { mutableStateOf(false) }
    var categoryFilter by remember { mutableStateOf<FlashcardCategory?>(null) }
    var pinnedCardId by remember(initialCardId) { mutableStateOf(initialCardId) }
    var isFlipped by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val allCards = FlashcardDeck.allCards
    val totalCount = allCards.size
    val dueTodayCount = remember(reviews, todayEpochDay) {
        allCards.count { SpacedRepetitionEngine.isDueToday(reviews[it.id], todayEpochDay) }
    }
    val masteredCount = remember(reviews) {
        allCards.count { reviews[it.id]?.isMastered == true }
    }

    val filteredQueue = remember(reviews, trackFilter, onlyDueFilter, categoryFilter, todayEpochDay) {
        val base = allCards.filter { card ->
            (trackFilter == null || card.track == trackFilter) &&
                (categoryFilter == null || card.category == categoryFilter) &&
                (!onlyDueFilter || SpacedRepetitionEngine.isDueToday(reviews[card.id], todayEpochDay))
        }
        SpacedRepetitionEngine.sortStudyQueue(base, reviews, todayEpochDay)
    }

    val activeCard: StudyFlashcard? = remember(pinnedCardId, filteredQueue) {
        pinnedCardId?.let { id -> FlashcardDeck.findById(id) } ?: filteredQueue.firstOrNull()
    }

    LaunchedEffect(activeCard?.id) {
        isFlipped = false
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "بطاقات المراجعة السريعة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "التكرار المتباعد الذكي لمفاهيم Dart 3 و Flutter",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("flashcards_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "الرجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("flashcards_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = "إعادة تعيين جدول المراجعة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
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
                    .widthIn(max = 780.dp)
                    .testTag("flashcards_review_screen")
            ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("جلسة المراجعة ($dueTodayCount)") },
                    icon = { Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("flashcards_tab_study")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("كل البطاقات ($totalCount)") },
                    icon = { Icon(Icons.Default.ViewAgenda, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("flashcards_tab_browse")
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Progress Summary
                item {
                    FlashcardsHeroCard(
                        dueTodayCount = dueTodayCount,
                        masteredCount = masteredCount,
                        totalCount = totalCount
                    )
                }

                // Filters
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = trackFilter == null && !onlyDueFilter,
                            onClick = {
                                trackFilter = null
                                onlyDueFilter = false
                                pinnedCardId = null
                            },
                            label = { Text("الكل ($totalCount)") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("fc_filter_all")
                        )
                        FilterChip(
                            selected = onlyDueFilter,
                            onClick = {
                                onlyDueFilter = !onlyDueFilter
                                pinnedCardId = null
                            },
                            label = { Text("المستحقة اليوم ($dueTodayCount)") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("fc_filter_due")
                        )
                        FilterChip(
                            selected = trackFilter == DiplomaTrack.DART,
                            onClick = {
                                trackFilter = if (trackFilter == DiplomaTrack.DART) null else DiplomaTrack.DART
                                pinnedCardId = null
                            },
                            label = { Text("Dart 3") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("fc_filter_dart")
                        )
                        FilterChip(
                            selected = trackFilter == DiplomaTrack.FLUTTER,
                            onClick = {
                                trackFilter = if (trackFilter == DiplomaTrack.FLUTTER) null else DiplomaTrack.FLUTTER
                                pinnedCardId = null
                            },
                            label = { Text("Flutter") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("fc_filter_flutter")
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = categoryFilter == null,
                            onClick = {
                                categoryFilter = null
                                pinnedCardId = null
                            },
                            label = { Text("كل المحاور") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FlashcardCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = {
                                    categoryFilter = if (categoryFilter == cat) null else cat
                                    pinnedCardId = null
                                },
                                label = { Text(cat.labelAr) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    if (activeCard == null) {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, RawajSuccess.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = RawajSuccess,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = "أحسنت! لا توجد بطاقات مستحقة في هذا الفلتر",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = RawajSuccess
                                    )
                                    Text(
                                        text = "يمكنك إزالة الفلتر أو تصفح كل البطاقات للمراجعة الحرة.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            onlyDueFilter = false
                                            trackFilter = null
                                            categoryFilter = null
                                            pinnedCardId = null
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("عرض جميع البطاقات")
                                    }
                                }
                            }
                        }
                    } else {
                        val cardReviewState = reviews[activeCard.id]
                        item(key = "study_card_${activeCard.id}") {
                            FlippableFlashcardStage(
                                card = activeCard,
                                reviewState = cardReviewState,
                                todayEpochDay = todayEpochDay,
                                isFlipped = isFlipped,
                                onFlipToggle = { isFlipped = !isFlipped },
                                onOpenLinkedLesson = onOpenLinkedLesson
                            )
                        }

                        item(key = "rating_controls_${activeCard.id}") {
                            AnimatedVisibility(visible = isFlipped) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "كيف كان تذكّرك لهذه البطاقة؟",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FlashcardRatingButton(
                                            rating = FlashcardRating.AGAIN,
                                            intervalLabel = SpacedRepetitionEngine.previewNextIntervalLabelAr(
                                                cardReviewState,
                                                FlashcardRating.AGAIN,
                                                todayEpochDay
                                            ),
                                            containerColor = RawajWarningContainer,
                                            contentColor = RawajWarning,
                                            onClick = {
                                                onRateCard(activeCard.id, FlashcardRating.AGAIN)
                                                pinnedCardId = null
                                                isFlipped = false
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("fc_rate_again")
                                        )
                                        FlashcardRatingButton(
                                            rating = FlashcardRating.GOOD,
                                            intervalLabel = SpacedRepetitionEngine.previewNextIntervalLabelAr(
                                                cardReviewState,
                                                FlashcardRating.GOOD,
                                                todayEpochDay
                                            ),
                                            containerColor = RawajCyanContainer,
                                            contentColor = RawajCyan,
                                            onClick = {
                                                onRateCard(activeCard.id, FlashcardRating.GOOD)
                                                pinnedCardId = null
                                                isFlipped = false
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("fc_rate_good")
                                        )
                                        FlashcardRatingButton(
                                            rating = FlashcardRating.EASY,
                                            intervalLabel = SpacedRepetitionEngine.previewNextIntervalLabelAr(
                                                cardReviewState,
                                                FlashcardRating.EASY,
                                                todayEpochDay
                                            ),
                                            containerColor = RawajSuccessContainer,
                                            contentColor = RawajSuccess,
                                            onClick = {
                                                onRateCard(activeCard.id, FlashcardRating.EASY)
                                                pinnedCardId = null
                                                isFlipped = false
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("fc_rate_easy")
                                        )
                                    }
                                }
                            }
                            AnimatedVisibility(visible = !isFlipped) {
                                Button(
                                    onClick = { isFlipped = true },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("fc_flip_card_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flip,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("اقلب البطاقة لعرض الإجابة")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredQueue, key = { it.id }) { card ->
                        val state = reviews[card.id]
                        val isDue = SpacedRepetitionEngine.isDueToday(state, todayEpochDay)
                        FlashcardBrowseRow(
                            card = card,
                            isMastered = state?.isMastered == true,
                            isDue = isDue,
                            onClick = {
                                pinnedCardId = card.id
                                isFlipped = false
                                selectedTab = 0
                            }
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("إعادة تعيين جدول المراجعة؟") },
            text = { Text("سيتم تصفير تقدم التكرار المتباعد وإرجاع جميع البطاقات كمستحقة للمراجعة اليوم.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        pinnedCardId = null
                        onResetReviews()
                    }
                ) {
                    Text("إعادة التعيين")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun FlashcardsHeroCard(
    dueTodayCount: Int,
    masteredCount: Int,
    totalCount: Int
) {
    val ratio = if (totalCount > 0) masteredCount.toFloat() / totalCount else 0f
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(RawajPlumDeep, RawajPlum, RawajPlumVibrant))
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(
                        text = "مستحقة اليوم: $dueTodayCount",
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White,
                        icon = Icons.Default.Schedule
                    )
                    StatusBadge(
                        text = "متقنة: $masteredCount / $totalCount",
                        containerColor = RawajGoldContainer,
                        contentColor = RawajGold
                    )
                }
                Text(
                    text = "ثبّت المفاهيم بـ 5 دقائق مراجعة يومية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = RawajGold,
                    trackColor = Color.White.copy(alpha = 0.22f)
                )
            }
        }
    }
}

@Composable
private fun FlippableFlashcardStage(
    card: StudyFlashcard,
    reviewState: FlashcardReviewState?,
    todayEpochDay: Long,
    isFlipped: Boolean,
    onFlipToggle: () -> Unit,
    onOpenLinkedLesson: (String) -> Unit
) {
    val isDue = SpacedRepetitionEngine.isDueToday(reviewState, todayEpochDay)
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isFlipped) RawajCyan.copy(alpha = 0.55f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onFlipToggle)
            .testTag("flippable_flashcard_stage")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (card.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart 3",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                StatusBadge(
                    text = card.levelId.titleAr,
                    containerColor = RawajCyanContainer,
                    contentColor = RawajCyan
                )
                Spacer(Modifier.weight(1f))
                StatusBadge(
                    text = if (isDue) "مستحقة الآن" else "مجدولة لاحقاً",
                    containerColor = if (isDue) RawajGoldContainer else RawajSuccessContainer,
                    contentColor = if (isDue) RawajGold else RawajSuccess
                )
            }

            AnimatedContent(
                targetState = isFlipped,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)))
                        .togetherWith(fadeOut(tween(160)))
                },
                label = "flashcard_flip"
            ) { flipped ->
                if (!flipped) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 170.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = card.category.labelAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = card.frontPromptAr,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "اضغط على البطاقة لإظهار الإجابة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "الإجابة المركّزة",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = RawajCyan
                        )
                        Text(
                            text = card.backAnswerAr,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        card.codeHint?.let { snippet ->
                            DartCodeLab(code = snippet)
                        }
                        card.linkedLessonId?.let { lessonId ->
                            OutlinedButton(
                                onClick = { onOpenLinkedLesson(lessonId) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("fc_open_linked_lesson_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("راجع الدرس الكامل المرتبط بهذه البطاقة")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardRatingButton(
    rating: FlashcardRating,
    intervalLabel: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        modifier = modifier.heightIn(min = 58.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = rating.labelAr,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = intervalLabel,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FlashcardBrowseRow(
    card: StudyFlashcard,
    isMastered: Boolean,
    isDue: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isMastered) RawajSuccess.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("fc_browse_row_${card.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (card.track == DiplomaTrack.FLUTTER) "Flutter" else "Dart",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                StatusBadge(
                    text = card.category.labelAr,
                    containerColor = RawajCyanContainer,
                    contentColor = RawajCyan
                )
                Spacer(Modifier.weight(1f))
                if (isMastered) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "بطاقة متقنة",
                        tint = RawajSuccess,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (isDue) {
                    StatusBadge(
                        text = "مستحقة",
                        containerColor = RawajGoldContainer,
                        contentColor = RawajGold
                    )
                }
            }
            Text(
                text = card.frontPromptAr,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
