package com.brittleice.finder.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ChunkScanTask implements Runnable {
    private final Level level;
    private final ChunkPos chunkPos;
    private final int startX;
    private final int startZ;

    public ChunkScanTask(Level level, ChunkPos chunkPos) {
        this.level = level;
        this.chunkPos = chunkPos;
        this.startX = chunkPos.x << 4;
        this.startZ = chunkPos.z << 4;
    }

    @Override
    public void run() {
        List<BrittleIceTarget> targets = ScanController.INSTANCE.config.targets();
        boolean anyEnabled = false;
        for (BrittleIceTarget target : targets) {
            if (target.enabled()) {
                anyEnabled = true;
                break;
            }
        }

        Set<OutlineRenderTarget> found = Collections.synchronizedSet(new HashSet<>());
        if (anyEnabled) {
            int minY = level.getMinY();
            int maxY = level.getMaxY();
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

            for (int x = startX; x < startX + 16; x++) {
                for (int z = startZ; z < startZ + 16; z++) {
                    for (int y = minY; y < maxY; y++) {
                        pos.set(x, y, z);
                        BlockState state = level.getBlockState(pos);
                        if (!state.is(Blocks.WATER) && !state.is(Blocks.BLUE_ICE)) {
                            continue;
                        }
                        for (BrittleIceTarget target : targets) {
                            if (target.matches(level, pos, state)) {
                                found.add(new OutlineRenderTarget(x, y, z, target.color()));
                            }
                        }
                    }
                }
            }
        }

        ScanController.INSTANCE.syncRenderList.put(chunkPos, found);
        OutlineRender.refreshVBOForChunk(chunkPos);
    }
}
