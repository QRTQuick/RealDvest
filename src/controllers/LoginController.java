package controllers;

import app.Main;
import firebase.FirebaseAuthService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import models.UserSession;
import utils.UserPreferences;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginBtn;
    @FXML private Hyperlink toRegisterLink;
    @FXML private Label statusLabel;
    @FXML private HBox savedUsersContainer;
    @FXML private VBox savedUsersSection;

    private FirebaseAuthService authService = FirebaseAuthService.getInstance();

    @FXML
    public void initialize() {
        toRegisterLink.setOnAction(e -> Main.primaryStage.setScene(Main.registerScene));
        
        // Load and display saved users
        loadSavedUsers();
    }
    
    private void loadSavedUsers() {
        savedUsersContainer.getChildren().clear();
        java.util.List<String> saved = UserPreferences.getSavedUsers();
        
        if (saved.isEmpty()) {
            savedUsersSection.setVisible(false);
            savedUsersSection.setManaged(false);
            return;
        }
        
        savedUsersSection.setVisible(true);
        savedUsersSection.setManaged(true);
        
        for (String email : saved) {
            VBox userCard = createUserCard(email);
            savedUsersContainer.getChildren().add(userCard);
        }
    }
    
    private VBox createUserCard(String email) {
        VBox card = new VBox();
        card.setStyle("-fx-border-color: #FFD700; -fx-border-width: 1; -fx-padding: 15; -fx-background-color: #0a0a0a; -fx-border-radius: 6; -fx-spacing: 10;");
        card.setPrefWidth(100);
        card.setAlignment(Pos.CENTER);
        
        // Extract username from email - safely handle case where '@' doesn't exist
        String username = email;
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            username = email.substring(0, atIndex);
        }
        
        Label nameLabel = new Label(username);
        nameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FFD700;");
        nameLabel.setWrapText(true);
        
        Label emailLabel = new Label(email);
        emailLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #AAAAAA;");
        emailLabel.setWrapText(true);
        
        Button selectBtn = new Button("Sign In");
        selectBtn.setStyle("-fx-font-size: 11px; -fx-padding: 8px 12px; -fx-background-color: #FFD700; -fx-text-fill: #000000; -fx-font-weight: bold; -fx-background-radius: 4;");
        selectBtn.setOnAction(e -> selectUser(email));
        
        Button removeBtn = new Button("✕");
        removeBtn.setStyle("-fx-font-size: 10px; -fx-padding: 4px 8px; -fx-background-color: #CC0000; -fx-text-fill: white; -fx-background-radius: 3;");
        removeBtn.setOnAction(e -> removeUser(email));
        
        HBox buttonBox = new HBox(6);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(selectBtn, removeBtn);
        
        card.getChildren().addAll(nameLabel, emailLabel, buttonBox);
        return card;
    }
    
    private void selectUser(String email) {
        emailField.setText(email);
        passwordField.requestFocus();
    }
    
    private void removeUser(String email) {
        UserPreferences.removeUser(email);
        loadSavedUsers();
    }

    @FXML
    private void onLoginClicked(MouseEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Email and password required.");
            return;
        }

        statusLabel.setText("Logging in...");
        loginBtn.setDisable(true);

        // Run login in background
        new Thread(() -> {
            try {
                FirebaseAuthService.AuthResult result = authService.signInWithEmailAndPassword(email, password);
                if (result.success) {
                    UserSession.set(result.localId, email, result.idToken);
                    UserPreferences.saveUser(email);
                    Platform.runLater(() -> {
                        statusLabel.setText("Login successful.");
                        Main.primaryStage.setScene(Main.chatScene);
                    });
                } else {
                    Platform.runLater(() -> statusLabel.setText("Login failed: " + result.errorMessage));
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Login error: " + ex.getMessage()));
            } finally {
                Platform.runLater(() -> loginBtn.setDisable(false));
            }
        }).start();
    }
}