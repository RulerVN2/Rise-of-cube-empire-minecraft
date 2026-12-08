# Reference: Dungeons Mobs (firefoxsalesman/dungeonsmobs)

Saved for future reference only. Nothing from this project is used in the mod yet.

- Source: https://github.com/firefoxsalesman/dungeonsmobs (CurseForge: "Dungeons Mobs Port")
- Port of Minecraft Dungeons mobs to Forge 1.20.1, mod id `dungeonsmobs`, v2.3.x (last commit 2026-11-30).
- Code license: MIT (copyright notice names Patrigan, the original Dungeons Mobs author). Compatible with this mod's GPLv3 as long as the MIT notice is kept.
- Dependencies: GeckoLib 4.7, Curios 5.10, Dungeons Libraries Port.
- About 26 mobs: Wraith, Necromancer, Drowned Necromancer, Redstone Golem, Squall Golem, Geomancer, Windcaller, Iceologer, Mage, Whisperer, Leapleaf, Blastling, Snareling, Icy Creeper, Jungle/Frozen Zombie, Mossy/Sunken Skeleton, Skeleton Vanguard, Royal Guard, Wildfire and more.
- Art: derived from Minecraft Dungeons (Mojang / Double Eleven). The repository gives no separate art license.

## Art status (be honest in CREDITS if ever used)
Mojang's Usage Guidelines define "assets" as models, textures, etc. "from any of our games" and do not name Minecraft Dungeons or grant a licence for reuse. Reuse is tolerated in practice for non-commercial fan mods (Reign of Nether also uses Dungeons / Legends models), but it is tolerance, not an explicit license. Credit it that way.

## Possible integration (not started)
Optional dependency: if `dungeonsmobs` is loaded, offer a few mobs as extra Horde units (candidates: Wraith, Necromancer, Redstone Golem, Icy Creeper). Needs RTS wrapping (cost, train time, stats, order handling) and a check that their AI goals accept move/attack orders. Also needs GeckoLib/Curios/Libraries Port in the CI test environment. Ask the author first.
