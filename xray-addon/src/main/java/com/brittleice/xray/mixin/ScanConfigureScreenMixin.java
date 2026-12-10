package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceConfigureContext;
import com.brittleice.xray.BrittleIceConstants;
import com.brittleice.xray.BrittleIceMode;
import com.brittleice.xray.BrittleIceScanType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.mikey.xray.core.scanner.BlockScanType;
import pro.mikey.xray.core.scanner.ScanStore;
import pro.mikey.xray.core.scanner.ScanType;
import pro.mikey.xray.screens.ScanConfigureScreen;

import java.util.function.Supplier;

@Mixin(ScanConfigureScreen.class)
public abstract class ScanConfigureScreenMixin {
    @Shadow(remap = false)
    private ScanType editingType;

    @Shadow(remap = false)
    private EditBox oreName;

    @Unique
    private BrittleIceMode xrayBrittleIce$creatingMode;

    @Unique
    private BrittleIceMode xrayBrittleIce$activeMode() {
        if (this.editingType instanceof BrittleIceScanType brittle) {
            return brittle.mode();
        }
        return this.xrayBrittleIce$creatingMode;
    }

    @Inject(
            method = "<init>(Lnet/minecraft/world/level/block/Block;Ljava/util/function/Supplier;)V",
            at = @At("TAIL")
    )
    private void xrayBrittleIce$capturePendingMode(Block block, Supplier<?> callback, CallbackInfo ci) {
        this.xrayBrittleIce$creatingMode = BrittleIceConfigureContext.consumePendingMode();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void xrayBrittleIce$applyDefaultName(CallbackInfo ci) {
        if (this.xrayBrittleIce$creatingMode != null && this.oreName != null) {
            this.oreName.setValue(this.xrayBrittleIce$creatingMode.displayName());
        }
    }

    @Redirect(
            method = "renderExtra",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V"
            )
    )
    private void xrayBrittleIce$renderConfigureIcon(GuiGraphics guiGraphics, ItemStack stack, int x, int y) {
        if (this.xrayBrittleIce$activeMode() != null) {
            BrittleIceConstants.drawBrittleIceIcon(guiGraphics, x, y);
        } else {
            guiGraphics.renderItem(stack, x, y);
        }
    }

    @Redirect(
            method = "renderExtra",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/MutableComponent;getString()Ljava/lang/String;"
            )
    )
    private String xrayBrittleIce$renderConfigureHeader(MutableComponent component) {
        BrittleIceMode mode = this.xrayBrittleIce$activeMode();
        if (mode != null) {
            return mode.displayName();
        }
        return component.getString();
    }

    @Redirect(
            method = "addBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lpro/mikey/xray/core/scanner/ScanStore;addEntry(Lpro/mikey/xray/core/scanner/ScanType;)V",
                    remap = false
            ),
            remap = false
    )
    private void xrayBrittleIce$wrapAddedEntry(ScanStore store, ScanType entry) {
        if (this.xrayBrittleIce$creatingMode != null && entry instanceof BlockScanType blockScanType) {
            BrittleIceScanType custom = new BrittleIceScanType(
                    this.xrayBrittleIce$creatingMode,
                    blockScanType.name(),
                    blockScanType.color(),
                    blockScanType.order(),
                    true
            );
            store.addEntry(custom);
        } else {
            store.addEntry(entry);
        }
    }
}
