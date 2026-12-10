package com.brittleice.finder.gui;

import com.brittleice.finder.BrittleIceFinderClient;
import com.brittleice.finder.core.BrittleIceTarget;
import com.brittleice.finder.core.ScanController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

/**
 * Locked color editor: allows adjusting RGBA highlight color ONLY.
 * Name and target rule are permanently locked, and deletion is disabled.
 */
public final class BrittleIceColorScreen extends GuiBase {
    private final BrittleIceTarget target;

    private SliderWidget redSlider;
    private SliderWidget greenSlider;
    private SliderWidget blueSlider;
    private SliderWidget alphaSlider;

    public BrittleIceColorScreen(BrittleIceTarget target) {
        super(Component.translatable("brittle_ice_finder.gui.color_title"), 228, 198);
        this.target = target;
    }

    @Override
    protected void init() {
        super.init();
        int left = panelLeft();
        int top = panelTop();

        int color = target.color();
        double a = ((color >>> 24) & 0xFF) / 255.0;
        double r = ((color >>> 16) & 0xFF) / 255.0;
        double g = ((color >>> 8) & 0xFF) / 255.0;
        double b = (color & 0xFF) / 255.0;

        int sliderX = left + 14;
        int sliderW = 200;
        this.redSlider = new SliderWidget(sliderX, top + 64, sliderW, 20, "brittle_ice_finder.color.red", r);
        this.greenSlider = new SliderWidget(sliderX, top + 88, sliderW, 20, "brittle_ice_finder.color.green", g);
        this.blueSlider = new SliderWidget(sliderX, top + 112, sliderW, 20, "brittle_ice_finder.color.blue", b);
        this.alphaSlider = new SliderWidget(sliderX, top + 136, sliderW, 20, "brittle_ice_finder.color.alpha", a);

        this.addRenderableWidget(this.redSlider);
        this.addRenderableWidget(this.greenSlider);
        this.addRenderableWidget(this.blueSlider);
        this.addRenderableWidget(this.alphaSlider);

        this.addRenderableWidget(Button.builder(
                        Component.translatable("brittle_ice_finder.gui.save"),
                        btn -> saveAndReturn()
                )
                .bounds(left + 14, top + 166, 96, 20)
                .build());

        this.addRenderableWidget(Button.builder(
                        Component.translatable("brittle_ice_finder.gui.cancel"),
                        btn -> Minecraft.getInstance().setScreen(new BrittleIceManageScreen())
                )
                .bounds(left + 118, top + 166, 96, 20)
                .build());
    }

    private int currentPreviewColor() {
        int a = this.alphaSlider.getByteValue();
        int r = this.redSlider.getByteValue();
        int g = this.greenSlider.getByteValue();
        int b = this.blueSlider.getByteValue();
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private void saveAndReturn() {
        target.setColor(currentPreviewColor());
        ScanController.INSTANCE.config.save();
        ScanController.INSTANCE.requestBlockFinder(true);
        Minecraft.getInstance().setScreen(new BrittleIceManageScreen());
    }

    @Override
    protected void renderExtra(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int left = panelLeft();
        int top = panelTop();

        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BrittleIceFinderClient.ICON_TEXTURE,
                left + 14,
                top + 11,
                0.0f,
                0.0f,
                16,
                16,
                16,
                16,
                -1
        );

        guiGraphics.drawString(
                this.font,
                target.name(),
                left + 36,
                top + 15,
                0xFFFFFFFF,
                true
        );

        int previewX = left + 14;
        int previewY = top + 34;
        int previewW = 200;
        int previewH = 22;

        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BrittleIceFinderClient.TRANSPARENT_BG_TEXTURE,
                previewX,
                previewY,
                0.0f,
                0.0f,
                previewW,
                previewH,
                16,
                16,
                0x7FFFFFFF
        );
        guiGraphics.fill(previewX, previewY, previewX + previewW, previewY + previewH, currentPreviewColor());
    }
}
