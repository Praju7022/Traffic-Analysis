package com.traffic.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "traffic_signals")
public class TrafficSignal {

    @Id
    private String id;

    private String location;          // area / intersection name
    private SignalStatus status = SignalStatus.RED;
    private TrafficLevel trafficLevel = TrafficLevel.LOW;

    /** Computed green-light duration in seconds (Module 5). */
    private int greenTimeSeconds = 30;

    private LocalDateTime updatedAt = LocalDateTime.now();

    public TrafficSignal() {
    }

    public TrafficSignal(String location, SignalStatus status, TrafficLevel trafficLevel) {
        this.location = location;
        this.status = status;
        this.trafficLevel = trafficLevel;
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public SignalStatus getStatus() {
        return status;
    }

    public void setStatus(SignalStatus status) {
        this.status = status;
    }

    public TrafficLevel getTrafficLevel() {
        return trafficLevel;
    }

    public void setTrafficLevel(TrafficLevel trafficLevel) {
        this.trafficLevel = trafficLevel;
    }

    public int getGreenTimeSeconds() {
        return greenTimeSeconds;
    }

    public void setGreenTimeSeconds(int greenTimeSeconds) {
        this.greenTimeSeconds = greenTimeSeconds;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
