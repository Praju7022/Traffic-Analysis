package com.traffic.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * A single ground-truth traffic reading logged by Traffic Police.
 * Every submission is stored as a historical row; the latest row per area
 * is treated as the "current" reading on the dashboard.
 */
@Document(collection = "traffic_data")
public class TrafficData {

    @Id
    private String id;

    private String area;
    private int vehicleCount;
    private TrafficLevel trafficLevel;
    private int greenTimeSeconds;           // optimization result for this reading
    private String recordedBy;              // username
    private LocalDateTime timestamp = LocalDateTime.now();

    public TrafficData() {
    }

    public TrafficData(String area, int vehicleCount, TrafficLevel trafficLevel, String recordedBy) {
        this.area = area;
        this.vehicleCount = vehicleCount;
        this.trafficLevel = trafficLevel;
        this.recordedBy = recordedBy;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public int getVehicleCount() {
        return vehicleCount;
    }

    public void setVehicleCount(int vehicleCount) {
        this.vehicleCount = vehicleCount;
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

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
