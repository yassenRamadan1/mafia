package com.example.mafia.ui.game

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.stringArrayResource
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

data class CamouflageQuestion(val q: String, val opts: List<String>)

@Composable
fun rememberCamouflageData(): List<CamouflageQuestion> {
    val questions = stringArrayResource(R.array.camouflage_questions)
    
    // We have to access arrays by ID which is tricky in a loop without reflection or manual mapping
    // But since we know the count (8), we can map them
    val allOptions = listOf(
        stringArrayResource(R.array.camouflage_options_0).toList(),
        stringArrayResource(R.array.camouflage_options_1).toList(),
        stringArrayResource(R.array.camouflage_options_2).toList(),
        stringArrayResource(R.array.camouflage_options_3).toList(),
        stringArrayResource(R.array.camouflage_options_4).toList(),
        stringArrayResource(R.array.camouflage_options_5).toList(),
        stringArrayResource(R.array.camouflage_options_6).toList(),
        stringArrayResource(R.array.camouflage_options_7).toList()
    )

    return remember(questions) {
        questions.mapIndexed { index, q ->
            CamouflageQuestion(q, allOptions.getOrElse(index) { emptyList() })
        }
    }
}

@Composable
fun NightPhaseScreen(
    state: GameState,
    onIntent: (GameIntent) -> Unit
) {
    val currentPlayer = state.players.getOrNull(state.currentPlayerIndex) ?: return
    var hasActed by remember(state.currentPlayerIndex) { mutableStateOf(false) }
    val camouflageData = rememberCamouflageData()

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
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Blue300.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.NightsStay,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Blue300
                    )
                }
                
                Text(
                    text = stringResource(R.string.night_city_sleeping),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                MafiaCard(modifier = Modifier.weight(1f, fill = false)) {
                    if (currentPlayer.role == Role.CITIZEN || !currentPlayer.isAlive) {
                        CitizenNightUI(camouflageData, onIntent)
                    } else {
                        ActiveRoleNightUI(
                            state = state,
                            role = currentPlayer.role,
                            hasActed = hasActed,
                            onTargetSelected = { targetId ->
                                onIntent(GameIntent.NightAction(targetId, currentPlayer.role))
                                hasActed = true
                            },
                            onPass = { onIntent(GameIntent.NextPhase) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PassPhoneScreen(playerName: String, onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.PhonelinkRing, 
            contentDescription = null, 
            tint = Blue300, 
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.pass_phone_silently),
            color = Slate400,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = playerName,
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Spacer(modifier = Modifier.height(48.dp))
        MafiaPrimaryButton(
            text = stringResource(R.string.i_am_ready_start, playerName),
            onClick = onStart,
            containerColor = Blue600
        )
    }
}

@Composable
private fun CitizenNightUI(camouflageData: List<CamouflageQuestion>, onIntent: (GameIntent) -> Unit) {
    val dummyQuestion = remember(camouflageData) { camouflageData.randomOrNull() } ?: CamouflageQuestion("", emptyList())
    var selectedOption by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Psychology, contentDescription = null, tint = Blue300)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.camouflage_task),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        Text(
            text = stringResource(R.string.camouflage_desc),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = Slate400,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Slate800,
            shape = RoundedCornerShape(MafiaTheme.shapes.medium),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dummyQuestion.q,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Blue300,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dummyQuestion.opts.forEachIndexed { index, opt ->
                        val isSelected = selectedOption == index
                        
                        Surface(
                            onClick = { selectedOption = index },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(MafiaTheme.shapes.medium),
                            color = if (isSelected) Blue600 else Slate900,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Blue400 else Slate700)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    opt, 
                                    fontWeight = FontWeight.Bold, 
                                    color = if (isSelected) Color.White else Slate100
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        MafiaPrimaryButton(
            text = stringResource(R.string.confirm_camouflage),
            enabled = selectedOption != null,
            onClick = { onIntent(GameIntent.NextPhase) },
            containerColor = Blue600
        )
    }
}

@Composable
private fun ActiveRoleNightUI(
    state: GameState,
    role: Role,
    hasActed: Boolean,
    onTargetSelected: (String) -> Unit,
    onPass: () -> Unit
) {
    val roleColor = when (role) {
        Role.MAFIA -> Red400
        Role.DOCTOR -> Green400
        Role.INVESTIGATOR -> Blue300
        else -> Slate100
    }
    
    val roleIcon = when (role) {
        Role.MAFIA -> Icons.Default.Warning
        Role.DOCTOR -> Icons.Default.Healing
        Role.INVESTIGATOR -> Icons.Default.Search
        else -> Icons.Default.Person
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        val prompt = when (role) {
            Role.MAFIA -> stringResource(R.string.mafia_prompt)
            Role.DOCTOR -> stringResource(R.string.doctor_prompt)
            Role.INVESTIGATOR -> stringResource(R.string.investigator_prompt)
            else -> ""
        }

        Text(
            text = prompt,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = roleColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
        )
        
        if (!hasActed) {
            val currentId = state.players.getOrNull(state.currentPlayerIndex)?.id
            val targets = when (role) {
                Role.MAFIA -> state.alivePlayers.filter { it.role != Role.MAFIA }
                Role.INVESTIGATOR -> state.alivePlayers.filter { it.id != currentId }
                else -> state.alivePlayers
            }

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false), 
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(targets, key = { it.id }) { player ->
                    MafiaPlayerCard(
                        playerName = player.name,
                        isAlive = player.isAlive,
                        icon = roleIcon,
                        onClick = { onTargetSelected(player.id) }
                    )
                }
            }
            
            if (role != Role.MAFIA) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onPass,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(MafiaTheme.shapes.medium),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate600)
                ) {
                    Text(stringResource(R.string.pass_ability), color = Slate400, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(
                modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (role == Role.INVESTIGATOR && state.investigatorResult != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Slate800,
                        shape = RoundedCornerShape(MafiaTheme.shapes.large),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Blue400, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.investigation_result_secret),
                                style = MaterialTheme.typography.labelLarge,
                                color = Slate400,
                                fontWeight = FontWeight.Bold
                            )
                            
                            val isMafia = state.investigatorResult == Role.MAFIA
                            Text(
                                text = if (isMafia) stringResource(R.string.is_mafia_traitor) else stringResource(R.string.is_innocent_citizen),
                                style = MaterialTheme.typography.displaySmall,
                                color = if (isMafia) Red500 else Green400,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                } else {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Green500, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.action_confirmed_success),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                
                Spacer(modifier = Modifier.height(48.dp))
                
                MafiaPrimaryButton(
                    text = stringResource(R.string.hide_result_and_pass),
                    onClick = onPass,
                    containerColor = Slate700
                )
            }
        }
    }
}
