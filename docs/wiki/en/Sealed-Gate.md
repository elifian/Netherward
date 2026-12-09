# Sealed Gate

What a Nether portal does when the player has no Infernal Compass.

![The notice at a portal without the compass](../images/sealed-gate/notice.png)

## The rule

With the server setting `blockNether` on (the default), a player who tries to enter the Nether without an Infernal Compass stays where the player is. The portal lights and hums as usual, but the trip does not happen. The compass counts anywhere in the main inventory, in the armor slots, in the offhand, or in the belt slot of Curios or Accessories, see [Infernal Compass](Infernal-Compass.md).

- Travel between dimensions other than the Nether is not touched.
- Leaving the Nether is never blocked, so nobody is stuck on the wrong side. The one exception is a player whose soul is held by another player's compass, see [Damnation](Damnation.md).

## The notice and the sound

A refusal shows a framed notice on the screen: "The path to the Nether is sealed" and "Infernal Compass required". It stays for `sealNoticeSeconds` (5 by default, including the fade out) and plays a sound. The notice is switched by `sealNotice`, the sound by `sealSound`. Both are server settings, so every player sees the same.

The server sends the refusal as an action bar message, and the client turns it into the framed notice.

## Switching it off

`blockNether` off gives vanilla access to the Nether. The compass, the vision of hell and damnation keep working; only the refusal goes away. See [Configuration](Configuration.md).

See also: [Portal Crossing](Portal-Crossing.md), [Getting Started](Getting-Started.md)
