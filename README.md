# Vivo FaceSwap Offline

Android project scaffold for consent-based, on-device photo-to-photo and photo-to-video editing.

## Target device
- Vivo V21 / Android 12
- Kotlin, Jetpack Compose, Android Gradle Plugin
- MediaPipe Tasks Vision for local face detection
- ONNX Runtime Android reserved for future compatible ONNX models
- Android MediaCodec planned for video frame decoding and MP4 export

## Current status
- Android project structure and Compose UI are present.
- Android Photo Picker supports selecting one photo or one video.
- The selected image or first video frame can be previewed.
- MediaPipe BlazeFace short-range detection is wired into the UI for the selected image / first video frame.
- The face detector model is downloaded during Gradle build and SHA-256 checked.
- ONNX Runtime Android dependency and a generic ONNX session wrapper are present.
- A FaceSwapEngine interface defines the future photo replacement integration boundary; it is not a working swap implementation.
- Stage 7 model review is documented; no face-swap weights are bundled because candidate weight licensing and Android compatibility are not yet verified. See `docs/MODEL_ACQUISITION_CHECKLIST.md` for the current candidate review and approval gate.
- Face replacement, identity transfer, full-video frame processing, audio handling, and MP4 export are not implemented yet.

## Build
Open in Android Studio with JDK 17 and allow Gradle sync. The first build needs internet access to download the face detector model. A Gradle wrapper has not been added yet. The latest changes have not yet been verified by an Android build or tested on a Vivo V21.

## Models
See `app/src/main/assets/models/README.md` for the face detector model source and checksum. The detector finds face locations only; it does not perform face replacement. Future model weights must have a clear license, verified source, documented tensor specifications, and acceptable performance on the target device.

## Privacy and consent
Face detection runs locally on the device after the model is bundled. Use only source photos and videos you own or have permission to edit. Obtain consent from anyone whose likeness is used.

## Planned milestones
1. Project scaffold and build verification.
2. Photo/video selection using Android Photo Picker.
3. Media preview.
4. Offline face detection (implemented in source; build/device verification pending).
5. Define the face replacement engine contract and document model licensing / compatibility gates.
6. Obtain a verified, license-compatible model checkpoint and validate it on the Vivo V21.
7. Implement and test the photo-to-photo pipeline.
8. Process video frames, preserve audio, and export MP4.
