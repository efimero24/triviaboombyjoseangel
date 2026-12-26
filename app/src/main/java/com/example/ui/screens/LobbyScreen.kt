package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RoomPlayer
import com.example.model.TriviaCategory
import com.example.model.TriviaRoom
import com.example.ui.components.BundledImage
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TriviaAvatar
import com.example.ui.theme.BoomCoral
import com.example.ui.theme.BoomGold
import com.example.ui.theme.BoomLime
import com.example.ui.theme.BoomSky
import com.example.ui.theme.BoomTeal
import com.example.ui.theme.BoomViolet

private val LobbyReactions = listOf("🔥", "😂", "🎉", "👏", "🤯", "😎")

@Composable
fun LobbyScreen(
    room: TriviaRoom,
    players: List<RoomPlayer>,
    currentUserId: String,
    isBusy: Boolean,
    onLeave: () -> Unit,
    onStartGame: () -> Unit,
    onToggleReady: () -> Unit,
    onSendReaction: (String) -> Unit,
    onUpdateSettings: (TriviaCategory, Int, Int) -> Unit,
) {
    BackHandler { onLeave() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isHost = room.hostId == currentUserId
    val me = players.firstOrNull { it.playerId == currentUserId }
    val cat = room.categoryEnum
    var copiedNotice by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(cat.startColor.copy(alpha = 0.22f), MaterialTheme.colorScheme.background)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onLeave, modifier = Modifier.testTag("lobby_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Salir de la sala")
                }
                Text(
                    text = room.roomName,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "¡Únete a mi sala en TriviaBoom! Usa el código: ${room.roomCode} (${cat.emoji} ${cat.title})"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Compartir código de sala"))
                    },
                    modifier = Modifier.testTag("lobby_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Compartir código")
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Big Category Image Banner + Shareable Room Code
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        BundledImage(
                            drawableRes = cat.imageRes,
                            contentDescription = cat.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 8.5f)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x55180A38), Color(0xDD180A38))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "CÓDIGO DE LA SALA",
                                style = MaterialTheme.typography.labelMedium,
                                color = BoomGold
                            )
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(room.roomCode))
                                        copiedNotice = true
                                    }
                                    .testTag("lobby_copy_code_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = room.roomCode,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            letterSpacing = 5.sp
                                        ),
                                        color = Color(0xFF281054)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copiar código",
                                        tint = BoomViolet,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (copiedNotice) "¡Código copiado! Compártelo con tu grupo"
                                else "${cat.emoji} ${cat.title} · ${room.questionIds.size} preguntas · ${room.questionDurationSec}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }

                // Connected players avatar stage
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Jugadores conectados",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BoomTeal.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "👥 ${players.size} / 20",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BoomTeal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        players.chunked(3).forEach { rowPlayers ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowPlayers.forEach { p ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(
                                                if (p.playerId == currentUserId)
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                            )
                                            .padding(vertical = 12.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        TriviaAvatar(
                                            avatarId = p.avatarId,
                                            colorId = p.avatarColorId,
                                            accessoryId = p.avatarAccessory,
                                            size = 64.dp,
                                            animateBounce = true,
                                            showHostCrown = p.hostFlag,
                                            reactionEmoji = p.reactionEmoji
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = if (p.playerId == currentUserId) "${p.nickname} (Tú)" else p.nickname,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        val badgeText = when {
                                            p.hostFlag -> "Anfitrión"
                                            p.readyFlag -> "¡Listo!"
                                            else -> "Conectado"
                                        }
                                        val badgeColor = when {
                                            p.hostFlag -> BoomGold
                                            p.readyFlag -> BoomLime
                                            else -> BoomSky
                                        }
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = badgeColor
                                        )
                                    }
                                }
                                repeat(3 - rowPlayers.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Live Emoji Reactions bar
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Envía una reacción en vivo",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(LobbyReactions) { emoji ->
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .clickable { onSendReaction(emoji) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = emoji, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Host Quick Category Changer
                if (isHost) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Cambiar categoría", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(TriviaCategory.entries) { option ->
                                    FilterChip(
                                        selected = option == cat,
                                        onClick = {
                                            onUpdateSettings(
                                                option,
                                                room.questionIds.size,
                                                room.questionDurationSec.toInt()
                                            )
                                        },
                                        label = { Text("${option.emoji} ${option.title}") }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
            }

            // Bottom primary action bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    if (isHost) {
                        GradientActionButton(
                            text = if (isBusy) "Iniciando..." else "¡Comenzar Trivia! (${players.size})",
                            onClick = onStartGame,
                            colors = listOf(BoomCoral, BoomViolet),
                            enabled = !isBusy,
                            leadingContent = {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lobby_start_button")
                        )
                    } else {
                        val isReady = me?.readyFlag == true
                        GradientActionButton(
                            text = if (isReady) "¡Estoy listo! (Esperando)" else "Marcar ¡Listo!",
                            onClick = onToggleReady,
                            colors = if (isReady) listOf(BoomLime, BoomTeal) else listOf(BoomSky, BoomViolet),
                            leadingContent = {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lobby_ready_button")
                        )
                    }
                }
            }
        }
    }
}
