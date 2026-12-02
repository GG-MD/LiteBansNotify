package ru.ggmd.litebansnotify.scheduler;

import org.jetbrains.annotations.NotNull;
import ru.ggmd.litebansnotify.Main;

public interface TaskScheduler {

    void runAsync(@NotNull Runnable task);

    void runAsyncLater(@NotNull Runnable task, long delayTicks);

    static @NotNull TaskScheduler create(@NotNull Main plugin) {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer", false, TaskScheduler.class.getClassLoader());
            return new FoliaTaskScheduler(plugin);
        } catch (ClassNotFoundException e) {
            return new BukkitTaskScheduler(plugin);
        }
    }
}
