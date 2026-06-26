package com.traffic.service;

import com.traffic.exception.ResourceNotFoundException;
import com.traffic.model.SignalStatus;
import com.traffic.model.TrafficLevel;
import com.traffic.model.TrafficSignal;
import com.traffic.repository.TrafficSignalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TrafficSignalService {

    private final TrafficSignalRepository signalRepository;
    private final SignalOptimizationService optimizationService;
    private final NotificationService notificationService;

    public TrafficSignalService(TrafficSignalRepository signalRepository,
                                SignalOptimizationService optimizationService,
                                NotificationService notificationService) {
        this.signalRepository = signalRepository;
        this.optimizationService = optimizationService;
        this.notificationService = notificationService;
    }

    public List<TrafficSignal> findAll() {
        return signalRepository.findAll();
    }

    public TrafficSignal findById(String id) {
        return signalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Signal not found: " + id));
    }

    public TrafficSignal create(String location, SignalStatus status, TrafficLevel trafficLevel) {
        TrafficSignal signal = new TrafficSignal(location, status, trafficLevel);
        signal.setGreenTimeSeconds(greenTimeForLevel(trafficLevel));
        return signalRepository.save(signal);
    }

    public TrafficSignal update(String id, String location, SignalStatus status, TrafficLevel trafficLevel) {
        TrafficSignal signal = findById(id);
        boolean newlyFailed = status == SignalStatus.NON_FUNCTIONAL
                && signal.getStatus() != SignalStatus.NON_FUNCTIONAL;

        signal.setLocation(location);
        signal.setStatus(status);
        signal.setTrafficLevel(trafficLevel);
        signal.setGreenTimeSeconds(greenTimeForLevel(trafficLevel));
        signal.setUpdatedAt(LocalDateTime.now());
        TrafficSignal saved = signalRepository.save(signal);

        if (newlyFailed) {
            notificationService.signalFailureAlert(saved.getLocation());
        }
        return saved;
    }

    /** Quick status flip without the full edit form. */
    public TrafficSignal changeStatus(String id, SignalStatus status) {
        TrafficSignal signal = findById(id);
        boolean newlyFailed = status == SignalStatus.NON_FUNCTIONAL
                && signal.getStatus() != SignalStatus.NON_FUNCTIONAL;
        signal.setStatus(status);
        signal.setUpdatedAt(LocalDateTime.now());
        TrafficSignal saved = signalRepository.save(signal);
        if (newlyFailed) {
            notificationService.signalFailureAlert(saved.getLocation());
        }
        return saved;
    }

    public void delete(String id) {
        if (!signalRepository.existsById(id)) {
            throw new ResourceNotFoundException("Signal not found: " + id);
        }
        signalRepository.deleteById(id);
    }

    /**
     * Recompute and apply green time to all signals in an area when fresh
     * traffic data arrives (Module 5 linkage).
     */
    public void applyOptimizationForArea(String area, int vehicleCount, TrafficLevel level) {
        int greenTime = optimizationService.computeGreenTime(vehicleCount);
        List<TrafficSignal> signals = signalRepository.findByLocationIgnoreCase(area);
        for (TrafficSignal signal : signals) {
            signal.setTrafficLevel(level);
            signal.setGreenTimeSeconds(greenTime);
            signal.setUpdatedAt(LocalDateTime.now());
        }
        signalRepository.saveAll(signals);
    }

    private int greenTimeForLevel(TrafficLevel level) {
        return switch (level) {
            case HIGH -> SignalOptimizationService.HIGH_GREEN_SECONDS;
            case MEDIUM -> SignalOptimizationService.MEDIUM_GREEN_SECONDS;
            case LOW -> SignalOptimizationService.LOW_GREEN_SECONDS;
        };
    }
}
