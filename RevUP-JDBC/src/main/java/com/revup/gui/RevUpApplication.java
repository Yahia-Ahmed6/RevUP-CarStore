package com.revup.gui;

import com.revup.gui.navigation.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class RevUpApplication extends Application {

    @Override
    public void start(Stage stage) {
        SceneManager.init(stage);
        stage.setTitle("RevUP CarStore");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        SceneManager.showIntro();   // intro video -> login -> shell
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
