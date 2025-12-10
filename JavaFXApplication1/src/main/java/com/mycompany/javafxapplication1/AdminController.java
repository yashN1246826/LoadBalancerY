package com.mycompany.javafxapplication1;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;


public class AdminController {

    public void initializeAdminDashboard() {
        // Admin-specific setup (if needed)
    }

    @FXML
    private void handleManageUsers(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ManageUsers.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Manage Users");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleAdminSignIn(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/javafxapplication1/admin.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Admin Dashboard");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to Load Admin Panel", "Check if admin.fxml exists.", Alert.AlertType.ERROR);
        }
    }

    public class DashboardController {

        @FXML
        private VBox mainContainer;

        @FXML
        private Label lblTitle;

        @FXML
        public void initialize() {
            // Set background color for the VBox
            mainContainer.setStyle("-fx-background-color: #ffffff; -fx-padding: 20px;");

            // Style label
            lblTitle.setStyle("-fx-font-size: 20px; -fx-text-fill: #333;");
        }
    }
    @FXML
    private void handleViewLogs(ActionEvent event) {
        showAlert("Admin Feature", "View System Logs", "This feature is under development.", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("primary.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper function to show alerts
    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
