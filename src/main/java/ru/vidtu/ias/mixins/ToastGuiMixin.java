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

import net.minecraft.client.gui.ToastGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vidtu.ias.legacy.IASToast;

/**
 * Mixin for rendering {@link IASToast} after the achievement toast, on every frame.
 *
 * @author VidTu
 */
@SuppressWarnings("DollarSignInName") // <- Mixin.
@Mixin(ToastGui.class)
public final class ToastGuiMixin {
    /**
     * Scaled screen width, set by {@link #setupToastsState()}.
     */
    @Shadow
    private int width;

    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    private ToastGuiMixin() {
        throw new AssertionError("No instances.");
    }

    /**
     * Sets up the GUI projection for toasts.
     */
    @Shadow
    private void setupToastsState() {
        throw new AssertionError("Mixin shadow.");
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void ias$render$return(CallbackInfo ci) {
        if (!IASToast.active()) return;
        this.setupToastsState();
        IASToast.render(this.width);
    }
}
