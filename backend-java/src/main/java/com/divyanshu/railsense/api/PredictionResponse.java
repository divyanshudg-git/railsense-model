package com.divyanshu.railsense.api;

import java.time.Instant;

public record PredictionResponse(
        Long id,
        Instant createdAt,
        double failureProbability,
        boolean failureDetected,
        SensorSnapshot sensors) {
}
