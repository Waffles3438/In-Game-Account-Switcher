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

import net.minecraft.client.render.TextRenderer;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.legacy.IASTextField;

/**
 * Popup text field with a custom border.
 *
 * @author VidTu
 */
final class PopupBox extends IASTextField {
    /**
     * Creates a new popup box.
     *
     * @param font   Font renderer
     * @param x      Box X
     * @param y      Box Y
     * @param width  Box width
     * @param height Box height
     * @param label  Box label
     */
    PopupBox(TextRenderer font, int x, int y, int width, int height, String label) {
        super(0, font, x, y, width, height, label);
    }

    @Override
    public boolean hasBorder() {
        // Hacky way to disable the vanilla border without changing the text offsets,
        // which are checked via the field, while the border is drawn via this method.
        return false;
    }

    @Override
    public int getInnerWidth() {
        // Counterpart to the hack above, see hasBorder().
        return this.width - 8;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!this.isVisible()) return;
        int x = this.x;
        int y = this.y;
        int width = this.width;
        int height = this.height;
        IASRender.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF_00_00_00);
        IASRender.fill(x + 1, y, x + width - 1, y + 1, 0xFF_FF_FF_FF);
        IASRender.fill(x + 1, y + height - 1, x + width - 1, y + height, 0xFF_FF_FF_FF);
        IASRender.fill(x, y + 1, x + 1, y + height - 1, 0xFF_FF_FF_FF);
        IASRender.fill(x + width - 1, y + 1, x + width, y + height - 1, 0xFF_FF_FF_FF);
        super.render(mouseX, mouseY);
    }

    @Override
    public String toString() {
        return "PopupBox{}";
    }
}
