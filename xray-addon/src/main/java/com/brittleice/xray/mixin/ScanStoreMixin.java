package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.mikey.xray.core.scanner.ScanStore;

@Mixin(value = ScanStore.class, remap = false)
public abstract class ScanStoreMixin {

    @Inject(method = "load", at = @At("TAIL"))
    private void xrayBrittleIce$afterLoad(CallbackInfo ci) {
        BrittleIceState.ensureDefaultsAdded((ScanStore) (Object) this);
    }

    @Inject(method = "createDefaultCategories", at = @At("TAIL"))
    private void xrayBrittleIce$afterCreateDefaults(CallbackInfo ci) {
        BrittleIceState.ensureDefaultsAdded((ScanStore) (Object) this);
    }
}
