package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.ChangeHistory
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Square
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TriviaQuestionBank
import com.example.model.RoomPlayer
import com.example.model.RoomStatus
import com.example.model.TriviaQuestion
import com.example.model.TriviaRoom
import com.example.ui.components.BundledImage
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TriviaAvatar
import com.example.ui.theme.BoomCoral
import com.example.ui.theme.BoomGold
import com.example.ui.theme.BoomLime
import com.example.ui.theme.BoomTeal
import com.example.ui.theme.BoomViolet
import com.example.ui.theme.OptionColors
import com.example.viewmodel.PracticeState

@Composable
fun MultiplayerGameScreen(
    room: TriviaRoom,
    players: List<RoomPlayer>,
    currentUserId: String,
    timeLeftSec: Int,
    onAnswer: (Int) -> Unit,
    onRevealEarly: () -> Unit,
    onAdvance: () -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    val roundIdx = room.currentIndex.toInt()
    val questionId = room.questionIds.getOrNull(roundIdx)
    val question = questionId?.let { TriviaQuestionBank.getById(it) } ?: return
    val isHost = room.hostId == currentUserId
    val me = players.firstOrNull { it.playerId == currentUserId }
    val hasAnswered = me?.lastAnsweredRound?.toInt() == roundIdx
    val selectedOption = if (hasAnswered) me?.lastAnswerIndex?.toInt() else null
    val revealed = room.statusEnum == RoomStatus.REVEAL
    val answeredCount = players.count { it.lastAnsweredRound.toInt() == roundIdx }
    val isLastQuestion = roundIdx + 1 >= room.questionIds.size

    TriviaGameplayLayout(
        question = question,
        questionNumber = roundIdx + 1,
        totalQuestions = room.questionIds.size,
        durationSec = room.questionDurationSec.toInt().coerceIn(10, 30),
        timeLeftSec = timeLeftSec,
        score = me?.score?.toInt() ?: 0,
        streak = me?.streak?.toInt() ?: 0,
        selectedOption = selectedOption,
        revealed = revealed,
        pointsEarnedLast = if (hasAnswered) (me?.lastPointsEarned?.toInt() ?: 0) else 0,
        statusChipText = "👥 $answeredCount/${players.size} respondieron",
        onAnswer = onAnswer,
        onExit = onExit,
        topPlayers = players,
        footer = {
            if (revealed) {
                if (isHost) {
                    GradientActionButton(
                        text = if (isLastQuestion) "Ver Podio Final 🏆" else "Siguiente Pregunta",
                        onClick = onAdvance,
                        colors = if (isLastQuestion) listOf(BoomGold, BoomCoral) else listOf(BoomViolet, BoomTeal),
                        leadingContent = {
                            Icon(
                                if (isLastQuestion) Icons.Rounded.EmojiEvents else Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("game_next_button")
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isLastQuestion) "Esperando el podio final..." else "Esperando al anfitrión para la siguiente...",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else if (hasAnswered) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = BoomViolet.copy(alpha = 0.14f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "¡Respuesta enviada! Esperando al resto ($answeredCount/${players.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = BoomViolet,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    if (isHost) {
                        GradientActionButton(
                            text = "Revelar",
                            onClick = onRevealEarly,
                            colors = listOf(BoomCoral, BoomGold),
                            modifier = Modifier.testTag("game_reveal_button")
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun PracticeGameScreen(
    state: PracticeState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onReplay: () -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    if (state.finished) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF4219A3), Color(0xFF1D0C45)))
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            ConfettiOverlay()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🏆", fontSize = 72.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "¡Práctica Completada!",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${state.score} pts",
                            style = MaterialTheme.typography.displayLarge,
                            color = BoomGold
                        )
                        Text(
                            text = "${state.correctCount} de ${state.questions.size} correctas",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(28.dp))
                GradientActionButton(
                    text = "Jugar otra ronda",
                    onClick = onReplay,
                    colors = listOf(BoomCoral, BoomGold),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                GradientActionButton(
                    text = "Volver al Inicio",
                    onClick = onExit,
                    colors = listOf(BoomTeal, BoomViolet),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    val q = state.currentQuestion ?: return
    val isCorrect = state.selectedOption == q.correctIndex
    val earned = if (state.revealed && isCorrect) {
        val speedBonus = (state.timeLeftSec.toFloat() / state.durationSec.toFloat() * 500f).toInt()
        500 + speedBonus
    } else 0

    TriviaGameplayLayout(
        question = q,
        questionNumber = state.currentIndex + 1,
        totalQuestions = state.questions.size,
        durationSec = state.durationSec,
        timeLeftSec = state.timeLeftSec,
        score = state.score,
        streak = state.streak,
        selectedOption = state.selectedOption,
        revealed = state.revealed,
        pointsEarnedLast = earned,
        statusChipText = "⚡ Modo Práctica",
        onAnswer = onAnswer,
        onExit = onExit,
        topPlayers = emptyList(),
        footer = {
            if (state.revealed) {
                GradientActionButton(
                    text = if (state.currentIndex + 1 >= state.questions.size) "Ver Resultado" else "Siguiente Pregunta",
                    onClick = onNext,
                    colors = listOf(BoomViolet, BoomCoral),
                    leadingContent = {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_next_button")
                )
            }
        }
    )
}

@Composable
private fun TriviaGameplayLayout(
    question: TriviaQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    durationSec: Int,
    timeLeftSec: Int,
    score: Int,
    streak: Int,
    selectedOption: Int?,
    revealed: Boolean,
    pointsEarnedLast: Int,
    statusChipText: String,
    onAnswer: (Int) -> Unit,
    onExit: () -> Unit,
    topPlayers: List<RoomPlayer>,
    footer: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val cat = question.category
    val progress by animateFloatAsState(
        targetValue = (timeLeftSec.toFloat() / durationSec.toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "timer_progress"
    )
    val isCorrectAnswer = selectedOption == question.correctIndex
    val optionShapes = listOf(
        Icons.Rounded.ChangeHistory,
        Icons.Rounded.Diamond,
        Icons.Rounded.Circle,
        Icons.Rounded.Square
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(cat.startColor.copy(alpha = 0.25f), MaterialTheme.colorScheme.background)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (revealed && isCorrectAnswer) {
            ConfettiOverlay(particleCount = 40)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top HUD bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Rounded.Close, contentDescription = "Salir")
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "$questionNumber / $totalQuestions",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (streak >= 2) {
                        Surface(shape = RoundedCornerShape(14.dp), color = BoomCoral.copy(alpha = 0.18f)) {
                            Text(
                                text = "🔥 x$streak",
                                style = MaterialTheme.typography.labelMedium,
                                color = BoomCoral,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = BoomGold.copy(alpha = 0.28f)) {
                        Text(
                            text = "⭐ $score",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Timer bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Rounded.Timer,
                    contentDescription = "Tiempo",
                    tint = if (timeLeftSec <= 5) BoomCoral else BoomViolet,
                    modifier = Modifier.size(22.dp)
                )
                LinearProgressIndicator(
                    progress = { progress },
                    color = if (timeLeftSec <= 5) BoomCoral else cat.startColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(CircleShape)
                )
                Text(
                    text = "${timeLeftSec}s",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (timeLeftSec <= 5) BoomCoral else MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Visual question header card with category artwork
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().height(112.dp)) {
                            BundledImage(
                                drawableRes = cat.imageRes,
                                contentDescription = cat.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                cat.startColor.copy(alpha = 0.72f),
                                                cat.endColor.copy(alpha = 0.35f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                                    .align(Alignment.TopStart),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.92f)
                                ) {
                                    Text(
                                        text = "${cat.emoji} ${cat.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF281054),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xAA180A38)
                                ) {
                                    Text(
                                        text = statusChipText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Text(
                                text = question.badgeEmoji,
                                fontSize = 40.sp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 14.dp, bottom = 6.dp)
                            )
                        }
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 21.sp,
                                lineHeight = 27.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp)
                        )
                    }
                }

                // 4 Colorful tactile option buttons
                question.options.forEachIndexed { idx, optionText ->
                    val baseColor = OptionColors.getOrElse(idx) { BoomViolet }
                    val isSelected = selectedOption == idx
                    val isRight = idx == question.correctIndex

                    val bgColor = when {
                        revealed && isRight -> BoomLime
                        revealed && isSelected && !isRight -> BoomCoral
                        revealed -> baseColor.copy(alpha = 0.35f)
                        isSelected -> baseColor
                        else -> baseColor
                    }
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected && !revealed) 1.02f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f),
                        label = "opt_scale"
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = bgColor,
                        shadowElevation = if (revealed && !isRight && !isSelected) 0.dp else 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(scale)
                            .heightIn(min = 60.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = if (isSelected || (revealed && isRight)) 3.dp else 0.dp,
                                color = Color.White,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable(enabled = selectedOption == null && !revealed) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAnswer(idx)
                            }
                            .testTag("option_button_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = optionShapes.getOrElse(idx) { Icons.Rounded.Circle },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            if (revealed && isRight) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Correcta", tint = Color.White)
                            } else if (revealed && isSelected && !isRight) {
                                Icon(Icons.Rounded.Cancel, contentDescription = "Incorrecta", tint = Color.White)
                            }
                        }
                    }
                }

                // Fun Fact Reveal Card
                AnimatedVisibility(visible = revealed, enter = scaleIn() + fadeIn()) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (isCorrectAnswer) BoomLime.copy(alpha = 0.16f) else BoomGold.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = when {
                                    isCorrectAnswer -> "¡BOOM! Correcto (+$pointsEarnedLast pts) 🎉"
                                    selectedOption == null -> "¡Se acabó el tiempo! ⏰"
                                    else -> "¡Casi! Era: ${question.options[question.correctIndex]}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isCorrectAnswer) Color(0xFF15803D) else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "💡 ${question.fact}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Live players mini strip in multiplayer
                if (topPlayers.isNotEmpty() && revealed) {
                    Text("Marcador en vivo", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(topPlayers.take(8)) { idx, p ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.labelLarge, color = BoomViolet)
                                    TriviaAvatar(
                                        avatarId = p.avatarId,
                                        colorId = p.avatarColorId,
                                        accessoryId = p.avatarAccessory,
                                        size = 36.dp,
                                        borderWidth = 2.dp
                                    )
                                    Column {
                                        Text(p.nickname, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                        Text("${p.score} pts", style = MaterialTheme.typography.labelSmall, color = BoomTeal)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            Box(modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)) {
                footer()
            }
        }
    }
}
