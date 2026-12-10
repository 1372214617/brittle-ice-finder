package com.brittleice.xray;

import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import pro.mikey.xray.core.scanner.BlockScanType;

public class BrittleIceScanType extends BlockScanType {
    private final BrittleIceMode mode;

    public BrittleIceScanType(BrittleIceMode mode, String name, String color, int order, boolean enabled) {
        super(mode.representativeBlock(), name, color, order);
        this.mode = mode;
        this.enabled = enabled;
    }

    public BrittleIceScanType(BrittleIceMode mode, Type type, JsonObject json) {
        super(type, json);
        this.mode = mode;
    }

    public BrittleIceMode mode() {
        return mode;
    }

    @Override
    public boolean matches(Level level, BlockPos pos, BlockState state, FluidState fluidState) {
        return mode.matches(level, pos, state);
    }

    @Override
    public JsonObject save() {
        JsonObject obj = super.save();
        obj.addProperty(BrittleIceMode.JSON_KEY, mode.id());
        return obj;
    }
}
