import numpy as np
import pandas as pd
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import Dense, Dropout
from tensorflow.keras.utils import to_categorical
from sklearn.model_selection import train_test_split

DATA_FILE = "gestures.csv"

def train_model():
    df = pd.read_csv(DATA_FILE)
    labels = df.iloc[:, 0].values
    features = df.iloc[:, 1:].values

    unique_labels = list(set(labels))
    label_map = {label: idx for idx, label in enumerate(unique_labels)}
    y = np.array([label_map[label] for label in labels])
    y = to_categorical(y)

    X_train, X_test, y_train, y_test = train_test_split(features, y, test_size=0.2, random_state=42)

    model = Sequential([
        Dense(128, activation='relu', input_shape=(features.shape[1],)),
        Dropout(0.3),
        Dense(64, activation='relu'),
        Dropout(0.2),
        Dense(len(unique_labels), activation='softmax')
    ])

    model.compile(optimizer='adam', loss='categorical_crossentropy', metrics=['accuracy'])
    model.fit(X_train, y_train, epochs=20, validation_data=(X_test, y_test))

    model.save("gesture_model.h5")
    np.save("label_map.npy", label_map)
    print("✅ Model trained and saved as gesture_model.h5")

if __name__ == "__main__":
    train_model()
