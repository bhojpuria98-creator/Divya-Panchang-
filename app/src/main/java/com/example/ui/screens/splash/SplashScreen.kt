package com.example.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AnimationMode
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val c = MaterialTheme.divyaColors
    val animationMode = LocalAnimationMode.current
    val scale = remember { Animatable(if (animationMode == AnimationMode.DISABLED) 1f else 0.84f) }
    val alpha = remember { Animatable(if (animationMode == AnimationMode.DISABLED) 1f else 0f) }

    LaunchedEffect(animationMode) {
        when (animationMode) {
            AnimationMode.DISABLED -> delay(200)
            AnimationMode.REDUCED -> {
                alpha.animateTo(1f, animationSpec = tween(180))
                scale.animateTo(1f, animationSpec = tween(180))
                delay(240)
            }
            AnimationMode.FULL -> {
                alpha.animateTo(1f, animationSpec = tween(360))
                scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.74f, stiffness = 260f))
                delay(620)
            }
        }
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        FloatingGoldParticles(
            modifier = Modifier.fillMaxSize(),
            tint = c.templeGold
        )

        AnimatedGoldenMandala(
            modifier = Modifier
                .size(310.dp)
                .scale(scale.value),
            tint = c.templeGold.copy(alpha = if (c.isDark) 0.24f else 0.30f)
        )

        Column(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .scale(scale.value)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedSaffronSun(
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(c.cardSurface, CircleShape)
                        .border(2.dp, c.templeGold, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_divya_panchang_logo),
                        contentDescription = "Divya Panchang Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "दिव्य पंचांग",
                style = MaterialTheme.typography.displayLarge,
                color = c.primaryText,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "DIVYA PANCHANG",
                style = MaterialTheme.typography.titleMedium,
                color = c.saffron,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Traditional Wisdom, Modern Experience",
                style = MaterialTheme.typography.bodyLarge,
                color = c.mutedText,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            StatusPill(
                text = "SAFFRON DIVINE • BBHAGTI",
                backgroundColor = c.saffronSoftBg,
                contentColor = c.saffron,
                borderColor = c.saffron.copy(alpha = 0.35f)
            )
        }
    }
}
