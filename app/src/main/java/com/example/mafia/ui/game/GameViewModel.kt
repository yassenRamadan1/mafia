package com.example.mafia.ui.game

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import com.example.mafia.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class GameViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private companion object {
        const val STATE_KEY = "game_state"
        const val PREFS_NAME = "mafia_prefs"
        const val LAST_PLAYERS_KEY = "last_players"
        const val MAFIA_COUNT_KEY = "mafia_count"
        const val HAS_DOCTOR_KEY = "has_doctor"
        const val HAS_INVESTIGATOR_KEY = "has_investigator"
    }

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private fun loadInitialState(): GameState {
        val savedState = savedStateHandle.get<GameState>(STATE_KEY)
        if (savedState != null) return savedState

        val playersJson = prefs.getString(LAST_PLAYERS_KEY, null)
        val initialPlayers = if (playersJson != null) {
            try {
                Json.decodeFromString<List<Player>>(playersJson).map { 
                    it.copy(isAlive = true, role = Role.CITIZEN) 
                }
            } catch (e: Exception) {
                listOf(Player(), Player(), Player(), Player())
            }
        } else {
            listOf(Player(), Player(), Player(), Player())
        }

        return GameState(
            players = initialPlayers,
            mafiaCountToSet = prefs.getInt(MAFIA_COUNT_KEY, 1),
            hasDoctor = prefs.getBoolean(HAS_DOCTOR_KEY, false),
            hasInvestigator = prefs.getBoolean(HAS_INVESTIGATOR_KEY, false)
        )
    }

    private fun saveSetupToPrefs(state: GameState) {
        prefs.edit().apply {
            putString(LAST_PLAYERS_KEY, Json.encodeToString(state.players))
            putInt(MAFIA_COUNT_KEY, state.mafiaCountToSet)
            putBoolean(HAS_DOCTOR_KEY, state.hasDoctor)
            putBoolean(HAS_INVESTIGATOR_KEY, state.hasInvestigator)
            apply()
        }
    }

    fun onIntent(intent: GameIntent) {
        _state.update { currentState ->
            val newState = when (intent) {
                is GameIntent.AddPlayer -> addPlayer(currentState)
                is GameIntent.RemovePlayer -> removePlayer(currentState, intent.id)
                is GameIntent.TogglePlayerActive -> togglePlayerActive(currentState, intent.id)
                is GameIntent.UpdatePlayerName -> updatePlayerName(currentState, intent.id, intent.name)
                is GameIntent.UpdateMafiaCount -> currentState.copy(mafiaCountToSet = intent.count)
                is GameIntent.ToggleDoctor -> currentState.copy(hasDoctor = !currentState.hasDoctor)
                is GameIntent.ToggleInvestigator -> currentState.copy(hasInvestigator = !currentState.hasInvestigator)
                is GameIntent.ToggleRole -> toggleRole(currentState, intent.id, intent.role)
                is GameIntent.StartGame -> startGame(currentState)
                is GameIntent.NightAction -> processNightAction(currentState, intent.roleActing, intent.targetId)
                is GameIntent.Vote -> processVote(currentState, intent.targetId)
                is GameIntent.NextPhase -> proceedToNextPhase(currentState)
                is GameIntent.StartTurn -> currentState.copy(isPlayerReady = true)
                is GameIntent.Reset -> resetGame(currentState)
            }
            savedStateHandle[STATE_KEY] = newState
            if (newState.phase == GamePhase.SETUP) {
                saveSetupToPrefs(newState)
            }
            newState
        }
    }

    private fun resetGame(state: GameState): GameState {
        return GameState(
            players = state.players.map { it.copy(isAlive = true, role = Role.CITIZEN) },
            mafiaCountToSet = state.mafiaCountToSet,
            hasDoctor = state.hasDoctor,
            hasInvestigator = state.hasInvestigator
        )
    }

    private fun addPlayer(state: GameState): GameState {
        return state.copy(players = state.players + Player(), error = null)
    }

    private fun removePlayer(state: GameState, id: String): GameState {
        if (state.players.size <= 4) return state.copy(error = "Need at least 4 players")
        return state.copy(players = state.players.filter { it.id != id }, error = null)
    }

    private fun togglePlayerActive(state: GameState, id: String): GameState {
        return state.copy(players = state.players.map { 
            if (it.id == id) it.copy(isActive = !it.isActive) else it 
        })
    }

    private fun updatePlayerName(state: GameState, id: String, name: String): GameState {
        return state.copy(players = state.players.map { 
            if (it.id == id) it.copy(name = name) else it 
        }, error = null)
    }

    private fun toggleRole(state: GameState, id: String, role: Role): GameState {
        return state.copy(players = state.players.map { 
            if (it.id == id) it.copy(role = role) else it 
        })
    }

    private fun startGame(state: GameState): GameState {
        val activePlayers = state.activePlayers
        if (activePlayers.size < 4) {
            return state.copy(error = "Need at least 4 active players")
        }
        if (activePlayers.any { it.name.isBlank() }) {
            return state.copy(error = "Active player names cannot be blank")
        }
        
        if (state.mafiaCountToSet >= activePlayers.size / 2) {
             return state.copy(error = "Too many Mafia")
        }

        // Randomize Roles
        val roles = mutableListOf<Role>()
        repeat(state.mafiaCountToSet) { roles.add(Role.MAFIA) }
        if (state.hasDoctor) roles.add(Role.DOCTOR)
        if (state.hasInvestigator) roles.add(Role.INVESTIGATOR)
        while (roles.size < activePlayers.size) {
            roles.add(Role.CITIZEN)
        }
        roles.shuffle()

        val randomizedPlayers = state.players.map { player ->
            if (player.isActive) {
                val role = roles.removeAt(0)
                player.copy(role = role, isAlive = true)
            } else {
                player.copy(isAlive = false) // Inactive players are "dead" for game logic
            }
        }
        
        return state.copy(
            players = randomizedPlayers,
            phase = GamePhase.REVEAL, 
            error = null, 
            isPlayerReady = false,
            currentPlayerIndex = findNextActiveIndex(state.copy(players = randomizedPlayers), -1)
        )
    }

    private fun proceedToNextPhase(state: GameState): GameState {
        return when (state.phase) {
            GamePhase.REVEAL -> {
                val nextIndex = findNextActiveIndex(state, state.currentPlayerIndex)
                if (nextIndex != -1) {
                    state.copy(currentPlayerIndex = nextIndex, isPlayerReady = false)
                } else {
                    state.copy(phase = GamePhase.NIGHT, currentPlayerIndex = findNextActiveIndex(state, -1), isPlayerReady = false)
                }
            }
            GamePhase.NIGHT -> {
                val nextIndex = findNextActiveIndex(state, state.currentPlayerIndex)
                if (nextIndex != -1) {
                    state.copy(currentPlayerIndex = nextIndex, isPlayerReady = false, investigatorResult = null)
                } else {
                    resolveNight(state.copy(isPlayerReady = false, investigatorResult = null))
                }
            }
            GamePhase.NIGHT_RESULT -> checkWinCondition(state.copy(phase = GamePhase.VOTING, currentPlayerIndex = 0, isPlayerReady = true))
            GamePhase.VOTING -> state.copy(phase = GamePhase.NIGHT, currentPlayerIndex = findNextActiveIndex(state, -1), lastVictimId = null, isPlayerReady = false)
            else -> state
        }
    }

    private fun findNextActiveIndex(state: GameState, currentIndex: Int): Int {
        for (i in (currentIndex + 1) until state.players.size) {
            // Must be active AND alive (for night actions and reveal)
            // For reveal, dead players are just inactive ones.
            if (state.players[i].isActive && state.players[i].isAlive) return i
        }
        return -1
    }

    private fun processNightAction(state: GameState, role: Role, targetId: String): GameState {
        val newActions = state.nightActions + (role to targetId)
        
        val investigatorResult = if (role == Role.INVESTIGATOR) {
            state.players.find { it.id == targetId }?.role
        } else state.investigatorResult

        return state.copy(
            nightActions = newActions,
            investigatorResult = investigatorResult
        )
    }

    private fun resolveNight(state: GameState): GameState {
        val killedId = state.nightActions[Role.MAFIA]
        val savedId = state.nightActions[Role.DOCTOR]
        
        val victimId = if (killedId != null && killedId != savedId) killedId else null
        val players = state.players.map { 
            if (it.id == victimId) it.copy(isAlive = false) else it 
        }

        return checkWinCondition(state.copy(
            players = players,
            phase = GamePhase.NIGHT_RESULT,
            nightActions = emptyMap(),
            lastVictimId = victimId
        ))
    }

    private fun processVote(state: GameState, targetId: String): GameState {
        val players = state.players.map { 
            if (it.id == targetId) it.copy(isAlive = false) else it 
        }
        return checkWinCondition(state.copy(players = players, phase = GamePhase.NIGHT, lastVictimId = null, isPlayerReady = false, currentPlayerIndex = findNextActiveIndex(state, -1)))
    }

    private fun checkWinCondition(state: GameState): GameState {
        val mafiaCount = state.mafiaCount
        val townCount = state.townCount
        
        return when {
            mafiaCount == 0 -> state.copy(phase = GamePhase.GAMEOVER, winner = Role.CITIZEN)
            mafiaCount >= townCount -> state.copy(phase = GamePhase.GAMEOVER, winner = Role.MAFIA)
            else -> state
        }
    }
}
