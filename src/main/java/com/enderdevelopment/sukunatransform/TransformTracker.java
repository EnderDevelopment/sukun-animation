package com.enderdevelopment.sukunatransform;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Ticks the cutscene timeline for every transforming player.
 *
 * Phases:
 *  0..STATIC_PHASE        - static screen + laugh (player locked)
 *  ..+PULLBACK_PHASE      - camera "pulls back" (levitation of the view), pillar charges
 *  ..+PILLAR_PHASE        - red energy pillar strikes from the sky
 *  ..+POSE_PHASE          - Sukuna pose, screen turns back on, cutscene ends
 */
@Mod.EventBusSubscriber(modid = SukunaTransform.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TransformTracker {
    private static final Map<UUID, Integer> PHASE = new HashMap<>();

    private TransformTracker() {
    }

    public static void beginTracking(ServerPlayer player) {
        PHASE.put(player.getUUID(), 0);
    }

    private static final class TickHandler {
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Iterator<Map.Entry<UUID, Integer>> it = PHASE.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, Integer> entry = it.next();
                ServerPlayer player = findPlayer(entry.getKey());
                if (player == null) {
                    it.remove();
                    continue;
                }
                int phase = entry.getValue();
                int t = phase + 1;
                entry.setValue(t);
                tickPhase(player, t);
            }
        }

        private static ServerPlayer findPlayer(UUID uuid) {
            for (var server : net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers()) {
                if (server.getUUID().equals(uuid)) {
                    return server;
                }
            }
            return null;
        }
    }
    private static void tickPhase(ServerPlayer player, int t) {
        int total = SukunaTransform.CUTSCENE_DURATION_TICKS;
        if (t >= total) {
            PHASE.remove(player.getUUID());
            CutsceneHandler.finish(player);
            return;
        }

        int staticEnd = SukunaTransform.STATIC_PHASE_TICKS;
        int pullbackEnd = staticEnd + SukunaTransform.PULLBACK_PHASE_TICKS;
        int pillarEnd = pullbackEnd + SukunaTransform.PILLAR_PHASE_TICKS;

        if (t <= staticEnd) {
            // Static screen: freeze in place, red sparks build around the body.
            player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            if (t % 10 == 0) {
                player.serverLevel().sendParticles(player,
                        new net.minecraft.core.particles.DustParticleOptions(0xC81E1E, 1.2F), true,
                        player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.3, 0.6, 0.3, 0.0);
            }
        } else if (t <= pullbackEnd) {
            // Camera pull-back: player is lifted and centred while the pillar charges.
            double progress = (double) (t - staticEnd) / SukunaTransform.PULLBACK_PHASE_TICKS;
            double lift = SukunaTransform.PULLBACK_HEIGHT * progress * 0.15;
            player.setDeltaMovement(0.0, lift - player.getY() % 1 * 0.05, 0.0);
            player.hurtMarked = true;
            if (t % 5 == 0) {
                CutsceneHandler.spawnPillar(player, 6.0 + progress * 14.0, progress);
            }
        } else if (t <= pillarEnd) {
            // The red pillar rages from the sky down onto the player.
            double progress = (double) (t - pullbackEnd) / SukunaTransform.PILLAR_PHASE_TICKS;
            if (t == pullbackEnd + 1) {
                CutsceneHandler.spawnShockwave(player);
                player.serverLevel().playSound(null, player.blockPosition(),
                        SukunaTransform.pillarSound().sound(), net.minecraft.sounds.SoundSource.PLAYERS,
                        SukunaTransform.pillarSound().volume(), SukunaTransform.pillarSound().pitch());
            }
            if (t % 2 == 0) {
                CutsceneHandler.spawnPillar(player, 20.0, progress);
            }
        } else {
            // Final Sukuna pose.
            CutsceneHandler.applySukunaPose(player);
        }
    }

    /** No damage during the cutscene. */
    @net.minecraftforge.eventbus.api.SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && TransformManager.isTransforming(player.getUUID())) {
            event.setCanceled(true);
        }
    }
}
