package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.GridPos
import com.example.game.LevelCatalog
import com.example.ui.GameUiState
import com.example.ui.components.AmbientFirefliesOverlay
import com.example.ui.components.CircularProgressRingCanvas
import com.example.ui.components.OrnateLanternIllustration
import com.example.ui.components.PressedSpecimenCanvas
import com.example.ui.components.PuzzleBoard
import com.example.ui.theme.LocalFireflyColors
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentInk

@Composable
fun GameplayScreen(
    state: GameUiState,
    onRotateTile: (GridPos) -> Unit,
    onTestPath: () -> Unit,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onHint: () -> Unit,
    onNextLevel: (Int) -> Unit,
    onBackToLevels: () -> Unit,
    onOpenTutorial: () -> Unit,
    onDismissWinSheet: () -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val level = state.level
    val parTurns = remember(level.id) { level.parTurns() }

    val hasDewdrops = remember(level.id) { level.hasDewdrops() }
    val totalDewdrops = remember(level.id) { level.dewdropPositions().size }
    val hasSwitchGate = remember(level.id) { level.hasSwitchGate() }

    val activeStep = if (state.traceResult != null && state.activeStepIndex in state.traceResult.steps.indices) {
        state.traceResult.steps[state.activeStepIndex]
    } else null
    val collectedDewdropsCount = activeStep?.collectedDewdropsCount ?: 0
    val isGateOpenNow = activeStep?.gateOpen == true

    val mechanicNote = remember(level.id) {
        when {
            level.tip != null -> level.tip
            level.hasMirrors() && level.hasSwitchGate() -> "Flip mirrors (/ or \\) and touch the blossom pad to unlock thorn gates."
            level.hasMirrors() -> "Tap moonstone mirrors (/ or \\) to deflect the firefly 90°."
            level.hasSwitchGate() -> "Fly over the pink blossom pad to unlock all thorn gates."
            level.hasOverpasses() && hasDewdrops -> "Cross overpasses in both directions and gather every glowing dewdrop."
            level.hasOverpasses() -> "Wooden overpass bridges let paths cross straight in two directions."
            hasDewdrops -> "Gather every glowing dewdrop before reaching the lantern."
            level.hasPortals() && level.hasLockedArrows() -> "Portals warp the firefly; carved stone arrows stay fixed."
            level.hasPortals() -> "Swirling portals warp the firefly to their twin."
            level.hasLockedArrows() -> "Carved stone arrows are fixed — route through them."
            else -> null
        }
    }
    val activeBannerText = state.feedbackMessage ?: mechanicNote

    // Ring fills as moves progress or full gold when lantern is lit
    val ringRatio = when {
        state.isLanternLit -> 1f
        state.movesCount == 0 -> 0.25f
        else -> (state.movesCount.toFloat() / parTurns.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 0.92f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmbientFirefliesOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Floating Capsule Header
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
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
                        onClick = onBackToLevels,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to levels",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = if (state.isDailyChallenge) "Daily Garden" else "Level ${level.id}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (state.isDailyChallenge) {
                                "7×7 Challenge • ${state.movesCount}/$parTurns turns"
                            } else {
                                "${level.group.title} • ${state.movesCount}/$parTurns"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenTutorial,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("gameplay_tutorial_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = "How to Play",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressRingCanvas(
                                progress = ringRatio,
                                trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f),
                                activeColor = if (state.isLanternLit) colors.goldAccent else colors.tealAccent,
                                strokeWidthPx = 7f,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Compact Mechanic HUD Pills (only shown when board has Dewdrops or Switch+Gate)
            if (hasDewdrops || hasSwitchGate) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    if (hasDewdrops) {
                        val allCollected = collectedDewdropsCount >= totalDewdrops
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.border(
                                1.dp,
                                if (allCollected) colors.tealAccent else colors.cardBorder,
                                RoundedCornerShape(50)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = if (allCollected) colors.goldBright else Color(0xFF38BDF8),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Dewdrops $collectedDewdropsCount/$totalDewdrops",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    if (hasSwitchGate) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.border(
                                1.dp,
                                if (isGateOpenNow) colors.tealAccent else colors.cardBorder,
                                RoundedCornerShape(50)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isGateOpenNow) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (isGateOpenNow) colors.tealAccent else Color(0xFFF472B6),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isGateOpenNow) "Gate Open" else "Gate Sealed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Compact subtle feedback / tip capsule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(44.dp),
                contentAlignment = Alignment.Center
            ) {
                this@Column.AnimatedVisibility(
                    visible = activeBannerText != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (activeBannerText != null) {
                        val accentColor = when {
                            state.isErrorFeedback -> colors.errorAccent
                            state.isLanternLit -> colors.goldAccent
                            else -> colors.tealAccent
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(50))
                                .testTag("feedback_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (state.isLanternLit) Icons.Rounded.AutoAwesome else Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activeBannerText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (state.isErrorFeedback) colors.errorAccent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (state.feedbackMessage != null) {
                                    IconButton(
                                        onClick = onDismissFeedback,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss message",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Framed Squircle Puzzle Board
            PuzzleBoard(
                level = level,
                arrowDirections = state.arrowDirections,
                cumulativeRotations = state.cumulativeRotations,
                mirrorTilts = state.mirrorTilts,
                mirrorAngles = state.mirrorAngles,
                traceResult = state.traceResult,
                activeStepIndex = state.activeStepIndex,
                isSimulating = state.isSimulating,
                isLanternLit = state.isLanternLit,
                stoppedPos = state.stoppedPos,
                hintedPos = state.hintedPos,
                onRotateTile = onRotateTile,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(vertical = 8.dp)
            )

            // Full-width Test Path pill on top, 3 rounded action cards below
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onTestPath,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isSimulating) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        contentColor = if (state.isSimulating) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .shadow(
                            elevation = if (colors.isDark) 12.dp else 8.dp,
                            shape = RoundedCornerShape(50),
                            ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        )
                        .testTag("test_path_button")
                ) {
                    Icon(
                        imageVector = if (state.isSimulating) Icons.Rounded.Stop else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.isSimulating) "Stop Flight" else "Test Path",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionPillCard(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = "Undo",
                        tint = MaterialTheme.colorScheme.onSurface,
                        enabled = state.undoStack.isNotEmpty() && !state.isSimulating,
                        onClick = onUndo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("undo_button")
                    )
                    ActionPillCard(
                        icon = Icons.Rounded.Refresh,
                        label = "Restart",
                        tint = MaterialTheme.colorScheme.onSurface,
                        enabled = !state.isSimulating,
                        onClick = onRestart,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("restart_button")
                    )
                    ActionPillCard(
                        icon = Icons.Rounded.Lightbulb,
                        label = "Hint",
                        tint = MaterialTheme.colorScheme.primary,
                        enabled = !state.isSimulating && !state.isLanternLit,
                        onClick = onHint,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hint_button")
                    )
                }
            }
        }

        if (state.showWinSheet) {
            WinKeepsakeModal(
                state = state,
                parTurns = parTurns,
                hasNextLevel = !state.isDailyChallenge && level.id < LevelCatalog.TOTAL_LEVELS,
                onNextLevel = { onNextLevel(level.id + 1) },
                onReplay = {
                    onDismissWinSheet()
                    onRestart()
                },
                onAllLevels = {
                    onDismissWinSheet()
                    onBackToLevels()
                }
            )
        }
    }
}

@Composable
private fun ActionPillCard(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .height(64.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .shadow(
                elevation = if (colors.isDark) 6.dp else 4.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, colors.cardBorder, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun WinKeepsakeModal(
    state: GameUiState,
    parTurns: Int,
    hasNextLevel: Boolean,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onAllLevels: () -> Unit
) {
    val colors = LocalFireflyColors.current
    val level = state.level
    val turns = state.movesCount.coerceAtLeast(1)
    val stars = state.lastEarnedStars.coerceIn(1, 3)
    val modalShape = RoundedCornerShape(32.dp)

    val stripLevels = remember(level.id, state.isDailyChallenge) {
        if (state.isDailyChallenge) emptyList()
        else {
            val total = LevelCatalog.TOTAL_LEVELS
            val start = (level.id - 1).coerceIn(1, (total - 2).coerceAtLeast(1))
            (start..(start + 2).coerceAtMost(total)).map { LevelCatalog.byId(it) }
        }
    }

    Dialog(onDismissRequest = onReplay) {
        Surface(
            shape = modalShape,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = modalShape,
                    ambientColor = colors.goldAccent.copy(alpha = 0.35f)
                )
                .border(1.5.dp, colors.goldAccent, modalShape)
                .testTag("win_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OrnateLanternIllustration(
                    modifier = Modifier.size(96.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 1-3 Gold Star Rating
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (idx in 1..3) {
                        val earned = idx <= stars
                        Icon(
                            imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = if (earned) "Earned star $idx" else "Empty star $idx",
                            tint = if (earned) colors.goldBright else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (state.isDailyChallenge) "Daily Lantern Lit!" else "Lantern Lit!",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp),
                    color = if (colors.isDark) colors.goldBright else colors.tealAccent,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (state.isDailyChallenge) {
                        "Daily 7×7 Complete • $turns turns (Par $parTurns)"
                    } else {
                        "Level ${level.id} Complete • $turns turns (Par $parTurns)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (colors.isDark) colors.tealAccent else colors.goldAccent,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Tilted cream parchment pressed-specimen card over stacked card
                Box(
                    modifier = Modifier.size(width = 158.dp, height = 180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 142.dp, height = 166.dp)
                            .offset(x = 5.dp, y = 4.dp)
                            .rotate(3f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(ParchmentCream.copy(alpha = 0.85f))
                            .border(1.dp, ParchmentEdge, RoundedCornerShape(18.dp))
                    )
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ParchmentCream,
                        modifier = Modifier
                            .size(width = 142.dp, height = 166.dp)
                            .rotate(-2.5f)
                            .shadow(
                                elevation = 14.dp,
                                shape = RoundedCornerShape(18.dp),
                                ambientColor = colors.goldAccent.copy(alpha = 0.45f)
                            )
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            PressedSpecimenCanvas(
                                botanicalKind = level.keepsake.botanicalKind,
                                group = level.group,
                                unlocked = true,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = if (state.isDailyChallenge) "DAILY" else "#${level.id}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.sp
                                ),
                                color = ParchmentInk.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 28.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .border(1.dp, ParchmentEdge, RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = level.keepsake.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ParchmentInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                if (stripLevels.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        stripLevels.forEach { itemLevel ->
                            val unlockedInStrip = itemLevel.id <= level.id
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .shadow(3.dp, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (itemLevel.id == level.id) 1.5.dp else 1.dp,
                                        color = if (itemLevel.id == level.id) colors.goldAccent else ParchmentEdge,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                            ) {
                                PressedSpecimenCanvas(
                                    botanicalKind = itemLevel.keepsake.botanicalKind,
                                    group = itemLevel.group,
                                    unlocked = unlockedInStrip,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (!unlockedInStrip) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (state.isDailyChallenge) {
                    Button(
                        onClick = onAllLevels,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("daily_done_button")
                    ) {
                        Text(
                            text = "Back to Garden",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else if (hasNextLevel) {
                    Button(
                        onClick = onNextLevel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("next_level_button")
                    ) {
                        Text(
                            text = "Collect Keepsake • Lv. ${level.id + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onAllLevels,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("finish_garden_button")
                    ) {
                        Text(
                            text = "Sanctuary Complete!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(
                        onClick = onReplay,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Play Again", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!state.isDailyChallenge) {
                        TextButton(
                            onClick = onAllLevels,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("All Levels", color = colors.tealAccent)
                        }
                    }
                }
            }
        }
    }
}
