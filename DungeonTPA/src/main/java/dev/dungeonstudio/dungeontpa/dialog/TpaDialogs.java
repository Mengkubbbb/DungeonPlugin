package dev.dungeonstudio.dungeontpa.dialog;

import dev.dungeonstudio.dungeontpa.DungeonTpaPlugin;
import dev.dungeonstudio.dungeontpa.config.MessageService;
import dev.dungeonstudio.dungeontpa.config.PluginSettings;
import dev.dungeonstudio.dungeontpa.request.RequestService;
import dev.dungeonstudio.dungeontpa.request.TeleportRequest;
import dev.dungeonstudio.dungeontpa.request.TpaType;
import dev.dungeonstudio.dungeontpa.teleport.TpaTeleportService;
import dev.dungeonstudio.dungeontpa.util.Schedulers;
import dev.dungeonstudio.dungeontpa.util.Text;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Every DungeonTPA screen is a native Minecraft Dialog: player cards, the
 * TPA/TPAHere choice, the confirmation page and the incoming request dialog.
 */
public final class TpaDialogs {

    private final DungeonTpaPlugin plugin;
    private final RequestService requests;
    private final TpaTeleportService teleport;
    private final MessageService messages;
    private final Supplier<PluginSettings> settings;

    public TpaDialogs(
            DungeonTpaPlugin plugin,
            RequestService requests,
            TpaTeleportService teleport,
            MessageService messages,
            Supplier<PluginSettings> settings) {
        this.plugin = plugin;
        this.requests = requests;
        this.teleport = teleport;
        this.messages = messages;
        this.settings = settings;
    }

    // ------------------------------------------------------------- player list

    public void openPlayerList(Player viewer) {
        openPlayerList(viewer, 0);
    }

    public void openPlayerList(Player viewer, int page) {
        List<Player> others = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!online.getUniqueId().equals(viewer.getUniqueId())) {
                others.add(online);
            }
        }
        others.sort(Comparator.comparing(Player::getName, String.CASE_INSENSITIVE_ORDER));

        if (others.isEmpty()) {
            messages.send(viewer, "list.empty");
            return;
        }

        int perPage = settings.get().playersPerPage();
        int pages = Math.max(1, (int) Math.ceil(others.size() / (double) perPage));
        int pageIndex = Math.max(0, Math.min(page, pages - 1));
        int from = pageIndex * perPage;
        int to = Math.min(others.size(), from + perPage);
        List<Player> slice = others.subList(from, to);

        Component body = messages.dialog("dialog.body.players", Map.of(
                "count", Integer.toString(others.size()),
                "page", Integer.toString(pageIndex + 1),
                "pages", Integer.toString(pages)));

        List<ActionButton> actions = new ArrayList<>();
        for (Player target : slice) {
            UUID targetId = target.getUniqueId();
            String targetName = target.getName();
            actions.add(ActionButton.create(
                    Text.playerLabel(targetName),
                    messages.dialog("dialog.tooltip.player", Map.of("player", targetName)),
                    150,
                    DialogAction.customClick((view, audience) -> {
                        if (audience instanceof Player p) {
                            Schedulers.entity(plugin, p, () -> openTypePicker(p, targetId, targetName));
                        }
                    }, callbackOptions())));
        }

        if (pageIndex > 0) {
            actions.add(actionButton(messages.dialog("dialog.button.previous"), NamedTextColor.GRAY, 110,
                    p -> openPlayerList(p, pageIndex - 1)));
        }
        if (pageIndex < pages - 1) {
            actions.add(actionButton(messages.dialog("dialog.button.next"), NamedTextColor.GRAY, 110,
                    p -> openPlayerList(p, pageIndex + 1)));
        }

        ActionButton exit = ActionButton.create(messages.dialog("dialog.button.close"), null, 100, null);
        show(viewer, messages.dialog("dialog.title.players"), List.of(DialogBody.plainMessage(body)),
                actions, exit, 3);
    }

    // ------------------------------------------------------------- type picker

    public void openTypePicker(Player viewer, UUID targetId, String targetName) {
        Component body = messages.dialog("dialog.body.type", Map.of("player", targetName));

        List<ActionButton> actions = List.of(
                actionButton(messages.dialog("dialog.button.tpa"), NamedTextColor.GREEN, 150,
                        p -> openConfirm(p, targetId, targetName, TpaType.TPA)),
                actionButton(messages.dialog("dialog.button.tpahere"), NamedTextColor.AQUA, 150,
                        p -> openConfirm(p, targetId, targetName, TpaType.TPA_HERE)));

        ActionButton back = backButton(p -> openPlayerList(p, 0));
        show(viewer, messages.dialog("dialog.title.type"), List.of(DialogBody.plainMessage(body)),
                actions, back, 2);
    }

    // ---------------------------------------------------------------- confirm

    public void openConfirm(Player viewer, UUID targetId, String targetName, TpaType type) {
        Component body = messages.dialog("dialog.body.confirm", Map.of(
                "player", targetName,
                "type", messages.raw(type.messageKey())));

        ActionButton confirm = ActionButton.create(
                messages.dialog("dialog.button.confirm"),
                null,
                140,
                DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    Schedulers.entity(plugin, p, () -> submit(p, targetId, targetName, type));
                }, callbackOptions()));

        ActionButton cancel = actionButton(messages.dialog("dialog.button.cancel"), NamedTextColor.GRAY, 110,
                p -> openTypePicker(p, targetId, targetName));

        DialogType dialogType = DialogType.confirmation(confirm, cancel);
        show(viewer, messages.dialog("dialog.title.confirm"), List.of(DialogBody.plainMessage(body)),
                List.of(), dialogType);
    }

    private void submit(Player viewer, UUID targetId, String targetName, TpaType type) {
        Player target = Bukkit.getPlayer(targetId);
        if (target == null || !target.isOnline()) {
            messages.send(viewer, "general.player-not-found", Map.of("player", targetName));
            return;
        }
        if (target.getUniqueId().equals(viewer.getUniqueId())) {
            messages.send(viewer, "request.self");
            return;
        }
        requests.submit(viewer, target, type);
    }

    // ------------------------------------------------------------- incoming

    public void openIncoming(Player target, UUID senderId) {
        TeleportRequest request = requests.find(target, senderId);
        if (request == null) {
            messages.send(target, "request.not-found");
            return;
        }

        Component body = messages.dialog("dialog.body.incoming", Map.of(
                "player", request.senderName(),
                "type", messages.raw(request.type().messageKey())));

        ActionButton accept = ActionButton.create(
                messages.dialog("dialog.button.accept"),
                null,
                140,
                DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    Schedulers.entity(plugin, p, () -> {
                        TeleportRequest accepted = requests.accept(p, request.senderId());
                        if (accepted == null) {
                            messages.send(p, "request.not-found");
                            return;
                        }
                        teleport.execute(accepted);
                    });
                }, callbackOptions()));

        ActionButton deny = ActionButton.create(
                messages.dialog("dialog.button.deny"),
                null,
                140,
                DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    Schedulers.entity(plugin, p, () -> {
                        if (!requests.deny(p, request.senderId())) {
                            messages.send(p, "request.not-found");
                        }
                    });
                }, callbackOptions()));

        DialogType dialogType = DialogType.confirmation(accept, deny);
        show(target, messages.dialog("dialog.title.incoming"), List.of(DialogBody.plainMessage(body)),
                List.of(), dialogType);
    }

    // ---------------------------------------------------------------- helpers

    private void show(
            Player player,
            Component title,
            List<DialogBody> body,
            List<ActionButton> actions,
            ActionButton exitAction,
            int columns) {
        show(player, title, body, List.of(),
                DialogType.multiAction(actions, exitAction, Math.max(1, columns)));
    }

    private void show(Player player, Component title, List<DialogBody> body, List<DialogInput> inputs,
                      DialogType type) {
        DialogBase base = DialogBase.builder(title)
                .canCloseWithEscape(true)
                .pause(false)
                .afterAction(DialogBase.DialogAfterAction.CLOSE)
                .body(body)
                .inputs(inputs)
                .build();

        Dialog dialog = Dialog.create(builder -> builder
                .empty()
                .base(base)
                .type(type));

        player.showDialog(dialog);
    }

    private ActionButton actionButton(Component label, NamedTextColor color, int width, Consumer<Player> onClick) {
        return ActionButton.create(
                label.colorIfAbsent(color),
                null,
                width,
                DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player player) {
                        Schedulers.entity(plugin, player, () -> onClick.accept(player));
                    }
                }, callbackOptions()));
    }

    private ActionButton backButton(Consumer<Player> onClick) {
        return ActionButton.create(
                messages.dialog("dialog.button.back"),
                null,
                110,
                DialogAction.customClick((view, audience) -> {
                    if (audience instanceof Player p) {
                        Schedulers.entity(plugin, p, () -> onClick.accept(p));
                    }
                }, callbackOptions()));
    }

    private static ClickCallback.Options callbackOptions() {
        return ClickCallback.Options.builder()
                .uses(1)
                .lifetime(Duration.ofMinutes(30))
                .build();
    }
}
