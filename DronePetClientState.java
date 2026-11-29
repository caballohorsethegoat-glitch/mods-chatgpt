package com.dronmod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Efecto HUD verde breve cuando llega la curación del dron mascota. */
public final class DronePetClientState {
    private static int healTicks;
    private static boolean operator;

    private DronePetClientState() {}

    public static void setOperator(boolean value) {
        operator = value;
    }

    public static boolean isOperator() {
        return operator;
    }

    public static void triggerHeal() {
        healTicks = 18;
    }

    public static void tick() {
        if (healTicks > 0) healTicks--;
    }

    public static void render(DrawContext context) {
        if (healTicks <= 0) return;
        MinecraftClient client = MinecraftClient.getInstance();
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        float strength = healTicks / 18.0f;
        int bands = Math.max(5, Math.min(30, Math.min(width, height) / 22));
        for (int i = 0; i < bands; i++) {
            float f = 1.0f - i / (float) bands;
            int alpha = Math.max(0, Math.min(115, (int) (f * f * 105 * strength)));
            int color = (alpha << 24) | 0x18D65A;
            context.fill(0, i, width, i + 1, color);
            context.fill(0, height - 1 - i, width, height - i, color);
            context.fill(i, 0, i + 1, height, color);
            context.fill(width - 1 - i, 0, width - i, height, color);
        }
    }
}
