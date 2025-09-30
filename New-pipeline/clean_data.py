import pandas as pd
import numpy as np

def clean_gesture_data(input_file, output_file):
    # Load CSV
    df = pd.read_csv(input_file)

    print(f"[INFO] Original rows: {len(df)}")

    # 1) Remove rows where all features (except label) are zero
    features = df.iloc[:, 1:]  # skip first column (label)
    non_zero_mask = ~(features.eq(0).all(axis=1))
    df = df[non_zero_mask]

    print(f"[INFO] After removing all-zero rows: {len(df)}")

    # 2) Remove duplicate rows
    df = df.drop_duplicates()
    print(f"[INFO] After removing duplicates: {len(df)}")

    # Save cleaned CSV
    df.to_csv(output_file, index=False)
    print(f"✅ Cleaned data saved to {output_file}")


if __name__ == "__main__":
    input_file = input("Enter the input CSV file path: ").strip()
    output_file = input("Enter the output CSV file path: ").strip()
    clean_gesture_data(input_file, output_file)
