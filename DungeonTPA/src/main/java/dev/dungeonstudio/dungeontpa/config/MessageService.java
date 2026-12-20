package dev.dungeonstudio.dungeontpa.config;

import dev.dungeonstudio.dungeontpa.DungeonTpaPlugin;
import dev.dungeonstudio.dungeontpa.util.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/** Loads messages_<lang>.yml from the plugin folder and formats it. */
public final class MessageService {

    private static final String FALLBACK_LANGUAGE = "en";

    private final DungeonTpaPlugin plugin;

    private YamlConfiguration messages = new YamlConfiguration();
    private YamlConfiguration fallback = new YamlConfiguration();
    private Component prefix = Component.empty();
    private String language = FALLBACK_LANGUAGE;

    public MessageService(DungeonTpaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load(String requestedLanguage) {
        this.language = requestedLanguage;
        this.fallback = readFile(FALLBACK_LANGUAGE, true);
        this.messages = requestedLanguage.equals(FALLBACK_LANGUAGE)
                ? fallback
                : readFile(requestedLanguage, false);
        this.prefix = Text.mm(rawOrDefault("prefix", ""));
    }

    public String language() {
        return language;
    }

    public String raw(String key) {
        String value = messages.getString(key);
        if (value == null) {
            value = fallback.getString(key);
        }
        return value == null ? key : value;
    }

    private String rawOrDefault(String key, String defaultValue) {
        String value = messages.getString(key);
        if (value == null) {
            value = fallback.getString(key);
        }
        return value == null ? defaultValue : value;
    }

    public Component component(String key, Map<String, String> placeholders) {
        String template = raw(key);
        if (placeholders.isEmpty()) {
            return Text.mm(template);
        }
        return Text.mm(template, Text.placeholders(placeholders));
    }

    public Component component(String key) {
        return Text.mm(raw(key));
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(prefix.append(component(key, placeholders)));
    }

    public void send(CommandSender sender, String key) {
        sender.sendMessage(prefix.append(component(key)));
    }

    /** Sends a prebuilt line (for clickable chat components) with the prefix. */
    public void send(CommandSender sender, Component line) {
        sender.sendMessage(prefix.append(line));
    }

    /** Dialog titles and labels must be plain components (no prefix). */
    public Component dialog(String key, Map<String, String> placeholders) {
        return component(key, placeholders);
    }

    public Component dialog(String key) {
        return component(key);
    }

    private YamlConfiguration readFile(String languageCode, boolean quiet) {
        String fileName = "messages_" + languageCode + ".yml";
        File file = new File(plugin.getDataFolder(), fileName);

        if (!file.exists()) {
            try {
                plugin.saveResource(fileName, false);
            } catch (IllegalArgumentException exception) {
                if (!quiet) {
                    plugin.getLogger().warning("No bundled " + fileName + "; using English messages.");
                }
            }
        }

        if (!file.exists()) {
            return new YamlConfiguration();
        }

        YamlConfiguration configuration = new YamlConfiguration();
        configuration.options().parseComments(true);
        try {
            configuration.load(file);
        } catch (IOException | InvalidConfigurationException exception) {
            plugin.getLogger().warning("Could not read " + fileName + ": " + exception.getMessage());
        }
        return configuration;
    }
}
