package com.sportsclub;

import com.sportsclub.service.SportsClubManager;
import com.sportsclub.ui.MainWindow;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Main JavaFX application entry point.
 */
public class SportsClubApp extends Application {

    @Override
    public void start(Stage stage) {
        SportsClubManager manager = new SportsClubManager();
        manager.loadSampleData();

        Scene scene = new Scene(new MainWindow(manager), 1050, 680);
        URL css = SportsClubApp.class.getResource("/styles/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Sports Club Management System");
        stage.setMinWidth(920);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
