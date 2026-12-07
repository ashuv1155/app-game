package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.Direction
import com.example.ui.components.AmbientFirefliesOverlay
import com.example.ui.theme.FireflyGoldBright
import com.example.ui.theme.LocalFireflyColors

@Composable
fun TutorialScreen(
    onBack: () -> Unit,
    onStartPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalFireflyColors.current
    var practiceDir by remember { mutableStateOf(Direction.UP) }
    var practiceAngle by remember { mutableFloatStateOf(0f) }
    val animatedAngle by animateFloatAsState(
        targetValue = practiceAngle,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "practice_arrow"
    )
    val cardShape = RoundedCornerShape(28.dp)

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
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(
                            elevation = if (colors.isDark) 8.dp else 4.dp,
                            shape = CircleShape,
                            ambientColor = Color.Black.copy(alpha = 0.14f)
                        )
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, colors.cardBorder, CircleShape)
                        .clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "GUIDE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "How to Play",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    TutorialCard(shape = cardShape) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = colors.goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "1. Tap Arrows & Mirrors",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Each tap rotates an arrow tile 90° clockwise, or flips a moonstone mirror. Try tapping the practice tile below.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .shadow(4.dp, RoundedCornerShape(20.dp))
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(colors.arrowTileBg)
                                        .border(1.dp, colors.cardBorder, RoundedCornerShape(20.dp))
                                        .clickable {
                                            practiceDir = practiceDir.rotateClockwise()
                                            practiceAngle += 90f
                                        }
                                        .testTag("tutorial_practice_tile"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val center = Offset(size.width / 2f, size.height / 2f)
                                        rotate(degrees = animatedAngle, pivot = center) {
                                            val shaft = size.height * 0.42f
                                            val head = size.width * 0.22f
                                            drawLine(
                                                color = colors.goldAccent,
                                                start = Offset(center.x, center.y + shaft * 0.46f),
                                                end = Offset(center.x, center.y - shaft * 0.34f),
                                                strokeWidth = size.width * 0.11f,
                                                cap = StrokeCap.Round
                                            )
                                            val p = Path().apply {
                                                moveTo(center.x - head, center.y - shaft * 0.04f)
                                                lineTo(center.x, center.y - shaft * 0.50f)
                                                lineTo(center.x + head, center.y - shaft * 0.04f)
                                            }
                                            drawPath(
                                                path = p,
                                                color = colors.goldAccent,
                                                style = Stroke(
                                                    width = size.width * 0.11f,
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round
                                                )
                                            )
                                        }
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Pointing: ${practiceDir.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.goldAccent
                                    )
                                    Text(
                                        text = "Tap to turn clockwise",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.tealAccent
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    TutorialCard(shape = cardShape) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.tealAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "2. Garden Tiles & Mechanics",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            LegendRow(
                                label = "Firefly & Lantern",
                                description = "The golden firefly launches from its emerald tile. Guide it to light the glass lantern.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colors.startTileBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(18.dp)) {
                                            drawCircle(color = colors.goldBright, radius = size.minDimension * 0.35f)
                                        }
                                    }
                                }
                            )

                            LegendRow(
                                label = "Carved Stone Arrow",
                                description = "Warm amber-framed stone arrows are fixed — weave your route through them.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colors.lockedTileBg)
                                            .border(2.dp, colors.lockedTileBorder, RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(18.dp)) {
                                            drawLine(
                                                color = colors.lockedArrowInk,
                                                start = Offset(size.width * 0.2f, size.height * 0.5f),
                                                end = Offset(size.width * 0.8f, size.height * 0.5f),
                                                strokeWidth = 4f,
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                }
                            )

                            LegendRow(
                                label = "Glowing Dewdrops",
                                description = "Mandatory twilight keys! Collect every blue dewdrop before reaching the lantern.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colors.arrowTileBg)
                                            .border(1.8.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(18.dp)) {
                                            drawCircle(color = Color(0xFF38BDF8), radius = size.minDimension * 0.30f)
                                        }
                                    }
                                }
                            )

                            LegendRow(
                                label = "Overpass Bridges",
                                description = "Wooden bridges allow the firefly to cross both horizontally and vertically without looping.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (colors.isDark) Color(0xFF2B241E) else Color(0xFFF3E7D4))
                                            .border(1.8.dp, Color(0xFFB4824E), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(26.dp)) {
                                            drawRect(
                                                color = Color(0xFF785233),
                                                topLeft = Offset(size.width * 0.34f, 0f),
                                                size = Size(size.width * 0.32f, size.height)
                                            )
                                            drawRect(
                                                color = Color(0xFFC49460),
                                                topLeft = Offset(0f, size.height * 0.32f),
                                                size = Size(size.width, size.height * 0.36f)
                                            )
                                        }
                                    }
                                }
                            )

                            LegendRow(
                                label = "Moonstone Mirrors (/ or \\)",
                                description = "Tap mirrors to flip their tilt and deflect the firefly 90° around corners.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (colors.isDark) Color(0xFF1A2847) else Color(0xFFE0F2FE))
                                            .border(1.8.dp, Color(0xFF38BDF8), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(20.dp)) {
                                            drawLine(
                                                color = Color(0xFF38BDF8),
                                                start = Offset(size.width * 0.2f, size.height * 0.8f),
                                                end = Offset(size.width * 0.8f, size.height * 0.2f),
                                                strokeWidth = 5f,
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                }
                            )

                            LegendRow(
                                label = "Blossom Switch & Thorn Gate",
                                description = "Fly over the pink blossom pad to unlock sealed red thorn gates along the path.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (colors.isDark) Color(0xFF341E32) else Color(0xFFFCE7F3))
                                            .border(1.8.dp, Color(0xFFF472B6), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(18.dp)) {
                                            drawCircle(color = Color(0xFFF472B6), radius = size.minDimension * 0.34f)
                                            drawCircle(color = FireflyGoldBright, radius = size.minDimension * 0.14f)
                                        }
                                    }
                                }
                            )

                            LegendRow(
                                label = "Swirling Portals",
                                description = "Teal or violet portals teleport the firefly to their twin while keeping its direction.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colors.arrowTileBg)
                                            .border(2.dp, colors.portalA, RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(16.dp)) {
                                            drawCircle(color = colors.portalA, radius = size.minDimension * 0.32f, style = Stroke(3f))
                                        }
                                    }
                                }
                            )

                            LegendRow(
                                label = "Mossy Boulders",
                                description = "Stone boulders block flight; empty patches stop the firefly.",
                                swatch = {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colors.blockedBg)
                                            .border(1.dp, colors.blockedAccent, RoundedCornerShape(14.dp))
                                    )
                                }
                            )
                        }
                    }
                }

                item {
                    TutorialCard(shape = cardShape) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = colors.goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "3. Calm Progression",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "Tap Test Path anytime to watch the firefly glide. Progress across 600 levels in 20 chapters plus offline Daily Night-Garden puzzles — earn up to 3 stars per level with unlimited Undo, Restart, and Hints.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = onStartPlaying,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .height(54.dp)
                        .testTag("tutorial_start_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Enter the Garden",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorialCard(
    shape: RoundedCornerShape,
    content: @Composable () -> Unit
) {
    val colors = LocalFireflyColors.current
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (colors.isDark) 8.dp else 5.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.14f)
            )
            .border(1.dp, colors.cardBorder, shape),
        content = content
    )
}

@Composable
private fun LegendRow(
    label: String,
    description: String,
    swatch: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        swatch()
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
