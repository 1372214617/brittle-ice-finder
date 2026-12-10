package com.brittleice.finder;

import com.brittleice.finder.core.OutlineRender;
import com.brittleice.finder.core.ScanController;
import com.brittleice.finder.gui.BrittleIceManageScreen;
import com.brittleice.finder.gui.HudOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class BrittleIceFinderClient implements ClientModInitializer {
    public static final String MOD_ID = "brittle_ice_finder";

    public static final Identifier ICON_TEXTURE = id("textures/gui/brittle_ice.png");
    public static final Identifier BG_TEXTURE = id("textures/gui/bg.png");
    public static final Identifier CIRCLE_TEXTURE = id("textures/gui/circle.png");
    public static final Identifier TRANSPARENT_BG_TEXTURE = id("textures/gui/transparent-background.png");
    private static final Identifier HUD_ELEMENT_ID = id("brittle_ice_overlay");

    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(id("category"));

    public static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "brittle_ice_finder.key.toggle",
            GLFW.GLFW_KEY_BACKSLASH,
            KEY_CATEGORY
    );

    public static final KeyMapping OPEN_GUI_KEY = new KeyMapping(
            "brittle_ice_finder.key.open",
            GLFW.GLFW_KEY_G,
            KEY_CATEGORY
    );

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(OPEN_GUI_KEY);
        KeyBindingHelper.registerKeyBinding(TOGGLE_KEY);

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> ScanController.INSTANCE.init());
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        WorldRenderEvents.END_MAIN.register(context -> OutlineRender.renderBlocks(context.matrices()));
        HudElementRegistry.addLast(HUD_ELEMENT_ID, (guiGraphics, tickCounter) -> HudOverlay.render(guiGraphics));
    }

    private void onClientTick(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.screen != null) {
            return;
        }
        ScanController.INSTANCE.requestBlockFinder(false);

        while (OPEN_GUI_KEY.consumeClick()) {
            mc.setScreen(new BrittleIceManageScreen());
        }
        while (TOGGLE_KEY.consumeClick()) {
            ScanController.INSTANCE.toggle();
        }
    }
}
