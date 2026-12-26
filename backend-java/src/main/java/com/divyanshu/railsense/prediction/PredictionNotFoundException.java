package com.divyanshu.railsense.prediction;

public class PredictionNotFoundException extends RuntimeException {
    public PredictionNotFoundException(Long id) {
        super("Prediction " + id + " was not found");
    }
}
