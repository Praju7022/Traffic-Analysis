package com.traffic.dto;

import java.util.List;

public class RouteResultDTO {

    private String source;
    private String destination;
    private Path shortest;
    private Path leastCongested;

    public static class Path {
        private List<String> nodes;
        private double totalCost;

        public List<String> getNodes() {
            return nodes;
        }

        public void setNodes(List<String> nodes) {
            this.nodes = nodes;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public void setTotalCost(double totalCost) {
            this.totalCost = totalCost;
        }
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

    public Path getShortest() {
        return shortest;
    }

    public void setShortest(Path shortest) {
        this.shortest = shortest;
    }

    public Path getLeastCongested() {
        return leastCongested;
    }

    public void setLeastCongested(Path leastCongested) {
        this.leastCongested = leastCongested;
    }
}
