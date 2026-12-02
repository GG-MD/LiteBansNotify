package ru.ggmd.litebansnotify.scheduler;

import org.jetbrains.annotations.NotNull;
import ru.ggmd.litebansnotify.Main;

public class BukkitTaskScheduler implements TaskScheduler {

    private final Main plugin;

    public BukkitTaskScheduler(@NotNull Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public void runAsync(@NotNull Runnable task) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, task);
    }

    @Override
    public void runAsyncLater(@NotNull Runnable task, long delayTicks) {
        plugin.getServer().getScheduler().runTaskLaterAsynchronously(plugin, task, delayTicks);
    }
}
