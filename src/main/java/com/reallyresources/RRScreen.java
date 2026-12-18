package com.reallyresources;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class RRScreen extends Screen {

    public RRScreen() {
        super(Component.literal("Really Resources Client"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 105;
        int top = this.height / 2 - 70;
        addRenderableWidget(Button.builder(label("HUD", ReallyResources.CONFIG.hudEnabled), button -> {
            ReallyResources.CONFIG.hudEnabled = !ReallyResources.CONFIG.hudEnabled;
            button.setMessage(label("HUD", ReallyResources.CONFIG.hudEnabled));
            ReallyResources.CONFIG.save();
        }).bounds(left, top, 210, 20).build());

        addRenderableWidget(Button.builder(label("Fullbright", ReallyResources.CONFIG.fullbrightEnabled), button -> {
            ReallyResources.CONFIG.fullbrightEnabled = !ReallyResources.CONFIG.fullbrightEnabled;
            Minecraft mc = Minecraft.getInstance();
            mc.options.gamma().set(ReallyResources.CONFIG.fullbrightEnabled ? 16.0 : ReallyResources.NORMAL_GAMMA);
            button.setMessage(label("Fullbright", ReallyResources.CONFIG.fullbrightEnabled));
            ReallyResources.CONFIG.save();
        }).bounds(left, top + 25, 210, 20).build());

        addRenderableWidget(Button.builder(label("Метки", ReallyResources.CONFIG.markersEnabled), button -> {
            ReallyResources.CONFIG.markersEnabled = !ReallyResources.CONFIG.markersEnabled;
            button.setMessage(label("Метки", ReallyResources.CONFIG.markersEnabled));
            ReallyResources.CONFIG.save();
        }).bounds(left, top + 50, 210, 20).build());

        addRenderableWidget(Button.builder(label("Performance", ReallyResources.CONFIG.performanceMode), button -> {
            ReallyResources.CONFIG.performanceMode = !ReallyResources.CONFIG.performanceMode;
            Minecraft mc = Minecraft.getInstance();
            mc.options.renderDistance().set(ReallyResources.CONFIG.performanceMode
                    ? Math.min(8, ReallyResources.NORMAL_RENDER_DISTANCE) : ReallyResources.NORMAL_RENDER_DISTANCE);
            button.setMessage(label("Performance", ReallyResources.CONFIG.performanceMode));
            ReallyResources.CONFIG.save();
        }).bounds(left, top + 75, 210, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Сохранить конфиг"), button -> {
            ReallyResources.CONFIG.saveProfile();
            if (Minecraft.getInstance().player != null)
                Minecraft.getInstance().player.displayClientMessage(Component.literal("§a[RR] Конфиг сохранён."), true);
        }).bounds(left, top + 105, 210, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Загрузить конфиг"), button -> {
            ReallyResources.CONFIG.loadProfile();
            Minecraft.getInstance().setScreen(new RRScreen());
        }).bounds(left, top + 130, 210, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> onClose())
                .bounds(left, top + 155, 210, 20).build());
    }

    private static Component label(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xB8101420);
        int left = width / 2 - 120;
        int top = height / 2 - 105;
        graphics.fill(left, top, left + 240, top + 300, 0xFF20283A);
        graphics.fill(left, top, left + 240, top + 3, 0xFFFF5B55);
        graphics.text(font, "REALLY RESOURCES", left + 18, top + 15, 0xFFFFD36E, true);
        graphics.text(font, "CLIENT  /  26.1.2 FABRIC", left + 18, top + 31, 0xFFB7C2D8, true);
        graphics.text(font, "Right Shift — меню  |  M — добавить метку", left + 18, top + 275, 0xFFB7C2D8, true);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }
}
