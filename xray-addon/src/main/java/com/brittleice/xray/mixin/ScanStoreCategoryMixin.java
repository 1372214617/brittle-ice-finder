package com.brittleice.xray.mixin;

import com.brittleice.xray.BrittleIceMode;
import com.brittleice.xray.BrittleIceScanType;
import com.google.gson.JsonObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pro.mikey.xray.core.scanner.ScanStore;
import pro.mikey.xray.core.scanner.ScanType;

import java.util.function.BiFunction;

@Mixin(value = ScanStore.Category.class, remap = false)
public abstract class ScanStoreCategoryMixin {

    @Redirect(
            method = "load",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/function/BiFunction;apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private static Object xrayBrittleIce$deserializeBrittleIce(
            BiFunction<Object, Object, Object> creator,
            Object typeObj,
            Object jsonObj
    ) {
        if (typeObj instanceof ScanType.Type scanType && jsonObj instanceof JsonObject json && json.has(BrittleIceMode.JSON_KEY)) {
            BrittleIceMode mode = BrittleIceMode.fromId(json.get(BrittleIceMode.JSON_KEY).getAsString());
            if (mode != null) {
                return new BrittleIceScanType(mode, scanType, json);
            }
        }
        return creator.apply(typeObj, jsonObj);
    }
}
