package com.toolkit.app.controller.network;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class IpController {

    @FXML
    private TextField ipInput;

    @FXML
    private TextField decOutput;

    @FXML
    private TextField binOutput;

    @FXML
    private TextField hexOutput;

    @FXML
    private TextField reverseOutput;

    @FXML
    public void onConvert() {
        try {
            String ip = ipInput.getText();
            if (ip == null || ip.trim().isEmpty()) {
                return;
            }
            ip = ip.trim();
            String[] parts = ip.split("\\.");
            if (parts.length != 4) {
                decOutput.setText("无效的IPv4地址");
                return;
            }

            long decimal = 0;
            StringBuilder binary = new StringBuilder();
            StringBuilder hex = new StringBuilder();

            for (int i = 0; i < 4; i++) {
                int octet = Integer.parseInt(parts[i]);
                if (octet < 0 || octet > 255) {
                    decOutput.setText("无效的IPv4地址");
                    return;
                }
                decimal = (decimal << 8) | octet;
                binary.append(String.format("%8s", Integer.toBinaryString(octet)).replace(' ', '0'));
                hex.append(String.format("%02X", octet));
                if (i < 3) {
                    binary.append(".");
                    hex.append(".");
                }
            }

            decOutput.setText(String.valueOf(decimal));
            binOutput.setText(binary.toString());
            hexOutput.setText(hex.toString());

            // Reverse: decimal to IP
            reverseOutput.setText(String.format("%d.%d.%d.%d",
                    (decimal >> 24) & 0xFF,
                    (decimal >> 16) & 0xFF,
                    (decimal >> 8) & 0xFF,
                    decimal & 0xFF));
        } catch (NumberFormatException e) {
            decOutput.setText("无效的IPv4地址");
        }
    }

    @FXML
    public void onClear() {
        ipInput.clear();
        decOutput.clear();
        binOutput.clear();
        hexOutput.clear();
        reverseOutput.clear();
    }

    @FXML
    public void onCopyDec() {
        copyToClipboard(decOutput.getText());
    }

    @FXML
    public void onCopyBin() {
        copyToClipboard(binOutput.getText());
    }

    @FXML
    public void onCopyHex() {
        copyToClipboard(hexOutput.getText());
    }

    @FXML
    public void onCopyReverse() {
        copyToClipboard(reverseOutput.getText());
    }

    private void copyToClipboard(String text) {
        if (text != null && !text.isEmpty()) {
            ClipboardContent content = new ClipboardContent();
            content.putString(text);
            Clipboard.getSystemClipboard().setContent(content);
        }
    }
}