# Inference Time Benchmark Tool

A comprehensive benchmarking tool for gesture recognition models with support for CPU, GPU, and NPU acceleration.

## Features

- ✅ **Multi-Device Support**: Benchmark on CPU, GPU, NPU, or all available devices
- ✅ **Comprehensive Metrics**: Mean, median, std, min, max, p95, p99 inference times
- ✅ **Per-Gesture Analysis**: Detailed statistics for each gesture class
- ✅ **Visual Reports**: Automatic generation of plots and graphs
- ✅ **Multiple Output Formats**: Markdown reports, JSON data, CSV results
- ✅ **Device Comparison**: When using `--device all`, generates comparison reports
- ✅ **Model Support**: Works with both Keras (.h5) and TensorFlow Lite (.tflite) models

## Requirements

```bash
pip install tensorflow numpy pandas matplotlib seaborn
```

Optional (for NPU support):
```bash
pip install tflite-runtime  # For Edge TPU support
```

## Usage

### Basic Usage (CPU only)

```bash
python benchmark_inference.py
```

### Benchmark on GPU

```bash
python benchmark_inference.py --device gpu
```

### Benchmark on NPU

```bash
python benchmark_inference.py --device npu
```

### Benchmark on ALL Available Devices

```bash
python benchmark_inference.py --device all
```

This will run the benchmark on all detected devices (CPU, GPU, NPU) and generate a comparison report.

### Custom Model and Dataset

```bash
python benchmark_inference.py \
    --model gesture_model.h5 \
    --device all \
    --label-map label_map.npy \
    --dataset gestures.csv \
    --output-dir my_benchmark_results
```

## Command Line Arguments

| Argument | Default | Description |
|----------|---------|-------------|
| `--model` | `your_model.tflite` | Path to model file (.h5 or .tflite) |
| `--device` | `cpu` | Device to use: `cpu`, `gpu`, `npu`, or `all` |
| `--label-map` | `label_map.npy` | Path to label map file |
| `--dataset` | `gestures.csv` | Path to dataset CSV file |
| `--output-dir` | `benchmark_results` | Output directory for results |

## Output Files

The tool generates comprehensive outputs in the specified output directory:

### 1. Markdown Reports

- **`inference_benchmark_report_[device]_[timestamp].md`**: Detailed report with all statistics
- **`device_comparison_[timestamp].md`**: Comparison across devices (when using `--device all`)

### 2. Visualization Plots

- **`inference_time_distribution.png`**: Histogram, box plot, time series, and CDF
- **`per_gesture_inference_times.png`**: Bar plots and violin plots per gesture
- **`inference_time_heatmap.png`**: Heatmap showing variation across samples
- **`statistics_comparison.png`**: Comparison of all metrics per gesture
- **`device_comparison.png`**: Performance comparison across devices

### 3. Data Files

- **`benchmark_results_[device]_[timestamp].json`**: Complete results in JSON format
- **`detailed_results_[device]_[timestamp].csv`**: Per-sample predictions and timings

## Example Output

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

Will benchmark on all available devices: CPU, GPU

================================================================================
BENCHMARKING ON: CPU
================================================================================

Loading TFLITE model from your_model.tflite...
Target device: CPU
TFLite model loaded successfully
Dataset loaded: 2214 samples
Gestures: ['Accelerate', 'Left', 'Right', 'Stop', ...]

Starting benchmark with 10 warmup runs...
Running warmup predictions...

Running benchmark on full dataset...
Processed 100/2214 samples...
Processed 200/2214 samples...
...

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
```

## Performance Metrics Explained

- **Mean**: Average inference time across all samples
- **Median**: Middle value when all times are sorted
- **Std**: Standard deviation (variability in timing)
- **Min/Max**: Fastest and slowest inference times
- **P95/P99**: 95th and 99th percentile (worst case for 5% and 1% of samples)
- **FPS**: Frames per second (1000 ms / mean time)
- **Accuracy**: Percentage of correct predictions

## Device Support

### CPU
- Always available
- No special configuration needed
- Good baseline for comparison

### GPU (NVIDIA CUDA)
- Requires: NVIDIA GPU with CUDA support
- Requires: `tensorflow-gpu` or TensorFlow 2.x with GPU support
- Automatically detected and configured
- Typically 2-10x faster than CPU

### NPU (Neural Processing Unit)
- Supported devices:
  - Google Edge TPU (Coral)
  - Qualcomm NPU (via NNAPI on Android)
  - Intel Neural Compute Stick
- Requires device-specific drivers and delegates
- Best for edge deployment scenarios

## Tips for Best Results

1. **Close other applications** during benchmarking for accurate timing
2. **Run warmup** (automatically done) to exclude model loading time
3. **Use `--device all`** to compare performance across devices
4. **Check GPU memory** if you get OOM errors with GPU
5. **For NPU**, ensure proper drivers and delegates are installed

## Troubleshooting

### GPU not detected
```bash
# Check CUDA installation
nvidia-smi

# Verify TensorFlow sees the GPU
python -c "import tensorflow as tf; print(tf.config.list_physical_devices('GPU'))"
```

### Out of Memory on GPU
- Reduce batch size (modify warmup_runs parameter)
- Enable memory growth (automatically done in the script)

### NPU delegate not loading
- Install tflite-runtime: `pip install tflite-runtime`
- Check device-specific requirements (e.g., libedgetpu.so for Coral)

## Advanced Usage

### Modify Warmup Runs

Edit the script to change warmup iterations:
```python
benchmark.run_benchmark(warmup_runs=20)  # Default is 10
```

### Custom Output Format

The tool generates:
- Markdown reports for human reading
- JSON for programmatic access
- CSV for spreadsheet analysis
- PNG plots for presentations

## Contributing

Feel free to extend the script with:
- Additional metrics
- More visualization types
- Support for other accelerators
- Batch inference testing

## License

See parent repository license.
