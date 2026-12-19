package it.hurts.sskirillss.relics.utils.mc;

import it.hurts.sskirillss.relics.Relics;

import java.awt.Desktop;
import java.net.URI;

/**
 * Opens a link in the system browser (modern {@code Util.getPlatform().openUri}).
 */
public final class LinkUtils {
    private LinkUtils() {
    }

    public static void open(URI uri) {
        try {
            if (Desktop.isDesktopSupported())
                Desktop.getDesktop().browse(uri);
        } catch (Exception e) {
            Relics.LOGGER.warn("Could not open {}", uri, e);
        }
    }

    public static void open(String uri) {
        try {
            open(new URI(uri));
        } catch (Exception e) {
            Relics.LOGGER.warn("Invalid link {}", uri, e);
        }
    }
}
