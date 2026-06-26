package com.traffic.service;

import com.traffic.model.TrafficData;
import com.traffic.model.TrafficLevel;
import com.traffic.repository.TrafficDataRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrafficDataService {

    private final TrafficDataRepository trafficDataRepository;
    private final SignalOptimizationService optimizationService;
    private final TrafficSignalService signalService;
    private final NotificationService notificationService;

    public TrafficDataService(TrafficDataRepository trafficDataRepository,
                              SignalOptimizationService optimizationService,
                              TrafficSignalService signalService,
                              NotificationService notificationService) {
        this.trafficDataRepository = trafficDataRepository;
        this.optimizationService = optimizationService;
        this.signalService = signalService;
        this.notificationService = notificationService;
    }

    /**
     * Records a reading. If level is null it is auto-suggested from the vehicle
     * count; an officer-supplied level overrides. Each call:
     *  - stores a historical row,
     *  - computes the green time,
     *  - propagates optimization to that area's signals,
     *  - fires a High Traffic alert when applicable.
     */
    public TrafficData record(String area, int vehicleCount, TrafficLevel level, String recordedBy) {
        TrafficLevel effectiveLevel = level != null ? level : TrafficLevel.fromVehicleCount(vehicleCount);

        TrafficData data = new TrafficData(area, vehicleCount, effectiveLevel, recordedBy);
        data.setGreenTimeSeconds(optimizationService.computeGreenTime(vehicleCount));
        TrafficData saved = trafficDataRepository.save(data);

        signalService.applyOptimizationForArea(area, vehicleCount, effectiveLevel);

        if (effectiveLevel == TrafficLevel.HIGH) {
            notificationService.highTrafficAlert(area, vehicleCount);
        }
        return saved;
    }

    public List<TrafficData> findAll() {
        return trafficDataRepository.findAllByOrderByTimestampDesc();
    }

    public List<TrafficData> findByArea(String area) {
        return trafficDataRepository.findByAreaIgnoreCaseOrderByTimestampDesc(area);
    }

    /** Latest reading per area (the "current" snapshot). */
    public List<TrafficData> latestPerArea() {
        List<TrafficData> all = findAll(); // already newest-first
        java.util.Map<String, TrafficData> latest = new java.util.LinkedHashMap<>();
        for (TrafficData d : all) {
            latest.putIfAbsent(d.getArea().toLowerCase(), d);
        }
        return new java.util.ArrayList<>(latest.values());
    }
}
