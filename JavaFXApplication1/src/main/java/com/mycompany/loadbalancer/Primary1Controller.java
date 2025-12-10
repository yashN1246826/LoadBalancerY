package com.mycompany.loadbalancer;

import java.io.BufferedReader;
import javafx.scene.control.Alert;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import javafx.scene.control.ListView;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextArea;

public class Primary1Controller {

    @FXML
    private ListView<String> fileListView;

    private List<File> selectedFiles = new ArrayList<>();
    
    @FXML
    private ChoiceBox<String> schedulingChoiceBox;
    
    @FXML
    private TextField commandInput;
    @FXML
    private TextArea terminalOutput;

    @FXML
    public void handleBrowse() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("Select Files");

    // Allow multiple file selection
    List<File> files = fileChooser.showOpenMultipleDialog(null);

    if (files != null) {
        selectedFiles.clear();  // ✅ Clear previously selected files
        selectedFiles.addAll(files);  // ✅ Store selected files
    }
}

    



    
    @FXML
    private void handleExecuteCommand() {
        String command = commandInput.getText().trim();
        if (command.isEmpty()) {
            terminalOutput.setText("⚠ Please enter a command.");
            return;
        }

        try {
            ProcessBuilder processBuilder;

            // Special handling for nano (Requires terminal emulator)
            if (command.startsWith("nano")) {
                processBuilder = new ProcessBuilder("x-terminal-emulator", "-e", "nano");
            } else {
                processBuilder = new ProcessBuilder("bash", "-c", command);
            }

            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            int exitCode = process.waitFor();
            output.append("\nExit Code: ").append(exitCode);
            terminalOutput.setText(output.toString());

        } catch (Exception e) {
            terminalOutput.setText("❌ Error executing command: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void handleTransfer() {
    if (!selectedFiles.isEmpty()) {
        System.out.println("Transferring files...");

        List<String> sourceFiles = new ArrayList<>();
        List<String> destFiles = new ArrayList<>();

        for (File file : selectedFiles) {
            String sourceFilePath = file.getAbsolutePath();
            String destFilePath = "/home/ntu-user/" + file.getName();
            sourceFiles.add(sourceFilePath);
            destFiles.add(destFilePath);
        }

        // 🔹 Rename the variable to avoid conflict
        String algorithmChoice = schedulingChoiceBox.getValue();

        // ✅ Fix: Check and store healthy containers **only once**
        List<String> healthyContainers = Apple.getHealthyContainers();
        if (healthyContainers.isEmpty()) {
            System.out.println("❌ No healthy containers available. Aborting transfer.");
            return;
        }

        // ✅ Fix: Call `transferFiles()` only once
        Apple.transferFiles(sourceFiles, destFiles, algorithmChoice, healthyContainers);
        System.out.println("✅ File transfer completed using " + algorithmChoice);
        showSuccessMessage();  // Show success only once
    } else {
        System.out.println("⚠ No files selected.");
    }
}


    
    @FXML
    public void initialize() {
        // Add options to ChoiceBox
        schedulingChoiceBox.getItems().addAll(
            "First-Come, First-Served (FCFS)", 
            "Shortest-Job-Next (SJN)", 
            "Round Robin"
        );

        // Set default selection
        schedulingChoiceBox.setValue("Round Robin");
    }

    private void showSuccessMessage() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("File Transfer");
        alert.setHeaderText(null);
        alert.setContentText("File transfer completed successfully!");
        alert.showAndWait(); // Show the alert box
    }
    
    @FXML
    private void handleCheckHealthyContainers() {
    List<String> healthyContainers = Apple.getHealthyContainers();  // Fetch only healthy containers

    if (healthyContainers.isEmpty()) {
        terminalOutput.setText("❌ No healthy containers found!");
    } else {
        StringBuilder message = new StringBuilder("✅ Healthy Containers:\n");
        for (String container : healthyContainers) {
            message.append(container).append("\n");
        }
        terminalOutput.setText(message.toString());
    }
}
    public List<File> getSelectedFiles() {
    return selectedFiles; // Returns selected files list to DashboardController
}



}
