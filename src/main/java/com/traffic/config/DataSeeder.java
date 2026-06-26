package com.traffic.config;

import com.traffic.model.Accident;
import com.traffic.model.AccidentStatus;
import com.traffic.model.Role;
import com.traffic.model.Route;
import com.traffic.model.SignalStatus;
import com.traffic.model.TrafficLevel;
import com.traffic.model.TrafficSignal;
import com.traffic.repository.AccidentRepository;
import com.traffic.repository.RouteRepository;
import com.traffic.repository.TrafficSignalRepository;
import com.traffic.service.TrafficDataService;
import com.traffic.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds demo accounts and sample data on first run so the app is usable
 * immediately. Idempotent — skips seeding if users already exist.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserService userService;
    private final TrafficSignalRepository signalRepository;
    private final TrafficDataService trafficDataService;
    private final AccidentRepository accidentRepository;
    private final RouteRepository routeRepository;

    public DataSeeder(UserService userService,
                      TrafficSignalRepository signalRepository,
                      TrafficDataService trafficDataService,
                      AccidentRepository accidentRepository,
                      RouteRepository routeRepository) {
        this.userService = userService;
        this.signalRepository = signalRepository;
        this.trafficDataService = trafficDataService;
        this.accidentRepository = accidentRepository;
        this.routeRepository = routeRepository;
    }

    @Override
    public void run(String... args) {
        if (!userService.usernameExists("admin")) {
            userService.register("admin", "admin123", "System Admin", Role.ADMIN);
            userService.register("police", "police123", "Officer Rao", Role.TRAFFIC_POLICE);
            userService.register("user", "user123", "Public User", Role.USER);
            log.info("Seeded demo users: admin/admin123, police/police123, user/user123");
        }

        // Signals — insert-if-missing so new locations are added even when the
        // collection is already populated from a previous run.
        seedSignal("MG Road", SignalStatus.GREEN, TrafficLevel.MEDIUM);
        seedSignal("Ring Road Jn", SignalStatus.RED, TrafficLevel.HIGH);
        seedSignal("Station Circle", SignalStatus.YELLOW, TrafficLevel.LOW);
        seedSignal("Airport Flyover", SignalStatus.GREEN, TrafficLevel.LOW);
        seedSignal("Tech Park", SignalStatus.GREEN, TrafficLevel.HIGH);
        seedSignal("Lake View", SignalStatus.RED, TrafficLevel.MEDIUM);
        seedSignal("City Hospital", SignalStatus.GREEN, TrafficLevel.MEDIUM);
        seedSignal("Market Square", SignalStatus.YELLOW, TrafficLevel.HIGH);

        // Undirected road network for the Dijkstra demo — insert-if-missing.
        seedRoute("MG Road", "Station Circle", 4.0, TrafficLevel.MEDIUM);
        seedRoute("MG Road", "Ring Road Jn", 6.0, TrafficLevel.HIGH);
        seedRoute("Station Circle", "Ring Road Jn", 3.0, TrafficLevel.LOW);
        seedRoute("Ring Road Jn", "Airport Flyover", 5.0, TrafficLevel.MEDIUM);
        seedRoute("Station Circle", "Airport Flyover", 9.0, TrafficLevel.LOW);
        seedRoute("MG Road", "Airport Flyover", 12.0, TrafficLevel.HIGH);
        // New locations wired into the graph.
        seedRoute("MG Road", "Tech Park", 7.0, TrafficLevel.HIGH);
        seedRoute("Tech Park", "Lake View", 4.0, TrafficLevel.MEDIUM);
        seedRoute("Lake View", "Airport Flyover", 6.0, TrafficLevel.LOW);
        seedRoute("Station Circle", "City Hospital", 5.0, TrafficLevel.MEDIUM);
        seedRoute("City Hospital", "Market Square", 3.0, TrafficLevel.HIGH);
        seedRoute("Market Square", "MG Road", 4.0, TrafficLevel.MEDIUM);
        seedRoute("Tech Park", "Market Square", 8.0, TrafficLevel.LOW);
        seedRoute("Lake View", "City Hospital", 7.0, TrafficLevel.MEDIUM);

        if (trafficDataService.findAll().isEmpty()) {
            // record() also drives signal optimization + notifications.
            trafficDataService.record("MG Road", 75, null, "police");
            trafficDataService.record("Ring Road Jn", 140, null, "police");
            trafficDataService.record("Station Circle", 30, null, "police");
            trafficDataService.record("Airport Flyover", 20, null, "police");
            trafficDataService.record("Tech Park", 160, null, "police");
            trafficDataService.record("Lake View", 65, null, "police");
            trafficDataService.record("City Hospital", 55, null, "police");
            trafficDataService.record("Market Square", 120, null, "police");
            log.info("Seeded sample traffic readings");
        }

        if (accidentRepository.count() == 0) {
            Accident a1 = new Accident("Ring Road Jn", "Two-wheeler skid, minor injuries.", "user");
            a1.setStatus(AccidentStatus.UNDER_INVESTIGATION);
            a1.setReportedAt(LocalDateTime.now().minusDays(1));
            Accident a2 = new Accident("MG Road", "Rear-end collision at signal.", "police");
            a2.setStatus(AccidentStatus.RESOLVED);
            a2.setReportedAt(LocalDateTime.now().minusDays(3));
            accidentRepository.saveAll(List.of(a1, a2));
            log.info("Seeded sample accidents");
        }
    }

    /** Insert a signal only if no signal exists for that location yet. */
    private void seedSignal(String location, SignalStatus status, TrafficLevel level) {
        if (signalRepository.findByLocationIgnoreCase(location).isEmpty()) {
            signalRepository.save(new TrafficSignal(location, status, level));
            log.info("Seeded signal: {}", location);
        }
    }

    /** Insert a road edge only if the same undirected pair is not already present. */
    private void seedRoute(String source, String destination, double distance, TrafficLevel level) {
        boolean exists = routeRepository.findAll().stream().anyMatch(r ->
                (r.getSource().equalsIgnoreCase(source) && r.getDestination().equalsIgnoreCase(destination))
                        || (r.getSource().equalsIgnoreCase(destination) && r.getDestination().equalsIgnoreCase(source)));
        if (!exists) {
            routeRepository.save(new Route(source, destination, distance, level));
            log.info("Seeded route edge: {} <-> {}", source, destination);
        }
    }
}
