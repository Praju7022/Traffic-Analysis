package com.traffic.controller.api;

import com.traffic.dto.AccidentRequest;
import com.traffic.model.Accident;
import com.traffic.model.AccidentStatus;
import com.traffic.service.AccidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accidents")
public class AccidentApiController {

    private final AccidentService accidentService;

    public AccidentApiController(AccidentService accidentService) {
        this.accidentService = accidentService;
    }

    @GetMapping
    public List<Accident> all() {
        return accidentService.findAll();
    }

    @GetMapping("/{id}")
    public Accident one(@PathVariable String id) {
        return accidentService.findById(id);
    }

    /** Any authenticated user (incl. USER role) can file a report. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Accident report(@Valid @RequestBody AccidentRequest req, Authentication auth) {
        return accidentService.report(req.getLocation(), req.getDescription(), auth.getName());
    }

    /** Status updates restricted to TRAFFIC_POLICE/ADMIN. */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAFFIC_POLICE')")
    public Accident updateStatus(@PathVariable String id, @RequestParam AccidentStatus status) {
        return accidentService.updateStatus(id, status);
    }
}
