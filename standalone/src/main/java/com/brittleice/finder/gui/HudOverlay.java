package com.brittleice.finder.gui;

import com.brittleice.finder.BrittleIceFinderClient;
import com.brittleice.finder.core.ScanController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public final class HudOverlay {
    private HudOverlay() {
    }

    public static void render(GuiGraphics guiGraphics) {
        if (!ScanController.INSTANCE.isActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) {
            return;
        }

        Font font = mc.font;
        String text = Component.translatable("brittle_ice_finder.overlay").getString();
        int textWidth = font.width(text);
        int iconSize = 10;
        int paddingX = 6;
        int paddingY = 4;
        int gap = 4;
        int boxWidth = paddingX * 2 + iconSize + gap + textWidth;
        int boxHeight = paddingY * 2 + Math.max(iconSize, font.lineHeight);

        int margin = 8;
        int x = guiGraphics.guiWidth() - boxWidth - margin;
        int y = guiGraphics.guiHeight() - boxHeight - margin;

        guiGraphics.fill(x, y, x + boxWidth, y + boxHeight, 0x99101824);
        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BrittleIceFinderClient.CIRCLE_TEXTURE,
                x + paddingX,
                y + (boxHeight - iconSize) / 2,
                0.0f,
                0.0f,
                iconSize,
                iconSize,
                iconSize,
                iconSize,
                0xFF00DCFF
        );
        guiGraphics.drawString(
                font,
                text,
                x + paddingX + iconSize + gap,
                y + (boxHeight - font.lineHeight) / 2 + 1,
                0xFFE6F7FF,
                true
        );
    }
}
