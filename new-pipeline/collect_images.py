import cv2
import os
import mediapipe as mp
from datetime import datetime

# set the constants
FRAME_SKIP = 5  # capture every nth frame
MIN_DET_CONF = 0.7
MIN_TRACK_CONF = 0.7

mp_hands = mp.solutions.hands


def check_valid_frames(results):
    """
    Extract 3D hand landmarks for Left and Right hands.
    Returns None if:
      - no valid hand(s) are detected
      - both hands are of the same type (Left/Left or Right/Right)
      - handedness confidence is too low
    """
    hands_detected = results.multi_hand_landmarks or []
    if not hands_detected:
        return None
    if len(hands_detected) not in [1, 2]:
        return None

    # check handedness confidence, set the constant
    hand_labels = []
    for h in results.multi_handedness:
        label = h.classification[0].label
        score = h.classification[0].score
        if score < 0.7:
            return None
        hand_labels.append(label)

    # skip if two same-type hands are detected
    if len(hands_detected) == 2 and set(hand_labels) != {"Left", "Right"}:
        return None

    return True  # valid hands present




def collect_images(gesture_dir, parent_dir, sample_limit=100):
    """
    Capture frames only when valid hands are detected (using MediaPipe filters).
    """
    gesture_path = os.path.join(parent_dir, gesture_dir)
    os.makedirs(gesture_path, exist_ok=True)

    cap = cv2.VideoCapture(0)
    frame_counter = 0
    saved_count = 0

    print(f"[INFO] Collecting filtered images for '{gesture_dir}' into {gesture_path}")


    # set the constants , min_detection_confidence and min_tracking_confidence
    with mp_hands.Hands(max_num_hands=2,
                        min_detection_confidence=MIN_DET_CONF,
                        min_tracking_confidence=MIN_TRACK_CONF) as hands:
        while cap.isOpened():
            ret, frame = cap.read()
            if not ret:
                break

            frame = cv2.flip(frame, 1)
            display_frame = frame.copy()

            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            results = hands.process(rgb)

            frame_counter += 1
            valid = check_valid_frames(results)

            # Show status overlay (only on display frame)
            status_text = "Valid" if valid else "No valid hands"
            cv2.putText(display_frame, f"Gesture: {gesture_dir}", (30, 50),
                        cv2.FONT_HERSHEY_SIMPLEX, 0.8, (0, 255, 0) )
            cv2.putText(display_frame, f"Saved: {saved_count}", (30, 100),
                        cv2.FONT_HERSHEY_SIMPLEX, 0.8, (0, 255, 0))
            cv2.putText(display_frame, status_text, (30, 150),
                        cv2.FONT_HERSHEY_SIMPLEX, 0.8 , (0, 255, 0))
            cv2.imshow("collect images", display_frame)

            # Save only valid frames
            if valid and frame_counter % FRAME_SKIP == 0:
                if sample_limit < 0 or saved_count < sample_limit:
                    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S_%f")
                    filename = os.path.join(gesture_path, f"{gesture_dir}_{timestamp}.jpg")
                    cv2.imwrite(filename, frame)
                    saved_count += 1
                elif sample_limit >= 0 and saved_count >= sample_limit:
                    print(f"[INFO] Reached sample limit ({sample_limit}).")
                    break

            # ESC key to exit
            if cv2.waitKey(1) & 0xFF == 27:
                break

    cap.release()
    cv2.destroyAllWindows()
    


if __name__ == "__main__":
    gesture_dir = input("Enter gesture directory (e.g., accelerate_1): ").strip()
    sample_limit = int(input("Enter number of images (-1 for unlimited): ").strip())
    parent_dir = "gestures_data"

    collect_images(gesture_dir, parent_dir, sample_limit)
