package com.example.ui.theme

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AnimationMode
import com.example.domain.model.PlanetPosition
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalAnimationMode = staticCompositionLocalOf { AnimationMode.FULL }

private data class GoldParticleSeed(
    val xFraction: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speedMultiplier: Float,
    val alphaBase: Float
)

// Subtle 12-particle deterministic pool for Galaxy A54 battery efficiency
private val defaultParticleSeeds = List(12) { i ->
    GoldParticleSeed(
        xFraction = ((i * 41 + 11) % 100) / 100f,
        yOffset = ((i * 59 + 17) % 100) / 100f,
        radiusDp = 1.4f + (i % 3) * 0.7f,
        speedMultiplier = 0.65f + (i % 4) * 0.16f,
        alphaBase = 0.18f + (i % 4) * 0.06f
    )
}

/**
 * Soft golden dust motes — active only in FULL animation mode to avoid battery drain.
 */
@Composable
fun FloatingGoldParticles(
    modifier: Modifier = Modifier,
    tint: Color = TempleGold
) {
    val mode = LocalAnimationMode.current
    if (mode != AnimationMode.FULL) return

    val infiniteTransition = rememberInfiniteTransition(label = "gold_particles")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 13000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        defaultParticleSeeds.forEach { p ->
            val progress = (p.yOffset + phase * p.speedMultiplier) % 1f
            val y = h * (1f - progress)
            val x = w * p.xFraction + sin(progress * 2f * PI.toFloat()) * 10.dp.toPx()
            val edgeFade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
            drawCircle(
                color = tint.copy(alpha = p.alphaBase * edgeFade),
                radius = p.radiusDp.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Saffron Sun + Temple Gold aura with gentle rotation for Splash & Divine headers.
 */
@Composable
fun AnimatedSaffronSun(
    modifier: Modifier = Modifier.size(160.dp)
) {
    val mode = LocalAnimationMode.current
    val rotationDeg = if (mode == AnimationMode.FULL) {
        val inf = rememberInfiniteTransition(label = "saffron_sun_rot")
        val deg by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 42000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sun_angle"
        )
        deg
    } else 0f

    val pulse = if (mode == AnimationMode.FULL) {
        val inf = rememberInfiniteTransition(label = "saffron_sun_pulse")
        val p by inf.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sun_pulse"
        )
        p
    } else 1f

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension / 2f

        // Soft warm saffron halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SaffronPrimary.copy(alpha = 0.24f),
                    TempleGold.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = center,
                radius = maxR * pulse
            ),
            radius = maxR * pulse,
            center = center
        )

        rotate(degrees = rotationDeg, pivot = center) {
            val rayInner = maxR * 0.56f
            val rayOuter = maxR * 0.86f
            for (i in 0 until 12) {
                val angle = (i * 30.0) * PI / 180.0
                val p1 = Offset(
                    center.x + (rayInner * cos(angle)).toFloat(),
                    center.y + (rayInner * sin(angle)).toFloat()
                )
                val p2 = Offset(
                    center.x + (rayOuter * cos(angle)).toFloat(),
                    center.y + (rayOuter * sin(angle)).toFloat()
                )
                drawLine(
                    color = if (i % 2 == 0) SaffronPrimary.copy(alpha = 0.65f) else TempleGold.copy(alpha = 0.65f),
                    start = p1,
                    end = p2,
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        drawCircle(
            color = TempleGold.copy(alpha = 0.45f),
            radius = maxR * 0.50f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(TempleGold.copy(alpha = 0.9f), SaffronPrimary),
                center = center,
                radius = maxR * 0.42f
            ),
            radius = maxR * 0.42f,
            center = center
        )
    }
}

/**
 * Minimalist concentric Temple Gold mandala reveal.
 */
@Composable
fun AnimatedGoldenMandala(
    modifier: Modifier = Modifier,
    tint: Color = TempleGold.copy(alpha = 0.30f)
) {
    val mode = LocalAnimationMode.current
    val rotationDeg = if (mode == AnimationMode.FULL) {
        val inf = rememberInfiniteTransition(label = "mandala_rot")
        val deg by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 48000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "mandala_angle"
        )
        deg
    } else 0f

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension / 2f
        val stroke = Stroke(width = 1.1.dp.toPx())

        rotate(degrees = rotationDeg, pivot = center) {
            listOf(0.95f, 0.74f, 0.52f).forEach { f ->
                drawCircle(color = tint, radius = maxR * f, center = center, style = stroke)
            }
            for (i in 0 until 12) {
                val angle = (i * 30.0) * PI / 180.0
                val p1 = Offset(
                    center.x + (maxR * 0.52f * cos(angle)).toFloat(),
                    center.y + (maxR * 0.52f * sin(angle)).toFloat()
                )
                val p2 = Offset(
                    center.x + (maxR * 0.95f * cos(angle)).toFloat(),
                    center.y + (maxR * 0.95f * sin(angle)).toFloat()
                )
                drawLine(color = tint, start = p1, end = p2, strokeWidth = 1.dp.toPx())
            }
        }
    }
}

/**
 * Animated solar horizon timeline from Sunrise to Sunset.
 */
@Composable
fun AnimatedSunriseSunsetTimeline(
    sunriseLabel: String,
    sunriseTime: String,
    sunsetLabel: String,
    sunsetTime: String,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    val mode = LocalAnimationMode.current
    val targetProgress = progressFraction.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (mode == AnimationMode.DISABLED) snap() else tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "solar_progress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 24.dp.toPx()
            val arcW = (w - padX * 2f).coerceAtLeast(10f)
            val arcRadius = (h - 20.dp.toPx()).coerceAtLeast(24f)
            val horizonY = h - 10.dp.toPx()

            // Horizon baseline
            drawLine(
                color = c.softBorder,
                start = Offset(padX * 0.5f, horizonY),
                end = Offset(w - padX * 0.5f, horizonY),
                strokeWidth = 1.4.dp.toPx()
            )

            // Full arc track
            drawArc(
                color = c.templeGold.copy(alpha = 0.28f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(padX, horizonY - arcRadius),
                size = Size(arcW, arcRadius * 2f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )

            // Elapsed Saffron arc
            drawArc(
                color = c.saffron,
                startAngle = 180f,
                sweepAngle = 180f * animatedProgress,
                useCenter = false,
                topLeft = Offset(padX, horizonY - arcRadius),
                size = Size(arcW, arcRadius * 2f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Sun orb position along elliptical arc
            val angleRad = PI * (1.0 - animatedProgress)
            val sunX = padX + arcW / 2f + (arcW / 2f) * cos(angleRad).toFloat()
            val sunY = horizonY - arcRadius * sin(angleRad).toFloat()

            drawCircle(
                color = c.saffron.copy(alpha = 0.25f),
                radius = 12.dp.toPx(),
                center = Offset(sunX, sunY)
            )
            drawCircle(
                color = c.templeGold,
                radius = 7.dp.toPx(),
                center = Offset(sunX, sunY)
            )
            drawCircle(
                color = c.saffron,
                radius = 4.5.dp.toPx(),
                center = Offset(sunX, sunY)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(sunriseLabel, style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                Text(sunriseTime, style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.SemiBold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(sunsetLabel, style = MaterialTheme.typography.labelMedium, color = c.mutedText)
                Text(sunsetTime, style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Soft Temple Gold shimmer overlay for selected cards.
 */
fun Modifier.softGoldShimmer(enabled: Boolean): Modifier = composed {
    val mode = LocalAnimationMode.current
    if (!enabled || mode != AnimationMode.FULL) return@composed this

    val inf = rememberInfiniteTransition(label = "gold_shimmer")
    val shift by inf.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )

    drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val xStart = w * (shift - 0.25f)
        val xEnd = w * (shift + 0.25f)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, TempleGold.copy(alpha = 0.14f), Color.Transparent),
                start = Offset(xStart, 0f),
                end = Offset(xEnd, h)
            )
        )
    }
}

/**
 * Minimalist brass diya with gentle Saffron-Gold flame.
 */
@Composable
fun AnimatedDiyaFlame(
    modifier: Modifier = Modifier.size(56.dp)
) {
    val c = MaterialTheme.divyaColors
    val mode = LocalAnimationMode.current
    val flicker = if (mode == AnimationMode.FULL) {
        val inf = rememberInfiniteTransition(label = "diya_flame")
        val f by inf.animateFloat(
            initialValue = 0.90f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "flame_scale"
        )
        f
    } else 1.0f

    val sway = if (mode == AnimationMode.FULL) {
        val inf = rememberInfiniteTransition(label = "diya_sway")
        val s by inf.animateFloat(
            initialValue = -1.8f,
            targetValue = 1.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "flame_sway"
        )
        s
    } else 0f

    val bowlPath = remember { Path() }
    val outerFlamePath = remember { Path() }
    val innerFlamePath = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val flameTipY = h * (0.14f / flicker)
        val flameBaseY = h * 0.58f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c.saffron.copy(alpha = 0.24f * flicker), Color.Transparent),
                center = Offset(cx, h * 0.38f),
                radius = w * 0.46f
            ),
            radius = w * 0.46f,
            center = Offset(cx, h * 0.38f)
        )

        outerFlamePath.reset()
        outerFlamePath.moveTo(cx, flameBaseY)
        outerFlamePath.cubicTo(
            cx - w * 0.16f, h * 0.46f,
            cx - w * 0.08f + sway, h * 0.25f,
            cx + sway, flameTipY
        )
        outerFlamePath.cubicTo(
            cx + w * 0.08f + sway, h * 0.25f,
            cx + w * 0.16f, h * 0.46f,
            cx, flameBaseY
        )
        drawPath(
            path = outerFlamePath,
            brush = Brush.verticalGradient(listOf(c.templeGold, c.saffron))
        )

        innerFlamePath.reset()
        innerFlamePath.moveTo(cx, flameBaseY - h * 0.04f)
        innerFlamePath.cubicTo(
            cx - w * 0.07f, h * 0.48f,
            cx - w * 0.03f + sway * 0.5f, h * 0.34f,
            cx + sway * 0.5f, h * 0.29f
        )
        innerFlamePath.cubicTo(
            cx + w * 0.03f + sway * 0.5f, h * 0.34f,
            cx + w * 0.07f, h * 0.48f,
            cx, flameBaseY - h * 0.04f
        )
        drawPath(path = innerFlamePath, color = WarmIvoryBg)

        bowlPath.reset()
        bowlPath.moveTo(w * 0.18f, h * 0.62f)
        bowlPath.lineTo(w * 0.82f, h * 0.62f)
        bowlPath.cubicTo(
            w * 0.78f, h * 0.84f,
            w * 0.22f, h * 0.84f,
            w * 0.18f, h * 0.62f
        )
        drawPath(
            path = bowlPath,
            brush = Brush.horizontalGradient(listOf(TempleGoldContrast, c.templeGold, TempleGoldContrast))
        )
        drawRoundRect(
            color = TempleGoldContrast,
            topLeft = Offset(w * 0.36f, h * 0.82f),
            size = Size(w * 0.28f, h * 0.07f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
    }
}

/**
 * Clean Saffron-Gold Navagraha orbital view reflecting sidereal longitudes.
 */
@Composable
fun AnimatedKundliPlanetaryOrbit(
    planets: List<PlanetPosition>,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    val mode = LocalAnimationMode.current
    val orbitDrift = if (mode == AnimationMode.FULL) {
        val inf = rememberInfiniteTransition(label = "kundli_orbit")
        val deg by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 52000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit_drift"
        )
        deg
    } else 0f

    val planetColors = remember {
        mapOf(
            "sun" to Color(0xFFF47B20),
            "moon" to Color(0xFF9C7911),
            "mars" to Color(0xFFC0392B),
            "mercury" to Color(0xFF1F7A4D),
            "jupiter" to Color(0xFFD4AF37),
            "venus" to Color(0xFF81786C),
            "saturn" to Color(0xFF4A5B7A),
            "rahu" to Color(0xFF6B4E9B),
            "ketu" to Color(0xFF8D6243)
        )
    }

    Canvas(modifier = modifier.height(168.dp).fillMaxWidth()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension * 0.44f
        val stroke = Stroke(width = 1.dp.toPx())

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c.saffron.copy(alpha = 0.35f), Color.Transparent),
                center = center,
                radius = maxR * 0.26f
            ),
            radius = maxR * 0.26f,
            center = center
        )
        drawCircle(color = c.saffron, radius = 5.dp.toPx(), center = center)

        val count = planets.size.coerceAtLeast(1)
        planets.forEachIndexed { idx, planet ->
            val rFraction = 0.26f + (idx.toFloat() / count.toFloat()) * 0.72f
            val r = maxR * rFraction
            drawCircle(
                color = c.templeGold.copy(alpha = 0.34f),
                radius = r,
                center = center,
                style = stroke
            )
            val speedFactor = if (mode == AnimationMode.FULL) (1f + (count - idx) * 0.10f) else 0f
            val angleDeg = planet.siderealLongitudeDeg.toFloat() + orbitDrift * speedFactor * 0.14f
            val rad = angleDeg * PI.toFloat() / 180f
            val px = center.x + r * cos(rad)
            val py = center.y - r * sin(rad)
            val pColor = planetColors[planet.id] ?: c.saffron
            drawCircle(
                color = pColor.copy(alpha = 0.28f),
                radius = 6.5.dp.toPx(),
                center = Offset(px, py)
            )
            drawCircle(
                color = pColor,
                radius = 3.8.dp.toPx(),
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Saffron & Temple Gold spectrum visualizer for BBHAGTI Bhakti Zone.
 */
@Composable
fun BbhagtiMusicVisualizer(
    isActive: Boolean = true,
    modifier: Modifier = Modifier.height(26.dp).fillMaxWidth()
) {
    val c = MaterialTheme.divyaColors
    val mode = LocalAnimationMode.current
    val phase = if (mode == AnimationMode.FULL && isActive) {
        val inf = rememberInfiniteTransition(label = "bbhagti_viz")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "viz_phase"
        )
        p
    } else 0.9f

    val barCount = 18
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val slotW = w / barCount
        val barW = (slotW * 0.54f).coerceAtLeast(3.dp.toPx())
        for (i in 0 until barCount) {
            val amp = if (mode == AnimationMode.DISABLED) {
                0.35f + (i % 3) * 0.15f
            } else {
                0.28f + 0.65f * ((sin(phase + i * 0.65f) + 1f) / 2f)
            }
            val barH = h * amp
            val x = i * slotW + (slotW - barW) / 2f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(c.saffron, c.templeGold)),
                topLeft = Offset(x, h - barH),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }
    }
}

@Composable
fun RoyalAnimatedVisibility(
    visible: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val mode = LocalAnimationMode.current
    when (mode) {
        AnimationMode.DISABLED -> if (visible) Box(modifier) { content() }
        AnimationMode.REDUCED -> AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120)),
            modifier = modifier
        ) { content() }
        AnimationMode.FULL -> AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(240)) + expandVertically(tween(240)),
            exit = fadeOut(tween(180)),
            modifier = modifier
        ) { content() }
    }
}
