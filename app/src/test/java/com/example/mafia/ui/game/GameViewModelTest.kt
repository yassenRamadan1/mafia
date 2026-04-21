package com.example.mafia.ui.game

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.example.mafia.domain.model.GamePhase
import com.example.mafia.domain.model.Role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: GameViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = GameViewModel(SavedStateHandle())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `checkWinCondition stops game when Mafia numbers equal Citizen numbers`() = runTest {
        viewModel.state.test {
            // Initial state
            val initialState = awaitItem()
            
            // Setup a state where Mafia equals Citizens
            viewModel.onIntent(GameIntent.AddPlayer) // 1
            viewModel.onIntent(GameIntent.AddPlayer) // 2
            viewModel.onIntent(GameIntent.UpdatePlayerName(initialState.players[0].id, "P1"))
            
            val stateAfterAdds = expectMostRecentItem()
            val p1Id = stateAfterAdds.players[0].id
            val p2Id = stateAfterAdds.players[1].id
            
            viewModel.onIntent(GameIntent.ToggleRole(p1Id, Role.MAFIA))
            viewModel.onIntent(GameIntent.ToggleRole(p2Id, Role.CITIZEN))
            
            // Start game
            viewModel.onIntent(GameIntent.StartGame)
            
            // Manually trigger a phase where checkWinCondition is called (e.g., after a vote)
            viewModel.onIntent(GameIntent.Vote(p2Id))
            
            val finalState = expectMostRecentItem()
            assertEquals(GamePhase.GAMEOVER, finalState.phase)
            assertEquals(Role.MAFIA, finalState.winner)
        }
    }

    @Test
    fun `night resolution with Mafia and Doctor targeting same player results in no death`() = runTest {
        viewModel.state.test {
            val initialState = awaitItem()
            
            // Setup players: 1 Mafia, 1 Doctor, 1 Citizen
            viewModel.onIntent(GameIntent.AddPlayer)
            viewModel.onIntent(GameIntent.AddPlayer)
            viewModel.onIntent(GameIntent.AddPlayer)
            
            val players = expectMostRecentItem().players
            val mId = players[0].id
            val dId = players[1].id
            val cId = players[2].id
            
            viewModel.onIntent(GameIntent.ToggleRole(mId, Role.MAFIA))
            viewModel.onIntent(GameIntent.ToggleRole(dId, Role.DOCTOR))
            viewModel.onIntent(GameIntent.UpdatePlayerName(mId, "M"))
            viewModel.onIntent(GameIntent.UpdatePlayerName(dId, "D"))
            viewModel.onIntent(GameIntent.UpdatePlayerName(cId, "C"))
            
            viewModel.onIntent(GameIntent.StartGame)
            
            // Move to Night Phase
            // Need to pass through Reveal first (3 players)
            viewModel.onIntent(GameIntent.NextPhase) // Reveal P1
            viewModel.onIntent(GameIntent.NextPhase) // Reveal P2
            viewModel.onIntent(GameIntent.NextPhase) // Reveal P3 -> Transitions to Night
            
            val nightState = expectMostRecentItem()
            assertEquals(GamePhase.NIGHT, nightState.phase)
            
            // Night Actions: Both target Citizen
            viewModel.onIntent(GameIntent.NightAction(cId, Role.MAFIA))
            viewModel.onIntent(GameIntent.NightAction(cId, Role.DOCTOR))
            
            // Resolve Night (ViewModel auto-resolves if all act, or manually via NextPhase)
            // In our impl, processNightAction calls resolveNight if all active roles act
            
            val resultState = expectMostRecentItem()
            assertEquals(GamePhase.NIGHT_RESULT, resultState.phase)
            assertNull(resultState.lastVictimId)
            assertTrue(resultState.players.all { it.isAlive })
        }
    }
}
