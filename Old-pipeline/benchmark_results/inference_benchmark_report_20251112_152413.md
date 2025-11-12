# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:24:13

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
| STD | 0.0009 |
| MIN | 0.0028 |
| MAX | 0.0280 |
| P95 | 0.0040 |
| P99 | 0.0054 |

**Estimated FPS:** 315083.72 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0034 | 0.0030 | 0.0015 | 0.0029 | 0.0280 | 0.0042 | 0.0046 |
| Acc+Right | 210 | 0.0031 | 0.0030 | 0.0005 | 0.0029 | 0.0082 | 0.0032 | 0.0045 |
| Accelerate | 174 | 0.0030 | 0.0030 | 0.0001 | 0.0029 | 0.0046 | 0.0031 | 0.0034 |
| Left | 306 | 0.0030 | 0.0029 | 0.0003 | 0.0028 | 0.0046 | 0.0037 | 0.0043 |
| Right | 425 | 0.0033 | 0.0030 | 0.0007 | 0.0029 | 0.0090 | 0.0042 | 0.0066 |
| Stop | 194 | 0.0031 | 0.0030 | 0.0011 | 0.0029 | 0.0179 | 0.0031 | 0.0038 |
| Stop+Left | 282 | 0.0031 | 0.0030 | 0.0010 | 0.0029 | 0.0189 | 0.0038 | 0.0042 |
| Stop+Right | 324 | 0.0032 | 0.0029 | 0.0009 | 0.0029 | 0.0162 | 0.0041 | 0.0058 |

## Summary

- The model processes each frame in an average of **0.0032 ms**
- This allows for real-time processing at approximately **315083.72 FPS**
- 95% of predictions complete within **0.0040 ms**
- 99% of predictions complete within **0.0054 ms**
