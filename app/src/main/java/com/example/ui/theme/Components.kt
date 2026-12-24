package com.example.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.AnimationMode
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun divyaChipColors(): SelectableChipColors {
    val c = MaterialTheme.divyaColors
    return FilterChipDefaults.filterChipColors(
        containerColor = c.secondarySurface,
        labelColor = c.primaryText,
        iconColor = c.saffron,
        selectedContainerColor = c.saffron,
        selectedLabelColor = Color.White,
        selectedLeadingIconColor = Color.White
    )
}

@Composable
fun GoldGlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    borderColor: Color? = null,
    containerColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val c = MaterialTheme.divyaColors
    val animMode = LocalAnimationMode.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed && animMode != AnimationMode.DISABLED) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 480f),
        label = "card_press_scale"
    )

    val shape = RoundedCornerShape(20.dp)
    val resolvedContainer = containerColor ?: c.cardSurface
    val resolvedBorder = borderColor ?: if (selected) c.templeGold else c.softBorder
    val borderWidth = if (selected) 1.5.dp else 1.dp

    val cardModifier = modifier
        .scale(scale)
        .then(
            if (!c.isDark) {
                Modifier.shadow(elevation = if (selected) 4.dp else 1.5.dp, shape = shape, clip = false)
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(color = resolvedContainer, shape = shape)
        .border(BorderStroke(borderWidth, resolvedBorder), shape = shape)
        .softGoldShimmer(enabled = selected)
        .let {
            if (onClick != null) {
                it.clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = c.saffron),
                    onClick = onClick
                )
            } else {
                it
            }
        }

    Column(
        modifier = cardModifier.padding(contentPadding),
        content = content
    )
}

@Composable
fun GoldAccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val c = MaterialTheme.divyaColors
    val animMode = LocalAnimationMode.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && animMode != AnimationMode.DISABLED) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 520f),
        label = "btn_press_scale"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .scale(scale)
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.saffron,
            contentColor = Color.White,
            disabledContainerColor = c.secondarySurface,
            disabledContentColor = c.mutedText
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GoldOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val c = MaterialTheme.divyaColors
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, c.saffron.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = c.cardSurface,
            contentColor = c.saffron
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = c.primaryText
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.mutedText
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = c.saffron
                )
            }
        }
    }
}

@Composable
fun SacredDivider(modifier: Modifier = Modifier) {
    val c = MaterialTheme.divyaColors
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = c.softBorder
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(6.dp)
                .background(c.templeGold, CircleShape)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = c.softBorder
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor ?: c.goldSoftBg,
        border = BorderStroke(1.dp, borderColor ?: c.templeGold.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor ?: c.goldHighlightText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DisclaimerBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = c.warningBg,
        border = BorderStroke(1.dp, c.templeGold.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = c.goldHighlightText,
                modifier = Modifier.size(18.dp).padding(top = 2.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = c.primaryText
            )
        }
    }
}

@Composable
fun OfflineBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = c.crimsonBg,
        border = BorderStroke(1.dp, c.crimson.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = c.crimson,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = c.primaryText
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.divyaColors
    GoldGlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(c.saffronSoftBg, CircleShape)
                    .border(1.dp, c.saffron.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = c.saffron,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = c.primaryText
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = c.mutedText
            )
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                GoldAccentButton(text = actionText, onClick = onAction)
            }
        }
    }
}

@Composable
fun SacredMandalaWatermark(
    modifier: Modifier = Modifier,
    tint: Color? = null,
    strokeWidth: Dp = 1.dp
) {
    val c = MaterialTheme.divyaColors
    val resolvedTint = tint ?: c.templeGold.copy(alpha = 0.14f)
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f
        val stroke = Stroke(width = strokeWidth.toPx())
        listOf(0.95f, 0.72f, 0.48f, 0.24f).forEach { factor ->
            drawCircle(
                color = resolvedTint,
                radius = maxRadius * factor,
                center = center,
                style = stroke
            )
        }
        for (i in 0 until 12) {
            val angle = Math.toRadians(i * 30.0)
            val start = Offset(
                center.x + (maxRadius * 0.24f * cos(angle)).toFloat(),
                center.y + (maxRadius * 0.24f * sin(angle)).toFloat()
            )
            val end = Offset(
                center.x + (maxRadius * 0.95f * cos(angle)).toFloat(),
                center.y + (maxRadius * 0.95f * sin(angle)).toFloat()
            )
            drawLine(color = resolvedTint, start = start, end = end, strokeWidth = strokeWidth.toPx())
        }
    }
}
