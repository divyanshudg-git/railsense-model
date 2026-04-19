# RailSense Model

Research-focused repository for the MetroPT3 failure prediction work based on an `XGBClassifier`.

This repository is intended for sharing the model, scripts, and results with other developers and research collaborators.

## What is included

- `scripts/train_xgboost_snapshot.py`
  - trains a snapshot-based XGBoost classifier from MetroPT3 raw sensor data
- `scripts/predict_snapshot.py`
  - runs one-row inference with the saved model
- `artifacts/xgboost_failure_model.pkl`
  - saved scikit-learn pipeline with `XGBClassifier`
- `artifacts/xgboost_metrics.json`
  - saved evaluation metrics
- `data/failure_events.csv`
  - failure event windows used to create labels
- `docs/previous_research_comparison.md`
  - summary of prior work and our comparative results
- `paper/railsense_xgboost_paper.tex`
  - IEEE-style research paper draft based on the current XGBoost study

## Problem setup

We frame the task as binary failure prediction:

- `normal = 0`
- `failure = 1`

Rows inside recorded failure event windows are labeled as failure. All other rows are labeled as normal.

## Features

The model uses:
- 10 raw input features from the dataset
- 13 engineered features created from those raw values

Raw inputs:
- `TP2`
- `TP3`
- `H1`
- `DV_pressure`
- `Reservoirs`
- `Oil_temperature`
- `Motor_current`
- `COMP`
- `MPG`
- `LPS`

Engineered features:
- `pressure_diff`
- `LPS_freq_10min`
- `sensor_divergence`
- `compressor_efficiency`
- `duty_cycle_5min`
- `thermal_index`
- `reservoir_panel_ratio`
- `pressure_variance_10min`
- `motor_thermal_stress`
- `current_spike_freq`
- `load_cycle_regularity`
- `towers_switching_freq`
- `comp_mpg_disagreement`

## Main results

Saved XGBoost model metrics:

| Metric | Value |
| --- | ---: |
| Precision | 0.9785 |
| Recall | 0.9898 |
| F1-score | 0.9842 |
| PR-AUC | 0.9989 |
| Accuracy | 0.9994 |

Confusion matrix:

| True \\ Pred | Normal | Failure |
| --- | ---: | ---: |
| Normal | 297269 | 130 |
| Failure | 61 | 5930 |

Evaluation split details:
- train rows: `1,213,558`
- test rows: `303,390`
- threshold used for failure decision: `0.95`

## Quick start

1. Install dependencies:

```bash
pip install -r requirements.txt
```

2. Place the MetroPT3 sensor CSV locally at:

```text
data/MetroPT3_AirCompressor.csv
```

3. Train the model:

```bash
python scripts/train_xgboost_snapshot.py ^
  --sensor-csv data/MetroPT3_AirCompressor.csv ^
  --events-csv data/failure_events.csv ^
  --output-dir artifacts
```

4. Run one-row inference:

```bash
python scripts/predict_snapshot.py ^
  --model artifacts/xgboost_failure_model.pkl ^
  --input-file sample_input.json
```

## Research comparison

See:

- [docs/previous_research_comparison.md](docs/previous_research_comparison.md)

Key takeaway:

> Under our evaluation setup on MetroPT3, the XGBoost classifier achieved stronger precision, recall, and F1-score than the previously reviewed approaches.
