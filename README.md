# Minimal Pomodoro 🍅

A minimal, beautifully designed Pomodoro timer application for Android, built with modern Android development practices, Jetpack Compose, and Firebase.

## Features ✨
* **Pomodoro Timer:** Stay focused with the classic 25-minute work / 5-minute break technique.
* **Customizable Settings:** Adjust work and break durations to fit your personal workflow.
* **Firebase Authentication:** Secure login and registration, including seamless Google Sign-In.
* **Cloud Synchronization:** Your statistics and focus sessions are synced across devices via Firebase Firestore.
* **Local Storage:** Works offline! Stores your preferences with DataStore and session history using Room Database.
* **Dark/Light Mode:** Designed with a modern UI using Jetpack Compose that looks great in any theme.
* **Statistics & History:** Track your productivity and see your past focus sessions.

## Tech Stack 🛠️
* **Language:** Kotlin
* **UI Framework:** Jetpack Compose (Material Design 3)
* **Architecture:** MVVM (Model-View-ViewModel)
* **Navigation:** Jetpack Navigation Compose
* **Local Database:** Room
* **Preferences:** Preferences DataStore
* **Backend as a Service:** Firebase (Auth, Firestore)
* **Asynchronous Programming:** Kotlin Coroutines & Flow

## Setup & Installation 🚀
To run this project locally:
1. Clone the repository: `git clone https://github.com/hayalett02/Pomodoro.git`
2. Open the project in Android Studio.
3. Keep in mind that you need to connect your own Firebase project:
   - Create a project on [Firebase Console](https://console.firebase.google.com/).
   - Add an Android App and register it with `com.minimal.pomodoro`.
   - Download the `google-services.json` file and place it inside the `app/` directory.
   - Enable **Email/Password** and **Google Identity** in Firebase Authentication.
   - Set up **Firestore Database** rules.
4. Run the app on an Android emulator or a physical device.

## Screenshots 📸

<p align="center">
  <img src="screenshots/main.jpg" width="200" style="margin: 10px;">
  <img src="screenshots/login.jpg" width="200" style="margin: 10px;">
  <img src="screenshots/settings.jpg" width="200" style="margin: 10px;">
  <img src="screenshots/timebreak.jpg" width="200" style="margin: 10px;">
  <img src="screenshots/stats.jpg" width="200" style="margin: 10px;">
  <img src="screenshots/signup.jpg" width="200" style="margin: 10px;">
</p>

## License 📜
This project is open-source and available under the [MIT License](LICENSE).
