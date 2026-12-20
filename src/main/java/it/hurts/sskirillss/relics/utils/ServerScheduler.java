package it.hurts.sskirillss.relics.utils;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

@EventBusSubscriber
public class ServerScheduler {
    private static final Deque<ScheduledTask> allTasksQueue = new LinkedList<>();
    private static final List<ScheduledTask> allTasks = new ArrayList<>();

    public static ScheduledTask schedule(int ticks, Runnable task) {
        var scheduled = new ScheduledTask(ticks, task);

        allTasksQueue.add(scheduled);

        return scheduled;
    }

    @SubscribeEvent
    public static void serverTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.START)
            return;

        while (!allTasksQueue.isEmpty()) {
            var task = allTasksQueue.removeFirst();

            allTasks.add(task);
        }

        allTasks.removeIf(ScheduledTask::tick);
    }

    /**
     * Called from {@code Relics#serverStopped}.
     */
    public static void reset() {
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

            if (ticks == 0) {
                // A task outlives the tick that scheduled it (its entity may be gone by now): one failure must not stop
                // the server tick, nor the other tasks in the list.
                try {
                    task.run();
                } catch (Exception e) {
                    it.hurts.sskirillss.relics.Relics.LOGGER.error("Error in a scheduled Relics task", e);
                }
            }

            return --ticks < 0;
        }
    }
}