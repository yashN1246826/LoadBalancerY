package com.mycompany.javafxapplication1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JavaFX App
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        Stage secondaryStage = new Stage();
        DB myObj = new DB();
        myObj.log("-------- Simple Tutorial on how to make JDBC connection to SQLite DB ------------");
        
        myObj.log("\n---------- Create table ----------");
        try {
            myObj.createTable(myObj.getTableName());
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(App.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        String loggedUser = getStoredSession(); // Check for an existing session
        FXMLLoader loader;
        if (loggedUser != null) {
            loader = new FXMLLoader(getClass().getResource("dashboard.fxml"));
        } else {
            loader = new FXMLLoader(getClass().getResource("primary.fxml"));
        }
        
        Parent root = loader.load();
        
        if (loggedUser != null) {
            DashboardController controller = loader.getController();
            controller.initializeDashboard(loggedUser);
        }
        
        Scene scene = new Scene(root, 640, 480);
        secondaryStage.setScene(scene);
        secondaryStage.setTitle(loggedUser != null ? "Dashboard" : "Primary View");
        secondaryStage.show();
    }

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

    public static void main(String[] args) {
        launch();
    }
}
