package com.mahiro.addon.movement;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.entity.player.ClipAtLedgeEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Mahiro's SafeWalk - Walk safely without falling off edges.
 */
public class MahirosSafeWalk extends Module {
    
    public MahirosSafeWalk() {
        super(MahiroAddon.MAHIRO_MOVEMENT, "Mahiro's SafeWalk", "Walk safely without falling off edges.");
        
        sgGeneral = settings.createGroup("General");
        sgRender = settings.createGroup("Render");
        
        fallDistance = sgGeneral.add(intSetting("fall-distance", "Fall Distance", 2, 1, 5)).get();
        sneak = sgGeneral.add(boolSetting("sneak", "Sneak", true)).get();
        safeSneak = sgGeneral.add(boolSetting("safe-sneak", "Safe Sneak", false)).get();
        edgeDistance = sgGeneral.add(doubleSetting("edge-distance", "Edge Distance", 0.5, 0.1, 1.0)).get();
        
        renderEdgeDistance = sgRender.add(boolSetting("render-edge-distance", "Render Edge Distance", false)).get();
        edgeColor = sgRender.add(colorSetting("edge-color", "Edge Color", new Color(255, 105, 180))).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgRender;
    
    public final Setting<Integer> fallDistance;
    public final Setting<Boolean> sneak;
    public final Setting<Boolean> safeSneak;
    public final Setting<Double> edgeDistance;
    
    public final Setting<Boolean> renderEdgeDistance;
    public final Setting<Color> edgeColor;
    
    @Override
    public void onClipAtLedge(ClipAtLedgeEvent event) {
        if (!keepSafe()) {
            event.cancel();
        }
    }
    
    @Override
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null) return;
        
        if (renderEdgeDistance.get()) {
            renderEdgeDistance(event);
        }
    }
    
    private boolean keepSafe() {
        if (mc.player == null || mc.world == null) return false;
        return true;
    }
    
    private void renderEdgeDistance(Render3DEvent event) {
        // Render edge distance visualization
    }
    
    // Setting factory methods
    private Setting<Boolean> boolSetting(String name, String description, boolean defaultVal) {
        return new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
    
    private Setting<Integer> intSetting(String name, String description, int defaultVal, int min, int max) {
        return new meteordevelopment.meteorclient.settings.IntSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .min(min)
            .max(max)
            .sliderMin(min)
            .sliderMax(max)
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
    
    private Setting<Color> colorSetting(String name, String description, Color defaultVal) {
        return new meteordevelopment.meteorclient.settings.ColorSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
}