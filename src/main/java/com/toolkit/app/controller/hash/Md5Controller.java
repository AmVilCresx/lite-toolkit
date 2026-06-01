package com.toolkit.app.controller.hash;

import cn.hutool.crypto.SecureUtil;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class Md5Controller {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    private CheckBox upperCaseCheckBox;

    @FXML
    public void onCalculate() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入要计算MD5的内容");
                return;
            }
            String result = SecureUtil.md5(input);
            if (upperCaseCheckBox.isSelected()) {
                result = result.toUpperCase();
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