package com.divyanshu.railsense.model;

public class ModelInferenceException extends RuntimeException {
    public ModelInferenceException(String message) {
        super(message);
    }

    public ModelInferenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
