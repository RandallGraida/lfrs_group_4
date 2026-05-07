package org.example.lfrs_group_4_oop.integration;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

@ExtendWith(ApplicationExtension.class)
@Disabled("Requires GUI environment or Monocle for headless execution")
public class LoginIntegrationTest {

    @Start
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/org/example/lfrs_group_4_oop/fxml/Login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Login Test");
        stage.setScene(scene);
        stage.show();
    }

    @Test
    public void testLoginButton(FxRobot robot) {
        verifyThat("#welcomeText", hasText("LFRS - Login"));
        robot.clickOn("Enter");
        verifyThat("#welcomeText", hasText("Welcome to JavaFX Application!"));
    }
}
