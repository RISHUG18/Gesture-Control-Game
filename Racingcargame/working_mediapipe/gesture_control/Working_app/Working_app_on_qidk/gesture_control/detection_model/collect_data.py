import cv2
import mediapipe as mp
import pandas as pd
import os

# Setup MediaPipe
mp_hands = mp.solutions.hands
mp_drawing = mp.solutions.drawing_utils
DATA_FILE = "gestures.csv"

def collect_data(gesture_name, samples=100):
    cap = cv2.VideoCapture(0)
    hands = mp_hands.Hands(static_image_mode=False, max_num_hands=2, min_detection_confidence=0.7)

    collected = 0
    data = []

    while collected < samples:
        ret, frame = cap.read()
        if not ret:
            continue

        frame = cv2.flip(frame, 1)
        rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        results = hands.process(rgb)

        if results.multi_hand_landmarks:
            for hand_landmarks in results.multi_hand_landmarks:
                mp_drawing.draw_landmarks(frame, hand_landmarks, mp_hands.HAND_CONNECTIONS)

                coords = []
                for lm in hand_landmarks.landmark:
                    coords.extend([lm.x, lm.y, lm.z])

                data.append([gesture_name] + coords)
                collected += 1
                print(f"Collected: {collected}/{samples}")

        cv2.imshow("Collecting Data", frame)
        if cv2.waitKey(1) & 0xFF == ord('q'):
            break

    cap.release()
    cv2.destroyAllWindows()

    df = pd.DataFrame(data)
    if os.path.exists(DATA_FILE):
        df.to_csv(DATA_FILE, mode='a', header=False, index=False)
    else:
        df.to_csv(DATA_FILE, index=False)

    print(f"✅ Saved {samples} samples for gesture '{gesture_name}' in {DATA_FILE}")


if __name__ == "__main__":
    gesture_name = input("Enter gesture name: ")
    samples = int(input("Enter number of samples to collect: "))
    collect_data(gesture_name, samples)
