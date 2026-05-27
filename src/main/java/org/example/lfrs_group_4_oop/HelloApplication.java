package org.example.lfrs_group_4_oop;

import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        System.setProperty("LFRS_CLIENT_MODE", "true");
        // Desktop client starts instantly and connects exclusively over HTTP REST.
        // No local database or Spring container initialization needed on client startup!
        SceneManager.setStage(stage);
        SceneManager.showLogin();
    }
}
