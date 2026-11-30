# WallsSight-1.8.9-v1.0 (Forge)

A Forge 1.8.9 recreation of the earlier WallSight feature history.

## Target

- Minecraft Java 1.8.9
- Minecraft Forge 11.15.1.2318
- Java 8
- ForgeGradle 2.1 / Gradle 4.10.3

## Included

- Right Shift opens the settings screen.
- Master enable toggle.
- Player, hostile-mob and container highlighting toggles.
- Configurable 8–128 block radius (default 128).
- Persistent `config/wallsight.json`.
- Client-side rendering only; no server mod required.

## Build on GitHub

The **Build Wallsight Forge 1.8.9** workflow runs on pushes to `main` and can also be started from **Actions** with **Run workflow**. It builds with Java 8 and uploads an Actions artifact named **Wallsight-1.8.9-forge**. The artifact contains `Wallsight-1.8.9-forge.jar`.

Download the artifact from a completed workflow run and place the JAR in the Forge 1.8.9 `mods` folder.

## Important notes

- This is a new Forge implementation, not a direct port of the missing Fabric source archive.
- The previous Fabric KnockbackGuard behavior is not included in this Forge recreation.
- The 128-block setting is a client render limit. It cannot make the server send entities that its own tracking/view-distance rules do not send.
- The first successful Actions run is the compile check; the build does not verify in-game behavior.
