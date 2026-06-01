package com.toolkit.app;

import com.toolkit.app.util.FontAwesome;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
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
        FontAwesome.load();
        try {
            stage.getIcons().add(createIcon(64, 64));

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1200, 800);

            String savedTheme = System.getProperty("lite-toolkit.theme", "light");
            String cssFile = "dark".equals(savedTheme) ? "/css/style-dark.css" : "/css/style-light.css";
            scene.getStylesheets().add(getClass().getResource(cssFile).toExternalForm());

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

    private WritableImage createIcon(int w, int h) {
        Canvas c = new Canvas(w, h);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setFill(Color.web("#89b4fa"));
        g.fillRoundRect(4, 4, w - 8, h - 8, 16, 16);
        g.setFill(Color.WHITE);
        g.setFont(javafx.scene.text.Font.font("Consolas", javafx.scene.text.FontWeight.BOLD, 28));
        g.fillText("LT", 14, 44);
        return c.snapshot(null, null);
    }
}
