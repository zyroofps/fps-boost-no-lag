# FarmFPS 1.0.0 (Fabric, Minecraft Java 26.3, client only)

**Status:** the pure decision logic is compiled and tested. The Minecraft-facing code has NOT been
compiled or run in game yet. The first build is the first real check.

## Build the JAR
Option A (nothing to install): create a GitHub repo, upload these files (keep `.github`),
open the Actions tab, wait for "build", download the `farmfps-jar` artifact and unzip it.

Option B: install JDK 25, then run `./gradlew build` (Windows: `gradlew.bat build`).
The JAR is in `build/libs/` (use the one without `-sources`).

## Install
Install Fabric Loader 0.20.1+ for 26.3, then put Fabric API and the FarmFPS JAR in `mods/`.
The server needs nothing. Check your server's rules on client mods. Press **O** for settings.

## What it does
* Draws at most N entities of the same item (same components) per block. Every item type in every
  block stays visible. Items within 3 blocks of the camera, named and glowing entities are always drawn.
* Draws one model instead of up to five per stack beyond a range.
* Skips dropped-item shadows beyond a range.
* Hides far items and far mobs; dynamic visibility shortens the ranges when FPS is below target.

It does not merge, delete or move items, send packets, or skip entity ticks. It cannot fix server lag.

## Test in game
1. In a creative test world, run repeatedly (full stacks cannot merge):
   `/summon item ~3 ~1 ~ {Item:{id:"minecraft:bamboo",count:64},Age:-32768,PickupDelay:32767}`
   For thousands, call it from a repeating command block for a short time.
2. Open the menu. All three "Active hooks" should read ON. An OFF hook means that feature
   did not attach and needs fixing (check `latest.log`).
3. Turn V-Sync off, max framerate unlimited. Compare FPS from the same spot with
   "Entity optimization" ON and OFF.

Extra settings in `config/farmfps.properties`: nearRadius, targetFps, farmItems (restart after editing).
