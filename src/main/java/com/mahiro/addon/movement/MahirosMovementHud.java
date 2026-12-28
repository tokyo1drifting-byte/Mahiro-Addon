package com.mahiro.addon.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.util.math.Vec3d;

/**
 * Mahiro's Movement HUD - Displays movement-related information.
 */
public class MahirosMovementHud extends HudElement<MahirosMovementHud> {
    
    public static final HudElementInfo<MahirosMovementHud> INFO = new HudElementInfo<>(new MahirosMovementHud());
    
    private MahirosMovementHud() {}
    
    public MahirosMovementHud(HudElementInfo<MahirosMovementHud> info) {
        super(info);
    }
    
    private final SettingGroup sgGeneral = settings.createGroup("General");
    private final SettingGroup sgSpeed = settings.createGroup("Speed");
    private final SettingGroup sgPos = settings.createGroup("Position");
    private final SettingGroup sgDirection = settings.createGroup("Direction");
    private final SettingGroup sgColors = settings.createGroup("Colors");
    
    // General settings
    public final Setting<Boolean> showSpeed = sgGeneral.add(boolSetting("show-speed", "Show Speed", true)).get();
    public final Setting<Boolean> showPos = sgGeneral.add(boolSetting("show-pos", "Show Position", false)).get();
    public final Setting<Boolean> showDirection = sgGeneral.add(boolSetting("show-direction", "Show Direction", false)).get();
    public final Setting<Boolean> showDistance = sgGeneral.add(boolSetting("show-distance", "Show Distance", false)).get();
    
    // Display settings
    public final Setting<Boolean> showSpeedKph = sgSpeed.add(boolSetting("show-speed-kph", "Show Speed (km/h)", true)).get();
    public final Setting<Boolean> showSpeedMph = sgSpeed.add(boolSetting("show-speed-mph", "Show Speed (mph)", true)).get();
    public final Setting<Color> speedColor = sgSpeed.add(colorSetting("speed-color", "Speed Color", new Color(255, 105, 180))).get();
    
    // Position settings
    public final Setting<Color> posColor = sgPos.add(colorSetting("pos-color", "Position Color", new Color(100, 255, 180))).get();
    
    // Direction settings
    public final Setting<Color> directionColor = sgDirection.add(colorSetting("direction-color", "Direction Color", new Color(188, 143, 255))).get();
    
    @Override
    public void render(HudRenderer renderer) {
        if (mc.player == null) return;
        
        StringBuilder text = new StringBuilder();
        
        if (showSpeed.get()) {
            String speedStr = buildSpeedString();
            if (!speedStr.isEmpty()) {
                text.append(speedStr).append(" | ");
            }
        }
        
        if (showPos.get()) {
            String posStr = buildPosString();
            if (!posStr.isEmpty()) {
                text.append(posStr).append(" | ");
            }
        }
        
        if (showDirection.get()) {
            String dirStr = buildDirectionString();
            if (!dirStr.isEmpty()) {
                text.append(dirStr).append(" | ");
            }
        }
        
        // Remove trailing separator
        if (text.length() > 3) {
            text.setLength(text.length() - 3);
        }
        
        if (text.length() > 0) {
            drawText(renderer, text.toString());
        }
    }
    
    private String buildSpeedString() {
        if (!showSpeed.get() || mc.player == null) return "";
        
        double speed = getSpeed();
        StringBuilder sb = new StringBuilder();
        
        if (showSpeedKph.get()) {
            sb.append(String.format("%.1f km/h", speed * 3.6));
        }
        
        if (showSpeedMph.get() && showSpeedKph.get()) {
            sb.append(", ");
        }
        
        if (showSpeedMph.get()) {
            sb.append(String.format("%.1f mph", speed * 2.237));
        }
        
        if (sb.length() > 0) {
            sb.insert(0, "[");
            sb.append("]");
        }
        
        return sb.toString();
    }
    
    private String buildPosString() {
        if (!showPos.get() || mc.player == null) return "";
        
        StringBuilder sb = new StringBuilder();
        
        int x = (int) mc.player.getX();
        int y = (int) mc.player.getY();
        int z = (int) mc.player.getZ();
        sb.append(String.format("[%d, %d, %d]", x, y, z));
        
        return sb.toString();
    }
    
    private String buildDirectionString() {
        if (!showDirection.get() || mc.player == null) return "";
        
        float yaw = mc.player.getYaw();
        String direction;
        
        yaw = (yaw + 360) % 360;
        
        if (yaw >= 337.5 || yaw < 22.5) direction = "South";
        else if (yaw >= 22.5 && yaw < 67.5) direction = "SouthWest";
        else if (yaw >= 67.5 && yaw < 112.5) direction = "West";
        else if (yaw >= 112.5 && yaw < 157.5) direction = "NorthWest";
        else if (yaw >= 157.5 && yaw < 202.5) direction = "North";
        else if (yaw >= 202.5 && yaw < 247.5) direction = "NorthEast";
        else if (yaw >= 247.5 && yaw < 292.5) direction = "East";
        else direction = "SouthEast";
        
        return "[" + direction + "]";
    }
    
    private double getSpeed() {
        if (mc.player == null) return 0;
        
        Vec3d velocity = mc.player.getVelocity();
        return Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
    }
    
    private void drawText(HudRenderer renderer, String text) {
        renderer.text(text, x, y, speedColor.get(), false);
    }
    
    // Setting factory methods
    private Setting<Boolean> boolSetting(String name, String description, boolean defaultVal) {
        return new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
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
}