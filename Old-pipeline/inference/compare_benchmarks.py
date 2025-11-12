#!/usr/bin/env python3
"""
Benchmark Comparison Tool
Compare different benchmark runs and devices
"""

import pandas as pd
import sys
from pathlib import Path
import matplotlib.pyplot as plt
import seaborn as sns

def compare_devices(db_path="benchmark_complete_data.csv"):
    """Compare performance across different devices"""
    if not Path(db_path).exists():
        print(f"Database not found: {db_path}")
        return
    
    df = pd.read_csv(db_path)
    
    if len(df) == 0:
        print("No data in database")
        return
    
    print("\n" + "=" * 80)
    print("🔍 DEVICE COMPARISON")
    print("=" * 80)
    
    # Group by device
    device_stats = df.groupby('device_type').agg({
        'mean_inference_ms': ['mean', 'min', 'max', 'std'],
        'fps': ['mean', 'min', 'max'],
        'accuracy_percent': ['mean', 'min', 'max']
    }).round(4)
    
    print("\n📊 Performance by Device Type:")
    print(device_stats)
    
    # Find best device
    best_device = df.loc[df['mean_inference_ms'].idxmin()]
    print(f"\n🏆 Best Performance:")
    print(f"   Device: {best_device['device_type']}")
    print(f"   Model: {best_device['cpu_model'] if best_device['device_type'] == 'CPU' else best_device['gpu_model']}")
    print(f"   Inference: {best_device['mean_inference_ms']:.4f} ms")
    print(f"   FPS: {best_device['fps']:.2f}")
    
    # Speed comparison
    if len(df['device_type'].unique()) > 1:
        print(f"\n⚡ Speed Comparison:")
        cpu_avg = df[df['device_type'] == 'CPU']['mean_inference_ms'].mean()
        
        if 'GPU' in df['device_type'].values:
            gpu_avg = df[df['device_type'] == 'GPU']['mean_inference_ms'].mean()
            print(f"   GPU is {cpu_avg/gpu_avg:.2f}x faster than CPU")
        
        if 'NPU' in df['device_type'].values:
            npu_avg = df[df['device_type'] == 'NPU']['mean_inference_ms'].mean()
            print(f"   NPU is {cpu_avg/npu_avg:.2f}x faster than CPU")

def compare_over_time(db_path="benchmark_complete_data.csv"):
    """Show performance trends across runs"""
    if not Path(db_path).exists():
        print(f"Database not found: {db_path}")
        return
    
    df = pd.read_csv(db_path)
    
    if len(df) == 0:
        print("No data in database")
        return
    
    print("\n" + "=" * 80)
    print("📈 PERFORMANCE COMPARISON (First vs Last Run)")
    print("=" * 80)
    
    # Show first vs last run for each device
    for device in df['device_type'].unique():
        device_df = df[df['device_type'] == device]
        
        if len(device_df) < 2:
            print(f"\n{device}: Only one run, need more data for comparison")
            continue
        
        first = device_df.iloc[0]
        last = device_df.iloc[-1]
        
        improvement = ((first['mean_inference_ms'] - last['mean_inference_ms']) 
                      / first['mean_inference_ms'] * 100)
        
        print(f"\n{device}:")
        print(f"   First run:  {first['mean_inference_ms']:.4f} ms")
        print(f"   Last run:   {last['mean_inference_ms']:.4f} ms")
        print(f"   Change:     {improvement:+.2f}%")

def plot_comparison(db_path="benchmark_complete_data.csv", output="device_comparison.png"):
    """Generate comparison plots"""
    if not Path(db_path).exists():
        print(f"Database not found: {db_path}")
        return
    
    df = pd.read_csv(db_path)
    
    if len(df) == 0:
        print("No data in database")
        return
    
    # Create figure with subplots
    fig, axes = plt.subplots(2, 2, figsize=(15, 12))
    fig.suptitle('Benchmark Comparison Across Devices', fontsize=16, fontweight='bold')
    
    # 1. Box plot of inference times
    ax1 = axes[0, 0]
    df.boxplot(column='mean_inference_ms', by='device_type', ax=ax1)
    ax1.set_title('Inference Time Distribution by Device')
    ax1.set_xlabel('Device Type')
    ax1.set_ylabel('Mean Inference Time (ms)')
    plt.sca(ax1)
    plt.xticks(rotation=0)
    
    # 2. FPS comparison
    ax2 = axes[0, 1]
    device_fps = df.groupby('device_type')['fps'].mean().sort_values()
    device_fps.plot(kind='barh', ax=ax2, color='skyblue')
    ax2.set_title('Average FPS by Device')
    ax2.set_xlabel('Frames Per Second')
    ax2.set_ylabel('Device Type')
    
    # 3. Accuracy comparison
    ax3 = axes[1, 0]
    device_acc = df.groupby('device_type')['accuracy_percent'].mean().sort_values()
    device_acc.plot(kind='bar', ax=ax3, color='lightgreen')
    ax3.set_title('Average Accuracy by Device')
    ax3.set_ylabel('Accuracy (%)')
    ax3.set_xlabel('Device Type')
    plt.sca(ax3)
    plt.xticks(rotation=45)
    
    # 4. Performance progression by run number
    ax4 = axes[1, 1]
    for device in df['device_type'].unique():
        device_df = df[df['device_type'] == device].reset_index(drop=True)
        ax4.plot(range(1, len(device_df) + 1), device_df['mean_inference_ms'], 
                marker='o', label=device, linewidth=2)
    ax4.set_title('Inference Time Across Runs')
    ax4.set_xlabel('Run Number')
    ax4.set_ylabel('Mean Inference Time (ms)')
    ax4.legend()
    ax4.grid(True, alpha=0.3)
    
    plt.tight_layout()
    plt.savefig(output, dpi=300, bbox_inches='tight')
    print(f"\n📊 Comparison plot saved to: {output}")

def find_best_runs(db_path="benchmark_complete_data.csv", n=5):
    """Find and display top N best runs"""
    if not Path(db_path).exists():
        print(f"Database not found: {db_path}")
        return
    
    df = pd.read_csv(db_path)
    
    if len(df) == 0:
        print("No data in database")
        return
    
    print("\n" + "=" * 80)
    print(f"🏆 TOP {n} BEST RUNS")
    print("=" * 80)
    
    # Sort by inference time (lower is better)
    best = df.nsmallest(n, 'mean_inference_ms')
    
    print(f"\n{'Rank':<6} {'Device':<8} {'Model':<40} {'Time(ms)':<12} {'FPS':<10}")
    print("-" * 80)
    
    for idx, (_, row) in enumerate(best.iterrows(), 1):
        model = row['gpu_model'] if row['device_type'] == 'GPU' and row['gpu_model'] != 'None' else row['cpu_model']
        model = model[:38] + '..' if len(str(model)) > 40 else model
        
        print(f"{idx:<6} {row['device_type']:<8} {model:<40} "
              f"{row['mean_inference_ms']:<12.4f} {row['fps']:<10.2f}")
    
    print("=" * 80)

def main():
    """Main function"""
    db_path = "benchmark_complete_data.csv"
    
    if not Path(db_path).exists():
        print(f"❌ Database file not found: {db_path}")
        print("Run a benchmark first to create the database.")
        return
    
    print("\n" + "=" * 80)
    print("🔬 BENCHMARK COMPARISON TOOL")
    print("=" * 80)
    
    # Load and show basic info
    df = pd.read_csv(db_path)
    print(f"\nDatabase: {db_path}")
    print(f"Total runs: {len(df)}")
    print(f"Devices tested: {', '.join(df['device_type'].unique())}")
    
    # Run all comparisons
    compare_devices(db_path)
    compare_over_time(db_path)
    find_best_runs(db_path, n=5)
    
    # Generate plots
    try:
        plot_comparison(db_path)
    except Exception as e:
        print(f"\n⚠️  Could not generate plots: {e}")
    
    print("\n" + "=" * 80)
    print("✅ Comparison complete!")
    print("=" * 80)

if __name__ == "__main__":
    main()
