from __future__ import annotations

import argparse
import ast
import json
import math
import pickle
from pathlib import Path

import pandas as pd


RAW_COLUMNS = [
    "TP2",
    "TP3",
    "H1",
    "DV_pressure",
    "Reservoirs",
    "Oil_temperature",
    "Motor_current",
    "COMP",
    "MPG",
    "LPS",
]


def validate_payload(payload: dict) -> dict[str, float]:
    """Validate and normalize the raw sensor values expected by the model."""
    if not isinstance(payload, dict):
        raise ValueError("Input must be a JSON object")
    missing = [column for column in RAW_COLUMNS if column not in payload]
    if missing:
        raise ValueError(f"Missing raw input columns: {', '.join(missing)}")

    normalized = {}
    for column in RAW_COLUMNS:
        try:
            value = float(payload[column])
        except (TypeError, ValueError) as exc:
            raise ValueError(f"{column} must be a number") from exc
        if not math.isfinite(value):
            raise ValueError(f"{column} must be finite")
        normalized[column] = value
    return normalized


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Run one-row inference with the saved XGBoost model.")
    parser.add_argument("--model", default="artifacts/xgboost_failure_model.pkl", help="Path to saved model")
    parser.add_argument("--input-json", help="JSON object with the 10 raw input values")
    parser.add_argument("--input-file", help="Path to a JSON file with the 10 raw input values")
    return parser.parse_args()


def engineer_features(row: dict[str, float]) -> pd.DataFrame:
    frame = pd.DataFrame([row])
    frame["pressure_diff"] = (frame["TP2"] - frame["TP3"]).abs()
    frame["sensor_divergence"] = (frame["H1"] - frame["TP3"]).abs()
    frame["compressor_efficiency"] = frame["pressure_diff"] / (frame["Motor_current"].abs() + 1e-3)
    frame["LPS_freq_10min"] = (1.0 - frame["LPS"]).abs().clip(lower=0) * 0.2
    frame["duty_cycle_5min"] = frame["COMP"]
    frame["thermal_index"] = ((frame["Oil_temperature"] - 50.0) / 30.0).clip(0, 2)
    frame["reservoir_panel_ratio"] = frame["Reservoirs"] / (frame["DV_pressure"] + 1e-3)
    frame["pressure_variance_10min"] = ((frame["DV_pressure"] - frame["Reservoirs"]).abs() * 8.0).clip(lower=0.05)
    frame["motor_thermal_stress"] = ((frame["Motor_current"] / 6.0) * (frame["Oil_temperature"] / 80.0)).clip(0, 2)
    frame["current_spike_freq"] = ((frame["Motor_current"] - 4.5).clip(lower=0)) / 4.0
    frame["load_cycle_regularity"] = (1.0 - (frame["COMP"] - frame["LPS"]).abs() * 0.5).clip(0, 1)
    frame["towers_switching_freq"] = 0.05
    frame["comp_mpg_disagreement"] = (frame["COMP"].round().astype(int) != frame["MPG"].round().astype(int)).astype(float)
    return frame


def predict_payload(payload: dict, model_path: str | Path = "artifacts/xgboost_failure_model.pkl") -> float:
    """Return the failure probability for a single validated sensor snapshot."""
    normalized = validate_payload(payload)
    with Path(model_path).open("rb") as handle:
        model = pickle.load(handle)

    feature_frame = engineer_features(normalized)
    if hasattr(model.named_steps["imputer"], "feature_names_in_"):
        ordered_columns = list(model.named_steps["imputer"].feature_names_in_)
        feature_frame = feature_frame[ordered_columns]
    return float(model.predict_proba(feature_frame)[0, 1])


def main() -> None:
    args = parse_args()
    if not args.input_json and not args.input_file:
        raise SystemExit("Provide --input-json or --input-file")

    raw_text = Path(args.input_file).read_text(encoding="utf-8") if args.input_file else args.input_json
    try:
        payload = json.loads(raw_text)
    except json.JSONDecodeError:
        payload = ast.literal_eval(raw_text)
    probability = predict_payload(payload, args.model)
    print(json.dumps({"failure_probability": probability}, indent=2))


if __name__ == "__main__":
    main()
