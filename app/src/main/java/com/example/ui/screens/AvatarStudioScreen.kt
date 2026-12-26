package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.UserProfile
import com.example.ui.components.AvatarCatalog
import com.example.ui.components.GradientActionButton
import com.example.ui.components.TriviaAvatar
import com.example.ui.theme.BoomCoral
import com.example.ui.theme.BoomGold
import com.example.ui.theme.BoomTeal
import com.example.ui.theme.BoomViolet

@Composable
fun AvatarStudioScreen(
    profile: UserProfile,
    isBusy: Boolean,
    onSave: (nickname: String, avatarId: String, colorId: String, accessory: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var nickname by remember { mutableStateOf(profile.nickname) }
    var selectedAvatar by remember { mutableStateOf(profile.avatarId) }
    var selectedColor by remember { mutableStateOf(profile.avatarColorId) }
    var selectedAccessory by remember { mutableStateOf(profile.avatarAccessory) }

    LaunchedEffect(profile.userId, profile.updatedAt) {
        if (profile.nickname.isNotBlank()) nickname = profile.nickname
        selectedAvatar = profile.avatarId
        selectedColor = profile.avatarColorId
        selectedAccessory = profile.avatarAccessory
    }

    val activePalette = AvatarCatalog.paletteFor(selectedColor)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .widthIn(max = 640.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Big playful preview stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(activePalette.start, activePalette.end, BoomViolet)
                    )
                )
                .padding(vertical = 24.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TriviaAvatar(
                    avatarId = selectedAvatar,
                    colorId = selectedColor,
                    accessoryId = selectedAccessory,
                    size = 132.dp,
                    animateBounce = true,
                    borderWidth = 5.dp
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = nickname.ifBlank { "Tu Apodo" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = AvatarCatalog.characterLabel(selectedAvatar),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Nickname card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Tu apodo en la sala",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { if (it.length <= 24) nickname = it },
                    singleLine = true,
                    placeholder = { Text("Ej: EstrellaPop") },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = BoomViolet) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BoomViolet,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("avatar_nickname_input")
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Character selector (12 colorful avatars in 3 rows of 4)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BoomCoral)
                    Text(
                        text = "Elige tu personaje (${AvatarCatalog.characters.size} estilos)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(Modifier.height(12.dp))
                AvatarCatalog.characters.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowItems.forEach { character ->
                            val isSelected = character.id == selectedAvatar
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent
                                    )
                                    .clickable { selectedAvatar = character.id }
                                    .padding(vertical = 8.dp, horizontal = 2.dp)
                                    .testTag("avatar_char_${character.id}")
                            ) {
                                TriviaAvatar(
                                    avatarId = character.id,
                                    colorId = selectedColor,
                                    accessoryId = if (isSelected) selectedAccessory else "none",
                                    size = 56.dp,
                                    borderColor = if (isSelected) BoomViolet else Color.White,
                                    borderWidth = if (isSelected) 3.dp else 2.dp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = character.label.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    color = if (isSelected) BoomViolet else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Color palette picker
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Fondo y energía",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(AvatarCatalog.palettes) { palette ->
                        val isSelected = palette.id == selectedColor
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(palette.start, palette.end)))
                                .border(
                                    width = if (isSelected) 4.dp else 2.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = palette.id }
                                .testTag("avatar_color_${palette.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Color seleccionado",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Accessory picker
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Accesorio divertido",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(12.dp))
                AvatarCatalog.accessories.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { acc ->
                            val isSelected = acc.id == selectedAccessory
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) BoomGold.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 0.dp,
                                        color = if (isSelected) BoomGold else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { selectedAccessory = acc.id }
                                    .testTag("avatar_acc_${acc.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Text(text = acc.badge, fontSize = 22.sp)
                                    Text(
                                        text = acc.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        GradientActionButton(
            text = if (isBusy) "Guardando..." else "Guardar mi Avatar",
            onClick = {
                onSave(nickname.ifBlank { "Jugador" }, selectedAvatar, selectedColor, selectedAccessory)
            },
            colors = listOf(BoomTeal, BoomViolet),
            enabled = !isBusy && nickname.trim().isNotEmpty(),
            leadingContent = {
                Icon(Icons.Rounded.Save, contentDescription = null, tint = Color.White)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_avatar_button")
        )

        Spacer(Modifier.height(24.dp))
    }
}
