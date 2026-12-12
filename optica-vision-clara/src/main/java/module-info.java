module com.example.opticavisionclara {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.xml;
    requires java.sql;


    opens com.example.opticavisionclara to javafx.fxml;
    exports com.example.opticavisionclara;
}