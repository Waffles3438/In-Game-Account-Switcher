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

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.vidtu.ias.IAS;
import ru.vidtu.ias.IASMinecraft;
import ru.vidtu.ias.account.Account;
import ru.vidtu.ias.account.OfflineAccount;
import ru.vidtu.ias.auth.LoginData;
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.config.IASStorage;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.utils.Futures;
import ru.vidtu.ias.utils.IUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;

/**
 * Account list.
 *
 * @author VidTu
 */
final class AccountList extends ListWidget {
    /**
     * Skin cache.
     */
    private static final Map<UUID, Skin> SKINS = new WeakHashMap<>(4);

    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = LogManager.getLogger("IAS/AccountList");

    /**
     * Parent screen.
     */
    private final AccountScreen screen;

    /**
     * Shown accounts.
     */
    private final List<Account> entries = new ArrayList<>();

    /**
     * Selected account, {@code null} if none.
     */
    private Account selected;

    /**
     * Hovered account, {@code null} if none.
     */
    private Account hovered;

    /**
     * Last time the hovered account changed, used for the tooltip delay.
     */
    private long hoverStart;

    /**
     * Creates a new list.
     *
     * @param screen    Parent screen
     * @param minecraft Minecraft instance
     * @param width     List width
     * @param height    Screen height
     * @param top       List top Y
     * @param bottom    List bottom Y
     */
    AccountList(AccountScreen screen, Minecraft minecraft, int width, int height, int top, int bottom) {
        super(minecraft, width, height, top, bottom, 12);
        this.screen = screen;
    }

    @Override
    public int getRowWidth() {
        return Math.max(60, Math.min(super.getRowWidth(), this.screen.width - (85 + 10) * 2));
    }

    @Override
    protected int getScrollbarPosition() {
        return this.width / 2 + this.getRowWidth() / 2 + 4;
    }

    @Override
    protected int size() {
        return this.entries.size();
    }

    @Override
    protected boolean isEntrySelected(int index) {
        return this.entries.get(index).equals(this.selected);
    }

    @Override
    protected void renderBackground() {
        // NO-OP
    }

    /**
     * Gets the selected account.
     *
     * @return Selected account, {@code null} if none
     */
    Account selected() {
        return this.selected;
    }

    /**
     * Sets the selected account.
     *
     * @param account Selected account, {@code null} if none
     */
    void select(Account account) {
        this.selected = account;
        this.screen.updateSelected();
    }

    /**
     * Updates the list, filtering the accounts by the query.
     *
     * @param query Search query
     */
    void update(String query) {
        this.entries.clear();
        if (query == null || IUtils.isBlank(query)) {
            this.entries.addAll(IASStorage.ACCOUNTS);
        } else {
            String lowerQuery = query.toLowerCase(Locale.ROOT);
            for (Account account : IASStorage.ACCOUNTS) {
                if (!account.name().toLowerCase(Locale.ROOT).contains(lowerQuery)) continue;
                this.entries.add(account);
            }
            this.entries.sort((f, s) -> Boolean.compare(
                    s.name().toLowerCase(Locale.ROOT).startsWith(lowerQuery),
                    f.name().toLowerCase(Locale.ROOT).startsWith(lowerQuery)
            ));
        }
        this.select(this.entries.contains(this.selected) ? this.selected : null);
    }

    @Override
    protected void entryClicked(int index, boolean doubleClick, int mouseX, int mouseY) {
        // Ignore if the click was used by the swap buttons.
        if (this.screen.ignoreListClick() || index < 0 || index >= this.entries.size()) return;

        // Select and log in on double click.
        this.select(this.entries.get(index));
        if (!doubleClick) return;
        this.login(!Screen.isShiftDown(), IASConfig.closeOnLogin ? () -> this.minecraft.openScreen(this.screen.parent()) : null);
    }

    /**
     * Handles the click on the swap (up/down) buttons of the selected entry.
     *
     * @param mouseX Mouse X
     * @param mouseY Mouse Y
     * @return Whether the click has been handled
     */
    boolean clickSwap(int mouseX, int mouseY) {
        if (this.selected == null || !this.isMouseInList(mouseY)) return false;
        int index = this.getEntryAt(mouseX, mouseY);
        if (index < 0 || !this.entries.get(index).equals(this.selected)) return false;
        int right = this.width / 2 + this.getRowWidth() / 2 + 2;
        int upX = right - 28;
        if (mouseX >= upX && mouseX <= upX + 11) {
            this.swapUp(this.selected);
            return true;
        }
        int downX = right - 15;
        if (mouseX >= downX && mouseX <= downX + 11) {
            this.swapDown(this.selected);
            return true;
        }
        return false;
    }

    @Override
    protected void renderEntry(int index, int x, int y, int rowHeight, int mouseX, int mouseY) {
        Account account = this.entries.get(index);
        int width = this.getRowWidth();
        boolean hovered = this.isMouseInList(mouseY) && this.getEntryAt(mouseX, mouseY) == index;

        // Render tooltip.
        if (hovered) {
            if (this.hovered != account) {
                this.hovered = account;
                this.hoverStart = Minecraft.getTime();
            } else if ((Minecraft.getTime() - this.hoverStart) >= 500L) {
                List<String> tooltip = Arrays.asList(
                        I18n.translate("ias.accounts.tip.nick") + ": " + account.name(),
                        I18n.translate("ias.accounts.tip.uuid") + ": " + account.uuid(),
                        I18n.translate("ias.accounts.tip.type") + ": " + I18n.translate(account.typeTipKey())
                );
                IASRender.lastPass(() -> IASRender.tooltip(tooltip, mouseX, mouseY, this.screen.width, this.screen.height));
            }
        } else if (this.hovered == account) {
            this.hovered = null;
        }

        // Render the skin head.
        Skin skin = this.skin(account);
        this.minecraft.getTextureManager().bind(skin.texture());
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GuiElement.drawTexture(x, y, 8.0F, 8.0F, 8, 8, 64.0F, 64.0F);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GuiElement.drawTexture(x, y, 40.0F, 8.0F, 8, 8, 64.0F, 64.0F);
        GlStateManager.disableBlend();

        // Render the name.
        Session session = this.minecraft.getSession();
        int color;
        if (session == null || !account.name().equalsIgnoreCase(session.getUsername())) {
            color = 0xFF_FF_FF_FF;
        } else if (account.uuid().equals(session.getProfile().getId())) {
            color = 0xFF_00_FF_00;
        } else if (account.name().equals(session.getUsername())) {
            color = 0xFF_FF_FF_00;
        } else {
            color = 0xFF_FF_80_00;
        }
        this.minecraft.textRenderer.drawWithShadow(account.name(), x + 10, y, color);

        // Render the warning.
        if (account.insecure()) {
            boolean warning = (System.nanoTime() / 1_000_000_000L) % 2L == 0;
            this.minecraft.getTextureManager().bind(IASMinecraft.SPRITE);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableBlend();
            GuiElement.drawTexture(x - 6, y - 1, 31.0F, warning ? 10.0F : 0.0F, 2, 10, 256.0F, 256.0F);
            GlStateManager.disableBlend();
            if (mouseX >= x - 10 && mouseX <= x && mouseY >= y && mouseY <= y + rowHeight) {
                List<String> tooltip = this.minecraft.textRenderer.split(I18n.translate("ias.accounts.tip.insecure"), Math.max(100, this.screen.width / 2));
                IASRender.lastPass(() -> IASRender.tooltip(tooltip, mouseX, mouseY, this.screen.width, this.screen.height));
            }
        }

        // Render the swap buttons.
        if (!account.equals(this.selected)) return;
        this.minecraft.getTextureManager().bind(IASMinecraft.SPRITE);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        int upV;
        int upX = x + width - 28;
        if (index == 0) {
            upV = 14;
        } else if (mouseX >= upX && mouseY >= y && mouseX <= upX + 11 && mouseY <= y + rowHeight) {
            upV = 7;
        } else {
            upV = 0;
        }
        GuiElement.drawTexture(upX, y, 20.0F, upV, 11, 7, 256.0F, 256.0F);
        int downV;
        int downX = x + width - 15;
        if (index == this.entries.size() - 1) {
            downV = 35;
        } else if (mouseX >= downX && mouseY >= y && mouseX <= downX + 11 && mouseY <= y + rowHeight) {
            downV = 28;
        } else {
            downV = 21;
        }
        GuiElement.drawTexture(downX, y, 20.0F, downV, 11, 7, 256.0F, 256.0F);
        GlStateManager.disableBlend();
    }

    /**
     * Logs in into the selected account.
     *
     * @param online     Whether to use online authentication
     * @param onComplete Action on successful login, {@code null} if none
     */
    void login(boolean online, Runnable onComplete) {
        // Skip if nothing is selected.
        Account account = this.selected;
        if (account == null) return;

        // Login online.
        if (online && account.canLogin()) {
            LoginPopupScreen login = new LoginPopupScreen(this.screen);
            this.minecraft.openScreen(login);
            IAS.executor().execute(() -> account.login(login, onComplete));
            return;
        }

        // Login offline.
        LoginPopupScreen login = new LoginPopupScreen(this.screen);
        this.minecraft.openScreen(login);
        String name = account.name();
        LoginData data = new LoginData(name, OfflineAccount.uuid(name), "ias:offline", false);
        login.success(data, false);
        if (onComplete != null) onComplete.run();
    }

    /**
     * Opens the edit screen for the selected account.
     */
    void edit() {
        // Skip if nothing is selected.
        Account selected = this.selected;
        if (selected == null) return;
        int index = IASStorage.ACCOUNTS.indexOf(selected);
        if (index < 0) return;

        // Edit.
        this.minecraft.openScreen(new AddPopupScreen(this.screen, true, account -> {
            this.minecraft.openScreen(this.screen);
            IASStorage.ACCOUNTS.removeIf(account::equals);
            if (index >= IASStorage.ACCOUNTS.size()) {
                IASStorage.ACCOUNTS.add(account);
            } else {
                IASStorage.ACCOUNTS.set(index, account);
            }
            save();
            this.selected = account;
            this.update(this.screen.query());
        }));
    }

    /**
     * Deletes the selected account.
     *
     * @param confirm Whether to ask for confirmation
     */
    void delete(boolean confirm) {
        // Skip if nothing is selected.
        Account account = this.selected;
        if (account == null) return;

        // Delete without confirmation.
        if (!confirm) {
            IASStorage.ACCOUNTS.remove(account);
            save();
            this.update(this.screen.query());
            return;
        }

        // Ask for confirmation.
        this.minecraft.openScreen(new DeletePopupScreen(this.screen, account, () -> {
            IASStorage.ACCOUNTS.removeIf(account::equals);
            save();
            this.update(this.screen.query());
        }));
    }

    /**
     * Opens the add screen.
     */
    void add() {
        this.minecraft.openScreen(new AddPopupScreen(this.screen, false, account -> {
            this.minecraft.openScreen(this.screen);
            IASStorage.ACCOUNTS.removeIf(account::equals);
            IASStorage.ACCOUNTS.add(account);
            save();
            this.update(this.screen.query());
        }));
    }

    /**
     * Gets the skin for the account, loading it, if needed.
     *
     * @param account Target account
     * @return Loaded skin or the default skin, if not loaded (yet)
     */
    private Skin skin(Account account) {
        // Get the cached skin.
        UUID uuid = account.skin();
        Skin skin = SKINS.get(uuid);
        if (skin != null) return skin;

        // Use the default skin until the actual one is loaded.
        skin = new Skin(DefaultSkinUtils.getDefaultSkin(uuid));
        SKINS.put(uuid, skin);

        // Skip non-online UUIDs.
        if (uuid.version() != 4) return skin;

        // Load the skin.
        String name = account.name();
        CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> {
            GameProfile profile = new GameProfile(uuid, name);
            return this.minecraft.getSessionService().fillProfileProperties(profile, false);
        }, IAS.executor()).thenApplyAsync(profile -> {
            if (profile == null) return null;
            return this.minecraft.getSessionService().getTextures(profile, false);
        }, IAS.executor()).thenAcceptAsync(loaded -> {
            if (loaded == null) return;
            MinecraftProfileTexture info = loaded.get(MinecraftProfileTexture.Type.SKIN);
            if (info == null) return;
            Identifier texture = this.minecraft.getSkinManager().register(info, MinecraftProfileTexture.Type.SKIN);
            SKINS.put(uuid, new Skin(texture));
        }, IASMinecraft.MAIN);
        Futures.exceptionallyAsync(future, t -> {
            LOGGER.warn("IAS: Unable to load skin: {}", account, t);
            return null;
        }, IAS.executor());
        return skin;
    }

    /**
     * Moves the account up.
     *
     * @param account Target account
     */
    void swapUp(Account account) {
        int idx = this.entries.indexOf(account);
        if (idx <= 0) return;
        this.swap(account, this.entries.get(idx - 1));
    }

    /**
     * Moves the account down.
     *
     * @param account Target account
     */
    void swapDown(Account account) {
        int idx = this.entries.indexOf(account);
        if (idx < 0 || idx + 1 >= this.entries.size()) return;
        this.swap(account, this.entries.get(idx + 1));
    }

    /**
     * Swaps two accounts in the list and in the storage.
     *
     * @param first  First account
     * @param second Second account
     */
    private void swap(Account first, Account second) {
        int firstStorage = IASStorage.ACCOUNTS.indexOf(first);
        int secondStorage = IASStorage.ACCOUNTS.indexOf(second);
        if (firstStorage < 0 || secondStorage < 0) return;
        Collections.swap(IASStorage.ACCOUNTS, firstStorage, secondStorage);
        save();
        Collections.swap(this.entries, this.entries.indexOf(first), this.entries.indexOf(second));
        this.select(first);
    }

    /**
     * Saves the storage, logging any errors.
     */
    private static void save() {
        try {
            IAS.disclaimersStorage();
            IAS.saveStorage();
        } catch (Throwable t) {
            LOGGER.error("IAS: Unable to save storage.", t);
        }
    }

    @Override
    public String toString() {
        return "AccountList{" +
                "entries=" + this.entries +
                '}';
    }

    /**
     * Account skin.
     *
     * @author VidTu
     */
    private static final class Skin {
        /**
         * Skin texture.
         */
        private final Identifier texture;

        /**
         * Creates a new skin.
         *
         * @param texture Skin texture
         */
        private Skin(Identifier texture) {
            this.texture = texture;
        }

        /**
         * Gets the texture.
         *
         * @return Skin texture
         */
        private Identifier texture() {
            return this.texture;
        }
    }
}
