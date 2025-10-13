import cv2
import mediapipe as mp
import numpy as np
# Ignore the Pylance warning
from tensorflow.keras.models import load_model

mp_hands = mp.solutions.hands

FRAME_SKIP = 2
CONF_THRESHOLD = 0.5  # set the constant

def extract_hand_landmarks(results):
    """
    Extract 3D hand landmarks for Left and Right hands.
    Returns a flat list of 126 values (63 per hand) if:
      - 1 hand is detected, or
      - 2 hands are detected and they are exactly one Left and one Right
    Returns None if the frame doesn't meet the above criteria.
    """
    # Get detected hands and labels
    hands_detected = results.multi_hand_landmarks or []

    if not hands_detected:
        return None
    if len(hands_detected) not in [1, 2]:
        return None
    

    # Check handedness confidence and collect labels
    hand_labels = []
    for h in results.multi_handedness:
        label = h.classification[0].label
        score = h.classification[0].score
        if score < 0.3:  # skip low-confidence handedness, set the constant
            return None
        hand_labels.append(label)

    if len(hands_detected) == 2 and set(hand_labels) != {"Left", "Right"}:
        return None
    

    # Extract coordinates
    landmarks = []
    hands_dict = {}
    for lm, handedness in zip(hands_detected, hand_labels):
        coords = []
        for p in lm.landmark:
            coords.extend([p.x, p.y, p.z])
        hands_dict[handedness] = coords

    # Store Left hand first, then Right hand (consistent ordering)
    landmarks.extend(hands_dict.get("Left", [0] * 63))
    landmarks.extend(hands_dict.get("Right", [0] * 63))

    return landmarks




def predict_real_time( model , inv_label_map):
    cap = cv2.VideoCapture(0)


    frame_counter = 0
    last_label = "no-gesture"
    last_confidences = None
    # set the constants here 
    with mp_hands.Hands(max_num_hands=2,
                        min_detection_confidence=0.5,
                        min_tracking_confidence=0.5) as hands:
        while cap.isOpened():
            ret, frame = cap.read()
            if not ret:
                break

            frame = cv2.flip(frame, 1)
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            small_rgb = cv2.resize(rgb, (320, 240))
            result = hands.process(small_rgb)
          

            frame_counter += 1

            if frame_counter % FRAME_SKIP == 0:
                features = extract_hand_landmarks(result)

                if features is None:
                    last_label = "no-gesture"
                    last_confidences = None
                else:
                    features = np.array(features).reshape(1, -1).astype(np.float32)
                    pred = model.predict(features, verbose=0)
                    confidence = np.max(pred)
                    idx = int(np.argmax(pred))

                    if confidence < CONF_THRESHOLD:
                        last_label = "no-gesture"
                    else:
                        last_label = inv_label_map[idx]
                    last_confidences = pred 

            # --- Overlay text ---
            cv2.putText(frame, f"Gesture: {last_label}", (30, 40),
                        cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)

            if last_confidences is not None:
                y0 = 80
                for i, conf in enumerate(last_confidences[0]):
                    label = inv_label_map[i]
                    text = f"{label}: {conf:.2f}"
                    cv2.putText(frame, text, (30, y0),
                                cv2.FONT_HERSHEY_SIMPLEX, 0.6, (255, 255, 0), 2)
                    y0 += 25

            cv2.imshow("Gesture Prediction", frame)

            if cv2.waitKey(1) == 27:  # ESC to quit
                break

    cap.release()
    cv2.destroyAllWindows()


if __name__ == "__main__":
    print()
    base_name = input("Enter the base name for the model and labels: ").strip()
    print()

    model = load_model(f"{base_name}.keras")  
    label_map = np.load(f"{base_name}_labels.npy", allow_pickle=True).item()
    inv_label_map = {v: k for k, v in label_map.items()}

    predict_real_time(model, inv_label_map)

