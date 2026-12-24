# Vivo FaceSwap Offline

Android starter project for an offline, consent-based face replacement workflow for photos and videos.

## Current status

- Kotlin + Jetpack Compose Android shell
- Android API 26+ (Android 8.0+), compile/target SDK 35
- Model asset placeholder at `app/src/main/assets/models/`
- No AI model is bundled yet; model selection and license/performance validation are required.

## Build

Open this repository in Android Studio with JDK 17 and allow Gradle sync. The Gradle wrapper is not included yet; Android Studio can open the project and configure a compatible Gradle installation.

## Planned milestones

1. Validate the starter Android build.
2. Add photo/video import and preview using Android system pickers.
3. Select licensed ONNX face detection and replacement models.
4. Implement on-device inference, memory limits, and video frame processing.
5. Test performance on Vivo V21.

Only use photos and videos you own or have permission to edit. Do not use the app to impersonate someone or create deceptive intimate imagery.
