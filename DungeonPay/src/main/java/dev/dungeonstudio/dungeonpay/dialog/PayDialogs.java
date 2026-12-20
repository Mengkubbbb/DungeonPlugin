package dev.dungeonstudio.dungeonpay.dialog;

import dev.dungeonstudio.dungeonpay.DungeonPayPlugin;
import dev.dungeonstudio.dungeonpay.config.MessageService;
import dev.dungeonstudio.dungeonpay.config.PluginSettings;
import dev.dungeonstudio.dungeonpay.economy.EconomyService;
import dev.dungeonstudio.dungeonpay.util.Money;
import dev.dungeonstudio.dungeonpay.util.Schedulers;
import dev.dungeonstudio.dungeonpay.util.Text;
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
 * DungeonPay screens as native Minecraft Dialogs: the player card list, the
 * amount form and the large-payment confirmation.
 */
public final class PayDialogs {

    private final DungeonPayPlugin plugin;
    private final EconomyService economy;
    private final MessageService messages;
    private final Supplier<PluginSettings> settings;

    public PayDialogs(
            DungeonPayPlugin plugin,
            EconomyService economy,
            MessageService messages,
            Supplier<PluginSettings> settings) {
        this.plugin = plugin;
        this.economy = economy;
        this.messages = messages;
        this.settings = settings;
    }

    // ------------------------------------------------------------- player list

    public void openPlayerList(Player viewer) {
        openPlayerList(viewer, 0);
    }

    public void openPlayerList(Player viewer, int page) {
        if (!economy.available() && !economy.setup()) {
            messages.send(viewer, "pay.economy-missing");
            return;
        }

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
                            Schedulers.entity(plugin, p, () -> openAmount(p, targetId, targetName));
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
                List.of(), actions, exit, 3);
    }

    // ----------------------------------------------------------------- amount

    public void openAmount(Player viewer, UUID targetId, String targetName) {
        Component body = messages.dialog("dialog.body.amount", Map.of(
                "player", targetName,
                "balance", economy.format(economy.balance(viewer))));

        List<DialogInput> inputs = List.of(
                DialogInput.text("amount", messages.dialog("dialog.label.amount"))
                        .maxLength(16)
                        .width(220)
                        .build());

        ActionButton pay = ActionButton.create(
                messages.dialog("dialog.button.pay"),
                null,
                140,
                DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    String raw = view == null ? "" : view.getText("amount");
                    Schedulers.entity(plugin, p, () -> submitAmount(p, targetId, targetName, raw));
                }, callbackOptions()));

        ActionButton cancel = actionButton(messages.dialog("dialog.button.cancel"), NamedTextColor.GRAY, 110,
                p -> openPlayerList(p, 0));

        show(viewer, messages.dialog("dialog.title.amount", Map.of("player", targetName)),
                List.of(DialogBody.plainMessage(body)), inputs, List.of(pay), cancel, 2);
    }

    private void submitAmount(Player viewer, UUID targetId, String targetName, String raw) {
        Double parsed = Money.parse(raw);
        if (parsed == null) {
            messages.send(viewer, "pay.invalid-amount");
            return;
        }

        PluginSettings current = settings.get();
        if (parsed < current.minimumAmount()) {
            messages.send(viewer, "pay.minimum", Map.of("amount", economy.format(current.minimumAmount())));
            return;
        }

        Player target = Bukkit.getPlayer(targetId);
        if (target == null || !target.isOnline()) {
            messages.send(viewer, "pay.offline", Map.of("player", targetName));
            return;
        }
        if (target.getUniqueId().equals(viewer.getUniqueId())) {
            messages.send(viewer, "pay.self");
            return;
        }
        if (!economy.has(viewer, parsed)) {
            messages.send(viewer, "pay.insufficient", Map.of("amount", economy.format(parsed)));
            return;
        }

        if (parsed >= current.confirmThreshold()) {
            openConfirm(viewer, targetId, targetName, parsed);
            return;
        }

        transfer(viewer, target, parsed);
    }

    // ---------------------------------------------------------------- confirm

    public void openConfirm(Player viewer, UUID targetId, String targetName, double amount) {
        Component body = messages.dialog("dialog.body.confirm", Map.of(
                "player", targetName,
                "amount", economy.format(amount)));

        ActionButton confirm = ActionButton.create(
                messages.dialog("dialog.button.confirm"),
                null,
                140,
                DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof Player p)) {
                        return;
                    }
                    Schedulers.entity(plugin, p, () -> {
                        Player target = Bukkit.getPlayer(targetId);
                        if (target == null || !target.isOnline()) {
                            messages.send(p, "pay.offline", Map.of("player", targetName));
                            return;
                        }
                        transfer(p, target, amount);
                    });
                }, callbackOptions()));

        ActionButton cancel = actionButton(messages.dialog("dialog.button.cancel"), NamedTextColor.GRAY, 110,
                p -> openAmount(p, targetId, targetName));

        DialogType type = DialogType.confirmation(confirm, cancel);
        show(viewer, messages.dialog("dialog.title.confirm"), List.of(DialogBody.plainMessage(body)),
                List.of(), type);
    }

    // --------------------------------------------------------------- transfer

    private void transfer(Player sender, Player target, double amount) {
        if (sender.getUniqueId().equals(target.getUniqueId())) {
            messages.send(sender, "pay.self");
            return;
        }
        if (!economy.has(sender, amount)) {
            messages.send(sender, "pay.insufficient", Map.of("amount", economy.format(amount)));
            return;
        }
        if (!economy.transfer(sender, target, amount)) {
            messages.send(sender, "pay.failed");
            return;
        }

        String formatted = economy.format(amount);
        messages.send(sender, "pay.sent", Map.of("player", target.getName(), "amount", formatted));
        Schedulers.entity(plugin, target, () -> messages.send(target, "pay.received",
                Map.of("player", sender.getName(), "amount", formatted)));
    }

    // ---------------------------------------------------------------- helpers

    private void show(
            Player player,
            Component title,
            List<DialogBody> body,
            List<DialogInput> inputs,
            List<ActionButton> actions,
            ActionButton exitAction,
            int columns) {
        DialogType type = DialogType.multiAction(actions, exitAction, Math.max(1, columns));
        show(player, title, body, inputs, type);
    }

    private void show(
            Player player,
            Component title,
            List<DialogBody> body,
            List<DialogInput> inputs,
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

    private static ClickCallback.Options callbackOptions() {
        return ClickCallback.Options.builder()
                .uses(1)
                .lifetime(Duration.ofMinutes(30))
                .build();
    }
}
