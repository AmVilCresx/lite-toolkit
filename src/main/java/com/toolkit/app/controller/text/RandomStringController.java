package com.toolkit.app.controller.text;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.security.SecureRandom;

public class RandomStringController {

    @FXML
    private TextField lengthField;

    @FXML
    private TextArea outputArea;

    @FXML
    private CheckBox upperCaseCheckBox;

    @FXML
    private CheckBox lowerCaseCheckBox;

    @FXML
    private CheckBox digitCheckBox;

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";

    @FXML
    public void onGenerate() {
        try {
            int length = Integer.parseInt(lengthField.getText());
            if (length <= 0 || length > 10000) {
                outputArea.setText("Length must be 1-10000");
                return;
            }

            StringBuilder chars = new StringBuilder();
            if (upperCaseCheckBox.isSelected()) chars.append(UPPER);
            if (lowerCaseCheckBox.isSelected()) chars.append(LOWER);
            if (digitCheckBox.isSelected()) chars.append(DIGITS);

            if (chars.length() == 0) {
                outputArea.setText("Please select at least one character type");
                return;
            }

            SecureRandom random = new SecureRandom();
            StringBuilder result = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                result.append(chars.charAt(random.nextInt(chars.length())));
            }
            outputArea.setText(result.toString());
        } catch (NumberFormatException e) {
            outputArea.setText("Please enter a valid number");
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
