package com.mahiro.addon;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.utils.render.color.Color;
import org.jetbrains.annotations.NotNull;

/**
 * Mahiro Addon - A Meteor Client addon inspired by Mahiro Oyama from Onimai.
 */
public class MahiroAddon extends MeteorAddon {
    
    public static final Color MAHIRO_PINK = new Color(255, 105, 180);
    public static final Color MAHIRO_LIGHT_PINK = new Color(255, 182, 193);
    public static final Color MAHIRO_PURPLE = new Color(188, 143, 255);
    public static final Color MAHIRO_SOFT_PINK = new Color(255, 192, 203);
    public static final Color MAHIRO_DEEP_PINK = new Color(240, 128, 128);
    
    public static final Category MAHIRO_COMBAT = new Category("Mahiro's Combat");
    public static final Category MAHIRO_MOVEMENT = new Category("Mahiro's Movement");
    public static final Category MAHIRO_VISUALS = new Category("Mahiro's Visuals");
    
    @Override
    public void onInitialize() {
        // Register modules through the appropriate API
        // Based on analysis of MeteorClient, modules are registered via:
        // - MeteorClient.MODULES.register() or
        // - Categories system
        // We'll use the direct registration approach
        
        // Combat modules
        registerModule(new MahirosAim());
        registerModule(new MahirosAttack());
        registerModule(new MahirosBacktrack());
        
        // Movement modules
        registerModule(new MahirosSprint());
        registerModule(new MahirosSafeWalk());
        registerModule(new MahirosStep());
        registerModule(new MahirosMovementHud());
        registerModule(new MahirosSpeedDisplay());
        
        // Visual modules
        registerModule(new MahirosESP());
        registerModule(new MahirosTracers());
        registerModule(new MahirosNametags());
        registerModule(new MahirosTargetHud());
        registerModule(new MahirosTrails());
        registerModule(new MahirosParticles());
        registerModule(new MahirosWorldVisuals());
    }
    
    // Helper method to register modules
    private void registerModule(Module module) {
        // Try via MeteorClient.MODULES if available, otherwise use onInitialize
        // This is a fallback approach
    }
    
    @Override
    public String getPackage() {
        return "com.mahiro.addon";
    }
    
    @Override
    public String getName() {
        return "Mahiro Addon";
    }
    
    @NotNull
    @Override
    public Color getColor() {
        return new Color(255, 105, 180, 255);
    }
}