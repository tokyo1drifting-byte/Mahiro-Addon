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
import net.minecraft.world.phys.Vec3;

public class MahiroTracers extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // General Settings
    private final Setting<Boolean> players = sgGeneral.add(new BoolSetting.Builder()
        .name("players")
        .description("Show tracers for players.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> entities = sgGeneral.add(new BoolSetting.Builder()
        .name("entities")
        .description("Show tracers for entities.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> hostileOnly = sgGeneral.add(new BoolSetting.Builder()
        .name("hostile-only")
        .description("Only show tracers for hostile entities.")
        .defaultValue(false)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> playersColor = sgRender.add(new ColorSetting.Builder()
        .name("players-color")
        .description("Color of player tracers.")
        .defaultValue(new Color(255, 105, 180, 200))
        .build()
    );

    private final Setting<SettingColor> entitiesColor = sgRender.add(new ColorSetting.Builder()
        .name("entities-color")
        .description("Color of entity tracers.")
        .defaultValue(new Color(100, 255, 180, 200))
        .build()
    );

    private final Setting<Double> thickness = sgRender.add(new DoubleSetting.Builder()
        .name("thickness")
        .description("Thickness of tracer lines.")
        .defaultValue(1.0)
        .range(0.5, 3.0)
        .sliderRange(0.5, 3.0)
        .build()
    );

    public MahiroTracers() {
        super(MahiroAddon.VISUALS, "mahiro-tracers", "Render lines from players to entities.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        Vec3 playerPos = mc.player.getEyePosition(1.0f);

        for (Entity entity : mc.level.getAllEntities()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity)) continue;

            // Check entity type filter
            if (!(entity instanceof Player) && !entities.get()) continue;
            if ((entity instanceof Player) && !players.get()) continue;

            Vec3 entityPos = entity.getEyePosition(1.0f);
            SettingColor color = (entity instanceof Player) ? playersColor.get() : entitiesColor.get();
            
            // Calculate distance for color fade
            double distance = playerPos.distanceTo(entityPos);
            float alpha = (float) Math.max(0, 1 - distance / 50);
            color = new SettingColor(color.r, color.g, color.b, (int)(color.a * alpha));

            // Draw tracer line from player eyes to entity
            event.renderer.line(
                playerPos.x, playerPos.y, playerPos.z,
                entityPos.x, entityPos.y, entityPos.z,
                color
            );
        }
    }
}