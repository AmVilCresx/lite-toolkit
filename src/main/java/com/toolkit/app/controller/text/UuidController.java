package com.toolkit.app.controller.text;

import cn.hutool.core.util.IdUtil;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

public class UuidController {

    @FXML
    private TextArea outputArea;

    @FXML
    private CheckBox simpleCheckBox;

    @FXML
    private TextField countField;

    @FXML
    public void onGenerate() {
        try {
            int count = Integer.parseInt(countField.getText());
            if (count <= 0 || count > 100) {
                outputArea.setText("生成次数必须在1-100之间");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < count; i++) {
                String uuid;
                if (simpleCheckBox.isSelected()) {
                    uuid = IdUtil.fastSimpleUUID();
                } else {
                    uuid = IdUtil.randomUUID();
                }
                sb.append(uuid);
                if (i < count - 1) {
                    sb.append("\n");
                }
            }
            outputArea.setText(sb.toString());
        } catch (NumberFormatException e) {
            outputArea.setText("请输入有效的数字");
        } catch (Exception e) {
            outputArea.setText("生成失败: " + e.getMessage());
        }
    }

    @FXML
    public void onClear() {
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