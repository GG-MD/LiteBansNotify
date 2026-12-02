package ru.ggmd.litebansnotify.scheduler;

import org.jetbrains.annotations.NotNull;
import ru.ggmd.litebansnotify.Main;

import java.util.concurrent.TimeUnit;

public class FoliaTaskScheduler implements TaskScheduler {

    private final Main plugin;

    public FoliaTaskScheduler(@NotNull Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public void runAsync(@NotNull Runnable task) {
        plugin.getServer().getAsyncScheduler().runNow(plugin, scheduledTask -> task.run());
    }

    @Override
    public void runAsyncLater(@NotNull Runnable task, long delayTicks) {
        plugin.getServer().getAsyncScheduler().runDelayed(plugin, scheduledTask -> task.run(), Math.max(1L, delayTicks) * 50L, TimeUnit.MILLISECONDS);
    }
}
