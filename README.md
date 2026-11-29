# WhoAreYou — Android starter (upload-ready candidate)

A Kotlin + Jetpack Compose Android project for the WhoAreYou personality-quiz app.

## What is included

- Dark, playful Compose UI with Home, Discover, Quiz, Result and Profile flows
- Five starter quiz themes and a four-question answer flow
- XP presentation and local demo result generation
- Google sign-in flow wired to Firebase Authentication APIs
- Conditional Google Services Gradle plugin: the project can sync before you add your own Firebase file
- GitHub Actions workflow that builds a debug APK and uploads it as a workflow artifact

## Open and build

1. Extract this ZIP.
2. Open the `WhoAreYou` folder in Android Studio (JDK 17; Android SDK Platform 35).
3. Allow Gradle sync. If Android Studio asks to create/update Gradle wrapper files, accept its recommendation.
4. Run the `app` configuration on an emulator or Android phone.
5. To build locally: run `gradle assembleDebug` from this folder, or use **Build → Build APK(s)** in Android Studio.

The repository workflow `.github/workflows/android-build.yml` builds a debug APK on pushes, pull requests and manual runs. After a successful run, download the `whoareyou-debug-apk` artifact from the GitHub Actions run.

## Enable Google sign-in (requires your own Firebase project)

1. Create a Firebase project.
2. Add an Android app with package name `com.whoareyou.app`.
3. Add the SHA-1 and SHA-256 fingerprints for the signing key you will use.
4. In Firebase Authentication, enable the Google provider.
5. Download `google-services.json` and put it in `app/google-services.json`.
6. Copy the **Web client ID** from your Firebase/Google Cloud OAuth setup into `app/src/main/res/values/strings.xml`, replacing the empty `default_web_client_id` value.
7. Re-sync and rebuild.

Do not upload private service-account keys, signing keys, or passwords to a public repository. The app's Firebase sign-in cannot succeed until your own Firebase configuration is added.

## Current scope and honest limitations

This is a functional UI starter, not a production release. Quiz content is local demo content; results are playful labels and are not validated psychological assessments. XP currently lives in memory and resets when the app process is restarted. The app does not yet have a cloud database, persistent profile/history, premium billing, ads, remote quiz management, privacy-policy flow, or release signing.

Before publishing, complete device testing, accessibility checks, data-safety/privacy disclosures, store assets, persistence, backend security rules, and Google Play billing/ad policy work. Personality quizzes should not be marketed as clinical or diagnostic tests.
