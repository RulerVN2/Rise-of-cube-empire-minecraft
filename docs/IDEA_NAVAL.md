# Future idea: navy (after the mod "Reign of Nether: Nations")

**Status: ONLY AN IDEA KEPT FOR LATER, not made.** For the `ron-core` branch (mod id `reignofnether`). Do not mix it up with `docs/NAVAL_*.md` and `docs/LONGSHIP_INFO.md`, which are notes of the old mod (`legacy/`). Which factions get a navy (Villager, Illager, The Horde, Nether) is not decided.

## Sources
- The jar "Reign of Nether: Nations" 2.1.0 by SoLegendary (author of RoN), licensed GNU GPLv3 (stated in its `mods.toml`), the same licence as this repository. The project owner confirmed that the licence is GPL.
- The ship classes were decompiled for reading (read only, not run). That mod has the same mod id `reignofnether`, so it cannot be installed together with this mod.
- Public source code of Nations: the owner searched GitHub but did NOT find it (only SoLegendary's original RoN repository, which has no ship code). So the only source is the compiled jar (read by decompiling, names are obfuscated). The right way to get the original source is to ask the author; not done.
- Naming the original author at the top of files if code is ported from them: NOT done, waiting for the owner's confirmation.

## How they do it (summary)
- A ship is a `PathfinderMob` with its own movement: it floats at `water surface − draught` (Transport 0.35, Warship 0.5), is pushed along its heading with a "throttle" and inertia, is not carried by currents, takes no fall damage, and backs off for 20 ticks after being aground for 15 ticks.
- Steering has a turning radius (Transport 4.5°/tick, Warship 3°/tick), the throttle drops in sharp turns and near the destination, 60 ticks straight ahead give +20% speed, ships avoid each other.
- Own pathfinding `ShipNavigation`: A* on a grid of water cells (at most 60,000 nodes, range 200 blocks, cells near the shore are penalised, the hull needs clearance), paths are smoothed with straight-line checks, a new search every 20 to 100 ticks. It runs synchronously on the main thread.
- Transport Ship: 140 HP, 4 armour, speed 0.26, carries 8 units. Units that "follow" the ship board on their own, the Unload button drops them on the nearest shore (radius 7). When it sinks, the passengers lose 40% HP.
- Warship: 220 HP, 8 armour, range 30, shells of 9 damage (12 to buildings, 3-block blast), the two broadsides fire a few ticks apart. It looks for a firing position with a clear line of sight and gives up a target that is too far away after about 60 ticks. There are also the Ship Bombard ability and a Flagship.
- Shipyard: finds the nearest open water around the building (at most 5 blocks) to launch, then sends the ship to the rally point. Ships are repaired near a Shipyard (+4 every 2 seconds within 20 blocks); the crew repairs slowly after 10 seconds without being hit.
- It ships with sea maps (`big_island`, `crown_archipelago`).

## Risks of bringing it into this mod
- The `Unit` interface differs: this mod's is newer (`Abilities`, cooldowns, charges, autocast, scenario roles, orders on death). Their code is older and must be rewritten on this code base (like `AirshipUnit`), not copied and pasted.
- Pathfinding: this mod has an asynchronous A* (`RtsPathfinder`). `MoveToTargetBlockGoal.useRtsPathfinding()` can be overridden so that ships use their own. `MobilityClass.AQUATIC` and the classification of water cells already exist.
- Units on a ship: a rider's `Mob.getNavigation()` returns the vehicle's, the same problem as the Knight and its horse (fixed). Orders must be blocked for units on board.
- This mod has no rule yet for buildings at the water's edge (none was found); the Shipyard needs extra checks.
- The AI (`AiBrain`) and the fog do not know ships.
- Sea maps are needed, and a design decision about which factions get a navy.

## Suggested plan (in phases)
1. A test ship on an artificial lake: `ShipUnit` + grid pathfinding + a GameTest that digs its own lake (sail from A to B around an island, do not run aground, do not drift, sink on death). Can be tested in CI.
2. Shipyard and launching (schematic built by the owner, starting blocks are real blocks).
3. Troop ship: boarding, Unload, orders blocked for units on board.
4. Warship: broadsides, line-of-sight checks, firing at buildings on the shore (use the existing `UnitBowAttackGoal`, `RangedAttackBuildingGoal`).
5. AI, fog, balance, effects, 3D models.
- Assessment: phases 1 and 2 can be tested in CI; phase 3 is medium; phases 4 and 5 are riskier, because they need play testing.

## Additions from the technical file on Nations 2.1.0 (document supplied by the owner)
A static analysis of the jar, not tried in game. The numbers match the code reading above and add the following. Faction names follow this mod (Villager, Illager, The Horde, Nether), not "Nomad" / "Piglin" as in the original document.

### Three ships
| Ship | Food / Wood / Ore | Time | Population | HP | Armour | Draught | Max turn per tick | Guns per side |
|---|---|---|---|---|---|---|---|---|
| Transport Ship | 75 / 225 / 0 | 35 s | 2 | 140 | 4 | 0.35 | 4.5° | none |
| Warship | 345 / 960 / 690 | 60 s | 6 | 220 | 8 | 0.50 | 3° | 4 |
| Flagship | 690 / 1925 / 1650 | 110 s | 10 | 520 | 12 | 0.60 | 2.2° | 8 |
- Speed (control attribute): 0.26 / 0.20 / 0.17. Aggro range / firing range: Warship 28 / 30, Flagship 32 / 34.
- Only 1 Flagship per player (ships queued in any yard count). Two Warships cost as much food as one Flagship and have 440 HP together against 520.

### Shipyard
- 250 wood + 100 ore, gives no population. Footprint 11 x 11 x 13. Can be placed on the shore: 85% of the bottom cells need ground support or water (searched down to 4 blocks); support piles every 3 blocks below the floor.
- Launch point: a level 3 x 3 water surface, searched up to 5 blocks outside the footprint, with 9 free cells above. It does not check whether the water leads to the sea: a small pond passes and traps the ship. A path from the launch point to the main water should be tested.
- The ship turns its bow away from the yard and moves on about 6 blocks or to the rally point.

### Landing troops
- Units must be following that ship, at most 4.5 blocks away horizontally and 4 vertically, to board on their own (checked every 5 ticks). They board as real passengers, 8 seats in 2 columns x 4 rows.
- Unload: each unit looks for the nearest standing cell within 7 blocks horizontally (from ship height +3 down to -2); with only 3 cells, 3 are dropped and 5 stay on board. It does not check whether there is a way further inland.
- A ship sinks in about 5 seconds; passengers come to the surface and take 40% of their maximum HP as damage.

### Pathfinding and steering
- Looks at 3 x 3 water cells with clearance above, 8 directions, no corner cutting, penalty 0.8 for cells without clearance, with an exception within 4 cells of the start to get out of a stuck position. Window 401 x 401, at most 60,000 nodes. Searches again after 20 / 60 / 100 ticks depending on the case.
- More than 70° off course: only 15% thrust; throttle down in the last 3 blocks; speed moves 12% per tick towards the target value. 3 seconds of steady sailing give +20% thrust. After a side collision under throttle, stuck for 15 ticks, it backs off for 20 ticks.

### Combat
- Firing at a target: Warship 4 shots 3 ticks apart, Flagship 8 shots 2 ticks apart, 100 ticks cooldown for the whole salvo. When aiming on its own, the nearest enemy ship comes first.
- Finding a firing position: a water cell at about `sqrt(max(9, (range - 3)^2 - height difference^2))` from the target; line of sight checked with rays from 4 blocks above the hull to two points on the target, kept for 5 ticks. A target is dropped after about 60 ticks without a shot and ignored for 200 ticks.
- Turning the broadside: takes the perpendicular heading with the smaller turn; starts firing when the error is below 35° or after waiting 50 ticks.
- Shells: gravity 0.05, keep 0.99 of their speed per tick, fly about 12 + 0.9D ticks (D = distance), random spread ±(0.3 + 0.025D), 85% compensation for target movement (at most 8 blocks). They explode on hitting an entity, a block or water.
- Blast damage with radius 3: B x (1 - 0.6 x d / 3), x1.5 if the victim is a ship. B = 9 (normal), 10.8 (with the Flagship aura), 10 (Grand Salvo). Own / allied units are checked before damage is dealt (no friendly fire).
- Buildings: each shell destroys up to 12 random blocks (10 for Grand Salvo; bridges 6 / 5), the garrison takes B/3. Compact buildings lose a larger share, so their resistance to naval guns must be tested.
- Flagship: the other side fires 8 more shots at enemies on that side (within 34 blocks); a 20-block aura gives other ships +20% normal gun damage; Grand Salvo range 36, 3 waves x 8 shots into a disc of radius 6, 60 seconds cooldown, no movement compensation.
- Repairs: +4 HP every 2 seconds within 20 blocks of a Shipyard (even in combat, several yards do not add up), crew +1.5 every 2 seconds after more than 200 ticks without being hit; 5.5 every 2 seconds with both.

### Suggestions (from the original document, not decisions)
- Put movement, finding landing places and collisions into shared logic; each faction only declares its shape, gun positions, ammunition and stats.
- Looks: Villager sailing ships with cannons; Illager agile longships that land troops fast; The Horde undead ships that throw plague; Nether ships with blackstone armour and lava guns that turn slowly; Ancient hulls of deepslate (note: deepslate is The Horde's block, so think twice).
- Order of testing: shore and troop ship, warship (standing targets, then moving ones), Flagship (limit enforced on the server), faction integration.
- Useful tests: closed pond, channels 2 / 3 / 5 blocks wide, a 90° bend, a low bridge, 9 units selected for 8 seats, a beach with only 3 cells, two shores close together, buildings 200 and 400 blocks in size, two yards with and without a Flagship, many empty ships to measure tick time.

### Work specific to this mod (from the comparison)
- This mod's explosive shells already do not hurt their own side (`UnitServerEvents.onEntityHurt`), the same principle as for the ships.
- The damage of explosive shells depended on the blast radius, not on the unit's stats, when this was written; for ship guns decide clearly between stat and radius, and measure first.
- Still only an idea, no code written. The original author is only named when the owner confirms it.
