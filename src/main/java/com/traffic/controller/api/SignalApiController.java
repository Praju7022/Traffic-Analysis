package com.traffic.controller.api;

import com.traffic.dto.SignalRequest;
import com.traffic.model.SignalStatus;
import com.traffic.model.TrafficSignal;
import com.traffic.service.TrafficSignalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/signals")
public class SignalApiController {

    private final TrafficSignalService signalService;

    public SignalApiController(TrafficSignalService signalService) {
        this.signalService = signalService;
    }

    @GetMapping
    public List<TrafficSignal> all() {
        return signalService.findAll();
    }

    @GetMapping("/{id}")
    public TrafficSignal one(@PathVariable String id) {
        return signalService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TrafficSignal create(@Valid @RequestBody SignalRequest req) {
        return signalService.create(req.getLocation(), req.getStatus(), req.getTrafficLevel());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TrafficSignal update(@PathVariable String id, @Valid @RequestBody SignalRequest req) {
        return signalService.update(id, req.getLocation(), req.getStatus(), req.getTrafficLevel());
    }

    /** Quick status flip (admins and traffic police, e.g. during an incident). */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAFFIC_POLICE')")
    public TrafficSignal changeStatus(@PathVariable String id, @RequestParam SignalStatus status) {
        return signalService.changeStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable String id) {
        signalService.delete(id);
    }
}
