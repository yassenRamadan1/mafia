# Mafia: The Strategy Game 🕵️‍♂️🌑

A professional-grade, "Pass-and-Play" social deduction game built for Android. Experience the thrill of mystery, deception, and strategy with your friends in a noir-inspired digital board game.

## 🌟 Features

- **Dynamic Role Assignment:** Automatically shuffles and assigns roles (Mafia, Doctor, Investigator, Citizen) for 4-12+ players.
- **Pass-and-Play Optimized:** Integrated "Privacy Guards" ensure that secret roles and night actions stay secret.
- **Noir Aesthetic:** A beautiful, dark-themed UI designed with Jetpack Compose for an immersive experience.
- **Bilingual Support:** Full support for **English** and **Arabic (RTL)** with real-time switching.
- **Smart Game Logic:**
    - **Doctor Protection:** Can save players from Mafia attacks.
    - **Investigator Checks:** Can reveal a player's true identity (with self-investigation protection).
    - **Automatic Win Detection:** The game knows exactly when the Town or Mafia has won.
- **Robust Architecture:** Built with modern Android standards (MVI, Clean Architecture, Kotlin 2.0).

## 🎮 How to Play

1.  **Setup:** Enter player names and choose which special roles (Doctor/Investigator) to include.
2.  **Role Reveal:** Each player secretly views their assigned role.
3.  **Night Phase:**
    - **Mafia:** Choose a victim to eliminate.
    - **Doctor:** Choose a player to protect.
    - **Investigator:** Choose a player to investigate their identity.
4.  **Day Phase:** The town wakes up to hear the results of the night.
5.  **Voting:** Discuss and vote to execute a suspected Mafia member.
6.  **Victory:** Eliminate all Mafia to win as the Town, or outnumber the Town to win as the Mafia!

## 🛠 Tech Stack

- **UI:** Jetpack Compose (Material 3)
- **Language:** Kotlin 2.0
- **Architecture:** MVI (Model-View-Intent)
- **State Management:** ViewModel + StateFlow + SavedStateHandle
- **Navigation:** Jetpack Navigation Compose
- **Build System:** Gradle (Kotlin DSL)

## 🚀 Getting Started

1.  Clone the repository.
2.  Open in **Android Studio Ladybug** or newer.
3.  Sync Gradle and run the `app` module on an emulator or physical device.

---
*Built with ❤️ for social gaming enthusiasts.*
