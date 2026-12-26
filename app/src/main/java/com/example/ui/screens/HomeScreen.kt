package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TriviaQuestionBank
import com.example.model.RoomStatus
import com.example.model.TriviaCategory
import com.example.model.TriviaRoom
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.BundledImage
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TriviaAvatar
import com.example.ui.theme.BoomCoral
import com.example.ui.theme.BoomGold
import com.example.ui.theme.BoomLime
import com.example.ui.theme.BoomSky
import com.example.ui.theme.BoomTeal
import com.example.ui.theme.BoomViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    profile: UserProfile,
    myRoomsState: UiState<List<TriviaRoom>>,
    isBusy: Boolean,
    onSaveAvatar: (String, String, String, String) -> Unit,
    onCreateRoom: (roomName: String, category: TriviaCategory, questionCount: Int, durationSec: Int) -> Unit,
    onJoinRoom: (roomCode: String) -> Unit,
    onOpenRoom: (roomCode: String) -> Unit,
    onStartPractice: (TriviaCategory) -> Unit,
    onSignOut: () -> Unit
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var presetCategory by remember { mutableStateOf(TriviaCategory.MIX) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { onSelectTab(0) },
                            icon = { Icon(Icons.Rounded.SportsEsports, contentDescription = "Jugar") },
                            label = { Text("Jugar") },
                            modifier = Modifier.testTag("nav_play")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { onSelectTab(1) },
                            icon = { Icon(Icons.Rounded.Face, contentDescription = "Avatar") },
                            label = { Text("Avatar") },
                            modifier = Modifier.testTag("nav_avatar")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { onSelectTab(2) },
                            icon = { Icon(Icons.Rounded.Groups, contentDescription = "Salas") },
                            label = { Text("Salas") },
                            modifier = Modifier.testTag("nav_rooms")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(16.dp))
                        NavigationRailItem(
                            selected = selectedTab == 0,
                            onClick = { onSelectTab(0) },
                            icon = { Icon(Icons.Rounded.SportsEsports, contentDescription = "Jugar") },
                            label = { Text("Jugar") }
                        )
                        NavigationRailItem(
                            selected = selectedTab == 1,
                            onClick = { onSelectTab(1) },
                            icon = { Icon(Icons.Rounded.Face, contentDescription = "Avatar") },
                            label = { Text("Avatar") }
                        )
                        NavigationRailItem(
                            selected = selectedTab == 2,
                            onClick = { onSelectTab(2) },
                            icon = { Icon(Icons.Rounded.Groups, contentDescription = "Salas") },
                            label = { Text("Salas") }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (selectedTab) {
                        0 -> PlayHubTab(
                            profile = profile,
                            isBusy = isBusy,
                            onEditAvatar = { onSelectTab(1) },
                            onOpenCreateRoom = { cat ->
                                presetCategory = cat
                                showCreateSheet = true
                            },
                            onJoinRoom = onJoinRoom,
                            onStartPractice = onStartPractice,
                            onSignOut = onSignOut
                        )
                        1 -> AvatarStudioScreen(
                            profile = profile,
                            isBusy = isBusy,
                            onSave = onSaveAvatar
                        )
                        2 -> RoomsTab(
                            roomsState = myRoomsState,
                            onOpenRoom = onOpenRoom,
                            onCreateNewRoom = {
                                presetCategory = TriviaCategory.MIX
                                showCreateSheet = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCreateSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            CreateRoomSheetContent(
                initialCategory = presetCategory,
                isBusy = isBusy,
                onConfirm = { name, cat, count, dur ->
                    showCreateSheet = false
                    onCreateRoom(name, cat, count, dur)
                }
            )
        }
    }
}

@Composable
private fun PlayHubTab(
    profile: UserProfile,
    isBusy: Boolean,
    onEditAvatar: () -> Unit,
    onOpenCreateRoom: (TriviaCategory) -> Unit,
    onJoinRoom: (String) -> Unit,
    onStartPractice: (TriviaCategory) -> Unit,
    onSignOut: () -> Unit
) {
    var joinCode by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Player header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onEditAvatar)
                    .padding(4.dp)
            ) {
                TriviaAvatar(
                    avatarId = profile.avatarId,
                    colorId = profile.avatarColorId,
                    accessoryId = profile.avatarAccessory,
                    size = 56.dp,
                    borderWidth = 3.dp
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "¡Hola, ${profile.nickname}!",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatMiniPill("⭐ ${profile.totalScore} pts", BoomGold.copy(alpha = 0.25f))
                        StatMiniPill("🏆 ${profile.wins}", BoomTeal.copy(alpha = 0.22f))
                    }
                }
            }
            IconButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = "Cerrar sesión",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Hero Banner with create room button
        Surface(
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 6.dp,
            color = BoomViolet,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                BundledImage(
                    drawableRes = R.drawable.img_hero_party,
                    contentDescription = "Sala de fiesta TriviaBoom",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xBB1E0B4A),
                                    Color(0xEE1E0B4A)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Juega en Sala en Vivo",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Crea una sala, comparte el código y compite con tus amigos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientActionButton(
                            text = "Crear Sala",
                            onClick = { onOpenCreateRoom(TriviaCategory.MIX) },
                            colors = listOf(BoomCoral, BoomGold),
                            enabled = !isBusy,
                            leadingContent = {
                                Icon(Icons.Rounded.AddCircle, contentDescription = null, tint = Color.White)
                            },
                            modifier = Modifier.testTag("create_room_button")
                        )
                        Button(
                            onClick = { onStartPractice(TriviaCategory.MIX) },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 56.dp)
                                .testTag("practice_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Solo", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Join Room by Code card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.MeetingRoom, contentDescription = null, tint = BoomTeal)
                    Text(
                        text = "Unirse a una sala con código",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { raw ->
                            joinCode = raw.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(8)
                        },
                        placeholder = { Text("Ej: BOOM42") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val pasted = clipboard.getText()?.text.orEmpty()
                                        .uppercase()
                                        .filter { it in 'A'..'Z' || it in '0'..'9' }
                                        .take(8)
                                    if (pasted.isNotEmpty()) joinCode = pasted
                                },
                                modifier = Modifier.testTag("paste_code_button")
                            ) {
                                Icon(
                                    Icons.Rounded.ContentPaste,
                                    contentDescription = "Pegar código",
                                    tint = BoomViolet
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("join_room_code_input")
                    )
                    GradientActionButton(
                        text = "Entrar",
                        onClick = { onJoinRoom(joinCode) },
                        colors = listOf(BoomTeal, BoomSky),
                        enabled = joinCode.length >= 4 && !isBusy,
                        modifier = Modifier.testTag("join_room_button")
                    )
                }
            }
        }

        // Categories grid header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Categorías",
                style = MaterialTheme.typography.titleLarge
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "🔀 ${TriviaQuestionBank.allQuestions.size} aleatorias",
                    style = MaterialTheme.typography.labelMedium,
                    color = BoomViolet,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        TriviaCategory.playableCategories.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { category ->
                    CategoryImageCard(
                        category = category,
                        onCreateRoom = { onOpenCreateRoom(category) },
                        onPlaySolo = { onStartPractice(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CategoryImageCard(
    category: TriviaCategory,
    onCreateRoom: () -> Unit,
    onPlaySolo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val count = TriviaQuestionBank.countFor(category)
    Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 5.dp,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onCreateRoom)
            .testTag("category_card_${category.name.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            BundledImage(
                drawableRes = category.imageRes,
                contentDescription = category.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3.3f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x22170B33),
                                category.startColor.copy(alpha = 0.2f),
                                Color(0xE6170B33)
                            )
                        )
                    )
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xB8170B33),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = "$count preg.",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = BoomGold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${category.emoji} ${category.title}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BoomCoral,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onCreateRoom)
                    ) {
                        Text(
                            text = "Sala",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onPlaySolo)
                    ) {
                        Text(
                            text = "Solo ▶",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniPill(text: String, bg: Color) {
    Surface(shape = RoundedCornerShape(10.dp), color = bg) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun RoomsTab(
    roomsState: UiState<List<TriviaRoom>>,
    onOpenRoom: (String) -> Unit,
    onCreateNewRoom: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "Tus Salas Conectadas",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Vuelve a entrar a una sala activa o revisa el podio",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        when (roomsState) {
            UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BoomViolet)
                }
            }
            is UiState.Error -> {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BoomCoral.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = roomsState.message,
                        color = BoomCoral,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is UiState.Success -> {
                if (roomsState.data.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = BoomGold,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Aún no tienes salas",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Crea una nueva sala y comparte el código para jugar juntos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GradientActionButton(
                            text = "Crear primera sala",
                            onClick = onCreateNewRoom,
                            colors = listOf(BoomViolet, BoomCoral)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(roomsState.data, key = { it.roomCode }) { room ->
                            val cat = room.categoryEnum
                            val (statusLabel, statusColor) = when (room.statusEnum) {
                                RoomStatus.WAITING -> "Esperando" to BoomSky
                                RoomStatus.PLAYING, RoomStatus.REVEAL -> "En vivo" to BoomLime
                                RoomStatus.FINISHED -> "Finalizada" to BoomViolet
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { onOpenRoom(room.roomCode) }
                                    .testTag("room_card_${room.roomCode}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    BundledImage(
                                        drawableRes = cat.imageRes,
                                        contentDescription = cat.title,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = room.roomName,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${cat.emoji} ${cat.title} · Código ${room.roomCode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(shape = RoundedCornerShape(10.dp), color = statusColor.copy(alpha = 0.16f)) {
                                                Text(
                                                    text = statusLabel,
                                                    color = statusColor,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                                Text(
                                                    text = "👥 ${room.playerCount}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateRoomSheetContent(
    initialCategory: TriviaCategory,
    isBusy: Boolean,
    onConfirm: (roomName: String, category: TriviaCategory, questionCount: Int, durationSec: Int) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var roomName by remember { mutableStateOf("Sala ${initialCategory.title}") }
    var questionCount by remember { mutableIntStateOf(8) }
    var durationSec by remember { mutableIntStateOf(15) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BoomCoral)
            Text("Configurar nueva sala", style = MaterialTheme.typography.headlineMedium)
        }

        OutlinedTextField(
            value = roomName,
            onValueChange = { if (it.length <= 40) roomName = it },
            label = { Text("Nombre de la sala") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("create_room_name_input")
        )

        Text("Categoría", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(TriviaCategory.entries) { cat ->
                val isSelected = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .width(128.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (isSelected) 3.dp else 0.dp,
                            color = if (isSelected) BoomViolet else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable {
                            selectedCategory = cat
                            roomName = "Sala ${cat.title}"
                        }
                ) {
                    Box {
                        BundledImage(
                            drawableRes = cat.imageRes,
                            contentDescription = cat.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color(0x991E0B4A))
                        )
                        Text(
                            text = "${cat.emoji}\n${cat.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        )
                    }
                }
            }
        }

        Text("Cantidad de preguntas", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 8, 12).forEach { count ->
                FilterChip(
                    selected = questionCount == count,
                    onClick = { questionCount = count },
                    label = { Text("$count preguntas") }
                )
            }
        }

        Text("Tiempo por pregunta", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(12, 15, 20).forEach { secs ->
                FilterChip(
                    selected = durationSec == secs,
                    onClick = { durationSec = secs },
                    label = { Text("${secs}s") }
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        GradientActionButton(
            text = if (isBusy) "Creando sala..." else "¡Crear y abrir sala!",
            onClick = { onConfirm(roomName, selectedCategory, questionCount, durationSec) },
            colors = listOf(BoomViolet, BoomCoral),
            enabled = !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("confirm_create_room_button")
        )
    }
}
