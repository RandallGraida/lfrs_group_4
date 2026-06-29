package org.example.lfrs_group_4_oop.feature.identity.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.identity.api.persistence.UserRepository;
import org.example.lfrs_group_4_oop.feature.shared.api.util.AnimationUtils;
import org.example.lfrs_group_4_oop.feature.shared.api.util.ConnectionModeService;
import org.example.lfrs_group_4_oop.feature.identity.api.validation.UserValidator;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException;

/**
 * Controller responsible for orchestrating the user authentication/login flow.
 * This class coordinates login input validations (both inline real-time feedback
 * and form submission checks), password visibility toggling via bi-directional FXML
 * bindings, split-pane enter transitions, and redirects to the central dashboard
 * upon successful validation via the {@link UserRepository}.
 */
public class LoginController {

    @FXML
    private javafx.scene.layout.HBox rootNode;

    private VBox leftPane;

    @FXML
    private VBox rightPane;

    @FXML
    private TextField emailField;

    @FXML
    private Label emailErrorLabel;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button togglePasswordButton;

    @FXML
    private Label passwordErrorLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private ToggleButton onlineModeButton;

    @FXML
    private ToggleButton offlineModeButton;

    @FXML
    private Label connectionModeLabel;

    @FXML
    private Button loginButton;

    private UserRepository userRepository;
    private boolean isPasswordVisible = false;

    /**
     * Default constructor required for JavaFX FXML Loader instantiation.
     * Ensures strict SonarQube static compliance by documenting explicitly.
     */
    public LoginController() {
        // Required default constructor for JavaFX FXML Loader
    }

    /**
     * Injects the required user data repository dependency.
     *
     * @param userRepository The user repository service coordinates database credentials verification.
     */
    public void setDependencies(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * FXML Lifecycle method triggered automatically after FXML nodes are loaded.
     * Sets up tactile button scaling, fades in the brand and form cards, registers
     * bi-directional bindings for plain/masked password syncing, and binds
     * real-time keystroke text listeners to email and password fields for inline feedback.
     */
    @FXML
    public void initialize() {
        if (leftPane != null) {
            AnimationUtils.applyFadeTransition(leftPane);
        }
        if (rightPane != null) {
            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(800), rightPane);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.setDelay(javafx.util.Duration.millis(200));
            ft.play();
        }
        if (loginButton != null) {
            AnimationUtils.makeTactile(loginButton);
        }
        syncConnectionModeControls();

        // Bi-directional binding syncs plain-text and masked-text password entries seamlessly
        if (passwordField != null && passwordVisibleField != null) {
            passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        }

        // Binds real-time inline validation triggers to input text properties
        if (emailField != null) {
            emailField.textProperty().addListener((obs, oldV, newV) -> validateEmailInline(newV));
        }
        if (passwordField != null) {
            passwordField.textProperty().addListener((obs, oldV, newV) -> validatePasswordInline(newV));
        }
    }

    /**
     * Triggers inline real-time regex checking on the user's email input.
     *
     * @param email The current email text value.
     */
    private void validateEmailInline(String email) {
        if (emailErrorLabel == null) return;
        try {
            UserValidator.validateEmail(email);
            clearError(emailErrorLabel, emailField);
        } catch (ValidationException e) {
            showError(emailErrorLabel, emailField, e.getMessage());
        }
    }

    /**
     * Triggers inline checking on the password length and presence.
     *
     * @param password The current password text value.
     */
    private void validatePasswordInline(String password) {
        if (passwordErrorLabel == null) return;
        if (password == null || password.isEmpty()) {
            showError(passwordErrorLabel, passwordField, "Password cannot be empty.");
            if (passwordVisibleField != null) passwordVisibleField.setStyle("-fx-border-color: #EF4444;");
        } else {
            clearError(passwordErrorLabel, passwordField);
            if (passwordVisibleField != null) passwordVisibleField.setStyle("");
        }
    }

    /**
     * Renders validation error highlights on input fields and error tags.
     *
     * @param label   The feedback error label.
     * @param field   The text field containing the invalid input.
     * @param message The validation error message to display.
     */
    private void showError(Label label, TextField field, String message) {
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
    }

    /**
     * Hides error indicators and reverts input field borders to standard styles.
     *
     * @param label The feedback error label to clear.
     * @param field The text field to reset.
     */
    private void clearError(Label label, TextField field) {
        label.setVisible(false);
        label.setManaged(false);
        if (field != null) {
            field.setStyle("");
        }
    }

    /**
     * FXML action handler triggered when clicking the Show/Hide password toggle.
     * Switches visibility states between the masked PasswordField and plain-text TextField.
     */
    @FXML
    protected void onTogglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible;
        if (isPasswordVisible) {
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            togglePasswordButton.setText("Hide");
        } else {
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            togglePasswordButton.setText("Show");
        }
    }

    @FXML
    protected void onOnlineModeClick() {
        ConnectionModeService.setOnlineMode(true);
        syncConnectionModeControls();
    }

    @FXML
    protected void onOfflineModeClick() {
        ConnectionModeService.setOnlineMode(false);
        syncConnectionModeControls();
    }

    private void syncConnectionModeControls() {
        boolean onlineMode = ConnectionModeService.isOnlineMode();
        if (onlineModeButton != null) {
            onlineModeButton.setSelected(onlineMode);
        }
        if (offlineModeButton != null) {
            offlineModeButton.setSelected(!onlineMode);
        }
        if (connectionModeLabel != null) {
            connectionModeLabel.setText(onlineMode
                    ? "Uses cloud server and Gemini 3.5"
                    : "Uses this device and local LLM");
        }
    }

    /**
     * FXML action handler triggered when the user clicks the "Sign In" button.
     * <p>
     * Validates input presence, executes database credential comparisons,
     * updates session contexts, and redirects authenticated users to the dashboard.
     * </p>
     */
    private void setLoading(boolean loading) {
        emailField.setDisable(loading);
        passwordField.setDisable(loading);
        if (passwordVisibleField != null) {
            passwordVisibleField.setDisable(loading);
        }
        if (togglePasswordButton != null) {
            togglePasswordButton.setDisable(loading);
        }
        if (loginButton != null) {
            loginButton.setDisable(loading);
            if (loading) {
                loginButton.setText("Signing In...");
                if (!loginButton.getStyleClass().contains("btn-loading")) {
                    loginButton.getStyleClass().add("btn-loading");
                }
            } else {
                loginButton.setText("Sign In");
                loginButton.getStyleClass().remove("btn-loading");
            }
        }
    }

    @FXML
    protected void onLoginButtonClick() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email == null || email.isEmpty()) {
            showError(statusLabel, null, "Please enter an email.");
            return;
        }

        if (password == null || password.isEmpty()) {
            showError(statusLabel, null, "Please enter a password.");
            return;
        }

        setLoading(true);
        clearError(statusLabel, null);

        org.example.lfrs_group_4_oop.feature.shared.api.util.FxAsync.supply(() -> userRepository.findByEmail(email))
                .thenAccept(user -> org.example.lfrs_group_4_oop.feature.shared.api.util.FxAsync.runOnFxThread(() -> {
                    setLoading(false);
                    if (user != null) {
                        if (user.getPassword().equals(password)) {
                            statusLabel.setText("Login successful! Welcome, " + user.getName());
                            SceneManager.showDashboard(user);
                        } else {
                            showError(statusLabel, null, "Invalid password.");
                        }
                    } else {
                        showError(statusLabel, null, "User not found.");
                    }
                }))
                .exceptionally(ex -> {
                    org.example.lfrs_group_4_oop.feature.shared.api.util.FxAsync.runOnFxThread(() -> {
                        setLoading(false);
                        showError(statusLabel, null, formatLoginError(ex));
                    });
                    return null;
                });
    }

    private String formatLoginError(Throwable ex) {
        if (ConnectionModeService.isOnlineMode()) {
            return "Online mode is unavailable. Switch to Offline mode to use local data.";
        }
        return "Login error: " + ex.getMessage();
    }

    /**
     * FXML action handler redirecting standard users to the Signup panel.
     */
    @FXML
    protected void onGoToSignup() {
        SceneManager.showSignup();
    }
}
