package com.divyanshu.railsense.prediction;

import com.divyanshu.railsense.api.PredictionResponse;
import com.divyanshu.railsense.api.SensorSnapshot;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "predictions")
public class PredictionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Instant createdAt;
    private double failureProbability;
    private boolean failureDetected;
    private double tp2;
    private double tp3;
    private double h1;
    private double dvPressure;
    private double reservoirs;
    private double oilTemperature;
    private double motorCurrent;
    private double comp;
    private double mpg;
    private double lps;

    protected PredictionEntity() {
    }

    public PredictionEntity(SensorSnapshot sensors, double failureProbability, boolean failureDetected) {
        this.createdAt = Instant.now();
        this.failureProbability = failureProbability;
        this.failureDetected = failureDetected;
        this.tp2 = sensors.TP2();
        this.tp3 = sensors.TP3();
        this.h1 = sensors.H1();
        this.dvPressure = sensors.DV_pressure();
        this.reservoirs = sensors.Reservoirs();
        this.oilTemperature = sensors.Oil_temperature();
        this.motorCurrent = sensors.Motor_current();
        this.comp = sensors.COMP();
        this.mpg = sensors.MPG();
        this.lps = sensors.LPS();
    }

    public PredictionResponse toResponse() {
        SensorSnapshot sensors = new SensorSnapshot(
                tp2, tp3, h1, dvPressure, reservoirs, oilTemperature, motorCurrent, comp, mpg, lps);
        return new PredictionResponse(id, createdAt, failureProbability, failureDetected, sensors);
    }

    public Long getId() {
        return id;
    }

    public double getFailureProbability() {
        return failureProbability;
    }
}
