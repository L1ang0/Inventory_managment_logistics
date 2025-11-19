module com.example.servergui {
    requires java.sql;
    requires com.example.clientgui;
    requires Entities;
    requires javafx.fxml;
    requires javafx.controls;

    opens ServerGui to javafx.fxml;
    exports ServerGui;
}