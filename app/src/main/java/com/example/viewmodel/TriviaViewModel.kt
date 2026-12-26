package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TriviaQuestionBank
import com.example.data.TriviaRepository
import com.example.data.findFirestoreException
import com.example.model.RoomPlayer
import com.example.model.RoomStatus
import com.example.model.TriviaCategory
import com.example.model.TriviaQuestion
import com.example.model.TriviaRoom
import com.example.model.UiState
import com.example.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME,
    LOBBY,
    GAME,
    PODIUM,
    PRACTICE
}

data class PracticeState(
    val category: TriviaCategory = TriviaCategory.MIX,
    val questions: List<TriviaQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val timeLeftSec: Int = 15,
    val durationSec: Int = 15,
    val score: Int = 0,
    val streak: Int = 0,
    val correctCount: Int = 0,
    val finished: Boolean = false,
) {
    val currentQuestion: TriviaQuestion? get() = questions.getOrNull(currentIndex)
    val revealed: Boolean get() = selectedOption != null || timeLeftSec <= 0
}

class TriviaViewModel(
    private val repository: TriviaRepository,
    val currentUserId: String,
    defaultDisplayName: String
) : ViewModel() {

    private companion object {
        const val TAG = "TriviaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = error.findFirestoreException()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing profile", fsError ?: error)
            emit(UiState.Error((fsError ?: error).message ?: "Error al cargar perfil"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val myRoomsState: StateFlow<UiState<List<TriviaRoom>>> = repository.observeMyRooms(currentUserId)
        .map<List<TriviaRoom>, UiState<List<TriviaRoom>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = error.findFirestoreException()
            if (fsError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing rooms", fsError ?: error)
            emit(UiState.Error((fsError ?: error).message ?: "Error al cargar tus salas"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _screen = MutableStateFlow(AppScreen.HOME)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedHomeTab = MutableStateFlow(0)
    val selectedHomeTab: StateFlow<Int> = _selectedHomeTab.asStateFlow()

    private val _activeRoom = MutableStateFlow<TriviaRoom?>(null)
    val activeRoom: StateFlow<TriviaRoom?> = _activeRoom.asStateFlow()

    private val _roomPlayers = MutableStateFlow<List<RoomPlayer>>(emptyList())
    val roomPlayers: StateFlow<List<RoomPlayer>> = _roomPlayers.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _roomTimeLeft = MutableStateFlow(15)
    val roomTimeLeft: StateFlow<Int> = _roomTimeLeft.asStateFlow()

    private val _practiceState = MutableStateFlow(PracticeState())
    val practiceState: StateFlow<PracticeState> = _practiceState.asStateFlow()

    private var roomJob: Job? = null
    private var playersJob: Job? = null
    private var roomTimerJob: Job? = null
    private var practiceTimerJob: Job? = null
    private var recordedRooms = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, defaultDisplayName)
                .onFailure { _bannerMessage.value = "No pudimos inicializar tu perfil." }
        }
    }

    fun selectHomeTab(tab: Int) {
        _selectedHomeTab.value = tab
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun currentProfileOrDefault(): UserProfile {
        val state = userProfileState.value
        return if (state is UiState.Success && state.data != null) {
            state.data
        } else {
            UserProfile(
                id = currentUserId,
                userId = currentUserId,
                nickname = "Jugador",
                avatarId = "fox",
                avatarColorId = "violet",
                avatarAccessory = "crown"
            )
        }
    }

    fun saveAvatar(nickname: String, avatarId: String, colorId: String, accessory: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveAvatarProfile(currentUserId, nickname, avatarId, colorId, accessory)
                .onSuccess { _bannerMessage.value = "¡Avatar guardado y listo para jugar!" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "No se pudo guardar el avatar." }
            _isBusy.value = false
        }
    }

    fun createRoom(
        roomName: String,
        category: TriviaCategory,
        questionCount: Int,
        durationSec: Int
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.createRoom(
                profile = currentProfileOrDefault(),
                roomName = roomName,
                category = category,
                questionCount = questionCount,
                durationSec = durationSec
            ).onSuccess { code ->
                attachToRoom(code)
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "No se pudo crear la sala."
            }
            _isBusy.value = false
        }
    }

    fun joinRoom(roomCode: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.joinRoom(roomCode, currentProfileOrDefault())
                .onSuccess { code ->
                    attachToRoom(code)
                }
                .onFailure {
                    _bannerMessage.value = it.localizedMessage ?: "No se pudo unir a la sala."
                }
            _isBusy.value = false
        }
    }

    fun openExistingRoom(roomCode: String) {
        attachToRoom(roomCode)
    }

    private fun attachToRoom(roomCode: String) {
        detachRoomListeners()
        val roomFlow = repository.observeRoom(roomCode)

        roomJob = viewModelScope.launch {
            roomFlow
                .catch { error ->
                    val fsError = error.findFirestoreException()
                    if (fsError == null && error is CancellationException) throw error
                    _bannerMessage.value = "Error de conexión con la sala."
                    detachRoomListeners()
                    _screen.value = AppScreen.HOME
                }
                .collect { room ->
                    if (room == null) {
                        _bannerMessage.value = "La sala ya no existe."
                        detachRoomListeners()
                        _screen.value = AppScreen.HOME
                        return@collect
                    }
                    _activeRoom.value = room
                    when (room.statusEnum) {
                        RoomStatus.WAITING -> {
                            roomTimerJob?.cancel()
                            _screen.value = AppScreen.LOBBY
                        }
                        RoomStatus.PLAYING -> {
                            _screen.value = AppScreen.GAME
                            restartRoomTimer(room)
                        }
                        RoomStatus.REVEAL -> {
                            roomTimerJob?.cancel()
                            _roomTimeLeft.value = 0
                            _screen.value = AppScreen.GAME
                        }
                        RoomStatus.FINISHED -> {
                            roomTimerJob?.cancel()
                            _screen.value = AppScreen.PODIUM
                            maybeRecordMatchFinished(room)
                        }
                    }
                }
        }

        val memberUidsFlow = _activeRoom.filterNotNull().map { it.memberUids }.distinctUntilChanged()
        playersJob = viewModelScope.launch {
            repository.observeRoomPlayers(roomCode, memberUidsFlow)
                .catch { error ->
                    val fsError = error.findFirestoreException()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing players", fsError ?: error)
                }
                .collect { list ->
                    _roomPlayers.value = list
                }
        }
    }

    private fun maybeRecordMatchFinished(room: TriviaRoom) {
        if (room.roomCode in recordedRooms) return
        val me = _roomPlayers.value.firstOrNull { it.playerId == currentUserId } ?: return
        recordedRooms.add(room.roomCode)
        val topScore = _roomPlayers.value.maxOfOrNull { it.score } ?: 0L
        val won = me.score > 0L && me.score == topScore
        viewModelScope.launch {
            repository.recordMatchResult(currentUserId, me.score, won)
        }
    }

    private fun restartRoomTimer(room: TriviaRoom) {
        roomTimerJob?.cancel()
        val duration = room.questionDurationSec.toInt().coerceIn(10, 30)
        val startMs = room.roundStartedAt?.toDate()?.time ?: System.currentTimeMillis()
        roomTimerJob = viewModelScope.launch {
            while (true) {
                val elapsedSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(0)
                val remaining = (duration - elapsedSec).coerceAtLeast(0)
                _roomTimeLeft.value = remaining
                if (remaining == 0) {
                    // Host automatically reveals when time runs out
                    if (room.hostId == currentUserId && room.statusEnum == RoomStatus.PLAYING) {
                        repository.revealRound(room.roomCode)
                    }
                    break
                }
                delay(250L)
            }
        }
    }

    fun updateRoomSettings(category: TriviaCategory, questionCount: Int, durationSec: Int) {
        val room = _activeRoom.value ?: return
        if (room.hostId != currentUserId || room.statusEnum != RoomStatus.WAITING) return
        viewModelScope.launch {
            repository.updateRoomSettings(room.roomCode, category, questionCount, durationSec)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "No se pudo actualizar la sala." }
        }
    }

    fun toggleReady() {
        val room = _activeRoom.value ?: return
        val me = _roomPlayers.value.firstOrNull { it.playerId == currentUserId } ?: return
        viewModelScope.launch {
            repository.toggleReady(room.roomCode, !me.readyFlag)
        }
    }

    fun sendReaction(emoji: String) {
        val room = _activeRoom.value ?: return
        viewModelScope.launch {
            repository.sendReaction(room.roomCode, emoji)
            delay(2800L)
            repository.sendReaction(room.roomCode, "")
        }
    }

    fun startGame() {
        val room = _activeRoom.value ?: return
        if (room.hostId != currentUserId) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.startRound(room.roomCode, 0)
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "No se pudo iniciar la partida." }
            _isBusy.value = false
        }
    }

    fun submitRoomAnswer(selectedIndex: Int) {
        val room = _activeRoom.value ?: return
        if (room.statusEnum != RoomStatus.PLAYING) return
        val me = _roomPlayers.value.firstOrNull { it.playerId == currentUserId } ?: return
        val roundIdx = room.currentIndex.toInt()
        if (me.lastAnsweredRound.toInt() == roundIdx) return

        val qId = room.questionIds.getOrNull(roundIdx) ?: return
        val question = TriviaQuestionBank.getById(qId) ?: return
        val isCorrect = selectedIndex == question.correctIndex
        val duration = room.questionDurationSec.toInt().coerceIn(10, 30)
        val remaining = _roomTimeLeft.value.coerceIn(0, duration)
        val speedBonus = (remaining.toFloat() / duration.toFloat() * 500f).toLong()
        val streakBonus = (me.streak * 100L).coerceAtMost(500L)
        val earned = if (isCorrect) (500L + speedBonus + streakBonus) else 0L

        viewModelScope.launch {
            repository.submitAnswer(
                roomCode = room.roomCode,
                roundIndex = roundIdx,
                selectedIndex = selectedIndex,
                isCorrect = isCorrect,
                pointsEarned = earned,
                currentScore = me.score,
                currentStreak = me.streak,
                currentCorrectCount = me.correctCount
            ).onFailure {
                _bannerMessage.value = "Error al enviar tu respuesta."
            }

            // If host notices everyone answered, auto-reveal quickly!
            if (room.hostId == currentUserId) {
                val othersAnswered = _roomPlayers.value.all {
                    it.playerId == currentUserId || it.lastAnsweredRound.toInt() == roundIdx
                }
                if (othersAnswered) {
                    delay(450L)
                    if (_activeRoom.value?.statusEnum == RoomStatus.PLAYING &&
                        _activeRoom.value?.currentIndex?.toInt() == roundIdx
                    ) {
                        repository.revealRound(room.roomCode)
                    }
                }
            }
        }
    }

    fun revealCurrentRound() {
        val room = _activeRoom.value ?: return
        if (room.hostId != currentUserId || room.statusEnum != RoomStatus.PLAYING) return
        viewModelScope.launch {
            repository.revealRound(room.roomCode)
        }
    }

    fun advanceOrFinish() {
        val room = _activeRoom.value ?: return
        if (room.hostId != currentUserId) return
        val nextIndex = room.currentIndex.toInt() + 1
        viewModelScope.launch {
            if (nextIndex >= room.questionIds.size) {
                repository.finishRoom(room.roomCode)
            } else {
                repository.startRound(room.roomCode, nextIndex)
            }
        }
    }

    fun leaveRoomAndGoHome() {
        val room = _activeRoom.value
        detachRoomListeners()
        _screen.value = AppScreen.HOME
        if (room != null && room.hostId != currentUserId && room.statusEnum == RoomStatus.WAITING) {
            viewModelScope.launch {
                repository.leaveRoom(room)
            }
        }
    }

    fun goHome() {
        detachRoomListeners()
        practiceTimerJob?.cancel()
        _screen.value = AppScreen.HOME
    }

    // ==================== SOLO PRACTICE MODE ====================
    fun startPractice(category: TriviaCategory, count: Int = 8, durationSec: Int = 15) {
        val questions = TriviaQuestionBank.pickQuestionIds(category, count)
            .mapNotNull { TriviaQuestionBank.getById(it) }
        _practiceState.value = PracticeState(
            category = category,
            questions = questions,
            currentIndex = 0,
            selectedOption = null,
            timeLeftSec = durationSec,
            durationSec = durationSec,
            score = 0,
            streak = 0,
            correctCount = 0,
            finished = false
        )
        _screen.value = AppScreen.PRACTICE
        restartPracticeTimer()
    }

    private fun restartPracticeTimer() {
        practiceTimerJob?.cancel()
        practiceTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val st = _practiceState.value
                if (st.revealed || st.finished) break
                val next = (st.timeLeftSec - 1).coerceAtLeast(0)
                _practiceState.value = st.copy(timeLeftSec = next)
                if (next == 0) break
            }
        }
    }

    fun answerPractice(optionIndex: Int) {
        val st = _practiceState.value
        if (st.revealed || st.finished) return
        val q = st.currentQuestion ?: return
        practiceTimerJob?.cancel()
        val isCorrect = optionIndex == q.correctIndex
        val speedBonus = (st.timeLeftSec.toFloat() / st.durationSec.toFloat() * 500f).toInt()
        val streakBonus = (st.streak * 100).coerceAtMost(500)
        val earned = if (isCorrect) 500 + speedBonus + streakBonus else 0
        _practiceState.value = st.copy(
            selectedOption = optionIndex,
            score = st.score + earned,
            streak = if (isCorrect) st.streak + 1 else 0,
            correctCount = if (isCorrect) st.correctCount + 1 else st.correctCount
        )
    }

    fun nextPracticeQuestion() {
        val st = _practiceState.value
        val next = st.currentIndex + 1
        if (next >= st.questions.size) {
            practiceTimerJob?.cancel()
            _practiceState.value = st.copy(finished = true)
            viewModelScope.launch {
                repository.recordMatchResult(currentUserId, st.score.toLong(), st.correctCount >= (st.questions.size + 1) / 2)
            }
        } else {
            _practiceState.value = st.copy(
                currentIndex = next,
                selectedOption = null,
                timeLeftSec = st.durationSec
            )
            restartPracticeTimer()
        }
    }

    private fun detachRoomListeners() {
        roomTimerJob?.cancel()
        roomJob?.cancel()
        playersJob?.cancel()
        _activeRoom.value = null
        _roomPlayers.value = emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        detachRoomListeners()
        practiceTimerJob?.cancel()
    }
}
