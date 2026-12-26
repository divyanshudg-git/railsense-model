package com.divyanshu.railsense.api;

import com.divyanshu.railsense.model.PredictionClient;
import com.divyanshu.railsense.prediction.PredictionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:railsense_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class PredictionApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PredictionRepository repository;
    @MockitoBean
    private PredictionClient predictionClient;

    @BeforeEach
    void resetDatabase() {
        repository.deleteAll();
        when(predictionClient.predict(any())).thenReturn(new ModelPredictionResponse(0.97));
    }

    @Test
    void postPersistsPredictionAndGetReadsItBack() throws Exception {
        String body = """
                {"TP2":8.2,"TP3":8.0,"H1":8.1,"DV_pressure":8.3,"Reservoirs":8.1,
                 "Oil_temperature":62.0,"Motor_current":4.2,"COMP":1,"MPG":1,"LPS":1}
                """;

        mockMvc.perform(post("/api/v1/predictions")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.failureProbability").value(0.97))
                .andExpect(jsonPath("$.failureDetected").value(true))
                .andExpect(jsonPath("$.sensors.TP2").value(8.2));

        mockMvc.perform(get("/api/v1/predictions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].failureProbability").value(0.97));
    }

    @Test
    void rejectsRequestWithMissingSensorValue() throws Exception {
        mockMvc.perform(post("/api/v1/predictions")
                        .contentType("application/json")
                        .content("{\"TP2\":8.2}"))
                .andExpect(status().isBadRequest());
    }
}
