package com.mahiro.addon.modules.combat;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.player.AttackEntityEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public class MahiroAttack extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgRender = this.settings.createGroup("Render");

    // CPS Settings
    private final Setting<Boolean> cpsDisplay = sgGeneral.add(new BoolSetting.Builder()
        .name("cps-display")
        .description("Display clicks per second.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> maxCps = sgGeneral.add(new IntSetting.Builder()
        .name("max-cps")
        .description("Maximum allowed CPS before warning.")
        .defaultValue(20)
        .range(10, 30)
        .sliderRange(10, 30)
        .build()
    );

    private final Setting<Boolean> cpsWarning = sgGeneral.add(new BoolSetting.Builder()
        .name("cps-warning")
        .description("Show warning when CPS exceeds maximum.")
        .defaultValue(true)
        .build()
    );

    // Cooldown Settings
    private final Setting<Boolean> cooldownViz = sgGeneral.add(new BoolSetting.Builder()
        .name("cooldown-viz")
        .description("Visualize attack cooldown.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> cooldownWidth = sgGeneral.add(new DoubleSetting.Builder()
        .name("cooldown-width")
        .description("Width of cooldown bar.")
        .defaultValue(100.0)
        .range(50.0, 300.0)
        .sliderRange(50.0, 300.0)
        .build()
    );

    // Target Settings
    private final Setting<Boolean> targetInfo = sgGeneral.add(new BoolSetting.Builder()
        .name("target-info")
        .description("Display target information.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> attackIndicator = sgGeneral.add(new BoolSetting.Builder()
        .name("attack-indicator")
        .description("Show attack indicator when hitting target.")
        .defaultValue(true)
        .build()
    );

    // Render Settings
    private final Setting<SettingColor> cpsColor = sgRender.add(new ColorSetting.Builder()
        .name("cps-color")
        .description("Color of CPS display.")
        .defaultValue(new Color(255, 105, 180, 255))
        .build()
    );

    private final Setting<SettingColor> warningColor = sgRender.add(new ColorSetting.Builder()
        .name("warning-color")
        .description("Color of CPS warning.")
        .defaultValue(new Color(255, 50, 50, 255))
        .build()
    );

    private final Setting<SettingColor> cooldownColor = sgRender.add(new ColorSetting.Builder()
        .name("cooldown-color")
        .description("Color of cooldown bar.")
        .defaultValue(new Color(100, 255, 180, 200))
        .build()
    );

    private final Setting<SettingColor> targetInfoColor = sgRender.add(new ColorSetting.Builder()
        .name("target-info-color")
        .description("Color of target information.")
        .defaultValue(new Color(255, 105, 180, 200))
        .build()
    );

    // Internal State
    private int attackCount = 0;
    private int lastAttackTime = 0;
    private LivingEntity currentTarget = null;

    public MahiroAttack() {
        super(MahiroAddon.COMBAT, "mahiro-attack", "Attack timing indicators, CPS display, and target information.");
    }

    @Override
    public void onActivate() {
        attackCount = 0;
        lastAttackTime = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        // Reset CPS counter every second
        if (Utils.timestamp() - lastAttackTime > 1000) {
            attackCount = 0;
        }
    }

    @EventHandler
    private void onAttack(AttackEntityEvent event) {
        attackCount++;
        lastAttackTime = Utils.timestamp();
        currentTarget = event.entity instanceof LivingEntity ? (LivingEntity) event.entity : null;
        
        if (attackIndicator.get()) {
            info("Attacked <yellow>%s<reset>", currentTarget != null ? currentTarget.getName().getString() : "unknown");
        }
    }

    @Override
    public String getInfoString() {
        return String.format("CPS: %d", attackCount);
    }

    // Accessors for HUD rendering
    public int getAttackCount() {
        return attackCount;
    }

    public LivingEntity getCurrentTarget() {
        return currentTarget;
    }
}