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
import net.minecraft.client.gui.screen.Screen;

import java.util.List;

/**
 * Delayed tooltip for widgets, drawn via {@link IASRender#lastPass(Runnable)}.
 *
 * @author VidTu
 */
public final class LegacyTooltip {
    /**
     * Owner screen, {@code null} if not set.
     */
    private Screen screen;

    /**
     * Wrapped tooltip lines, {@code null} if none.
     */
    private List<String> tooltip;

    /**
     * Delay in milliseconds before showing.
     */
    private int delay;

    /**
     * Last time the widget was not hovered.
     */
    private long lastFree = Minecraft.getTime();

    /**
     * Sets the tooltip.
     *
     * @param screen  Owner screen
     * @param tooltip Tooltip text, {@code null} to remove
     * @param delay   Delay in milliseconds before showing
     */
    public void set(Screen screen, String tooltip, int delay) {
        this.screen = screen;
        this.delay = delay;
        this.text(tooltip);
    }

    /**
     * Sets the tooltip text, keeping the screen and delay.
     *
     * @param tooltip Tooltip text, {@code null} to remove
     */
    public void text(String tooltip) {
        if (this.screen == null || tooltip == null) {
            this.tooltip = null;
            return;
        }
        this.tooltip = Minecraft.getInstance().textRenderer.split(tooltip, Math.max(100, this.screen.width / 2));
    }

    /**
     * Renders the tooltip, if hovered for long enough.
     *
     * @param hovered Whether the widget is hovered
     * @param mouseX  Mouse X
     * @param mouseY  Mouse Y
     */
    public void render(boolean hovered, int mouseX, int mouseY) {
        if (!hovered) {
            this.lastFree = Minecraft.getTime();
            return;
        }
        List<String> lines = this.tooltip;
        Screen owner = this.screen;
        if (owner == null || lines == null || (Minecraft.getTime() - this.lastFree) < this.delay) return;
        IASRender.lastPass(() -> IASRender.tooltip(lines, mouseX, mouseY, owner.width, owner.height));
    }
}
