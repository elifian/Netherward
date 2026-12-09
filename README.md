<div align="center">
<img src="docs/page/images/logo.png" alt="Netherward"/>

<img src="https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=for-the-badge" alt="Minecraft 1.21.1"/> <img src="https://img.shields.io/badge/Loaders-NeoForge%20%7C%20Fabric-DF8A3A?style=for-the-badge" alt="NeoForge and Fabric"/>

<a href="common"><img src="https://img.shields.io/badge/Java-4.5k%20lines-7A2E2E?style=for-the-badge" alt="4.5k lines of Java"/></a> <a href="https://github.com/elifian/Netherward/wiki/Home"><img src="https://img.shields.io/badge/Wiki-B5452E?style=for-the-badge" alt="Wiki"/></a>

<img src="https://img.shields.io/badge/English-3F3D42?style=for-the-badge" alt="English"/> <a href="README.ru.md"><img src="https://img.shields.io/badge/%D0%A0%D1%83%D1%81%D1%81%D0%BA%D0%B8%D0%B9-98938F?style=for-the-badge" alt="Русский"/></a>

<h2>The Nether is sealed until you carry the Infernal Compass.</h2>

<h3>Portals still light, but they take you nowhere without the compass. Its four parts lie in the loot of Overworld structures, so reaching the Nether becomes a journey of its own.</h3>

<img src="docs/page/images/compass.png" alt="The Infernal Compass"/>

<img src="docs/page/images/shot_compass.png" alt="The Infernal Compass name decoding above the hotbar"/>

<h3>Put the Black Rim, Bone Needle, Blood Stone and Soul Seal into a crafting grid in any order. Each part has a chance to appear in chests of its own structures.</h3>

| Part | Where to look |
| --- | --- |
| Black Rim | Buried treasure, underwater ruins |
| Bone Needle | Ancient City |
| Blood Stone | Trial Chambers reward vaults |
| Soul Seal | Jungle temples, desert pyramids |

<h3>When you select the compass, its name appears in infernal glyphs and decodes into English. In the Nether it points to the portal you last used there; in other dimensions the needle spins. The compass and its parts survive fire, lava and explosions.</h3>

<img src="docs/page/images/gate.png" alt="The Sealed Gate"/>

<img src="docs/page/images/shot_gate.png" alt="Entering a portal without the compass"/>

<h3>Without the compass, a Nether portal does nothing. A notice and a sound tell you what is missing. Leaving the Nether is never blocked, so nobody gets stuck on the wrong side. The compass counts anywhere in your inventory, or in the belt slot.</h3>

<img src="docs/page/images/crossing.png" alt="Crossing the Portal"/>

<img src="docs/page/images/shot_crossing.png" alt="The vision of hell while crossing a portal"/>

<h3>Crossing a portal in either direction plays a short vision in place of the vanilla loading screen: the view flickers and floods red in time with a heartbeat, then flashes a burning pentagram ringed by runes before fading to black. Standing in a portal already gives a faint glimpse of it.

</br>

The server moves you only once your screen is fully covered, so the new dimension never pops in mid-effect. Sensitive to flashing images? Turn the vision off for yourself in the client settings.</h3>

<img src="docs/page/images/damnation.png" alt="Damnation"/>

<h3>Off by default; enable <code>damnation</code> on the server. Use the compass on another player: a rift opens under them, the Nether creeps over the ground around it, and they sink into the real Nether. The spread takes the blocks from the exact place the victim will land.

</br>

The soul stays bound to that compass. Using it again brings the player back the same way; Nether portals will not let them out, but death or a teleport by command or another mod frees them. The victim must be alive, in survival or adventure mode, and open to PvP. After taking a soul the compass recovers for <code>damnationCooldownMinutes</code>.

</br>

Operators have <code>/netherward</code> (or <code>/nw</code>) <code>damn &lt;player&gt;</code>, <code>recall &lt;player&gt;</code>, <code>souls</code> and <code>cooldown reset</code>.</h3>

<img src="docs/page/images/accessories.png" alt="Accessories"/>

<h3>On NeoForge the compass fits the Curios belt slot, on Fabric the Accessories belt slot. Both mods are optional.</h3>

<img src="docs/page/images/settings.png" alt="Settings"/>

<h3>Both files live in <code>config/netherward/</code> and are picked up without a restart.</h3>

**Client** (`netherward-client.json5`)

| Option | Default | What it does |
| --- | --- | --- |
| `hellVision` | `true` | Show the vision when crossing a Nether portal and a faint glimpse of it while you stand in one. When off, you see the vanilla loading screen. |
| `hellTravelSound` | `true` | Replace the Nether portal sounds: an infernal hum while you stand in the portal, fading if you step out, and screams of the damned when it takes you. |
| `tooltipFrame` | `true` | Draw the infernal frame around compass and compass part tooltips. |
| `runeTitle` | `true` | Write the compass name in decoding runes, in its tooltip and above the hotbar. |

**Server** (`netherward-server.json5`)

| Option | Default | What it does |
| --- | --- | --- |
| `blockNether` | `true` | Refuse travel to the Nether without an Infernal Compass. |
| `trackLastPortal` | `true` | Point compasses at the last Nether portal used. |
| `hellVision` | `true` | Cross Nether portals through the vision for every player. When off, everyone sees the vanilla loading screen. |
| `sealNotice` | `true` | Show the on-screen notice when travel is refused. |
| `sealSound` | `true` | Play the sealed gate sound when travel is refused. |
| `sealNoticeSeconds` | `5.0` | How long the notice stays on screen, including its fade out. |
| `lootParts` | `true` | Add the compass parts to structure chests. |
| `birthdayNotice` | `true` | Greet players on a developer's birthday. |
| `damnation` | `false` | Let a compass holder drag another player into the Nether by using the compass on them. |
| `damnationCooldownMinutes` | `60.0` | Minutes before a compass can take another soul. Releasing a soul is never delayed. |

<img src="docs/page/images/docs.png" alt="Documentation"/>

<h3>Every setting, the commands, loot tables and tags for data packs are in the <a href="https://github.com/elifian/Netherward/wiki/Home">wiki</a>. Want Netherward in your language? The wiki has a <a href="https://github.com/elifian/Netherward/wiki/Translating">step-by-step guide</a> and a ready kit for the translation.

</br>

To build from source, run <code>./gradlew build</code>. The jars land in <code>build/libs</code>.</h3>

<img src="docs/page/images/faq.png" alt="FAQ"/>

<h3>What do I need?</h3>

Netherward alone. On Fabric, also Fabric API. Curios (NeoForge) or Accessories (Fabric) are optional.

<h3>Client or server?</h3>

Both. The server seals the gate and runs the crossing; the client draws the compass, the notice and the vision.

<h3>Can I keep the vanilla Nether access and only use the compass and the vision?</h3>

Yes. Set `blockNether` to `false`.

<h3>Does it affect the End or other dimensions?</h3>

No. Only travel to and from the Nether is touched.

<img src="docs/page/images/license.png" alt="License"/>

<a href="LICENSE"><img src="https://img.shields.io/badge/License-CC%20BY--NC--SA%204.0-EF9421?style=for-the-badge" alt="CC BY-NC-SA 4.0"/></a>
</div>
