# Vikings: axe infantry line (replaces the Militia line) (for later)

> Idea, not made (the mod has no Vikings yet). English names, history to be checked before finalising.

## Decisions
- **Shared by:** Vikings, Danes, Varangians. **Saxons do not use it** and keep the normal Militia line (Saxons are a traditional infantry civ).
- **Axes only** (no sword-and-shield branch).
- **No special effect** (no "charge"); only the stats differ.
- The last name **Hirdman** is final (matches the Hird Bowman archer line).

## Five tiers (replace Militia → Man-at-Arms → Long Swordsman → Two-Handed Swordsman → Champion)
| Tier | Name | Notes |
|---|---|---|
| Dark | **Raider** | Small axe, wooden shield, leather |
| Feudal | **Axe Raider** | Better one-handed axe, leather or simple iron cap |
| Castle | **Bearded Axeman** | Bearded axe (Dane axe), nasal helmet, short mail |
| Imperial | **Great Axeman** | Large two-handed or bearded axe, steel armour |
| Champion | **Hirdman** | Elite household guard, engraved axe, iron helmet, heavier mail |

## Balance (compared with the Militia line already in the mod)
A warrior who "strikes hard, takes hits poorly":
- **Attack:** about 15% higher per tier.
- **Health:** about 12% lower.
- **Melee and arrow armour:** about 1 lower than the matching tier.
- **Speed:** slightly faster (+5%).
- **Price:** the normal Militia-line price.
- Forging, Iron Casting, Blast Furnace and Gambesons (if the civ has them) apply as to the Militia line.
- These ratios are proposals; fix the numbers when building it.

## Difference from other units
- **Berserk** (unique, heals itself) and **Varangian Guard** (fast shock troop that earns Gold) are separate units; this line is ordinary infantry that fights in line without special skills.

## Equipment and looks
- Small axe → bearded axe → great axe → engraved axe; round wooden shield (low tiers) to steel; leather → mail → heavy mail; leather cap → Viking nasal helmet; braided beard; brown, steel grey and dark red palette.
- Needed: weapons for 5 tiers, 4 armour pieces × 5 tiers (or shared between some), shield, icons for 5 tiers, skin.

## Technical
- Change label/stats of 5 UnitTypes; the Vikings, Danes and Varangians trees drop militia, man_at_arms, long_swordsman, two_handed_swordsman, champion and use the new line (`lacks` / replace mechanism as for Highlander, Fork Cart).
- `MilTech.militiaLine(...)` (Gambesons) must also accept the new line.
