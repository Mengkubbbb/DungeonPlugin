package dev.dungeonstudio.dungeonrtp.dialog;

import dev.dungeonstudio.dungeonrtp.DungeonRtpPlugin;
import dev.dungeonstudio.dungeonrtp.config.MessageService;
import dev.dungeonstudio.dungeonrtp.config.PluginSettings;
import dev.dungeonstudio.dungeonrtp.config.WorldSetting;
import dev.dungeonstudio.dungeonrtp.rtp.RtpService;
import dev.dungeonstudio.dungeonrtp.util.Numbers;
import dev.dungeonstudio.dungeonrtp.util.Schedulers;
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
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The /rtp screen: one labelled block per configured world plus the 2x2 grid
 * of world buttons.
 */
public final class RtpDialogs {

    private final DungeonRtpPlugin plugin;
    private final RtpService rtp;
    private final MessageService messages;
    private final Supplier<PluginSettings> settings;

    public RtpDialogs(
            DungeonRtpPlugin plugin,
            RtpService rtp,
            MessageService messages,
            Supplier<PluginSettings> settings) {
        this.plugin = plugin;
        this.rtp = rtp;
        this.messages = messages;
        this.settings = settings;
    }

    public void openWorlds(Player player) {
        PluginSettings current = settings.get();
        if (current.worlds().isEmpty()) {
            messages.send(player, "rtp.no-worlds");
            return;
        }

        List<DialogBody> body = new ArrayList<>();
        body.add(DialogBody.plainMessage(messages.dialog("dialog.body.header")));

        List<ActionButton> actions = new ArrayList<>();
        for (WorldSetting setting : current.worlds().values()) {
            World world = Bukkit.getWorld(setting.worldName());
            boolean available = world != null;
            String size = Numbers.plain(setting.size());

            body.add(DialogBody.item(new ItemStack(setting.iconOrDefault())).build());
            body.add(DialogBody.plainMessage(messages.dialog("dialog.body.world", Map.of(
                    "world", setting.displayName(),
                    "size", size,
                    "description", setting.description(),
                    "status", available ? "" : messages.raw("dialog.body.world-missing")))));

            actions.add(ActionButton.create(
                    messages.dialog("dialog.button.world", Map.of("world", setting.displayName()))
                            .colorIfAbsent(available ? NamedTextColor.GREEN : NamedTextColor.DARK_GRAY),
                    messages.dialog("dialog.tooltip.world", Map.of(
                            "world", setting.displayName(),
                            "size", size,
                            "description", setting.description())),
                    220,
                    DialogAction.customClick((view, audience) -> {
                        if (audience instanceof Player p) {
                            Schedulers.entity(plugin, p, () -> select(p, setting));
                        }
                    }, callbackOptions())));
        }

        ActionButton close = ActionButton.create(messages.dialog("dialog.button.close"), null, 100, null);
        show(player, messages.dialog("dialog.title.worlds"), body, actions, close, current.dialogColumns());
    }

    private void select(Player player, WorldSetting setting) {
        if (Bukkit.getWorld(setting.worldName()) == null) {
            messages.send(player, "rtp.world-missing", Map.of("world", setting.worldName()));
            return;
        }
        rtp.request(player, setting);
    }

    // ---------------------------------------------------------------- helpers

    private void show(
            Player player,
            Component title,
            List<DialogBody> body,
            List<ActionButton> actions,
            ActionButton exitAction,
            int columns) {
        DialogBase base = DialogBase.builder(title)
                .canCloseWithEscape(true)
                .pause(false)
                .afterAction(DialogBase.DialogAfterAction.CLOSE)
                .body(body)
                .inputs(List.<DialogInput>of())
                .build();

        Dialog dialog = Dialog.create(builder -> builder
                .empty()
                .base(base)
                .type(DialogType.multiAction(actions, exitAction, Math.max(1, columns))));

        player.showDialog(dialog);
    }

    private static ClickCallback.Options callbackOptions() {
        return ClickCallback.Options.builder()
                .uses(1)
                .lifetime(Duration.ofMinutes(30))
                .build();
    }
}
