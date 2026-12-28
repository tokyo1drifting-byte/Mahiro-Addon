package com.mahiro.addon.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.player.PlayerTeam;

/**
 * Mahiro's ESP - Entity visualization module with Mahiro-inspired aesthetics.
 */
public class MahirosESP extends Module {
    
    public MahirosESP() {
        super(MahiroAddon.MAHIRO_VISUALS, "Mahiro's ESP", "Entity visualization with customizable colors and boxes.");
        
        sgGeneral = settings.createGroup("General");
        sgColors = settings.createGroup("Colors");
        sgRender = settings.createGroup("Render");
        
        players = sgGeneral.add(boolSetting("players", "Players", true)).get();
        animals = sgGeneral.add(boolSetting("animals", "Animals", false)).get();
        teammates = sgGeneral.add(boolSetting("teammates", "Teammates", false)).get();
        range = sgGeneral.add(doubleSetting("range", "Range", 100, 10, 300)).get();
        ignoreSelf = sgGeneral.add(boolSetting("ignore-self", "Ignore Self", true)).get();
        
        playersColor = sgColors.add(colorSetting("players-color", "Players Color", new Color(255, 105, 180))).get();
        teammatesColor = sgColors.add(colorSetting("teammates-color", "Teammates Color", new Color(100, 255, 180))).get();
        animalsColor = sgColors.add(colorSetting("animals-color", "Animals Color", new Color(188, 143, 255))).get();
        
        shapeMode = sgRender.add(enumSetting("shape-mode", "Shape Mode", ShapeMode.Both)).get();
        outlineWidth = sgRender.add(intSetting("outline-width", "Outline Width", 1, 0, 5)).get();
        fillOpacity = sgRender.add(doubleSetting("fill-opacity", "Fill Opacity", 0.5, 0.0, 1.0)).get();
        renderHealth = sgRender.add(boolSetting("render-health", "Render Health", false)).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgColors;
    private final SettingGroup sgRender;
    
    public final Setting<Boolean> players;
    public final Setting<Boolean> animals;
    public final Setting<Boolean> teammates;
    public final Setting<Double> range;
    public final Setting<Boolean> ignoreSelf;
    
    public final Setting<Color> playersColor;
    public final Setting<Color> teammatesColor;
    public final Setting<Color> animalsColor;
    
    public final Setting<ShapeMode> shapeMode;
    public final Setting<Integer> outlineWidth;
    public final Setting<Double> fillOpacity;
    public final Setting<Boolean> renderHealth;
    
    @Override
    public void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;
        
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
                
                renderEntity(event, player, color);
            }
            else if (animals.get()) {
                renderEntity(event, entity, animalsColor.get());
            }
        }
    }
    
    private boolean areTeammates(PlayerEntity a, PlayerEntity b) {
        PlayerTeam teamA = a.getTeam();
        PlayerTeam teamB = b.getTeam();
        
        if (teamA == null || teamB == null) return false;
        return teamA.isTeammate(teamB);
    }
    
    private Color getPlayerColor(PlayerEntity player) {
        if (TargetUtils.isBadTarget(player, range.get())) {
            return playersColor.get();
        }
        return playersColor.get();
    }
    
    private void renderEntity(Render3DEvent event, Entity entity, Color color) {
        if (entity.isRemoved() || entity.getBoundingBox() == null) return;
        
        Color fillColor = new Color(color.r, color.g, color.b, (int)(255 * fillOpacity.get()));
        
        if (shapeMode.get() == ShapeMode.Both || shapeMode.get() == ShapeMode.Frames) {
            event.renderer.box(
                entity.getBoundingBox().getMinX(),
                entity.getBoundingBox().getMinY(),
                entity.getBoundingBox().getMinZ(),
                entity.getBoundingBox().getMaxX() - entity.getBoundingBox().getMinX(),
                entity.getBoundingBox().getMaxY() - entity.getBoundingBox().getMinY(),
                entity.getBoundingBox().getMaxZ() - entity.getBoundingBox().getMinZ(),
                fillColor, color, shapeMode != ShapeMode.Both
            );
        }
    }
    
    @Override
    public String getInfoString() {
        int count = 0;
        if (mc.world != null && mc.player != null) {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity && e != mc.player && 
                    TargetUtils.isBadTarget((PlayerEntity) e, range.get())) {
                    count++;
                }
            }
        }
        return "Entities: " + count;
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
}