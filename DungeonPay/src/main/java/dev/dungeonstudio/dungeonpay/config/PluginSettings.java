package dev.dungeonstudio.dungeonpay.config;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.Locale;

/** Immutable snapshot of config.yml. */
public record PluginSettings(
        String language,
        double confirmThreshold,
        double minimumAmount,
        int playersPerPage,
        boolean debug) {

    public static PluginSettings from(FileConfiguration config) {
        String language = config.getString("language", "en");
        language = language == null ? "en" : language.trim().toLowerCase(Locale.ROOT);
        if (!language.equals("en") && !language.equals("th")) {
            language = "en";
        }

        double threshold = config.getDouble("economy.confirm-threshold", 10000D);
        if (!Double.isFinite(threshold) || threshold < 0D) {
            threshold = 10000D;
        }

        double minimum = config.getDouble("economy.minimum-amount", 1D);
        if (!Double.isFinite(minimum) || minimum <= 0D) {
            minimum = 1D;
        }

        int perPage = Math.max(1, Math.min(21, config.getInt("dialogs.players-per-page", 9)));

        return new PluginSettings(
                language,
                threshold,
                minimum,
                perPage,
                config.getBoolean("debug", false));
    }
}
