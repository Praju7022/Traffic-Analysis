package com.traffic.service;

import com.traffic.dto.RouteResultDTO;
import com.traffic.exception.BadRequestException;
import com.traffic.model.Route;
import com.traffic.repository.RouteRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.ToDoubleFunction;

/**
 * Module 7 — self-contained shortest-path engine. Roads are undirected edges
 * between location nodes. Dijkstra is run twice: once weighted by raw distance
 * (shortest route) and once by congestion-adjusted cost (least congested route).
 */
@Service
public class RouteService {

    private final RouteRepository routeRepository;

    public RouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    public List<Route> findAllEdges() {
        return routeRepository.findAll();
    }

    /** Distinct location names across all edges, sorted, for the dropdowns. */
    public List<String> allLocations() {
        Set<String> locations = new TreeSet<>();
        for (Route r : routeRepository.findAll()) {
            locations.add(r.getSource());
            locations.add(r.getDestination());
        }
        return new ArrayList<>(locations);
    }

    public RouteResultDTO suggest(String source, String destination) {
        if (source == null || destination == null
                || source.isBlank() || destination.isBlank()) {
            throw new BadRequestException("Source and destination are required.");
        }
        if (source.equalsIgnoreCase(destination)) {
            throw new BadRequestException("Source and destination must differ.");
        }

        List<Route> edges = routeRepository.findAll();
        if (edges.isEmpty()) {
            throw new BadRequestException("No road network data available.");
        }

        RouteResultDTO.Path shortest = dijkstra(edges, source, destination, Route::getDistance);
        RouteResultDTO.Path leastCongested = dijkstra(edges, source, destination, Route::weightedCost);

        if (shortest == null || leastCongested == null) {
            throw new BadRequestException(
                    "No path exists between " + source + " and " + destination + ".");
        }

        RouteResultDTO result = new RouteResultDTO();
        result.setSource(source);
        result.setDestination(destination);
        result.setShortest(shortest);
        result.setLeastCongested(leastCongested);
        return result;
    }

    private RouteResultDTO.Path dijkstra(List<Route> edges,
                                         String source,
                                         String destination,
                                         ToDoubleFunction<Route> weightFn) {

        // Build an undirected adjacency list.
        Map<String, List<Edge>> graph = new HashMap<>();
        Set<String> nodes = new LinkedHashSet<>();
        for (Route r : edges) {
            double w = weightFn.applyAsDouble(r);
            graph.computeIfAbsent(r.getSource(), k -> new ArrayList<>())
                    .add(new Edge(r.getDestination(), w));
            graph.computeIfAbsent(r.getDestination(), k -> new ArrayList<>())
                    .add(new Edge(r.getSource(), w));
            nodes.add(r.getSource());
            nodes.add(r.getDestination());
        }

        if (!nodes.contains(source) || !nodes.contains(destination)) {
            return null;
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        for (String n : nodes) {
            dist.put(n, Double.POSITIVE_INFINITY);
        }
        dist.put(source, 0.0);

        PriorityQueue<NodeDist> pq = new PriorityQueue<>();
        pq.add(new NodeDist(source, 0.0));

        while (!pq.isEmpty()) {
            NodeDist current = pq.poll();
            if (current.dist > dist.get(current.node)) {
                continue;
            }
            if (current.node.equals(destination)) {
                break;
            }
            for (Edge e : graph.getOrDefault(current.node, Collections.emptyList())) {
                double nd = current.dist + e.weight;
                if (nd < dist.get(e.target)) {
                    dist.put(e.target, nd);
                    prev.put(e.target, current.node);
                    pq.add(new NodeDist(e.target, nd));
                }
            }
        }

        if (dist.get(destination) == Double.POSITIVE_INFINITY) {
            return null;
        }

        // Reconstruct path.
        List<String> path = new ArrayList<>();
        String at = destination;
        while (at != null) {
            path.add(at);
            at = prev.get(at);
        }
        Collections.reverse(path);

        RouteResultDTO.Path result = new RouteResultDTO.Path();
        result.setNodes(path);
        result.setTotalCost(Math.round(dist.get(destination) * 100.0) / 100.0);
        return result;
    }

    private record Edge(String target, double weight) {
    }

    private static final class NodeDist implements Comparable<NodeDist> {
        final String node;
        final double dist;

        NodeDist(String node, double dist) {
            this.node = node;
            this.dist = dist;
        }

        @Override
        public int compareTo(NodeDist o) {
            return Double.compare(this.dist, o.dist);
        }
    }
}
