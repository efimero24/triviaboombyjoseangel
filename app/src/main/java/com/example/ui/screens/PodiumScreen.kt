package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RoomPlayer
import com.example.model.TriviaRoom
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TriviaAvatar
import com.example.ui.theme.BoomCoral
import com.example.ui.theme.BoomGold
import com.example.ui.theme.BoomTeal
import com.example.ui.theme.BoomViolet

@Composable
fun PodiumScreen(
    room: TriviaRoom,
    players: List<RoomPlayer>,
    onGoHome: () -> Unit
) {
    BackHandler { onGoHome() }

    val context = LocalContext.current
    val ranked = players.sortedWith(compareByDescending<RoomPlayer> { it.score }.thenByDescending { it.correctCount })
    val first = ranked.getOrNull(0)
    val second = ranked.getOrNull(1)
    val third = ranked.getOrNull(2)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF43169E), Color(0xFF280D66), Color(0xFF160738))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        ConfettiOverlay(particleCount = 65)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎉 ¡PODIO FINAL! 🎉",
                style = MaterialTheme.typography.displayMedium,
                color = BoomGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${room.roomName} · ${room.categoryEnum.emoji} ${room.categoryEnum.title}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.88f)
            )

            Spacer(Modifier.height(26.dp))

            // Animated-style 2nd / 1st / 3rd Podium blocks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                if (second != null) {
                    PodiumColumn(
                        player = second,
                        place = 2,
                        medal = "🥈",
                        pedestalHeight = 96.dp,
                        pedestalColor = Color(0xFFC0C9E2),
                        avatarSize = 66.dp,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }

                if (first != null) {
                    PodiumColumn(
                        player = first,
                        place = 1,
                        medal = "🥇",
                        pedestalHeight = 132.dp,
                        pedestalColor = BoomGold,
                        avatarSize = 84.dp,
                        modifier = Modifier.weight(1.15f)
                    )
                }

                if (third != null) {
                    PodiumColumn(
                        player = third,
                        place = 3,
                        medal = "🥉",
                        pedestalHeight = 76.dp,
                        pedestalColor = Color(0xFFCD7F32),
                        avatarSize = 60.dp,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(22.dp))

            // Full standings card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Tabla de posiciones",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    ranked.forEachIndexed { idx, p ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (idx == 0) BoomGold.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (idx == 0) BoomGold else Color.White,
                                    modifier = Modifier.width(30.dp)
                                )
                                TriviaAvatar(
                                    avatarId = p.avatarId,
                                    colorId = p.avatarColorId,
                                    accessoryId = p.avatarAccessory,
                                    size = 44.dp,
                                    borderWidth = 2.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = p.nickname,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${p.correctCount} aciertos",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                                Text(
                                    text = "${p.score} pts",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BoomGold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            GradientActionButton(
                text = "Compartir Resultados",
                onClick = {
                    val summary = ranked.mapIndexed { i, p ->
                        "${i + 1}. ${p.nickname} — ${p.score} pts (${p.correctCount} aciertos)"
                    }.joinToString("\n")
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "🏆 Resultados en TriviaBoom (${room.roomName}):\n$summary"
                        )
                    }
                    context.startActivity(Intent.createChooser(intent, "Compartir resultados"))
                },
                colors = listOf(BoomTeal, BoomViolet),
                leadingContent = {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("podium_share_button")
            )

            Spacer(Modifier.height(12.dp))

            GradientActionButton(
                text = "Volver al Inicio",
                onClick = onGoHome,
                colors = listOf(BoomCoral, BoomGold),
                leadingContent = {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = Color.White)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("podium_home_button")
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PodiumColumn(
    player: RoomPlayer,
    place: Int,
    medal: String,
    pedestalHeight: Dp,
    pedestalColor: Color,
    avatarSize: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = medal, fontSize = if (place == 1) 34.sp else 26.sp)
        Spacer(Modifier.height(4.dp))
        TriviaAvatar(
            avatarId = player.avatarId,
            colorId = player.avatarColorId,
            accessoryId = player.avatarAccessory,
            size = avatarSize,
            animateBounce = place == 1,
            showHostCrown = place == 1,
            borderColor = pedestalColor,
            borderWidth = 4.dp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = player.nickname,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${player.score} pts",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = BoomGold
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(pedestalColor, pedestalColor.copy(alpha = 0.6f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$place",
                style = MaterialTheme.typography.displayMedium,
                color = Color(0xFF281054)
            )
        }
    }
}
