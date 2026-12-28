# AGENTS.md: working rules for AI tools and contributors

> **Working on the current mod (the old `ron-core` branch, now `main`)?** Read `docs/HANDOFF_RON_CORE.md` first. Where the two files disagree, that one wins (food + wood + gold are kept, mod id `reignofnether`, there is an Illager faction, Gradle can run locally). The text below is mostly about the old mod.

Project: Forge 1.20.1 mod "Rise of Cubic Empire" (mod id `aoe2`, shown as "RoN - ROCE"). An unofficial expansion inspired by Reign of Nether (RoN, GPL-3.0). The repository is GPL-3.0.

## Language and writing
- **Everything written in the repository is in English: credits, documents, `TESTING.md` entries, code comments, commit messages** (owner's rule, 2026-12-28). Names of people and studios keep their own spelling. Translations of the game texts (`lang/vi_vn.json` and others) are not affected.
- The owner speaks Vietnamese: always answer them in Vietnamese in chat.
- Use the REAL IN-GAME NAMES, not internal ids, when talking about things. Names per faction: `docs/BUILDING_NAMES.md`.
  - Factions: Villager (`human`), Illager (`nomad`), The Horde (`horde`), Nether (`nether`).
  - Examples: Governor Center / Loot Market / Brew Station; Blacksmith / Forge Tent / Bone Pit; War Workshop / Siege Camp / Blight Forge; Castle / Woodland Mansion / Stronghold.
  - Units: Pillager, Vindicator (id `axeman`), Rocket Soldier, Musketeer (id `ashigaru`), War Bear, Nordic Troops, Mounted Catapult, Ravager.
- If an id has to be mentioned: write "real name (ID `x`)", real name first. Say which faction it is; do not merge names of several factions.

## No AI slop (owner's rule, 2026-12-28)
Applies to every change; full list in `docs/QUALITY_BAR.md`, section 0.
- Code: do no harm, find the cause before fixing, test before saying "done", say what was not checked.
- Models and textures: a person's design; crisp pixels of one even size, no stretching, a UV and a texture that make sense, no faces sharing a plane; look at it before and after in the real game.
- Words: honest credits and AI disclosure, no AI images on the mod page, no filler, nothing claimed without proof.
- Finish and polish what exists before adding more.

## Design decisions in force
- No Ages (minAge forced to 0), only gold + wood, no Heroes yet, ores are not converted by the Nether spread, the AI is still experimental.
- `Balance.Stat.age` is only a tier label (Warcraft 3 style) and locks nothing. Units are locked by buildings: `TrainRecipe.requiredBuilding` / `needsBuilding`.
- Prefer RoN's code and mechanics where possible (the owner: "just take RoN's code"), but the mod has an identity of its own.
- The mod's fog of war is only a client-side overlay (kept for the beta test). RoN's mixins cannot be ported.
- `Aoe2Mod.DEV_CHEATS` must be `false`.

## Testing
- The game and Gradle cannot be run locally in the AI environment: CI is the only place to check.
- Success = CI reports "All 226 required tests passed" (main mod) and "All 6 required tests passed" (weapons mod).
- Flaky tests (they pass when run again, not a bug): `cavalryBeatsPillager`, `aiPlaysHorde`, `aiPlaysNether`, `detourCavalryGap2`, `pathcavalrygap4`, `lavaTankRules`, `netherZoneRestoresGround`, `nordictroopsrealticks`, `nordictroopsobeysmove`, `mountbuttonautofind`, `latencyMoveWhileFighting`. Only call a failure flaky if the test is on this list and passes when run again.
- Every change adds an entry to `TESTING.md` and raises the BUILD number (now v939).
- `python3 tools/sync_weapons_mod.py --check` must be green. If it is out of date: run `python3 tools/sync_weapons_mod.py`, check again, commit the `weapons-mod/` files. After running the tool: `git checkout -- tools/__pycache__`.
- In the classes synced to the weapons mod, `ModItems`, `ModArmorMaterials`, `CombatEvents` and `BonusArmor` must stay as they are. Code that needs the main mod goes between `// AOE2-ONLY-BEGIN` and `// AOE2-ONLY-END`.

## Forbidden / be careful
- Do NOT run `tools/gen_civs.py` (it overwrites the hand-edited `Civ.java`).
- Do NOT run the whole of `tools/import_ron36.py` (it overwrites hand-edited building JSON, such as the Human V4 set and the Governor Center). Convert single files with `import_ron36.convert(path, has_base)`.
- Do not run a script before you know how its command line works.
- Do not delete `tools/__pycache__` (git tracks it).
- Do not edit building schematics unless the owner clearly asks for it and the `blue_*` team colour block was approved in v906.
- Changing internal building ids (splitting them per faction) is a big change that breaks old saves: only with the owner's consent, in batches.

## Working with several AIs
- Each AI works on its own branch; the owner merges into `main`. Always `git pull` before starting.
- Two sides must not edit `Civ.java`, `TrainRecipe.java` or `TESTING.md` at the same time.
- Commits end with the co-author line of the tool that was used.
- After each code update, give the run commands as TWO separate blocks (the owner uses MSYS2 UCRT64 on Windows):
  ```
  cd ~/Documents/Rise-of-cube-empire-minecraft
  ```
  ```
  git pull && ./gradlew runClient
  ```
  Build: `git pull && ./gradlew build` (jar `build/libs/aoe2-0.1.0.jar`, ignore `-sources.jar`).

## Architecture notes
- `Building` (slot enum), `AreaKind` (core ids such as `blacksmith_core`), `BuildingNames` (names per faction), `Civ.java` (the lacks / whitelist sets decide what a faction has), `Building.VARIANT_FRAMES`, JSON `data/aoe2/buildings/<slot>_<civ>.json`, lang `building.aoe2.*`.
- Training: `TrainRecipe` per `AreaKind` (its order = order in the UI and hotkeys); tech lock `needsTech`, building lock `needsBuilding`. Checked in: `OwnedBlockEntity.enqueueCore`, `CommandScreen`, `TrainScreen`, `AiBrain.military`.
- RoN-style navigation and orders: `UnitNavigation`, `UnitMoveGoal`, `AoeUnitEntity`, `RtsPath`, `UnitBuildingAttackGoal`, `VillagerGatherGoal`, `SiegeAttackGoal`, `GroupPace`.
- Building effects: `BuildingHealth.damage/crumble/blast/collapse`.
- Not ported from RoN: animation windup, asynchronous pathfinder with chunk cache, drag formations, Call to Arms / Back to Work, server-side fog filtering.
