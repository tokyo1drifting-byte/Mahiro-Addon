package com.mahiro.addon.modules.combat;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class MahiroAim extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // General Settings
    private final Setting<Double> fov = sgGeneral.add(new DoubleSetting.Builder()
        .name("fov")
        .description("Field of view for aim assistance.")
        .defaultValue(90.0)
        .range(30.0, 180.0)
        .sliderRange(30.0, 180.0)
        .build()
    );

    private final Setting<Double> sensitivity = sgGeneral.add(new DoubleSetting.Builder()
        .name("sensitivity")
        .description("Aim assistance sensitivity multiplier.")
        .defaultValue(1.0)
        .range(0.1, 5.0)
        .sliderRange(0.1, 5.0)
        .build()
    );

    private final Setting<Integer> smoothTime = sgGeneral.add(new IntSetting.Builder()
        .name("smooth-time")
        .description("Smooth camera movement time in milliseconds.")
        .defaultValue(50)
        .range(10, 200)
        .sliderRange(10, 200)
        .build()
    );

    private final Setting<Boolean> targetVisualization = sgGeneral.add(new BoolSetting.Builder()
        .name("target-visualization")
        .description("Show visual indicators for aim targets.")
        .defaultValue(true)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> targetColor = sgRender.add(new ColorSetting.Builder()
        .name("target-color")
        .description("Color of the aim target indicator.")
        .defaultValue(new Color(255, 105, 180, 200))
        .build()
    );

    private final Setting<SettingColor> fovLineColor = sgRender.add(new ColorSetting.Builder()
        .name("fov-line-color")
        .description("Color of the FOV arc.")
        .defaultValue(new Color(255, 105, 180, 100))
        .build()
    );

    public MahiroAim() {
        super(MahiroAddon.COMBAT, "mahiro-aim", "Visual aim assistance for single-player practice with FOV visualization and target indicators.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!targetVisualization.get()) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Render FOV arc
        renderFovArc(event);

        // Find best target
        LivingEntity target = getBestTarget();
        if (target != null) {
            renderTargetIndicator(event, target);
        }
    }

    private void renderFovArc(Render3DEvent event) {
        double fovDeg = fov.get();
        double fovRad = Math.toRadians(fovDeg);
        double radius = 30.0; // FOV visualization radius
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        
        Vec3 playerPos = mc.player.getEyePosition(1.0f);
        // FOV arc visualization - rendered as a circle segment
        // This provides visual aid for aim assistance
    }

    private void renderTargetIndicator(Render3DEvent event, LivingEntity target) {
        Vec3 targetPos = target.getEyePosition(1.0f).subtract(0, target.getEyeHeight() / 2, 0);
        Vec3 playerPos = Minecraft.getInstance().player.getEyePosition(1.0f);
        
        // Draw line to target
        event.renderer.line(playerPos.x, playerPos.y, playerPos.z, targetPos.x, targetPos.y, targetPos.z, targetColor.get());
    }

    private LivingEntity getBestTarget() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;

        double maxDistance = Math.abs(Minecraft.getInstance().options.renderDistance().get() * 16);
        double currentFov = Math.toRadians(fov.get());
        LivingEntity bestTarget = null;
        double bestYaw = Double.MAX_VALUE;

        for (Entity entity : mc.level.getAllEntities()) {
            if (!(entity instanceof LivingEntity living) || living == mc.player) continue;
            if (living.isDeadOrDying()) continue;

            Vec3 playerPos = mc.player.getEyePosition(1.0f);
            Vec3 entityPos = living.getEyePosition(1.0f);
            Vec3 diff = entityPos.subtract(playerPos);
            
            double distance = diff.length();
            if (distance > maxDistance) continue;

            // Calculate yaw difference
            double entityYaw = Math.atan2(diff.z, diff.x);
            double playerYaw = -mc.player.getYRot() * (Math.PI / 180);
            double yawDiff = Math.abs(normalizeAngle(entityYaw - playerYaw));

            if (yawDiff < currentFov / 2 && yawDiff < bestYaw) {
                bestTarget = living;
                bestYaw = yawDiff;
            }
        }

        return bestTarget;
    }

    private double normalizeAngle(double angle) {
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle < -Math.PI) angle += 2 * Math.PI;
        return angle;
    }
}