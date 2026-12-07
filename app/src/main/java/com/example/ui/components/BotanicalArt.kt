package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.example.game.DifficultyGroup
import com.example.ui.theme.FireflyGold
import com.example.ui.theme.FireflyGoldBright
import com.example.ui.theme.FireflyMint
import com.example.ui.theme.LanternAmber
import com.example.ui.theme.LocalFireflyColors
import com.example.ui.theme.MeadowSage
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentEdge
import com.example.ui.theme.ParchmentGoldFiligree
import com.example.ui.theme.ParchmentInk
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AmbientFirefliesOverlay(modifier: Modifier = Modifier) {
    val colors = LocalFireflyColors.current
    val transition = rememberInfiniteTransition(label = "ambient_fireflies")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "firefly_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val seeds = listOf(
            Triple(0.14f, 0.18f, 1.0f),
            Triple(0.82f, 0.12f, 1.4f),
            Triple(0.28f, 0.44f, 0.8f),
            Triple(0.76f, 0.56f, 1.2f),
            Triple(0.18f, 0.78f, 1.1f),
            Triple(0.88f, 0.84f, 0.9f),
            Triple(0.52f, 0.28f, 1.3f)
        )
        val dotColor = if (colors.isDark) FireflyGoldBright else colors.tealAccent
        val glowColor = if (colors.isDark) FireflyGold else colors.goldAccent

        seeds.forEachIndexed { idx, (fx, fy, speed) ->
            val dx = sin(phase * speed + idx * 1.1f) * size.width * 0.025f
            val dy = cos(phase * 0.8f * speed + idx * 0.7f) * size.height * 0.018f
            val alpha = (if (colors.isDark) 0.30f else 0.16f) +
                0.28f * ((sin(phase * 1.5f + idx) + 1f) * 0.5f)
            val center = Offset(size.width * fx + dx, size.height * fy + dy)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = alpha * 0.55f), Color.Transparent),
                    center = center,
                    radius = 22f
                ),
                center = center,
                radius = 22f
            )
            drawCircle(
                color = dotColor.copy(alpha = alpha),
                center = center,
                radius = 3.2f
            )
        }
    }
}

/**
 * Ornate illustrated brass & amber glass lantern with orbiting fireflies
 * matching the Win · Keepsake celebration modal in the PDF.
 */
@Composable
fun OrnateLanternIllustration(modifier: Modifier = Modifier) {
    val colors = LocalFireflyColors.current
    val pulse = rememberInfiniteTransition(label = "win_lantern_glow")
    val auraScale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_scale"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.5f, h * 0.54f)
        val minD = minOf(w, h)

        // Warm golden radial aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    FireflyGold.copy(alpha = if (colors.isDark) 0.48f else 0.36f),
                    LanternAmber.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = c,
                radius = minD * 0.52f * auraScale
            ),
            center = c,
            radius = minD * 0.52f * auraScale
        )

        // Lantern brass ring handle
        drawCircle(
            color = Color(0xFF785A32),
            radius = minD * 0.085f,
            center = Offset(c.x, c.y - minD * 0.33f),
            style = Stroke(width = minD * 0.028f)
        )

        // Brass dome cap
        val capPath = Path().apply {
            moveTo(c.x - minD * 0.17f, c.y - minD * 0.17f)
            quadraticTo(c.x, c.y - minD * 0.31f, c.x + minD * 0.17f, c.y - minD * 0.17f)
            close()
        }
        drawPath(capPath, color = Color(0xFF5D462B))
        drawRoundRect(
            color = Color(0xFF8C6B3F),
            topLeft = Offset(c.x - minD * 0.21f, c.y - minD * 0.18f),
            size = Size(minD * 0.42f, minD * 0.045f),
            cornerRadius = CornerRadius(minD * 0.02f, minD * 0.02f)
        )

        // Glowing glass chamber
        val glassTopLeft = Offset(c.x - minD * 0.16f, c.y - minD * 0.135f)
        val glassSize = Size(minD * 0.32f, minD * 0.32f)
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFBEB), FireflyGoldBright, LanternAmber),
                center = Offset(c.x, c.y + minD * 0.02f),
                radius = minD * 0.24f
            ),
            topLeft = glassTopLeft,
            size = glassSize,
            cornerRadius = CornerRadius(minD * 0.06f, minD * 0.06f)
        )

        // Warm inner flame tear
        val flame = Path().apply {
            moveTo(c.x, c.y - minD * 0.07f)
            quadraticTo(c.x + minD * 0.075f, c.y + minD * 0.04f, c.x, c.y + minD * 0.10f)
            quadraticTo(c.x - minD * 0.075f, c.y + minD * 0.04f, c.x, c.y - minD * 0.07f)
        }
        drawPath(flame, color = Color(0xFFFFFDF0))

        // Protective wire cage cross-bars
        val cageColor = Color(0xFF543D22)
        drawRoundRect(
            color = cageColor,
            topLeft = glassTopLeft,
            size = glassSize,
            cornerRadius = CornerRadius(minD * 0.06f, minD * 0.06f),
            style = Stroke(width = minD * 0.022f)
        )
        drawLine(
            color = cageColor.copy(alpha = 0.72f),
            start = glassTopLeft,
            end = Offset(glassTopLeft.x + glassSize.width, glassTopLeft.y + glassSize.height),
            strokeWidth = minD * 0.015f
        )
        drawLine(
            color = cageColor.copy(alpha = 0.72f),
            start = Offset(glassTopLeft.x + glassSize.width, glassTopLeft.y),
            end = Offset(glassTopLeft.x, glassTopLeft.y + glassSize.height),
            strokeWidth = minD * 0.015f
        )

        // Brass pedestal base
        drawRoundRect(
            color = Color(0xFF5D462B),
            topLeft = Offset(c.x - minD * 0.20f, c.y + minD * 0.185f),
            size = Size(minD * 0.40f, minD * 0.05f),
            cornerRadius = CornerRadius(minD * 0.02f, minD * 0.02f)
        )
        drawRoundRect(
            color = Color(0xFF47341E),
            topLeft = Offset(c.x - minD * 0.23f, c.y + minD * 0.235f),
            size = Size(minD * 0.46f, minD * 0.045f),
            cornerRadius = CornerRadius(minD * 0.02f, minD * 0.02f)
        )

        // Orbiting fireflies & sparkles
        val fireflies = listOf(
            Offset(c.x - minD * 0.30f, c.y - minD * 0.16f),
            Offset(c.x + minD * 0.31f, c.y - minD * 0.08f),
            Offset(c.x - minD * 0.26f, c.y + minD * 0.16f)
        )
        fireflies.forEach { pos ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FireflyGold.copy(alpha = 0.7f), Color.Transparent),
                    center = pos,
                    radius = minD * 0.08f
                ),
                center = pos,
                radius = minD * 0.08f
            )
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(pos.x - minD * 0.03f, pos.y - minD * 0.032f),
                size = Size(minD * 0.026f, minD * 0.018f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(pos.x + minD * 0.004f, pos.y - minD * 0.032f),
                size = Size(minD * 0.026f, minD * 0.018f)
            )
            drawCircle(color = FireflyGoldBright, radius = minD * 0.02f, center = pos)
        }

        // Tiny four-point sparkles
        val sparkles = listOf(
            Offset(c.x - minD * 0.20f, c.y - minD * 0.31f),
            Offset(c.x + minD * 0.24f, c.y - minD * 0.25f),
            Offset(c.x + minD * 0.34f, c.y + minD * 0.14f)
        )
        sparkles.forEach { sp ->
            val r = minD * 0.024f
            drawLine(FireflyGoldBright, Offset(sp.x - r, sp.y), Offset(sp.x + r, sp.y), strokeWidth = 2f)
            drawLine(FireflyGoldBright, Offset(sp.x, sp.y - r), Offset(sp.x, sp.y + r), strokeWidth = 2f)
        }
    }
}

/**
 * Circular progress ring badge matching the PDF hero header (12/15), gameplay ring, and chapter cards.
 */
@Composable
fun CircularProgressRingCanvas(
    progress: Float,
    trackColor: Color,
    activeColor: Color,
    strokeWidthPx: Float = 9f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val pad = strokeWidthPx * 0.7f
        val diameter = size.minDimension - pad * 2f
        val topLeft = Offset((size.width - diameter) * 0.5f, (size.height - diameter) * 0.5f)
        val arcSize = Size(diameter, diameter)

        drawArc(
            color = trackColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
        )
        if (progress > 0f) {
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Pressed-specimen cream parchment botanical illustration matching PDF pages 4, 5, and 8.
 * Renders warm alabaster-cream paper with gold corner filigree flourishes and pressed flora/moth art.
 */
@Composable
fun PressedSpecimenCanvas(
    botanicalKind: Int,
    group: DifficultyGroup,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.5f)
        val minDim = minOf(w, h)
        val radius = minDim * 0.14f

        if (!unlocked) {
            drawRoundRect(
                color = if (colors.isDark) Color(0xFF1A223A) else Color(0xFFE9EFF5),
                cornerRadius = CornerRadius(radius, radius)
            )
            // Muted pressed botanical silhouette behind lock
            drawPressedFlora(
                index = (botanicalKind - 1).coerceIn(0, 59),
                center = center,
                minDim = minDim,
                w = w,
                h = h,
                muted = true
            )
            return@Canvas
        }

        // Cream herbarium parchment sheet
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(ParchmentCream, Color(0xFFF6F0DF))
            ),
            cornerRadius = CornerRadius(radius, radius)
        )
        drawRoundRect(
            color = ParchmentEdge,
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = (minDim * 0.018f).coerceAtLeast(1.5f))
        )

        // Decorative gold corner filigree flourishes
        val inset = minDim * 0.08f
        val arm = minDim * 0.11f
        val filigreeStroke = Stroke(width = (minDim * 0.015f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        val corners = listOf(
            Pair(Offset(inset, inset), Pair(1f, 1f)),
            Pair(Offset(w - inset, inset), Pair(-1f, 1f)),
            Pair(Offset(inset, h - inset), Pair(1f, -1f)),
            Pair(Offset(w - inset, h - inset), Pair(-1f, -1f))
        )
        corners.forEach { (pt, dir) ->
            val sx = dir.first
            val sy = dir.second
            val cornerPath = Path().apply {
                moveTo(pt.x, pt.y + sy * arm)
                quadraticTo(pt.x, pt.y, pt.x + sx * arm, pt.y)
            }
            drawPath(cornerPath, color = ParchmentGoldFiligree.copy(alpha = 0.72f), style = filigreeStroke)
            drawCircle(
                color = ParchmentGoldFiligree.copy(alpha = 0.68f),
                radius = (minDim * 0.016f).coerceAtLeast(1.5f),
                center = Offset(pt.x + sx * arm * 0.35f, pt.y + sy * arm * 0.35f)
            )
        }

        // Botanical specimen centered on parchment
        val motifIndex = (botanicalKind - 1).coerceIn(0, 59)
        drawPressedFlora(
            index = motifIndex,
            center = Offset(w * 0.5f, h * 0.51f),
            minDim = minDim,
            w = w,
            h = h,
            muted = false,
            group = group
        )
    }
}

private fun DrawScope.drawPressedFlora(
    index: Int,
    center: Offset,
    minDim: Float,
    w: Float,
    h: Float,
    muted: Boolean,
    group: DifficultyGroup = DifficultyGroup.MEADOW
) {
    val alpha = if (muted) 0.20f else 0.94f
    val stemColor = if (muted) Color(0xFF64748B) else Color(0xFF4C6840)
    val leafColor = if (muted) Color(0xFF64748B) else Color(0xFF5D7A48)
    val accentPetal = if (muted) Color(0xFF64748B) else when (index % 6) {
        0 -> Color(0xFF5B69A8) // Moonflower indigo-violet
        1 -> Color(0xFF4E7A51) // Night Fern sage
        2 -> Color(0xFFD99B38) // Sunburst ochre
        3 -> Color(0xFF2D8A80) // Crystal lotus teal
        4 -> Color(0xFFB37452) // Woodland moth / seedpod umber
        else -> Color(0xFF8167A9) // Starfall violet
    }
    val centerGlow = if (muted) Color(0xFF64748B) else when (group) {
        DifficultyGroup.MEADOW -> FireflyGold
        DifficultyGroup.POND -> FireflyMint
        DifficultyGroup.CANOPY -> Color(0xFFFDA4AF)
        DifficultyGroup.LABYRINTH -> Color(0xFFA78BFA)
    }

    when (index % 5) {
        0 -> {
            // Pressed Botanical Fern Frond (PDF p.4 & p.5 Night Fern)
            val base = Offset(w * 0.5f, h * 0.80f)
            val tip = Offset(w * 0.5f, h * 0.19f)
            drawLine(
                color = stemColor.copy(alpha = alpha),
                start = base,
                end = tip,
                strokeWidth = (minDim * 0.024f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )
            val pairs = 8
            for (i in 1..pairs) {
                val t = i.toFloat() / (pairs + 1f)
                val y = base.y - (base.y - tip.y) * t
                val span = minDim * (0.31f * (1f - t * 0.65f))
                val leafletH = minDim * 0.06f
                // Left leaflet
                rotate(-24f, pivot = Offset(center.x, y)) {
                    drawOval(
                        color = leafColor.copy(alpha = alpha),
                        topLeft = Offset(center.x - span, y - leafletH * 0.5f),
                        size = Size(span * 0.92f, leafletH)
                    )
                }
                // Right leaflet
                rotate(24f, pivot = Offset(center.x, y)) {
                    drawOval(
                        color = leafColor.copy(alpha = alpha),
                        topLeft = Offset(center.x + span * 0.08f, y - leafletH * 0.5f),
                        size = Size(span * 0.92f, leafletH)
                    )
                }
            }
        }
        1 -> {
            // Pressed Moonflower / Crystal Blossom (PDF p.5 Moonflower)
            val stemBottom = Offset(w * 0.5f, h * 0.82f)
            val bloom = Offset(w * 0.5f, h * 0.41f)
            val stemPath = Path().apply {
                moveTo(stemBottom.x, stemBottom.y)
                quadraticTo(w * 0.45f, h * 0.62f, bloom.x, bloom.y)
            }
            drawPath(
                stemPath,
                color = stemColor.copy(alpha = alpha),
                style = Stroke(width = (minDim * 0.025f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
            )
            // Basal leaves
            rotate(-35f, pivot = Offset(w * 0.49f, h * 0.69f)) {
                drawOval(
                    color = leafColor.copy(alpha = alpha),
                    topLeft = Offset(w * 0.30f, h * 0.63f),
                    size = Size(minDim * 0.19f, minDim * 0.11f)
                )
            }
            rotate(32f, pivot = Offset(w * 0.51f, h * 0.66f)) {
                drawOval(
                    color = leafColor.copy(alpha = alpha),
                    topLeft = Offset(w * 0.51f, h * 0.61f),
                    size = Size(minDim * 0.18f, minDim * 0.10f)
                )
            }
            val petals = 5 + (index % 3)
            for (p in 0 until petals) {
                val deg = (360f / petals) * p + index * 9f
                rotate(deg, pivot = bloom) {
                    drawOval(
                        color = accentPetal.copy(alpha = alpha * 0.92f),
                        topLeft = Offset(bloom.x - minDim * 0.085f, bloom.y - minDim * 0.24f),
                        size = Size(minDim * 0.17f, minDim * 0.21f)
                    )
                }
            }
            drawCircle(
                color = centerGlow.copy(alpha = alpha),
                radius = minDim * 0.065f,
                center = bloom
            )
        }
        2 -> {
            // Pressed Four-Leaf Clover / Dew Shamrock (PDF p.4 & p.8 center thumbnail)
            val base = Offset(w * 0.5f, h * 0.82f)
            val node = Offset(w * 0.5f, h * 0.47f)
            drawLine(
                color = stemColor.copy(alpha = alpha),
                start = base,
                end = node,
                strokeWidth = (minDim * 0.024f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )
            for (q in 0 until 4) {
                val deg = 45f + q * 90f
                rotate(deg, pivot = node) {
                    drawOval(
                        color = leafColor.copy(alpha = alpha),
                        topLeft = Offset(node.x - minDim * 0.095f, node.y - minDim * 0.24f),
                        size = Size(minDim * 0.19f, minDim * 0.22f)
                    )
                }
            }
            drawCircle(color = ParchmentCream.copy(alpha = if (muted) 0f else 0.5f), radius = minDim * 0.03f, center = node)
        }
        3 -> {
            // Pressed Night Moth Specimen (PDF p.5 Moth card)
            val bodyCenter = Offset(w * 0.5f, h * 0.51f)
            // Upper & lower symmetric wings
            for (side in listOf(-1f, 1f)) {
                rotate(side * 22f, pivot = bodyCenter) {
                    drawOval(
                        color = accentPetal.copy(alpha = alpha * 0.9f),
                        topLeft = Offset(
                            if (side < 0) bodyCenter.x - minDim * 0.33f else bodyCenter.x + minDim * 0.02f,
                            bodyCenter.y - minDim * 0.20f
                        ),
                        size = Size(minDim * 0.31f, minDim * 0.21f)
                    )
                }
                rotate(side * -14f, pivot = bodyCenter) {
                    drawOval(
                        color = leafColor.copy(alpha = alpha * 0.78f),
                        topLeft = Offset(
                            if (side < 0) bodyCenter.x - minDim * 0.24f else bodyCenter.x + minDim * 0.02f,
                            bodyCenter.y + minDim * 0.01f
                        ),
                        size = Size(minDim * 0.22f, minDim * 0.17f)
                    )
                }
                // Wing eye-spots
                drawCircle(
                    color = centerGlow.copy(alpha = alpha),
                    radius = minDim * 0.035f,
                    center = Offset(bodyCenter.x + side * minDim * 0.18f, bodyCenter.y - minDim * 0.07f)
                )
            }
            // Moth thorax & antennae
            drawOval(
                color = ParchmentInk.copy(alpha = alpha),
                topLeft = Offset(bodyCenter.x - minDim * 0.035f, bodyCenter.y - minDim * 0.16f),
                size = Size(minDim * 0.07f, minDim * 0.32f)
            )
            drawLine(
                color = ParchmentInk.copy(alpha = alpha * 0.8f),
                start = Offset(bodyCenter.x, bodyCenter.y - minDim * 0.14f),
                end = Offset(bodyCenter.x - minDim * 0.09f, bodyCenter.y - minDim * 0.26f),
                strokeWidth = 2f
            )
            drawLine(
                color = ParchmentInk.copy(alpha = alpha * 0.8f),
                start = Offset(bodyCenter.x, bodyCenter.y - minDim * 0.14f),
                end = Offset(bodyCenter.x + minDim * 0.09f, bodyCenter.y - minDim * 0.26f),
                strokeWidth = 2f
            )
        }
        else -> {
            // Pressed Crystal Lotus / Bell Branch (PDF p.5 Crystal flower)
            val base = Offset(w * 0.5f, h * 0.80f)
            val pivot = Offset(w * 0.5f, h * 0.58f)
            drawLine(
                color = stemColor.copy(alpha = alpha),
                start = base,
                end = pivot,
                strokeWidth = (minDim * 0.026f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )
            val angles = listOf(-46f, -22f, 0f, 22f, 46f)
            angles.forEachIndexed { idx, deg ->
                rotate(deg, pivot = pivot) {
                    drawOval(
                        color = (if (idx % 2 == 0) accentPetal else centerGlow).copy(alpha = alpha * 0.88f),
                        topLeft = Offset(pivot.x - minDim * 0.065f, pivot.y - minDim * 0.30f),
                        size = Size(minDim * 0.13f, minDim * 0.28f)
                    )
                }
            }
        }
    }
}

/**
 * Legacy helper kept for compatibility across screens while matching the richer illustrated look.
 */
@Composable
fun BotanicalMiniatureCanvas(
    botanicalKind: Int,
    group: DifficultyGroup,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    PressedSpecimenCanvas(
        botanicalKind = botanicalKind,
        group = group,
        unlocked = unlocked,
        modifier = modifier
    )
}
