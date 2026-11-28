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
import net.minecraft.client.gui.screen.Screen;
import ru.vidtu.ias.legacy.IASRender;

/**
 * Base popup screen, drawn as a box over the dimmed parent screen.
 *
 * @author VidTu
 */
abstract class PopupScreen extends IASScreen {
    /**
     * Half of the popup box width.
     */
    private final int halfWidth;

    /**
     * Half of the popup box height.
     */
    final int halfHeight;

    /**
     * Creates a new popup screen.
     *
     * @param parent     Parent screen, {@code null} if none
     * @param title      Screen title
     * @param halfWidth  Half of the popup box width
     * @param halfHeight Half of the popup box height
     */
    PopupScreen(Screen parent, String title, int halfWidth, int halfHeight) {
        super(parent, title);
        this.halfWidth = halfWidth;
        this.halfHeight = halfHeight;
    }

    @Override
    public void init(Minecraft minecraft, int width, int height) {
        // Lay out the parent screen, so it can be drawn in the background.
        if (this.parent != null) {
            this.parent.init(minecraft, width, height);
        }
        super.init(minecraft, width, height);
    }

    /**
     * Renders the parent screen, the popup box, the widgets, and the title.
     *
     * @param mouseX Mouse X
     * @param mouseY Mouse Y
     * @param delta  Tick delta
     */
    final void renderPopup(int mouseX, int mouseY, float delta) {
        // Render the parent and the background.
        if (this.parent != null) {
            this.parent.render(0, 0, delta);
            IASRender.fill(0, 0, this.width, this.height, 0x80_00_00_00);
        } else {
            this.renderBackground();
        }
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int w = this.halfWidth;
        int h = this.halfHeight;
        IASRender.fill(centerX - w, centerY - h, centerX + w, centerY + h, 0xF8_20_20_30);
        IASRender.fill(centerX - w + 1, centerY - h - 1, centerX + w - 1, centerY - h, 0xF8_20_20_30);
        IASRender.fill(centerX - w + 1, centerY + h, centerX + w - 1, centerY + h + 1, 0xF8_20_20_30);

        // Render the widgets and the title.
        this.renderWidgets(mouseX, mouseY, delta);
        this.renderLarge(this.title, this.height / 4 - this.halfHeight / 2);
    }
}
