package com.toolkit.app.controller.format;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SqlFormatController {

    private static final String[] SQL_KEYWORDS = {
            "SELECT", "FROM", "WHERE", "AND", "OR", "INSERT", "INTO", "VALUES",
            "UPDATE", "SET", "DELETE", "CREATE", "ALTER", "DROP", "TABLE",
            "INDEX", "JOIN", "LEFT", "RIGHT", "INNER", "OUTER", "ON",
            "GROUP", "BY", "ORDER", "ASC", "DESC", "HAVING", "LIMIT",
            "OFFSET", "UNION", "ALL", "DISTINCT", "AS", "IN", "NOT",
            "NULL", "IS", "LIKE", "BETWEEN", "EXISTS", "CASE", "WHEN",
            "THEN", "ELSE", "END", "IF", "COUNT", "SUM", "AVG", "MIN",
            "MAX", "PRIMARY", "KEY", "FOREIGN", "REFERENCES", "CONSTRAINT",
            "DEFAULT", "AUTO_INCREMENT", "VARCHAR", "INT", "INTEGER",
            "BIGINT", "FLOAT", "DOUBLE", "TEXT", "DATE", "DATETIME",
            "BOOLEAN", "CHAR", "BLOB", "CLOB", "WITH", "RECURSIVE"
    };

    @FXML
    private TextArea inputArea;

    @FXML
    private TextArea outputArea;

    @FXML
    public void onFormat() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入SQL语句");
                return;
            }
            String formatted = formatSql(input);
            outputArea.setText(formatted);
        } catch (Exception e) {
            outputArea.setText("格式化失败: " + e.getMessage());
        }
    }

    @FXML
    public void onMinify() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                outputArea.setText("请输入SQL语句");
                return;
            }
            String minified = input.replaceAll("\\s+", " ").trim();
            outputArea.setText(minified);
        } catch (Exception e) {
            outputArea.setText("压缩失败: " + e.getMessage());
        }
    }

    private String formatSql(String sql) {
        String normalized = sql.replaceAll("\\s+", " ").trim();

        for (String keyword : SQL_KEYWORDS) {
            Pattern pattern = Pattern.compile("\\b" + keyword + "\\b", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(normalized);
            normalized = matcher.replaceAll(keyword);
        }

        StringBuilder result = new StringBuilder();
        String[] majorKeywords = {"SELECT", "FROM", "WHERE", "AND", "OR", "ORDER BY", "GROUP BY",
                "HAVING", "LIMIT", "INSERT INTO", "VALUES", "UPDATE", "SET", "DELETE FROM",
                "CREATE TABLE", "ALTER TABLE", "DROP TABLE", "JOIN", "LEFT JOIN", "RIGHT JOIN",
                "INNER JOIN", "OUTER JOIN", "ON", "UNION", "EXISTS"};

        String temp = normalized;
        for (String keyword : majorKeywords) {
            Pattern pattern = Pattern.compile("\\b" + keyword.replace(" ", "\\s+") + "\\b", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(temp);
            if (matcher.find()) {
                temp = matcher.replaceAll("\n" + keyword);
            }
        }

        temp = temp.replaceAll(",(?=\\s*[a-zA-Z])", ",\n    ");

        return temp.trim();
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