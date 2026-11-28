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
import ru.vidtu.ias.utils.GSONUtils;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;

/**
 * Device authentication response.
 *
 * @author VidTu
 */
public final class DeviceAuth {
    /**
     * Value of {@link #device()}.
     */
    @NotNull
    private final String device;

    /**
     * Value of {@link #user()}.
     */
    @NotNull
    private final String user;

    /**
     * Value of {@link #uri()}.
     */
    @NotNull
    private final URI uri;

    /**
     * Value of {@link #expire()}.
     */
    @NotNull
    private final Duration expire;

    /**
     * Value of {@link #interval()}.
     */
    @NotNull
    private final Duration interval;

    /**
     * Creates a new instance.
     */
    @Contract(pure = true)
    public DeviceAuth(@NotNull String device, @NotNull String user, @NotNull URI uri, @NotNull Duration expire, @NotNull Duration interval) {
        this.device = device;
        this.user = user;
        this.uri = uri;
        this.expire = expire;
        this.interval = interval;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public String device() {
        return this.device;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public String user() {
        return this.user;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public URI uri() {
        return this.uri;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public Duration expire() {
        return this.expire;
    }

    /**
     * Gets the value.
     *
     * @return Value of this component
     */
    @Contract(pure = true)
    @NotNull
    public Duration interval() {
        return this.interval;
    }

    @Contract(value = "null -> false", pure = true)
    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DeviceAuth)) return false;
        DeviceAuth that = (DeviceAuth) obj;
        return Objects.equals(this.device, that.device) && Objects.equals(this.user, that.user) && Objects.equals(this.uri, that.uri) && Objects.equals(this.expire, that.expire) && Objects.equals(this.interval, that.interval);
    }

    @Contract(pure = true)
    @Override
    public int hashCode() {
        return Objects.hash(this.device, this.user, this.uri, this.expire, this.interval);
    }

    @Contract(pure = true)
    @Override
    @NotNull
    public String toString() {
        return "DeviceAuth{" +
                "device=" + this.device +
                ", " + "user=" + this.user +
                ", " + "uri=" + this.uri +
                ", " + "expire=" + this.expire +
                ", " + "interval=" + this.interval +
                '}';
    }

    /**
     * Extracts the device auth from the JSON.
     *
         * @return Extracted MS tokens
     * @throws JsonParseException If unable to extract
     */
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    public static DeviceAuth fromJson(@NotNull JsonObject json) {
        try {
            // Extract.
            String device = GSONUtils.getStringOrThrow(json, "device_code");
            String user = GSONUtils.getStringOrThrow(json, "user_code");
            String rawVerificationUri = GSONUtils.getStringOrThrow(json, "verification_uri");
            URI uri = new URI(rawVerificationUri).parseServerAuthority();
            if (!"https".equals(uri.getScheme())) {
                throw new IllegalStateException("Invalid URL scheme: " + uri);
            }
            long rawExpire = GSONUtils.getLongOrThrow(json, "expires_in");
            Duration expire = Duration.ofSeconds(rawExpire);
            if (expire.isNegative() || expire.isZero() || expire.toDays() > 2) {
                throw new IllegalStateException("Invalid expire: " + expire + " (" + rawExpire + ")");
            }
            long rawInterval = GSONUtils.getLongOrThrow(json, "interval");
            Duration interval = Duration.ofSeconds(rawInterval);
            if (interval.isNegative() || interval.isZero() || interval.compareTo(expire) >= 0) {
                throw new IllegalStateException("Invalid interval (with expire of " + expire + ": " + interval + " (" + rawInterval + ")");
            }

            // Create.
            return new DeviceAuth(device, user, uri, expire, interval);
        } catch (Throwable t) {
            // Rethrow.
            throw new JsonParseException("Unable to parse DeviceAuth: " + json, t);
        }
    }
}
