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

package ru.vidtu.ias.screen;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.vidtu.ias.IAS;
import ru.vidtu.ias.IASMinecraft;
import ru.vidtu.ias.config.IASConfig;
import ru.vidtu.ias.config.ServerMode;
import ru.vidtu.ias.config.TextAlign;
import ru.vidtu.ias.legacy.IASButton;
import ru.vidtu.ias.legacy.IASRender;
import ru.vidtu.ias.legacy.IASTextField;
import ru.vidtu.ias.legacy.LegacyCheckbox;
import ru.vidtu.ias.utils.Expression;
import ru.vidtu.ias.utils.IUtils;

import java.util.Collections;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * IAS config screen.
 *
 * @author VidTu
 */
public final class ConfigScreen extends IASScreen {
    /**
     * Logger for this class.
     */
    private static final Logger LOGGER = LogManager.getLogger("IAS/ConfigScreen");

    /**
     * Creates a new screen.
     *
     * @param parent Parent screen
     */
    public ConfigScreen(Screen parent) {
        super(parent, I18n.translate("ias.config"));
    }

    @Override
    public void init() {
        // Bruh.
        if (IAS.disabled()) {
            this.minecraft.openScreen(new AlertScreen(this::onClose, Formatting.RED + I18n.translate("ias.disabled.title"),
                    I18n.translate("ias.disabled.text"), I18n.translate("gui.back")));
            return;
        }

        // Title text.
        IASButton[] titleTextAlign = new IASButton[1];
        IASTextField[] titleText = this.positionRow(20, "titleText", IASConfig.titleText, value -> {
                    IASConfig.titleText = value;
                    titleTextAlign[0].active = value;
                },
                () -> IASConfig.titleTextX, value -> IASConfig.titleTextX = value,
                () -> IASConfig.titleTextY, value -> IASConfig.titleTextY = value);
        titleTextAlign[0] = this.alignButton(20, "titleTextAlign", titleText, () -> IASConfig.titleTextAlign, value -> IASConfig.titleTextAlign = value);

        // Title button.
        this.positionRow(44, "titleButton", IASConfig.titleButton, value -> IASConfig.titleButton = value,
                () -> IASConfig.titleButtonX, value -> IASConfig.titleButtonX = value,
                () -> IASConfig.titleButtonY, value -> IASConfig.titleButtonY = value);

        // Servers text.
        IASButton[] serversTextAlign = new IASButton[1];
        IASTextField[] serversText = this.positionRow(68, "serversText", IASConfig.serversText, value -> {
                    IASConfig.serversText = value;
                    serversTextAlign[0].active = value;
                },
                () -> IASConfig.serversTextX, value -> IASConfig.serversTextX = value,
                () -> IASConfig.serversTextY, value -> IASConfig.serversTextY = value);
        serversTextAlign[0] = this.alignButton(68, "serversTextAlign", serversText, () -> IASConfig.serversTextAlign, value -> IASConfig.serversTextAlign = value);

        // Servers button.
        this.positionRow(92, "serversButton", IASConfig.serversButton, value -> IASConfig.serversButton = value,
                () -> IASConfig.serversButtonX, value -> IASConfig.serversButtonX = value,
                () -> IASConfig.serversButtonY, value -> IASConfig.serversButtonY = value);

        // Crypt and server.
        LegacyCheckbox box = this.checkbox(5, 116, "allowNoCrypt", IASConfig.allowNoCrypt, value -> IASConfig.allowNoCrypt = value);
        IASButton server = this.addButton(new IASButton(0, 9 + box.getWidth(), 116, 200, 20, this.serverMessage(), btn -> {
            switch (IASConfig.server) {
                case ALWAYS:
                    IASConfig.server = ServerMode.AVAILABLE;
                    break;
                case AVAILABLE:
                    IASConfig.server = ServerMode.NEVER;
                    break;
                default:
                    IASConfig.server = ServerMode.ALWAYS;
                    break;
            }
            btn.message = this.serverMessage();
        }));
        server.tooltip(this, I18n.translate("ias.config.server.tip"), 250);

        // Misc.
        box = this.checkbox(5, 140, "nickWarns", IASConfig.nickWarns, value -> IASConfig.nickWarns = value);
        this.checkbox(10 + box.getWidth(), 140, "passwordEchoing", IASConfig.passwordEchoing, value -> IASConfig.passwordEchoing = value);
        this.checkbox(5, 164, "unexpectedPigs", IASConfig.unexpectedPigs, value -> {
            IASConfig.unexpectedPigs = value;
            this.minecraft.getSoundManager().play(SimpleSoundInstance.of(new Identifier(value ? "mob.pig.say" : "mob.pig.death"), 1.0F));
        });
        box = this.checkbox(5, 188, "barNick", IASConfig.barNick, value -> {
            IASConfig.barNick = value;
            IASMinecraft.updateTitle();
        });
        this.checkbox(10 + box.getWidth(), 188, "closeOnLogin", IASConfig.closeOnLogin, value -> IASConfig.closeOnLogin = value);

        // Done.
        this.addButton(new IASButton(0, this.width / 2 - 100, this.height - 24, 200, 20, I18n.translate("gui.done"), btn -> this.onClose()));
    }

    /**
     * Adds the checkbox.
     *
     * @param x        Checkbox X
     * @param y        Checkbox Y
     * @param key      Config translation key, without the {@code ias.config.} prefix
     * @param value    Current value
     * @param callback Value change callback
     * @return Added checkbox
     */
    private LegacyCheckbox checkbox(int x, int y, String key, boolean value, Consumer<Boolean> callback) {
        LegacyCheckbox box = new LegacyCheckbox(0, this.textRenderer, x, y, I18n.translate("ias.config." + key), value, callback);
        box.tooltip(this, I18n.translate("ias.config." + key + ".tip"), 250);
        return this.addButton(box);
    }

    /**
     * Adds the row with the checkbox and X/Y position boxes.
     *
     * @param y        Row Y
     * @param key      Config translation key, without the {@code ias.config.} prefix
     * @param enabled  Whether the feature is enabled
     * @param toggle   Feature toggle callback
     * @param getX     X position expression getter
     * @param setX     X position expression setter
     * @param getY     Y position expression getter
     * @param setY     Y position expression setter
     * @return An array of the X and the Y position boxes
     */
    private IASTextField[] positionRow(int y, String key, boolean enabled, Consumer<Boolean> toggle,
                                       Supplier<String> getX, Consumer<String> setX,
                                       Supplier<String> getY, Consumer<String> setY) {
        IASTextField[] fields = new IASTextField[2];
        LegacyCheckbox box = this.checkbox(5, y, key, enabled, value -> {
            toggle.accept(value);
            fields[0].active(value);
            fields[1].active(value);
        });
        fields[0] = this.positionBox(9 + box.getWidth(), y, key + ".x", enabled, getX, setX, true);
        fields[1] = this.positionBox(88 + box.getWidth(), y, key + ".y", enabled, getY, setY, false);
        return fields;
    }

    /**
     * Adds the position box.
     *
     * @param x       Box X
     * @param y       Box Y
     * @param key     Config translation key, without the {@code ias.config.} prefix
     * @param enabled Whether the box is enabled
     * @param getter  Position expression getter
     * @param setter  Position expression setter
     * @param isX     Whether it's the X position
     * @return Added box
     */
    private IASTextField positionBox(int x, int y, String key, boolean enabled, Supplier<String> getter, Consumer<String> setter, boolean isX) {
        String label = I18n.translate("ias.config." + key);
        IASTextField field = new IASTextField(0, this.textRenderer, x, y, 75, 20, label);
        field.tooltip(this, I18n.translate("ias.config." + key + ".tip", "Alt"), 250);
        field.hint(Formatting.DARK_GRAY + label);
        field.setMaxLength(128);
        field.active(enabled);
        field.responder(value -> {
            value = IUtils.isBlank(value) ? null : Expression.SPACE_PATTERN.matcher(value.trim()).replaceAll(" ");
            setter.accept(value);
            field.textColor(Expression.positionValidityColor(value, this.width, this.height, isX));
        });
        String value = getter.get();
        field.setText(value != null ? value : "");
        field.textColor(Expression.positionValidityColor(value, this.width, this.height, isX));
        return this.addField(field);
    }

    /**
     * Adds the text align button.
     *
     * @param y      Button Y
     * @param key    Config translation key, without the {@code ias.config.} prefix
     * @param fields Position boxes of the row
     * @param getter Text align getter
     * @param setter Text align setter
     * @return Added button
     */
    private IASButton alignButton(int y, String key, IASTextField[] fields, Supplier<TextAlign> getter, Consumer<TextAlign> setter) {
        int x = fields[1].x + 79;
        int width = Math.min(150, Math.max(20, this.width - x - 4));
        IASButton button = new IASButton(0, x, y, width, 20, this.alignMessage(key, getter.get()), btn -> {
            switch (getter.get()) {
                case LEFT:
                    setter.accept(TextAlign.CENTER);
                    break;
                case CENTER:
                    setter.accept(TextAlign.RIGHT);
                    break;
                default:
                    setter.accept(TextAlign.LEFT);
                    break;
            }
            btn.message = this.alignMessage(key, getter.get());
        });
        button.tooltip(this, I18n.translate("ias.config." + key + ".tip"), 250);
        button.active = fields[0].active();
        return this.addButton(button);
    }

    /**
     * Creates the text align button message.
     *
     * @param key   Config translation key, without the {@code ias.config.} prefix
     * @param align Current text align
     * @return Button message
     */
    private String alignMessage(String key, TextAlign align) {
        return I18n.translate("ias.config." + key) + ": " + I18n.translate(align.toString());
    }

    /**
     * Creates the server mode button message.
     *
     * @return Button message
     */
    private String serverMessage() {
        return I18n.translate("ias.config.server") + ": " + I18n.translate(IASConfig.server.toString());
    }

    @Override
    void onClose() {
        try {
            IAS.disclaimersStorage();
            IAS.saveConfig();
        } catch (Throwable t) {
            LOGGER.error("IAS: Unable to save config.", t);
        }
        super.onClose();
    }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        this.renderBackground();
        this.renderWidgets(mouseX, mouseY, delta);
        IASRender.centered(this.title, this.width / 2, 5, 0xFF_FF_FF_FF);
        IASRender.flush();
        if (Screen.isAltDown()) {
            IASRender.tooltip(Collections.singletonList(I18n.translate("ias.config.mousePos", mouseX, mouseY)), mouseX, mouseY, this.width, this.height);
        }
    }
}
