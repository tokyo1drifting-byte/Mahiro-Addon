package com.mahiro.addon;

import com.mahiro.addon.commands.MahiroCommand;
import com.mahiro.addon.hud.MahiroHud;
import com.mahiro.addon.modules.combat.MahiroAim;
import com.mahiro.addon.modules.combat.MahiroAttack;
import com.mahiro.addon.modules.combat.MahiroBacktrack;
import com.mahiro.addon.modules.movement.MahiroSprint;
import com.mahiro.addon.modules.movement.MahiroSafeWalk;
import com.mahiro.addon.modules.movement.MahiroStep;
import com.mahiro.addon.modules.movement.MahiroMovementHud;
import com.mahiro.addon.modules.movement.MahiroSpeedDisplay;
import com.mahiro.addon.modules.visuals.MahiroESP;
import com.mahiro.addon.modules.visuals.MahiroTracers;
import com.mahiro.addon.modules.visuals.MahiroNametags;
import com.mahiro.addon.modules.visuals.MahiroTargetHud;
import com.mahiro.addon.modules.visuals.MahiroTrails;
import com.mahiro.addon.modules.visuals.MahiroParticles;
import com.mahiro.addon.modules.visuals.MahiroWorldVisuals;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.commands.Commands;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class MahiroAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    
    // Categories
    public static final Category COMBAT = new Category("Mahiro's Combat");
    public static final Category MOVEMENT = new Category("Mahiro's Movement");
    public static final Category VISUALS = new Category("Mahiro's Visuals");
    
    // HUD Group
    public static final HudGroup HUD_GROUP = new HudGroup("Mahiro");

    @Override
    public void onInitialize() {
        LOG.info("Initializing Mahiro Addon");
        
        // Combat Modules
        Modules.get().add(new MahiroAim());
        Modules.get().add(new MahiroAttack());
        Modules.get().add(new MahiroBacktrack());
        
        // Movement Modules
        Modules.get().add(new MahiroSprint());
        Modules.get().add(new MahiroSafeWalk());
        Modules.get().add(new MahiroStep());
        Modules.get().add(new MahiroMovementHud());
        Modules.get().add(new MahiroSpeedDisplay());
        
        // Visual Modules
        Modules.get().add(new MahiroESP());
        Modules.get().add(new MahiroTracers());
        Modules.get().add(new MahiroNametags());
        Modules.get().add(new MahiroTargetHud());
        Modules.get().add(new MahiroTrails());
        Modules.get().add(new MahiroParticles());
        Modules.get().add(new MahiroWorldVisuals());
        
        // Commands
        Commands.add(new MahiroCommand());
        
        // HUD
        Hud.get().register(MahiroHud.INFO);
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(COMBAT);
        Modules.registerCategory(MOVEMENT);
        Modules.registerCategory(VISUALS);
    }

    @Override
    public String getPackage() {
        return "com.mahiro.addon";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("Mahiro", "mahiro-addon");
    }
}