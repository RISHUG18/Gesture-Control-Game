import cv2
import mediapipe as mp
import csv
import numpy as np

mp_hands = mp.solutions.hands

GESTURE_LABEL = "Acc+Right"   # 👈 change this per gesture while recording
OUTPUT_FILE = "gestures.csv"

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
    return data

def collect_data():
    cap = cv2.VideoCapture(0)
    with mp_hands.Hands(max_num_hands=2, min_detection_confidence=0.7, min_tracking_confidence=0.7) as hands:
        with open(OUTPUT_FILE, "a", newline="") as f:
            writer = csv.writer(f)
            while cap.isOpened():
                ret, frame = cap.read()
                if not ret:
                    break

                frame = cv2.flip(frame, 1)
                rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
                result = hands.process(rgb)

                features = extract_features(result)
                if features:
                    row = [GESTURE_LABEL] + features
                    writer.writerow(row)
                    cv2.putText(frame, f"Recording {GESTURE_LABEL}", (50,50),
                                cv2.FONT_HERSHEY_SIMPLEX, 1, (0,255,0), 2)

                cv2.imshow("Collecting Data", frame)
                if cv2.waitKey(1) & 0xFF == 27:
                    break
    cap.release()
    cv2.destroyAllWindows()

if __name__ == "__main__":
    collect_data()
