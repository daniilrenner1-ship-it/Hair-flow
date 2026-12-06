package dev.waveyhairreborn.physics;

/** Small immutable vector type; independent of Minecraft rendering classes. */
public record Vec3(double x, double y, double z) {
    public static final Vec3 ZERO = new Vec3(0, 0, 0);
    public Vec3 add(Vec3 o) { return new Vec3(x + o.x, y + o.y, z + o.z); }
    public Vec3 subtract(Vec3 o) { return new Vec3(x - o.x, y - o.y, z - o.z); }
    public Vec3 multiply(double s) { return new Vec3(x * s, y * s, z * s); }
    public double lengthSquared() { return x*x + y*y + z*z; }
    public double length() { return Math.sqrt(lengthSquared()); }
    public Vec3 normalized() { double n = length(); return n < 1.0e-9 ? ZERO : multiply(1.0 / n); }
    public static Vec3 lerp(Vec3 a, Vec3 b, double t) { return a.multiply(1-t).add(b.multiply(t)); }
}
