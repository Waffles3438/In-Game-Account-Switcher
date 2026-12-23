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

package ru.vidtu.ias.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.util.math.MathHelper;
import ru.vidtu.ias.legacy.IASButton;
import ru.vidtu.ias.legacy.IASRender;

import java.util.function.Consumer;

/**
 * Popup button with color.
 *
 * @author VidTu
 */
final class PopupButton extends IASButton {
    /**
     * Target red color.
     */
    private float red = 1.0F;

    /**
     * Target green color.
     */
    private float green = 1.0F;

    /**
     * Target blue color.
     */
    private float blue = 1.0F;

    /**
     * Current red color.
     */
    private float currentRed = 1.0F;

    /**
     * Current green color.
     */
    private float currentGreen = 1.0F;

    /**
     * Current blue color.
     */
    private float currentBlue = 1.0F;

    /**
     * Current color multiplier.
     */
    private float multiplier = 1.0F;

    /**
     * Last render time, in nanoseconds. Minecraft 1.8.9 doesn't pass tick delta to buttons.
     */
    private long lastRender = System.nanoTime();

    /**
     * Creates a new button.
     *
     * @param x       Button X
     * @param y       Button Y
     * @param width   Button width
     * @param height  Button height
     * @param message Button text
     * @param onPress Press callback
     */
    PopupButton(int x, int y, int width, int height, String message, Consumer<IASButton> onPress) {
        super(0, x, y, width, height, message, onPress);
    }

    /**
     * Sets the button color.
     *
     * @param red     Target red color
     * @param green   Target green color
     * @param blue    Target blue color
     * @param instant Whether to change the color instantly
     */
    void color(float red, float green, float blue, boolean instant) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        if (!instant) return;
        this.currentRed = red;
        this.currentGreen = green;
        this.currentBlue = blue;
    }

    @Override
    public void render(Minecraft minecraft, int mouseX, int mouseY) {
        if (!this.visible) return;

        // Calculate the delta. (20 ticks per second)
        long now = System.nanoTime();
        float delta = Math.min((now - this.lastRender) / 50_000_000.0F, 1.0F);
        this.lastRender = now;

        // Render the button.
        TextRenderer font = minecraft.textRenderer;
        int x = this.x;
        int y = this.y;
        int width = this.width;
        int height = this.height;
        this.hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
        if (this.hovered && this.active) {
            this.multiplier = MathHelper.clamp(this.multiplier - (delta * 0.25F), 0.75F, 1.0F);
        } else {
            this.multiplier = MathHelper.clamp(this.multiplier + (delta * 0.25F), 0.75F, 1.0F);
        }
        this.currentRed += (this.red - this.currentRed) * delta;
        this.currentGreen += (this.green - this.currentGreen) * delta;
        this.currentBlue += (this.blue - this.currentBlue) * delta;
        int r = (int) (this.multiplier * 255.0F * this.currentRed);
        int g = (int) (this.multiplier * 255.0F * this.currentGreen);
        int b = (int) (this.multiplier * 255.0F * this.currentBlue);
        int color = 0xFF_00_00_00 | r << 16 | g << 8 | b;
        IASRender.fill(x, y + 1, x + width, y + height - 1, color);
        IASRender.fill(x + 1, y, x + width - 1, y + 1, color);
        IASRender.fill(x + 1, y + height - 1, x + width - 1, y + height, color);
        font.draw(this.message, x + (width - font.getWidth(this.message)) / 2, y + height / 2 - 4, 0xFF_00_00_00);
        this.tooltip.render(this.hovered, mouseX, mouseY);
    }

    @Override
    public String toString() {
        return "PopupButton{" +
                "red=" + this.red +
                ", green=" + this.green +
                ", blue=" + this.blue +
                ", currentRed=" + this.currentRed +
                ", currentGreen=" + this.currentGreen +
                ", currentBlue=" + this.currentBlue +
                ", multiplier=" + this.multiplier +
                '}';
    }
}
