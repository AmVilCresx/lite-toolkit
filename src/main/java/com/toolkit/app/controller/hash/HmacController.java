package com.toolkit.app.controller.hash;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class HmacController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    private TextField keyField;

    @FXML
    private ComboBox<String> algorithmCombo;

    @FXML
    public void initialize() {
        algorithmCombo.setItems(FXCollections.observableArrayList("HmacMD5", "HmacSHA256"));
        algorithmCombo.getSelectionModel().select("HmacSHA256");
    }

    @FXML
    public void onCalculate() {
        try {
            String input = inputArea.getText();
            String key = keyField.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入要计算HMAC的内容");
                return;
            }
            if (key == null || key.isEmpty()) {
                outputArea.setText("请输入密钥");
                return;
            }
            String algorithm = algorithmCombo.getValue();
            HMac mac;
            if ("HmacMD5".equals(algorithm)) {
                mac = SecureUtil.hmac(HmacAlgorithm.HmacMD5, key);
            } else {
                mac = SecureUtil.hmac(HmacAlgorithm.HmacSHA256, key);
            }
            outputArea.setText(mac.digestHex(input));
        } catch (Exception e) {
            outputArea.setText("计算失败: " + e.getMessage());
        }
    }

    @FXML
    public void onClear() {
        inputArea.clear();
        outputArea.clear();
        keyField.clear();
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