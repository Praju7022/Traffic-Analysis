package com.traffic.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * A road segment modeled as an undirected edge between two location nodes,
 * with a raw distance (km) and a current congestion level. The route engine
 * (Dijkstra) consumes these as graph edges.
 */
@Document(collection = "routes")
public class Route {

    @Id
    private String id;

    private String source;
    private String destination;
    private double distance;                 // km
    private TrafficLevel trafficLevel = TrafficLevel.LOW;

    public Route() {
    }

    public Route(String source, String destination, double distance, TrafficLevel trafficLevel) {
        this.source = source;
        this.destination = destination;
        this.distance = distance;
        this.trafficLevel = trafficLevel;
    }

    /** Congestion-adjusted cost = distance * congestion multiplier. */
    public double weightedCost() {
        return distance * trafficLevel.getCongestionMultiplier();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public TrafficLevel getTrafficLevel() {
        return trafficLevel;
    }

    public void setTrafficLevel(TrafficLevel trafficLevel) {
        this.trafficLevel = trafficLevel;
    }
}
