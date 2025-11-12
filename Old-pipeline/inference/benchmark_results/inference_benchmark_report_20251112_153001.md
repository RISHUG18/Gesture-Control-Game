# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:30:01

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
| MEDIAN | 0.0031 |
| STD | 0.0005 |
| MIN | 0.0030 |
| MAX | 0.0171 |
| P95 | 0.0034 |
| P99 | 0.0050 |

**Estimated FPS:** 317160.67 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0031 | 0.0031 | 0.0001 | 0.0030 | 0.0055 | 0.0032 | 0.0033 |
| Acc+Right | 210 | 0.0032 | 0.0031 | 0.0004 | 0.0030 | 0.0065 | 0.0037 | 0.0051 |
| Accelerate | 174 | 0.0032 | 0.0031 | 0.0007 | 0.0030 | 0.0126 | 0.0033 | 0.0048 |
| Left | 306 | 0.0031 | 0.0030 | 0.0002 | 0.0030 | 0.0050 | 0.0033 | 0.0046 |
| Right | 425 | 0.0032 | 0.0031 | 0.0007 | 0.0030 | 0.0171 | 0.0035 | 0.0052 |
| Stop | 194 | 0.0032 | 0.0031 | 0.0006 | 0.0030 | 0.0101 | 0.0033 | 0.0043 |
| Stop+Left | 282 | 0.0031 | 0.0030 | 0.0005 | 0.0030 | 0.0094 | 0.0037 | 0.0049 |
| Stop+Right | 324 | 0.0032 | 0.0031 | 0.0006 | 0.0030 | 0.0100 | 0.0038 | 0.0051 |

## Summary

- The model processes each frame in an average of **0.0032 ms**
- This allows for real-time processing at approximately **317160.67 FPS**
- 95% of predictions complete within **0.0034 ms**
- 99% of predictions complete within **0.0050 ms**
