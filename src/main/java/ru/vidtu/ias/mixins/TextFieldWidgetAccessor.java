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

package ru.vidtu.ias.mixins;

import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Mixin accessor for temporarily replacing the text of {@link TextFieldWidget} for masked (password) rendering
 * without resetting the cursor, since Minecraft 1.8.9 text fields have no formatter.
 *
 * @author VidTu
 */
@SuppressWarnings("DollarSignInName") // <- Mixin.
@Mixin(TextFieldWidget.class)
public interface TextFieldWidgetAccessor {
    /**
     * Gets the raw text.
     *
     * @return Field text
     */
    @Accessor("text")
    String ias$text();

    /**
     * Sets the raw text, without moving the cursor or notifying anyone.
     *
     * @param text New text
     */
    @Accessor("text")
    void ias$text(String text);

    /**
     * Gets the first visible character index.
     *
     * @return Scroll offset
     */
    @Accessor("firstCharacterIndex")
    int ias$firstCharacterIndex();

    /**
     * Sets the first visible character index.
     *
     * @param index Scroll offset
     */
    @Accessor("firstCharacterIndex")
    void ias$firstCharacterIndex(int index);

    /**
     * Gets the selection start. (cursor)
     *
     * @return Selection start
     */
    @Accessor("selectionStart")
    int ias$selectionStart();

    /**
     * Sets the selection start. (cursor)
     *
     * @param index Selection start
     */
    @Accessor("selectionStart")
    void ias$selectionStart(int index);

    /**
     * Gets the selection end.
     *
     * @return Selection end
     */
    @Accessor("selectionEnd")
    int ias$selectionEnd();

    /**
     * Sets the selection end.
     *
     * @param index Selection end
     */
    @Accessor("selectionEnd")
    void ias$selectionEnd(int index);
}
