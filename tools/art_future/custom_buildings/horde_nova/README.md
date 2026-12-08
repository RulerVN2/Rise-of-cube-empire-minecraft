# Horde buildings from the Nova Studio pack (archived for a future Sandbox)

These are the original Horde Watch Tower, Guard Tower, Keep, University and Siege Workshop (the "Pack2" Horde set by Nova Studio, bought by the project owner; free use per the project owner, no written terms - see `CREDITS.md`).

They were replaced in the game by Reign of Nether's `dark_watchtower` and `stronghold` because they were far heavier than the rest of the Horde set (the University was replaced because it was very flat, 9×4×9; the Siege Workshop was replaced by RoN's Dungeon by the project owner's choice) (v765 / v767 / v768 / v769). They are kept here, not shipped in the mod, to be offered later as custom buildings in a Sandbox mode (there is no Sandbox or custom-building feature yet).

| File | Frame (X×Y×Z) | Blocks |
|---|---|---|
| `watch_tower_horde.json` | 7×22×7 | 609 |
| `guard_tower_horde.json` | 7×23×7 | 667 |
| `keep_horde.json` | 11×20×11 | 1258 |
| `university_horde.json` | 9×4×9 | 110 |
| `siege_workshop_horde.json` | 8×6×7 | 170 |

Format: the mod's building template JSON (`size`, `palette`, `blocks`; y=0 is the floor, the core cell at `(w/2, 0, d/2)` is empty, `blue_*` blocks take the player color). To put one back in the game, copy it to `src/main/resources/data/aoe2/buildings/` and set its frame in `Building.VARIANT_FRAMES` (`horde`).
