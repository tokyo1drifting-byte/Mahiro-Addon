package com.mahiro.addon.modules.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.RenderEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;

public class MahiroMovementHud extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // Display Settings
    private final Setting<Boolean> showSpeed = sgGeneral.add(new BoolSetting.Builder()
        .name("show-speed")
        .description("Show current speed.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> showDirection = sgGeneral.add(new BoolSetting.Builder()
        .name("show-direction")
        .description("Show movement direction.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> showGround = sgGeneral.add(new BoolSetting.Builder()
        .name("show-ground")
        .description("Show if player is on ground.")
        .defaultValue(false)
        .build()
    );

    // Position Settings
    private final Setting<Integer> x = sgRender.add(new IntSetting.Builder()
        .name("x")
        .description("X position of the HUD.")
        .defaultValue(10)
        .range(0, 1000)
        .build()
    );

    private final Setting<Integer> y = sgRender.add(new IntSetting.Builder()
        .name("y")
        .description("Y position of the HUD.")
        .defaultValue(10)
        .range(0, 1000)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> textColor = sgRender.add(new ColorSetting.Builder()
        .name("text-color")
        .description("Color of the HUD text.")
        .defaultValue(new Color(255, 105, 180, 255))
        .build()
    );

    private final Setting<SettingColor> backgroundColor = sgRender.add(new ColorSetting.Builder()
        .name("background-color")
        .description("Color of the HUD background.")
        .defaultValue(new Color(0, 0, 0, 100))
        .build()
    );

    public MahiroMovementHud() {
        super(MahiroAddon.MOVEMENT, "mahiro-movement-hud", "Display movement information on screen.");
    }

    @EventHandler
    private void onRender(RenderEvent event) {
        if (!showSpeed.get() && !showDirection.get() && !showGround.get()) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // HUD rendering logic would go here
        // This module provides the settings UI for movement HUD display
    }
}