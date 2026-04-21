# Mafia Game - Technical Analysis & Documentation

## 1. Project Overview
The "Mafia" app is a professional-grade social deduction game built for Android using **Jetpack Compose**. It is designed for "Pass-and-Play" sessions, supporting 4 to 12+ players with high emphasis on privacy, randomization, and a noir-inspired aesthetic.

## 2. Architecture: MVI (Unidirectional Data Flow)
The application follows a strict **MVI (Model-View-Intent)** pattern to ensure predictable state transitions and ease of testing.

- **Model (`GameState`):** A single, immutable source of truth containing the player list, current phase, turn index, and win/loss status.
- **View (Composables):** Stateless UI components that observe the `StateFlow` from the ViewModel and display data.
- **Intent (`GameIntent`):** A sealed interface representing every possible user action (e.g., `AddPlayer`, `StartGame`, `NightAction`).

## 3. Core Game Logic
### Finite State Machine (FSM)
The game loop is managed by a central state machine in the `GameViewModel`:
1.  **SETUP:** Add players and assign roles.
2.  **REVEAL:** Turn-based secret role disclosure.
3.  **NIGHT:** Secret actions (Mafia kill, Doctor protect, Investigator check).
4.  **DAY SUMMARY:** Anonymous announcement of night results.
5.  **VOTING:** Discussion and execution of a suspected Mafia member.
6.  **GAMEOVER:** Automatic victory detection.

### Key Logic Features:
- **Automatic Randomization:** Roles are shuffled and assigned automatically upon starting the game to ensure no two matches are identical.
- **Anonymous Killings:** To increase difficulty, Mafia players target generic "Player X" labels rather than names, preventing real-life bias.
- **Protection Logic:** If the Doctor and Mafia target the same player, the death is prevented (`victimId` becomes `null`).
- **Mutual Elimination:** The game resolves all actions simultaneously. An Investigator can see a result even if they are killed in the same night.

## 4. UI & UX Design
### "Blood & Shadows" Theme
- **Palette:** Deep Crimson (`#8B0000`), Shadow Black (`#0A0A0A`), and Ghost White.
- **Typography:** Serif headlines for a dramatic, cinematic feel.
- **Edge-to-Edge:** Full utilization of screen real estate with content flowing behind system bars.

### Turn Privacy (Pass-the-Phone)
To prevent accidental information leaks, the app includes a mandatory **Privacy Guard**:
- Between every turn, a "Pass the phone to [Name]" screen appears.
- Private data is only revealed after the user clicks "I am ready."
- This is synchronized with the ViewModel's `isPlayerReady` state.

## 5. Localization (Bilingual)
The app features full **English** and **Arabic (RTL)** support.
- **Dynamic Switching:** Users can toggle language at runtime via the `LanguageToggle` component.
- **AppCompat Integration:** Uses `AppCompatDelegate` and `localeConfig` to ensure system-level locale changes without activity recreation issues.

## 6. Performance Optimizations
- **Recomposition Control:** Uses stable keys in `LazyColumn` and `rememberSaveable` for transient UI states.
- **State Hoisting:** Logic is kept out of Composables, allowing the UI to remain purely reactive.
- **Parcelize:** The entire game state is `Parcelable`, integrated with `SavedStateHandle` to survive background process death.

## 7. Technical Stack
- **Language:** Kotlin 2.0
- **UI:** Jetpack Compose (Material 3)
- **Navigation:** Navigation Compose (Phase-based routing)
- **Splash:** AndroidX Splash Screen API
- **Persistence:** SavedStateHandle
- **Testing:** JUnit 5, Turbine, Coroutines Test
