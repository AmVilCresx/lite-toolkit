package com.toolkit.app.controller.convert;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class ColorController {

    @FXML
    private TextField colorInput;

    @FXML
    private TextField hexOutput;

    @FXML
    private TextField rgbOutput;

    @FXML
    private TextField hslOutput;

    @FXML
    private TextField hsbOutput;

    @FXML
    private TextField javafxOutput;

    @FXML
    private Rectangle colorPreview;

    @FXML
    public void onConvert() {
        try {
            String input = colorInput.getText();
            if (input == null || input.trim().isEmpty()) {
                return;
            }

            Color color;
            String trimmed = input.trim();

            if (trimmed.startsWith("#")) {
                color = Color.web(trimmed);
            } else if (trimmed.toLowerCase().startsWith("rgb")) {
                String nums = trimmed.replaceAll("[^\\d.,]", "");
                String[] parts = nums.split(",");
                double r = Double.parseDouble(parts[0].trim()) / 255.0;
                double g = Double.parseDouble(parts[1].trim()) / 255.0;
                double b = Double.parseDouble(parts[2].trim()) / 255.0;
                color = new Color(r, g, b, 1.0);
            } else if (trimmed.toLowerCase().startsWith("hsb")) {
                String nums = trimmed.replaceAll("[^\\d.,]", "");
                String[] parts = nums.split(",");
                double h = Double.parseDouble(parts[0].trim()) / 360.0;
                double s = Double.parseDouble(parts[1].trim()) / 100.0;
                double b = Double.parseDouble(parts[2].trim()) / 100.0;
                color = Color.hsb(h * 360, s, b);
            } else {
                color = Color.web(trimmed);
            }

            int r = (int) Math.round(color.getRed() * 255);
            int g = (int) Math.round(color.getGreen() * 255);
            int b = (int) Math.round(color.getBlue() * 255);

            hexOutput.setText(String.format("#%02X%02X%02X", r, g, b));
            rgbOutput.setText(String.format("rgb(%d, %d, %d)", r, g, b));
            hsbOutput.setText(String.format("hsb(%d%%, %d%%, %d%%)",
                    (int) Math.round(color.getHue()),
                    (int) Math.round(color.getSaturation() * 100),
                    (int) Math.round(color.getBrightness() * 100)));
            javafxOutput.setText(color.toString());
            colorPreview.setFill(color);
        } catch (Exception e) {
            hexOutput.setText("解析失败: " + e.getMessage());
            rgbOutput.setText("");
            hslOutput.setText("");
            hsbOutput.setText("");
            javafxOutput.setText("");
        }
    }

    @FXML
    public void onClear() {
        colorInput.clear();
        hexOutput.clear();
        rgbOutput.clear();
        hslOutput.clear();
        hsbOutput.clear();
        javafxOutput.clear();
        colorPreview.setFill(Color.TRANSPARENT);
    }
}