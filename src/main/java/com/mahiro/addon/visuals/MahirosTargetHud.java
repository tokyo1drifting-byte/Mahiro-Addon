package com.mahiro.addon.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.entity.SortPriority;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Mahiro's Target HUD - Displays detailed information about the current target.
 */
public class MahirosTargetHud extends HudElement<MahirosTargetHud> {
    
    public static final HudElementInfo<MahirosTargetHud> INFO = new HudElementInfo<>(new MahirosTargetHud());
    
    private MahirosTargetHud() {}
    
    public MahirosTargetHud(HudElementInfo<MahirosTargetHud> info) {
        super(info);
    }
    
    private final SettingGroup sgGeneral = settings.createGroup("General");
    private final SettingGroup sgDisplay = settings.createGroup("Display");
    private final SettingGroup sgColors = settings.createGroup("Colors");
    
    public final Setting<Boolean> showTarget = sgGeneral.add(boolSetting("show-target", "Show Target", true)).get();
    public final Setting<Double> range = sgGeneral.add(doubleSetting("range", "Range", 100, 10, 300)).get();
    public final Setting<Boolean> showTeammates = sgGeneral.add(boolSetting("show-teammates", "Show Teammates", false)).get();
    public final Setting<Boolean> showFriendlies = sgGeneral.add(boolSetting("show-friendlies", "Show Friendlies", false)).get();
    
    public final Setting<Boolean> showHealth = sgDisplay.add(boolSetting("show-health", "Show Health", true)).get();
    public final Setting<Boolean> showArmor = sgDisplay.add(boolSetting("show-armor", "Show Armor", true)).get();
    public final Setting<Boolean> showPing = sgDisplay.add(boolSetting("show-ping", "Show Ping", false)).get();
    public final Setting<Boolean> showDistance = sgDisplay.add(boolSetting("show-distance", "Show Distance", true)).get();
    public final Setting<Boolean> showItem = sgDisplay.add(boolSetting("show-item", "Show Held Item", false)).get();
    
    public final Setting<Color> targetColor = sgColors.add(colorSetting("target-color", "Target Color", new Color(255, 105, 180))).get();
    public final Setting<Color> teammateColor = sgColors.add(colorSetting("teammate-color", "Teammate Color", new Color(100, 255, 180))).get();
    public final Setting<Color> healthColor = sgColors.add(colorSetting("health-color", "Health Color", new Color(100, 255, 100))).get();
    public final Setting<Color> lowHealthColor = sgColors.add(colorSetting("low-health-color", "Low Health Color", new Color(255, 100, 100))).get();
    
    @Override
    public void render(HudRenderer renderer) {
        PlayerEntity target = getTarget();
        if (target == null) return;
        
        StringBuilder text = new StringBuilder();
        
        text.append(target.getName().getString()).append("\n");
        
        if (showHealth.get()) {
            float health = target.getHealth();
            float maxHealth = target.getMaxHealth();
            String healthStr = String.format("HP: %.0f/%.0f", health, maxHealth);
            Color hColor = health;
            if (health / maxHealth < 0.3) {
                hColor = lowHealthColor.get();
            } else {
                hColor = healthColor.get();
            }
            text.append(healthStr).append("\n");
        }
        
        if (showArmor.get()) {
            int armor = target.getArmor();
            int totalArmor = target.getTotalArmor();
            text.append(String.format("Armor: %d/%d", armor, totalArmor)).append("\n");
        }
        
        if (showDistance.get()) {
            double distance = getDistance(target);
            text.append(String.format("Distance: %.0f", distance)).append("\n");
        }
        
        // Remove last newline
        if (text.length() > 0 && text.charAt(text.length() - 1) == '\n') {
            text.setLength(text.length() - 1);
        }
        
        drawText(renderer, text.toString());
    }
    
    private PlayerEntity getTarget() {
        if (!showTarget.get()) return null;
        
        PlayerEntity target = TargetUtils.getPlayerTarget(range.get(), SortPriority.LowestDistance);
        if (target == null) return null;
        
        if (showTeammates.get() || showFriendlies.get()) {
            if (areTeammates(target, mc.player)) {
                return target;
            }
        }
        
        return target;
    }
    
    private boolean areTeammates(PlayerEntity a, PlayerEntity b) {
        net.minecraft.server.network.ServerPlayerTeam teamA = a.getTeam();
        net.minecraft.server.network.ServerPlayerTeam teamB = b.getTeam();
        
        if (teamA == null || teamB == null) return false;
        return teamA.isTeammate(teamB);
    }
    
    private double getDistance(PlayerEntity player) {
        if (mc.player == null) return 0;
        Vec3d playerPos = mc.player.getPos();
        Vec3d targetPos = player.getPos();
        return playerPos.distanceTo(targetPos);
    }
    
    private void drawText(HudRenderer renderer, String text) {
        renderer.text(text, x, y, targetColor.get(), false);
    }
    
    @Override
    public String getInfoString() {
        PlayerEntity target = getTarget();
        if (target == null) return "No Target";
        return target.getName().getString();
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