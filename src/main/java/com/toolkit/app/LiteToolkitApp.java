package com.toolkit.app;

import com.toolkit.app.util.AppIcon;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LiteToolkitApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(LiteToolkitApp.class);

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            log.error("Uncaught", e);
            e.printStackTrace();
        });
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        try {
            stage.getIcons().addAll(AppIcon.getIcons());

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1200, 800);

            stage.setTitle("Lite Toolkit");
            stage.setScene(scene);
            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.show();
            log.info("Started");
        } catch (Exception e) {
            log.error("Start failed", e);
        }
    }
}
