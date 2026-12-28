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

import java.util.*;

public class MahiroTrails extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // General Settings
    private final Setting<Boolean> players = sgGeneral.add(new BoolSetting.Builder()
        .name("players")
        .description("Show trails for players.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> entities = sgGeneral.add(new BoolSetting.Builder()
        .name("entities")
        .description("Show trails for entities.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> trailLength = sgGeneral.add(new IntSetting.Builder()
        .name("trail-length")
        .description("Number of positions in the trail.")
        .defaultValue(30)
        .range(5, 100)
        .sliderRange(5, 100)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> playersColor = sgRender.add(new ColorSetting.Builder()
        .name("players-color")
        .description("Color of player trails.")
        .defaultValue(new Color(255, 105, 180, 150))
        .build()
    );

    private final Setting<SettingColor> entitiesColor = sgRender.add(new ColorSetting.Builder()
        .name("entities-color")
        .description("Color of entity trails.")
        .defaultValue(new Color(100, 255, 180, 150))
        .build()
    );

    private final Setting<Double> thickness = sgRender.add(new DoubleSetting.Builder()
        .name("thickness")
        .description("Thickness of trail lines.")
        .defaultValue(2.0)
        .range(0.5, 5.0)
        .sliderRange(0.5, 5.0)
        .build()
    );

    // Internal State
    private final Map<Integer, Deque<Vec3>> trails = new HashMap<>();

    public MahiroTrails() {
        super(MahiroAddon.VISUALS, "mahiro-trails", "Render movement trails for entities.");
    }

    @Override
    public void onDeactivate() {
        trails.clear();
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

            // Add current position to trail
            int entityId = entity.getId();
            Vec3 pos = new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight() / 2, entity.getZ());
            
            trails.computeIfAbsent(entityId, id -> new ArrayDeque<>()).addFirst(pos);

            // Limit trail size
            Deque<Vec3> entityTrail = trails.get(entityId);
            while (entityTrail.size() > trailLength.get()) {
                entityTrail.removeLast();
            }

            // Render trail
            renderTrail(event, entityTrail, entity instanceof Player ? playersColor.get() : entitiesColor.get());
        }
    }

    private void renderTrail(Render3DEvent event, Deque<Vec3> trail, SettingColor color) {
        if (trail.size() < 2) return;

        Iterator<Vec3> iterator = trail.iterator();
        Vec3 prev = iterator.next();

        while (iterator.hasNext()) {
            Vec3 next = iterator.next();
            event.renderer.line(prev.x, prev.y, prev.z, next.x, next.y, next.z, color);
            prev = next;
        }
    }
}