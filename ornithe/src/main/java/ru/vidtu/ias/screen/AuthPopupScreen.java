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
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import ru.vidtu.ias.account.MicrosoftAccount;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.utils.IUtils;
import ru.vidtu.ias.utils.exceptions.FriendlyException;

import java.util.List;

/**
 * Base popup for authentication screens: shows the progress, errors, and asks for the Crypt password.
 *
 * @author VidTu
 */
abstract class AuthPopupScreen extends PopupScreen {
    /**
     * Synchronization lock.
     */
    private final Object lock = new Object();

    /**
     * Back button translation key.
     */
    private final String backKey;

    /**
     * Current stage translation key. Translated lazily on the main thread.
     */
    private String stageKey = MicrosoftAccount.INITIALIZING;

    /**
     * Current stage arguments.
     */
    private Object[] stageArgs = new Object[0];

    /**
     * Whether the current stage is an error.
     */
    private boolean stageError;

    /**
     * Wrapped stage lines, {@code null} if not created yet.
     */
    private List<String> label;

    /**
     * Password box, {@code null} if not asking for the password.
     */
    private PopupBox password;

    /**
     * Wrapped password tip, {@code null} if not asking for the password.
     */
    private List<String> passwordTip;

    /**
     * Error note animation progress, {@link Float#NaN} if there is no error.
     */
    private float error = Float.NaN;

    /**
     * Wrapped error note lines, {@code null} if not created yet.
     */
    private List<String> errorNote;

    /**
     * Width of the widest error note line.
     */
    private int errorWidth;

    /**
     * Last render time, in nanoseconds.
     */
    private long lastRender = System.nanoTime();

    /**
     * Creates a new screen.
     *
     * @param parent  Parent screen
     * @param backKey Back button translation key
     */
    AuthPopupScreen(Screen parent, String backKey) {
        super(parent, I18n.translate("ias.login"), 125, 75);
        this.backKey = backKey;
    }

    /**
     * Gets whether the authentication has been cancelled.
     *
     * @return Whether this screen is no longer shown
     */
    public final boolean cancelled() {
        return this != this.minecraft.screen;
    }

    /**
     * Gets whether the password should be asked.
     *
     * @return Whether to show the password box
     */
    abstract boolean needsPassword();

    /**
     * Called when the password has been entered.
     *
     * @param password Entered password, never blank
     */
    abstract void submitPassword(String password);

    @Override
    public void init() {
        synchronized (this.lock) {
            this.label = null;
        }

        // Add back button.
        this.addButton(new PopupButton(this.width / 2 - 75, this.height / 2 + 74 - 22, 150, 20,
                I18n.translate(this.backKey), btn -> this.onClose()));

        // Skip if not asking for the password.
        if (!this.needsPassword()) {
            this.password = null;
            this.passwordTip = null;
            return;
        }

        // Add password box.
        PopupBox box = new PopupBox(this.textRenderer, this.width / 2 - 100, this.height / 2 - 10 + 5, 178, 20, I18n.translate("ias.password"));
        box.setMaxLength(32);
        box.inherit(this.password);
        box.hint(Formatting.DARK_GRAY + I18n.translate("ias.password.hint"));
        box.secure(true);
        box.enterAction(() -> this.submit(box));
        this.password = this.addField(box);

        // Add enter password button.
        PopupButton enter = new PopupButton(this.width / 2 - 100 + 180, this.height / 2 - 10 + 5, 20, 20, ">>", btn -> this.submit(box));
        enter.active = !IUtils.isBlank(box.getText());
        this.addButton(enter);
        box.responder(value -> enter.active = !IUtils.isBlank(value));

        // Create the tip.
        this.passwordTip = this.textRenderer.split(I18n.translate("ias.password.tip"), 320);
    }

    /**
     * Submits the password from the box, if it's not blank.
     *
     * @param box Password box
     */
    private void submit(PopupBox box) {
        if (this.password != box) return;
        String value = box.getText();
        if (IUtils.isBlank(value)) return;
        this.password = null;
        this.passwordTip = null;
        this.submitPassword(value);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        // Calculate the delta. (20 ticks per second)
        long now = System.nanoTime();
        float frameDelta = Math.min((now - this.lastRender) / 50_000_000.0F, 1.0F);
        this.lastRender = now;

        // Render the popup.
        this.renderPopup(mouseX, mouseY, delta);

        // Render the password.
        PopupBox box = this.password;
        List<String> tip = this.passwordTip;
        if (box != null && tip != null) {
            IASRender.centered(box.label(), this.width / 2, this.height / 2 - 10 - 5, 0xFF_FF_FF_FF);
            this.renderSmall(tip, this.height + 40, 10, 0xFF_FF_FF_00);
            IASRender.flush();
            return;
        }

        // Render the stage.
        synchronized (this.lock) {
            if (this.label == null) {
                Formatting color = this.stageError ? Formatting.RED : Formatting.YELLOW;
                this.label = this.textRenderer.split(color + I18n.translate(this.stageKey, this.stageArgs), 240);
            }
            IASRender.centered(this.label, this.width / 2, (this.height - this.label.size() * 9) / 2 - 4, 9, 0xFF_FF_FF_FF);
        }

        // Render the error note.
        if (Float.isFinite(this.error)) {
            if (this.errorNote == null) {
                this.errorNote = this.textRenderer.split(Formatting.AQUA + I18n.translate("ias.error.note"), 245);
                int max = 0;
                for (String line : this.errorNote) {
                    max = Math.max(max, this.textRenderer.getWidth(line));
                }
                this.errorWidth = max;
            }
            int opacityMask;
            if (this.error < 1.0F) {
                this.error = Math.min(this.error + frameDelta * 0.1F, 1.0F);
                int opacity = Math.max(9, (int) (this.error * this.error * this.error * this.error * 255.0F));
                opacityMask = opacity << 24;
            } else {
                opacityMask = 0xFF_00_00_00;
            }
            int w = this.errorWidth / 4 + 2;
            int h = (this.errorNote.size() * 9) / 2 + 1;
            int cx = this.width / 2;
            int sy = this.height / 2 + 87;
            IASRender.fill(cx - w, sy, cx + w, sy + h, 0x10_10_10 | opacityMask);
            IASRender.fill(cx - w + 1, sy - 1, cx + w - 1, sy, 0x10_10_10 | opacityMask);
            IASRender.fill(cx - w + 1, sy + h, cx + w - 1, sy + h + 1, 0x10_10_10 | opacityMask);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            this.renderSmall(this.errorNote, this.height + 174, 9, 0xFF_FF_FF | opacityMask);
            GlStateManager.disableBlend();
        }

        // Render the last pass.
        IASRender.flush();
    }

    /**
     * Sets the current stage. Can be called from any thread.
     *
     * @param stage Stage translation key
     * @param args  Stage translation arguments
     */
    public final void stage(String stage, Object... args) {
        if (this.cancelled()) return;
        synchronized (this.lock) {
            this.stageKey = stage;
            this.stageArgs = args;
            this.stageError = false;
            this.label = null;
        }
    }

    /**
     * Shows the error. Can be called from any thread.
     *
     * @param error Error to show
     */
    final void showError(Throwable error) {
        if (this.cancelled()) return;
        FriendlyException probable = FriendlyException.friendlyInChain(error);
        String key = probable != null ? probable.key() : "ias.error";
        synchronized (this.lock) {
            this.stageKey = key;
            this.stageArgs = new Object[0];
            this.stageError = true;
            this.label = null;
            this.error = 0.0F;
        }
    }
}
