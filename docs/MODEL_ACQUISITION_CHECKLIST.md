# Face-swap model acquisition gate

## Current decision (2026-12-25)

**No face-swap checkpoint is approved for bundling or automatic download yet.** The app must not present face replacement as available until a real checkpoint passes the checks below.

## Candidate review

| Candidate | What is verified | What remains unresolved | Decision |
| --- | --- | --- | --- |
| InsightFace INSwapper 128 | Official project publishes an ONNX example and documents the swap workflow. | The official project says INSwapper-series licensing requires contacting InsightFace. The recognition/embedding model used with it also has separate model licensing terms. | Do not bundle or fetch until written permission and exact model terms are obtained. |
| MobileFaceSwap (AAAI 2022) | Research describes a lightweight identity-decoupling network (0.50M parameters, 0.33G FLOPs/frame); source repository declares Apache-2.0. | The repository distributes pretrained checkpoints through external Drive links but does not clearly publish a separate license grant for those binary weights, nor a ready-to-use Android ONNX artifact. | Research/conversion candidate only; do not assume source-code license covers weights. |

## Required approval evidence

Before adding a model file to `app/src/main/assets/models/` or downloading it into app storage, record:

1. Publisher and canonical model-card / release URL.
2. Exact checkpoint filename, version, and SHA-256.
3. Written license covering the checkpoint, redistribution in an APK, offline personal use, and any converted/quantized derivative.
4. Input/output tensor names and shapes, color order, normalization, alignment, landmarks, and post-processing.
5. Android ONNX Runtime CPU proof-of-concept using the exact checkpoint.
6. Peak RAM, processing time, thermal behavior, and output quality measured on a Vivo V21.
7. Consent-based test media and confirmation that inference is local-only.

## Why the current app cannot swap faces yet

- MediaPipe BlazeFace currently detects face bounding boxes; it does not generate identity embeddings or replace faces.
- `OnnxModelRunner` is a generic session wrapper. It does not implement a model-specific face-swap pipeline.
- `FaceSwapEngine` is only an interface contract.
- A random ONNX file cannot safely be treated as a face-swap model. Tensor compatibility and preprocessing must match the exact checkpoint.

## Next engineering sequence

1. Obtain an approved checkpoint or written model license.
2. Verify checksum and model metadata outside the app.
3. Implement model-specific face alignment, embedding, swap inference, mask generation, color correction, and blending.
4. Add photo-to-photo export and run device profiling.
5. Add bounded-memory video frame processing, audio preservation, and MP4 export.

## Public references reviewed

- InsightFace project and model licensing notice: https://github.com/deepinsight/insightface
- InsightFace INSwapper example: https://github.com/deepinsight/insightface/tree/master/examples/in_swapper
- MobileFaceSwap source repository: https://github.com/Seanseattle/MobileFaceSwap
- MobileFaceSwap paper: https://arxiv.org/abs/2201.03808
