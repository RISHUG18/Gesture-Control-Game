import tensorflow as tf
from tensorflow import keras

model = tf.keras.models.load_model("gesture_model.h5")

  
exp_model_path = "gesture_model.h5"
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS]
converter.optimizations = [tf.lite.Optimize.DEFAULT]
  
tflite_model = converter.convert()
save_name = 'new_quantized_model.tflite'
 
print('Saving Dynamic Quantized LiteRT model ..................')
  
with open(save_name, 'wb') as f:
    f.write(tflite_model)

# This script has generated new_quantized_model.tflite