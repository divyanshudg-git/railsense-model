package com.divyanshu.railsense.model;

import com.divyanshu.railsense.api.SensorSnapshot;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PythonModelClientTest {
    @Test
    void sendsSensorFieldsAsJsonAndReadsModelProbability() throws Exception {
        AtomicReference<String> receivedBody = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/predict", exchange -> {
            receivedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] response = "{\"failure_probability\":0.42}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });
        server.start();

        try {
            PythonModelClient client = new PythonModelClient(
                    new ObjectMapper(), "http://127.0.0.1:" + server.getAddress().getPort());
            var result = client.predict(new SensorSnapshot(8.2, 8.0, 8.1, 8.3, 8.1, 62.0, 4.2, 1.0, 1.0, 1.0));

            assertEquals(0.42, result.failure_probability());
            var json = new ObjectMapper().readTree(receivedBody.get());
            assertEquals(8.2, json.get("TP2").asDouble());
            assertEquals(8.3, json.get("DV_pressure").asDouble());
        } finally {
            server.stop(0);
        }
    }
}
