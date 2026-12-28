package com.mahiro.addon.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Mahiro's Tracers - Draw lines from player to entities.
 */
public class MahirosTracers extends Module {
    
    public MahirosTracers() {
        super(MahiroAddon.MAHIRO_VISUALS, "Mahiro's Tracers", "Draw lines from player to nearby entities.");
        
        sgGeneral = settings.createGroup("General");
        sgColors = settings.createGroup("Colors");
        
        players = sgGeneral.add(boolSetting("players", "Players", true)).get();
        animals = sgGeneral.add(boolSetting("animals", "Animals", false)).get();
        teammates = sgGeneral.add(boolSetting("teammates", "Teammates", false)).get();
        range = sgGeneral.add(doubleSetting("range", "Range", 100, 10, 300)).get();
        ignoreSelf = sgGeneral.add(boolSetting("ignore-self", "Ignore Self", true)).get();
        distanceFade = sgGeneral.add(boolSetting("distance-fade", "Distance Fade", true)).get();
        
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
    public final Setting<Boolean> distanceFade;
    
    public final Setting<Color> playersColor;
    public final Setting<Color> teammatesColor;
    public final Setting<Color> animalsColor;
    
    @Override
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;
        
        Vec3d playerPos = mc.player.getPos();
        
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player && ignoreSelf.get()) continue;
            if (entity.isRemoved()) continue;
            
            if (entity instanceof PlayerEntity) {
                if (!players.get()) continue;
                
                PlayerEntity player = (PlayerEntity) entity;
                Color color = getPlayerColor(player);
                
                if (teammates.get() && areTeammates(player, mc.player)) {
                    color = teammatesColor.get();
                }
                
                renderTracer(event, playerPos, player.getPos(), color, player);
            }
            else if (animals.get()) {
                renderTracer(event, playerPos, entity.getPos(), animalsColor.get(), entity);
            }
        }
    }
    
    private void renderTracer(Render3DEvent event, Vec3d start, Vec3d end, Color color, Entity entity) {
        double distance = start.distanceTo(end);
        
        if (distance > range.get()) return;
        
        Color finalColor = color;
        if (distanceFade.get()) {
            float alpha = (float) Math.max(0, 1 - distance / range.get());
            finalColor = new Color(color.r, color.g, color.b, (int)(color.a * alpha));
        }
        
        event.renderer.line(start.x, start.y, start.z, end.x, end.y, end.z, finalColor);
    }
    
    private Color getPlayerColor(PlayerEntity player) {
        if (TargetUtils.isBadTarget(player, range.get())) {
            return playersColor.get();
        }
        return playersColor.get();
    }
    
    private boolean areTeammates(PlayerEntity a, PlayerEntity b) {
        net.minecraft.server.network.ServerPlayerTeam teamA = a.getTeam();
        net.minecraft.server.network.ServerPlayerTeam teamB = b.getTeam();
        
        if (teamA == null || teamB == null) return false;
        return teamA.isTeammate(teamB);
    }
    
    @Override
    public String getInfoString() {
        int count = 0;
        if (mc.world != null && mc.player != null) {
            Vec3d playerPos = mc.player.getPos();
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity && e != mc.player && 
                    e.squaredDistanceTo(playerPos) <= range.get() * range.get() &&
                    TargetUtils.isBadTarget((PlayerEntity) e, range.get())) {
                    count++;
                }
            }
        }
        return "Tracers: " + count;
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