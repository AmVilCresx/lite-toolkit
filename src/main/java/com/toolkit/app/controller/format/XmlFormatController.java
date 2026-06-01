package com.toolkit.app.controller.format;

import cn.hutool.json.XML;
import cn.hutool.json.JSONObject;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class XmlFormatController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    public void onFormat() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入XML字符串");
                return;
            }
            JSONObject json = XML.toJSONObject(input);
            outputArea.setText(json.toStringPretty());
        } catch (Exception e) {
            outputArea.setText("XML格式错误: " + e.getMessage());
        }
    }

    @FXML
    public void onMinify() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入XML字符串");
                return;
            }
            JSONObject json = XML.toJSONObject(input);
            outputArea.setText(json.toString());
        } catch (Exception e) {
            outputArea.setText("XML格式错误: " + e.getMessage());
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