package dev.dungeonstudio.dungeonrtp.config;

import org.bukkit.Material;

import java.util.Locale;

/** One configurable RTP destination world. */
public record WorldSetting(
        String key,
        String worldName,
        String displayName,
        String description,
        Material icon,
        int size,
        String permission,
        int cooldownSeconds,
        int maxAttempts,
        int minY,
        int maxY,
        int centerX,
        int centerZ) {

    public double radius() {
        return size / 2.0;
    }

    public Material iconOrDefault() {
        return icon == null ? Material.GRASS_BLOCK : icon;
    }

    static Material parseIcon(String raw) {
        if (raw == null || raw.isBlank()) {
            return Material.GRASS_BLOCK;
        }
        Material material = Material.matchMaterial(raw.trim().toUpperCase(Locale.ROOT));
        if (material == null || material.isAir() || !material.isItem()) {
            return Material.GRASS_BLOCK;
        }
        return material;
    }
}
