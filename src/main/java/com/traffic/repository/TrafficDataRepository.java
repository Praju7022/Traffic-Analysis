package com.traffic.repository;

import com.traffic.model.TrafficData;
import com.traffic.model.TrafficLevel;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TrafficDataRepository extends MongoRepository<TrafficData, String> {
    List<TrafficData> findByAreaIgnoreCaseOrderByTimestampDesc(String area);
    List<TrafficData> findAllByOrderByTimestampDesc();
    long countByTrafficLevel(TrafficLevel trafficLevel);
}
