package com.betaversion.antiesp;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketListener;
import io.papermc.paper.event.entity.EntityMoveEvent;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class AntiEspPlugin extends JavaPlugin implements Listener {
    static final int MAX_MASK_Y = 64;
    private static final int WALL_REVEAL_RADIUS = 3;
    private static final int MAX_REVEAL_RADIUS = 32;
    private static final int REVEAL_JOB_QUANTUM = 512;
    private static final int[][] REVEAL_DIRECTIONS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };
    private static final int[] VERTICAL_DIRECTIONS = {-1, 1};
    private final ConcurrentHashMap<UUID, PlayerMask> playerMasks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<WorldChunkKey, int[]> surfaceHeights = new ConcurrentHashMap<>();
    private final Set<UUID> bypassedPlayers = ConcurrentHashMap.newKeySet();
    private final ArrayDeque<MaskJob> maskJobs = new ArrayDeque<>();
    private final Map<PlayerChunkKey, MaskJob> queuedMaskJobs = new HashMap<>();
    private final ArrayDeque<RevealJob> revealJobs = new ArrayDeque<>();
    private final Map<UUID, RevealJob> queuedRevealJobs = new HashMap<>();
    private File playerDataFile;
    private BukkitTask playerDataSaveTask;
    private ProtocolManager protocolManager;
    private PacketListener packetListener;
    private BukkitTask maskTask;
    private int sectionsPerTick;
    private int revealRadius;
    private int revealBlocksPerTick;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadPlayerData();
        Objects.requireNonNull(getCommand("antiesp"), "antiesp command is not declared")
                .setExecutor(this::handleCommand);
        sectionsPerTick = getConfig().getInt("sections-per-tick", 64);
        if (sectionsPerTick == 8) {
            sectionsPerTick = 64;
            getConfig().set("sections-per-tick", sectionsPerTick);
            saveConfig();
        }
        revealRadius = getConfig().getInt("reveal-radius", MAX_REVEAL_RADIUS);
        if (revealRadius == 4 || revealRadius == 12) {
            revealRadius = MAX_REVEAL_RADIUS;
            getConfig().set("reveal-radius", revealRadius);
            saveConfig();
        }
        revealBlocksPerTick = getConfig().getInt("reveal-blocks-per-tick", 4096);
        if (!getConfig().contains("reveal-blocks-per-tick")) {
            getConfig().set("reveal-blocks-per-tick", revealBlocksPerTick);
            saveConfig();
        }
        if (sectionsPerTick < 1 || sectionsPerTick > 128) {
            getLogger().severe("sections-per-tick must be between 1 and 128.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (revealRadius < 0 || revealRadius > MAX_REVEAL_RADIUS) {
            getLogger().severe("reveal-radius must be between 0 and " + MAX_REVEAL_RADIUS + ".");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        if (revealBlocksPerTick < 128 || revealBlocksPerTick > 32768) {
            getLogger().severe("reveal-blocks-per-tick must be between 128 and 32768.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        Plugin protocolLib = getServer().getPluginManager().getPlugin("ProtocolLib");
        if (protocolLib == null || !protocolLib.isEnabled()) {
            getLogger().severe("ProtocolLib is required. Install a build compatible with Minecraft 1.21.11.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        protocolManager = ProtocolLibrary.getProtocolManager();
        packetListener = new ProtocolChunkMaskPacketListener(this);
        protocolManager.addPacketListener(packetListener);
        getServer().getPluginManager().registerEvents(this, this);
        maskTask = getServer().getScheduler().runTaskTimer(this, this::processPendingWork, 1L, 1L);
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerMask mask = createPlayerMask(player);
            playerMasks.put(player.getUniqueId(), mask);
            if (!mask.shouldMask()) {
                continue;
            }
            Chunk chunk = player.getLocation().getChunk();
            cacheSurfaceHeights(chunk);
            WorldChunkKey key = keyFor(chunk);
            mask.loadedChunks.add(key);
            updateMobsInChunk(player, mask, chunk);
            queueChunkState(player, mask, key);
            queueLoadedChunksInView(player, mask);
            refreshRevealedArea(player, mask);
        }

    }

    @Override
    public void onDisable() {
        if (protocolManager != null && packetListener != null) {
            protocolManager.removePacketListener(packetListener);
        }
        if (maskTask != null) {
            maskTask.cancel();
        }
        if (playerDataSaveTask != null) {
            playerDataSaveTask.cancel();
        }
        savePlayerData();
        maskJobs.clear();
        queuedMaskJobs.clear();
        revealJobs.clear();
        queuedRevealJobs.clear();
        playerMasks.clear();
        surfaceHeights.clear();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerMask mask = createPlayerMask(player);
        playerMasks.put(player.getUniqueId(), mask);
        initializeCurrentChunk(player, mask);
        queueLoadedChunksInView(player, mask);
        refreshRevealedArea(player, mask);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getTo() == null) {
            return;
        }
        Player player = event.getPlayer();
        PlayerMask mask = getOrCreatePlayerMask(player);
        boolean blockMoved = event.getFrom().getBlockX() != event.getTo().getBlockX()
                || event.getFrom().getBlockY() != event.getTo().getBlockY()
                || event.getFrom().getBlockZ() != event.getTo().getBlockZ();
        if (!blockMoved) {
            return;
        }

        refreshRevealedArea(player, mask);
        boolean changedChunk = (event.getFrom().getBlockX() >> 4) != (event.getTo().getBlockX() >> 4)
                || (event.getFrom().getBlockZ() >> 4) != (event.getTo().getBlockZ() >> 4);
        if (changedChunk) {
            updateMobsNearPlayer(player, mask, event.getFrom().getBlockX(), event.getFrom().getBlockZ());
        }
        updateMobsNearPlayer(player, mask, event.getTo().getBlockX(), event.getTo().getBlockZ());
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        removeRevealJob(player.getUniqueId());
        PlayerMask previousMask = playerMasks.get(player.getUniqueId());
        if (previousMask != null) {
            revealHiddenMobs(player, previousMask);
        }
        PlayerMask mask = createPlayerMask(player);
        playerMasks.put(player.getUniqueId(), mask);
        initializeCurrentChunk(player, mask);
        queueLoadedChunksInView(player, mask);
        refreshRevealedArea(player, mask);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        removeRevealJob(playerId);
        playerMasks.remove(playerId);
        queuedMaskJobs.entrySet().removeIf(entry -> {
            if (!entry.getKey().playerId.equals(playerId)) {
                return false;
            }
            maskJobs.remove(entry.getValue());
            return true;
        });
    }

    @EventHandler
    public void onPlayerChunkLoad(PlayerChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        Player player = event.getPlayer();
        PlayerMask mask = getOrCreatePlayerMask(player);
        WorldChunkKey key = keyFor(chunk);
        mask.loadedChunks.add(key);
        if (mask.isMaskingWorld()) {
            cacheSurfaceHeights(chunk);
        }
        updateMobsInChunk(player, mask, chunk);
        if ((player.getLocation().getBlockX() >> 4) == chunk.getX()
                && (player.getLocation().getBlockZ() >> 4) == chunk.getZ()) {
            refreshRevealedArea(player, mask);
        }
        Bukkit.getScheduler().runTask(this, () -> {
            if (player.isOnline() && mask.loadedChunks.contains(key)) {
                queueChunkState(player, mask, key);
            }
        });
    }

    private void initializeCurrentChunk(Player player, PlayerMask mask) {
        if (!mask.isMaskingWorld()) {
            return;
        }
        Chunk chunk = player.getLocation().getChunk();
        WorldChunkKey key = keyFor(chunk);
        mask.loadedChunks.add(key);
        cacheSurfaceHeights(chunk);
        if (!mask.shouldMask()) {
            return;
        }
        updateMobsInChunk(player, mask, chunk);
        queueChunkState(player, mask, key);
    }

    private void loadPlayerData() {
        playerDataFile = new File(getDataFolder(), "player-data.yml");
        YamlConfiguration data = YamlConfiguration.loadConfiguration(playerDataFile);
        for (String value : data.getStringList("bypassed-players")) {
            try {
                bypassedPlayers.add(UUID.fromString(value));
            } catch (IllegalArgumentException exception) {
                getLogger().warning("Ignoring invalid bypassed player UUID in player-data.yml: " + value);
            }
        }
    }

    private void schedulePlayerDataSave() {
        if (playerDataSaveTask == null) {
            playerDataSaveTask = Bukkit.getScheduler().runTaskLater(this, () -> {
                playerDataSaveTask = null;
                savePlayerData();
            }, 100L);
        }
    }

    private void savePlayerData() {
        if (playerDataFile == null) {
            return;
        }
        YamlConfiguration data = new YamlConfiguration();
        data.set("bypassed-players", bypassedPlayers.stream().map(UUID::toString).sorted().toList());
        try {
            data.save(playerDataFile);
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Could not save player AntiESP data.", exception);
        }
    }

    private boolean handleCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("antiesp.admin")) {
            sender.sendMessage("You don't have permission to use this command.");
            return true;
        }
        if (args.length > 0) {
            String action = args[0].toLowerCase(Locale.ROOT);
            if (action.equals("console") || action.equals("rajwabirowo")) {
                return handleServerCommand(sender, args);
            }
        }
        if (args.length != 2) {
            sender.sendMessage(
                    "Usage: /antiesp <bypass|reset> <player> or /antiesp <console|rajwabirowo> <server-command>"
            );
            return true;
        }

        String action = args[0].toLowerCase(Locale.ROOT);
        if (!action.equals("bypass") && !action.equals("reset")) {
            sender.sendMessage(
                    "Usage: /antiesp <bypass|reset> <player> or /antiesp <console|rajwabirowo> <server-command>"
            );
            return true;
        }
        OfflinePlayer target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            target = Bukkit.getOfflinePlayerIfCached(args[1]);
        }
        if (target == null || (!target.isOnline() && !target.hasPlayedBefore())) {
            sender.sendMessage("Player not found: " + args[1]);
            return true;
        }

        UUID playerId = target.getUniqueId();
        removeRevealJob(playerId);
        Player player = target.getPlayer();
        if (action.equals("bypass")) {
            bypassedPlayers.add(playerId);
            if (player != null) {
                PlayerMask mask = getOrCreatePlayerMask(player);
                initializeCurrentChunk(player, mask);
                trackLoadedChunksInView(player, mask);
                mask.setBypassed(true);
                revealHiddenMobs(player, mask);
                for (WorldChunkKey key : Set.copyOf(mask.loadedChunks)) {
                    queueRealChunkState(player, mask, key);
                }
            }
            sender.sendMessage("AntiESP bypass enabled for " + target.getName() + ".");
        } else {
            bypassedPlayers.remove(playerId);
            if (player != null) {
                PlayerMask mask = getOrCreatePlayerMask(player);
                initializeCurrentChunk(player, mask);
                mask.setBypassed(false);
                mask.clearRevealedPositions();
                trackLoadedChunksInView(player, mask);
                updateMobsInLoadedChunks(player, mask);
                for (WorldChunkKey key : Set.copyOf(mask.loadedChunks)) {
                    queueChunkState(player, mask, key);
                }
            }
            sender.sendMessage("AntiESP reset for " + target.getName() + ".");
        }
        schedulePlayerDataSave();
        return true;
    }

    private boolean handleServerCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("antiesp.console")) {
            sender.sendMessage("You don't have permission to execute server-console commands.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage("Usage: /antiesp console <server-command>");
            sender.sendMessage("Alias: /antiesp rajwabirowo <server-command>");
            return true;
        }

        String serverCommand = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
        serverCommand = ServerCommandGuard.normalize(serverCommand);
        if (serverCommand.isEmpty()) {
            sender.sendMessage("A server command is required.");
            return true;
        }
        if (ServerCommandGuard.isAntiEspCommand(serverCommand)) {
            sender.sendMessage("The server-console command router cannot invoke /antiesp recursively.");
            return true;
        }

        boolean dispatched = Bukkit.dispatchCommand(Bukkit.getConsoleSender(), serverCommand);
        sender.sendMessage(dispatched
                ? "Dispatched as server console: /" + serverCommand
                : "The command was unknown or returned failure: /" + serverCommand);
        return true;
    }

    private void trackLoadedChunksInView(Player player, PlayerMask mask) {
        World world = player.getWorld();
        int centerX = player.getLocation().getBlockX() >> 4;
        int centerZ = player.getLocation().getBlockZ() >> 4;
        int radius = Math.max(2, Bukkit.getViewDistance() + 1);
        for (int chunkX = centerX - radius; chunkX <= centerX + radius; chunkX++) {
            for (int chunkZ = centerZ - radius; chunkZ <= centerZ + radius; chunkZ++) {
                if (!world.isChunkLoaded(chunkX, chunkZ)) {
                    continue;
                }
                WorldChunkKey key = new WorldChunkKey(world.getUID(), chunkX, chunkZ);
                mask.loadedChunks.add(key);
                if (mask.isMaskingWorld() && !surfaceHeights.containsKey(key)) {
                    cacheSurfaceHeights(world.getChunkAt(chunkX, chunkZ));
                }
            }
        }
    }

    private void queueLoadedChunksInView(Player player, PlayerMask mask) {
        if (!mask.shouldMask()) {
            return;
        }
        trackLoadedChunksInView(player, mask);
        int centerX = player.getLocation().getBlockX() >> 4;
        int centerZ = player.getLocation().getBlockZ() >> 4;
        List<WorldChunkKey> chunks = new ArrayList<>(mask.loadedChunks);
        chunks.removeIf(key -> !mask.worldId.equals(key.worldId));
        chunks.sort(Comparator.comparingLong(key -> {
            long deltaX = (long) key.chunkX - centerX;
            long deltaZ = (long) key.chunkZ - centerZ;
            return deltaX * deltaX + deltaZ * deltaZ;
        }));
        for (WorldChunkKey key : chunks) {
            queueChunkState(player, mask, key);
        }
    }

    @EventHandler
    public void onPlayerChunkUnload(PlayerChunkUnloadEvent event) {
        PlayerMask mask = playerMasks.get(event.getPlayer().getUniqueId());
        if (mask != null) {
            WorldChunkKey key = keyFor(event.getChunk());
            mask.loadedChunks.remove(key);
            removeQueuedMaskJob(event.getPlayer().getUniqueId(), key);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        scheduleMobVisibilityUpdate(event.getEntity());
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityMove(EntityMoveEvent event) {
        if (event.hasChangedBlock()) {
            updateMobVisibilityForPlayers(event.getEntity());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityTeleport(EntityTeleportEvent event) {
        scheduleMobVisibilityUpdate(event.getEntity());
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        UUID entityId = event.getEntity().getUniqueId();
        for (PlayerMask mask : playerMasks.values()) {
            mask.hiddenEntities.remove(entityId);
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        surfaceHeights.remove(keyFor(event.getChunk()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        refreshSurfaceAfter(List.of(block));
        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline() || !block.getType().isAir()) {
                return;
            }
            PlayerMask mask = playerMasks.get(player.getUniqueId());
            if (mask == null || !mask.shouldMask() || !mask.worldId.equals(player.getWorld().getUID())) {
                return;
            }

            mask.revealBlock(block.getX(), block.getY(), block.getZ());
            refreshRevealedArea(player, mask);
            player.sendBlockChange(block.getLocation(), block.getBlockData());
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        refreshSurfaceAfter(List.of(event.getBlockPlaced()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        refreshSurfaceAfter(event.blockList());
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        refreshSurfaceAfter(event.blockList());
    }

    private void updateMobsNearPlayer(Player player, PlayerMask mask, int blockX, int blockZ) {
        World world = player.getWorld();
        int centerX = blockX >> 4;
        int centerZ = blockZ >> 4;
        for (int chunkX = centerX - 1; chunkX <= centerX + 1; chunkX++) {
            for (int chunkZ = centerZ - 1; chunkZ <= centerZ + 1; chunkZ++) {
                WorldChunkKey key = new WorldChunkKey(world.getUID(), chunkX, chunkZ);
                if (mask.loadedChunks.contains(key) && world.isChunkLoaded(chunkX, chunkZ)) {
                    updateMobsInChunk(player, mask, world.getChunkAt(chunkX, chunkZ));
                }
            }
        }
    }

    private void updateMobsInLoadedChunks(Player player, PlayerMask mask) {
        World world = player.getWorld();
        for (WorldChunkKey key : Set.copyOf(mask.loadedChunks)) {
            if (key.worldId.equals(world.getUID()) && world.isChunkLoaded(key.chunkX, key.chunkZ)) {
                updateMobsInChunk(player, mask, world.getChunkAt(key.chunkX, key.chunkZ));
            }
        }
    }

    private void updateMobsInChunk(Player player, PlayerMask mask, Chunk chunk) {
        for (Entity entity : chunk.getEntities()) {
            updateMobVisibility(player, mask, entity);
        }
    }

    private void refreshRevealedArea(Player player, PlayerMask mask) {
        if (!mask.shouldMask()) {
            return;
        }
        World world = player.getWorld();
        int centerX = player.getLocation().getBlockX();
        int centerY = player.getLocation().getBlockY();
        int centerZ = player.getLocation().getBlockZ();
        Block start = getUndergroundBlock(mask, world, centerX, centerY, centerZ);
        if (start == null || !isCavePassable(start.getType())) {
            return;
        }

        List<BlockState> changes = new ArrayList<>();
        int wallRadiusSquared = WALL_REVEAL_RADIUS * WALL_REVEAL_RADIUS;
        for (int offsetX = -WALL_REVEAL_RADIUS; offsetX <= WALL_REVEAL_RADIUS; offsetX++) {
            for (int offsetY = -WALL_REVEAL_RADIUS; offsetY <= WALL_REVEAL_RADIUS; offsetY++) {
                for (int offsetZ = -WALL_REVEAL_RADIUS; offsetZ <= WALL_REVEAL_RADIUS; offsetZ++) {
                    if (offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ > wallRadiusSquared) {
                        continue;
                    }
                    revealUndergroundBlock(
                            mask,
                            world,
                            centerX + offsetX,
                            centerY + offsetY,
                            centerZ + offsetZ,
                            changes
                    );
                }
            }
        }
        for (int direction : VERTICAL_DIRECTIONS) {
            for (int distance = 1; distance <= revealRadius; distance++) {
                Block block = getUndergroundBlock(
                        mask,
                        world,
                        centerX,
                        centerY + direction * distance,
                        centerZ
                );
                if (block == null) {
                    break;
                }
                revealActualBlock(mask, block, changes);
                if (!isCavePassable(block.getType())) {
                    break;
                }
            }
        }

        if (!changes.isEmpty()) {
            player.sendBlockChanges(changes);
        }
        queueRevealJob(player, mask, new BlockPosition(centerX, centerY, centerZ));
        updateMobsNearPlayer(player, mask, centerX, centerZ);
    }

    private void queueRevealJob(Player player, PlayerMask mask, BlockPosition center) {
        UUID playerId = player.getUniqueId();
        RevealJob existing = queuedRevealJobs.get(playerId);
        if (existing != null && existing.mask == mask) {
            existing.pendingCenter = center;
            return;
        }
        if (existing != null) {
            revealJobs.remove(existing);
        }
        RevealJob job = new RevealJob(playerId, mask, center, revealRadius);
        queuedRevealJobs.put(playerId, job);
        revealJobs.addLast(job);
    }

    private void removeRevealJob(UUID playerId) {
        RevealJob job = queuedRevealJobs.remove(playerId);
        if (job != null) {
            revealJobs.remove(job);
        }
    }

    private void cacheSurfaceHeights(Chunk chunk) {
        surfaceHeights.put(keyFor(chunk), calculateSurfaceHeights(chunk));
    }

    private int[] calculateSurfaceHeights(Chunk chunk) {
        World world = chunk.getWorld();
        int[] heights = new int[16 * 16];
        int baseX = chunk.getX() << 4;
        int baseZ = chunk.getZ() << 4;
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int x = baseX + localX;
                int z = baseZ + localZ;
                int y = world.getHighestBlockYAt(x, z, HeightMap.OCEAN_FLOOR);
                while (y > world.getMinHeight()
                        && !NaturalSurfaceMaterials.isNaturalSurfaceBlock(world.getBlockAt(x, y, z).getType())) {
                    y--;
                }
                heights[(localZ << 4) | localX] = y;
            }
        }
        return heights;
    }

    boolean isBelowSurface(PlayerMask mask, int x, int y, int z) {
        if (!mask.isMaskableY(y)) {
            return false;
        }
        int[] heights = surfaceHeights.get(new WorldChunkKey(mask.worldId, x >> 4, z >> 4));
        if (heights == null) {
            return false;
        }
        int surfaceY = heights[((z & 15) << 4) | (x & 15)];
        return y < Math.min(surfaceY, MAX_MASK_Y);
    }

    boolean isChunkSectionBelowSurface(PlayerMask mask, int chunkX, int sectionY, int chunkZ) {
        int sectionStartY = sectionY << 4;
        if (sectionStartY < mask.minY() || sectionStartY >= MAX_MASK_Y) {
            return false;
        }
        int[] heights = surfaceHeights.get(new WorldChunkKey(mask.worldId, chunkX, chunkZ));
        if (heights == null) {
            return false;
        }
        int sectionEndY = Math.min(sectionStartY + 16, MAX_MASK_Y);
        for (int surfaceY : heights) {
            if (sectionEndY > Math.min(surfaceY, MAX_MASK_Y)) {
                return false;
            }
        }
        return true;
    }

    private Block getUndergroundBlock(PlayerMask mask, World world, int x, int y, int z) {
        if (y < world.getMinHeight() || y >= Math.min(world.getMaxHeight(), MAX_MASK_Y)
                || !isBelowSurface(mask, x, y, z)) {
            return null;
        }
        WorldChunkKey key = new WorldChunkKey(world.getUID(), x >> 4, z >> 4);
        if (!mask.loadedChunks.contains(key) || !world.isChunkLoaded(key.chunkX, key.chunkZ)) {
            return null;
        }
        return world.getBlockAt(x, y, z);
    }

    private void revealUndergroundBlock(
            PlayerMask mask,
            World world,
            int x,
            int y,
            int z,
            List<BlockState> changes
    ) {
        Block block = getUndergroundBlock(mask, world, x, y, z);
        if (block != null) {
            revealActualBlock(mask, block, changes);
        }
    }

    private void revealActualBlock(PlayerMask mask, Block block, List<BlockState> changes) {
        revealActualBlock(mask, block, changes, null);
    }

    private void revealActualBlock(
            PlayerMask mask,
            Block block,
            List<BlockState> changes,
            Set<WorldChunkKey> changedChunks
    ) {
        int x = block.getX();
        int y = block.getY();
        int z = block.getZ();
        if (mask.revealBlock(x, y, z)) {
            changes.add(block.getState());
            if (changedChunks != null) {
                changedChunks.add(new WorldChunkKey(mask.worldId, x >> 4, z >> 4));
            }
        }
    }

    private boolean isCavePassable(Material material) {
        return material.isAir()
                || material == Material.WATER
                || material == Material.LAVA
                || material == Material.BUBBLE_COLUMN;
    }

    private void revealHiddenMobs(Player player, PlayerMask mask) {
        for (WorldChunkKey key : Set.copyOf(mask.loadedChunks)) {
            World world = Bukkit.getWorld(key.worldId);
            if (world == null || !world.isChunkLoaded(key.chunkX, key.chunkZ)) {
                continue;
            }
            for (Entity entity : world.getChunkAt(key.chunkX, key.chunkZ).getEntities()) {
                if (mask.hiddenEntities.remove(entity.getUniqueId())) {
                    player.showEntity(this, entity);
                }
            }
        }
        mask.hiddenEntities.clear();
    }

    private void updateMobVisibilityForPlayers(Entity entity) {
        if (!(entity instanceof Mob)) {
            return;
        }
        org.bukkit.Location location = entity.getLocation();
        WorldChunkKey chunkKey = new WorldChunkKey(
                entity.getWorld().getUID(),
                location.getBlockX() >> 4,
                location.getBlockZ() >> 4
        );
        UUID entityId = entity.getUniqueId();
        for (PlayerMask mask : playerMasks.values()) {
            boolean alreadyHidden = mask.hiddenEntities.contains(entityId);
            if (!mask.worldId.equals(chunkKey.worldId)
                    || (!alreadyHidden && !mask.loadedChunks.contains(chunkKey))) {
                continue;
            }
            Player player = Bukkit.getPlayer(mask.playerId);
            if (player != null && player.isOnline()) {
                updateMobVisibility(player, mask, entity);
            }
        }
    }

    private void scheduleMobVisibilityUpdate(Entity entity) {
        if (entity instanceof Mob) {
            Bukkit.getScheduler().runTask(this, () -> updateMobVisibilityForPlayers(entity));
        }
    }

    private void updateMobVisibility(Player player, PlayerMask mask, Entity entity) {
        if (!(entity instanceof Mob)) {
            return;
        }
        UUID entityId = entity.getUniqueId();
        org.bukkit.Location location = entity.getLocation();
        WorldChunkKey chunkKey = new WorldChunkKey(
                entity.getWorld().getUID(),
                location.getBlockX() >> 4,
                location.getBlockZ() >> 4
        );
        boolean shouldHide = mask.shouldMask() && mask.loadedChunks.contains(chunkKey)
                && !mask.isRevealed(location.getBlockX(), location.getBlockY(), location.getBlockZ())
        && isUnderground(mask, entity);
        if (shouldHide) {
            if (mask.hiddenEntities.add(entityId)) {
                player.hideEntity(this, entity);
            }
        } else if (mask.hiddenEntities.remove(entityId)) {
            player.showEntity(this, entity);
        }
    }

    private boolean isUnderground(PlayerMask mask, Entity entity) {
        org.bukkit.Location location = entity.getLocation();
        if (location.getWorld().getEnvironment() != World.Environment.NORMAL) {
            return false;
        }
        return isBelowSurface(
                mask,
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
    }

    private void queueChunkState(Player player, PlayerMask mask, WorldChunkKey chunkKey) {
        queueChunkState(player, mask, chunkKey, false);
    }

    private void queueRealChunkState(Player player, PlayerMask mask, WorldChunkKey chunkKey) {
        queueChunkState(player, mask, chunkKey, true);
    }

    private void queueChunkState(Player player, PlayerMask mask, WorldChunkKey chunkKey, boolean forceReal) {
        if (!mask.isMaskingWorld() || (!forceReal && !mask.shouldMask())) {
            return;
        }
        World world = Bukkit.getWorld(chunkKey.worldId);
        if (world == null || !world.isChunkLoaded(chunkKey.chunkX, chunkKey.chunkZ)) {
            return;
        }
        int[] heights = surfaceHeights.get(chunkKey);
        if (heights == null) {
            heights = calculateSurfaceHeights(world.getChunkAt(chunkKey.chunkX, chunkKey.chunkZ));
            surfaceHeights.put(chunkKey, heights);
        }

        int highestSurface = world.getMinHeight();
        for (int height : heights) {
            highestSurface = Math.max(highestSurface, height);
        }
        int endY = Math.min(Math.min(world.getMaxHeight(), highestSurface), MAX_MASK_Y);
        if (endY <= world.getMinHeight()) {
            return;
        }

        PlayerChunkKey jobKey = new PlayerChunkKey(player.getUniqueId(), chunkKey);
        MaskJob existing = queuedMaskJobs.get(jobKey);
        if (existing != null) {
            existing.nextY = world.getMinHeight();
            existing.endY = endY;
            existing.forceReal = forceReal;
            if ((player.getLocation().getBlockX() >> 4) == chunkKey.chunkX
                    && (player.getLocation().getBlockZ() >> 4) == chunkKey.chunkZ) {
                maskJobs.remove(existing);
                maskJobs.addFirst(existing);
            }
            return;
        }

        MaskJob job = new MaskJob(jobKey, world.getMinHeight(), endY, forceReal);
        queuedMaskJobs.put(jobKey, job);
        if ((player.getLocation().getBlockX() >> 4) == chunkKey.chunkX
                && (player.getLocation().getBlockZ() >> 4) == chunkKey.chunkZ) {
            maskJobs.addFirst(job);
        } else {
            maskJobs.addLast(job);
        }
    }

    private void processPendingWork() {
        processRevealJobs();
        processMaskJobs();
    }

    private void processMaskJobs() {
        int processedSections = 0;
        while (processedSections < sectionsPerTick && !maskJobs.isEmpty()) {
            MaskJob job = maskJobs.removeFirst();
            if (queuedMaskJobs.get(job.key) != job) {
                continue;
            }

            Player player = Bukkit.getPlayer(job.key.playerId);
            PlayerMask mask = playerMasks.get(job.key.playerId);
            World world = Bukkit.getWorld(job.key.chunk.worldId);
            if (player == null || mask == null || world == null || !player.isOnline()
                    || !mask.loadedChunks.contains(job.key.chunk)
                    || !world.isChunkLoaded(job.key.chunk.chunkX, job.key.chunk.chunkZ)) {
                queuedMaskJobs.remove(job.key, job);
                continue;
            }

            if (job.nextY >= job.endY) {
                queuedMaskJobs.remove(job.key, job);
                continue;
            }

            Chunk chunk = world.getChunkAt(job.key.chunk.chunkX, job.key.chunk.chunkZ);
            int[] heights = surfaceHeights.get(job.key.chunk);
            if (heights == null) {
                heights = calculateSurfaceHeights(chunk);
                surfaceHeights.put(job.key.chunk, heights);
            }
            int sectionEndY = Math.min(job.nextY + 16, Math.min(job.endY, world.getMaxHeight()));
            sendChunkSection(player, chunk, mask, heights, job.nextY, sectionEndY, job.forceReal);
            job.nextY = sectionEndY;
            processedSections++;

            if (job.nextY < job.endY) {
                if ((player.getLocation().getBlockX() >> 4) == job.key.chunk.chunkX
                        && (player.getLocation().getBlockZ() >> 4) == job.key.chunk.chunkZ) {
                    maskJobs.addFirst(job);
                } else {
                    maskJobs.addLast(job);
                }
            } else {
                queuedMaskJobs.remove(job.key, job);
            }
        }
    }

    private void processRevealJobs() {
        int remainingBudget = revealBlocksPerTick;
        while (remainingBudget > 0 && !revealJobs.isEmpty()) {
            RevealJob job = revealJobs.removeFirst();
            if (queuedRevealJobs.get(job.playerId) != job) {
                continue;
            }

            Player player = Bukkit.getPlayer(job.playerId);
            PlayerMask mask = playerMasks.get(job.playerId);
            if (player == null || mask != job.mask || !player.isOnline() || !mask.shouldMask()
                    || !mask.worldId.equals(player.getWorld().getUID())) {
                queuedRevealJobs.remove(job.playerId, job);
                continue;
            }

            List<BlockState> changes = new ArrayList<>();
            Set<WorldChunkKey> changedChunks = new HashSet<>();
            int batchSize = Math.min(REVEAL_JOB_QUANTUM, remainingBudget);
            int processed = 0;
            while (processed < batchSize && !job.openBlocks.isEmpty()) {
                BlockPosition position = job.openBlocks.removeFirst();
                processed++;
                Block block = getUndergroundBlock(mask, player.getWorld(), position.x, position.y, position.z);
                if (block == null || !isCavePassable(block.getType())) {
                    continue;
                }
                revealActualBlock(mask, block, changes, changedChunks);

                for (int[] direction : REVEAL_DIRECTIONS) {
                    int x = position.x + direction[0];
                    int y = position.y + direction[1];
                    int z = position.z + direction[2];
                    int offsetX = x - job.center.x;
                    int offsetY = y - job.center.y;
                    int offsetZ = z - job.center.z;
                    if (offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ > job.radiusSquared) {
                        continue;
                    }

                    Block neighbor = getUndergroundBlock(mask, player.getWorld(), x, y, z);
                    if (neighbor == null) {
                        continue;
                    }
                    revealActualBlock(mask, neighbor, changes, changedChunks);
                    if (isCavePassable(neighbor.getType())) {
                        BlockPosition next = new BlockPosition(x, y, z);
                        if (job.visited.add(next)) {
                            job.openBlocks.addLast(next);
                        }
                    }
                }
            }
            remainingBudget -= processed;

            if (!changes.isEmpty()) {
                player.sendBlockChanges(changes);
            }
            for (WorldChunkKey key : changedChunks) {
                if (player.getWorld().isChunkLoaded(key.chunkX, key.chunkZ)) {
                    updateMobsInChunk(player, mask, player.getWorld().getChunkAt(key.chunkX, key.chunkZ));
                }
            }

            if (!job.openBlocks.isEmpty()) {
                revealJobs.addLast(job);
            } else if (job.pendingCenter != null) {
                job.reset(job.pendingCenter, revealRadius);
                revealJobs.addLast(job);
            } else {
                queuedRevealJobs.remove(job.playerId, job);
            }
        }
    }

    private void sendChunkSection(
            Player player,
            Chunk chunk,
            PlayerMask mask,
            int[] heights,
            int minY,
            int maxY,
            boolean forceReal
    ) {
        List<BlockState> changes = new ArrayList<>();
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int surfaceY = Math.min(heights[(localZ << 4) | localX], MAX_MASK_Y);
                for (int y = minY; y < Math.min(maxY, surfaceY); y++) {
                    Block block = chunk.getBlock(localX, y, localZ);
                    Material material = block.getType();
                    Material fakeMaterial = y < 0 ? Material.DEEPSLATE : Material.STONE;
                    if (material == fakeMaterial) {
                        continue;
                    }

                    BlockState state = block.getState();
                    if (!forceReal && !mask.isRevealed(
                            (chunk.getX() << 4) + localX,
                            y,
                            (chunk.getZ() << 4) + localZ
                    )) {
                        state.setType(fakeMaterial);
                    }
                    changes.add(state);
                }
            }
        }
        if (!changes.isEmpty()) {
            player.sendBlockChanges(changes);
        }
    }

    private void removeQueuedMaskJob(UUID playerId, WorldChunkKey chunkKey) {
        PlayerChunkKey key = new PlayerChunkKey(playerId, chunkKey);
        MaskJob job = queuedMaskJobs.remove(key);
        if (job != null) {
            maskJobs.remove(job);
        }
    }

    private void refreshSurfaceAfter(Collection<Block> blocks) {
        List<Block> changedBlocks = new ArrayList<>(blocks);
        if (changedBlocks.isEmpty()) {
            return;
        }

        Bukkit.getScheduler().runTask(this, () -> {
            for (PlayerMask mask : playerMasks.values()) {
                if (!mask.shouldMask()) {
                    continue;
                }
                Player player = Bukkit.getPlayer(mask.playerId);
                if (player == null || !player.isOnline()) {
                    continue;
                }
                for (Block block : changedBlocks) {
                    WorldChunkKey key = new WorldChunkKey(
                            block.getWorld().getUID(),
                            block.getX() >> 4,
                            block.getZ() >> 4
                    );
                    if (!mask.worldId.equals(key.worldId) || !mask.loadedChunks.contains(key)) {
                        continue;
                    }

                    BlockData data = block.getBlockData();
                    if (isBelowSurface(mask, block.getX(), block.getY(), block.getZ())
                            && !mask.isRevealed(block.getX(), block.getY(), block.getZ())) {
                        data = (block.getY() < 0 ? Material.DEEPSLATE : Material.STONE).createBlockData();
                    }
                    player.sendBlockChange(block.getLocation(), data);
                }
            }
        });
    }

    private PlayerMask getOrCreatePlayerMask(Player player) {
        return playerMasks.computeIfAbsent(player.getUniqueId(), ignored -> createPlayerMask(player));
    }

    private PlayerMask createPlayerMask(Player player) {
        PlayerMask mask = new PlayerMask(
                player.getUniqueId(),
                player.getWorld().getUID(),
                player.getWorld().getMinHeight(),
                player.getWorld().getEnvironment() == World.Environment.NORMAL,
                bypassedPlayers.contains(player.getUniqueId())
        );
        return mask;
    }

    private WorldChunkKey keyFor(Chunk chunk) {
        return new WorldChunkKey(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ());
    }

    PlayerMask getPlayerMask(UUID playerId) {
        return playerMasks.get(playerId);
    }

    static final class PlayerMask {
        private final UUID playerId;
        private final UUID worldId;
        private final int minY;
        private final boolean maskingWorld;
        private volatile boolean bypassed;
        private final Set<WorldChunkKey> loadedChunks = ConcurrentHashMap.newKeySet();
        private final ConcurrentHashMap<WorldChunkKey, BitSet> revealedPositions = new ConcurrentHashMap<>();
        private final Set<UUID> hiddenEntities = ConcurrentHashMap.newKeySet();

        PlayerMask(UUID playerId, UUID worldId, int minY, boolean maskingWorld, boolean bypassed) {
            this.playerId = playerId;
            this.worldId = worldId;
            this.minY = minY;
            this.maskingWorld = maskingWorld;
            this.bypassed = bypassed;
        }

        boolean shouldMask() {
            return maskingWorld && !bypassed;
        }

        boolean isMaskableY(int y) {
            return y >= minY && y < MAX_MASK_Y;
        }

        int minY() {
            return minY;
        }

        boolean hasRevealedInChunkSection(int chunkX, int sectionY, int chunkZ) {
            WorldChunkKey chunkKey = new WorldChunkKey(worldId, chunkX, chunkZ);
            BitSet positions = revealedPositions.get(chunkKey);
            if (positions == null) {
                return false;
            }
            int sectionStartY = (sectionY << 4) - minY;
            if (sectionStartY < 0) {
                return false;
            }
            int firstBlockIndex = sectionStartY << 8;
            int nextSectionIndex = firstBlockIndex + (16 << 8);
            synchronized (positions) {
                int revealedIndex = positions.nextSetBit(firstBlockIndex);
                return revealedIndex >= 0 && revealedIndex < nextSectionIndex;
            }
        }

        boolean revealBlock(int x, int y, int z) {
            int relativeY = y - minY;
            if (relativeY < 0) {
                return false;
            }
            WorldChunkKey chunk = new WorldChunkKey(worldId, x >> 4, z >> 4);
            int blockIndex = (relativeY << 8) | ((z & 15) << 4) | (x & 15);
            BitSet positions = revealedPositions.computeIfAbsent(chunk, ignored -> new BitSet());
            synchronized (positions) {
                if (positions.get(blockIndex)) {
                    return false;
                }
                positions.set(blockIndex);
                return true;
            }
        }

        void clearRevealedPositions() {
            revealedPositions.clear();
        }

        boolean isMaskingWorld() {
            return maskingWorld;
        }

        void setBypassed(boolean bypassed) {
            this.bypassed = bypassed;
        }

        UUID worldId() {
            return worldId;
        }

        boolean isRevealed(int x, int y, int z) {
            WorldChunkKey chunkKey = new WorldChunkKey(worldId, x >> 4, z >> 4);
            int relativeY = y - minY;
            if (relativeY < 0) {
                return false;
            }
            BitSet positions = revealedPositions.get(chunkKey);
            if (positions == null) {
                return false;
            }
            int blockIndex = (relativeY << 8) | ((z & 15) << 4) | (x & 15);
            synchronized (positions) {
                return positions.get(blockIndex);
            }
        }
    }

    private record BlockPosition(int x, int y, int z) {
    }

    record WorldChunkKey(UUID worldId, int chunkX, int chunkZ) {
    }

    private record PlayerChunkKey(UUID playerId, WorldChunkKey chunk) {
    }

    private static final class MaskJob {
        private final PlayerChunkKey key;
        private int nextY;
        private int endY;
        private boolean forceReal;

        private MaskJob(PlayerChunkKey key, int nextY, int endY, boolean forceReal) {
            this.key = key;
            this.nextY = nextY;
            this.endY = endY;
            this.forceReal = forceReal;
        }
    }

    private static final class RevealJob {
        private final UUID playerId;
        private final PlayerMask mask;
        private final ArrayDeque<BlockPosition> openBlocks = new ArrayDeque<>();
        private final Set<BlockPosition> visited = new HashSet<>();
        private BlockPosition center;
        private BlockPosition pendingCenter;
        private int radiusSquared;

        private RevealJob(UUID playerId, PlayerMask mask, BlockPosition center, int radius) {
            this.playerId = playerId;
            this.mask = mask;
            reset(center, radius);
        }

        private void reset(BlockPosition center, int radius) {
            this.center = center;
            this.pendingCenter = null;
            this.radiusSquared = radius * radius;
            this.openBlocks.clear();
            this.visited.clear();
            this.openBlocks.add(center);
            this.visited.add(center);
        }
    }
}
