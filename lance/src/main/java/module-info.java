module com.example.lance {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.lance to javafx.fxml;
    exports com.example.lance;
}