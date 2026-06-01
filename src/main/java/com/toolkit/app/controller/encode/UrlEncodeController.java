package com.toolkit.app.controller.encode;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class UrlEncodeController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    public void onEncode() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("Please enter content to encode");
                return;
            }
            outputArea.setText(URLEncoder.encode(input, StandardCharsets.UTF_8));
        } catch (Exception e) {
            outputArea.setText("Encode failed: " + e.getMessage());
        }
    }

    @FXML
    public void onDecode() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("Please enter content to decode");
                return;
            }
            outputArea.setText(URLDecoder.decode(input, StandardCharsets.UTF_8));
        } catch (Exception e) {
            outputArea.setText("Decode failed: " + e.getMessage());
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
