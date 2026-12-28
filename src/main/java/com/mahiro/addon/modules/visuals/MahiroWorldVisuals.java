package com.mahiro.addon.modules.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class MahiroWorldVisuals extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgBlockOutline = this.settings.createGroup("Block Outline");
    private final SettingGroup sgPlayerBounds = this.settings.createGroup("Player Bounds");
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // Block Outline Settings
    private final Setting<Boolean> blockOutline = sgBlockOutline.add(new BoolSetting.Builder()
        .name("block-outline")
        .description("Show outline of blocks being looked at.")
        .defaultValue(false)
        .build()
    );

    private final Setting<SettingColor> blockOutlineColor = sgBlockOutline.add(new ColorSetting.Builder()
        .name("block-outline-color")
        .description("Color of block outline.")
        .defaultValue(new Color(255, 105, 180, 200))
        .build()
    );

    // Player Bounds Settings
    private final Setting<Boolean> playerBounds = sgPlayerBounds.add(new BoolSetting.Builder()
        .name("player-bounds")
        .description("Show player bounding boxes.")
        .defaultValue(false)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> boundsColor = sgRender.add(new ColorSetting.Builder()
        .name("bounds-color")
        .description("Color of bounding box outlines.")
        .defaultValue(new Color(255, 105, 180, 150))
        .build()
    );

    private final Setting<Double> boxAlpha = sgRender.add(new DoubleSetting.Builder()
        .name("box-alpha")
        .description("Transparency of boxes.")
        .defaultValue(0.1)
        .range(0.0, 1.0)
        .sliderRange(0.0, 1.0)
        .build()
    );

    public MahiroWorldVisuals() {
        super(MahiroAddon.VISUALS, "mahiro-world-visuals", "World visualizations including block outlines and bounding boxes.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!blockOutline.get() && !playerBounds.get()) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        // Render block outline
        if (blockOutline.get()) {
            renderBlockOutline(event);
        }

        // Render player bounds
        if (playerBounds.get()) {
            renderPlayerBounds(event);
        }
    }

    private void renderBlockOutline(Render3DEvent event) {
        Minecraft mc = Minecraft.getInstance();
        
        if (mc.crosshairPullsentities()) {
            if (mc.hitResult != null) {
                // Render outline of block being looked at
                // This would use the block's bounding box
            }
        }
    }

    private void renderPlayerBounds(Render3DEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Render player bounding box
        event.renderer.box(
            mc.player.getBoundingBox(),
            boundsColor.get(),
            boundsColor.get(),
            ShapeMode.Line,
            0
        );
    }
}