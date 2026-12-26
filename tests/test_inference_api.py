import unittest

from fastapi.testclient import TestClient

from inference.app import create_app


SAMPLE = {
    "TP2": 8.2,
    "TP3": 8.0,
    "H1": 8.1,
    "DV_pressure": 8.3,
    "Reservoirs": 8.1,
    "Oil_temperature": 62.0,
    "Motor_current": 4.2,
    "COMP": 1,
    "MPG": 1,
    "LPS": 1,
}


class InferenceApiIntegrationTests(unittest.TestCase):
    def test_predict_endpoint_returns_model_probability(self):
        client = TestClient(create_app(predictor=lambda _: 0.73))
        response = client.post("/predict", json=SAMPLE)
        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json(), {"failure_probability": 0.73})

    def test_predict_endpoint_rejects_missing_sensor_value(self):
        payload = dict(SAMPLE)
        del payload["TP2"]
        client = TestClient(create_app(predictor=lambda _: 0.73))
        response = client.post("/predict", json=payload)
        self.assertEqual(response.status_code, 422)
