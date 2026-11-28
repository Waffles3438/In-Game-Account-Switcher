/*
 * In-Game Account Switcher is a third-party mod for Minecraft Java Edition that
 * allows you to change your logged in account in-game, without restarting it.
 *
 * Copyright (C) 2015-2022 The_Fireplace
 * Copyright (C) 2021-2026 VidTu
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>
 */

package ru.vidtu.ias.legacy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;

import java.util.ArrayList;
import java.util.List;

/**
 * Rendering helpers for Minecraft 1.8.9, which lacks many of the modern GUI utilities.
 *
 * @author VidTu
 */
public final class IASRender {
    /**
     * Elements to draw after the screen has been drawn, e.g. tooltips.
     */
    private static final List<Runnable> LAST_PASS = new ArrayList<>();

    /**
     * Drawer with access to the protected {@link GuiElement} methods.
     */
    private static final Drawer DRAWER = new Drawer();

    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    private IASRender() {
        throw new AssertionError("No instances.");
    }

    /**
     * Schedules the element to be drawn after the screen has been drawn.
     *
     * @param callback Drawing callback
     */
    public static void lastPass(Runnable callback) {
        LAST_PASS.add(callback);
    }

    /**
     * Draws and clears all elements scheduled by {@link #lastPass(Runnable)}.
     */
    public static void flush() {
        if (LAST_PASS.isEmpty()) return;
        List<Runnable> copy = new ArrayList<>(LAST_PASS);
        LAST_PASS.clear();
        for (Runnable callback : copy) {
            callback.run();
        }
    }

    /**
     * Draws the tooltip. Mirrors the protected {@code Screen#renderTooltip(List, int, int)}.
     *
     * @param lines        Tooltip lines
     * @param mouseX       Mouse X
     * @param mouseY       Mouse Y
     * @param screenWidth  Screen width
     * @param screenHeight Screen height
     */
    public static void tooltip(List<String> lines, int mouseX, int mouseY, int screenWidth, int screenHeight) {
        if (lines.isEmpty()) return;
        TextRenderer font = Minecraft.getInstance().textRenderer;
        GlStateManager.disableRescaleNormal();
        Lighting.turnOff();
        GlStateManager.disableLighting();
        GlStateManager.disableDepthTest();
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, font.getWidth(line));
        }
        int x = mouseX + 12;
        int y = mouseY - 12;
        int height = 8;
        if (lines.size() > 1) {
            height += 2 + (lines.size() - 1) * 10;
        }
        if (x + width > screenWidth) {
            x -= 28 + width;
        }
        if (y + height + 6 > screenHeight) {
            y = screenHeight - height - 6;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translatef(0.0F, 0.0F, 300.0F);
        int background = 0xF0_10_00_10;
        DRAWER.gradient(x - 3, y - 4, x + width + 3, y - 3, background, background);
        DRAWER.gradient(x - 3, y + height + 3, x + width + 3, y + height + 4, background, background);
        DRAWER.gradient(x - 3, y - 3, x + width + 3, y + height + 3, background, background);
        DRAWER.gradient(x - 4, y - 3, x - 3, y + height + 3, background, background);
        DRAWER.gradient(x + width + 3, y - 3, x + width + 4, y + height + 3, background, background);
        int borderStart = 0x50_50_00_FF;
        int borderEnd = (borderStart & 0xFE_FE_FE) >> 1 | borderStart & 0xFF_00_00_00;
        DRAWER.gradient(x - 3, y - 3 + 1, x - 3 + 1, y + height + 3 - 1, borderStart, borderEnd);
        DRAWER.gradient(x + width + 2, y - 3 + 1, x + width + 3, y + height + 3 - 1, borderStart, borderEnd);
        DRAWER.gradient(x - 3, y - 3, x + width + 3, y - 3 + 1, borderStart, borderStart);
        DRAWER.gradient(x - 3, y + height + 2, x + width + 3, y + height + 3, borderEnd, borderEnd);
        for (int i = 0; i < lines.size(); i++) {
            font.drawWithShadow(lines.get(i), x, y, -1);
            if (i == 0) {
                y += 2;
            }
            y += 10;
        }
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
        GlStateManager.enableDepthTest();
        Lighting.turnOn();
        GlStateManager.enableRescaleNormal();
    }

    /**
     * Draws the text centered.
     *
     * @param text    Text to draw
     * @param centerX Center X
     * @param y       Top Y
     * @param color   Text color (ARGB)
     */
    public static void centered(String text, int centerX, int y, int color) {
        TextRenderer font = Minecraft.getInstance().textRenderer;
        font.drawWithShadow(text, centerX - font.getWidth(text) / 2, y, color);
    }

    /**
     * Draws the lines centered.
     *
     * @param lines   Lines to draw
     * @param centerX Center X
     * @param y       Top Y
     * @param spacing Line spacing
     * @param color   Text color (ARGB)
     */
    public static void centered(List<String> lines, int centerX, int y, int spacing, int color) {
        for (String line : lines) {
            centered(line, centerX, y, color);
            y += spacing;
        }
    }

    /**
     * Fills the rectangle.
     *
     * @param x1    Left X
     * @param y1    Top Y
     * @param x2    Right X
     * @param y2    Bottom Y
     * @param color Fill color (ARGB)
     */
    public static void fill(int x1, int y1, int x2, int y2, int color) {
        GuiElement.fill(x1, y1, x2, y2, color);
    }

    /**
     * Drawer with access to the protected {@link GuiElement} methods.
     *
     * @author VidTu
     */
    private static final class Drawer extends GuiElement {
        /**
         * Fills the rectangle with the vertical gradient.
         *
         * @param x1     Left X
         * @param y1     Top Y
         * @param x2     Right X
         * @param y2     Bottom Y
         * @param color1 Top color (ARGB)
         * @param color2 Bottom color (ARGB)
         */
        private void gradient(int x1, int y1, int x2, int y2, int color1, int color2) {
            this.fillGradient(x1, y1, x2, y2, color1, color2);
        }
    }
}
