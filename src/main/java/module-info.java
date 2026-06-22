module com.example.aerosphere {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.aerosphere to javafx.fxml;
    exports com.example.aerosphere;
}