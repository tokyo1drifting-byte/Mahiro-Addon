package com.mahiro.addon.modules.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class MahiroParticles extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // General Settings
    private final Setting<Boolean> players = sgGeneral.add(new BoolSetting.Builder()
        .name("players")
        .description("Show particles for players.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> entities = sgGeneral.add(new BoolSetting.Builder()
        .name("entities")
        .description("Show particles for entities.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> particleCount = sgGeneral.add(new IntSetting.Builder()
        .name("particle-count")
        .description("Number of particles per entity.")
        .defaultValue(5)
        .range(1, 20)
        .sliderRange(1, 20)
        .build()
    );

    // Particle Settings
    private final Setting<ParticleType> particleType = sgGeneral.add(new EnumSetting.Builder<ParticleType>()
        .name("particle-type")
        .description("Type of particles to render.")
        .defaultValue(ParticleType.REDSTONE)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> playersColor = sgRender.add(new ColorSetting.Builder()
        .name("players-color")
        .description("Color of player particles (for REDSTONE).")
        .defaultValue(new Color(255, 105, 180, 255))
        .build()
    );

    private final Setting<SettingColor> entitiesColor = sgRender.add(new ColorSetting.Builder()
        .name("entities-color")
        .description("Color of entity particles (for REDSTONE).")
        .defaultValue(new Color(100, 255, 180, 255))
        .build()
    );

    public MahiroParticles() {
        super(MahiroAddon.VISUALS, "mahiro-particles", "Render custom particles around entities.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        for (Entity entity : mc.level.getAllEntities()) {
            if (!(entity instanceof LivingEntity)) continue;
            if (entity == mc.player) continue;

            // Check entity type filter
            if (!(entity instanceof Player) && !entities.get()) continue;
            if ((entity instanceof Player) && !players.get()) continue;

            // Render particles
            renderParticles(event, entity);
        }
    }

    private void renderParticles(Render3DEvent event, Entity entity) {
        Vec3 pos = new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight() / 2, entity.getZ());
        SettingColor color = (entity instanceof Player) ? playersColor.get() : entitiesColor.get();
        
        for (int i = 0; i < particleCount.get(); i++) {
            double xOffset = (Math.random() - 0.5) * 0.5;
            double yOffset = (Math.random() - 0.5) * 0.5;
            double zOffset = (Math.random() - 0.5) * 0.5;
            
            // Particle rendering would go here using Minecraft's particle system
        }
    }

    private enum ParticleType {
        REDSTONE,
        END_ROD,
        CLOUD,
        FLAME,
        HEART
    }
}