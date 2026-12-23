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
import org.lwjgl.input.Keyboard;
import ru.vidtu.ias.IAS;
import ru.vidtu.ias.account.Account;
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.config.IASStorage;
import ru.vidtu.ias.legacy.IASButton;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.legacy.IASTextField;

/**
 * Main account list screen.
 *
 * @author VidTu
 */
public final class AccountScreen extends IASScreen {
    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = LogManager.getLogger("IAS/AccountScreen");

    /**
     * Search bar.
     */
    private IASTextField search;

    /**
     * Account list.
     */
    private AccountList list;

    /**
     * Login button.
     */
    private IASButton login;

    /**
     * Offline login button.
     */
    private IASButton offlineLogin;

    /**
     * Edit button.
     */
    private IASButton edit;

    /**
     * Delete button.
     */
    private IASButton delete;

    /**
     * Whether the current list click should be ignored, because it was used by the swap buttons.
     */
    private boolean ignoreListClick;

    /**
     * Creates a new screen.
     *
     * @param parent Parent screen
     */
    public AccountScreen(Screen parent) {
        super(parent, I18n.translate("ias.accounts"));
    }

    @Override
    public void init() {
        // Bruh.
        if (IAS.disabled()) {
            this.minecraft.openScreen(new AlertScreen(this::onClose, Formatting.RED + I18n.translate("ias.disabled.title"),
                    I18n.translate("ias.disabled.text"), I18n.translate("gui.back")));
            return;
        }

        // Disclaimer.
        if (!IASStorage.gameDisclaimerShown) {
            this.minecraft.openScreen(new AlertScreen(() -> {
                try {
                    IAS.gameDisclaimerShownStorage();
                } catch (Throwable t) {
                    LOGGER.error("Unable to set or write game disclaimer state.", t);
                }
                this.minecraft.openScreen(this);
            }, Formatting.YELLOW + I18n.translate("ias.disclaimer.title"),
                    I18n.translate("ias.disclaimer.text"), I18n.translate("gui.done")));
            return;
        }

        // Add search widget.
        IASTextField search = new IASTextField(0, this.textRenderer, this.width / 2 - 75, 11, 150, 20, I18n.translate("ias.accounts.search"));
        search.inherit(this.search);
        search.hint(Formatting.DARK_GRAY + I18n.translate("ias.accounts.search"));
        this.search = this.addField(search);

        // Add login button.
        this.login = this.addButton(new IASButton(0, this.width / 2 - 50 - 100 - 4, this.height - 24 - 24, 100, 20,
                I18n.translate("ias.accounts.login"), btn -> this.list.login(true, this.closeOnLogin())));
        this.login.tooltip(this, null, 250);

        // Add offline login button.
        this.offlineLogin = this.addButton(new IASButton(0, this.width / 2 - 50 - 100 - 4, this.height - 24, 100, 20,
                I18n.translate("ias.accounts.offlineLogin"), btn -> this.list.login(false, this.closeOnLogin())));

        // Add edit button.
        this.edit = this.addButton(new IASButton(0, this.width / 2 - 50, this.height - 24 - 24, 100, 20,
                I18n.translate("ias.accounts.edit"), btn -> this.list.edit()));

        // Add delete button.
        this.delete = this.addButton(new IASButton(0, this.width / 2 - 50, this.height - 24, 100, 20,
                I18n.translate("ias.accounts.delete"), btn -> this.list.delete(!Screen.isShiftDown())));

        // Add add button.
        this.addButton(new IASButton(0, this.width / 2 + 50 + 4, this.height - 24 - 24, 100, 20,
                I18n.translate("ias.accounts.add"), btn -> this.list.add()));

        // Add back button.
        this.addButton(new IASButton(0, this.width / 2 + 50 + 4, this.height - 24, 100, 20,
                I18n.translate("gui.back"), btn -> this.onClose()));

        // Add the list.
        if (this.list != null) {
            this.list.setBounds(this.width, this.height, 34, this.height - 24 - 24 - 4);
        } else {
            this.list = new AccountList(this, this.minecraft, this.width, this.height, 34, this.height - 24 - 24 - 4);
        }
        this.search.responder(this.list::update);
        this.list.update(this.search.getText());
    }

    /**
     * Creates the action to run after logging in.
     *
     * @return Action to run after logging in, {@code null} if none
     */
    private Runnable closeOnLogin() {
        return IASConfig.closeOnLogin ? () -> this.minecraft.openScreen(this.parent) : null;
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderBackground();
        this.list.render(mouseX, mouseY, delta);
        this.renderWidgets(mouseX, mouseY, delta);
        IASRender.centered(this.title, this.width / 2, 1, 0xFF_FF_FF_FF);
        IASRender.flush();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.list.handleMouse();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        this.ignoreListClick = button == 0 && this.list.clickSwap(mouseX, mouseY);
        super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * Gets whether the current list click should be ignored.
     *
     * @return Whether the current list click has been used by the swap buttons
     */
    boolean ignoreListClick() {
        return this.ignoreListClick;
    }

    /**
     * Gets the search query.
     *
     * @return Current search query
     */
    String query() {
        return this.search.getText();
    }

    /**
     * Gets the parent screen.
     *
     * @return Parent screen
     */
    Screen parent() {
        return this.parent;
    }

    /**
     * Updates the buttons according to the selected account.
     */
    void updateSelected() {
        // Skip if not initialized yet.
        if (this.login == null) return;

        // Disable if nothing is selected.
        Account selected = this.list != null ? this.list.selected() : null;
        if (selected == null) {
            this.login.active = this.offlineLogin.active = this.edit.active = this.delete.active = false;
            this.login.tooltip(null);
            return;
        }

        // Enable otherwise.
        this.offlineLogin.active = this.edit.active = this.delete.active = true;
        if (selected.canLogin()) {
            this.login.active = true;
            this.login.tooltip(null);
        } else {
            this.login.active = false;
            this.login.tooltip(I18n.translate("ias.accounts.login.offline"));
        }
    }

    @Override
    protected void keyPressed(char chr, int key) {
        // Swap down.
        if ((key == Keyboard.KEY_DOWN && Screen.isShiftDown()) || key == Keyboard.KEY_NEXT) {
            this.list.swapDown(this.list.selected());
            return;
        }

        // Swap up.
        if ((key == Keyboard.KEY_UP && Screen.isShiftDown()) || key == Keyboard.KEY_PRIOR) {
            this.list.swapUp(this.list.selected());
            return;
        }

        // Copy name or UUID.
        if (key == Keyboard.KEY_C && Screen.isControlDown()) {
            Account selected = this.list.selected();
            if (selected != null) {
                Screen.setClipboard(Screen.isShiftDown() ? selected.uuid().toString() : selected.name());
                return;
            }
        }

        // Search field and Escape.
        if (this.fieldsKeyPressed(chr, key)) return;
        if (key == Keyboard.KEY_ESCAPE) {
            this.onClose();
            return;
        }

        // Login.
        if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            this.list.login(!Screen.isShiftDown(), this.closeOnLogin());
            return;
        }

        // Delete.
        if (key == Keyboard.KEY_DELETE || key == Keyboard.KEY_SUBTRACT) {
            this.list.delete(!Screen.isShiftDown());
            return;
        }

        // Add.
        if ((key == Keyboard.KEY_N && Screen.isControlDown()) || key == Keyboard.KEY_ADD) {
            this.list.add();
            return;
        }

        // Edit.
        if ((key == Keyboard.KEY_R && Screen.isControlDown()) || key == Keyboard.KEY_MULTIPLY) {
            this.list.edit();
        }
    }

    @Override
    public String toString() {
        return "AccountScreen{" +
                "list=" + this.list +
                '}';
    }
}
