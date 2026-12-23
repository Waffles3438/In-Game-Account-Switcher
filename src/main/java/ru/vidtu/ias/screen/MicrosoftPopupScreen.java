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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.vidtu.ias.IAS;
import ru.vidtu.ias.IASMinecraft;
import ru.vidtu.ias.account.Account;
import ru.vidtu.ias.account.MicrosoftAccount;
import ru.vidtu.ias.auth.handlers.CreateHandler;
import ru.vidtu.ias.auth.microsoft.MSAuthClient;
import ru.vidtu.ias.auth.microsoft.MSAuthServer;
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.crypt.Crypt;
import ru.vidtu.ias.crypt.PasswordCrypt;
import ru.vidtu.ias.utils.Futures;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Microsoft account adding popup screen.
 *
 * @author VidTu
 */
final class MicrosoftPopupScreen extends AuthPopupScreen implements CreateHandler {
    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = LogManager.getLogger("IAS/MicrosoftPopupScreen");

    /**
     * Account handler.
     */
    private final Consumer<Account> handler;

    /**
     * Crypt method, {@code null} if the password is not entered yet.
     */
    private volatile Crypt crypt;

    /**
     * MS auth client, {@code null} if not started.
     */
    private MSAuthClient client;

    /**
     * MS auth server, {@code null} if not started.
     */
    private MSAuthServer server;

    /**
     * Creates a new add screen.
     *
     * @param parent  Parent screen
     * @param handler Account handler
     * @param crypt   Crypt method, {@code null} to use the password crypt
     */
    MicrosoftPopupScreen(Screen parent, Consumer<Account> handler, Crypt crypt) {
        super(parent, "gui.back");
        this.handler = handler;
        this.crypt = crypt;
    }

    @Override
    boolean needsPassword() {
        return this.crypt == null;
    }

    @Override
    void submitPassword(String password) {
        if (this.crypt != null) return;
        this.crypt = new PasswordCrypt(password);
        this.init(this.minecraft, this.width, this.height);
    }

    @Override
    public void init() {
        super.init();

        // Start the auth.
        IAS.executor().execute(() -> {
            if (IASConfig.useServerAuth()) {
                this.server();
            } else {
                this.client();
            }
        });
    }

    /**
     * Starts the auth via the device code. (client)
     */
    private void client() {
        try {
            // Skip if no crypt or already started.
            if (this.crypt == null || this.server != null || this.client != null) return;

            // Start the client.
            this.client = new MSAuthClient(this.crypt, this);
            CompletableFuture<Void> future = this.client.start().thenAcceptAsync(auth -> {
                // Skip if cancelled.
                if (auth == null || this.cancelled()) return;

                // Show the link and the code.
                LOGGER.info("IAS: Opening client link...");
                String url = auth.uri().toString();
                this.stage(MicrosoftAccount.CLIENT_BROWSER,
                        Formatting.GOLD + url + Formatting.YELLOW,
                        Formatting.GOLD + auth.user() + Formatting.YELLOW);
                IASMinecraft.openUrl(url);
                Screen.setClipboard(auth.user());
            }, IASMinecraft.MAIN);
            Futures.exceptionallyAsync(future, t -> {
                this.error(new RuntimeException("Unable to handle client.", t));
                return null;
            }, IAS.executor());
        } catch (Throwable t) {
            this.error(new RuntimeException("Unable to create client.", t));
        }
    }

    /**
     * Starts the auth via the local HTTP server. (server)
     */
    private void server() {
        try {
            // Skip if no crypt or already started.
            if (this.crypt == null || this.server != null || this.client != null) return;

            // Start the server.
            MSAuthServer server = new MSAuthServer(I18n.translate("ias.login.done"), this.crypt, this);
            this.server = server;
            CompletableFuture<Void> future = CompletableFuture.runAsync(server, IAS.executor()).thenRunAsync(() -> {
                // Skip if cancelled.
                if (this.cancelled()) return;

                // Show and open the link.
                LOGGER.info("IAS: Opening server link...");
                this.stage(MicrosoftAccount.BROWSER);
                String url = server.authUrl();
                IASMinecraft.openUrl(url);
                Screen.setClipboard(url);
            }, IASMinecraft.MAIN);
            Futures.exceptionallyAsync(future, t -> {
                this.error(new RuntimeException("Unable to handle server.", t));
                return null;
            }, IAS.executor());
        } catch (Throwable t) {
            this.error(new RuntimeException("Unable to create server.", t));
        }
    }

    @Override
    public void removed() {
        super.removed();

        // Clear the clipboard, if it contains the link.
        String clipboard = Screen.getClipboard();
        if (clipboard.toLowerCase(Locale.ROOT).contains(IAS.CLIENT_ID.toLowerCase(Locale.ROOT))) {
            Screen.setClipboard(" ");
        }

        // Stop the auth.
        IAS.executor().execute(() -> {
            if (this.client != null) {
                this.client.close();
                this.client = null;
            }
            if (this.server != null) {
                this.server.close();
                this.server = null;
            }
        });
    }

    @Override
    public void success(MicrosoftAccount account) {
        // Skip if cancelled.
        if (this.cancelled()) return;

        // Pass the account.
        this.stage(MicrosoftAccount.FINALIZING);
        IASMinecraft.MAIN.execute(() -> {
            if (this.cancelled()) return;
            this.handler.accept(account);
        });
    }

    @Override
    public void error(Throwable error) {
        LOGGER.error("IAS: Create error.", error);
        this.showError(error);
    }

    @Override
    public String toString() {
        return "MicrosoftPopupScreen{" +
                "crypt=" + this.crypt +
                ", client=" + this.client +
                ", server=" + this.server +
                '}';
    }
}
