package com.sportsclub;

import com.sportsclub.service.SampleDataSeeder;
import com.sportsclub.service.SportsClubManager;
import com.sportsclub.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Main JavaFX Application class initializing the Sports Club service layer and UI shell.
 */
public class SportsClubApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        SportsClubManager manager = new SportsClubManager();
        SampleDataSeeder.seed(manager);

        MainView mainView = new MainView(manager);
        Scene scene = new Scene(mainView, 1280, 780);

        URL cssUrl = SportsClubApp.class.getResource("/styles/club-theme.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Sports Club Management System — CSE 331s/339s");
        primaryStage.setMinWidth(1040);
        primaryStage.setMinHeight(680);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
