package com.divyanshu.railsense.api;

import com.divyanshu.railsense.prediction.PredictionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/predictions")
public class PredictionController {
    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping
    public ResponseEntity<PredictionResponse> create(@Valid @RequestBody SensorSnapshot sensors) {
        PredictionResponse response = predictionService.create(sensors);
        return ResponseEntity.created(URI.create("/api/v1/predictions/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public PredictionResponse get(@PathVariable Long id) {
        return predictionService.get(id);
    }

    @GetMapping
    public List<PredictionResponse> list() {
        return predictionService.list();
    }
}
