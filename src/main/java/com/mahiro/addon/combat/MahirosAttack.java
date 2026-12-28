package com.mahiro.addon.combat;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.entity.SortPriority;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.entity.player.PlayerEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Mahiro's Attack - Configurable attack timing indicators.
 * Shows CPS, attack cooldown visualization, and target information.
 */
public class MahirosAttack extends Module {
    
    public MahirosAttack() {
        super(MahiroAddon.MAHIRO_COMBAT, "Mahiro's Attack", "Attack timing indicators, CPS display, and cooldown visualization.");
        
        sgGeneral = settings.createGroup("General");
        sgVisual = settings.createGroup("Visual");
        
        // General settings
        attackSpeed = sgGeneral.add(intSetting("attack-speed", "Attack Speed", 20, 1, 20)).get();
        
        // Visual settings
        showCps = sgVisual.add(boolSetting("show-cps", "Show CPS", true)).get();
        showCooldown = sgVisual.add(boolSetting("show-cooldown", "Show Cooldown", true)).get();
        cpsColor = sgVisual.add(colorSetting("cps-color", "CPS Color", new Color(255, 105, 180))).get();
        cooldownColor = sgVisual.add(colorSetting("cooldown-color", "Cooldown Color", new Color(100, 255, 180))).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgVisual;
    
    private final Setting<Integer> attackSpeed;
    private final Setting<Boolean> showCps;
    private final Setting<Boolean> showCooldown;
    private final Setting<Color> cpsColor;
    private final Setting<Color> cooldownColor;
    
    private final List<Long> attackTimes = new ArrayList<>();
    private final int maxHistory = 20;
    private PlayerEntity target;
    
    @Override
    public void tick(TickEvent.Pre event) {
        if (mc.player != null) {
            long currentTime = System.currentTimeMillis();
            attackTimes.add(currentTime);
            
            // Keep only last 20 attack times
            while (attackTimes.size() > maxHistory) {
                attackTimes.remove(0);
            }
            
            target = TargetUtils.getPlayerTarget(100.0, SortPriority.LowestDistance);
        }
    }
    
    @Override
    public String getInfoString() {
        return String.format("CPS: %.1f", getCps());
    }
    
    private float getCps() {
        if (attackTimes.isEmpty()) return 0;
        
        long currentTime = System.currentTimeMillis();
        long oneSecondAgo = currentTime - 1000;
        
        int recentAttacks = 0;
        for (Long time : attackTimes) {
            if (time > oneSecondAgo) {
                recentAttacks++;
            }
        }
        
        return recentAttacks / 1.0f;
    }
    
    public PlayerEntity getTargetEntity() {
        return target;
    }
    
    public float getCooldownPercentage() {
        if (mc.player == null) return 0;
        
        int attackCooldown = attackSpeed.get();
        int currentCooldown = mc.player.getItemInUseTime();
        
        return Math.max(0, 1 - (float) currentCooldown / attackCooldown);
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
    
    private Setting<Color> colorSetting(String name, String description, Color defaultVal) {
        return new meteordevelopment.meteorclient.settings.ColorSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
}