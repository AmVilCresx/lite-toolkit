package com.toolkit.app.controller.encryption;

import cn.hutool.core.codec.Base64;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.security.KeyPair;

public class RsaController {

    @FXML
    private TextArea publicKeyArea;

    @FXML
    private TextArea privateKeyArea;

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    private ComboBox<String> keySizeCombo;

    private RSA rsa;

    @FXML
    public void initialize() {
        keySizeCombo.setItems(FXCollections.observableArrayList("1024", "2048", "4096"));
        keySizeCombo.getSelectionModel().select("2048");
    }

    @FXML
    public void onGenerateKeys() {
        try {
            int keySize = Integer.parseInt(keySizeCombo.getValue());
            KeyPair keyPair = SecureUtil.generateKeyPair("RSA", keySize);
            String publicKey = Base64.encode(keyPair.getPublic().getEncoded());
            String privateKey = Base64.encode(keyPair.getPrivate().getEncoded());
            publicKeyArea.setText(publicKey);
            privateKeyArea.setText(privateKey);
            rsa = new RSA(null, publicKey);
            outputArea.setText("密钥对已生成 (" + keySize + " bits)");
        } catch (Exception e) {
            outputArea.setText("生成密钥对失败: " + e.getMessage());
        }
    }

    @FXML
    public void onEncrypt() {
        try {
            String input = inputArea.getText();
            String publicKey = publicKeyArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入要加密的内容");
                return;
            }
            if (publicKey == null || publicKey.isEmpty()) {
                outputArea.setText("请先生成密钥对或输入公钥");
                return;
            }
            if (rsa == null) {
                rsa = new RSA(null, publicKey);
            }
            outputArea.setText(rsa.encryptBase64(input, KeyType.PublicKey));
        } catch (Exception e) {
            outputArea.setText("加密失败: " + e.getMessage());
        }
    }

    @FXML
    public void onDecrypt() {
        try {
            String input = inputArea.getText();
            String privateKey = privateKeyArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入要解密的内容");
                return;
            }
            if (privateKey == null || privateKey.isEmpty()) {
                outputArea.setText("请先生成密钥对或输入私钥");
                return;
            }
            if (rsa == null) {
                rsa = new RSA(privateKey, null);
            }
            outputArea.setText(rsa.decryptStr(input, KeyType.PrivateKey));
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