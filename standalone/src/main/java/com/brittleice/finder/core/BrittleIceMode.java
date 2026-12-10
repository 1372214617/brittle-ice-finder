package com.brittleice.finder.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public enum BrittleIceMode {
    WATER("water", "脆冰(水)", 0xFF00DCFF),
    BLUE_ICE("blue_ice", "脆冰(蓝冰)", 0xFF3C78FF);

    private final String id;
    private final String lockedName;
    private final int defaultColor;

    BrittleIceMode(String id, String lockedName, int defaultColor) {
        this.id = id;
        this.lockedName = lockedName;
        this.defaultColor = defaultColor;
    }

    public String id() {
        return id;
    }

    public String lockedName() {
        return lockedName;
    }

    public int defaultColor() {
        return defaultColor;
    }

    public boolean matches(Level level, BlockPos pos, BlockState state) {
        if (this == WATER) {
            if (!state.is(Blocks.WATER)) {
                return false;
            }
            return hasHorizontalNeighbor(level, pos, Blocks.BLUE_ICE);
        } else {
            if (!state.is(Blocks.BLUE_ICE)) {
                return false;
            }
            return hasHorizontalNeighbor(level, pos, Blocks.WATER);
        }
    }

    private static boolean hasHorizontalNeighbor(Level level, BlockPos pos, Block targetBlock) {
        return level.getBlockState(pos.north()).is(targetBlock)
                || level.getBlockState(pos.south()).is(targetBlock)
                || level.getBlockState(pos.east()).is(targetBlock)
                || level.getBlockState(pos.west()).is(targetBlock);
    }
}
