package com.brittleice.finder.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class BrittleIceTarget {
    private final BrittleIceMode mode;
    private volatile boolean enabled;
    private volatile int color;

    public BrittleIceTarget(BrittleIceMode mode, boolean enabled, int color) {
        this.mode = mode;
        this.enabled = enabled;
        this.color = color;
    }

    public BrittleIceMode mode() {
        return mode;
    }

    public String name() {
        return mode.lockedName();
    }

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
    }

    public int color() {
        return color;
    }

    public void setColor(int argbColor) {
        this.color = argbColor;
    }

    public boolean matches(Level level, BlockPos pos, BlockState state) {
        return enabled && mode.matches(level, pos, state);
    }
}
