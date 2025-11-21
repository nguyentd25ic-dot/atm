package org.example.atm.view;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.atm.util.FxViewLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Central point that manages the primary stage and replaces scenes when navigating between views.
 */
public final class SceneNavigator {
    private static final Logger log = LoggerFactory.getLogger(SceneNavigator.class);
    private static Stage primaryStage;

    private SceneNavigator() {
    }

    public static void init(Stage stage) {
        primaryStage = stage;
        primaryStage.setResizable(false);
    }

    public static void navigate(ViewRoute route) {
        if (primaryStage == null) {
            throw new IllegalStateException("SceneNavigator not initialized");
        }
        try {
            Parent root = FxViewLoader.load(route.fxmlPath());
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root, route.width(), route.height());
                scene.getStylesheets().add(SceneNavigator.class.getResource("/css/theme.css").toExternalForm());
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle(route.title());
            primaryStage.sizeToScene();
            primaryStage.show();
        } catch (Exception e) {
            log.error("Failed to navigate to {}", route, e);
            throw new IllegalStateException("Cannot load view " + route, e);
        }
    }
}
