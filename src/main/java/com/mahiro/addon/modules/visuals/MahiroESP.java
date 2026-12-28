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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MahiroESP extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgPlayers = this.settings.createGroup("Players");
    private final SettingGroup sgOther = this.settings.createGroup("Other Entities");
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // General Settings
    private final Setting<Boolean> enabled = sgGeneral.add(new BoolSetting.Builder()
        .name("enabled")
        .description("Enable ESP rendering.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> friendsOnly = sgGeneral.add(new BoolSetting.Builder()
        .name("friends-only")
        .description("Only show ESP for friends.")
        .defaultValue(false)
        .build()
    );

    // Player ESP Settings
    private final Setting<Boolean> players = sgPlayers.add(new BoolSetting.Builder()
        .name("players")
        .description("Show ESP for players.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> names = sgPlayers.add(new BoolSetting.Builder()
        .name("names")
        .description("Show player names above ESP boxes.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> healthBar = sgPlayers.add(new BoolSetting.Builder()
        .name("health-bar")
        .description("Show health bar for players.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> armor = sgPlayers.add(new BoolSetting.Builder()
        .name("armor")
        .description("Show armor icons for players.")
        .defaultValue(false)
        .build()
    );

    // Other Entity Settings
    private final Setting<Boolean> otherEntities = sgOther.add(new BoolSetting.Builder()
        .name("other-entities")
        .description("Show ESP for other entities.")
        .defaultValue(false)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> playersColor = sgRender.add(new ColorSetting.Builder()
        .name("players-color")
        .description("Color of player ESP boxes.")
        .defaultValue(new Color(255, 105, 180, 150))
        .build()
    );

    private final Setting<SettingColor> playersLineColor = sgRender.add(new ColorSetting.Builder()
        .name("players-line-color")
        .description("Color of player ESP box lines.")
        .defaultValue(new Color(255, 105, 180, 200))
        .build()
    );

    private final Setting<Double> boxAlpha = sgRender.add(new DoubleSetting.Builder()
        .name("box-alpha")
        .description("Transparency of ESP boxes.")
        .defaultValue(0.15)
        .range(0.0, 1.0)
        .sliderRange(0.0, 1.0)
        .build()
    );

    private final Setting<Double> scale = sgRender.add(new DoubleSetting.Builder()
        .name("scale")
        .description("Scale of ESP boxes.")
        .defaultValue(1.0)
        .range(0.5, 2.0)
        .sliderRange(0.5, 2.0)
        .build()
    );

    public MahiroESP() {
        super(MahiroAddon.VISUALS, "mahiro-esp", "Entity ESP with entity boxes, names, and health bars.");
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!enabled.get()) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        for (Entity entity : mc.level.getAllEntities()) {
            if (entity instanceof Player) {
                if (players.get()) {
                    renderPlayerESP(event, (Player) entity);
                }
            } else {
                if (otherEntities.get()) {
                    renderEntityESP(event, entity);
                }
            }
        }
    }

    private void renderPlayerESP(Render3DEvent event, Player player) {
        if (player == Minecraft.getInstance().player) return;

        // Render health and armor if enabled
        if (healthBar.get() || armor.get()) {
            // Health bar rendering would go here
        }

        // Render the entity box
        renderEntityBox(event, player, playersColor.get(), playersLineColor.get());
    }

    private void renderEntityESP(Render3DEvent event, Entity entity) {
        // Render the entity box
        renderEntityBox(event, entity, playersColor.get(), playersLineColor.get());
    }

    private void renderEntityBox(Render3DEvent event, Entity entity, SettingColor color, SettingColor lineColor) {
        double minY = entity.getBbMinY();
        double maxY = entity.getBbMaxY();
        double size = (maxY - minY) * scale.get();
        
        // Draw box around entity
        event.renderer.box(
            entity.getX() - size / 2,
            minY,
            entity.getZ() - size / 2,
            entity.getX() + size / 2,
            maxY,
            entity.getZ() + size / 2,
            color,
            lineColor,
            ShapeMode.Both,
            0
        );
    }
}