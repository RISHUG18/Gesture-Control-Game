import numpy as np
import pandas as pd
import os
import sys
import re

def get_inference_latency(log_file_path):
    """
    Parses the SNPE diagnostics log file to extract the average inference time.
    This version is more robust, handles potential encoding errors, and checks
    for multiple possible log formats.

    Args:
        log_file_path (str): Path to the SNPEDiag.log file.

    Returns:
        float: The average inference time in milliseconds, or -1.0 if not found.
    """
    if not os.path.exists(log_file_path):
        print(f"  - Log file not found: {log_file_path}", file=sys.stderr)
        return -1.0
    
    try:
        # Open with error handling for different encodings
        with open(log_file_path, 'r', encoding='utf-8', errors='ignore') as f:
            log_content = f.read()

        # Pattern 1: Standard "Total Inference Time"
        total_time_match = re.search(r"Total Inference Time\s*=\s*([\d.]+)\s*ms", log_content)
        
        # Pattern 2: A different common format "Total time:"
        if not total_time_match:
            total_time_match = re.search(r"Total time:\s*([\d.]+)\s*ms", log_content)

        if total_time_match:
            total_time_ms = float(total_time_match.group(1))
            
            # Find the number of inferences to calculate the average
            count_match = re.search(r"Successful inferences\s*:\s*(\d+)", log_content)
            if count_match:
                num_inferences = int(count_match.group(1))
                if num_inferences > 0:
                    return total_time_ms / num_inferences
            else:
                # If count is not found, it might be a single inference log
                return total_time_ms
        else:
            print(f"  - Could not find latency information in {os.path.basename(log_file_path)}", file=sys.stderr)
            
        return -1.0
    except Exception as e:
        print(f"  - Error parsing log file {os.path.basename(log_file_path)}: {e}", file=sys.stderr)
        return -1.0

def calculate_accuracy(output_dir, test_csv_path, label_map, inv_label_map, verbose=False):
    """
    Analyzes the raw output from snpe-net-run by dynamically finding the .raw
    file, compares it to the ground truth, and calculates accuracy.

    Args:
        output_dir (str): The path to the output directory.
        test_csv_path (str): The path to the test data CSV with correct labels.
        label_map (dict): The dictionary mapping gesture names to integer indices.
        inv_label_map (dict): The inverse mapping from indices to names.
        verbose (bool): If True, prints a sample-by-sample comparison for the first few items.

    Returns:
        float: The accuracy of the predictions, or -1.0 if an error occurs.
    """
    try:
        ground_truth_df = pd.read_csv(test_csv_path, header=None)
        true_labels_by_index = [label_map[label] for label in ground_truth_df.iloc[:, 0]]
        true_labels_by_name = list(ground_truth_df.iloc[:, 0])
    except Exception as e:
        print(f"Error loading ground truth data: {e}", file=sys.stderr)
        return -1.0

    correct_predictions = 0
    total_predictions = len(true_labels_by_index)
    
    if verbose:
        print("  --- Accuracy Sample Check ---")

    for i in range(total_predictions):
        result_dir = os.path.join(output_dir, f'Result_{i}')
        found_raw_file = None

        if os.path.isdir(result_dir):
            for root, _, files in os.walk(result_dir):
                for file in files:
                    if file.endswith('.raw'):
                        found_raw_file = os.path.join(root, file)
                        break
                if found_raw_file:
                    break
        
        if not found_raw_file:
            if verbose and i < 5: # Only print for the first few to avoid clutter
                print(f"    - Sample {i}: FAILED (Raw file not found)")
            continue

        prediction_vector = np.fromfile(found_raw_file, dtype=np.float32)
        if prediction_vector.size == 0:
            if verbose and i < 5:
                print(f"    - Sample {i}: FAILED (Raw file is empty)")
            continue
            
        predicted_index = np.argmax(prediction_vector)
        
        is_correct = (predicted_index == true_labels_by_index[i])
        if is_correct:
            correct_predictions += 1
        
        if verbose and i < 5: # Only print for the first 5 samples
            true_name = true_labels_by_name[i]
            predicted_name = inv_label_map.get(predicted_index, "Unknown")
            status = "CORRECT" if is_correct else "INCORRECT"
            print(f"    - Sample {i}: Predicted='{predicted_name}', True='{true_name}' -> {status}")

    if verbose:
        print("  ---------------------------\n")

    accuracy = (correct_predictions / total_predictions) * 100 if total_predictions > 0 else 0
    return accuracy

if __name__ == "__main__":
    # --- Configuration ---
    BASE_DIR = 'work_dir'
    TEST_CSV_PATH = 'gestures_test.csv'
    LABELS_NPY_PATH = 'mymodel_labels.npy'
    VERBOSE_ACCURACY_CHECK = True # Set to False to disable sample-by-sample logging

    BENCHMARKS = [
        {"name": "CPU (fp32)", "dir": "output_cpu_fp32"},
        {"name": "GPU (fp32)", "dir": "output_gpu_fp32"},
        {"name": "GPU (fp16)", "dir": "output_gpu_fp16"},
        {"name": "NPU (int8)", "dir": "output_npu_int8"},
        {"name": "NPU (w8a16)", "dir": "output_npu_w8a16"},
    ]
    # -------------------

    # --- Verification ---
    if not os.path.exists(LABELS_NPY_PATH):
        print(f"Error: Label map file not found at '{LABELS_NPY_PATH}'", file=sys.stderr)
        sys.exit(1)
    if not os.path.exists(TEST_CSV_PATH):
        print(f"Error: Test CSV file not found at '{TEST_CSV_PATH}'", file=sys.stderr)
        sys.exit(1)
    if not os.path.isdir(BASE_DIR):
        print(f"Error: Base results directory '{BASE_DIR}' not found. Did you run 'adb pull'?", file=sys.stderr)
        sys.exit(1)
        
    label_map = np.load(LABELS_NPY_PATH, allow_pickle=True).item()
    inv_label_map = {v: k for k, v in label_map.items()}
    
    # --- Analysis ---
    results = []
    print("\n--- Starting Analysis ---")
    for bench in BENCHMARKS:
        full_dir_path = os.path.join(BASE_DIR, bench['dir'])
        log_file_options = [os.path.join(full_dir_path, 'SNPEDiag_0.log'), os.path.join(full_dir_path, 'SNPEDiag.log')]
        
        log_file = None
        for option in log_file_options:
            if os.path.exists(option):
                log_file = option
                break

        print(f"\nAnalyzing {bench['name']}...")
        if not os.path.isdir(full_dir_path):
            print(f"  - Directory not found. Skipping.")
            results.append({"name": bench['name'], "accuracy": -1, "latency": -1})
            continue

        accuracy = calculate_accuracy(full_dir_path, TEST_CSV_PATH, label_map, inv_label_map, verbose=VERBOSE_ACCURACY_CHECK)
        latency = get_inference_latency(log_file) if log_file else -1.0
        
        results.append({"name": bench['name'], "accuracy": accuracy, "latency": latency})

    # --- Final Report ---
    print("\n" + "="*60)
    print(" " * 18 + "Benchmark Analysis Results")
    print("="*60)
    print(f"{'Test Case':<25} | {'Accuracy (%)':<15} | {'Avg. Latency (ms/inf)'}")
    print("-" * 60)
    
    for res in results:
        acc_str = f"{res['accuracy']:.2f}%" if res['accuracy'] >= 0 else "FAILED"
        lat_str = f"{res['latency']:.4f}" if res['latency'] >= 0 else "N/A"
        print(f"{res['name']:<25} | {acc_str:<15} | {lat_str}")
        
    print("-" * 60)

