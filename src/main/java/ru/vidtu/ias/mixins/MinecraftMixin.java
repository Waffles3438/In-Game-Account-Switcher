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
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.vidtu.ias.IAS;
import ru.vidtu.ias.IASMinecraft;
import ru.vidtu.ias.legacy.IASResourcePack;

import java.util.List;

/**
 * Mixin for IAS lifecycle (startup and shutdown), resources, and {@link ru.vidtu.ias.config.IASConfig#barNick}.
 * Used instead of entrypoints and the Ornithe Standard Libraries to have no required dependencies.
 *
 * @author VidTu
 */
@SuppressWarnings("DollarSignInName") // <- Mixin.
@Mixin(Minecraft.class)
public final class MinecraftMixin {
    /**
     * Resource packs that are always loaded.
     */
    @Shadow
    @Final
    private List<ResourcePack> requiredResourcePacks;

    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    private MinecraftMixin() {
        throw new AssertionError("No instances.");
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void ias$init$head(CallbackInfo ci) {
        // Initialize the IAS.
        IASMinecraft.init((Minecraft) (Object) this);
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;reloadResources()V"))
    private void ias$init$reloadResources(CallbackInfo ci) {
        // Register IAS resources (textures and translations) before they are loaded for the first time.
        this.requiredResourcePacks.add(new IASResourcePack());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void ias$init$tail(CallbackInfo ci) {
        // Apply the window title.
        IASMinecraft.updateTitle();
    }

    @Inject(method = "setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V", at = @At("TAIL"))
    private void ias$setWorld$tail(ClientWorld world, String message, CallbackInfo ci) {
        // Apply the queued login after leaving the world or the server.
        if (world != null) return;
        IASMinecraft.onDisconnect((Minecraft) (Object) this);
    }

    @Inject(method = "shutdown", at = @At("HEAD"))
    private void ias$shutdown$head(CallbackInfo ci) {
        // Shut down.
        IAS.close();
    }
}
