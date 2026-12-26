package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CatCineEnd
import com.example.ui.theme.CatCineStart
import com.example.ui.theme.CatComicsEnd
import com.example.ui.theme.CatComicsStart
import com.example.ui.theme.CatCulturaEnd
import com.example.ui.theme.CatCulturaStart
import com.example.ui.theme.CatMixEnd
import com.example.ui.theme.CatMixStart
import com.example.ui.theme.CatMusicaEnd
import com.example.ui.theme.CatMusicaStart
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class RoomStatus {
    WAITING,
    PLAYING,
    REVEAL,
    FINISHED;

    companion object {
        fun fromRaw(raw: String): RoomStatus =
            entries.firstOrNull { it.name == raw } ?: WAITING
    }
}

enum class TriviaCategory(
    val title: String,
    val subtitle: String,
    val emoji: String,
    @DrawableRes val imageRes: Int,
    val startColor: Color,
    val endColor: Color,
) {
    MIX(
        title = "Fiesta Mix",
        subtitle = "Todas las categorías",
        emoji = "🎉",
        imageRes = R.drawable.img_hero_party,
        startColor = CatMixStart,
        endColor = CatMixEnd
    ),
    MUSICA(
        title = "Música",
        subtitle = "Pop, rock y ritmos",
        emoji = "🎵",
        imageRes = R.drawable.img_cat_musica,
        startColor = CatMusicaStart,
        endColor = CatMusicaEnd
    ),
    CULTURA(
        title = "Cultura General",
        subtitle = "Mundo, ciencia e historia",
        emoji = "🌍",
        imageRes = R.drawable.img_cat_cultura,
        startColor = CatCulturaStart,
        endColor = CatCulturaEnd
    ),
    CINE(
        title = "Cine",
        subtitle = "Clásicos, sagas y Óscar",
        emoji = "🎬",
        imageRes = R.drawable.img_cat_cine,
        startColor = CatCineStart,
        endColor = CatCineEnd
    ),
    COMICS(
        title = "Cómics y Dibujos",
        subtitle = "Caricaturas legendarias",
        emoji = "⚡",
        imageRes = R.drawable.img_cat_comics,
        startColor = CatComicsStart,
        endColor = CatComicsEnd
    );

    companion object {
        val playableCategories = listOf(MUSICA, CULTURA, CINE, COMICS)
        fun fromRaw(raw: String): TriviaCategory =
            entries.firstOrNull { it.name == raw } ?: MIX
    }
}

data class TriviaQuestion(
    val id: String,
    val category: TriviaCategory,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val fact: String,
    val badgeEmoji: String = category.emoji
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nickname: String = "Jugador",
    val avatarId: String = "fox",
    val avatarColorId: String = "violet",
    val avatarAccessory: String = "crown",
    val totalScore: Long = 0L,
    val gamesPlayed: Long = 0L,
    val wins: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TriviaRoom(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val roomName: String = "Sala Fiesta",
    val hostId: String = "",
    val status: String = RoomStatus.WAITING.name,
    val category: String = TriviaCategory.MIX.name,
    val questionIds: List<String> = emptyList(),
    val currentIndex: Long = 0L,
    val questionDurationSec: Long = 15L,
    @ServerTimestamp val roundStartedAt: Timestamp? = null,
    val playerCount: Long = 1L,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: RoomStatus get() = RoomStatus.fromRaw(status)
    val categoryEnum: TriviaCategory get() = TriviaCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class RoomPlayer(
    @DocumentId val id: String = "",
    val playerId: String = "",
    val roomCode: String = "",
    val nickname: String = "Jugador",
    val avatarId: String = "fox",
    val avatarColorId: String = "coral",
    val avatarAccessory: String = "none",
    val score: Long = 0L,
    val streak: Long = 0L,
    val correctCount: Long = 0L,
    val lastAnswerIndex: Long = -1L,
    val lastAnsweredRound: Long = -1L,
    val lastPointsEarned: Long = 0L,
    val reactionEmoji: String = "",
    val hostFlag: Boolean = false,
    val readyFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
