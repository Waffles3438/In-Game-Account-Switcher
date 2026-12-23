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

package ru.vidtu.ias.auth;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.vidtu.ias.account.Account;

import java.util.Objects;
import java.util.UUID;

/**
 * Data provided for {@link Account} for authentication in-game.
 *
 * @author VidTu
 */
public final class LoginData {
    /**
     * Value of {@link #name()}.
     */
    @NotNull
    private final String name;

    /**
     * Value of {@link #uuid()}.
     */
    @NotNull
    private final UUID uuid;

    /**
     * Value of {@link #token()}.
     */
    @NotNull
    private final String token;

    /**
     * Value of {@link #online()}.
     */
    private final boolean online;

    /**
     * Creates a new instance.
     */
    @Contract(pure = true)
    public LoginData(@NotNull String name, @NotNull UUID uuid, @NotNull String token, boolean online) {
        this.name = name;
        this.uuid = uuid;
        this.token = token;
        this.online = online;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public String name() {
        return this.name;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public UUID uuid() {
        return this.uuid;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public String token() {
        return this.token;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    public boolean online() {
        return this.online;
    }

    @Contract(value = "null -> false", pure = true)
    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof LoginData)) return false;
        LoginData that = (LoginData) obj;
        return Objects.equals(this.name, that.name) && Objects.equals(this.uuid, that.uuid) && Objects.equals(this.token, that.token) && this.online == that.online;
    }

    @Contract(pure = true)
    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.uuid, this.token, this.online);
    }

    @Contract(pure = true)
    @Override
    @NotNull
    public String toString() {
        return "LoginData{" +
                "name='" + this.name + '\'' +
                ", uuid=" + this.uuid +
                ", token=[TOKEN]" +
                ", online=" + this.online +
                '}';
    }
}
