package dev.waveyhairreborn.physics;

import dev.waveyhairreborn.config.HairConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Keeps an independent physics strand for each player UUID. */
public final class HairPhysicsManager {
    private final Map<UUID, VerletStrand> strands = new HashMap<>();

    public Vec3[] update(UUID playerId, Vec3 root, Vec3 acceleration,
                         double deltaTime, HairConfig config) {
        if (playerId == null || root == null || acceleration == null || config == null) {
            throw new IllegalArgumentException("Arguments must not be null");
        }
        if (!config.enabled) {
            strands.remove(playerId);
            return new Vec3[0];
        }

        int segments = Math.max(2, Math.min(24, config.segments));
        double length = Math.max(0.02, Math.min(0.5, config.segmentLength));
        double damping = Math.max(0.5, Math.min(0.999, config.damping));
        double gravity = Math.max(0.0, Math.min(20.0, config.gravity));
        double stiffness = Math.max(0.0, Math.min(1.0, config.stiffness));

        VerletStrand strand = strands.get(playerId);
        if (strand == null || strand.segmentCount() != segments) {
            strand = new VerletStrand(root, segments, length, damping, gravity, stiffness);
            strands.put(playerId, strand);
        }

        strand.setRoot(root);
        strand.step(deltaTime, acceleration);
        return strand.snapshot();
    }

    public void remove(UUID playerId) {
        strands.remove(playerId);
    }

    public void clear() {
        strands.clear();
    }

    public int getTrackedPlayerCount() {
        return strands.size();
    }
}
