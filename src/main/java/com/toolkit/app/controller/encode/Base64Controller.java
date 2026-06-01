package com.toolkit.app.controller.encode;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class Base64Controller {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    private CheckBox lineWrapCheckBox;

    @FXML
    public void onEncode() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("Please enter content to encode");
                return;
            }
            outputArea.setText(cn.hutool.core.codec.Base64.encode(input));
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
            outputArea.setText(cn.hutool.core.codec.Base64.decodeStr(input));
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
