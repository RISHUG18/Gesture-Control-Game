#!/usr/bin/env python3
import os
import json
import argparse
from typing import Dict, Tuple, List

import numpy as np
import pandas as pd
import matplotlib
matplotlib.use("Agg")  # headless-safe
import matplotlib.pyplot as plt
from sklearn.metrics import confusion_matrix, f1_score, accuracy_score, ConfusionMatrixDisplay, classification_report
import tensorflow as tf

DATA_FILE = "testing_dataset.csv"
TFLITE_MODEL = "your_model.tflite"
LABEL_MAP_NPY = "label_map.npy"


def load_dataset(csv_path: str, label_map: Dict[str, int]) -> Tuple[np.ndarray, np.ndarray, List[str]]:
    df = pd.read_csv(csv_path)
    labels = df.iloc[:, 0].values.astype(str)
    X = df.iloc[:, 1:].values.astype(np.float32)

    # If label_map is empty, build one from data (sorted for stability)
    if not label_map:
        uniq = sorted(pd.unique(labels).tolist())
        label_map = {lbl: i for i, lbl in enumerate(uniq)}

    y_idx = np.array([label_map[lbl] for lbl in labels], dtype=np.int64)
    classes = [None] * len(label_map)
    for k, v in label_map.items():
        if v < len(classes):
            classes[v] = k
    # In case of gaps, fallback to sorted by index
    for i in range(len(classes)):
        if classes[i] is None:
            # find matching key
            for k, v in label_map.items():
                if v == i:
                    classes[i] = k
                    break

    return X, y_idx, classes


def load_label_map(path: str) -> Dict[str, int]:
    if os.path.exists(path):
        try:
            lm = np.load(path, allow_pickle=True).item()
            if isinstance(lm, dict):
                # keys may be non-str; ensure str
                return {str(k): int(v) for k, v in lm.items()}
        except Exception:
            pass
    return {}


def make_one_hot(y: np.ndarray, num_classes: int) -> np.ndarray:
    oh = np.zeros((y.shape[0], num_classes), dtype=np.float32)
    oh[np.arange(y.shape[0]), y] = 1.0
    return oh


class TFLiteClassifier:
    def __init__(self, model_path: str):
        self.interpreter = tf.lite.Interpreter(model_path=model_path)
        self.interpreter.allocate_tensors()
        self.input_details = self.interpreter.get_input_details()
        self.output_details = self.interpreter.get_output_details()

        # Assume single input/output
        self.input_idx = self.input_details[0]['index']
        self.output_idx = self.output_details[0]['index']

        self.input_dtype = self.input_details[0]['dtype']
        self.output_dtype = self.output_details[0]['dtype']

        # Quantization params
        self.in_scale, self.in_zero = self._get_quant(self.input_details[0])
        self.out_scale, self.out_zero = self._get_quant(self.output_details[0])

        # Feature dim inferred from input tensor
        in_shape = self.input_details[0]['shape']
        self.feature_dim = int(in_shape[-1])

        # Class count inferred from output tensor
        out_shape = self.output_details[0]['shape']
        self.num_classes = int(out_shape[-1])

    @staticmethod
    def _get_quant(detail):
        # returns (scale, zero_point) if available, else (None, None)
        if 'quantization_parameters' in detail and detail['quantization_parameters']:
            qp = detail['quantization_parameters']
            if 'scales' in qp and len(qp['scales']) > 0:
                return float(qp['scales'][0]), int(qp['zero_points'][0])
        # older API
        if 'quantization' in detail:
            scale, zero = detail['quantization']
            if scale is not None and scale != 0:
                return float(scale), int(zero)
        return None, None

    def _quantize_input(self, x: np.ndarray) -> np.ndarray:
        if self.input_dtype in (np.uint8, np.int8) and self.in_scale not in (None, 0):
            q = np.round(x / self.in_scale + self.in_zero)
            q = np.clip(q, np.iinfo(self.input_dtype).min, np.iinfo(self.input_dtype).max).astype(self.input_dtype)
            return q
        # default float32 pass-through
        return x.astype(self.input_dtype)

    def _dequantize_output(self, y: np.ndarray) -> np.ndarray:
        if self.output_dtype in (np.uint8, np.int8) and self.out_scale not in (None, 0):
            return (y.astype(np.float32) - self.out_zero) * self.out_scale
        return y.astype(np.float32)

    def predict_proba(self, X: np.ndarray, batch_size: int = 128) -> np.ndarray:
        n, d = X.shape
        if d != self.feature_dim:
            raise ValueError(f"Input feature dim {d} does not match model expected {self.feature_dim}")

        # Try dynamic resize if supported
        dynamic = -1 in self.input_details[0].get('shape_signature', []) or self.input_details[0]['shape'][0] in (0, -1, 1)

        probs = np.zeros((n, self.num_classes), dtype=np.float32)
        start = 0
        while start < n:
            end = min(start + batch_size, n)
            batch = X[start:end]
            cur_bs = end - start

            in_arr = self._quantize_input(batch)

            if dynamic:
                self.interpreter.resize_tensor_input(self.input_idx, [cur_bs, self.feature_dim])
                self.interpreter.allocate_tensors()
            # Set and invoke
            self.interpreter.set_tensor(self.input_idx, in_arr)
            self.interpreter.invoke()
            out = self.interpreter.get_tensor(self.output_idx)
            out = self._dequantize_output(out)
            # If logits, softmax; if already probs, this is idempotent enough for non-negative sums
            # Detect by checking if rows sum close to 1
            row_sums = out.sum(axis=1, keepdims=True) + 1e-9
            if not np.allclose(row_sums, 1.0, atol=1e-3):
                exps = np.exp(out - out.max(axis=1, keepdims=True))
                out = exps / (exps.sum(axis=1, keepdims=True) + 1e-9)
            probs[start:end] = out.astype(np.float32)
            start = end
        return probs


def plot_loss_curve(batch_losses: List[float], save_path: str):
    plt.figure(figsize=(7, 4))
    plt.plot(np.arange(1, len(batch_losses) + 1), batch_losses, marker='o', linewidth=1)
    plt.title('Cross-Entropy Loss per Batch')
    plt.xlabel('Batch #')
    plt.ylabel('Loss')
    plt.grid(True, alpha=0.3)
    plt.tight_layout()
    plt.savefig(save_path)
    plt.close()


def plot_confusion_matrix(y_true: np.ndarray, y_pred: np.ndarray, classes: List[str], save_path: str):
    cm = confusion_matrix(y_true, y_pred, labels=list(range(len(classes))))
    disp = ConfusionMatrixDisplay(confusion_matrix=cm, display_labels=classes)
    fig, ax = plt.subplots(figsize=(7, 7))
    disp.plot(ax=ax, xticks_rotation=45, cmap='Blues', colorbar=True)
    plt.title('Confusion Matrix')
    plt.tight_layout()
    plt.savefig(save_path)
    plt.close()


def evaluate(model_path: str, csv_path: str, batch_size: int = 128, out_dir: str = "eval_outputs"):
    os.makedirs(out_dir, exist_ok=True)

    # Load label map if present
    label_map = load_label_map(os.path.join(os.path.dirname(csv_path), LABEL_MAP_NPY))

    clf = TFLiteClassifier(model_path)

    X, y_true, classes_from_map = load_dataset('testing_dataset.csv', label_map)

    # Reconcile classes with model output size
    if len(classes_from_map) != clf.num_classes:
        # build classes from y_true values
        uniq_idx = sorted(np.unique(y_true).tolist())
        classes = [f"class_{i}" for i in range(clf.num_classes)]
        for i in uniq_idx:
            if i < len(classes_from_map) and classes_from_map[i] is not None:
                classes[i] = classes_from_map[i]
        classes_from_map = classes

    # Predict probabilities
    probs = clf.predict_proba(X, batch_size=batch_size)
    y_pred = np.argmax(probs, axis=1)

    # Metrics
    acc = accuracy_score(y_true, y_pred)
    f1_macro = f1_score(y_true, y_pred, average='macro', zero_division=0)
    f1_micro = f1_score(y_true, y_pred, average='micro', zero_division=0)

    # Classification report (txt and json)
    cls_report_txt = classification_report(
        y_true, y_pred,
        labels=list(range(clf.num_classes)),
        target_names=classes_from_map,
        zero_division=0
    )
    cls_report_dict = classification_report(
        y_true, y_pred,
        labels=list(range(clf.num_classes)),
        target_names=classes_from_map,
        zero_division=0,
        output_dict=True
    )
    cls_report_txt_path = os.path.join(out_dir, "classification_report.txt")
    cls_report_json_path = os.path.join(out_dir, "classification_report.json")
    with open(cls_report_txt_path, "w") as f:
        f.write(cls_report_txt)
    with open(cls_report_json_path, "w") as f:
        json.dump(cls_report_dict, f, indent=2)

    # Loss per batch curve
    y_one_hot = make_one_hot(y_true, clf.num_classes)
    eps = 1e-9
    # Compute mean loss per batch (over contiguous chunks)
    batch_losses = []
    n = X.shape[0]
    for start in range(0, n, batch_size):
        end = min(start + batch_size, n)
        p = probs[start:end]
        t = y_one_hot[start:end]
        ce = -np.sum(t * np.log(np.clip(p, eps, 1.0)), axis=1)
        batch_losses.append(float(np.mean(ce)))

    plot_loss_curve(batch_losses, os.path.join(out_dir, "loss_curve.png"))
    plot_confusion_matrix(y_true, y_pred, classes_from_map, os.path.join(out_dir, "confusion_matrix.png"))

    # Save metrics
    metrics = {
        "samples": int(X.shape[0]),
        "features": int(X.shape[1]),
        "classes": classes_from_map,
        "num_classes": int(clf.num_classes),
        "accuracy": float(acc),
        "f1_macro": float(f1_macro),
        "f1_micro": float(f1_micro),
        "mean_batch_loss": float(np.mean(batch_losses)),
        "loss_curve_png": os.path.join(out_dir, "loss_curve.png"),
        "confusion_matrix_png": os.path.join(out_dir, "confusion_matrix.png"),
        "classification_report_txt": cls_report_txt_path,
        "classification_report_json": cls_report_json_path,
    }
    with open(os.path.join(out_dir, "metrics.json"), "w") as f:
        json.dump(metrics, f, indent=2)

    print("Evaluation complete:")
    print(json.dumps(metrics, indent=2))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Evaluate a TFLite model on gestures.csv and plot metrics.")
    parser.add_argument("--model", type=str, default=TFLITE_MODEL, help="Path to the TFLite model file.")
    parser.add_argument("--data", type=str, default=DATA_FILE, help="Path to gestures.csv dataset.")
    parser.add_argument("--batch-size", type=int, default=128, help="Batch size for inference and loss curve.")
    parser.add_argument("--out", type=str, default="eval_outputs", help="Output directory for plots and metrics.")
    args = parser.parse_args()

    # Resolve relative paths based on script location
    base_dir = os.path.dirname(os.path.abspath(__file__))
    model_path = args.model if os.path.isabs(args.model) else os.path.join(base_dir, args.model)
    data_path = args.data if os.path.isabs(args.data) else os.path.join(base_dir, args.data)
    out_dir = args.out if os.path.isabs(args.out) else os.path.join(base_dir, args.out)

    evaluate(model_path=model_path, csv_path=data_path, batch_size=args.batch_size, out_dir=out_dir)
