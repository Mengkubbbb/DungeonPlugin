package dev.dungeonstudio.dungeonrtp;

import dev.dungeonstudio.dungeoncore.api.LicenseGuard;
import dev.dungeonstudio.dungeonrtp.command.CommandRegistry;
import dev.dungeonstudio.dungeonrtp.command.RtpCommand;
import dev.dungeonstudio.dungeonrtp.config.MessageService;
import dev.dungeonstudio.dungeonrtp.config.PluginSettings;
import dev.dungeonstudio.dungeonrtp.dialog.RtpDialogs;
import dev.dungeonstudio.dungeonrtp.listener.PlayerListener;
import dev.dungeonstudio.dungeonrtp.rtp.RtpService;
import dev.dungeonstudio.dungeonrtp.util.Banner;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * DungeonRTP entry point.
 *
 * Worlds, sizes, attempts, cooldowns and messages all come from config.yml.
 * Requires DungeonCore: the license gate runs before anything is stored.
 */
public final class DungeonRtpPlugin extends JavaPlugin {

    private static final String WEBSITE = "https://dungeonstudio.dev";

    private final CommandRegistry commandRegistry = new CommandRegistry();

    private volatile PluginSettings settings;
    private MessageService messages;
    private RtpService rtpService;
    private RtpDialogs dialogs;

    @Override
    public void onEnable() {
        if (!LicenseGuard.ensure(this)) {
            return;
        }

        saveDefaultConfig();

        settings = PluginSettings.from(getConfig());
        messages = new MessageService(this);
        messages.load(settings.language());

        boolean dialogApi = dialogApiAvailable();
        Banner.header(getLogger(), pluginVersion(), minecraftVersion(), dialogApi);

        if (!dialogApi) {
            Banner.dialogApiMissing(getLogger());
            deactivate();
            return;
        }

        enableFeatures();
    }

    @Override
    public void onDisable() {
        commandRegistry.unregisterAll();
        if (rtpService != null) {
            rtpService.cancelAll();
        }
        HandlerList.unregisterAll(this);
        getLogger().info("DungeonRTP disabled.");
    }

    private void enableFeatures() {
        rtpService = new RtpService(this, messages, this::settings);
        dialogs = new RtpDialogs(this, rtpService, messages, this::settings);

        RtpCommand command = new RtpCommand(dialogs, messages);
        commandRegistry.register(this, "dungeonrtp", "rtp",
                "Open the random teleport menu", "/rtp", List.of(), command, command);

        getServer().getPluginManager().registerEvents(new PlayerListener(rtpService), this);

        getLogger().info("[DungeonRTP] Status    : ENABLED");
        getLogger().info("[DungeonRTP] Worlds    : " + String.join(", ", settings.worlds().keySet()));
        getLogger().info("[DungeonRTP] Commands  : /rtp");
    }

    /** Stops every feature and disables the plugin. */
    private void deactivate() {
        commandRegistry.unregisterAll();
        if (rtpService != null) {
            rtpService.cancelAll();
        }
        HandlerList.unregisterAll(this);

        if (isEnabled()) {
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    public void reloadAll() {
        reloadConfig();
        settings = PluginSettings.from(getConfig());
        messages.load(settings.language());
        getLogger().info("Configuration reloaded (language: " + messages.language() + ").");
    }

    private boolean dialogApiAvailable() {
        try {
            Class.forName("io.papermc.paper.dialog.Dialog");
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }

    private String pluginVersion() {
        return getPluginMeta().getVersion();
    }

    private String minecraftVersion() {
        return Bukkit.getMinecraftVersion();
    }

    public PluginSettings settings() {
        return settings;
    }

    public MessageService messages() {
        return messages;
    }

    public RtpService rtpService() {
        return rtpService;
    }

    public String website() {
        return WEBSITE;
    }
}
