package com.example.aerosphere;

import javafx.application.Application;
import javafx.scene.paint.Color;
import javafx.scene.layout.Region;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.effect.GaussianBlur;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.BorderPane;
import java.util.Set;
import java.util.Comparator;
import java.util.HashSet;
import java.util.ArrayList;

// ================= HELLO APPLICATION =================
public class HelloApplication extends Application {

    private Stage globalStage;

    private int countFlights() {
        int count = 0;
        Node temp = flightList.head;
        while (temp != null) {
            count++;
            temp = temp.next;
        }
        return count;
    }

    // ---------- NON-STATIC FLIGHT LIST MANAGER ----------
    private Flight flightList = new Flight();  // object that manages linked list
    private Graph graph = new Graph();
    private WeatherManager weatherManager = new WeatherManager(); // Single weather manager

    @Override
    public void start(Stage stage) {

        globalStage = stage;

        // -------- Load saved flights --------
        Flight loadedFlights = DataStorage.loadFlights();
        if (loadedFlights != null) {
            flightList = loadedFlights;  // replace empty list
        }

        // -------- Load graph --------
        graph = DataStorage.loadGraph();

        // Agar graph empty hai (pehli dafa run ho raha hai) to default routes banao
        if (graph == null || graph.getAirportCodes().isEmpty()) {
            initializeRouteGraph();
        }

        // -------- Load weather manager --------
        WeatherManager loadedWeather = DataStorage.loadWeatherManager();
        if (loadedWeather != null) {
            weatherManager = loadedWeather;
        }

        // -------- Apply current weather to all flights --------
        applyCurrentWeatherToAllFlights();

        stage.setTitle("Aerosphere Login");
        stage.setScene(createLoginScene());
        stage.show();
    }

    // Apply current weather to all flights on startup
    private void applyCurrentWeatherToAllFlights() {
        Node temp = flightList.head;
        while (temp != null) {
            weatherManager.applyWeatherToFlight(temp.flight);
            temp = temp.next;
        }
        // Save the updated flight statuses
        DataStorage.saveFlights(flightList);
    }

    // Apply weather to a single flight and update it in the list
    private void updateFlightWithCurrentWeather(Flight flight) {
        if (flight == null) return;

        // Save old status for comparison
        String oldStatus = flight.getStatus();
        String oldReason = flight.getStatusReason();

        // Apply current weather
        weatherManager.applyWeatherToFlight(flight);

        // If status changed, update in the linked list
        if (!oldStatus.equals(flight.getStatus()) ||
                (oldReason != null && !oldReason.equals(flight.getStatusReason())) ||
                (flight.getStatusReason() != null && !flight.getStatusReason().equals(oldReason))) {

            // Find and update the flight in the linked list
            Node temp = flightList.head;
            while (temp != null) {
                if (temp.flight.getId().equals(flight.getId())) {
                    temp.flight.setStatus(flight.getStatus());
                    temp.flight.setStatusReason(flight.getStatusReason());
                    break;
                }
                temp = temp.next;
            }

            // Save to file
            DataStorage.saveFlights(flightList);
        }
    }

    // Create default airports and routes in the graph (no flights here)
    private void initializeRouteGraph() {
        graph = new Graph();

        // ---- AIRPORTS (CODES) ----
        graph.addAirport("LHE", "Lahore");
        graph.addAirport("KHI", "Karachi");
        graph.addAirport("ISB", "Islamabad");
        graph.addAirport("DXB", "Dubai");
        graph.addAirport("DOH", "Doha");
        graph.addAirport("RUH", "Riyadh");
        graph.addAirport("JED", "Jeddah");

        // ---- ROUTES (EDGES) ----
        // Pakistan <-> Gulf
        graph.addRoute("LHE", "DXB", 2.5);
        graph.addRoute("LHE", "DOH", 3.0);
        graph.addRoute("KHI", "DXB", 2.0);
        graph.addRoute("ISB", "DOH", 3.2);

        // Gulf internal
        graph.addRoute("DXB", "DOH", 0.8);
        graph.addRoute("DXB", "RUH", 1.0);
        graph.addRoute("DOH", "RUH", 2.0);
        graph.addRoute("DOH", "JED", 2.0);

        // Direct options
        graph.addRoute("LHE", "RUH", 4.0); // direct but slightly more
        graph.addRoute("LHE", "JED", 4.5);

        DataStorage.saveGraph(graph);
    }

    // ---------------- ROUTE / GRAPH GUI ----------------
    private Scene createRouteScene(String role) {
        // ---------- TITLE ----------
        Label title = new Label("Route Planner (Graph & Shortest Path)");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1E3D59;");

        // ---------- FLIGHT SELECTION ----------
        ComboBox<String> flightBox = new ComboBox<>();
        flightBox.setPromptText("Select Flight");
        Node temp = flightList.head;
        while (temp != null) {
            flightBox.getItems().add(temp.flight.getId());
            temp = temp.next;
        }
        flightBox.setStyle("-fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 5;");

        // ---------- FLIGHT DETAILS ----------
        Label originLabel = new Label("Origin: -");
        Label destLabel = new Label("Destination: -");
        Label statusLabel = new Label("Status: -");
        originLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");
        destLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2C3E50;");

        // ---------- GRAPH PANEL ----------
        GraphView graphView = new GraphView(graph);
        graphView.setStyle("-fx-border-color: #1E3D59; -fx-border-width: 2; -fx-background-radius: 10;");

        flightBox.setOnAction(e -> {
            String id = flightBox.getValue();
            Flight f = flightList.findFlight(id);
            if (f != null) {
                updateFlightWithCurrentWeather(f);
                originLabel.setText("Origin: " + f.getOrigin());
                destLabel.setText("Destination: " + f.getDestination());
                statusLabel.setText("Status: " + f.getStatus() +
                        (f.getStatusReason() != null ? " (" + f.getStatusReason() + ")" : ""));
            }
        });

        // ---------- INFO AREA ----------
        TextArea infoArea = new TextArea();
        infoArea.setEditable(false);
        infoArea.setPrefRowCount(4);
        infoArea.setPrefWidth(600);
        infoArea.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-control-inner-background: #F0F4F8;" +
                "-fx-background-radius: 10; -fx-text-fill: #333;");

        // ---------- BUTTONS ----------
        Button shortestBtn = new Button("Find Shortest Path");
        Button emergencyBtn = new Button("Emergency Landing");
        Button backBtn = new Button("Back");

        String btnStyle = "-fx-background-color: #4A90E2; -fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-background-radius: 8; -fx-padding: 8 15 8 15;";
        shortestBtn.setStyle(btnStyle);
        emergencyBtn.setStyle(btnStyle);
        backBtn.setStyle("-fx-background-color: #1ecbff; -fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-background-radius: 8; -fx-padding: 8 15 8 15;");

        // ---------- BUTTON HOVER EFFECT ----------
        for (Button b : new Button[]{shortestBtn, emergencyBtn,backBtn}) {
            b.setOnMouseEntered(ev -> b.setStyle("-fx-background-color: #357ABD; -fx-text-fill: white; -fx-font-weight: bold;" +
                    "-fx-background-radius: 8; -fx-padding: 8 15 8 15;"));
            b.setOnMouseExited(ev -> b.setStyle(btnStyle));
        }

        // ---------- BUTTON ACTIONS ----------
        shortestBtn.setOnAction(e -> {
            String id = flightBox.getValue();
            if (id == null) { infoArea.setText("Please select a flight first."); return; }

            Flight f = flightList.findFlight(id);
            if (f == null) { infoArea.setText("Flight not found."); return; }

            updateFlightWithCurrentWeather(f);
            String src = f.getOrigin();
            String dst = f.getDestination();
            List<String> path = graph.shortestPath(src, dst);

            if (path == null || path.isEmpty()) {
                infoArea.setText("No path found from " + src + " to " + dst + " in current graph.");
                graphView.highlightPath(null);
                return;
            }

            graphView.highlightPath(path);
            StringBuilder sb = new StringBuilder();
            sb.append("Shortest route for Flight ").append(f.getId()).append(":\n");
            for (int i = 0; i < path.size(); i++) {
                sb.append(path.get(i));
                if (i < path.size() - 1) sb.append(" -> ");
            }
            sb.append("\n\nFlight Status: ").append(f.getStatus());
            if (f.getStatusReason() != null) sb.append("\nReason: ").append(f.getStatusReason());
            infoArea.setText(sb.toString());
        });

        emergencyBtn.setOnAction(e -> {
            String id = flightBox.getValue();
            if (id == null) { infoArea.setText("Please select a flight first."); return; }

            Flight f = flightList.findFlight(id);
            if (f == null) { infoArea.setText("Flight not found."); return; }

            updateFlightWithCurrentWeather(f);
            String origin = f.getOrigin();
            String nearest = graph.findNearestAirport(origin);

            if (nearest == null) { infoArea.setText("No nearby airport found for emergency landing."); return; }

            List<String> path = graph.shortestPath(origin, nearest);
            graphView.highlightEmergencyPath(path);

            infoArea.setText("Emergency Landing to nearest airport: " + nearest +
                    (f.getStatusReason() != null ? " (" + f.getStatusReason() + ")" : ""));
        });

        backBtn.setOnAction(e -> switchToDashboard(role));

        // ---------- BUTTON LAYOUT ----------
        HBox buttonBox = new HBox(20, shortestBtn, emergencyBtn);
        buttonBox.setAlignment(Pos.CENTER);

        // ---------- MAIN LAYOUT ----------
        VBox flightInfoBox = new VBox(5, originLabel, destLabel, statusLabel);
        flightInfoBox.setAlignment(Pos.CENTER_LEFT);

        VBox layout = new VBox(20, title, flightBox, flightInfoBox, graphView, buttonBox, infoArea, backBtn);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom right, #ffffff, #dbe9f4);");

        return new Scene(layout, 700, 750);
    }


    // ---------------- LOGIN DASHBOARD ----------------
    private Scene createLoginScene() {

        // ===== ROOT =====
        StackPane root = new StackPane();

        // ===== BACKGROUND IMAGE =====
        ImageView bg = new ImageView(
                new Image(getClass().getResourceAsStream("/airport.jpg"))
        );
        bg.setPreserveRatio(false);
        bg.setFitWidth(1200);
        bg.setFitHeight(800);

        // Blur effect
        bg.setEffect(new javafx.scene.effect.GaussianBlur(30));

        // Dark overlay to reduce noise
        Rectangle overlay = new Rectangle();
        overlay.setFill(Color.rgb(15, 20, 30, 0.55));
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());

        // ===== FOREGROUND CONTENT =====
        VBox container = new VBox(18);
        container.setAlignment(Pos.CENTER);

        // ===== BRANDING =====
        Label systemTitle = new Label("AEROSPHERE");
        systemTitle.setStyle("""
        -fx-font-size: 30px;
        -fx-font-weight: bold;
        -fx-text-fill: white;
    """);

        Label systemSub = new Label("Airport Operations Management System");
        systemSub.setStyle("""
        -fx-font-size: 14px;
        -fx-text-fill: #D0D8E0;
    """);

        // ===== LOGIN CARD =====
        VBox card = new VBox(12);
        card.setPadding(new Insets(32));
        card.setMaxWidth(360);
        card.setStyle("""
        -fx-background-color: rgba(255,255,255,0.95);
        -fx-border-color: #E0E0E0;
        -fx-border-radius: 6;
        -fx-background-radius: 6;
    """);

        Label signIn = new Label("Sign In");
        signIn.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label hint = new Label("Restricted system access");
        hint.setStyle("-fx-text-fill: #666666;");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll(
                "Admin",
                "Staff",
                "Customer"
        );
        roleBox.setPromptText("Access Level");
        roleBox.setPrefWidth(280);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(280);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(280);

        Label message = new Label();
        message.setStyle("-fx-text-fill: red;");

        Button loginBtn = new Button("SIGN IN");
        loginBtn.setPrefWidth(280);
        loginBtn.setStyle("""
        -fx-background-color: #0B3C5D;
        -fx-text-fill: white;
        -fx-font-weight: bold;
        -fx-padding: 10 0 10 0;
    """);

        loginBtn.setOnAction(e -> {
            String role = roleBox.getValue();
            if (authenticate(role, usernameField.getText(), passwordField.getText())) {
                switchToDashboard(role);
            } else {
                message.setText("Invalid credentials or access level.");
            }
        });

        Label securityNote = new Label("Unauthorized access is prohibited.");
        securityNote.setStyle("-fx-text-fill: #888888; -fx-font-size: 11px;");

        card.getChildren().addAll(
                signIn, hint,
                new Label("Access Level"), roleBox,
                new Label("Username"), usernameField,
                new Label("Password"), passwordField,
                loginBtn, message,
                securityNote
        );

        container.getChildren().addAll(systemTitle, systemSub, card);

        // ===== ASSEMBLE =====
        root.getChildren().addAll(bg, overlay, container);

        return new Scene(root, 1000, 650);
    }



    // ---------------- DASHBOARD SWITCH ----------------
    private void switchToDashboard(String role) {
        switch (role) {
            case "Admin": globalStage.setScene(createAdminScene()); break;
            case "Staff": globalStage.setScene(createStaffScene()); break;
            case "Customer": globalStage.setScene(createCustomerScene()); break;
        }
    }

    private boolean authenticate(String role, String user, String pass)
    { if (role == null) return false; switch (role)
    {
        case "Admin":
            return user.equals("admin") && pass.equals("admin123");
        case "Staff":
            return user.equals("staff") && pass.equals("staff123");
        case "Customer":
            return user.equals("customer") && pass.equals("cust123"); }
        return false; }



    // ---------------- ADMIN DASHBOARD ----------------
    private Scene createAdminScene() {

        // ===== ROOT =====
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F4F6F8;");

        // ================= TOP BAR =================
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(14, 20, 14, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #0B3C5D;");

        Label title = new Label("AEROSPHERE  |  Admin Dashboard");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("""
        -fx-background-color: transparent;
        -fx-text-fill: white;
        -fx-font-weight: bold;
    """);
        logoutBtn.setOnAction(e -> globalStage.setScene(createLoginScene()));

        topBar.getChildren().addAll(title, spacer, logoutBtn);
        root.setTop(topBar);

        // ================= CENTER CONTENT =================
        VBox content = new VBox(28);
        content.setPadding(new Insets(24));

        // -------- KPI ROW --------
        HBox kpiRow = new HBox(16);

        kpiRow.getChildren().addAll(
                createKpiCard("Total Flights", String.valueOf(countFlights())),
                createKpiCard("Active Routes", String.valueOf(graph.getAirportCodes().size())),
                createKpiCard("Weather Alerts", weatherManager.hasSevereWeather() ? "YES" : "NO"),
                createKpiCard("System Status", "OPERATIONAL")
        );

        // -------- MODULE GRID --------
        GridPane moduleGrid = new GridPane();
        moduleGrid.setHgap(16);
        moduleGrid.setVgap(16);

        moduleGrid.add(createModuleCard("Flight Management",
                () -> globalStage.setScene(createFlightScene("Admin"))), 0, 0);

        moduleGrid.add(createModuleCard("Passenger Management",
                () -> globalStage.setScene(createPassengerScene("Admin"))), 1, 0);

        moduleGrid.add(createModuleCard("Weather & Delays",
                () -> globalStage.setScene(createWeatherScene("Admin"))), 0, 1);

        moduleGrid.add(createModuleCard("Security & Immigration",
                () -> globalStage.setScene(createSecurityScene("Admin"))), 1, 1);

        moduleGrid.add(createModuleCard("Boarding Management",
                () -> globalStage.setScene(createBoardingScene("Admin"))), 0, 2);

        moduleGrid.add(createModuleCard("Route Planner",
                () -> globalStage.setScene(createRouteScene("Admin"))), 1, 2);

        content.getChildren().addAll(kpiRow, moduleGrid);
        root.setCenter(content);

        return new Scene(root, 1200, 750);
    }

    private VBox createKpiCard(String title, String value) {

        VBox card = new VBox(6);
        card.setPadding(new Insets(16));
        card.setPrefWidth(220);
        card.setStyle("""
        -fx-background-color: white;
        -fx-border-color: #E0E0E0;
        -fx-border-radius: 6;
        -fx-background-radius: 6;
    """);

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");

        Label valueLbl = new Label(value);
        valueLbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        card.getChildren().addAll(titleLbl, valueLbl);
        return card;
    }
    private VBox createModuleCard(String name, Runnable action) {

        VBox card = new VBox();
        card.setPadding(new Insets(20));
        card.setPrefSize(260, 100);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("""
        -fx-background-color: white;
        -fx-border-color: #E0E0E0;
        -fx-border-radius: 6;
        -fx-background-radius: 6;
    """);

        Label lbl = new Label(name);
        lbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        card.getChildren().add(lbl);

        card.setOnMouseClicked(e -> action.run());

        card.setOnMouseEntered(e ->
                card.setStyle("""
                -fx-background-color: #EEF3F7;
                -fx-border-color: #0B3C5D;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            """)
        );

        card.setOnMouseExited(e ->
                card.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #E0E0E0;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            """)
        );

        return card;
    }


    // ---------------- STAFF DASHBOARD ----------------
    private Scene createStaffScene() {

        // ===== ROOT =====
        BorderPane root = new BorderPane();

        // ================= TOP BAR =================
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(14, 20, 14, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #1e80ff;");

        Label title = new Label("AEROSPHERE  |  Staff Operations");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("""
        -fx-background-color: transparent;
        -fx-text-fill: white;
        -fx-font-weight: bold;
    """);
        logoutBtn.setOnAction(e -> globalStage.setScene(createLoginScene()));

        topBar.getChildren().addAll(title, spacer, logoutBtn);
        root.setTop(topBar);

        // ================= CENTER CONTENT =================
        VBox content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setAlignment(Pos.TOP_LEFT);
        content.setMaxWidth(900);

        Label sectionTitle = new Label("Operational Tasks");
        sectionTitle.setStyle("""
        -fx-font-size: 18px;
        -fx-font-weight: bold;
    """);

        Label hint = new Label("Select a task to proceed. Access is role-restricted.");
        hint.setStyle("-fx-text-fill: #666666;");

        VBox taskList = new VBox(12);

        taskList.getChildren().addAll(
                createStaffTask(
                        "View Flights (Read Only)",
                        "Check flight schedules and current status",
                        () -> globalStage.setScene(createFlightScene("Staff"))
                ),
                createStaffTask(
                        "Passenger Processing",
                        "Manage passenger check-in and details",
                        () -> globalStage.setScene(createPassengerScene("Staff"))
                ),
                createStaffTask(
                        "Security and Immigration Management",
                        "Manage security and immigration",
                        () -> globalStage.setScene(createSecurityScene("Staff"))
                ),
                createStaffTask(
                        "Boarding Operations",
                        "Manage boarding queues and boarding flow",
                        () -> globalStage.setScene(createBoardingScene("Staff"))
                ),
                createStaffTask(
                        "View Weather",
                        "Check current weather and delays",
                        () -> globalStage.setScene(createWeatherScene("Staff"))
                ),
                createStaffTask(
                        "Route Viewer",
                        "View routes and shortest paths",
                        () -> globalStage.setScene(createRouteScene("Staff"))
                )
        );

        content.getChildren().addAll(sectionTitle, hint, taskList);

        // ================= BACKGROUND IMAGE =================
        ImageView bg = new ImageView(
                new Image(getClass().getResourceAsStream("/terminal.jpg"))
        );
        bg.setPreserveRatio(false);
        bg.fitWidthProperty().bind(root.widthProperty());
        bg.fitHeightProperty().bind(root.heightProperty());

// Apply blur like login scene
        bg.setEffect(new javafx.scene.effect.GaussianBlur(25));

// ================= DARK TRANSPARENT OVERLAY =================
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());

// Dark translucent overlay (login-style)
        overlay.setFill(Color.rgb(15, 20, 30, 0.55));

// Stack background + overlay + content
        StackPane centerStack = new StackPane(bg, overlay, content);

        root.setCenter(centerStack);


        return new Scene(root, 1000, 700);
    }
    private HBox createStaffTask(String title, String description, Runnable action) {

        HBox row = new HBox(16);
        row.setPadding(new Insets(14));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("""
        -fx-background-color: white;
        -fx-border-color: #E0E0E0;
        -fx-border-radius: 6;
        -fx-background-radius: 6;
    """);

        VBox textBox = new VBox(4);

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label descLbl = new Label(description);
        descLbl.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");

        textBox.getChildren().addAll(titleLbl, descLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button openBtn = new Button("Open");
        openBtn.setStyle("""
        -fx-background-color: #4000ff;
        -fx-text-fill: white;
        -fx-font-weight: bold;
    """);
        openBtn.setOnAction(e -> action.run());

        row.getChildren().addAll(textBox, spacer, openBtn);

        row.setOnMouseEntered(e ->
                row.setStyle("""
                -fx-background-color: #F2F7FF;
                -fx-border-color: #4000ff;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            """)
        );

        row.setOnMouseExited(e ->
                row.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #E0E0E0;
                -fx-border-radius: 6;
                -fx-background-radius: 6;
            """)
        );

        return row;
    }


    // ---------------- CUSTOMER DASHBOARD ----------------
    // ---------------- CUSTOMER DASHBOARD ----------------
    private Scene createCustomerScene() {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f6f7fb;");

        // ---------- Header ----------
        Label title = new Label("CUSTOMER DASHBOARD");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: 800; -fx-text-fill: #1f2a44;");

        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(18));
        header.setStyle("-fx-background-color: white; -fx-border-color: #e8e8e8; -fx-border-width: 0 0 1 0;");
        root.setTop(header);

        // ---------- Center (Image background area) ----------
        StackPane imageSection = new StackPane();
        // IMPORTANT: give it height so it doesn't collapse
        imageSection.setMinHeight(420);
        imageSection.setPrefHeight(420);
        BorderPane.setMargin(imageSection, new Insets(0));

        ImageView bgImage = new ImageView();
        try {
            bgImage.setImage(new Image(getClass().getResourceAsStream("/customer.jpg")));
        } catch (Exception e) {
            System.out.println("Image not found: " + e.getMessage());
        }

        bgImage.setPreserveRatio(false);
        bgImage.fitWidthProperty().bind(root.widthProperty());
        bgImage.fitHeightProperty().bind(imageSection.heightProperty());

// ✅ BLUR EFFECT (≈ 50%)
        GaussianBlur blur = new GaussianBlur(15);
        bgImage.setEffect(blur);


        Region overlay = new Region();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.38);");
        overlay.prefWidthProperty().bind(root.widthProperty());
        overlay.prefHeightProperty().bind(imageSection.heightProperty());

        // ---------- Buttons on image ----------
        VBox contentBox = new VBox(18);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(30));
        contentBox.setPickOnBounds(false); // clicks go to buttons properly

        Label hint = new Label("Choose an option to continue");
        hint.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: 500;");

        Button weatherBtn = new Button("☁  View Weather");
        weatherBtn.setOnAction(e -> globalStage.setScene(createWeatherScene("Customer")));

        Button flightBtn = new Button("✈  View Flights");
        flightBtn.setOnAction(e -> globalStage.setScene(createFlightScene("Customer")));

        Button routeBtn = new Button("🧭  Flight Route (View only)");
        routeBtn.setOnAction(e -> globalStage.setScene(createRouteScene("Customer"))); // FIXED

        Button logoutBtn = new Button("⎋  Logout");
        logoutBtn.setOnAction(e -> globalStage.setScene(createLoginScene()));

        String normalBtn =
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-pref-width: 280px;" +
                        "-fx-pref-height: 48px;" +
                        "-fx-background-radius: 14;" +
                        "-fx-background-color: rgba(255,255,255,0.92);" +
                        "-fx-text-fill: #1f2a44;" +
                        "-fx-cursor: hand;";

        String hoverBtn =
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: 700;" +
                        "-fx-pref-width: 280px;" +
                        "-fx-pref-height: 48px;" +
                        "-fx-background-radius: 14;" +
                        "-fx-background-color: white;" +
                        "-fx-text-fill: #1f2a44;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 15, 0, 0, 6);" +
                        "-fx-cursor: hand;";

        String logoutStyle = normalBtn + "-fx-text-fill: #b00020;";
        String logoutHover = hoverBtn + "-fx-text-fill: #b00020;";

        weatherBtn.setStyle(normalBtn);
        flightBtn.setStyle(normalBtn);
        routeBtn.setStyle(normalBtn);
        logoutBtn.setStyle(logoutStyle);

        weatherBtn.setOnMouseEntered(e -> weatherBtn.setStyle(hoverBtn));
        weatherBtn.setOnMouseExited(e -> weatherBtn.setStyle(normalBtn));

        flightBtn.setOnMouseEntered(e -> flightBtn.setStyle(hoverBtn));
        flightBtn.setOnMouseExited(e -> flightBtn.setStyle(normalBtn));

        routeBtn.setOnMouseEntered(e -> routeBtn.setStyle(hoverBtn));
        routeBtn.setOnMouseExited(e -> routeBtn.setStyle(normalBtn));

        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(logoutHover));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle(logoutStyle));

        contentBox.getChildren().addAll(hint, weatherBtn, flightBtn, routeBtn, logoutBtn);

        // Order matters: background -> overlay -> content
        imageSection.getChildren().setAll(bgImage, overlay, contentBox);

        root.setCenter(imageSection);

        return new Scene(root, 400, 500);
    }

    // ---------------- WEATHER GUI ----------------
    private Scene createWeatherScene(String role) {

        // ---------- TITLE ----------
        Label title = new Label("Weather & Delay Management");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1E3D59;");

        // ---------- BUTTONS ----------
        Button generateBtn = new Button("Generate Random Weather");
        generateBtn.setVisible(role.equals("Admin"));

        Button clearQueueBtn = new Button("Clear History");
        clearQueueBtn.setVisible(role.equals("Admin"));

        Button viewWeatherBtn = new Button("View Current Weather");
        Button viewFlightStatusBtn = new Button("View All Flight Statuses");
        Button back = new Button("Back");

        // ---------- PROFESSIONAL BUTTON STYLES ----------
        String primaryNormal =
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-background-color: #4A90E2;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 9 18;" +
                        "-fx-cursor: hand;";

        String primaryHover =
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-background-color: #357ABD;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 9 18;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 14, 0, 0, 4);" +
                        "-fx-cursor: hand;";

        String dangerNormal =
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-background-color: #E94F37;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 9 18;" +
                        "-fx-cursor: hand;";

        String dangerHover =
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-background-color: #C0392B;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 9 18;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 14, 0, 0, 4);" +
                        "-fx-cursor: hand;";

        // ---------- APPLY HOVER EFFECT ----------
        enableHover(generateBtn, primaryNormal, primaryHover);
        enableHover(viewWeatherBtn, primaryNormal, primaryHover);
        enableHover(viewFlightStatusBtn, primaryNormal, primaryHover);
        enableHover(clearQueueBtn, primaryNormal, primaryHover);
        enableHover(back, dangerNormal, dangerHover);

        // ---------- TEXT AREA ----------
        TextArea display = new TextArea();
        display.setEditable(false);
        display.setPrefRowCount(15);
        display.setPrefWidth(450);
        display.setStyle(
                "-fx-font-family: 'Consolas';" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: #333;" +
                        "-fx-control-inner-background: #F0F4F8;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: #CFE3FF;"
        );

        // ---------- BUTTON LAYOUT ----------
        HBox buttonBox;
        if (role.equals("Admin")) {
            buttonBox = new HBox(20, generateBtn, viewWeatherBtn, viewFlightStatusBtn, clearQueueBtn);
        } else {
            buttonBox = new HBox(20, viewWeatherBtn, viewFlightStatusBtn);
        }
        buttonBox.setAlignment(Pos.CENTER);

        // ---------- MAIN LAYOUT ----------
        VBox layout = new VBox(25, title, buttonBox, display, back);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #ffffff, #dbe9f4);"
        );

        // ---------- ACTIONS (UNCHANGED LOGIC) ----------
        generateBtn.setOnAction(e -> {
            WeatherManager.WeatherData randomWeather = weatherManager.generateWeather();
            display.setText("Random Weather Generated:\n\n" + randomWeather);
            display.appendText("\n\nImpact Analysis: " +
                    weatherManager.analyzeWeatherImpact(randomWeather.getCondition()));
            DataStorage.saveWeatherManager(weatherManager);
        });

        clearQueueBtn.setOnAction(e -> {
            weatherManager.clearQueue();
            DataStorage.saveWeatherManager(weatherManager);
            display.setText("Weather history cleared successfully.");
        });

        viewWeatherBtn.setOnAction(e -> {
            display.setText("CURRENT WEATHER\n\n" + weatherManager.getCurrentWeatherSummary());
        });

        viewFlightStatusBtn.setOnAction(e -> {
            display.setText("ALL FLIGHT STATUSES\n\n" + flightList.displayFlights());
        });

        back.setOnAction(e -> switchToDashboard(role));

        return new Scene(layout, 600, 650);
    }

    // ---------------- FLIGHT MANAGEMENT GUI (Professional UI, Same Logic) ----------------
    private Scene createFlightScene(String role) {

        // Only error alerts (NO info dialogs)
        java.util.function.Consumer<String> showError = (msg) -> {
            if (msg == null || msg.trim().isEmpty()) return;
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Error");
            a.setHeaderText(null);
            a.setContentText(msg);
            a.showAndWait();
        };

        Label title = new Label("Flight Management - " + role);

        // Refresh flights from file when entering this scene (for Customer and Staff)
        if (role.equals("Customer") || role.equals("Staff")) {
            Flight loadedFlights = DataStorage.loadFlights();
            if (loadedFlights != null) {
                flightList = loadedFlights;
            }
        }

        // Apply current weather to flights when entering
        Node tempNode = flightList.head;
        while (tempNode != null) {
            weatherManager.applyWeatherToFlight(tempNode.flight);
            tempNode = tempNode.next;
        }

        // Input fields
        TextField idField = new TextField();
        idField.setPromptText("Flight ID (e.g., PK-701)");

        TextField originField = new TextField();
        originField.setPromptText("Origin (e.g., LHE)");

        TextField destField = new TextField();
        destField.setPromptText("Destination (e.g., ISB)");

        TextField departField = new TextField();
        departField.setPromptText("Departure (yyyy-MM-ddTHH:mm)");

        TextField arriveField = new TextField();
        arriveField.setPromptText("Arrival (yyyy-MM-ddTHH:mm)");

        TextField capField = new TextField();
        capField.setPromptText("Capacity");

        TextArea display = new TextArea();
        display.setEditable(false);
        display.setWrapText(true);

        // BUTTONS
        Button addBtn = new Button("Add Flight");
        Button deleteBtn = new Button("Delete Flight");
        Button searchBtn = new Button("Search Flight");
        Button showDepartureBtn = new Button("Show Flights (Sorted by Departure)");
        Button showArrivalBtn = new Button("Sort by Arrival");   // will be hidden (both)
        Button refreshBtn = new Button("Refresh Flights");

        // ---------- ADD FLIGHT ----------
        addBtn.setOnAction(e -> {
            if (!role.equals("Admin")) return;

            try {
                String id = idField.getText().trim();
                String origin = originField.getText().trim().toUpperCase();
                String dest = destField.getText().trim().toUpperCase();

                if (id.isEmpty() || origin.isEmpty() || dest.isEmpty() ||
                        departField.getText().isEmpty() || arriveField.getText().isEmpty() ||
                        capField.getText().isEmpty()) {
                    display.setText("Please fill all fields.");
                    return;
                }

                LocalDateTime dep = LocalDateTime.parse(departField.getText());
                LocalDateTime arr = LocalDateTime.parse(arriveField.getText());

                if (arr.isBefore(dep) || arr.isEqual(dep)) {
                    display.setText("Arrival time must be after departure time.");
                    return;
                }

                if (origin.equals(dest)) {
                    display.setText("Invalid Flight! Origin and Destination cannot be the same.");
                    return;
                }

                int capacity;
                try {
                    capacity = Integer.parseInt(capField.getText());
                    if (capacity <= 0) {
                        display.setText("Capacity must be greater than 0.");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    display.setText("Capacity must be a valid number.");
                    return;
                }

                LocalDate depDate = dep.toLocalDate();
                LocalDate arrDate = arr.toLocalDate();

                Node temp = flightList.head;

                while (temp != null) {
                    Flight existing = temp.flight;

                    LocalDate existingDepDate = existing.getDeparture().toLocalDate();
                    LocalDate existingArrDate = existing.getArrival().toLocalDate();

                    boolean sameDepDate = existingDepDate.equals(depDate);
                    boolean sameArrDate = existingArrDate.equals(arrDate);
                    boolean sameDepTime = existing.getDeparture().equals(dep);
                    boolean sameArrTime = existing.getArrival().equals(arr);

                    if (existing.getId().equalsIgnoreCase(id)) {

                        if (sameDepDate && sameArrDate && sameDepTime && sameArrTime) {
                            display.setText(
                                    "Duplicate Flight Blocked!\n" +
                                            "Same ID + Same Date + Same Departure + Same Arrival already exists."
                            );
                            return;
                        }

                        if (sameDepDate && sameArrDate && (!sameDepTime && !sameArrTime)) {
                            display.setText("⚠ Flight will be added.");
                        }

                        if (!sameDepDate && !sameArrDate && sameDepTime && sameArrTime) {
                            display.setText(
                                    "⚠ Notice: Same Flight ID with same Departure/Arrival times exists on another date.\n" +
                                            "Flight will be added."
                            );
                        }

                        if (sameDepDate && sameDepTime && !sameArrTime) {
                            display.setText(
                                    "Duplicate Flight Blocked!\n" +
                                            "Same Flight ID with same Departure time but different Arrival time on same date is not possible."
                            );
                            return;
                        }

                        if (sameArrDate && !sameDepTime && sameArrTime) {
                            display.setText(
                                    "Duplicate Flight Blocked!\n" +
                                            "Same Flight ID with same Arrival time but different Departure time on same date is not possible."
                            );
                            return;
                        }
                    }

                    temp = temp.next;
                }

                Flight f = new Flight(id, origin, dest, dep, arr, capacity);

                weatherManager.applyWeatherToFlight(f);

                flightList.addFlight(f, graph);
                DataStorage.saveFlights(flightList);
                DataStorage.saveGraph(graph);

                idField.clear();
                originField.clear();
                destField.clear();
                departField.clear();
                arriveField.clear();
                capField.clear();

                display.setText("Flight Added Successfully!\n\n" + f.toString() +
                        "\n\nTotal flights now: " + countFlights() +
                        "\n\n🌤 Current Weather Status: " + f.getStatus() +
                        (f.getStatusReason() != null ? " (" + f.getStatusReason() + ")" : ""));
            } catch (Exception ex) {
                display.setText("Error: " + ex.getMessage());
            }
        });

        // ---------- DELETE FLIGHT ----------
        deleteBtn.setOnAction(e -> {
            if (!role.equals("Admin")) return;

            String flightId = idField.getText().trim();
            if (flightId.isEmpty()) {
                display.setText("Please enter a Flight ID to delete.");
                return;
            }

            boolean removed = flightList.deleteFlight(flightId, graph);
            DataStorage.saveFlights(flightList);
            DataStorage.saveGraph(graph);

            display.setText(removed
                    ? "✅ Flight '" + flightId + "' Deleted Successfully.\nTotal flights now: " + countFlights()
                    : "Flight '" + flightId + "' NOT found.");
        });

        // ---------- SEARCH FLIGHT ----------
        searchBtn.setOnAction(e -> {
            String flightId = idField.getText().trim();
            if (flightId.isEmpty()) {
                display.setText("Please enter a Flight ID to search.");
                return;
            }

            Flight found = flightList.findFlight(flightId);
            if (found == null) {
                display.setText("Flight '" + flightId + "' Not Found.");
            } else {
                updateFlightWithCurrentWeather(found);
                found = flightList.findFlight(flightId);
                display.setText("Flight Found:\n\n" + found.toString());
            }
        });

        // ---------- SHOW ALL (Sorted by Departure) ----------
        showDepartureBtn.setOnAction(e -> {
            if (role.equals("Customer") || role.equals("Staff")) {
                Flight loadedFlights = DataStorage.loadFlights();
                if (loadedFlights != null) flightList = loadedFlights;
            }

            Node temp = flightList.head;
            while (temp != null) {
                weatherManager.applyWeatherToFlight(temp.flight);
                temp = temp.next;
            }

            DataStorage.saveFlights(flightList);
            display.setText(flightList.displayFlights());
        });


        // ---------- REFRESH BUTTON ----------
        refreshBtn.setOnAction(e -> {
            Flight loadedFlights = DataStorage.loadFlights();
            if (loadedFlights != null) {
                flightList = loadedFlights;

                Node temp = flightList.head;
                while (temp != null) {
                    weatherManager.applyWeatherToFlight(temp.flight);
                    temp = temp.next;
                }

                DataStorage.saveFlights(flightList);
                display.setText("Flights refreshed successfully!\nTotal flights: " + countFlights());
            } else {
                display.setText("Failed to load flights from file.");
            }
        });

        // BACK
        Button back = new Button("Back");
        back.setOnAction(e -> switchToDashboard(role));

        // ==================== PROFESSIONAL LIGHT BLUE THEME ====================
        String bgRoot = "-fx-background-color: #eef5ff;";
        String headerStyle =
                "-fx-background-color: white;" +
                        "-fx-border-color: #cfe3ff;" +
                        "-fx-border-width: 0 0 2 0;";

        String cardStyle =
                "-fx-background-color: white;" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: #cfe3ff;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-effect: dropshadow(gaussian, rgba(40,90,180,0.10), 16, 0, 0, 6);";

        title.setStyle("-fx-font-size: 24px; -fx-font-weight: 900; -fx-text-fill: #0f2a4d;");

        String btnBase =
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: 800;" +
                        "-fx-pref-height: 46px;" +
                        "-fx-padding: 10 16;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;" +
                        "-fx-cursor: hand;";

        // Light blue primary
        String primaryNormal = btnBase +
                "-fx-background-color: #cfe8ff;" +
                "-fx-border-color: #7bbcff;" +
                "-fx-border-width: 1.5;" +
                "-fx-text-fill: #0f2a4d;";

        String primaryHover = btnBase +
                "-fx-background-color: #b7ddff;" +
                "-fx-border-color: #4aa3ff;" +
                "-fx-border-width: 1.5;" +
                "-fx-text-fill: #0f2a4d;" +
                "-fx-effect: dropshadow(gaussian, rgba(70,140,255,0.25), 18, 0, 0, 6);";

        // Soft white button
        String ghostNormal = btnBase +
                "-fx-background-color: white;" +
                "-fx-border-color: #a9d3ff;" +
                "-fx-border-width: 1.5;" +
                "-fx-text-fill: #0f2a4d;";

        String ghostHover = btnBase +
                "-fx-background-color: #f3f9ff;" +
                "-fx-border-color: #6fb6ff;" +
                "-fx-border-width: 1.5;" +
                "-fx-text-fill: #0f2a4d;" +
                "-fx-effect: dropshadow(gaussian, rgba(70,140,255,0.18), 16, 0, 0, 5);";

        // Danger delete (still professional)
        String dangerNormal = btnBase +
                "-fx-background-color: #ffd6d6;" +
                "-fx-border-color: #ff7a7a;" +
                "-fx-border-width: 1.5;" +
                "-fx-text-fill: #6b0000;";

        String dangerHover = btnBase +
                "-fx-background-color: #ffc2c2;" +
                "-fx-border-color: #ff4d4d;" +
                "-fx-border-width: 1.5;" +
                "-fx-text-fill: #6b0000;" +
                "-fx-effect: dropshadow(gaussian, rgba(255,80,80,0.18), 16, 0, 0, 5);";

        // Button sizes
        addBtn.setPrefWidth(170);
        deleteBtn.setPrefWidth(170);
        searchBtn.setPrefWidth(170);
        refreshBtn.setPrefWidth(200);
        showDepartureBtn.setPrefWidth(260);
        back.setPrefWidth(130);

        // Apply styles
        addBtn.setStyle(primaryNormal);
        addBtn.setOnMouseEntered(e -> addBtn.setStyle(primaryHover));
        addBtn.setOnMouseExited(e -> addBtn.setStyle(primaryNormal));

        searchBtn.setStyle(primaryNormal);
        searchBtn.setOnMouseEntered(e -> searchBtn.setStyle(primaryHover));
        searchBtn.setOnMouseExited(e -> searchBtn.setStyle(primaryNormal));

        deleteBtn.setStyle(dangerNormal);
        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle(dangerHover));
        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle(dangerNormal));

        for (Button b : new Button[]{showDepartureBtn, refreshBtn, back}) {
            b.setStyle(ghostNormal);
            b.setOnMouseEntered(e -> b.setStyle(ghostHover));
            b.setOnMouseExited(e -> b.setStyle(ghostNormal));
        }

        display.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-control-inner-background: white;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-radius: 16;" +
                        "-fx-border-color: #cfe3ff;" +
                        "-fx-border-width: 1.5;"
        );




        // ==================== HEADER ====================
        BorderPane root = new BorderPane();
        root.setStyle(bgRoot);

        BorderPane header = new BorderPane();
        header.setPadding(new Insets(14));
        header.setStyle(headerStyle);
        header.setCenter(title);

        Button backTop = new Button("← Back");
        backTop.setStyle(ghostNormal);
        backTop.setOnMouseEntered(e -> backTop.setStyle(ghostHover));
        backTop.setOnMouseExited(e -> backTop.setStyle(ghostNormal));
        backTop.setOnAction(e -> switchToDashboard(role));
        header.setRight(backTop);

        root.setTop(header);

        // ==================== ADMIN UI ====================
        if (role.equals("Admin")) {

            Label formTitle = new Label("Flight Details (Admin Only):");
            formTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: 900; -fx-text-fill: #2b4c7a;");

            GridPane formGrid = new GridPane();
            formGrid.setHgap(10);
            formGrid.setVgap(10);

            formGrid.add(new Label("Flight ID:"), 0, 0);
            formGrid.add(idField, 1, 0);

            formGrid.add(new Label("Origin:"), 0, 1);
            formGrid.add(originField, 1, 1);

            formGrid.add(new Label("Destination:"), 0, 2);
            formGrid.add(destField, 1, 2);

            formGrid.add(new Label("Departure:"), 0, 3);
            formGrid.add(departField, 1, 3);

            formGrid.add(new Label("Arrival:"), 0, 4);
            formGrid.add(arriveField, 1, 4);

            formGrid.add(new Label("Capacity:"), 0, 5);
            formGrid.add(capField, 1, 5);

            int fieldWidth = 320;
            idField.setPrefWidth(fieldWidth);
            originField.setPrefWidth(fieldWidth);
            destField.setPrefWidth(fieldWidth);
            departField.setPrefWidth(fieldWidth);
            arriveField.setPrefWidth(fieldWidth);
            capField.setPrefWidth(fieldWidth);

            HBox actionButtons = new HBox(12, addBtn, deleteBtn, searchBtn);
            actionButtons.setAlignment(Pos.CENTER);

            // ✅ View buttons: ONLY showDeparture + refresh (no sort arrival)
            FlowPane viewButtons = new FlowPane(12, 12);
            viewButtons.setAlignment(Pos.CENTER);
            viewButtons.setPrefWrapLength(360);
            viewButtons.getChildren().addAll(showDepartureBtn, refreshBtn);

            VBox leftCard = new VBox(12,
                    formTitle,
                    formGrid,
                    new Label("Actions (Admin Only):"),
                    actionButtons,
                    new Label("View Options:"),
                    viewButtons
            );
            leftCard.setPadding(new Insets(16));
            leftCard.setStyle(cardStyle);
            leftCard.setPrefWidth(520);

            VBox rightCard = new VBox(10, new Label("Flight List:"), display);
            rightCard.setPadding(new Insets(16));
            rightCard.setStyle(cardStyle);
            display.setPrefHeight(540);

            HBox split = new HBox(16, leftCard, rightCard);
            split.setPadding(new Insets(16));
            root.setCenter(split);

            return new Scene(root, 1150, 720);
        }

        // ==================== STAFF / CUSTOMER UI (Table Only) ====================
        // Hide admin controls
        addBtn.setVisible(false); addBtn.setManaged(false);
        deleteBtn.setVisible(false); deleteBtn.setManaged(false);

        // Hide display box - we will not show flights/messages in dialog
        display.setVisible(false);
        display.setManaged(false);

        title.setText(role.equals("Staff")
                ? "✈ Flight Management - Staff (View Only)"
                : "✈ Flight View - Customer Portal");

        // Table
        TableView<Flight> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-radius: 16; -fx-border-radius: 16; -fx-border-color: #cfe3ff; -fx-border-width: 1.5;");

        TableColumn<Flight, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));

        TableColumn<Flight, String> fromCol = new TableColumn<>("From");
        fromCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrigin()));

        TableColumn<Flight, String> toCol = new TableColumn<>("To");
        toCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDestination()));

        TableColumn<Flight, String> depCol = new TableColumn<>("Departure");
        depCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDeparture().toString()));

        TableColumn<Flight, String> arrCol = new TableColumn<>("Arrival");
        arrCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArrival().toString()));

        TableColumn<Flight, Number> capCol = new TableColumn<>("Cap");
        capCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCapacity()));

        TableColumn<Flight, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStatus() +
                        (c.getValue().getStatusReason() != null ? " (" + c.getValue().getStatusReason() + ")" : "")
        ));

        table.getColumns().addAll(idCol, fromCol, toCol, depCol, arrCol, capCol, statusCol);

        ObservableList<Flight> data = FXCollections.observableArrayList();
        table.setItems(data);

        // Staff/Customer button
        Button displayFlightsUI = new Button("Display Flights");
        Button searchUI = new Button("Search");


        for (Button b : new Button[]{displayFlightsUI, searchUI}) {
            b.setStyle(ghostNormal);
            b.setOnMouseEntered(e -> b.setStyle(ghostHover));
            b.setOnMouseExited(e -> b.setStyle(ghostNormal));
            b.setPrefHeight(46);
            b.setPrefWidth(200);
        }

        idField.setPromptText("Enter Flight ID to search...");
        idField.setPrefWidth(340);

        // Display Flights -> fill TABLE (departure order). NO dialog.
        displayFlightsUI.setOnAction(e -> {
            try {
                showDepartureBtn.fire(); // your logic updates linked list/weather/save
                data.clear();
                Node t = flightList.head;
                while (t != null) {
                    data.add(t.flight);
                    t = t.next;
                }
                table.setItems(data);
                table.refresh();
            } catch (Exception ex) {
                showError.accept("Error: " + ex.getMessage());
            }
        });

        // Search -> filter table (NO dialog)
        searchUI.setOnAction(e -> {
            try {
                String q = idField.getText().trim();
                if (q.isEmpty()) {
                    showError.accept("Please enter a Flight ID to search.");
                    return;
                }
                searchBtn.fire(); // same logic
                table.setItems(data.filtered(f -> f.getId().equalsIgnoreCase(q)));
            } catch (Exception ex) {
                showError.accept("Error: " + ex.getMessage());
            }
        });



        HBox controls = new HBox(12, idField, searchUI, displayFlightsUI);
        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(10));

        VBox controlsCard = new VBox(controls);
        controlsCard.setPadding(new Insets(14));
        controlsCard.setStyle(cardStyle);

        VBox tableCard = new VBox(table);
        tableCard.setPadding(new Insets(14));
        tableCard.setStyle(cardStyle);

        VBox center = new VBox(14, controlsCard, tableCard);
        center.setPadding(new Insets(16));

        root.setCenter(center);

        return new Scene(root, 1150, 720);
    }

    // ---------------- PASSENGER GUI ----------------
    private Scene createPassengerScene(String role) {

        // ================= HEADER =================
        Label title = new Label("Passenger Management");
        title.setStyle("""
        -fx-font-size: 22px;
        -fx-font-weight: bold;
        -fx-text-fill: #2C3E50;
    """);

        Label subtitle = new Label("Role: " + role);
        subtitle.setStyle("-fx-text-fill: #7F8C8D;");

        VBox header = new VBox(5, title, subtitle);
        header.setAlignment(Pos.CENTER);

        // ================= FLIGHT SELECTION =================
        ComboBox<String> flightBox = new ComboBox<>();
        flightBox.setPromptText("Select Flight");
        flightBox.setMaxWidth(Double.MAX_VALUE);

        Node temp = flightList.head;
        while (temp != null) {
            flightBox.getItems().add(temp.flight.getId());
            temp = temp.next;
        }

        VBox flightSection = new VBox(8, new Label("Flight Selection"), flightBox);
        flightSection.setStyle("""
        -fx-background-color: #F4F8FF;
        -fx-padding: 12;
        -fx-background-radius: 10;
        -fx-border-color: #CFE3FF;
        -fx-border-radius: 10;
    """);

        // ================= PASSENGER FORM =================
        TextField pidField = new TextField(); pidField.setPromptText("Passenger ID");
        TextField firstNameField = new TextField(); firstNameField.setPromptText("First Name");
        TextField lastNameField = new TextField(); lastNameField.setPromptText("Last Name");
        DatePicker dobPicker = new DatePicker();
        ComboBox<String> genderBox = new ComboBox<>();
        TextField nationalityField = new TextField(); nationalityField.setPromptText("Nationality");
        TextField passportNoField = new TextField(); passportNoField.setPromptText("Passport Number");
        CheckBox vipCheck = new CheckBox("VIP Passenger");

        genderBox.getItems().addAll("Male", "Female", "Other");
        genderBox.setPromptText("Gender");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Passenger ID:"), 0, 0);
        form.add(pidField, 1, 0);
        form.add(new Label("First Name:"), 0, 1);
        form.add(firstNameField, 1, 1);
        form.add(new Label("Last Name:"), 0, 2);
        form.add(lastNameField, 1, 2);
        form.add(new Label("Date of Birth:"), 0, 3);
        form.add(dobPicker, 1, 3);
        form.add(new Label("Gender:"), 0, 4);
        form.add(genderBox, 1, 4);
        form.add(new Label("Nationality:"), 0, 5);
        form.add(nationalityField, 1, 5);
        form.add(new Label("Passport No:"), 0, 6);
        form.add(passportNoField, 1, 6);
        form.add(vipCheck, 1, 7);

        VBox passengerSection = new VBox(10, new Label("Passenger Details"), form);
        passengerSection.setStyle("""
        -fx-background-color: white;
        -fx-padding: 12;
        -fx-background-radius: 10;
        -fx-border-color: #CFE3FF;
        -fx-border-radius: 10;
    """);

        // ================= DISPLAY (RIGHT PANEL) =================
        TextArea display = new TextArea();
        display.setEditable(false);
        display.setWrapText(true);
        display.setPrefHeight(450);
        display.setStyle("""
        -fx-control-inner-background: #FFFFFF;
        -fx-border-color: #CFE3FF;
        -fx-border-radius: 10;
    """);

        Label displayTitle = new Label("Passenger List");
        displayTitle.setStyle("""
        -fx-font-size: 16px;
        -fx-font-weight: bold;
    """);

        VBox rightPanel = new VBox(10, displayTitle, display);
        rightPanel.setPadding(new Insets(12));
        rightPanel.setPrefWidth(350);
        rightPanel.setStyle("""
        -fx-background-color: white;
        -fx-background-radius: 12;
        -fx-border-color: #CFE3FF;
        -fx-border-radius: 12;
    """);
        String primaryBtn =
                "-fx-background-color: #D6ECFF;" +
                        "-fx-text-fill: #003366;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;" +
                        "-fx-border-color: #7FB3FF;" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 10 25;" +
                        "-fx-cursor: hand;";

        String primaryHover =
                "-fx-background-color: #4A90E2;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;" +
                        "-fx-border-color: #4A90E2;" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 10 25;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.30), 14, 0, 0, 4);" +
                        "-fx-cursor: hand;";

        String secondaryBtn =
                "-fx-background-color: white;" +
                        "-fx-text-fill: #003366;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;" +
                        "-fx-border-color: #9EC9FF;" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 10 25;" +
                        "-fx-cursor: hand;";

        String secondaryHover =
                "-fx-background-color: #F2F7FF;" +
                        "-fx-text-fill: #003366;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 25;" +
                        "-fx-border-radius: 25;" +
                        "-fx-border-color: #4A90E2;" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 10 25;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 14, 0, 0, 4);" +
                        "-fx-cursor: hand;";

        Button addPassengerBtn = new Button("Add Passenger");
        Button showPassengersBtn = new Button("Show Passengers");
        Button backBtn = new Button("Back");

        addPassengerBtn.setStyle(primaryBtn);
        showPassengersBtn.setStyle(primaryBtn);
        backBtn.setStyle(secondaryBtn);

        enableHover(addPassengerBtn, primaryBtn, primaryHover);
        enableHover(showPassengersBtn, primaryBtn, primaryHover);
        enableHover(backBtn, secondaryBtn, secondaryHover);



        HBox buttons = new HBox(15, addPassengerBtn, showPassengersBtn);
        buttons.setAlignment(Pos.CENTER);

        // ================= LOGIC =================
        final Boarding[] boardingObj = { null };

        flightBox.setOnAction(e -> {
            Node n = flightList.head;
            while (n != null) {
                if (n.flight.getId().equalsIgnoreCase(flightBox.getValue())) {
                    boardingObj[0] = DataStorage.loadPassengerQueue(n.flight.getId());
                    updateFlightWithCurrentWeather(n.flight);
                    display.setText("Selected Flight: " + n.flight.getId() +
                            "\nStatus: " + n.flight.getStatus());
                    break;
                }
                n = n.next;
            }
        });

        addPassengerBtn.setOnAction(e -> {

            if (boardingObj[0] == null) {
                display.setText("Please select a flight first.");
                return;
            }

            // 🔒 CAPACITY CHECK (NEW)
            Flight selectedFlight = flightList.findFlight(flightBox.getValue());
            if (selectedFlight != null) {
                int currentPassengers = boardingObj[0].getTotalPassengers();

                if (currentPassengers >= selectedFlight.getCapacity()) {
                    display.setText(
                            "Flight capacity reached.\nPassenger cannot be added."
                    );
                    return;
                }
            }

            if (pidField.getText().isEmpty() ||
                    firstNameField.getText().isEmpty() ||
                    lastNameField.getText().isEmpty() ||
                    dobPicker.getValue() == null ||
                    genderBox.getValue() == null ||
                    nationalityField.getText().isEmpty() ||
                    passportNoField.getText().isEmpty()) {

                display.setText("Please fill in all passenger details.");
                return;
            }

            Passenger p = new Passenger(pidField.getText());
            Passport passport = new Passport();
            passport.setFirstName(firstNameField.getText());
            passport.setLastName(lastNameField.getText());
            passport.setDateOfBirth(dobPicker.getValue());
            passport.setGender(genderBox.getValue());
            passport.setNationality(nationalityField.getText());
            passport.setPassportNumber(passportNoField.getText());

            p.setPassport(passport);
            p.setVip(vipCheck.isSelected());

            boardingObj[0].checkInPassenger(p);
            DataStorage.savePassengerQueue(boardingObj[0], flightBox.getValue());

            display.setText("Passenger added successfully.");

            pidField.clear();
            firstNameField.clear();
            lastNameField.clear();
            dobPicker.setValue(null);
            genderBox.setValue(null);
            nationalityField.clear();
            passportNoField.clear();
            vipCheck.setSelected(false);
        });

        showPassengersBtn.setOnAction(e -> {

            if (boardingObj[0] == null) {
                display.setText("Please select a flight first.");
                return;
            }

            if (boardingObj[0].vipQueue.isEmpty() &&
                    boardingObj[0].regularQueue.isEmpty()) {
                display.setText("No passengers found for this flight.");
                return;
            }

            StringBuilder sb = new StringBuilder("VIP Passengers:\n");
            boardingObj[0].vipQueue.forEach(p ->
                    sb.append(p.getPassengerId()).append(" - ")
                            .append(p.getPassport().getFullName()).append("\n"));

            sb.append("\nRegular Passengers:\n");
            boardingObj[0].regularQueue.forEach(p ->
                    sb.append(p.getPassengerId()).append(" - ")
                            .append(p.getPassport().getFullName()).append("\n"));

            display.setText(sb.toString());
        });

        backBtn.setOnAction(e -> switchToDashboard(role));

        VBox leftPanel = new VBox(20,
                header,
                flightSection,
                passengerSection,
                buttons,
                backBtn
        );
        leftPanel.setPrefWidth(420);

        HBox root = new HBox(20, leftPanel, rightPanel);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #F2F7FF;");

        return new Scene(root, 820, 620);
    }


    // ---------------- SECURITY GUI ----------------
    private Scene createSecurityScene(String role) {
        // ---------- TITLE ----------
        Label title = new Label("Security Screening - " + role);
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1E3D59;");

        // ---------- FLIGHT SELECTION ----------
        ComboBox<String> flightBox = new ComboBox<>();
        flightBox.setPromptText("Select Flight");
        Node temp = flightList.head;
        while (temp != null) {
            flightBox.getItems().add(temp.flight.getId());
            temp = temp.next;
        }
        flightBox.setStyle("-fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 5;");

        // ---------- TEXT AREA ----------
        TextArea display = new TextArea();
        display.setEditable(false);
        display.setPrefRowCount(15);
        display.setPrefWidth(450);
        display.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-text-fill: #333;" +
                "-fx-control-inner-background: #F0F4F8; -fx-background-radius: 10;");

        // ---------- BUTTONS ----------
        Button nextBtn = new Button("Next Passenger");
        Button markClearedBtn = new Button("Mark Cleared → Boarding");
        Button blacklistBtn = new Button("Blacklist Passenger");
        Button showWaitingBtn = new Button("Show Waiting");
        Button showBlacklistBtn = new Button("Show Blacklist");
        Button backBtn = new Button("Back");

        String btnStyle = "-fx-background-color: #4A90E2; -fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-background-radius: 8; -fx-padding: 8 15 8 15;";
        nextBtn.setStyle(btnStyle);
        markClearedBtn.setStyle(btnStyle);
        blacklistBtn.setStyle(btnStyle);
        showWaitingBtn.setStyle(btnStyle);
        showBlacklistBtn.setStyle(btnStyle);
        backBtn.setStyle("-fx-background-color: #E94F37; -fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-background-radius: 8; -fx-padding: 8 15 8 15;");

        // ---------- HOVER EFFECT ----------
        for (Button b : new Button[]{nextBtn, markClearedBtn, blacklistBtn, showWaitingBtn, showBlacklistBtn,backBtn}) {
            b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #357ABD; -fx-text-fill: white; -fx-font-weight: bold;" +
                    "-fx-background-radius: 8; -fx-padding: 8 15 8 15;"));
            b.setOnMouseExited(e -> b.setStyle(btnStyle));
        }

        // ---------- BOARDING LOGIC ----------
        final Boarding[] boardingObj = {null};
        final Passenger[] currentPassenger = {null};
        final Set<String> blackList = new HashSet<>();
        ArrayList<Security> securityList = DataStorage.loadSecurityRecords();
        securityList.forEach(s -> blackList.add(s.getPassengerId()));

        // ---------------- Load Flight ----------------
        flightBox.setOnAction(e -> {
            String selected = flightBox.getValue();
            if (selected != null) {
                Node n = flightList.head;
                while (n != null) {
                    if (n.flight.getId().equalsIgnoreCase(selected)) {
                        boardingObj[0] = DataStorage.loadPassengerQueue(n.flight.getId());
                        updateFlightWithCurrentWeather(n.flight);
                        display.setText("Selected Flight: " + n.flight.getId() +
                                "\nStatus: " + n.flight.getStatus() +
                                (n.flight.getStatusReason() != null ?
                                        " (" + n.flight.getStatusReason() + ")" : "") +
                                "\nReady for security screening.");
                        break;
                    }
                    n = n.next;
                }
            }
        });

        // ---------------- BUTTON ACTIONS WITH VALIDATION ----------------
        nextBtn.setOnAction(e -> {
            if (flightBox.getValue() == null) { display.setText("Error: Select a flight first!"); return; }
            if (boardingObj[0] == null) { display.setText("Error: No passengers available."); return; }
            currentPassenger[0] = boardingObj[0].getNextSecurityPassenger(blackList);
            if (currentPassenger[0] == null) display.setText("No passengers waiting for security.");
            else display.setText("Processing Passenger: " + currentPassenger[0].getPassengerId() +
                    "\nName: " + currentPassenger[0].getPassport().getFullName());
        });

        markClearedBtn.setOnAction(e -> {
            if (currentPassenger[0] == null) { display.setText("Select a passenger first!"); return; }
            currentPassenger[0].setSecurityCleared(true);
            boardingObj[0].moveToBoarding(currentPassenger[0]);
            DataStorage.savePassengerQueue(boardingObj[0], flightBox.getValue());
            display.setText("Passenger " + currentPassenger[0].getPassengerId() +
                    " cleared security and moved to boarding.");
            currentPassenger[0] = null;
        });

        blacklistBtn.setOnAction(e -> {
            if (currentPassenger[0] == null) { display.setText("Select a passenger first!"); return; }
            blackList.add(currentPassenger[0].getPassengerId());
            boardingObj[0].removePassenger(currentPassenger[0]);
            securityList.add(new Security(currentPassenger[0].getPassengerId()));
            DataStorage.saveSecurityRecords(securityList);
            display.setText("Passenger " + currentPassenger[0].getPassengerId() + " has been BLACKLISTED.");
            currentPassenger[0] = null;
        });



        showWaitingBtn.setOnAction(e -> {
            if (flightBox.getValue() == null) { display.setText("Select a flight first!"); return; }
            if (boardingObj[0] != null) display.setText(boardingObj[0].getWaitingSecurity(blackList));
        });

        showBlacklistBtn.setOnAction(e -> {
            if (blackList.isEmpty()) { display.setText("Blacklist is empty."); return; }
            StringBuilder sb = new StringBuilder("🚫 Blacklisted Passengers:\n");
            blackList.forEach(id -> sb.append(id).append("\n"));
            display.setText(sb.toString());
        });

        backBtn.setOnAction(e -> switchToDashboard(role));

        // ---------- BUTTON LAYOUT ABOVE DISPLAY ----------
        HBox actionBox1 = new HBox(15, nextBtn, markClearedBtn, blacklistBtn);
        HBox actionBox2 = new HBox(15, showWaitingBtn, showBlacklistBtn);
        actionBox1.setAlignment(Pos.CENTER);
        actionBox2.setAlignment(Pos.CENTER);

        // ---------- MAIN LAYOUT ----------
        VBox layout = new VBox(20, title, flightBox, actionBox1, actionBox2, display, backBtn);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom right, #ffffff, #dbe9f4);");

        return new Scene(layout, 650, 700);
    }

    // ---------------- BOARDING GUI ----------------
    private Scene createBoardingScene(String role) {
        // ---------- TITLE ----------
        Label title = new Label("Boarding Management - " + role);
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1E3D59;");

        // ---------- FLIGHT SELECTION ----------
        ComboBox<String> flightBox = new ComboBox<>();
        flightBox.setPromptText("Select Flight");
        Node temp = flightList.head;
        while (temp != null) {
            flightBox.getItems().add(temp.flight.getId());
            temp = temp.next;
        }
        flightBox.setStyle("-fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 5;");

        // ---------- TEXT AREA ----------
        TextArea display = new TextArea();
        display.setEditable(false);
        display.setPrefRowCount(15);
        display.setPrefWidth(450);
        display.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-text-fill: #333;" +
                "-fx-control-inner-background: #F0F4F8; -fx-background-radius: 10;");

        // ---------- BUTTONS ----------
        Button boardNextBtn = new Button("Board Next Passenger");
        Button showWaitingBtn = new Button("Show Waiting Passengers");
        Button showBoardedBtn = new Button("Show Boarded Passengers");
        Button backBtn = new Button("Back");

        String btnStyle = "-fx-background-color: #4A90E2; -fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-background-radius: 8; -fx-padding: 8 15 8 15;";
        boardNextBtn.setStyle(btnStyle);
        showWaitingBtn.setStyle(btnStyle);
        showBoardedBtn.setStyle(btnStyle);
        backBtn.setStyle("-fx-background-color: #E94F37; -fx-text-fill: white; -fx-font-weight: bold;" +
                "-fx-background-radius: 8; -fx-padding: 8 15 8 15;");

        for (Button b : new Button[]{boardNextBtn, showWaitingBtn, showBoardedBtn,backBtn}) {
            b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #357ABD; -fx-text-fill: white; -fx-font-weight: bold;" +
                    "-fx-background-radius: 8; -fx-padding: 8 15 8 15;"));
            b.setOnMouseExited(e -> b.setStyle(btnStyle));
        }

        // ---------- BOARDING LOGIC ----------
        final Boarding[] boardingObj = {null};

        flightBox.setOnAction(e -> {
            String selected = flightBox.getValue();
            if (selected != null) {
                Node n = flightList.head;
                while (n != null) {
                    if (n.flight.getId().equalsIgnoreCase(selected)) {
                        boardingObj[0] = DataStorage.loadPassengerQueue(n.flight.getId());
                        updateFlightWithCurrentWeather(n.flight);
                        display.setText("Selected Flight: " + n.flight.getId() +
                                "\nStatus: " + n.flight.getStatus() +
                                (n.flight.getStatusReason() != null ?
                                        " (" + n.flight.getStatusReason() + ")" : "") +
                                "\nReady for boarding.");
                        break;
                    }
                    n = n.next;
                }
            }
        });

        boardNextBtn.setOnAction(e -> {
            if (flightBox.getValue() == null) {
                display.setText("Error: Please select a flight first!");
                return;
            }
            if (boardingObj[0] == null) {
                display.setText("Error: Boarding data not available for selected flight.");
                return;
            }
            Passenger next = boardingObj[0].getNextBoardingPassenger();
            if (next != null) {
                boardingObj[0].boardNextPassenger(next);
                DataStorage.savePassengerQueue(boardingObj[0], flightBox.getValue());
                display.appendText("Boarded: " + next.getPassengerId() + " (" + next.getPassport().getFullName() + ")\n");
            } else display.appendText("No passengers cleared for boarding.\n");
        });

        showWaitingBtn.setOnAction(e -> {
            if (flightBox.getValue() == null) {
                display.setText("Error: Please select a flight first!");
                return;
            }
            if (boardingObj[0] != null) display.setText(boardingObj[0].getWaitingBoarding());
        });

        showBoardedBtn.setOnAction(e -> {
            if (flightBox.getValue() == null) {
                display.setText("Error: Please select a flight first!");
                return;
            }
            if (boardingObj[0] != null) display.setText(boardingObj[0].getBoardingStatus());
        });

        backBtn.setOnAction(e -> switchToDashboard(role));

        // ---------- BUTTON LAYOUT ABOVE DISPLAY ----------
        HBox actionBox = new HBox(20, boardNextBtn, showWaitingBtn, showBoardedBtn);
        actionBox.setAlignment(Pos.CENTER);

        // ---------- MAIN LAYOUT ----------
        VBox layout = new VBox(20, title, flightBox, actionBox, display, backBtn);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle("-fx-background-color: linear-gradient(to bottom right, #ffffff, #dbe9f4);");

        return new Scene(layout, 600, 650);
    }

    private void enableHover(Button button, String normal, String hover) {
        button.setStyle(normal);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(normal));
    }



    public static void main(String[] args) {
        launch();
    }
}