package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceScanType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.mikey.xray.core.ScanController;
import pro.mikey.xray.core.scanner.ScanType;

@Mixin(value = ScanController.class, remap = false)
public abstract class ScanControllerMixin {
    @Unique
    private static final ThreadLocal<Boolean> RECHECKING_NEIGHBORS = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Inject(method = "onBlockChange", at = @At("TAIL"))
    private static void xrayBrittleIce$recheckHorizontalNeighbors(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (RECHECKING_NEIGHBORS.get() || level == null || pos == null) {
            return;
        }
        if (!ScanController.INSTANCE.isXRayActive()) {
            return;
        }

        boolean hasBrittleIceTarget = false;
        for (ScanType target : ScanController.INSTANCE.scanStore.activeScanTargets()) {
            if (target instanceof BrittleIceScanType) {
                hasBrittleIceTarget = true;
                break;
            }
        }
        if (!hasBrittleIceTarget) {
            return;
        }

        RECHECKING_NEIGHBORS.set(Boolean.TRUE);
        try {
            BlockPos[] neighbors = new BlockPos[] {
                    pos.north(),
                    pos.south(),
                    pos.east(),
                    pos.west()
            };
            for (BlockPos neighbor : neighbors) {
                ScanController.onBlockChange(level, neighbor, level.getBlockState(neighbor));
            }
        } finally {
            RECHECKING_NEIGHBORS.set(Boolean.FALSE);
        }
    }
}
