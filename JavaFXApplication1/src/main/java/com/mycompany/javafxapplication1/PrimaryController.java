package com.mycompany.javafxapplication1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

public class PrimaryController {

    @FXML
    private Button registerBtn;

    @FXML
    private TextField userTextField;

    @FXML
    private PasswordField passPasswordField;

    @FXML
    private void registerBtnHandler(ActionEvent event) {
        Stage secondaryStage = new Stage();
        Stage primaryStage = (Stage) registerBtn.getScene().getWindow();
        DB myObj = new DB();
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("register.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            secondaryStage.setScene(scene);
            secondaryStage.setTitle("Register a new User");
            secondaryStage.show();
            primaryStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void dialogue(String headerMsg, String contentMsg) {
        Stage secondaryStage = new Stage();
        Group root = new Group();
        Scene scene = new Scene(root, 300, 300, Color.DARKGRAY);

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Confirmation Dialog");
        alert.setHeaderText(headerMsg);
        alert.setContentText(contentMsg);

        Optional<ButtonType> result = alert.showAndWait();
    }

    @FXML
private void switchToSecondary() {
    // Validate that both username and password are provided
    String username = userTextField.getText().trim();
    String password = passPasswordField.getText().trim();

    if(username.isEmpty() || password.isEmpty()){
        showAlert("Input Error", "Missing Credentials", "Please enter both a username and a password.", Alert.AlertType.ERROR);
        return;
    }

    try {
        DB myObj = new DB();
        if (myObj.validateUser(username, password)) {
            storeSession(username); // Save session on successful login

            // Load dashboard.fxml instead of secondary.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("dashboard.fxml"));
            Parent root = loader.load();

            // Get the dashboard controller and pass user data
            DashboardController controller = loader.getController();
            controller.initializeDashboard(username);

            Scene scene = new Scene(root, 640, 480);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Dashboard");
            stage.show();

            // Close the current login window
            Stage primaryStage = (Stage) userTextField.getScene().getWindow();
            primaryStage.close();
        } else {
            showAlert("Login Failed", "Invalid Credentials", "The username or password you entered is incorrect.", Alert.AlertType.ERROR);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    

    
    
    @FXML
    private void handleAdminLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminSignIn.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 400, 200);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Admin Sign In");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    // Store session when user logs in
    private void storeSession(String username) {
    try (FileWriter writer = new FileWriter("session.txt")) {
        writer.write(username);
    } catch (IOException e) {
        e.printStackTrace();
    }
}

// Retrieve session data (used to check if a user is already logged in)
    private String getStoredSession() {
    File file = new File("session.txt");
    if (file.exists()) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            return reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    return null;
}

// Clear session when user logs out
    private void clearSession() {
    File file = new File("session.txt");
    if (file.exists()) {
        file.delete();
    }
}



}
