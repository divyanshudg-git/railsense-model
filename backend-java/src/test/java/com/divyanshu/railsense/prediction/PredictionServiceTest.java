package com.divyanshu.railsense.prediction;

import com.divyanshu.railsense.api.ModelPredictionResponse;
import com.divyanshu.railsense.api.SensorSnapshot;
import com.divyanshu.railsense.model.PredictionClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PredictionServiceTest {
    @Mock
    private PredictionRepository repository;
    @Mock
    private PredictionClient predictionClient;
    @Test
    void createsAndPersistsFailurePredictionAboveThreshold() {
        SensorSnapshot sensors = sample();
        when(predictionClient.predict(sensors)).thenReturn(new ModelPredictionResponse(0.97));
        when(repository.save(any(PredictionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        PredictionService predictionService = new PredictionService(repository, predictionClient, 0.95);

        var result = predictionService.create(sensors);

        assertEquals(0.97, result.failureProbability());
        assertTrue(result.failureDetected());
        verify(repository).save(any(PredictionEntity.class));
    }

    private SensorSnapshot sample() {
        return new SensorSnapshot(8.2, 8.0, 8.1, 8.3, 8.1, 62.0, 4.2, 1.0, 1.0, 1.0);
    }
}
