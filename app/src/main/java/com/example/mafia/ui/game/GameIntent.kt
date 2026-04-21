package com.example.mafia.ui.game

import com.example.mafia.domain.model.Role

sealed interface GameIntent {
    object AddPlayer : GameIntent
    data class RemovePlayer(val id: String) : GameIntent
    data class TogglePlayerActive(val id: String) : GameIntent
    data class UpdatePlayerName(val id: String, val name: String) : GameIntent
    data class UpdateMafiaCount(val count: Int) : GameIntent
    object ToggleDoctor : GameIntent
    object ToggleInvestigator : GameIntent
    data class ToggleRole(val id: String, val role: Role) : GameIntent
    object StartGame : GameIntent
    data class NightAction(val targetId: String, val roleActing: Role) : GameIntent
    data class Vote(val targetId: String) : GameIntent
    object NextPhase : GameIntent
    object StartTurn : GameIntent
    object Reset : GameIntent
}
