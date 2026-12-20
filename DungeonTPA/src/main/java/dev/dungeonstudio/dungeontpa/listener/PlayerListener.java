package dev.dungeonstudio.dungeontpa.listener;

import dev.dungeonstudio.dungeontpa.request.RequestService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

/** Drops pending requests when a player leaves. */
public final class PlayerListener implements Listener {

    private final RequestService requests;

    public PlayerListener(RequestService requests) {
        this.requests = requests;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        requests.clear(event.getPlayer().getUniqueId());
    }
}
