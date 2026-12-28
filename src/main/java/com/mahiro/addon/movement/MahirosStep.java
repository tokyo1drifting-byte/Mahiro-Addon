package com.mahiro.addon.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.entity.player.PlayerMoveEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.util.math.Vec3d;

/**
 * Mahiro's Step - Enhanced step functionality for walking up blocks.
 */
public class MahirosStep extends Module {
    
    public MahirosStep() {
        super(MahiroAddon.MAHIRO_MOVEMENT, "Mahiro's Step", "Walk up blocks and steps without jumping.");
        
        sgGeneral = settings.createGroup("General");
        
        mode = sgGeneral.add(enumSetting("mode", "Mode", Mode.VANILLA)).get();
        stepHeight = sgGeneral.add(doubleSetting("step-height", "Step Height", 1.0, 0.1, 2.0)).get();
        autoStep = sgGeneral.add(boolSetting("auto-step", "Auto Step", true)).get();
    }
    
    private final SettingGroup sgGeneral;
    
    public final Setting<Mode> mode;
    public final Setting<Double> stepHeight;
    public final Setting<Boolean> autoStep;
    
    @Override
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!autoStep.get() || mc.player == null) return;
        
        if (mode.get() == Mode.VANILLA) {
            mc.player.setStepHeight(1.0F);
            return;
        }
    }
    
    @Override
    public String getInfoString() {
        if (mode.get() == Mode.VANILLA) return "Vanilla";
        return String.format("%.1f", stepHeight.get());
    }
    
    public enum Mode {
        VANILLA("Vanilla"),
        ENHANCED("Enhanced"),
        OFF("Off");
        
        private final String name;
        
        Mode(String name) {
            this.name = name;
        }
        
        @Override
        public String toString() {
            return name;
        }
    }
    
    // Setting factory methods
    private Setting<Boolean> boolSetting(String name, String description, boolean defaultVal) {
        return new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
    
    private Setting<Double> doubleSetting(String name, String description, double defaultVal, double min, double max) {
        return new meteordevelopment.meteorclient.settings.DoubleSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .min(min)
            .max(max)
            .sliderMin(min)
            .sliderMax(max)
            .decimalPlaces(2)
            .build();
    }
    
    private <T extends Enum<T>> Setting<T> enumSetting(String name, String description, T defaultVal) {
        return new meteordevelopment.meteorclient.settings.EnumSetting.Builder<T>()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
}