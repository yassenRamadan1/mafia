package com.example.mafia.ui.game

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mafia.R
import com.example.mafia.domain.model.GameState
import com.example.mafia.domain.model.Role
import com.example.mafia.ui.components.*
import com.example.mafia.ui.theme.*

@Composable
fun GameOverScreen(
    state: GameState,
    onIntent: (GameIntent) -> Unit
) {
    val isMafiaWin = state.winner == Role.MAFIA
    val winColor = if (isMafiaWin) Red500 else Blue400

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Slate950, Slate900)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(64.dp))
            
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(winColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isMafiaWin) Icons.Default.MoodBad else Icons.Default.EmojiEvents,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = winColor
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = if (isMafiaWin) stringResource(R.string.city_fell) else stringResource(R.string.city_liberated),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = if (isMafiaWin) stringResource(R.string.mafia_tightened_grip) else stringResource(R.string.citizens_won_traitors),
                style = MaterialTheme.typography.titleLarge,
                color = winColor,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            MafiaCard(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = stringResource(R.string.reveal_final_roles),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
                
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.players) { player ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(MafiaTheme.shapes.medium),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = player.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (player.isAlive) null else TextDecoration.LineThrough,
                                        color = if (player.isAlive) MaterialTheme.colorScheme.onSurface 
                                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                    if (!player.isAlive) {
                                        Text(
                                            text = stringResource(R.string.executed_label),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                
                                val (labelRes, color) = when(player.role) {
                                    Role.MAFIA -> R.string.mafia to Red400
                                    Role.DOCTOR -> R.string.doctor to Green400
                                    Role.INVESTIGATOR -> R.string.investigator to Blue400
                                    Role.CITIZEN -> R.string.citizen to Slate400
                                }
                                
                                Surface(
                                    color = color.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = stringResource(labelRes),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Black,
                                        color = color
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            MafiaPrimaryButton(
                text = stringResource(R.string.return_to_start_play),
                onClick = { onIntent(GameIntent.Reset) },
                containerColor = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
