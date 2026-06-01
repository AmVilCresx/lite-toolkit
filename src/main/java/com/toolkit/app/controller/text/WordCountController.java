package com.toolkit.app.controller.text;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

public class WordCountController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    public void onCount() {
        String input = inputArea.getText();
        if (input == null || input.isEmpty()) {
            outputArea.setText("请输入文本内容");
            return;
        }

        int totalChars = input.length();
        int charsNoSpace = input.replaceAll("\\s", "").length();
        int chinese = 0;
        int english = 0;
        int digits = 0;
        int punctuation = 0;

        for (char c : input.toCharArray()) {
            if (Character.isDigit(c)) {
                digits++;
            } else if (Character.isLetter(c)) {
                if (c > 127) {
                    chinese++;
                } else {
                    english++;
                }
            } else if (Character.isSpaceChar(c)) {
                // whitespace, not counted
            } else {
                punctuation++;
            }
        }

        String[] lines = input.split("\\r?\\n", -1);
        int lineCount = lines.length;
        int wordCount = input.trim().isEmpty() ? 0 : input.trim().split("\\s+").length;

        StringBuilder sb = new StringBuilder();
        sb.append("总字符数: ").append(totalChars).append("\n");
        sb.append("不含空格: ").append(charsNoSpace).append("\n");
        sb.append("中文字数: ").append(chinese).append("\n");
        sb.append("英文字母: ").append(english).append("\n");
        sb.append("数  字: ").append(digits).append("\n");
        sb.append("标点符号: ").append(punctuation).append("\n");
        sb.append("行  数: ").append(lineCount).append("\n");
        sb.append("单词数量: ").append(wordCount);
        outputArea.setText(sb.toString());
    }

    @FXML
    public void onClear() {
        inputArea.clear();
        outputArea.clear();
    }
}