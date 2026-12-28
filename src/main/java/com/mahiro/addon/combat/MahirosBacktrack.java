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

import java.util.ArrayList;
import java.util.List;

/**
 * Mahiro's Backtrack - Historical target-position visualization.
 * Shows target movement trails for predicting enemy positions.
 */
public class MahirosBacktrack extends Module {
    
    public MahirosBacktrack() {
        super(MahiroAddon.MAHIRO_COMBAT, "Mahiro's Backtrack", "Historical target-position visualization. Shows enemy movement trails.");
        
        sgGeneral = settings.createGroup("General");
        sgVisual = settings.createGroup("Visual");
        
        // General settings
        historyLength = sgGeneral.add(intSetting("history-length", "History Length", 20, 5, 100)).get();
        maxEntities = sgGeneral.add(intSetting("max-entities", "Max Entities Tracked", 5, 1, 10)).get();
        
        // Visual settings
        showTrail = sgVisual.add(boolSetting("show-trail", "Show Trail", true)).get();
        trailOpacity = sgVisual.add(doubleSetting("trail-opacity", "Trail Opacity", 0.5, 0.1, 1.0)).get();
        trailColor = sgVisual.add(colorSetting("trail-color", "Trail Color", new Color(255, 105, 180))).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgVisual;
    
    private final Setting<Integer> historyLength;
    private final Setting<Integer> maxEntities;
    
    private final Setting<Boolean> showTrail;
    private final Setting<Double> trailOpacity;
    private final Setting<Color> trailColor;
    
    private final List<EntityPosition> positionHistory = new ArrayList<>();
    private final List<PlayerEntity> trackedEntities = new ArrayList<>();
    
    private static class EntityPosition {
        final Vec3d position;
        final long time;
        
        EntityPosition(Vec3d position, long time) {
            this.position = position;
            this.time = time;
        }
    }
    
    @Override
    public void tick(TickEvent.Pre event) {
        if (mc.player == null) return;
        
        long currentTime = System.currentTimeMillis();
        
        // Clear old entities
        trackedEntities.removeIf(e -> e.isRemoved());
        
        // Find nearby players to track
        Vec3d playerPos = mc.player.getPos();
        double range = 100.0;
        
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof PlayerEntity)) continue;
            if (entity == mc.player) continue;
            if (entity.isRemoved()) continue;
            if (!TargetUtils.isBadTarget((PlayerEntity) entity, range)) continue;
            
            if (trackedEntities.size() >= maxEntities.get()) break;
            trackedEntities.add((PlayerEntity) entity);
        }
        
        // Record positions
        for (PlayerEntity entity : trackedEntities) {
            positionHistory.add(new EntityPosition(entity.getPos(), currentTime));
        }
        
        // Limit history size
        while (positionHistory.size() > historyLength.get() * maxEntities.get()) {
            positionHistory.remove(0);
        }
    }
    
    @Override
    public void onRender3D(Render3DEvent event) {
        if (!showTrail.get() || positionHistory.isEmpty()) return;
        
        long currentTime = System.currentTimeMillis();
        long cutoffTime = currentTime - 1000;
        
        Color color = new Color(trailColor.get().r, trailColor.get().g, trailColor.get().b, (int)(255 * trailOpacity.get()));
        
        Vec3d previousPos = null;
        boolean firstPos = true;
        
        for (int i = positionHistory.size() - 1; i >= 0; i--) {
            EntityPosition ep = positionHistory.get(i);
            
            if (ep.time < cutoffTime) continue;
            
            Vec3d pos = ep.position;
            
            if (previousPos != null && !firstPos) {
                event.renderer.line(previousPos.x, previousPos.y, previousPos.z,
                    pos.x, pos.y, pos.z,
                    color);
            }
            
            previousPos = pos;
            firstPos = false;
        }
    }
    
    @Override
    public String getInfoString() {
        if (positionHistory.isEmpty()) return "No History";
        return "Positions: " + positionHistory.size();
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