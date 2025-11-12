# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:17:37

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
| MEDIAN | 0.0030 |
| STD | 0.0013 |
| MIN | 0.0029 |
| MAX | 0.0533 |
| P95 | 0.0034 |
| P99 | 0.0048 |

**Estimated FPS:** 320163.24 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0031 | 0.0031 | 0.0006 | 0.0030 | 0.0126 | 0.0031 | 0.0047 |
| Acc+Right | 210 | 0.0032 | 0.0031 | 0.0007 | 0.0030 | 0.0099 | 0.0032 | 0.0050 |
| Accelerate | 174 | 0.0031 | 0.0030 | 0.0009 | 0.0029 | 0.0146 | 0.0036 | 0.0049 |
| Left | 306 | 0.0030 | 0.0029 | 0.0003 | 0.0029 | 0.0052 | 0.0037 | 0.0045 |
| Right | 425 | 0.0032 | 0.0030 | 0.0013 | 0.0029 | 0.0273 | 0.0037 | 0.0050 |
| Stop | 194 | 0.0031 | 0.0030 | 0.0001 | 0.0030 | 0.0038 | 0.0031 | 0.0037 |
| Stop+Left | 282 | 0.0031 | 0.0030 | 0.0008 | 0.0029 | 0.0155 | 0.0033 | 0.0047 |
| Stop+Right | 324 | 0.0032 | 0.0030 | 0.0028 | 0.0029 | 0.0533 | 0.0033 | 0.0045 |

## Summary

- The model processes each frame in an average of **0.0031 ms**
- This allows for real-time processing at approximately **320163.24 FPS**
- 95% of predictions complete within **0.0034 ms**
- 99% of predictions complete within **0.0048 ms**
