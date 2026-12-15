package com.revup.gui.controller;

import com.revup.gui.navigation.SceneManager;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.util.Duration;

import java.net.URL;

/**
 * Plays the intro video, then opens the login screen automatically.
 * If the video is missing or fails, or lasts more than 10 seconds,
 * the login screen is shown anyway (the app never crashes here).
 */
public class IntroController {

    @FXML private StackPane root;
    @FXML private MediaView mediaView;

    private MediaPlayer player;
    private boolean finished = false;

    @FXML
    private void initialize() {
        // Safety limit: the intro never lasts longer than 10 seconds.
        PauseTransition limit = new PauseTransition(Duration.seconds(10));
        limit.setOnFinished(event -> goToLogin());
        limit.play();

        try {
            URL video = getClass().getResource("/com/revup/gui/videos/intro.mp4");
            if (video == null) {
                Platform.runLater(this::goToLogin);   // no video file supplied
                return;
            }
            Media media = new Media(video.toExternalForm());
            player = new MediaPlayer(media);
            mediaView.setMediaPlayer(player);
            mediaView.fitWidthProperty().bind(root.widthProperty());
            mediaView.fitHeightProperty().bind(root.heightProperty());

            player.setOnEndOfMedia(this::goToLogin);
            player.setOnError(this::goToLogin);
            media.setOnError(this::goToLogin);
            player.setAutoPlay(true);
        } catch (Exception e) {
            Platform.runLater(this::goToLogin);
        }
    }

    private void goToLogin() {
        if (finished) {
            return;
        }
        finished = true;
        if (player != null) {
            player.stop();
        }
        SceneManager.showLogin();
    }
}
