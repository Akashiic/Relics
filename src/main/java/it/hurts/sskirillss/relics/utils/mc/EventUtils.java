package it.hurts.sskirillss.relics.utils.mc;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraftforge.common.MinecraftForge;

/**
 * Event bus helpers matching the modern NeoForge call shape ({@code post} returns the event).
 * <p>
 * Note for 1.7.10: every event class that has subscribers must expose a public no-arg constructor,
 * because the Forge bus instantiates it to build its listener list.
 */
public final class EventUtils {
    private EventUtils() {
    }

    public static <E extends Event> E post(E event) {
        MinecraftForge.EVENT_BUS.post(event);

        return event;
    }

    public static void register(Object listener) {
        MinecraftForge.EVENT_BUS.register(listener);
    }
}
