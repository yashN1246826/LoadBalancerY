package com.mycompany.javafxapplication1;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.Node;

public class AdminSignInController {

    @FXML
    private TextField adminKeyField;

    private final String ADMIN_KEY = "Nottingham123"; // Change as needed

    @FXML
    private void handleAdminSignIn(ActionEvent event) {
        String enteredKey = adminKeyField.getText().trim();

        if (enteredKey.equals(ADMIN_KEY)) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/javafxapplication1/Admin.fxml"));
                Parent root = loader.load();
                Scene scene = new Scene(root, 640, 480);
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("Admin Dashboard");
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Admin Key");
            alert.setHeaderText("Access Denied");
            alert.setContentText("The admin key is incorrect. Please try again.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleGoBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("primary.fxml")); // Adjust path if needed
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("User Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExit(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
