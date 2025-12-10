package com.mycompany.javafxapplication1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class ManageUsersController {

    @FXML
    private TableView<User> userTableView;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> passwordColumn;

    private ObservableList<User> userList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        usernameColumn.setCellValueFactory(cellData -> cellData.getValue().usernameProperty());
        passwordColumn.setCellValueFactory(cellData -> cellData.getValue().passwordProperty());
        loadUsers();
    }

    private void loadUsers() {
        userList.clear();
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:comp20081.db");
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Users")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                userList.add(new User(rs.getString("name"), rs.getString("password")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        userTableView.setItems(userList);
    }

    @FXML
    private void handleAddUser(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add User");
        dialog.setHeaderText("Enter a new username:");
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(username -> {
            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:comp20081.db");
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO Users (name, password) VALUES (?, ?)")) {

                stmt.setString(1, username);
                stmt.setString(2, "default123"); // Default password (should be hashed)
                stmt.executeUpdate();
                showAlert("Success", "User Added", "New user added with default password.");
                loadUsers(); // Refresh table
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @FXML
    private void handleEditUser(ActionEvent event) {
        User selectedUser = userTableView.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert("Error", "No User Selected", "Please select a user to edit.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selectedUser.getUsername());
        dialog.setTitle("Edit Username");
        dialog.setHeaderText("Enter a new username:");
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(newUsername -> {
            try (Connection conn = DriverManager.getConnection("jdbc:sqlite:comp20081.db");
                 PreparedStatement stmt = conn.prepareStatement("UPDATE Users SET name = ? WHERE name = ?")) {

                stmt.setString(1, newUsername);
                stmt.setString(2, selectedUser.getUsername());
                stmt.executeUpdate();
                showAlert("Success", "User Updated", "Username has been updated.");
                loadUsers(); // Refresh table
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @FXML
    private void handleRemoveUser(ActionEvent event) {
        User selectedUser = userTableView.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert("Error", "No User Selected", "Please select a user to remove.");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:comp20081.db");
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM Users WHERE name = ?")) {

            stmt.setString(1, selectedUser.getUsername());
            stmt.executeUpdate();
            showAlert("Success", "User Removed", "The user has been removed.");
            loadUsers(); // Refresh table
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Admin.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Admin Dashboard");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
