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

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.input.Keyboard;
import ru.vidtu.ias.legacy.IASButton;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.legacy.IASTextField;

import java.util.ArrayList;
import java.util.List;

/**
 * Base IAS screen. Provides callback buttons and text fields, which Minecraft 1.8.9 screens handle manually.
 *
 * @author VidTu
 */
abstract class IASScreen extends Screen {
    /**
     * Parent screen, {@code null} if none.
     */
    protected final Screen parent;

    /**
     * Screen title.
     */
    protected final String title;

    /**
     * Screen text fields.
     */
    private final List<IASTextField> fields = new ArrayList<>();

    /**
     * Button clicked during the current mouse event, pressed after the event is processed.
     */
    private IASButton pending;

    /**
     * Creates a new screen.
     *
     * @param parent Parent screen, {@code null} if none
     * @param title  Screen title
     */
    IASScreen(Screen parent, String title) {
        this.parent = parent;
        this.title = title;
    }

    @Override
    public void init(Minecraft minecraft, int width, int height) {
        this.fields.clear();
        Keyboard.enableRepeatEvents(true);
        super.init(minecraft, width, height);
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    /**
     * Adds the button to the screen.
     *
     * @param button Target button
     * @param <T>    Button type
     * @return The same button
     */
    final <T extends ButtonWidget> T addButton(T button) {
        this.buttons.add(button);
        return button;
    }

    /**
     * Adds the text field to the screen.
     *
     * @param field Target field
     * @param <T>   Field type
     * @return The same field
     */
    final <T extends IASTextField> T addField(T field) {
        this.fields.add(field);
        return field;
    }

    /**
     * Closes this screen, opening the parent screen.
     */
    void onClose() {
        this.minecraft.openScreen(this.parent);
    }

    @Override
    protected void buttonClicked(ButtonWidget button) {
        // Callbacks may re-initialize the screen, so press after the screen finished iterating the buttons.
        if (!(button instanceof IASButton)) return;
        this.pending = (IASButton) button;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        for (IASTextField field : this.fields) {
            if (!field.active()) continue;
            field.mouseClicked(mouseX, mouseY, button);
        }
        super.mouseClicked(mouseX, mouseY, button);
        IASButton pressed = this.pending;
        this.pending = null;
        if (pressed == null) return;
        pressed.press();
    }

    /**
     * Passes the key to the text fields.
     *
     * @param chr Typed character
     * @param key Key code
     * @return Whether any field has consumed the key
     */
    final boolean fieldsKeyPressed(char chr, int key) {
        for (IASTextField field : this.fields) {
            if (field.keyPressed(chr, key)) return true;
        }
        return false;
    }

    @Override
    protected void keyPressed(char chr, int key) {
        if (this.fieldsKeyPressed(chr, key)) return;
        if (key == Keyboard.KEY_ESCAPE) {
            this.onClose();
        }
    }

    @Override
    public void tick() {
        for (IASTextField field : this.fields) {
            field.tick();
        }
    }

    /**
     * Renders the buttons and the text fields.
     *
     * @param mouseX Mouse X
     * @param mouseY Mouse Y
     * @param delta  Tick delta
     */
    final void renderWidgets(int mouseX, int mouseY, float delta) {
        super.render(mouseX, mouseY, delta);
        for (IASTextField field : this.fields) {
            field.render(mouseX, mouseY);
        }
    }

    /**
     * Renders the text at double scale, centered.
     *
     * @param text Text to render
     * @param y    Text Y, in scaled (doubled) coordinates
     */
    final void renderLarge(String text, int y) {
        GlStateManager.pushMatrix();
        GlStateManager.scalef(2.0F, 2.0F, 2.0F);
        IASRender.centered(text, this.width / 4, y, 0xFF_FF_FF_FF);
        GlStateManager.popMatrix();
    }

    /**
     * Renders the text at half scale, centered.
     *
     * @param lines   Lines to render
     * @param y       Text Y, in scaled (halved) coordinates
     * @param spacing Line spacing, in scaled coordinates
     * @param color   Text color (ARGB)
     */
    final void renderSmall(List<String> lines, int y, int spacing, int color) {
        GlStateManager.pushMatrix();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        IASRender.centered(lines, this.width, y, spacing, color);
        GlStateManager.popMatrix();
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{}";
    }
}
