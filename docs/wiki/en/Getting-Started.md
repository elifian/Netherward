# Getting Started

What to install, how to get the Infernal Compass, and what the mod does on its own.

## Installing

The jar for the right loader goes into `mods`, on the client and on the server.

| Minecraft | Loaders |
| --- | --- |
| 1.21.1 | NeoForge (21.1 or newer), Fabric (loader 0.16.0 or newer) |

On Fabric, Fabric API is required. Optional mods:

- Curios (NeoForge) or Accessories (Fabric): the compass can sit in the belt slot, see [Infernal Compass](Infernal-Compass.md).
- Tooltip Overhaul: the mod disables its tooltip for the compass and its parts, so the Netherward frame shows. See [Data Files](Data-Files.md).
- EMI: the Netherward frames show in the item list and in recipe screens.

## What changes at once

The Nether is sealed. A player who steps into a Nether portal without an Infernal Compass is refused, see [Sealed Gate](Sealed-Gate.md). Leaving the Nether is never blocked. Both sides of a portal trip play a vision of hell, see [Portal Crossing](Portal-Crossing.md).

## Getting the compass

The **Infernal Compass** is crafted from four parts, shapeless, in any order: **Black Rim**, **Bone Needle**, **Blood Stone** and **Soul Seal**.

Each part has a 1 in 80 chance (1.25%) to appear as one extra item in the chests of its own structures:

| Part | Where to look |
| --- | --- |
| Black Rim | Buried treasure, big and small underwater ruins |
| Bone Needle | Ancient City, including the ice box chests |
| Blood Stone | Trial Chambers reward vaults, all reward tables including the ominous ones |
| Soul Seal | Jungle temples, desert pyramids |

The chance is one roll per chest opened for the first time. A server can turn the loot off with `lootParts`, see [Configuration](Configuration.md); parts then have to be given by other means.

## Settings

Both files live in `config/netherward/` and are picked up without a restart. Every setting is listed in [Configuration](Configuration.md).

See also: [Infernal Compass](Infernal-Compass.md), [Sealed Gate](Sealed-Gate.md), [FAQ](FAQ.md)
