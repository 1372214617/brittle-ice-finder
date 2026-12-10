package com.brittleice.xray;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Locale;

public enum BrittleIceMode {
    WATER("water", "脆冰(水)", "rgb(0, 220, 255)", Blocks.WATER),
    BLUE_ICE("blue_ice", "脆冰(蓝冰)", "rgb(60, 120, 255)", Blocks.BLUE_ICE);

    public static final String JSON_KEY = "brittle_ice_mode";

    private final String id;
    private final String displayName;
    private final String defaultColor;
    private final Block representativeBlock;

    BrittleIceMode(String id, String displayName, String defaultColor, Block representativeBlock) {
        this.id = id;
        this.displayName = displayName;
        this.defaultColor = defaultColor;
        this.representativeBlock = representativeBlock;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String defaultColor() {
        return defaultColor;
    }

    public Block representativeBlock() {
        return representativeBlock;
    }

    public static BrittleIceMode fromId(String id) {
        if (id == null) {
            return null;
        }
        for (BrittleIceMode mode : values()) {
            if (mode.id.equalsIgnoreCase(id)) {
                return mode;
            }
        }
        return null;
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

    public boolean matchesSearch(String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String q = query.toLowerCase(Locale.ROOT);
        return displayName.toLowerCase(Locale.ROOT).contains(q)
                || id.toLowerCase(Locale.ROOT).contains(q)
                || "brittle_ice".contains(q)
                || "脆冰".contains(q);
    }
}
