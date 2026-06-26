package com.traffic.repository;

import com.traffic.model.TrafficLevel;
import com.traffic.model.TrafficSignal;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TrafficSignalRepository extends MongoRepository<TrafficSignal, String> {
    List<TrafficSignal> findByLocationIgnoreCase(String location);
    long countByTrafficLevel(TrafficLevel trafficLevel);
}
