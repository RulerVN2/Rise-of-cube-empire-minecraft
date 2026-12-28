# The `ron-core` branch: RoN as the backbone

Status when written: phase 1 done (the original RoN compiles in CI). The old mod is in `legacy/` as a reference for porting; `main` was still the playable old version at that time.

## Kept from the old mod (the owner's choice)
- 4 factions, units, models, sounds
- The owner's building schematics -> complete RoN-style buildings (no more building cores)
- Lobby, Sandbox, custom maps
- Its own balance: gold + wood, no Ages, costs x0.65

## Phases
1. The original RoN runs on the new branch (done).
2. New identity (done): display name "RoN - ROCE", description and GPL credits. Mod id `reignofnether` and RoN's package stay, so that all RoN assets / code work unchanged (a new id would break thousands of asset paths).
3. Buildings: move the owner's schematics to RoN's `Building` / `BuildingPlacement` classes.
4. Units and factions: bring each faction (Villager, Illager, The Horde, Nether) into RoN's `Unit` / goal framework, replacing the old logic.
5. Economy: drop Ages, gold + wood only, costs x0.65.
6. Lobby, Sandbox, custom maps, AI.
7. Tests: GameTests for orders, fights and buildings on the new framework; merge into main when it is good enough.

## Progress
- Phases 1 and 2 done. Phase 3 (buildings): 91 schematics converted to `.nbt`; 7 Villager, 8 Horde and 9 Nether buildings use the owner's schematics in RoN's logic.
- Waiting for the unit phase: Stable, War Workshop, Governor Center, Guard Tower, Market, walls, gates, Dungeon, Slime Pit, Witch Hut, Bone Pit, the whole Illager faction.

## Phase 4: units (not done when written)
RoN already has classes for: piglin (grunt, headhunter, marksman, brute, hoglin, blaze, ghast, wither skeleton, strider, magma cube), zombie, husk, drowned, skeleton, stray, spider, creeper, slime, bat, witch, evoker, vindicator, pillager, ravager, iron golem... Use these classes as they are.
To be written on RoN's `Unit` / goal framework (the owner's own units, not in RoN): raider, llama, camel_rider, mounted_crossbowman, knight, ashigaru, rocket_soldier, swordman, axeman, field_medic, elf_warden, elf_ranger, wolf, gyrodyne, airship, stray_goat, wizard, marauder, phantom, zoglin, silverfish, baby_hoglin, witherborn, boomhand_gunner, bonecrack_crawler, flittermass_swarm, zombie_brute, gilded_tusker, lava_tank, nordic_troops, war_bear, battering_ram, mounted_catapult, bombard_cannon, corpse_wagon.
The Illager = the fourth faction, registered through `Factions.register` (see `faction/New Faction.md`); it needs its own worker (Slave) and buildings.
Order: (a) Illager framework + worker, (b) infantry, (c) cavalry / beasts, (d) siege, (e) effects, sounds, models.

## Update 2026-12-16
Phase 4 is done for Villager and Illager (units, buildings, 32 technologies). Food stays (3 resources) by the owner's decision, instead of "gold + wood only". Left: The Horde, Nether, walls / gates, lobby / maps / AI. Details and rules: `docs/HANDOFF_RON_CORE.md`.
