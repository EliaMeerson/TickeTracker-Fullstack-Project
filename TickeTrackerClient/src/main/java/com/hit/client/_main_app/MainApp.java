package com.hit.client._main_app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlLocation = getClass().getResource("/view/Login.fxml");
        if (fxmlLocation == null) {
            System.err.println("Could not find Login.fxml! Make sure it's in src/main/resources/view/");
            System.exit(1);
        }

        Parent root = FXMLLoader.load(fxmlLocation);

        primaryStage.setTitle("TickeTracker - Login");
        primaryStage.setScene(new Scene(root, 800, 600));

        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}