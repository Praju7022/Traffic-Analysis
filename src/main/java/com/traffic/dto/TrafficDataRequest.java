package com.traffic.dto;

import com.traffic.model.TrafficLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class TrafficDataRequest {

    @NotBlank(message = "Area is required")
    private String area;

    @PositiveOrZero(message = "Vehicle count must be zero or positive")
    private int vehicleCount;

    /** Optional override; auto-suggested from vehicle count when null. */
    private TrafficLevel trafficLevel;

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
}
