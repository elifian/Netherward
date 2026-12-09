# Infernal Compass

The compass that opens the Nether, its four parts, and how its needle behaves.

## Parts and recipe

The **Infernal Compass** is crafted from the **Black Rim**, **Bone Needle**, **Blood Stone** and **Soul Seal**, shapeless, in any order. Where the parts lie is in [Getting Started](Getting-Started.md).

![The compass name decoding above the hotbar](../images/infernal-compass/title.png)

The compass name is written in infernal glyphs that decode into letters, in the tooltip and above the hotbar when the compass is selected (the picture shows it mid-decode). The client setting `runeTitle` turns this off, and `tooltipFrame` turns off the infernal frame around the tooltips of the compass and its parts.

## The needle

The needle works only in the Nether. Elsewhere it spins.

- When the player enters the Nether through a portal, the compass binds the arrival point.
- When the player leaves the Nether through a portal, the compass binds the portal the player stepped into (the one in the Nether), so on the next visit the needle points back to it.

Each new portal trip rebinds the target of every compass the player carries. A compass that has never seen a portal trip has nothing to point at. With the server setting `trackLastPortal` off, the target is cleared and the needle always spins. Travel that does not use a portal, such as a command, binds nothing.

## Where it counts

The compass counts as carried when it lies anywhere in the main inventory, in an armor slot, in the offhand, or in the belt slot of Curios (NeoForge) or Accessories (Fabric). Nothing has to be held in hand. The compass fits the belt slot through item tags that the mod ships, see [Data Files](Data-Files.md).

## What it survives

The compass and all four parts are fire resistant, like netherite, and survive explosions. The items listed in the item tag `netherward:explosion_resistant` are not destroyed by blasts; a datapack can add more items to it.

## Bound soul

A compass can hold the soul of another player when damnation is on. The tooltip then shows the name of the bound soul. See [Damnation](Damnation.md).

See also: [Sealed Gate](Sealed-Gate.md), [Data Files](Data-Files.md)
