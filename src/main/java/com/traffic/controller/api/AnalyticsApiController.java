package com.traffic.controller.api;

import com.traffic.service.AnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsApiController {

    private final AnalyticsService analyticsService;

    public AnalyticsApiController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("trafficLevelDistribution", analyticsService.trafficLevelDistribution());
        out.put("dailyTrafficTrend", analyticsService.dailyTrafficTrend());
        out.put("monthlyTrafficTrend", analyticsService.monthlyTrafficTrend());
        out.put("accidentsByStatus", analyticsService.accidentsByStatus());
        out.put("accidentsByMonth", analyticsService.accidentsByMonth());
        return out;
    }
}
