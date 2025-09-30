import numpy as np
from snpe import snpe, utils

# Path to your DLC model
dlc_model_path = "/local/gesture_model.dlc"

# Load the network
network = snpe.load(dlc_model_path)
print("DLC model loaded successfully.")

# Prepare dummy input
# Replace 1,126 with your input shape
input_name = network.input_names[0]
input_shape = network.input_shape(input_name)
dummy_input = np.random.rand(*input_shape).astype(np.float32)

# Run inference
output = network.execute({input_name: dummy_input})

# Print the output
for out_name, out_data in output.items():
    print(f"Output node: {out_name}")
    print(out_data)
