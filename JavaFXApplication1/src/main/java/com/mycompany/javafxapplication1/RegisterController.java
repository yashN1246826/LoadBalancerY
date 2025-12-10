/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.javafxapplication1;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * FXML Controller class
 *
 * @author ntu-user
 */
public class RegisterController {

    /**
     * Initializes the controller class.
     */
    @FXML
    private Button registerBtn;

    @FXML
    private Button backLoginBtn;

    @FXML
    private PasswordField passPasswordField;

    @FXML
    private PasswordField rePassPasswordField;

    @FXML
    private TextField userTextField;
    
    @FXML
    private Text fileText;
    
    @FXML
    private Button selectBtn;
    
    @FXML
    private void selectBtnHandler(ActionEvent event) throws IOException {
        Stage primaryStage = (Stage) selectBtn.getScene().getWindow();
        primaryStage.setTitle("Select a File");

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Resource File");
        File selectedFile = fileChooser.showOpenDialog(primaryStage);
        
        if(selectedFile!=null){
            fileText.setText((String)selectedFile.getCanonicalPath());
        }
        
    }

    private void dialogue(String headerMsg, String contentMsg) {
        Stage secondaryStage = new Stage();
        Group root = new Group();
        Scene scene = new Scene(root, 300, 300, Color.DARKGRAY);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation Dialog");
        alert.setHeaderText(headerMsg);
        alert.setContentText(contentMsg);
        Optional<ButtonType> result = alert.showAndWait();
    }

    @FXML
    private void registerBtnHandler(ActionEvent event) {
    Stage primaryStage = (Stage) registerBtn.getScene().getWindow(); // ✅ Get the current window

    try {
        DB myObj = new DB();
        String username = userTextField.getText().trim();
        String password = passPasswordField.getText().trim();
        String rePassword = rePassPasswordField.getText().trim();

        // ✅ Basic Validation
        if (username.isEmpty() || password.isEmpty() || rePassword.isEmpty()) {
            showAlert("Registration Error", "Missing Information", "Please fill in all fields.", Alert.AlertType.ERROR);
            return;
        }

        if (!password.equals(rePassword)) {
            showAlert("Registration Error", "Password Mismatch", "The passwords do not match. Please try again.", Alert.AlertType.ERROR);
            return;
        }

        if (myObj.isUsernameTaken(username)) {
            showAlert("Registration Error", "Username Already Taken", "The username '" + username + "' is already in use. Please choose another username.", Alert.AlertType.ERROR);
            return;
        }

        // ✅ Register user
        myObj.addDataToDB(username, password);

        // ✅ Confirmation Dialog
        showAlert("Registration Successful", "User Registered", "Your account has been created successfully.", Alert.AlertType.INFORMATION);

        // ✅ Load the login page (primary.fxml)
        FXMLLoader loader = new FXMLLoader(getClass().getResource("primary.fxml"));
        Parent root = loader.load();

        // ✅ Get the correct controller
        PrimaryController controller = loader.getController(); // ✅ Use PrimaryController

        Scene scene = new Scene(root, 640, 480);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Login");
        primaryStage.show();

    } catch (Exception e) {
        e.printStackTrace();
    }
}

// ✅ Utility Method to Show Alerts
private void showAlert(String title, String header, String content, Alert.AlertType type) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(header);
    alert.setContentText(content);
    alert.showAndWait();
}



    @FXML
private void backLoginBtnHandler(ActionEvent event) {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("primary.fxml"));
        Parent root = loader.load();

        // ✅ Get the current stage (login window) and switch the scene
        Stage stage = (Stage) backLoginBtn.getScene().getWindow();
        stage.setScene(new Scene(root, 640, 480));
        stage.setTitle("Login");
        stage.show();
        
    } catch (IOException e) {
        e.printStackTrace();
    }
}

}
