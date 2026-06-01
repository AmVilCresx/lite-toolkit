package com.toolkit.app.controller.text;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RegexController {

    @FXML
    private TextField regexInput;

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    private CheckBox globalCheckBox;

    @FXML
    private CheckBox caseInsensitiveCheckBox;

    @FXML
    private CheckBox multilineCheckBox;

    @FXML
    public void onTest() {
        try {
            String regex = regexInput.getText();
            String input = inputArea.getText();
            if (regex == null || regex.isEmpty() || input == null || input.isEmpty()) {
                outputArea.setText("请输入正则表达式和测试文本");
                return;
            }

            int flags = buildFlags();
            Pattern pattern = Pattern.compile(regex, flags);
            Matcher matcher = pattern.matcher(input);

            StringBuilder sb = new StringBuilder();
            int count = 0;
            while (matcher.find()) {
                count++;
                sb.append("匹配 ").append(count).append(": \"").append(matcher.group()).append("\"\n");
                sb.append("  位置: ").append(matcher.start()).append(" - ").append(matcher.end()).append("\n");
                for (int i = 1; i <= matcher.groupCount(); i++) {
                    sb.append("  分组").append(i).append(": \"").append(matcher.group(i)).append("\"\n");
                }
            }

            if (count == 0) {
                outputArea.setText("没有找到匹配项");
            } else {
                outputArea.setText("找到 " + count + " 个匹配项:\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" + sb);
            }
        } catch (Exception e) {
            outputArea.setText("正则表达式错误: " + e.getMessage());
        }
    }

    @FXML
    public void onExtract() {
        try {
            String regex = regexInput.getText();
            String input = inputArea.getText();
            if (regex == null || regex.isEmpty() || input == null || input.isEmpty()) {
                outputArea.setText("请输入正则表达式和测试文本");
                return;
            }

            int flags = buildFlags();
            Pattern pattern = Pattern.compile(regex, flags);
            Matcher matcher = pattern.matcher(input);

            StringBuilder sb = new StringBuilder();
            int count = 0;
            while (matcher.find()) {
                count++;
                sb.append(matcher.group()).append("\n");
            }

            if (count == 0) {
                outputArea.setText("没有找到匹配项");
            } else {
                outputArea.setText("提取了" + count + " 个结果\n" + sb);
            }
        } catch (Exception e) {
            outputArea.setText("正则表达式错误: " + e.getMessage());
        }
    }

    private int buildFlags() {
        int flags = 0;
        if (caseInsensitiveCheckBox.isSelected()) {
            flags |= Pattern.CASE_INSENSITIVE;
        }
        if (multilineCheckBox.isSelected()) {
            flags |= Pattern.MULTILINE;
        }
        return flags;
    }

    @FXML
    public void onClear() {
        regexInput.clear();
        inputArea.clear();
        outputArea.clear();
    }
}