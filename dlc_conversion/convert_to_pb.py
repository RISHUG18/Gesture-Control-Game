import tensorflow as tf
from tensorflow.keras.models import load_model

# Load your Keras model
model = load_model('gesture_model.h5')

# Set the model to inference mode
model.trainable = False

# Convert Keras model to ConcreteFunction
full_model = tf.function(lambda x: model(x))
full_model = full_model.get_concrete_function(
    tf.TensorSpec(model.inputs[0].shape, model.inputs[0].dtype)
)

# Convert ConcreteFunction to frozen graph
from tensorflow.python.framework.convert_to_constants import convert_variables_to_constants_v2
frozen_func = convert_variables_to_constants_v2(full_model)
graph_def = frozen_func.graph.as_graph_def()

# Save frozen graph
tf.io.write_graph(graph_def, "./", "frozen_model.pb", as_text=False)
