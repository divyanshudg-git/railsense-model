package com.divyanshu.railsense.api;

import com.divyanshu.railsense.model.ModelInferenceException;
import com.divyanshu.railsense.prediction.PredictionNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(PredictionNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(PredictionNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(ModelInferenceException.class)
    public ResponseEntity<Map<String, String>> modelUnavailable(ModelInferenceException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", exception.getMessage()));
    }
}
