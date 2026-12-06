package com.enderdevelopment.sukunatransform;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Runs the transformation cutscene on the server: freeze the player,
 * play the laugh, open the sky and strike the red energy pillar,
 * then release the player in the Sukuna pose.
 */
public final class CutsceneHandler {
    private CutsceneHandler() {
    }

    /** Starts the cutscene for the player who ate the finger. */
    public static void start(ServerPlayer player) {
        TransformManager.begin(player.getUUID());
        player.getAbilities().mayBuild = false;
        player.onUpdateAbilities();

        // Lock the player in place for the whole cutscene.
        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS,
                SukunaTransform.CUTSCENE_DURATION_TICKS, 9, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST,
                SukunaTransform.CUTSCENE_DURATION_TICKS, 200, false, false, false));
        // Static screen feel: nausea + darkness right at the start.
        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA,
                SukunaTransform.STATIC_PHASE_TICKS, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS,
                SukunaTransform.STATIC_PHASE_TICKS, 0, false, false, false));

        play(player, SukunaTransform.laughSound(), SukunaTransform.STATIC_PHASE_TICKS);
        play(player, SukunaTransform.rumbleSound(), SukunaTransform.STATIC_PHASE_TICKS + 10);

        TransformTracker tracker = new TransformTracker(player, 0);
        tracker.attach();
    }

    /** Ends the cutscene: give Sukuna powers and reset the player. */
    public static void finish(ServerPlayer player) {
        play(player, SukunaTransform.completeSound(), 0);

        // Sukuna's power set after the transformation.
        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 2400, 1));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 2400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 0));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 2400, 1));

        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal("\u00A74The King of Curses has awakened!"),
                true);

        player.getAbilities().mayBuild = true;
        player.onUpdateAbilities();
        TransformManager.end(player.getUUID());
    }

    private static void play(ServerPlayer player, SukunaTransform.SoundEventsHolder holder, int delayTicks) {
        ServerLevel level = player.serverLevel();
        level.playSound(null, player.blockPosition(), holder.sound(), SoundSource.PLAYERS,
                holder.volume(), holder.pitch());
    }

    /** Spawns the red energy pillar particles around a player. */
    public static void spawnPillar(ServerPlayer player, double height, double progress) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position();
        double radius = SukunaTransform.PILLAR_RADIUS * (0.6 + 0.4 * progress);
        DustParticleOptions dust = new DustParticleOptions(0xC81E1E, 2.0F);

        for (double y = 0; y < height; y += 0.8) {
            int points = 8;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2 * i / points) + y * 1.5;
                double px = center.x + Math.cos(angle) * radius;
                double pz = center.z + Math.sin(angle) * radius;
                level.sendParticles(player, dust, true,
                        px, center.y + y, pz, 2, 0.05, 0.3, 0.05, 0.0);
            }
        }
        // Core glow and rising embers.
        level.sendParticles(player, ParticleTypes.FLAME, true,
                center.x, center.y + height * 0.5, center.z, 20, 0.4, height * 0.5, 0.4, 0.05);
        level.sendParticles(player, ParticleTypes.LARGE_SMOKE, true,
                center.x, center.y + height * 0.7, center.z, 10, 0.5, height * 0.4, 0.5, 0.02);
    }

    /** Shockwave ring on the ground when the pillar strikes. */
    public static void spawnShockwave(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position();
        DustParticleOptions dust = new DustParticleOptions(0xE03030, 2.5F);
        for (int i = 0; i < 32; i++) {
            double angle = Math.PI * 2 * i / 32;
            level.sendParticles(player, dust, true,
                    center.x + Math.cos(angle) * 2.5, center.y + 0.2,
                    center.z + Math.sin(angle) * 2.5, 4, 0.1, 0.1, 0.1, 0.0);
        }
        level.sendParticles(player, ParticleTypes.EXPLOSION, true,
                center.x, center.y + 1.0, center.z, 3, 0.5, 0.5, 0.5, 0.0);
    }

    /** Applies the final Sukuna pose: no motion, head slightly up. */
    public static void applySukunaPose(ServerPlayer player) {
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
    }

    /** Blocks all movement/damage during the cutscene. */
    public static boolean guard(ServerPlayer player) {
        if (!TransformManager.isTransforming(player.getUUID())) {
            return true;
        }
        player.setDeltaMovement(Vec3.ZERO);
        return false;
    }
}
