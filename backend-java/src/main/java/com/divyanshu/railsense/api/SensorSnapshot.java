package com.divyanshu.railsense.api;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public record SensorSnapshot(
        @JsonProperty("TP2") @NotNull Double TP2,
        @JsonProperty("TP3") @NotNull Double TP3,
        @JsonProperty("H1") @NotNull Double H1,
        @JsonProperty("DV_pressure") @NotNull Double DV_pressure,
        @JsonProperty("Reservoirs") @NotNull Double Reservoirs,
        @JsonProperty("Oil_temperature") @NotNull Double Oil_temperature,
        @JsonProperty("Motor_current") @NotNull Double Motor_current,
        @JsonProperty("COMP") @NotNull Double COMP,
        @JsonProperty("MPG") @NotNull Double MPG,
        @JsonProperty("LPS") @NotNull Double LPS) {

    public Map<String, Double> toModelPayload() {
        return Map.of(
                "TP2", TP2,
                "TP3", TP3,
                "H1", H1,
                "DV_pressure", DV_pressure,
                "Reservoirs", Reservoirs,
                "Oil_temperature", Oil_temperature,
                "Motor_current", Motor_current,
                "COMP", COMP,
                "MPG", MPG,
                "LPS", LPS);
    }
}
