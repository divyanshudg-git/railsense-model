package com.divyanshu.railsense.prediction;

import com.divyanshu.railsense.api.ModelPredictionResponse;
import com.divyanshu.railsense.api.PredictionResponse;
import com.divyanshu.railsense.api.SensorSnapshot;
import com.divyanshu.railsense.model.ModelInferenceException;
import com.divyanshu.railsense.model.PredictionClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PredictionService {
    private final PredictionRepository repository;
    private final PredictionClient predictionClient;
    private final double failureThreshold;

    public PredictionService(
            PredictionRepository repository,
            PredictionClient predictionClient,
            @Value("${railsense.failure-threshold:0.95}") double failureThreshold) {
        this.repository = repository;
        this.predictionClient = predictionClient;
        this.failureThreshold = failureThreshold;
    }

    @Transactional
    public PredictionResponse create(SensorSnapshot sensors) {
        ModelPredictionResponse result = predictionClient.predict(sensors);
        double probability = result.failure_probability();
        if (!Double.isFinite(probability) || probability < 0.0 || probability > 1.0) {
            throw new ModelInferenceException("Model returned a probability outside [0, 1]");
        }
        PredictionEntity entity = new PredictionEntity(sensors, probability, probability >= failureThreshold);
        return repository.save(entity).toResponse();
    }

    @Transactional(readOnly = true)
    public PredictionResponse get(Long id) {
        return repository.findById(id)
                .map(PredictionEntity::toResponse)
                .orElseThrow(() -> new PredictionNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<PredictionResponse> list() {
        return repository.findAllByOrderByCreatedAtDesc().stream()
                .map(PredictionEntity::toResponse)
                .toList();
    }
}
