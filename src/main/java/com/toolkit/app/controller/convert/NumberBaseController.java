package com.toolkit.app.controller.convert;

import cn.hutool.core.util.NumberUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class NumberBaseController {

    @FXML
    private TextField inputField;

    @FXML
    private TextField binOutput;

    @FXML
    private TextField octOutput;

    @FXML
    private TextField decOutput;

    @FXML
    private TextField hexOutput;

    @FXML
    private ComboBox<String> fromBaseCombo;

    @FXML
    public void initialize() {
        fromBaseCombo.setItems(FXCollections.observableArrayList("二进制", "八进制", "十进制", "十六进制"));
        fromBaseCombo.getSelectionModel().select("十进制");
    }

    @FXML
    public void onConvert() {
        try {
            String input = inputField.getText();
            if (input == null || input.trim().isEmpty()) {
                return;
            }
            input = input.trim();
            String fromBase = fromBaseCombo.getValue();
            long decimal;

            switch (fromBase) {
                case "二进制" -> decimal = Long.parseLong(input, 2);
                case "八进制" -> decimal = Long.parseLong(input, 8);
                case "十六进制" -> decimal = Long.parseLong(input, 16);
                default -> decimal = Long.parseLong(input, 10);
            }

            binOutput.setText(Long.toBinaryString(decimal));
            octOutput.setText(Long.toOctalString(decimal));
            decOutput.setText(Long.toString(decimal));
            hexOutput.setText(Long.toHexString(decimal).toUpperCase());
        } catch (NumberFormatException e) {
            binOutput.setText("无效输入");
            octOutput.setText("");
            decOutput.setText("");
            hexOutput.setText("");
        }
    }

    @FXML
    public void onClear() {
        inputField.clear();
        binOutput.clear();
        octOutput.clear();
        decOutput.clear();
        hexOutput.clear();
    }
}