# Rise of Cubic Empire

*An unofficial, fan-made expansion of Reign of Nether, for Minecraft 1.20.1 (Forge).*

Real-time strategy inside Minecraft: an RTS camera and HUD, workers that gather and build, buildings made of real blocks that crumble when they are attacked, and armies you command. It is built on the source code of [Reign of Nether](https://github.com/SoLegendary/reignofnether) by SoLegendary (1.20.1 port by Goodbird), under the same GPL-3.0 licence.

This project is **not affiliated with or endorsed by** the authors of Reign of Nether.

## Beta
The current version is `0.1.0-beta.2`. Expect bugs and unfinished balance. See `BETA_NOTES.md` for known limits and how to report a problem.

## Installing
- Minecraft 1.20.1 with Forge 47. Client and server both need the mod, in the same version.
- **Do not install it together with Reign of Nether.** Both use the mod id `reignofnether`; this mod replaces it.

## What it adds to Reign of Nether
- **Four playable factions:** Villager, Illager, The Horde and Nether. Illager is a new faction with its own workers, buildings and units; the other three have reworked rosters.
- **New units**, for example the Steam Engine and Steam Vanguard (Villager), War Wagon and Airship (Illager), Chainhook Brute and Stitched Hulk (The Horde), Lava Tank and Piglin Tarkan (Nether).
- **New buildings and upgrades**, unlocked through buildings and research.
- **Its own balance**, checked with simulated battles between units and whole armies.
- Three resources, as in Reign of Nether: food, wood and ore (gold).

## Building and running
Needs JDK 17.
```
./gradlew build        # compile and run the checks; the jar is in build/libs/
./gradlew runClient    # start a development client
```

## How it is made
Design, balance and direction are by RulerVN2. The code of this expansion is written with AI assistance (Claude) and checked by automated tests and by playing. Many of the new unit models were made by artists and then refined with AI tools. Art and third-party assets are listed in `CREDITS.md`.

## Licence
GNU General Public License v3.0 (see `LICENSE`). Third-party assets and their licences are listed in `CREDITS.md`.

The folder `legacy/` holds the older, separate version of this mod for reference; it is not built.
