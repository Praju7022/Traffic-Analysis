package com.traffic.controller.api;

import com.traffic.dto.TrafficDataRequest;
import com.traffic.model.TrafficData;
import com.traffic.service.TrafficDataService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/traffic")
public class TrafficDataApiController {

    private final TrafficDataService trafficDataService;

    public TrafficDataApiController(TrafficDataService trafficDataService) {
        this.trafficDataService = trafficDataService;
    }

    @GetMapping
    public List<TrafficData> all() {
        return trafficDataService.findAll();
    }

    @GetMapping("/latest")
    public List<TrafficData> latest() {
        return trafficDataService.latestPerArea();
    }

    @GetMapping("/area")
    public List<TrafficData> byArea(@RequestParam String area) {
        return trafficDataService.findByArea(area);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAFFIC_POLICE')")
    public TrafficData record(@Valid @RequestBody TrafficDataRequest req, Authentication auth) {
        return trafficDataService.record(
                req.getArea(), req.getVehicleCount(), req.getTrafficLevel(), auth.getName());
    }
}
