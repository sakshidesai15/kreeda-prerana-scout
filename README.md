# Kreeda-Prerana Scout

A grassroots sports talent tracking app built to help rural schools record athlete performance, compare trial results, and surface progress insights in one place.

## Problem Statement
Schools and local sports programs often rely on manual record-keeping for athlete trials, stopwatch timings, and performance comparisons. That makes it harder to track progress consistently, rank athletes fairly, and share reports with coaches or parents. This app centralizes athlete data, timings, and insights in a structured digital workflow.

## Features
- Athlete registration and profile management
- Precision stopwatch for recording trial timings
- Batch entry for multiple student trial results
- Rank-based leaderboards with badge tracking
- Performance graphs for comparing progress over time
- AI-powered performance insights using Gemini
- PDF export for athlete reports
- Firebase-backed authentication and sync support

## Tech Stack
- Kotlin
- Jetpack Compose
- MVVM architecture
- Room database
- Firebase Authentication
- Cloud Firestore
- Gemini Generative AI SDK
- MPAndroidChart

## Installation Steps
1. Clone the repository.
2. Open the project in Android Studio.
3. Wait for Gradle sync to finish.
4. Add your Gemini API key where required in the app configuration.
5. Ensure Firebase configuration is present in `app/google-services.json`.
6. Run the app on an emulator or physical Android device.

## Usage Instructions
1. Open the app and navigate to the athlete management screens.
2. Add athletes and record trial results with the stopwatch.
3. Review rankings and performance charts from the dashboard screens.
4. Generate AI insights for a deeper analysis of athlete performance.
5. Export reports as PDF when needed.

## Notes
- Keep `local.properties`, build outputs, and IDE files out of version control.
- The repository is configured to stay clean for public sharing.
