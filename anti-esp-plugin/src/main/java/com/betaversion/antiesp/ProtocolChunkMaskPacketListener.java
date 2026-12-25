package com.betaversion.antiesp;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.wrappers.BlockPosition;
import com.comphenix.protocol.wrappers.WrappedLevelChunkData;
import com.comphenix.protocol.wrappers.WrappedBlockData;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

final class ProtocolChunkMaskPacketListener extends PacketAdapter {
    private final AntiEspPlugin plugin;
    private final AtomicBoolean unsupportedPacketWarningLogged = new AtomicBoolean();

    ProtocolChunkMaskPacketListener(AntiEspPlugin plugin) {
        super(plugin, ListenerPriority.NORMAL,
                PacketType.Play.Server.BLOCK_CHANGE,
                PacketType.Play.Server.MULTI_BLOCK_CHANGE,
                PacketType.Play.Server.BLOCK_ACTION,
                PacketType.Play.Server.TILE_ENTITY_DATA,
                PacketType.Play.Server.MAP_CHUNK,
                PacketType.Play.Server.LIGHT_UPDATE);
        this.plugin = plugin;
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        AntiEspPlugin.PlayerMask mask = plugin.getPlayerMask(playerId);
        if (mask == null || !mask.shouldMask()) {
            return;
        }

        if (event.getPacketType() == PacketType.Play.Server.BLOCK_CHANGE) {
            maskBlockChange(event, mask);
        } else if (event.getPacketType() == PacketType.Play.Server.MULTI_BLOCK_CHANGE) {
            maskMultiBlockChange(event, mask);
        } else if (event.getPacketType() == PacketType.Play.Server.BLOCK_ACTION
                || event.getPacketType() == PacketType.Play.Server.TILE_ENTITY_DATA) {
            suppressHiddenBlockEntityOrAction(event, mask);
        } else if (event.getPacketType() == PacketType.Play.Server.MAP_CHUNK) {
            maskChunkData(event, mask);
        } else if (event.getPacketType() == PacketType.Play.Server.LIGHT_UPDATE) {
            maskLightData(event, mask, readChunkCoordinate(event, 0), readChunkCoordinate(event, 1));
        }
    }

    private void maskBlockChange(PacketEvent event, AntiEspPlugin.PlayerMask mask) {
        var packet = event.getPacket();
        BlockPosition position = packet.getBlockPositionModifier().readSafely(0);
        var blockData = packet.getBlockData();
        if (position == null || blockData.size() == 0) {
            warnUnsupportedPacket("single-block update fields are unavailable");
            return;
        }
        if (!shouldMask(mask, position.getX(), position.getY(), position.getZ())) {
            return;
        }
        blockData.write(0, fakeBlock(position.getY()));
    }

    private void maskMultiBlockChange(PacketEvent event, AntiEspPlugin.PlayerMask mask) {
        var packet = event.getPacket();
        var sections = packet.getSectionPositions();
        var positionsArray = packet.getShortArrays();
        var blockDataArrays = packet.getBlockDataArrays();
        if (sections.size() == 0 || positionsArray.size() == 0 || blockDataArrays.size() == 0) {
            warnUnsupportedPacket("section block update arrays are unavailable");
            return;
        }

        BlockPosition sectionPosition = sections.readSafely(0);
        short[] positions = positionsArray.readSafely(0);
        WrappedBlockData[] changes = blockDataArrays.readSafely(0);
        if (sectionPosition == null || positions == null || changes == null || positions.length != changes.length) {
            warnUnsupportedPacket("section block update arrays have an unexpected shape");
            return;
        }

        boolean changed = false;
        for (int index = 0; index < changes.length; index++) {
            int packedPosition = positions[index] & 0xFFFF;
            int x = (sectionPosition.getX() << 4) | ((packedPosition >> 8) & 15);
            int y = (sectionPosition.getY() << 4) | (packedPosition & 15);
            int z = (sectionPosition.getZ() << 4) | ((packedPosition >> 4) & 15);
            if (!shouldMask(mask, x, y, z)) {
                continue;
            }
            changes[index] = fakeBlock(y);
            changed = true;
        }
        if (changed) {
            blockDataArrays.write(0, changes);
        }
    }

    private void suppressHiddenBlockEntityOrAction(PacketEvent event, AntiEspPlugin.PlayerMask mask) {
        BlockPosition position = event.getPacket().getBlockPositionModifier().readSafely(0);
        if (position == null) {
            warnUnsupportedPacket("block-entity or block-action position is unavailable");
            return;
        }
        if (shouldMask(mask, position.getX(), position.getY(), position.getZ())) {
            event.setCancelled(true);
        }
    }

    private void maskChunkData(PacketEvent event, AntiEspPlugin.PlayerMask mask) {
        int chunkX = readChunkCoordinate(event, 0);
        int chunkZ = readChunkCoordinate(event, 1);
        if (chunkX == Integer.MIN_VALUE || chunkZ == Integer.MIN_VALUE) {
            warnUnsupportedPacket("chunk coordinates are unavailable");
            return;
        }

        var chunkDataModifier = event.getPacket().getLevelChunkData();
        if (chunkDataModifier.size() == 0) {
            warnUnsupportedPacket("chunk block-entity data is unavailable");
        } else {
            WrappedLevelChunkData.ChunkData chunkData = chunkDataModifier.readSafely(0);
            List<WrappedLevelChunkData.BlockEntityInfo> blockEntities =
                    chunkData == null ? null : chunkData.getBlockEntityInfo();
            if (blockEntities == null) {
                warnUnsupportedPacket("chunk block-entity data is unreadable");
            } else {
                List<WrappedLevelChunkData.BlockEntityInfo> visibleBlockEntities = new ArrayList<>();
                for (WrappedLevelChunkData.BlockEntityInfo info : blockEntities) {
                    int x = (chunkX << 4) + info.getSectionX();
                    int z = (chunkZ << 4) + info.getSectionZ();
                    if (!shouldMask(mask, x, info.getY(), z)) {
                        visibleBlockEntities.add(info);
                    }
                }
                chunkData.setBlockEntityInfo(visibleBlockEntities);
                chunkDataModifier.write(0, chunkData);
            }
        }
        maskLightData(event, mask, chunkX, chunkZ);
    }

    private void maskLightData(PacketEvent event, AntiEspPlugin.PlayerMask mask, int chunkX, int chunkZ) {
        if (chunkX == Integer.MIN_VALUE || chunkZ == Integer.MIN_VALUE) {
            warnUnsupportedPacket("light update chunk coordinates are unavailable");
            return;
        }

        var lightDataModifier = event.getPacket().getLightUpdateData();
        if (lightDataModifier.size() == 0) {
            warnUnsupportedPacket("light update data is unavailable");
            return;
        }

        WrappedLevelChunkData.LightData lightData = lightDataModifier.readSafely(0);
        if (lightData == null) {
            warnUnsupportedPacket("light update data is unreadable");
            return;
        }

        BitSet blockMask = lightData.getBlockYMask();
        BitSet emptyBlockMask = lightData.getEmptyBlockYMask();
        List<byte[]> updates = lightData.getBlockUpdates();
        if (blockMask == null || emptyBlockMask == null || updates == null
                || blockMask.cardinality() != updates.size()) {
            warnUnsupportedPacket("block-light update data has an unexpected shape");
            return;
        }

        int firstUnmaskedLightBit = (AntiEspPlugin.MAX_MASK_Y >> 4) - (mask.minY() >> 4) + 1;
        BitSet maskedBlockMask = (BitSet) blockMask.clone();
        BitSet maskedEmptyBlockMask = (BitSet) emptyBlockMask.clone();
        for (int bit = 0; bit < firstUnmaskedLightBit; bit++) {
            int sectionY = (mask.minY() >> 4) - 1 + bit;
            if (plugin.isChunkSectionBelowSurface(mask, chunkX, sectionY, chunkZ)
                    && !mask.hasRevealedInChunkSection(chunkX, sectionY, chunkZ)) {
                maskedBlockMask.clear(bit);
                maskedEmptyBlockMask.set(bit);
            }
        }
        if (maskedBlockMask.equals(blockMask) && maskedEmptyBlockMask.equals(emptyBlockMask)) {
            return;
        }

        List<byte[]> visibleUpdates = new ArrayList<>();
        int updateIndex = 0;
        for (int bit = blockMask.nextSetBit(0); bit >= 0; bit = blockMask.nextSetBit(bit + 1)) {
            byte[] update = updates.get(updateIndex++);
            if (maskedBlockMask.get(bit)) {
                visibleUpdates.add(update);
            }
        }

        WrappedLevelChunkData.LightData maskedLightData = WrappedLevelChunkData.LightData.fromValues(
                lightData.getSkyYMask(),
                maskedBlockMask,
                lightData.getEmptySkyYMask(),
                maskedEmptyBlockMask,
                lightData.getSkyUpdates(),
                visibleUpdates
        );
        maskedLightData.setTrustEdges(lightData.isTrustEdges());
        lightDataModifier.write(0, maskedLightData);
    }

    private int readChunkCoordinate(PacketEvent event, int index) {
        var coordinates = event.getPacket().getIntegers();
        if (coordinates.size() <= index) {
            return Integer.MIN_VALUE;
        }
        Integer coordinate = coordinates.readSafely(index);
        return coordinate == null ? Integer.MIN_VALUE : coordinate;
    }

    private boolean shouldMask(AntiEspPlugin.PlayerMask mask, int x, int y, int z) {
        return plugin.isBelowSurface(mask, x, y, z) && !mask.isRevealed(x, y, z);
    }

    private void warnUnsupportedPacket(String reason) {
        if (unsupportedPacketWarningLogged.compareAndSet(false, true)) {
            plugin.getLogger().warning("Some block updates could not be masked (" + reason
                    + "). Check that ProtocolLib supports the installed Paper/Minecraft version.");
        }
    }

    private WrappedBlockData fakeBlock(int y) {
        return WrappedBlockData.createData(y < 0 ? Material.DEEPSLATE : Material.STONE);
    }
}
