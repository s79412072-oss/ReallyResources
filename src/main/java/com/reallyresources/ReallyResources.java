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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ReallyResources implements ClientModInitializer {
    public static final String MOD_ID = "really_resources";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ClientConfig CONFIG = ClientConfig.load();

    private static KeyMapping openMenu;
    private static KeyMapping addMarker;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.really_resources.open_menu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RIGHT_SHIFT,
                category
        ));
        addMarker = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.really_resources.add_marker",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_M,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.setScreen(new RRScreen());
            }
            while (addMarker.consumeClick()) {
                if (client.player != null && client.level != null) {
                    CONFIG.addMarker(client.player.getX(), client.player.getY(), client.player.getZ(),
                            client.level.dimension().identifier().toString());
                    client.player.displayClientMessage(Component.literal("§a[RR] Метка сохранена."), true);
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

    private static void renderHud(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !CONFIG.hudEnabled) return;

        int x = CONFIG.hudX;
        int y = CONFIG.hudY;
        graphics.fill(x - 5, y - 5, x + 154, y + 49, 0xA8171B28);
        graphics.fill(x - 5, y - 5, x - 2, y + 49, 0xFFFF5B55);
        graphics.text(client.font, "REALLY RESOURCES", x + 3, y, 0xFFFFD36E, true);
        graphics.text(client.font, "FPS  " + client.getFps(), x + 3, y + 14, 0xFFFFFFFF, true);
        graphics.text(client.font, String.format("XYZ  %.1f / %.1f / %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ()),
                x + 3, y + 28, 0xFFD8E1F0, true);
    }
}
