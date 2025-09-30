import tensorflow as tf

# Path to your frozen model
MODEL_PATH = "frozen_model.pb"

# Load the frozen graph
graph_def = tf.compat.v1.GraphDef()
with tf.io.gfile.GFile(MODEL_PATH, "rb") as f:
    graph_def.ParseFromString(f.read())

input_nodes = []
output_nodes = []

print("=== Nodes in the graph ===")
for node in graph_def.node:
    print(node.name)
    # Detect placeholders as input nodes
    if node.op == "Placeholder":
        input_nodes.append(node)
    # Detect softmax or final dense layer as output node
    if "Softmax" in node.name or "Identity" in node.op:
        output_nodes.append(node)

print("\n=== Input Node(s) ===")
for node in input_nodes:
    shape = node.attr['shape'].shape
    dims = [d.size for d in shape.dim]
    print(f"Name: {node.name}, Shape: {dims}")

print("\n=== Output Node(s) ===")
for node in output_nodes:
    print(f"Name: {node.name}, Op: {node.op}")

if input_nodes and output_nodes:
    # Build SNPE conversion command template
    input_name = input_nodes[0].name
    output_name = output_nodes[-1].name  # usually the last softmax layer
    dims = [str(d) for d in input_nodes[0].attr['shape'].shape.dim]
    dims_str = ",".join(dims)
    print("\n=== SNPE Conversion Command ===")
    print(f"/local/2.37.0.250724/bin/x86_64-linux-clang/snpe-tensorflow-to-dlc "
          f"--input_network /local/frozen_model.pb "
          f"-d {input_name} {dims_str} "
          f"--out_node {output_name} "
          f"-o /local/gesture_model.dlc")
