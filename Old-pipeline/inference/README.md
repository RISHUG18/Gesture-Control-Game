# Running the inference pipeline with GPU (first) and NPU/accelerator (next)

This README explains how to prepare an environment for running the inference
and benchmark code in this directory with GPU (NVIDIA CUDA/Jetson) and various
NPUs/accelerators (Edge TPU / Coral, OpenVINO, Ascend, etc.). It focuses on
practical steps, verification commands, and important caveats — drivers and
vendor SDKs are usually installed outside Python (system packages).

## Quickstart (CPU-only / virtualenv)

1. Create and activate a Python virtual environment (recommended):

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install --upgrade pip
```

2. Install Python dependencies (this will install TensorFlow CPU wheel by default):

```bash
pip install -r $(pwd)/requirements.txt
```

3. Run a quick import test:

```bash
python -c "import tensorflow as tf, numpy as np; print('TF', tf.__version__); print('NumPy', np.__version__)"
```

If you only need TFLite on an edge device, prefer installing a platform-specific
`tflite-runtime` wheel (see `requirements.txt` comments). Full `tensorflow` is
not required for TFLite-only deployments.

---

## 1) GPU — NVIDIA (desktop/server, x86_64)

TensorFlow uses the NVIDIA CUDA platform for GPU acceleration. You must install
matching NVIDIA drivers, CUDA toolkit, and cuDNN versions before the `tensorflow`
Python wheel will see the GPU.

General steps (Ubuntu example):

1. Install NVIDIA driver for your GPU (using the official NVIDIA driver or the
   distro packages). Verify with:

```bash
nvidia-smi
```

2. Install CUDA and cuDNN that match the TensorFlow wheel. For TensorFlow
   2.12 the commonly-tested toolchain is:

- CUDA 11.8
- cuDNN 8.6

Install CUDA from NVIDIA's CUDA Toolkit repository or runfile installer. For
Ubuntu, NVIDIA provides apt repositories (follow NVIDIA's instructions):

- NVIDIA CUDA installation guide: https://developer.nvidia.com/cuda-downloads

Install cuDNN by downloading the matching cuDNN package from NVIDIA and
installing the debs or tarball into your CUDA directory. See:

- NVIDIA cuDNN: https://developer.nvidia.com/cudnn

3. Create or activate your Python virtualenv and install Python deps (the
   `tensorflow==2.12.0` wheel will detect CUDA/cuDNN and enable GPU support):

```bash
source .venv/bin/activate
pip install -r requirements.txt
```

4. Verify TensorFlow can see the GPU:

```bash
python -c "import tensorflow as tf; print('TF', tf.__version__); print(tf.config.list_physical_devices('GPU'))"
```

Notes:
- Do not try to install CUDA/cuDNN with pip. Those are system libraries.
- If you encounter 'library not found' errors, check that `LD_LIBRARY_PATH` or
  system library paths include the CUDA install directories (usually handled by
  the NVIDIA installers or the distro packages).

---

## 2) GPU — NVIDIA Jetson (JetPack) — Jetson Nano / Xavier / Orin

Jetson boards use NVIDIA JetPack which bundles the Linux for Tegra (L4T), CUDA,
cuDNN and TensorRT. Follow NVIDIA's SDK Manager / JetPack instructions.

General guidance:

- Install JetPack (via NVIDIA SDK Manager) matching your Jetson model.
- For TensorFlow on Jetson, use a Jetson-compatible wheel (many TF wheels for
  Jetson are provided by the community or NVIDIA). See Jetson forums and
  NVIDIA's developer resources for pre-built wheels.
- Jetson also includes TensorRT which can be used as a TFLite delegate for
  faster inference.

Useful links:
- NVIDIA JetPack / SDK Manager docs: https://developer.nvidia.com/embedded/jetpack

---

## NPU / accelerators (Edge TPU, OpenVINO, Ascend, etc.)

This section covers non-GPU accelerators and vendor NPUs. Many of these
accelerators require vendor SDKs, system-level runtime libraries, or model
compilers. They are often installed outside of pip or require platform-specific
wheels.

### Edge TPU / Google Coral (USB accelerator or PCIe)

If you use an Edge TPU (Coral), you should install the Edge TPU runtime and
PyCoral. The TFLite Edge TPU delegate will accelerate TFLite models compiled
for the Edge TPU.

Ubuntu/Debian install example (Coral docs):

```bash
# Add the Coral APT repository (example; follow coral.ai docs for latest commands)
echo "deb https://packages.cloud.google.com/apt coral-edgetpu-stable main" | sudo tee /etc/apt/sources.list.d/coral-edgetpu.list
curl https://packages.cloud.google.com/apt/doc/apt-key.gpg | sudo apt-key add -
sudo apt-get update
sudo apt-get install libedgetpu1-std

# In your Python venv, install pycoral
pip install pycoral
```

After installation, use the pycoral API or the TFLite Edge TPU delegate. You
must compile your TFLite model for the Edge TPU (with the Edge TPU compiler).

Coral docs: https://coral.ai/docs/

### OpenVINO (Intel CPUs / Intel NPUs)

OpenVINO provides an inference runtime optimized for Intel hardware and
accelerators. Installation is typically via the OpenVINO toolkit installer or
via pip for some components (`openvino-dev`). Follow Intel's docs for your
platform.

Quick test (once OpenVINO runtime is installed):

```bash
python -c "from openvino.runtime import Core; core=Core(); print(core.available_devices)"
```

Docs: https://docs.openvino.ai

### Huawei Ascend and other vendor NPUs

Many vendor NPUs (Ascend, Hexagon, proprietary DSPs) require vendor-specific
SDKs, drivers, and sometimes model conversion tools. These are outside the
scope of a single pip `requirements.txt`. Consult vendor documentation and
install their SDK/driver bundles.

---

## TFLite vs TensorFlow and `tflite-runtime`

- Full `tensorflow` wheel includes the TFLite interpreter and the Python API.
  It's convenient for development and supports GPU when system CUDA is present.
- `tflite-runtime` is a smaller alternative for devices that only need TFLite
  and not the full TF package. Many `tflite-runtime` wheels are platform-specific
  and need to be chosen carefully.

If you use `tflite-runtime` you may need to install platform-specific delegate
libraries (e.g., the Edge TPU runtime for Coral) to accelerate inference.

---

## Verifying a TFLite interpreter and GPU/Delegate detection

Example Python snippet to check TF and available devices (GPU):

```python
import tensorflow as tf
print('TensorFlow', tf.__version__)
print('Physical GPUs:', tf.config.list_physical_devices('GPU'))

try:
    # For TFLite check (simple):
    from tensorflow.lite.python.interpreter import Interpreter
    print('TFLite Interpreter available')
except Exception as e:
    print('TFLite Interpreter not available:', e)
```

To check a TFLite interpreter's delegates (Edge TPU / GPU delegate) you normally
create the Interpreter with the delegate and catch errors. For Edge TPU/pycoral
there are helper APIs in `pycoral` to check the device.

---

## Practical notes and troubleshooting

- Match TensorFlow wheel -> CUDA/cuDNN versions. Check TensorFlow release notes
  for exact compatibility.
- If `nvidia-smi` works but `tf.config.list_physical_devices('GPU')` is empty,
  check CUDA and cuDNN installation + `LD_LIBRARY_PATH`.
- Mediapipe and some packages may need system-level dependencies (FFmpeg, libusb,
  system headers) — consult their install docs if pip install fails.
- If `pip install -r requirements.txt` fails on an edge device, install the
  platform-specific wheel for `tflite-runtime` or `pycoral` manually as
  described in vendor docs.

---

## Example: verify environment after full setup

```bash
# verify GPU driver
nvidia-smi

# verify Python deps
source .venv/bin/activate
python -c "import tensorflow as tf; print(tf.__version__); print(tf.config.list_physical_devices('GPU'))"

# run your project's predict script (example)
python predict.py
```

## If you want tailored instructions

Tell me your target hardware (e.g., "Ubuntu x86_64 with RTX 3070", "Raspberry
Pi 4 (armv7/arm64)", "Jetson Xavier NX", "Coral USB Accelerator", or
"Huawei Ascend") and I will provide a device-specific step-by-step install
guide (precise wheel URLs, JetPack suggestions, or apt commands where
appropriate).

---

Last updated: 2025-11-12
