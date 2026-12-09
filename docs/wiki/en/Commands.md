# Commands

All commands live under `/netherward` (alias `/nw`) and need operator permission (level 2). They need no compass and ignore the `damnation` setting. Targets use the usual selectors (`@p`, `@a`, names).

| Command | Effect |
| --- | --- |
| `/netherward damn <targets>` | Send each target into the Nether, binding the soul with no compass |
| `/netherward recall <players>` | Bring each listed player's soul home |
| `/netherward cooldown reset [targets]` | Recover the compasses in the targets' inventories |
| `/netherward souls` | List every soul Hell holds |

## damn

`<targets>` are online players. A target that Hell would refuse (dead, in spectator mode, already in the Nether, already bound) gets a failure message with the reason, and the others still go. Unlike a compass, the command does not check PvP, teams or creative mode. A soul taken this way is released by `recall`, by death, or by a teleport out of the Nether, see [Damnation](Damnation.md).

```
/netherward damn @p
```

## recall

`<players>` are game profiles, so a name works while the player is offline: the soul is then delivered home when the player joins. A player Hell is not holding gets the message "Hell is not holding <name> right now".

```
/netherward recall Steve
```

## cooldown reset

Clears the recovery of every Infernal Compass in the target's inventory and answers "Compasses recovered: N". Without targets it works on the player running the command.

```
/netherward cooldown reset @a
```

## souls

Lists "Souls in Hell: N" and one line per soul: the name, the dimension and coordinates the soul was taken from, or the place it is returning to. With no souls it answers "Hell holds no souls".

```
/netherward souls
```

See also: [Configuration](Configuration.md), [Damnation](Damnation.md)
