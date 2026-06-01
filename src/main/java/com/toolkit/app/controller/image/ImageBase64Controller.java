package com.toolkit.app.controller.image;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.codec.Base64;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.FileChooser;

import java.io.File;

public class ImageBase64Controller {

    @FXML
    private TextArea outputArea;

    @FXML
    private Label filePathLabel;

    private String base64Data;
    private String mimeType;

    @FXML
    public void onSelectFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择图片文件");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp", "*.webp"),
                new FileChooser.ExtensionFilter("所有文件", "*.*")
        );
        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            filePathLabel.setText(file.getName());
            try {
                byte[] bytes = FileUtil.readBytes(file);
                base64Data = Base64.encode(bytes);
                mimeType = getMimeType(file.getName());
                outputArea.setText(base64Data);
            } catch (Exception e) {
                outputArea.setText("读取文件失败: " + e.getMessage());
            }
        }
    }

    @FXML
    public void onClear() {
        outputArea.clear();
        filePathLabel.setText("未选择文件");
        base64Data = null;
        mimeType = null;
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
    public void onAddPrefix() {
        if (base64Data != null && mimeType != null) {
            outputArea.setText("data:" + mimeType + ";base64," + base64Data);
        }
    }

    private String getMimeType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".bmp")) return "image/bmp";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/png";
    }
}