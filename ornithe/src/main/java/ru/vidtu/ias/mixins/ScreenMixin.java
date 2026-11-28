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

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vidtu.ias.IASMinecraft;

import java.util.List;

/**
 * Mixin for adding the IAS button and text to the title and multiplayer screens.
 *
 * @author VidTu
 */
@SuppressWarnings("DollarSignInName") // <- Mixin.
@Mixin(Screen.class)
public final class ScreenMixin {
    /**
     * Screen buttons.
     */
    @Shadow
    protected List<ButtonWidget> buttons;

    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    private ScreenMixin() {
        throw new AssertionError("No instances.");
    }

    @Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("TAIL"))
    private void ias$init$tail(Minecraft minecraft, int width, int height, CallbackInfo ci) {
        IASMinecraft.onInit(minecraft, (Screen) (Object) this, this.buttons);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void ias$render$tail(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
        IASMinecraft.onDraw((Screen) (Object) this);
    }
}
