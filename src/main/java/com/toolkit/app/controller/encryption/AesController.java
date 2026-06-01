package com.toolkit.app.controller.encryption;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.security.SecureRandom;

public class AesController {

    @FXML
    private TextField keyField;

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    private ComboBox<String> modeCombo;

    @FXML
    public void initialize() {
        modeCombo.setItems(FXCollections.observableArrayList("ECB", "CBC"));
        modeCombo.getSelectionModel().select("ECB");
    }

    @FXML
    public void onGenerateKey() {
        byte[] key = new byte[16];
        new SecureRandom().nextBytes(key);
        keyField.setText(cn.hutool.core.codec.Base64.encode(key));
    }

    @FXML
    public void onEncrypt() {
        try {
            String input = inputArea.getText();
            String key = keyField.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入要加密的内容");
                return;
            }
            if (key == null || key.isEmpty()) {
                outputArea.setText("请输入密钥");
                return;
            }
            AES aes = SecureUtil.aes(key.getBytes());
            outputArea.setText(aes.encryptBase64(input));
        } catch (Exception e) {
            outputArea.setText("加密失败: " + e.getMessage());
        }
    }

    @FXML
    public void onDecrypt() {
        try {
            String input = inputArea.getText();
            String key = keyField.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入要解密的内容");
                return;
            }
            if (key == null || key.isEmpty()) {
                outputArea.setText("请输入密钥");
                return;
            }
            AES aes = SecureUtil.aes(key.getBytes());
            outputArea.setText(aes.decryptStr(input));
        } catch (Exception e) {
            outputArea.setText("解密失败: " + e.getMessage());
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