# Inference Time Benchmark Report

**Generated:** 2025-11-12 15:24:33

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
| MEAN | 0.0033 |
| MEDIAN | 0.0030 |
| STD | 0.0009 |
| MIN | 0.0029 |
| MAX | 0.0219 |
| P95 | 0.0042 |
| P99 | 0.0053 |

**Estimated FPS:** 302975.08 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0031 | 0.0030 | 0.0007 | 0.0029 | 0.0153 | 0.0032 | 0.0040 |
| Acc+Right | 210 | 0.0035 | 0.0030 | 0.0012 | 0.0030 | 0.0165 | 0.0046 | 0.0073 |
| Accelerate | 174 | 0.0031 | 0.0030 | 0.0012 | 0.0030 | 0.0192 | 0.0031 | 0.0047 |
| Left | 306 | 0.0031 | 0.0029 | 0.0008 | 0.0029 | 0.0149 | 0.0039 | 0.0051 |
| Right | 425 | 0.0038 | 0.0037 | 0.0011 | 0.0030 | 0.0219 | 0.0045 | 0.0071 |
| Stop | 194 | 0.0031 | 0.0030 | 0.0005 | 0.0030 | 0.0103 | 0.0031 | 0.0042 |
| Stop+Left | 282 | 0.0032 | 0.0030 | 0.0005 | 0.0029 | 0.0062 | 0.0040 | 0.0048 |
| Stop+Right | 324 | 0.0032 | 0.0030 | 0.0004 | 0.0029 | 0.0057 | 0.0040 | 0.0045 |

## Summary

- The model processes each frame in an average of **0.0033 ms**
- This allows for real-time processing at approximately **302975.08 FPS**
- 95% of predictions complete within **0.0042 ms**
- 99% of predictions complete within **0.0053 ms**
