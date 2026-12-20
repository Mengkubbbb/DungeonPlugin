package dev.dungeonstudio.dungeonrtp.rtp;

import dev.dungeonstudio.dungeonrtp.config.WorldSetting;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.concurrent.atomic.AtomicInteger;

/** One pending warmup before a random teleport starts. */
public final class RtpSession {

    private final Player player;
    private final WorldSetting setting;
    private final World world;
    private final AtomicInteger remaining;

    private ScheduledTask task;

    public RtpSession(Player player, WorldSetting setting, World world, int seconds) {
        this.player = player;
        this.setting = setting;
        this.world = world;
        this.remaining = new AtomicInteger(seconds);
    }

    public Player player() {
        return player;
    }

    public WorldSetting setting() {
        return setting;
    }

    public World world() {
        return world;
    }

    public int tick() {
        return remaining.decrementAndGet();
    }

    public void task(ScheduledTask task) {
        this.task = task;
    }

    public void cancelTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
