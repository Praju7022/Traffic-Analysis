package com.traffic.service;

import org.springframework.stereotype.Service;

/**
 * Module 5 — deterministic signal-timing rule engine (no ML).
 * Maps a vehicle count to a green-light duration.
 */
@Service
public class SignalOptimizationService {

    public static final int HIGH_GREEN_SECONDS = 90;
    public static final int MEDIUM_GREEN_SECONDS = 60;
    public static final int LOW_GREEN_SECONDS = 30;

    /**
     * &gt; 100 vehicles -&gt; 90s, &gt; 50 -&gt; 60s, otherwise 30s.
     */
    public int computeGreenTime(int vehicleCount) {
        if (vehicleCount > 100) {
            return HIGH_GREEN_SECONDS;
        } else if (vehicleCount > 50) {
            return MEDIUM_GREEN_SECONDS;
        }
        return LOW_GREEN_SECONDS;
    }
}
