package de.zr1everse;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class Effects {
    private static LivingEntity target;
    private static int ticksLeft;
    private static double lastX, lastZ;

    public static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && Config.get.enabled && entity instanceof LivingEntity living) {
                target = living;
                Status.attacks++;
                lastX = living.getX();
                lastZ = living.getZ();
                ticksLeft = 100;
                if (Config.get.maceEffects && player.getMainHandItem().is(Items.MACE)) {
                    BURSTS.add(new Burst(living, Config.get.maceStyle));
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null) BURSTS.clear();
            else if (!client.isPaused()) tickBursts(client.level);
            if (target == null) return;
            if (client.level == null || target.level() != client.level || --ticksLeft <= 0) {
                target = null;
            } else if (defeated(client.player)) {
                if (Config.get.enabled && Config.get.killEffects) {
                    // an der letzten bekannten Position abspielen
                    BURSTS.add(new Burst(target.level(), lastX, target.getY(), lastZ, Config.get.killStyle));
                }
                target = null;
            } else {
                lastX = target.getX();
                lastZ = target.getZ();
            }
        });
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

    /** Laufende Animation: Schockwelle, Doppelspirale, Explosion oben. */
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
            this.style = style;
        }

        Burst(LivingEntity e, int style) {
            this.style = style;
            level = e.level();
            x = e.getX();
            y = e.getY();
            z = e.getZ();
        }
    }

    private static final List<Burst> BURSTS = new ArrayList<>();

    /** Zum Testen: Animation 3 Bloecke vor dem Spieler. */
    public static void test(Player player, int style) {
        var look = player.getViewVector(1.0F);
        BURSTS.add(new Burst(player.level(), player.getX() + look.x * 3, player.getY(),
                player.getZ() + look.z * 3, style));
    }

    private static void spawn(Level level, ParticleOptions particle, double x, double y, double z,
                              double dx, double dy, double dz) {
        level.addParticle(particle, true, true, x, y, z, dx, dy, dz);
    }

    private static void tickBursts(Level current) {
        BURSTS.removeIf(b -> b.level != current || b.age > 20);
        for (Burst b : BURSTS) {
            if (b.age == 0) Status.animations++;
            switch (b.style) {
                case 1 -> lightning(b);
                case 2 -> icicles(b);
                case 3 -> whirl(b);
                default -> frost(b);
            }
            b.age++;
        }
    }

    private static void frost(Burst b) {
            if (b.age == 0) {
                for (int i = 0; i < 48; i++) {
                    double a = Math.PI * 2 * i / 48;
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
                    double h = 1 - 2 * (i + 0.5) / 60;
                    double r = Math.sqrt(1 - h * h);
                    double a = i * 2.39996;
                    spawn(b.level, ParticleTypes.END_ROD, b.x, b.y + 2.5, b.z,
                            Math.cos(a) * r * 0.22, h * 0.22, Math.sin(a) * r * 0.22);
                }
            }
    }

    /** Gezackter Blitz von oben, danach Funken am Boden. */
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
                double a = Math.PI * 2 * i / 30;
                spawn(b.level, ParticleTypes.ELECTRIC_SPARK, b.x, b.y + 0.2, b.z,
                        Math.cos(a) * 1.5, 0.3, Math.sin(a) * 1.5);
            }
        }
    }

    /** Eiszapfen wachsen ringfoermig aus dem Boden. */
    private static void icicles(Burst b) {
        if (b.age >= 12) return;
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            double r = 1.2 - b.age * 0.02;
            spawn(b.level, ParticleTypes.END_ROD,
                    b.x + Math.cos(a) * r, b.y + b.age * 0.12, b.z + Math.sin(a) * r, 0, 0, 0);
            spawn(b.level, ParticleTypes.SNOWFLAKE,
                    b.x + Math.cos(a) * r, b.y + 0.1, b.z + Math.sin(a) * r, 0, 0.02, 0);
        }
    }

    /** Schneewirbel, der sich nach oben oeffnet. */
    private static void whirl(Burst b) {
        for (int i = 0; i < 12; i++) {
            double h = (b.age + i / 12.0) * 0.14;
            double a = b.age * 0.7 + i * 0.9;
            double r = 0.25 + h * 0.4;
            spawn(b.level, ParticleTypes.SNOWFLAKE,
                    b.x + Math.cos(a) * r, b.y + h, b.z + Math.sin(a) * r, 0, 0, 0);
        }
    }
}
