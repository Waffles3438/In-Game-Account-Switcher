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

package ru.vidtu.ias.utils;

import com.google.errorprone.annotations.CheckReturnValue;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.vidtu.ias.IAS;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Minimal blocking HTTP client for Java 8, replacing the {@code java.net.http.HttpClient} (Java 11+).
 *
 * @author VidTu
 */
public final class Http {
    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    @Contract(value = "-> fail", pure = true)
    private Http() {
        throw new AssertionError("No instances.");
    }

    /**
     * Sends the request synchronously.
     *
     * @param method  Request method, e.g. {@code GET} or {@code POST}
     * @param url     Target URL
     * @param headers Request headers, in {@code name, value, name, value...} form
     * @param body    Request body, {@code null} if none
     * @return Received response
     * @throws IOException On I/O error
     */
    @CheckReturnValue
    @NotNull
    public static Response send(@NotNull String method, @NotNull String url, @Nullable String body, @NotNull String @NotNull ... headers) throws IOException {
        // Validate the headers.
        if ((headers.length % 2) != 0) {
            throw new IllegalArgumentException("Odd headers count: " + headers.length);
        }

        // Open the connection.
        int timeout = (int) IAS.TIMEOUT.toMillis();
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            for (int i = 0; i < headers.length; i += 2) {
                connection.setRequestProperty(headers[i], headers[i + 1]);
            }

            // Write the body.
            if (body != null) {
                byte[] data = body.getBytes(StandardCharsets.UTF_8);
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(data.length);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(data);
                }
            }

            // Read the response.
            int status = connection.getResponseCode();
            InputStream stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String text;
            if (stream == null) {
                text = "";
            } else {
                try (InputStream in = stream) {
                    text = new String(readAllBytes(in), StandardCharsets.UTF_8);
                }
            }
            return new Response(method, url, status, connection.getHeaderFields(), text);
        } finally {
            connection.disconnect();
        }
    }

    /**
     * Sends the request asynchronously.
     *
     * @param executor Executor to send the request on
     * @param method   Request method, e.g. {@code GET} or {@code POST}
     * @param url      Target URL
     * @param headers  Request headers, in {@code name, value, name, value...} form
     * @param body     Request body, {@code null} if none
     * @return Future that will complete with the response
     */
    @CheckReturnValue
    @NotNull
    public static CompletableFuture<Response> sendAsync(@NotNull Executor executor, @NotNull String method, @NotNull String url, @Nullable String body, @NotNull String @NotNull ... headers) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return send(method, url, body, headers);
            } catch (IOException e) {
                throw new RuntimeException("Unable to send " + method + " request to " + url, e);
            }
        }, executor);
    }

    /**
     * URL-encodes the value with UTF-8. Replacement for {@code URLEncoder#encode(String, Charset)} (Java 10+).
     *
     * @param value Value to encode
     * @return Encoded value
     */
    @Contract(pure = true)
    @NotNull
    public static String encode(@NotNull String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            // UTF-8 is always supported.
            throw new AssertionError("UTF-8 is not supported.", e);
        }
    }

    /**
     * Reads all bytes from the stream. Replacement for {@code InputStream#readAllBytes()} (Java 9+).
     *
     * @param in Target stream
     * @return Read bytes
     * @throws IOException On I/O error
     */
    @CheckReturnValue
    public static byte @NotNull [] readAllBytes(@NotNull InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(32, in.available()));
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    /**
     * HTTP response.
     *
     * @author VidTu
     */
    public static final class Response {
        /**
         * Request method.
         */
        @NotNull
        private final String method;

        /**
         * Request URL.
         */
        @NotNull
        private final String url;

        /**
         * Response status code.
         */
        private final int status;

        /**
         * Response headers.
         */
        @NotNull
        private final Map<String, List<String>> headers;

        /**
         * Response body.
         */
        @NotNull
        private final String body;

        /**
         * Creates a new response.
         *
         * @param method  Request method
         * @param url     Request URL
         * @param status  Response status code
         * @param headers Response headers
         * @param body    Response body
         */
        @Contract(pure = true)
        private Response(@NotNull String method, @NotNull String url, int status, @Nullable Map<String, List<String>> headers, @NotNull String body) {
            this.method = method;
            this.url = url;
            this.status = status;
            this.headers = Objects.requireNonNull(headers, "Headers are null.");
            this.body = body;
        }

        /**
         * Gets the status code.
         *
         * @return Response status code
         */
        @Contract(pure = true)
        public int statusCode() {
            return this.status;
        }

        /**
         * Gets the headers.
         *
         * @return Response headers
         */
        @Contract(pure = true)
        @NotNull
        public Map<String, List<String>> headers() {
            return this.headers;
        }

        /**
         * Gets the body.
         *
         * @return Response body
         */
        @Contract(pure = true)
        @NotNull
        public String body() {
            return this.body;
        }

        @Contract(pure = true)
        @Override
        @NotNull
        public String toString() {
            return "(" + this.method + " " + this.url + ") " + this.status;
        }
    }
}
