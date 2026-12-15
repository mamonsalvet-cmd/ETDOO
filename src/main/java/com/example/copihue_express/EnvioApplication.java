package com.example.copihue_express;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class EnvioApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(EnvioApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 980, 620);
        scene.getStylesheets().add(EnvioApplication.class.getResource("estilos.css").toExternalForm());
        stage.setTitle("Encomiendas Copihue Express");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
