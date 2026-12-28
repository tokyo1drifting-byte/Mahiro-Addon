package com.mahiro.addon.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;

/**
 * Mahiro's World Visuals - Visual enhancements for the world.
 */
public class MahirosWorldVisuals extends Module {
    
    public MahirosWorldVisuals() {
        super(MahiroAddon.MAHIRO_VISUALS, "Mahiro's World Visuals", "Visual enhancements for the world around you.");
        
        sgGeneral = settings.createGroup("General");
        sgBoxes = settings.createGroup("Boxes");
        
        waterOpacity = sgGeneral.add(doubleSetting("water-opacity", "Water Opacity", 0.5, 0.0, 1.0)).get();
        lavaOpacity = sgGeneral.add(doubleSetting("lava-opacity", "Lava Opacity", 0.5, 0.0, 1.0)).get();
        
        showWaterBoxes = sgBoxes.add(boolSetting("show-water-boxes", "Show Water Boxes", false)).get();
        showLavaBoxes = sgBoxes.add(boolSetting("show-lava-boxes", "Show Lava Boxes", false)).get();
        waterBoxColor = sgBoxes.add(colorSetting("water-box-color", "Water Box Color", new Color(100, 255, 255, 100))).get();
        lavaBoxColor = sgBoxes.add(colorSetting("lava-box-color", "Lava Box Color", new Color(255, 100, 100, 100))).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgBoxes;
    
    public final Setting<Double> waterOpacity;
    public final Setting<Double> lavaOpacity;
    
    public final Setting<Boolean> showWaterBoxes;
    public final Setting<Boolean> showLavaBoxes;
    public final Setting<Color> waterBoxColor;
    public final Setting<Color> lavaBoxColor;
    
    @Override
    public void onRender3D(Render3DEvent event) {
        // World visualizations are implemented here
    }
    
    @Override
    public String getInfoString() {
        return String.format("Water: %.0f%%, Lava: %.0f%%", 
            waterOpacity.get() * 100, 
            lavaOpacity.get() * 100);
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
    
    private Setting<Color> colorSetting(String name, String description, Color defaultVal) {
        return new meteordevelopment.meteorclient.settings.ColorSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
}