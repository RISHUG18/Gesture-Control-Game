# Inference Time Benchmark Report

**Generated:** 2025-11-12 14:59:11

**Model:** your_model.tflite
**Model Type:** TFLITE
**Dataset:** gestures.csv
**Total Samples:** 2213

## Overall Inference Time Statistics

| Metric | Value (ms) |
|--------|------------|
| MEAN | 0.0033 |
| MEDIAN | 0.0030 |
| STD | 0.0010 |
| MIN | 0.0029 |
| MAX | 0.0293 |
| P95 | 0.0042 |
| P99 | 0.0069 |

**Estimated FPS:** 307279.60 frames/second

## Model Accuracy

- **Overall Accuracy:** 98.87%
- **Correct Predictions:** 2188/2213

## Per-Gesture Inference Time Statistics

| Gesture | Count | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) |
|---------|-------|-----------|-------------|----------|----------|----------|----------|----------|
| Acc+Left | 298 | 0.0032 | 0.0030 | 0.0011 | 0.0029 | 0.0193 | 0.0041 | 0.0054 |
| Acc+Right | 210 | 0.0034 | 0.0031 | 0.0007 | 0.0030 | 0.0085 | 0.0044 | 0.0069 |
| Accelerate | 174 | 0.0032 | 0.0031 | 0.0005 | 0.0030 | 0.0081 | 0.0040 | 0.0057 |
| Left | 306 | 0.0032 | 0.0030 | 0.0007 | 0.0029 | 0.0102 | 0.0040 | 0.0068 |
| Right | 425 | 0.0032 | 0.0030 | 0.0010 | 0.0029 | 0.0160 | 0.0042 | 0.0069 |
| Stop | 194 | 0.0034 | 0.0031 | 0.0021 | 0.0030 | 0.0293 | 0.0042 | 0.0073 |
| Stop+Left | 282 | 0.0034 | 0.0030 | 0.0010 | 0.0029 | 0.0118 | 0.0045 | 0.0082 |
| Stop+Right | 324 | 0.0031 | 0.0030 | 0.0007 | 0.0029 | 0.0132 | 0.0039 | 0.0051 |

## Summary

- The model processes each frame in an average of **0.0033 ms**
- This allows for real-time processing at approximately **307279.60 FPS**
- 95% of predictions complete within **0.0042 ms**
- 99% of predictions complete within **0.0069 ms**
