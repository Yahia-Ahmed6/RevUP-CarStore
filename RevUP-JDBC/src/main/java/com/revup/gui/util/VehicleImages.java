package com.revup.gui.util;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Vehicle photos.
 *  - The database only stores the FILE NAME (vehicles.image_path).
 *  - The picture files live in  <user home>/.revup/vehicle-images/  (created automatically),
 *    so the app works the same no matter where it is started from.
 */
public final class VehicleImages {

    public static final List<String> FILE_PATTERNS = List.of("*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp");
    public static final long MAX_BYTES = 10L * 1024 * 1024;   // 10 MB

    private static final Path DIR = Paths.get(System.getProperty("user.home"), ".revup", "vehicle-images");
    private static final Map<String, Image> CACHE = new HashMap<>();

    private VehicleImages() {}

    /** Copies the chosen picture into the images folder and returns the stored file name. */
    public static String store(File source) throws IOException {
        if (source.length() > MAX_BYTES) {
            throw new IOException("The image is larger than 10 MB.");
        }
        Files.createDirectories(DIR);
        String name = source.getName().toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        String extension = dot >= 0 ? name.substring(dot) : ".png";
        String stored = UUID.randomUUID() + extension;
        Files.copy(source.toPath(), DIR.resolve(stored), StandardCopyOption.REPLACE_EXISTING);
        return stored;
    }

    /** Deletes a stored picture (ignores missing files / errors). */
    public static void delete(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(resolve(fileName));
        } catch (IOException | RuntimeException ignored) {
            // an orphan picture file is harmless
        }
    }

    /** Loads a stored picture scaled to fit (w x h). Returns null if there is none / it is missing. */
    public static Image load(String fileName, double w, double h) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        String key = fileName + "@" + w + "x" + h;
        Image cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try {
            File file = resolve(fileName).toFile();
            if (!file.isFile()) {
                return null;
            }
            Image image = new Image(file.toURI().toString(), w, 0, true, true);
            if (image.isError()) {
                return null;
            }
            CACHE.put(key, image);
            return image;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Loads a picture straight from any file on disk (used for the preview before saving). */
    public static Image loadFile(File file, double w, double h) {
        try {
            Image image = new Image(file.toURI().toString(), w, 0, true, true);
            return image.isError() ? null : image;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** A fixed-size box showing the picture, or a "No image" placeholder. */
    public static Node box(Image image, double w, double h) {
        StackPane box = new StackPane();
        box.getStyleClass().add("vehicle-image-box");
        box.setMinSize(w, h);
        box.setPrefSize(w, h);
        box.setMaxSize(w, h);
        if (image != null) {
            // "cover": the picture fills the whole box (full width), extra parts are cropped
            double scale = Math.max(w / image.getWidth(), h / image.getHeight());
            ImageView view = new ImageView(image);
            view.setPreserveRatio(true);
            view.setFitWidth(image.getWidth() * scale);
            Rectangle clip = new Rectangle(w, h);
            clip.setArcWidth(20);
            clip.setArcHeight(20);
            box.setClip(clip);
            box.getChildren().add(view);
        } else {
            Label placeholder = new Label("No image");
            placeholder.getStyleClass().add("vehicle-image-placeholder");
            box.getChildren().add(placeholder);
        }
        return box;
    }

    public static Node box(String fileName, double w, double h) {
        return box(load(fileName, w * 2, h * 2), w, h);   // 2x for sharp pictures on HiDPI screens
    }

    private static Path resolve(String fileName) {
        // only the bare file name is used, so a bad value can never point outside the folder
        return DIR.resolve(Paths.get(fileName).getFileName().toString());
    }
}
