# Example Output - Benchmark Results

This document shows what the benchmark tool outputs when run with different configurations.

## Example 1: CPU Only Benchmark

```bash
python benchmark_inference.py --device cpu
```

**Console Output:**
```
================================================================================
GESTURE RECOGNITION MODEL - INFERENCE TIME BENCHMARK
================================================================================

Detecting available devices...
================================================================================
✓ GPU detected: 1 device(s)
  - /physical_device:GPU:0
✓ CPU available
✗ NPU/TPU not detected
================================================================================

================================================================================
BENCHMARKING ON: CPU
================================================================================

Loading TFLITE model from your_model.tflite...
Target device: CPU
Configured to use: CPU only
TFLite model loaded successfully
Dataset loaded: 2214 samples
Gestures: ['Accelerate', 'Left', 'Right', 'Stop', ...]

Starting benchmark with 10 warmup runs...
Running warmup predictions...

Running benchmark on full dataset...
Processed 100/2214 samples...
Processed 200/2214 samples...
...
Processed 2200/2214 samples...

Benchmark complete! Processed 2214 samples.

Calculating statistics...

================================================================================
GENERATING OUTPUTS FOR CPU
================================================================================

Generating report...
Report saved to: benchmark_results/inference_benchmark_report_20251112_143052.md

Generating plots...
Saved: benchmark_results/inference_time_distribution.png
Saved: benchmark_results/per_gesture_inference_times.png
Saved: benchmark_results/inference_time_heatmap.png
Saved: benchmark_results/statistics_comparison.png
All plots generated successfully!
JSON results saved to: benchmark_results/benchmark_results_20251112_143052.json
Detailed CSV results saved to: benchmark_results/detailed_results_20251112_143052.csv

================================================================================
BENCHMARK COMPLETE FOR CPU!
================================================================================
Mean Inference Time: 0.8523 ms
Median Inference Time: 0.8401 ms
Std Deviation: 0.1234 ms
95th Percentile: 1.0234 ms
Estimated FPS: 1173.19
Accuracy: 98.56%
================================================================================

====================================================================================================
                                   FINAL BENCHMARK SUMMARY
====================================================================================================

📊 HARDWARE CONFIGURATION
----------------------------------------------------------------------------------------------------
  CPU Model      : Intel(R) Core(TM) i7-10750H CPU @ 2.60GHz
  System RAM     : 16.0 GB
  GPU Model      : Not Available
  NPU Model      : Not Available
  Platform       : Linux-5.15.0-91-generic-x86_64-with-glibc2.35
  TensorFlow Ver : 2.15.0
  Python Version : 3.10.12

⚡ PERFORMANCE SUMMARY
----------------------------------------------------------------------------------------------------
Device     | Model/Type                | Mean (ms)    | Median (ms)  | P95 (ms)     | FPS        | Accuracy  
----------------------------------------------------------------------------------------------------
CPU        | Intel(R) Core(TM) i7-1... |     0.8523   |     0.8401   |     1.0234   |  1173.19   |   98.56%
----------------------------------------------------------------------------------------------------

💡 RECOMMENDATION
----------------------------------------------------------------------------------------------------
  Best Performance Device : CPU
  Mean Inference Time     : 0.8523 ms
  Estimated FPS           : 1173.19
  Accuracy                : 98.56%

  ℹ️  CPU is the fastest available. Consider GPU/NPU for better performance.

====================================================================================================

================================================================================
ALL BENCHMARKS COMPLETE!
================================================================================

Results saved to: benchmark_results/
```

---

## Example 2: All Devices Benchmark

```bash
python benchmark_inference.py --device all
```

**Final Summary Table:**

```
====================================================================================================
                                   FINAL BENCHMARK SUMMARY
====================================================================================================

📊 HARDWARE CONFIGURATION
----------------------------------------------------------------------------------------------------
  CPU Model      : Intel(R) Core(TM) i7-10750H CPU @ 2.60GHz
  System RAM     : 16.0 GB
  GPU Model      : NVIDIA GeForce GTX 1650 Ti
  NPU Model      : Not Available
  Platform       : Linux-5.15.0-91-generic-x86_64-with-glibc2.35
  TensorFlow Ver : 2.15.0
  Python Version : 3.10.12

⚡ PERFORMANCE SUMMARY
----------------------------------------------------------------------------------------------------
Device     | Model/Type                | Mean (ms)    | Median (ms)  | P95 (ms)     | FPS        | Accuracy  
----------------------------------------------------------------------------------------------------
GPU        | NVIDIA GeForce GTX 165... |     0.2145   |     0.2098   |     0.2876   |  4662.00   |   98.56%
CPU        | Intel(R) Core(TM) i7-1... |     0.8523   |     0.8401   |     1.0234   |  1173.19   |   98.56%
----------------------------------------------------------------------------------------------------

🚀 SPEEDUP ANALYSIS (Relative to CPU)
----------------------------------------------------------------------------------------------------
  GPU        : 3.97x faster than CPU

💡 RECOMMENDATION
----------------------------------------------------------------------------------------------------
  Best Performance Device : GPU
  Mean Inference Time     : 0.2145 ms
  Estimated FPS           : 4662.00
  Accuracy                : 98.56%

  ✅ GPU provides excellent performance for real-time inference.

====================================================================================================
```

**Device Comparison Report (device_comparison_20251112_143052.md):**

```markdown
# Device Performance Comparison Report

**Generated:** 2025-11-12 14:30:52

## Hardware Configuration

| Component | Specification |
|-----------|---------------|
| **CPU Model** | Intel(R) Core(TM) i7-10750H CPU @ 2.60GHz |
| **RAM** | 16.0 GB |
| **GPU Model** | NVIDIA GeForce GTX 1650 Ti |
| **Platform** | Linux-5.15.0-91-generic-x86_64-with-glibc2.35 |
| **TensorFlow** | 2.15.0 |
| **Python** | 3.10.12 |

## Performance Summary

| Device | Mean (ms) | Median (ms) | Std (ms) | Min (ms) | Max (ms) | P95 (ms) | P99 (ms) | FPS | Accuracy |
|--------|-----------|-------------|----------|----------|----------|----------|----------|-----|----------|
| GPU | 0.2145 | 0.2098 | 0.0456 | 0.1823 | 0.3567 | 0.2876 | 0.3124 | 4662.00 | 98.56% |
| CPU | 0.8523 | 0.8401 | 0.1234 | 0.7012 | 1.2345 | 1.0234 | 1.1456 | 1173.19 | 98.56% |

## Speedup Analysis

Speedup relative to CPU:

- **GPU**: 3.97x faster

## Recommendation

**Best Performance:** GPU (0.2145 ms mean inference time)
```

---

## Example 3: GPU Benchmark with Custom Model

```bash
python benchmark_inference.py --model gesture_model.h5 --device gpu --output-dir gpu_results
```

**Output Structure:**
```
gpu_results/
├── inference_benchmark_report_gpu_20251112_143052.md
├── benchmark_results_gpu_20251112_143052.json
├── detailed_results_gpu_20251112_143052.csv
├── inference_time_distribution.png
├── per_gesture_inference_times.png
├── inference_time_heatmap.png
└── statistics_comparison.png
```

---

## Generated Visualizations

### 1. Inference Time Distribution
Shows histogram, box plot, time series, and CDF of inference times.

### 2. Per-Gesture Analysis
Bar charts and violin plots showing performance per gesture class.

### 3. Device Comparison
Comparative bar charts showing:
- Mean inference time comparison
- FPS comparison
- Speedup relative to CPU
- P95 latency comparison

### 4. Inference Time Heatmap
Heatmap showing variation across samples for each gesture.

---

## JSON Output Example

```json
{
  "model_info": {
    "model_path": "your_model.tflite",
    "model_type": "tflite",
    "dataset_path": "gestures.csv",
    "device": "gpu"
  },
  "device_info": {
    "platform": "Linux-5.15.0-91-generic-x86_64-with-glibc2.35",
    "processor": "x86_64",
    "python_version": "3.10.12",
    "tensorflow_version": "2.15.0",
    "cpu_model": "Intel(R) Core(TM) i7-10750H CPU @ 2.60GHz",
    "gpu_model": "NVIDIA GeForce GTX 1650 Ti",
    "ram_total": "16.0 GB",
    "gpu_count": 1
  },
  "overall_stats": {
    "mean": 0.2145,
    "median": 0.2098,
    "std": 0.0456,
    "min": 0.1823,
    "max": 0.3567,
    "p95": 0.2876,
    "p99": 0.3124,
    "total_samples": 2214
  },
  "per_gesture_stats": {
    "Accelerate": {
      "mean": 0.2134,
      "median": 0.2089,
      "std": 0.0445,
      "count": 300
    },
    "Left": {
      "mean": 0.2156,
      "median": 0.2112,
      "std": 0.0467,
      "count": 298
    }
  },
  "accuracy": {
    "overall": 0.9856,
    "total_correct": 2182,
    "total_samples": 2214
  }
}
```

---

## CSV Output Example

| sample_index | ground_truth | prediction | correct | inference_time_ms | device |
|--------------|--------------|------------|---------|-------------------|--------|
| 0 | Accelerate | Accelerate | True | 0.2134 | gpu |
| 1 | Accelerate | Accelerate | True | 0.2089 | gpu |
| 2 | Left | Left | True | 0.2156 | gpu |
| 3 | Right | Right | True | 0.2178 | gpu |
| ... | ... | ... | ... | ... | ... |

---

## Usage Tips

1. **For quick CPU benchmark:**
   ```bash
   python benchmark_inference.py
   ```

2. **Compare all available devices:**
   ```bash
   python benchmark_inference.py --device all
   ```

3. **Custom configuration:**
   ```bash
   python benchmark_inference.py --model custom_model.tflite --device gpu --output-dir results
   ```

4. **Get help:**
   ```bash
   python benchmark_inference.py --help
   ```
