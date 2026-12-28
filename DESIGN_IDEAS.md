# Design ideas (NOT implemented; for after the first tested build)

Fan-made differentiators from AoE2. Ages: Dark / Feudal / Castle (3rd age) / Imperial.

## Sanguo (Three Realms) - separate civ from Chinese
- One civ, three branches: Cao Wei, Shu Han, Eastern Wu. Branch is chosen ONCE when advancing to Castle Age (3rd age): the single "advance" button becomes three buttons, each costs the normal Castle price + an extra fee (proposal: +200 gold, tune after testing). Other branches become locked.
- Each branch: army bonus + its own unique unit (draft: Tiger Cavalry / Rattan Guard / River Marine) + a small eco bonus.
- Sanguo also keeps a civ-wide eco bonus from Dark Age (draft: villagers gather a little faster, eco techs 10% cheaper).
- Needs: mutually exclusive tech group in Techs, per-player branch data, 3 variants of castle_age, UI, sync, tech-tree card.

## Siam (Xiang La / Ayutthaya) - elephant + infantry civ (trade on the side)
Bonuses (from the user):
- Battle Elephant: +1 / +2 attack vs buildings in Castle / Imperial Age.
- Mills are replaced by the Wheat Stockpile: every 200 food deposited there, the player gets +50 food (draft: may need tuning to +40).
- Infantry techs (Barracks + Blacksmith) cost 20% less and research 25% faster.
- Trade Cart: +10% speed, and each trade also yields wood equal to 10% of the gold earned.
Unique techs (names are drafts):
- Tusk Blades (Castle Age): Battle Elephant +5 attack vs cavalry, +3 vs camel units.
- Matchlock Sidearms (Imperial Age): the Castle unique infantry fires one short gun shot every 20 seconds.
Open: unique infantry name, the Battle Elephant unit itself (new model), Wheat Stockpile building (model, icon, techs), `lacks` list, Siam art prompts.

## Krabi Guard (Siam unique infantry, Castle Age trained at the Castle; Elite in Imperial)
- Name is invented, inspired by the Thai martial art Krabi-Krabong (twin swords); no known historical unit with this exact name.
- Role: fast skirmishing swordsman, strong vs infantry and archers, weak vs ranged/gunpowder. LOW HP (thin), light armor.
- Abilities: Twin Blades (faster attacks, lower damage per hit than Man-at-Arms) and Parry (the first melee hit it takes is reduced; draft: reset after a few seconds out of melee).
- Unique tech Matchlock Sidearms (Imperial): one short gun shot every 20 seconds, armor-piercing, short range.
- Elite Krabi Guard (Imperial): more HP and armor, stronger Parry.
- Stats are drafts; balance after the first tested build.

## Persian civ (WHEN the user adds it) - unique unit swap: Immortal instead of War Elephant
Requested by the user on 2026-11-08 (v344 session). Do this when/if the Persian civ is added.
- Unique unit = **Immortal** (replaces War Elephant as the Persian UU, trained at the Castle; Elite in Imperial).
  - ONE unit with TWO separate weapons, chosen by what it attacks:
    - Target is an ARCHER-type unit (foot archers, cavalry archers, skirmishers, ranged units) -> it THROWS A JAVELIN like the Skirmisher, but with MORE damage than a Skirmisher (ranged mode).
    - Target is a MELEE unit -> it DRAWS A SWORD and fights in melee (melee mode).
  - Needs: weapon switching per target class (held item + animation + goal logic that picks ranged vs melee), own model / icons / lang / tech tree entry. Stats are drafts; balance after the first test.
- **War Elephant** becomes a normal unit **trained at the Stable** (not a UU any more), with:
  - a **cap of 5 War Elephants alive/queued at the same time** per player (train button locks at 5, tooltip says why);
  - a **slight nerf to HP and attack** versus the old War Elephant stats.

## Champa civ (idea, not implemented; user is drawing concept art)
Theme: sea trade + mobile raiding. Southeast Asia civ distinct from the AoE2 Khmer / Vietnamese / Malay / Burmese (Champa = Cham kingdom, separate from Khmer; Majapahit/Srivijaya belong to Malay so are not used).
Bonuses (user's draft):
- Archery Range units cost -5% / -6% / -7% in Feudal / Castle / Imperial Age.
- Gold Miners mine gold 5% faster, and walk 10% faster when carrying gold to a drop-off building.
- Light Cavalry and Hussar deal bonus damage to villagers, trade carts, monks and economic buildings (amount and building list still to decide, e.g. +25%).
- Get 1 free trade cart when building a Market; 1 free trade cog when building a Harbor (no ships/harbor in the mod yet: postpone, or replace by a gold reward).
Unique Unit: **Shilashva** (Elite: **Shilashva Mahavira**), name invented from Sanskrit shila "stone" + ashva "horse" (not verified).
- Cavalry with 2 modes: mode 1 throws stones at range, mode 2 draws a sword for melee. Fragile, damage in both modes is mediocre, only strong when massed, but trains very fast and is cheap.
- Mode switch is MANUAL (a button, a few seconds to switch) to differ from the Persian Immortal (automatic switch by target type, see the Persian section above).
Suggested identity: strong economy and mobility, weak heavy infantry and siege. Visual: red-orange fired-brick Cham towers, blue/white for harbor and ships (to stay apart from Khmer grey stone).

### Champa tech tree (draft, user: "also fine"; names are AoE2 standard, check against the mod's tech ids)
Strong: Archery Range (all, incl. Thumb Ring / Parthian Tactics / Bracer; no Rocket Soldier), Stable light cavalry (Scout, Light Cavalry, Hussar, Shilashva, Battle Elephant; Bloodlines + Husbandry; NO Knight line, NO Chivalry), economy (Gold Shaft Mining, Wheelbarrow, Hand Cart, Caravan, Guilds; no Stone Shaft Mining / Crop Rotation), Market and trade.
Weak: Barracks stops at Man-at-Arms / Long Swordsman / Pikeman (no Two-Handed / Champion / Halberdier), Siege Workshop only Scorpion + Mangonel, Blacksmith without Plate Mail, defence only Watch Tower / Guard Tower + Palisade / Stone Wall (no Keep, no Fortified Wall), Monastery without Block Printing / Theocracy.
Identity: strong economy + mobility + raiding; weak heavy infantry, heavy cavalry, siege, static defence.

### Champa unique techs (user)
- Tech 1 (Castle Age): Battle Elephants deal +25% damage to buildings and siege weapons (Champa still has war elephants; Battle Elephant is available at the Stable).
- Tech 2 (Imperial Age): the Castle cavalry (Shilashva in stone-throwing mode) and the Archer line have PIERCING attacks (projectiles pass through targets). Balance idea: hits up to 2 targets in a line, second target takes reduced damage (e.g. 50%), so it is strong against mass infantry but not a free double damage.
Names (invented from Sanskrit roots, not verified): Tech 1 = **Gajaprahara** (gaja "elephant" + prahara "strike"); Tech 2 = **Vajrabhedana** (vajra "thunderbolt" + bhedana "piercing"). Piercing balance as proposed above (max 2 targets in a line, second target ~50% damage).

Status: Champa is postponed to a later version (not in the first shared beta). Naval units / harbor also postponed (the free trade cog bonus needs them).

## Elves (fifth faction, inspired by Twilight Forest): idea saved 02/12/2026
Status: no faction yet. Only 2 preview units exist (Elf Warden, Elf Ranger, v601, spawn egg and Summon Card only). The Nether faction comes before the Elves; Steampunk was dropped.

Principle: take only the theme as inspiration, copy no Twilight Forest assets (its licence has not been verified). Use vanilla mobs, credited skins, or draw our own.

### Proposed units
| Unit | Frame / source | Role |
|---|---|---|
| Elf Gatherer | Villager, own green skin | Worker: chops wood fast, mines gold slowly |
| Elf Warden | Humanoid frame + Wood Elf skin (done) | Iron sword infantry |
| Elf Ranger | Humanoid frame + Woodland Elf skin (done), vanilla bow | Ranged archer |
| Wolf Rider | One Wolf entity with a rider (like a Spider Jockey) | Fast cavalry |
| Elf Cavalry | Existing horse | Heavy cavalry |
| Druid | Witch or Evoker | Healing |
| Shadow Mage | Illusioner | Mid-range caster, stuns / slows |
| Treant | **Preferred:** the Treant model of Wandering Orc (MIT according to the project page, converted to Java cubes); fallback: moss-covered Iron Golem or a CC BY model baked to cubes | Biggest tank, anti-building |
| Spriggan | Spriggan model of Wandering Orc (MIT according to the project page, has cast / dig animations) | Forest spirit caster / support, replaces or adds to Shadow Mage / Druid |
| Sprite Scout | Allay or Bee | Flying scout, low health |

### Proposed buildings
Town Center (tree house: oak, cherry, azalea), Grove Barracks, Archery Glade (archers + Wolf Rider + Cavalry, no Stable), Druid Grove (Druid, Shadow Mage, research), Ent Nest (Treant), Lumber Camp, Gold Mine, Living Watchtower (one-tile combined tower). No walls, no gates.

### Own mechanics
- Forest blessing: slow healing near trees / leaves (read the blocks in game).
- Stealth: Rangers in leaves are harder to spot (not sure it is feasible with the current AI, the code must be checked).
- The economy is still Wood + Gold.

### Suggested research
Elven Longbow, Forest Armor, Wolf Bond, Rite of Thorns (Treant), Sprite Swarm.

### Sources and credits (used / candidates)
- Already used (CREDITS.md): Rich's Races: Wood Elves (richcareylol, GPLv3 according to the CurseForge page; texture edited from skins by tunatotumble and leawyantha); Woodland Elf by Braintous (Planet Minecraft). The mod author asks to be sent a link on release.
- Not used yet: the second Woodland Elf skin (link woodland-elf-2137287, author The_Villager according to the user); 6 ear textures (`*_ears_texture.png`, the ear layer would have to be rewritten with our own code); the Elven Bow texture.
- Candidate CC BY 4.0 models on Sketchfab (credit needed if used): Treeman (DJMaesen), Ancient Forest Golem (LBruene), Dryad Guardian (Skodvirr), Some Minecraft creatures (VoxelBear), Low Poly Forest Druid (Roflan).
- Rejected: Friends & Foes (CC BY-NC-ND), Simple Wooden Armor (ARR), Alfheim (1.7.10), Elder Origins (ARR), Forest Defender / Archer / Elf Minecraft Girl / Blockbench Dryad (licence unclear or paid).

### Open items
- Rewrite the pointed-ear layer for the Elves (small cubes on the head).
- Treant and Spriggan: use the Wandering Orc models (see the section below, only with the author's correct MIT copyright line); fallback is a moss-covered Iron Golem or a baked CC BY model.
- Decide whether to do Stealth and Forest blessing.
- The Elf Gatherer needs its own skin on the Villager frame.
- Fix the names and list of Elf buildings before ordering drawings.

## Orc (a later faction): idea saved 02/12/2026
Status: idea only, not made. The user sent the "Orc Pack Models" package (publicly posted on 9Minecraft). Nothing from it has been copied into the repo.

### What is in the package
- 7 Blockbench models (.bbmodel, all cubes so they fit the Minecraft style, with animations): orc_minion (63 cubes, 5 anims), orc_warrior (115 cubes, 8 anims), orc_archer (130 cubes, 4 anims, with crossbow), orc_shield (2 cubes), orc_giant (117 cubes, 9 anims), orc_king (259 cubes, 12 anims), orc_boar (80 cubes, 3 anims, mount of the Orc King).
- Large textures: warrior, giant, king, boar 256x256; minion 128x128; archer 64x64 (shares the warrior and crossbow textures).
- Made for Spigot servers: ModelEngine + MythicMobs + MCPets (.yml files and a `modelengine` resource pack). Not a Forge mod, so it cannot be used directly; using it would mean opening the .bbmodel in Blockbench, exporting to a Forge Java model and writing the animations / renderer ourselves (like the existing AoeUnitRenderer).
- Author name in the MythicMobs files: "samus2002". There is also a line "User: Twillight_L1" (most likely the downloader's mark).

### Licence: the package is a paid product, do NOT use (updated 02/12/2026)
- Source found: https://mcmodels.net/model/orc-pack , the "SamusDev" shop, USD 34.99, no free version. The content matches the package the user sent (Minion, Warrior, Archer, Giant, King, Boar, with resource pack and sounds).
- The shop page states no terms for reuse or redistribution. The 9Minecraft copy is a repost (not an official channel of the author), so it gives no basis for permission.
- Conclusion: no model, texture or sound of this package goes into the mod. Using it would require buying it or written permission from SamusDev (this mod is GPL-3.0 and may be public, so the terms must be asked explicitly).
- Alternative for an Orc faction: draw on vanilla frames (Vindicator, Piglin, Iron Golem with green skin, Ravager as mount) or find CC BY models.

### Suggested mapping (only with a valid licence)
Minion = tier 1, Warrior = infantry, Archer = bow / crossbow, Shield = shield item, Giant = tank, Boar = cavalry, King = hero / final unit. Note: the models are big, so set the unit's hitbox and scale to match.

### Elves: Treant and Spriggan candidates from the Wandering Orc mod: idea saved 02/12/2026
Two "tree" mobs of the Wandering Orc mod could be Elf units: **Treant** (big tank, a good replacement for the moss Iron Golem plan) and **Spriggan** (forest spirit caster / support, with a cast attack and digging into the ground). Nothing has been copied into the repo.

Data read from `wandering_orc-1.2.7-1.20.1.jar` (sent by the user):
- Treant: 25 cubes, 10 bones, animations: walk, idle, attack, attack2, planting. Texture `treant.png` 128x128. Also the blocks `treant_sapling`, `treant_essence_dirt`, the item `treant_essence`, the sound `treant_ambience` x3.
- Spriggan: 23 cubes, 16 bones, animations: idle, walk, walk_back, cast, cast_go_transition, cast_end_transition, attack, attack2, dig. Texture `spriggan.png` 128x128, with projectile and glowmask.
- GeckoLib format (`.geo.json` + `.animation.json`), so it must be converted to Java cube models with rewritten animations, or GeckoLib added to the mod.

**Licence: unclear and contradictory, do NOT use until confirmed**
- The CurseForge page of file 1.2.0 says MIT (1.20.1, Forge and Fabric).
- But `fabric.mod.json` of the 1.2.7 jar itself says `"license": "ARR"` (All Rights Reserved), author "Malfu!". The mod may have changed licence in a later version, or the CurseForge page differs from the file. This 1.2.7 jar is the Fabric version and depends on fabric-api, geckolib >= 4.4 and azurelib armor >= 2.0.14.
- To do: ask the author Malfu! (or read the official page for 1.2.7) for the current terms. If ARR, do not use. If MIT also for 1.2.7, credit it in CREDITS.md.
- Update 02/12/2026: the 1.2.1 jar was checked too and 1.2.7 was sent again (same hash as before): both are Fabric builds (only `fabric.mod.json`, no `mods.toml`) and both say `"license": "ARR"`. There is no Forge build to compare. The `contact` entry in the jar still holds Fabric's template values (fabricmc.net, fabric-example-mod), so the metadata may not have been edited carefully by the author. Conclusion: unchanged, no assets used until Malfu! confirms.
- Update 02/12/2026 (screenshot of the CurseForge project page sent by the user): the Details box of the Wandering Orc project (Project ID 1204701) says **License: MIT License**, Mod Loaders: Fabric and Forge, Game Version 1.20.1; the file list (1.2.0 to 1.2.7) is all tagged Forge +1. The user decided to take the project page as the basis. So Treant and Spriggan are **feasible** licence-wise: treated as MIT per the official declaration on the download page, although `fabric.mod.json` in the jar says "ARR" (the 1.2.1 and 1.2.7 jars contain Fabric code only, without `mods.toml`; most likely an unedited template value).
- When actually used: add Wandering Orc (Malfu!, MIT, https://www.curseforge.com/minecraft/mc-mods/wandering-orc) to CREDITS.md, with the full MIT licence text and the author's copyright line (to be taken from the project's licence page before it goes into the repo). Remaining risk: the page and the jar disagree, so consider messaging the author for confirmation on release.
- Suggested way: take only the textures and `*.geo.json`, convert to Forge Java cube models and write the animations ourselves (do not add GeckoLib / AzureLib to the mod).

## Content strategy for new factions (decided by the user 02/12/2026)
From now on: **combine** free resources with a clear licence (vanilla, open mods, Sketchfab CC BY) where possible, then **hire cheaply** for what is missing (usually models, special skins, building drawings). Do not draw with AI (the results were not good, already tried), do not use paid packs taken from repost sites.

Checks before using any resource: (1) read the licence on the original page, do not trust reposts; (2) if the jar and the page disagree, record both and ask the author on release; (3) credit in CREDITS.md; (4) take only textures / models, never another mod's code.

### Elves: what exists and what is missing
| Item | Available (free) | Missing (to commission or find) |
|---|---|---|
| People (Warden, Ranger) | 6 Wood Elf skins (Rich's Races) + Woodland Elf skin (Braintous) | Pointed ears (rewrite in code), Druid, Shadow Mage, Gatherer (skin on Villager frame) |
| Big guard | Treant, Spriggan (Wandering Orc, MIT per the project page) | Convert the GeckoLib model to Java cubes (our work, no commission) |
| Cavalry, flying | Vanilla (Wolf, Horse, Allay, Bee) | A rider skin for the Wolf Rider |
| Buildings | None | Elf building drawings (tree houses): Town Center, House, Barracks, Archery Glade, Druid Grove, Ent Nest, camps, tower |
| Sounds, icons | Vanilla | Own research icons if needed |

### Noted for later factions
- Nether: roster recorded (Piglin, Hoglin, Blaze, Strider...), mostly on vanilla frames; no outside resources searched yet.
- Orc: SamusDev's Orc Pack is a paid product, not used. Free models/skins must be found or commissioned.

## Old cannon for Human (Cannon / Bombard): idea saved 02/12/2026
The user sent `Minecraft - Old Cannon.zip` (author unknown at first; no licence in the package). Before that a Sketchfab link "Minecraft - Wagon Cannon (Free)" by Mr.Chilly (downloaded through Mega, no licence stated). Nothing has been copied into the repo.
- Contents: a Minecraft-style Blockbench model, 98 cubes, 1 animation, texture 128x128, about 21 x 22 x 44 px (≈ 1.3 x 1.4 x 2.75 blocks), with OBJ/FBX versions and a preview picture. Looks: grey iron barrel, wooden body, golden wheels, fuse on top. Fits the role of the Human Cannon (`bombard_cannon`).
- Update 02/12/2026: the user confirmed that "Old Cannon" is only the name inside the package; this is the "Minecraft - Wagon Cannon (Free)" model by **Mr.Chilly** (Sketchfab, free download via Mega). The Sketchfab page states no licence and has no NoAI tag. The terms for use in a public mod are unclear: message Mr.Chilly (Discord on the page) for a one-line confirmation, then credit in CREDITS.md.
- Technical: convert the model to a Forge Java model (drawn by its own renderer like `SiegeRenderer`); the only animation is probably the firing effect, to be checked in Blockbench.

## Steam Engine (Human, Siege Workshop): idea, not made
- Inspired by the Siege Engine of the Warcraft 3 Humans (the mod's Human partly comes from WC3, so steam does not clash). Proposed unit name `steam_engine`.
- Role: heavy siege vehicle, very tough, strong against buildings, weak against troops (needs escort). Suggestion: ~190 gold, 60 wood, population 4, Age 3, Siege Workshop, Human only. Numbers to be balanced later. Extension: can hit flying units (like Barrage) once flyers exist.
- Model: "Steam Tank" on Sketchfab, https://sketchfab.com/3d-models/steam-tank-14d0c0df2d4e49dabca8d62a5f1831ce . The user says they filtered for CC BY without a NoAI tag (Claude could not read the page; author and triangle count not confirmed). Must be rebuilt from cubes (no direct import), through SiegeModels like the Wagon Cannon.
- Remaining: the user sends the model file (glTF/OBJ/FBX) + pictures from several angles + author name; then one pass like the Wolf (UnitType, Balance, TrainRecipe, lang, spawn egg, card, voice, model, CREDITS.md).
- REMIND the user: the Steam Tank model file and author are needed.

## Nether (Piglin): buildings and the Nether spread mechanic (idea, not made)
- The user's decision: for Nether, widen the `Building` frame to fit the buildings (do not shrink buildings, scaling down loses detail), and apply the Nether spread on the overworld like the Piglin faction of Reign of Nether (RoN).
- RoN's mechanic (read from the dev source on the machine; take the idea only and write it ourselves): the central building (CentralPortal) creates a `NetherZone` centred under it, starting radius 6, maximum 30; the zone spreads gradually and turns overworld blocks into Nether blocks (mapping table `NetherBlocks`: grass -> nylium, stone -> netherrack ...), with a restoring mode when the building is lost. Other Piglin buildings can only be built when most tiles below are already Nether blocks (`isOnNetherBlocks`, threshold MIN_NETHER_BLOCKS_PERCENT), except the basic/Pocket Portal and CentralPortal. A gamerule turns the conversion on and off.
- Candidate buildings (.litematic files sent by the user on 02/12): Nether Fantasy Hoglin Stable (SussyFalcon, 18x10x19, crimson) -> Stable for Hoglin Cavalry; Nether Fantasy House (SussyFalcon, 13x13x9, 143 bedrock base blocks to remove) -> House / Barracks; Nether Torch Decoration (jjeroen, 11x15x11) and Nether Geode Portal (Miah5, 19x15x9) -> decoration or special building; Decorative Nether Portal (nikos) and Warped Village #1 (WitchMorgana00) do not fit (overworld materials).
- Remaining: a .litematic reader is needed (import_schem.py only reads .schem Sponge v2); confirm the source and licence of each file before use and credit the author in CREDITS.md; widen the Building frame for Nether; Civ Nether; NetherZone and block table; Nether units (Piglin, Piglin Brute, Hoglin, Wither Skeleton, Blaze, Strider, Magma Cube, Ghast; Hoglin Cavalry); Nether air units (Blaze / Ghast) use the air mechanics of v606.
- Decision (02/12): Nether Torch Decoration (jjeroen, 11x15x11, nether brick + fire) becomes the Blaze training building of Nether (RoN has a similar Flame Sanctuary; own proposed name in the mod, for example "Flame Spire"). The Blaze flies, so it uses the v606 air mechanics (hovers, only ranged units can hit it; it shoots fireballs, so it is naturally ranged). The Building frame must be widened (15+ tall). The licence of jjeroen's file must be confirmed first.

## Nether: identity and balance (direction agreed, not made)
- Play style: territorial defence, slow push towards the enemy (like the Piglins in RoN, similar to "creep"): buildings can only be placed on Nether blocks, so advancing means widening the Nether zone first (Portal / zone-spreading building); the zone shrinks when the spreading building is lost.
- Balance proposals (untested, need simulation / playtesting): stronger inside its own zone (healing, more health, cheaper defences), weaker outside; big, sturdy, slow-built buildings; attacks mainly with air (Blaze, Ghast) and siege, ground troops hold the line.
- Bigger buildings with the widened frame: keep the total build time about the same by lowering layerTicks in proportion to the layers (as for Witch Hut / Crypt / Swamp Nest); price rises only about 20–40% (not linearly with volume); health grows with size; training / rally areas computed from the new frame; few buildings of the big kind (Stable, Barracks, Town Center).
- Difference from other factions: Human balanced on many fronts; Nomad mobile harassment; Horde numerous, cheap, swarm attacks; Nether few but solid, advances by territory.
- Risks: a passive player drags the match out (there must be a reason to push, for example resources only outside the zone); the zone buildings become the number one target so they must be sturdy enough; Nether loses out if slow building is not compensated.
- Small portal as resource drop-off + Nether zone opener (02/12): "Dark Nether Portal" by Legogdo (9Minecraft, .litematic, 5x7x8, 88 blocks: nether brick + 10 obsidian + 6 nether_portal) becomes Nether's basic Portal: the first building, cheap, quick to build, both opens the zone and takes resources. Technical: the mod picks drop-offs with `AreaKind.accepts(ResourceType)` + `AreaRegistry.nearestDrop`, so only a new Nether AreaKind accepting wood and gold is needed (one type or two like Lumber / Mining Camp not decided; the faction only has gold + wood, so one is simplest). On import replace the 6 `nether_portal` tiles with another decorative block (real portal blocks can trigger vanilla mechanics). The Portal only takes resources on Nether blocks; to gather outside, open the zone first. Add the building name to tools/import_litematic.py and credit Legogdo in CREDITS.md when importing.
- Three Portals on the same frame / same gate (02/12): the middle gate stays, only the outer decoration and function differ: basic Portal (drop-off + zone), BLUE-decorated Portal = housing (replaces House), RED-decorated Portal = barracks (replaces Barracks, trains infantry). Each is built from scratch (no upgrade in place, because the mod cannot swap a built building's block template). How: three buildings with the same frame size, each with its own AreaKind and block template (`<id>_nether.json`). Material suggestions readable from the RTS camera: blue = warped (warped planks / nylium, soul lantern, blue lights), red = crimson (crimson planks / nether wart block, fire, red banners). Art: adapt Legogdo's Dark Nether Portal (add walls, lights, roof) or hire a builder for something nicer. Check the empty core tile + blue_wool on import. Nether House (SussyFalcon) can go to another building (no longer House / Barracks).
- Nether House (SussyFalcon, 13x13x9, crimson + blackstone + basalt, soul lantern) = Nether's technology research building (02/12), in the role of University / Blacksmith of the other factions. Technical: technologies are attached to an `AreaKind` (see `Techs.mil(AreaKind.X, ...)`), so only one new Nether AreaKind with the technologies declared in it is needed. In the draft the core tile is occupied by a block: a way must be opened / tile (6,0,4) cleared before placing blue_wool. Technology names to be decided later (identity: territory / defence / fire).

## Note: units that are NOT in the game (only old ids left in the code)
- Not there: Man-at-Arms, Long Swordsman, Militia, Cavalier, Paladin (and similar AoE2-style upgrade tiers). The mod has one unit per line: Swordman, Knight, Axeman, Pillager, Raider, Ashigaru, Rocket Soldier...
- When doing skins / icons / balance, only consider real units in `UnitType`. The old ids in `UnitArt` / `Civ` are leftovers; do not add new content for them.

## Nether: proposed units, buildings and technologies (all saved ideas merged; 03/12/2026, not made)
Economy: Wood + Gold only, delivered at the Portal. Frames: vanilla (Piglin, Hoglin, Wither Skeleton, Blaze, Ghast, Magma Cube); air units use the v606 mechanics. Every building (except the basic Portal) can only be built on Nether blocks (zone radius 6 -> 30 as in RoN).

### Buildings (matched to what was chosen)
| Building | Template source | Role |
|---|---|---|
| Portal (basic) | Dark Nether Portal (Legogdo) | Wood + gold drop-off, opens the Nether zone; first building |
| Blue Portal (warped) | same portal frame | Housing (replaces House) |
| Red Portal (crimson) | same portal frame | Barracks: Grunt, Headhunter, Marksman, Brute |
| Hoglin Stable | Compact Hoglin Stable | Hoglin (Headhunter rides with the Mount button) |
| Flame Spire | Nether Torch Decoration (jjeroen) | Blaze, Ghast (air) |
| Nether House ("Bastion" in RoN) | Nether Fantasy House (SussyFalcon) | Technology research (replaces Blacksmith / University) |
| Fortress (Citadel) | candidates: the Citadel of Bygone Nether (MIT) or BetterNether's city_tower (MIT) | Big defence tower + Wither Skeleton, Magma Cube (preview the nbt first) |

### Units (11)
| Unit | Frame | Trained at | Role |
|---|---|---|---|
| Piglin Laborer | Piglin (unarmed) | Portal | Worker: chops wood, mines gold (faster than a normal villager) |
| Piglin Grunt | Piglin + gold sword | Red Portal | Basic cheap infantry |
| Piglin Headhunter | Piglin + javelin | Red Portal | Skirmisher, counters cavalry / Hoglin |
| Piglin Marksman | Piglin Brute skin + crossbow | Red Portal | Basic ranged, can hit flyers |
| Piglin Brute | Piglin Brute + axe | Red Portal (Age 2) | Tough slow melee tank |
| Hoglin | Hoglin | Hoglin Stable | Charging cavalry, strong against infantry |
| Hoglin Rider | Hoglin + seated Piglin | Hoglin Stable (Age 3) | Heavy cavalry (rider mechanic like Spider Jockey) |
| Wither Skeleton | Wither Skeleton | Fortress (Age 3) | Heavy infantry, withering attack (damage over time) |
| Blaze | Blaze | Flame Spire | Ranged air, shoots fire, fragile |
| Ghast | Ghast | Flame Spire (Age 3) | Air siege: exploding fireball, slow, expensive |
| Magma Cube | Magma Cube | Fortress (Age 3) | Building breaker, splits into 2 small ones on death |

Options from Bygone Nether (MIT, models need conversion to Java cubes): Wither Skeleton Horse (as a "Wither Rider"), Wraither (soul caster), Piglin Hunter (replaces the Headhunter with its own model). BetterNether: Flying Pig as a cheap flying scout, Naga as a final hero; not needed yet.

### Technologies (researched at the Nether House, names follow the territory + fire identity)
Territory (signature):
- Crimson Spread (Age 1): +4 maximum Nether zone radius, the zone spreads faster.
- Warped Roots (Age 2): buildings inside the zone build 15% faster.
- Hellfire Ward (Age 2): troops inside the zone slowly heal.
- Soul Foundry (Age 3): +4 more radius, buildings inside the zone +15% health.
Economy:
- Gold Sense (Age 1): +25% gold mined. Ember Axes (Age 1): +25% wood. Piglin Barter (Age 2): every gold delivery gives 10% more (Piglins love gold).
Military (instead of the Blacksmith):
- Gilded Blades (+1/+2 melee damage, Age 1/2), Blackstone Plating (+1/+2 melee armour), Netherite Fletching (+1/+2 ranged damage), Basalt Shields (+pierce armour).
- Piglin Fury: Brute / Grunt rage below 50% health (+damage). Hoglin Charge: Hoglin / Rider charge faster. Blaze Rods (+Blaze range), Ghast Tears (+Ghast blast radius), Wither Touch (+wither damage), Fireproof (immune to fire / lava, Magma Cube heals standing in lava).
Balance experience: every territory technology must cost wood + gold and time; building outside the zone is impossible, so Crimson Spread is the number one target.

### Open items
- A .nbt importer (BetterNether / Bygone Nether) to preview the city / Citadel, then choose for Fortress, Piglin Marksman house...
- Decide the Portal core (core tile occupied), the drop-off type (gold + wood as one type), which technologies are really needed, number balance.
- Order of work: Civ Nether + Piglin Laborer + Portal -> NetherZone -> Red / Blue Portal + Grunt, Marksman -> Hoglin Stable -> Flame Spire + Blaze -> Nether House + technologies -> Fortress + Wither / Magma / Ghast.

### Previewing .nbt buildings (03/12/2026, tools/preview_nbt.py, pictures in tools/art_nether/nbt_preview/)
A .nbt previewer was built (nothing imported into the game). The colours in the pictures are only approximate. Real sizes (width x height x depth), all bigger than any current building, so the Nether Building frame must be widened (direction agreed):
- BetterNether city (MIT, except the list in LICENSE.ASSETS): building_15 13x16x13, building_03 / 14 15x16x15, building_07 / 08 17x16x17 (multi-storey houses, red roofs or blue terraces, pillars); enchanter_01 / 02 9x18x12 and 9x15x12 (narrow towers, candidates for Nether House or an alternative Flame Spire); library_01 23x13x23; tower_01..04 17-19 x 30-32 x 17-19 (tall towers, candidates for Fortress / defence tower); park 19-21 x 10-12 x 19-31 (decoration); center 29x20x29 (too big, a candidate for Town Center / Capitol if wanted). Style: a colourful Nether "city", which fits rough Piglin style only partly, so weigh it.
- Bygone Nether (MIT): citadel_base 15x11x15 (warped blue, square fort shape, Fortress candidate), piglin_manor_1 / 2 28x20x23 (large red crimson house, candidate for Red Portal / Barracks or Town Center), large_skull 24x24x24 and catacomb are decoration / crypt.
- Comment: BetterNether city_building_15 (13x13) and enchanter suit House / Nether House; tower_01 suits Fortress; Piglin Manor suits Red Portal but is too big and could be cut at the base. A real import needs: a 1.20.1 palette reader (some BetterNether blocks belong to the BetterNether mod and do not exist in vanilla; they must be swapped for the nearest vanilla block).

## Note: the opponent AI is experimental (v825)

- The AI in this mod (`game/ai/AiBrain`) is our own experiment. Reign of Nether has no opponent AI yet: its README roadmap lists "Bots for PvP" last, and its `sandbox/` and `survival/` packages are a manual test mode and PvE waves, not a bot that plays the RTS.
- When RoN releases its own opponent AI, compare it with ours (build order, army control, handling of faction mechanics such as Nether zones, unit caps, abilities) and learn from it. Until then do not treat AI behaviour or its test results as a design reference.
