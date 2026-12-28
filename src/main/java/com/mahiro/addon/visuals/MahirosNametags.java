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
 * Mahiro's Nametags - Display entity names with custom styling.
 */
public class MahirosNametags extends Module {
    
    public MahirosNametags() {
        super(MahiroAddon.MAHIRO_VISUALS, "Mahiro's Nametags", "Display entity names above heads with custom styling.");
        
        sgGeneral = settings.createGroup("General");
        sgColors = settings.createGroup("Colors");
        sgRender = settings.createGroup("Render");
        
        players = sgGeneral.add(boolSetting("players", "Players", true)).get();
        animals = sgGeneral.add(boolSetting("animals", "Animals", false)).get();
        teammates = sgGeneral.add(boolSetting("teammates", "Teammates", false)).get();
        range = sgGeneral.add(doubleSetting("range", "Range", 100, 10, 300)).get();
        ignoreSelf = sgGeneral.add(boolSetting("ignore-self", "Ignore Self", true)).get();
        showHealth = sgGeneral.add(boolSetting("show-health", "Show Health", true)).get();
        showPing = sgGeneral.add(boolSetting("show-ping", "Show Ping", false)).get();
        
        playersColor = sgColors.add(colorSetting("players-color", "Players Color", new Color(255, 105, 180))).get();
        teammatesColor = sgColors.add(colorSetting("teammates-color", "Teammates Color", new Color(100, 255, 180))).get();
        healthColor = sgColors.add(colorSetting("health-color", "Health Color", new Color(100, 255, 100))).get();
        lowHealthColor = sgColors.add(colorSetting("low-health-color", "Low Health Color", new Color(255, 100, 100))).get();
        
        background = sgRender.add(boolSetting("background", "Background", true)).get();
        backgroundColor = sgRender.add(colorSetting("background-color", "Background Color", new Color(0, 0, 0, 150))).get();
        scale = sgRender.add(doubleSetting("scale", "Scale", 1.0, 0.5, 2.0)).get();
        offset = sgRender.add(doubleSetting("offset", "Offset", 0.5, 0.0, 2.0)).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgColors;
    private final SettingGroup sgRender;
    
    public final Setting<Boolean> players;
    public final Setting<Boolean> animals;
    public final Setting<Boolean> teammates;
    public final Setting<Double> range;
    public final Setting<Boolean> ignoreSelf;
    public final Setting<Boolean> showHealth;
    public final Setting<Boolean> showPing;
    
    public final Setting<Color> playersColor;
    public final Setting<Color> teammatesColor;
    public final Setting<Color> healthColor;
    public final Setting<Color> lowHealthColor;
    
    public final Setting<Boolean> background;
    public final Setting<Color> backgroundColor;
    public final Setting<Double> scale;
    public final Setting<Double> offset;
    
    @Override
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;
        
        Vec3d playerPos = mc.player.getPos();
        
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player && ignoreSelf.get()) continue;
            if (entity.isRemoved()) continue;
            
            if (entity.squaredDistanceTo(playerPos) > range.get() * range.get()) continue;
            
            if (entity instanceof PlayerEntity) {
                if (!players.get()) continue;
                
                PlayerEntity player = (PlayerEntity) entity;
                Color color = getPlayerColor(player);
                
                if (teammates.get() && areTeammates(player, mc.player)) {
                    color = teammatesColor.get();
                }
                
                renderNametag(event, player, color);
            }
            else if (animals.get()) {
                renderNametag(event, entity, animalsColor.get(), entity.getName().getString());
            }
        }
    }
    
    private void renderNametag(Render3DEvent event, PlayerEntity player, Color color) {
        String name = player.getName().getString();
        
        if (showHealth.get()) {
            float health = player.getHealth();
            float maxHealth = player.getMaxHealth();
            name += String.format(" [%.1f/%.1f]", health, maxHealth);
        }
        
        Vec3d pos = player.getPos().add(0, offset.get(), 0);
    }
    
    private void renderNametag(Render3DEvent event, Entity entity, Color color, String customName) {
        Vec3d pos = entity.getPos().add(0, offset.get(), 0);
    }
    
    private Color getPlayerColor(PlayerEntity player) {
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();
        
        if (showHealth.get() && health / maxHealth < 0.3) {
            return lowHealthColor.get();
        }
        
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
                    e.squaredDistanceTo(playerPos) <= range.get() * range.get()) {
                    count++;
                }
            }
        }
        return "Nametags: " + count;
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