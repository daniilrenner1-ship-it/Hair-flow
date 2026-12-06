
package dev.waveyhairreborn.physics;

import dev.waveyhairreborn.config.HairConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Stores and updates a separate hair physics strand for each player.
 */
public final class HairPhysicsManager {

    private final Map<UUID, VerletStrand> strands = new HashMap<>();

    /**
     * Updates the hair strand belonging to a player.
     */
    public Vec3[] update(
            UUID playerId,
            Vec3 root,
            Vec3 acceleration,
            double deltaTime,
            HairConfig config
    ) {
        if (!config.enabled) {
            strands.remove(playerId);
            return new Vec3[0];
        }

        VerletStrand strand = strands.computeIfAbsent(
                playerId,
                id -> new VerletStrand(
                        root,
                        config.segments,
                        config.segmentLength,
                        config.damping,
                        config.gravity,
                        config.stiffness
                )
        );

        strand.setRoot(root);
        strand.step(deltaTime, acceleration);

        return strand.snapshot();
    }

    /**
     * Removes a player's physics data.
     */
    public void remove(UUID playerId) {
        strands.remove(playerId);
    }

    /**
     * Clears all stored physics data.
     */
    public void clear() {
        strands.clear();
    }

    public int getTrackedPlayerCount() {
        return strands.size();
    }
}
