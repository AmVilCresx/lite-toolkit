package com.toolkit.app.controller;

import com.toolkit.app.util.UserPreferences;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.DirectoryChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class SettingsController {

    @FXML private Button lightBtn;
    @FXML private Button darkBtn;
    @FXML private HBox colorBox;
    @FXML private StackPane root;
    @FXML private Slider fontSizeSlider;
    @FXML private Label fontSizeLabel;
    @FXML private TextField configDirField;

    private String selectedColor;
    private int fontSize;
    private Runnable onThemeChanged;
    private final List<String> presetColors = Arrays.asList(
            "#1a73e8", "#e53935", "#43a047", "#fb8c00",
            "#8e24aa", "#00acc1", "#f4511e", "#5c6bc0"
    );

    @FXML
    public void initialize() {
        selectedColor = UserPreferences.get(UserPreferences.KEY_ACCENT, "#1a73e8");
        fontSize = Integer.parseInt(UserPreferences.get(UserPreferences.KEY_FONT_SIZE, "14"));
        boolean isDark = "dark".equals(UserPreferences.get(UserPreferences.KEY_THEME, "light"));
        updateThemeButtons(isDark);
        buildColorButtons();

        fontSizeSlider.setValue(fontSize);
        fontSizeLabel.setText(fontSize + "px");
        fontSizeSlider.valueProperty().addListener((obs, old, val) -> {
            fontSize = val.intValue();
            fontSizeLabel.setText(fontSize + "px");
            UserPreferences.put(UserPreferences.KEY_FONT_SIZE, String.valueOf(fontSize));
            if (onThemeChanged != null) onThemeChanged.run();
        });

        configDirField.setText(UserPreferences.getConfigDirString());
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
        UserPreferences.put(UserPreferences.KEY_ACCENT, c);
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
        UserPreferences.put(UserPreferences.KEY_THEME, "light");
        updateThemeButtons(false);
        if (onThemeChanged != null) onThemeChanged.run();
    }

    @FXML
    public void onDarkTheme() {
        UserPreferences.put(UserPreferences.KEY_THEME, "dark");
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
    public void onBrowseConfigDir() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("选择配置目录");
        File current = new File(configDirField.getText());
        if (current.exists() || current.getParentFile() != null) {
            File seed = current.exists() ? current : current.getParentFile();
            if (seed != null) chooser.setInitialDirectory(seed);
        }
        File picked = chooser.showDialog(root.getScene().getWindow());
        if (picked != null) {
            configDirField.setText(picked.getAbsolutePath());
        }
    }

    @FXML
    public void onApplyConfigDir() {
        String raw = configDirField.getText();
        if (raw == null || raw.isBlank()) {
            showAlert("路径无效", "请输入配置目录的绝对路径。");
            return;
        }
        if (UserPreferences.setConfigDir(raw)) {
            configDirField.setText(UserPreferences.getConfigDirString());
            showInfo("已应用", "配置目录已切换至：\n" + UserPreferences.getConfigDirString()
                    + "\n\n旧位置已同步写入，下次启动仍可恢复。");
        } else {
            showAlert("路径无效", "无法解析该路径，请检查格式或权限。");
        }
    }

    @FXML
    public void onResetConfigDir() {
        UserPreferences.resetConfigDir();
        configDirField.setText(UserPreferences.getConfigDirString());
        showInfo("已重置", "配置目录已恢复为默认：\n" + UserPreferences.getConfigDirString());
    }

    @FXML
    public void onClose() {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.close();
    }

    public void setOnThemeChanged(Runnable callback) {
        this.onThemeChanged = callback;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(root.getScene().getWindow());
        alert.showAndWait();
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.initOwner(root.getScene().getWindow());
        alert.showAndWait();
    }
}
