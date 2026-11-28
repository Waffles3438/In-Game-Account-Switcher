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
import ru.vidtu.ias.account.Account;
import ru.vidtu.ias.legacy.IASRender;

import java.util.function.Consumer;

/**
 * Add/edit account popup screen.
 *
 * @author VidTu
 */
final class AddPopupScreen extends PopupScreen {
    /**
     * Account handler.
     */
    private final Consumer<Account> handler;

    /**
     * Creates a new add screen.
     *
     * @param parent  Parent screen
     * @param edit    Whether the account is edited instead of being added
     * @param handler Account handler
     */
    AddPopupScreen(Screen parent, boolean edit, Consumer<Account> handler) {
        super(parent, I18n.translate(edit ? "ias.edit" : "ias.add"), 80, 50);
        this.handler = handler;
    }

    @Override
    public void init() {
        // Add Microsoft button.
        PopupButton button = new PopupButton(this.width / 2 - 75, this.height / 2 - 24, 150, 20,
                I18n.translate("ias.add.microsoft"), btn -> this.minecraft.openScreen(new MicrosoftCryptPopupScreen(this.parent, this.handler)));
        button.tooltip(this, I18n.translate("ias.add.microsoft.tip"), 250);
        button.color(0.5F, 1.0F, 0.5F, true);
        this.addButton(button);

        // Add offline button.
        button = new PopupButton(this.width / 2 - 75, this.height / 2, 150, 20,
                I18n.translate("ias.add.offline"), btn -> this.minecraft.openScreen(new OfflinePopupScreen(this.parent, this.handler)));
        button.tooltip(this, I18n.translate("ias.add.offline.tip"), 250);
        button.color(1.0F, 0.5F, 0.5F, true);
        this.addButton(button);

        // Add cancel button.
        this.addButton(new PopupButton(this.width / 2 - 75, this.height / 2 + 49 - 22, 150, 20,
                I18n.translate("gui.cancel"), btn -> this.onClose()));
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderPopup(mouseX, mouseY, delta);
        IASRender.flush();
    }
}
