# LumenAutopilot

![LumenAutopilot](docs/thumbnail.png)

**Report issues to:** https://github.com/lumenmcsmp/LumenAutopilot/issues

**This mod requires [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) and [LumenUI](https://github.com/lumenmcsmp/LumenUI).** Mod Menu is optional (settings also open with the toggle key when not flying).
***

This is a fork of MBrinks2239's fork of TheMegax's implementation of the mod. However, TheMegax quit the project. HumanoidSandvichDispenser and R4z0rX contributed to the 1.20 implementation. Many people were involved, so check the mod author list for a full list of contributors.

Here is the link to TheMegax's mod page: [https://www.curseforge.com/minecraft/mc-mods/elytra-autopilot](https://www.curseforge.com/minecraft/mc-mods/elytra-autopilot).

## How to Use
Press the assigned key (assign it in Controls) while flying at a sufficient altitude to enable 'Auto Flight'. In Auto Flight mode, the mod will adjust your pitch between ascending and descending, resulting in a net altitude gain.

To open the config screen and enable Mod Menu, go into the mod menu and open the configuration screen there. 

## Flight modes
Pick the mode in the settings or with `/lumenui autopilot mode <saving|fast>`. It applies to the toggle key, `/lumenui autopilot flyto`/`takeoff` and "Fly to..." from LumenWaypoints.
- **Firework Saving**: climbs and dives to gain net altitude with very few rockets.
- **Fast Travel** (default): holds a configurable altitude and fires a rocket every configurable number of ticks to arrive as fast as possible. Settings: *Fast Travel altitude*, *rocket interval* (ticks), *max pitch* and *minimum rockets*. Rockets stop near the destination so it can land. If fewer rockets than the minimum are left in your inventory, the flight continues in Firework Saving.

## Camera Decoupling
Enable **Camera Decoupled** in the config to look around freely while Auto Flight is flying for you.
- During `/lumenui autopilot flyto` the autopilot owns the heading, so both yaw and pitch are free.
- In plain Auto Flight the mouse still steers your heading, so only pitch is decoupled.

The free camera overrides the camera rotation directly (`Camera.alignWithEntity` → `Camera.setRotation`), so it stays rock solid instead of having to fight Minecraft's per-tick rotation interpolation. Your player rotation is never touched, which means flight control and the server-side rotation are unaffected by free look.

## Commands
Everything lives under `/lumenui autopilot`. A waypoint name is any waypoint of your current dimension from [LumenWaypoints](https://github.com/lumenmcsmp/LumenWaypoints) (tab-completion lists them; use quotes for names with spaces). Coordinates always work, with or without LumenWaypoints.

### /lumenui autopilot flyto
**Syntax:** `/lumenui autopilot flyto <waypoint>` or `/lumenui autopilot flyto X Z`

While flying, automatically fly to the waypoint or coordinates. When near the destination, the mod will attempt to slow you down by circling around the target to avoid fall damage. You can disable this at any time by turning off Auto Flight or toggling the setting in the config.

### /lumenui autopilot takeoff
**Syntax:** `/lumenui autopilot takeoff` or `/lumenui autopilot takeoff <waypoint>` or `/lumenui autopilot takeoff X Z`

If you have an Elytra equipped and fireworks in either your main or off-hand, this command will launch you upwards to a configurable height (default: 180 blocks) before activating Auto Flight. If a destination is given, it then uses `flyto` to navigate there automatically.

### /lumenui autopilot land
**Syntax:** `/lumenui autopilot land`

While flying, use this command to force a landing at any time. Useful for quickly returning to the ground!

### Risky Landing
Disabled by default but can be enabled in the config. When active, this setting modifies the landing behavior to a riskier approach, nosediving until the last moment before pulling up. Not recommended for laggy servers or clients!

### /lumenui autopilot stop
**Syntax:** `/lumenui autopilot stop`

Cancels take-off or auto flight and gives control back to you.

## Fly to from LumenWaypoints
With LumenWaypoints 1.11.0 or newer, its waypoint list gets a **Fly to...** dropdown (waypoints of your current dimension, nearest first) and a **Stop** button. Picking a waypoint takes off if you are on the ground (equipped elytra, fireworks in hand and a clear sky above are required, as with `/lumenui autopilot takeoff`), flies there and lands. Flights started this way always land at the destination, even if Auto Landing is off in the config.

## LumenWaypoints connection
LumenAutopilot reads your waypoints through the small public API of LumenWaypoints (1.11.0 or newer). It is optional: without it, `/lumenui autopilot flyto X Z` still works and a waypoint name just tells you to install LumenWaypoints. Waypoints saved in another dimension are not flown to; the mod tells you which dimension they are in. (If you enabled the Overworld/Nether x8 conversion in LumenWaypoints, converted coordinates are used.)

## Differences from the original
- All commands moved under `/lumenui autopilot`; the old `/flyto`, `/takeoff`, `/land` and `/flylocation` are gone.
- The built-in fly-locations list and the Xaero Minimap support were removed in favour of LumenWaypoints.
- Mod id `lumenui autopilot` (conflicts with the original `elytraautopilot` and the old `openautopilot`, and is marked as breaking both).

## Changelog
### 1.7.2
- Fix: a pending destination no longer survives a cancelled or aborted take-off, death or leaving the world, so a later take-off cannot head to old coordinates
- Fix: a take-off in progress stops if you die, respawn or change world
- Fix: a mistyped landing sound id crashed the game at the moment of landing
- Fix: crash with *Ground check ticks* above 1200
- Fix: a broken settings file crashed the game on start (now left alone, with a copy in `.broken`)
- Fix: with *Elytra auto swap* on, take-off was refused when the only elytra was already equipped
- The third person camera is given back when leaving the world; "Ready" in the HUD is translated
### 1.7.1
Keybinds are now unbound by default; assign them in Controls.
### 1.7.0
Renamed from OpenAutopilot (mod id `openautopilot`) to LumenAutopilot. Java package is now `dev.lumenmc.autopilot`; depends on LumenUI 0.3.0 and LumenWaypoints 1.11.0 (optional). The settings file moves to `config/lumenautopilot.json`: the old `fabric-elytra-autopilot.json` is copied once on first start and left in place. Translation and keybind ids changed namespace, so custom key bindings reset and saved LumenUI button positions are lost. Report issues to the new repo URL after the repo rename.

## Building
`./gradlew build`. `libs/lumenwaypoints-*.jar` is a compile-only copy of LumenWaypoints used for its API; update it when the API changes.

## License and credits
GPL-3.0, like the original. This is a fork of [MBrinks2239/fabric-elytra-autopilot](https://github.com/MBrinks2239/fabric-elytra-autopilot), itself based on TheMegax's Elytra AutoPilot; see the author list in `fabric.mod.json`.
