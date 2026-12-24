# Model assets

This folder is reserved for validated ONNX model files used by the offline inference layer.

## Current status

- ONNX Runtime Android is included in the app.
- `OnnxModelRunner.kt` can load a model from this folder and expose its input/output names.
- No FaceSwap model weights are included yet.
- Face detection, landmark alignment, identity embedding, face generation, and video frame processing are not implemented yet.

## Before adding a model

1. Confirm the model license permits the intended personal use and redistribution (if the model will be committed).
2. Record the exact source, version, license, file size, and cryptographic checksum.
3. Document input/output tensor names, shapes, color order, normalization, and expected image size.
4. Test CPU inference and memory use on the target Vivo V21 before enabling it in the UI.
5. Keep model files out of Git until their license and size have been checked.

Do not rename an arbitrary ONNX file to make it appear compatible. The runner is model-agnostic; preprocessing and postprocessing must be implemented for the exact model selected.
