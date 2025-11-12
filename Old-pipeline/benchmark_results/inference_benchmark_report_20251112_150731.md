# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:07:31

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
| STD | 0.0005 |
| MIN | 0.0029 |
| MAX | 0.0149 |
| P95 | 0.0034 |
| P99 | 0.0046 |

**Estimated FPS:** 330521.29 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0030 | 0.0030 | 0.0007 | 0.0029 | 0.0149 | 0.0031 | 0.0047 |
| Acc+Right | 210 | 0.0030 | 0.0029 | 0.0002 | 0.0029 | 0.0048 | 0.0031 | 0.0044 |
| Accelerate | 174 | 0.0030 | 0.0030 | 0.0002 | 0.0029 | 0.0050 | 0.0032 | 0.0038 |
| Left | 306 | 0.0030 | 0.0029 | 0.0003 | 0.0029 | 0.0050 | 0.0036 | 0.0044 |
| Right | 425 | 0.0031 | 0.0030 | 0.0007 | 0.0029 | 0.0126 | 0.0036 | 0.0047 |
| Stop | 194 | 0.0031 | 0.0029 | 0.0004 | 0.0029 | 0.0052 | 0.0040 | 0.0047 |
| Stop+Left | 282 | 0.0031 | 0.0029 | 0.0004 | 0.0029 | 0.0051 | 0.0041 | 0.0047 |
| Stop+Right | 324 | 0.0030 | 0.0029 | 0.0002 | 0.0029 | 0.0048 | 0.0030 | 0.0041 |

## Summary

- The model processes each frame in an average of **0.0030 ms**
- This allows for real-time processing at approximately **330521.29 FPS**
- 95% of predictions complete within **0.0034 ms**
- 99% of predictions complete within **0.0046 ms**
