package com.toolkit.app.controller.time;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.zone.ZoneRulesException;
import java.util.List;

public class TimestampController {

    @FXML private Label currentTsLabel;
    @FXML private Label currentTsUnit;
    @FXML private Button toggleBtn;

    @FXML private TextField tsInput;
    @FXML private ComboBox<String> tsUnitCombo;
    @FXML private TextField dateOutput;
    @FXML private ComboBox<String> tsTzCombo;

    @FXML private TextField dateInput;
    @FXML private ComboBox<String> dateTzCombo;
    @FXML private TextField tsOutput;
    @FXML private ComboBox<String> dateUnitCombo;

    private Timeline timer;
    private boolean running = true;
    private int currentUnitIndex = 0;
    private final String[] units = {"秒(s)", "毫秒(ms)"};
    private final String[] unitLabels = {"秒", "毫秒"};

    @FXML
    public void initialize() {
        tsUnitCombo.setItems(FXCollections.observableArrayList(units));
        tsUnitCombo.getSelectionModel().select(0);

        dateUnitCombo.setItems(FXCollections.observableArrayList(units));
        dateUnitCombo.getSelectionModel().select(0);

        List<String> tzs = List.of(
            "Asia/Shanghai", "Asia/Tokyo", "Asia/Seoul",
            "America/New_York", "America/Chicago", "America/Denver", "America/Los_Angeles",
            "Europe/London", "Europe/Paris", "Europe/Berlin", "Europe/Moscow",
            "UTC"
        );
        tsTzCombo.setItems(FXCollections.observableArrayList(tzs));
        tsTzCombo.getSelectionModel().select("Asia/Shanghai");

        dateTzCombo.setItems(FXCollections.observableArrayList(tzs));
        dateTzCombo.getSelectionModel().select("Asia/Shanghai");

        dateInput.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        startTimer();
    }

    private void startTimer() {
        updateTimestamp();
        timer = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), e -> updateTimestamp()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
        running = true;
        toggleBtn.setText("停止");
    }

    private void updateTimestamp() {
        long ts = currentUnitIndex == 0 ? System.currentTimeMillis() / 1000 : System.currentTimeMillis();
        currentTsLabel.setText(String.valueOf(ts));
        currentTsUnit.setText(unitLabels[currentUnitIndex]);
    }

    @FXML
    public void onSwitchUnit() {
        currentUnitIndex = (currentUnitIndex + 1) % units.length;
        currentTsUnit.setText(unitLabels[currentUnitIndex]);
        updateTimestamp();
    }

    @FXML
    public void onCopyCurrent() {
        ClipboardContent content = new ClipboardContent();
        content.putString(currentTsLabel.getText());
        Clipboard.getSystemClipboard().setContent(content);
    }

    @FXML
    public void onToggleTimer() {
        if (running) {
            timer.pause();
            running = false;
            toggleBtn.setText("启动");
        } else {
            timer.play();
            running = true;
            toggleBtn.setText("停止");
        }
    }

    @FXML
    public void onTimestampToDate() {
        try {
            String input = tsInput.getText();
            if (input == null || input.trim().isEmpty()) {
                dateOutput.setText("请输入时间戳");
                return;
            }

            long ts = Long.parseLong(input.trim());
            String unit = tsUnitCombo.getValue();
            String tzId = tsTzCombo.getValue();

            ZoneId zone = ZoneId.of(tzId);
            Instant instant;
            if ("毫秒(ms)".equals(unit)) {
                instant = Instant.ofEpochMilli(ts);
            } else {
                instant = Instant.ofEpochSecond(ts);
            }

            LocalDateTime ldt = LocalDateTime.ofInstant(instant, zone);
            dateOutput.setText(ldt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } catch (NumberFormatException e) {
            dateOutput.setText("时间戳格式错误");
        } catch (ZoneRulesException e) {
            dateOutput.setText("时区无效");
        }
    }

    @FXML
    public void onDateToTimestamp() {
        try {
            String input = dateInput.getText();
            if (input == null || input.trim().isEmpty()) {
                tsOutput.setText("请输入日期时间");
                return;
            }

            String tzId = dateTzCombo.getValue();
            ZoneId zone = ZoneId.of(tzId);
            LocalDateTime ldt = LocalDateTime.parse(input.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            ZonedDateTime zdt = ldt.atZone(zone);

            String unit = dateUnitCombo.getValue();
            long ts;
            if ("毫秒(ms)".equals(unit)) {
                ts = zdt.toInstant().toEpochMilli();
            } else {
                ts = zdt.toEpochSecond();
            }

            tsOutput.setText(String.valueOf(ts));
        } catch (Exception e) {
            tsOutput.setText("日期或时区格式错误");
        }
    }
}
