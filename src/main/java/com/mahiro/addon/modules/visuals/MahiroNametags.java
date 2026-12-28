package com.mahiro.addon.modules.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MahiroNametags extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // General Settings
    private final Setting<Boolean> players = sgGeneral.add(new BoolSetting.Builder()
        .name("players")
        .description("Show nametags for players.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> entities = sgGeneral.add(new BoolSetting.Builder()
        .name("entities")
        .description("Show nametags for entities.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> health = sgGeneral.add(new BoolSetting.Builder()
        .name("health")
        .description("Show health bar in nametags.")
        .defaultValue(true)
        .build()
    );

    // Position Settings
    private final Setting<Double> offsetY = sgGeneral.add(new DoubleSetting.Builder()
        .name("offset-y")
        .description("Y offset for nametags.")
        .defaultValue(1.5)
        .range(0.5, 5.0)
        .sliderRange(0.5, 5.0)
        .build()
    );

    private final Setting<Boolean> teamColors = sgGeneral.add(new BoolSetting.Builder()
        .name("team-colors")
        .description("Use team colors for nametags.")
        .defaultValue(true)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> playersColor = sgRender.add(new ColorSetting.Builder()
        .name("players-color")
        .description("Color of player nametags.")
        .defaultValue(new Color(255, 105, 180, 255))
        .build()
    );

    private final Setting<SettingColor> entitiesColor = sgRender.add(new ColorSetting.Builder()
        .name("entities-color")
        .description("Color of entity nametags.")
        .defaultValue(new Color(100, 255, 180, 255))
        .build()
    );

    private final Setting<Double> scale = sgRender.add(new DoubleSetting.Builder()
        .name("scale")
        .description("Scale of nametags.")
        .defaultValue(1.0)
        .range(0.5, 2.0)
        .sliderRange(0.5, 2.0)
        .build()
    );

    public MahiroNametags() {
        super(MahiroAddon.VISUALS, "mahiro-nametags", "Custom nametags with health bars and team colors.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        for (Entity entity : mc.level.getAllEntities()) {
            if (!(entity instanceof LivingEntity)) continue;
            if (entity == mc.player) continue;

            LivingEntity living = (LivingEntity) entity;
            String name = living.getName().getString();
            
            // Skip entity nametags if not enabled
            if (!(entity instanceof Player) && !entities.get()) continue;
            if ((entity instanceof Player) && !players.get()) continue;

            // Calculate position with offset
            double x = entity.getX();
            double y = entity.getY() + entity.getEyeHeight() + offsetY.get();
            double z = entity.getZ();

            // Determine color
            SettingColor color = (entity instanceof Player) ? playersColor.get() : entitiesColor.get();
            
            // Apply team colors if enabled
            if (teamColors.get() && living.getColor().isPresent() && entity instanceof Player) {
                // Team color would be applied here
            }

            // Render nametag above entity
            // In a real implementation, this would use the font renderer
        }
    }
}