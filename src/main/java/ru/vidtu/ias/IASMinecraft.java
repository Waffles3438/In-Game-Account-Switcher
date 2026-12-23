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

package ru.vidtu.ias;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.util.UUIDTypeAdapter;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.TitleScreen;
import net.minecraft.client.gui.screen.menu.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.menu.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;
import org.lwjgl.opengl.Display;
import ru.vidtu.ias.auth.LoginData;
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.config.TextAlign;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.legacy.IASToast;
import ru.vidtu.ias.legacy.IconButton;
import ru.vidtu.ias.mixins.MinecraftAccessor;
import ru.vidtu.ias.screen.AccountScreen;
import ru.vidtu.ias.utils.Expression;
import ru.vidtu.ias.utils.Futures;
import ru.vidtu.ias.utils.IUtils;
import ru.vidtu.ias.utils.exceptions.FriendlyException;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Main IAS class for Minecraft 1.8.9.
 *
 * @author VidTu
 */
public final class IASMinecraft {
    /**
     * Main mod UI sprite.
     */
    public static final Identifier SPRITE = new Identifier("ias", "textures/gui/sprite.png");

    /**
     * Executor that runs tasks on the main game thread.
     */
    public static final Executor MAIN = task -> Minecraft.getInstance().executeTask(task);

    /**
     * ID for the buttons added to vanilla screens. Chosen to not collide with vanilla button IDs.
     */
    private static final int BUTTON_ID = 0x1A5_1A5;

    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = LogManager.getLogger("IAS/IASMinecraft");

    /**
     * Login that will be applied after disconnecting, {@code null} if none.
     */
    private static final AtomicReference<LoginData> PENDING = new AtomicReference<>();

    /**
     * Text X.
     */
    private static int textX;

    /**
     * Text Y.
     */
    private static int textY;

    /**
     * Current text.
     */
    private static String text = "(not loaded for some reason)";

    /**
     * Original window title, {@code null} if not captured yet.
     */
    private static String baseTitle;

    /**
     * An instance of this class cannot be created.
     *
     * @throws AssertionError Always
     */
    private IASMinecraft() {
        throw new AssertionError("No instances.");
    }

    /**
     * Initializes the IAS.
     *
     * @param minecraft Minecraft instance
     */
    public static void init(Minecraft minecraft) {
        // Log the info.
        FabricLoader loader = FabricLoader.getInstance();
        String modVersion = loader.getModContainer("ias").map(IASMinecraft::version).orElse("UNKNOWN");
        String loaderVersion = loader.getModContainer("fabricloader").map(IASMinecraft::version).orElse("UNKNOWN");
        String gameVersion = loader.getModContainer("minecraft").map(IASMinecraft::version).orElse("UNKNOWN");
        LOGGER.info("IAS: Booting up... (version: {}, loader: Ornithe/Fabric, loader version: {}, game version: {})", modVersion, loaderVersion, gameVersion);

        // Initialize the IAS.
        IAS.init(minecraft.gameDir.toPath(), loader.getConfigDir());
    }

    /**
     * Gets the friendly version of the mod.
     *
     * @param container Mod container
     * @return Mod version
     */
    private static String version(ModContainer container) {
        return container.getMetadata().getVersion().getFriendlyString();
    }

    /**
     * Called on screen initialization.
     *
     * @param minecraft Minecraft instance
     * @param screen    Target screen
     * @param buttons   Screen buttons
     */
    @SuppressWarnings("ChainOfInstanceofChecks") // <- Abstraction for Minecraft is not possible.
    public static void onInit(Minecraft minecraft, Screen screen, List<ButtonWidget> buttons) {
        // Add title button.
        if (IASConfig.titleButton && screen instanceof TitleScreen) {
            addButton(minecraft, screen, buttons, IASConfig.titleButtonX, IASConfig.titleButtonY, screen.width / 2 + 104, screen.height / 4 + 72);
        }

        // Add servers button.
        if (IASConfig.serversButton && screen instanceof MultiplayerScreen) {
            addButton(minecraft, screen, buttons, IASConfig.serversButtonX, IASConfig.serversButtonY, screen.width / 2 + 158, screen.height - 28);
        }

        // Add title text.
        if (IASConfig.titleText && screen instanceof TitleScreen) {
            positionText(minecraft, screen, IASConfig.titleTextX, IASConfig.titleTextY, IASConfig.titleTextAlign, screen.height / 4 + 164);
        }

        // Add servers text.
        if (IASConfig.serversText && screen instanceof MultiplayerScreen) {
            positionText(minecraft, screen, IASConfig.serversTextX, IASConfig.serversTextY, IASConfig.serversTextAlign, 5);
        }

        // Warn about invalid names.
        if (!IASConfig.nickWarns || !(screen instanceof ConnectScreen) || IASToast.active()) return;
        Session session = minecraft.getSession();
        String name = session != null ? session.getUsername() : "";
        String key = IUtils.warnKey(name);
        if (key == null) return;

        // Display the toast.
        IASToast.show("In-Game Account Switcher", I18n.translate(key, name));
    }

    /**
     * Adds the IAS button to the screen.
     *
     * @param minecraft Minecraft instance
     * @param screen    Target screen
     * @param buttons   Screen buttons
     * @param rawX      Configured X position expression
     * @param rawY      Configured Y position expression
     * @param defaultX  Default X position
     * @param defaultY  Default Y position
     */
    private static void addButton(Minecraft minecraft, Screen screen, List<ButtonWidget> buttons,
                                  String rawX, String rawY, int defaultX, int defaultY) {
        // Calculate the position.
        Integer x = Expression.parsePosition(rawX, screen.width, screen.height);
        Integer y = Expression.parsePosition(rawY, screen.width, screen.height);

        // Couldn't parse position.
        if (x == null || y == null) {
            // Use default position.
            x = defaultX;
            y = defaultY;

            // Move out of any overlapping elements.
            for (int i = 0; i < 64; i++) {
                boolean overlapping = false;
                for (ButtonWidget w : buttons) {
                    // Skip if not overlapping.
                    int x1 = w.x - 4;
                    int y1 = w.y - 4;
                    int x2 = x1 + w.getWidth() + 8;
                    int y2 = y1 + 20 + 8;
                    if (x < x1 || y < y1 || (x + 20) > x2 || (y + 20) > y2) continue;

                    // Otherwise move.
                    x = Math.max(x, x2);
                    overlapping = true;
                }
                if (overlapping) continue;
                break;
            }
        }

        // Add the button.
        IconButton button = new IconButton(BUTTON_ID, x, y, SPRITE, 0, 0, btn -> minecraft.openScreen(new AccountScreen(screen)));
        button.tooltip(screen, "In-Game Account Switcher", 250);
        buttons.add(button);
    }

    /**
     * Positions the "Current account" text.
     *
     * @param minecraft Minecraft instance
     * @param screen    Target screen
     * @param rawX      Configured X position expression
     * @param rawY      Configured Y position expression
     * @param align     Configured text align
     * @param defaultY  Default Y position
     */
    private static void positionText(Minecraft minecraft, Screen screen, String rawX, String rawY, TextAlign align, int defaultY) {
        // Calculate the position.
        int width = screen.width;
        int height = screen.height;
        Integer cx = Expression.parsePosition(rawX, width, height);
        Integer cy = Expression.parsePosition(rawY, width, height);
        TextRenderer font = minecraft.textRenderer;
        Session session = minecraft.getSession();
        text = I18n.translate("ias.title", session != null ? session.getUsername() : "(broken by mods)");
        int textWidth = font.getWidth(text);
        if (cx == null || cy == null) {
            textX = (width - textWidth) / 2;
            textY = defaultY;
            return;
        }
        switch (align) {
            case CENTER:
                textX = cx - textWidth / 2;
                break;
            case RIGHT:
                textX = cx - textWidth;
                break;
            default:
                textX = cx;
                break;
        }
        textY = cy;
    }

    /**
     * Called after the screen is drawn.
     *
     * @param screen Target screen
     */
    @SuppressWarnings("ChainOfInstanceofChecks") // <- Abstraction for Minecraft is not possible.
    public static void onDraw(Screen screen) {
        boolean title = screen instanceof TitleScreen;
        boolean servers = screen instanceof MultiplayerScreen;
        if (!title && !servers) return;
        if ((IASConfig.titleText && title) || (IASConfig.serversText && servers)) {
            Minecraft.getInstance().textRenderer.drawWithShadow(text, textX, textY, 0xFF_CC_88_88);
        }

        // Draw deferred elements, e.g. tooltips.
        IASRender.flush();
    }

    /**
     * Logins into the minecraft.
     * Can be called from any thread.
     * <p>
     * If the player is in a world or on a server, the login is queued and applied
     * after disconnecting (see {@link #onDisconnect(Minecraft)}), so the current connection keeps the old account.
     *
     * @param minecraft Minecraft instance
     * @param data      Login data
     * @return Future that completes with {@code true} if the account has been changed, {@code false} if it has been queued
     */
    public static CompletableFuture<Boolean> account(Minecraft minecraft, LoginData data) {
        LOGGER.info("IAS: Received login request: {}", data);

        // Queue if in-game. Changing the session of a live connection is not possible.
        // Not checking "interactionManager": unlike modern versions, 1.8.9 never clears it on disconnect.
        if (minecraft.player != null || minecraft.world != null || minecraft.getNetworkHandler() != null ||
                minecraft.isIntegratedServerRunning()) {
            PENDING.set(data);
            LOGGER.info("IAS: In world, the login will be applied after disconnecting: {}", data);
            return CompletableFuture.completedFuture(false);
        }

        // A direct login replaces any queued one.
        PENDING.set(null);

        // Create everything async, because it lags.
        CompletableFuture<Boolean> future = CompletableFuture.supplyAsync(() -> {
            // Create the session and load the profile properties (e.g., skin).
            LOGGER.info("IAS: Creating session...");
            Session session = session(data);
            PropertyMap properties = properties(minecraft, session);

            // Schedule to the main thread.
            minecraft.executeTask(() -> flush(minecraft, session, properties));
            return true;
        }, IAS.executor());
        return Futures.exceptionallyAsync(future, t -> {
            // Log it.
            LOGGER.error("IAS: Unable to log in: {}.", data, t);

            // Rethrow.
            throw new RuntimeException("Unable to change account to: " + data, t);
        }, IAS.executor());
    }

    /**
     * Gets the queued login.
     *
     * @return Login that will be applied after disconnecting, {@code null} if none
     */
    public static LoginData pending() {
        return PENDING.get();
    }

    /**
     * Applies the queued login, if any. Called on the main thread when leaving a world or a server.
     * <p>
     * The session is changed immediately, so that a connection started right after this
     * (e.g., by {@code ConnectScreen}) already uses the new account. Profile properties are loaded async.
     *
     * @param minecraft Minecraft instance
     */
    public static void onDisconnect(Minecraft minecraft) {
        LoginData data = PENDING.getAndSet(null);
        if (data == null) return;

        // Change the session now. Keep the old properties until the new ones are loaded, because
        // the game loads empty properties synchronously on the main thread, which would freeze it.
        LOGGER.info("IAS: Applying queued login: {}", data);
        Session session = session(data);
        flush(minecraft, session, null);

        // Load the properties.
        CompletableFuture<Void> future = CompletableFuture.supplyAsync(() -> properties(minecraft, session), IAS.executor())
                .thenAcceptAsync(properties -> {
                    // Skip if the account has been changed again.
                    if (minecraft.getSession() != session) return;
                    flush(minecraft, session, properties);
                }, MAIN);
        Futures.exceptionallyAsync(future, t -> {
            LOGGER.warn("IAS: Unable to load profile properties for queued login: {}", data, t);
            return null;
        }, IAS.executor());
    }

    /**
     * Creates the session.
     *
     * @param data Login data
     * @return A new session
     */
    private static Session session(LoginData data) {
        return new Session(data.name(), UUIDTypeAdapter.fromUUID(data.uuid()), data.token(), data.online() ? "mojang" : "legacy");
    }

    /**
     * Loads the profile properties (e.g., skin) for the session. Performs a network request.
     *
     * @param minecraft Minecraft instance
     * @param session   Target session
     * @return Loaded properties
     */
    private static PropertyMap properties(Minecraft minecraft, Session session) {
        GameProfile profile = minecraft.getSessionService().fillProfileProperties(session.getProfile(), false);
        PropertyMap properties = new PropertyMap();
        properties.putAll(profile.getProperties());
        return properties;
    }

    /**
     * Sets the session and the profile properties. Must be called from the main thread.
     *
     * @param minecraft  Minecraft instance
     * @param session    New session
     * @param properties New profile properties, {@code null} to keep the current ones
     */
    private static void flush(Minecraft minecraft, Session session, PropertyMap properties) {
        LOGGER.info("IAS: Flushing session...");
        @SuppressWarnings("CastToIncompatibleInterface") // <- Mixin Accessor.
        MinecraftAccessor accessor = (MinecraftAccessor) minecraft;
        accessor.ias$session(session);
        if (properties != null) {
            PropertyMap current = accessor.ias$profileProperties();
            current.clear();
            current.putAll(properties);
        }
        updateTitle();
        LOGGER.info("IAS: Flushed session.");
    }

    /**
     * Opens the link in the browser. Uses the same approach as vanilla chat links, with LWJGL as a fallback.
     *
     * @param url Target URL
     */
    public static void openUrl(String url) {
        try {
            Class<?> desktop = Class.forName("java.awt.Desktop");
            Object instance = desktop.getMethod("getDesktop").invoke(null);
            desktop.getMethod("browse", URI.class).invoke(instance, new URI(url));
        } catch (Throwable t) {
            LOGGER.warn("IAS: Unable to open link via AWT, trying LWJGL...", t);
            if (!Sys.openURL(url)) {
                LOGGER.error("IAS: Unable to open link via LWJGL.");
            }
        }
    }

    /**
     * Updates the window title according to the {@link IASConfig#barNick} option.
     * Must be called from the main thread.
     */
    public static void updateTitle() {
        try {
            // Capture the original title.
            if (baseTitle == null) {
                baseTitle = Display.getTitle();
            }

            // Restore the original title, if disabled.
            Session session = Minecraft.getInstance().getSession();
            if (!IASConfig.barNick || session == null) {
                Display.setTitle(baseTitle);
                return;
            }

            // Modify otherwise. (if the translation is loaded)
            String title = I18n.translate("ias.bar", baseTitle, session.getUsername());
            Display.setTitle("ias.bar".equals(title) ? baseTitle : title);
        } catch (Throwable t) {
            // Log.
            LOGGER.warn("IAS: Unable to update the window title.", t);
        }
    }
}
