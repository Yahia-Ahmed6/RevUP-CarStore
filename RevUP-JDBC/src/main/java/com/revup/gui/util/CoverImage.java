package com.revup.gui.util;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;

import java.io.IOException;
import java.io.InputStream;

/**
 * Makes a picture FILL a box completely (like CSS "object-fit: cover"): the picture is cropped,
 * never stretched. focusX / focusY (0..1) say which part of the picture must stay in view.
 */
public final class CoverImage {

    private CoverImage() {}

    public static void fill(ImageView view, Region box, String resource, double focusX, double focusY) {
        try (InputStream stream = CoverImage.class.getResourceAsStream(resource)) {
            if (stream == null) {
                return;                      // no picture file: the box keeps its plain background
            }
            Image photo = new Image(stream, 2000, 0, true, true);
            view.setImage(photo);
            view.setPreserveRatio(false);
            Runnable fit = () -> {
                double w = box.getWidth();
                double h = box.getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }
                double scale = Math.max(w / photo.getWidth(), h / photo.getHeight());
                double cropW = w / scale;
                double cropH = h / scale;
                double left = Math.max(0, Math.min(photo.getWidth() - cropW, photo.getWidth() * focusX - cropW / 2));
                double top = Math.max(0, Math.min(photo.getHeight() - cropH, photo.getHeight() * focusY - cropH / 2));
                view.setViewport(new Rectangle2D(left, top, cropW, cropH));
                view.setFitWidth(w);
                view.setFitHeight(h);
                view.relocate(0, 0);
            };
            box.widthProperty().addListener((obs, o, n) -> fit.run());
            box.heightProperty().addListener((obs, o, n) -> fit.run());
            fit.run();
        } catch (IOException ignored) {
            // the box simply stays dark
        }
    }
}
