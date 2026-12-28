package com.mahiro.addon.modules.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.RenderEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;

public class MahiroSpeedDisplay extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // Display Settings
    private final Setting<Boolean> showSpeed = sgGeneral.add(new BoolSetting.Builder()
        .name("show-speed")
        .description("Show current speed.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> showKph = sgGeneral.add(new BoolSetting.Builder()
        .name("show-kph")
        .description("Show speed in km/h.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> showMph = sgGeneral.add(new BoolSetting.Builder()
        .name("show-mph")
        .description("Show speed in mph.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> showColorChange = sgGeneral.add(new BoolSetting.Builder()
        .name("color-change")
        .description("Change color based on speed.")
        .defaultValue(true)
        .build()
    );

    // Position Settings
    private final Setting<Integer> x = sgRender.add(new IntSetting.Builder()
        .name("x")
        .description("X position of the speed display.")
        .defaultValue(10)
        .range(0, 1000)
        .build()
    );

    private final Setting<Integer> y = sgRender.add(new IntSetting.Builder()
        .name("y")
        .description("Y position of the speed display.")
        .defaultValue(30)
        .range(0, 1000)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> slowColor = sgRender.add(new ColorSetting.Builder()
        .name("slow-color")
        .description("Color when player is walking.")
        .defaultValue(new Color(100, 255, 100, 255))
        .build()
    );

    private final Setting<SettingColor> normalColor = sgRender.add(new ColorSetting.Builder()
        .name("normal-color")
        .description("Color when player is running.")
        .defaultValue(new Color(255, 255, 100, 255))
        .build()
    );

    private final Setting<SettingColor> fastColor = sgRender.add(new ColorSetting.Builder()
        .name("fast-color")
        .description("Color when player is sprinting.")
        .defaultValue(new Color(255, 105, 180, 255))
        .build()
    );

    public MahiroSpeedDisplay() {
        super(MahiroAddon.MOVEMENT, "mahiro-speed-display", "Display current movement speed with color changes.");
    }

    @EventHandler
    private void onRender(RenderEvent event) {
        if (!showSpeed.get()) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Calculate speed
        double speed = getSpeed();
        String speedText = formatSpeed(speed);
        
        // Color logic based on speed
        SettingColor color = slowColor.get();
        if (showColorChange.get()) {
            if (speed > 0.3) {
                color = fastColor.get();
            } else if (speed > 0.15) {
                color = normalColor.get();
            }
        }

        // HUD rendering logic would go here
    }

    private double getSpeed() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return 0;
        
        // Get motion
        double mx = mc.player.getX() - mc.player.xOld;
        double mz = mc.player.getZ() - mc.player.zOld;
        return Math.sqrt(mx * mx + mz * mz) * 20;
    }

    private String formatSpeed(double speed) {
        if (showKph.get()) {
            return String.format("%.1f km/h", speed * 3.6);
        } else if (showMph.get()) {
            return String.format("%.1f mph", speed * 2.237);
        }
        return String.format("%.2f m/s", speed);
    }
}