# Navy: design document (for after the first beta)

> Status (v414): **done N1 (European + Asian Dock, ship entities, water navigation) and N3 (three warship lines, counter triangle, Medium / Heavy Warships)**, not tried in game. v415: done N2 (the Fishing Ship fishes by itself and delivers to the Dock, Fishing Lines, Gillnets; hold 24, batch of 8 Food per 20 ticks on the mod's scale). v417: added N6 Transport Ship (20 places, reusing the ram boarding mechanic) and N4 Catapult / Cannon Galleon (SiegeAttackGoal). Not done: N5 University technologies + civ bonuses, map types with water. Differences from the original design: Galley range 20/22/24 blocks, Fire/Hulk attack hull to hull (melee range), ships only move in water at least 2 deep and 2 blocks off shore (no ships in shallows yet). Based on `docs/NAVAL_NOTES.md` (AoE2:DE Naval Overhaul), `docs/CIV_VIKINGS.md`, `docs/DLC_VIKING_SAGAS.md`. All numbers are **starting proposals** on the mod's scale (troop health ~1/3 of AoE2, 1 AoE2 tile ~ 2 blocks), to be balanced by playing.

## 0. Decisions made
- The navy is **not part of the first beta**; it comes in a later version once the 8 existing civs are stable.
- **Maps by type:** the navy only appears in map types with water; Arabia (the current one) stays without water.
- **Transports come last** (after fishing boats, warships, siege, technologies).
- **Player colour:** a ship's sail changes with the chosen player colour (like soldiers' uniforms); **no distinct patterns needed** (plain single-colour sail, no stripes / own pattern per civ or ship). The small flag on the mast uses the same colour.
- Only the **new** counter triangle (Galley / Fire / Hulk); no old version (no Demolition Ship in the triangle).

## 1. Scope by stage
| Stage | Content |
|---|---|
| N1 Base | Map types with water; Dock; water ship entities (move, select, command); fog and minimap for ships |
| N2 Economy | Fishing Ship takes Food from fish deposits back to the Dock; Fishing Lines, Gillnets |
| N3 Combat | Galley line, Fire line, Hulk line; counter triangle; Medium / Heavy Warships |
| N4 Siege | Catapult Galleon, Cannon Galleon; Siege Engineers and Chemistry apply |
| N5 Technologies and civs | University (Careening, Dry Dock, Carvel Hull, Clinker, Siphons, Incendiaries, Shipwright); naval civ bonuses; Longship (Nordic) |
| N6 Transport | Transport Ship (20 places), boarding / unloading |
| Later | Whaling, Trade Cog, smart Fish Trap, remaining Unique Ships, Demolition Ship (if wanted) |

## 2. Ship entities
- **Own class** `ShipUnit` (on the existing unit base, but navigating by water): only on water blocks, at least 2 blocks deep ("deep water"); 1 block is "shallows" (only Fishing Ship and Transport Ship come close to shore).
- **Navigation:** its own water navigation (not the ground navigator); `WaterGuard` currently keeps soldiers out of water, so ships are the "reverse": a "LandGuard" keeps ships off land.
- **Model:** one model per ship family (hull + sail); **only the sail (and flag) takes the player colour**, the rest keeps fixed wood / metal colours; wood / wave sounds. Sail textures are white-grey so they can be tinted like soldiers' armour layers (plain sail, no pattern).
- **Control:** the RTS camera's selection, orders, control groups and minimap (right click to move / attack); no direct steering.
- **Hitbox:** bigger than soldiers (for example 2x4 blocks), selectable with the drag box.
- **Sinking:** at zero health the ship sinks (short animation), a decorative wreck may stay a few seconds.

## 3. Dock (building)
- Placed **next to water** (at least one side touching deep water); green/red preview like other buildings (`BuildPreview`).
- Trains ships (queue like the Barracks); proposed price ~150 Wood (as AoE2), Nordic team bonus: 15% cheaper.
- Drop-off point for the Fishing Ship's Food.
- (Later) garrisons up to 5 Fishing Ships to shoot arrows like a Town Center.
- Health, armour, required age: as other military buildings (available from Dark Age, warships unlock by Age).

## 4. Starting stats (proposals; mod scale ~1/3 AoE2)
AoE2 prices, keeping relative numbers; only health and damage are scaled down.

| Ship | Age | Role | HP | Attack | Range | Note |
|---|---|---|---|---|---|---|
| Fishing Ship | Dark | Food | 15 | — | — | Carries 10 Food; +Fishing Lines / Gillnets |
| Galley | Feudal | Arrows (Pierce) | 40 | 4 | 9 blocks | "Long Ranged Ship" armour |
| War Galley | Castle (Medium Warships) | as above | 45 | 5 | 10 | |
| Galleon | Imperial (Heavy Warships) | as above | 55 | 6 | 11 | |
| Fire Galley | Feudal | Melee, + damage vs Long Ranged | 30 | 3 (+ big vs Galley) | 3 | |
| Fire Ship | Castle | as above | 33 | 4 | 3 | |
| Fast Fire Ship | Imperial | as above | 40 | 5 | 3 | |
| Hulk | Feudal | Melee grappling hook, high melee armour | 28 | 3 | 2 | HP 85 / 110 by the latest patch (note) → mod ~28 / 37 |
| War Hulk | Castle | | 37 | 4 | 2 | melee armour 3 → 4 |
| Carrack | Imperial | | 42 | 5 | 2 | melee armour 5 |
| Catapult Galleon | Imperial | Long-range siege | 45 | 12 (vs buildings) | 14 | Civs without gunpowder; Siege Engineers +1 range |
| Cannon Galleon | Imperial | Siege (gunpowder) | 45 | 14 | 13 | Civs with gunpowder; Chemistry |
| Transport Ship | Feudal | Carries 20 | 35 | — | — | N6 |
| Longship | Castle | Arrow volleys, fast | 38 | 3 x many arrows | 8 | Nordic |

Triangle (most important): Galley/Galleon > Hulk; Fire > Galley/Galleon; Hulk/Carrack > Fire. Balanced by bonus damage factors between classes.
- **Pierce / Melee:** arrow ships benefit from Fletching, Bodkin Arrow, Bracer, Chemistry; Hulks benefit from Blacksmith melee upgrades (Forging, Iron Casting, Blast Furnace).
- **Ship armour:** extra arrow armour from Careening (+1) and Dry Dock (+1); University.

## 5. Sea economy
- **Fishing Ship:** takes Food from fish deposits (`DepositKind.FISH` exists: 300 Food, small tile); brings it to the Dock; finds nearby fish automatically; handles depletion.
- **Fish deposits:** spawn randomly near shores on maps with water (see section 7).
- Fishing Lines (Feudal 50 Food + 100 Wood, +10% speed and +5 carry) and Gillnets (Castle 100 Food + 125 Wood, another +10% and +5).
- **Later:** Fish Trap, Whaling, Trade Cog.

## 6. Technologies
| Where | Tech | Age | Price | Effect |
|---|---|---|---|---|
| Dock | Medium Warships | III | 150 Wood, 100 Gold | Galley→War Galley, Fire Galley→Fire Ship, Hulk→War Hulk |
| Dock | Heavy Warships | IV | 400 Wood, 315 Gold | →Galleon, Fast Fire Ship, Carrack |
| Dock | Fishing Lines | II | 50 Food, 100 Wood | Fishing ships +10% speed, +5 carry |
| Dock | Gillnets | III | 100 Food, 125 Wood | Another +10% and +5 |
| University | Careening | III | 100 Food, 200 Gold | +1 arrow armour |
| University | Dry Dock | IV | 200 Food, 400 Gold | +1 arrow armour |
| University | Carvel Hull | III | 150 Food, 100 Wood | +10% ship speed |
| University | Clinker Construction | IV | 350 Food, 200 Wood | +10% ship speed |
| University | Siphons | III | 100 Food, 175 Gold | Fire Ship charged flame burst |
| University | Incendiaries | IV | 200 Food, 325 Gold | Sunk Fire Ships explode |
| University | Shipwright | IV | 1000 Food, 300 Gold | -20% ship Wood cost, +54% build speed |
Chemistry (University) unlocks the Cannon Galleon; the Catapult Galleon unlocks directly in Age IV (see `docs/CIV_VIKINGS.md`).

## 7. Maps (by type)
- **Arabia (current):** no water, no ships.
- **New water types (need ArabiaChunkGenerator / a new RonMap):** suggestions
  - **Coastal:** sea on both sides, one shore per player, fighting on land and along the coast.
  - **Lakes / Rivers:** a big lake in the middle, ships contest control; best for trying the navy.
  - **Islands / Archipelago:** one island per player, needs the Transport Ship (done last).
- Each type needs: a large enough deep-water area (at least ~24 x 24 blocks), shallows at shores, fish deposits, suggested Dock spots; the type announced in the lobby.
- Keep **maps at most 384** and at most 4 players; water does not noticeably increase generated chunks.

## 8. Interface and control
- Ship command panel uses the soldier button grid (move, attack, stop, stance).
- Dock build bar: icon grid of ships unlocked by Age and tech.
- Minimap: ships as dots in the player colour, water in blue.
- Hotkeys: control groups 1-9 work for ships; a key to select all warships (if needed).
- Messages: "Ship under attack", "Dock complete", "Fish depleted".

## 9. Translation / display
- en + vi lang for ship names, techs, descriptions; ship icons (illustration) and tech icons (pixel): write Gemini prompts when doing N1.
- Art resources: ship models (Blockbench), skins; none yet. Reference pictures are in `tools/art_future/naval/`. Note: some references have striped sails (Longship), dark red sails (Fire Ship) or black-and-cream (Fast Fire Ship); when modelling, replace with plain sails in the player colour.

## 10. Risks and mitigation
| Risk | Mitigation |
|---|---|
| Water navigation: ships stuck on shore, path errors | Simple path grid (deep water >= 2 blocks); try on a small map first; a "LandGuard" that unsticks |
| Performance on big maps | Limit ships per player (e.g. 50); run navigation in batches, not every tick |
| Ships vs shore / troops vs ships | Shared targeting and range; ships hit land within range; troops only hit ships near shore |
| Scope creep | Follow N1→N6; no Unique Ships or Whaling before N5 |
| Boarding / unloading (N6) | Done last; designed separately when the time comes |

## 11. Open questions (do not block N1)
- Which map type first (proposal: Lakes / Rivers).
- Maximum ships per player.
- Do ships fire back when attacked, or hold position (soldiers' attack stance exists).
- Replace Catapult Galleon / Cannon Galleon by civ already in N4, or make both at once.
- Detailed Longship information (from the user): docs/LONGSHIP_INFO.md
