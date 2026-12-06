# Wavey Hair Reborn — development prototype

Client-side Fabric project targeting **Minecraft 26.2**. This is the first engineering milestone, not a finished playable hair mod yet.

## Included in this milestone

- Fabric client entrypoint and config bootstrap.
- Independent Verlet-chain physics core (`VerletStrand`) with a pinned root, bounded timestep, damping, gravity, constraint passes, and a gentle rest-pose correction.
- Config file at `.minecraft/config/wavey-hair-reborn.properties`.
- Fabric/Loom build configuration for the 26.2 toolchain.

## Not implemented yet (important)

- No player-renderer integration: the physics core is not yet drawn on the player model.
- No in-game skin-mask editor or hair preset UI.
- No live-skin-change event bridge for Quick Skin or other skin managers.
- No compatibility adapters for Figura, Customizable Player Models, or other animation/render mods.

These require version-specific renderer hooks and testing against the exact mods. This scaffold deliberately avoids fragile mixins until the rendering path is verified, rather than claiming compatibility that has not been tested.

## Toolchain

- Minecraft 26.2
- Java 25
- Fabric Loader 0.19.3
- Fabric API 0.161.0+26.2
- Fabric Loom 1.17.1 / Gradle 9.5.1

## Build

Install JDK 25 and Gradle 9.5.1, then run from this directory:

```bash
gradle build
```

The output jar will be in `build/libs/`.

## Configuration

The config is generated on first launch. Supported initial properties:

- `enabled`
- `segments` (2–24)
- `segmentLength`
- `damping`
- `gravity`
- `stiffness`

## Planned milestones

1. **Renderer prototype:** draw one test strand on the local player and remote players using a renderer hook compatible with 26.2.
2. **Skin editor:** paint/select skin pixels or UV regions, assign them to hair strands, live preview, save JSON presets.
3. **Motion integration:** sample player movement/rotation and feed stable local-space acceleration into the solver; interpolate render positions.
4. **Skin refresh compatibility:** detect skin texture/resource changes and rebuild hair masks without reconnecting.
5. **Compatibility layer:** optional adapters for animation/render mods; graceful fallback when another mod owns the player model.
6. **Portability:** isolate loader-specific entrypoints so NeoForge support can be added without rewriting the physics core.

## License

MIT for this original prototype code. Minecraft and Fabric remain the property of their respective owners.
