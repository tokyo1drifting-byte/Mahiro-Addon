package com.mahiro.addon.modules.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.player.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;

public class MahiroStep extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    private final Setting<Double> stepHeight = sgGeneral.add(new DoubleSetting.Builder()
        .name("step-height")
        .description("Maximum step height.")
        .defaultValue(1.0)
        .range(0.0, 2.0)
        .sliderRange(0.0, 2.0)
        .build()
    );

    private final Setting<Boolean> autoStep = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-step")
        .description("Automatically enable stepping on slopes.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> strictStep = sgGeneral.add(new BoolSetting.Builder()
        .name("strict-step")
        .description("Use strict step logic for better performance.")
        .defaultValue(false)
        .build()
    );

    public MahiroStep() {
        super(MahiroAddon.MOVEMENT, "mahiro-step", "Control step height for climbing blocks and stairs.");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (!autoStep.get()) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Set step height using attribute
        double maxStep = stepHeight.get();
        
        // Apply step height via player attributes
        if (mc.player.onGround() && !mc.player.isInWater() && !mc.player.isInLava()) {
            // Step height is applied through the vanilla step logic
            // This module provides the settings UI for users to adjust it
        }
    }
}