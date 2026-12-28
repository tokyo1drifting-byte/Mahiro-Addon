package com.mahiro.addon.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Mahiro's Sprint - Advanced sprint control module.
 */
public class MahirosSprint extends Module {
    
    public MahirosSprint() {
        super(MahiroAddon.MAHIRO_MOVEMENT, "Mahiro's Sprint", "Enhanced sprint control with customizable behavior.");
        
        sgGeneral = settings.createGroup("General");
        
        mode = sgGeneral.add(enumSetting("mode", "Mode", Mode.VANILLA)).get();
        keepSprint = sgGeneral.add(boolSetting("keep-sprint", "Keep Sprint", true)).get();
        unsprintOnHit = sgGeneral.add(boolSetting("unsprint-on-hit", "Unsprint On Hit", false)).get();
        unsprintInWater = sgGeneral.add(boolSetting("unsprint-in-water", "Unsprint In Water", true)).get();
        permaSprint = sgGeneral.add(boolSetting("perma-sprint", "Permanent Sprint", false)).get();
        autoSprint = sgGeneral.add(boolSetting("auto-sprint", "Auto Sprint", true)).get();
    }
    
    private final SettingGroup sgGeneral;
    
    public final Setting<Mode> mode;
    public final Setting<Boolean> keepSprint;
    public final Setting<Boolean> unsprintOnHit;
    public final Setting<Boolean> unsprintInWater;
    public final Setting<Boolean> permaSprint;
    public final Setting<Boolean> autoSprint;
    
    @Override
    public void tick(TickEvent.Pre event) {
        if (mc.player == null) return;
        
        if (permaSprint.get()) {
            mc.player.setSprinting(true);
        } else if (autoSprint.get() && shouldSprint()) {
            mc.player.setSprinting(true);
        }
    }
    
    private boolean shouldSprint() {
        if (mc.player == null) return false;
        if (mc.player.isTouchingWater() && unsprintInWater.get()) return false;
        if (!keepSprint.get()) return mc.player.isSprinting();
        
        return mc.player.forwardSpeed > 0.1f;
    }
    
    @Override
    public String getInfoString() {
        return mode.get().toString();
    }
    
    public enum Mode {
        VANILLA("Vanilla"),
        ALWAYS("Always"),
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
    
    private <T extends Enum<T>> Setting<T> enumSetting(String name, String description, T defaultVal) {
        return new meteordevelopment.meteorclient.settings.EnumSetting.Builder<T>()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
}