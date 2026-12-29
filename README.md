# Crosshair Bobbing (UNOFFICIAL) — Fabric 1.21.1

An unofficial client-side port of [Crosshair Bobbing by Krash220](https://www.curseforge.com/minecraft/mc-mods/xbob) for Minecraft 1.21.1 and Fabric.

## Alpha 2

Replace the Alpha 1 JAR with version 1.0.1. This fixes a recursive call to GameRenderer.getFov observed in a Fabric Loom client. An isolated 1.21.1 client entered a world and recorded changing crosshair transforms during scripted movement, sneaking and item switching. Optional integrations and multiplayer remain untested.

## Features

- Moves the crosshair with enabled view bobbing and camera tilt.
- Adds crosshair animations for sneaking, changing held items, bow and trident use, crossbow charging, eating and drinking, attacks, and critical hits.
- Includes the original toggleable settings through Mod Menu. Without Mod Menu, settings remain available in `config/xbob.json`.
- Keeps Camera Overhaul integration optional and loads its callback reflectively when a compatible version is present.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.15 or newer
- Java 21 or newer
- Fabric API is not required by the port itself.
- Mod Menu is optional and only required for the settings screen.

## Upstream and license

The port is based on the GPL-3.0-only source from [Krash220/CrosshairBobbingMod](https://github.com/Krash220/CrosshairBobbingMod), upstream commit `67608daea2e8c2c24cee91a595412f8b295c4f91`. The complete GPL-3.0 license is included in [`LICENSE`](LICENSE).

This is an unofficial compatibility port and is not affiliated with or endorsed by the original author.

## Build

Run `gradlew.bat build` with Java 21. The remapped mod JAR is written to `build/libs/`.

The 1.21.1 client integration was adapted from the upstream Fabric 1.20.2 implementation. Camera Overhaul remains optional: when its callback API is absent or incompatible, the port disables that integration and keeps native Minecraft view bobbing and camera tilt.

Porting and compatibility work were completed with AI assistance.
