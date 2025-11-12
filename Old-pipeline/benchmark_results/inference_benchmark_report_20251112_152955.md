# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:29:55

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
| MEAN | 0.0032 |
| MEDIAN | 0.0030 |
| STD | 0.0011 |
| MIN | 0.0029 |
| MAX | 0.0304 |
| P95 | 0.0040 |
| P99 | 0.0056 |

**Estimated FPS:** 310233.35 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0031 | 0.0030 | 0.0005 | 0.0029 | 0.0081 | 0.0042 | 0.0049 |
| Acc+Right | 210 | 0.0031 | 0.0030 | 0.0002 | 0.0030 | 0.0047 | 0.0032 | 0.0038 |
| Accelerate | 174 | 0.0031 | 0.0030 | 0.0002 | 0.0030 | 0.0050 | 0.0032 | 0.0041 |
| Left | 306 | 0.0032 | 0.0030 | 0.0012 | 0.0029 | 0.0236 | 0.0040 | 0.0054 |
| Right | 425 | 0.0032 | 0.0030 | 0.0014 | 0.0029 | 0.0261 | 0.0039 | 0.0063 |
| Stop | 194 | 0.0030 | 0.0030 | 0.0001 | 0.0030 | 0.0047 | 0.0031 | 0.0034 |
| Stop+Left | 282 | 0.0035 | 0.0037 | 0.0005 | 0.0029 | 0.0066 | 0.0041 | 0.0058 |
| Stop+Right | 324 | 0.0034 | 0.0029 | 0.0019 | 0.0029 | 0.0304 | 0.0043 | 0.0068 |

## Summary

- The model processes each frame in an average of **0.0032 ms**
- This allows for real-time processing at approximately **310233.35 FPS**
- 95% of predictions complete within **0.0040 ms**
- 99% of predictions complete within **0.0056 ms**
