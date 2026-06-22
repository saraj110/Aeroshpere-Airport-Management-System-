package com.example.aerosphere;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Flight implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String origin;
    private String destination;
    private LocalDateTime departure;
    private LocalDateTime arrival;
    private String status;
    private int capacity;

    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Head of linked list
    public Node head = null;

    // ---------------- Constructors ----------------
    public Flight() {
        this.status = "On-Time";
    }

    public Flight(String id, String origin, String destination,
                  LocalDateTime departure, LocalDateTime arrival, int capacity) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.departure = departure;
        this.arrival = arrival;
        this.status = "On-Time";
        this.capacity = capacity;
    }

    // ---------------- GETTERS & SETTERS ----------------
    public String getId() { return id; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDeparture() { return departure; }
    public LocalDateTime getArrival() { return arrival; }
    public String getStatus() { return status; }
    public int getCapacity() { return capacity; }

    public void setId(String id) { this.id = id; }
    public void setOrigin(String origin) { this.origin = origin; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setDeparture(LocalDateTime departure) { this.departure = departure; }
    public void setArrival(LocalDateTime arrival) { this.arrival = arrival; }
    public void setStatus(String status) { this.status = status; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    // ---------------- LINKED LIST METHODS ----------------
    // Sorted insertion by departure time
    public void addFlight(Flight flight) {
        Node newNode = new Node(flight);

        // If list is empty or new flight should be at beginning
        if (head == null || flight.getDeparture().isBefore(head.flight.getDeparture())) {
            newNode.next = head;
            head = newNode;
            return;
        }

        // Find the correct position to insert (sorted by departure time)
        Node current = head;
        while (current.next != null &&
                current.next.flight.getDeparture().isBefore(flight.getDeparture())) {
            current = current.next;
        }

        newNode.next = current.next;
        current.next = newNode;
    }

    // Version with Graph - Maintains sorted order
    public void addFlight(Flight flight, Graph graph) {
        addFlight(flight); // add to linked list (sorted)
        if (graph != null && flight != null) flight.addToGraph(graph);
    }

    // Method to sort the entire list by departure time (bubble sort)
    public void sortFlightsByDeparture() {
        if (head == null || head.next == null) return;

        boolean swapped;
        do {
            swapped = false;
            Node current = head;
            Node previous = null;

            while (current != null && current.next != null) {
                Node nextNode = current.next;

                // Compare departure times
                if (current.flight.getDeparture().isAfter(nextNode.flight.getDeparture())) {
                    // Swap nodes
                    if (previous == null) {
                        // Swapping head
                        head = nextNode;
                    } else {
                        previous.next = nextNode;
                    }

                    current.next = nextNode.next;
                    nextNode.next = current;

                    swapped = true;
                }

                previous = current;
                current = current.next;
            }
        } while (swapped);
    }



    // Delete flight with Graph
    public boolean deleteFlight(String id, Graph graph) {
        if (head == null) return false;

        Flight removedFlight = null;

        if (head.flight.getId().equals(id)) {
            removedFlight = head.flight;
            head = head.next;
        } else {
            Node temp = head;
            while (temp.next != null) {
                if (temp.next.flight.getId().equals(id)) {
                    removedFlight = temp.next.flight;
                    temp.next = temp.next.next;
                    break;
                }
                temp = temp.next;
            }
        }

        // Update graph if needed
        if (removedFlight != null && graph != null) {
            String from = removedFlight.getOrigin();
            String to = removedFlight.getDestination();

            // Check if any other flights use same route
            boolean routeUsedElsewhere = false;
            Node temp = head;
            while (temp != null) {
                Flight f = temp.flight;
                if ((f.getOrigin().equals(from) && f.getDestination().equals(to)) ||
                        (f.getOrigin().equals(to) && f.getDestination().equals(from))) {
                    routeUsedElsewhere = true;
                    break;
                }
                temp = temp.next;
            }

            if (!routeUsedElsewhere) {
                graph.removeRoute(from, to);
                graph.removeAirportIfNoRoutes(from);
                graph.removeAirportIfNoRoutes(to);
            }
        }

        return removedFlight != null;
    }

    public Flight findFlight(String id) {
        Node temp = head;
        while (temp != null) {
            if (temp.flight.getId().equals(id)) return temp.flight;
            temp = temp.next;
        }
        return null;
    }

    public String displayFlights() {
        if (head == null) return "No flights available.\n";

        // Ensure flights are sorted by departure time
        sortFlightsByDeparture();
        StringBuilder sb = new StringBuilder();
        sb.append("=== FLIGHTS (Sorted by Departure Time) ===\n\n");

        Node temp = head;
        int count = 1;
        while (temp != null) {
            sb.append("Flight #").append(count).append(":\n");
            sb.append(temp.flight.toString()).append("\n----------------\n");
            temp = temp.next;
            count++;
        }
        return sb.toString();
    }


    // ---------------- GRAPH HELPER ----------------
    public void addToGraph(Graph graph) {
        if (graph == null) return;
        if (origin != null && !origin.isEmpty()) graph.addAirport(origin, origin);
        if (destination != null && !destination.isEmpty()) graph.addAirport(destination, destination);
        graph.addRoute(origin, destination, 1.0);
    }

    public void cancelDueToWeather() {
        this.status = "Cancelled";
    }

    public void rescheduleDueToWeather(Duration delay) {
        if (!"Cancelled".equalsIgnoreCase(this.status)) {
            this.departure = this.departure.plus(delay);
            this.arrival = this.arrival.plus(delay);
            this.status = "Delayed";
        }
    }

    // ---------------- TO STRING ----------------
    @Override
    public String toString() {
        String base = String.format(
                "ID: %s\nOrigin: %s\nDestination: %s\nDeparture: %s\nArrival: %s\nStatus: %s\nCapacity: %d",
                id, origin, destination,
                departure != null ? departure.format(formatter) : "N/A",
                arrival != null ? arrival.format(formatter) : "N/A",
                status, capacity
        );

        if ("Cancelled".equalsIgnoreCase(status)) {
            base += "\n\nRefund Notice: Flight cancelled due to severe weather. Passengers are eligible for full refund.";
        }
        if ("Delayed".equalsIgnoreCase(status)) {
            base += "\n\nDelay Info: Departure " +
                    "and arrival rescheduled by 2 hours due to weather.";
        }

        return base;
    }
    private String statusReason;

    public void setStatusReason(String reason) {
        this.statusReason = reason;
    }

    public String getStatusReason() {
        return statusReason;
    }



}