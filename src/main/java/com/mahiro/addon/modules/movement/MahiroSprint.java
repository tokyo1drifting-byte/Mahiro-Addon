package com.mahiro.addon.modules.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.player.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class MahiroSprint extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    private final Setting<Boolean> alwaysSprint = sgGeneral.add(new BoolSetting.Builder()
        .name("always-sprint")
        .description("Always sprint when moving forward, even on slopes.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> onlyForward = sgGeneral.add(new BoolSetting.Builder()
        .name("only-forward")
        .description("Only sprint when moving strictly forward.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> excludeSneaking = sgGeneral.add(new BoolSetting.Builder()
        .name("exclude-sneaking")
        .description("Don't sprint while sneaking.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> checkWater = sgGeneral.add(new BoolSetting.Builder()
        .name("check-water")
        .description("Don't sprint in water.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> checkLava = sgGeneral.add(new BoolSetting.Builder()
        .name("check-lava")
        .description("Don't sprint in lava.")
        .defaultValue(true)
        .build()
    );

    public MahiroSprint() {
        super(MahiroAddon.MOVEMENT, "mahiro-sprint", "Automatic sprint with configurable conditions.");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (!alwaysSprint.get()) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Check if player is moving
        if (!mc.player.isMoving()) return;
        
        // Check forward movement
        if (onlyForward.get()) {
            float forward = mc.player.getZMove();
            if (forward <= 0) return;
        }
        
        // Check sneaking
        if (excludeSneaking.get() && mc.player.isShiftKeyDown()) return;
        
        // Check water
        if (checkWater.get() && mc.player.isInWater()) return;
        
        // Check lava
        if (checkLava.get() && mc.player.isInLava()) return;
        
        // Check if player is on ground and has sprint speed attribute
        if (mc.player.onGround() && mc.player.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.1) {
            mc.player.setSprinting(true);
        }
    }
}