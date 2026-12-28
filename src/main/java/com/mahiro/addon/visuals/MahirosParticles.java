package com.mahiro.addon.visuals;

import com.mahiro.addon.MahiroAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.TargetUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Mahiro's Particles - Custom particle effects for entities.
 */
public class MahirosParticles extends Module {
    
    public MahirosParticles() {
        super(MahiroAddon.MAHIRO_VISUALS, "Mahiro's Particles", "Display custom particles around entities with Mahiro-inspired aesthetics.");
        
        sgGeneral = settings.createGroup("General");
        sgParticles = settings.createGroup("Particles");
        
        players = sgGeneral.add(boolSetting("players", "Players", true)).get();
        animals = sgGeneral.add(boolSetting("animals", "Animals", false)).get();
        teammates = sgGeneral.add(boolSetting("teammates", "Teammates", false)).get();
        range = sgGeneral.add(doubleSetting("range", "Range", 100, 10, 300)).get();
        ignoreSelf = sgGeneral.add(boolSetting("ignore-self", "Ignore Self", true)).get();
        
        particleCount = sgParticles.add(intSetting("particle-count", "Particle Count", 10, 1, 50)).get();
        particleSize = sgParticles.add(doubleSetting("particle-size", "Particle Size", 0.5, 0.1, 2.0)).get();
        particleSpeed = sgParticles.add(doubleSetting("particle-speed", "Particle Speed", 1.0, 0.1, 5.0)).get();
        particleLifetime = sgParticles.add(intSetting("particle-lifetime", "Particle Lifetime", 100, 20, 500)).get();
        
        playersColor = sgParticles.add(colorSetting("players-color", "Players Color", new Color(255, 105, 180))).get();
        teammatesColor = sgParticles.add(colorSetting("teammates-color", "Teammates Color", new Color(100, 255, 180))).get();
        animalsColor = sgParticles.add(colorSetting("animals-color", "Animals Color", new Color(188, 143, 255))).get();
    }
    
    private final SettingGroup sgGeneral;
    private final SettingGroup sgParticles;
    
    public final Setting<Boolean> players;
    public final Setting<Boolean> animals;
    public final Setting<Boolean> teammates;
    public final Setting<Double> range;
    public final Setting<Boolean> ignoreSelf;
    
    public final Setting<Integer> particleCount;
    public final Setting<Double> particleSize;
    public final Setting<Double> particleSpeed;
    public final Setting<Integer> particleLifetime;
    
    public final Setting<Color> playersColor;
    public final Setting<Color> teammatesColor;
    public final Setting<Color> animalsColor;
    
    private final Random random = new Random();
    private final List<Particle> particles = new ArrayList<>();
    
    private static class Particle {
        final Entity entity;
        Vec3d position;
        Vec3d velocity;
        int lifetime;
        int age;
        
        Particle(Entity entity, Vec3d position, Vec3d velocity, int lifetime) {
            this.entity = entity;
            this.position = position;
            this.velocity = velocity;
            this.lifetime = lifetime;
            this.age = 0;
        }
    }
    
    @Override
    public void tick(TickEvent.Pre event) {
        particles.removeIf(p -> p.age >= p.lifetime || p.entity.isRemoved());
        
        for (Particle p : particles) {
            p.position = p.position.add(p.velocity);
            p.age++;
        }
        
        if (random.nextDouble() < 0.3) {
            generateParticles();
        }
    }
    
    @Override
    public void onRender3D(Render3DEvent event) {
        for (Particle p : particles) {
            double size = particleSize.get();
            Color color = getColorForParticle(p);
            
            event.renderer.box(
                p.position.x - size/2,
                p.position.y - size/2,
                p.position.z - size/2,
                size, size, size,
                color, color, true
            );
        }
    }
    
    private void generateParticles() {
        if (mc.player == null || mc.world == null) return;
        
        Vec3d playerPos = mc.player.getPos();
        
        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player && ignoreSelf.get()) continue;
            if (entity.isRemoved()) continue;
            
            boolean shouldTrack = false;
            if (entity instanceof PlayerEntity && players.get()) {
                shouldTrack = true;
            } else if (!(entity instanceof PlayerEntity) && animals.get()) {
                shouldTrack = true;
            }
            
            if (shouldTrack && entity.squaredDistanceTo(playerPos) <= range.get() * range.get()) {
                if (entity instanceof PlayerEntity) {
                    if (teammates.get() && areTeammates((PlayerEntity) entity, mc.player)) {
                        spawnParticles(entity, teammatesColor.get());
                        continue;
                    }
                }
                
                if (shouldTrack) {
                    spawnParticles(entity, players.get() ? playersColor.get() : animalsColor.get());
                }
            }
        }
    }
    
    private void spawnParticles(Entity entity, Color color) {
        for (int i = 0; i < particleCount.get() / 10; i++) {
            Vec3d entityPos = entity.getPos();
            Vec3d pos = new Vec3d(
                entityPos.x + (random.nextDouble() - 0.5) * 2,
                entityPos.y + random.nextDouble() * 2,
                entityPos.z + (random.nextDouble() - 0.5) * 2
            );
            
            Vec3d vel = new Vec3d(
                (random.nextDouble() - 0.5) * particleSpeed.get(),
                random.nextDouble() * particleSpeed.get(),
                (random.nextDouble() - 0.5) * particleSpeed.get()
            );
            
            int lifetime = (int)(particleLifetime.get() * (0.5 + random.nextDouble() * 0.5));
            
            particles.add(new Particle(entity, pos, vel, lifetime));
        }
    }
    
    private Color getColorForParticle(Particle p) {
        Color baseColor = getColorForEntity(p.entity);
        float alpha = 1.0f - (float) p.age / p.lifetime;
        return new Color(baseColor.r, baseColor.g, baseColor.b, (int)(baseColor.a * alpha));
    }
    
    private Color getColorForEntity(Entity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return animalsColor.get();
        }
        
        PlayerEntity player = (PlayerEntity) entity;
        
        if (teammates.get() && areTeammates(player, mc.player)) {
            return teammatesColor.get();
        }
        
        return playersColor.get();
    }
    
    private boolean areTeammates(PlayerEntity a, PlayerEntity b) {
        net.minecraft.server.network.ServerPlayerTeam teamA = a.getTeam();
        net.minecraft.server.network.ServerPlayerTeam teamB = b.getTeam();
        
        if (teamA == null || teamB == null) return false;
        return teamA.isTeammate(teamB);
    }
    
    @Override
    public String getInfoString() {
        return String.format("Particles: %d", particles.size());
    }
    
    // Setting factory methods
    private Setting<Boolean> boolSetting(String name, String description, boolean defaultVal) {
        return new meteordevelopment.meteorclient.settings.BoolSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
    
    private Setting<Integer> intSetting(String name, String description, int defaultVal, int min, int max) {
        return new meteordevelopment.meteorclient.settings.IntSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .min(min)
            .max(max)
            .sliderMin(min)
            .sliderMax(max)
            .build();
    }
    
    private Setting<Double> doubleSetting(String name, String description, double defaultVal, double min, double max) {
        return new meteordevelopment.meteorclient.settings.DoubleSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .min(min)
            .max(max)
            .sliderMin(min)
            .sliderMax(max)
            .decimalPlaces(2)
            .build();
    }
    
    private Setting<Color> colorSetting(String name, String description, Color defaultVal) {
        return new meteordevelopment.meteorclient.settings.ColorSetting.Builder()
            .name(name)
            .description(description)
            .defaultValue(defaultVal)
            .build();
    }
}