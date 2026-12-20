package it.hurts.sskirillss.relics.network;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import it.hurts.sskirillss.relics.Relics;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Per-side task queues drained at the start of each server/client tick, so packet handlers never
 * touch the world from a network thread.
 */
public final class MainThreadExecutor {
    private static final Queue<Runnable> SERVER = new ConcurrentLinkedQueue<>();
    private static final Queue<Runnable> CLIENT = new ConcurrentLinkedQueue<>();

    private MainThreadExecutor() {
    }

    public static void submit(Side side, Runnable task) {
        (side.isClient() ? CLIENT : SERVER).add(task);
    }

    public static void clearServer() {
        SERVER.clear();
    }

    private static void drain(Queue<Runnable> queue) {
        Runnable task;

        while ((task = queue.poll()) != null) {
            try {
                task.run();
            } catch (Exception e) {
                Relics.LOGGER.error("Error while handling a Relics packet", e);
            }
        }
    }

    public static class Events {
        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.START)
                drain(SERVER);
        }

        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.START)
                drain(CLIENT);
        }
    }
}
