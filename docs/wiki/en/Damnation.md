# Damnation

A compass holder drags another player into the Nether, and the compass holds the soul until it is used again. Off by default.

## Turning it on

The server setting `damnation` is `false` by default. With it on, using an Infernal Compass on another player takes the player's soul. Operators can do the same by command without the setting and without a compass, see [Commands](Commands.md).

## Taking a soul

The holder right-clicks the compass on another player. Hell takes the soul only when all of this holds:

- the holder is allowed to harm the victim (PvP is on, the teams allow it);
- the victim is alive, not in creative or spectator mode, and not already in the Nether;
- the victim is not already bound by some compass;
- the compass holds no soul yet;
- the compass has recovered from its last soul.

Otherwise a notice says why:

| Notice | Cause |
| --- | --- |
| Hell will not take this soul | The victim cannot be harmed by the holder, or is in creative or spectator mode, or is dead |
| This soul already belongs to Hell | A compass already holds the victim |
| This soul is already in the Nether | The victim is in the Nether |
| The compass already holds a soul | The compass has to release its soul first |
| The compass is recovering | The cooldown has not run out; the notice shows the minutes left |

## What happens

A rift opens under the victim. The Nether creeps over the ground around it, showing the blocks and relief of the exact spot where the victim will land, and the victim sinks in. Everyone who can see the victim sees the rift; it is drawn on the clients only and changes no blocks. The victim then goes through the vision of hell, see [Portal Crossing](Portal-Crossing.md), and after arriving sees a reddish vignette instead of darkness and slowness.

The soul stays bound to that compass, and the tooltip shows its name.

## Landing

The landing spot is the victim's coordinates scaled into the Nether, as a portal would scale them. The mod searches within 16 blocks for an open space 5 by 5 and 4 high on a sturdy floor above the lava sea that is not magma. When there is none, it carves a room of 5 by 5 by 4 with a netherrack floor.

## Cooldown

After taking a soul, that compass recovers for `damnationCooldownMinutes` (60 by default), counted per compass, not per player. Using the compass during that time shows a notice with the minutes left. Releasing a soul is never delayed. `/netherward cooldown reset` recovers compasses at once.

## Releasing the soul

The holder right-clicks the compass in the air while it holds a soul, and the victim returns the same way, with the Overworld spreading over the ground around the rift. The victim comes back to the place and dimension the victim was taken from.

- If the victim is offline, the notice "The soul does not answer" shows and nothing happens.
- If the soul is already gone, the compass clears its binding: "The soul has left the compass".
- Death releases the soul. So does a teleport out of the Nether by command or by another mod.

## While held

A held player cannot leave the Nether through a portal: "Hell holds your soul. Only the compass can release you". Travel inside the Nether is free.

Souls are stored with the world. A victim who logs out stays bound; one who logs in outside the Nether while held is sent back. A returning soul that was offline is delivered home on join.

See also: [Infernal Compass](Infernal-Compass.md), [Commands](Commands.md), [Configuration](Configuration.md)
