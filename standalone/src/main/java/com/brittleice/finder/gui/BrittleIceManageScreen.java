package com.brittleice.finder.gui;

import com.brittleice.finder.BrittleIceFinderClient;
import com.brittleice.finder.core.BrittleIceTarget;
import com.brittleice.finder.core.ScanController;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class BrittleIceManageScreen extends GuiBase {
    private Button distanceButton;
    private TargetList targetList;

    public BrittleIceManageScreen() {
        super(Component.translatable("brittle_ice_finder.gui.title"), 240, 175);
    }

    @Override
    protected void init() {
        super.init();
        int left = panelLeft();
        int top = panelTop();

        this.targetList = new TargetList(this.minecraft, 212, 86, top + 28, 36);
        this.targetList.setX(left + 14);
        for (BrittleIceTarget target : ScanController.INSTANCE.config.targets()) {
            this.targetList.addTarget(target);
        }
        this.addRenderableWidget(this.targetList);

        this.distanceButton = Button.builder(
                        Component.translatable("brittle_ice_finder.gui.distance", ScanController.INSTANCE.getVisualRadius()),
                        btn -> {
                            if (isShiftDown()) {
                                ScanController.INSTANCE.decrementRadius();
                            } else {
                                ScanController.INSTANCE.incrementRadius();
                            }
                            btn.setMessage(Component.translatable(
                                    "brittle_ice_finder.gui.distance",
                                    ScanController.INSTANCE.getVisualRadius()
                            ));
                        }
                )
                .bounds(left + 14, top + 142, 128, 20)
                .tooltip(Tooltip.create(Component.translatable("brittle_ice_finder.gui.distance_tip")))
                .build();
        this.addRenderableWidget(this.distanceButton);

        Button closeButton = Button.builder(
                        Component.translatable("brittle_ice_finder.gui.close"),
                        btn -> this.onClose()
                )
                .bounds(left + 148, top + 142, 78, 20)
                .build();
        this.addRenderableWidget(closeButton);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (BrittleIceFinderClient.OPEN_GUI_KEY.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void renderExtra(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int left = panelLeft();
        int top = panelTop();

        guiGraphics.drawString(
                this.font,
                Component.translatable("brittle_ice_finder.gui.title"),
                left + 14,
                top + 12,
                0xFFFFFFFF,
                true
        );

        String lockedHint = Component.translatable("brittle_ice_finder.gui.locked_hint").getString();
        guiGraphics.drawString(
                this.font,
                lockedHint,
                left + panelWidth - 14 - this.font.width(lockedHint),
                top + 12,
                0xFF7FD4FF,
                false
        );

        guiGraphics.drawString(
                this.font,
                Component.translatable("brittle_ice_finder.gui.edit_tip_1"),
                left + 14,
                top + 118,
                0xFFCCCCCC,
                false
        );
        guiGraphics.drawString(
                this.font,
                Component.translatable("brittle_ice_finder.gui.edit_tip_2"),
                left + 14,
                top + 129,
                0xFFAAAAAA,
                false
        );
    }

    @Override
    public void onClose() {
        ScanController.INSTANCE.config.save();
        ScanController.INSTANCE.requestBlockFinder(true);
        super.onClose();
    }

    private static boolean isShiftDown() {
        var window = Minecraft.getInstance().getWindow();
        return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    private final class TargetList extends ObjectSelectionList<TargetList.TargetSlot> {
        TargetList(Minecraft mc, int width, int height, int y, int itemHeight) {
            super(mc, width, height, y, itemHeight);
        }

        void addTarget(BrittleIceTarget target) {
            this.addEntry(new TargetSlot(target));
        }

        @Override
        public int getRowWidth() {
            return 200;
        }

        private final class TargetSlot extends ObjectSelectionList.Entry<TargetSlot> {
            private final BrittleIceTarget target;

            TargetSlot(BrittleIceTarget target) {
                this.target = target;
            }

            @Override
            public void renderContent(GuiGraphics guiGraphics, int mouseX, int mouseY, boolean isHovered, float delta) {
                Font font = Minecraft.getInstance().font;
                int x = this.getContentX();
                int y = this.getContentY();
                int width = this.getWidth();
                int height = this.getHeight();

                guiGraphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        BrittleIceFinderClient.ICON_TEXTURE,
                        x + 2,
                        y + 7,
                        0.0f,
                        0.0f,
                        16,
                        16,
                        16,
                        16,
                        -1
                );

                guiGraphics.drawString(font, target.name(), x + 26, y + 6, 0xFFFFFFFF, true);

                Component statusText = target.enabled()
                        ? Component.translatable("brittle_ice_finder.gui.enabled")
                        : Component.translatable("brittle_ice_finder.gui.disabled");
                int statusColor = target.enabled() ? 0xFF55FF55 : 0xFFFF5555;
                guiGraphics.drawString(font, statusText, x + 26, y + 18, statusColor, false);

                int circleX = x + width - 22;
                int circleY = y + (height - 14) / 2;
                guiGraphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        BrittleIceFinderClient.CIRCLE_TEXTURE,
                        circleX,
                        circleY,
                        0.0f,
                        0.0f,
                        14,
                        14,
                        14,
                        14,
                        0x7F000000
                );
                guiGraphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        BrittleIceFinderClient.CIRCLE_TEXTURE,
                        circleX + 2,
                        circleY + 2,
                        0.0f,
                        0.0f,
                        10,
                        10,
                        10,
                        10,
                        target.color()
                );
            }

            @Override
            public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
                if (isShiftDown()) {
                    Minecraft.getInstance().setScreen(new BrittleIceColorScreen(target));
                } else {
                    target.toggle();
                    ScanController.INSTANCE.config.save();
                    ScanController.INSTANCE.requestBlockFinder(true);
                }
                return true;
            }

            @Override
            public Component getNarration() {
                return Component.literal(target.name());
            }
        }
    }
}
