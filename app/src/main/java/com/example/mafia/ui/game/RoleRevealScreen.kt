package com.example.mafia.ui.game

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mafia.R
import com.example.mafia.domain.model.GameState
import com.example.mafia.domain.model.Role
import com.example.mafia.ui.components.*
import com.example.mafia.ui.theme.*

@Composable
fun RoleRevealScreen(
    state: GameState,
    onIntent: (GameIntent) -> Unit
) {
    val currentPlayer = state.players.getOrNull(state.currentPlayerIndex) ?: return
    var isRevealed by remember(currentPlayer.id) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Slate950, Slate900)
                )
            )
    ) {
        if (!state.isPlayerReady) {
            PassPhoneScreen(playerName = currentPlayer.name) {
                onIntent(GameIntent.StartTurn)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                MafiaCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!isRevealed) {
                            Icon(
                                Icons.Default.Lock, 
                                contentDescription = null, 
                                tint = MaterialTheme.colorScheme.primary, 
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = stringResource(R.string.hello_label),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = currentPlayer.name,
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
                            )

                            MafiaPrimaryButton(
                                text = stringResource(R.string.reveal_secret_identity),
                                onClick = { isRevealed = true },
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            val roleColor = when (currentPlayer.role) {
                                Role.MAFIA -> Red500
                                Role.DOCTOR -> Green400
                                Role.INVESTIGATOR -> Blue400
                                Role.CITIZEN -> Slate400
                            }
                            
                            val roleIcon = when (currentPlayer.role) {
                                Role.MAFIA -> Icons.Default.Warning
                                Role.DOCTOR -> Icons.Default.Healing
                                Role.INVESTIGATOR -> Icons.Default.Search
                                Role.CITIZEN -> Icons.Default.Person
                            }

                            val label = when (currentPlayer.role) {
                                Role.MAFIA -> stringResource(R.string.you_are_mafia)
                                Role.DOCTOR -> stringResource(R.string.you_are_doctor)
                                Role.INVESTIGATOR -> stringResource(R.string.you_are_investigator)
                                Role.CITIZEN -> stringResource(R.string.you_are_citizen)
                            }

                            val desc = when (currentPlayer.role) {
                                Role.MAFIA -> stringResource(R.string.mafia_goal)
                                Role.DOCTOR -> stringResource(R.string.doctor_goal)
                                Role.INVESTIGATOR -> stringResource(R.string.investigator_goal)
                                Role.CITIZEN -> stringResource(R.string.citizen_goal)
                            }

                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .background(roleColor.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = roleIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = roleColor
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Text(
                                text = label,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                            
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 12.dp)
                            )

                            if (currentPlayer.role == Role.MAFIA) {
                                val teammates = state.players.filter { it.role == Role.MAFIA && it.id != currentPlayer.id }
                                if (teammates.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Surface(
                                        color = Red900Alpha50,
                                        shape = RoundedCornerShape(MafiaTheme.shapes.medium),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Red500.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(stringResource(R.string.mafia_teammates), color = Red200, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                teammates.joinToString(", ") { it.name }, 
                                                color = Color.White, 
                                                fontWeight = FontWeight.Black, 
                                                style = MaterialTheme.typography.titleMedium,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(40.dp))

                            MafiaPrimaryButton(
                                text = stringResource(R.string.understood_hide_pass),
                                onClick = { 
                                    isRevealed = false
                                    onIntent(GameIntent.NextPhase) 
                                },
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
