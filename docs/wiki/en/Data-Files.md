# Data Files

Every file Netherward reads or writes outside the config folder. `<world>` is the world folder.

## Datapack

| File | Contents |
| --- | --- |
| `data/netherward/recipe/infernal_compass.json` | The compass recipe: shapeless, the four parts, result `netherward:infernal_compass` |
| `data/netherward/tags/item/explosion_resistant.json` | Items that explosions do not destroy |
| `data/curios/tags/item/belt.json` | Lets the compass into the Curios belt slot |
| `data/accessories/tags/item/belt.json` | Lets the compass into the Accessories belt slot |
| `data/netherward/curios/entities/player.json` | Gives the player the Curios belt slot |

`/reload` swaps them. The recipe is an ordinary recipe file, so a datapack can replace it under the same path.

### Tags

| Tag | Shipped values | Use |
| --- | --- | --- |
| `#netherward:explosion_resistant` (item) | The compass and its four parts | Item entities with these items survive explosions; add more items to protect them too |
| `#curios:belt` (item) | `netherward:infernal_compass` | The compass fits the Curios belt slot (NeoForge) |
| `#accessories:belt` (item) | `netherward:infernal_compass` | The compass fits the Accessories belt slot (Fabric) |

Both belt tags have `replace` set to `false`, so they add to the tags of the other mods.

## Loot

The compass parts are added to vanilla chest tables by the mod, not by a data file; the chance is fixed at 1 in 80 per table, and the server setting `lootParts` turns it off. Each listed table gets one extra pool with one roll: the part at weight 1 against an empty entry at weight 79.

| Part | Loot tables (`minecraft:chests/...`) |
| --- | --- |
| Black Rim | `buried_treasure`, `underwater_ruin_big`, `underwater_ruin_small` |
| Bone Needle | `ancient_city`, `ancient_city_ice_box` |
| Blood Stone | `trial_chambers/reward`, `trial_chambers/reward_common`, `trial_chambers/reward_rare`, `trial_chambers/reward_unique`, `trial_chambers/reward_ominous`, `trial_chambers/reward_ominous_common`, `trial_chambers/reward_ominous_rare`, `trial_chambers/reward_ominous_unique` |
| Soul Seal | `jungle_temple`, `desert_pyramid` |

## Resource pack

| File | Contents |
| --- | --- |
| `assets/netherward/tooltipoverhaul/custom_frames.json` | Tooltip Overhaul frame rule for the compass and its parts |

The file declares one frame, `netherward_infernal_compass`, for the compass and the four parts with `disableTooltip` on and priority 1000. Tooltip Overhaul then draws no tooltip of its own for these items and Netherward draws the infernal frame instead (client setting `tooltipFrame`). The file is read only when Tooltip Overhaul is installed.

## World file

`<world>/netherward/birthdays.json` remembers which players already saw the birthday notice. It is a JSON object from player UUID to the date shown:

```
{
    "00000000-0000-0000-0000-000000000000": "2026-05-15"
}
```

A notice shows once per player per day. The mod writes the file; deleting it lets the notice show again the same day. The birthdays themselves are fixed in the code (May 15 and October 30) and the notice is switched by `birthdayNotice`, see [Configuration](Configuration.md).

Held souls are stored in the world data under the name `DamnedSouls`; see [Damnation](Damnation.md).

See also: [Getting Started](Getting-Started.md), [Infernal Compass](Infernal-Compass.md)
