package com.traffic.controller.api;

import com.traffic.dto.RouteResultDTO;
import com.traffic.model.Route;
import com.traffic.service.RouteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
public class RouteApiController {

    private final RouteService routeService;

    public RouteApiController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/edges")
    public List<Route> edges() {
        return routeService.findAllEdges();
    }

    @GetMapping("/locations")
    public List<String> locations() {
        return routeService.allLocations();
    }

    @GetMapping("/suggest")
    public RouteResultDTO suggest(@RequestParam String source, @RequestParam String destination) {
        return routeService.suggest(source, destination);
    }
}
