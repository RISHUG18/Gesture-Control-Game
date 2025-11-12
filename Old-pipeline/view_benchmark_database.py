#!/usr/bin/env python3
"""
View Benchmark Database
Simple tool to view the persistent benchmark database
"""

import pandas as pd
import sys
from pathlib import Path
from benchmark_database import BenchmarkDatabase

def main():
    db_path = "benchmark_complete_data.csv"
    
    if not Path(db_path).exists():
        print(f"Database file not found: {db_path}")
        print("Run a benchmark first to create the database.")
        return
    
    db = BenchmarkDatabase(db_path)
    
    # Show summary
    db.print_summary()
    
    # Show recent results
    print()
    db.print_recent_results(n=20)
    
    # Option to export
    print("\n" + "=" * 80)
    print(f"Full database available at: {Path(db_path).absolute()}")
    print("=" * 80)
    
    # Show statistics
    df = pd.read_csv(db_path)
    if len(df) > 0:
        print("\n📊 STATISTICS BY DEVICE")
        print("=" * 80)
        
        for device in df['device_type'].unique():
            device_df = df[df['device_type'] == device]
            print(f"\n{device}:")
            print(f"  Total Runs: {len(device_df)}")
            print(f"  Avg Mean Inference: {device_df['mean_inference_ms'].mean():.4f} ms")
            print(f"  Best Performance: {device_df['mean_inference_ms'].min():.4f} ms")
            print(f"  Worst Performance: {device_df['mean_inference_ms'].max():.4f} ms")
            print(f"  Avg FPS: {device_df['fps'].mean():.2f}")
            print(f"  Avg Accuracy: {device_df['accuracy_percent'].mean():.2f}%")

if __name__ == "__main__":
    main()
