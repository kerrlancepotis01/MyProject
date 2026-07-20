module com.example.lance {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.lance to javafx.fxml;
    exports com.example.lance;
}