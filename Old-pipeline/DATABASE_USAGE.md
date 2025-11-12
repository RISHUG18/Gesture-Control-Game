# Benchmark Database Usage Guide

## Overview
The benchmark system now includes a **persistent database** that accumulates results across multiple runs instead of generating new files each time.

## Database File
- **Location**: `benchmark_complete_data.csv`
- **Format**: CSV with 25 columns
- **Behavior**: Automatically created on first run, then appends new results

## Database Schema

Each benchmark run adds **one row per device** with:

### Hardware Information
- `timestamp` - Unix timestamp
- `date` - Date (YYYY-MM-DD)
- `time` - Time (HH:MM:SS)
- `device_type` - CPU/GPU/NPU
- `cpu_model` - Processor model name
- `gpu_model` - Graphics card model
- `npu_model` - Neural processor model
- `ram_gb` - Total RAM in GB
- `platform` - Operating system

### Software Environment
- `tensorflow_version` - TensorFlow version
- `python_version` - Python version

### Model Information
- `model_file` - Model filename
- `model_type` - h5 or tflite
- `dataset_samples` - Number of test samples

### Performance Metrics
- `mean_inference_ms` - Average inference time
- `median_inference_ms` - Median inference time
- `std_inference_ms` - Standard deviation
- `min_inference_ms` - Fastest inference
- `max_inference_ms` - Slowest inference
- `p95_inference_ms` - 95th percentile
- `p99_inference_ms` - 99th percentile
- `fps` - Frames per second

### Accuracy Metrics
- `accuracy_percent` - Overall accuracy %
- `total_correct` - Correct predictions
- `total_samples` - Total predictions

## Usage

### 1. Run Benchmark (Creates/Updates Database)

```bash
# Benchmark on all available devices
python benchmark_inference.py --device all

# Benchmark on specific device
python benchmark_inference.py --device cpu
python benchmark_inference.py --device gpu
python benchmark_inference.py --device npu

# Custom model
python benchmark_inference.py --device cpu --model my_model.h5
```

**Each run automatically:**
- ✓ Creates database if it doesn't exist
- ✓ Appends new results (one row per device)
- ✓ Shows last 10 runs in console
- ✓ Updates CSV file

### 2. View Database

```bash
# Quick view of database
python view_benchmark_database.py
```

**Shows:**
- Database summary (total runs, date range, devices tested)
- Recent 20 results in formatted table
- Statistics by device type (avg performance, best/worst runs)

### 3. Manual Analysis

```python
import pandas as pd

# Load database
df = pd.read_csv('benchmark_complete_data.csv')

# View all results
print(df)

# Filter by device
cpu_results = df[df['device_type'] == 'CPU']
gpu_results = df[df['device_type'] == 'GPU']

# Compare different dates
recent = df[df['date'] == '2025-01-28']
older = df[df['date'] == '2025-01-27']

# Find best performance
best_run = df.loc[df['mean_inference_ms'].idxmin()]
print(f"Best performance: {best_run['mean_inference_ms']:.4f} ms on {best_run['device_type']}")

# Average by device
avg_by_device = df.groupby('device_type')['mean_inference_ms'].mean()
print(avg_by_device)
```

## Example Workflow

### Day 1: Initial Benchmark
```bash
python benchmark_inference.py --device all
```
**Result**: Creates `benchmark_complete_data.csv` with 3 rows (CPU, GPU, NPU)

### Day 2: After Code Optimization
```bash
python benchmark_inference.py --device all
```
**Result**: Adds 3 new rows to existing database (now 6 total rows)

### Day 3: View Progress
```bash
python view_benchmark_database.py
```
**Shows**: All 6 runs with statistics comparing performance over time

### Day 4: After Hardware Upgrade
```bash
python benchmark_inference.py --device gpu
```
**Result**: Adds 1 new row with new GPU model info (now 7 total rows)

## Database Output Examples

### Console Output (after each run)
```
📋 RECENT BENCHMARK RESULTS (Last 10 runs)
================================================================================
#    | Date        | Time      | Device | Processor/GPU Model              | Mean(ms)   | FPS        | Accuracy  
--------------------------------------------------------------------------------
1    | 2025-01-28  | 14:23:15  | CPU    | Intel Core i7-10750H @ 2.60GHz  | 12.3456    | 81.00      | 95.50%
2    | 2025-01-28  | 14:24:32  | GPU    | NVIDIA GeForce GTX 1650          | 3.2145     | 311.06     | 95.50%
3    | 2025-01-29  | 09:15:42  | CPU    | Intel Core i7-10750H @ 2.60GHz  | 11.8902    | 84.10      | 96.20%
================================================================================
```

### CSV Database Structure
```csv
timestamp,date,time,device_type,cpu_model,gpu_model,...,mean_inference_ms,fps,accuracy_percent
1738062195,2025-01-28,14:23:15,CPU,Intel Core i7-10750H,None,...,12.3456,81.00,95.50
1738062272,2025-01-28,14:24:32,GPU,Intel Core i7-10750H,NVIDIA GeForce GTX 1650,...,3.2145,311.06,95.50
1738132542,2025-01-29,09:15:42,CPU,Intel Core i7-10750H,None,...,11.8902,84.10,96.20
```

## Benefits

### ✅ No More Scattered Files
- Old: `results_20250128_142315/`, `results_20250128_142432/`, etc.
- New: Single `benchmark_complete_data.csv` with all runs

### ✅ Easy Comparison
- Compare performance across dates
- Track improvements after optimizations
- See hardware impact on performance

### ✅ Historical Analysis
- View trends over time
- Identify best configurations
- Document hardware changes

### ✅ Simple Queries
- Use pandas for custom analysis
- Filter by device, date, model type
- Export to Excel/charts

## Tips

1. **Run regularly** to build historical data
2. **Add comments** by editing CSV (add a notes column if needed)
3. **Back up** the CSV file periodically
4. **Export** to Google Sheets or Excel for advanced charting
5. **Share** the CSV file with your team

## Advanced: Custom Queries

### Compare two specific runs
```python
import pandas as pd
df = pd.read_csv('benchmark_complete_data.csv')

# Get runs by timestamp
run1 = df[df['timestamp'] == 1738062195]
run2 = df[df['timestamp'] == 1738132542]

improvement = ((run1['mean_inference_ms'].values[0] - run2['mean_inference_ms'].values[0]) 
               / run1['mean_inference_ms'].values[0] * 100)
print(f"Performance improved by {improvement:.2f}%")
```

### Generate custom report
```python
import pandas as pd
import matplotlib.pyplot as plt

df = pd.read_csv('benchmark_complete_data.csv')

# Plot performance over time
plt.figure(figsize=(12, 6))
for device in df['device_type'].unique():
    device_df = df[df['device_type'] == device].sort_values('timestamp')
    plt.plot(device_df['date'], device_df['mean_inference_ms'], 
             marker='o', label=device)

plt.xlabel('Date')
plt.ylabel('Mean Inference Time (ms)')
plt.title('Performance Over Time by Device')
plt.legend()
plt.xticks(rotation=45)
plt.tight_layout()
plt.savefig('performance_history.png')
```

## Troubleshooting

### Database not updating
- Check write permissions in directory
- Ensure script completed successfully
- Look for error messages in console

### Wrong data in database
- Delete `benchmark_complete_data.csv` and re-run
- Or manually edit CSV file (be careful with format)

### Want to start fresh
```bash
rm benchmark_complete_data.csv
python benchmark_inference.py --device all
```

### Export to Excel
```python
import pandas as pd
df = pd.read_csv('benchmark_complete_data.csv')
df.to_excel('benchmark_results.xlsx', index=False)
```

---

**Database location**: `/home/rishabh/Desktop/sem3/esw/gesture_control/Old-pipeline/benchmark_complete_data.csv`
