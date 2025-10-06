# Will work on this later

import pandas as pd
from sklearn.model_selection import train_test_split
import os
import sys

def split_csv(input_csv, test_size=0.3, random_state=42):
    # Load dataset
    df = pd.read_csv(input_csv)

    # Extract labels (assumes first column is label)
    labels = df.iloc[:, 0]

    # Stratified split (preserve label ratio)
    train_df, test_df = train_test_split(
        df,
        test_size=test_size,
        stratify=labels,
        random_state=random_state
    )

    # Build output filenames
    base_name = os.path.splitext(os.path.basename(input_csv))[0]
    train_file = f"{base_name}_train.csv"
    test_file = f"{base_name}_test.csv"

    # Save splits
    train_df.to_csv(train_file, index=False)
    test_df.to_csv(test_file, index=False)

    print(f"✅ Data split complete!")
    print(f"Training data saved as: {train_file}")
    print(f"Testing data saved as:  {test_file}")

if __name__ == "__main__":
    if len(sys.argv) != 2:
        print("Usage: python split_dataset.py <input_csv>")
        sys.exit(1)

    input_csv = sys.argv[1]
    split_csv(input_csv)
