import cv2
import time
import mediapipe as mp

mp_hands = mp.solutions.hands

def print_hand_info():
    cap = cv2.VideoCapture(0)

    with mp_hands.Hands(
        max_num_hands=2,
        min_detection_confidence=0.7,
        min_tracking_confidence=0.7
    ) as hands:
        while cap.isOpened():
            time.sleep(0.5)
            ret, frame = cap.read()
            if not ret:
                break

            frame = cv2.flip(frame, 1)
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            results = hands.process(rgb)

            if results.multi_hand_landmarks:
                for i, hand_landmarks in enumerate(results.multi_hand_landmarks):
                    print(f"\nHand {i+1} landmarks:")
                    for j, lm in enumerate(hand_landmarks.landmark):
                        print(f"  Landmark {j}: x={lm.x}, y={lm.y}, z={lm.z}")
            else:
                print("No hands detected")

            cv2.imshow("Hand Test", frame)
            if cv2.waitKey(1) & 0xFF == 27:  # ESC to exit
                break

    cap.release()
    cv2.destroyAllWindows()

if __name__ == "__main__":
    print_hand_info()
