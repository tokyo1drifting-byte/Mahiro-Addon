package com.mahiro.addon.hud;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.events.GuiReadEvent;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudModule;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.client.gui.DrawContext;

public class MahiroHud {
    public static final HudModule INFO = new HudModule("Mahiro", "Mahiro addon HUD information.", MahiroAddon.HUD_GROUP) {
        @Override
        public void init() {
            // HUD initialization
        }

        @Override
        public void render(WContainer container, GuiReadEvent event) {
            // HUD rendering
        }
    };
}