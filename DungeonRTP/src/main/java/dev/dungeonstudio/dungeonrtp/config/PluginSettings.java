package dev.dungeonstudio.dungeonrtp.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Immutable snapshot of config.yml. */
public record PluginSettings(
        String language,
        int warmupSeconds,
        boolean cancelOnMove,
        boolean cancelOnDamage,
        int maxAttempts,
        int defaultMinY,
        int defaultMaxY,
        int dialogColumns,
        Map<String, WorldSetting> worlds,
        boolean debug) {

    public static PluginSettings from(FileConfiguration config) {
        String language = config.getString("language", "en");
        language = language == null ? "en" : language.trim().toLowerCase(Locale.ROOT);
        if (!language.equals("en") && !language.equals("th")) {
            language = "en";
        }

        int warmup = clamp(config.getInt("rtp.warmup-seconds", 3), 0, 300);
        boolean cancelOnMove = config.getBoolean("rtp.cancel-on-move", true);
        boolean cancelOnDamage = config.getBoolean("rtp.cancel-on-damage", true);
        int maxAttempts = clamp(config.getInt("rtp.max-attempts", 24), 1, 200);
        int defaultMinY = config.getInt("rtp.default-min-y", -64);
        int defaultMaxY = config.getInt("rtp.default-max-y", 320);
        int columns = clamp(config.getInt("dialogs.columns", 2), 1, 4);

        Map<String, WorldSetting> worlds = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection("worlds");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                ConfigurationSection entry = section.getConfigurationSection(key);
                if (entry == null || !entry.getBoolean("enabled", true)) {
                    continue;
                }

                String worldName = entry.getString("world", key);
                worldName = worldName == null || worldName.isBlank() ? key : worldName.trim();
                String displayName = entry.getString("display-name", key);
                String description = entry.getString("description", "");
                int size = clamp(entry.getInt("size", 10_000), 256, 1_000_000);
                String permission = entry.getString("permission", "dungeonrtp.world." + key);
                int cooldown = clamp(entry.getInt("cooldown-seconds", 60), 0, 86_400);
                int attempts = clamp(entry.getInt("max-attempts", maxAttempts), 1, 200);
                int minY = entry.getInt("min-y", defaultMinY);
                int maxY = entry.getInt("max-y", defaultMaxY);

                worlds.put(key, new WorldSetting(
                        key,
                        worldName,
                        displayName == null || displayName.isBlank() ? key : displayName,
                        description == null ? "" : description,
                        WorldSetting.parseIcon(entry.getString("icon")),
                        size,
                        permission == null ? "dungeonrtp.world." + key : permission,
                        cooldown,
                        attempts,
                        Math.min(minY, maxY),
                        Math.max(minY, maxY),
                        entry.getInt("center-x", 0),
                        entry.getInt("center-z", 0)));
            }
        }

        return new PluginSettings(
                language,
                warmup,
                cancelOnMove,
                cancelOnDamage,
                maxAttempts,
                defaultMinY,
                defaultMaxY,
                columns,
                Collections.unmodifiableMap(worlds),
                config.getBoolean("debug", false));
    }

    public WorldSetting world(String key) {
        return worlds.get(key);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
