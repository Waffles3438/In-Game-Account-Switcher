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

import ru.vidtu.ias.legacy.IASButton;
import ru.vidtu.ias.legacy.IASRender;

import java.util.List;

/**
 * Screen with a title, a message, and a single button. Minecraft 1.8.9 has no such screen.
 *
 * @author VidTu
 */
final class AlertScreen extends IASScreen {
    /**
     * Action on pressing the button or closing the screen.
     */
    private final Runnable action;

    /**
     * Message text.
     */
    private final String message;

    /**
     * Button text.
     */
    private final String button;

    /**
     * Wrapped message lines.
     */
    private List<String> lines;

    /**
     * Creates a new alert screen.
     *
     * @param action  Action on pressing the button or closing the screen
     * @param title   Screen title
     * @param message Message text
     * @param button  Button text
     */
    AlertScreen(Runnable action, String title, String message, String button) {
        super(null, title);
        this.action = action;
        this.message = message;
        this.button = button;
    }

    @Override
    public void init() {
        this.lines = this.textRenderer.split(this.message, this.width - 50);
        int y = Math.min(this.height - 24, this.height / 2 + this.lines.size() * 9 / 2 + 12);
        this.addButton(new IASButton(0, this.width / 2 - 100, y, 200, 20, this.button, btn -> this.action.run()));
    }

    @Override
    void onClose() {
        this.action.run();
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderBackground();
        int y = Math.max(5, this.height / 2 - this.lines.size() * 9 / 2 - 4);
        IASRender.centered(this.title, this.width / 2, y - 18, 0xFF_FF_FF_FF);
        IASRender.centered(this.lines, this.width / 2, y, 9, 0xFF_FF_FF_FF);
        this.renderWidgets(mouseX, mouseY, delta);
        IASRender.flush();
    }
}
