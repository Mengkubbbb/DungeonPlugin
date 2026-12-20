package dev.dungeonstudio.dungeontpa.command;

import dev.dungeonstudio.dungeontpa.config.MessageService;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Shared guards for dynamically registered commands. */
final class CommandSupport {

    private CommandSupport() {
    }

    static boolean requirePlayer(MessageService messages, CommandSender sender) {
        if (!(sender instanceof Player)) {
            messages.send(sender, "general.player-only");
            return false;
        }
        return true;
    }
}
