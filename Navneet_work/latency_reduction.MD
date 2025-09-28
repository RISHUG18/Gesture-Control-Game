Optimizations for Reducing Latency in Gesture Recognition Code
Here are all the changes applied to your original code that reduce latency, with explanations:
1. Model Inference
Before:
pred = model.predict(features, verbose=0)

After:
pred = model.predict_on_batch(features)

✔️ predict_on_batch skips the internal dataset loop overhead that predict() has → ~10–20% faster per call.
2. Feature Extraction
Before (loop-based):
coords = []
for p in lm.landmark:
    coords.extend([p.x, p.y, p.z])

After (NumPy vectorized):
coords = np.array([[p.x, p.y, p.z] for p in lm.landmark], dtype=np.float32).flatten()

✔️ Avoids Python .extend() overhead → much faster, especially frame-to-frame.
3. Preallocate Feature Array
Before:
data = []  # fill dynamically

After:
data = np.zeros(126, dtype=np.float32)  # fixed size

✔️ Avoids list growing operations every frame.
4. Frame Downscaling for Mediapipe
Before:
result = hands.process(rgb)

After:
small_rgb = cv2.resize(rgb, (320, 240))
result = hands.process(small_rgb)

✔️ Mediapipe runs faster on smaller images → nearly halves landmark detection time.
5. Webcam Resolution
Added:
cap.set(cv2.CAP_PROP_FRAME_WIDTH, 640)
cap.set(cv2.CAP_PROP_FRAME_HEIGHT, 480)

✔️ Prevents webcam from streaming at higher resolutions (like 1280×720 or 1920×1080), which slow down processing.
6. Frame Skipping
Added:
frame_count += 1
if frame_count % 2 == 0:  # only predict every 2nd frame
    ...

✔️ Cuts ML inference load in half while still displaying full video → feels smooth but much lower latency.
7. Label Reuse
Added:
last_label = inv_label_map[idx]  # only update when predicting
cv2.putText(frame, last_label, ...)

✔️ Keeps stable display between predictions, avoids flicker when skipping frames.
✅ Summary of Latency-Focused Changes
1. predict_on_batch instead of predict.
2. NumPy flattening instead of Python loops.
3. Preallocated np.zeros(126) instead of dynamic lists.
4. Downscaling input frame before Mediapipe.
5. Forcing webcam to 640×480.
6. Frame skipping (predict every 2nd frame).
7. Label reuse between skipped frames.

⚡ The biggest wins are frame downscaling + frame skipping, since Mediapipe is the true bottleneck.