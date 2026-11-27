package it.hurts.sskirillss.relics.utils;

import it.hurts.sskirillss.relics.Relics;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.gameevent.TickEvent;

import cpw.mods.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.event.world.WorldEvent;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

@EventBusSubscriber(side = Side.CLIENT)
public class ClientScheduler {
    private static final Deque<ScheduledTask> allTasksQueue = new LinkedList<>();
    private static final List<ScheduledTask> allTasks = new ArrayList<>();

    public static ScheduledTask schedule(int ticks, Runnable task) {
        var scheduled = new ScheduledTask(ticks, task);

        allTasksQueue.add(scheduled);

        return scheduled;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        while (!allTasksQueue.isEmpty()) {
            var task = allTasksQueue.removeFirst();

            allTasks.add(task);
        }

        allTasks.removeIf(ScheduledTask::tick);
    }

    @SubscribeEvent
    public static void onLevelUnload(WorldEvent.Unload event) {
        if (!event.world.isRemote)
            return;

        allTasks.clear();
        allTasksQueue.clear();
    }

    @SubscribeEvent
    public static void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        allTasks.clear();
        allTasksQueue.clear();
    }

    public static class ScheduledTask {
        private int ticks;
        private final Runnable task;
        private boolean cancelled;

        public ScheduledTask(int ticks, Runnable task) {
            this.ticks = ticks;
            this.task = task;
        }

        public void cancel() {
            cancelled = true;
        }

        public boolean tick() {
            if (cancelled)
                return true;

            if (ticks == 0)
                task.run();

            return --ticks < 0;
        }
    }
}