package com.reallyresources;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RRScreen extends Screen {
    private final String category;
    private static final String[] TABS = {"VISUALS", "HUD", "MARKERS", "PERFORMANCE", "CONFIGS"};

    public RRScreen() { this("VISUALS"); }
    private RRScreen(String category) {
        super(Component.literal("Really Resources"));
        this.category = category;
    }

    @Override
    protected void init() {
        int panelX = Math.max(12, width / 2 - 205);
        int panelY = Math.max(12, height / 2 - 135);
        int sideX = panelX + 14;
        int contentX = panelX + 130;
        for (int i = 0; i < TABS.length; i++) {
            final String tab = TABS[i];
            addRenderableWidget(Button.builder(Component.literal((tab.equals(category) ? "»  " : "   ") + tab),
                    b -> Minecraft.getInstance().setScreen(new RRScreen(tab)))
                    .bounds(sideX, panelY + 52 + i * 31, 102, 24).build());
        }

        int y = panelY + 62;
        switch (category) {
            case "VISUALS" -> {
                toggle(contentX, y, "Fullbright", ReallyResources.CONFIG.fullbrightEnabled, () -> {
                    ReallyResources.CONFIG.fullbrightEnabled = !ReallyResources.CONFIG.fullbrightEnabled;
                    ReallyResources.applyClientOptions();
                });
                toggle(contentX, y + 39, "Waypoint indicators", ReallyResources.CONFIG.markersEnabled, () ->
                        ReallyResources.CONFIG.markersEnabled = !ReallyResources.CONFIG.markersEnabled);
            }
            case "HUD" -> {
                toggle(contentX, y, "Client HUD", ReallyResources.CONFIG.hudEnabled, () ->
                        ReallyResources.CONFIG.hudEnabled = !ReallyResources.CONFIG.hudEnabled);
                addAction(contentX, y + 39, "RESET HUD POSITION", () -> {
                    ReallyResources.CONFIG.hudX = 8;
                    ReallyResources.CONFIG.hudY = 8;
                });
            }
            case "MARKERS" -> {
                toggle(contentX, y, "World markers", ReallyResources.CONFIG.markersEnabled, () ->
                        ReallyResources.CONFIG.markersEnabled = !ReallyResources.CONFIG.markersEnabled);
                addAction(contentX, y + 39, "ADD MARKER  [M]", () -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player != null && mc.level != null)
                        ReallyResources.CONFIG.addMarker(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                                mc.level.dimension().identifier().toString());
                });
            }
            case "PERFORMANCE" -> toggle(contentX, y, "Performance mode", ReallyResources.CONFIG.performanceMode, () -> {
                ReallyResources.CONFIG.performanceMode = !ReallyResources.CONFIG.performanceMode;
                ReallyResources.applyClientOptions();
            });
            case "CONFIGS" -> {
                addAction(contentX, y, "SAVE CONFIG", ReallyResources.CONFIG::saveProfile);
                addAction(contentX, y + 39, "LOAD CONFIG", () -> {
                    ReallyResources.CONFIG.loadProfile();
                    ReallyResources.applyClientOptions();
                    Minecraft.getInstance().setScreen(new RRScreen("CONFIGS"));
                });
            }
        }
        addRenderableWidget(Button.builder(Component.literal("CLOSE  [ESC]"), b -> onClose())
                .bounds(panelX + 14, panelY + 244, 102, 23).build());
    }

    private void toggle(int x, int y, String name, boolean enabled, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(name + "   " + (enabled ? "ON" : "OFF")), b -> {
            action.run();
            ReallyResources.CONFIG.save();
            Minecraft.getInstance().setScreen(new RRScreen(category));
        }).bounds(x, y, 250, 28).build());
    }

    private void addAction(int x, int y, String name, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(name), b -> {
            action.run();
            ReallyResources.CONFIG.save();
            Minecraft.getInstance().setScreen(new RRScreen(category));
        }).bounds(x, y, 250, 28).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xA9000000);
        int x = Math.max(12, width / 2 - 205);
        int y = Math.max(12, height / 2 - 135);
        g.fill(x, y, x + 410, y + 278, 0xF20D1017);
        g.fill(x, y, x + 410, y + 2, 0xFFFF762E);
        g.fill(x + 122, y + 42, x + 123, y + 260, 0xFF34343A);
        g.text(font, "RV", x + 15, y + 13, 0xFFFF762E, true);
        g.text(font, "REALLY VISUALS  /  RESOURCES", x + 47, y + 13, 0xFFF4F0EC, true);
        g.text(font, "CLIENT MENU", x + 15, y + 31, 0xFF9B9BA4, true);
        g.text(font, category, x + 140, y + 17, 0xFFFFA45C, true);
        g.text(font, "Minecraft 26.1.2  •  Fabric", x + 140, y + 35, 0xFF9B9BA4, true);
        g.text(font, "RIGHT SHIFT  /  CLOSE WITH ESC", x + 140, y + 257, 0xFF777984, true);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override public void onClose() { Minecraft.getInstance().setScreen(null); }
}
