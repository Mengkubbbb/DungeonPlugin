package dev.dungeonstudio.dungeonrtp.rtp;

import dev.dungeonstudio.dungeonrtp.DungeonRtpPlugin;
import dev.dungeonstudio.dungeonrtp.config.MessageService;
import dev.dungeonstudio.dungeonrtp.config.PluginSettings;
import dev.dungeonstudio.dungeonrtp.config.WorldSetting;
import dev.dungeonstudio.dungeonrtp.util.Schedulers;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

/**
 * Picks a random spot inside a world's configured area and teleports there.
 *
 * The search is iterative and bounded: every attempt uses a fresh random
 * position, so there is no infinite loop. Each candidate chunk is loaded
 * asynchronously and inspected on its own region thread, which keeps both
 * Paper and Folia responsive.
 */
public final class RtpService {

    /** Blocks a player must never be placed on or inside. */
    private static final Set<Material> HAZARDS = EnumSet.of(
            Material.LAVA,
            Material.WATER,
            Material.FIRE,
            Material.SOUL_FIRE,
            Material.MAGMA_BLOCK,
            Material.CACTUS,
            Material.POWDER_SNOW,
            Material.SWEET_BERRY_BUSH,
            Material.COBWEB,
            Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE,
            Material.SCAFFOLDING);

    private final DungeonRtpPlugin plugin;
    private final MessageService messages;
    private final Supplier<PluginSettings> settings;

    private final Map<UUID, RtpSession> sessions = new ConcurrentHashMap<>();
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();
    private final Set<UUID> searching = ConcurrentHashMap.newKeySet();

    public RtpService(DungeonRtpPlugin plugin, MessageService messages, Supplier<PluginSettings> settings) {
        this.plugin = plugin;
        this.messages = messages;
        this.settings = settings;
    }

    public void request(Player player, WorldSetting setting) {
        World world = Bukkit.getWorld(setting.worldName());
        if (world == null) {
            messages.send(player, "rtp.world-missing", Map.of("world", setting.worldName()));
            return;
        }

        if (!player.hasPermission("dungeonrtp.use") || !player.hasPermission(setting.permission())) {
            messages.send(player, "general.no-permission");
            return;
        }

        if (sessions.containsKey(player.getUniqueId()) || searching.contains(player.getUniqueId())) {
            messages.send(player, "rtp.already");
            return;
        }

        long now = System.currentTimeMillis();
        Long until = cooldowns.get(cooldownKey(player.getUniqueId(), setting));
        if (until != null && until > now) {
            long seconds = Math.max(1, (until - now + 999) / 1000);
            messages.send(player, "rtp.cooldown", Map.of(
                    "world", setting.displayName(),
                    "seconds", Long.toString(seconds)));
            return;
        }

        searching.add(player.getUniqueId());

        int warmup = settings.get().warmupSeconds();
        if (warmup <= 0) {
            search(player, setting, world, 0);
            return;
        }

        RtpSession session = new RtpSession(player, setting, world, warmup);
        sessions.put(player.getUniqueId(), session);
        messages.send(player, "rtp.warmup", Map.of(
                "world", setting.displayName(),
                "seconds", Integer.toString(warmup)));

        session.task(Schedulers.entityTimer(plugin, player, 20L, 20L, task -> {
            RtpSession active = sessions.get(player.getUniqueId());
            if (active != session || !player.isOnline()) {
                task.cancel();
                sessions.remove(player.getUniqueId(), session);
                return;
            }

            if (session.tick() <= 0) {
                task.cancel();
                sessions.remove(player.getUniqueId(), session);
                search(player, setting, session.world(), 0);
            }
        }));
    }

    /** Cancels a warmup. */
    public void cancel(Player player, String messageKey) {
        RtpSession session = sessions.remove(player.getUniqueId());
        if (session == null) {
            return;
        }
        session.cancelTask();
        searching.remove(player.getUniqueId());
        if (messageKey != null) {
            messages.send(player, messageKey);
        }
    }

    public void handleMove(Player player, Location from, Location to) {
        if (!sessions.containsKey(player.getUniqueId()) || !settings.get().cancelOnMove()) {
            return;
        }
        boolean worldChanged = from.getWorld() == null || !from.getWorld().equals(to.getWorld());
        if (worldChanged || from.distanceSquared(to) > 0.01D) {
            cancel(player, "rtp.cancelled-move");
        }
    }

    public void handleDamage(Player player) {
        if (sessions.containsKey(player.getUniqueId()) && settings.get().cancelOnDamage()) {
            cancel(player, "rtp.cancelled-damage");
        }
    }

    public void clear(UUID playerId) {
        RtpSession session = sessions.remove(playerId);
        if (session != null) {
            session.cancelTask();
        }
        searching.remove(playerId);
        cooldowns.keySet().removeIf(key -> key.startsWith(playerId.toString()));
    }

    public void cancelAll() {
        sessions.values().forEach(RtpSession::cancelTask);
        sessions.clear();
        searching.clear();
        cooldowns.clear();
    }

    private void search(Player player, WorldSetting setting, World world, int attempt) {
        if (!player.isOnline()) {
            searching.remove(player.getUniqueId());
            return;
        }
        if (attempt >= setting.maxAttempts()) {
            searching.remove(player.getUniqueId());
            messages.send(player, "rtp.no-safe-location", Map.of("world", setting.displayName()));
            return;
        }

        WorldBorderBounds bounds = boundsOf(world, setting);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double angle = random.nextDouble(Math.PI * 2.0);
        double distance = Math.sqrt(random.nextDouble()) * bounds.radius();
        int x = (int) Math.round(bounds.centerX() + Math.cos(angle) * distance);
        int z = (int) Math.round(bounds.centerZ() + Math.sin(angle) * distance);
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        int nextAttempt = attempt + 1;

        world.getChunkAtAsync(chunkX, chunkZ, true).thenAccept(chunk ->
                Bukkit.getRegionScheduler().execute(plugin, world, chunkX, chunkZ, () -> {
                    if (!player.isOnline()) {
                        return;
                    }
                    Location safe = findSafe(world, x, z, setting);
                    if (safe == null) {
                        search(player, setting, world, nextAttempt);
                        return;
                    }
                    teleport(player, setting, safe);
                })
        ).exceptionally(error -> {
            plugin.getLogger().warning("RTP chunk load failed at " + chunkX + "," + chunkZ + ": " + error.getMessage());
            search(player, setting, world, nextAttempt);
            return null;
        });
    }

    private WorldBorderBounds boundsOf(World world, WorldSetting setting) {
        double radius = setting.radius();
        double borderRadius = (world.getWorldBorder().getSize() / 2.0) - 16.0;
        if (borderRadius > 0) {
            radius = Math.min(radius, borderRadius);
        }
        return new WorldBorderBounds(
                setting.centerX(),
                setting.centerZ(),
                Math.max(16.0, radius));
    }

    private Location findSafe(World world, int x, int z, WorldSetting setting) {
        int top = Math.min(setting.maxY(), world.getMaxHeight() - 3);
        int bottom = Math.max(setting.minY(), world.getMinHeight());

        for (int y = top; y >= bottom; y--) {
            Block ground = world.getBlockAt(x, y, z);
            Material type = ground.getType();
            if (type.isAir() || !type.isSolid() || HAZARDS.contains(type)) {
                continue;
            }

            Block feet = world.getBlockAt(x, y + 1, z);
            Block head = world.getBlockAt(x, y + 2, z);
            if (!feet.isPassable() || !head.isPassable()) {
                continue;
            }
            if (feet.isLiquid() || head.isLiquid()) {
                continue;
            }
            if (HAZARDS.contains(feet.getType()) || HAZARDS.contains(head.getType())) {
                continue;
            }

            float yaw = ThreadLocalRandom.current().nextFloat() * 360.0F;
            return new Location(world, x + 0.5D, y + 1.0D, z + 0.5D, yaw, 0.0F);
        }

        return null;
    }

    private void teleport(Player player, WorldSetting setting, Location destination) {
        player.teleportAsync(destination).thenAccept(success ->
                Schedulers.entity(plugin, player, () -> {
                    searching.remove(player.getUniqueId());
                    if (!player.isOnline()) {
                        return;
                    }
                    if (!Boolean.TRUE.equals(success)) {
                        messages.send(player, "rtp.failed");
                        return;
                    }

                    if (setting.cooldownSeconds() > 0) {
                        cooldowns.put(cooldownKey(player.getUniqueId(), setting),
                                System.currentTimeMillis() + setting.cooldownSeconds() * 1000L);
                    }
                    messages.send(player, "rtp.success", Map.of("world", setting.displayName()));
                }));
    }

    private static String cooldownKey(UUID playerId, WorldSetting setting) {
        return playerId + ":" + setting.key();
    }

    /** Kept private: the plugin only needs it to start the expiry-free search. */
    private record WorldBorderBounds(double centerX, double centerZ, double radius) {
    }
}
