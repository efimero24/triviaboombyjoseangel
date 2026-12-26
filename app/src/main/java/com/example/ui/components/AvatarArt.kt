package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AvatarCharacter(
    val id: String,
    val label: String
)

data class AvatarPalette(
    val id: String,
    val label: String,
    val start: Color,
    val end: Color
)

data class AvatarAccessory(
    val id: String,
    val label: String,
    val badge: String
)

object AvatarCatalog {
    val characters = listOf(
        AvatarCharacter("fox", "Zorro Pop"),
        AvatarCharacter("cat", "Gata Disco"),
        AvatarCharacter("robot", "Robot Retro"),
        AvatarCharacter("panda", "Panda Cine"),
        AvatarCharacter("frog", "Rana Cómic"),
        AvatarCharacter("octopus", "Pulpo DJ"),
        AvatarCharacter("tiger", "Tigre Estrella"),
        AvatarCharacter("owl", "Búho Sabio"),
        AvatarCharacter("penguin", "Pingüino Rayo"),
        AvatarCharacter("lion", "León Dorado"),
        AvatarCharacter("bunny", "Conejo Funky"),
        AvatarCharacter("dragon", "Dragón Pop"),
        AvatarCharacter("koala", "Koala Cool"),
        AvatarCharacter("unicorn", "Unicornio"),
        AvatarCharacter("dino", "Dino Pop"),
        AvatarCharacter("shark", "Tiburón Rock"),
        AvatarCharacter("bear", "Oso Miel"),
        AvatarCharacter("monkey", "Mono Ritmo"),
        AvatarCharacter("alien", "Alien Disco"),
        AvatarCharacter("ghost", "Fantasma Pop"),
        AvatarCharacter("flamingo", "Flamenco Sol"),
        AvatarCharacter("bee", "Abeja Boom"),
        AvatarCharacter("axolotl", "Ajolote Neón"),
        AvatarCharacter("wolf", "Lobo Estelar"),
    )

    val palettes = listOf(
        AvatarPalette("coral", "Coral", Color(0xFFFF6B8B), Color(0xFFFF9F43)),
        AvatarPalette("violet", "Violeta", Color(0xFF7C3AED), Color(0xFFEC4899)),
        AvatarPalette("aqua", "Turquesa", Color(0xFF00D2A8), Color(0xFF2F80ED)),
        AvatarPalette("sunny", "Sol", Color(0xFFFFD000), Color(0xFFFF7A00)),
        AvatarPalette("berry", "Mora", Color(0xFFE11D48), Color(0xFF9333EA)),
        AvatarPalette("lime", "Lima", Color(0xFF22C55E), Color(0xFF06B6D4)),
        AvatarPalette("sky", "Cielo", Color(0xFF38BDF8), Color(0xFF6366F1)),
        AvatarPalette("candy", "Dulce", Color(0xFFF472B6), Color(0xFFA78BFA)),
        AvatarPalette("sunset", "Ocaso", Color(0xFFFF512F), Color(0xFFDD2476)),
        AvatarPalette("aurora", "Aurora", Color(0xFF00C9FF), Color(0xFF92FE9D)),
    )

    val accessories = listOf(
        AvatarAccessory("none", "Libre", "✨"),
        AvatarAccessory("crown", "Corona", "👑"),
        AvatarAccessory("headphones", "Audífonos", "🎧"),
        AvatarAccessory("glasses", "Lentes", "🕶️"),
        AvatarAccessory("star", "Estrella", "⭐"),
        AvatarAccessory("hat", "Fiesta", "🎉"),
        AvatarAccessory("bolt", "Rayo", "⚡"),
        AvatarAccessory("heart", "Corazón", "💖"),
        AvatarAccessory("mic", "Popstar", "🎤"),
        AvatarAccessory("clapper", "Cine", "🎬"),
        AvatarAccessory("music", "Nota", "🎵"),
        AvatarAccessory("fire", "Fuego", "🔥"),
    )

    fun paletteFor(id: String): AvatarPalette =
        palettes.firstOrNull { it.id == id } ?: palettes.first()

    fun characterLabel(id: String): String =
        characters.firstOrNull { it.id == id }?.label ?: "Zorro Pop"
}

@Composable
fun TriviaAvatar(
    avatarId: String,
    colorId: String,
    accessoryId: String = "none",
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    animateBounce: Boolean = false,
    showHostCrown: Boolean = false,
    reactionEmoji: String = "",
    borderColor: Color = Color.White,
    borderWidth: Dp = 3.dp,
) {
    val palette = AvatarCatalog.paletteFor(colorId)
    val bounceOffset = if (animateBounce) {
        val transition = rememberInfiniteTransition(label = "avatar_bounce")
        val y by transition.animateFloat(
            initialValue = 0f,
            targetValue = -4f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "avatar_y"
        )
        y.dp
    } else 0.dp

    val desc = "Avatar ${AvatarCatalog.characterLabel(avatarId)}"

    Box(
        modifier = modifier
            .size(size)
            .offset(y = bounceOffset)
            .semantics { contentDescription = desc },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(elevation = (size.value * 0.08f).dp, shape = CircleShape)
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.start, palette.end)
                    )
                )
                .border(borderWidth, borderColor, CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding((size.value * 0.08f).dp)) {
                drawAvatarCharacter(avatarId)
                drawAccessoryOverlay(accessoryId)
            }
        }

        if (showHostCrown) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp),
                shape = CircleShape,
                color = Color(0xFFFFC800),
                shadowElevation = 3.dp
            ) {
                Text(
                    text = "👑",
                    fontSize = (size.value * 0.22f).coerceIn(10f, 22f).sp,
                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = reactionEmoji.isNotBlank(),
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-6).dp, y = (-8).dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = reactionEmoji,
                    fontSize = (size.value * 0.25f).coerceIn(12f, 24f).sp,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawAvatarCharacter(id: String) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.56f
    val faceR = w * 0.34f
    val dark = Color(0xFF231338)
    val blush = Color(0x66FF5C8A)

    when (id) {
        "fox" -> {
            val fur = Color(0xFFFF6D2D)
            val cream = Color(0xFFFFF5EA)
            drawEarTriangle(Offset(cx - faceR * 0.85f, cy - faceR * 0.3f), Offset(cx - faceR * 0.92f, cy - faceR * 1.18f), Offset(cx - faceR * 0.15f, cy - faceR * 0.78f), fur, dark)
            drawEarTriangle(Offset(cx + faceR * 0.85f, cy - faceR * 0.3f), Offset(cx + faceR * 0.92f, cy - faceR * 1.18f), Offset(cx + faceR * 0.15f, cy - faceR * 0.78f), fur, dark)
            drawCircle(fur, faceR, Offset(cx, cy))
            drawCircle(cream, faceR * 0.62f, Offset(cx, cy + faceR * 0.28f))
            drawCuteEyes(cx, cy - faceR * 0.06f, faceR * 0.36f, faceR * 0.12f, dark)
            drawCircle(dark, faceR * 0.12f, Offset(cx, cy + faceR * 0.2f))
            drawSmile(cx, cy + faceR * 0.32f, faceR * 0.3f, dark)
        }
        "cat" -> {
            val fur = Color(0xFFFEF0FF)
            val pink = Color(0xFFFF8EC7)
            drawEarTriangle(Offset(cx - faceR * 0.8f, cy - faceR * 0.25f), Offset(cx - faceR * 0.88f, cy - faceR * 1.12f), Offset(cx - faceR * 0.18f, cy - faceR * 0.78f), fur, pink)
            drawEarTriangle(Offset(cx + faceR * 0.8f, cy - faceR * 0.25f), Offset(cx + faceR * 0.88f, cy - faceR * 1.12f), Offset(cx + faceR * 0.18f, cy - faceR * 0.78f), fur, pink)
            drawCircle(fur, faceR, Offset(cx, cy))
            drawCircle(blush, faceR * 0.18f, Offset(cx - faceR * 0.56f, cy + faceR * 0.16f))
            drawCircle(blush, faceR * 0.18f, Offset(cx + faceR * 0.56f, cy + faceR * 0.16f))
            drawCuteEyes(cx, cy - faceR * 0.08f, faceR * 0.36f, faceR * 0.13f, dark)
            drawCircle(pink, faceR * 0.11f, Offset(cx, cy + faceR * 0.16f))
            drawSmile(cx, cy + faceR * 0.28f, faceR * 0.26f, dark)
            val whiskerColor = Color(0xFF6B5387)
            drawLine(whiskerColor, Offset(cx - faceR * 0.45f, cy + faceR * 0.12f), Offset(cx - faceR * 1.05f, cy + faceR * 0.04f), strokeWidth = w * 0.025f, cap = StrokeCap.Round)
            drawLine(whiskerColor, Offset(cx + faceR * 0.45f, cy + faceR * 0.12f), Offset(cx + faceR * 1.05f, cy + faceR * 0.04f), strokeWidth = w * 0.025f, cap = StrokeCap.Round)
        }
        "robot" -> {
            val metal = Color(0xFFDCEBFF)
            val visor = Color(0xFF1F2B57)
            val glow = Color(0xFF00F5D4)
            drawLine(Color.White, Offset(cx, cy - faceR * 0.85f), Offset(cx, cy - faceR * 1.24f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFD000), faceR * 0.16f, Offset(cx, cy - faceR * 1.28f))
            drawRoundRect(metal, Offset(cx - faceR * 0.96f, cy - faceR * 0.78f), Size(faceR * 1.92f, faceR * 1.56f), CornerRadius(faceR * 0.4f, faceR * 0.4f))
            drawRoundRect(visor, Offset(cx - faceR * 0.74f, cy - faceR * 0.42f), Size(faceR * 1.48f, faceR * 0.68f), CornerRadius(faceR * 0.28f, faceR * 0.28f))
            drawCircle(glow, faceR * 0.17f, Offset(cx - faceR * 0.34f, cy - faceR * 0.08f))
            drawCircle(glow, faceR * 0.17f, Offset(cx + faceR * 0.34f, cy - faceR * 0.08f))
            drawRoundRect(Color(0xFFFF6B8B), Offset(cx - faceR * 0.32f, cy + faceR * 0.42f), Size(faceR * 0.64f, faceR * 0.14f), CornerRadius(8f, 8f))
        }
        "panda" -> {
            drawCircle(dark, faceR * 0.38f, Offset(cx - faceR * 0.72f, cy - faceR * 0.72f))
            drawCircle(dark, faceR * 0.38f, Offset(cx + faceR * 0.72f, cy - faceR * 0.72f))
            drawCircle(Color.White, faceR, Offset(cx, cy))
            drawOval(dark, Offset(cx - faceR * 0.66f, cy - faceR * 0.36f), Size(faceR * 0.52f, faceR * 0.44f))
            drawOval(dark, Offset(cx + faceR * 0.14f, cy - faceR * 0.36f), Size(faceR * 0.52f, faceR * 0.44f))
            drawCircle(Color.White, faceR * 0.12f, Offset(cx - faceR * 0.38f, cy - faceR * 0.14f))
            drawCircle(Color.White, faceR * 0.12f, Offset(cx + faceR * 0.38f, cy - faceR * 0.14f))
            drawCircle(dark, faceR * 0.12f, Offset(cx, cy + faceR * 0.18f))
            drawSmile(cx, cy + faceR * 0.3f, faceR * 0.28f, dark)
        }
        "frog" -> {
            val green = Color(0xFF4ADE80)
            val belly = Color(0xFFBBF7D0)
            drawCircle(green, faceR * 0.34f, Offset(cx - faceR * 0.56f, cy - faceR * 0.64f))
            drawCircle(green, faceR * 0.34f, Offset(cx + faceR * 0.56f, cy - faceR * 0.64f))
            drawOval(green, Offset(cx - faceR * 1.02f, cy - faceR * 0.62f), Size(faceR * 2.04f, faceR * 1.48f))
            drawOval(belly, Offset(cx - faceR * 0.72f, cy + faceR * 0.1f), Size(faceR * 1.44f, faceR * 0.64f))
            drawCircle(Color.White, faceR * 0.2f, Offset(cx - faceR * 0.56f, cy - faceR * 0.64f))
            drawCircle(Color.White, faceR * 0.2f, Offset(cx + faceR * 0.56f, cy - faceR * 0.64f))
            drawCircle(dark, faceR * 0.11f, Offset(cx - faceR * 0.56f, cy - faceR * 0.64f))
            drawCircle(dark, faceR * 0.11f, Offset(cx + faceR * 0.56f, cy - faceR * 0.64f))
            drawSmile(cx, cy + faceR * 0.18f, faceR * 0.44f, dark)
        }
        "octopus" -> {
            val body = Color(0xFFA855F7)
            val light = Color(0xFFD8B4FE)
            for (i in -2..2) {
                drawCircle(body, faceR * 0.22f, Offset(cx + i * faceR * 0.38f, cy + faceR * 0.72f))
            }
            drawCircle(body, faceR * 0.96f, Offset(cx, cy - faceR * 0.06f))
            drawCircle(light, faceR * 0.18f, Offset(cx - faceR * 0.46f, cy - faceR * 0.56f))
            drawCuteEyes(cx, cy - faceR * 0.04f, faceR * 0.34f, faceR * 0.14f, dark)
            drawCircle(Color(0xFFFFD6E8), faceR * 0.16f, Offset(cx - faceR * 0.52f, cy + faceR * 0.2f))
            drawCircle(Color(0xFFFFD6E8), faceR * 0.16f, Offset(cx + faceR * 0.52f, cy + faceR * 0.2f))
            drawSmile(cx, cy + faceR * 0.22f, faceR * 0.24f, dark)
        }
        "tiger" -> {
            val fur = Color(0xFFFFA526)
            drawCircle(fur, faceR * 0.34f, Offset(cx - faceR * 0.74f, cy - faceR * 0.7f))
            drawCircle(fur, faceR * 0.34f, Offset(cx + faceR * 0.74f, cy - faceR * 0.7f))
            drawCircle(fur, faceR, Offset(cx, cy))
            drawRoundRect(dark, Offset(cx - faceR * 0.09f, cy - faceR * 0.92f), Size(faceR * 0.18f, faceR * 0.36f), CornerRadius(8f, 8f))
            drawRoundRect(dark, Offset(cx - faceR * 0.95f, cy - faceR * 0.1f), Size(faceR * 0.34f, faceR * 0.12f), CornerRadius(8f, 8f))
            drawRoundRect(dark, Offset(cx + faceR * 0.61f, cy - faceR * 0.1f), Size(faceR * 0.34f, faceR * 0.12f), CornerRadius(8f, 8f))
            drawCircle(Color(0xFFFFF4DC), faceR * 0.48f, Offset(cx, cy + faceR * 0.28f))
            drawCuteEyes(cx, cy - faceR * 0.1f, faceR * 0.36f, faceR * 0.12f, dark)
            drawCircle(Color(0xFFFF5E7E), faceR * 0.11f, Offset(cx, cy + faceR * 0.16f))
            drawSmile(cx, cy + faceR * 0.28f, faceR * 0.28f, dark)
        }
        "owl" -> {
            val brown = Color(0xFF9E6B47)
            val cream = Color(0xFFFFF3D6)
            drawEarTriangle(Offset(cx - faceR * 0.78f, cy - faceR * 0.4f), Offset(cx - faceR * 0.86f, cy - faceR * 1.12f), Offset(cx - faceR * 0.24f, cy - faceR * 0.8f), brown, cream)
            drawEarTriangle(Offset(cx + faceR * 0.78f, cy - faceR * 0.4f), Offset(cx + faceR * 0.86f, cy - faceR * 1.12f), Offset(cx + faceR * 0.24f, cy - faceR * 0.8f), brown, cream)
            drawCircle(brown, faceR, Offset(cx, cy))
            drawCircle(cream, faceR * 0.42f, Offset(cx - faceR * 0.34f, cy - faceR * 0.08f))
            drawCircle(cream, faceR * 0.42f, Offset(cx + faceR * 0.34f, cy - faceR * 0.08f))
            drawCircle(dark, faceR * 0.17f, Offset(cx - faceR * 0.34f, cy - faceR * 0.08f))
            drawCircle(dark, faceR * 0.17f, Offset(cx + faceR * 0.34f, cy - faceR * 0.08f))
            drawCircle(Color.White, faceR * 0.06f, Offset(cx - faceR * 0.38f, cy - faceR * 0.14f))
            drawCircle(Color.White, faceR * 0.06f, Offset(cx + faceR * 0.30f, cy - faceR * 0.14f))
            drawBeak(cx, cy + faceR * 0.12f, faceR * 0.16f, faceR * 0.24f, Color(0xFFFFB800))
        }
        "penguin" -> {
            val navy = Color(0xFF283459)
            drawCircle(navy, faceR * 1.02f, Offset(cx, cy))
            drawCircle(Color.White, faceR * 0.46f, Offset(cx - faceR * 0.28f, cy + faceR * 0.04f))
            drawCircle(Color.White, faceR * 0.46f, Offset(cx + faceR * 0.28f, cy + faceR * 0.04f))
            drawOval(Color.White, Offset(cx - faceR * 0.68f, cy + faceR * 0.08f), Size(faceR * 1.36f, faceR * 0.78f))
            drawCuteEyes(cx, cy - faceR * 0.1f, faceR * 0.34f, faceR * 0.12f, dark)
            drawBeak(cx, cy + faceR * 0.16f, faceR * 0.2f, faceR * 0.24f, Color(0xFFFF9800))
        }
        "lion" -> {
            val mane = Color(0xFFD96B1B)
            val fur = Color(0xFFFFCA3A)
            for (angleDeg in 0 until 360 step 36) {
                val rad = Math.toRadians(angleDeg.toDouble())
                val ox = cx + (Math.cos(rad) * faceR * 0.88f).toFloat()
                val oy = cy + (Math.sin(rad) * faceR * 0.88f).toFloat()
                drawCircle(mane, faceR * 0.38f, Offset(ox, oy))
            }
            drawCircle(fur, faceR * 0.84f, Offset(cx, cy))
            drawCuteEyes(cx, cy - faceR * 0.08f, faceR * 0.32f, faceR * 0.11f, dark)
            drawCircle(Color(0xFF7D3B16), faceR * 0.11f, Offset(cx, cy + faceR * 0.18f))
            drawSmile(cx, cy + faceR * 0.3f, faceR * 0.24f, dark)
        }
        "bunny" -> {
            val fur = Color(0xFFFFF8FC)
            val inner = Color(0xFFFFB3D9)
            drawOval(fur, Offset(cx - faceR * 0.66f, cy - faceR * 1.44f), Size(faceR * 0.48f, faceR * 1.05f))
            drawOval(inner, Offset(cx - faceR * 0.56f, cy - faceR * 1.28f), Size(faceR * 0.28f, faceR * 0.72f))
            drawOval(fur, Offset(cx + faceR * 0.18f, cy - faceR * 1.44f), Size(faceR * 0.48f, faceR * 1.05f))
            drawOval(inner, Offset(cx + faceR * 0.28f, cy - faceR * 1.28f), Size(faceR * 0.28f, faceR * 0.72f))
            drawCircle(fur, faceR * 0.94f, Offset(cx, cy + faceR * 0.08f))
            drawCircle(blush, faceR * 0.18f, Offset(cx - faceR * 0.52f, cy + faceR * 0.22f))
            drawCircle(blush, faceR * 0.18f, Offset(cx + faceR * 0.52f, cy + faceR * 0.22f))
            drawCuteEyes(cx, cy - faceR * 0.02f, faceR * 0.34f, faceR * 0.12f, dark)
            drawCircle(inner, faceR * 0.1f, Offset(cx, cy + faceR * 0.2f))
            drawSmile(cx, cy + faceR * 0.32f, faceR * 0.22f, dark)
        }
        "dragon" -> {
            val scales = Color(0xFF10B981)
            val horn = Color(0xFFFFD000)
            drawEarTriangle(Offset(cx - faceR * 0.68f, cy - faceR * 0.44f), Offset(cx - faceR * 0.88f, cy - faceR * 1.18f), Offset(cx - faceR * 0.22f, cy - faceR * 0.84f), horn, horn)
            drawEarTriangle(Offset(cx + faceR * 0.68f, cy - faceR * 0.44f), Offset(cx + faceR * 0.88f, cy - faceR * 1.18f), Offset(cx + faceR * 0.22f, cy - faceR * 0.84f), horn, horn)
            drawCircle(scales, faceR, Offset(cx, cy))
            drawOval(Color(0xFFA7F3D0), Offset(cx - faceR * 0.62f, cy + faceR * 0.08f), Size(faceR * 1.24f, faceR * 0.68f))
            drawCuteEyes(cx, cy - faceR * 0.12f, faceR * 0.36f, faceR * 0.13f, dark)
            drawCircle(Color(0xFF047857), faceR * 0.07f, Offset(cx - faceR * 0.18f, cy + faceR * 0.22f))
            drawCircle(Color(0xFF047857), faceR * 0.07f, Offset(cx + faceR * 0.18f, cy + faceR * 0.22f))
            drawSmile(cx, cy + faceR * 0.36f, faceR * 0.34f, dark)
        }
        // ==================== 12 NUEVOS AVATARES ====================
        "koala" -> {
            val grey = Color(0xFFA0AEC0)
            val inner = Color(0xFFE2E8F0)
            drawCircle(grey, faceR * 0.48f, Offset(cx - faceR * 0.88f, cy - faceR * 0.42f))
            drawCircle(inner, faceR * 0.28f, Offset(cx - faceR * 0.88f, cy - faceR * 0.42f))
            drawCircle(grey, faceR * 0.48f, Offset(cx + faceR * 0.88f, cy - faceR * 0.42f))
            drawCircle(inner, faceR * 0.28f, Offset(cx + faceR * 0.88f, cy - faceR * 0.42f))
            drawCircle(grey, faceR * 0.96f, Offset(cx, cy))
            drawCuteEyes(cx, cy - faceR * 0.12f, faceR * 0.36f, faceR * 0.12f, dark)
            drawOval(dark, Offset(cx - faceR * 0.22f, cy - faceR * 0.02f), Size(faceR * 0.44f, faceR * 0.52f))
            drawSmile(cx, cy + faceR * 0.48f, faceR * 0.24f, dark)
        }
        "unicorn" -> {
            val white = Color(0xFFFFFFFF)
            val pink = Color(0xFFFF66C4)
            // Rainbow tuft
            drawCircle(Color(0xFFFF477E), faceR * 0.26f, Offset(cx - faceR * 0.36f, cy - faceR * 0.72f))
            drawCircle(Color(0xFFFFD000), faceR * 0.24f, Offset(cx + faceR * 0.34f, cy - faceR * 0.7f))
            drawCircle(Color(0xFF00E5FF), faceR * 0.22f, Offset(cx - faceR * 0.56f, cy - faceR * 0.48f))
            // Golden horn
            val horn = Path().apply {
                moveTo(cx - faceR * 0.18f, cy - faceR * 0.76f)
                lineTo(cx, cy - faceR * 1.48f)
                lineTo(cx + faceR * 0.18f, cy - faceR * 0.76f)
                close()
            }
            drawPath(horn, Color(0xFFFFD000))
            drawCircle(white, faceR * 0.94f, Offset(cx, cy + faceR * 0.04f))
            drawCircle(pink.copy(alpha = 0.45f), faceR * 0.18f, Offset(cx - faceR * 0.52f, cy + faceR * 0.2f))
            drawCircle(pink.copy(alpha = 0.45f), faceR * 0.18f, Offset(cx + faceR * 0.52f, cy + faceR * 0.2f))
            drawCuteEyes(cx, cy - faceR * 0.06f, faceR * 0.36f, faceR * 0.13f, dark)
            drawSmile(cx, cy + faceR * 0.28f, faceR * 0.28f, pink)
        }
        "dino" -> {
            val green = Color(0xFF22C55E)
            val spine = Color(0xFFFFB800)
            drawCircle(spine, faceR * 0.22f, Offset(cx - faceR * 0.22f, cy - faceR * 0.96f))
            drawCircle(spine, faceR * 0.25f, Offset(cx + faceR * 0.18f, cy - faceR * 0.92f))
            drawCircle(spine, faceR * 0.19f, Offset(cx + faceR * 0.52f, cy - faceR * 0.72f))
            drawOval(green, Offset(cx - faceR * 1.0f, cy - faceR * 0.8f), Size(faceR * 2.0f, faceR * 1.66f))
            drawCircle(Color(0xFFBBF7D0), faceR * 0.16f, Offset(cx - faceR * 0.56f, cy + faceR * 0.46f))
            drawCircle(Color(0xFFBBF7D0), faceR * 0.12f, Offset(cx + faceR * 0.6f, cy + faceR * 0.36f))
            drawCuteEyes(cx, cy - faceR * 0.18f, faceR * 0.36f, faceR * 0.12f, dark)
            drawSmile(cx, cy + faceR * 0.28f, faceR * 0.42f, dark)
        }
        "shark" -> {
            val blue = Color(0xFF38BDF8)
            val belly = Color(0xFFE0F2FE)
            val fin = Path().apply {
                moveTo(cx - faceR * 0.28f, cy - faceR * 0.72f)
                lineTo(cx, cy - faceR * 1.38f)
                lineTo(cx + faceR * 0.32f, cy - faceR * 0.7f)
                close()
            }
            drawPath(fin, blue)
            drawOval(blue, Offset(cx - faceR * 1.02f, cy - faceR * 0.72f), Size(faceR * 2.04f, faceR * 1.56f))
            drawOval(belly, Offset(cx - faceR * 0.72f, cy + faceR * 0.12f), Size(faceR * 1.44f, faceR * 0.68f))
            drawCuteEyes(cx, cy - faceR * 0.14f, faceR * 0.4f, faceR * 0.12f, dark)
            drawSmile(cx, cy + faceR * 0.24f, faceR * 0.38f, dark)
        }
        "bear" -> {
            val fur = Color(0xFFB46B3A)
            val snout = Color(0xFFF6D5B0)
            drawCircle(fur, faceR * 0.38f, Offset(cx - faceR * 0.7f, cy - faceR * 0.7f))
            drawCircle(snout, faceR * 0.2f, Offset(cx - faceR * 0.7f, cy - faceR * 0.7f))
            drawCircle(fur, faceR * 0.38f, Offset(cx + faceR * 0.7f, cy - faceR * 0.7f))
            drawCircle(snout, faceR * 0.2f, Offset(cx + faceR * 0.7f, cy - faceR * 0.7f))
            drawCircle(fur, faceR * 0.98f, Offset(cx, cy))
            drawOval(snout, Offset(cx - faceR * 0.48f, cy + faceR * 0.04f), Size(faceR * 0.96f, faceR * 0.68f))
            drawCuteEyes(cx, cy - faceR * 0.14f, faceR * 0.36f, faceR * 0.12f, dark)
            drawCircle(dark, faceR * 0.14f, Offset(cx, cy + faceR * 0.2f))
            drawSmile(cx, cy + faceR * 0.36f, faceR * 0.24f, dark)
        }
        "monkey" -> {
            val brown = Color(0xFF8D5524)
            val tan = Color(0xFFF1C27D)
            drawCircle(brown, faceR * 0.36f, Offset(cx - faceR * 0.96f, cy - faceR * 0.08f))
            drawCircle(tan, faceR * 0.22f, Offset(cx - faceR * 0.96f, cy - faceR * 0.08f))
            drawCircle(brown, faceR * 0.36f, Offset(cx + faceR * 0.96f, cy - faceR * 0.08f))
            drawCircle(tan, faceR * 0.22f, Offset(cx + faceR * 0.96f, cy - faceR * 0.08f))
            drawCircle(brown, faceR * 0.96f, Offset(cx, cy))
            drawCircle(tan, faceR * 0.42f, Offset(cx - faceR * 0.28f, cy - faceR * 0.12f))
            drawCircle(tan, faceR * 0.42f, Offset(cx + faceR * 0.28f, cy - faceR * 0.12f))
            drawOval(tan, Offset(cx - faceR * 0.68f, cy + faceR * 0.06f), Size(faceR * 1.36f, faceR * 0.72f))
            drawCuteEyes(cx, cy - faceR * 0.12f, faceR * 0.3f, faceR * 0.11f, dark)
            drawSmile(cx, cy + faceR * 0.3f, faceR * 0.36f, dark)
        }
        "alien" -> {
            val neon = Color(0xFF84CC16)
            drawLine(neon, Offset(cx - faceR * 0.3f, cy - faceR * 0.7f), Offset(cx - faceR * 0.56f, cy - faceR * 1.24f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFD000), faceR * 0.16f, Offset(cx - faceR * 0.56f, cy - faceR * 1.26f))
            drawLine(neon, Offset(cx + faceR * 0.3f, cy - faceR * 0.7f), Offset(cx + faceR * 0.56f, cy - faceR * 1.24f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFD000), faceR * 0.16f, Offset(cx + faceR * 0.56f, cy - faceR * 1.26f))
            drawOval(neon, Offset(cx - faceR * 0.94f, cy - faceR * 0.8f), Size(faceR * 1.88f, faceR * 1.62f))
            drawOval(dark, Offset(cx - faceR * 0.64f, cy - faceR * 0.26f), Size(faceR * 0.44f, faceR * 0.56f))
            drawOval(dark, Offset(cx + faceR * 0.2f, cy - faceR * 0.26f), Size(faceR * 0.44f, faceR * 0.56f))
            drawCircle(Color.White, faceR * 0.1f, Offset(cx - faceR * 0.44f, cy - faceR * 0.1f))
            drawCircle(Color.White, faceR * 0.1f, Offset(cx + faceR * 0.4f, cy - faceR * 0.1f))
            drawSmile(cx, cy + faceR * 0.42f, faceR * 0.26f, dark)
        }
        "ghost" -> {
            val white = Color(0xFFFFFFFF)
            drawCircle(white, faceR * 0.92f, Offset(cx, cy - faceR * 0.14f))
            drawRoundRect(white, Offset(cx - faceR * 0.92f, cy - faceR * 0.14f), Size(faceR * 1.84f, faceR * 0.96f), CornerRadius(12f, 12f))
            for (i in -1..1) {
                drawCircle(white, faceR * 0.31f, Offset(cx + i * faceR * 0.6f, cy + faceR * 0.8f))
            }
            drawCircle(blush, faceR * 0.17f, Offset(cx - faceR * 0.52f, cy + faceR * 0.12f))
            drawCircle(blush, faceR * 0.17f, Offset(cx + faceR * 0.52f, cy + faceR * 0.12f))
            drawCuteEyes(cx, cy - faceR * 0.12f, faceR * 0.34f, faceR * 0.14f, dark)
            drawCircle(dark, faceR * 0.12f, Offset(cx, cy + faceR * 0.28f))
        }
        "flamingo" -> {
            val pink = Color(0xFFFF5CA8)
            val wing = Color(0xFFFF8BC2)
            drawCircle(pink, faceR * 0.9f, Offset(cx, cy))
            drawCircle(wing, faceR * 0.38f, Offset(cx - faceR * 0.56f, cy + faceR * 0.36f))
            drawCircle(wing, faceR * 0.38f, Offset(cx + faceR * 0.56f, cy + faceR * 0.36f))
            drawCuteEyes(cx, cy - faceR * 0.18f, faceR * 0.32f, faceR * 0.12f, dark)
            drawBeak(cx, cy + faceR * 0.08f, faceR * 0.24f, faceR * 0.38f, Color.White)
            drawBeak(cx, cy + faceR * 0.26f, faceR * 0.14f, faceR * 0.2f, dark)
        }
        "bee" -> {
            val yellow = Color(0xFFFFD000)
            drawCircle(Color.White.copy(alpha = 0.8f), faceR * 0.44f, Offset(cx - faceR * 0.88f, cy - faceR * 0.2f))
            drawCircle(Color.White.copy(alpha = 0.8f), faceR * 0.44f, Offset(cx + faceR * 0.88f, cy - faceR * 0.2f))
            drawCircle(yellow, faceR * 0.94f, Offset(cx, cy))
            drawRoundRect(dark, Offset(cx - faceR * 0.86f, cy + faceR * 0.34f), Size(faceR * 1.72f, faceR * 0.22f), CornerRadius(8f, 8f))
            drawRoundRect(dark, Offset(cx - faceR * 0.62f, cy + faceR * 0.66f), Size(faceR * 1.24f, faceR * 0.18f), CornerRadius(8f, 8f))
            drawCuteEyes(cx, cy - faceR * 0.14f, faceR * 0.34f, faceR * 0.13f, dark)
            drawSmile(cx, cy + faceR * 0.12f, faceR * 0.24f, dark)
        }
        "axolotl" -> {
            val body = Color(0xFFFF9ECE)
            val gill = Color(0xFFFF2E93)
            // Side gills
            drawOval(gill, Offset(cx - faceR * 1.26f, cy - faceR * 0.48f), Size(faceR * 0.56f, faceR * 0.22f))
            drawOval(gill, Offset(cx - faceR * 1.3f, cy - faceR * 0.12f), Size(faceR * 0.56f, faceR * 0.22f))
            drawOval(gill, Offset(cx + faceR * 0.7f, cy - faceR * 0.48f), Size(faceR * 0.56f, faceR * 0.22f))
            drawOval(gill, Offset(cx + faceR * 0.74f, cy - faceR * 0.12f), Size(faceR * 0.56f, faceR * 0.22f))
            drawOval(body, Offset(cx - faceR * 0.92f, cy - faceR * 0.72f), Size(faceR * 1.84f, faceR * 1.52f))
            drawCuteEyes(cx, cy - faceR * 0.08f, faceR * 0.4f, faceR * 0.12f, dark)
            drawCircle(gill.copy(alpha = 0.45f), faceR * 0.15f, Offset(cx - faceR * 0.56f, cy + faceR * 0.18f))
            drawCircle(gill.copy(alpha = 0.45f), faceR * 0.15f, Offset(cx + faceR * 0.56f, cy + faceR * 0.18f))
            drawSmile(cx, cy + faceR * 0.2f, faceR * 0.34f, dark)
        }
        else -> { // "wolf"
            val fur = Color(0xFF64748B)
            val cream = Color(0xFFF1F5F9)
            drawEarTriangle(Offset(cx - faceR * 0.85f, cy - faceR * 0.3f), Offset(cx - faceR * 0.92f, cy - faceR * 1.22f), Offset(cx - faceR * 0.18f, cy - faceR * 0.76f), fur, cream)
            drawEarTriangle(Offset(cx + faceR * 0.85f, cy - faceR * 0.3f), Offset(cx + faceR * 0.92f, cy - faceR * 1.22f), Offset(cx + faceR * 0.18f, cy - faceR * 0.76f), fur, cream)
            drawCircle(fur, faceR, Offset(cx, cy))
            drawCircle(cream, faceR * 0.6f, Offset(cx, cy + faceR * 0.28f))
            drawCuteEyes(cx, cy - faceR * 0.08f, faceR * 0.36f, faceR * 0.12f, Color(0xFF00E5FF))
            drawCircle(dark, faceR * 0.13f, Offset(cx, cy + faceR * 0.2f))
            drawSmile(cx, cy + faceR * 0.34f, faceR * 0.28f, dark)
        }
    }
}

private fun DrawScope.drawBeak(cx: Float, topY: Float, halfW: Float, height: Float, color: Color) {
    val beak = Path().apply {
        moveTo(cx - halfW, topY)
        lineTo(cx + halfW, topY)
        lineTo(cx, topY + height)
        close()
    }
    drawPath(beak, color)
}

private fun DrawScope.drawAccessoryOverlay(accessoryId: String) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    when (accessoryId) {
        "crown" -> {
            val path = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.22f)
                lineTo(cx - w * 0.25f, h * 0.06f)
                lineTo(cx - w * 0.1f, h * 0.14f)
                lineTo(cx, h * 0.03f)
                lineTo(cx + w * 0.1f, h * 0.14f)
                lineTo(cx + w * 0.25f, h * 0.06f)
                lineTo(cx + w * 0.22f, h * 0.22f)
                close()
            }
            drawPath(path, Color(0xFFFFC800))
            drawPath(path, Color(0xFFB45309), style = Stroke(width = w * 0.02f))
        }
        "glasses" -> {
            val lens = Color(0xFF1E1138)
            val rim = Color.White
            drawRoundRect(lens, Offset(cx - w * 0.32f, h * 0.44f), Size(w * 0.26f, h * 0.16f), CornerRadius(8f, 8f))
            drawRoundRect(lens, Offset(cx + w * 0.06f, h * 0.44f), Size(w * 0.26f, h * 0.16f), CornerRadius(8f, 8f))
            drawLine(rim, Offset(cx - w * 0.06f, h * 0.51f), Offset(cx + w * 0.06f, h * 0.51f), strokeWidth = w * 0.03f)
            drawRoundRect(rim, Offset(cx - w * 0.32f, h * 0.44f), Size(w * 0.26f, h * 0.16f), CornerRadius(8f, 8f), style = Stroke(w * 0.022f))
            drawRoundRect(rim, Offset(cx + w * 0.06f, h * 0.44f), Size(w * 0.26f, h * 0.16f), CornerRadius(8f, 8f), style = Stroke(w * 0.022f))
        }
        "headphones" -> {
            val color = Color(0xFF00E5FF)
            drawArc(
                color = color,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.41f, h * 0.14f),
                size = Size(w * 0.82f, h * 0.65f),
                style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
            )
            drawRoundRect(Color(0xFFFF4D7D), Offset(cx - w * 0.46f, h * 0.42f), Size(w * 0.12f, h * 0.24f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFFF4D7D), Offset(cx + w * 0.34f, h * 0.42f), Size(w * 0.12f, h * 0.24f), CornerRadius(10f, 10f))
        }
        "hat" -> {
            val path = Path().apply {
                moveTo(cx - w * 0.18f, h * 0.24f)
                lineTo(cx, h * 0.0f)
                lineTo(cx + w * 0.18f, h * 0.24f)
                close()
            }
            drawPath(path, Color(0xFFFF4D7D))
            drawCircle(Color(0xFFFFD000), w * 0.06f, Offset(cx, h * 0.04f))
        }
        "star" -> {
            drawCircle(Color(0xFFFFD000), w * 0.1f, Offset(cx + w * 0.27f, h * 0.17f))
            drawCircle(Color.White, w * 0.045f, Offset(cx + w * 0.27f, h * 0.17f))
        }
        "bolt" -> {
            val path = Path().apply {
                moveTo(cx + w * 0.28f, h * 0.06f)
                lineTo(cx + w * 0.18f, h * 0.2f)
                lineTo(cx + w * 0.26f, h * 0.2f)
                lineTo(cx + w * 0.2f, h * 0.33f)
                lineTo(cx + w * 0.35f, h * 0.16f)
                lineTo(cx + w * 0.27f, h * 0.16f)
                close()
            }
            drawPath(path, Color(0xFFFFE600))
        }
        "heart" -> {
            drawCircle(Color(0xFFFF2E63), w * 0.075f, Offset(cx + w * 0.24f, h * 0.16f))
            drawCircle(Color(0xFFFF2E63), w * 0.075f, Offset(cx + w * 0.33f, h * 0.16f))
        }
        "mic" -> {
            drawLine(Color(0xFF1E1138), Offset(cx + w * 0.32f, h * 0.72f), Offset(cx + w * 0.24f, h * 0.56f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFD000), w * 0.085f, Offset(cx + w * 0.22f, h * 0.53f))
        }
        "clapper" -> {
            drawRoundRect(Color(0xFF1E1138), Offset(cx + w * 0.16f, h * 0.08f), Size(w * 0.24f, h * 0.18f), CornerRadius(6f, 6f))
            drawLine(Color.White, Offset(cx + w * 0.18f, h * 0.13f), Offset(cx + w * 0.38f, h * 0.13f), strokeWidth = w * 0.025f)
        }
        "music" -> {
            drawCircle(Color(0xFF00E5FF), w * 0.075f, Offset(cx + w * 0.26f, h * 0.22f))
            drawLine(Color(0xFF00E5FF), Offset(cx + w * 0.32f, h * 0.22f), Offset(cx + w * 0.32f, h * 0.08f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            drawLine(Color(0xFF00E5FF), Offset(cx + w * 0.32f, h * 0.08f), Offset(cx + w * 0.4f, h * 0.12f), strokeWidth = w * 0.035f, cap = StrokeCap.Round)
        }
        "fire" -> {
            drawCircle(Color(0xFFFF5722), w * 0.095f, Offset(cx + w * 0.28f, h * 0.18f))
            drawCircle(Color(0xFFFFEB3B), w * 0.055f, Offset(cx + w * 0.28f, h * 0.2f))
        }
    }
}

private fun DrawScope.drawEarTriangle(a: Offset, b: Offset, c: Offset, outer: Color, inner: Color) {
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        close()
    }
    drawPath(path, outer)
    val midX = (a.x + b.x + c.x) / 3f
    val midY = (a.y + b.y + c.y) / 3f
    val innerPath = Path().apply {
        moveTo(midX + (a.x - midX) * 0.55f, midY + (a.y - midY) * 0.55f)
        lineTo(midX + (b.x - midX) * 0.55f, midY + (b.y - midY) * 0.55f)
        lineTo(midX + (c.x - midX) * 0.55f, midY + (c.y - midY) * 0.55f)
        close()
    }
    drawPath(innerPath, inner)
}

private fun DrawScope.drawCuteEyes(cx: Float, cy: Float, spacing: Float, radius: Float, color: Color) {
    drawCircle(color, radius, Offset(cx - spacing, cy))
    drawCircle(color, radius, Offset(cx + spacing, cy))
    drawCircle(Color.White, radius * 0.38f, Offset(cx - spacing - radius * 0.25f, cy - radius * 0.25f))
    drawCircle(Color.White, radius * 0.38f, Offset(cx + spacing - radius * 0.25f, cy - radius * 0.25f))
}

private fun DrawScope.drawSmile(cx: Float, cy: Float, halfWidth: Float, color: Color) {
    drawArc(
        color = color,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - halfWidth, cy - halfWidth * 0.55f),
        size = Size(halfWidth * 2f, halfWidth * 1.1f),
        style = Stroke(width = size.width * 0.036f, cap = StrokeCap.Round)
    )
}
