package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun NeonResourcePill(
    valueText: String,
    accentColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = NavyCard.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(Modifier.width(6.dp))
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CoinsPill(coins: Int, modifier: Modifier = Modifier) {
    NeonResourcePill(
        valueText = coins.toString(),
        accentColor = GoldRoyal,
        modifier = modifier,
        icon = {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Coins",
                tint = GoldRoyal,
                modifier = Modifier.size(18.dp)
            )
        }
    )
}

@Composable
fun StarsPill(stars: Int, modifier: Modifier = Modifier) {
    NeonResourcePill(
        valueText = stars.toString(),
        accentColor = NeonCyan,
        modifier = modifier,
        icon = {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Stars",
                tint = GoldRoyal,
                modifier = Modifier.size(18.dp)
            )
        }
    )
}

@Composable
fun HeartsRow(
    hearts: Int,
    maxHearts: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = NavyCard.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, NeonCoral.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 1..maxHearts) {
                val filled = i <= hearts
                Icon(
                    imageVector = if (filled) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (filled) "Heart active" else "Heart lost",
                    tint = if (filled) NeonCoral else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NeonArcadeButton(
    onClick: () -> Unit,
    gradientStart: Color,
    gradientEnd: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: Dp = 14.dp,
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val mod = modifier
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .defaultMinSize(minHeight = 52.dp)
        .shadow(
            elevation = if (enabled) 10.dp else 0.dp,
            shape = shape,
            ambientColor = borderColor,
            spotColor = borderColor
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = if (enabled) {
                    listOf(gradientStart, gradientEnd)
                } else {
                    listOf(NavyCard, NavyElevated)
                }
            )
        )
        .border(
            width = 2.dp,
            color = if (enabled) borderColor else TextMuted.copy(alpha = 0.4f),
            shape = shape
        )
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 20.dp, vertical = contentPadding)

    Row(
        modifier = mod,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun PulsingPlayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "play_pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    NeonArcadeButton(
        onClick = onClick,
        gradientStart = Color(0xFF39FF6E),
        gradientEnd = Color(0xFF0E9F41),
        borderColor = NeonGreen.copy(alpha = glowAlpha),
        modifier = modifier,
        testTag = "play_button"
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = NavyDeep,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun StarRatingRow(
    stars: Int,
    starSize: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val earned = i <= stars
            Icon(
                imageVector = if (earned) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = if (earned) "Earned star" else "Empty star",
                tint = if (earned) GoldRoyal else TextMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun CharacterPortrait2D(
    @DrawableRes imageRes: Int,
    contentDescription: String,
    borderColor: Color,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, CircleShape, ambientColor = borderColor, spotColor = borderColor)
            .clip(CircleShape)
            .background(NavyCard)
            .border(3.dp, borderColor, CircleShape)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
        )
    }
}
