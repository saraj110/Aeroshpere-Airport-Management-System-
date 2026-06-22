package com.example.aerosphere;

import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.util.*;

/**
 * Simple JavaFX view for the route graph.
 * Airports = circles, Routes = lines.
 * Shortest path is highlighted in red.
 */
public class GraphView extends Pane {

    private static final double WIDTH = 600;
    private static final double HEIGHT = 400;
    private static final double RADIUS = 140;

    private Graph graph;

    // airportCode -> Circle
    private final Map<String, Circle> nodeCircles = new HashMap<>();
    // airportCode -> (neighborCode -> Line)
    private final Map<String, Map<String, Line>> edgeLines = new HashMap<>();
    // airportCode -> position
    private final Map<String, Point2D> positions = new HashMap<>();

    public GraphView(Graph graph) {
        this.graph = graph;
        setPrefSize(WIDTH, HEIGHT);
        setStyle("-fx-background-color: #fdf5f0; -fx-border-color: #cccccc;");
        redraw();
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
        redraw();
    }

    // --------- FULL GRAPH DRAW ---------
    private void redraw() {
        getChildren().clear();
        nodeCircles.clear();
        edgeLines.clear();
        positions.clear();

        if (graph == null) return;

        List<String> codes = new ArrayList<>(graph.getAirportCodes());
        if (codes.isEmpty()) return;

        double cx = WIDTH / 2.0;
        double cy = HEIGHT / 2.0;

        // Airport positions on a circle
        for (int i = 0; i < codes.size(); i++) {
            double angle = 2 * Math.PI * i / codes.size() - Math.PI / 2;
            double x = cx + RADIUS * Math.cos(angle);
            double y = cy + RADIUS * Math.sin(angle);
            positions.put(codes.get(i), new Point2D(x, y));
        }

        // 1) Edges first
        Set<String> seenPairs = new HashSet<>();
        for (String from : codes) {
            for (Graph.Route r : graph.getRoutesFrom(from)) {
                String to = r.destination;
                if (!positions.containsKey(to)) continue;

                String key = from.compareTo(to) < 0
                        ? from + "->" + to
                        : to + "->" + from;
                if (seenPairs.contains(key)) continue;
                seenPairs.add(key);

                Point2D p1 = positions.get(from);
                Point2D p2 = positions.get(to);

                Line line = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
                line.setStroke(Color.LIGHTGRAY);
                line.setStrokeWidth(2);
                getChildren().add(line);

                edgeLines
                        .computeIfAbsent(from, k -> new HashMap<>())
                        .put(to, line);
                edgeLines
                        .computeIfAbsent(to, k -> new HashMap<>())
                        .put(from, line);
            }
        }

        // 2) Nodes on top
        for (String code : codes) {
            Point2D p = positions.get(code);
            Circle c = new Circle(p.getX(), p.getY(), 22);
            c.setFill(Color.LIGHTSKYBLUE);
            c.setStroke(Color.DARKGRAY);

            Text label = new Text(code);
            label.setX(p.getX() - 10);
            label.setY(p.getY() + 4);

            getChildren().addAll(c, label);
            nodeCircles.put(code, c);
        }
    }

    // --------- HIGHLIGHT SHORTEST PATH ---------
    public void highlightPath(List<String> path) {
        // reset everything
        for (Map<String, Line> m : edgeLines.values()) {
            for (Line l : m.values()) {
                l.setStroke(Color.LIGHTGRAY);
                l.setStrokeWidth(2);
            }
        }
        for (Circle c : nodeCircles.values()) {
            c.setFill(Color.LIGHTSKYBLUE);
            c.setRadius(22);
        }

        if (path == null || path.size() < 2) return;

        // edges red
        for (int i = 0; i < path.size() - 1; i++) {
            String a = path.get(i);
            String b = path.get(i + 1);
            Map<String, Line> m = edgeLines.get(a);
            if (m == null) continue;
            Line l = m.get(b);
            if (l == null) continue;

            l.setStroke(Color.RED);
            l.setStrokeWidth(4);
        }

        // nodes red
        for (String code : path) {
            Circle c = nodeCircles.get(code);
            if (c != null) {
                c.setFill(Color.SALMON);
                c.setRadius(24);
            }
        }
    }
    // Highlight path to nearest airport in yellow
    public void highlightEmergencyPath(List<String> path) {
        // reset everything
        for (Map<String, Line> m : edgeLines.values()) {
            for (Line l : m.values()) {
                l.setStroke(Color.LIGHTGRAY);
                l.setStrokeWidth(2);
            }
        }
        for (Circle c : nodeCircles.values()) {
            c.setFill(Color.LIGHTSKYBLUE);
            c.setRadius(22);
        }

        if (path == null || path.size() < 1) return;

        // highlight edges in yellow
        for (int i = 0; i < path.size() - 1; i++) {
            String a = path.get(i);
            String b = path.get(i + 1);
            Map<String, Line> m = edgeLines.get(a);
            if (m != null) {
                Line l = m.get(b);
                if (l != null) {
                    l.setStroke(Color.GOLD);
                    l.setStrokeWidth(4);
                }
            }
        }

        // highlight nodes in yellow
        for (String code : path) {
            Circle c = nodeCircles.get(code);
            if (c != null) {
                c.setFill(Color.GOLD);
                c.setRadius(24);
            }
        }
    }

}