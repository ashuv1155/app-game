package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProgress
import com.example.game.DifficultyGroup
import com.example.game.LevelCatalog
import com.example.game.LevelDefinition
import com.example.ui.components.AmbientFirefliesOverlay
import com.example.ui.components.CircularProgressRingCanvas
import com.example.ui.components.PressedSpecimenCanvas
import com.example.ui.theme.LocalFireflyColors
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentInk

@Composable
fun ProgressScreen(
    progress: PlayerProgress,
    onPlayLevel: (Int) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val totalLevels = LevelCatalog.TOTAL_LEVELS
    val completedCount = progress.completedLevels.size
    val latestCompletedId = remember(progress.completedLevels) {
        progress.completedLevels.maxOrNull()
    }
    var selectedFilter by remember { mutableStateOf<DifficultyGroup?>(null) }
    var showAllChapters by remember { mutableStateOf(false) }
    var previewLevel by remember { mutableStateOf<LevelDefinition?>(null) }

    val filteredLevels = remember(selectedFilter) {
        if (selectedFilter == null) LevelCatalog.levels
        else LevelCatalog.levelsForChapter(selectedFilter!!)
    }
    val specimenRows = remember(filteredLevels) {
        filteredLevels.chunked(3)
    }

    val displayedChapters = remember(showAllChapters, progress.completedLevels) {
        if (showAllChapters) {
            DifficultyGroup.entries
        } else {
            val activeChapterIndex = ((progress.highestUnlockedLevelId(totalLevels) - 1) / 30).coerceIn(0, 19)
            val start = (activeChapterIndex - 1).coerceIn(0, 16)
            DifficultyGroup.entries.subList(start, (start + 4).coerceAtMost(20))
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
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Floating Capsule Header ("Keepsakes", total stars, & X / 600 badge)
            item {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (colors.isDark) 12.dp else 8.dp,
                            shape = RoundedCornerShape(50),
                            ambientColor = Color.Black.copy(alpha = 0.16f)
                        )
                        .border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Garden",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "Keepsakes",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.tealAccent.copy(alpha = 0.16f),
                                modifier = Modifier.border(1.dp, colors.tealAccent.copy(alpha = 0.4f), RoundedCornerShape(50))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "Stars earned",
                                        tint = colors.goldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${progress.totalStars}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "$completedCount/$totalLevels",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Filter pills across All + all 20 Chapters
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChipPill(
                        label = "All",
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        testTag = "gallery_filter_all"
                    )
                    DifficultyGroup.entries.forEach { group ->
                        FilterChipPill(
                            label = "${group.chapterNumber}. ${group.title.substringAfter(" ")}",
                            selected = selectedFilter == group,
                            onClick = { selectedFilter = group },
                            testTag = "gallery_filter_${group.name.lowercase()}"
                        )
                    }
                }
            }

            // Chapter Summary Ring Cards with Expand/Collapse for all 20 chapters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showAllChapters) "ALL 20 CHAPTERS" else "RECENT CHAPTERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (showAllChapters) "Show Less" else "View All 20",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.tealAccent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showAllChapters = !showAllChapters }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    val chapterPairs = displayedChapters.chunked(2)
                    chapterPairs.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { group ->
                                val groupLevels = LevelCatalog.levelsForChapter(group)
                                val doneInGroup = groupLevels.count { it.id in progress.completedLevels }
                                val chapterUnlocked = groupLevels.firstOrNull()
                                    ?.let { progress.isLevelUnlocked(it.id) } ?: true

                                ChapterProgressRingCard(
                                    group = group,
                                    done = doneInGroup,
                                    total = groupLevels.size,
                                    unlocked = chapterUnlocked,
                                    selected = selectedFilter == group,
                                    onClick = {
                                        selectedFilter = if (selectedFilter == group) null else group
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Virtualized 3-Column Pressed-Specimen Grid
            items(specimenRows.size, key = { idx -> specimenRows[idx].first().id }) { rowIdx ->
                val rowLevels = specimenRows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowLevels.forEach { level ->
                        val completed = level.id in progress.completedLevels
                        val unlocked = progress.isLevelUnlocked(level.id)
                        val isNew = level.id == latestCompletedId
                        val stars = progress.starsForLevel(level.id)
                        SpecimenGridCard(
                            level = level,
                            completed = completed,
                            stars = stars,
                            unlocked = unlocked,
                            isNew = isNew,
                            onClick = { previewLevel = level },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowLevels.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    previewLevel?.let { level ->
        val completed = level.id in progress.completedLevels
        val playable = progress.isLevelUnlocked(level.id)
        val stars = progress.starsForLevel(level.id)
        Dialog(onDismissRequest = { previewLevel = null }) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(152.dp)
                            .shadow(10.dp, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                    ) {
                        PressedSpecimenCanvas(
                            botanicalKind = level.keepsake.botanicalKind,
                            group = level.group,
                            unlocked = completed,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    if (completed && stars > 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(3) { s ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (s < stars) colors.goldBright else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = if (completed) level.keepsake.title else "Level ${level.id}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            completed -> level.keepsake.caption
                            playable -> "Complete Level ${level.id} (${level.name}) to press this keepsake."
                            else -> "Complete Level ${level.id - 1} first to unlock Level ${level.id}."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    progress.bestMovesByLevel[level.id]?.let { best ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Best solve: $best turns (Par ${level.parTurns()})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.tealAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    if (playable) {
                        Button(
                            onClick = {
                                previewLevel = null
                                onPlayLevel(level.id)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (completed) "Replay Level ${level.id}" else "Play Level ${level.id}",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Locked • Finish Lv. ${level.id - 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = { previewLevel = null },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalFireflyColors.current
    val bg = if (selected) colors.tealAccent else MaterialTheme.colorScheme.surface
    val fg = when {
        selected -> if (colors.isDark) Color(0xFF0B1120) else Color.White
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .height(38.dp)
            .shadow(
                elevation = if (!selected && !colors.isDark) 3.dp else 0.dp,
                shape = RoundedCornerShape(50),
                ambientColor = Color.Black.copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(50))
            .background(bg)
            .then(
                if (!selected) Modifier.border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = fg
        )
    }
}

@Composable
private fun ChapterProgressRingCard(
    group: DifficultyGroup,
    done: Int,
    total: Int,
    unlocked: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val shape = RoundedCornerShape(24.dp)
    val ratio = (done.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val chapterIcon = when ((group.chapterNumber - 1) % 6) {
        0 -> Icons.Rounded.Eco
        1 -> Icons.Rounded.WaterDrop
        2 -> Icons.Rounded.Park
        3 -> Icons.Rounded.Explore
        4 -> Icons.Rounded.LocalFlorist
        else -> Icons.Rounded.NightsStay
    }
    val cardBg = if (unlocked) {
        if (colors.isDark) Color(0xFFF8FAFC) else Color.White
    } else {
        if (colors.isDark) Color(0xFF283149).copy(alpha = 0.72f) else Color(0xFFE2E8F0)
    }
    val titleColor = if (unlocked) Color(0xFF0F172A) else Color(0xFF94A3B8)

    Box(
        modifier = modifier
            .shadow(
                elevation = if (unlocked) 8.dp else 2.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(cardBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colors.tealAccent else colors.cardBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Icon(
            imageVector = if (unlocked) chapterIcon else Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (unlocked) Color(0xFF475569) else Color(0xFF94A3B8),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(14.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressRingCanvas(
                    progress = ratio,
                    trackColor = if (unlocked) Color(0xFFE2E8F0) else Color(0xFF334155),
                    activeColor = colors.tealAccent,
                    strokeWidthPx = 8.5f,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "$done/$total",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${group.chapterNumber}. ${group.title}",
                style = MaterialTheme.typography.labelLarge.copy(lineHeight = 16.sp),
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SpecimenGridCard(
    level: LevelDefinition,
    completed: Boolean,
    stars: Int,
    unlocked: Boolean,
    isNew: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .aspectRatio(0.76f)
            .alpha(if (completed || unlocked) 1f else 0.72f)
            .shadow(
                elevation = if (completed) 10.dp else 2.dp,
                shape = shape,
                ambientColor = if (isNew) colors.goldAccent.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(if (completed) ParchmentCream else MaterialTheme.colorScheme.surface)
            .border(
                width = if (isNew) 2.dp else 1.dp,
                color = when {
                    isNew -> colors.goldAccent
                    completed -> ParchmentEdge
                    else -> colors.cardBorder
                },
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("keepsake_tile_${level.id}")
    ) {
        PressedSpecimenCanvas(
            botanicalKind = level.keepsake.botanicalKind,
            group = level.group,
            unlocked = completed,
            modifier = Modifier.fillMaxSize()
        )

        if (!completed) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (colors.isDark) Color(0xFF0B1120).copy(alpha = 0.72f)
                        else Color.White.copy(alpha = 0.85f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                    contentDescription = if (unlocked) "Level ${level.id} ready" else "Level ${level.id} locked",
                    tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else if (stars > 0) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(1.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
            ) {
                repeat(stars) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = colors.goldAccent,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        if (isNew && completed) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.goldBright,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = "NEW",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        letterSpacing = 0.5.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Text(
            text = when {
                completed -> level.keepsake.title
                unlocked -> "Lv. ${level.id}"
                else -> "#${level.id}"
            },
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 0.sp
            ),
            fontWeight = FontWeight.SemiBold,
            color = if (completed) ParchmentInk else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 7.dp)
        )
    }
}
