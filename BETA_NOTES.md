# Rise of Cubic Empire — BETA (build v832)

*An unofficial, fan-made expansion inspired by Reign of Nether. Minecraft Forge 1.20.1, mod id `aoe2`.*

> **BETA.** This build has only been checked by automated GameTests on CI, not by long play sessions. Expect bugs and rough balance. Feedback is the whole point of this release.

## What this is (and is not)

- **It is a standalone mod.** One jar, installed on its own. It has its own RTS camera, HUD, lobby, factions, units, buildings, tech tree, scenarios and campaign.
- **It does NOT need Reign of Nether installed.** The only requirements are Minecraft 1.20.1 and Forge. Do not look for RoN as a dependency; there is none.
- **It is NOT a modpack.** There is nothing bundled and nothing else to download. Just this one mod.
- **It is an "expansion" in the design sense**, like Mental Omega is to Yuri's Revenge: it builds on RoN's ideas (RTS camera and HUD, blocks that crumble when attacked, Nether spread, building-based unlocks) and grows into its own game.
- **Not affiliated with or endorsed by the Reign of Nether author.** SoLegendary agreed on the RoN Discord that it may be shared in the addons channel (see `CREDITS.md`). That is a permission to share, not an official endorsement.
- **Compatibility with the original Reign of Nether in the same instance is untested.** Please run them separately for now.
- License: GPL-3.0, same as RoN. A few RoN assets and converted structures are reused under GPL-3.0; the full list is in `CREDITS.md`.

## Core differences from Reign of Nether

| Area | Reign of Nether | Rise of Cubic Empire |
|---|---|---|
| Factions | Villager, Monster, Piglin | **Villager, Illager, The Horde, Nether** (4 factions) |
| Resources | Food, wood, ore (and more) | **Gold and wood only** (Warcraft III style). RoN's food and ore costs are merged into gold. No farms to manage |
| Progression | Building and research based | Same idea, **no Ages**. Own tech tree, own names and grouping |
| Units | RoN roster | About 60 units of its own, e.g. Nether has a **Lava Tank** (flamethrower vehicle, trained at the Fortress) |
| Nether spread | Piglin zone converts the land | Ported from RoN's block mapping, with **this mod's own ranges** and a placement rule (Nether buildings need mostly Nether ground). **Ores are never converted**, to protect the gold economy |
| AI | n/a (no AI opponent yet) | **Experimental AI opponents.** Expect odd decisions. We will study RoN's own AI when it is released and learn from it |
| Heroes | Yes | **Not yet** (planned) |
| Content | Skirmish | Skirmish plus own scenarios and a campaign |

There is also a separate, small **weapons-only mod** (`weapons-mod/`) that carries the old melee weapons and armour for survival play. It is optional and unrelated to the RTS.

## Known limitations

- Verified only by CI GameTests. Nothing here has had long multiplayer testing.
- AI is experimental and can get stuck or play badly.
- Balance is a first pass. Crawler, Swarm, Wither Skeleton, Hoglin and Lava Tank numbers are the most likely to need tuning.
- The Lava Tank icon is a placeholder (Lava Bucket on a Piglin face).
- Four buildings exist in the code but no faction can build them yet (`market`, `guard_tower`, `keep`, `fortified_wall`).
- Heroes, special abilities (Attack Ground, Roar, Call Lightning...), Beacons and neutral animals are not in yet.
- Some internal ids and old files still carry names from the project's earlier Age of Empires II prototype. This is cosmetic and being cleaned up.

## What we would love testers to answer

1. Does each faction feel distinct, and which one is the weakest or strongest?
2. Does the gold-and-wood-only economy feel too simple, or just right?
3. Does Nether spread feel fair (range, speed, restoring when the Central Portal dies)?
4. Is the Lava Tank fun to use, and too strong or too weak?
5. Where does the AI make clearly bad decisions?
6. Any crash, desync, or performance drop in multiplayer?

## How to report a bug

Please include:
- Build number (shown in game / file name, currently **v832**), Forge version, other mods installed.
- Singleplayer or multiplayer, and which faction / map / scenario.
- What you did, what you expected, what happened.
- `latest.log` or the crash report if there was one, and a screenshot if it is visual.

## Credits

Reign of Nether by SoLegendary (1.20.1 port by Goodbird) is the inspiration and the source of the reused GPL-3.0 assets listed in `CREDITS.md`. Everything else is this project's own work.
