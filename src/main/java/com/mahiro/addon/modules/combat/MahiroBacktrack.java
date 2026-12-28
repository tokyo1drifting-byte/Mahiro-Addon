package com.mahiro.addon.modules.combat;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class MahiroBacktrack extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // Backtrack Settings
    private final Setting<Integer> historyLimit = sgGeneral.add(new IntSetting.Builder()
        .name("history-limit")
        .description("Maximum number of position history entries per entity.")
        .defaultValue(20)
        .range(5, 100)
        .sliderRange(5, 100)
        .build()
    );

    private final Setting<Double> interpolation = sgGeneral.add(new DoubleSetting.Builder()
        .name("interpolation")
        .description("Smoothing for position interpolation.")
        .defaultValue(0.1)
        .range(0.0, 1.0)
        .sliderRange(0.0, 1.0)
        .build()
    );

    private final Setting<Boolean> movementTrails = sgGeneral.add(new BoolSetting.Builder()
        .name("movement-trails")
        .description("Show movement trails for tracked entities.")
        .defaultValue(true)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> trailColor = sgRender.add(new ColorSetting.Builder()
        .name("trail-color")
        .description("Color of the trail lines.")
        .defaultValue(new Color(255, 105, 180, 100))
        .build()
    );

    private final Setting<SettingColor> positionColor = sgRender.add(new ColorSetting.Builder()
        .name("position-color")
        .description("Color of historical position markers.")
        .defaultValue(new Color(255, 180, 200, 150))
        .build()
    );

    private final Setting<Double> pointSize = sgRender.add(new DoubleSetting.Builder()
        .name("point-size")
        .description("Size of historical position markers.")
        .defaultValue(3.0)
        .range(1.0, 10.0)
        .sliderRange(1.0, 10.0)
        .build()
    );

    // Internal State
    private final Map<Integer, EntityHistory> entityHistories = new HashMap<>();

    public MahiroBacktrack() {
        super(MahiroAddon.COMBAT, "mahiro-backtrack", "Historical target-position visualization with movement trails. No packet manipulation or artificial lag.");
    }

    @Override
    public void onDeactivate() {
        entityHistories.clear();
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        for (Entity entity : mc.level.getAllEntities()) {
            if (!(entity instanceof LivingEntity)) continue;
            if (entity == mc.player) continue;
            if (entity.isDeadOrDying()) continue;

            EntityHistory history = entityHistories.computeIfAbsent(entity.getId(), id -> new EntityHistory(historyLimit.get()));
            history.addPosition(entity);

            // Render trail
            if (movementTrails.get() && history.size() > 1) {
                renderTrail(event, history);
            }
            
            // Render position markers
            renderPositionMarkers(event, history);
        }
    }

    private void renderTrail(Render3DEvent event, EntityHistory history) {
        List<Vec3> positions = history.getPositions();
        if (positions.size() < 2) return;

        Vec3 prev = null;
        for (Vec3 pos : positions) {
            if (prev != null) {
                event.renderer.line(prev.x, prev.y, prev.z, pos.x, pos.y, pos.z, trailColor.get());
            }
            prev = pos;
        }
    }

    private void renderPositionMarkers(Render3DEvent event, EntityHistory history) {
        List<Vec3> positions = history.getPositions();
        double size = pointSize.get();

        for (Vec3 pos : positions) {
            event.renderer.box(
                pos.x - size, pos.y - size, pos.z - size,
                pos.x + size, pos.y + size, pos.z + size,
                positionColor.get(), positionColor.get(),
                ShapeMode.Both, 0
            );
        }
    }

    private static class EntityHistory {
        private final Deque<Vec3> positions;
        private final int limit;

        public EntityHistory(int limit) {
            this.limit = limit;
            this.positions = new ArrayDeque<>(limit);
        }

        public void addPosition(Entity entity) {
            Vec3 pos = new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight() / 2, entity.getZ());
            positions.addFirst(pos);
            
            while (positions.size() > limit) {
                positions.removeLast();
            }
        }

        public List<Vec3> getPositions() {
            return new ArrayList<>(positions);
        }

        public int size() {
            return positions.size();
        }
    }
}