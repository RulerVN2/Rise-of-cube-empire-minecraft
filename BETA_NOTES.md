# Rise of Cubic Empire: beta notes (0.1.0-beta.2)

Minecraft 1.20.1, Forge 47. An unofficial expansion of Reign of Nether (GPL-3.0), not affiliated with or endorsed by its authors.

## Before you install
- Remove Reign of Nether first. Both mods use the id `reignofnether`, so they cannot run together.
- Client and server need the same version of this mod.
- Unit costs and population are stored in `config/reignofnether-common-<version>.toml`. A new version writes a new file.

## Advertising
The menus contain buttons that promote Essential Mod, a separate mod by another team. They come from Reign of Nether. The game asks `api.essential.gg` for the content of these buttons when it starts. Essential Mod is installed only if you press the button and confirm, and the buttons can be removed from the same window.

## What has been checked
- 92 automated in-game tests, and simulated battles between units and between whole armies of the four factions.
- The release jar starts on a dedicated Forge server, and one player could join it, use the RTS camera and watch units fight.

## What has not been checked
- Matches with several human players on a server.
- A complete match from the first building to victory, for every faction.
- Sounds, and long sessions.

## Known limits
- **Balance is not final.** In simulated battles Villager is the strongest faction early, and Nether is the weakest in the middle and late game.
- The Skeleton Vanguard, Hoglin and Marauder are weak for their price.
- Most new units have no sounds of their own yet.
- Mounted units (Camel Rider, Knight) may slide slightly after they arrive.
- Most languages other than English do not have the texts of the new content yet.

## Reporting a bug
Open an issue at https://github.com/RulerVN2/Rise-of-cube-empire-minecraft/issues with:
- the mod version, the Forge version and the other mods you have installed;
- single player or server, the faction, and the unit or building;
- what you did, what you expected and what happened, and whether it happens again;
- `latest.log` or the crash report, and a screenshot if it is something you can see.
