package com.toolkit.app.controller.format;

import cn.hutool.json.JSONUtil;
import cn.hutool.json.JSON;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class JsonFormatController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    public void onFormat() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入JSON字符串");
                return;
            }
            JSON json = JSONUtil.parse(input);
            String result = json.toStringPretty();
            outputArea.setText(result);
        } catch (Exception e) {
            outputArea.setText("JSON格式错误: " + e.getMessage());
        }
    }

    @FXML
    public void onMinify() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入JSON字符串");
                return;
            }
            JSON json = JSONUtil.parse(input);
            String result = json.toString();
            outputArea.setText(result);
        } catch (Exception e) {
            outputArea.setText("JSON格式错误: " + e.getMessage());
        }
    }

    @FXML
    public void onValidate() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入JSON字符串");
                return;
            }
            JSONUtil.parse(input);
            outputArea.setText("JSON格式正确");
        } catch (Exception e) {
            outputArea.setText("JSON格式错误: " + e.getMessage());
        }
    }

    @FXML
    public void onClear() {
        inputArea.clear();
        outputArea.clear();
    }

    @FXML
    public void onCopy() {
        String text = outputArea.getText();
        if (text != null && !text.isEmpty()) {
            ClipboardContent content = new ClipboardContent();
            content.putString(text);
            Clipboard.getSystemClipboard().setContent(content);
        }
    }

    @FXML
    public void onSwap() {
        String temp = inputArea.getText();
        inputArea.setText(outputArea.getText());
        outputArea.setText(temp);
    }
}