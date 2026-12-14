package com.quang.tft;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Hẹn giờ chạy một việc sau N tick (dùng cho hiệu ứng tạm thời). */
@Mod.EventBusSubscriber(modid = TftMod.MODID)
public class Timed {
    private record Task(long dueTick, Runnable action) {}

    private static final List<Task> TASKS = new ArrayList<>();
    private static long counter = 0;

    public static void runLater(int ticks, Runnable action) {
        TASKS.add(new Task(counter + Math.max(1, ticks), action));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        counter++;
        if (TASKS.isEmpty()) return;
        List<Task> due = new ArrayList<>();
        Iterator<Task> it = TASKS.iterator();
        while (it.hasNext()) {
            Task task = it.next();
            if (task.dueTick() <= counter) {
                due.add(task);
                it.remove();
            }
        }
        for (Task task : due) {
            try {
                task.action().run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
