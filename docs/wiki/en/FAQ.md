# FAQ

**What is needed?**
Netherward alone. On Fabric, Fabric API too. Curios (NeoForge) and Accessories (Fabric) are optional and add the belt slot.

**Which versions?**
Minecraft 1.21.1 with NeoForge or Fabric.

**Client or server?**
Both. The server refuses the trip and moves the player; the client draws the notice, the vision of hell and the rune title.

**Does the needle point anywhere in the Overworld?**
No. It points only in the Nether, at the portal last used there; in other dimensions it spins. See [Infernal Compass](Infernal-Compass.md).

**Where are the compass parts?**
In chests: Black Rim in buried treasure and underwater ruins, Bone Needle in the Ancient City, Blood Stone in Trial Chambers reward vaults, Soul Seal in jungle temples and desert pyramids. Each chest has a 1 in 80 chance. See [Getting Started](Getting-Started.md).

**Can the chance be changed?**
No. `lootParts` only turns the parts in chests on or off. Operators can give the parts with `/give`.

**Can vanilla access to the Nether stay while the compass and the vision remain?**
Yes: `blockNether` set to `false`. See [Sealed Gate](Sealed-Gate.md).

**Can a player get stuck in the Nether without a compass?**
No. Leaving the Nether is never blocked. The only exception is a soul held by another player's compass, see [Damnation](Damnation.md).

**Does the compass burn or blow up?**
No. The compass and its parts are fire resistant and survive explosions. Add items to `#netherward:explosion_resistant` to protect more of them, see [Data Files](Data-Files.md).

**The compass is in the belt slot, does it count?**
Yes, in the Curios belt slot on NeoForge and the Accessories belt slot on Fabric. It also counts in the main inventory, armor slots and the offhand.

**How to turn off the flashing vision for one player?**
The client setting `hellVision` set to `false` gives that player the vanilla loading screen. See [Portal Crossing](Portal-Crossing.md).

**How to turn damnation on?**
`damnation` set to `true` in the server config. It is off by default. See [Damnation](Damnation.md).

**A player is held in the Nether and cannot leave. What to do?**
Use the compass that holds the soul, or run `/netherward recall <player>`. Death also releases the soul. See [Commands](Commands.md).

**Why did a birthday panel appear?**
It greets players on a developer's birthday, once a day. `birthdayNotice` turns it off, see [Configuration](Configuration.md).

**Does it work with Tooltip Overhaul and EMI?**
Yes. Tooltip Overhaul is told to leave the compass and its parts to the Netherward frame, and EMI shows the frames in the item list and recipe screens.
