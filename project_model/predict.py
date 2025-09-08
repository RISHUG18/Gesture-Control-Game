import cv2
import os

def capture_gesture_images():
    gesture_name = input("Enter gesture name: ").strip()

    save_dir = os.path.join("gestures", gesture_name)
    os.makedirs(save_dir, exist_ok=True)

    cap = cv2.VideoCapture(0)

    if not cap.isOpened():
        print("Error: Could not open webcam.")
        return

    count = 0
    total_images = 20  # number of images to capture

    print(f"Show your gesture '{gesture_name}'... Press 'q' to quit early.")

    while count < total_images:
        ret, frame = cap.read()
        if not ret:
            print("Failed to grab frame.")
            break

        # ✅ Flip horizontally
        frame = cv2.flip(frame, 1)

        # ✅ Convert BGR → RGB
        rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)

        # Show the flipped frame (not the RGB, since cv2.imshow expects BGR)
        cv2.imshow("Gesture Capture", frame)

        # Save the RGB image
        img_name = os.path.join(save_dir, f"{gesture_name}_{count+1}.jpg")
        cv2.imwrite(img_name, rgb)
        print(f"Saved: {img_name}")

        count += 1

        # Capture quickly (200ms per frame)
        if cv2.waitKey(200) & 0xFF == ord('q'):
            break

    cap.release()
    cv2.destroyAllWindows()
    print(f"Captured {count} images for gesture '{gesture_name}'.")

if __name__ == "__main__":
    capture_gesture_images()
