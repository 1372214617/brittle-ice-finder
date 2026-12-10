package com.brittleice.finder.gui;

import com.brittleice.finder.BrittleIceFinderClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public abstract class GuiBase extends Screen {
    protected final int panelWidth;
    protected final int panelHeight;

    protected GuiBase(Component title, int panelWidth, int panelHeight) {
        super(title);
        this.panelWidth = panelWidth;
        this.panelHeight = panelHeight;
    }

    protected int panelLeft() {
        return (this.width - this.panelWidth) / 2;
    }

    protected int panelTop() {
        return (this.height - this.panelHeight) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        int left = panelLeft();
        int top = panelTop();
        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BrittleIceFinderClient.BG_TEXTURE,
                left,
                top,
                0.0f,
                0.0f,
                panelWidth,
                panelHeight,
                panelWidth,
                panelHeight,
                -1
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderExtra(guiGraphics, mouseX, mouseY, partialTick);
    }

    protected abstract void renderExtra(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick);
}
