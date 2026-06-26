package com.traffic.controller;

import com.traffic.model.AccidentStatus;
import com.traffic.model.SignalStatus;
import com.traffic.model.TrafficLevel;
import com.traffic.service.AccidentService;
import com.traffic.service.AnalyticsService;
import com.traffic.service.NotificationService;
import com.traffic.service.RouteService;
import com.traffic.service.TrafficDataService;
import com.traffic.service.TrafficSignalService;
import com.traffic.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * MVC controllers serving the Thymeleaf pages (Modules 11/12).
 * All dynamic data tables are loaded by JS from the /api endpoints, so these
 * mostly supply enums + the authenticated principal for role-aware rendering.
 */
@Controller
public class PageController {

    private final TrafficSignalService signalService;
    private final AccidentService accidentService;
    private final TrafficDataService trafficDataService;
    private final RouteService routeService;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;
    private final UserService userService;

    public PageController(TrafficSignalService signalService,
                          AccidentService accidentService,
                          TrafficDataService trafficDataService,
                          RouteService routeService,
                          NotificationService notificationService,
                          AnalyticsService analyticsService,
                          UserService userService) {
        this.signalService = signalService;
        this.accidentService = accidentService;
        this.trafficDataService = trafficDataService;
        this.routeService = routeService;
        this.notificationService = notificationService;
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalSignals", signalService.findAll().size());
        model.addAttribute("totalAccidents", accidentService.findAll().size());
        model.addAttribute("totalTrafficRecords", trafficDataService.findAll().size());
        long highCongestion = trafficDataService.latestPerArea().stream()
                .filter(d -> d.getTrafficLevel() == TrafficLevel.HIGH)
                .count();
        model.addAttribute("highCongestionAreas", highCongestion);
        model.addAttribute("recentAlerts", notificationService.recent());
        model.addAttribute("highAreas", trafficDataService.latestPerArea().stream()
                .filter(d -> d.getTrafficLevel() == TrafficLevel.HIGH)
                .toList());
        return "dashboard";
    }

    @GetMapping("/signals")
    public String signals(Model model) {
        model.addAttribute("statuses", SignalStatus.values());
        model.addAttribute("levels", TrafficLevel.values());
        return "signals";
    }

    @GetMapping("/monitoring")
    public String monitoring(Model model) {
        model.addAttribute("levels", TrafficLevel.values());
        return "monitoring";
    }

    @GetMapping("/accidents")
    public String accidents(Model model) {
        model.addAttribute("statuses", AccidentStatus.values());
        return "accidents";
    }

    @GetMapping("/routes")
    public String routes(Model model) {
        model.addAttribute("locations", routeService.allLocations());
        return "routes";
    }

    @GetMapping("/reports")
    public String reports() {
        return "reports";
    }

    @GetMapping("/profile")
    public String profile(Model model, Authentication authentication) {
        model.addAttribute("profile", userService.findByUsername(authentication.getName()));
        return "profile";
    }
}
