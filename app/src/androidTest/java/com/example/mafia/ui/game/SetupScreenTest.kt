package com.example.mafia.ui.game

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.mafia.domain.model.GameState
import com.example.mafia.ui.theme.MafiaTheme
import org.junit.Rule
import org.junit.Test

class SetupScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun setupScreen_emptyNames_showsErrorOnStartGame() {
        var intentSent: GameIntent? = null
        
        // Setup initial state with an empty player
        val state = GameState(error = "Names cannot be blank")

        composeTestRule.setContent {
            MafiaTheme {
                SetupScreen(
                    state = state,
                    onIntent = { intentSent = it }
                )
            }
        }

        // Verify the error text is displayed
        composeTestRule.onNodeWithText("Names cannot be blank").assertIsDisplayed()

        // Find the "Start Game" button (using the localized string or content description if available,
        // but here we know the text from our R.string.start_game is "Start Game" in English)
        // Since we are in a test, we can use a testTag or just the text.
        // Let's assume English locale for the test runner.
        
        composeTestRule.onNodeWithText("Start Game").performClick()
        
        // Verify intent was sent
        assert(intentSent is GameIntent.StartGame)
    }
}
