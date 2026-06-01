package com.toolkit.app.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;

public class SettingsController {

    @FXML private Button lightBtn;
    @FXML private Button darkBtn;
    @FXML private HBox colorBox;
    @FXML private StackPane root;
    @FXML private Slider fontSizeSlider;
    @FXML private Label fontSizeLabel;

    private String selectedColor;
    private int fontSize;
    private Runnable onThemeChanged;
    private final List<String> presetColors = Arrays.asList(
            "#1a73e8", "#e53935", "#43a047", "#fb8c00",
            "#8e24aa", "#00acc1", "#f4511e", "#5c6bc0"
    );

    @FXML
    public void initialize() {
        selectedColor = System.getProperty("lite-toolkit.accent", "#1a73e8");
        fontSize = Integer.parseInt(System.getProperty("lite-toolkit.fontsize", "14"));
        boolean isDark = "dark".equals(System.getProperty("lite-toolkit.theme", "light"));
        updateThemeButtons(isDark);
        buildColorButtons();

        fontSizeSlider.setValue(fontSize);
        fontSizeLabel.setText(fontSize + "px");
        fontSizeSlider.valueProperty().addListener((obs, old, val) -> {
            fontSize = val.intValue();
            fontSizeLabel.setText(fontSize + "px");
            System.setProperty("lite-toolkit.fontsize", String.valueOf(fontSize));
            if (onThemeChanged != null) onThemeChanged.run();
        });
    }

    private void buildColorButtons() {
        colorBox.getChildren().clear();

        for (String c : presetColors) {
            Button btn = new Button();
            btn.setStyle(makeCircle(c, c.equals(selectedColor)));
            btn.setOnAction(e -> selectColor(c));
            colorBox.getChildren().add(btn);
        }

        Circle dot = new Circle(14, Color.web(selectedColor));
        dot.setStroke(Color.web("#aaaaaa"));
        dot.setStrokeWidth(2);

        Button customBtn = new Button();
        customBtn.setGraphic(dot);
        customBtn.setStyle(
            "-fx-background-color: transparent; -fx-background-radius: 50; " +
            "-fx-min-width: 36; -fx-min-height: 36; -fx-max-width: 36; -fx-max-height: 36; " +
            "-fx-cursor: hand; -fx-border-color: #aaa; -fx-border-width: 2; -fx-border-radius: 50; " +
            "-fx-border-style: dashed;"
        );
        customBtn.setOnAction(e -> showColorPicker());
        colorBox.getChildren().add(customBtn);
    }

    private void showColorPicker() {
        ColorPicker picker = new ColorPicker(Color.web(selectedColor));
        picker.setPrefWidth(200);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("自定义颜色");
        dialog.initOwner(root.getScene().getWindow());
        dialog.initModality(Modality.APPLICATION_MODAL);

        DialogPane pane = new DialogPane();
        pane.setContent(picker);
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setDialogPane(pane);

        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                Color color = picker.getValue();
                selectColor(String.format("#%02x%02x%02x",
                        (int)(color.getRed()*255), (int)(color.getGreen()*255), (int)(color.getBlue()*255)));
            }
        });
    }

    private void selectColor(String c) {
        selectedColor = c;
        System.setProperty("lite-toolkit.accent", c);
        buildColorButtons();
        if (onThemeChanged != null) onThemeChanged.run();
    }

    private String makeCircle(String color, boolean selected) {
        if (selected) {
            return "-fx-background-color: " + color + "; -fx-background-radius: 50; " +
                   "-fx-min-width: 36; -fx-min-height: 36; -fx-max-width: 36; -fx-max-height: 36; " +
                   "-fx-cursor: hand; -fx-border-color: white; -fx-border-width: 3; " +
                   "-fx-border-radius: 50; -fx-effect: dropshadow(three-pass-box, " + color + ", 8, 0, 0, 0);";
        }
        return "-fx-background-color: " + color + "; -fx-background-radius: 50; " +
               "-fx-min-width: 36; -fx-min-height: 36; -fx-max-width: 36; -fx-max-height: 36; " +
               "-fx-cursor: hand; -fx-opacity: 0.45;";
    }

    @FXML
    public void onLightTheme() {
        System.setProperty("lite-toolkit.theme", "light");
        updateThemeButtons(false);
        if (onThemeChanged != null) onThemeChanged.run();
    }

    @FXML
    public void onDarkTheme() {
        System.setProperty("lite-toolkit.theme", "dark");
        updateThemeButtons(true);
        if (onThemeChanged != null) onThemeChanged.run();
    }

    private void updateThemeButtons(boolean isDark) {
        lightBtn.setStyle(isDark ?
            "-fx-background-radius: 6; -fx-padding: 6 16; -fx-cursor: hand;" :
            "-fx-background-color: #1a73e8; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 16; -fx-cursor: hand;");
        darkBtn.setStyle(isDark ?
            "-fx-background-color: #89b4fa; -fx-text-fill: #1e1e2e; -fx-background-radius: 6; -fx-padding: 6 16; -fx-cursor: hand;" :
            "-fx-background-radius: 6; -fx-padding: 6 16; -fx-cursor: hand;");
    }

    @FXML
    public void onClose() {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.close();
    }

    public void setOnThemeChanged(Runnable callback) {
        this.onThemeChanged = callback;
    }
}