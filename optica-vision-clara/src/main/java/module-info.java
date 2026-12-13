module com.example.opticavisionclara {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.opticavisionclara to javafx.fxml;
    opens com.example.opticavisionclara.controller to javafx.fxml;
    opens com.example.opticavisionclara.modelo to javafx.base;

    exports com.example.opticavisionclara;
    exports com.example.opticavisionclara.controller;
}