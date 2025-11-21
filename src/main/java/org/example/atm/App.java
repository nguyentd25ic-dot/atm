package org.example.atm;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.example.atm.view.SceneNavigator;
import org.example.atm.view.ViewRoute;

/**
 * JavaFX entry point that initializes the primary stage and delegates navigation to {@link SceneNavigator}.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneNavigator.init(primaryStage);
        SceneNavigator.navigate(ViewRoute.LOGIN);
    }

    @Override
    public void init() {
        // preload icons or configuration if necessary
    }

    @Override
    public void stop() {
        // graceful shutdown hooks for background executors or connections can be triggered here
    }

    public static void main(String[] args) {
        launch(args);
    }
}
