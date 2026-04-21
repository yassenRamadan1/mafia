# Mafia Game Analysis & Post-Mortem 🕵️‍♂️📈

This document provides a technical deep-dive and analysis of the "Mafia" Android application, covering its architecture, core mechanics, and recent refinements.

## 1. Project Overview & Vision
The application is a high-fidelity digital implementation of the classic social deduction game, "Mafia." It is designed for face-to-face social settings where a single device is passed between players ("Pass-and-Play").

**Key Design Pillars:**
- **Privacy:** Secret roles and actions must never be accidentally leaked.
- **Fairness:** Perfectly randomized role distribution and unbiased mechanics.
- **Atmosphere:** Immersive UI that enhances the tension of the game.

## 2. Technical Architecture: MVI + Clean Architecture
The application uses a strict **MVI (Model-View-Intent)** architecture, which is ideal for state-heavy games like Mafia.

- **Model (`GameState`):** A single, immutable source of truth that captures the entire state of the game (players, phase, current turn, winners, etc.).
- **View (Composables):** Purely reactive UI components that observe the state and trigger intents.
- **Intent (`GameIntent`):** All user actions (e.g., `AddPlayer`, `NightAction`, `Vote`) are modeled as a sealed interface, ensuring predictable state transitions.
- **ViewModel (`GameViewModel`):** Acts as the central brain, processing intents and emitting new states.

## 3. Core Mechanics & Logic

### 🌗 The Night Phase Logic
The night phase handles simultaneous actions from different roles:
- **Mafia Kill:** The Mafia designates a victim.
- **Doctor Heal:** The Doctor chooses a player to protect.
- **Investigator Check:** The Investigator checks if a player is Mafia or not.

**Simultaneous Resolution:**
The game resolves all these actions at the end of the night. If the Doctor's target matches the Mafia's target, the `victimId` is set to `null`, effectively saving the player.

### 🗳️ The Voting System
The day phase features a structured voting system where players can select a suspect. A confirmation bottom sheet prevents accidental votes, and once confirmed, the player is "executed" and the game check for victory conditions.

### 🏆 Win Condition Detection
The game automatically detects victory after every major event (execution or night-kill):
- **Mafia Win:** When the number of Mafia members is equal to or greater than the number of Citizens.
- **Town Win:** When all Mafia members have been eliminated.

## 4. Key Refinements & Fixes

### 🛡️ Investigator Logic (Self-Investigation Protection)
A critical logical error was identified and resolved: the Investigator was previously able to select themselves in the target list. 
**Fix:** The target list for the Investigator now filters out the `currentPlayerId`, ensuring the Investigator can only investigate other players, which aligns with standard game rules and prevents redundant actions.

### 🛠️ Build & Stability Fixes
The project encountered a directory corruption issue in the Gradle build folder. This was successfully resolved by:
1.  Renaming the corrupted `app/build` directory to `app/build_old` to bypass file locks and OS corruption.
2.  Executing a fresh `.\gradlew clean` to rebuild the project environment from scratch.
3.  Ensuring all Kotlin source sets and resources are correctly mapped for the Kotlin 2.0 compiler.

## 5. UI/UX Analysis: "The Noir Experience"
- **Color Palette:** Uses a deep "Slate" and "Blue" palette for the night, with high-contrast "Red" and "Yellow" for critical actions like Mafia kills or the Sun rising.
- **Typography:** Uses extra-bold fonts for impact and clear labels for status indicators.
- **Component Reusability:** The `CoreUI.kt` file centralizes styling for buttons, cards, and players, ensuring a consistent look and feel across the entire app.

## 6. Future Roadmap
- [ ] **Custom Roles:** Adding roles like the "Jester" or "Vigilante."
- [ ] **Player Profiles:** Saving player names for frequent playgroups.
- [ ] **Game History:** A log of past nights and actions to review after the game.
- [ ] **Dynamic Player Counts:** Support for even larger groups with more complex role balancing.

---
*Analysis completed: April 21, 2026*
