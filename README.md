# Studio Actors (free, original addon for Flashback)

Adds keyframed **actors** to a replay after it was recorded. Target: Minecraft 1.21.1, Fabric (also loads through Sinytra Connector on NeoForge 1.21.1).
Written from scratch; contains no code from Flashback or Flashback Studio.

## How it works
- A mixin draws an **Actors** window inside Flashback's editor (just before its ImGui frame ends).
- Each actor is a list of keys (tick, position, yaw). Press "Key at camera" at different ticks to lay out a path.
- Every client tick, a fake player is spawned or moved in the replay's client world from the replay tick. Data is saved per replay in `.minecraft/flashback/studio_actors/<replay-uuid>.json`.

## Build
1. Install JDK 21 and Gradle (8.8+). Run `gradle wrapper` once, then `./gradlew build`.
2. Copy Flashback for 1.21.1 (0.39.9+) to `libs/flashback.jar` before building.
3. Output: `build/libs/studio-actors-0.1.0.jar`. Put it in `mods/` next to Flashback and Fabric API.

## Status: UNTESTED
Written without being able to compile or launch Minecraft. Expect small fixes on first build. Known gaps:
- Actors use default skins (no skin lookup yet) and have no animation beyond walking motion.
- Not yet verified that actors render in video **exports** (they are client-side entities; export may need a per-frame update).
- Equipment, poses, undo and timeline integration are not implemented.
- Relies on Flashback internals (`ReplayUI.drawOverlayInternal`, `Flashback.getReplayServer`). Pinned to the 1.21 branch (0.39.9); other versions may differ.

## Free automatic builds (GitHub Actions)
Push this folder to a GitHub repo. Every push runs `.github/workflows/build.yml`, which downloads Flashback for 1.21.1 from Modrinth (it is never stored in the repo), builds the mod, and uploads the jar.
Open the repo's **Actions** tab, then the latest run: download the jar under **Artifacts**, or copy the red error lines to get them fixed.
