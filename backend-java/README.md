# RailSense Spring Boot backend

This Java service owns the HTTP API and prediction history. The existing XGBoost model and feature engineering stay in Python behind the small FastAPI inference service in `../inference`.

## Prerequisites

- Java 17 or newer
- Python 3.10 or newer

## Run locally

From the `railsense-model` repository root, install the Python dependencies and start model inference:

```powershell
python -m pip install -r requirements.txt
python -m uvicorn inference.app:app --host 127.0.0.1 --port 8001
```

In a second terminal, start the Spring Boot API:

```powershell
cd backend-java
.\mvnw.cmd spring-boot:run
```

The API uses a local H2 file database at `backend-java/data/railsense` by default. The model URL and failure threshold can be configured with `RAILSENSE_MODEL_URL` and `RAILSENSE_FAILURE_THRESHOLD`.

## Endpoints

- `GET /api/v1/health` checks that the Spring Boot API is responding. The Python model service also exposes `GET /health`.
- `POST /api/v1/predictions` runs inference and persists the sensor snapshot with its probability and threshold decision.
- `GET /api/v1/predictions` lists saved predictions, newest first.
- `GET /api/v1/predictions/{id}` returns one saved prediction.

Example request:

```json
{
  "TP2": 8.2,
  "TP3": 8.0,
  "H1": 8.1,
  "DV_pressure": 8.3,
  "Reservoirs": 8.1,
  "Oil_temperature": 62.0,
  "Motor_current": 4.2,
  "COMP": 1,
  "MPG": 1,
  "LPS": 1
}
```

## Tests

Run the Java unit and API/database integration tests with `.\mvnw.cmd test` from this directory. The Maven Wrapper downloads the pinned Maven distribution when first used. Run the Python model feature and inference API tests from the repository root with `python -m unittest discover -s tests -v`.

The Java integration test uses an in-memory H2 database and a mocked Python inference client, so it verifies the API, validation, and persistence without requiring the model process to be running.
