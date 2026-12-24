# Model assets

## Face detection model

The Android build downloads the MediaPipe BlazeFace short-range face detector into:
`app/src/main/assets/face_detection_short_range.tflite`

- Source: MediaPipe sample model download manifest, using the litert-community hosted model.
- Model format: TensorFlow Lite.
- SHA-256: `b4578f35940bf5a1a655214a1cce5cab13eba73c1297cd78e1a04c2380b0152f`
- Verification: the Gradle download task checks the SHA-256 before accepting the file.
- Runtime: MediaPipe Tasks Vision, on-device.
- Purpose: face bounding-box detection only; it does not identify a person or replace a face.

The model is fetched during the first Gradle build, so internet access is needed once to prepare the build. The installed app performs detection locally and does not need a network connection for this task.

## ONNX model assets

This folder is also reserved for future validated ONNX model files used by the offline inference layer. No face replacement model weights are included.

Before adding any further model, confirm its license, source, version, file size, checksum, tensor names/shapes, preprocessing, and target-device performance. Do not rename an arbitrary model to make it appear compatible.
