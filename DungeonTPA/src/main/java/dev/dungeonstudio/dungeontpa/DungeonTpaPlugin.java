package dev.dungeonstudio.dungeontpa;

import dev.dungeonstudio.dungeoncore.api.LicenseGuard;
import dev.dungeonstudio.dungeontpa.command.CommandRegistry;
import dev.dungeonstudio.dungeontpa.command.TpaCommand;
import dev.dungeonstudio.dungeontpa.config.MessageService;
import dev.dungeonstudio.dungeontpa.config.PluginSettings;
import dev.dungeonstudio.dungeontpa.dialog.TpaDialogs;
import dev.dungeonstudio.dungeontpa.listener.PlayerListener;
import dev.dungeonstudio.dungeontpa.request.RequestService;
import dev.dungeonstudio.dungeontpa.teleport.TpaTeleportService;
import dev.dungeonstudio.dungeontpa.util.Banner;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * DungeonTPA entry point.
 *
 * Requires DungeonCore: the license gate runs before anything is stored, so an
 * unlicensed server keeps this data folder untouched.
 */
public final class DungeonTpaPlugin extends JavaPlugin {

    private static final String WEBSITE = "https://dungeonstudio.dev";

    private final CommandRegistry commandRegistry = new CommandRegistry();

    private volatile PluginSettings settings;
    private MessageService messages;
    private RequestService requests;
    private TpaTeleportService teleportService;
    private TpaDialogs dialogs;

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
        if (requests != null) {
            requests.stop();
        }
        HandlerList.unregisterAll(this);
        getLogger().info("DungeonTPA disabled.");
    }

    private void enableFeatures() {
        requests = new RequestService(this, messages, this::settings);
        teleportService = new TpaTeleportService(this, messages, this::settings);
        dialogs = new TpaDialogs(this, requests, teleportService, messages, this::settings);
        requests.setIncomingOpener(dialogs::openIncoming);
        requests.start();

        TpaCommand command = new TpaCommand(this, dialogs, messages);
        commandRegistry.register(this, "dungeontpa", "tpa",
                "Open the teleport request menu", "/tpa [player]", List.of(), command, command);

        getServer().getPluginManager().registerEvents(new PlayerListener(requests), this);

        getLogger().info("[DungeonTPA] Status    : ENABLED");
        getLogger().info("[DungeonTPA] Commands  : /tpa");
    }

    /** Stops every feature and disables the plugin. */
    private void deactivate() {
        commandRegistry.unregisterAll();
        if (requests != null) {
            requests.stop();
        }
        HandlerList.unregisterAll(this);

        if (isEnabled()) {
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    /** /tpa is the only command; reload happens on server restart. */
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

    public String website() {
        return WEBSITE;
    }
}
