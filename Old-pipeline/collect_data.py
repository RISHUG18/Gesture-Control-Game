import cv2
import mediapipe as mp
import csv
import numpy as np
import os
from datetime import datetime

mp_hands = mp.solutions.hands

GESTURE_LABEL = "Stop+Left"   # 👈 change this per gesture while recording
OUTPUT_FILE = "gestures.csv"
GESTURES_DIR = "gestures"  # Base directory for storing images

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
    # Create gesture-specific directory if it doesn't exist
    gesture_folder = os.path.join(GESTURES_DIR, GESTURE_LABEL)
    os.makedirs(gesture_folder, exist_ok=True)
    
    # Count existing images in the folder to continue numbering
    existing_images = [f for f in os.listdir(gesture_folder) if f.endswith(('.jpg', '.png'))]
    image_counter = len(existing_images)
    
    cap = cv2.VideoCapture(0)
    frame_count = 0
    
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
                    # Save to CSV
                    row = [GESTURE_LABEL] + features
                    writer.writerow(row)
                    
                    # Save image every frame (you can adjust frequency if needed)
                    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
                    image_filename = f"{GESTURE_LABEL}_{image_counter:05d}_{timestamp}.jpg"
                    image_path = os.path.join(gesture_folder, image_filename)
                    cv2.imwrite(image_path, frame)
                    image_counter += 1
                    
                    # Display info on frame
                    cv2.putText(frame, f"Recording {GESTURE_LABEL}", (50, 50),
                                cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)
                    cv2.putText(frame, f"Images: {image_counter}", (50, 100),
                                cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 255, 0), 2)

                cv2.imshow("Collecting Data", frame)
                if cv2.waitKey(1) & 0xFF == 27:
                    break
    
    cap.release()
    cv2.destroyAllWindows()
    
    print(f"\n✅ Data collection complete!")
    print(f"📊 CSV data appended to: {OUTPUT_FILE}")
    print(f"📁 Images saved to: {gesture_folder}")
    print(f"🖼️  Total images captured: {image_counter - len(existing_images)}")

if __name__ == "__main__":
    collect_data()
