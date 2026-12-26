import math
import unittest

from scripts.predict_snapshot import engineer_features, validate_payload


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


class PredictionSnapshotUnitTests(unittest.TestCase):
    def test_engineers_expected_feature_columns(self):
        frame = engineer_features(validate_payload(SAMPLE))
        self.assertEqual(len(frame), 1)
        self.assertAlmostEqual(frame.loc[0, "pressure_diff"], 0.2)
        self.assertIn("motor_thermal_stress", frame.columns)

    def test_rejects_missing_sensor_value(self):
        payload = dict(SAMPLE)
        del payload["TP2"]
        with self.assertRaisesRegex(ValueError, "Missing raw input columns: TP2"):
            validate_payload(payload)

    def test_rejects_non_finite_sensor_value(self):
        payload = dict(SAMPLE, TP2=math.nan)
        with self.assertRaisesRegex(ValueError, "TP2 must be finite"):
            validate_payload(payload)


if __name__ == "__main__":
    unittest.main()
