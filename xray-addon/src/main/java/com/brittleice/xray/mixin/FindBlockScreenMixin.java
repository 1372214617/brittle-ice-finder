package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceScrollingListDuck;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.mikey.xray.screens.FindBlockScreen;

@Mixin(FindBlockScreen.class)
public abstract class FindBlockScreenMixin {
    @Shadow(remap = false)
    private FindBlockScreen.ScrollingBlockList blockList;

    @Shadow(remap = false)
    private EditBox search;

    @Inject(method = "reloadBlocks", at = @At("TAIL"), remap = false)
    private void xrayBrittleIce$injectBrittleIceBlocks(CallbackInfo ci) {
        if (this.blockList instanceof BrittleIceScrollingListDuck duck) {
            String query = this.search != null ? this.search.getValue() : "";
            duck.xrayBrittleIce$addBrittleIceEntries(query);
        }
    }
}
