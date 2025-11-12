# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:13:03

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
| MEAN | 0.0030 |
| MEDIAN | 0.0029 |
| STD | 0.0009 |
| MIN | 0.0028 |
| MAX | 0.0355 |
| P95 | 0.0038 |
| P99 | 0.0046 |

**Estimated FPS:** 328598.82 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0029 | 0.0029 | 0.0002 | 0.0029 | 0.0043 | 0.0032 | 0.0041 |
| Acc+Right | 210 | 0.0031 | 0.0029 | 0.0005 | 0.0029 | 0.0071 | 0.0042 | 0.0046 |
| Accelerate | 174 | 0.0031 | 0.0029 | 0.0005 | 0.0029 | 0.0062 | 0.0042 | 0.0050 |
| Left | 306 | 0.0030 | 0.0029 | 0.0005 | 0.0029 | 0.0112 | 0.0032 | 0.0044 |
| Right | 425 | 0.0031 | 0.0029 | 0.0006 | 0.0029 | 0.0121 | 0.0039 | 0.0047 |
| Stop | 194 | 0.0030 | 0.0029 | 0.0003 | 0.0029 | 0.0045 | 0.0035 | 0.0043 |
| Stop+Left | 282 | 0.0031 | 0.0029 | 0.0020 | 0.0028 | 0.0355 | 0.0037 | 0.0044 |
| Stop+Right | 324 | 0.0031 | 0.0029 | 0.0007 | 0.0028 | 0.0142 | 0.0039 | 0.0044 |

## Summary

- The model processes each frame in an average of **0.0030 ms**
- This allows for real-time processing at approximately **328598.82 FPS**
- 95% of predictions complete within **0.0038 ms**
- 99% of predictions complete within **0.0046 ms**
