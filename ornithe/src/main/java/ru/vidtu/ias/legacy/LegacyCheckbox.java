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

import java.util.function.Consumer;

/**
 * Checkbox with a label. Minecraft 1.8.9 has no checkbox widget, so this is drawn manually.
 *
 * @author VidTu
 */
public final class LegacyCheckbox extends IASButton {
    /**
     * Whether the checkbox is checked.
     */
    private boolean checked;

    /**
     * Creates a new checkbox.
     *
     * @param id       Button ID
     * @param font     Font for measuring the label
     * @param x        Checkbox X
     * @param y        Checkbox Y
     * @param label    Checkbox label
     * @param checked  Initial state
     * @param callback State change callback
     */
    public LegacyCheckbox(int id, TextRenderer font, int x, int y, String label, boolean checked, Consumer<Boolean> callback) {
        super(id, x, y, font.getWidth(label) + 24, 20, label, btn -> {
            LegacyCheckbox box = (LegacyCheckbox) btn;
            box.checked = !box.checked;
            callback.accept(box.checked);
        });
        this.checked = checked;
    }

    /**
     * Gets the state.
     *
     * @return Whether the checkbox is checked
     */
    public boolean checked() {
        return this.checked;
    }

    @Override
    public void render(Minecraft minecraft, int mouseX, int mouseY) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        int x = this.x;
        int y = this.y;
        int border = !this.active ? 0xFF_50_50_50 : this.hovered ? 0xFF_FF_FF_FF : 0xFF_A0_A0_A0;
        IASRender.fill(x, y, x + 20, y + 20, border);
        IASRender.fill(x + 1, y + 1, x + 19, y + 19, 0xFF_00_00_00);
        if (this.checked) {
            IASRender.fill(x + 5, y + 5, x + 15, y + 15, this.active ? 0xFF_E0_E0_E0 : 0xFF_70_70_70);
        }
        minecraft.textRenderer.drawWithShadow(this.message, x + 24, y + 6, this.active ? 0xFF_E0_E0_E0 : 0xFF_A0_A0_A0);
        this.tooltip.render(this.hovered, mouseX, mouseY);
    }
}
