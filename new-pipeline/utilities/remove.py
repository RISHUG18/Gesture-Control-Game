import os
import random

def reduce_images_to_75(folder_path):
    """
    Randomly deletes images from a directory until only 75 remain.
    Supports common image formats.
    """

    # List all image files
    valid_exts = (".jpg", ".jpeg", ".png", ".bmp", ".webp")
    images = [f for f in os.listdir(folder_path) if f.lower().endswith(valid_exts)]

    total = len(images)
    print(f"[INFO] Found {total} images in '{folder_path}'")

    if total <= 30:
        print("[INFO] 75 or fewer images already — no deletion needed.")
        return

    # Randomly choose images to delete
    to_delete = total - 30
    delete_list = random.sample(images, to_delete)

    # Confirm with user before deleting
    print(f"[INFO] Will delete {to_delete} images.")
    confirm = input("Proceed? (y/n): ").strip().lower()
    if confirm != "y":
        print("[INFO] Aborted.")
        return

    for filename in delete_list:
        file_path = os.path.join(folder_path, filename)
        os.remove(file_path)

    print(f"[INFO] Deleted {to_delete} images. 75 remain.")


if __name__ == "__main__":
    folder = input("Enter path to image directory: ").strip()
    if not os.path.isdir(folder):
        print("[ERROR] Invalid directory path.")
    else:
        reduce_images_to_75(folder)
