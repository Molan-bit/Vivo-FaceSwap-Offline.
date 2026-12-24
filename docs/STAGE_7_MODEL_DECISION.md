# Stage 7 — FaceSwap model decision for Vivo V21

## Decision

Do not bundle or automatically download INSwapper / InsightFace model weights in this project at this stage. The official InsightFace project states that its training data and models are for non-commercial research purposes and, in its 2025-11-24 notice, asks users to contact the project for licensing of the INSwapper series. The source-code MIT license does not grant the model weights the same license.

MobileFaceSwap is a promising lightweight research architecture and its public repository declares Apache-2.0 for the repository. However, the README obtains pretrained weights from external file hosts and depends on PaddlePaddle and InsightFace. The repository license alone does not establish the license or Android/ONNX compatibility of each pretrained weight file. Therefore it is not approved for direct integration yet.

## Candidate comparison

| Candidate | Evidence | Decision for this app |
| --- | --- | --- |
| InsightFace INSwapper | Official project requires licensing contact for INSwapper series; common Android ports list large detector, embedding, and swap weights. | Blocked pending written model license and handset profiling. |
| MobileFaceSwap (AAAI 2022) | Lightweight research framework; repository declares Apache-2.0, but external pretrained weight provenance and runtime conversion need independent verification. | Research candidate only; not ready to bundle. |
| Existing MediaPipe BlazeFace | Already integrated and used only for face bounding boxes. | Keep for detection; it cannot replace faces. |

## Why no weights are committed

- No candidate currently has a verified model-weight license suitable for this project's distribution and use.
- A model trained for PaddlePaddle is not automatically a drop-in ONNX model.
- Tensor names, shapes, normalization, landmark alignment, and output blending must match the exact checkpoint.
- The Vivo V21 chipset and memory budget must be tested on the actual device; a model being described as mobile or lightweight is not proof that this app will run it smoothly.
- Large binary model files should not be added to normal Git history before these checks.

## Integration gate

Before implementing a concrete FaceSwapEngine, require:

1. Official model-card or publisher URL and exact checkpoint version.
2. Written license terms for every weight file and converted derivative.
3. SHA-256 checksum and file-size limit.
4. Verified input/output tensor metadata and preprocessing specification.
5. A working Android CPU inference proof-of-concept.
6. Measured peak memory and processing time on the Vivo V21.
7. Consent-based test media and explicit local-only processing.

## Current project status

The app still supports selection, preview, and face detection only. `FaceSwapEngine` is an interface contract, not a working replacement engine. No photo-to-photo or photo-to-video face replacement is available yet. The next safe engineering task is to build and verify the existing Android project, then test candidate checkpoints separately without committing unverified weights.

## References

- InsightFace official license and INSwapper licensing notice: https://github.com/deepinsight/insightface
- MobileFaceSwap repository and stated source-code license: https://github.com/Seanseattle/MobileFaceSwap
- Android ONNX port example and its disclosed model sizes/licensing: https://github.com/Parasaran-Python/android-face-fusion