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
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.crypt.DummyCrypt;
import ru.vidtu.ias.crypt.HardwareCrypt;
import ru.vidtu.ias.legacy.IASRender;

import java.util.function.Consumer;

/**
 * Microsoft crypt selection popup screen.
 *
 * @author VidTu
 */
final class MicrosoftCryptPopupScreen extends PopupScreen {
    /**
     * Account handler.
     */
    private final Consumer<Account> handler;

    /**
     * "No crypt" button.
     */
    private PopupButton plain;

    /**
     * Creates a new crypt screen.
     *
     * @param parent  Parent screen
     * @param handler Account handler
     */
    MicrosoftCryptPopupScreen(Screen parent, Consumer<Account> handler) {
        super(parent, I18n.translate("ias.microsoft"), 80, 80);
        this.handler = handler;
    }

    @Override
    public void init() {
        // Add password crypt button.
        PopupButton button = new PopupButton(this.width / 2 - 75, this.height / 2 - 24 - 12, 150, 20,
                I18n.translate("ias.microsoft.password"), btn -> this.minecraft.openScreen(new MicrosoftPopupScreen(this.parent, this.handler, null)));
        button.tooltip(this, I18n.translate("ias.microsoft.password.tip"), 250);
        button.color(0.5F, 1.0F, 0.5F, true);
        this.addButton(button);

        // Add hardware crypt button.
        button = new PopupButton(this.width / 2 - 75, this.height / 2 - 12, 150, 20,
                I18n.translate("ias.microsoft.hardware"), btn -> this.minecraft.openScreen(new MicrosoftPopupScreen(this.parent, this.handler, HardwareCrypt.INSTANCE_V2)));
        button.tooltip(this, I18n.translate("ias.microsoft.hardware.tip"), 250);
        button.color(1.0F, 1.0F, 0.5F, true);
        this.addButton(button);

        // Add no crypt button.
        this.plain = new PopupButton(this.width / 2 - 75, this.height / 2 + 12, 150, 20,
                I18n.translate("ias.microsoft.plain"), btn -> this.minecraft.openScreen(new MicrosoftPopupScreen(this.parent, this.handler, DummyCrypt.INSTANCE)));
        if (IASConfig.allowNoCrypt) {
            this.plain.tooltip(this, I18n.translate("ias.microsoft.plain.tip.off", "Alt", Keyboard.getKeyName(Keyboard.KEY_Y)), 250);
        } else {
            this.plain.tooltip(this, I18n.translate("ias.microsoft.plain.tip.no"), 250);
        }
        this.plain.color(1.0F, 0.5F, 0.5F, true);
        this.plain.active = false;
        this.addButton(this.plain);

        // Add cancel button.
        this.addButton(new PopupButton(this.width / 2 - 75, this.height / 2 + 79 - 22, 150, 20,
                I18n.translate("gui.cancel"), btn -> this.onClose()));
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderPopup(mouseX, mouseY, delta);
        IASRender.flush();
    }

    @Override
    protected void keyPressed(char chr, int key) {
        // Enable the "no crypt" button.
        if (key == Keyboard.KEY_Y && IASConfig.allowNoCrypt && this.plain != null && !this.plain.active && Screen.isAltDown()) {
            this.plain.active = true;
            this.plain.tooltip(I18n.translate("ias.microsoft.plain.tip.on"));
            this.plain.color(1.0F, 0.25F, 0.25F, false);
        }

        // Escape.
        super.keyPressed(chr, key);
    }
}
