package dev.dungeonstudio.dungeontpa.config;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Immutable snapshot of config.yml. */
public record PluginSettings(
        String language,
        int timeoutSeconds,
        int cooldownSeconds,
        int playersPerPage,
        Set<String> allowedWorlds,
        boolean debug) {

    public static PluginSettings from(FileConfiguration config) {
        String language = config.getString("language", "en");
        language = language == null ? "en" : language.trim().toLowerCase(Locale.ROOT);
        if (!language.equals("en") && !language.equals("th")) {
            language = "en";
        }

        int timeout = clamp(config.getInt("request.timeout-seconds", 60), 5, 600);
        int cooldown = clamp(config.getInt("request.cooldown-seconds", 10), 0, 3600);
        int perPage = clamp(config.getInt("dialogs.players-per-page", 9), 1, 21);

        List<String> worldList = config.getStringList("teleport.allowed-worlds");
        Set<String> worlds = new HashSet<>();
        for (String world : worldList) {
            if (world != null && !world.isBlank()) {
                worlds.add(world.trim());
            }
        }

        return new PluginSettings(
                language,
                timeout,
                cooldown,
                perPage,
                Collections.unmodifiableSet(worlds),
                config.getBoolean("debug", false));
    }

    public boolean isWorldAllowed(String worldName) {
        return allowedWorlds.isEmpty() || allowedWorlds.contains(worldName);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
