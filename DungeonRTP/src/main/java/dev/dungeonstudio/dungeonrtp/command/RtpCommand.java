package dev.dungeonstudio.dungeonrtp.command;

import dev.dungeonstudio.dungeonrtp.config.MessageService;
import dev.dungeonstudio.dungeonrtp.dialog.RtpDialogs;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

/** /rtp opens the world picker dialog. */
public final class RtpCommand implements CommandExecutor, TabCompleter {

    private final RtpDialogs dialogs;
    private final MessageService messages;

    public RtpCommand(RtpDialogs dialogs, MessageService messages) {
        this.dialogs = dialogs;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!CommandSupport.requirePlayer(messages, sender)) {
            return true;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("dungeonrtp.use")) {
            messages.send(player, "general.no-permission");
            return true;
        }

        dialogs.openWorlds(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return List.of();
    }
}
