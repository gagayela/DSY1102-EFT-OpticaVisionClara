module com.example.opticavisionclara {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.opticavisionclara to javafx.fxml;
    exports com.example.opticavisionclara;
}