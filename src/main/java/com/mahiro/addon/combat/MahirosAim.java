package com.mahiro.addon.combat;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.entity.SortPriority;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Mahiro's Aim - Configurable visual aim assistance for single-player practice.
 */
public class MahirosAim extends Module {
    
    public MahirosAim() {
        super(MahiroAddon.MAHIRO_COMBAT, "Mahiro's Aim", "Visual aim assistance for practice and training. Helps visualize targeting.");
        
        sgGeneral = settings.createGroup("General");
        sgVisual = settings.createGroup("Visual");
        
        // General settings
        fov = sgGeneral.add(doubleSetting("fov", "Field of View", 90.0, 1.0, 180.0)).get();
        smoothAim = sgGeneral.add(boolSetting("smooth-aim", "Smooth Aim", true)).get();
        smoothSpeed = sgGeneral.add(doubleSetting("smooth-speed", "Smooth Speed", 5.0, 0.1, 20.0)).get();
        targetRange = sgGeneral.add(doubleSetting("target-range", "Target Range", 100.0, 10.0, 300.0)).get();
        
        // Visual settings
        showTargetBox = sgVisual.add(boolSetting("show-target-box", "Show Target Box", true)).get();
        showTrajectory = sgVisual.add(boolSetting("show-trajectory", "Show Trajectory", false)).get();
        predictionMode = sgVisual.add(enumSetting("prediction-mode", "Prediction Mode", PredictionMode.NONE)).get();
        lineColor = sgVisual.add(colorSetting("line-color", "Line Color", new Color(255, 105, 180, 150))).get();
        boxColor = sgVisual.add(colorSetting("box-color", "Box Color", new Color(255, 182, 193, 100))).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgVisual;
    
    // General settings
    public final Setting<Double> fov;
    public final Setting<Boolean> smoothAim;
    public final Setting<Double> smoothSpeed;
    public final Setting<Double> targetRange;
    
    // Visual settings
    public final Setting<Boolean> showTargetBox;
    public final Setting<Boolean> showTrajectory;
    public final Setting<PredictionMode> predictionMode;
    public final Setting<Color> lineColor;
    public final Setting<Color> boxColor;
    
    private PlayerEntity target;
    
    @Override
    public void onActivate() {
        target = null;
    }
    
    @Override
    public void onDeactivate() {
        target = null;
    }
    
    @Override
    public void tick(TickEvent.Pre event) {
        target = getTarget();
    }
    
    @Override
    public void onRender3D(Render3DEvent event) {
        if (target == null) return;
        
        if (showTargetBox.get()) {
            renderTargetBox(event);
        }
        
        if (showTrajectory.get()) {
            renderTrajectory(event);
        }
    }
    
    private PlayerEntity getTarget() {
        Entity result = TargetUtils.getPlayerTarget(fov.get(), SortPriority.LowestDistance);
        if (result instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) result;
            if (!TargetUtils.isBadTarget(player, targetRange.get())) return null;
            return player;
        }
        return null;
    }
    
    private void renderTargetBox(Render3DEvent event) {
        if (target == null || target.isRemoved()) return;
        
        event.renderer.box(
            target.getBoundingBox().getMinX(),
            target.getBoundingBox().getMinY(),
            target.getBoundingBox().getMinZ(),
            target.getBoundingBox().getMaxX() - target.getBoundingBox().getMinX(),
            target.getBoundingBox().getMaxY() - target.getBoundingBox().getMinY(),
            target.getBoundingBox().getMaxZ() - target.getBoundingBox().getMinZ(),
            boxColor.get(), boxColor.get(), true
        );
    }
    
    private void renderTrajectory(Render3DEvent event) {
        if (target == null || mc.player == null) return;
        
        Vec3d playerPos = mc.player.getPos();
        Vec3d targetPos = target.getPos();
        
        event.renderer.line(
            playerPos.x, playerPos.y, playerPos.z,
            targetPos.x, targetPos.y, targetPos.z,
            lineColor.get()
        );
    }
    
    @Override
    public String getInfoString() {
        if (target != null) {
            return "Target: " + target.getName().getString();
        }
        return "No Target";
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
    
    public enum PredictionMode {
        NONE("None"),
        INTERPOLATION("Interpolation"),
        VEC("Velocities");
        
        private final String name;
        
        PredictionMode(String name) {
            this.name = name;
        }
        
        @Override
        public String toString() {
            return name;
        }
    }
}