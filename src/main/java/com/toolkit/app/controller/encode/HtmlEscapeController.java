package com.toolkit.app.controller.encode;

import cn.hutool.http.HtmlUtil;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class HtmlEscapeController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    public void onEscape() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("Please enter content to escape");
                return;
            }
            outputArea.setText(HtmlUtil.escape(input));
        } catch (Exception e) {
            outputArea.setText("Escape failed: " + e.getMessage());
        }
    }

    @FXML
    public void onUnescape() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("Please enter content to unescape");
                return;
            }
            outputArea.setText(HtmlUtil.unescape(input));
        } catch (Exception e) {
            outputArea.setText("Unescape failed: " + e.getMessage());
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
