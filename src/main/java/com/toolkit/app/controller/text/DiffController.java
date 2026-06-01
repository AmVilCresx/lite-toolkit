package com.toolkit.app.controller.text;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

public class DiffController {

    @FXML
    private TextArea leftArea;

    @FXML
    private TextArea rightArea;

    @FXML
    private TextArea outputArea;

    @FXML
    public void onDiff() {
        String left = leftArea.getText();
        String right = rightArea.getText();
        if (left == null || right == null) {
            outputArea.setText("请输入要对比的文本");
            return;
        }

        String[] leftLines = left.split("\\r?\\n", -1);
        String[] rightLines = right.split("\\r?\\n", -1);

        StringBuilder sb = new StringBuilder();
        int maxLines = Math.max(leftLines.length, rightLines.length);
        int diffCount = 0;

        for (int i = 0; i < maxLines; i++) {
            String l = i < leftLines.length ? leftLines[i] : null;
            String r = i < rightLines.length ? rightLines[i] : null;

            if (l == null) {
                sb.append("+ [右]").append(i + 1).append("] ").append(r).append("\n");
                diffCount++;
            } else if (r == null) {
                sb.append("- [左]").append(i + 1).append("] ").append(l).append("\n");
                diffCount++;
            } else if (!l.equals(r)) {
                sb.append("- [左]").append(i + 1).append("] ").append(l).append("\n");
                sb.append("+ [右]").append(i + 1).append("] ").append(r).append("\n");
                diffCount++;
            }
        }

        if (diffCount == 0) {
            outputArea.setText("两段文本完全相同");
        } else {
            sb.insert(0, "发现 " + diffCount + " 处差异\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            outputArea.setText(sb.toString());
        }
    }

    @FXML
    public void onClear() {
        leftArea.clear();
        rightArea.clear();
        outputArea.clear();
    }
}