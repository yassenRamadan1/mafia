package com.example.mafia.ui.game

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mafia.R
import com.example.mafia.domain.model.GameState
import com.example.mafia.domain.model.Role
import com.example.mafia.ui.components.*
import com.example.mafia.ui.theme.*

@Composable
fun SetupScreen(
    state: GameState,
    onIntent: (GameIntent) -> Unit
) {
    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .navigationBarsPadding()
            ) {
                if (state.error != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(MafiaTheme.shapes.medium),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = state.error,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                MafiaPrimaryButton(
                    text = stringResource(R.string.start_game),
                    onClick = { onIntent(GameIntent.StartGame) },
                    containerColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 32.dp, bottom = 32.dp)
        ) {
            item {
                MafiaTitleText(title = stringResource(R.string.game_title))
                Text(
                    text = stringResource(R.string.game_subtitle),
                    modifier = Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(
                        Icons.Default.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.player_list),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            itemsIndexed(
                items = state.players,
                key = { _, player -> player.id }
            ) { index, player ->
                PlayerInputItem(
                    name = player.name,
                    index = index,
                    isActive = player.isActive,
                    isLast = index == state.players.size - 1,
                    onNameChange = { newName ->
                        onIntent(GameIntent.UpdatePlayerName(player.id, newName))
                    },
                    onRemove = {
                        onIntent(GameIntent.RemovePlayer(player.id))
                    },
                    onToggleActive = {
                        onIntent(GameIntent.TogglePlayerActive(player.id))
                    },
                    onAdd = {
                        onIntent(GameIntent.AddPlayer)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            item {
                OutlinedButton(
                    onClick = { onIntent(GameIntent.AddPlayer) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(MafiaTheme.shapes.medium),
                    border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.add_new_player), fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                MafiaCard {
                    Text(
                        text = stringResource(R.string.role_settings),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    RoleSettings(state, onIntent)
                }
                Spacer(modifier = Modifier.height(24.dp))
                LanguageToggle()
            }
        }
    }
}

@Composable
fun PlayerInputItem(
    name: String,
    index: Int,
    isActive: Boolean,
    isLast: Boolean,
    onNameChange: (String) -> Unit,
    onRemove: () -> Unit,
    onToggleActive: () -> Unit,
    onAdd: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(
            onClick = onToggleActive,
            modifier = Modifier
                .size(48.dp)
                .background(
                    if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                    CircleShape
                )
        ) {
            Icon(
                if (isActive) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Toggle Active",
                tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            )
        }

        TextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text(stringResource(R.string.player_name_hint, index + 1)) },
            modifier = Modifier
                .weight(1f)
                .height(60.dp)
                .clip(RoundedCornerShape(MafiaTheme.shapes.medium))
                .border(
                    1.dp, 
                    if (isActive) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), 
                    RoundedCornerShape(MafiaTheme.shapes.medium)
                ),
            singleLine = true,
            enabled = isActive,
            shape = RoundedCornerShape(MafiaTheme.shapes.medium),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            keyboardOptions = KeyboardOptions(
                imeAction = if (isLast) ImeAction.Done else ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onDone = { if (isLast) onAdd() }
            )
        )
        
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f), CircleShape)
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun RoleSettings(
    state: GameState,
    onIntent: (GameIntent) -> Unit
) {
    val activePlayersCount = state.activePlayers.size

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Mafia Count
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(stringResource(R.string.mafia_count), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.mafia_count_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(32.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(32.dp))
                    .padding(4.dp)
            ) {
                IconButton(
                    onClick = { 
                        if (state.mafiaCountToSet > 1) {
                            onIntent(GameIntent.UpdateMafiaCount(state.mafiaCountToSet - 1))
                        }
                    },
                    enabled = state.mafiaCountToSet > 1,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = null)
                }
                
                Text(
                    state.mafiaCountToSet.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                
                IconButton(
                    onClick = { 
                        if (state.mafiaCountToSet < activePlayersCount / 2) {
                            onIntent(GameIntent.UpdateMafiaCount(state.mafiaCountToSet + 1))
                        }
                    },
                    enabled = state.mafiaCountToSet < activePlayersCount / 2,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }
        }

        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        MafiaRoleToggle(
            label = stringResource(R.string.doctor),
            checked = state.hasDoctor,
            onCheckedChange = { onIntent(GameIntent.ToggleDoctor) }
        )

        MafiaRoleToggle(
            label = stringResource(R.string.investigator),
            checked = state.hasInvestigator,
            onCheckedChange = { onIntent(GameIntent.ToggleInvestigator) }
        )
    }
}
