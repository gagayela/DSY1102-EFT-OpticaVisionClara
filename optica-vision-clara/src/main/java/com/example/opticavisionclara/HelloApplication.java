package com.example.opticavisionclara;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("optica.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 760);
        stage.setTitle("OpticaVisionClara");
        stage.setScene(scene);
        stage.setMinWidth(1200);
        stage.setMinHeight(720);
        stage.show();
    }
}
