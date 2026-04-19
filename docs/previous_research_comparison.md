# Previous Research vs Our XGBoost Classifier

## Previous research baseline

### 1. MetroPT dataset paper
- Authors: Bruno Veloso et al.
- Year: 2022
- Contribution: created and described the MetroPT dataset and evaluation protocol
- Takeaway: foundational dataset paper, not a supervised model benchmark

### 2. Random Forest + SHAP
- Author: Bruna Rafaela Alves Garcia
- Year: 2025
- Approach: supervised Random Forest with class weighting and SHAP explanation
- Reported results:
  - Precision: 0.94
  - Recall: 0.74
  - F1-score: 0.83

### 3. LSTM Autoencoder hybrid
- Authors: Akshitha Mary et al.
- Year: 2025
- Approach: anomaly detection using LSTM and autoencoder combinations
- Reported results for the hybrid model:
  - Precision: 0.98
  - Recall: 0.434
  - F1-score: not clearly reported

### 4. TU Wien comparative thesis
- Author: Stefan Helm
- Year: 2025
- Approach: Random Forest vs LSTM Autoencoder on private rail maintenance data
- Reported pattern:
  - Random Forest: higher precision, lower recall
  - LSTM Autoencoder: higher recall, lower precision
- Note: not evaluated on the same public MetroPT3 setup used in this repo

## Our model

This repository focuses on a clean binary classification problem:
- `0 = normal`
- `1 = failure window`

We use:
- 10 raw sensor inputs
- 13 engineered features derived from pressure, temperature, current, state mismatch, and stability patterns
- an `XGBClassifier` inside a scikit-learn pipeline

## Our reported results

Main held-out test metrics from the saved XGBoost model:

| Metric | Our XGBoost |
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

## Why this is stronger

Under our evaluation setup, the XGBoost model achieves a better balance between precision and recall than the previous references listed above.

- Compared with the Random Forest thesis:
  - higher precision
  - much higher recall
  - much higher F1-score
- Compared with the LSTM autoencoder hybrid:
  - similar precision range
  - much higher recall
  - stronger supervised failure discrimination

## Important caution

These comparisons should be presented carefully because:
- not all prior works use the same split strategy
- some use anomaly detection instead of supervised classification
- some are based on different datasets or different labeling assumptions

The safe conclusion is:

> Under our evaluation setup on MetroPT3, the XGBoost classifier outperformed the previously reviewed approaches on failure detection precision, recall, and F1-score.
