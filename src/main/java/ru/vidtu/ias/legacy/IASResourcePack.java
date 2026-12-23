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

package ru.vidtu.ias.legacy;

import com.google.common.collect.ImmutableSet;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializers;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.resource.Identifier;

import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

/**
 * Built-in resource pack that serves the {@code ias} namespace (textures and translations) from the mod JAR.
 * Minecraft 1.8.9 only loads the {@code minecraft} and {@code realms} namespaces from the classpath.
 *
 * @author VidTu
 */
public final class IASResourcePack implements ResourcePack {
    /**
     * Served namespaces.
     */
    private static final Set<String> NAMESPACES = ImmutableSet.of("ias");

    /**
     * Opens the resource from the classpath.
     *
     * @param location Resource location
     * @return Resource stream, {@code null} if not found
     */
    private static InputStream open(Identifier location) {
        if (!NAMESPACES.contains(location.getNamespace())) return null;
        return IASResourcePack.class.getResourceAsStream("/assets/" + location.getNamespace() + "/" + location.getPath());
    }

    @Override
    public InputStream getResource(Identifier location) throws IOException {
        InputStream in = open(location);
        if (in == null) throw new FileNotFoundException(location.toString());
        return in;
    }

    @Override
    public boolean hasResource(Identifier location) {
        try (InputStream in = open(location)) {
            return in != null;
        } catch (IOException ignored) {
            return false;
        }
    }

    @Override
    public Set<String> getNamespaces() {
        return NAMESPACES;
    }

    @Override
    public <T extends ResourceMetadataSection> T getMetadataSection(ResourceMetadataSerializers metadataSerializers, String name) {
        return null;
    }

    @Override
    public BufferedImage getIcon() {
        return null;
    }

    @Override
    public String getName() {
        return "In-Game Account Switcher";
    }
}
