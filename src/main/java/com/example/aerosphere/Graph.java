package com.example.aerosphere;

import java.io.Serializable;
import java.util.*;

public class Graph implements Serializable {

    private static final long serialVersionUID = 1L;

    // ----------------- INNER AIRPORT CLASS -----------------
    public static class Airport implements Serializable {
        private static final long serialVersionUID = 1L;

        public String code;
        public String name;

        public Airport(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String toString() {
            return code + " - " + name;
        }
    }

    // ----------------- INNER ROUTE CLASS -----------------
    public static class Route implements Serializable {
        private static final long serialVersionUID = 1L;

        public String destination;
        public double weight;

        public Route(String destination, double weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }

    // ----------------- GRAPH MAPS -----------------
    private final Map<String, Airport> airports = new HashMap<>();
    private final Map<String, List<Route>> adj = new HashMap<>();

    // ----------------- ADD AIRPORT -----------------
    public void addAirport(String code, String name) {
        if (!airports.containsKey(code)) {
            airports.put(code, new Airport(code, name));
            adj.put(code, new ArrayList<>());
        }
    }

    // ----------------- ADD ROUTE -----------------
    public void addRoute(String from, String to, double weight) {
        adj.putIfAbsent(from, new ArrayList<>());
        adj.putIfAbsent(to, new ArrayList<>());
        adj.get(from).add(new Route(to, weight));
        adj.get(to).add(new Route(from, weight)); // Bidirectional
    }

    // ----------------- REMOVE ROUTE -----------------
    public void removeRoute(String from, String to) {
        if (adj.containsKey(from)) {
            adj.get(from).removeIf(r -> r.destination.equals(to));
        }
        if (adj.containsKey(to)) {
            adj.get(to).removeIf(r -> r.destination.equals(from));
        }
    }

    // ----------------- REMOVE AIRPORT IF NO ROUTES -----------------
    public void removeAirportIfNoRoutes(String code) {
        if (adj.containsKey(code) && adj.get(code).isEmpty()) {
            adj.remove(code);
            airports.remove(code);
        }
    }

    public Set<String> getAirportCodes() {
        return airports.keySet();
    }

    // ----------------- DIJKSTRA SUPPORT CLASS -----------------
    private static class PQNode implements Comparable<PQNode>, Serializable {
        private static final long serialVersionUID = 1L;

        String code;
        double dist;

        PQNode(String code, double dist) {
            this.code = code;
            this.dist = dist;
        }

        @Override
        public int compareTo(PQNode o) {
            return Double.compare(this.dist, o.dist);
        }
    }

    public List<Route> getRoutesFrom(String code) {
        return adj.getOrDefault(code, Collections.emptyList());
    }



    // ----------------- SHORTEST PATH -----------------
    public List<String> shortestPath(String src, String dest) {
        return shortestPathAvoiding(src, dest, new HashSet<>());
    }

    public List<String> shortestPathAvoiding(String src, String dest, Set<String> blocked) {

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();

        java.util.PriorityQueue<PQNode> pq = new java.util.PriorityQueue<>();

        // init dist
        for (String a : airports.keySet()) {
            dist.put(a, Double.POSITIVE_INFINITY);
        }

        dist.put(src, 0.0);
        pq.add(new PQNode(src, 0.0));

        while (!pq.isEmpty()) {

            PQNode node = pq.poll();
            String u = node.code;

            if (blocked.contains(u)) continue;
            if (u.equals(dest)) break;

            for (Route r : adj.getOrDefault(u, new ArrayList<>())) {

                String v = r.destination;
                if (blocked.contains(v)) continue;

                double newDist = dist.get(u) + r.weight;

                if (newDist < dist.get(v)) {
                    dist.put(v, newDist);
                    prev.put(v, u);
                    pq.add(new PQNode(v, newDist));
                }
            }
        }

        return buildPath(prev, src, dest);
    }

    // ----------------- BUILD PATH -----------------
    private List<String> buildPath(Map<String, String> prev, String src, String dest) {
        LinkedList<String> path = new LinkedList<>();

        if (!src.equals(dest) && !prev.containsKey(dest)) {
            return path; // no path
        }

        String curr = dest;
        while (curr != null) {
            path.addFirst(curr);
            curr = prev.get(curr);
        }

        return path;
    }
    // Returns the nearest airport from the given origin
    public String findNearestAirport(String origin) {
        if (origin == null || !getAirportCodes().contains(origin)) return null;

        List<Route> routes = getRoutesFrom(origin);
        if (routes.isEmpty()) return null;

        Route nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Route r : routes) {
            if (r.weight < minDistance) {
                minDistance = r.weight;
                nearest = r;
            }
        }

        return nearest != null ? nearest.destination : null;
    }





}