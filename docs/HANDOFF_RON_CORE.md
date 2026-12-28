# Handoff of the `ron-core` branch (read this BEFORE doing anything)

For Claude Code (or another AI or person) continuing the work. Last updated 2026-12-16 (end of the day: The Horde / Nether, cost balance, looks after the old mod, face icons); translated to English on 2026-12-28.
The owner speaks Vietnamese: always answer in Vietnamese in chat. **Everything written in the repository (credits, documents, `TESTING.md`, comments, commits) is in English.** `AGENTS.md` is mostly about the old mod; for `ron-core` this file wins where the two disagree.

## 1. What the project is
- Forge 1.20.1 mod "Rise of Cubic Empire" (shown as "RoN - ROCE"), an unofficial expansion of Reign of Nether (RoN, GPL-3.0).
- Branch `main` at the time of writing: the old mod (mod id `aoe2`), build v965, playable, NOT to be touched.
- Branch `ron-core`: the owner decided (2026-12-15) to replace the whole code backbone with RoN's code and logic. Mod id `reignofnether`, package `com.solegendary.reignofnether`. The old mod's code is in `legacy/` (not built, only a reference for porting).
- Kept from the old mod: building schematics, factions / units / models / sounds, lobby / sandbox / custom maps, its own balance.
- RoN's original source for comparison (read only) is outside the repository; without it, use the code already in `src/main/java/com/solegendary/reignofnether/`.

## 2. Done on `ron-core`
- **Villager** faction (RoN backbone): 10 old units ported (Swordman, Musketeer [id `ashigaru`], Field Medic, Knight [formerly Cavalry], Wizard, Rocket Soldier, Cannon, Boomhand Gunner, Llama, Gyrodyne) and placed in the right buildings. Has a Wheat Farm.
- **Illager** faction (the fourth one, `Factions.ILLAGERS`): worker Slave, 12 buildings (Great Tent, Tent, Storage Pit, Potato Farm, War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent, Loot Market, Woodland Mansion, Outpost), 12 units (Raider, Vindicator, Pillager, Evoker, Windcaller, Ravager + Mounted Crossbowman, Camel Rider, Mounted Catapult, Airship, Nordic Troops, War Bear).
- **Guild Musket** (the owner's own model) for the Musketeer; new **Potato Farm** for the Illager.
- **32 technologies** of the old mod ported as RoN research (`roce/RoceTech.java`, `research/researchItems/RoceResearch.java`).
- **3 resources** (food / wood / gold; "ore" in the code = gold). Unit costs were rebalanced with food (cost table in `config/ReignOfNetherCommonConfigs.java`, part UnitCosts, and the test `villagerUnitCostsMatchTheBalanceTable`).
- RoN's sandbox is available (999999 resources).
- CI: the workflows `Build` (JUnit, 20 content tests) and `GameTest` (5 simulations) were both green at commit `1944be9`.

## 3. Not done (roadmap)
1. Restrict **The Horde** (Monsters) and **Nether** (Piglins) to the unit / building lists of the old mod, as was done for Villager / Illager, with the old technologies of these two factions.
2. Walls and gates (Palisade / Stone), to be written from scratch.
3. Lobby, custom maps, AI. Old map preview bug (a 2-player map draws 4 players): probably the old render code clashing with RoN; use RoN's `startpos`, do not bring the old preview renderer over. Not investigated.
4. GameTests for the remaining parts, then merge `ron-core` into `main` (the owner merges).
5. Small things: own icons for Gyrodyne / Airship; an Outpost in Fortified / Guard Tower style for the Illager; combat stats of the 6 Illager units from RoN are still RoN's (only costs changed); update `AGENTS.md` / `TESTING.md` for `ron-core`.

## 4. NOT verified in game (needs play testing by the owner)
Alignment of the War Bear model, the Mounted Catapult cart + horse, the Airship + pilot, the Slave's frame, the garrison position of the Outpost; whether camels sit down in the middle of a fight (`keepUp` was written to force them to stand); movement / attack of cavalry in crowded terrain; flight of Gyrodyne / Airship; siege projectiles; technology effects other than Hide Armor (which has a GameTest); research hotkeys in the second row (Breaching = V, Fortifying = L).
Approximations compared with the old mod: Light Packs charges the full price and then refunds 10% (not certain, see `adjustCost` / `getCost`); Vigor / Arcane Focus raise attack speed instead of shortening cooldowns; Gunpowder has no "more accurate" part yet; Extended Muster was dropped (RoN's Call to Arms already reaches 60 blocks); Multishot uses RoN's research.

## 5. Mandatory rules
- No AI slop: follow `docs/QUALITY_BAR.md`, section 0, for every change (code, models, textures, texts).
- Use only REAL IN-GAME NAMES in conversation, no internal ids; if an id is needed: "real name (ID `x`)". Always say which faction. Name table: `docs/BUILDING_NAMES.md`. Main names: Blacksmith / Forge Tent / Bone Pit (Villager / Illager / The Horde); Governor Center / Loot Market / Brew Station; War Workshop / Siege Camp / Blight Forge; Castle / Woodland Mansion / Stronghold. Vindicator (old id `axeman`; the Axeman was removed), Musketeer (id `ashigaru`), Knight (Villager, formerly Cavalry).
- Do not change internal ids in a way that breaks old saves without the owner's consent.
- Do not edit building schematics unless the owner clearly asks for it.
- Do NOT run `tools/gen_civs.py` (overwrites the hand-edited `Civ.java`) and do NOT run the whole of `tools/import_ron36.py` (overwrites hand-edited JSON); use `import_ron36.convert(path, has_base)` for single files.
- Do not run a script before you know how its command line works. Do not use `rm -rf`. Do not delete `tools/__pycache__`; after running tools: `git checkout -- tools/__pycache__`.
- Old mod only (not `ron-core`): `python3 tools/sync_weapons_mod.py --check` must be green; `ModItems`, `ModArmorMaterials`, `CombatEvents`, `BonusArmor` stay as they are; `Aoe2Mod.DEV_CHEATS` must be `false`.
- One branch per AI; the owner merges into `main`. Two sides must not edit `Civ.java`, `TrainRecipe.java` or `TESTING.md` at the same time.
- Commits end with the co-author line of the tool that was used.
- The owner uses Windows + MSYS2 UCRT64, folder `~/Documents/Rise-of-cube-empire-minecraft`. After each code update, give the run commands as TWO separate code blocks:
  ```
  cd ~/Documents/Rise-of-cube-empire-minecraft
  ```
  ```
  git fetch && git checkout main && git pull && ./gradlew runClient
  ```
  Build: `git pull && ./gradlew build` (the jar is in `build/libs/`).
- How to answer in the phone app: result first, short (about one screen), short lists, a blank line between a label and its list.
- When local runs are possible: ALWAYS run `./gradlew build` and `./gradlew runGameTestServer` before saying "done". If they cannot be run, say clearly that the change is not verified.

## 6. How the repository is organised (what to touch when adding content)
- **Buildings**: the `.nbt` file must exist in BOTH `src/main/resources/assets/reignofnether/structures/` and `.../data/reignofnether/structures/` (missing in `data/` => NPE, server crash). Registration: a class in `building/buildings/{villagers,illagers,...}`, `Buildings.java`, the switch in `BuildingSaveData`, `ResourceCosts` + `ReignOfNetherCommonConfigs.BuildingCosts`, lang `buildings.reignofnether.<id>` + `.tooltipN`, menu through `Factions.registerBuildings(faction, b, key)` (shown in the menu) or `registerBuilding` (hidden). Farms extend `AbstractFarm`; storage buildings extend `AbstractStockpile`.
- **Units**: Unit class + Prod class + renderer + `EntityRegistrar` (entity and `case XProd.itemName`) + `CommonModEvents` (attributes) + `ClientModEvents` (renderer, layer) + `ResourceCosts` and `UnitCosts` (food, wood, gold ["ore"], seconds, population) + `ProductionItems` (registration + the ALL list) + `Factions.registerEntity` + `productions.add(...)` in the building + lang `entity.reignofnether.<id>_unit` and `.tooltip1/2`.
- **Factions**: `Factions` (with `ILLAGERS` added, `.noCubeMap()`, no wave spawner), start button in `StartButtons` + `UnitAction.STARTRTS_*`, `RTSPlayerSaveData` / `ScenarioRole`, the random faction list, `MatchStartScreen`.
- **Research**: subclasses of `ProductionItem` registered in `ProductionItems`; effects in `roce/RoceTech.java` (attributes synced every second, gathering factor, population bonus, siege bonus, cost / time reduction, event damage).
- **Cavalry / mounts**: `unit/RoceMounts.java` (the rider is the RoN unit; the mount is invulnerable, carries the tag `roce_mount` and removes itself together with the rider). **Siege**: `RoceShell` + `RoceSiegeUnit.getBuildingDamage()`, hooked in `BuildingServerEvents.onExplosion`.
- **Code generators (written to be safe to run again; later hand edits would be overwritten, so check first)**: `tools/gen_roce_villager_units.py`, `gen_roce_illager_buildings.py`, `gen_roce_illager_units.py`, `gen_roce_techs.py`, template `gen_ron_unit.py`. Order: techs -> buildings -> units (the techs script edits the `productions` list of the buildings script). Check `git diff` carefully afterwards (a line break in the cost config was once swallowed).
- **Tests**: JUnit in `src/test/.../RoceContentTest.java`; GameTests in `roce/RoceGameTests.java` (`@GameTestHolder("reignofnether")`, template `"empty"` [`empty.nbt` in `data/`], batch `"roce"`); run with `./gradlew runGameTestServer`.

## 7. CI and pitfalls met so far
- Workflows `Build` (`./gradlew build`) and `GameTest` (`.github/workflows/gametest.yml`). GameTest reports "All N required tests passed"; after that the Gradle daemon sometimes "disappeared unexpectedly" at shutdown, and there may be a `server.properties NoSuchFileException`: both are harmless.
- `Build` once hung for more than 15 minutes on the CI runner: cancelling and running it again fixed it (not a code bug). GitHub's GraphQL is blocked; use `gh api` (REST). `git push` prints a "repository moved" warning: harmless.
- Flaky tests of the old mod (pass when run again): `cavalryBeatsPillager`, `aiPlaysHorde`, `aiPlaysNether`, `detourCavalryGap2`, `pathcavalrygap4`, `lavaTankRules`, `netherZoneRestoresGround`, `nordictroopsrealticks`, `nordictroopsobeysmove`, `mountbuttonautofind`, `latencyMoveWhileFighting`, `detourcavalrygap`.
- Mistakes made before (do not repeat): missing `.nbt` in `data/`; the generators' `set_line` swallowing a line break so that two cost lines merged; missing `import ResourceCosts` in `ProductionItems`; `implements` instead of `extends` for RoN classes; duplicate cost entries.

## 8. Suggested start of a Claude Code session
1. `git fetch`, check out the working branch, `git pull`.
2. Read this file and `docs/RON_CORE_PLAN.md`.
3. Run `./gradlew build` and `./gradlew runGameTestServer` to know that the base is green before editing.
4. Section 3, item 1 (restricting The Horde and Nether) followed the pattern of the Illager: write or extend a generator, add content tests and GameTests, then tell the owner what needs play testing.

## 9. Icons, skins and models of the units (updated after the "look like the old mod" round)
Icons (mob heads in the menu) are in `src/main/resources/assets/reignofnether/textures/mobheads/`; skins in `textures/entities/roce/`; JSON models in `models/entity/roce/`. The generators refer to the icons (`icon=` in `tools/gen_roce_*_units.py`), so do not rename a file without editing the script.

**RoN-style icon = the front of the head, scaled by whole pixels to fill the 64x64 frame.** Villager and Illager icons come from the owner's pack `ROCE_unit_icons.zip` (copied as they are, NOT to be generated again); The Horde and Nether icons are generated with `python3 tools/gen_roce_faces.py` (run from the repository root, safe to run again; it renders the models with `tools/roce_bbicon.py`, rather slow). Not used for the Mounted Catapult and the Cannon (carts, by request), Gyrodyne and Airship (icons drawn by the owner, set "A / Badge"), Camel Rider (RoN's Vindicator icon), Cave Spider and Phantom (vanilla faces), Mounted Crossbowman (its skin has its own layout, the old icon stays).

**Villager infantry**: Swordman, Musketeer, Field Medic and Rocket Soldier use RoN's villager body (like the Militia) and differ only in profession and held items (Shepherd + Iron Sword + Shield; Leatherworker + Guild Musket; Cleric + Golden Carrot; Butcher + Rocket Launcher; the professions differ from the 5 of the worker villagers and from each other). The old mod's drawn skins are not used. Only the Knight wears the Villager Knight armour in the team colour (`RoceKnightSkins`, `vk_*`); in other colours it is the villager body + Armorer (Swordman = Shepherd, no longer `vk_*`, so that it does not look like the Knight). Illager: the Slave has the small model `RoceSlaveModel`; Mounted Crossbowman and Nordic Troops use RoN's model + their own skins.

**Weapons / armour after the old mod**: Swordman and Knight = iron sword + shield; Musketeer = Guild Musket; Rocket Soldier = Rocket Launcher; Field Medic = golden carrot; Camel Rider = iron axe; Nordic Troops = Nordic Battleaxe; Chainhook Brute (The Horde, ID `zombie_brute_unit`, Chainhook model by @yair at that time) = Brute Warhammer + a 4-piece heavy armour (`roce/RoceArmor`, dyeable; the helmet is only for looks, the unit still burns in the sun). The Mounted Crossbowman keeps the vanilla crossbow. Melee weapons are only for looks: wrap them in `RoceWeapons.looksOnly(...)`, otherwise the vanilla damage of the item is silently added to every blow.

**Blockbench models (`RoceBbModel` + `RoceBbRenderer`)**: Wizard, Boomhand Gunner, War Bear, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Gilded Tusker, Lava Tank. Mounted Catapult, Airship and Cannon have renderers of their own. Cave Spider: `CaveSpiderUnitRenderer` (vanilla texture, scale 0.7). Drawn size reduced for Mounted Catapult, Airship, Boomhand Gunner, War Bear and Lava Tank; their HUD portraits are adjusted in `PortraitRendererModifiers`.

**Roadmap status**: section 3 item 1 (restricting The Horde and Nether) is done; Gyrodyne and Airship have icons and can attack buildings (the Airship drops bombs, the Gyrodyne fires a salvo of explosive rockets at buildings / the ground); ROCE's costs and stats were rebalanced following RoN's logic (see `TESTING.md`). Left: walls and gates, AI, lobby and maps. Not play tested: everything that `TESTING.md` marks as not play tested ("Chưa chơi thử" in the older entries).
