package com.mycompany.loadbalancer;

import com.jcraft.jsch.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Scanner;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.TimeUnit;
import java.util.Random;


public class Apple extends Application {

    private static final String SOURCE_HOST = "ntu-vm-comp20081";
    private static final String DEST_HOST = "ntu-load-balancer";
    private static final String USERNAME = "ntu-user";
    private static final String PASSWORD = "ntu-user";
    private static final int REMOTE_PORT = 22;
    private static final int SESSION_TIMEOUT = 10000;
    private static final int CHANNEL_TIMEOUT = 5000;
    private static final String[] DEST_CONTAINERS = {
    "comp20081-files-container1", "comp20081-files-container2", "comp20081-files-container3",
    "comp20081-files-container4", "comp20081-files-container5", "comp20081-files-container6",
    "comp20081-files-container7", "comp20081-files-container8"
};
    // File Locking Mechanism

    /**
     *
     */
public static final java.util.Map<String, ReentrantLock> fileLocks = new java.util.concurrent.ConcurrentHashMap<>();

public static ReentrantLock getFileLock(String filePath) {
    return fileLocks.computeIfAbsent(filePath, k -> new ReentrantLock());
}



    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("primary1.fxml"));
            primaryStage.setScene(new Scene(loader.load()));
            primaryStage.setTitle("File Transfer");
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    

   



public static void transferFiles(List<String> sourceFiles, List<String> destFiles, String algorithmChoice, List<String> healthyContainers) {
    if (healthyContainers.isEmpty()) {
        System.out.println("\u274c No healthy containers available. Aborting transfer.");
        return;
    }

    List<String> sortedSourceFiles = new ArrayList<>(sourceFiles);
    List<String> sortedDestFiles = new ArrayList<>(destFiles);

    // ✅ Step 1: Determine which scheduling algorithm to use (Automated Selection)
    String selectedAlgorithm;
    if (sourceFiles.size() > 5) {
        selectedAlgorithm = "First-Come, First-Served (FCFS)"; // FIFO
    } else {
        selectedAlgorithm = "Shortest-Job-Next (SJN)"; // SJF
    }

    System.out.println("🚀 Selected Algorithm: " + selectedAlgorithm);

    // ✅ Step 2: Apply the Selected Algorithm
    switch (selectedAlgorithm) {
        case "First-Come, First-Served (FCFS)":
            break; // No sorting needed
        case "Shortest-Job-Next (SJN)":
            sortByFileSize(sortedSourceFiles, sortedDestFiles);
            break;
        default:
            System.out.println("Invalid scheduling algorithm selected. Proceeding with FCFS.");
            break;
    }

    // ✅ Step 3: Always Use Round Robin After Initial Sorting
    sortedSourceFiles = roundRobinOrdering(sortedSourceFiles);
    sortedDestFiles = roundRobinOrdering(sortedDestFiles);

    JSch jsch = new JSch();
    Random random = new Random();
    int totalFiles = sortedSourceFiles.size();
    double trafficCoefficient;

    if (totalFiles < 5) {
        trafficCoefficient = 0.8; // Low Traffic
    } else if (totalFiles <= 10) {
        trafficCoefficient = 1.2; // Medium Traffic
    } else {
        trafficCoefficient = 1.8; // High Traffic
    }

    System.out.println("🌍 Current Traffic Level: " + (totalFiles < 5 ? "LOW" : totalFiles <= 10 ? "MEDIUM" : "HIGH"));
    System.out.println("🚦 Applying Coefficient: " + trafficCoefficient);

    Session sourceSession = null;
    ChannelSftp sourceSftp = null;
    Session loadBalancerSession = null;
    ChannelSftp loadBalancerSftp = null;

    try {
        sourceSession = connectToHost(jsch, "ntu-vm-comp20081");
        sourceSftp = (ChannelSftp) sourceSession.openChannel("sftp");
        sourceSftp.connect(CHANNEL_TIMEOUT);

        loadBalancerSession = connectToHost(jsch, "ntu-load-balancer");
        loadBalancerSftp = (ChannelSftp) loadBalancerSession.openChannel("sftp");
        loadBalancerSftp.connect(CHANNEL_TIMEOUT);

        for (int i = 0; i < sortedSourceFiles.size(); i++) {
            if (healthyContainers.isEmpty()) {
                System.out.println("\u274c No healthy servers available. Stopping transfer.");
                break;
            }

            String sourceFile = sortedSourceFiles.get(i);
            ReentrantLock lock = getFileLock(sourceFile);
            if (lock.tryLock()) {
                try {
                    // ✅ Apply Artificial Delay with Traffic Coefficient
                    int baseDelay = 5 + random.nextInt(6); // 5-10 sec
                    int adjustedDelay = (int) (baseDelay * trafficCoefficient); // Adjusted delay
                    System.out.println("\u23f3 Simulating network delay: " + adjustedDelay + " seconds...");
                    TimeUnit.SECONDS.sleep(adjustedDelay); // Pause execution

                    String tempFile = "tempfile_" + i + ".txt";
                    String loadBalancerPath = "/home/ntu-user/" + new File(sourceFile).getName();

                    System.out.println("\uD83D\uDC45 Locking and Downloading: " + sourceFile);
                    sourceSftp.get(sourceFile, tempFile);
                    System.out.println("\u2705 Download complete.");

                    System.out.println("\uD83D\uDCE4 Uploading to Load Balancer: " + loadBalancerPath);
                    loadBalancerSftp.put(tempFile, loadBalancerPath);
                    System.out.println("\u2705 Transferred to Load Balancer");

                    int containerIndex = i % healthyContainers.size(); // Use only healthy servers
                    String selectedContainer = healthyContainers.get(containerIndex);
                    Session containerSession = connectToHost(jsch, selectedContainer);
                    ChannelSftp containerSftp = (ChannelSftp) containerSession.openChannel("sftp");
                    containerSftp.connect(CHANNEL_TIMEOUT);
                    String destFile = "/home/ntu-user/" + new File(sourceFile).getName();

                    System.out.println("\uD83D\uDC45 Downloading from Load Balancer");
                    loadBalancerSftp.get(loadBalancerPath, tempFile);

                    System.out.println("\uD83D\uDCE4 Uploading to Final Destination: " + selectedContainer);
                    containerSftp.put(tempFile, destFile);
                    System.out.println("\u2705 Transferred to " + selectedContainer);
                    containerSftp.disconnect();
                    containerSession.disconnect();
                } finally {
                    lock.unlock();
                }
            } else {
                System.out.println("\u274c File is currently locked, skipping: " + sourceFile);
            }
        }
    } catch (JSchException | SftpException | InterruptedException e) {
        e.printStackTrace();
    } finally {
        if (sourceSftp != null) sourceSftp.disconnect();
        if (sourceSession != null) sourceSession.disconnect();
        if (loadBalancerSftp != null) loadBalancerSftp.disconnect();
        if (loadBalancerSession != null) loadBalancerSession.disconnect();
    }
}





    public static List<String> getHealthyContainers() {
    List<String> healthyContainers = new ArrayList<>();

    for (String container : DEST_CONTAINERS) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("ping", "-c", "1", container);
            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("✅ " + container + " is Healthy");
                healthyContainers.add(container);
            } else {
                System.out.println("❌ " + container + " is Unreachable");
            }

        } catch (Exception e) {
            System.err.println("❌ Error checking container " + container + ": " + e.getMessage());
        }
    }

    return healthyContainers;  // Return only healthy containers
}

    

   
    private static void sortByFileSize(List<String> sourceFiles, List<String> destFiles) {
    List<File> files = new ArrayList<>();
    for (String filePath : sourceFiles) {
        files.add(new File(filePath));
    }

    // Sort files by size (ascending order)
    files.sort(Comparator.comparingLong(File::length));

    List<String> sortedSources = new ArrayList<>();
    List<String> sortedDestinations = new ArrayList<>();

    for (File file : files) {
        int index = sourceFiles.indexOf(file.getAbsolutePath());
        sortedSources.add(sourceFiles.get(index));

        // Assign file to a container based on index
        int containerIndex = sortedSources.size() % DEST_CONTAINERS.length;
        sortedDestinations.add("/home/ntu-user/" + DEST_CONTAINERS[containerIndex] + "/" + file.getName());
    }

    sourceFiles.clear();
    sourceFiles.addAll(sortedSources);

    destFiles.clear();
    destFiles.addAll(sortedDestinations);
}

    private static List<String> roundRobinOrdering(List<String> fileList) {
    List<String> reorderedList = new ArrayList<>(fileList);
    int numContainers = DEST_CONTAINERS.length;

    for (int i = 0; i < fileList.size(); i++) {
        reorderedList.set(i, fileList.get(i % numContainers)); // Distribute evenly
    }

    return reorderedList;
}

    




    private static Session connectToHost(JSch jsch, String host) throws JSchException {
        Session session = jsch.getSession(USERNAME, host, REMOTE_PORT);
        java.util.Properties config = new java.util.Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);
        session.setPassword(PASSWORD);
        session.connect(SESSION_TIMEOUT);
        return session;
    }
    
}
