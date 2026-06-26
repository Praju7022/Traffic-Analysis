package com.traffic.service;

import com.traffic.exception.ResourceNotFoundException;
import com.traffic.model.Accident;
import com.traffic.model.AccidentStatus;
import com.traffic.repository.AccidentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccidentService {

    private final AccidentRepository accidentRepository;
    private final NotificationService notificationService;

    public AccidentService(AccidentRepository accidentRepository,
                           NotificationService notificationService) {
        this.accidentRepository = accidentRepository;
        this.notificationService = notificationService;
    }

    public Accident report(String location, String description, String reportedBy) {
        Accident accident = new Accident(location, description, reportedBy);
        Accident saved = accidentRepository.save(accident);
        notificationService.accidentAlert(location);
        return saved;
    }

    public List<Accident> findAll() {
        return accidentRepository.findAllByOrderByReportedAtDesc();
    }

    public Accident findById(String id) {
        return accidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accident not found: " + id));
    }

    /** Status updates are restricted to TRAFFIC_POLICE/ADMIN at the controller layer. */
    public Accident updateStatus(String id, AccidentStatus status) {
        Accident accident = findById(id);
        accident.setStatus(status);
        accident.setUpdatedAt(LocalDateTime.now());
        return accidentRepository.save(accident);
    }
}
