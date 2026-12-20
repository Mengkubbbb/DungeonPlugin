package dev.dungeonstudio.dungeontpa.command;

import dev.dungeonstudio.dungeontpa.config.MessageService;
import dev.dungeonstudio.dungeontpa.dialog.TpaDialogs;
import dev.dungeonstudio.dungeontpa.DungeonTpaPlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** /tpa and /tpa <player>. */
public final class TpaCommand implements CommandExecutor, TabCompleter {

    private final DungeonTpaPlugin plugin;
    private final TpaDialogs dialogs;
    private final MessageService messages;

    public TpaCommand(DungeonTpaPlugin plugin, TpaDialogs dialogs, MessageService messages) {
        this.plugin = plugin;
        this.dialogs = dialogs;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!CommandSupport.requirePlayer(messages, sender)) {
            return true;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("dungeontpa.use")) {
            messages.send(player, "general.no-permission");
            return true;
        }

        if (args.length == 0) {
            dialogs.openPlayerList(player);
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null || !target.isOnline()) {
            messages.send(player, "general.player-not-found", Map.of("player", args[0]));
            return true;
        }
        if (target.getUniqueId().equals(player.getUniqueId())) {
            messages.send(player, "request.self");
            return true;
        }

        dialogs.openTypePicker(player, target.getUniqueId(), target.getName());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !(sender instanceof Player player)) {
            return List.of();
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> names = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getUniqueId().equals(player.getUniqueId())) {
                continue;
            }
            if (online.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                names.add(online.getName());
            }
        }
        return names;
    }
}
