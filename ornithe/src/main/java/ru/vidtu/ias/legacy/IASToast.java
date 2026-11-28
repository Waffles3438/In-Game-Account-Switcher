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
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;

import java.util.List;

/**
 * Simple text notification in the top-right corner, similar to the modern system toasts.
 * Minecraft 1.8.9 only has achievement toasts. Rendered by {@code ToastGuiMixin}.
 *
 * @author VidTu
 */
public final class IASToast {
    /**
     * Toast display duration in milliseconds.
     */
    private static final long DURATION = 5000L;

    /**
     * Toast width.
     */
    private static final int WIDTH = 160;

    /**
     * Toast title, {@code null} if none.
     */
    private static String title;

    /**
     * Wrapped toast text, {@code null} if none.
     */
    private static List<String> lines;

    /**
     * Toast start time.
     */
    private static long start;

    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    private IASToast() {
        throw new AssertionError("No instances.");
    }

    /**
     * Shows the toast.
     *
     * @param title Toast title
     * @param text  Toast text
     */
    public static void show(String title, String text) {
        IASToast.title = title;
        IASToast.lines = Minecraft.getInstance().textRenderer.split(text, WIDTH - 10);
        IASToast.start = Minecraft.getTime();
    }

    /**
     * Gets whether the toast is being shown.
     *
     * @return Whether the toast is active
     */
    public static boolean active() {
        return title != null && (Minecraft.getTime() - start) < DURATION;
    }

    /**
     * Renders the toast. The GUI projection must be set up.
     *
     * @param screenWidth Scaled screen width
     */
    public static void render(int screenWidth) {
        if (!active()) {
            title = null;
            lines = null;
            return;
        }
        TextRenderer font = Minecraft.getInstance().textRenderer;
        int x = screenWidth - WIDTH;
        int height = 20 + lines.size() * 9;
        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        IASRender.fill(x, 0, x + WIDTH, height, 0xE0_20_20_30);
        IASRender.fill(x, height, x + WIDTH, height + 1, 0xFF_FF_FF_00);
        font.drawWithShadow(title, x + 5, 5, 0xFF_FF_FF_00);
        int y = 16;
        for (String line : lines) {
            font.drawWithShadow(line, x + 5, y, 0xFF_FF_FF_FF);
            y += 9;
        }
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
    }
}
