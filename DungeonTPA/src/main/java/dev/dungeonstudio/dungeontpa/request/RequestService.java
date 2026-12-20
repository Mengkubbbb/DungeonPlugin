package dev.dungeonstudio.dungeontpa.request;

import dev.dungeonstudio.dungeontpa.DungeonTpaPlugin;
import dev.dungeonstudio.dungeontpa.config.MessageService;
import dev.dungeonstudio.dungeontpa.config.PluginSettings;
import dev.dungeonstudio.dungeontpa.util.Schedulers;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Keeps pending requests, enforces the anti-spam cooldown and expires requests
 * that were never answered.
 */
public final class RequestService {

    private final DungeonTpaPlugin plugin;
    private final MessageService messages;
    private final Supplier<PluginSettings> settings;

    /** target uuid -> sender uuid -> request */
    private final Map<UUID, Map<UUID, TeleportRequest>> pending = new ConcurrentHashMap<>();
    private final Map<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    private IncomingOpener opener;
    private ScheduledTask cleanup;

    public RequestService(
            DungeonTpaPlugin plugin,
            MessageService messages,
            Supplier<PluginSettings> settings) {
        this.plugin = plugin;
        this.messages = messages;
        this.settings = settings;
    }

    /** Opens the accept/deny dialog for the target player. */
    public interface IncomingOpener {
        void open(Player target, UUID senderId);
    }

    public void setIncomingOpener(IncomingOpener opener) {
        this.opener = opener;
    }

    public void start() {
        cleanup = Schedulers.asyncTimer(plugin, this::expire, 10, 10, TimeUnit.SECONDS);
    }

    public void stop() {
        if (cleanup != null) {
            cleanup.cancel();
            cleanup = null;
        }
        pending.clear();
        cooldowns.clear();
    }

    public TeleportRequest find(Player target, UUID senderId) {
        Map<UUID, TeleportRequest> requests = pending.get(target.getUniqueId());
        return requests == null ? null : requests.get(senderId);
    }

    public void submit(Player sender, Player target, TpaType type) {
        PluginSettings current = settings.get();
        long now = System.currentTimeMillis();

        if (!sender.hasPermission("dungeontpa.bypass.cooldown")) {
            Long until = cooldowns.get(sender.getUniqueId());
            if (until != null && until > now) {
                long seconds = Math.max(1, (until - now + 999) / 1000);
                messages.send(sender, "request.cooldown", Map.of("seconds", Long.toString(seconds)));
                return;
            }
        }

        TeleportRequest request = new TeleportRequest(
                sender.getUniqueId(),
                sender.getName(),
                target.getUniqueId(),
                target.getName(),
                type,
                now);

        pending.computeIfAbsent(target.getUniqueId(), key -> new ConcurrentHashMap<>())
                .put(sender.getUniqueId(), request);

        if (current.cooldownSeconds() > 0) {
            cooldowns.put(sender.getUniqueId(), now + current.cooldownSeconds() * 1000L);
        }

        messages.send(sender, "request.sent", Map.of(
                "player", target.getName(),
                "type", messages.raw(type.messageKey())));
        notifyIncoming(target, request);
    }

    public TeleportRequest accept(Player target, UUID senderId) {
        TeleportRequest request = remove(target.getUniqueId(), senderId);
        if (request == null) {
            return null;
        }

        messages.send(target, "request.accepted", Map.of("player", request.senderName()));
        Player sender = Bukkit.getPlayer(senderId);
        if (sender != null) {
            Schedulers.entity(plugin, sender, () -> messages.send(sender, "request.accepted-other",
                    Map.of("player", request.targetName())));
        }
        return request;
    }

    public boolean deny(Player target, UUID senderId) {
        TeleportRequest request = remove(target.getUniqueId(), senderId);
        if (request == null) {
            return false;
        }

        messages.send(target, "request.denied", Map.of("player", request.senderName()));
        Player sender = Bukkit.getPlayer(senderId);
        if (sender != null) {
            Schedulers.entity(plugin, sender, () -> messages.send(sender, "request.denied-other",
                    Map.of("player", request.targetName())));
        }
        return true;
    }

    /** Removes every request the player sent or received (on quit). */
    public void clear(UUID playerId) {
        pending.remove(playerId);
        pending.values().forEach(requests -> requests.remove(playerId));
        cooldowns.remove(playerId);
    }

    public void cancelAll() {
        pending.clear();
        cooldowns.clear();
    }

    private TeleportRequest remove(UUID targetId, UUID senderId) {
        Map<UUID, TeleportRequest> requests = pending.get(targetId);
        if (requests == null) {
            return null;
        }
        TeleportRequest request = requests.remove(senderId);
        if (requests.isEmpty()) {
            pending.remove(targetId, requests);
        }
        return request;
    }

    private void notifyIncoming(Player target, TeleportRequest request) {
        Component line = messages.component("request.received", Map.of(
                        "player", request.senderName(),
                        "type", messages.raw(request.type().messageKey())))
                .append(Component.text(" ", NamedTextColor.GRAY))
                .append(openButton(request));
        messages.send(target, line);
    }

    private Component openButton(TeleportRequest request) {
        ClickCallback.Options options = ClickCallback.Options.builder()
                .uses(1)
                .lifetime(Duration.ofMinutes(5))
                .build();

        return messages.dialog("request.open-button")
                .clickEvent(ClickEvent.callback(audience -> {
                    if (!(audience instanceof Player player)) {
                        return;
                    }
                    Schedulers.entity(plugin, player, () -> {
                        IncomingOpener current = opener;
                        if (current != null) {
                            current.open(player, request.senderId());
                        }
                    });
                }, options))
                .hoverEvent(HoverEvent.showText(messages.dialog("request.open-hover")));
    }

    private void expire() {
        long now = System.currentTimeMillis();
        long timeout = settings.get().timeoutSeconds() * 1000L;

        pending.forEach((targetId, requests) -> {
            requests.entrySet().removeIf(entry -> {
                TeleportRequest request = entry.getValue();
                if (now - request.createdAt() < timeout) {
                    return false;
                }
                Player sender = Bukkit.getPlayer(request.senderId());
                if (sender != null) {
                    Schedulers.entity(plugin, sender, () -> messages.send(sender, "request.expired",
                            Map.of("player", request.targetName())));
                }
                return true;
            });
            if (requests.isEmpty()) {
                pending.remove(targetId, requests);
            }
        });
    }
}
