# RoN - ROCE (Rise of Cubic Empire)

*An unofficial, fan-made expansion for Reign of Nether.*

A Minecraft Forge 1.20.1 expansion of [Reign of Nether](https://github.com/SoLegendary/reignofnether) (mod id `aoe2`). Think of the relationship the way Mental Omega relates to Yuri's Revenge: it builds on the original's foundation and grows into its own game.

This project is **not affiliated with or endorsed by** the author of Reign of Nether. Its author has agreed that it may be shared as an addon in the Reign of Nether Discord server (see `CREDITS.md`).

## BETA
See `BETA_NOTES.md` for the BETA description, known limits and how to report bugs. This mod is standalone: it does not need Reign of Nether installed and is not a modpack.

## What it is
A real-time strategy mod for Minecraft in the style of Reign of Nether: an RTS camera and HUD, villagers that gather and build, buildings made of real blocks that crumble and collapse when attacked, and armies you command.

Playable factions: **Villager**, **Illager**, **The Horde** and **Nether**.

## Design choices
- **No Ages.** Units, buildings and upgrades unlock through buildings and research, as in Reign of Nether.
- **Two resources (gold and wood), Warcraft III style.** The economy is deliberately simplified: no food, no farms to manage. Reign of Nether's food and ore costs are merged into gold.
- **Own tech tree.** Technologies are named and grouped for this mod, not copied from Age of Empires II.

## Relationship to Reign of Nether
- The camera, HUD, lobby and build-menu layout and the RTS feel follow Reign of Nether's design.
- A small set of RoN assets (HUD frame textures and three sounds) is used verbatim under GPL-3.0; see `CREDITS.md`.
- Factions, buildings, units, the tech tree, scenarios and the campaign are this mod's own work.

## License
GNU General Public License v3.0 (see `LICENSE`), the same license as Reign of Nether. Third-party assets and their licenses are listed in `CREDITS.md`.

## Building and running
```
./gradlew build        # compile and run the checks
./gradlew runClient    # start a development client
```

## Credits
See `CREDITS.md`.
