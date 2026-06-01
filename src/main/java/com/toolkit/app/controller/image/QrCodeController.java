package com.toolkit.app.controller.image;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class QrCodeController {

    @FXML
    private TextArea inputArea;

    @FXML
    private TextField sizeField;

    @FXML
    private ImageView qrImageView;

    private BufferedImage currentQrImage;

    @FXML
    public void onGenerate() {
        try {
            String input = inputArea.getText();
            if (input == null || input.isEmpty()) {
                return;
            }
            int size = Integer.parseInt(sizeField.getText());
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(input, BarcodeFormat.QR_CODE, size, size, hints);

            ByteArrayOutputStream os = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", os);
            os.flush();
            byte[] imageBytes = os.toByteArray();

            ByteArrayInputStream is = new ByteArrayInputStream(imageBytes);
            Image image = new Image(is);
            qrImageView.setImage(image);

            currentQrImage = MatrixToImageWriter.toBufferedImage(matrix);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onSave() {
        if (currentQrImage == null) {
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("保存二维码");
        fileChooser.setInitialFileName("qrcode.png");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PNG图片", "*.png")
        );
        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            try {
                ImageIO.write(currentQrImage, "PNG", file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void onClear() {
        inputArea.clear();
        qrImageView.setImage(null);
        currentQrImage = null;
    }
}