package com.example.aerosphere;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;

public class WeatherManager implements Serializable {

    private static final long serialVersionUID = 1L;

    // Weather conditions
    private static final String[] CONDITIONS =
            {"Sunny", "Cloudy", "Rain", "Fog", "Thunderstorm", "Windy"};

    // Queue implementation (inner classes)
    private static class QueueNode implements Serializable {
        private static final long serialVersionUID = 1L;
        WeatherData data;
        QueueNode next;

        QueueNode(WeatherData w) {
            data = w;
            next = null;
        }
    }

    // Data class for weather information
    public static class WeatherData implements Serializable {
        private static final long serialVersionUID = 1L;
        private String condition;
        private String alert;
        private String temperature;
        private long timestamp;

        public WeatherData(String condition, String alert, String temperature) {
            this.condition = condition;
            this.alert = alert;
            this.temperature = temperature;
            this.timestamp = System.currentTimeMillis();
        }

        public String getCondition() { return condition; }
        public String getAlert() { return alert; }
        public String getTemperature() { return temperature; }
        public long getTimestamp() { return timestamp; }

        @Override
        public String toString() {
            return "Weather Update:\nCondition: " + condition +
                    "\nAlert: " + alert +
                    "\nTemperature: " + temperature +
                    "\nTime: " + new java.util.Date(timestamp);
        }
    }

    // Queue management
    private QueueNode front, rear;

    // Current weather
    private WeatherData currentWeather;

    // Constructor
    public WeatherManager() {
        front = rear = null;
        currentWeather = null;
    }

    // --- Weather Generation ---
    public WeatherData generateWeather() {
        Random r = new Random();
        String condition = CONDITIONS[r.nextInt(CONDITIONS.length)];

        String alert;
        switch (condition) {
            case "Fog":
                alert = "Low visibility! Expect delays.";
                break;
            case "Rain":
                alert = "Wet runway. Landings may be slower.";
                break;
            case "Thunderstorm":
                alert = "Severe weather! Possible flight cancellations.";
                break;
            case "Windy":
                alert = "Crosswind alert for pilots.";
                break;
            default:
                alert = "No severe weather.";
        }

        int temp = 15 + r.nextInt(20); // 15°C–35°C
        WeatherData weather = new WeatherData(condition, alert, temp + "°C");

        // Set as current weather and add to queue
        setCurrentWeather(weather);
        addToQueue(weather);

        return weather;
    }

    // --- Queue Operations ---
    public void addToQueue(WeatherData update) {
        QueueNode newNode = new QueueNode(update);
        if (rear == null) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
    }



    public WeatherData peekQueue() {
        return (front != null) ? front.data : null;
    }

    public boolean isQueueEmpty() {
        return front == null;
    }

    // --- Current Weather Management ---
    public void setCurrentWeather(WeatherData weather) {
        this.currentWeather = weather;
    }

    public WeatherData getCurrentWeather() {
        return currentWeather;
    }

    public WeatherData getPreviousWeather() {
        return peekQueue();
    }


    public String getCurrentWeatherSummary() {
        if (currentWeather == null) {
            return "No current weather data available.";
        }
        return currentWeather.toString();
    }

    // --- Weather Impact Analysis ---
    public String analyzeWeatherImpact(String weatherCondition) {

        switch (weatherCondition.toLowerCase()) {

            case "fog":
                return "High Impact: Due to fog and low visibility, flights are cancelled for safety.";

            case "thunderstorm":
                return "Moderate Impact: Flights departing within the next 4 hours may be delayed by 2–3 hours.";

            case "rain":
            case "windy":
                return "Low Impact: Minor delays possible. Most flights operate normally.";

            case "sunny":
            case "cloudy":
                return "No Impact: Normal flight operations.";

            default:
                return "Impact unknown. Monitor further weather updates.";
        }
    }


    public void applyWeatherToFlight(Flight flight) {
        if (flight == null || currentWeather == null) return;

        String condition = currentWeather.getCondition().toLowerCase();
        LocalDateTime now = LocalDateTime.now();

        // Clear previous status reason first
        flight.setStatusReason(null);

        // -------- FOG → CANCEL --------
        if (condition.equals("fog")) {
            LocalDateTime dep = flight.getDeparture();
            if (dep != null &&
                    dep.isAfter(now) &&
                    dep.isBefore(now.plusHours(3))) {
                int delayHours = new java.util.Random().nextBoolean() ? 2 : 3;
                flight.setStatus("Cancelled");
                flight.setStatusReason("Cancelled due to fog");
            } else {
                // If not in the next 3 hours, keep as On-Time
                flight.setStatus("On-Time");
            }
            return;
        }

        // -------- THUNDERSTORM → DELAY (ONLY NEXT 4 HOURS) --------
        if (condition.equals("thunderstorm")) {
            LocalDateTime dep = flight.getDeparture();
            if (dep != null &&
                    dep.isAfter(now) &&
                    dep.isBefore(now.plusHours(4))) {
                int delayHours = new java.util.Random().nextBoolean() ? 2 : 3;
                flight.rescheduleDueToWeather(Duration.ofHours(delayHours));
                flight.setStatus("Delayed");
                flight.setStatusReason("Delayed due to thunderstorm");
            } else {
                // If not in the next 4 hours, keep as On-Time
                flight.setStatus("On-Time");
            }
            return;
        }

        // -------- ALL OTHER WEATHER → ON TIME --------
        flight.setStatus("On-Time");
        // statusReason is already cleared at the beginning
    }

    public boolean hasSevereWeather() {
        WeatherData current = getCurrentWeather();
        if (current == null) return false;

        String condition = current.getCondition().toLowerCase();
        return condition.contains("storm") || condition.contains("fog");
    }
    // --- Clear Methods ---
    public void clearQueue() {
        front = rear = null;
    }


}