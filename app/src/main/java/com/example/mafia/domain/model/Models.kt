package com.example.mafia.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class Role {
    MAFIA, DOCTOR, INVESTIGATOR, CITIZEN
}

@Serializable
enum class GamePhase {
    SETUP, REVEAL, NIGHT, NIGHT_RESULT, DAY, VOTING, GAMEOVER
}

@Serializable
@Parcelize
data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val role: Role = Role.CITIZEN,
    val isAlive: Boolean = true,
    val isActive: Boolean = true
) : Parcelable

@Serializable
@Parcelize
data class GameState(
    val players: List<Player> = emptyList(),
    val phase: GamePhase = GamePhase.SETUP,
    val nightActions: Map<Role, String?> = emptyMap(),
    val investigatorResult: Role? = null,
    val currentPlayerIndex: Int = 0,
    val error: String? = null,
    val winner: Role? = null,
    val lastVictimId: String? = null,
    val isPlayerReady: Boolean = false,
    val mafiaCountToSet: Int = 1,
    val hasDoctor: Boolean = false,
    val hasInvestigator: Boolean = false
) : Parcelable {
    val activePlayers get() = players.filter { it.isActive }
    val alivePlayers get() = activePlayers.filter { it.isAlive }
    val mafiaCount get() = alivePlayers.count { it.role == Role.MAFIA }
    val townCount get() = alivePlayers.count { it.role != Role.MAFIA }
}
