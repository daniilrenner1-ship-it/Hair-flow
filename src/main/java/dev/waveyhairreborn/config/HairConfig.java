package dev.waveyhairreborn.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** User-tunable defaults. Hair masks and per-player presets will be added in the editor milestone. */
public final class HairConfig {
    public boolean enabled = true;
    public int segments = 8;
    public double segmentLength = 0.11;
    public double damping = 0.92;
    public double gravity = 2.4;
    public double stiffness = 0.12;

    public static HairConfig load(Path path) {
        HairConfig c = new HairConfig();
        if (!Files.exists(path)) { c.save(path); return c; }
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(path)) {
            p.load(reader);
            c.enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            c.segments = clamp(Integer.parseInt(p.getProperty("segments", "8")), 2, 24);
            c.segmentLength = clamp(Double.parseDouble(p.getProperty("segmentLength", "0.11")), 0.02, 0.5);
            c.damping = clamp(Double.parseDouble(p.getProperty("damping", "0.92")), 0.5, 0.999);
            c.gravity = clamp(Double.parseDouble(p.getProperty("gravity", "2.4")), 0.0, 20.0);
            c.stiffness = clamp(Double.parseDouble(p.getProperty("stiffness", "0.12")), 0.0, 1.0);
        } catch (Exception ignored) {
            // Keep safe defaults if the config is malformed; don't crash the client.
        }
        return c;
    }

    public void save(Path path) {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("segments", Integer.toString(segments));
        p.setProperty("segmentLength", Double.toString(segmentLength));
        p.setProperty("damping", Double.toString(damping));
        p.setProperty("gravity", Double.toString(gravity));
        p.setProperty("stiffness", Double.toString(stiffness));
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) { p.store(writer, "Wavey Hair Reborn client configuration"); }
        } catch (IOException ignored) { }
    }

    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
    private static double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }
}
