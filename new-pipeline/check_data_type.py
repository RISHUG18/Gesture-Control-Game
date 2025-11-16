import tensorflow as tf
import numpy as np
import os

def check_model_dtype(model_path):
    """
    Loads a TFLite model and prints the data type of its 
    first input and first output tensor.
    """
    if not os.path.exists(model_path):
        print(f"Error: Model file not found at: {model_path}")
        return

    try:
        # Load the TFLite model and allocate tensors.
        interpreter = tf.lite.Interpreter(model_path=model_path)
        interpreter.allocate_tensors()

        # Get input and output details
        input_details = interpreter.get_input_details()
        output_details = interpreter.get_output_details()

        # Get the dtype (data type) for the first input and output
        # The 'dtype' property will be something like <class 'numpy.float32'>
        input_dtype = input_details[0]['dtype']
        output_dtype = output_details[0]['dtype']

        print(f"--- Model: {model_path} ---")
        print(f"  Input Tensors: {len(input_details)}")
        print(f"  Input 0 Name: {input_details[0]['name']}")
        print(f"  Input 0 Shape: {input_details[0]['shape']}")
        print(f"  Input 0 DType: {input_dtype}")
        
        print(f"\n  Output Tensors: {len(output_details)}")
        print(f"  Output 0 Name: {output_details[0]['name']}")
        print(f"  Output 0 Shape: {output_details[0]['shape']}")
        print(f"  Output 0 DType: {output_dtype}")
        print("-" * (len(model_path) + 18))

    except Exception as e:
        print(f"Error loading or checking model {model_path}: {e}")

# --- HOW TO USE ---
# 1. Make sure you have tensorflow installed: pip install tensorflow
# 2. Place your .tflite files in the same directory as this script,
#    or provide the full path to them.
# 3. Uncomment and change the lines below to match your file names.

print("Checking model data types...\n")

check_model_dtype("hand_detector.tflite")
check_model_dtype("hand_landmarks_detector.tflite")



print("\nScript is ready. Uncomment the 'check_model_dtype' lines to test your models.")