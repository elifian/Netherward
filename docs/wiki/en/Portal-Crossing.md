# Portal Crossing

What the player sees and hears when a Nether portal takes the player to the other side.

![The vision of hell while crossing a portal](../images/portal-crossing/vision.png)

## The vision of hell

A portal trip to or from the Nether replaces the vanilla loading screen with a short vision. The view flickers and floods red in time with a heartbeat, then a burning pentagram ringed by runes flashes up, and the picture fades to black. The vision belongs to portal travel only; teleporting by command does not trigger it.

While the player stands in a portal, a faint glimpse of the vision already shows (about a third of full strength).

## Timing

The server waits until the player's screen is fully covered and only then moves the player, so the new dimension never pops in mid-effect. The client reports when the screen is covered. If the report never comes, the server moves the player on its own after about 6.6 seconds (32 ticks of wind-up plus 100 ticks of grace).

## Sound

The vanilla portal travel sound is replaced: an infernal hum while the player stands in the portal, fading if the player steps out, and screams of the damned when the portal takes the player. It plays only for real portal travel, not for `/tp`.

## Settings

| Setting | Where | Effect |
| --- | --- | --- |
| `hellVision` | server | Cross portals through the vision for every player. When off, everyone sees the vanilla loading screen. |
| `hellVision` | client | The player's own switch. When off, that player sees the vanilla loading screen, which helps against flashing images. |
| `hellTravelSound` | client | The replaced portal sounds. When off, the vanilla sounds play. |

The vision shows only when both the server and the client have `hellVision` on. See [Configuration](Configuration.md).

See also: [Sealed Gate](Sealed-Gate.md), [Damnation](Damnation.md)
