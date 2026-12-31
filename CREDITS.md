# Credits

*Rise of Cubic Empire: an unofficial, fan-made expansion for Reign of Nether.*

Rise of Cubic Empire is an **unofficial, fan-made expansion** of [Reign of Nether](https://github.com/SoLegendary/reignofnether) (RoN, by SoLegendary; 1.20.1 port by Goodbird), and is not affiliated with or endorsed by its author. **The current version is built directly on RoN's source code and assets** (GPL-3.0): the RTS engine, HUD, camera, and many units, buildings, textures, sounds and texts are RoN's, some of them changed. The Illager faction, the units listed below, further buildings and upgrades, and the balance are added by this project.

On 2026-12-08, the project owner asked SoLegendary (the author of Reign of Nether) on the RoN Discord whether this expansion could be posted as an addon in the RoN server; the author agreed ("yeah of course") and pointed to the server's addons channel. This is a direct message on Discord, not a written license: it covers sharing this mod as a RoN addon, and does not change the licenses of any file listed below.

This mod is released under the **GNU General Public License v3.0** (see `LICENSE`).

## Rise of Cubic Empire team
- Game design, balance and direction: RulerVN2 (project owner).
- **Nova Studio (Vietnam)**, commissioned by the project owner: the newest Illager (Nomad) buildings; The Horde buildings, which combine Reign of Nether's structures with versions rebuilt by Nova Studio; and the unit models and weapon models that follow them.
- Code: written with AI assistance (Claude, by Anthropic) and checked by an automated test suite (JUnit and Minecraft GameTests, run in CI) and by community beta testing.
- Scope note: the Nova Studio credit above is given at the level of these groups of assets; it does not list individual units or buildings. Assets listed in the sections below keep their own credit and license.

## Unit models, weapons and icons of the current version
Information given by the project owner on 2026-12-25.

| Part | Made by |
|---|---|
| Villager: Steam Engine, Steam Vanguard, soldier armour, Guild Musket | Nova Studio and @Hieu02 |
| Illager: War Wagon, weapons of the Raider and the Nordic Troops | Nova Studio (War Wagon: the texture was laid out again by this project's script `tools/even_texels.py`, from the studio's own colours and patterns) |
| Illager: Mounted Catapult | based on the project owner's own model, reworked with AI assistance |
| The Horde: Chainhook Brute | new model by a friend of the project owner, who used a "Mutant Zombie" (an enlarged zombie) as a reference and changed many details. The skin and torn shirt on its texture follow that model's texture sheet (CC BY, https://creativecommons.org/licenses/by/4.0/, per the project owner; its author is not known to us yet, please contact us to be named here); the face is the Minecraft zombie's |
| The Horde: Stitched Hulk (Abomination before the release) | model by Long; design inspired by the Abomination of Warcraft III (Blizzard Entertainment); not affiliated with or endorsed by Blizzard |
| The Horde: Acid Thrower | original model by Long, a friend of the project owner |
| Nether: Piglin Doctor (with Healing Ward and Scout Eye), Piglin Tarkan | @Hieu02 (Nova Studio) |
| Logo and upgrade icons | Nova Studio, with support from the Minecraft Việt Nam community |

**Use of AI tools:** according to the artists (passed on by the project owner on 2026-12-28), models by Nova Studio, @Hieu02 and Long were made by the artists and then refined with AI tools. This also applies to their models in the sections further down. We do not have a list per model yet.

Units with a section of their own further down keep the credit given there. The Chainhook Brute by Thắng Ngô described below was replaced by a newer model in 0.1.0-beta.2; its credit is kept for the record.

*The sections below were partly written for the older version of this mod (`legacy/`, paths with `aoe2`). They are kept because many of the assets were carried over.*

## Assets taken from Reign of Nether (GPL-3.0)
Source: Reign of Nether (SoLegendary; 1.20.1 port by Goodbird), licensed under GNU GPLv3.
- `src/main/resources/assets/aoe2/sounds/under_attack.ogg` (under-attack alert)
- `src/main/resources/assets/aoe2/sounds/victory.ogg` (victory)
- `src/main/resources/assets/aoe2/sounds/defeat.ogg` (defeat)
- `src/main/resources/assets/aoe2/sounds/dawn_rooster.ogg`, `dusk_wolf.ogg` (dawn / dusk announcements)
- `src/main/resources/assets/aoe2/sounds/ally.ogg`, `enemy.ogg`, `chat.ogg`, `sell_item.ogg` (alliance / war / message / trade sounds)
- Villager buildings converted block by block from RoN's structures (1.20.1-dev), plus one blue wool team-colour block each: `watchtower.nbt` -> `watch_tower_human.json`, `town_centre.nbt` -> `town_center_human.json`, `stockpile_oak.nbt` -> `lumber_camp_human.json` and `mining_camp_human.json`, `castle.nbt` -> `keep_human.json`, `villager_house.nbt` -> `house_human.json`, `barracks.nbt` -> `barracks_human.json`, `blacksmith.nbt` -> `blacksmith_human.json`. Converters: `tools/import_ron_nether.py`, `tools/import_ron_human.py`.
- `src/main/resources/data/aoe2/buildings/barracks_horde.json` (The Horde Graveyard, the basic monster building): converted block by block from RoN's `graveyard.nbt` (1.20.1-dev), plus one blue wool team-colour block (`tools/import_ron_horde.py`). Its 32x32 menu image `textures/gui/hud/buildings/horde_graveyard.png` is drawn from it with `tools/preview_nbt.py`.
- `src/main/resources/assets/aoe2/textures/gui/hud/frames/*.png` (40 HUD textures: button frames, unit frames, health bars, tick, cross, ...), verbatim, commit e8e655ebf9fea17ffb47bb93cdbc51e6bb56ff70 of the 1.20.1-dev branch.
- `src/main/resources/assets/aoe2/textures/gui/hud/ron_icons/*.png` (sword, shovel, barrier, chestplate, axe, pickaxe, no_gather: the RoN action button icons from `textures/icons/items/`), verbatim, same branch (v863).
- World generation of the Default world type (v901), from RoN's `data/` (1.20.1-dev), namespace changed to `aoe2`: `data/minecraft/worldgen/world_preset/normal.json` (land-only biome list), `data/aoe2/worldgen/noise_settings/custom_overworld.json`, `data/aoe2/worldgen/density_function/overworld/{depth,sloped_cheese}.json`; and the cave / canyon carvers with probability 0 (`data/minecraft/worldgen/configured_carver/*.json`).

For this reason the whole mod is GPL-3.0. (This list describes the older version. The current version contains RoN's source code and assets as a whole, see the top of this file.)

## Other
- The "RoN Arabia" map is based on the fan-made "[Tribute] RoN Arabia" (the author allows free use).
- Vanilla textures and sounds are property of Mojang Studios; the mod only references them at runtime and does not repackage them.

## Human / Nomad / The Horde buildings
The building templates of these three factions (`data/aoe2/buildings/*.json`) were designed by the project owner together with GPT and Claude, and are not taken from outside authors or mods, so there is no external source credit in game. Update: this statement is out of date for the newest Illager (Nomad) buildings, which are the work of Nova Studio, and for The Horde buildings, which combine Reign of Nether structures with versions rebuilt by Nova Studio (see "Rise of Cubic Empire team" and the sections below on The Horde and on Pack1-3).

## Building thumbnails
`textures/gui/hud/buildings/*.png`: rendered from this project's own V3 schematics (not taken from outside sources).

## Immersive Armors (GPL-3.0-only)
- Author: Luke100000. Source: https://modrinth.com/mod/immersive-armors , https://github.com/Luke100000/ImmersiveArmors
- Used: the `warrior` armor textures (layer_1, layer_2) as the armor layer of the Swordman (man_at_arms armor set) and the Knight (warrior). Files `assets/aoe2/textures/models/armor/{man_at_arms,knight}_layer_{1,2}_overlay.png`.
- The armor-layer code on the Villager / Illager frame (`client/UnitArmorLayer.java`) is built after Reign of Nether's `VillagerUnitArmorLayer` (GPL-3.0, SoLegendary).

## MusketMod (MIT)
- Author: ewewukek. Source: https://github.com/ewewukek/mc-musketmod . Copyright (c) 2021 ewewukek; MIT license (full text in the original repository, copyright notice kept).
- Used: the model and texture of the musket (`musket`) and blunderbuss (`blunderbuss`) as the weapon of the Ashigaru (the Rocket Soldier / Rocket Soldier now uses the Aureon II model below, but still keeps the blunderbuss shot sound) (`models/item/mm_*.json`, `textures/item/mm_*.png`); the firing sounds `musket_fire.ogg` and `blunderbuss_fire.ogg`. According to their `credits.txt`, these sounds are based on CC0 sources (freesound: straget 410552, unfa 609588, ...).

## Aureon II model (supplied by the project owner)
- "Aureon II" (steam cannon, Villager / Artificer): a Blockbench model and texture supplied for this mod by the project owner (no third-party licence involved). The old CC BY model "Rocket Luncher" by @wildgamer is no longer used and was removed.
- Used as the weapon of the Rocket Soldier (Rocket Soldier): `models/item/aureon_ii.json`, `textures/item/aureon_ii_0.png`; source file, texture and the author's note kept in `tools/art_villager/aureon_ii/`.
- Modified: converted from Blockbench to a Minecraft item model (UV rescaled, rotations of 90 degrees baked into the cubes, 45 degree rotations kept as element rotations) and re-centred, display transforms added (`tools/import_bbmodel_item.py`). No other change to the cubes or the texture.

## Breakwall Catapult / Grave Hauler (CC BY)
- Original author: @yair, "Breakwall Catapult" on the Blockbench Workshop (published 9 Nov 2026, updated 20 Nov 2026), licence CC BY (https://creativecommons.org/licenses/by/4.0/). The Workshop page marks the model "AI-used" and "Original work".
- Used: a derived variant, the "Grave Hauler" (bone spikes, skull and dark wood / purple palette added on the frame, wheels and boulder; same groups and animations idle / fire / roll), as the model of the Horde Corpse Wagon: `textures/entity/grave_hauler.png`, `client/GraveHaulerQuads.java` + `models/grave_hauler_quads.bin` (generated), `client/GraveHaulerModel.java`. The variant was supplied by the project owner; sources kept in `tools/art_horde/grave_hauler/`.
- Modified: scaled to 0.30, converted by `tools/gen_grave_hauler.py` into directly drawn quads, animations reduced to wheel spin and one throwing swing (arm, bucket, winch, boulder hidden when thrown). The previous Corpse Wagon model (`CorpseWagon.java`, tools/art_horde/corpse_wagon_v2) is no longer used.

## Stray Goat (CC BY) - removed from the mod
- Per the project owner the Stray Goat unit was cut from the game: its model, texture and icon are no longer shipped in the mod. The source model stays in `tools/art_horde/stray_goat/` for reference, and the credit below is kept for the record.
- **Stray Goat**: model by @elma_taburlas, Blockbench Workshop, licence CC BY. Used as the model of the Horde Stray Goat: `textures/entity/stray_goat.png`, `models/entity/stray_goat.json`, `client/StrayGoatModel.java`. Modification: converted to the mod's own model format, drawn at 0.9 scale with a team-colour ring added; walking and head animations are written by the mod (the file has none). Source file kept in `tools/art_horde/stray_goat/`.

## Spartan Weaponry (Apache-2.0)
- Source: https://github.com/Spartan-Weaponry (Spartan Weaponry mod, Modrinth / CurseForge page). Apache-2.0 license (full text in the original repository); modified: files renamed, attribution properties removed, moved into the `aoe2` namespace.
- Used: the `stone_spear` texture (as `raider_spear`) and the `stone_battleaxe` texture (as `axeman_battleaxe`), plus the in-hand display transforms of the `spear` and `battleaxe` models.

- v851: the Zombie Brute armor inventory icons (`zombie_brute_<piece>.png` and `_overlay`) are copies of the Knight armor icons (same source as the Knight set), dyed by the armor colour in game.
- v583: the `heavy` armor set of Immersive Armors is used for the Zombie Brute (placed at `zombie_brute_layer_N_overlay.png`, pixels unchanged).

## Illager Invasion (MIT)
- Author: Fuzs (Fuzss), https://modrinth.com/mod/illager-invasion . MIT license for code and assets (Copyright (c) 2022 Dricky, copyright notice kept).
- Used: the `savager` skin (for the Savager, i.e. the Raider) and the `provoker` skin (for the Mounted Crossbowman), placed at `textures/entity/unit/art/ii_*.png`, pixels unchanged.
- v584: the `iron_warhammer` texture (as `brute_warhammer` for the Zombie Brute) and the display transforms of the `warhammer` model.

## Pillager lumberjack (Nomad Slave skin)
- "Pillager lumberjack" by бобер (bober), https://skfb.ly/pzIYE, licensed CC BY 4.0 (http://creativecommons.org/licenses/by/4.0/). Texture remapped onto the vanilla Villager UV layout (`slave_lumberjack_skin.png`); v680: missing face / arms repainted by `tools/fix_slave_skin.py`.

## Elves (skins)
- "Rich's Races: Wood Elves" (mod by richcareylol, GPLv3 according to its CurseForge page; the author allows reuse of the textures in mods and asks for credit and a link on release): skin `woodelf_male_2` (slim arms changed to normal arms) as `elf_warden.png`. Their texture was adapted from two skins by tunatotumble (https://www.planetminecraft.com/skin/elf-d-6157060/) and leawyantha (https://www.minecraftskins.com/skin/22652895/wood-elf/).
- "Woodland Elf" (Planet Minecraft) by Braintous, https://www.planetminecraft.com/skin/woodland-elf/ (public skin, free to download): used as `elf_ranger.png` (converted from 64x32 to 64x64, left limbs mirrored from the right).
- A second "Woodland Elf" skin (https://www.planetminecraft.com/skin/woodland-elf-2137287/): author The_Villager according to the user; not used in the mod yet.

## v605: Wagon Cannon (Bombard Cannon, Human)
- "Minecraft - Wagon Cannon (Free)" by Mr.Chilly, https://sketchfab.com/3d-models/minecraft-wagon-cannon-free-a2b7adacddf647cab2f8d12c75df5d64 . The author offers it as a free download but does NOT state a license in writing (the downloaded file is named "Minecraft - Old Cannon"). Used by decision of the project owner; the license is unclear, and if the author asks for removal the model will be replaced.
- Source data is in `tools/art_human/wagon_cannon/`, converted to Java by `tools/gen_wagon_cannon.py` (the 128x128 texture pixels are unchanged).
- The Wagon Cannon model itself (Java model class and texture) is no longer in the mod: the Villager Cannon now uses the reformed model credited in "Cannon V2 (Villager) - @Hieu02 (Nova Studio)". Per the project owner the new model is a reform of the earlier Cannon, so this credit stays; the source files are kept in `tools/art_human/wagon_cannon/` for reference.

## v606: Gyrodyne (Human, air unit)
- Model and texture "Gyrodyne" from the Immersive Aircraft mod (https://www.curseforge.com/minecraft/mc-mods/immersive-aircraft , Luke100000 and contributors), GPL-3.0 license (per the repository's LICENSE and mods.toml). Their README states: stohun redid the entity textures, 김작업 redid the icon (icon not used). Data is in `tools/art_human/gyrodyne/`, converted by `tools/gen_gyrodyne.py`, pixels unchanged.

## v607: Phantom (Horde)
- The frame, texture and sounds of the vanilla Minecraft Phantom (the game's own resources are used directly and are not copied into the mod).

## Nether (buildings, drafts not yet wired into the game)
- Buildings in .litematic format posted on 9Minecraft (the user confirmed that every build there is free to use): "Nether Fantasy Hoglin Stable" and "Nether Fantasy House" by SussyFalcon; "Nether Torch Decoration" (Big Torch) by jjeroen (the version used has 2 layers of the central pillar trimmed). Not used: "Nether Geode Portal" by Miah5. Drafts are in `tools/art_nether/`, created with `tools/import_litematic.py`.
- v610: the `hoglin_stable` draft was switched to the compact base "Nether Hoglin Stable Compact 16x15x17" (supplied by the user; only 139 dirt / nylium blocks at the edge were removed, the house keeps its geometry per that version's README; the original build is still by SussyFalcon). Note: that file's metadata lists mcbuild.org/schematics/17135 as the source (not 9Minecraft like the others), so the license of that site needs confirming.
- v611: "Nether Portal Crimson / Warped 8x8x8" (a material remix supplied by the user, from the "nether-portal-decoration-3" build by F3deMatt25; the original author is kept in the metadata, the original posting source is unknown and the license needs confirming) as the red Portal (barracks) and blue Portal (housing) of the Nether; "Dark Nether Portal" by Legogdo as the basic Portal. Drafts are in `tools/art_nether/portal_{basic,red,blue}.json`.

- **Airship** (Illager, air unit): model and texture from the Immersive Aircraft mod (GPL-3.0; texture redone by stohun). Source: `tools/art_illager/airship/`, generated by `tools/gen_airship.py`.
- Airship / Gyrodyne summon-card icons: item textures of Immersive Aircraft (GPL-3.0), 16x16.

- **Villager Knight skins** (`vk_blue/red/green/purple.png`, Swordman and Knight of the Villager): from the Fresh Animation pack of Annoying Villagers (pla_is_me; textures by MrLech, Blue_Hair030, Motschen, Unitypusheen, Hivane, Maximino, TheArix), a GPL-3.0 project. The individual license of each texture is unverified; the project's license is assumed for now.

## Central Portal (Nether)
`data/aoe2/buildings/central_portal.json`: the "Nether Gate" build by **Heavenly Road** (Planet Minecraft: https://www.planetminecraft.com/project/nether-gate-6737317/), with the Tuff -> Blackstone (Nether) material swap done by the project owner; nether_portal blocks were changed to purple glass and the core cell was removed.
License: the author's personal page states "I'll share some of my creations for you to download and use them on your own worlds and servers. No credit required." (no separate license per build). The author is credited anyway to keep the origin accurate.

## Nether Fortress / Hoglin Stable / Basic and Military Portal (Reign of Nether)
- v763: the templates `fortress.json`, `hoglin_stable.json`, `portal_basic.json` and `portal_military.json` are converted from the structures `fortress`, `hoglin_stables`, `portal_basic` and `portal_military` of Reign of Nether (SoLegendary, GPL-3.0; source: https://github.com/SoLegendary/reignofnether, `src/main/resources/data/reignofnether/structures/`), with the converter `tools/import_ron_nether.py`. Changes: the portals are centered in the mod's 8x7x7 frame and the empty opening of the obsidian frame is filled with purple glass (turned into the glowing gate by the mod); the core cell is removed; no other block was changed.
- These replace the earlier community builds (Fortress "Nether Tower Castle #1" by Shranter, Hoglin Stable by SussyFalcon, and the portal remix based on F3deMatt25's "nether-portal-decoration-3"), whose licenses were unconfirmed. Those builds are no longer used by the mod; their drafts under `tools/art_nether/` are kept only as history.
- Still from other sources: the Blue Portal (`portal_blue.json`, housing) uses the F3deMatt25 remix described above, with the license still to be confirmed.
## Zombified Piglin (Nether economy villager)
The Piglin / Zombified Piglin frames and skins are vanilla resources of Mojang Studios; the mod only references them at runtime.

## Gloom (The Horde)
- The mechanic idea is inspired by the Night Source / night of the Monster faction in Reign of Nether (SoLegendary, https://github.com/SoLegendary/reignofnether). Code and numbers are rewritten for this mod (a fixed zone around buildings, independent of day and night); no RoN source code is copied.

## Stray (The Horde)
- The Minecraft vanilla Stray model and texture (Mojang Studios), used through the game's own resources; Mojang resources are not repackaged.

## Dark Tower (Nether)
- The Dark Wizard Tower (Nether) 11x18x11 template (.schem) was sent by the project owner; the author's name and license are NOT confirmed and need to be added. The nether_portal blocks in the template were changed to purple glass. The mechanic (a defensive building with a garrison, originally called Bastion) is inspired by Reign of Nether.

## Building packs Pack1-3 (Illager, The Horde, Villager) — v750 / v752
- v752: the RoN-scale version "RoN_36_Cong_Trinh" (36 .schem files built from Pack1-3, sent by the project owner) is in `tools/art_packs/ron36/` and imported by `tools/import_ron36.py`. This set references the size of Reign of Nether's NBT templates but contains no block or file from RoN.
- `tools/art_packs/Pack1.schem` (Illager), `Pack2.schem` (The Horde), `Pack3.schem` (Villager): WorldEdit (.schem v3) files sent by the project owner; author / seller: **Nova Studio** (commissioned: the project owner hired Nova Studio's service and the studio made the work on the project owner's behalf; this applies to all of Nova Studio's work for this mod, see "Rise of Cubic Empire team"). Under Nova Studio's service terms the project owner may use the work freely (per the project owner; the terms are the studio's own).
- Imported by `tools/import_packs.py`: only the excess dirt / grass around the base and the display concrete slab were removed; builds may be rotated by 90°, wool / carpet / banners were recolored to blue_* to take the faction color, and purple glass was changed to pink glass. The shapes of the buildings were not redrawn or edited.
- v761-v762: the Villager (Human) set was replaced by the slimmed "Villager_RoN_V2_12_Cong_Trinh" version (v762: updated to V4, which fixes the outer faces of the academy, war workshop and watch tower and reconnects the two sloped roofs of the war workshop) (supplied by the project owner; same Nova Studio Pack3 buildings, trimmed in size and block count while keeping the main body, roof and doors; files and notes in `tools/art_packs/ron36/Human/` and `Human_V2_docs/`). The Villager Keep is still not imported.

## The Horde: Watch Tower and Keep (Reign of Nether)
- v765: `watch_tower_horde.json` and `keep_horde.json` are converted from the Reign of Nether structures `dark_watchtower` and `stronghold` (Monsters faction; SoLegendary, GPL-3.0; source: https://github.com/SoLegendary/reignofnether, `src/main/resources/data/reignofnether/structures/`) with `tools/import_ron_horde.py`. One blue wool block (recolored to the player color by the mod) was added on top of each; no other block was changed. They replace the earlier Nova Studio pack versions of these two buildings. v767: the Horde Guard Tower also uses `dark_watchtower` (Reign of Nether's Monsters faction has no guard-tower tier); v769: `siege_workshop_horde.json` is the RoN `dungeon` (Monsters faction; its empty spawner block was replaced by iron bars, one blue wool added on top). v768: `university_horde.json` is the RoN `laboratory` (Monsters research building; one blue wool added on top). The original Nova Studio Horde templates of these buildings are archived, not shipped, in `tools/art_future/custom_buildings/horde_nova/` for a future Sandbox.

## Gilded Tusker (CC BY, AI-used)
- Model by @yair, "Stormbolt Ballista" on the Blockbench Workshop (published 10 Nov 2026, updated 20 Nov 2026), licence CC BY (https://creativecommons.org/licenses/by/4.0/). The page marks the model "AI-used" and "Original work".
- "Gilded Tusker" is a Piglin / Nether re-skin of that model (new texture, crew and flags) supplied by the project owner; the animation groups loaded_idle, wind_back, loose, aim and roll_out are kept from the original. Used as the model of the Nether ballista (Military Portal): `textures/entity/gilded_tusker.png`, `models/entity/gilded_tusker.json` (generated by `tools/gen_bbmodel_entity.py`), `client/GildedTuskerModel.java`. Modification: converted to the mod's own model format, drawn at 1.3 scale (v799, was 0.9) with a team-colour ring added; wind_back is not used yet. Source files kept in `tools/art_nether/gilded_tusker/`.

- v801: the face icon of Stray Goat (`textures/gui/head3d/`) is rendered from that CC BY model (same authors and licence as above) with `tools/render_bbicon.py`.
- v811: the templates `bastion.json`, `wither_shrine.json` and `basalt_springs.json` are converted from the Reign of Nether structures `bastion`, `wither_shrine` and `basalt_springs` (GPL-3.0, SoLegendary) with `tools/import_ron_nether.py`; a blue wool team marker was added on top (as in v765) and the spawner/skull-free blocks are unchanged.
- v812: the Villager Academy (`university_human.json`) is again Reign of Nether's own `library` structure (GPL-3.0, SoLegendary), converted with the same importer as v780 (blue wool team marker added on top). The Nova Studio academy of the slimmed set is no longer used for the Villager.

- **Marauder** (v823): model (`MarauderModel`), animations (`MarauderAnimations`), texture (`marauder_unit.png`) and head icon (`mobheads/marauder.png`) from Reign of Nether by SoLegendary (GPL-3.0, https://github.com/SoLegendary/reignofnether). The model class was adapted to the mod (no pose blending); the animations and texture are unchanged. The Marauder / Slime / Magma Cube stats and abilities follow RoN's `MarauderUnit`, `SlimeUnit`, `MagmaCubeUnit`.

- v825: `game/NetherBlocks.java` and the spreading / restoring algorithm in `game/NetherZone.java` are ported from Reign of Nether (`nether/NetherBlocks.java`, `building/NetherZone.java`, GPL-3.0).

## Lava Tank (Nether) - "Lava Tank II - Ashmaw"
- Model and texture: **@Hieu02** (artist at Nova Studio), made for the project owner. It replaces an earlier AI-made Lava Tank, which is no longer in the mod. The arrangement was agreed verbally between the project owner and the artist, so there is no written message (per the project owner); like the rest of Nova Studio's work it falls under the project owner's commissioned-service agreement (see "Rise of Cubic Empire team").
- Used as the model of the Nether flame tank (Fortress): `textures/entities/roce/lava_tank.png`, `models/entity/roce/lava_tank.json` (generated by `tools/gen_bbmodel_entity.py`), clips `roll` (wheels, while driving) and `fire` (cannon recoil, on each attack) played through `RoceBbModel.Kind.WAGON`. The 64x64 portrait `textures/mobheads/roce_lava_tank.png` is rendered from the model with `tools/roce_bbicon.py`. Source file kept in `tools/art_nether/lava_tank/Lava_Tank_V2.bbmodel`.

## Mounted Catapult icon (Illager)
- Menu / portrait icon `textures/mobheads/roce_mounted_catapult.png` (32x32): **@Hieu02** (artist at Nova Studio), made for the project owner under the same verbal, commissioned-service arrangement as the Lava Tank (see "Lava Tank (Nether)" and "Rise of Cubic Empire team"). It replaces the earlier simple placeholder icon.

## Command icons from Reign of Nether (v834, GPL-3.0)
Source: Reign of Nether (SoLegendary), `assets/reignofnether/textures/icons/`, copied unchanged to `assets/aoe2/textures/gui/cmd/`:
- `items/barrier.png` -> `stop.png` (Stop), `items/shovel.png` -> `repair.png` (Repair), `abilities/creeper_explode.png` -> `detonate.png` (Detonate).

- v838: The Horde main building (`town_center_horde.json`, shown as "Mausoleum") and Slimeweb Lair (`swamp_nest_horde.json`) are converted from the Reign of Nether structures `mausoleum` and `spider_lair` (GPL-3.0, SoLegendary) with `tools/import_ron_horde.py` (blue wool team marker added on top). The previous Nova Studio "Hollow Hall" and Swamp Nest templates are kept, unused, in `tools/art_packs/custom/`. Their HUD pictures (`horde_mausoleum.png`, `horde_slimeweb_lair.png`) are rendered from those templates with `tools/block_render.py`.
- v847: The Horde house (`house_horde.json`, shown as "Haunted House") is converted from the Reign of Nether structure `haunted_house` (GPL-3.0, SoLegendary) with `tools/import_ron_horde.py` (blue wool team marker added on top). The previous Nova Studio Bone House template and picture are kept, unused, in `tools/art_packs/custom/`. Its HUD picture (`horde_haunted_house.png`) is rendered from the template with `tools/block_render.py`.
- v838: the Baby Hoglin renderer follows RoN `BabyHoglinUnitRenderer` (vanilla baby Hoglin layout, legs at 0.33 speed, shadow 0.7); the Slime / Magma Cube shadow follows RoN `SlimeUnitRenderer` / `MagmaCubeUnitRenderer` (0.25 x size).
- `src/main/resources/assets/aoe2/textures/gui/hud/ron_blocks/*.png` (tnt, chest, oak_fence, spruce_fence, netherbrick_fence, crimson_stem, magma, slime_head: RoN building icons from `textures/icons/blocks/` and `textures/mobheads/slime.png`), verbatim (v875).

## War Bear V2 (Illager) - @Hieu02 (Nova Studio)
- Model and texture ("Armored Grizzly"): **@Hieu02** (artist at Nova Studio), made for the project owner under the commissioned-service arrangement described in "Rise of Cubic Empire team" (files `war_bear.bbmodel`, preview sheet "War Bear / Illager", motion preview).
- It replaces the earlier War Bear, the model "Bramblehide Bear" by @yair (Blockbench Workshop, CC BY 4.0, marked "AI-used" by the author), which is no longer in the mod. According to the project owner, the new model is not based on the earlier one; its bone structure and clips differ from it (8 groups, clips idle / move / attack, against 26 groups and 10 clips).
- Used as the model of the Illager War Bear (Woodland Mansion): `textures/entities/roce/war_bear.png`, `models/entity/roce/war_bear.json` (generated by `tools/gen_bbmodel_entity.py`), clips `idle`, `move` and `attack` played through `RoceBbModel.Kind.WAR_BEAR`. The 64x64 portrait `textures/mobheads/roce_war_bear.png` is rendered from the head with `tools/roce_bbicon.py`. Source file kept in `tools/art_illager/war_bear/War_Bear_V2.bbmodel`; the earlier source (`Bramblehide_Bear.bbmodel`, `war_bear.png`) is kept next to it for reference.

## Nordic Troops (Illager Woodland Mansion)
- Model and skin: "Nordic Pillager" Blockbench model supplied by the project owner (Pillager UV layout); only the skin (`textures/entity/unit/art/nordic_troops_skin.png`, pixels unchanged) is used, on the mod's own Illager body.
- Weapons: `textures/item/nordic_javelin.png` (Spartan Weaponry `iron_javelin`) and `textures/item/nordic_battleaxe.png` (Spartan Weaponry `iron_battleaxe`), display transforms of the Spartan Weaponry `javelin` and `battleaxe` models, all Apache-2.0 (see the Spartan Weaponry section).

## Woodland Mansion Mini (Illager castle)
- `data/aoe2/buildings/keep_nomad.json`: imported unchanged from `Woodland_Mansion_Mini_11x13x11.schem` supplied by the project owner (`tools/art_packs/illager_castle/`), via `tools/import_schem_one.py`. HUD thumbnail `nomad_woodland_mansion.png` cut from its preview image.

## Governor Center RTS and Pillager Outpost Open (v905)
- `data/aoe2/buildings/mill_human.json` (Villager Governor Center) and `data/aoe2/buildings/watch_tower_nomad.json` (Illager Outpost): imported unchanged from `Governor_Center_RTS_11x12x11.schem` and `Pillager_Outpost_Open_5x12x5.schem` supplied by the project owner (`tools/art_packs/governor_center_rts/`, `tools/art_packs/pillager_outpost_open/`), via `tools/import_schem_one.py`. HUD thumbnails cut from their preview images.

## Wild Pillager (Illager Slave model)
- "Wild Pillager" by @octopuslab, https://blockbenchworkshop.com/model/octopuslab/wild-pillager, licensed CC BY. Used for the Illager (Nomad) Slave from v924: the cube layout is rebuilt in `client/ArtModels.slaveRoot()` and the texture is `slave_wild_pillager.png` (source file kept in `tools/art_packs/wild_pillager.bbmodel`). Marked by the author as AI-assisted ("Artificial creation").

## Bonecrack Crawler and Flittermass Swarm (The Horde) - Nova Studio
- Models and textures: **Nova Studio (Vietnam)**, made for the project owner as a redesign (file names `bonecrack_crawler.bbmodel`, `flittermass_swarm.bbmodel`, plus a preview sheet "The Horde / Monster"). They replace the earlier models by @yair from the Blockbench Workshop (CC BY, marked "AI-used" by the author), which are no longer in the mod. Like the rest of Nova Studio's work they fall under the project owner's commissioned-service agreement (see "Rise of Cubic Empire team").
- Used as the models of the two limited The Horde monsters trained at the Stronghold (unit ids `bonecrack_crawler`, `flittermass_swarm`): `textures/entities/roce/<id>.png`, `models/entity/roce/<id>.json` (generated by `tools/gen_bbmodel_entity.py`), clips `idle`, `move` and `attack` played through `RoceBbModel.Kind.CREATURE`. The 64x64 portraits `textures/mobheads/roce_<id>.png` are rendered from the models with `tools/roce_bbicon.py`. Source files kept in `tools/art_horde/bonecrack_crawler/Bonecrack_Crawler_V2.bbmodel` and `tools/art_horde/flittermass_swarm/Flittermass_Swarm_V2.bbmodel`.

## Boomhand Gunner V3 and Wizard V2 (Villager) - Nova Studio
- Models and textures: **Nova Studio (Vietnam)**, made for the project owner as redesigns (files `boomhand_gunner.bbmodel` with its preview sheet, and `wizard.bbmodel`). They replace the earlier models, which are no longer in the mod: the Boomhand Gunner by @yair ("Boomhand Gunner", Blockbench Workshop, CC BY, marked "AI-used" by the author) and the Wizard ("Wizard Npc" by @phillay, Blockbench Workshop, CC BY, marked "AI-used" by the author; confirmed by the project owner). Like the rest of Nova Studio's work they fall under the project owner's commissioned-service agreement (see "Rise of Cubic Empire team").
- Used as the models of the Villager Boomhand Gunner (Castle) and the Villager Wizard (Academy): `textures/entities/roce/<id>.png`, `models/entity/roce/<id>.json` (generated by `tools/gen_bbmodel_entity.py`), clips `idle`, `move` and `attack`. The 64x64 portraits `textures/mobheads/roce_<id>.png` are rendered from the head of each model with `tools/roce_bbicon.py`. Source files kept in `tools/art_villager/boomhand_gunner/Boomhand_Gunner_V3.bbmodel` and `tools/art_villager/wizard/Wizard_V2.bbmodel`.

## Chainhook Brute V3 (The Horde) - Thắng Ngô
- Model and texture: **Thắng Ngô**, a member of the Vietnamese Minecraft community, hired by the project owner under the same kind of commissioned-service arrangement as Nova Studio (files `chainhook_brute.bbmodel`, preview sheet and motion preview, "Chainhook Brute / III"). The project owner reports that Thắng Ngô said the work is not AI-generated. It replaces the earlier Chainhook Brute by @yair (Blockbench Workshop, CC BY, marked "AI-used" by the author), which is no longer in the mod.
- Used as the model of the The Horde Chainhook Brute (the former Zombie Brute; unit id `zombie_brute`): `textures/entities/roce/chainhook_brute.png`, `models/entity/roce/chainhook_brute.json` (generated by `tools/gen_bbmodel_entity.py`), clips `idle`, `move` and `attack` played through `RoceBbModel.Kind.CREATURE`. The 32x32 portrait `textures/mobheads/roce_zombie_brute.png` is an icon supplied by the project owner (a zombie head with chain and hook, so that it is not mistaken for the plain Zombie). Source file kept in `tools/art_horde/chainhook_brute/Chainhook_Brute_V3.bbmodel`.

## Corpse Wagon III and Gilded Tusker II - rebuilt by @Hieu02 (Nova Studio) on models by @yair
- Rebuilt models and textures: **@Hieu02** (artist at Nova Studio), made for the project owner under the commissioned-service arrangement described in "Rise of Cubic Empire team" (files `corpse_wagon_v3.bbmodel`, `gilded_tusker_v2.bbmodel`, preview sheet "Siege Engines"). They replace the models used until now for the The Horde Corpse Wagon and the Nether Gilded Tusker.
- Per the project owner, the artist rebuilt both models from scratch, but based on the models by @yair credited in the sections "Breakwall Catapult / Grave Hauler (CC BY)" and "Gilded Tusker (CC BY, AI-used)" above, so they remain derived works of those models and the credits there stay in force. The bone groups and animation clips follow the earlier models (Corpse Wagon: idle / fire / roll; Gilded Tusker: loaded_idle, wind_back, loose, aim, roll_out).
- Files: `textures/entities/roce/<id>.png`, `models/entity/roce/<id>.json` (generated by `tools/gen_bbmodel_entity.py`; the earlier files were reproduced byte for byte by the same command before the swap). The 64x64 portraits `textures/mobheads/roce_corpse_wagon.png` and `roce_gilded_tusker.png` are rendered from the models with `tools/roce_bbicon.py`. Source files kept in `tools/art_horde/corpse_wagon_v3/Corpse_Wagon_V3.bbmodel` and `tools/art_nether/gilded_tusker/Gilded_Tusker_V2.bbmodel` (the earlier source files are kept next to them).

## Cannon V2 (Villager) - @Hieu02 (Nova Studio)
- Model and texture ("Steam Cannon"): **@Hieu02** (artist at Nova Studio), made for the project owner under the commissioned-service arrangement described in "Rise of Cubic Empire team" (files `villager_cannon.bbmodel`, preview sheet "Villager / Steam Cannon"). Per the project owner it is a reform of the earlier Cannon (see "v605: Wagon Cannon (Bombard Cannon, Human)", whose credit stays in force). The studio's README says it was rebuilt from the unit's concept image.
- Used as the model of the Villager Cannon: `textures/entities/roce/villager_cannon.png`, `models/entity/roce/villager_cannon.json` (generated by `tools/gen_bbmodel_entity.py`), clips `idle`, `move` and `attack` played through `RoceBbModel.Kind.CATAPULT`. The 64x64 portrait `textures/mobheads/roce_cannon.png` is rendered from the model with `tools/roce_bbicon.py`. Source files kept in `tools/art_human/villager_cannon/`.
- Used for the Cannon ability "Greatbolt" (designed by the project owner): the clip `greatbolt` (Cannon model), the bolt model `models/entity/roce/greatbolt.json` and `textures/entities/roce/greatbolt.png` (from `greatbolt.bbmodel`), the ability icon `textures/icons/abilities/roce_greatbolt.png` (the 32 px icon scaled x2, nearest) and the muzzle flash and trail strips `textures/fx/greatbolt_flash.png`, `greatbolt_trail.png`, all by the same artist. The `steam` and `impact` strips are kept in `tools/art_human/villager_cannon/` but not used yet (steam and impact use vanilla particles).

## Texture layouts redone by script
`tools/even_texels.py` laid out the textures again for War Wagon and the former Mounted Catapult model (Illager), Steam Engine and Gyrodyne (Villager), Gilded Tusker and Piglin Doctor (Nether), Acid Thrower and Corpse Wagon (The Horde). It uses each model's own colours and patterns so that every face has the same pixel size; the shapes and animations are unchanged. The credits for these models above stay the same.

## Villager Fleet (prototype) - the project owner, refined with AI
- Models, textures, icons and the Shipyard of the pack "Villager Fleet" (Transport Ship, Piercer Galley, Steam Cannon Ship): designed by the project owner, who drew the base frames and had an AI tool refine them.
- Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated (`tools/separate_coplanar.py`), textures laid out again from the pack's own swatches (`tools/even_texels.py`). Source files are kept in `tools/art_navy/villager/`.

## Illager Fleet (prototype) - the project owner, refined with AI
- Models, textures, icons, animations and the Pirate Dock of the pack "Illager Navy" (Transport Ship, Flame Warcog, Catapult Galleon): designed by the project owner, who drew the base frames and had an AI tool refine them.
- Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated (`tools/separate_coplanar.py`). Source files are kept in `tools/art_navy/illager/`.

## The Horde and Nether Fleets (prototype) - the project owner, refined with AI
- Models, textures, icons, animations and shipyards of the packs "The Horde Navy" (Dark Transport, Monster Canoe, Zombie Siege Ship, Haunted Shipyard) and "Nether Navy" (Nether Transport, Lava Ghast, Obsidian Warship, Bastion Shipyard): designed by the project owner, who drew the base frames and had an AI tool refine them.
- Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated (`tools/separate_coplanar.py`). Source files are kept in `tools/art_navy/horde/` and `tools/art_navy/nether/`.

## Warships, one for each fleet - the project owner, refined with AI
- Models, textures, icons and animations of the pack "Four Warships" (Raven Longboat, Anchor Carrack, Bone Ram, Bastion Fork): designed by the project owner, who drew the base frames and had an AI tool refine them.
- Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated (`tools/separate_coplanar.py`), icons trimmed and reduced to 32 x 32. Source files are kept in `tools/art_navy/warships/`.

## Steam Chariot Archer, Piglin Mortar, Nether Golem and port barrels - the project owner, refined with AI
- Models, textures, icons and animations of the packs "Steam Chariot Archer" (Villager), "Piglin Mortar" (Nether), "Nether Golem" (Nether, called "Gilded Golem" in its notes) and "Barrel Trio" (the three shipyard barrels): designed by the project owner, who drew the base frames and had an AI tool refine them.
- According to the packs' notes, the Piglin Mortar builds on a Piglin model and texture supplied by the project owner, the Steam Chariot Archer uses the vanilla horse, villager and bow data, and the Nether Golem started from the vanilla iron golem's shape.
- Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated (`tools/separate_coplanar.py`), icons trimmed and reduced to 32 x 32. Source files are kept in `tools/art_packs/`.

## Mounted Catapult, second model (Illager) - the project owner, refined with AI
- Model, texture and animations of the pack "Mounted Catapult Vanilla" (horse and cart): the project owner's own original model, refined with an AI tool. According to the pack's notes the horse is built on the vanilla horse and uses the vanilla creamy horse skin.
- It replaces the earlier cart model and the separate vanilla horse drawn in front of it. The menu icon stays the one by @Hieu02.
- Changes by this project: model converted with `tools/gen_bbmodel_entity.py`, the demonstration boulder in flight removed (the game throws its own), overlapping faces separated (`tools/separate_coplanar.py`). Source file kept in `tools/art_packs/mounted_catapult/`.

## Elite Warships and Nether Guard - the project owner, refined with AI
- Models, textures, icons and animations of the packs "Elite Warships" (Steam Submarine, Raider Flagship, Witch Destroyer, Nether Cruiser, Ancient Caravel and their projectiles) and "Nether Guard": designed by the project owner, who drew the base frames and had an AI tool refine them.
- According to the pack's notes the Nether Guard's frame and UV come from the "Piglin Mortar" pack above, which builds on a Piglin model and texture supplied by the project owner.
- Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated (`tools/separate_coplanar.py`), icons drawn from the packs' front pictures and reduced to 32 x 32, mechanics written in code (the Java files in the packs are used as specifications only). Source files are kept in `tools/art_navy/elite/` and `tools/art_packs/nether_guard/`.

## Ancient (sandbox only) - the project owner, refined with AI
- Models, textures, the Pasture's drawing and icons of the pack "Ancient Complete V4": designed by the project owner, who drew the base frames and had an AI tool refine them (the project owner, 2026-12-30).
- Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated (`tools/separate_coplanar.py`), the Peasant's portrait reduced to 32 x 32. Source files are kept in `tools/art_packs/ancient/`.
- The units (Dark Footman, Shield Archer, Flamethrower, Immortal, Gladiator, Kipchack, Storm Roc, Organ Ballista, Demolisher, Cataphract, Plague Doctor), their projectiles, the eleven buildings, the core blocks and the icons (packs "Ancient Complete V4", "Cataphract V6", "Gladiator", "Kipchack", "11 Buildings Icons"): designed by the project owner, who drew the base frames and had an AI tool refine them (the project owner, 2026-12-30).
- Changes by this project: models converted to the mod's format (triangle meshes and several textures included), overlapping faces separated, portraits reduced to 32 x 32, unit mechanics written in code.
- Ancient navy (pack "Ancient Navy V2": the Dark Transport, Trireme, Dromon and Fire Galley, their projectiles and the Ancient Harbour), the Priest with its orb, the upgrade icons and details (pack "Ancient Upgrades") and the Signal Tribune: designed by the project owner, who drew the base frames and had an AI tool refine them (the project owner, 2026-12-30). Changes by this project: models converted with `tools/gen_bbmodel_entity.py`, overlapping faces separated, the Priest's portrait reduced to 32 x 32, mechanics written in code (the Java files in the packs are used as specifications only). Source files are kept in `tools/art_packs/ancient/` and `tools/art_navy/ancient/`.
- Third-party bases named in the packs' notes. The Plague Doctor is based on the Beakmask Plague Doctor by @yair, CC BY 4.0. For the others (the Gladiator's frame from `iron_golem.obj`, the Storm Roc's mace from Sapixcraft, the Immortal's spear and bow from `minecraft-spear.zip` and `Bow.fbx`, a shield and a diamond axe) the source and licence are **not recorded yet** and must be before a release.
