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
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

import java.util.function.Consumer;

/**
 * A 20x20 button drawn from a sprite, for adding to vanilla screens.
 * The sprite contains the normal state at {@code (u, v)} and the hovered state at {@code (u, v + 20)}.
 * <p>
 * Vanilla screens dispatch clicks by button ID, so this button handles the press itself
 * and reports that it was not clicked to keep the screen from processing it.
 *
 * @author VidTu
 */
public final class IconButton extends IASButton {
    /**
     * Button sprite.
     */
    private final Identifier sprite;

    /**
     * Sprite U.
     */
    private final int u;

    /**
     * Sprite V.
     */
    private final int v;

    /**
     * Creates a new button.
     *
     * @param id      Button ID
     * @param x       Button X
     * @param y       Button Y
     * @param sprite  Button sprite
     * @param u       Sprite U
     * @param v       Sprite V
     * @param onPress Press callback
     */
    public IconButton(int id, int x, int y, Identifier sprite, int u, int v, Consumer<IASButton> onPress) {
        super(id, x, y, 20, 20, "", onPress);
        this.sprite = sprite;
        this.u = u;
        this.v = v;
    }

    @Override
    public void render(Minecraft minecraft, int mouseX, int mouseY) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        minecraft.getTextureManager().bind(this.sprite);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        this.drawTexture(this.x, this.y, this.u, this.v + (this.hovered ? 20 : 0), this.width, this.height);
        GlStateManager.disableBlend();
        this.tooltip.render(this.hovered, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(Minecraft minecraft, int mouseX, int mouseY) {
        if (!super.mouseClicked(minecraft, mouseX, mouseY)) return false;
        this.playClickSound(minecraft.getSoundManager());
        this.press();
        return false;
    }
}
