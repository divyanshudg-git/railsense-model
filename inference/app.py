from __future__ import annotations

import os
from pathlib import Path
from typing import Callable

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, ConfigDict

from scripts.predict_snapshot import predict_payload


class SensorSnapshot(BaseModel):
    model_config = ConfigDict(extra="forbid")

    TP2: float
    TP3: float
    H1: float
    DV_pressure: float
    Reservoirs: float
    Oil_temperature: float
    Motor_current: float
    COMP: float
    MPG: float
    LPS: float


class PredictionResult(BaseModel):
    failure_probability: float


def create_app(predictor: Callable[[dict], float] | None = None) -> FastAPI:
    app = FastAPI(title="RailSense Model Inference", version="1.0.0")
    model_path = Path(os.getenv("RAILSENSE_MODEL_PATH", "artifacts/xgboost_failure_model.pkl"))

    @app.get("/health")
    def health() -> dict[str, str]:
        return {"status": "ok"}

    @app.post("/predict", response_model=PredictionResult)
    def predict(snapshot: SensorSnapshot) -> PredictionResult:
        try:
            probability = (
                predictor(snapshot.model_dump())
                if predictor is not None
                else predict_payload(snapshot.model_dump(), model_path)
            )
        except (OSError, ValueError, KeyError) as exc:
            raise HTTPException(status_code=503, detail="Model inference is unavailable") from exc
        return PredictionResult(failure_probability=probability)

    return app


app = create_app()
