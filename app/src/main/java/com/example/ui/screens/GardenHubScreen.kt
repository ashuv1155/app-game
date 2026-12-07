package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProgress
import com.example.game.DifficultyGroup
import com.example.game.LevelCatalog
import com.example.game.LevelDefinition
import com.example.ui.components.AmbientFirefliesOverlay
import com.example.ui.components.CircularProgressRingCanvas
import com.example.ui.theme.FireflyGold
import com.example.ui.theme.FireflyGoldBright
import com.example.ui.theme.LocalFireflyColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val HeroSWaveShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h * 0.86f)
    cubicTo(
        w * 0.76f, h * 1.03f,
        w * 0.30f, h * 0.72f,
        0f, h * 0.90f
    )
    close()
}

private fun toRomanNumeral(number: Int): String = when (number) {
    1 -> "I"
    2 -> "II"
    3 -> "III"
    4 -> "IV"
    5 -> "V"
    6 -> "VI"
    7 -> "VII"
    8 -> "VIII"
    9 -> "IX"
    10 -> "X"
    11 -> "XI"
    12 -> "XII"
    13 -> "XIII"
    14 -> "XIV"
    15 -> "XV"
    16 -> "XVI"
    17 -> "XVII"
    18 -> "XVIII"
    19 -> "XIX"
    20 -> "XX"
    else -> number.toString()
}

@Composable
fun GardenHubScreen(
    progress: PlayerProgress,
    onSelectLevel: (Int) -> Unit,
    onPlayDaily: () -> Unit = {},
    onOpenTutorial: () -> Unit,
    onQuickToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val totalLevels = LevelCatalog.TOTAL_LEVELS
    val highestUnlockedId = progress.highestUnlockedLevelId(totalLevels)
    val nextLevel = remember(highestUnlockedId) { LevelCatalog.byId(highestUnlockedId) }
    val completedCount = progress.completedLevels.size
    val dailyDateKey = remember { LevelCatalog.dailyPuzzleForToday().first }
    val dailySolved = progress.isDailySolved(dailyDateKey)

    var selectedGroup by remember(nextLevel.group) { mutableStateOf(nextLevel.group) }
    val groupLevels = remember(selectedGroup) {
        LevelCatalog.levelsForChapter(selectedGroup)
    }
    val groupRoman = toRomanNumeral(selectedGroup.chapterNumber)
    val doneInGroup = groupLevels.count { it.id in progress.completedLevels }
    val groupRatio = (doneInGroup.toFloat() / groupLevels.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    var showChaptersDialog by remember { mutableStateOf(false) }
    var lockedNoticeMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(lockedNoticeMessage) {
        if (lockedNoticeMessage != null) {
            delay(2600L)
            lockedNoticeMessage = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        AmbientFirefliesOverlay()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Illustrated S-Wave Botanical Hero Banner
            item {
                IllustratedHeroBanner(
                    groupRoman = groupRoman,
                    chapterTitle = selectedGroup.title,
                    doneInGroup = doneInGroup,
                    groupTotal = groupLevels.size,
                    groupRatio = groupRatio,
                    nextLevelId = nextLevel.id,
                    allCompleted = completedCount >= totalLevels,
                    dailySolved = dailySolved,
                    onContinue = { onSelectLevel(nextLevel.id) },
                    onPlayDaily = onPlayDaily,
                    onQuickToggleTheme = onQuickToggleTheme,
                    onOpenTutorial = onOpenTutorial
                )
            }

            // Chapter Filter Pills (All 20 Chapters modal trigger + horizontal quick chips)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Almanac Drawer trigger for instant jumping across 20 chapters
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .height(40.dp)
                            .shadow(
                                elevation = if (!colors.isDark) 3.dp else 0.dp,
                                shape = RoundedCornerShape(50),
                                ambientColor = Color.Black.copy(alpha = 0.12f)
                            )
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, colors.goldAccent.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clickable { showChaptersDialog = true }
                            .padding(horizontal = 14.dp)
                            .testTag("open_chapters_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = "All 20 chapters",
                            tint = colors.goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chapters (${selectedGroup.chapterNumber}/20)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DifficultyGroup.entries.forEach { group ->
                        val isSelected = selectedGroup == group
                        val firstLevelId = (group.chapterNumber - 1) * 30 + 1
                        val chapterUnlocked = progress.isLevelUnlocked(firstLevelId)
                        val shortName = group.title.substringAfter(" ")
                        val bg = if (isSelected) colors.tealAccent else MaterialTheme.colorScheme.surface
                        val fg = when {
                            isSelected -> if (colors.isDark) Color(0xFF0B1120) else Color.White
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .height(40.dp)
                                .shadow(
                                    elevation = if (!isSelected && !colors.isDark) 3.dp else 0.dp,
                                    shape = RoundedCornerShape(50),
                                    ambientColor = Color.Black.copy(alpha = 0.12f)
                                )
                                .clip(RoundedCornerShape(50))
                                .background(bg)
                                .then(
                                    if (!isSelected) Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                                    else Modifier
                                )
                                .clickable { selectedGroup = group }
                                .padding(horizontal = 14.dp)
                                .testTag("filter_${group.name.lowercase()}")
                        ) {
                            if (!chapterUnlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Chapter locked",
                                    tint = fg.copy(alpha = 0.78f),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = "${group.chapterNumber}. $shortName",
                                style = MaterialTheme.typography.labelLarge,
                                color = fg
                            )
                        }
                    }
                }
            }

            // Illustrated Winding S-Curve Level Map (30 levels for selected chapter)
            item(key = selectedGroup.name) {
                IllustratedWindingLevelPath(
                    levels = groupLevels,
                    progress = progress,
                    highlightedLevelId = nextLevel.id,
                    onSelectLevel = { levelId ->
                        if (progress.isLevelUnlocked(levelId)) {
                            lockedNoticeMessage = null
                            onSelectLevel(levelId)
                        } else {
                            lockedNoticeMessage = "Complete Level ${levelId - 1} first to unlock Level $levelId."
                        }
                    },
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            // Offline Daily Night-Garden Challenge Card (placed below the main level path so Level 1 starts at top)
            item {
                DailyChallengeBannerCard(
                    dateKey = dailyDateKey,
                    solvedToday = dailySolved,
                    onClick = onPlayDaily,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = lockedNoticeMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 92.dp, start = 24.dp, end = 24.dp)
        ) {
            lockedNoticeMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                        .testTag("locked_level_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    if (showChaptersDialog) {
        ChaptersAlmanacDialog(
            selectedGroup = selectedGroup,
            progress = progress,
            onSelectGroup = { group ->
                selectedGroup = group
                showChaptersDialog = false
            },
            onDismiss = { showChaptersDialog = false }
        )
    }
}

@Composable
private fun DailyChallengeBannerCard(
    dateKey: String,
    solvedToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val shape = RoundedCornerShape(24.dp)
    val accent = if (solvedToday) colors.tealAccent else colors.goldAccent

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (colors.isDark) 8.dp else 5.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.22f)
            )
            .clip(shape)
            .border(1.2.dp, accent.copy(alpha = 0.55f), shape)
            .clickable(onClick = onClick)
            .testTag("daily_puzzle_footer_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (solvedToday) Icons.Rounded.AutoAwesome else Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAILY NIGHT GARDEN",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "7×7 Sanctuary • $dateKey",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = accent,
                contentColor = if (colors.isDark) Color(0xFF0B1120) else Color.White
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    if (solvedToday) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (solvedToday) "Solved" else "Play",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ChaptersAlmanacDialog(
    selectedGroup: DifficultyGroup,
    progress: PlayerProgress,
    onSelectGroup: (DifficultyGroup) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalFireflyColors.current
    val shape = RoundedCornerShape(28.dp)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .border(1.dp, colors.cardBorder, shape)
                .testTag("chapters_dialog")
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "ALL 20 CHAPTERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.tealAccent
                        )
                        Text(
                            text = "${progress.completedLevels.size} / ${LevelCatalog.TOTAL_LEVELS} Levels",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close chapters list",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(DifficultyGroup.entries) { group ->
                        val startId = (group.chapterNumber - 1) * 30 + 1
                        val endId = group.chapterNumber * 30
                        val doneCount = (startId..endId).count { it in progress.completedLevels }
                        val unlocked = progress.isLevelUnlocked(startId)
                        val isCurrent = group == selectedGroup
                        val rowShape = RoundedCornerShape(18.dp)

                        Surface(
                            shape = rowShape,
                            color = if (isCurrent) {
                                colors.tealAccent.copy(alpha = if (colors.isDark) 0.16f else 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .border(
                                    width = if (isCurrent) 1.5.dp else 1.dp,
                                    color = if (isCurrent) colors.tealAccent else colors.cardBorder,
                                    shape = rowShape
                                )
                                .clickable { onSelectGroup(group) }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "Locked chapter",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = "${toRomanNumeral(group.chapterNumber)}. ${group.title}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "$doneCount/30",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (doneCount == 30) colors.goldAccent else colors.tealAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = group.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (doneCount / 30f).coerceIn(0f, 1f) },
                                    color = if (doneCount == 30) colors.goldAccent else colors.tealAccent,
                                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IllustratedHeroBanner(
    groupRoman: String,
    chapterTitle: String,
    doneInGroup: Int,
    groupTotal: Int,
    groupRatio: Float,
    nextLevelId: Int,
    allCompleted: Boolean,
    dailySolved: Boolean,
    onContinue: () -> Unit,
    onPlayDaily: () -> Unit,
    onQuickToggleTheme: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val colors = LocalFireflyColors.current
    val heroGradient = if (colors.isDark) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF1A2250), Color(0xFF14314A), Color(0xFF17555B))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFFAEE6D3), Color(0xFFD9F3EA), Color(0xFFEEF9F5))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (colors.isDark) 14.dp else 6.dp,
                shape = HeroSWaveShape,
                ambientColor = colors.tealAccent.copy(alpha = 0.25f)
            )
            .clip(HeroSWaveShape)
            .background(heroGradient)
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            val w = size.width
            val h = size.height
            val lineTint = if (colors.isDark) Color(0xFF7BE3D5).copy(alpha = 0.28f) else Color(0xFF0D9488).copy(alpha = 0.28f)

            if (colors.isDark) {
                val moonCenter = Offset(w * 0.62f, h * 0.25f)
                drawCircle(color = FireflyGoldBright.copy(alpha = 0.90f), radius = 15f, center = moonCenter)
                drawCircle(color = Color(0xFF172D4B), radius = 13f, center = Offset(moonCenter.x + 6f, moonCenter.y - 3f))
                listOf(
                    Offset(w * 0.72f, h * 0.19f),
                    Offset(w * 0.48f, h * 0.16f),
                    Offset(w * 0.88f, h * 0.18f)
                ).forEach { sp ->
                    drawCircle(color = FireflyGoldBright.copy(alpha = 0.55f), radius = 2.5f, center = sp)
                }
            } else {
                val sunC = Offset(w * 0.28f, h * 0.22f)
                drawCircle(color = Color(0xFF0D9488).copy(alpha = 0.35f), radius = 9f, center = sunC, style = Stroke(2f))
                for (r in 0 until 8) {
                    val deg = r * 45f
                    rotate(deg, pivot = sunC) {
                        drawLine(
                            color = Color(0xFF0D9488).copy(alpha = 0.3f),
                            start = Offset(sunC.x, sunC.y - 13f),
                            end = Offset(sunC.x, sunC.y - 18f),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                val bf = Offset(w * 0.87f, h * 0.26f)
                drawOval(color = lineTint, topLeft = Offset(bf.x - 14f, bf.y - 10f), size = Size(12f, 16f), style = Stroke(2f))
                drawOval(color = lineTint, topLeft = Offset(bf.x + 2f, bf.y - 10f), size = Size(12f, 16f), style = Stroke(2f))
            }

            drawBotanicalSpray(origin = Offset(w * 0.05f, h * 0.88f), tiltDeg = 28f, scale = 1.0f, tint = lineTint)
            drawBotanicalSpray(origin = Offset(w * 0.90f, h * 0.84f), tiltDeg = -22f, scale = 1.15f, tint = lineTint)

            val rim = Path().apply {
                moveTo(0f, h * 0.90f)
                cubicTo(w * 0.30f, h * 0.72f, w * 0.76f, h * 1.03f, w, h * 0.86f)
            }
            drawPath(
                path = rim,
                color = colors.tealAccent.copy(alpha = if (colors.isDark) 0.50f else 0.35f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Firefly Flow",
                        style = MaterialTheme.typography.displaySmall,
                        color = if (colors.isDark) Color.White else Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Chapter $groupRoman • $chapterTitle",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (colors.isDark) Color(0xFFCBD5E1) else Color(0xFF334155),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            if (colors.isDark) Color(0xFF0B1120).copy(alpha = 0.45f)
                            else Color.White.copy(alpha = 0.75f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressRingCanvas(
                        progress = groupRatio,
                        trackColor = if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color(0xFF0D9488).copy(alpha = 0.18f),
                        activeColor = colors.tealAccent,
                        strokeWidthPx = 11f,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "$doneInGroup/$groupTotal",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (colors.isDark) Color.White else Color(0xFF0F172A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(50),
                            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        )
                        .testTag("continue_level_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (allCompleted) "Replay Lv. 1" else "Continue • Lv. $nextLevelId",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val btnBg = if (colors.isDark) Color(0xFF0B1120).copy(alpha = 0.50f) else Color.White.copy(alpha = 0.85f)
                    val btnFg = if (colors.isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                    IconButton(
                        onClick = onPlayDaily,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(btnBg)
                            .border(
                                width = 1.dp,
                                color = if (dailySolved) colors.tealAccent.copy(alpha = 0.65f) else colors.goldAccent.copy(alpha = 0.65f),
                                shape = CircleShape
                            )
                            .testTag("daily_puzzle_button")
                    ) {
                        Icon(
                            imageVector = if (dailySolved) Icons.Rounded.AutoAwesome else Icons.Rounded.CalendarMonth,
                            contentDescription = "Daily 7×7 Challenge",
                            tint = if (dailySolved) colors.tealAccent else colors.goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onQuickToggleTheme,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(btnBg)
                            .border(1.dp, colors.cardBorder, CircleShape)
                            .testTag("quick_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (colors.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (colors.isDark) "Switch to Daylight White theme" else "Switch to Midnight Dark theme",
                            tint = btnFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenTutorial,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(btnBg)
                            .border(1.dp, colors.cardBorder, CircleShape)
                            .testTag("tutorial_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "How to Play",
                            tint = btnFg,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawBotanicalSpray(
    origin: Offset,
    tiltDeg: Float,
    scale: Float,
    tint: Color
) {
    rotate(tiltDeg, pivot = origin) {
        val stemH = 90f * scale
        drawLine(
            color = tint,
            start = origin,
            end = Offset(origin.x, origin.y - stemH),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
        for (i in 1..4) {
            val y = origin.y - i * (stemH / 5f)
            val lw = 22f * scale
            val lh = 10f * scale
            rotate(-28f, pivot = Offset(origin.x, y)) {
                drawOval(color = tint, topLeft = Offset(origin.x - lw, y - lh * 0.5f), size = Size(lw, lh), style = Stroke(1.8f))
            }
            rotate(28f, pivot = Offset(origin.x, y)) {
                drawOval(color = tint, topLeft = Offset(origin.x, y - lh * 0.5f), size = Size(lw, lh), style = Stroke(1.8f))
            }
        }
    }
}

@Composable
private fun IllustratedWindingLevelPath(
    levels: List<LevelDefinition>,
    progress: PlayerProgress,
    highlightedLevelId: Int,
    onSelectLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val density = LocalDensity.current
    val nodeSize = 64.dp
    val stepY = 96.dp
    val topMargin = 22.dp
    val bottomMargin = 30.dp
    val totalHeight = topMargin + stepY * (levels.size - 1).coerceAtLeast(0) + nodeSize + bottomMargin

    val pulse = rememberInfiniteTransition(label = "current_node_pulse")
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.52f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "current_halo"
    )

    val xFractions = remember {
        listOf(0.24f, 0.74f, 0.24f, 0.74f, 0.24f, 0.74f, 0.26f, 0.72f)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val nodePx = with(density) { nodeSize.toPx() }
        val stepYPx = with(density) { stepY.toPx() }
        val topMarginPx = with(density) { topMargin.toPx() }

        val centers = remember(levels, widthPx) {
            levels.mapIndexed { idx, _ ->
                val frac = xFractions[idx % xFractions.size]
                val cx = widthPx * frac
                val cy = topMarginPx + idx * stepYPx + nodePx * 0.5f
                Offset(cx, cy)
            }
        }

        val dottedMutedColor = if (colors.isDark) {
            Color.White.copy(alpha = 0.16f)
        } else {
            Color(0xFF0F172A).copy(alpha = 0.14f)
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawGardenHillsBackdrop(
                w = size.width,
                h = size.height,
                isDark = colors.isDark
            )

            val dotEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 14f), 0f)
            val stitchEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 12f), 0f)

            for (i in 0 until centers.lastIndex) {
                val p1 = centers[i]
                val p2 = centers[i + 1]
                val midY = (p1.y + p2.y) * 0.5f
                val path = Path().apply {
                    moveTo(p1.x, p1.y)
                    cubicTo(p1.x, midY, p2.x, midY, p2.x, p2.y)
                }
                val fromLevel = levels[i]
                val toLevel = levels[i + 1]
                val isCompletedLink = fromLevel.id in progress.completedLevels && toLevel.id in progress.completedLevels
                val isEnteringCurrent = fromLevel.id in progress.completedLevels && toLevel.id == highlightedLevelId

                when {
                    isEnteringCurrent -> {
                        drawPath(
                            path = path,
                            color = colors.goldAccent.copy(alpha = 0.28f),
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = path,
                            color = colors.goldAccent,
                            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = path,
                            color = Color.White.copy(alpha = 0.72f),
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, pathEffect = stitchEffect)
                        )
                    }
                    isCompletedLink -> {
                        drawPath(
                            path = path,
                            color = colors.tealAccent.copy(alpha = if (colors.isDark) 0.24f else 0.16f),
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = path,
                            color = colors.tealAccent,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = path,
                            color = Color.White.copy(alpha = 0.65f),
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = stitchEffect)
                        )
                    }
                    else -> {
                        drawPath(
                            path = path,
                            color = dottedMutedColor,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, pathEffect = dotEffect)
                        )
                    }
                }
            }
        }

        levels.forEachIndexed { idx, level ->
            val center = centers[idx]
            val isDone = level.id in progress.completedLevels
            val isUnlocked = progress.isLevelUnlocked(level.id)
            val isCurrent = level.id == highlightedLevelId && !isDone && isUnlocked
            val earnedStars = progress.starsForLevel(level.id)

            IllustratedLevelMedallion(
                level = level,
                isDone = isDone,
                earnedStars = earnedStars,
                isUnlocked = isUnlocked,
                isCurrent = isCurrent,
                haloAlpha = pulseAlpha,
                onClick = { onSelectLevel(level.id) },
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (center.x - nodePx * 0.5f).roundToInt(),
                            y = (center.y - nodePx * 0.5f).roundToInt()
                        )
                    }
            )
        }
    }
}

private fun DrawScope.drawGardenHillsBackdrop(
    w: Float,
    h: Float,
    isDark: Boolean
) {
    val hill1 = if (isDark) Color(0xFF191D48).copy(alpha = 0.52f) else Color(0xFFC5E99B).copy(alpha = 0.45f)
    val hill2 = if (isDark) Color(0xFF13254B).copy(alpha = 0.58f) else Color(0xFFAAD977).copy(alpha = 0.36f)
    val fernColor = if (isDark) Color(0xFF1D3A4F) else Color(0xFF6BA858).copy(alpha = 0.45f)

    var y = 260f
    var flip = false
    while (y < h - 80f) {
        val hillPath = Path().apply {
            if (!flip) {
                moveTo(0f, y)
                cubicTo(w * 0.35f, y - 90f, w * 0.70f, y + 60f, w, y - 35f)
                lineTo(w, y + 210f)
                lineTo(0f, y + 210f)
            } else {
                moveTo(0f, y - 40f)
                cubicTo(w * 0.30f, y + 55f, w * 0.68f, y - 85f, w, y)
                lineTo(w, y + 210f)
                lineTo(0f, y + 210f)
            }
            close()
        }
        drawPath(hillPath, color = if (flip) hill1 else hill2)

        val sideX = if (flip) w * 0.08f else w * 0.90f
        drawBotanicalSpray(
            origin = Offset(sideX, y + 65f),
            tiltDeg = if (flip) 18f else -18f,
            scale = 0.72f,
            tint = fernColor
        )
        drawOval(
            color = if (isDark) Color(0xFF28354E).copy(alpha = 0.7f) else Color(0xFF94A3B8).copy(alpha = 0.45f),
            topLeft = Offset(if (flip) w * 0.11f else w * 0.78f, y + 54f),
            size = Size(34f, 18f)
        )

        y += 380f
        flip = !flip
    }
}

@Composable
private fun IllustratedLevelMedallion(
    level: LevelDefinition,
    isDone: Boolean,
    earnedStars: Int,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    haloAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val shape = RoundedCornerShape(20.dp)

    val bgColor = when {
        isDone -> colors.tealAccent
        isCurrent -> MaterialTheme.colorScheme.primary
        else -> if (colors.isDark) Color(0xFF141C33).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.92f)
    }
    val fgColor = when {
        isDone -> if (colors.isDark) Color(0xFF0B1120) else Color.White
        isCurrent -> MaterialTheme.colorScheme.onPrimary
        isUnlocked -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val a11yLabel = when {
        isDone -> "Level ${level.id}, ${level.name}, completed with $earnedStars stars"
        isUnlocked -> "Level ${level.id}, ${level.name}, unlocked"
        else -> "Level ${level.id}, locked until level ${level.id - 1} is completed"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .border(
                            width = 7.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = haloAlpha),
                            shape = RoundedCornerShape(24.dp)
                        )
                )
            }

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .semantics { contentDescription = a11yLabel }
                    .shadow(
                        elevation = if (isCurrent) 12.dp else if (!colors.isDark) 6.dp else 8.dp,
                        shape = shape,
                        ambientColor = if (isCurrent) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.18f)
                    )
                    .clip(shape)
                    .background(bgColor)
                    .then(
                        if (!isDone && !isCurrent) Modifier.border(1.dp, colors.cardBorder, shape)
                        else Modifier
                    )
                    .clickable(onClick = onClick)
                    .testTag("level_button_${level.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${level.id}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (level.id >= 100) 17.sp else 20.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = fgColor
                )
            }

            if (isDone) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = colors.tealAccent,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Canvas(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                ) {
                    drawRoundRect(
                        color = FireflyGold,
                        topLeft = Offset(size.width * 0.22f, size.height * 0.18f),
                        size = Size(size.width * 0.56f, size.height * 0.66f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFF47341E),
                        topLeft = Offset(size.width * 0.22f, size.height * 0.18f),
                        size = Size(size.width * 0.56f, size.height * 0.66f),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(width = 2f)
                    )
                }
            } else if (!isUnlocked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .shadow(2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(if (colors.isDark) Color(0xFF1F2A48) else Color.White)
                        .border(1.dp, colors.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        if (isDone && earnedStars > 0) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(3) { starIdx ->
                    val filled = starIdx < earnedStars
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (filled) colors.goldBright else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        } else if (isCurrent) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "CURRENT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    letterSpacing = 1.0.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
