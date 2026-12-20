package dev.dungeonstudio.dungeonpay.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Commands are registered at runtime so DungeonPay can add them without
 * declaring executors in plugin.yml.
 */
public final class CommandRegistry {

    private final List<Command> registered = new ArrayList<>();

    public void register(
            Plugin plugin,
            String fallbackPrefix,
            String name,
            String description,
            String usage,
            List<String> aliases,
            CommandExecutor executor,
            TabCompleter completer) {

        DynamicCommand command = new DynamicCommand(name, description, usage, aliases);
        command.setExecutor(executor);
        if (completer != null) {
            command.setTabCompleter(completer);
        }

        CommandMap commandMap = Bukkit.getCommandMap();
        commandMap.register(fallbackPrefix, command);
        registered.add(command);
    }

    public void unregisterAll() {
        if (registered.isEmpty()) {
            return;
        }
        CommandMap commandMap = Bukkit.getCommandMap();
        for (Command command : registered) {
            command.unregister(commandMap);
        }
        registered.clear();
    }

    private static final class DynamicCommand extends Command {

        private CommandExecutor executor;
        private TabCompleter completer;

        private DynamicCommand(String name, String description, String usage, List<String> aliases) {
            super(name, description == null ? "" : description, usage == null ? "" : usage,
                    aliases == null ? Collections.emptyList() : aliases);
        }

        private void setExecutor(CommandExecutor executor) {
            this.executor = executor;
        }

        private void setTabCompleter(TabCompleter completer) {
            this.completer = completer;
        }

        @Override
        public boolean execute(CommandSender sender, String commandLabel, String[] args) {
            if (executor == null) {
                return false;
            }
            return executor.onCommand(sender, this, commandLabel, args);
        }

        @Override
        public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
            if (completer == null) {
                return Collections.emptyList();
            }
            List<String> completions = completer.onTabComplete(sender, this, alias, args);
            return completions == null ? Collections.emptyList() : completions;
        }
    }
}
