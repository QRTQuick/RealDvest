package app;

import controllers.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import models.UserSession;

import java.io.IOException;

public class Main extends Application {

    public static Stage primaryStage;
    public static Scene loginScene, registerScene, chatScene;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        loadScenes();
        primaryStage.setTitle("RealDvest Chat");
        
        // Get screen dimensions and set responsive window size
        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Set window size to 80% of screen, but not too small or too large
        double windowWidth = Math.min(Math.max(screenWidth * 0.8, 900), 1600);
        double windowHeight = Math.min(Math.max(screenHeight * 0.8, 600), 1000);
        
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        
        // Center window on screen
        primaryStage.setX((screenWidth - windowWidth) / 2);
        primaryStage.setY((screenHeight - windowHeight) / 2);
        
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    private void loadScenes() throws IOException {
        Parent loginRoot = FXMLLoader.load(getClass().getResource("/ui/login.fxml"));
        Parent registerRoot = FXMLLoader.load(getClass().getResource("/ui/register.fxml"));
        Parent chatRoot = FXMLLoader.load(getClass().getResource("/ui/chat.fxml"));

        loginScene = new Scene(loginRoot);
        registerScene = new Scene(registerRoot);
        chatScene = new Scene(chatRoot);
    }

    public static void main(String[] args) {
        // clear session on startup
        UserSession.clear();
        launch(args);
    }
}