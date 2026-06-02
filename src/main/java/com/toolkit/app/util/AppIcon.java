package com.toolkit.app.util;

import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public final class AppIcon {

    private static final Logger log = LoggerFactory.getLogger(AppIcon.class);
    private static final String RESOURCE = "/icon/tool_icon.svg";
    private static final int[] SIZES = {16, 24, 32, 48, 64, 128, 256};

    private static List<Image> cachedIcons;

    private AppIcon() {}

    public static synchronized List<Image> getIcons() {
        if (cachedIcons == null) {
            cachedIcons = rasterise();
        }
        return cachedIcons;
    }

    public static synchronized Image getSingle(int size) {
        Image found = null;
        for (Image img : getIcons()) {
            if ((int) img.getWidth() == size) {
                found = img;
                break;
            }
        }
        if (found == null) {
            found = rasterise(size);
            if (found != null) {
                cachedIcons.add(found);
            }
        }
        return found;
    }

    private static List<Image> rasterise() {
        List<Image> list = new ArrayList<>(SIZES.length);
        for (int s : SIZES) {
            Image img = rasterise(s);
            if (img != null) {
                list.add(img);
            }
        }
        if (list.isEmpty()) {
            log.warn("No icons could be rasterised from {}", RESOURCE);
        }
        return list;
    }

    private static Image rasterise(int outputSize) {
        try {
            byte[] svgData;
            try (InputStream in = AppIcon.class.getResourceAsStream(RESOURCE)) {
                if (in == null) {
                    log.warn("Resource not found: {}", RESOURCE);
                    return null;
                }
                svgData = in.readAllBytes();
            }

            Document doc = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(new ByteArrayInputStream(svgData));
            NodeList items = doc.getDocumentElement().getElementsByTagName("path");

            Group group = new Group();
            for (int i = 0; i < items.getLength(); i++) {
                Element el = (Element) items.item(i);
                String d = el.getAttribute("d");
                String fill = el.getAttribute("fill");
                if (d == null || d.isEmpty()) continue;
                SVGPath sp = new SVGPath();
                sp.setContent(d);
                if (fill != null && !fill.isEmpty()) {
                    sp.setFill(Color.web(fill));
                }
                group.getChildren().add(sp);
            }

            if (group.getChildren().isEmpty()) {
                log.warn("No paths found in {}", RESOURCE);
                return null;
            }

            Bounds b = group.getBoundsInLocal();
            if (b.getWidth() <= 0 || b.getHeight() <= 0) {
                log.warn("Empty bounds ({}x{})", b.getWidth(), b.getHeight());
                return null;
            }

            double cx = b.getMinX() + b.getWidth() / 2.0;
            double cy = b.getMinY() + b.getHeight() / 2.0;
            double scale = Math.min(outputSize / b.getWidth(), outputSize / b.getHeight());

            group.getTransforms().addAll(
                    new Translate(-cx, -cy),
                    new Scale(scale, scale),
                    new Translate(outputSize / 2.0, outputSize / 2.0)
            );

            Group root = new Group(group);
            Scene tempScene = new Scene(root);

            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            WritableImage raster = new WritableImage(outputSize, outputSize);
            Image snapResult = group.snapshot(params, raster);

            PixelReader pr = snapResult.getPixelReader();
            if (pr == null) {
                log.warn("No pixel reader for {} at {}px", RESOURCE, outputSize);
                return null;
            }

            BufferedImage bi = new BufferedImage(outputSize, outputSize, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < outputSize; y++) {
                for (int x = 0; x < outputSize; x++) {
                    bi.setRGB(x, y, pr.getArgb(x, y));
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(bi, "png", baos);
            byte[] pngData = baos.toByteArray();

            Image result = new Image(new ByteArrayInputStream(pngData));
            return result;
        } catch (Exception e) {
            log.warn("Failed to rasterise {} at {}px", RESOURCE, outputSize, e);
            return null;
        }
    }
}
