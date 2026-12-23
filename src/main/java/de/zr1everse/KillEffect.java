package de.zr1everse;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Kill- und Mace-Effekte mit mehreren Styles.
 *
 * Die Struktur bleibt nah am bisherigen Projekt, aber die Effekt-Auswahl ist
 * deutlich erweitert. Die Animationen sind bewusst robust gehalten, damit sie
 * ohne zusätzliche Render-Hooks funktionieren.
 */
public final class KillEffect {
    public static final String[] STYLES = {
            "Frost", "Blitz", "Eiszapfen", "Schneewirbel",
            "Sword Drop", "Shockwave", "Pillar", "Popup",
            "Soul Rise", "UFO", "Black Hole", "Meteor",
            "Gravestone", "Snap", "Rocket", "Anvil",
            "Tornado", "Freeze", "Dragon Bite", "Grim Reaper",
            "Blade Rain", "Katana Slash", "Katana Flash"
    };

    private static LivingEntity target;
    private static int ticksLeft;
    private static double lastX, lastZ;

    private static final List<Burst> BURSTS = new ArrayList<>();

    private KillEffect() {}

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && Config.get.enabled && entity instanceof LivingEntity living) {
                target = living;
                Status.attacks++;
                lastX = living.getX();
                lastZ = living.getZ();
                ticksLeft = 100;
                if (Config.get.maceEffects && player.getMainHandItem().is(Items.MACE)) {
                    BURSTS.add(new Burst(living.level(), living.getX(), living.getY(), living.getZ(), Config.get.maceStyle));
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null) {
                BURSTS.clear();
                target = null;
                return;
            }

            if (!client.isPaused()) tickBursts(client.level);

            if (target == null) return;
            if (client.level == null || target.level() != client.level || --ticksLeft <= 0) {
                target = null;
            } else if (defeated(client.player)) {
                if (Config.get.enabled && Config.get.killEffects) {
                    BURSTS.add(new Burst(target.level(), lastX, target.getY(), lastZ, Config.get.killStyle));
                }
                target = null;
            } else {
                lastX = target.getX();
                lastZ = target.getZ();
            }
        });
    }

    /** Zum Testen: Animation 3 Bloecke vor dem Spieler. */
    public static void test(Player player, int style) {
        var look = player.getViewVector(1.0F);
        BURSTS.add(new Burst(player.level(), player.getX() + look.x * 3.0, player.getY(),
                player.getZ() + look.z * 3.0, style));
    }

    public static void play(String effect, Level level, double x, double y, double z) {
        BURSTS.add(new Burst(level, x, y, z, styleIndex(effect)));
    }

    private static int styleIndex(String effect) {
        if (effect == null) return 0;
        return switch (effect.toLowerCase(java.util.Locale.ROOT)) {
            case "lightning" -> 1;
            case "blacklightning" -> 2;
            case "thunderstorm" -> 3;
            case "frostbolt" -> 4;
            case "sworddrop" -> 5;
            case "shockwave" -> 6;
            case "pillar" -> 7;
            case "popup" -> 8;
            case "soul" -> 9;
            case "ufo" -> 10;
            case "blackhole" -> 11;
            case "meteor" -> 12;
            case "grave" -> 13;
            case "snap" -> 14;
            case "rocket" -> 15;
            case "anvil" -> 16;
            case "tornado" -> 17;
            case "freeze" -> 18;
            case "dragon" -> 19;
            case "reaper" -> 20;
            case "blades" -> 21;
            case "katana" -> 22;
            default -> 0;
        };
    }

    private static void spawn(Level level, ParticleOptions particle, double x, double y, double z,
                              double dx, double dy, double dz) {
        level.addParticle(particle, true, true, x, y, z, dx, dy, dz);
    }

    /** Tot, direkt nach dem Treffer verschwunden, Zuschauer oder wegteleportiert. */
    private static boolean defeated(Player self) {
        if (target.isDeadOrDying()) return true;
        if (ticksLeft <= 60) return false;
        if (target.isRemoved()) return self != null && target.distanceTo(self) < 8;
        double dx = target.getX() - lastX;
        double dz = target.getZ() - lastZ;
        return target.isSpectator() || dx * dx + dz * dz > 144;
    }

    private static void tickBursts(Level current) {
        BURSTS.removeIf(b -> b.level != current || b.age > 28);
        for (Burst b : BURSTS) {
            if (b.age == 0) Status.animations++;
            render(b);
            b.age++;
        }
    }

    private static void render(Burst b) {
        switch (b.style) {
            case 1 -> lightning(b);
            case 2 -> blackLightning(b);
            case 3 -> thunderStorm(b);
            case 4 -> frostBolt(b);
            case 5 -> swordDrop(b);
            case 6 -> shockwave(b);
            case 7 -> pillar(b);
            case 8 -> popup(b);
            case 9 -> soulRise(b);
            case 10 -> ufo(b);
            case 11 -> blackHole(b);
            case 12 -> meteor(b);
            case 13 -> grave(b);
            case 14 -> snap(b);
            case 15 -> rocket(b);
            case 16 -> anvil(b);
            case 17 -> tornado(b);
            case 18 -> freeze(b);
            case 19 -> dragon(b);
            case 20 -> reaper(b);
            case 21 -> blades(b);
            case 22 -> katana(b);
            default -> frost(b);
        }
    }

    private static void frost(Burst b) {
        if (b.age == 0) {
            for (int i = 0; i < 48; i++) {
                double a = Math.PI * 2 * i / 48.0;
                spawn(b.level, ParticleTypes.SNOWFLAKE, b.x, b.y + 0.1, b.z,
                        Math.cos(a) * 0.4, 0.01, Math.sin(a) * 0.4);
            }
        }
        if (b.age < 14) {
            for (int arm = 0; arm < 2; arm++) {
                double a = b.age * 0.6 + Math.PI * arm;
                double r = 1.1 - b.age * 0.06;
                spawn(b.level, ParticleTypes.SOUL_FIRE_FLAME,
                        b.x + Math.cos(a) * r, b.y + b.age * 0.18, b.z + Math.sin(a) * r, 0, 0.01, 0);
            }
        }
        if (b.age == 14) {
            for (int i = 0; i < 60; i++) {
                double h = 1 - 2 * (i + 0.5) / 60.0;
                double r = Math.sqrt(1 - h * h);
                double a = i * 2.39996;
                spawn(b.level, ParticleTypes.END_ROD, b.x, b.y + 2.5, b.z,
                        Math.cos(a) * r * 0.22, h * 0.22, Math.sin(a) * r * 0.22);
            }
        }
    }

    private static void lightning(Burst b) {
        if (b.age == 0 || b.age == 4) {
            double x = 0, z = 0;
            for (int i = 60; i >= 0; i--) {
                if (i % 6 == 0) {
                    x = (Math.random() - 0.5) * 0.8;
                    z = (Math.random() - 0.5) * 0.8;
                }
                spawn(b.level, ParticleTypes.END_ROD, b.x + x, b.y + i * 0.1, b.z + z, 0, 0, 0);
            }
            for (int i = 0; i < 30; i++) {
                double a = Math.PI * 2 * i / 30.0;
                spawn(b.level, ParticleTypes.ELECTRIC_SPARK, b.x, b.y + 0.2, b.z,
                        Math.cos(a) * 1.5, 0.3, Math.sin(a) * 1.5);
            }
        }
    }

    private static void blackLightning(Burst b) {
        if (b.age == 0 || b.age == 5) {
            for (int i = 0; i < 44; i++) {
                double a = Math.PI * 2 * i / 44.0;
                spawn(b.level, ParticleTypes.SMOKE, b.x + Math.cos(a) * 0.6, b.y + 0.1, b.z + Math.sin(a) * 0.6, 0, 0.02, 0);
            }
            for (int i = 0; i < 52; i++) {
                double y = b.y + i * 0.12;
                double wobble = Math.sin(i * 0.7) * 0.25;
                spawn(b.level, ParticleTypes.PORTAL, b.x + wobble, y, b.z - wobble, 0, 0, 0);
            }
        }
    }

    private static void thunderStorm(Burst b) {
        if (b.age < 12) {
            double radius = 0.8 + b.age * 0.06;
            for (int i = 0; i < 8; i++) {
                double a = b.age * 0.5 + i * (Math.PI * 2 / 8.0);
                spawn(b.level, ParticleTypes.ELECTRIC_SPARK,
                        b.x + Math.cos(a) * radius, b.y + 0.3 + i * 0.03, b.z + Math.sin(a) * radius,
                        0, 0.01, 0);
            }
        }
        if (b.age == 0) {
            for (int i = 0; i < 36; i++) {
                double a = Math.PI * 2 * i / 36.0;
                spawn(b.level, ParticleTypes.END_ROD, b.x, b.y + 0.2, b.z,
                        Math.cos(a) * 1.2, 0.25, Math.sin(a) * 1.2);
            }
        }
    }

    private static void frostBolt(Burst b) {
        if (b.age == 0) {
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32.0;
                spawn(b.level, ParticleTypes.SNOWFLAKE, b.x + Math.cos(a) * 0.9, b.y + 0.15, b.z + Math.sin(a) * 0.9, 0, 0.02, 0);
            }
        }
        if (b.age < 16) {
            for (int i = 0; i < 6; i++) {
                double a = b.age * 0.55 + i * Math.PI / 3.0;
                spawn(b.level, ParticleTypes.END_ROD,
                        b.x + Math.cos(a) * 0.35, b.y + b.age * 0.16, b.z + Math.sin(a) * 0.35,
                        0, 0.01, 0);
            }
        }
    }

    private static void swordDrop(Burst b) {
        if (b.age < 10) {
            double y = b.y + 2.3 - b.age * 0.22;
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * 2 * i / 8.0;
                spawn(b.level, ParticleTypes.CRIT, b.x + Math.cos(a) * 0.3, y, b.z + Math.sin(a) * 0.3, 0, -0.02, 0);
            }
            spawn(b.level, ParticleTypes.END_ROD, b.x, y + 0.2, b.z, 0, -0.08, 0);
        }
    }

    private static void shockwave(Burst b) {
        double radius = 0.4 + b.age * 0.22;
        int count = 24;
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count;
            spawn(b.level, ParticleTypes.CLOUD,
                    b.x + Math.cos(a) * radius, b.y + 0.02, b.z + Math.sin(a) * radius,
                    Math.cos(a) * 0.03, 0.01, Math.sin(a) * 0.03);
        }
    }

    private static void pillar(Burst b) {
        for (int i = 0; i < 20; i++) {
            spawn(b.level, ParticleTypes.END_ROD, b.x, b.y + i * 0.18, b.z, 0, 0, 0);
        }
        if (b.age < 10) {
            double radius = 0.7 + b.age * 0.05;
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12.0;
                spawn(b.level, ParticleTypes.PORTAL, b.x + Math.cos(a) * radius, b.y + 0.1, b.z + Math.sin(a) * radius, 0, 0.02, 0);
            }
        }
    }

    private static void popup(Burst b) {
        if (b.age < 16) {
            double y = b.y + b.age * 0.12;
            for (int i = 0; i < 10; i++) {
                double a = b.age * 0.3 + i * (Math.PI * 2 / 10.0);
                spawn(b.level, ParticleTypes.TOTEM_OF_UNDYING,
                        b.x + Math.cos(a) * 0.4, y, b.z + Math.sin(a) * 0.4,
                        0, 0.02, 0);
            }
        }
    }

    private static void soulRise(Burst b) {
        if (b.age < 18) {
            double y = b.y + b.age * 0.14;
            double radius = 0.2 + b.age * 0.02;
            for (int i = 0; i < 2; i++) {
                double a = b.age * 0.7 + i * Math.PI;
                spawn(b.level, ParticleTypes.SOUL_FIRE_FLAME,
                        b.x + Math.cos(a) * radius, y, b.z + Math.sin(a) * radius,
                        0, 0.03, 0);
            }
        }
    }

    private static void ufo(Burst b) {
        if (b.age < 14) {
            double radius = 1.0 + Math.sin(b.age * 0.4) * 0.15;
            for (int i = 0; i < 20; i++) {
                double a = Math.PI * 2 * i / 20.0 + b.age * 0.2;
                spawn(b.level, ParticleTypes.PORTAL,
                        b.x + Math.cos(a) * radius, b.y + 0.1 + Math.sin(i * 0.5) * 0.03, b.z + Math.sin(a) * radius,
                        0, 0, 0);
            }
        }
    }

    private static void blackHole(Burst b) {
        double radius = 1.8 - b.age * 0.06;
        if (radius > 0) {
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24.0 + b.age * 0.3;
                spawn(b.level, ParticleTypes.PORTAL,
                        b.x + Math.cos(a) * radius, b.y + 0.15, b.z + Math.sin(a) * radius,
                        0, 0, 0);
            }
            spawn(b.level, ParticleTypes.SMOKE, b.x, b.y + 0.2, b.z, 0, 0.01, 0);
        }
    }

    private static void meteor(Burst b) {
        double y = b.y + 3.5 - b.age * 0.18;
        for (int i = 0; i < 4; i++) {
            double a = b.age * 0.5 + i * 1.6;
            spawn(b.level, ParticleTypes.FLAME,
                    b.x + Math.cos(a) * 0.2, y, b.z + Math.sin(a) * 0.2,
                    Math.cos(a) * 0.02, -0.05, Math.sin(a) * 0.02);
            spawn(b.level, ParticleTypes.SMOKE, b.x, y, b.z, 0, -0.01, 0);
        }
        if (b.age == 12) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40.0;
                spawn(b.level, ParticleTypes.EXPLOSION, b.x, b.y, b.z,
                        Math.cos(a) * 0.3, 0.12, Math.sin(a) * 0.3);
            }
        }
    }

    private static void grave(Burst b) {
        if (b.age < 18) {
            double h = 0.5 + b.age * 0.07;
            spawn(b.level, ParticleTypes.ASH, b.x, b.y + h, b.z, 0, 0.02, 0);
            spawn(b.level, ParticleTypes.SMOKE, b.x, b.y + h, b.z, 0, 0.03, 0);
            if (b.age % 4 == 0) {
                spawn(b.level, ParticleTypes.CLOUD, b.x, b.y, b.z, 0, 0.02, 0);
            }
        }
    }

    private static void snap(Burst b) {
        if (b.age == 0) {
            for (int i = 0; i < 70; i++) {
                double a = Math.PI * 2 * i / 70.0;
                spawn(b.level, ParticleTypes.CLOUD, b.x, b.y + 0.2, b.z,
                        Math.cos(a) * 1.6, 0.25, Math.sin(a) * 1.6);
            }
        }
        if (b.age < 10) {
            for (int i = 0; i < 12; i++) {
                double a = b.age * 0.45 + i * 0.55;
                spawn(b.level, ParticleTypes.CRIT, b.x + Math.cos(a) * 0.8, b.y + 0.2 + b.age * 0.04, b.z + Math.sin(a) * 0.8, 0, 0.02, 0);
            }
        }
    }

    private static void rocket(Burst b) {
        double y = b.y + b.age * 0.22;
        spawn(b.level, ParticleTypes.FLAME, b.x, y, b.z, 0, 0.03, 0);
        spawn(b.level, ParticleTypes.SMOKE, b.x, y, b.z, 0, 0.01, 0);
        if (b.age == 10) {
            for (int i = 0; i < 36; i++) {
                double a = Math.PI * 2 * i / 36.0;
                spawn(b.level, ParticleTypes.ELECTRIC_SPARK, b.x, b.y + 2.0, b.z, Math.cos(a), 0.12, Math.sin(a));
            }
        }
    }

    private static void anvil(Burst b) {
        double y = b.y + 2.6 - b.age * 0.2;
        spawn(b.level, ParticleTypes.LARGE_SMOKE, b.x, y, b.z, 0, -0.03, 0);
        if (b.age == 12) {
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24.0;
                spawn(b.level, ParticleTypes.CLOUD, b.x, b.y, b.z, Math.cos(a) * 0.9, 0.15, Math.sin(a) * 0.9);
            }
        }
    }

    private static void tornado(Burst b) {
        for (int i = 0; i < 16; i++) {
            double h = b.age * 0.12 + i * 0.08;
            double a = b.age * 0.8 + i * 0.65;
            double r = 0.25 + h * 0.25;
            spawn(b.level, ParticleTypes.CLOUD,
                    b.x + Math.cos(a) * r, b.y + h, b.z + Math.sin(a) * r,
                    0, 0.02, 0);
        }
    }

    private static void freeze(Burst b) {
        if (b.age == 0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40.0;
                spawn(b.level, ParticleTypes.SNOWFLAKE, b.x + Math.cos(a) * 1.0, b.y + 0.1, b.z + Math.sin(a) * 1.0, 0, 0.02, 0);
            }
        }
        if (b.age < 12) {
            spawn(b.level, ParticleTypes.DRIPPING_OBSIDIAN_TEAR, b.x, b.y + 0.2 + b.age * 0.1, b.z, 0, 0.01, 0);
        }
    }

    private static void dragon(Burst b) {
        if (b.age < 16) {
            double radius = 0.4 + b.age * 0.06;
            for (int i = 0; i < 8; i++) {
                double a = b.age * 0.7 + i * 0.8;
                spawn(b.level, ParticleTypes.DRAGON_BREATH,
                        b.x + Math.cos(a) * radius, b.y + b.age * 0.08, b.z + Math.sin(a) * radius,
                        0, 0.01, 0);
            }
            spawn(b.level, ParticleTypes.FLAME, b.x, b.y + b.age * 0.08, b.z, 0, 0.03, 0);
        }
    }

    private static void reaper(Burst b) {
        if (b.age < 18) {
            spawn(b.level, ParticleTypes.SOUL_FIRE_FLAME, b.x, b.y + 0.2 + b.age * 0.11, b.z, 0, 0.02, 0);
            spawn(b.level, ParticleTypes.SMOKE, b.x, b.y + 0.1 + b.age * 0.08, b.z, 0, 0.01, 0);
        }
    }

    private static void blades(Burst b) {
        if (b.age == 0) {
            for (int i = 0; i < 60; i++) {
                double a = Math.PI * 2 * i / 60.0;
                spawn(b.level, ParticleTypes.CRIT, b.x, b.y + 0.2, b.z,
                        Math.cos(a) * 1.8, 0.15, Math.sin(a) * 1.8);
            }
        }
        if (b.age < 10) {
            for (int i = 0; i < 6; i++) {
                double a = b.age * 0.6 + i * 1.05;
                spawn(b.level, ParticleTypes.END_ROD,
                        b.x + Math.cos(a) * 1.0, b.y + 0.4 + i * 0.05, b.z + Math.sin(a) * 1.0,
                        0, 0.01, 0);
            }
        }
    }

    private static void katana(Burst b) {
        if (b.age == 0) {
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32.0;
                spawn(b.level, ParticleTypes.END_ROD, b.x, b.y + 0.3, b.z,
                        Math.cos(a) * 1.0, 0.06, Math.sin(a) * 1.0);
            }
        }
        if (b.age < 8) {
            double angle = -0.8 + b.age * 0.14;
            spawn(b.level, ParticleTypes.CRIT, b.x + Math.cos(angle) * 0.9, b.y + 0.4, b.z + Math.sin(angle) * 0.9, 0, 0.02, 0);
            spawn(b.level, ParticleTypes.ELECTRIC_SPARK, b.x, b.y + 0.3, b.z, 0.12, 0.02, 0);
        }
    }

    private static final class Burst {
        final Level level;
        final double x, y, z;
        final int style;
        int age;

        Burst(Level level, double x, double y, double z, int style) {
            this.level = level;
            this.x = x;
            this.y = y;
            this.z = z;
            this.style = Math.max(0, Math.min(style, STYLES.length - 1));
        }

        Burst(LivingEntity e, int style) {
            this(e.level(), e.getX(), e.getY(), e.getZ(), style);
        }
    }
}
