package com.enderdevelopment.sukunatransform;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

/**
 * Server-side tracking of players currently playing the transformation cutscene.
 */
public final class TransformManager {
    private static final Set<UUID> TRANSFORMING = ConcurrentHashMap.newKeySet();

    private TransformManager() {
    }

    public static void begin(UUID playerId) {
        TRANSFORMING.add(playerId);
    }

    public static void end(UUID playerId) {
        TRANSFORMING.remove(playerId);
    }

    public static boolean isTransforming(UUID playerId) {
        return TRANSFORMING.contains(playerId);
    }
}
