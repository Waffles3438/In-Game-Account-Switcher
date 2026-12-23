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

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import org.lwjgl.input.Keyboard;
import ru.vidtu.ias.account.Account;
import ru.vidtu.ias.legacy.IASRender;

import java.util.List;

/**
 * Delete account popup screen.
 *
 * @author VidTu
 */
final class DeletePopupScreen extends PopupScreen {
    /**
     * Prompt text.
     */
    private final String prompt;

    /**
     * Delete handler.
     */
    private final Runnable handler;

    /**
     * Wrapped prompt lines.
     */
    private List<String> label;

    /**
     * Creates a new delete screen.
     *
     * @param parent  Parent screen
     * @param account Account to delete
     * @param handler Delete handler
     */
    DeletePopupScreen(Screen parent, Account account, Runnable handler) {
        super(parent, I18n.translate("ias.delete"), 80, 50);
        this.prompt = I18n.translate("ias.delete.confirm", account.name());
        this.handler = handler;
    }

    @Override
    public void init() {
        // Add delete button.
        PopupButton button = new PopupButton(this.width / 2 - 75, this.height / 2 + 49 - 22, 74, 20, this.title, btn -> {
            this.handler.run();
            this.onClose();
        });
        button.tooltip(this, I18n.translate("ias.delete.hint", "Shift"), 250);
        button.color(1.0F, 0.5F, 0.5F, true);
        this.addButton(button);

        // Add cancel button.
        this.addButton(new PopupButton(this.width / 2 + 1, this.height / 2 + 49 - 22, 74, 20,
                I18n.translate("gui.cancel"), btn -> this.onClose()));

        // Create the label.
        this.label = this.textRenderer.split(this.prompt, 150);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderPopup(mouseX, mouseY, delta);
        IASRender.centered(this.label, this.width / 2, (this.height - this.label.size() * 9) / 2 - 4, 9, 0xFF_FF_FF_FF);
        IASRender.flush();
    }

    @Override
    protected void keyPressed(char chr, int key) {
        // Delete on Enter.
        if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            this.handler.run();
            this.onClose();
            return;
        }

        // Escape.
        super.keyPressed(chr, key);
    }
}
