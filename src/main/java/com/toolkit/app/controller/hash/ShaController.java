package com.toolkit.app.controller.hash;

import cn.hutool.crypto.SecureUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class ShaController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    private ComboBox<String> algorithmCombo;

    @FXML
    public void initialize() {
        algorithmCombo.setItems(FXCollections.observableArrayList("SHA-1", "SHA-256", "SHA-512"));
        algorithmCombo.getSelectionModel().select("SHA-256");
    }

    @FXML
    public void onCalculate() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入要计算SHA的内容");
                return;
            }
            String algorithm = algorithmCombo.getValue();
            String result;
            switch (algorithm) {
                case "SHA-1" -> result = SecureUtil.sha1(input);
                case "SHA-256" -> result = SecureUtil.sha256(input);
                default -> result = SecureUtil.sha256(input);
            }
            outputArea.setText(result);
        } catch (Exception e) {
            outputArea.setText("计算失败: " + e.getMessage());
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
}