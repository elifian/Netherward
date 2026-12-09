# Changelog

## 1.0.1

### Added
- Damnation, off by default (`damnation` in the server config): using the Infernal Compass on another player opens a rift under them, the Nether creeps over the ground around it, and they sink into the real Nether. The spread shows the blocks and relief of the exact spot where the victim lands, and everyone who can see the victim sees the rift.
- The compass holds the taken soul. Using it again brings the player back the same way, with the Overworld spreading around the rift. Nether portals will not let a held soul out; death or a teleport by command or another mod releases it.
- `damnationCooldownMinutes` (default `60`): how long a compass recovers after taking a soul. Releasing a soul is never delayed.
- The landing spot is searched near the scaled coordinates in the Nether; when there is no open space, a small netherrack room is carved out.
- Held souls are stored with the world, so a victim who logs out stays bound, and a returning soul that was offline is delivered home on join.
- `/netherward` command (alias `/nw`, permission level 2): `damn`, `recall`, `cooldown reset` and `souls`. Commands need no compass and ignore the `damnation` switch.
- A custom crossing sound replaces the vanilla portal travel sound, with a hellish hum while standing in the portal. Client option `hellTravelSound`.
- A faint glimpse of the vision while standing in a Nether portal.
- The compass and its parts survive fire, lava and explosions. Explosion resistance comes from the item tag `netherward:explosion_resistant`, so data packs can add more items.
- Tooltip Overhaul support: the compass and its parts keep their own tooltip frames.
- Client options `tooltipFrame` and `runeTitle` turn off the custom tooltip frame and the rune animation of the compass name.

### Changed
- The compass counts only in the belt slot of Curios and Accessories.
- Compass messages are shown in the same framed panel as the sealed gate notice.
- Mixins rewritten with MixinExtras to reduce conflicts with other mods; supports NeoForge 21.1 and later and Fabric Loader 0.16.0 and later on Minecraft 1.21.1.

### Fixed
- Crash on startup on NeoForge 21.1.265: the HUD mixin failed with "No refMap loaded".
- On Fabric the compass name animation and the crossing vision shader did not load.
- In EMI the compass and its parts now get their tooltip frames in the item list and in recipe screens, and a frame no longer sticks to later tooltips.

## 1.0.0

- First release.
