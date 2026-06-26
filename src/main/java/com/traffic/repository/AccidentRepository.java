package com.traffic.repository;

import com.traffic.model.Accident;
import com.traffic.model.AccidentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AccidentRepository extends MongoRepository<Accident, String> {
    List<Accident> findAllByOrderByReportedAtDesc();
    long countByStatus(AccidentStatus status);
}
