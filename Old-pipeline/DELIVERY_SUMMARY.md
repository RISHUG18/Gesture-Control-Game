# 🎯 Inference Benchmark Tool - Complete Package

## ✅ What Has Been Delivered

A **comprehensive inference benchmarking tool** for gesture recognition models with advanced features including:

### 🚀 Core Features

1. **Multi-Device Support**
   - ✅ CPU benchmarking (always available)
   - ✅ GPU benchmarking (NVIDIA CUDA support)
   - ✅ NPU benchmarking (Edge TPU, NNAPI support)
   - ✅ "All devices" mode for automatic comparison

2. **Comprehensive Metrics**
   - Mean, Median, Standard Deviation
   - Min, Max values
   - 95th and 99th percentile (P95, P99)
   - Frames Per Second (FPS) calculation
   - Model accuracy measurement

3. **Per-Gesture Analysis**
   - Individual statistics for each gesture class
   - Performance variation analysis
   - Distribution visualization per gesture

4. **Hardware Information Collection**
   - Automatic CPU model detection
   - GPU model identification (NVIDIA)
   - NPU/TPU detection
   - RAM and system information
   - TensorFlow and Python version tracking

5. **Rich Visualizations** (5 different plot types)
   - Inference time distribution (histogram, box plot, time series, CDF)
   - Per-gesture analysis (bar charts, violin plots)
   - Inference time heatmap
   - Statistics comparison across gestures
   - Device performance comparison charts

6. **Multiple Output Formats**
   - Markdown reports (human-readable)
   - JSON data (programmatic access)
   - CSV files (spreadsheet analysis)
   - PNG plots (presentations)

7. **Final Summary Table**
   - **Hardware Configuration Section**: Shows CPU/GPU/NPU models, RAM, platform
   - **Performance Summary Table**: All devices with their specs and performance
   - **Speedup Analysis**: Comparative performance vs CPU
   - **Recommendation**: Best device based on results

---

## 📁 Files Delivered

### Main Script
- **`benchmark_inference.py`** (1052 lines)
  - Complete benchmarking tool with all features
  - Command-line interface with argparse
  - Device detection and configuration
  - Automatic warmup and benchmarking
  - Report and visualization generation

### Documentation Files
- **`BENCHMARK_README.md`** - Complete usage guide
- **`EXAMPLE_OUTPUT.md`** - Example outputs and results
- **`QUICK_REFERENCE.txt`** - Quick reference card (ASCII art)

---

## 💻 Command-Line Interface

```bash
# Show all options
python benchmark_inference.py --help

# Basic usage (CPU only)
python benchmark_inference.py

# Benchmark on GPU
python benchmark_inference.py --device gpu

# Benchmark on NPU
python benchmark_inference.py --device npu

# Compare ALL available devices (recommended!)
python benchmark_inference.py --device all

# Custom model and output directory
python benchmark_inference.py \
    --model gesture_model.h5 \
    --device all \
    --output-dir my_results
```

---

## 📊 Final Summary Table Example

When you run `--device all`, you get a comprehensive table like this:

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

---

## 📈 Output Files Generated

For each device tested, the tool generates:

### Reports
1. **`inference_benchmark_report_[device]_[timestamp].md`**
   - Complete markdown report with all statistics
   - System information section
   - Overall and per-gesture performance
   - Summary and recommendations

2. **`device_comparison_[timestamp].md`** (when using --device all)
   - Hardware configuration table
   - Performance comparison across devices
   - Speedup analysis
   - Final recommendation

### Visualizations
1. **`inference_time_distribution.png`**
   - 4 subplots: Histogram, Box plot, Time series, CDF

2. **`per_gesture_inference_times.png`**
   - Mean/Median bar chart with error bars
   - Violin plot distribution

3. **`inference_time_heatmap.png`**
   - Heatmap showing variation across samples

4. **`statistics_comparison.png`**
   - Comparison of all metrics per gesture

5. **`device_comparison.png`** (when using --device all)
   - Mean inference time comparison
   - FPS comparison
   - Speedup vs CPU
   - P95 latency comparison

### Data Files
1. **`benchmark_results_[device]_[timestamp].json`**
   - Complete results in JSON format
   - Model info, device info, statistics, accuracy

2. **`detailed_results_[device]_[timestamp].csv`**
   - Per-sample data with predictions and timings
   - Easy to import into spreadsheets

---

## 🎯 Key Innovations

### 1. Automatic Hardware Detection
The tool automatically detects and extracts:
- CPU model from `/proc/cpuinfo` (Linux), `sysctl` (macOS), or `wmic` (Windows)
- GPU model using `nvidia-smi`
- NPU/Edge TPU using `lsusb` and delegates
- System RAM from `/proc/meminfo`

### 2. Device-Specific Configuration
- CPU: Forces CPU-only execution (disables GPU)
- GPU: Enables memory growth to prevent OOM
- NPU: Attempts to load Edge TPU or NNAPI delegates

### 3. Comprehensive Final Table
The final summary table includes:
- Hardware specifications with actual model names
- Performance metrics sorted by speed
- Speedup calculations vs CPU baseline
- Clear recommendations based on results

### 4. Multiple Model Support
- Keras models (.h5)
- TensorFlow Lite models (.tflite)
- Automatic detection and loading

### 5. Exhaustive Documentation
- Per-gesture statistics
- Frame-by-frame timing data
- Visual analysis across multiple dimensions

---

## 🔧 Technical Specifications

### Language & Framework
- Python 3.x
- TensorFlow 2.x
- Compatible with both tensorflow and tensorflow-gpu

### Performance
- Warmup runs to exclude loading time
- High-precision timing using `time.perf_counter()`
- Batch processing for efficiency

### Visualization
- Matplotlib for plotting
- Seaborn for statistical visualizations
- Professional styling with grids and labels

### Data Processing
- NumPy for numerical operations
- Pandas for data management
- JSON for structured output

---

## 📋 Requirements

### Minimum
```bash
pip install tensorflow numpy pandas matplotlib seaborn
```

### Optional (for NPU)
```bash
pip install tflite-runtime
```

### System Requirements
- Python 3.7+
- TensorFlow 2.x
- For GPU: NVIDIA GPU with CUDA support
- For NPU: Compatible accelerator (Edge TPU, NNAPI, etc.)

---

## 🎓 Usage Scenarios

### 1. Model Optimization
Compare different quantization levels:
```bash
python benchmark_inference.py --model original.h5 --device cpu
python benchmark_inference.py --model quantized.tflite --device cpu
```

### 2. Hardware Selection
Find the best device for deployment:
```bash
python benchmark_inference.py --device all
```

### 3. Performance Monitoring
Track performance across updates:
```bash
python benchmark_inference.py --device gpu --output-dir results/v1.0
python benchmark_inference.py --device gpu --output-dir results/v1.1
```

### 4. Research & Analysis
Generate comprehensive data for papers/reports:
- Detailed JSON for data analysis
- Publication-ready plots
- Statistical significance testing data

---

## 🌟 Highlights

✨ **Complete Solution**: Everything from detection to visualization in one tool
✨ **Production Ready**: Robust error handling and fallbacks
✨ **Easy to Use**: Simple command-line interface
✨ **Comprehensive**: Hardware info + Performance + Accuracy + Visualizations
✨ **Portable**: Works on Linux, macOS, and Windows
✨ **Extensible**: Clean code structure for adding new features
✨ **Well Documented**: 3 documentation files + inline comments

---

## 🚀 Quick Start

1. Navigate to the directory:
   ```bash
   cd /home/rishabh/Desktop/sem3/esw/gesture_control/Old-pipeline
   ```

2. Run the benchmark:
   ```bash
   python benchmark_inference.py --device all
   ```

3. Check the results:
   ```bash
   ls -lh benchmark_results/
   ```

4. View the report:
   ```bash
   cat benchmark_results/device_comparison_*.md
   ```

---

## 📞 Support

For issues or questions:
1. Check `BENCHMARK_README.md` for detailed usage
2. See `EXAMPLE_OUTPUT.md` for expected outputs
3. Refer to `QUICK_REFERENCE.txt` for quick commands

---

## 🎉 Summary

You now have a **professional-grade inference benchmarking tool** that:
- ✅ Tests on CPU, GPU, and NPU
- ✅ Collects comprehensive hardware information
- ✅ Measures exhaustive performance metrics
- ✅ Generates beautiful visualizations
- ✅ Creates detailed reports in multiple formats
- ✅ Provides a final summary table with device models and performance data
- ✅ Includes complete documentation and examples

**Everything you need for comprehensive model performance analysis! 🎯**
