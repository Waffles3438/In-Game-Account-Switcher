/*
 * In-Game Account Switcher is a mod for Minecraft that allows you to change your logged in account in-game, without restarting Minecraft.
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

package ru.vidtu.ias.auth.microsoft.fields;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.vidtu.ias.auth.LoginData;
import ru.vidtu.ias.auth.microsoft.MSAuth;
import ru.vidtu.ias.utils.GSONUtils;

import java.util.Objects;

/**
 * A pair of Microsoft access and refresh tokens.
 *
 * @author VidTu
 * @apiNote The {@link #access()} provided is not suitable for {@link LoginData#token()}
 * @see MSAuth#msacToMsaMsr(String, String)
 * @see MSAuth#msrToMsaMsr(String)
 * @see MSAuth#msaToXbl(String)
 */
public final class MSTokens {
    /**
     * Value of {@link #access()}.
     */
    @NotNull
    private final String access;

    /**
     * Value of {@link #refresh()}.
     */
    @NotNull
    private final String refresh;

    /**
     * Creates a new instance.
     */
    @Contract(pure = true)
    public MSTokens(@NotNull String access, @NotNull String refresh) {
        this.access = access;
        this.refresh = refresh;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public String access() {
        return this.access;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public String refresh() {
        return this.refresh;
    }

    @Contract(value = "null -> false", pure = true)
    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MSTokens)) return false;
        MSTokens that = (MSTokens) obj;
        return Objects.equals(this.access, that.access) && Objects.equals(this.refresh, that.refresh);
    }

    @Contract(pure = true)
    @Override
    public int hashCode() {
        return Objects.hash(this.access, this.refresh);
    }

    @Contract(pure = true)
    @Override
    @NotNull
    public String toString() {
        return "MSTokens{" +
                "access=" + this.access +
                ", " + "refresh=" + this.refresh +
                '}';
    }

    /**
     * Extracts the MS tokens from the JSON.
     *
         * @return Extracted MS tokens
     * @throws JsonParseException If unable to extract
     */
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    public static MSTokens fromJson(@NotNull JsonObject json) {
        try {
            // Extract the tokens.
            String access = GSONUtils.getStringOrThrow(json, "access_token");
            String refresh = GSONUtils.getStringOrThrow(json, "refresh_token");

            // Create the tokens.
            return new MSTokens(access, refresh);
        } catch (Throwable t) {
            // Rethrow.
            throw new JsonParseException("Unable to parse MSTokens: " + json, t);
        }
    }
}
