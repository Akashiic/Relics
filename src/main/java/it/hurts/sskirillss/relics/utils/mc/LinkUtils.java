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
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri);

                return;
            }
        } catch (Exception e) {
            Relics.LOGGER.warn("Could not open {} through java.awt.Desktop", uri, e);
        }

        // Many Linux desktops have no AWT Desktop support: the Discord and documentation buttons did nothing there.
        // LWJGL's own opener (xdg-open and the usual browsers) is what the modern client relies on as well.
        try {
            if (!org.lwjgl.Sys.openURL(uri.toString()))
                Relics.LOGGER.warn("Could not open {}", uri);
        } catch (Throwable e) {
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
