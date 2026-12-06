package com.enderdevelopment.sukunatransform;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * Shared constants for the Sukuna Transformation mod.
 */
public final class SukunaTransform {
    public static final String MOD_ID = "sukunatransform";

    /** Total cutscene length in ticks (12 s at 20 tps). */
    public static final int CUTSCENE_DURATION_TICKS = 240;
    /** Ticks of "static screen" + laugh before the sky opens. */
    public static final int STATIC_PHASE_TICKS = 60;
    /** Ticks the camera pulls back while the pillar charges. */
    public static final int PULLBACK_PHASE_TICKS = 80;
    /** Ticks of the energy pillar. */
    public static final int PILLAR_PHASE_TICKS = 80;
    /** Final ticks in the Sukuna pose with closed eyes. */
    public static final int POSE_PHASE_TICKS = 20;

    /** Height in blocks the camera pulls back to during the pillar shot. */
    public static final double PULLBACK_HEIGHT = 14.0;
    /** Horizontal distance in blocks the camera retreats during the pullback. */
    public static final double PULLBACK_DISTANCE = 10.0;
    /** Pillar radius in blocks. */
    public static final double PILLAR_RADIUS = 1.2;

    private SukunaTransform() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    /** Sukuna laugh: the witch laugh pitch-shifted down and slowed. */
    public static SoundEventsHolder laughSound() {
        return new SoundEventsHolder(SoundEvents.WITCH_CELEBRATE, 0.6F, 0.65F);
    }

    /** Deep rumble while the sky opens. */
    public static SoundEventsHolder rumbleSound() {
        return new SoundEventsHolder(SoundEvents.BEACON_ACTIVATE, 1.0F, 0.5F);
    }

    /** The pillar ignites. */
    public static SoundEventsHolder pillarSound() {
        return new SoundEventsHolder(SoundEvents.GENERIC_EXPLODE, 1.0F, 0.55F);
    }

    /** Transformation complete sting. */
    public static SoundEventsHolder completeSound() {
        return new SoundEventsHolder(SoundEvents.TOTEM_USE, 1.0F, 0.8F);
    }

    public record SoundEventsHolder(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
    }
}
