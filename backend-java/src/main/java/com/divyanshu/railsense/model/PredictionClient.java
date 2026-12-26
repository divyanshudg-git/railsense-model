package com.divyanshu.railsense.model;

import com.divyanshu.railsense.api.ModelPredictionResponse;
import com.divyanshu.railsense.api.SensorSnapshot;

public interface PredictionClient {
    ModelPredictionResponse predict(SensorSnapshot snapshot);
}
