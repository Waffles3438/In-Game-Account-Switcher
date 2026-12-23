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

package ru.vidtu.ias.legacy;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.TextRenderer;
import org.lwjgl.input.Keyboard;
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.mixins.TextFieldWidgetAccessor;

import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Text field with a change listener, a hint, a tooltip, and password masking.
 * Minecraft 1.8.9 text fields have none of these.
 *
 * @author VidTu
 */
public class IASTextField extends TextFieldWidget {
    /**
     * Field tooltip.
     */
    private final LegacyTooltip tooltip = new LegacyTooltip();

    /**
     * Font renderer.
     */
    protected final TextRenderer font;

    /**
     * Field width.
     */
    protected final int width;

    /**
     * Field height.
     */
    protected final int height;

    /**
     * Field label, used by screens to draw a title above the field.
     */
    private final String label;

    /**
     * Hint shown when the field is empty and not focused, {@code null} if none.
     */
    private String hint;

    /**
     * Text change listener, {@code null} if none.
     */
    private Consumer<String> responder;

    /**
     * Action on pressing Enter, {@code null} if none.
     */
    private Runnable enterAction;

    /**
     * Whether the field contents are secret. (password)
     * Secret fields can't be copied or cut and are masked according to {@link IASConfig#passwordEchoing}.
     */
    private boolean secure;

    /**
     * Whether the field is active.
     */
    private boolean active = true;

    /**
     * Creates a new text field.
     *
     * @param id     Field ID
     * @param font   Font renderer
     * @param x      Field X
     * @param y      Field Y
     * @param width  Field width
     * @param height Field height
     * @param label  Field label
     */
    public IASTextField(int id, TextRenderer font, int x, int y, int width, int height, String label) {
        super(id, font, x, y, width, height);
        this.font = font;
        this.width = width;
        this.height = height;
        this.label = label;
    }

    /**
     * Copies the text and focus from the previous field instance, e.g. after the screen is resized.
     *
     * @param previous Previous field, {@code null} if none
     */
    public void inherit(IASTextField previous) {
        if (previous == null) return;
        this.setText(previous.getText());
        this.setFocused(previous.isFocused());
    }

    /**
     * Gets the label.
     *
     * @return Field label
     */
    public String label() {
        return this.label;
    }

    /**
     * Sets the hint.
     *
     * @param hint Hint shown when the field is empty and not focused, {@code null} if none
     */
    public void hint(String hint) {
        this.hint = hint;
    }

    /**
     * Sets the tooltip.
     *
     * @param screen  Owner screen
     * @param tooltip Tooltip text, {@code null} to remove
     * @param delay   Delay in milliseconds before showing
     */
    public void tooltip(Screen screen, String tooltip, int delay) {
        this.tooltip.set(screen, tooltip, delay);
    }

    /**
     * Sets the text change listener.
     *
     * @param responder Text change listener, {@code null} if none
     */
    public void responder(Consumer<String> responder) {
        this.responder = responder;
    }

    /**
     * Sets the Enter action.
     *
     * @param enterAction Action on pressing Enter, {@code null} if none
     */
    public void enterAction(Runnable enterAction) {
        this.enterAction = enterAction;
    }

    /**
     * Marks the field as secret. (password)
     *
     * @param secure Whether the field contents are secret
     */
    public void secure(boolean secure) {
        this.secure = secure;
    }

    /**
     * Gets the active state.
     *
     * @return Whether the field is active
     */
    public boolean active() {
        return this.active;
    }

    /**
     * Sets the active state.
     *
     * @param active Whether the field is active
     */
    public void active(boolean active) {
        this.active = active;
        this.setEditable(active);
        if (!active) {
            this.setFocused(false);
        }
    }

    /**
     * Sets the text color.
     *
     * @param color Text color (RGB)
     */
    public void textColor(int color) {
        this.setEditableColor(color);
    }

    @Override
    public void setText(String text) {
        String old = this.getText();
        super.setText(text);
        this.notifyChange(old);
    }

    @Override
    public boolean keyPressed(char chr, int code) {
        if (!this.isFocused()) return false;

        // Enter.
        if (this.enterAction != null && this.active && (code == Keyboard.KEY_RETURN || code == Keyboard.KEY_NUMPADENTER)) {
            this.enterAction.run();
            return true;
        }

        // Don't leak secrets.
        if (this.secure && (Screen.isCopy(code) || Screen.isCut(code))) {
            return true;
        }

        // Process and notify.
        String old = this.getText();
        boolean result = super.keyPressed(chr, code);
        this.notifyChange(old);
        return result;
    }

    /**
     * Notifies the {@link #responder} if the text has changed.
     *
     * @param old Previous text
     */
    private void notifyChange(String old) {
        if (this.responder == null) return;
        String text = this.getText();
        if (old.equals(text)) return;
        this.responder.accept(text);
    }

    /**
     * Renders the field and its tooltip.
     *
     * @param mouseX Mouse X
     * @param mouseY Mouse Y
     */
    public void render(int mouseX, int mouseY) {
        if (!this.isVisible()) return;

        // Render the field.
        if (this.secure) {
            this.renderMasked();
        } else {
            this.render();
        }

        // Render the hint.
        if (this.hint != null && this.getText().isEmpty() && !this.isFocused()) {
            this.font.drawWithShadow(this.hint, this.x + 4, this.y + (this.height - 8) / 2, -1);
        }

        // Render the tooltip.
        boolean hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        this.tooltip.render(hovered, mouseX, mouseY);
    }

    /**
     * Renders the field with the text replaced by asterisks or hidden fully.
     */
    @SuppressWarnings("CastToIncompatibleInterface") // <- Mixin Accessor.
    private void renderMasked() {
        TextFieldWidgetAccessor accessor = (TextFieldWidgetAccessor) this;
        String text = accessor.ias$text();
        int first = accessor.ias$firstCharacterIndex();
        int start = accessor.ias$selectionStart();
        int end = accessor.ias$selectionEnd();
        try {
            if (IASConfig.passwordEchoing) {
                char[] mask = new char[text.length()];
                Arrays.fill(mask, '*');
                accessor.ias$text(new String(mask));
            } else {
                accessor.ias$text("");
                accessor.ias$firstCharacterIndex(0);
                accessor.ias$selectionStart(0);
                accessor.ias$selectionEnd(0);
            }
            this.render();
        } finally {
            accessor.ias$text(text);
            accessor.ias$firstCharacterIndex(first);
            accessor.ias$selectionStart(start);
            accessor.ias$selectionEnd(end);
        }
    }
}
