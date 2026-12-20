package dev.dungeonstudio.dungeonrtp.listener;

import dev.dungeonstudio.dungeonrtp.rtp.RtpService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/** Cancels pending warmups on movement, damage and logout. */
public final class PlayerListener implements Listener {

    private final RtpService rtp;

    public PlayerListener(RtpService rtp) {
        this.rtp = rtp;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        rtp.handleMove(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            rtp.handleDamage(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        rtp.clear(event.getPlayer().getUniqueId());
    }
}
