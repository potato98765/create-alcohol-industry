package com.mrpotato.alcohol_industry.compat.jei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

final class JeiDrawing {

    static final int TEXT_COLOR = 0xFF555555;
    static final int ARROW_WIDTH = 24;

    private JeiDrawing() {
    }

    static void drawCentered(GuiGraphics graphics, Component text, int centerX, int y, int color) {
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
    }

    static Component amount(int millibuckets) {
        return Component.translatable("alcohol_industry.jei.amount", millibuckets);
    }

    static Component time(int ticks) {
        int seconds = ticks / 20;
        String formatted = seconds >= 60 ? (seconds / 60) + "m " + (seconds % 60) + "s" : seconds + "s";
        return Component.translatable("alcohol_industry.jei.time", formatted);
    }
}
