# Vivo FaceSwap Offline

Android project scaffold for consent-based, on-device photo-to-video face editing.

## Initial target
- Vivo V21 / Android 12
- Kotlin, Jetpack Compose, Android Gradle Plugin
- Offline inference planned with ONNX Runtime Mobile
- Video decoding and encoding planned with Android MediaCodec

## Current status
The initial Android project structure and placeholder Compose screen are present. Face detection, face replacement, and video export are not implemented yet.

## Build
Open in Android Studio with JDK 17 and allow Gradle sync. A Gradle wrapper has not been added yet.

## Privacy and consent
Use only source photos and videos you own or have permission to edit. Obtain consent from anyone whose likeness is used.

## Planned milestones
1. Project scaffold and build verification.
2. Photo/video selection using Android Photo Picker.
3. Face detection and alignment.
4. On-device model integration and performance testing.
5. Frame processing, audio handling, and MP4 export.
