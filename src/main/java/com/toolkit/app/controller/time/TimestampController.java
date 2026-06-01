package com.toolkit.app.controller.time;

import cn.hutool.core.date.DateUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.Date;

public class TimestampController {

    @FXML
    private TextField timestampInput;

    @FXML
    private TextArea dateOutput;

    @FXML
    private TextField dateInput;

    @FXML
    private TextArea timestampOutput;

    @FXML
    private ComboBox<String> precisionCombo;

    @FXML
    public void initialize() {
        precisionCombo.setItems(FXCollections.observableArrayList("秒(s)", "毫秒(ms)"));
        precisionCombo.getSelectionModel().select("秒(s)");
    }

    @FXML
    public void onGetCurrentTimestamp() {
        String precision = precisionCombo.getValue();
        long ts;
        if ("毫秒(ms)".equals(precision)) {
            ts = System.currentTimeMillis();
        } else {
            ts = System.currentTimeMillis() / 1000;
        }
        timestampInput.setText(String.valueOf(ts));
        dateOutput.setText(DateUtil.format(new Date(ts * ("毫秒(ms)".equals(precision) ? 1 : 1000)), "yyyy-MM-dd HH:mm:ss"));
    }

    @FXML
    public void onTimestampToDate() {
        try {
            String input = timestampInput.getText();
            if (input == null || input.isEmpty()) {
                dateOutput.setText("请输入时间戳");
                return;
            }
            long ts = Long.parseLong(input.trim());
            String precision = precisionCombo.getValue();
            Date date;
            if ("毫秒(ms)".equals(precision)) {
                date = new Date(ts);
            } else {
                date = new Date(ts * 1000);
            }
            dateOutput.setText(DateUtil.format(date, "yyyy-MM-dd HH:mm:ss"));
        } catch (NumberFormatException e) {
            dateOutput.setText("请输入有效的时间戳");
        }
    }

    @FXML
    public void onDateToTimestamp() {
        try {
            String input = dateInput.getText();
            if (input == null || input.isEmpty()) {
                timestampOutput.setText("请输入日期");
                return;
            }
            Date date = DateUtil.parse(input.trim());
            String precision = precisionCombo.getValue();
            long ts;
            if ("毫秒(ms)".equals(precision)) {
                ts = date.getTime();
            } else {
                ts = date.getTime() / 1000;
            }
            timestampOutput.setText(String.valueOf(ts));
        } catch (Exception e) {
            timestampOutput.setText("日期格式错误，请使用 yyyy-MM-dd HH:mm:ss");
        }
    }
}