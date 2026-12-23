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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.vidtu.ias.IAS;
import ru.vidtu.ias.IASMinecraft;
import ru.vidtu.ias.account.MicrosoftAccount;
import ru.vidtu.ias.auth.LoginData;
import ru.vidtu.ias.auth.handlers.LoginHandler;
import ru.vidtu.ias.utils.Futures;

import java.util.concurrent.CompletableFuture;

/**
 * Login popup screen.
 *
 * @author VidTu
 */
final class LoginPopupScreen extends AuthPopupScreen implements LoginHandler {
    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = LogManager.getLogger("IAS/LoginPopupScreen");

    /**
     * Password future, {@code null} if not requested.
     */
    private volatile CompletableFuture<String> passFuture;

    /**
     * Creates a new login screen.
     *
     * @param parent Parent screen
     */
    LoginPopupScreen(Screen parent) {
        super(parent, "gui.cancel");
    }

    @Override
    boolean needsPassword() {
        return this.passFuture != null;
    }

    @Override
    void submitPassword(String password) {
        CompletableFuture<String> future = this.passFuture;
        if (future == null) return;
        future.complete(password);
    }

    @Override
    void onClose() {
        CompletableFuture<String> future = this.passFuture;
        if (future != null) {
            future.complete(null);
        }
        this.minecraft.openScreen(this.parent);
    }

    @Override
    public CompletableFuture<String> password() {
        CompletableFuture<String> existing = this.passFuture;
        if (existing != null) return existing;
        CompletableFuture<String> future = new CompletableFuture<>();
        this.passFuture = future;
        future.thenAcceptAsync(password -> {
            this.passFuture = null;
            this.init(this.minecraft, this.width, this.height);
        }, IASMinecraft.MAIN);
        IASMinecraft.MAIN.execute(() -> this.init(this.minecraft, this.width, this.height));
        return future;
    }

    @Override
    public void success(LoginData data, boolean changed) {
        // Skip if cancelled.
        if (this.cancelled()) return;

        // User cancelled the password input.
        if (data == null) {
            IASMinecraft.MAIN.execute(() -> {
                if (this.cancelled()) return;
                this.minecraft.openScreen(this.parent);
            });
            return;
        }

        // Save the storage.
        this.stage(MicrosoftAccount.SERVICES);
        if (changed) {
            try {
                IAS.disclaimersStorage();
                IAS.saveStorage();
            } catch (Throwable t) {
                LOGGER.error("IAS: Unable to save storage.", t);
            }
        }

        // Change the account.
        // Close the popup, whether the account was changed now or queued until disconnecting.
        CompletableFuture<Void> future = IASMinecraft.account(this.minecraft, data).thenAcceptAsync(applied -> {
            if (this.cancelled()) return;
            this.minecraft.openScreen(this.parent);
        }, IASMinecraft.MAIN);
        Futures.exceptionallyAsync(future, t -> {
            this.error(new RuntimeException("Unable to change account.", t));
            return null;
        }, IAS.executor());
    }

    @Override
    public void error(Throwable error) {
        LOGGER.error("IAS: Login error.", error);
        this.showError(error);
    }
}
