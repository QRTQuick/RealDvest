package controllers;

import app.Main;
import firebase.FirebaseAuthService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

public class RegisterController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField passwordConfirmField;
    @FXML private Button registerBtn;
    @FXML private Hyperlink toLoginLink;
    @FXML private Label statusLabel;

    private FirebaseAuthService authService = FirebaseAuthService.getInstance();

    @FXML
    public void initialize() {
        toLoginLink.setOnAction(e -> Main.primaryStage.setScene(Main.loginScene));
    }

    @FXML
    private void onRegisterClicked(MouseEvent event) {
        String email = emailField.getText().trim();
        String pass = passwordField.getText();
        String pass2 = passwordConfirmField.getText();

        if (email.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Email and password required.");
            return;
        }
        if (!pass.equals(pass2)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }

        registerBtn.setDisable(true);
        statusLabel.setText("Registering...");

        new Thread(() -> {
            try {
                FirebaseAuthService.AuthResult result = authService.registerWithEmailAndPassword(email, pass);
                if (result.success) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Registered. Please login.");
                        Main.primaryStage.setScene(Main.loginScene);
                    });
                } else {
                    Platform.runLater(() -> statusLabel.setText("Register failed: " + result.errorMessage));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Error: " + ex.getMessage()));
            } finally {
                Platform.runLater(() -> registerBtn.setDisable(false));
            }
        }).start();
    }
}