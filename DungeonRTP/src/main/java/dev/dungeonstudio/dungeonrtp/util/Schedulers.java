package dev.dungeonstudio.dungeonrtp.util;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

/**
 * Scheduler façade that works on both Paper and Folia.
 *
 * Paper implements the Folia scheduler API on top of its main thread, so using
 * only the regionised schedulers keeps a single code path for both platforms.
 */
public final class Schedulers {

    private Schedulers() {
    }

    public static void global(Plugin plugin, Runnable task) {
        Bukkit.getGlobalRegionScheduler().execute(plugin, task);
    }

    /** Runs off the main threads; use for the random location search. */
    public static void async(Plugin plugin, Runnable task) {
        Bukkit.getAsyncScheduler().runNow(plugin, scheduled -> task.run());
    }

    /** Runs on the thread that owns the entity (the player) on Folia. */
    public static void entity(Plugin plugin, Entity entity, Runnable task) {
        if (entity == null || !entity.isValid()) {
            return;
        }
        entity.getScheduler().run(plugin, scheduled -> task.run(), null);
    }

    public static ScheduledTask entityTimer(
            Plugin plugin,
            Entity entity,
            long initialDelayTicks,
            long periodTicks,
            java.util.function.Consumer<ScheduledTask> task) {
        return entity.getScheduler().runAtFixedRate(
                plugin,
                task,
                null,
                Math.max(1, initialDelayTicks),
                Math.max(1, periodTicks));
    }

    public static ScheduledTask asyncTimer(Plugin plugin, Runnable task, long initialDelay, long period, TimeUnit unit) {
        return Bukkit.getAsyncScheduler().runAtFixedRate(
                plugin,
                scheduled -> task.run(),
                Math.max(0, initialDelay),
                period,
                unit);
    }
}
