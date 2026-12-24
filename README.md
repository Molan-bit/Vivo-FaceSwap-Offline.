# Vivo FaceSwap Offline

Android project scaffold for consent-based, on-device photo-to-photo and photo-to-video editing.

## Target device
- Vivo V21 / Android 12
- Kotlin, Jetpack Compose, Android Gradle Plugin
- ONNX Runtime Android for local model inference
- Android MediaCodec planned for video frame decoding and MP4 export

## Current status
- Android project structure and Compose UI are present.
- Android Photo Picker supports selecting one photo or one video.
- The selected image or first video frame can be previewed.
- ONNX Runtime Android dependency is included.
- `OnnxModelRunner.kt` provides a basic loader and inference-session wrapper for ONNX assets.
- No FaceSwap model weights are included yet. Face detection, alignment, identity transfer, frame processing, audio handling, and export remain future work.

## Build
Open in Android Studio with JDK 17 and allow Gradle sync. A Gradle wrapper has not been added yet. The latest changes have not yet been verified by an Android build.

## Model requirements
Only add model weights after checking their license, source, file size, checksum, tensor names/shapes, preprocessing, and performance on the target device. See `app/src/main/assets/models/README.md`.

## Privacy and consent
Use only source photos and videos you own or have permission to edit. Obtain consent from anyone whose likeness is used. Processing is intended to remain on-device once a compatible model is integrated.

## Planned milestones
1. Project scaffold and build verification.
2. Photo/video selection using Android Photo Picker.
3. Media preview.
4. ONNX Runtime integration foundation (in progress).
5. Select and validate compatible face detection / face editing models.
6. Frame processing, audio handling, and MP4 export.
