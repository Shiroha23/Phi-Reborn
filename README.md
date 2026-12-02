# Phi Reborn

English | [简体中文](README.zh-CN.md)

A Minecraft **1.21.1 NeoForge** port of [Phi](https://www.curseforge.com/minecraft/mc-mods/phi) by GDavid, an add-on for Vazkii's [Psi](https://github.com/VazkiiMods/Psi).

**Requires:** NeoForge 21.1.207+ and Psi **1.21.1-110** or newer (Psi 1.21.1-110 changed its APIs; older Psi versions are not supported). Mod id `phi`.

## Features

| Content | Description |
|---|---|
| 86 spell pieces | Psion waves and Psi transfer, shadows, markers, blinks, acceleration and elastic anchors, spirits, early evaluation and reevaluation, vector component storage, text (constants, splitting, case, character codes, number parsing), extra math and vector operators, error propagation, and new connectors (clockwise, counterclockwise, bidirectional, in-out, bridge). |
| Spell Magazines | Hot-swappable alternatives to CAD sockets: basic, large, huge, wide band, increased storage, bulk storage, smart (reselects the first slot when a loopcast ends) and compound (casts up to 3 spells at once). |
| Magic Processing Unit | Casts its spell automatically, powered by Psi transfer projectiles, with redstone modes. Works with Vector/Text Storage Units, Text Displays, CAD Holders, Spell Storage and Data Cables. |
| Machines | Spell Display, Psionic Infusion Laser, Psimetal Crusher, Psion Distillation Chamber. |
| Items | Blood Converter (a battery that reduces overflow damage), Spirit Summoning Talisman, Psionic Dust (ore in the End), Psionized Netherite Plate. |

### Differences from the original

- Psi now defines piece groups as datapack data and a piece can belong to only one group, so Phi pieces that used to sit in Psi's own groups are in Phi groups (movement, block works, misc tricks, entities intro).
- Magazine and Blood Converter stats come from Psi's `cad_component` data, like Psi's own components.
- Simplified Chinese translation added.

## Building

Requires JDK 21.

```
./gradlew build
./gradlew runGameTestServer   # GameTests (headless)
./gradlew runVisualTest       # opens the client, screenshots Phi's blocks and GUIs to run/screenshots, then quits
```

The jar is written to `build/libs`. Test code lives in `src/gametest` and is not part of the jar.

## License

[LGPL-3.0-or-later](LICENSE), same as the original Phi. LGPL-3.0 adds terms to the GPL-3.0, whose text is in [COPYING](COPYING).
