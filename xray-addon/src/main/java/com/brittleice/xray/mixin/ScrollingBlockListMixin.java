package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceBlockSlotDuck;
import com.brittleice.xray.BrittleIceConfigureContext;
import com.brittleice.xray.BrittleIceMode;
import com.brittleice.xray.BrittleIceScrollingListDuck;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.mikey.xray.screens.FindBlockScreen;

import java.lang.reflect.Constructor;

@Mixin(FindBlockScreen.ScrollingBlockList.class)
public abstract class ScrollingBlockListMixin extends ObjectSelectionList<FindBlockScreen.ScrollingBlockList.BlockSlot>
        implements BrittleIceScrollingListDuck {

    @Unique
    private static final Logger XRAY_BRITTLE_LOGGER = LoggerFactory.getLogger("xray_brittle_ice");

    @Unique
    private static Constructor<FindBlockScreen.ScrollingBlockList.BlockSlot> xrayBrittleIce$slotCtor;

    protected ScrollingBlockListMixin(Minecraft minecraft, int width, int height, int y, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
    }

    @Unique
    private FindBlockScreen.ScrollingBlockList.BlockSlot xrayBrittleIce$createSlot(BrittleIceMode mode) {
        try {
            if (xrayBrittleIce$slotCtor == null) {
                xrayBrittleIce$slotCtor = FindBlockScreen.ScrollingBlockList.BlockSlot.class.getDeclaredConstructor(
                        FindBlockScreen.ScrollingBlockList.class,
                        Block.class,
                        FindBlockScreen.ScrollingBlockList.class
                );
                xrayBrittleIce$slotCtor.setAccessible(true);
            }
            FindBlockScreen.ScrollingBlockList self = (FindBlockScreen.ScrollingBlockList) (Object) this;
            FindBlockScreen.ScrollingBlockList.BlockSlot slot =
                    xrayBrittleIce$slotCtor.newInstance(self, mode.representativeBlock(), self);
            ((BrittleIceBlockSlotDuck) (Object) slot).xrayBrittleIce$setMode(mode);
            return slot;
        } catch (Exception e) {
            XRAY_BRITTLE_LOGGER.error("Failed to create brittle ice block slot: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public void xrayBrittleIce$addBrittleIceEntries(String search) {
        BrittleIceMode[] modes = BrittleIceMode.values();
        for (int i = modes.length - 1; i >= 0; i--) {
            BrittleIceMode mode = modes[i];
            if (mode.matchesSearch(search)) {
                FindBlockScreen.ScrollingBlockList.BlockSlot slot = xrayBrittleIce$createSlot(mode);
                if (slot != null) {
                    this.addEntryToTop(slot);
                }
            }
        }
    }

    @Inject(
            method = "setSelected(Lpro/mikey/xray/screens/FindBlockScreen$ScrollingBlockList$BlockSlot;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void xrayBrittleIce$onSelectBrittleIce(FindBlockScreen.ScrollingBlockList.BlockSlot slot, CallbackInfo ci) {
        if (slot != null && (Object) slot instanceof BrittleIceBlockSlotDuck duck) {
            BrittleIceMode mode = duck.xrayBrittleIce$getMode();
            if (mode != null) {
                BrittleIceConfigureContext.setPendingMode(mode);
            }
        }
    }
}
