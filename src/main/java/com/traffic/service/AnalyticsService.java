package com.traffic.service;

import com.traffic.model.Accident;
import com.traffic.model.TrafficData;
import com.traffic.model.TrafficLevel;
import com.traffic.repository.AccidentRepository;
import com.traffic.repository.TrafficDataRepository;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Module 8 — reporting layer. Returns pre-aggregated maps consumed by Chart.js.
 */
@Service
public class AnalyticsService {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final TrafficDataRepository trafficDataRepository;
    private final AccidentRepository accidentRepository;

    public AnalyticsService(TrafficDataRepository trafficDataRepository,
                            AccidentRepository accidentRepository) {
        this.trafficDataRepository = trafficDataRepository;
        this.accidentRepository = accidentRepository;
    }

    /** Count of current readings per traffic level (LOW/MEDIUM/HIGH). */
    public Map<String, Long> trafficLevelDistribution() {
        Map<String, Long> dist = new LinkedHashMap<>();
        for (TrafficLevel level : TrafficLevel.values()) {
            dist.put(level.name(), 0L);
        }
        for (TrafficData d : trafficDataRepository.findAll()) {
            dist.merge(d.getTrafficLevel().name(), 1L, Long::sum);
        }
        return dist;
    }

    /** Total vehicle count aggregated by day. */
    public Map<String, Long> dailyTrafficTrend() {
        Map<String, Long> trend = new TreeMap<>();
        for (TrafficData d : trafficDataRepository.findAll()) {
            String day = d.getTimestamp().format(DAY_FMT);
            trend.merge(day, (long) d.getVehicleCount(), Long::sum);
        }
        return trend;
    }

    /** Total vehicle count aggregated by month. */
    public Map<String, Long> monthlyTrafficTrend() {
        Map<String, Long> trend = new TreeMap<>();
        for (TrafficData d : trafficDataRepository.findAll()) {
            String month = d.getTimestamp().format(MONTH_FMT);
            trend.merge(month, (long) d.getVehicleCount(), Long::sum);
        }
        return trend;
    }

    /** Accident counts by status. */
    public Map<String, Long> accidentsByStatus() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Accident a : accidentRepository.findAll()) {
            byStatus.merge(a.getStatus().name(), 1L, Long::sum);
        }
        return byStatus;
    }

    /** Accident counts by month. */
    public Map<String, Long> accidentsByMonth() {
        Map<String, Long> byMonth = new TreeMap<>();
        for (Accident a : accidentRepository.findAll()) {
            String month = a.getReportedAt().format(MONTH_FMT);
            byMonth.merge(month, 1L, Long::sum);
        }
        return byMonth;
    }
}
