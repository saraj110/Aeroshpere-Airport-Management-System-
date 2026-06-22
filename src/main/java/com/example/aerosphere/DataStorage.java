
package com.example.aerosphere;

import java.io.*;
import java.util.ArrayList;

public class DataStorage {

    private static final String FLIGHTS_FILE = "flights.data";
    private static final String WEATHER_FILE = "weather_manager.data"; // Updated filename
    private static final String GRAPH_FILE = "graph.data";
    private static final String SECURITY_FILE = "security_data.ser";
    private static final String PASSENGER_DIR = "passenger_data/";

    static {
        new File(PASSENGER_DIR).mkdirs();
    }

    // ------------------- SAVE WEATHER MANAGER -------------------
    public static void saveWeatherManager(WeatherManager weatherManager) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(WEATHER_FILE))) {
            oos.writeObject(weatherManager);
            System.out.println("Weather manager saved successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------- LOAD WEATHER MANAGER -------------------
    public static WeatherManager loadWeatherManager() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(WEATHER_FILE))) {
            return (WeatherManager) ois.readObject();
        } catch (Exception e) {
            System.out.println("No previous weather manager found. Creating new one.");
            return new WeatherManager(); // return new manager
        }
    }

    // ------------------- SAVE FLIGHTS -------------------
    public static void saveFlights(Flight flightListHead) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FLIGHTS_FILE))) {
            oos.writeObject(flightListHead);
            System.out.println("Flights saved successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------- LOAD FLIGHTS -------------------
    public static Flight loadFlights() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FLIGHTS_FILE))) {
            return (Flight) ois.readObject();
        } catch (Exception e) {
            System.out.println("No previous flight data found.");
            return new Flight(); // return empty list
        }
    }

    // Load passenger queue (passenger lifecycle manager)
    public static Boarding loadPassengerQueue(String flightId) {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(PASSENGER_DIR + flightId + "_passenger.dat"))) {
            return (Boarding) ois.readObject();
        } catch (Exception e) {
            System.out.println("No saved passenger queue for flight " + flightId + ". Creating new one.");
            return new Boarding(); // empty manager
        }
    }

    // Save passenger queue
    public static void savePassengerQueue(Boarding boarding, String flightId) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(PASSENGER_DIR + flightId + "_passenger.dat"))) {
            oos.writeObject(boarding);
            System.out.println("Passenger queue saved for flight " + flightId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------- SECURITY -------------------
    public static void saveSecurityRecords(ArrayList<Security> securityList) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SECURITY_FILE))) {
            oos.writeObject(securityList);
            System.out.println("Security records saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving security records: " + e.getMessage());
        }
    }

    public static ArrayList<Security> loadSecurityRecords() {
        File file = new File(SECURITY_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Security>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading security records: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ------------------- GRAPH -------------------
    public static void saveGraph(Graph graph) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(GRAPH_FILE))) {
            out.writeObject(graph);
        } catch (Exception e) {
            System.out.println("Error saving graph: " + e.getMessage());
        }
    }

    public static Graph loadGraph() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(GRAPH_FILE))) {
            return (Graph) in.readObject();
        } catch (Exception e) {
            System.out.println("No graph found — creating new...");
            return new Graph();
        }
    }
}