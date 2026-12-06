package com.waveyhairreborn.client.physics;

import java.util.Arrays;

/**
 * Простая Verlet-цепочка для моделирования движения прядей волос.
 * Это самостоятельная физическая основа, пока не подключённая
 * к рендереру игрока.
 */
public final class VerletChain {

    private final Point[] points;
    private final double gravity;
    private final double damping;
    private final double stiffness;

    public VerletChain(
            int segments,
            double segmentLength,
            double gravity,
            double damping,
            double stiffness
    ) {
        if (segments < 1) {
            throw new IllegalArgumentException("Segments must be positive");
        }

        this.points = new Point[segments + 1];
        this.gravity = gravity;
        this.damping = damping;
        this.stiffness = stiffness;

        for (int i = 0; i <= segments; i++) {
            double y = -i * segmentLength;
            points[i] = new Point(0.0, y, 0.0);
        }
    }

    /**
     * Обновляет физику цепочки.
     *
     * @param anchorX позиция головы по X
     * @param anchorY позиция головы по Y
     * @param anchorZ позиция головы по Z
     * @param deltaTime время между кадрами
     */
    public void update(
            double anchorX,
            double anchorY,
            double anchorZ,
            double deltaTime
    ) {
        double dt = Math.min(deltaTime, 0.05);
        double dtSquared = dt * dt;

        Point anchor = points[0];
        anchor.set(anchorX, anchorY, anchorZ);

        for (int i = 1; i < points.length; i++) {
            Point point = points[i];

            double velocityX = (point.x - point.oldX) * damping;
            double velocityY = (point.y - point.oldY) * damping;
            double velocityZ = (point.z - point.oldZ) * damping;

            double oldX = point.x;
            double oldY = point.y;
            double oldZ = point.z;

            point.x += velocityX;
            point.y += velocityY + gravity * dtSquared;
            point.z += velocityZ;

            point.oldX = oldX;
            point.oldY = oldY;
            point.oldZ = oldZ;
        }

        // Несколько проходов уменьшают растяжение сегментов.
        for (int iteration = 0; iteration < 5; iteration++) {
            solveConstraints();
            anchor.set(anchorX, anchorY, anchorZ);
        }
    }

    private void solveConstraints() {
        for (int i = 0; i < points.length - 1; i++) {
            Point a = points[i];
            Point b = points[i + 1];

            double dx = b.x - a.x;
            double dy = b.y - a.y;
            double dz = b.z - a.z;

            double distanceSquared = dx * dx + dy * dy + dz * dz;

            if (distanceSquared < 1.0E-12) {
                continue;
            }

            double distance = Math.sqrt(distanceSquared);
            double error = (distance - 1.0) * stiffness;

            double correctionX = dx / distance * error;
            double correctionY = dy / distance * error;
            double correctionZ = dz / distance * error;

            if (i == 0) {
                b.x -= correctionX;
                b.y -= correctionY;
                b.z -= correctionZ;
            } else {
                a.x += correctionX * 0.5;
                a.y += correctionY * 0.5;
                a.z += correctionZ * 0.5;

                b.x -= correctionX * 0.5;
                b.y -= correctionY * 0.5;
                b.z -= correctionZ * 0.5;
            }
        }
    }

    public Point[] getPoints() {
        return Arrays.copyOf(points, points.length);
    }

    public static final class Point {
        public double x;
        public double y;
        public double z;

        private double oldX;
        private double oldY;
        private double oldZ;

        private Point(double x, double y, double z) {
            set(x, y, z);
        }

        private void set(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;

            this.oldX = x;
            this.oldY = y;
            this.oldZ = z;
        }
    }
}
