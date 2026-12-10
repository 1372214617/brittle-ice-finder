package com.brittleice.xray;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class BrittleIceConstants {
    public static final String MOD_ID = "xray_brittle_ice";
    public static final Identifier ICON_TEXTURE = Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/brittle_ice.png");

    private BrittleIceConstants() {
    }

    public static void drawBrittleIceIcon(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ICON_TEXTURE, x, y, 0.0f, 0.0f, 16, 16, 16, 16, -1);
    }
}
