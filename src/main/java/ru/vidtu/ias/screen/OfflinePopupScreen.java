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
import net.minecraft.text.Formatting;
import ru.vidtu.ias.IASMinecraft;
import ru.vidtu.ias.account.Account;
import ru.vidtu.ias.account.OfflineAccount;
import ru.vidtu.ias.auth.microsoft.MSAuth;
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.utils.IUtils;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Offline account adding popup screen.
 *
 * @author VidTu
 */
final class OfflinePopupScreen extends PopupScreen {
    /**
     * Account handler.
     */
    private final Consumer<Account> handler;

    /**
     * Name box.
     */
    private PopupBox name;

    /**
     * Done button.
     */
    private PopupButton done;

    /**
     * Whether the screen is locked, because the skin is being loaded.
     */
    private boolean locked;

    /**
     * Whether the Alt key was held on the last tick. Minecraft 1.8.9 has no key release events.
     */
    private boolean alt;

    /**
     * Creates a new offline screen.
     *
     * @param parent  Parent screen
     * @param handler Account handler
     */
    OfflinePopupScreen(Screen parent, Consumer<Account> handler) {
        super(parent, I18n.translate("ias.offline"), 80, 50);
        this.handler = handler;
    }

    @Override
    public void init() {
        // Add nick box.
        PopupBox box = new PopupBox(this.textRenderer, this.width / 2 - 75, this.height / 2 - 10 + 5, 148, 20, I18n.translate("ias.offline.nick"));
        box.setMaxLength(16);
        box.inherit(this.name);
        box.hint(Formatting.DARK_GRAY + (IASConfig.unexpectedPigs ? ("Boar" + this.hashCode()) : "Steve"));
        box.enterAction(this::done);
        this.name = this.addField(box);

        // Add done button.
        this.done = this.addButton(new PopupButton(this.width / 2 - 75, this.height / 2 + 49 - 22, 74, 20,
                I18n.translate("gui.done"), btn -> this.done()));
        this.done.tooltip(this, null, 250);
        this.done.color(1.0F, 0.5F, 0.5F, true);

        // Add cancel button.
        this.addButton(new PopupButton(this.width / 2 + 1, this.height / 2 + 49 - 22, 74, 20,
                I18n.translate("gui.cancel"), btn -> this.onClose()));

        // Update the state.
        this.name.responder(value -> this.type(false));
        this.type(true);
    }

    /**
     * Adds the account, loading its skin, if the nick is valid.
     */
    private void done() {
        // Prevent NPE, just in case.
        if (this.name == null || this.done == null || !this.done.active) return;
        String value = this.name.getText();

        // Skip if blank.
        if (IUtils.isBlank(value)) return;

        // Don't load skins for invalid nicks.
        if (IUtils.warnKey(value) != null) {
            this.handler.accept(new OfflineAccount(value, null));
            return;
        }

        // Load the skin.
        this.locked = true;
        this.type(false);
        MSAuth.nameToMcp(value).whenCompleteAsync((profile, throwable) -> {
            UUID skin = profile != null ? profile.uuid() : null;
            this.handler.accept(new OfflineAccount(value, skin));
        }, IASMinecraft.MAIN);
    }

    /**
     * Updates the state of the done button.
     *
     * @param instant Whether to change the color instantly
     */
    private void type(boolean instant) {
        // Prevent NPE, just in case.
        if (this.done == null || this.name == null) return;

        // Locked.
        if (this.locked) {
            this.done.active = false;
            this.name.active(false);
            this.done.tooltip(null);
            this.done.color(0.5F, 0.5F, 0.5F, instant);
            return;
        }

        // Blank.
        String value = this.name.getText();
        this.name.active(true);
        if (IUtils.isBlank(value)) {
            this.done.active = false;
            this.done.tooltip(I18n.translate("ias.offline.nick.blank"));
            this.done.color(1.0F, 0.5F, 0.5F, instant);
            return;
        }

        // Find the problem, if any.
        String tooltip = null;
        int length = value.length();
        if (length < 3) {
            tooltip = I18n.translate("ias.offline.nick.short", "Alt");
        } else if (length > 16) {
            tooltip = I18n.translate("ias.offline.nick.long", "Alt");
        } else {
            for (int i = 0; i < length; i++) {
                int c = value.codePointAt(i);
                if (c == '_' || c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z') continue;
                tooltip = I18n.translate("ias.offline.nick.chars", new String(Character.toChars(c)), "Alt");
                break;
            }
        }

        // Valid.
        if (tooltip == null) {
            this.done.active = true;
            this.done.color(0.5F, 1.0F, 0.5F, instant);
            this.done.tooltip(null);
            return;
        }

        // Allow invalid nick with Alt held.
        if (Screen.isAltDown()) {
            this.done.active = true;
            this.done.color(0.75F, 0.75F, 0.25F, instant);
        } else {
            this.done.active = false;
            this.done.color(1.0F, 1.0F, 0.5F, instant);
        }
        this.done.tooltip(tooltip);
    }

    @Override
    public void tick() {
        super.tick();

        // Update on Alt press or release.
        boolean alt = Screen.isAltDown();
        if (alt == this.alt) return;
        this.alt = alt;
        this.type(false);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderPopup(mouseX, mouseY, delta);
        if (this.name != null) {
            IASRender.centered(this.name.label(), this.width / 2, this.height / 2 - 10 - 5, 0xFF_FF_FF_FF);
        }
        IASRender.flush();
    }
}
