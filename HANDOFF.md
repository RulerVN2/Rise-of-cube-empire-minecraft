# HANDOFF - Forge 1.20.1 mod "Rise of Cubic Empire" (mod id `aoe2`)

This file lets you (or Claude on another account) **carry on the project** without the chat history.
Paste its content into a new chat, attach the whole project folder (or a zip), and say "continue from the next step".

## 1. Goal
A Minecraft **Forge 1.20.1** mod (Java 17, official mappings, Forge 47.3.0) that brings the **weapons, shields and armour of AoE2:DE units** into the game,
building by building (Barracks -> Archery Range -> Stable...) and age by age (Dark -> Feudal -> Castle -> Imperial).

## 2. The user's requirements (keep them when carrying on)
- After finishing each item, **send preview images** to the user (`python3 tools/gen_textures.py --preview ...`).
- **Every armour set (and shield) must be dyeable** with dyes like leather armour (grey layer multiplied by the colour + an overlay layer keeping its own colour).
- Units with a sword or javelin have a **shield**. The user once reminded "you forgot the shield", so check proactively.
- **Polish the looks** of armour and weapons (material-based shading, small details, 3 views on a body).
- The user speaks Vietnamese; answer in Vietnamese, briefly, and say clearly what has not been tested.
- Game facts were checked by web search when in doubt (for example, the Mounted Crossbowman belongs to the DLC *The Viking Sagas*, released 22/9/2026).

## 3. Done (pictures in `previews/`)
| Building | Age | Set | Weapons / shields | Default colour |
|---|---|---|---|---|
| Barracks | Dark Age | `militia` | Militia Spiked Club (spiked mace, not a sword) + Militia Shield | #3D63B8 |
| Barracks | Feudal Age | `man_at_arms` | Man-at-Arms Sword + Man-at-Arms Shield | #B83D3D |
| Barracks | Feudal Age | `spearman` | Spearman Spear | #3DA04A |
| Barracks | Castle Age | `long_swordsman` | Longsword + Long Swordsman Shield | #E08A2E |
| Barracks | Castle Age | `pikeman` | Pike | #1F8F7A |
| Archery Range | Feudal Age | `archer` | Archer Bow | #D6B83A |
| Archery Range | Feudal Age | `skirmisher` | Skirmisher Javelin + Skirmisher Buckler | #3AB8C4 |
| Stable | Feudal Age | `scout_cavalry` | Scout Cavalry Lance | #8B4DB8 |
| Archery Range | Castle Age | `pillager` | Crossbow | #8FA82E |
| Archery Range | Castle Age | `elite_skirmisher` | Elite Javelin + Elite Skirmisher Shield | #C24E9A |
| Archery Range | Castle Age | `cavalry_archer` | Composite Bow | #A8472E |
| Archery Range | Castle Age (Viking Sagas) | `mounted_crossbowman` | Cranequin Crossbow | #2F72C8 |
| Stable | Castle Age | `knight` | Knight Lance + Knight Sword, Knight Shield | #4B3F9A |
| Stable | Castle Age | `camel_rider` | Camel Scimitar (curved sword, not a spear) + Camel Rider Targe | #D9A441 |
| Stable | Castle Age | `steppe_lancer` | Steppe Lance | #8B2F3C |
| Barracks | Imperial Age | `two_handed_swordsman` | Two-Handed Sword (no shield) | #C8531F |
| Barracks | Imperial Age | `champion` | Champion Greatsword (no shield) | #8E2A6B |
| Barracks | Imperial Age | `halberdier` | Halberd (no shield) | #137A68 |
| Archery Range | Imperial Age | `arbalester` | Arbalest (upgrade of Pillager) | #5E8A2B |
| Archery Range | Imperial Age | `heavy_cavalry_archer` | Heavy Composite Bow (upgrade of Cavalry Archer) | #7E2A1C |
| Archery Range | Imperial Age | `rocket_soldier` | Hand Cannon (needs gunpowder, `HandCannonItem`) | #4A5568 |
| Stable | Imperial Age | `paladin` | Paladin Lance + Paladin Sword + Paladin Shield | #1F3A8A |
| Stable | Imperial Age | `hussar` | Hussar Sword (straight sword) | #2F9E8F |
| Stable | Imperial Age | `heavy_camel_rider` | Heavy Camel Scimitar + Heavy Camel Rider Targe | #B5651D |
| Stable | Imperial Age | `elite_steppe_lancer` | Elite Steppe Lance | #B0283A |

136 items in total (weapons, shields, 4 armour pieces per set). There are counter mechanics in `event/CombatEvents.java`
(spear/pike/camel counter cavalry, lance/sword stronger on horseback, bow/crossbow have damage factors).

## 4. Next work
Barracks and Archery Range are done for all 4 ages (pictures `previews/preview_imperial.png`, `preview_archery.png`).
- The two-handed Imperial units (Two-Handed, Champion, Halberdier) deliberately have **no shield** (as in AoE2); Rocket Soldier has no shield.
- Militia uses a **spiked club**, not a sword (item `militia_mace`, still a `SwordItem` in Java); from Man-at-Arms up it is a sword.
- The correct name is **Heavy Cavalry Archer** (there is no "Elite Cavalry Archer" as an old HANDOFF wrongly said).
- Hand Cannon: fires with right click, each shot uses 1 gunpowder, 50-tick cooldown, the projectile is an arrow that cannot be picked up. Not tested in game.
- **All weapon sprites were redrawn in the style of Spartan Weaponry** (`tools/weapon_art.py`, picture `previews/weapons_v5.png`).
  The user sent a Spartan Weaponry screenshot as the model: spear/pike/halberd shafts are only **1 pixel**, sword blades ~2 pixels, thin cross-guards, small spearheads,
  **muted** colours (dull iron grey, dark brown, red-brown wrapping, tarnished gold), few bright white dots, dark edges in the material's colour. Keep that spirit when drawing new weapons.
  Shields and armour have not been upgraded in this way.

Stable is done for the Imperial Age (picture `previews/preview_stable_imperial.png`). Hussar uses a lance (assumed from Scout Cavalry, not verified whether the game has a sabre).
Not made at the Stable: **Cavalier** (sources contradict: some say Castle, some Imperial), **Light Cavalry** (Castle), Battle Elephant / Elite Battle Elephant (elephant, regional).
Proposed next items: add Cavalier + Light Cavalry, horse armour, Monastery, Castle (unique units), Siege Workshop...

## 5. Not done / known limits
- **The code had never been built or run** (the environment that wrote it had no network/Forge). Read the errors carefully when building.
  The most error-prone places: `UnitCrossbowItem`, `TintedShieldItem` (dyeing shields), `ClientModEvents` (bow/crossbow properties, item colours),
  `SpearItem` (uses `ForgeMod.ENTITY_REACH`), cauldron washing (`CauldronInteraction.WATER` in `Aoe2Mod`).
- The **Gradle wrapper** (`gradlew`) is missing: copy it from the Forge MDK 1.20.1 or run `gradle wrapper`.
- Held shields are 2D models (generated), not 3D shields like vanilla.
- A thrown javelin uses the vanilla arrow shape (no own model/texture yet).
- No horse armour, no Battle Elephant / Xolotl Warrior, no technologies (Cranequins...).
- Textures are generated by code (Pillow) and can be replaced by hand drawings: overwrite the file of the same name in `src/main/resources/assets/aoe2/textures/`.
- Stats and crafting recipes are provisional numbers.

## 6. Structure and workflow
```
build.gradle, gradle.properties, settings.gradle      # ForgeGradle 6, Forge 1.20.1-47.3.0
src/main/java/com/aoe2mod/
  Aoe2Mod.java                  # entry, registration, cauldron washing
  item/   ModTiers, ModArmorMaterials, TintedArmorItem, TintedShieldItem, SpearItem,
          ArcherBowItem, UnitCrossbowItem, JavelinItem, RangedBoost
  entity/ ThrownJavelin
  registry/ ModItems (registration order = order in the creative tab), ModEntities, ModCreativeTabs
  event/  CombatEvents          # counter mechanics
  client/ ClientModEvents       # bow/crossbow properties, item dye colours, javelin renderer
src/main/resources/             # ALL files are generated by tools/ (do not edit by hand, they will be overwritten)
tools/
  aoe2_sets.py   # DATA SOURCE: sets, names (en/vi), shapes, colours, shields, secondary weapons
  gen_data.py    # generates item models, lang en_us/vi_vn, crafting recipes
  weapon_art.py  # draws 16x16 weapon sprites (sword, spear, lance, axe, bow, crossbow, gun)
  gen_textures.py# generates armour/shield icons + worn armour + preview pictures
previews/        # previews of earlier rounds
```
**Adding a new unit:**
1. Add a `dict(...)` to `SETS` in `tools/aoe2_sets.py` (and `SHIELDS`/`SECOND_WEAPONS` if any). Pick `helmet`/`chest`/`legs`/`boots` from existing shapes
   or write new ones in `gen_textures.py` (functions `helmet_icon`, `chest_icon`, `legs_icon`, `boots_icon` + the worn versions `armor_*`).
2. New weapon: add a `make_*` function in `tools/weapon_art.py` (parts `blade`, `guard`, `grip`, `shaft`, `head`, `band`, `disc` exist) and register it in the `BUILDERS` dict; bows/crossbows are `make_bow`/`make_crossbow` with a `variant` parameter.
3. Add the upgrade recipe to `gen_recipes()` in `gen_data.py` (the script checks for duplicate recipes).
4. Run: `python3 tools/gen_data.py && python3 tools/gen_textures.py`
5. Java: add constants to `ModTiers`/`ModArmorMaterials`, register in `ModItems` (use `registerArmorSet`/`registerShield`), update `CombatEvents` if there is a bonus.
6. See the preview: `python3 tools/gen_textures.py --preview x.png` (or `--preview-stable`, `--preview-stable-imperial`, `--preview-imperial`, `--preview-archery`, `--preview-weapons`) and send it to the user.
7. Check: every item has lang + recipe + texture (see the check at the end of earlier rounds: compare `ModItems.java` with the resources).

Requirements: `pip install pillow`. Building the mod: JDK 17 + Gradle (`./gradlew build`).

## 7. Important technical conventions
- Armour/shield items use `layer0` (grey, multiplied by the colour) + `layer1` (`*_overlay`, keeps its colour). Worn armour needs all 4 files:
  `<name>_layer_1.png`, `_layer_1_overlay.png`, `_layer_2.png`, `_layer_2_overlay.png` (a missing overlay gives a purple texture).
- Armour material names are `aoe2:<name>`, so Forge looks for textures in `textures/models/armor/<name>_layer_*.png`.
- Only use `{a,b}` brace expansion when the shell is surely bash (the default shell is sh and this once made wrong folders).
- Weapon icons are drawn along the diagonal `x+y=15`, tip to the upper right (function `Sprite.d(x, k, colour)`).


## Soldier units (step 1, like Recruits): NOT COMPILED OR TESTED
- `unit/UnitType.java` (enum, a new soldier = 1 line + 1 line in `UNITS` of `tools/aoe2_sets.py`): all 25 soldiers (UnitType.java is GENERATED from UNITS in tools/aoe2_sets.py by tools/gen_units.py: do not edit by hand).
- `entity/AoeUnitEntity.java` + `entity/goal/*`: belongs to the nearest player on spawn (any way), empty-hand right click switches follow/hold/wander, does NOT regenerate health (a Monk will do that later), ranged soldiers (bow, crossbow, javelin, cannon) need no ammunition; 15 cavalry types spawn with a horse (MOUNTS in aoe2_sets.py; tamed, saddled, horse armour by unit; camels use horses for now) (damage is scaled by bow through CombatEvents).
- Spawn eggs + Summon Card (consumed, craft: paper + weapon + gold nugget → 2 cards). `tools/gen_units.py` generates skins, cards, lang, recipes.
- Later: soldier recruiting blocks/buildings (the user said to do them last), monk (healing), horses for cavalry.

## NOTE: the mod ships in ENGLISH only (user's request). Run `python3 tools/build_all.py`; the Vietnamese version is in tools/lang_vi/ (not packed into the mod).

## Civilisation choice (step 2): NOT COMPILED OR TESTED
- Data: `tools/aoe2_civs.py` (4 sample civs: britons, mongols, franks, byzantines). Generation order: `gen_data.py` → `gen_units.py` → `gen_civs.py` (gen_data overwrites lang, the other two add to it).
- `civ/Civ.java` is GENERATED. `civ/CivData.java` stores the civ in the player's persistent data, applies player bonuses (max_health/armor/movement_speed), gives the starting kit ONCE.
- Soldiers: bonuses by `UnitType` tags (hp/dmg/speed/armor/range/fire rate), taking the owner's civ when the owner is assigned (old soldiers do not change when the player changes civ).
- GUI `client/CivSelectScreen`, key K (`CivKeys`), command `/civ`, `/civ set <civ>`, `/civ reset <player>` (OP). Opens by itself on first joining a world. Packets in `network/ModNetwork`.
- Player bonuses are PLACEHOLDERS; economic bonuses (farmers, hunters, prices) come last with the economy. A civ list longer than 7 needs scrolling in the GUI.

## Step 3: unique units per civ (one civ at a time)
- Britons: Longbowman (Castle) + Elite Longbowman (Imperial): `longbowman_bow` / `elite_longbowman_bow` (kind `bow_long`, `bow_long_elite`, sprite in `make_bow`), hat `robin` / `robin_elite` (iron hat + small brim / nasal helmet + mail coif), blue surcoat with a lion (emblem `lion`/`lion_gold`), white sleeves, dyeable; also 2 new soldiers (style LONGBOW, range 24, tag foot_archer so they get the Britons +4 range).
- Remaining: Mongols (Mangudai/Elite, Steppe Lancer exists), Franks (Throwing Axeman/Elite), Byzantines (Cataphract/Elite). Regional units per civ not verified, a reliable source is needed.
- Franks: Throwing Axeman (Castle) + Elite Throwing Axeman (Imperial): `throwing_axeman_axe` / `elite_throwing_axeman_axe` (JavelinItem, thrown and retrievable; sprites `axe_throw`, `axe_throw_elite`), hat `frank` / `frank_elite`, white tabard + blue sleeves / mail coat (body `mail`), dyeable. Style AXE soldier (range 9, throws axes). Preview: `gen_textures.py --preview-franks <png>`.
- Byzantines: Cataphract (Castle) + Elite Cataphract (Imperial): sword (`sword_cata`, `sword_cata_elite`) + round shield (`targe`/`targe_heavy`), hat `cata`/`cata_elite` (blue plume, mail face veil), steel scale armour/brigandine, dyeable blue; ×1.3 / ×1.4 damage on horseback. Preview: `--preview-byzantines`. They are on foot for now, no horse. Remaining: Mongols (Mangudai/Elite).
- Mongols: Mangudai (Castle) + Elite Mangudai (Imperial): bow `bow_mangudai`/`bow_mangudai_elite` (4 draw frames), golden hat `mangudai`/`mangudai_elite` + dyeable plume/spike, long white robe + leather shoulders / studded leather armour; style BOW soldier, tag cavalry_archer so Mongols get +25% fire rate. Preview `--preview-mongols`. => ALL 4 sample civs have a unique unit. Regional units of each civ are not made (verification needed).
- Light Cavalry (Stable, Castle) + Cavalier (Stable, Imperial): sword + shield (buckler / kite), hat `light_cav` / `sallet`; spawns with a horse; preview `--preview-stable2`. Light Cavalry has the light_cavalry tag (Mongols +30% health).
- Horse (AoeUnitEntity.spawnMount): spawns a horse on the first tick, `startRiding`. Relies on Mob.getNavigation() returning the vehicle's navigation so goals steer the horse: NOT VERIFIED, the horse may wander or stand still; if so the horse must be driven in customServerAiStep. Not done: a real camel for Camel Rider, soldiers do not remount when the horse dies.

## Economy (start): NOT COMPILED OR TESTED
- Step 1 (done): balances of 4 resources FOOD/WOOD/GOLD/STONE per player (`economy/ResourceData`, stored in persistent data, kept on death), HUD top left (`client/ResourceHud`, icons `textures/gui/resource_*.png` generated by `tools/gen_economy.py`), sync packet `SyncResources`, command `/resources`, `/resources get <p>`, `/resources add|set <p> <type> <number>` (OP). Players harvest themselves (not in creative): rate table in `economy/GatherRates.java` (log +5 wood, gold +10, stone +2, copper +6 stone, ripe crops +8 food, killing livestock +8..25 food). Dropped items are kept.
- User's decision: villagers gather both ways (players + the mod's villagers), resources are spent on soldiers/villagers/buildings + ageing up.
- Next: (2) Villager entity (go to chop/pick/mine and deliver), (3) training soldiers + villagers costs resources (AoE2 prices), (4) buildings + ageing up, then civ economic bonuses.
- Step 2 (done, untested): Villager (`entity/VillagerUnit`, `entity/goal/VillagerGatherGoal`, renderer `client/VillagerRenderer`, skin generated by gen_economy). Empty-hand right click: claim + change job (Idle → Lumberjack → Farmer → Gold Miner → Stone Miner). Blocks `lumber_area`/`farm_area`/`gold_area`/`stone_area`/`drop_off` (`block/OwnedBlock` + `OwnedBlockEntity`, registered in `economy/AreaRegistry`): the villager finds a Work Area of the same job of its owner (≤64 blocks), harvests blocks matching `GatherRates` within radius 10, carries at most 30, then delivers at the nearest Drop-off (≤128) → added straight to the owner's balance (the owner must be online). Not yet: villager/soldier training price, depleting resource deposits, cave-free worldgen (user's choice: a datapack in the mod turns off caves + ores and adds surface deposits; deposits deplete and regrow slowly), a real Town Center (the Drop-off Post is temporary).

## Economy step 3a: resource deposits (no animals, no worldgen yet)
- `economy/DepositKind` (gold 800/10 per harvest/regrows 1 unit per 60 ticks; stone 350/8/40; berries 200/5/100; fish 300/8/80), `block/DepositBlock` + `DepositBlockEntity` (stock, empty -> `depleted=true`, regrows slowly).
- Players mining a deposit do not break the block, only take from it gradually (ResourceEvents). Villagers use `GatherRates.harvest`.
- Assets generated by `tools/gen_economy.py::make_deposits`. Java not compiled.
- Next: boar / deer / elephant (meat), datapack turning off caves + scattering deposits on the ground, VillagerGatherGoal for hunter/fisher.

## Worldgen datapack (tools/gen_worldgen.py, step 3b)
- Caves off: 3 configured_carver (probability 0) + `minecraft:worldgen/noise_settings/overworld.json` override (final_density without cheese/spaghetti/noodle caves; vanilla source in `tools/vanilla_src`). Only affects NEW worlds.
- Deposits scattered by Forge biome modifiers (`forge:add_features`, step vegetal_decoration): gold_field_rich (hills/mountains/badlands, 1/14 chunks), gold_field_rare (1/90), stone_field (1/9), berry_field (forest/taiga/plains/savanna), fish_field (river/ocean/swamp).
- `remove_gold_ore` removes overworld gold ore. Iron/coal/copper... remain underground (dig down, since there are no caves).
- NOT verified in game: the `forge:is_overworld` tag, the noise_settings override, deposit density.

- Config `aoe2-common.toml`: disableVanillaMonsters (event/SpawnEvents.java, MobSpawnEvent.FinalizeSpawn; API not verified). Building design: place a block -> construction site + green/red frame, only built when the area is clear (see the conversation).

## Game animals (step 3c): tools/gen_game.py
- `entity/GameKind` (BOAR/DEER/ELEPHANT: health, damage, food when killed), `entity/WildGameEntity` (boar + elephant fight back, deer flee), `client/GameRenderer`, `client/GameModels` (GENERATED), textures `textures/entity/{wild_boar,deer,wild_elephant}.png`, loot tables, spawn eggs, biome modifiers `spawn_*` (biome tags in gen_game: boar forest/taiga/jungle/swamp, deer forest/plains, elephant savanna/jungle).
- A player's kill gives: boar +55 Food, deer +25, elephant +130 (GatherRates.forKill). The elephant model can be reused for the Battle Elephant later (shared GameModels.createElephant).
- 3D preview: `python3 tools/gen_game.py --preview out.png`.
- NOT there yet: villagers hunting / fishing (needs Hunter/Fisher jobs), own sounds (pig/sheep/ravager sounds used for now). Java not compiled; the QuadrupedModel constructor and SpawnPlacementRegisterEvent not verified.
- Fix: villager_spawn_egg had no item model before, now generated.

## Hunter / Fisher + livestock (step 3d)
- Professions HUNTER (Hunting Area `hunt_area`, holds a bow) and FISHER (Fishing Area `fish_area`, fishing rod) added; change job by empty-hand right click (cycle IDLE→...→HUNTER→FISHER).
- Hunter (`VillagerGatherGoal.hunt`): looks for animals within 16 blocks of the Hunting Area: wild game (boar/deer/elephant) and the owner's or unowned sheep/pigs; hits 5 damage every 14 ticks, on a kill adds Food (GatherRates.forKill) to the bag and takes it to the Drop-off. Flees below 9 health; does not hunt elephants below 14 health.
- Fisher: only takes fish deposits (DepositKind.FISH), stands on the shore (reach 4 blocks, water blocks the path); deposits too far from shore are skipped for 30 seconds. Farmers no longer take fish deposits.
- Sheep/pigs change side (`event/LivestockEvents`): every 2 seconds whoever (soldier/villager/player) is nearest within 6 blocks becomes the owner (NBT `Aoe2Owner`); happy_villager particles on change of owner. Chickens unchanged.
- Not verified: Java not compiled; the fisher's path to the shore; hunter vs elephant.

## Real camps (step 4a): one-time building placement system
- Blueprint items `lumber_camp`, `mining_camp`, `mill` (tools/gen_buildings.py generates `building/Building.java`, `data/aoe2/buildings/*.json`, icons, recipes). Use on the ground (top face of a block) -> takes 100 Wood and places a **Construction Site**; the blueprint is not lost. The front turns towards the player.
- `building/BuildingPlacement` (geometry + checks: water, slope >3, blocks in the way, height; fills the foundation), `BuildingTemplate` (reads JSON), `block/ConstructionSiteBlock(+Entity)`: checks every 10 ticks; waits while a player is in the footprint (warning), pushes mobs/soldiers out after 3 seconds; when clear builds 1 layer per 50 ticks; cancels and refunds after waiting >5 minutes; breaking the site block = cancel + clear + refund.
- Cores: `lumber_camp_core`, `mining_camp_core`, `mill_core` (AreaKind not placeable, no item). `AreaKind.accepts(ResourceType)`; `AreaRegistry.nearestDrop`: villagers deliver by type (Lumber Camp = Wood, Mining Camp = Gold+Stone, Mill = Food; Drop-off Post takes everything).
- Client: `client/BuildPreview` draws the green/red footprint + a yellow front tile while holding a blueprint.
- Not yet: collapse when the core is broken (only loses the delivery function), refund when the owner is offline, Town Center/Dock/Barracks..., villagers building themselves (for now they only wait for mobs to leave), rotation by key. Java not compiled; BlockStateParser/renderLineBox/RenderLevelStageEvent not verified.
- (Polish) Camps are now 7x7 (Lumber/Mining 7-8 tall, Mill 9): pitched stair roofs (facing = high side), dirt path floor at `y=-1` (the template allows layer y=-1, built with layer 0, returns dirt on cancel), stone mound + ore + rail shaft at the Mining Camp, windmill sails. 3D preview: `python3 tools/gen_buildings.py --preview out.png` (tools/block_render.py, shapes approximate).

- Lumber Camp redesigned 9x9x7 after the AoE2 one: gate + blue flag, fence, crane, hanging saw, stonecutter, wood rack, wood pile, barrels/chests/cauldron. All 128 floor blocks at y=-1.


## Display rule: replacement lines take exactly the same cell (v425)
When a civ has a line/unit that REPLACES a common main line (Raider for Militia, Norse Bowman for Archer, Mounted Crossbowman for Cavalry Archer, Catapult Galleon for Cannon Galleon, Highlander for Champion...), every summary picture / table must put the replacement IN the original's cell (with the label "replaces ..."), not leave the original cell crossed out with a new cell elsewhere. The pairs are in `tools/aoe2_civs.py: REPLACES`; add new pairs there when adding a civ. A unit with a "main owner" that other civs also have (Varangian Guard: Byzantines + Vikings) is declared in `SHARED_UPGRADES`.


## Waiting (noted v433)
- The user will later ask for: Gemini prompts for icons, weapons, shields, armour of Scara (Franks) and the Camara icon (Goths). Generated art is used for now.
- Scara: Franks, Stable, Imperial, a separate unit, at most 6 (TrainRecipe.maxAlive, checked in OwnedBlockEntity.enqueue; counts only the queue of the queueing building + living units). Camara: Goths, Dock, ship_camara. Dromon 10% cheaper for Goths (MilTech.cost).

## Prompt rules (user's request)
- Every Gemini prompt must be SELF-CONTAINED: each code block includes the common style block (2x2 multi-view FRONT/SIDE/BACK/TOP-DOWN, magenta background #FF00FF, no shadows/water/watermark, plain sail so it can be dyed in the team colour), so the user copies once. Do not split off a "common block".

## Separate weapons mod (weapons-mod, mod id `aoe2weapons`)
- Folder `weapons-mod/` is a standalone mod with only the **dyeable AoE2 weapons, shields and armour**, NO soldiers / buildings / economy.
- It is **generated** from the main mod by `python3 tools/sync_weapons_mod.py` (do not edit `weapons-mod/` by hand; the hand-written part is in `tools/weapons_template/`).
- **RULE: whenever you add / change / remove a weapon in `ModItems`, `ModTiers`, `SpearItem`, a model, texture, lang, recipe or counter number in `CombatEvents`, run the script again and commit `weapons-mod/` too.** CI has a `--check` step that fails if forgotten.
- An item counts as a weapon if made with `SwordItem / SpearItem / ArcherBowItem / UnitCrossbowItem / HandCannonItem / JavelinItem` (or is in the script's `EXTRA_WEAPONS`). New weapon mechanics (beyond the simple counter table) must be added to `tools/weapons_template/event/WeaponCombat.java`.
- To try: `cd weapons-mod && ../gradlew runClient`. Jar: `cd weapons-mod && ../gradlew build` (file in `weapons-mod/build/libs/`).
