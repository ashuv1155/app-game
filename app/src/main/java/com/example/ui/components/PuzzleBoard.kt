package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.CellType
import com.example.game.Direction
import com.example.game.GridPos
import com.example.game.LevelDefinition
import com.example.game.TraceResult
import com.example.ui.theme.FireflyGold
import com.example.ui.theme.FireflyGoldBright
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LocalFireflyColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun PuzzleBoard(
    level: LevelDefinition,
    arrowDirections: Map<GridPos, Direction>,
    cumulativeRotations: Map<GridPos, Float>,
    traceResult: TraceResult?,
    activeStepIndex: Int,
    isSimulating: Boolean,
    isLanternLit: Boolean,
    stoppedPos: GridPos?,
    hintedPos: GridPos?,
    onRotateTile: (GridPos) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val startPos = remember(level.id) { level.startEntry()?.first ?: GridPos(0, 0) }
    val startDir = remember(level.id) { level.startEntry()?.second ?: Direction.RIGHT }

    val currentStep = if (traceResult != null && activeStepIndex in traceResult.steps.indices) {
        traceResult.steps[activeStepIndex]
    } else null

    val targetPos = currentStep?.pos ?: startPos
    val targetHeading = currentStep?.outgoingDirection?.degrees ?: startDir.degrees
    val isPortalWarpStep = currentStep?.isPortalExit == true

    val animatedRow by animateFloatAsState(
        targetValue = targetPos.row.toFloat(),
        animationSpec = if (isPortalWarpStep) tween(60) else tween(
            durationMillis = if (isSimulating) 210 else 150,
            easing = FastOutSlowInEasing
        ),
        label = "firefly_row"
    )
    val animatedCol by animateFloatAsState(
        targetValue = targetPos.col.toFloat(),
        animationSpec = if (isPortalWarpStep) tween(60) else tween(
            durationMillis = if (isSimulating) 210 else 150,
            easing = FastOutSlowInEasing
        ),
        label = "firefly_col"
    )
    val animatedHeading by animateFloatAsState(
        targetValue = targetHeading,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "firefly_heading"
    )

    val visitedPathSet = remember(traceResult, activeStepIndex) {
        if (traceResult == null || activeStepIndex < 0) emptySet()
        else traceResult.steps.take(activeStepIndex + 1).map { it.pos }.toSet()
    }

    val pulseTransition = rememberInfiniteTransition(label = "portal_pulse")
    val portalPulse by pulseTransition.animateFloat(
        initialValue = 0.80f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "portal_scale"
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val boardPadding = 12.dp
        val spacing = if (level.cols >= 6) 6.dp else 8.dp
        val availW = (maxWidth - boardPadding * 2).coerceAtLeast(180.dp)
        val availH = (maxHeight - boardPadding * 2).coerceAtLeast(180.dp)
        val rawTileW = (availW - spacing * (level.cols - 1)) / level.cols
        val rawTileH = (availH - spacing * (level.rows - 1)) / level.rows
        val tileSize: Dp = min(rawTileW.value, rawTileH.value).coerceIn(44f, 80f).dp

        val totalBoardW = tileSize * level.cols + spacing * (level.cols - 1)
        val totalBoardH = tileSize * level.rows + spacing * (level.rows - 1)
        val frameShape = RoundedCornerShape(28.dp)

        // Framed squircle board container matching PDF pages 3 & 7
        Surface(
            shape = frameShape,
            color = colors.boardFrameBg,
            modifier = Modifier
                .shadow(
                    elevation = if (colors.isDark) 18.dp else 14.dp,
                    shape = frameShape,
                    ambientColor = if (colors.isDark) colors.tealAccent.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.14f)
                )
                .border(
                    width = if (colors.isDark) 1.dp else 1.5.dp,
                    color = colors.boardFrameBorder,
                    shape = frameShape
                )
        ) {
            Box(
                modifier = Modifier
                    .padding(boardPadding)
                    .size(totalBoardW, totalBoardH)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                    for (r in 0 until level.rows) {
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                            for (c in 0 until level.cols) {
                                val pos = GridPos(r, c)
                                val cell = level.cells[pos] ?: CellType.Empty
                                val isOnTrail = pos in visitedPathSet
                                val isStoppedHere = pos == stoppedPos
                                val isHintedHere = pos == hintedPos

                                GridCellTile(
                                    pos = pos,
                                    cell = cell,
                                    currentArrowDirection = arrowDirections[pos],
                                    cumulativeAngle = cumulativeRotations[pos] ?: 0f,
                                    tileSize = tileSize,
                                    isOnTrail = isOnTrail,
                                    isLanternLit = isLanternLit,
                                    isStoppedHere = isStoppedHere,
                                    isHintedHere = isHintedHere,
                                    portalPulse = portalPulse,
                                    interactive = cell is CellType.Arrow && !isSimulating && !isLanternLit,
                                    onTap = { onRotateTile(pos) }
                                )
                            }
                        }
                    }
                }

                TrailAndFireflyOverlay(
                    tileSize = tileSize,
                    spacing = spacing,
                    traceResult = traceResult,
                    activeStepIndex = activeStepIndex,
                    animatedRow = animatedRow,
                    animatedCol = animatedCol,
                    animatedHeading = animatedHeading,
                    isLanternLit = isLanternLit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun GridCellTile(
    pos: GridPos,
    cell: CellType,
    currentArrowDirection: Direction?,
    cumulativeAngle: Float,
    tileSize: Dp,
    isOnTrail: Boolean,
    isLanternLit: Boolean,
    isStoppedHere: Boolean,
    isHintedHere: Boolean,
    portalPulse: Float,
    interactive: Boolean,
    onTap: () -> Unit
) {
    val colors = LocalFireflyColors.current
    val animatedAngle by animateFloatAsState(
        targetValue = cumulativeAngle,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "arrow_rotation_${pos.row}_${pos.col}"
    )

    // 20-24dp squircle curvature relative to tile size
    val cornerRadius = (tileSize.value * 0.28f).coerceIn(14f, 22f).dp
    val shape = RoundedCornerShape(cornerRadius)

    val portalColor = when ((cell as? CellType.Portal)?.pairId) {
        1 -> colors.portalA
        2 -> colors.portalB
        else -> colors.portalA
    }

    val borderColor = when {
        isStoppedHere -> colors.errorAccent
        isHintedHere -> colors.goldAccent
        isOnTrail && cell is CellType.Arrow -> colors.tealAccent.copy(alpha = 0.72f)
        cell is CellType.Portal -> portalColor.copy(alpha = 0.85f)
        cell is CellType.LockedArrow -> colors.lockedTileBorder
        cell is CellType.Goal -> if (isLanternLit) colors.goldAccent else colors.goalBorder.copy(alpha = 0.45f)
        else -> colors.arrowTileBorder
    }

    val borderWidth = when {
        isStoppedHere || isHintedHere -> 2.dp
        cell is CellType.Portal -> 1.8.dp
        cell is CellType.LockedArrow -> 2.dp
        isOnTrail && cell is CellType.Arrow -> 1.5.dp
        cell is CellType.Goal -> if (isLanternLit) 2.dp else 1.2.dp
        else -> 1.dp
    }

    val bgColor = when (cell) {
        is CellType.Arrow -> if (isOnTrail) colors.arrowTileTrailBg else colors.arrowTileBg
        is CellType.LockedArrow -> colors.lockedTileBg
        is CellType.Portal -> colors.arrowTileBg
        is CellType.Start -> colors.startTileBg
        is CellType.Goal -> if (isLanternLit) colors.goalTileLitBg else colors.goalTileUnlitBg
        is CellType.Blocked -> colors.blockedBg
        is CellType.Empty -> colors.emptyBg
    }

    val cellDescription = when (cell) {
        is CellType.Arrow -> {
            val dir = currentArrowDirection ?: cell.initialDirection
            "Arrow tile row ${pos.row + 1} column ${pos.col + 1}, pointing ${dir.label}. Tap to rotate."
        }
        is CellType.LockedArrow -> "Locked carved stone arrow pointing ${cell.direction.label}"
        is CellType.Portal -> "Swirling dewdrop portal pair ${cell.pairId}"
        is CellType.Start -> "Firefly start tile facing ${cell.launchDirection.label}"
        is CellType.Goal -> if (isLanternLit) "Lit garden lantern goal" else "Garden lantern goal"
        is CellType.Blocked -> "Mossy garden boulder obstacle"
        is CellType.Empty -> "Empty garden tile"
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && interactive) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tile_press_${pos.row}_${pos.col}"
    )

    val hasElevation = cell !is CellType.Empty

    Box(
        modifier = Modifier
            .size(tileSize)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag("cell_${pos.row}_${pos.col}")
            .semantics { contentDescription = cellDescription }
            .then(
                if (hasElevation) {
                    Modifier.shadow(
                        elevation = if (colors.isDark) 4.dp else 2.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.14f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(bgColor)
            .border(borderWidth, borderColor, shape)
            .then(
                if (interactive) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = colors.goldAccent),
                        role = Role.Button,
                        onClick = onTap
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)

            when (cell) {
                is CellType.Arrow -> {
                    rotate(degrees = animatedAngle, pivot = center) {
                        val arrowColor = when {
                            isStoppedHere -> colors.errorAccent
                            isHintedHere -> colors.goldAccent
                            isOnTrail -> if (colors.isDark) Color.White else colors.arrowTrailInk
                            else -> colors.arrowInk
                        }
                        drawRoundedDirectionalArrow(center = center, w = w, h = h, color = arrowColor)
                    }
                }
                is CellType.LockedArrow -> {
                    // Subtle carved inner bevel + tiny corner stone pins
                    drawRoundRect(
                        color = colors.lockedTileBorder.copy(alpha = 0.25f),
                        topLeft = Offset(w * 0.10f, h * 0.10f),
                        size = Size(w * 0.80f, h * 0.80f),
                        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                        style = Stroke(width = w * 0.03f)
                    )
                    // Little moss & stone accents at top-right / bottom-left like PDF stone tiles
                    drawCircle(
                        color = colors.blockedAccent.copy(alpha = 0.55f),
                        radius = w * 0.055f,
                        center = Offset(w * 0.82f, h * 0.20f)
                    )
                    rotate(degrees = cell.direction.degrees, pivot = center) {
                        val ink = if (isOnTrail) colors.tealAccent else colors.lockedArrowInk
                        drawRoundedDirectionalArrow(center = center, w = w * 0.90f, h = h * 0.90f, color = ink)
                    }
                }
                is CellType.Portal -> {
                    drawSwirlingPortal(
                        center = center,
                        w = w,
                        primaryColor = portalColor,
                        secondaryColor = if (cell.pairId == 1) Color(0xFF7C3AED) else Color(0xFF2DD4BF),
                        pulse = portalPulse,
                        pairId = cell.pairId
                    )
                }
                is CellType.Start -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(colors.tealAccent.copy(alpha = 0.55f), Color.Transparent),
                            center = center,
                            radius = w * 0.44f
                        ),
                        center = center,
                        radius = w * 0.44f
                    )
                    // Tiny launch chevron indicator
                    rotate(degrees = cell.launchDirection.degrees, pivot = center) {
                        val indicator = Path().apply {
                            moveTo(center.x - w * 0.10f, center.y - h * 0.27f)
                            lineTo(center.x, center.y - h * 0.37f)
                            lineTo(center.x + w * 0.10f, center.y - h * 0.27f)
                        }
                        drawPath(
                            path = indicator,
                            color = Color.White.copy(alpha = 0.85f),
                            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
                is CellType.Goal -> {
                    drawBoardGoalLantern(
                        center = center,
                        w = w,
                        h = h,
                        isLit = isLanternLit,
                        glowColor = colors.goldAccent
                    )
                }
                is CellType.Blocked -> {
                    drawMossyGardenBoulder(
                        center = center,
                        w = w,
                        h = h,
                        isDark = colors.isDark,
                        mossColor = colors.blockedAccent
                    )
                }
                is CellType.Empty -> {
                    if (isStoppedHere) {
                        drawCircle(
                            color = colors.errorAccent.copy(alpha = 0.48f),
                            radius = w * 0.16f,
                            center = center
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawRoundedDirectionalArrow(
    center: Offset,
    w: Float,
    h: Float,
    color: Color
) {
    val shaftLen = h * 0.42f
    val headW = w * 0.22f
    drawLine(
        color = color,
        start = Offset(center.x, center.y + shaftLen * 0.46f),
        end = Offset(center.x, center.y - shaftLen * 0.32f),
        strokeWidth = w * 0.115f,
        cap = StrokeCap.Round
    )
    val chevron = Path().apply {
        moveTo(center.x - headW, center.y - shaftLen * 0.02f)
        lineTo(center.x, center.y - shaftLen * 0.52f)
        lineTo(center.x + headW, center.y - shaftLen * 0.02f)
    }
    drawPath(
        path = chevron,
        color = color,
        style = Stroke(
            width = w * 0.115f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

private fun DrawScope.drawMossyGardenBoulder(
    center: Offset,
    w: Float,
    h: Float,
    isDark: Boolean,
    mossColor: Color
) {
    val rockBase = if (isDark) Color(0xFF4B5568) else Color(0xFF8C97A4)
    val rockShadow = if (isDark) Color(0xFF333B4A) else Color(0xFF6B7685)
    val rockPath = Path().apply {
        moveTo(center.x - w * 0.34f, center.y + h * 0.20f)
        quadraticTo(center.x - w * 0.38f, center.y - h * 0.12f, center.x - w * 0.12f, center.y - h * 0.24f)
        quadraticTo(center.x + w * 0.14f, center.y - h * 0.30f, center.x + w * 0.32f, center.y - h * 0.06f)
        quadraticTo(center.x + w * 0.38f, center.y + h * 0.20f, center.x + w * 0.18f, center.y + h * 0.24f)
        close()
    }
    drawPath(rockPath, color = rockShadow)
    drawOval(
        color = rockBase,
        topLeft = Offset(center.x - w * 0.28f, center.y - h * 0.22f),
        size = Size(w * 0.52f, h * 0.34f)
    )
    // Lush sage moss tufts on boulder crown
    drawOval(
        color = mossColor,
        topLeft = Offset(center.x - w * 0.24f, center.y - h * 0.24f),
        size = Size(w * 0.26f, h * 0.14f)
    )
    drawOval(
        color = mossColor.copy(alpha = 0.9f),
        topLeft = Offset(center.x + w * 0.02f, center.y - h * 0.18f),
        size = Size(w * 0.20f, h * 0.12f)
    )
    drawCircle(
        color = Color(0xFFA7F3D0).copy(alpha = 0.6f),
        radius = w * 0.035f,
        center = Offset(center.x - w * 0.12f, center.y - h * 0.17f)
    )
}

private fun DrawScope.drawSwirlingPortal(
    center: Offset,
    w: Float,
    primaryColor: Color,
    secondaryColor: Color,
    pulse: Float,
    pairId: Int
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primaryColor.copy(alpha = 0.36f), secondaryColor.copy(alpha = 0.12f), Color.Transparent),
            center = center,
            radius = w * 0.42f * pulse
        ),
        center = center,
        radius = w * 0.42f * pulse
    )
    // Outer vortex ring
    drawOval(
        color = secondaryColor.copy(alpha = 0.85f),
        topLeft = Offset(center.x - w * 0.26f, center.y - w * 0.30f),
        size = Size(w * 0.52f, w * 0.60f),
        style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
    )
    // Inner glowing swirl
    drawOval(
        color = primaryColor,
        topLeft = Offset(center.x - w * 0.17f, center.y - w * 0.20f),
        size = Size(w * 0.34f, w * 0.40f),
        style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
    )
    if (pairId == 1) {
        drawCircle(color = Color.White.copy(alpha = 0.9f), radius = w * 0.075f, center = center)
    } else {
        val d = w * 0.09f
        val diamond = Path().apply {
            moveTo(center.x, center.y - d)
            lineTo(center.x + d, center.y)
            lineTo(center.x, center.y + d)
            lineTo(center.x - d, center.y)
            close()
        }
        drawPath(diamond, color = Color.White.copy(alpha = 0.92f))
    }
}

private fun DrawScope.drawBoardGoalLantern(
    center: Offset,
    w: Float,
    h: Float,
    isLit: Boolean,
    glowColor: Color
) {
    val auraRadius = if (isLit) w * 0.55f else w * 0.36f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glowColor.copy(alpha = if (isLit) 0.65f else 0.26f),
                Color.Transparent
            ),
            center = center,
            radius = auraRadius
        ),
        center = center,
        radius = auraRadius
    )
    // Top ring
    drawCircle(
        color = Color(0xFF785A32),
        radius = w * 0.065f,
        center = Offset(center.x, center.y - h * 0.31f),
        style = Stroke(width = w * 0.032f)
    )
    // Brass cap
    drawRoundRect(
        color = Color(0xFF6B4E2B),
        topLeft = Offset(center.x - w * 0.18f, center.y - h * 0.24f),
        size = Size(w * 0.36f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // Glass body
    val bodyTopLeft = Offset(center.x - w * 0.16f, center.y - h * 0.17f)
    val bodySize = Size(w * 0.32f, h * 0.36f)
    val bodyCorner = CornerRadius(w * 0.08f, w * 0.08f)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = if (isLit) {
                listOf(Color(0xFFFFFBEB), FireflyGoldBright, LanternAmber)
            } else {
                listOf(FireflyGoldBright.copy(alpha = 0.85f), glowColor.copy(alpha = 0.65f))
            },
            center = center,
            radius = w * 0.26f
        ),
        topLeft = bodyTopLeft,
        size = bodySize,
        cornerRadius = bodyCorner
    )
    drawRoundRect(
        color = Color(0xFF6B4E2B),
        topLeft = bodyTopLeft,
        size = bodySize,
        cornerRadius = bodyCorner,
        style = Stroke(width = w * 0.035f)
    )
    // Base
    drawRoundRect(
        color = Color(0xFF6B4E2B),
        topLeft = Offset(center.x - w * 0.20f, center.y + h * 0.19f),
        size = Size(w * 0.40f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
}

@Composable
private fun TrailAndFireflyOverlay(
    tileSize: Dp,
    spacing: Dp,
    traceResult: TraceResult?,
    activeStepIndex: Int,
    animatedRow: Float,
    animatedCol: Float,
    animatedHeading: Float,
    isLanternLit: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    val infinite = rememberInfiniteTransition(label = "firefly_wing")
    val wingFlutter by infinite.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 175, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wing_flutter"
    )
    val winSparkScale by animateFloatAsState(
        targetValue = if (isLanternLit) 1f else 0f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "win_spark_burst"
    )

    Canvas(modifier = modifier) {
        val tilePx = tileSize.toPx()
        val gapPx = spacing.toPx()
        val stride = tilePx + gapPx

        fun cellCenter(row: Float, col: Float): Offset = Offset(
            x = col * stride + tilePx / 2f,
            y = row * stride + tilePx / 2f
        )

        if (traceResult != null && activeStepIndex >= 1) {
            val trailPath = Path()
            val endIdx = activeStepIndex.coerceAtMost(traceResult.steps.lastIndex)
            val points = (0..endIdx).map { i ->
                val step = traceResult.steps[i]
                cellCenter(step.pos.row.toFloat(), step.pos.col.toFloat()) to step.isPortalExit
            }

            if (points.isNotEmpty()) {
                trailPath.moveTo(points[0].first.x, points[0].first.y)
                for (i in 1 until points.size) {
                    val (curr, isPortalExit) = points[i]
                    if (isPortalExit) {
                        trailPath.moveTo(curr.x, curr.y)
                    } else if (i < points.lastIndex && !points[i + 1].second) {
                        val next = points[i + 1].first
                        val prev = points[i - 1].first
                        val entryMid = Offset((prev.x + curr.x) * 0.5f, (prev.y + curr.y) * 0.5f)
                        val exitMid = Offset((curr.x + next.x) * 0.5f, (curr.y + next.y) * 0.5f)
                        trailPath.lineTo(entryMid.x, entryMid.y)
                        trailPath.quadraticTo(curr.x, curr.y, exitMid.x, exitMid.y)
                    } else {
                        trailPath.lineTo(curr.x, curr.y)
                    }
                }
            }

            val startPt = points.first().first
            val endPt = points.last().first
            val trailBrush = Brush.linearGradient(
                colors = listOf(colors.tealAccent, colors.goldBright, colors.goldAccent),
                start = startPt,
                end = if (startPt == endPt) Offset(endPt.x + 1f, endPt.y + 1f) else endPt
            )
            val bloomBrush = Brush.linearGradient(
                colors = listOf(
                    colors.tealAccent.copy(alpha = 0.36f),
                    colors.goldAccent.copy(alpha = 0.42f)
                ),
                start = startPt,
                end = if (startPt == endPt) Offset(endPt.x + 1f, endPt.y + 1f) else endPt
            )

            // Outer glowing beam + crisp luminous core beam matching PDF p.3 & p.7
            drawPath(
                path = trailPath,
                brush = bloomBrush,
                style = Stroke(
                    width = tilePx * 0.19f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            drawPath(
                path = trailPath,
                brush = trailBrush,
                style = Stroke(
                    width = tilePx * 0.068f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        val fireflyPos = cellCenter(animatedRow, animatedCol)
        val glowRadius = tilePx * (if (isLanternLit) 0.52f else 0.40f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    FireflyGold.copy(alpha = 0.72f),
                    Color.Transparent
                ),
                center = fireflyPos,
                radius = glowRadius
            ),
            center = fireflyPos,
            radius = glowRadius
        )

        if (winSparkScale > 0.02f) {
            val burstRadius = tilePx * (0.32f + 0.55f * winSparkScale)
            val sparkAlpha = (1f - winSparkScale * 0.68f).coerceIn(0f, 1f)
            for (s in 0 until 8) {
                val ang = (2.0 * PI * s) / 8.0
                val sp = Offset(
                    fireflyPos.x + (cos(ang) * burstRadius).toFloat(),
                    fireflyPos.y + (sin(ang) * burstRadius).toFloat()
                )
                drawCircle(
                    color = colors.goldBright.copy(alpha = sparkAlpha),
                    radius = tilePx * 0.05f,
                    center = sp
                )
            }
        }

        rotate(degrees = animatedHeading, pivot = fireflyPos) {
            val r = tilePx * 0.19f
            val wingColor = Color.White.copy(alpha = 0.90f)
            rotate(degrees = -32f + wingFlutter, pivot = fireflyPos) {
                drawOval(
                    color = wingColor,
                    topLeft = Offset(fireflyPos.x - r * 1.12f, fireflyPos.y - r * 0.34f),
                    size = Size(r * 0.92f, r * 0.52f)
                )
            }
            rotate(degrees = 32f - wingFlutter, pivot = fireflyPos) {
                drawOval(
                    color = wingColor,
                    topLeft = Offset(fireflyPos.x + r * 0.20f, fireflyPos.y - r * 0.34f),
                    size = Size(r * 0.92f, r * 0.52f)
                )
            }
            drawCircle(
                color = FireflyGoldBright,
                radius = r * 0.64f,
                center = fireflyPos
            )
            drawCircle(
                color = FireflyGold,
                radius = r * 0.38f,
                center = Offset(fireflyPos.x, fireflyPos.y + r * 0.18f)
            )
        }
    }
}
