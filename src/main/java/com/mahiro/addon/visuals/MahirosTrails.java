package com.mahiro.addon.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Mahiro's Trails - Visualize movement trails for entities.
 */
public class MahirosTrails extends Module {
    
    public MahirosTrails() {
        super(MahiroAddon.MAHIRO_VISUALS, "Mahiro's Trails", "Visualize movement trails for nearby entities.");
        
        sgGeneral = settings.createGroup("General");
        sgColors = settings.createGroup("Colors");
        
        players = sgGeneral.add(boolSetting("players", "Players", true)).get();
        animals = sgGeneral.add(boolSetting("animals", "Animals", false)).get();
        teammates = sgGeneral.add(boolSetting("teammates", "Teammates", false)).get();
        range = sgGeneral.add(doubleSetting("range", "Range", 100, 10, 300)).get();
        ignoreSelf = sgGeneral.add(boolSetting("ignore-self", "Ignore Self", true)).get();
        
        trailLength = sgGeneral.add(intSetting("trail-length", "Trail Length", 30, 5, 100)).get();
        trailWidth = sgGeneral.add(doubleSetting("trail-width", "Trail Width", 0.5, 0.1, 2.0)).get();
        fadeMode = sgGeneral.add(enumSetting("fade-mode", "Fade Mode", FadeMode.LINEAR)).get();
        
        playersColor = sgColors.add(colorSetting("players-color", "Players Color", new Color(255, 105, 180))).get();
        teammatesColor = sgColors.add(colorSetting("teammates-color", "Teammates Color", new Color(100, 255, 180))).get();
        animalsColor = sgColors.add(colorSetting("animals-color", "Animals Color", new Color(188, 143, 255))).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgColors;
    
    public final Setting<Boolean> players;
    public final Setting<Boolean> animals;
    public final Setting<Boolean> teammates;
    public final Setting<Double> range;
    public final Setting<Boolean> ignoreSelf;
    
    public final Setting<Integer> trailLength;
    public final Setting<Double> trailWidth;
    public final Setting<FadeMode> fadeMode;
    
    public final Setting<Color> playersColor;
    public final Setting<Color> teammatesColor;
    public final Setting<Color> animalsColor;
    
    private final List<EntityTrail> trails = new ArrayList<>();
    
    private static class EntityPosition {
        final Vec3d position;
        final long time;
        
        EntityPosition(Vec3d position, long time) {
            this.position = position;
            this.time = time;
        }
    }
    
    private static class EntityTrail {
        final Entity entity;
        final List<Vec3d> positions;
        long lastUpdate;
        
        EntityTrail(Entity entity) {
            this.entity = entity;
            this.positions = new ArrayList<>();
            this.lastUpdate = System.currentTimeMillis();
        }
    }
    
    @Override
    public void tick(TickEvent.Pre event) {
        trails.removeIf(trail -> trail.entity.isRemoved() || trail.entity.isPassenger());
        
        for (EntityTrail trail : trails) {
            if (trail.entity.isRemoved()) continue;
            
            trail.positions.add(trail.entity.getPos());
            
            while (trail.positions.size() > trailLength.get()) {
                trail.positions.remove(0);
            }
        }
    }
    
    @Override
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;
        
        if (trails.isEmpty()) return;
        
        long currentTime = System.currentTimeMillis();
        long cutoffTime = currentTime - 1000;
        
        Color color = new Color(trailColor.get().r, trailColor.get().g, trailColor.get().b, (int)(255 * trailOpacity.get()));
        
        for (EntityTrail trail : trails) {
            Vec3d previousPos = null;
            boolean firstPos = true;
            
            for (int i = trail.positions.size() - 1; i >= 0; i--) {
                Vec3d pos = trail.positions.get(i);
                
                if (previousPos != null && !firstPos) {
                    event.renderer.line(previousPos.x, previousPos.y, previousPos.z,
                        pos.x, pos.y, pos.z,
                        color);
                }
                
                previousPos = pos;
                firstPos = false;
            }
        }
    }
    
    private void updateTrails() {
        if (mc.player == null || mc.world == null) return;
        
        Vec3d playerPos = mc.player.getPos();
        
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player && ignoreSelf.get()) continue;
            if (entity.isRemoved()) continue;
            
            boolean shouldTrack = false;
            if (entity instanceof PlayerEntity && players.get()) {
                shouldTrack = true;
            } else if (!(entity instanceof PlayerEntity) && animals.get()) {
                shouldTrack = true;
            }
            
            if (shouldTrack && entity.squaredDistanceTo(playerPos) <= range.get() * range.get()) {
                if (entity instanceof PlayerEntity) {
                    if (teammates.get() && areTeammates((PlayerEntity) entity, mc.player)) {
                        shouldTrack = true;
                    }
                }
                
                if (shouldTrack) {
                    EntityTrail trail = getOrCreateTrail(entity);
                }
            }
        }
    }
    
    private EntityTrail getOrCreateTrail(Entity entity) {
        for (EntityTrail trail : trails) {
            if (trail.entity == entity) return trail;
        }
        
        EntityTrail newTrail = new EntityTrail(entity);
        trails.add(newTrail);
        return newTrail;
    }
    
    private boolean areTeammates(PlayerEntity a, PlayerEntity b) {
        net.minecraft.server.network.ServerPlayerTeam teamA = a.getTeam();
        net.minecraft.server.network.ServerPlayerTeam teamB = b.getTeam();
        
        if (teamA == null || teamB == null) return false;
        return teamA.isTeammate(teamB);
    }
    
    // Additional settings for trail visualization
    private final Setting<Boolean> showTrail = sgGeneral.add(boolSetting("show-trail", "Show Trail", true)).get();
    private final Setting<Double> trailOpacity = sgGeneral.add(doubleSetting("trail-opacity", "Trail Opacity", 0.5, 0.1, 1.0)).get();
    private final Setting<Color> trailColor = sgColors.add(colorSetting("trail-color", "Trail Color", new Color(255, 105, 180))).get();
    
    @Override
    public String getInfoString() {
        int trailCount = 0;
        for (EntityTrail trail : trails) {
            if (trail.positions.size() > 0) trailCount++;
        }
        return "Trails: " + trailCount;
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
    
    public enum FadeMode {
        NONE("None"),
        LINEAR("Linear"),
        RADIAL("Radial");
        
        private final String name;
        
        FadeMode(String name) {
            this.name = name;
        }
        
        @Override
        public String toString() {
            return name;
        }
    }
}