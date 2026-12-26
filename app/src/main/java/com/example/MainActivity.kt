package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.TriviaQuestionBank
import com.example.data.TriviaRepository
import com.example.model.TriviaCategory
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.components.BundledImage
import com.example.ui.components.GradientActionButton
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MultiplayerGameScreen
import com.example.ui.screens.PodiumScreen
import com.example.ui.screens.PracticeGameScreen
import com.example.ui.theme.BoomCoral
import com.example.ui.theme.BoomGold
import com.example.ui.theme.BoomViolet
import com.example.ui.theme.TriviaBoomTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.PracticeState
import com.example.viewmodel.TriviaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TriviaQuestionBank.initHistory(applicationContext)
        enableEdgeToEdge()
        setContent {
            TriviaBoomTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var inGuestPractice by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                inGuestPractice = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        if (inGuestPractice) {
            // Pure local offline practice — zero Firestore calls while unauthenticated
            GuestPracticeFlow(onExitToAuth = { inGuestPractice = false })
        } else {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onQuickGuestPractice = { inGuestPractice = true }
            )
        }
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Jugador"
        key(uid) {
            AuthenticatedTriviaApp(
                currentUserId = uid,
                defaultDisplayName = displayName
            )
        }
    }
}

@Composable
private fun GuestPracticeFlow(
    onExitToAuth: () -> Unit
) {
    var activeState by remember { mutableStateOf<PracticeState?>(null) }

    val startCategory: (TriviaCategory) -> Unit = { cat ->
        val questions = TriviaQuestionBank.pickQuestionIds(cat, 8)
            .mapNotNull { TriviaQuestionBank.getById(it) }
        activeState = PracticeState(
            category = cat,
            questions = questions,
            currentIndex = 0,
            selectedOption = null,
            timeLeftSec = 15,
            durationSec = 15,
            score = 0,
            streak = 0,
            correctCount = 0,
            finished = false
        )
    }

    val st = activeState
    if (st == null) {
        BackHandler { onExitToAuth() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExitToAuth) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver")
                    }
                    Column {
                        Text("Práctica Rápida", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Elige una categoría · Orden siempre aleatorio",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                GradientActionButton(
                    text = "🎉 Jugar Fiesta Mix (${TriviaQuestionBank.allQuestions.size} preg.)",
                    onClick = { startCategory(TriviaCategory.MIX) },
                    colors = listOf(BoomViolet, BoomCoral),
                    modifier = Modifier.fillMaxWidth()
                )

                TriviaCategory.playableCategories.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cat ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                shadowElevation = 5.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { startCategory(cat) }
                            ) {
                                Box {
                                    BundledImage(
                                        drawableRes = cat.imageRes,
                                        contentDescription = cat.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(4f / 3.2f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color(0xDD170B33))
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = "${cat.emoji} ${cat.title}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${TriviaQuestionBank.countFor(cat)} preguntas",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BoomGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        LaunchedEffect(st.currentIndex, st.selectedOption, st.finished, st.timeLeftSec) {
            if (!st.revealed && !st.finished && st.timeLeftSec > 0) {
                delay(1000L)
                activeState = activeState?.let { cur ->
                    if (cur.currentIndex == st.currentIndex && !cur.revealed) {
                        cur.copy(timeLeftSec = (cur.timeLeftSec - 1).coerceAtLeast(0))
                    } else cur
                }
            }
        }

        PracticeGameScreen(
            state = st,
            onAnswer = { opt ->
                val cur = activeState ?: return@PracticeGameScreen
                val q = cur.currentQuestion ?: return@PracticeGameScreen
                if (cur.revealed) return@PracticeGameScreen
                val isCorrect = opt == q.correctIndex
                val speedBonus = (cur.timeLeftSec.toFloat() / cur.durationSec.toFloat() * 500f).toInt()
                val streakBonus = (cur.streak * 100).coerceAtMost(500)
                activeState = cur.copy(
                    selectedOption = opt,
                    score = cur.score + if (isCorrect) 500 + speedBonus + streakBonus else 0,
                    streak = if (isCorrect) cur.streak + 1 else 0,
                    correctCount = if (isCorrect) cur.correctCount + 1 else cur.correctCount
                )
            },
            onNext = {
                val cur = activeState ?: return@PracticeGameScreen
                val next = cur.currentIndex + 1
                activeState = if (next >= cur.questions.size) {
                    cur.copy(finished = true)
                } else {
                    cur.copy(currentIndex = next, selectedOption = null, timeLeftSec = cur.durationSec)
                }
            },
            onReplay = { startCategory(st.category) },
            onExit = { activeState = null }
        )
    }
}

@Composable
private fun AuthenticatedTriviaApp(
    currentUserId: String,
    defaultDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: TriviaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TriviaViewModel(
                    repository = TriviaRepository(db),
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName
                )
            }
        }
    )

    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedHomeTab.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val roomsState by viewModel.myRoomsState.collectAsStateWithLifecycle()
    val activeRoom by viewModel.activeRoom.collectAsStateWithLifecycle()
    val players by viewModel.roomPlayers.collectAsStateWithLifecycle()
    val timeLeft by viewModel.roomTimeLeft.collectAsStateWithLifecycle()
    val practiceState by viewModel.practiceState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    val resolvedProfile = (profileState as? UiState.Success)?.data ?: UserProfile(
        id = currentUserId,
        userId = currentUserId,
        nickname = defaultDisplayName.take(24).ifBlank { "Jugador" },
        avatarId = "fox",
        avatarColorId = "violet",
        avatarAccessory = "crown"
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { outerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen_transition"
            ) { target ->
                when (target) {
                    AppScreen.HOME -> HomeScreen(
                        selectedTab = selectedTab,
                        onSelectTab = viewModel::selectHomeTab,
                        profile = resolvedProfile,
                        myRoomsState = roomsState,
                        isBusy = isBusy,
                        onSaveAvatar = viewModel::saveAvatar,
                        onCreateRoom = viewModel::createRoom,
                        onJoinRoom = viewModel::joinRoom,
                        onOpenRoom = viewModel::openExistingRoom,
                        onStartPractice = { cat -> viewModel.startPractice(cat) },
                        onSignOut = {
                            viewModel.goHome()
                            signOutFromGoogle(credentialManager, scope)
                        }
                    )

                    AppScreen.LOBBY -> {
                        val room = activeRoom
                        if (room != null) {
                            LobbyScreen(
                                room = room,
                                players = players,
                                currentUserId = currentUserId,
                                isBusy = isBusy,
                                onLeave = viewModel::leaveRoomAndGoHome,
                                onStartGame = viewModel::startGame,
                                onToggleReady = viewModel::toggleReady,
                                onSendReaction = viewModel::sendReaction,
                                onUpdateSettings = viewModel::updateRoomSettings
                            )
                        }
                    }

                    AppScreen.GAME -> {
                        val room = activeRoom
                        if (room != null) {
                            MultiplayerGameScreen(
                                room = room,
                                players = players,
                                currentUserId = currentUserId,
                                timeLeftSec = timeLeft,
                                onAnswer = viewModel::submitRoomAnswer,
                                onRevealEarly = viewModel::revealCurrentRound,
                                onAdvance = viewModel::advanceOrFinish,
                                onExit = viewModel::goHome
                            )
                        }
                    }

                    AppScreen.PODIUM -> {
                        val room = activeRoom
                        if (room != null) {
                            PodiumScreen(
                                room = room,
                                players = players,
                                onGoHome = viewModel::goHome
                            )
                        }
                    }

                    AppScreen.PRACTICE -> PracticeGameScreen(
                        state = practiceState,
                        onAnswer = viewModel::answerPractice,
                        onNext = viewModel::nextPracticeQuestion,
                        onReplay = { viewModel.startPractice(practiceState.category) },
                        onExit = viewModel::goHome
                    )
                }
            }
        }
    }
}
