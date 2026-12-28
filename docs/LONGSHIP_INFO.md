# Longship / Elite Longship (reference, AoE2:DE, supplied by the user 2026-11-11)

Regional Unique Warship of the Norse group after the navy update plus The Viking Sagas DLC (renamed and extended from the Longboat). Very fast, small, each attack fires **a volley of several arrows**.

## Basics
- Civs: **Vikings, Danes, Saxons, Varangians**. Because they have the Longship, these 4 civs have **no Demolition Ship** (the mod has no Demolition yet; remember this when adding it).
- Trained at the **Dock**, unlocked from the **Castle Age (Age III)** without needing a Castle.
- Volley: **4 arrows** per shot: 1 main (7 damage, Elite 8) + 3 extra (each a fixed 1 arrow damage, at least 1 even against high armour; plus bonus damage against ships / buildings). Very good chip damage on targets with high arrow armour (Ram, buildings, Huskarl, ships with Careening / Dry Dock).

## Stats
| | Longship (Castle) | Elite Longship (Imperial) |
|---|---|---|
| Cost | 100 wood 50 gold | 100 wood 50 gold |
| Training time | 25 s | 25 s |
| Health | 130 | 160 |
| Main arrow | 7 (pierce) | 8 |
| Extra arrows | 3 × 1 pierce | 3 × 1 pierce |
| Bonus | +9 vs ships, +7 vs buildings | +11 vs ships, +8 vs buildings |
| Range | 6 | 7 (max 9 → 10 with Fletching, Bodkin, Bracer) |
| Reload | 3.0 s | 3.0 s |
| Melee / arrow armour | 0 / 6 | 0 / 8 (+0/+2 with Careening, Dry Dock) |
| Speed | 1.54 blocks/s (Galleon 1.43; +20% with Carvel Hull + Clinker) | same |
| Elite upgrade | — | 750 food 475 gold, 60 s, at the Dock, Imperial |
Vikings pay less: 85G/42V (Castle), 80G/40V (Imperial). Saxons have more health.
Maximum damage +4 from the Blacksmith + Chemistry (+1 from the Vikings' Bogsveigar).

## Differences by civ
- **Vikings:** 15% (Castle) / 20% (Imperial) discount; Bogsveigar tech +1 damage → Elite main arrow 8+5 = 13.
- **Danes:** Longships 10% faster (with Carvel Hull + Clinker the fastest in the game, good at kiting).
- **Saxons:** more health in each age (the toughest).
- **Varangians:** 15% faster fire (reload 3.0 s → about 2.6 s), the highest DPS.

## Hints for building it in the mod
- Mod scale: health about 1/3 of AoE2 (130/160 → about 45/55), range 6–7 tiles ≈ 12–14 blocks; use the `ship_ranged` frame + a 4-arrow volley (1 main + 3 extra doing 1) instead of one arrow; remember the triangle branch (ranged > hulk ×1.75 ... see NAVAL_DESIGN.md) and the bonuses against ships / buildings.
- Civ gating through `lacks` (other civs have no Longship; the 4 Norse civs have no Demolition).
