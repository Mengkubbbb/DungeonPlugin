package dev.dungeonstudio.dungeontpa.teleport;

import dev.dungeonstudio.dungeontpa.DungeonTpaPlugin;
import dev.dungeonstudio.dungeontpa.config.MessageService;
import dev.dungeonstudio.dungeontpa.config.PluginSettings;
import dev.dungeonstudio.dungeontpa.request.TeleportRequest;
import dev.dungeonstudio.dungeontpa.request.TpaType;
import dev.dungeonstudio.dungeontpa.util.Schedulers;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.function.Supplier;

/** Performs the actual teleport once a request is accepted. */
public final class TpaTeleportService {

    private final DungeonTpaPlugin plugin;
    private final MessageService messages;
    private final Supplier<PluginSettings> settings;

    public TpaTeleportService(
            DungeonTpaPlugin plugin,
            MessageService messages,
            Supplier<PluginSettings> settings) {
        this.plugin = plugin;
        this.messages = messages;
        this.settings = settings;
    }

    public void execute(TeleportRequest request) {
        Player requester = Bukkit.getPlayer(request.senderId());
        Player target = Bukkit.getPlayer(request.targetId());
        if (requester == null || target == null) {
            Player online = requester != null ? requester : target;
            if (online != null) {
                messages.send(online, "teleport.player-offline");
            }
            return;
        }

        Player mover = request.type() == TpaType.TPA ? requester : target;
        Player anchor = request.type() == TpaType.TPA ? target : requester;

        Location destination = anchor.getLocation();
        if (destination.getWorld() == null
                || !settings.get().isWorldAllowed(destination.getWorld().getName())) {
            messages.send(requester, "teleport.world-blocked");
            messages.send(target, "teleport.world-blocked");
            return;
        }

        Schedulers.entity(plugin, mover, () -> mover.teleportAsync(destination).thenAccept(success ->
                Schedulers.entity(plugin, mover, () -> {
                    if (!mover.isOnline()) {
                        return;
                    }
                    if (!Boolean.TRUE.equals(success)) {
                        messages.send(mover, "teleport.failed");
                        return;
                    }

                    messages.send(mover, "teleport.arrived", Map.of("player", anchor.getName()));
                    if (anchor.isOnline()) {
                        Schedulers.entity(plugin, anchor, () -> messages.send(anchor, "teleport.received",
                                Map.of("player", mover.getName())));
                    }
                })));
    }
}
