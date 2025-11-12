"""
Benchmark Database Manager
Maintains a persistent CSV database of all benchmark runs with device information
"""

import pandas as pd
import json
from pathlib import Path
from datetime import datetime
import platform

class BenchmarkDatabase:
    """Manage persistent benchmark results database"""
    
    def __init__(self, db_path="benchmark_complete_data.csv"):
        """Initialize database manager"""
        self.db_path = Path(db_path)
        self.ensure_database_exists()
    
    def ensure_database_exists(self):
        """Create database file with headers if it doesn't exist"""
        if not self.db_path.exists():
            # Create with headers
            headers = [
                'device_type',
                'cpu_model',
                'gpu_model',
                'npu_model',
                'ram_gb',
                'platform',
                'model_file',
                'model_type',
                'dataset_samples',
                'mean_inference_ms',
                'median_inference_ms',
                'std_inference_ms',
                'min_inference_ms',
                'max_inference_ms',
                'p95_inference_ms',
                'p99_inference_ms',
                'fps',
                'accuracy_percent',
                'total_correct',
                'total_samples'
            ]
            df = pd.DataFrame(columns=headers)
            df.to_csv(self.db_path, index=False)
            print(f"Created new database: {self.db_path}")
    
    def add_benchmark_result(self, result_data):
        """
        Add a new benchmark result to the database
        
        Args:
            result_data: Dictionary containing benchmark results
        """
        # Load existing data
        df = pd.read_csv(self.db_path)
        
        # Create new row
        new_row = {
            'device_type': result_data.get('device_type', 'CPU').upper(),
            'cpu_model': result_data.get('cpu_model', 'Unknown'),
            'gpu_model': result_data.get('gpu_model', 'None'),
            'npu_model': result_data.get('npu_model', 'None'),
            'ram_gb': result_data.get('ram_gb', 'Unknown'),
            'platform': result_data.get('platform', platform.platform()),
            'model_file': result_data.get('model_file', 'Unknown'),
            'model_type': result_data.get('model_type', 'Unknown'),
            'dataset_samples': result_data.get('dataset_samples', 0),
            'mean_inference_ms': result_data.get('mean_inference_ms', 0.0),
            'median_inference_ms': result_data.get('median_inference_ms', 0.0),
            'std_inference_ms': result_data.get('std_inference_ms', 0.0),
            'min_inference_ms': result_data.get('min_inference_ms', 0.0),
            'max_inference_ms': result_data.get('max_inference_ms', 0.0),
            'p95_inference_ms': result_data.get('p95_inference_ms', 0.0),
            'p99_inference_ms': result_data.get('p99_inference_ms', 0.0),
            'fps': result_data.get('fps', 0.0),
            'accuracy_percent': result_data.get('accuracy_percent', 0.0),
            'total_correct': result_data.get('total_correct', 0),
            'total_samples': result_data.get('total_samples', 0)
        }
        
        # Append new row
        df = pd.concat([df, pd.DataFrame([new_row])], ignore_index=True)
        
        # Save back to CSV
        df.to_csv(self.db_path, index=False)
        print(f"\n✓ Benchmark result added to database: {self.db_path}")
    
    def get_all_results(self):
        """Get all benchmark results"""
        return pd.read_csv(self.db_path)
    
    def get_latest_results(self, n=5):
        """Get the n most recent results"""
        df = pd.read_csv(self.db_path)
        return df.tail(n)
    
    def get_results_by_device(self, device_type):
        """Get all results for a specific device type"""
        df = pd.read_csv(self.db_path)
        return df[df['device_type'] == device_type.upper()]
    
    def print_summary(self):
        """Print a summary of the database"""
        df = pd.read_csv(self.db_path)
        
        if len(df) == 0:
            print("Database is empty.")
            return
        
        print("\n" + "=" * 120)
        print(" " * 45 + "BENCHMARK DATABASE SUMMARY")
        print("=" * 120)
        print(f"\nTotal benchmark runs: {len(df)}")
        print(f"Database location: {self.db_path.absolute()}")
        
        # Group by device
        if 'device_type' in df.columns:
            device_counts = df['device_type'].value_counts()
            print("\nRuns by device:")
            for device, count in device_counts.items():
                print(f"  {device}: {count} runs")
        
        print("=" * 120)
    
    def print_recent_results(self, n=10):
        """Print the most recent n results in a table format"""
        df = pd.read_csv(self.db_path)
        
        if len(df) == 0:
            print("No results in database yet.")
            return
        
        recent = df.tail(n)
        
        print("\n" + "=" * 120)
        print(" " * 45 + f"RECENT BENCHMARK RESULTS (Last {min(n, len(df))})")
        print("=" * 120)
        
        # Print table header
        header = (f"{'#':<4} | {'Device':<8} | {'Processor/GPU Model':<40} | "
                 f"{'Mean(ms)':<10} | {'FPS':<10} | {'Accuracy':<10}")
        print(header)
        print("-" * 120)
        
        # Print rows
        for idx, row in recent.iterrows():
            # Determine which model to show based on device
            if row['device_type'] == 'GPU' and row['gpu_model'] != 'None':
                model = row['gpu_model'][:38] + "..." if len(str(row['gpu_model'])) > 40 else row['gpu_model']
            elif row['device_type'] == 'NPU' and row['npu_model'] != 'None':
                model = row['npu_model'][:38] + "..." if len(str(row['npu_model'])) > 40 else row['npu_model']
            else:
                model = str(row['cpu_model'])[:38] + "..." if len(str(row['cpu_model'])) > 40 else str(row['cpu_model'])
            
            row_str = (f"{idx+1:<4} | {row['device_type']:<8} | "
                      f"{model:<40} | {row['mean_inference_ms']:<10.4f} | {row['fps']:<10.2f} | "
                      f"{row['accuracy_percent']:<9.2f}%")
            print(row_str)
        
        print("=" * 120)
