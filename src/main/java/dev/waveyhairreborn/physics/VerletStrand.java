package dev.waveyhairreborn.physics;

import java.util.Arrays;

/**
 * Stable fixed-step Verlet strand. Positions are local-space points from root to tip.
 * The root is pinned; segment lengths are constrained after each integration step.
 */
public final class VerletStrand {
    private final Vec3[] positions;
    private final Vec3[] previous;
    private final double segmentLength;
    private final double damping;
    private final double gravity;
    private final double stiffness;
    private Vec3 root;

    public VerletStrand(Vec3 root, int segments, double segmentLength,
                        double damping, double gravity, double stiffness) {
        if (segments < 1) throw new IllegalArgumentException("segments must be >= 1");
        if (!(segmentLength > 0)) throw new IllegalArgumentException("segmentLength must be > 0");
        this.root = root;
        this.segmentLength = segmentLength;
        this.damping = clamp(damping, 0.0, 0.999);
        this.gravity = gravity;
        this.stiffness = clamp(stiffness, 0.0, 1.0);
        positions = new Vec3[segments + 1];
        previous = new Vec3[segments + 1];
        for (int i = 0; i <= segments; i++) {
            positions[i] = root.add(new Vec3(0, -segmentLength * i, 0));
            previous[i] = positions[i];
        }
    }

    public void setRoot(Vec3 newRoot) {
        Vec3 delta = newRoot.subtract(root);
        root = newRoot;
        positions[0] = newRoot;
        previous[0] = newRoot;
        // Move the chain with its anchor to avoid a one-frame stretch when the player moves.
        for (int i = 1; i < positions.length; i++) {
            positions[i] = positions[i].add(delta.multiply(0.35));
            previous[i] = previous[i].add(delta.multiply(0.35));
        }
    }

    public void step(double dt, Vec3 acceleration) {
        // Clamp dt to avoid explosive integration after pauses or lag spikes.
        double h = clamp(dt, 1.0 / 240.0, 1.0 / 30.0);
        Vec3 force = acceleration.add(new Vec3(0, -gravity, 0));
        for (int i = 1; i < positions.length; i++) {
            Vec3 current = positions[i];
            Vec3 velocity = current.subtract(previous[i]).multiply(damping);
            previous[i] = current;
            positions[i] = current.add(velocity).add(force.multiply(h * h));
        }
        // A few solver passes reduce visible stretching without making the chain rigid.
        for (int pass = 0; pass < 5; pass++) {
            positions[0] = root;
            for (int i = 1; i < positions.length; i++) {
                Vec3 delta = positions[i].subtract(positions[i - 1]);
                double distance = delta.length();
                if (distance < 1.0e-8) continue;
                Vec3 correction = delta.multiply((distance - segmentLength) / distance);
                if (i == 1) positions[i] = positions[i].subtract(correction);
                else {
                    positions[i - 1] = positions[i - 1].add(correction.multiply(0.5));
                    positions[i] = positions[i].subtract(correction.multiply(0.5));
                }
            }
        }
        // Blend toward a gentle downward rest pose; prevents runaway oscillation.
        for (int i = 1; i < positions.length; i++) {
            Vec3 rest = root.add(new Vec3(0, -segmentLength * i, 0));
            positions[i] = Vec3.lerp(positions[i], rest, stiffness * 0.015);
        }
        positions[0] = root;
    }

    public Vec3[] snapshot() { return Arrays.copyOf(positions, positions.length); }
    public int segmentCount() { return positions.length - 1; }
    private static double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }
}
