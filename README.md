# WallsSight-1.8.9-v1.0 (Forge)

A fresh Forge 1.8.9 recreation based on the earlier WallSight feature history.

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
1. Create a GitHub repository and upload the contents of this folder.
2. Open **Actions** and run **Build WallsSight Forge 1.8.9** (or push a commit).
3. Open the completed workflow run.
4. Download the `WallsSight-Forge-1.8.9-v1.0` artifact.
5. Put the resulting JAR in the Forge 1.8.9 `mods` folder.

## Important notes
- This is a new Forge implementation, not a direct port of the missing Fabric source archive.
- The previous Fabric KnockbackGuard behavior is not included in this first Forge recreation.
- The 128-block setting is a client render limit. It cannot make the server send entities that its own tracking/view-distance rules do not send.
- This project has not been compiled or tested in a Minecraft 1.8.9 runtime in this environment. Use the GitHub Actions build result as the first compile check; share the full log if it fails.
