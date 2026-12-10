package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceBlockSlotDuck;
import com.brittleice.xray.BrittleIceConstants;
import com.brittleice.xray.BrittleIceMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.mikey.xray.screens.FindBlockScreen;

import java.awt.Color;

@Mixin(FindBlockScreen.ScrollingBlockList.BlockSlot.class)
public abstract class BlockSlotMixin extends ObjectSelectionList.Entry<FindBlockScreen.ScrollingBlockList.BlockSlot>
        implements BrittleIceBlockSlotDuck {

    @Unique
    private BrittleIceMode xrayBrittleIce$mode;

    @Override
    public BrittleIceMode xrayBrittleIce$getMode() {
        return this.xrayBrittleIce$mode;
    }

    @Override
    public void xrayBrittleIce$setMode(BrittleIceMode mode) {
        this.xrayBrittleIce$mode = mode;
    }

    @Inject(method = "renderContent", at = @At("HEAD"), cancellable = true)
    private void xrayBrittleIce$renderBrittleIceSlot(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            boolean isHovered,
            float delta,
            CallbackInfo ci
    ) {
        if (this.xrayBrittleIce$mode == null) {
            return;
        }
        Font font = Minecraft.getInstance().font;
        int x = this.getContentX();
        int y = this.getContentY();
        guiGraphics.drawString(font, this.xrayBrittleIce$mode.displayName(), x + 25, y + 7, Color.WHITE.getRGB());
        guiGraphics.drawString(font, BrittleIceConstants.MOD_ID, x + 25, y + 17, Color.GRAY.getRGB());
        BrittleIceConstants.drawBrittleIceIcon(guiGraphics, x, y + 7);
        ci.cancel();
    }
}
