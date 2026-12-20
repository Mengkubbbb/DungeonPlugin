package dev.dungeonstudio.dungeonrtp.util;

import org.bukkit.Bukkit;

import java.util.logging.Logger;

/** Console branding and startup output. */
public final class Banner {

    private static final String WEBSITE = "https://dungeonstudio.dev";

    private Banner() {
    }

    public static void header(Logger logger, String pluginVersion, String minecraftVersion, boolean dialogApiAvailable) {
        logger.info("==================================================");
        logger.info("  DUNGEONRTP  -  Dungeon Studio");
        logger.info("==================================================");
        logger.info("");
        logger.info("Plugin      : DungeonRTP v" + pluginVersion);
        logger.info("Developer   : Dungeon Studio");
        logger.info("Website     : " + WEBSITE);
        logger.info("Minecraft   : " + minecraftVersion);
        logger.info("Server      : " + Bukkit.getName());
        logger.info("Dialog API  : " + (dialogApiAvailable ? "AVAILABLE" : "MISSING (Paper 1.21.7+ required)"));
        logger.info("");
    }

    public static void dialogApiMissing(Logger logger) {
        logger.severe("[DungeonRTP] The native Dialog API is not available on this server.");
        logger.severe("[DungeonRTP] DungeonRTP requires Paper 1.21.7+ (or a Folia build with the Dialog API).");
        logger.severe("[DungeonRTP] Status : DISABLED");
        logger.severe("[DungeonRTP] Website: " + WEBSITE);
    }
}
