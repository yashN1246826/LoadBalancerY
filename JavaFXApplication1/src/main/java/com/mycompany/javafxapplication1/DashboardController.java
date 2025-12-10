package com.mycompany.javafxapplication1;

import com.mycompany.loadbalancer.Apple;
import com.mycompany.loadbalancer.Primary1Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.geometry.Insets; // ✅ CORRECT IMPORT


import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ArrayList;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import java.awt.Desktop;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TableCell;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class DashboardController {
    
    private Primary1Controller loadBalancerController = new Primary1Controller();

    @FXML
    private Label welcomeLabel;

    private String loggedInUsername; // Store the logged-in user's name
    private String algorithmChoice;
    
    @FXML
    private void handleStartTransfer() {
    // ✅ Get all files from the TableView (includes both browsed & created files)
    if (fileList.isEmpty()) {
        showAlert("Warning", "No Files Available", "No files in the table for transfer.", Alert.AlertType.WARNING);
        return;
    }

    List<String> sourceFiles = new ArrayList<>();
    List<String> destFiles = new ArrayList<>();

    // ✅ Loop through all files in TableView and prepare them for transfer
    for (FileItem fileItem : fileList) {
        String sourceFilePath = "/home/ntu-user/" + fileItem.getFileName();  // Adjust the path if needed
        String destFilePath = "/home/ntu-user/" + fileItem.getFileName(); // Destination

        sourceFiles.add(sourceFilePath);
        destFiles.add(destFilePath);
    }

    // ✅ Retrieve Healthy Containers
    List<String> healthyContainers = Apple.getHealthyContainers();
    if (healthyContainers.isEmpty()) {
        showAlert("Error", "No Healthy Containers", "No available containers to transfer files.", Alert.AlertType.ERROR);
        return;
    }

    // ✅ Call `transferFiles()` from `Apple.java`
    Apple.transferFiles(sourceFiles, destFiles, algorithmChoice, healthyContainers);

    showAlert("Success", "File Transfer Started", 
              "Files are being transferred automatically based on system load.", 
              Alert.AlertType.INFORMATION);
}



    
    @FXML
    private TableView<FileItem> fileTableView;
    @FXML
    private TableColumn<FileItem, String> fileNameColumn;
    @FXML
    private TableColumn<FileItem, String> fileSizeColumn;
    @FXML
    private TableColumn<FileItem, String> fileDateColumn;
    @FXML
    private TableColumn<FileItem, Void> removeColumn;

    private final ObservableList<FileItem> fileList = FXCollections.observableArrayList();

    public static class FileItem {
        private final String fileName;
        private final String fileSize;
        private final String dateModified;

        public FileItem(String fileName, String fileSize, String dateModified) {
            this.fileName = fileName;
            this.fileSize = fileSize;
            this.dateModified = dateModified;
        }

        public String getFileName() { return fileName; }
        public String getFileSize() { return fileSize; }
        public String getDateModified() { return dateModified; }
    }

    // ✅ Updated handleBrowseFiles() to update TableView
    @FXML
    private void handleBrowseFiles() {
        // Call load balancer controller's browse method
        loadBalancerController.handleBrowse();

        // Retrieve selected files
        List<File> selectedFiles = loadBalancerController.getSelectedFiles();

        if (selectedFiles != null && !selectedFiles.isEmpty()) {
            fileList.clear(); // Clear previous file data

            for (File file : selectedFiles) {
                String fileName = file.getName();
                String fileSize = String.format("%.2f KB", file.length() / 1024.0);
                String lastModified = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(file.lastModified());

                fileList.add(new FileItem(fileName, fileSize, lastModified));
            }

            fileTableView.setItems(fileList); // Ensure TableView updates
            fileTableView.refresh(); // Refresh TableView with new files
        }
    }

    // Method to initialize the dashboard with user info
    public void initializeDashboard(String username) {
        loggedInUsername = username;
        welcomeLabel.setText("Welcome, " + username + "!");

        // Ensure TableView columns are correctly set up
        fileNameColumn.setCellValueFactory(new PropertyValueFactory<>("fileName"));
        fileSizeColumn.setCellValueFactory(new PropertyValueFactory<>("fileSize"));
        fileDateColumn.setCellValueFactory(new PropertyValueFactory<>("dateModified"));

        fileTableView.setItems(fileList);
        setupRemoveColumn();
        
    }
    private void setupRemoveColumn() {
    removeColumn.setCellFactory(param -> new TableCell<>() {
        private final Button removeButton = new Button("-");

        {
            // Style the button (Red color)
            removeButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold;");

            // Set action to remove the selected file from the table
            removeButton.setOnAction(event -> {
                FileItem fileItem = getTableView().getItems().get(getIndex());
                fileList.remove(fileItem); // Remove file from table
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            if (empty) {
                setGraphic(null); // Hide button for empty rows
            } else {
                setGraphic(removeButton); // Show button in populated rows
            }
        }
    });
}
        private void storeFileDetails(File file, String uploader) {
    try (Connection conn = DriverManager.getConnection("jdbc:sqlite:your_database.db");
         PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO files (filename, path, uploader) VALUES (?, ?, ?)",
                 PreparedStatement.RETURN_GENERATED_KEYS)) {

        stmt.setString(1, file.getName());
        stmt.setString(2, file.getAbsolutePath());
        stmt.setString(3, uploader);
        stmt.executeUpdate();

        // Get file ID (Primary Key)
        ResultSet generatedKeys = stmt.getGeneratedKeys();
        if (generatedKeys.next()) {
            int fileId = generatedKeys.getInt(1);

            // Grant full access to the uploader
            try (PreparedStatement aclStmt = conn.prepareStatement(
                    "INSERT INTO file_permissions (file_id, owner, permitted_user, access_level) VALUES (?, ?, ?, ?)")) {
                aclStmt.setInt(1, fileId);
                aclStmt.setString(2, uploader);
                aclStmt.setString(3, uploader); // Owner automatically gets full access
                aclStmt.setString(4, "write");
                aclStmt.executeUpdate();
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

        private boolean checkUserAccess(String username, String fileName, String requiredAccess) {
    try (Connection conn = DriverManager.getConnection("jdbc:sqlite:your_database.db");
         PreparedStatement stmt = conn.prepareStatement(
                 "SELECT access_level FROM file_permissions WHERE permitted_user = ? AND file_id = ?")) {

        stmt.setString(1, username);
        stmt.setInt(2, getFileId(fileName));

        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            String accessLevel = rs.getString("access_level");
            return accessLevel.equals("write") || (requiredAccess.equals("read") && accessLevel.equals("read"));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
}


    

    private String hashAccessCode(String accessCode) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(accessCode.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
    @FXML
    private void handleSetPermissions() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Select a File to Set Permissions");
    File selectedFile = fileChooser.showOpenDialog(null);

    if (selectedFile != null) {
        TextInputDialog userDialog = new TextInputDialog();
        userDialog.setTitle("Set Permissions");
        userDialog.setHeaderText("Enter the username to share the file with:");
        Optional<String> usernameResult = userDialog.showAndWait();

        if (usernameResult.isPresent()) {
            String permittedUser = usernameResult.get().trim();

            ChoiceDialog<String> accessDialog = new ChoiceDialog<>("read", "write");
            accessDialog.setTitle("Set Access Level");
            accessDialog.setHeaderText("Choose access level:");
            Optional<String> accessLevelResult = accessDialog.showAndWait();

            if (accessLevelResult.isPresent()) {
                String accessLevel = accessLevelResult.get();

                // Store the permission in the database
                try (Connection conn = DriverManager.getConnection("jdbc:sqlite:comp20081.db");
                     PreparedStatement stmt = conn.prepareStatement(
                             "INSERT INTO file_permissions (file_id, owner, permitted_user, access_level) VALUES (?, ?, ?, ?)")) {

                    stmt.setInt(1, getFileId(selectedFile.getName())); // Get file ID
                    stmt.setString(2, loggedInUsername);
                    stmt.setString(3, permittedUser);
                    stmt.setString(4, accessLevel);
                    stmt.executeUpdate();

                    showAlert("Success", "Permission Set", "User " + permittedUser + " now has " + accessLevel + " access.", Alert.AlertType.INFORMATION);
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert("Error", "Database Error", "Could not set permissions.", Alert.AlertType.ERROR);
                }
            }
        }
    }
}
    
    private int getFileId(String fileName) {
    int fileId = -1; // Default to -1 if file not found

    try (Connection conn = DriverManager.getConnection("jdbc:sqlite:your_database.db");
         PreparedStatement stmt = conn.prepareStatement("SELECT id FROM files WHERE filename = ?")) {

        stmt.setString(1, fileName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            fileId = rs.getInt("id"); // Retrieve the file ID from database
        }

    } catch (SQLException e) {
        e.printStackTrace();
        showAlert("Error", "Database Error", "Could not fetch file ID.", Alert.AlertType.ERROR);
    }

    return fileId;
}


    @FXML
    private void handleOpenFile() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Select a File to Open");
    File selectedFile = fileChooser.showOpenDialog(null);

    if (selectedFile == null) {
        showAlert("Warning", "No File Selected", "Please select a file to open.", Alert.AlertType.WARNING);
        return;
    }

    if (!checkUserAccess(loggedInUsername, selectedFile.getName(), "read")) {
        showAlert("Error", "Access Denied", "You do not have permission to open this file.", Alert.AlertType.ERROR);
        return;
    }

    // Proceed with opening the file...
}

    
    @FXML
    private void handleCreateFile() {
    TextInputDialog fileNameDialog = new TextInputDialog();
    fileNameDialog.setTitle("Create New File");
    fileNameDialog.setHeaderText("Enter a name for the new file:");
    fileNameDialog.setContentText("File Name:");

    Optional<String> fileNameResult = fileNameDialog.showAndWait();

    if (fileNameResult.isPresent() && !fileNameResult.get().trim().isEmpty()) {
        String fileName = fileNameResult.get().trim();

        // Ensure the file has .txt extension
        if (!fileName.endsWith(".txt")) {
            fileName += ".txt";
        }

        // ✅ Open Notepad-style editor window instead of TextInputDialog
        openTextEditor(fileName);
    } else {
        showAlert("Warning", "No File Name", "Please enter a valid file name.", Alert.AlertType.WARNING);
    }
}

    private void openTextEditor(String fileName) {
    Stage editorStage = new Stage();
    editorStage.setTitle("Edit File: " + fileName);

    VBox root = new VBox(10);
    root.setPadding(new Insets(10,10,10,10));

    TextArea textArea = new TextArea();
    textArea.setPromptText("Enter your file content here...");
    textArea.setWrapText(true);
    textArea.setPrefSize(600, 400);

    Button saveButton = new Button("Save File");
    saveButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px;");
    
    saveButton.setOnAction(e -> {
        saveFile(fileName, textArea.getText());
        editorStage.close(); // Close the editor after saving
    });

    root.getChildren().addAll(textArea, saveButton);

    Scene scene = new Scene(root, 650, 450);
    editorStage.setScene(scene);
    editorStage.showAndWait();
}

    private void saveFile(String fileName, String fileContent) {
    try {
        File directory = new File("/home/ntu-user/");  // ✅ Use absolute path
        if (!directory.exists()) {
            directory.mkdirs(); // ✅ Create directory if it doesn't exist
        }

        File newFile = new File(directory, fileName);
        Files.write(newFile.toPath(), fileContent.getBytes());

        showAlert("Success", "File Saved", "Your file has been saved successfully.", Alert.AlertType.INFORMATION);

        // ✅ Update TableView with the new file
        String fileSize = String.format("%.2f KB", newFile.length() / 1024.0);
        String lastModified = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(newFile.lastModified());

        fileList.add(new FileItem(fileName, fileSize, lastModified));
        fileTableView.setItems(fileList);
        fileTableView.refresh();

    } catch (IOException e) {
        e.printStackTrace();
        showAlert("Error", "File Save Failed", "Could not save the file.", Alert.AlertType.ERROR);
    }
}




    // Other file management methods (Add, Open, Delete, Read, Encrypt, Rename) remain unchanged...

    @FXML
    private void handleLogout(ActionEvent event) {
        clearSession(); // Clear the session file

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("primary.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 640, 480);
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Login");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
private void handleEditFile() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Select a File to Edit");
    File selectedFile = fileChooser.showOpenDialog(null);

    if (selectedFile != null) {
        // Create a pop-up window for editing file name and content
        Stage editStage = new Stage();
        editStage.setTitle("Edit File: " + selectedFile.getName());

        VBox root = new VBox(10);
        root.setPadding(new Insets(15, 15, 15, 15));

        // File Name Editing
        Label nameLabel = new Label("Edit File Name:");
        TextField fileNameField = new TextField(selectedFile.getName());

        // Checkbox to keep file name unchanged
        CheckBox keepNameCheckBox = new CheckBox("Keep original name");
        keepNameCheckBox.setSelected(false); // Default: unchecked

        // Text Area for file content
        Label contentLabel = new Label("Edit File Content:");
        TextArea textArea = new TextArea();
        textArea.setWrapText(true);
        textArea.setPrefSize(600, 400);

        // Read the existing file content
        try {
            String content = Files.readString(selectedFile.toPath());
            textArea.setText(content);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "File Read Error", "Could not read the file content.", Alert.AlertType.ERROR);
            return;
        }

        // Disable file name editing when the checkbox is selected
        keepNameCheckBox.setOnAction(e -> fileNameField.setDisable(keepNameCheckBox.isSelected()));

        // Declare and initialize save button BEFORE setting the action
        Button saveButton = new Button("Save Changes");
        saveButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px;");
    
    // Now set its action
        saveButton.setOnAction(e -> {
        String newFileName = keepNameCheckBox.isSelected() ? selectedFile.getName() : fileNameField.getText().trim();

    if (!newFileName.endsWith(".txt")) {
        newFileName += ".txt"; // Ensure .txt extension
    }

    File newFile = new File(selectedFile.getParent(), newFileName);

    try {
        // Save new content to the edited file
        Files.write(newFile.toPath(), textArea.getText().getBytes());

        // If the name changed, delete the old file
        if (!keepNameCheckBox.isSelected() && !selectedFile.getName().equals(newFileName)) {
            selectedFile.delete();
        }

        showAlert("Success", "File Updated", "File has been successfully updated.", Alert.AlertType.INFORMATION);

        // ✅ Update ONLY the edited file in the TableView
        updateSingleFileInTable(newFile);

        editStage.close(); // Close the editor
    } catch (IOException ex) {
        ex.printStackTrace();
        showAlert("Error", "File Save Error", "Could not save the edited file.", Alert.AlertType.ERROR);
    }
});


        // Layout
        root.getChildren().addAll(nameLabel, fileNameField, keepNameCheckBox, contentLabel, textArea, saveButton);

        Scene scene = new Scene(root, 650, 500);
        editStage.setScene(scene);
        editStage.showAndWait();
    } else {
        showAlert("Warning", "No File Selected", "Please select a file to edit.", Alert.AlertType.WARNING);
    }
}

    private void updateSingleFileInTable(File updatedFile) {
    String fileName = updatedFile.getName();
    String fileSize = String.format("%.2f KB", updatedFile.length() / 1024.0);
    String lastModified = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(updatedFile.lastModified());

    // Find the existing file in the TableView
    for (FileItem item : fileList) {
        if (item.getFileName().equals(fileName)) {
            // Update the existing file entry
            fileList.remove(item);
            break; // Stop after finding the match
        }
    }

    // Add updated file details
    fileList.add(new FileItem(fileName, fileSize, lastModified));
    fileTableView.refresh();
}


    private void updateFileList() {
    fileList.clear(); // Clear old data

    File directory = new File(System.getProperty("user.home") + "/Documents/MyFiles/");
    if (directory.exists()) {
        File[] files = directory.listFiles((dir, name) -> name.endsWith(".txt"));
        if (files != null) {
            for (File file : files) {
                String fileSize = String.format("%.2f KB", file.length() / 1024.0);
                String lastModified = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(file.lastModified());

                fileList.add(new FileItem(file.getName(), fileSize, lastModified));
            }
        }
    }
    fileTableView.setItems(fileList);
    fileTableView.refresh();
}


    @FXML
    private void handleManageAccount(ActionEvent event) {
        if (loggedInUsername == null) {
            showAlert("Error", "No User Logged In", "Cannot update account information.", Alert.AlertType.ERROR);
            return;
        }

        // Prompt user for new username
        TextInputDialog usernameDialog = new TextInputDialog(loggedInUsername);
        usernameDialog.setTitle("Manage Account");
        usernameDialog.setHeaderText("Update Account");
        usernameDialog.setContentText("Enter new username:");

        Optional<String> newUsername = usernameDialog.showAndWait();

        if (newUsername.isPresent() && !newUsername.get().trim().isEmpty()) {
            // Prompt user for new password
            TextInputDialog passwordDialog = new TextInputDialog();
            passwordDialog.setTitle("Manage Account");
            passwordDialog.setHeaderText("Update Account");
            passwordDialog.setContentText("Enter new password:");

            Optional<String> newPassword = passwordDialog.showAndWait();

            if (newPassword.isPresent() && !newPassword.get().trim().isEmpty()) {
                try {
                    DB myDb = new DB();
                    boolean success = myDb.updateUserCredentials(loggedInUsername, newUsername.get(), newPassword.get());

                    if (success) {
                        loggedInUsername = newUsername.get(); // Update UI
                        welcomeLabel.setText("Welcome, " + newUsername.get() + "!");
                        showAlert("Success", "Account Updated", "Your account details have been updated.", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Error", "Update Failed", "Username might be taken. Try another one.", Alert.AlertType.ERROR);
                    }
                } catch (ClassNotFoundException | InvalidKeySpecException e) {
                    e.printStackTrace();
                    showAlert("Error", "Update Failed", "An error occurred while updating your account.", Alert.AlertType.ERROR);
                }
            }
        }
    }

    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void clearSession() {
        File file = new File("session.txt");
        if (file.exists()) {
            file.delete();
        }
    }
}
