package org.example.atm.util;

import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Helper around {@link FXMLLoader} that centralizes error handling and resource lookup.
 */
public final class FxViewLoader {
    private static final Logger log = LoggerFactory.getLogger(FxViewLoader.class);

    private FxViewLoader() {
    }

    public static Parent load(String resourcePath) throws IOException {
        URL location = FxViewLoader.class.getResource(resourcePath);
        if (location == null) {
            throw new IllegalArgumentException("FXML not found: " + resourcePath);
        }
        FXMLLoader loader = new FXMLLoader(location);
        log.debug("Loading FXML {}", resourcePath);
        return loader.load();
    }
}
