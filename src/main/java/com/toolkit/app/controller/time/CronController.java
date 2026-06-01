package com.toolkit.app.controller.time;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.Map;

public class CronController {

    @FXML
    private TextField cronInput;

    @FXML
    private TextArea outputArea;

    @FXML
    private TextArea examplesArea;

    private static final Map<String, String> FIELD_NAMES = new HashMap<>();

    static {
        FIELD_NAMES.put("0", "秒");
        FIELD_NAMES.put("1", "分");
        FIELD_NAMES.put("2", "时");
        FIELD_NAMES.put("3", "日");
        FIELD_NAMES.put("4", "月");
        FIELD_NAMES.put("5", "周");
    }

    @FXML
    public void onParse() {
        try {
            String cron = cronInput.getText();
            if (cron == null || cron.trim().isEmpty()) {
                outputArea.setText("请输入Cron表达式");
                return;
            }
            String[] parts = cron.trim().split("\\s+");
            if (parts.length < 5 || parts.length > 7) {
                outputArea.setText("Cron表达式格式错误，需5-7个字段");
                return;
            }

            StringBuilder sb = new StringBuilder();
            String[] labels;
            if (parts.length == 5) {
                labels = new String[]{"分", "时", "日", "月", "周"};
            } else if (parts.length == 6) {
                labels = new String[]{"秒", "分", "时", "日", "月", "周"};
            } else {
                labels = new String[]{"秒", "分", "时", "日", "月", "周", "年"};
            }

            sb.append("Cron表达式解析\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            for (int i = 0; i < parts.length; i++) {
                if (i < labels.length) {
                    sb.append(labels[i]).append(": ").append(parts[i]).append("\n");
                }
            }
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            sb.append("解释:\n");
            for (int i = 0; i < parts.length; i++) {
                if (i < labels.length) {
                    sb.append(labels[i]).append("字段 [").append(parts[i]).append("]: ");
                    sb.append(describeField(parts[i], i, parts.length));
                    sb.append("\n");
                }
            }
            outputArea.setText(sb.toString());
        } catch (Exception e) {
            outputArea.setText("解析失败: " + e.getMessage());
        }
    }

    private String describeField(String field, int index, int totalFields) {
        if (field.equals("*")) return "每" + getUnit(index, totalFields);
        if (field.contains("/")) {
            String[] parts = field.split("/");
            return "从第" + parts[0] + getUnit(index, totalFields) + "开始，每隔" + parts[1] + getUnit(index, totalFields);
        }
        if (field.contains("-")) {
            String[] parts = field.split("-");
            return "从" + parts[0] + "到" + parts[1] + getUnit(index, totalFields);
        }
        if (field.contains(",")) {
            return "在第" + field.replace(",", ",第") + getUnit(index, totalFields);
        }
        return "在第" + field + getUnit(index, totalFields);
    }

    private String getUnit(int index, int totalFields) {
        if (totalFields == 5) {
            return switch (index) {
                case 0 -> "分钟";
                case 1 -> "小时";
                case 2 -> "日";
                case 3 -> "月";
                case 4 -> "周";
                default -> "";
            };
        }
        return switch (index) {
            case 0 -> "秒";
            case 1 -> "分钟";
            case 2 -> "小时";
            case 3 -> "日";
            case 4 -> "月";
            case 5 -> "周";
            case 6 -> "年";
            default -> "";
        };
    }

    @FXML
    public void onClear() {
        cronInput.clear();
        outputArea.clear();
    }
}