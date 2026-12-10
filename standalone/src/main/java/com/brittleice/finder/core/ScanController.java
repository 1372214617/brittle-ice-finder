package com.brittleice.finder.core;

import com.brittleice.finder.config.BrittleIceConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public enum ScanController {
    INSTANCE;

    private final ExecutorService scanner;
    public final Map<ChunkPos, Set<OutlineRenderTarget>> syncRenderList =
            Collections.synchronizedMap(new HashMap<>());
    public final BrittleIceConfig config = new BrittleIceConfig();

    private ChunkPos lastChunkPos = null;
    private boolean active = false;

    ScanController() {
        AtomicInteger threadId = new AtomicInteger(1);
        this.scanner = Executors.newFixedThreadPool(4, runnable -> {
            Thread t = new Thread(runnable, "BrittleIce-Scanner-" + threadId.getAndIncrement());
            t.setDaemon(true);
            return t;
        });
    }

    public void init() {
        config.load();
    }

    public boolean isActive() {
        Minecraft mc = Minecraft.getInstance();
        return active && mc.level != null && mc.player != null;
    }

    public void toggle() {
        if (!active) {
            syncRenderList.clear();
            OutlineRender.clearVBOs();
            active = true;
            requestBlockFinder(true);
        } else {
            active = false;
            syncRenderList.clear();
            OutlineRender.clearVBOs();
        }
    }

    public int getRadius() {
        return config.getRadius();
    }

    public int getHalfRange() {
        return config.getHalfRange();
    }

    public int getVisualRadius() {
        return config.getVisualRadius();
    }

    public void incrementRadius() {
        config.incrementRadius();
        requestBlockFinder(true);
    }

    public void decrementRadius() {
        config.decrementRadius();
        requestBlockFinder(true);
    }

    private boolean playerHasMoved() {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        return lastChunkPos == null || !lastChunkPos.equals(player.chunkPosition());
    }

    private void updatePlayerPosition() {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            lastChunkPos = player.chunkPosition();
        }
    }

    public synchronized void requestBlockFinder(boolean force) {
        if (!isActive()) {
            return;
        }
        if (!force && !playerHasMoved()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        Player player = mc.player;
        if (level == null || player == null) {
            return;
        }

        updatePlayerPosition();
        ChunkPos center = player.chunkPosition();
        int halfRange = getHalfRange();

        Set<ChunkPos> desiredChunks = new HashSet<>();
        for (int dx = -halfRange; dx <= halfRange; dx++) {
            for (int dz = -halfRange; dz <= halfRange; dz++) {
                desiredChunks.add(new ChunkPos(center.x + dx, center.z + dz));
            }
        }

        List<ChunkPos> toRemove = new ArrayList<>();
        synchronized (syncRenderList) {
            for (ChunkPos existing : new ArrayList<>(syncRenderList.keySet())) {
                if (force || !desiredChunks.contains(existing)) {
                    syncRenderList.remove(existing);
                    toRemove.add(existing);
                }
            }
        }
        if (!toRemove.isEmpty()) {
            OutlineRender.clearVBOsFor(toRemove);
        }

        List<ChunkPos> toScan = new ArrayList<>();
        for (ChunkPos chunkPos : desiredChunks) {
            if (force || !syncRenderList.containsKey(chunkPos)) {
                toScan.add(chunkPos);
            }
        }
        toScan.sort(Comparator.comparingDouble(c -> c.getChessboardDistance(center)));

        for (ChunkPos chunkPos : toScan) {
            scanner.submit(new ChunkScanTask(level, chunkPos));
        }
    }

    public static void onBlockChange(Level level, BlockPos pos, BlockState state) {
        if (!INSTANCE.isActive() || level == null || pos == null) {
            return;
        }
        recheckSinglePos(level, pos, state);
        recheckSinglePos(level, pos.north(), level.getBlockState(pos.north()));
        recheckSinglePos(level, pos.south(), level.getBlockState(pos.south()));
        recheckSinglePos(level, pos.east(), level.getBlockState(pos.east()));
        recheckSinglePos(level, pos.west(), level.getBlockState(pos.west()));
    }

    private static void recheckSinglePos(Level level, BlockPos pos, BlockState state) {
        ChunkPos chunkPos = new ChunkPos(pos);
        Set<OutlineRenderTarget> chunkTargets = INSTANCE.syncRenderList.get(chunkPos);
        if (chunkTargets == null) {
            return;
        }

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        List<OutlineRenderTarget> newMatches = new ArrayList<>();
        for (BrittleIceTarget target : INSTANCE.config.targets()) {
            if (target.matches(level, pos, state)) {
                newMatches.add(new OutlineRenderTarget(x, y, z, target.color()));
            }
        }

        boolean changed;
        synchronized (chunkTargets) {
            boolean removed = chunkTargets.removeIf(t -> t.x() == x && t.y() == y && t.z() == z);
            boolean added = chunkTargets.addAll(newMatches);
            changed = removed || added;
        }
        if (changed) {
            OutlineRender.refreshVBOForChunk(chunkPos);
        }
    }
}
