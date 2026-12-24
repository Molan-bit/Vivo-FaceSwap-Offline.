# Face replacement model selection — Stage 6

## Current implementation status

The app currently has face detection only. The FaceSwapEngine Kotlin interface defines the future integration boundary, but there is **no face replacement implementation and no face-swap model bundled**.

Do not treat the existing BlazeFace detector or generic ONNX Runtime wrapper as a face-swap model.

## Candidate pipeline

1. Detect faces in the source and target images.
2. Align the source face using facial landmarks.
3. Create a source identity representation with a compatible embedding model.
4. Run a face-swap model on the aligned target face.
5. Inverse-align, mask, color-match, and blend the result into the target image.

Video processing adds frame decoding, face tracking, temporal smoothing, audio preservation, and MP4 encoding. These are separate milestones; the photo path should be validated first.

## Model licensing and compatibility gate

A popular candidate family is InsightFace / INSwapper. Public Android examples report model weights in the hundreds of megabytes and state that the relevant InsightFace weights are restricted to non-commercial research use. The Android sample source-code license does not grant a different license for those model weights.

Before adopting any model, verify all of the following from the model publisher:

- The exact license for every weight file and any derived/conversion artifact.
- Whether private personal use, modification, and redistribution are permitted.
- Model input/output tensor names, shapes, data types, and normalization.
- Runtime compatibility with Android and the selected ONNX Runtime execution provider.
- Peak memory and processing speed on the actual Vivo V21 hardware.

Do not commit model weights to this repository until redistribution rights are clear. Large model files should not be placed in ordinary Git history.

## Vivo V21 performance plan

Start with CPU inference and small working images. Measure memory and processing time on the actual handset before enabling acceleration or video. Do not assume Qualcomm Hexagon / QNN acceleration: the Vivo V21 family may use different chipsets depending on the exact variant and market.

Initial acceptance targets for the first photo prototype:

- No network request during inference.
- Missing or invalid model files produce a clear UI error, not an app crash.
- Source and target images remain unchanged.
- Work is cancellable and does not block the UI thread.
- Output is saved only after explicit user action.
- Only process real people's likenesses with their informed permission.

## Next implementation step

Choose a model with a license suitable for the intended use, obtain its official model card and tensor specifications, then implement a concrete FaceSwapEngine adapter and test it with small sample images. Until then, the interface is an architecture placeholder, not a working swap feature.