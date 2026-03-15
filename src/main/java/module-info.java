module com.example.firstassignment {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.firstassignment to javafx.fxml;
    exports com.example.firstassignment;
}