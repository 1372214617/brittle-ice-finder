package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceConstants;
import com.brittleice.xray.BrittleIceScanType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pro.mikey.xray.core.scanner.ScanType;

@Mixin(targets = "pro.mikey.xray.screens.ScanManageScreen$ScanEntryScroller$ScanSlot")
public abstract class ScanSlotMixin {
    @Shadow(remap = false)
    @Final
    private ScanType entry;

    @Redirect(
            method = "renderContent",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V"
            )
    )
    private void xrayBrittleIce$renderCustomIcon(GuiGraphics guiGraphics, ItemStack stack, int x, int y) {
        if (this.entry instanceof BrittleIceScanType) {
            BrittleIceConstants.drawBrittleIceIcon(guiGraphics, x, y);
        } else {
            guiGraphics.renderItem(stack, x, y);
        }
    }
}
