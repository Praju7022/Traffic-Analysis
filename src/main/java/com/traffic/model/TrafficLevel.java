package com.traffic.model;

/**
 * Congestion level for an area. The multiplier is used by the route engine
 * to turn raw distance into a congestion-adjusted weighted cost.
 */
public enum TrafficLevel {
    LOW(1.0),
    MEDIUM(1.5),
    HIGH(2.5);

    private final double congestionMultiplier;

    TrafficLevel(double congestionMultiplier) {
        this.congestionMultiplier = congestionMultiplier;
    }

    public double getCongestionMultiplier() {
        return congestionMultiplier;
    }

    /** Auto-suggest a level from a vehicle count. */
    public static TrafficLevel fromVehicleCount(int vehicleCount) {
        if (vehicleCount > 100) {
            return HIGH;
        } else if (vehicleCount > 50) {
            return MEDIUM;
        }
        return LOW;
    }
}
