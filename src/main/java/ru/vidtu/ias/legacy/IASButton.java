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
import net.minecraft.client.gui.widget.ButtonWidget;

import java.util.function.Consumer;

/**
 * Button with a press callback and a delayed tooltip.
 * Minecraft 1.8.9 buttons only have numeric IDs handled by the screen.
 *
 * @author VidTu
 */
public class IASButton extends ButtonWidget {
    /**
     * Button tooltip.
     */
    protected final LegacyTooltip tooltip = new LegacyTooltip();

    /**
     * Press callback.
     */
    private final Consumer<IASButton> onPress;

    /**
     * Creates a new button.
     *
     * @param id      Button ID
     * @param x       Button X
     * @param y       Button Y
     * @param width   Button width
     * @param height  Button height
     * @param message Button text
     * @param onPress Press callback
     */
    public IASButton(int id, int x, int y, int width, int height, String message, Consumer<IASButton> onPress) {
        super(id, x, y, width, height, message);
        this.onPress = onPress;
    }

    /**
     * Sets the tooltip.
     *
     * @param screen  Owner screen
     * @param tooltip Tooltip text, {@code null} to remove
     * @param delay   Delay in milliseconds before showing
     * @return This button for chaining
     */
    public IASButton tooltip(Screen screen, String tooltip, int delay) {
        this.tooltip.set(screen, tooltip, delay);
        return this;
    }

    /**
     * Sets the tooltip text, keeping the screen and delay.
     *
     * @param tooltip Tooltip text, {@code null} to remove
     */
    public void tooltip(String tooltip) {
        this.tooltip.text(tooltip);
    }

    /**
     * Presses the button.
     */
    public void press() {
        this.onPress.accept(this);
    }

    @Override
    public void render(Minecraft minecraft, int mouseX, int mouseY) {
        super.render(minecraft, mouseX, mouseY);
        if (!this.visible) return;
        this.tooltip.render(this.isHovered(), mouseX, mouseY);
    }

    /**
     * Gets the height.
     *
     * @return Button height
     */
    public int getHeight() {
        return this.height;
    }
}
