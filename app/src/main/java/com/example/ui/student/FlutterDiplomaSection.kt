package com.example.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.LevelId
import com.example.data.curriculum.PracticalProjectSpec
import com.example.ui.components.LockChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.RawajCyan
import com.example.ui.theme.RawajCyanContainer
import com.example.ui.theme.RawajGold
import com.example.ui.theme.RawajGoldContainer
import com.example.ui.theme.RawajPlumDeep
import com.example.ui.theme.RawajPlumVibrant
import com.example.ui.theme.RawajSuccess
import com.example.ui.theme.RawajSuccessContainer

private sealed interface FlutterCabinEntry {
    data class LevelCabin(val level: LevelId) : FlutterCabinEntry
    data class CapstoneCabin(val project: PracticalProjectSpec) : FlutterCabinEntry
}

@Composable
fun FlutterDiplomaHomeSection(
    completedLessons: Set<String>,
    completedProjects: Set<String>,
    dartLessonsByLevel: Map<LevelId, List<DartLesson>>,
    onOpenFlutterLevelPage: (LevelId) -> Unit,
    onOpenFlutterProjectSpec: (PracticalProjectSpec) -> Unit,
    onContinueDartTrack: () -> Unit,
    onLockedFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFlutterUnlocked = remember(completedLessons, completedProjects, dartLessonsByLevel) {
        CurriculumGate.isFlutterDiplomaUnlocked(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            dartLessonsByLevel = dartLessonsByLevel
        )
    }

    val dartAllLessons = remember(dartLessonsByLevel) { dartLessonsByLevel.values.flatten() }
    val dartDoneLessons = dartAllLessons.count { it.id in completedLessons }
    val dartProjectIds = remember {
        DartCurriculum.levelProjects.values.map { it.id }.toSet() + DartCurriculum.diplomaCapstone.id
    }
    val dartDoneProjects = dartProjectIds.count { it in completedProjects }
    val dartReadinessTotal = (dartAllLessons.size + dartProjectIds.size).coerceAtLeast(1)
    val dartReadinessProgress = (dartDoneLessons + dartDoneProjects).toFloat() / dartReadinessTotal

    val flutterLessonsByLevel = FlutterCurriculum.lessonsByLevel
    val flutterAllLessons = FlutterCurriculum.allLessons
    val flutterDoneLessons = flutterAllLessons.count { it.id in completedLessons }
    val flutterProjectIds = remember {
        FlutterCurriculum.levelProjects.values.map { it.id }.toSet() + FlutterCurriculum.diplomaCapstone.id
    }
    val flutterDoneProjects = flutterProjectIds.count { it in completedProjects }
    val flutterProgress = if (flutterAllLessons.isNotEmpty()) {
        flutterDoneLessons.toFloat() / flutterAllLessons.size
    } else 0f

    val isFlutterCapstoneUnlocked = remember(completedLessons, completedProjects, isFlutterUnlocked) {
        CurriculumGate.isCapstoneUnlocked(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = flutterLessonsByLevel,
            levelProjects = FlutterCurriculum.levelProjects,
            prerequisiteUnlocked = isFlutterUnlocked
        )
    }

    val isFlutterDiplomaDone = remember(completedLessons, completedProjects, isFlutterUnlocked) {
        CurriculumGate.isDiplomaCompleted(
            completedLessons = completedLessons,
            completedProjects = completedProjects,
            lessonsByLevel = flutterLessonsByLevel,
            levelProjects = FlutterCurriculum.levelProjects,
            capstoneId = FlutterCurriculum.diplomaCapstone.id,
            prerequisiteUnlocked = isFlutterUnlocked
        )
    }

    val activeFlutterLevel = remember(completedLessons, completedProjects, isFlutterUnlocked) {
        if (!isFlutterUnlocked) LevelId.BEGINNER
        else FlutterCurriculum.levels.lastOrNull { level ->
            CurriculumGate.isLevelUnlocked(
                level = level,
                completedLessons = completedLessons,
                completedProjects = completedProjects,
                lessonsByLevel = flutterLessonsByLevel,
                levelProjects = FlutterCurriculum.levelProjects,
                prerequisiteUnlocked = true
            )
        } ?: LevelId.BEGINNER
    }

    val cabins = remember {
        FlutterCurriculum.levels.map { FlutterCabinEntry.LevelCabin(it) } +
            FlutterCabinEntry.CapstoneCabin(FlutterCurriculum.diplomaCapstone)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("flutter_diploma_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Title & Stage Badge
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusBadge(
                text = "المرحلة الثانية • بعد إتمام دبلوم Dart",
                containerColor = RawajCyanContainer,
                contentColor = RawajCyan,
                icon = Icons.Default.PhoneAndroid
            )
            Text(
                text = "قسم دبلوم تعلم Flutter بجميع المستويات",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "منهج تطبيقي كامل لبناء تطبيقات Android و iOS بـ Material 3 وإدارة الحالة والمعمارية النظيفة",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Gate & Progress Banner Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("flutter_diploma_banner"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2A43)),
            border = BorderStroke(
                width = 1.2.dp,
                color = if (isFlutterUnlocked) RawajCyan.copy(alpha = 0.75f) else RawajGold.copy(alpha = 0.55f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            if (isFlutterUnlocked) {
                                listOf(Color(0xFF005C97), Color(0xFF0B3259), RawajPlumDeep)
                            } else {
                                listOf(Color(0xFF1A2540), Color(0xFF2B1745))
                            }
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isFlutterDiplomaDone -> Icons.Default.EmojiEvents
                                        isFlutterUnlocked -> Icons.Default.Widgets
                                        else -> Icons.Default.Lock
                                    },
                                    contentDescription = null,
                                    tint = if (isFlutterUnlocked) Color(0xFF7CE8FF) else Color(0xFFFFD17A),
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = when {
                                        isFlutterDiplomaDone -> "مبارك! أتممت دبلوم Flutter بالكامل"
                                        isFlutterUnlocked -> "دبلوم Flutter مفتوح الآن!"
                                        else -> "بوابة دبلوم Flutter (تُفتح بعد Dart)"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isFlutterUnlocked) {
                                        "جميع المستويات الثلاثة ومشروع المتجر النهائي جاهزة لتقدمك التدريجي"
                                    } else {
                                        "أتمم دبلوم Dart بالكامل لفتح الدروس العملية؛ ويمكنك معاينة خطة Flutter بالأسفل الآن"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.86f)
                                )
                            }
                        }
                    }

                    // Progress indicator (either Dart Readiness to unlock Flutter, or Flutter progress itself)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isFlutterUnlocked) {
                                    "تقدم دبلوم Flutter: $flutterDoneLessons/${flutterAllLessons.size} دروس • $flutterDoneProjects/4 مشاريع"
                                } else {
                                    "جاهزية الفتح من دبلوم Dart: $dartDoneLessons/${dartAllLessons.size} دروس • $dartDoneProjects/4 مشاريع"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            Text(
                                text = "${((if (isFlutterUnlocked) flutterProgress else dartReadinessProgress) * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isFlutterUnlocked) Color(0xFF7CE8FF) else Color(0xFFFFD17A),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (isFlutterUnlocked) flutterProgress else dartReadinessProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (isFlutterUnlocked) Color(0xFF4CE0FF) else Color(0xFFF4B942),
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                    }

                    Button(
                        onClick = {
                            if (isFlutterUnlocked) {
                                onOpenFlutterLevelPage(activeFlutterLevel)
                            } else {
                                onContinueDartTrack()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0A2A43)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("flutter_banner_primary_cta")
                    ) {
                        Text(
                            text = if (isFlutterUnlocked) {
                                "متابعة ${activeFlutterLevel.titleAr} في Flutter"
                            } else {
                                "استكمل دبلوم Dart لفتح قسم Flutter"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Responsive Cabins Grid for All Flutter Levels + Flutter Capstone
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = when {
                maxWidth >= 820.dp -> 4
                maxWidth >= 340.dp -> 2
                else -> 1
            }
            val rows = cabins.chunked(columns)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { rowEntries ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowEntries.forEach { entry ->
                            when (entry) {
                                is FlutterCabinEntry.LevelCabin -> {
                                    val level = entry.level
                                    val unlocked = CurriculumGate.isLevelUnlocked(
                                        level = level,
                                        completedLessons = completedLessons,
                                        completedProjects = completedProjects,
                                        lessonsByLevel = flutterLessonsByLevel,
                                        levelProjects = FlutterCurriculum.levelProjects,
                                        prerequisiteUnlocked = isFlutterUnlocked
                                    )
                                    val lessonsInLvl = flutterLessonsByLevel[level].orEmpty()
                                    val doneInLvl = lessonsInLvl.count { it.id in completedLessons }
                                    val projDone = FlutterCurriculum.levelProjects[level]?.id?.let {
                                        it in completedProjects
                                    } == true

                                    FlutterLevelCabinCard(
                                        level = level,
                                        isUnlocked = unlocked,
                                        doneCount = doneInLvl,
                                        totalCount = lessonsInLvl.size,
                                        projectDone = projDone,
                                        onClick = { onOpenFlutterLevelPage(level) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                is FlutterCabinEntry.CapstoneCabin -> {
                                    val capstone = entry.project
                                    val isDone = capstone.id in completedProjects
                                    FlutterCapstoneCabinCard(
                                        project = capstone,
                                        isUnlocked = isFlutterCapstoneUnlocked,
                                        isCompleted = isDone,
                                        onClick = {
                                            if (isFlutterCapstoneUnlocked) {
                                                onOpenFlutterProjectSpec(capstone)
                                            } else {
                                                val msg = if (!isFlutterUnlocked) {
                                                    "أتمم دبلوم Dart أولاً، ثم أكمل مستويات Flutter الثلاثة لفتح مشروع التخرج النهائي في Flutter."
                                                } else {
                                                    "يُفتح مشروع التخرج لدبلوم Flutter بعد إتمام جميع مستويات Flutter الثلاثة ومشاريعها."
                                                }
                                                onLockedFeedback(msg)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                        }
                        repeat(columns - rowEntries.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlutterLevelCabinCard(
    level: LevelId,
    isUnlocked: Boolean,
    doneCount: Int,
    totalCount: Int,
    projectDone: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (level) {
        LevelId.BEGINNER -> RawajCyan
        LevelId.INTERMEDIATE -> Color(0xFF0284C7)
        LevelId.ADVANCED -> RawajPlumVibrant
    }
    val levelCompleted = doneCount >= totalCount && projectDone
    val progress = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f

    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("flutter_cabin_level_${level.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            }
        ),
        border = BorderStroke(
            width = 1.2.dp,
            color = when {
                levelCompleted -> RawajSuccess.copy(alpha = 0.55f)
                isUnlocked -> accentColor.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isUnlocked) accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            imageVector = when {
                                levelCompleted -> Icons.Default.CheckCircle
                                isUnlocked -> Icons.Default.Widgets
                                else -> Icons.Default.Lock
                            },
                            contentDescription = null,
                            tint = when {
                                levelCompleted -> RawajSuccess
                                isUnlocked -> accentColor
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier
                                .padding(9.dp)
                                .size(20.dp)
                        )
                    }
                    LockChip(isUnlocked = isUnlocked, isCompleted = levelCompleted)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Flutter • ${level.badgeForTrack(DiplomaTrack.FLUTTER)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = level.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = level.subtitleForTrack(DiplomaTrack.FLUTTER),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$doneCount/$totalCount دروس",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (projectDone) "مشروع منجز ✓" else "+ مشروع عملي",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (projectDone) RawajSuccess else accentColor
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (levelCompleted) RawajSuccess else accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUnlocked) "دخول المستوى" else "استعراض الخطة",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isUnlocked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (isUnlocked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FlutterCapstoneCabinCard(
    project: PracticalProjectSpec,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("flutter_cabin_capstone"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) {
                RawajSuccessContainer.copy(alpha = 0.72f)
            } else {
                RawajCyanContainer.copy(alpha = if (isUnlocked) 0.85f else 0.45f)
            }
        ),
        border = BorderStroke(
            1.2.dp,
            if (isCompleted) RawajSuccess.copy(alpha = 0.65f) else RawajCyan.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = (if (isCompleted) RawajSuccess else RawajCyan).copy(alpha = 0.18f)
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.RocketLaunch,
                            contentDescription = null,
                            tint = if (isCompleted) RawajSuccess else RawajCyan,
                            modifier = Modifier
                                .padding(9.dp)
                                .size(20.dp)
                        )
                    }
                    LockChip(isUnlocked = isUnlocked, isCompleted = isCompleted)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "التخرج النهائي • Flutter",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCompleted) RawajSuccess else RawajCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = project.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUnlocked) "فتح مشروع تخرج Flutter" else "مغلق حتى إتمام المستويات",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCompleted) RawajSuccess else RawajCyan,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = if (isCompleted) RawajSuccess else RawajCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
