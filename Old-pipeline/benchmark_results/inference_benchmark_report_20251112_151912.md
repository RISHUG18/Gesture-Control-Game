# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:19:12

**Model:** your_model.tflite
**Model Type:** TFLITE
**Device:** CPU
**Dataset:** gestures.csv
**Total Samples:** 2213

## System Information

- **Platform:** Linux-6.14.0-33-generic-x86_64-with-glibc2.39
- **Processor:** x86_64
- **TensorFlow Version:** 2.20.0

## Overall Inference Time Statistics

| Metric | Value (ms) |
|--------|------------|
| MEAN | 0.0031 |
| MEDIAN | 0.0029 |
| STD | 0.0009 |
| MIN | 0.0028 |
| MAX | 0.0293 |
| P95 | 0.0040 |
| P99 | 0.0050 |

**Estimated FPS:** 320086.55 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0032 | 0.0029 | 0.0019 | 0.0029 | 0.0293 | 0.0043 | 0.0060 |
| Acc+Right | 210 | 0.0035 | 0.0030 | 0.0008 | 0.0029 | 0.0088 | 0.0044 | 0.0066 |
| Accelerate | 174 | 0.0031 | 0.0030 | 0.0003 | 0.0029 | 0.0047 | 0.0038 | 0.0040 |
| Left | 306 | 0.0030 | 0.0029 | 0.0006 | 0.0029 | 0.0132 | 0.0030 | 0.0047 |
| Right | 425 | 0.0030 | 0.0029 | 0.0004 | 0.0028 | 0.0105 | 0.0031 | 0.0043 |
| Stop | 194 | 0.0036 | 0.0037 | 0.0008 | 0.0029 | 0.0083 | 0.0046 | 0.0067 |
| Stop+Left | 282 | 0.0030 | 0.0029 | 0.0003 | 0.0029 | 0.0059 | 0.0031 | 0.0047 |
| Stop+Right | 324 | 0.0030 | 0.0029 | 0.0002 | 0.0029 | 0.0050 | 0.0030 | 0.0039 |

## Summary

- The model processes each frame in an average of **0.0031 ms**
- This allows for real-time processing at approximately **320086.55 FPS**
- 95% of predictions complete within **0.0040 ms**
- 99% of predictions complete within **0.0050 ms**
