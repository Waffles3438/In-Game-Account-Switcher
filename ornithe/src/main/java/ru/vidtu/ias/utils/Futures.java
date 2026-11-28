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

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.Function;

/**
 * Java 8 replacements for {@link CompletableFuture} methods added in Java 9 and Java 12.
 *
 * @author VidTu
 */
public final class Futures {
    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    @Contract(value = "-> fail", pure = true)
    private Futures() {
        throw new AssertionError("No instances.");
    }

    /**
     * Creates a failed future. Replacement for {@code CompletableFuture#failedFuture(Throwable)} (Java 9+).
     *
     * @param t   Failure cause
     * @param <T> Future type
     * @return A new future, completed exceptionally
     */
    @CheckReturnValue
    @NotNull
    public static <T> CompletableFuture<T> failed(@NotNull Throwable t) {
        CompletableFuture<T> future = new CompletableFuture<>();
        future.completeExceptionally(t);
        return future;
    }

    /**
     * Replacement for {@code CompletableFuture#exceptionallyAsync(Function, Executor)} (Java 12+).
     *
     * @param future   Source future
     * @param fn       Function to compute the value from the exception
     * @param executor Executor to run the function on
     * @param <T>      Future type
     * @return A new future
     */
    @CheckReturnValue
    @NotNull
    public static <T> CompletableFuture<T> exceptionallyAsync(@NotNull CompletableFuture<T> future, @NotNull Function<Throwable, ? extends T> fn, @NotNull Executor executor) {
        return future.handleAsync((value, t) -> (t == null) ? value : fn.apply(t), executor);
    }

    /**
     * Replacement for {@code CompletableFuture#exceptionallyComposeAsync(Function, Executor)} (Java 12+).
     *
     * @param future   Source future
     * @param fn       Function to compute the future from the exception
     * @param executor Executor to run the function on
     * @param <T>      Future type
     * @return A new future
     */
    @CheckReturnValue
    @NotNull
    public static <T> CompletableFuture<T> exceptionallyComposeAsync(@NotNull CompletableFuture<T> future, @NotNull Function<Throwable, ? extends CompletionStage<T>> fn, @NotNull Executor executor) {
        return future.handleAsync((value, t) -> (t == null) ? CompletableFuture.completedFuture(value) : fn.apply(t), executor)
                .thenCompose(Function.identity());
    }
}
