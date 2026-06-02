package com.toolkit.app.util;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Standalone tool that converts {@code tool_icon.svg} into {@code icon.ico}
 * so that jpackage / C# extractor can apply the icon as the native .exe icon.
 *
 * <p>Usage:
 * <pre>mvn -DskipTests compile exec:java -Dexec.mainClass=com.toolkit.app.util.IconBuilder</pre>
 *
 * <p>The generated file is written to {@code src/main/resources/icon/icon.ico}.
 */
public class IconBuilder extends Application {

    private static final int[] ICO_SIZES = {16, 24, 32, 48, 64, 128, 256};

    @Override
    public void start(Stage stage) throws Exception {
        List<Image> icons = AppIcon.getIcons();
        if (icons.isEmpty()) {
            System.err.println("ERROR: No icons generated from tool_icon.svg");
            Platform.exit();
            return;
        }

        List<byte[]> pngBlobs = new ArrayList<>(ICO_SIZES.length);
        for (int s : ICO_SIZES) {
            Image img = findSize(icons, s);
            if (img == null) continue;
            BufferedImage bi = fxImageToBuffered(img);
            ByteArrayOutputStream bout = new ByteArrayOutputStream();
            ImageIO.write(bi, "png", bout);
            pngBlobs.add(bout.toByteArray());
            System.out.println("  " + s + "x" + s + " -> " + bout.size() + " bytes");
        }

        if (pngBlobs.isEmpty()) {
            System.err.println("ERROR: No PNG blobs generated");
            Platform.exit();
            return;
        }

        byte[] icoBytes = buildIco(pngBlobs);

        Path output = Paths.get("src", "main", "resources", "icon", "icon.ico");
        Files.createDirectories(output.getParent());
        try (FileOutputStream fos = new FileOutputStream(output.toFile())) {
            fos.write(icoBytes);
        }
        System.out.println("\nWrote " + icoBytes.length + " bytes to " + output.toAbsolutePath());
        Platform.exit();
    }

    private static Image findSize(List<Image> icons, int size) {
        for (Image i : icons) {
            if ((int) i.getWidth() == size) return i;
        }
        return null;
    }

    private static BufferedImage fxImageToBuffered(Image fx) {
        int w = (int) fx.getWidth();
        int h = (int) fx.getHeight();
        BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        PixelReader pr = fx.getPixelReader();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                bi.setRGB(x, y, pr.getArgb(x, y));
            }
        }
        return bi;
    }

    private static byte[] buildIco(List<byte[]> pngs) {
        int count = pngs.size();
        int headerSize = 6;
        int dirEntrySize = 16;
        int dirSize = count * dirEntrySize;
        int totalSize = headerSize + dirSize;

        int[] offsets = new int[count];
        for (int i = 0; i < count; i++) {
            offsets[i] = totalSize;
            totalSize += pngs.get(i).length;
        }

        ByteBuffer buf = ByteBuffer.allocate(totalSize);
        buf.order(ByteOrder.LITTLE_ENDIAN);

        // ICO header
        buf.putShort((short) 0);      // reserved
        buf.putShort((short) 1);      // type = ICO
        buf.putShort((short) count);  // image count

        // Directory entries + image data
        for (int i = 0; i < count; i++) {
            byte[] png = pngs.get(i);
            // Determine logical icon size from the PNG dimensions
            int imgW = imageWidthFromPng(png);
            int imgH = imageHeightFromPng(png);

            buf.put((byte) (imgW == 256 ? 0 : imgW));
            buf.put((byte) (imgH == 256 ? 0 : imgH));
            buf.put((byte) 0);   // color palette
            buf.put((byte) 0);   // reserved
            buf.putShort((short) 1);   // color planes
            buf.putShort((short) 32);  // bits per pixel
            buf.putInt(png.length);
            buf.putInt(offsets[i]);
        }

        for (int i = 0; i < count; i++) {
            buf.put(pngs.get(i));
        }

        return buf.array();
    }

    private static int imageWidthFromPng(byte[] png) {
        // PNG header (8) + IHDR chunk header (4 + 4) → width at offset 16 (4 bytes big-endian)
        if (png.length < 24) return 0;
        ByteBuffer bb = ByteBuffer.wrap(png, 16, 4).order(ByteOrder.BIG_ENDIAN);
        return bb.getInt();
    }

    private static int imageHeightFromPng(byte[] png) {
        if (png.length < 28) return 0;
        ByteBuffer bb = ByteBuffer.wrap(png, 20, 4).order(ByteOrder.BIG_ENDIAN);
        return bb.getInt();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
