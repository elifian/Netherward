# Configuration

Every client and server setting with its default and effect.

## Files

Both files live in `config/netherward/` and are written with their defaults on the first start. They are JSON5 (comments allowed) and are picked up without a restart: the server file is watched, the client file is checked once a second. A value of the wrong type is ignored and the current setting stays.

- `netherward-client.json5`: the player's own settings;
- `netherward-server.json5`: the settings of the server or singleplayer world.

## Server

`config/netherward/netherward-server.json5`.

| Key | Default | Effect |
| --- | --- | --- |
| `blockNether` | `true` | Refuse travel to the Nether without an Infernal Compass, see [Sealed Gate](Sealed-Gate.md) |
| `trackLastPortal` | `true` | Point compasses at the last Nether portal used; off clears the target, see [Infernal Compass](Infernal-Compass.md) |
| `hellVision` | `true` | Cross Nether portals through the vision for every player; off gives everyone the vanilla loading screen, see [Portal Crossing](Portal-Crossing.md) |
| `sealNotice` | `true` | Show the on-screen notice when travel is refused |
| `sealSound` | `true` | Play the sealed gate sound when travel is refused |
| `sealNoticeSeconds` | `5.0` | Seconds the notice stays on screen, including its fade out; not below 0 |
| `lootParts` | `true` | Add the compass parts to structure chests, see [Data Files](Data-Files.md) |
| `birthdayNotice` | `true` | Greet players on a developer's birthday, see [Data Files](Data-Files.md) |
| `damnation` | `false` | Let a compass holder drag another player into the Nether by using the compass, see [Damnation](Damnation.md) |
| `damnationCooldownMinutes` | `60.0` | Minutes before a compass can take another soul; releasing is never delayed; not below 0 |

## Client

`config/netherward/netherward-client.json5`.

| Key | Default | Effect |
| --- | --- | --- |
| `hellVision` | `true` | Show the vision when crossing a Nether portal and a faint glimpse of it while standing in one; off gives the vanilla loading screen |
| `hellTravelSound` | `true` | Replace the Nether portal sounds: a hum while standing in the portal, screams of the damned when it takes the player |
| `tooltipFrame` | `true` | Draw the infernal frame around the tooltips of the compass and its parts |
| `runeTitle` | `true` | Write the compass name in decoding runes, in its tooltip and above the hotbar |

The vision shows only when `hellVision` is on both on the server and on the client.

See also: [Commands](Commands.md), [FAQ](FAQ.md)
