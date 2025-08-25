import cv2
import mediapipe as mp
import numpy as np
from tensorflow.keras.models import load_model

model = load_model("gesture_model.h5")
label_map = np.load("label_map.npy", allow_pickle=True).item()
inv_label_map = {v: k for k, v in label_map.items()}

mp_hands = mp.solutions.hands

def extract_features(results):
    data = []
    if results.multi_hand_landmarks:
        hands_data = {}
        for lm, handedness in zip(results.multi_hand_landmarks, results.multi_handedness):
            coords = []
            for p in lm.landmark:
                coords.extend([p.x, p.y, p.z])
            hands_data[handedness.classification[0].label] = coords
        data.extend(hands_data.get("Left", [0]*63))
        data.extend(hands_data.get("Right", [0]*63))
    else:
        data = [0]*126
    return np.array(data)

def predict_real_time():
    cap = cv2.VideoCapture(0)
    with mp_hands.Hands(max_num_hands=2, min_detection_confidence=0.7, min_tracking_confidence=0.7) as hands:
        while cap.isOpened():
            ret, frame = cap.read()
            if not ret:
                break

            frame = cv2.flip(frame, 1)
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            result = hands.process(rgb)

            features = extract_features(result).reshape(1, -1)
            pred = model.predict(features, verbose=0)
            label = inv_label_map[np.argmax(pred)]

            cv2.putText(frame, label, (50,50),
                        cv2.FONT_HERSHEY_SIMPLEX, 1, (0,255,0), 2)
            cv2.imshow("Gesture Prediction", frame)

            if cv2.waitKey(1) & 0xFF == 27:
                break

    cap.release()
    cv2.destroyAllWindows()

if __name__ == "__main__":
    predict_real_time()
