package dev.waveyhairreborn;

import dev.waveyhairreborn.config.HairConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

/** Client entry point. Rendering hooks are intentionally kept separate from the physics core. */
public final class WaveyHairRebornClient implements ClientModInitializer {
    public static final String MOD_ID = "wavey_hair_reborn";
    private static HairConfig config;

    @Override
    public void onInitializeClient() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("wavey-hair-reborn.properties");
        config = HairConfig.load(configPath);
    }

    public static HairConfig config() {
        return config;
    }
}
