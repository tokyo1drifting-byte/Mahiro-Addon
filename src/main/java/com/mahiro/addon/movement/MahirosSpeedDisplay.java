package com.mahiro.addon.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.util.math.Vec3d;

/**
 * Mahiro's Speed Display - Displays current movement speed.
 */
public class MahirosSpeedDisplay extends HudElement<MahirosSpeedDisplay> {
    
    public static final HudElementInfo<MahirosSpeedDisplay> INFO = new HudElementInfo<>(new MahirosSpeedDisplay());
    
    private MahirosSpeedDisplay() {}
    
    public MahirosSpeedDisplay(HudElementInfo<MahirosSpeedDisplay> info) {
        super(info);
    }
    
    private final SettingGroup sgGeneral = settings.createGroup("General");
    private final SettingGroup sgDisplay = settings.createGroup("Display");
    private final SettingGroup sgColors = settings.createGroup("Colors");
    
    // General settings
    public final Setting<Boolean> showOnGround = sgGeneral.add(boolSetting("show-on-ground", "Show on Ground", true)).get();
    public final Setting<Boolean> showInAir = sgGeneral.add(boolSetting("show-in-air", "Show In Air", true)).get();
    public final Setting<Boolean> showInWater = sgGeneral.add(boolSetting("show-in-water", "Show In Water", false)).get();
    public final Setting<Boolean> showInLava = sgGeneral.add(boolSetting("show-in-lava", "Show In Lava", false)).get();
    public final Setting<Boolean> showInWeb = sgGeneral.add(boolSetting("show-in-web", "Show In Web", false)).get();
    
    // Display settings
    public final Setting<Boolean> showLabel = sgDisplay.add(boolSetting("show-label", "Show Label", true)).get();
    public final Setting<Boolean> showUnit = sgDisplay.add(boolSetting("show-unit", "Show Unit", true)).get();
    public final Setting<Unit> unit = sgDisplay.add(enumSetting("unit", "Unit", Unit.KMH)).get();
    public final Setting<Double> minSpeed = sgDisplay.add(doubleSetting("min-speed", "Min Speed", 0.5, 0.0, 10.0)).get();
    
    // Color settings
    public final Setting<Color> speedColor = sgColors.add(colorSetting("speed-color", "Speed Color", new Color(255, 105, 180))).get();
    
    @Override
    public void render(HudRenderer renderer) {
        if (mc.player == null) return;
        
        if (!shouldShow()) return;
        
        double speed = getSpeed();
        if (speed < minSpeed.get()) return;
        
        String display = formatSpeed(speed);
        
        renderer.text(display, x, y, speedColor.get(), false);
    }
    
    private boolean shouldShow() {
        if (!showOnGround.get() && mc.player.isOnGround()) return false;
        if (!showInAir.get() && !mc.player.isOnGround()) return false;
        if (!showInWater.get() && mc.player.isTouchingWater()) return false;
        if (!showInLava.get() && mc.player.isInLava()) return false;
        if (!showInWeb.get() && mc.player.isTouchingCobweb()) return false;
        return true;
    }
    
    private double getSpeed() {
        if (mc.player == null) return 0;
        
        Vec3d velocity = mc.player.getVelocity();
        return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
    }
    
    private String formatSpeed(double speed) {
        double displaySpeed;
        String unitStr = "";
        
        switch (unit.get()) {
            case MPS:
                displaySpeed = speed;
                unitStr = " m/s";
                break;
            case KMH:
                displaySpeed = speed * 3.6;
                unitStr = " km/h";
                break;
            case MPH:
                displaySpeed = speed * 2.237;
                unitStr = " mph";
                break;
            default:
                displaySpeed = speed;
                unitStr = "";
        }
        
        StringBuilder sb = new StringBuilder();
        
        if (showLabel.get()) {
            sb.append("Speed");
        }
        
        if (showLabel.get() && showUnit.get()) {
            sb.append(": ");
        } else if (showUnit.get()) {
            sb.append("");
        }
        
        sb.append(String.format("%.2f", displaySpeed));
        
        if (showUnit.get()) {
            sb.append(unitStr);
        }
        
        return sb.toString();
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
    
    private Setting<Color> colorSetting(String name, String description, Color defaultVal) {
        return new meteordevelopment.meteorclient.settings.ColorSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
    
    public enum Unit {
        MPS("m/s"),
        KMH("km/h"),
        MPH("mph");
        
        private final String label;
        
        Unit(String label) {
            this.label = label;
        }
        
        @Override
        public String toString() {
            return label;
        }
    }
}