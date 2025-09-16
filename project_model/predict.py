# import cv2
# import mediapipe as mp
# import numpy as np
# from tensorflow.keras.models import load_model

# # Load model and label maps
# model = load_model("gesture_model.h5")
# label_map = np.load("label_map.npy", allow_pickle=True).item()
# inv_label_map = {v: k for k, v in label_map.items()}

# mp_hands = mp.solutions.hands

# # ---------- Optimized Feature Extraction ----------
# def extract_features(results):
#     data = np.zeros(126, dtype=np.float32)  # preallocate
#     if results.multi_hand_landmarks:
#         for lm, handedness in zip(results.multi_hand_landmarks, results.multi_handedness):
#             coords = np.array([[p.x, p.y, p.z] for p in lm.landmark], dtype=np.float32).flatten()
#             if handedness.classification[0].label == "Left":
#                 data[:63] = coords
#             else:
#                 data[63:] = coords
#     return data

# # ---------- Real-time Prediction ----------
# def predict_real_time():
#     cap = cv2.VideoCapture(0)
#     cap.set(cv2.CAP_PROP_FRAME_WIDTH, 640)   # Lower resolution for speed
#     cap.set(cv2.CAP_PROP_FRAME_HEIGHT, 480)

#     frame_count = 0
#     last_label = ""  # to reuse label when skipping frames

#     with mp_hands.Hands(max_num_hands=2,
#                         min_detection_confidence=0.6,
#                         min_tracking_confidence=0.6) as hands:
#         while cap.isOpened():
#             ret, frame = cap.read()
#             if not ret:
#                 break

#             frame = cv2.flip(frame, 1)  # mirror view
#             rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)

#             # Downscale before processing for faster Mediapipe
#             small_rgb = cv2.resize(rgb, (320, 240))
#             result = hands.process(small_rgb)

#             frame_count += 1
#             if frame_count % 2 == 0:  # only predict every 2nd frame
#                 features = extract_features(result).reshape(1, -1)
#                 pred = model.predict_on_batch(features)
#                 idx = int(np.argmax(pred))
#                 last_label = inv_label_map[idx]

#             # Draw last predicted label
#             cv2.putText(frame, last_label, (50, 50),
#                         cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)

#             cv2.imshow("Gesture Prediction", frame)

#             if cv2.waitKey(1) == 27:  # ESC key
#                 break

#     cap.release()
#     cv2.destroyAllWindows()

# if __name__ == "__main__":
#     predict_real_time()


import cv2
import mediapipe as mp
import numpy as np
import tensorflow as tf

# Load TFLite model and allocate tensors
interpreter = tf.lite.Interpreter(model_path="new_quantized_model.tflite")
interpreter.allocate_tensors()
input_details = interpreter.get_input_details()
output_details = interpreter.get_output_details()


print(input_details)
print(output_details)


label_map = np.load("label_map.npy", allow_pickle=True).item()
inv_label_map = {v: k for k, v in label_map.items()}

mp_hands = mp.solutions.hands

def extract_features(results):
    data = np.zeros(126, dtype=np.float32)
    if results.multi_hand_landmarks:
        for lm, handedness in zip(results.multi_hand_landmarks, results.multi_handedness):
            coords = np.array([[p.x, p.y, p.z] for p in lm.landmark], dtype=np.float32).flatten()
            if handedness.classification[0].label == "Left":
                data[:63] = coords
            else:
                data[63:] = coords
    return data

def predict_real_time():
    cap = cv2.VideoCapture(0)
    cap.set(cv2.CAP_PROP_FRAME_WIDTH, 640)
    cap.set(cv2.CAP_PROP_FRAME_HEIGHT, 480)

    frame_count = 0
    last_label = ""

    with mp_hands.Hands(max_num_hands=2,
                        min_detection_confidence=0.6,
                        min_tracking_confidence=0.6) as hands:
        while cap.isOpened():
            ret, frame = cap.read()
            if not ret:
                break

            frame = cv2.flip(frame, 1)
            rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
            small_rgb = cv2.resize(rgb, (320, 240))
            result = hands.process(small_rgb)

            frame_count += 1
            if frame_count % 2 == 0:
                features = extract_features(result).reshape(1, -1).astype(np.float32)
                interpreter.set_tensor(input_details[0]['index'], features)
                interpreter.invoke()
                pred = interpreter.get_tensor(output_details[0]['index'])
                idx = int(np.argmax(pred))
                last_label = inv_label_map[idx]

            cv2.putText(frame, last_label, (50, 50),
                        cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)

            cv2.imshow("Gesture Prediction", frame)

            if cv2.waitKey(1) == 27:
                break

    cap.release()
    cv2.destroyAllWindows()

if __name__ == "__main__":
    predict_real_time()