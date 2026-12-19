package com.reallyresources;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ReallyResources implements ClientModInitializer {
    public static final String MOD_ID = "really_resources";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ClientConfig CONFIG = ClientConfig.load();
    public static double NORMAL_GAMMA = 1.0;
    public static int NORMAL_RENDER_DISTANCE = 12;

    private static KeyMapping openMenu;
    private static KeyMapping addMarker;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        Minecraft client = Minecraft.getInstance();
        NORMAL_GAMMA = client.options.gamma().get();
        NORMAL_RENDER_DISTANCE = client.options.renderDistance().get();
        if (CONFIG.fullbrightEnabled) client.options.gamma().set(16.0);
        if (CONFIG.performanceMode) client.options.renderDistance().set(Math.min(8, NORMAL_RENDER_DISTANCE));

        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.really_resources.open_menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));
        addMarker = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.really_resources.add_marker",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openMenu.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new RRScreen());
            }
            while (addMarker.consumeClick()) {
                if (mc.player != null && mc.level != null) {
                    CONFIG.addMarker(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                            mc.level.dimension().identifier().toString());
                    mc.gui.setOverlayMessage(Component.literal("§a[RR] Метка сохранена."), true);
                }
            }
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "client_hud"),
                ReallyResources::renderHud
        );
        LOGGER.info("Really Resources Client initialized. Press Right Shift to open the menu.");
    }

    public static void applyClientOptions() {
        Minecraft client = Minecraft.getInstance();
        client.options.gamma().set(CONFIG.fullbrightEnabled ? 16.0 : NORMAL_GAMMA);
        client.options.renderDistance().set(CONFIG.performanceMode
                ? Math.min(8, NORMAL_RENDER_DISTANCE) : NORMAL_RENDER_DISTANCE);
    }

    private static void renderHud(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !CONFIG.hudEnabled) return;

        int x = CONFIG.hudX;
        int y = CONFIG.hudY;
        graphics.fill(x - 5, y - 5, x + 166, y + 49, 0xB80B0C10);
        graphics.fill(x - 5, y - 5, x + 166, y - 6, 0xFFFF762E);
        graphics.fill(x - 5, y - 5, x - 2, y + 49, 0xFFFF762E);
        graphics.text(client.font, "RV", x + 3, y, 0xFFFF762E, true);
        graphics.text(client.font, "REALLY RESOURCES", x + 23, y, 0xFFF7F1E9, true);
        graphics.text(client.font, "FPS", x + 3, y + 16, 0xFFFF9A55, true);
        graphics.text(client.font, String.valueOf(client.getFps()), x + 31, y + 16, 0xFFFFFFFF, true);
        graphics.text(client.font, String.format("XYZ  %.1f  %.1f  %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ()),
                x + 3, y + 31, 0xFFE5E1DD, true);
        if (CONFIG.markersEnabled && !CONFIG.markers.isEmpty()) {
            ClientConfig.Waypoint waypoint = CONFIG.markers.get(CONFIG.markers.size() - 1);
            graphics.fill(x - 5, y + 53, x + 166, y + 83, 0xB80B0C10);
            graphics.fill(x - 5, y + 53, x + 166, y + 54, 0xFFFF762E);
            graphics.text(client.font, "WAYPOINT  " + waypoint.name, x + 3, y + 57, 0xFFFFA45C, true);
            if (waypoint.dimension.equals(client.level.dimension().identifier().toString())) {
                double distance = Math.sqrt(Math.pow(client.player.getX() - waypoint.x, 2)
                        + Math.pow(client.player.getY() - waypoint.y, 2)
                        + Math.pow(client.player.getZ() - waypoint.z, 2));
                graphics.text(client.font, String.format("%.0f BLOCKS", distance), x + 3, y + 70, 0xFFFFFFFF, true);
            } else {
                graphics.text(client.font, "OTHER DIMENSION", x + 3, y + 70, 0xFFFFFFFF, true);
            }
        }
    }

}
