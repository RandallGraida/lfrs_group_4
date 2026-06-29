package org.example.lfrs_group_4_oop.shared;

import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import javafx.application.Application;
import javafx.stage.Stage;
import org.example.lfrs_group_4_oop.feature.shared.api.util.ConnectionModeService;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        ConnectionModeService.applySavedMode();
        // Initialize the local SQLite database setup before spinning up the UI
        DatabaseManager.initializeDatabase();

        SceneManager.setStage(stage);
        SceneManager.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
