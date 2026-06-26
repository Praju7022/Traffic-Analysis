package com.traffic.dto;

import com.traffic.model.SignalStatus;
import com.traffic.model.TrafficLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SignalRequest {

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Status is required")
    private SignalStatus status;

    @NotNull(message = "Traffic level is required")
    private TrafficLevel trafficLevel;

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
}
