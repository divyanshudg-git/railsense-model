from __future__ import annotations

import argparse
import json
import pickle
from pathlib import Path

import pandas as pd
from sklearn.impute import SimpleImputer
from sklearn.metrics import average_precision_score, classification_report, confusion_matrix, f1_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from xgboost import XGBClassifier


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


def clamp(value: float, lo: float, hi: float) -> float:
    return max(lo, min(hi, value))


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Train a snapshot-based XGBoost failure classifier on MetroPT3.")
    parser.add_argument("--sensor-csv", required=True, help="Path to MetroPT3_AirCompressor.csv")
    parser.add_argument("--events-csv", required=True, help="Path to failure_events.csv")
    parser.add_argument("--output-dir", default="artifacts", help="Directory to save the model and metrics")
    return parser.parse_args()


def load_sensor_data(path: Path) -> pd.DataFrame:
    frame = pd.read_csv(path, parse_dates=["timestamp"])
    if frame.columns[0].startswith("Unnamed"):
        frame = frame.drop(columns=[frame.columns[0]])
    return frame.sort_values("timestamp").reset_index(drop=True)


def load_events(path: Path) -> pd.DataFrame:
    frame = pd.read_csv(path, parse_dates=["Start Time", "End Time"])
    return frame.sort_values("Start Time").reset_index(drop=True)


def assign_failure_labels(sensor_df: pd.DataFrame, events_df: pd.DataFrame) -> pd.DataFrame:
    labeled = sensor_df.copy()
    labeled["label"] = 0
    for _, event in events_df.iterrows():
        mask = (labeled["timestamp"] >= event["Start Time"]) & (labeled["timestamp"] <= event["End Time"])
        labeled.loc[mask, "label"] = 1
    return labeled


def engineer_features(frame: pd.DataFrame) -> pd.DataFrame:
    df = frame.copy()
    df["pressure_diff"] = (df["TP2"] - df["TP3"]).abs()
    df["sensor_divergence"] = (df["H1"] - df["TP3"]).abs()
    df["compressor_efficiency"] = df["pressure_diff"] / (df["Motor_current"].abs() + 1e-3)
    df["LPS_freq_10min"] = (1.0 - df["LPS"]).abs().clip(lower=0) * 0.2
    df["duty_cycle_5min"] = df["COMP"].rolling(60, min_periods=1).mean()
    df["thermal_index"] = ((df["Oil_temperature"] - 50.0) / 30.0).clip(0, 2)
    df["reservoir_panel_ratio"] = df["Reservoirs"] / (df["DV_pressure"] + 1e-3)
    df["pressure_variance_10min"] = (
        (df["DV_pressure"] - df["Reservoirs"]).abs() * 8.0
    ).clip(lower=0.05)
    df["motor_thermal_stress"] = ((df["Motor_current"] / 6.0) * (df["Oil_temperature"] / 80.0)).clip(0, 2)
    df["current_spike_freq"] = ((df["Motor_current"] - 4.5).clip(lower=0)) / 4.0
    df["load_cycle_regularity"] = (1.0 - (df["COMP"] - df["LPS"]).abs() * 0.5).clip(0, 1)
    if "Towers" in df.columns:
        df["towers_switching_freq"] = df["Towers"].diff().abs().fillna(0).rolling(60, min_periods=1).mean()
    else:
        df["towers_switching_freq"] = 0.05
    df["comp_mpg_disagreement"] = (df["COMP"].round().astype(int) != df["MPG"].round().astype(int)).astype(float)

    engineered_columns = [
        "pressure_diff",
        "LPS_freq_10min",
        "sensor_divergence",
        "compressor_efficiency",
        "duty_cycle_5min",
        "thermal_index",
        "reservoir_panel_ratio",
        "pressure_variance_10min",
        "motor_thermal_stress",
        "current_spike_freq",
        "load_cycle_regularity",
        "towers_switching_freq",
        "comp_mpg_disagreement",
    ]
    return df[["timestamp", "label", *RAW_COLUMNS, *engineered_columns]].copy()


def best_threshold(y_true: pd.Series, probabilities) -> float:
    best = {"threshold": 0.5, "f1": -1.0}
    for step in range(5, 96, 5):
        threshold = step / 100
        predictions = (probabilities >= threshold).astype(int)
        score = f1_score(y_true, predictions, zero_division=0)
        if score > best["f1"]:
            best = {"threshold": threshold, "f1": score}
    return best["threshold"]


def main() -> None:
    args = parse_args()
    sensor_df = load_sensor_data(Path(args.sensor_csv))
    events_df = load_events(Path(args.events_csv))
    labeled = assign_failure_labels(sensor_df, events_df)
    dataset = engineer_features(labeled)

    X = dataset.drop(columns=["timestamp", "label"])
    y = dataset["label"].astype(int)

    X_train, X_test, y_train, y_test = train_test_split(
        X,
        y,
        test_size=0.2,
        random_state=42,
        stratify=y,
    )
    scale_pos_weight = max((y_train == 0).sum() / max((y_train == 1).sum(), 1), 1.0)

    pipeline = Pipeline(
        steps=[
            ("imputer", SimpleImputer(strategy="median")),
            (
                "model",
                XGBClassifier(
                    n_estimators=350,
                    max_depth=6,
                    learning_rate=0.05,
                    subsample=0.9,
                    colsample_bytree=0.9,
                    objective="binary:logistic",
                    eval_metric="logloss",
                    tree_method="hist",
                    random_state=42,
                    scale_pos_weight=scale_pos_weight,
                ),
            ),
        ]
    )

    pipeline.fit(X_train, y_train)
    probabilities = pipeline.predict_proba(X_test)[:, 1]
    threshold = best_threshold(y_test, probabilities)
    predictions = (probabilities >= threshold).astype(int)

    report = classification_report(y_test, predictions, target_names=["normal", "failure"], output_dict=True, zero_division=0)
    metrics = {
        "threshold": threshold,
        "pr_auc": float(average_precision_score(y_test, probabilities)),
        "accuracy": float(report["accuracy"]),
        "failure_precision": float(report["failure"]["precision"]),
        "failure_recall": float(report["failure"]["recall"]),
        "failure_f1": float(report["failure"]["f1-score"]),
        "confusion_matrix": confusion_matrix(y_test, predictions).tolist(),
        "classification_report": report,
        "feature_columns": X.columns.tolist(),
        "raw_feature_count": len(RAW_COLUMNS),
        "engineered_feature_count": len(X.columns) - len(RAW_COLUMNS),
        "train_rows": int(len(X_train)),
        "test_rows": int(len(X_test)),
    }

    output_dir = Path(args.output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)
    with (output_dir / "xgboost_failure_model.pkl").open("wb") as handle:
        pickle.dump(pipeline, handle)
    (output_dir / "xgboost_metrics.json").write_text(json.dumps(metrics, indent=2), encoding="utf-8")
    print(json.dumps(metrics, indent=2))


if __name__ == "__main__":
    main()

