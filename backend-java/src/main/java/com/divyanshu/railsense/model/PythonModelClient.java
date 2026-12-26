package com.divyanshu.railsense.model;

import com.divyanshu.railsense.api.ModelPredictionResponse;
import com.divyanshu.railsense.api.SensorSnapshot;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@Component
public class PythonModelClient implements PredictionClient {
    private static final Logger log = LoggerFactory.getLogger(PythonModelClient.class);
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final URI predictionUri;

    public PythonModelClient(
            ObjectMapper objectMapper,
            @Value("${railsense.model.base-url:http://localhost:8001}") String baseUrl) {
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        this.objectMapper = objectMapper;
        this.predictionUri = URI.create(baseUrl).resolve("/predict");
    }

    @Override
    public ModelPredictionResponse predict(SensorSnapshot snapshot) {
        try {
            String requestBody = objectMapper.writeValueAsString(snapshot.toModelPayload());
            log.info("Sending RailSense inference payload ({} JSON characters)", requestBody.length());
            HttpRequest request = HttpRequest.newBuilder(predictionUri)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Python inference returned HTTP {}: {}", response.statusCode(), response.body());
                throw new ModelInferenceException("Python inference returned HTTP " + response.statusCode());
            }
            return objectMapper.readValue(response.body(), ModelPredictionResponse.class);
        } catch (JsonProcessingException exception) {
            throw new ModelInferenceException("Could not serialize model input", exception);
        } catch (IOException exception) {
            log.warn("Python inference request failed: {}", exception.getMessage());
            throw new ModelInferenceException("Model inference service is unavailable", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ModelInferenceException("Model inference request was interrupted", exception);
        }
    }
}
