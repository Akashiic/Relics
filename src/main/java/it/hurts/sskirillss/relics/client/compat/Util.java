package it.hurts.sskirillss.relics.client.compat;

import net.minecraft.client.Minecraft;
import org.lwjgl.Sys;

/**
 * Modern {@code net.minecraft.Util}: the millisecond clock and opening links.
 */
public final class Util {
    private static final Platform PLATFORM = new Platform();

    private Util() {
    }

    public static long getMillis() {
        return Minecraft.getSystemTime();
    }

    public static Platform getPlatform() {
        return PLATFORM;
    }

    public static final class Platform {
        public void openUri(String uri) {
            Sys.openURL(uri);
        }

        public void openUri(java.net.URI uri) {
            Sys.openURL(uri.toString());
        }
    }
}
