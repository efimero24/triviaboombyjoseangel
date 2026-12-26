package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.BoomCoral
import com.example.ui.theme.BoomGold
import com.example.ui.theme.BoomTeal
import com.example.ui.theme.BoomViolet
import com.example.ui.theme.OptionBlue
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BundledImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(22.dp)
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(colors)
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFB8B0C8), Color(0xFF9F96B3)))
    }
    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .shadow(if (enabled) 6.dp else 0.dp, shape)
            .clip(shape)
            .background(bgBrush)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

@Composable
fun TriviaBoomWordmark(
    modifier: Modifier = Modifier,
    fontSizeSp: Float = 38f
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "Trivia",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = fontSizeSp.sp),
            color = Color.White
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BoomGold,
            shadowElevation = 4.dp
        ) {
            Text(
                text = "BOOM!",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = (fontSizeSp * 0.72f).sp),
                color = Color(0xFF281054),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
            )
        }
    }
}

private data class ConfettiPiece(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val drift: Float,
    val spin: Float
)

@Composable
fun ConfettiOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 55
) {
    val palette = remember {
        listOf(BoomCoral, BoomGold, BoomTeal, BoomViolet, OptionBlue, Color(0xFFFF66D9), Color(0xFF22C55E))
    }
    val pieces = remember(particleCount) {
        val rng = Random(42)
        List(particleCount) {
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startY = rng.nextFloat(),
                speed = 0.6f + rng.nextFloat() * 0.9f,
                sizeDp = 7f + rng.nextFloat() * 8f,
                color = palette[rng.nextInt(palette.size)],
                drift = (rng.nextFloat() - 0.5f) * 60f,
                spin = rng.nextFloat() * 360f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti_fall")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        pieces.forEach { p ->
            val yFrac = (p.startY + progress * p.speed) % 1.15f - 0.08f
            val x = p.xFraction * size.width + sin((progress * 6.28f + p.startY * 10f).toDouble()).toFloat() * p.drift
            val y = yFrac * size.height
            val px = p.sizeDp.dp.toPx()
            rotate(degrees = p.spin + progress * 360f * p.speed, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(x - px / 2f, y - px / 3f),
                    size = Size(px, px * 0.6f)
                )
            }
        }
    }
}
