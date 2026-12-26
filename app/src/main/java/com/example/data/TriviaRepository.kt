package com.example.data

import android.content.Context
import com.example.R
import com.example.model.RoomPlayer
import com.example.model.RoomStatus
import com.example.model.TriviaCategory
import com.example.model.TriviaRoom
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class TriviaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Debes iniciar sesión con Google para continuar.")
    }

    private fun sanitizeRoomCode(raw: String): String =
        raw.trim().uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            repeat(6) {
                append(chars[Random.nextInt(chars.length)])
            }
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = error.findFirestoreException()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        defaultDisplayName: String
    ): Result<UserProfile> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesión inválida." }
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) return Result.success(existing)
            }
            val cleanName = defaultDisplayName.trim()
                .ifBlank { "Jugador" }
                .take(24)
            val payload = mapOf(
                "userId" to uid,
                "nickname" to cleanName,
                "avatarId" to "fox",
                "avatarColorId" to "violet",
                "avatarAccessory" to "crown",
                "totalScore" to 0L,
                "gamesPlayed" to 0L,
                "wins" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            ref.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    nickname = cleanName,
                    avatarId = "fox",
                    avatarColorId = "violet",
                    avatarAccessory = "crown"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAvatarProfile(
        userId: String,
        nickname: String,
        avatarId: String,
        avatarColorId: String,
        avatarAccessory: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesión inválida." }
            val cleanNick = nickname.trim().take(24)
            require(cleanNick.isNotEmpty()) { "Escribe un apodo para tu avatar." }
            db.collection("users").document(uid).update(
                mapOf(
                    "nickname" to cleanNick,
                    "avatarId" to avatarId.take(24),
                    "avatarColorId" to avatarColorId.take(24),
                    "avatarAccessory" to avatarAccessory.take(24),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        userId: String,
        earnedScore: Long,
        won: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesión inválida." }
            val updates = mutableMapOf<String, Any>(
                "totalScore" to FieldValue.increment(earnedScore.coerceIn(0L, 50000L)),
                "gamesPlayed" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (won) {
                updates["wins"] = FieldValue.increment(1L)
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMyRooms(userId: String): Flow<List<TriviaRoom>> = flow {
        val path = "rooms"
        emitAll(
            db.collection("rooms")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TriviaRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = error.findFirestoreException()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomCode: String): Flow<TriviaRoom?> = flow {
        val code = sanitizeRoomCode(roomCode)
        val path = "rooms/$code"
        emitAll(
            db.collection("rooms").document(code)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        TriviaRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = error.findFirestoreException()
                    if (fsError == null && error is CancellationException) throw error
                    handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    throw error
                }
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeRoomPlayers(roomCode: String, memberUidsFlow: Flow<List<String>>): Flow<List<RoomPlayer>> {
        val code = sanitizeRoomCode(roomCode)
        return memberUidsFlow.flatMapLatest { uids ->
            val cleanUids = uids.filter { it.isNotBlank() }.distinct().take(20)
            if (cleanUids.isEmpty()) {
                flowOf(emptyList())
            } else {
                val playerFlows = cleanUids.map { uid ->
                    db.collection("rooms").document(code)
                        .collection("players").document(uid)
                        .snapshots()
                        .map { snap ->
                            if (!snap.exists()) null
                            else snap.toObject(
                                RoomPlayer::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }
                        .catch { error ->
                            val fsError = error.findFirestoreException()
                            if (fsError == null && error is CancellationException) throw error
                            handleFirestoreError(fsError ?: error, OperationType.GET, "rooms/$code/players/$uid")
                            emit(null)
                        }
                }
                combine(playerFlows) { players ->
                    players.filterNotNull()
                        .sortedWith(compareByDescending<RoomPlayer> { it.score }.thenByDescending { it.hostFlag }.thenBy { it.nickname })
                }
            }
        }
    }

    suspend fun createRoom(
        profile: UserProfile,
        roomName: String,
        category: TriviaCategory,
        questionCount: Int,
        durationSec: Int
    ): Result<String> {
        var path = "rooms"
        return try {
            val uid = requireUserId()
            val cleanRoomName = roomName.trim().ifBlank { "Sala ${category.title}" }.take(40)
            val safeDuration = durationSec.coerceIn(10, 30)
            val safeCount = questionCount.coerceIn(5, 16)
            val questionIds = TriviaQuestionBank.pickQuestionIds(category, safeCount)
            require(questionIds.isNotEmpty()) { "No hay preguntas disponibles." }

            // Retry code once if a collision ever occurs
            var chosenCode = generateRoomCode()
            var roomRef = db.collection("rooms").document(chosenCode)
            if (roomRef.get().await().exists()) {
                chosenCode = generateRoomCode()
                roomRef = db.collection("rooms").document(chosenCode)
            }
            path = roomRef.path

            val roomPayload = mapOf(
                "roomCode" to chosenCode,
                "roomName" to cleanRoomName,
                "hostId" to uid,
                "status" to RoomStatus.WAITING.name,
                "category" to category.name,
                "questionIds" to questionIds,
                "currentIndex" to 0L,
                "questionDurationSec" to safeDuration.toLong(),
                "playerCount" to 1L,
                "memberUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            val playerPayload = mapOf(
                "playerId" to uid,
                "roomCode" to chosenCode,
                "nickname" to profile.nickname.trim().ifBlank { "Anfitrión" }.take(24),
                "avatarId" to profile.avatarId.take(24),
                "avatarColorId" to profile.avatarColorId.take(24),
                "avatarAccessory" to profile.avatarAccessory.take(24),
                "score" to 0L,
                "streak" to 0L,
                "correctCount" to 0L,
                "lastAnswerIndex" to -1L,
                "lastAnsweredRound" to -1L,
                "lastPointsEarned" to 0L,
                "reactionEmoji" to "",
                "hostFlag" to true,
                "readyFlag" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            val batch = db.batch()
            batch.set(roomRef, roomPayload)
            batch.set(roomRef.collection("players").document(uid), playerPayload)
            batch.commit().await()
            Result.success(chosenCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinRoom(
        rawCode: String,
        profile: UserProfile
    ): Result<String> {
        val code = sanitizeRoomCode(rawCode)
        val path = "rooms/$code"
        return try {
            val uid = requireUserId()
            require(code.length in 4..8) { "El código debe tener entre 4 y 8 letras o números." }
            val roomRef = db.collection("rooms").document(code)
            val snap = roomRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No encontramos ninguna sala con el código $code."))
            }
            val room = snap.toObject(
                TriviaRoom::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Error al leer la sala."))

            if (uid in room.memberUids) {
                return Result.success(code)
            }
            if (room.statusEnum != RoomStatus.WAITING) {
                return Result.failure(IllegalStateException("Esta sala ya comenzó o terminó."))
            }
            if (room.memberUids.size >= 20) {
                return Result.failure(IllegalStateException("La sala está llena (máx. 20 jugadores)."))
            }

            val updatedMembers = (room.memberUids + uid).distinct()
            val playerRef = roomRef.collection("players").document(uid)
            val playerPayload = mapOf(
                "playerId" to uid,
                "roomCode" to code,
                "nickname" to profile.nickname.trim().ifBlank { "Jugador" }.take(24),
                "avatarId" to profile.avatarId.take(24),
                "avatarColorId" to profile.avatarColorId.take(24),
                "avatarAccessory" to profile.avatarAccessory.take(24),
                "score" to 0L,
                "streak" to 0L,
                "correctCount" to 0L,
                "lastAnswerIndex" to -1L,
                "lastAnsweredRound" to -1L,
                "lastPointsEarned" to 0L,
                "reactionEmoji" to "",
                "hostFlag" to false,
                "readyFlag" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )

            val batch = db.batch()
            batch.update(
                roomRef,
                mapOf(
                    "memberUids" to updatedMembers,
                    "playerCount" to updatedMembers.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(playerRef, playerPayload)
            batch.commit().await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveRoom(room: TriviaRoom): Result<Unit> {
        val code = sanitizeRoomCode(room.roomCode)
        val path = "rooms/$code"
        return try {
            val uid = requireUserId()
            if (uid == room.hostId || room.statusEnum == RoomStatus.FINISHED) {
                return Result.success(Unit)
            }
            val updatedMembers = room.memberUids.filter { it != uid }
            if (updatedMembers.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            val roomRef = db.collection("rooms").document(code)
            batch.update(
                roomRef,
                mapOf(
                    "memberUids" to updatedMembers,
                    "playerCount" to updatedMembers.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.delete(roomRef.collection("players").document(uid))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomSettings(
        roomCode: String,
        category: TriviaCategory,
        questionCount: Int,
        durationSec: Int
    ): Result<Unit> {
        val code = sanitizeRoomCode(roomCode)
        val path = "rooms/$code"
        return try {
            requireUserId()
            val questionIds = TriviaQuestionBank.pickQuestionIds(category, questionCount.coerceIn(5, 16))
            db.collection("rooms").document(code).update(
                mapOf(
                    "category" to category.name,
                    "questionIds" to questionIds,
                    "questionDurationSec" to durationSec.coerceIn(10, 30).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startRound(roomCode: String, roundIndex: Int): Result<Unit> {
        val code = sanitizeRoomCode(roomCode)
        val path = "rooms/$code"
        return try {
            requireUserId()
            db.collection("rooms").document(code).update(
                mapOf(
                    "status" to RoomStatus.PLAYING.name,
                    "currentIndex" to roundIndex.toLong(),
                    "roundStartedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun revealRound(roomCode: String): Result<Unit> {
        val code = sanitizeRoomCode(roomCode)
        val path = "rooms/$code"
        return try {
            requireUserId()
            db.collection("rooms").document(code).update(
                mapOf(
                    "status" to RoomStatus.REVEAL.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun finishRoom(roomCode: String): Result<Unit> {
        val code = sanitizeRoomCode(roomCode)
        val path = "rooms/$code"
        return try {
            requireUserId()
            db.collection("rooms").document(code).update(
                mapOf(
                    "status" to RoomStatus.FINISHED.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReady(roomCode: String, ready: Boolean): Result<Unit> {
        val code = sanitizeRoomCode(roomCode)
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "rooms/$code/players/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    "readyFlag" to ready,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendReaction(roomCode: String, emoji: String): Result<Unit> {
        val code = sanitizeRoomCode(roomCode)
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "rooms/$code/players/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    "reactionEmoji" to emoji.take(12),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitAnswer(
        roomCode: String,
        roundIndex: Int,
        selectedIndex: Int,
        isCorrect: Boolean,
        pointsEarned: Long,
        currentScore: Long,
        currentStreak: Long,
        currentCorrectCount: Long
    ): Result<Unit> {
        val code = sanitizeRoomCode(roomCode)
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "rooms/$code/players/$uid"
        return try {
            val newStreak = if (isCorrect) (currentStreak + 1L).coerceAtMost(30L) else 0L
            val newCorrect = if (isCorrect) (currentCorrectCount + 1L).coerceAtMost(30L) else currentCorrectCount
            val safePoints = pointsEarned.coerceIn(0L, 2000L)
            val newScore = (currentScore + safePoints).coerceIn(0L, 100000L)

            db.document(path).update(
                mapOf(
                    "score" to newScore,
                    "streak" to newStreak,
                    "correctCount" to newCorrect,
                    "lastAnswerIndex" to selectedIndex.toLong().coerceIn(-1L, 3L),
                    "lastAnsweredRound" to roundIndex.toLong().coerceIn(-1L, 20L),
                    "lastPointsEarned" to safePoints,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}

internal fun Throwable.findFirestoreException(): FirebaseFirestoreException? =
    generateSequence(this) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
