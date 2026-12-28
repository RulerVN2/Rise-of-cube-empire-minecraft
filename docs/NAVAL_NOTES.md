# AoE2 DE naval warfare: design notes for later

> Source: notes provided by the user (not verified against the latest patch). The mod has **no** ships / Dock / navy yet (not in the first beta). Use as the base document when the navy is started.

The AoE2:DE navy was overhauled completely (Naval Overhaul): counter mechanics, warship upgrade lines, Dock / University technologies and sea economy all differ from the traditional version.

## 1. New counter triangle and warship lines

The "Demolition ship in the basic triangle" mechanic is gone; replaced by a true counter triangle that separates Pierce and Melee damage.

| Line | Upgrade chain | Traits | Role |
|---|---|---|---|
| Ranged warships | Galley → War Galley → Galleon | Shoots arrows, Pierce, *Long Ranged Ship* armour. Benefits from Fletching, Bodkin Arrow, Bracer and Chemistry. | Counters Hulks (range, hit and run); countered by Fire Ships. |
| Fire ships | Fire Galley → Fire Ship → Fast Fire Ship | Damage is fully Melee, big bonus against Long Ranged Ships. | Counters Galleys; loses badly to Hulks. |
| Melee grappling ships **[NEW]** | Hulk → War Hulk → Carrack | Fast, very short range attack (Melee), high melee armour. Benefits from Blacksmith melee upgrades (Forging, Iron Casting, Blast Furnace). Latest patch: Hulk/War Hulk HP 85/110, melee armour 3/4/5. | Counters Fire Ships (thick melee armour); fears Galleys whittling them down. |
| Suicide ship | Demolition Ship (single line) | No more Raft/Ship/Heavy tiers; upgrade 25 Wood + 75 Gold. Reduced blast damage, situational. | — |

Note: civs with a Unique Ship (Vikings, Koreans, Portuguese...) can no longer buy the Demolition Ship.

## 2. Siege and special ships

**Long-range siege ships**
- Cannon Galleon / Elite Cannon Galleon: civs with gunpowder.
- Dromon: long-range stone-throwing ship (from Age III) of Romans, Byzantines, Armenians, Georgians, Huns, Goths.
- Lou Chuan (tower ship): multi-purpose warship and siege ship of the East Asia / Three Kingdoms group.
- Catapult Galleon **[NEW]**: for civs without gunpowder that used to lack a shore bombardment ship (Aztecs, Maya, Inca, Cumans).

**Unique Ships**
- Longship (renamed from Longboat): fires many arrows; extended to Vikings, Danes, Saxons, Varangians.
- Turtle Ship (Koreans): short-range armoured ship.
- Caravel (Portuguese): piercing shot through several targets in a line.
- Thirisadai (Dravidians): huge tough warship firing many volleys.

## 3. Sea economy and Dock garrison

- **Dock interface** merged into one page (no second tab).
- **Garrison and arrows:** up to 5 Fishing Ships in a Dock; with fishing ships inside, the Dock shoots arrows like a Town Center.
- **Whaling:** whale grounds offshore; a Fishing Ship harvesting whales turns into a Whaling Ship and earns **Gold** instead of Food.
- **Trade Cog:** a mode button on the ship: 100% Gold, 100% Wood, or 50% Gold + 50% Wood.
- **Smart Fish Trap:** automatic rebuilding controlled on the Fishing Ship; Shift + right click on a Dock lays fish traps around it (like laying farms at the Town Center).
- **Transport Ship:** needs no Careening / Dry Dock to increase capacity; default 20 units.

## 4. New naval technologies (Dock and University)

Ship upgrades are no longer per type; many old Dock technologies moved to the University.

| Where | Technology | Age | Price | Effect |
|---|---|---|---|---|
| Dock | Medium Warships (new) | III | 150 Wood, 100 Gold | Upgrades all 3 lines: Galley → War Galley, Fire Galley → Fire Ship, Hulk → War Hulk. |
| Dock | Heavy Warships (new) | IV | 400 Wood, 315 Gold | All 3 lines to final tier: Galleon, Fast Fire Ship, Carrack. |
| Dock | Fishing Lines (new) | II | 50 Food, 100 Wood | Fishing ships work 10% faster, carry +5. |
| Dock | Gillnets (reworked) | III | 100 Food, 125 Wood | Fishing ships another +10% and +5 carry. |
| University | Careening (moved) | III | 100 Food, 200 Gold | +1 Pierce armour for ships. |
| University | Dry Dock (reworked) | IV | 200 Food, 400 Gold | Another +1 Pierce armour (the old speed boost moved to the new line). |
| University | Carvel Hull (new) | III | 150 Food, 100 Wood | Ships 10% faster. |
| University | Clinker Construction (new) | IV | 350 Food, 200 Wood | Another +10% speed. |
| University | Siphons (new) | III | 100 Food, 175 Gold | Fire Ships get a charged flame attack with high damage. |
| University | Incendiaries (new) | IV | 200 Food, 325 Gold | Sunk Fire Ships explode, splashing nearby enemy ships. |
| University | Shipwright (moved) | IV | 1000 Food, 300 Gold | Ships cost 20% less Wood, build 54% faster. |

## Notes for the mod (when starting)
- Current constraints: at most 4 players per match, map at most 384; the first beta has no ships / Dock / Champa / bot.
- The mod already has fish deposits (DepositBlock FISH) and WaterGuard keeping soldiers out of water; revisit when adding ships.
- To decide: ship models (own entities, not horses/boats), crossing water, Dock garrison like a Town Center.

## Addition: the Vikings' Catapult Galleon
Vikings (with Danes, Saxons, Varangians) use the Catapult Galleon instead of the Cannon Galleon, unlocked directly in Age IV, with 20% ship discount and Siege Engineers. Details: `docs/CIV_VIKINGS.md`.
