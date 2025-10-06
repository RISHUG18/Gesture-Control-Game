import numpy as np
import pandas as pd

# Ignore the Pylance warning 
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import Dense, Dropout
from tensorflow.keras.utils import to_categorical
from tensorflow.keras import Input


from sklearn.model_selection import train_test_split


def load_and_merge_csv(files):
    """Load multiple CSV files and merge into a single DataFrame."""
    df_list = [pd.read_csv(f) for f in files]
    df = pd.concat(df_list, ignore_index=True)
    return df

def prepare_data(df):
    """Split features and labels, encode labels, return X, y, and label map."""
    labels = df.iloc[:, 0].values
    features = df.iloc[:, 1:].values

    unique_labels = sorted(set(labels))
    label_map = {label: idx for idx, label in enumerate(unique_labels)}
    y = np.array([label_map[label] for label in labels])
    y = to_categorical(y)

    return features, y, label_map

# Set the constants here 
def build_and_train_model(X, y, base_name,label_map, epochs=20, ):
    """Build, train, and save a Keras model along with the label map."""
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42
    )

    model = Sequential([
        Input(shape=(X.shape[1],)),
        Dense(128, activation='relu'),
        Dropout(0.3),
        Dense(64, activation='relu'),
        Dropout(0.2),
        Dense(y.shape[1], activation='softmax')
    ])

    model.compile(optimizer='adam', loss='categorical_crossentropy', metrics=['accuracy'])
    model.fit(X_train, y_train, epochs=epochs, validation_data=(X_test, y_test))

    # Save model and label map
    model_file = f"{base_name}.keras"
    labels_file = f"{base_name}_labels.npy"
    model.save(model_file)
    np.save(labels_file, label_map)

    print(f"✅ Model saved as {model_file}")
    print(f"✅ Label map saved as {labels_file}")

if __name__ == "__main__":
    print()
    files_input = input("Enter CSV file paths separated by commas: ").strip()
    data_files = [f.strip() for f in files_input.split(",")]
    base_name = input("Enter the base name for the model and labels: ").strip()
    print()

    df = load_and_merge_csv(data_files)
    X, y, label_map = prepare_data(df)
    build_and_train_model(X, y, base_name, label_map)
