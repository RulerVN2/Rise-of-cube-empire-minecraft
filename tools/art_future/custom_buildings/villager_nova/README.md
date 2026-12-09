# Villager Academy from the Nova Studio pack (archived for custom buildings)

The Villager Academy in the game is Reign of Nether's own `library` structure (v812, by the project owner's choice: RoN-faithful). The Nova Studio Academy (the "Pack3" Villager set bought by the project owner; free use per the project owner, no written terms - see `CREDITS.md`) is kept here, not shipped in the mod, to be offered later as a custom building (there is no Sandbox or custom-building feature yet).

| File | Frame (X×Y×Z) | Blocks | What it is |
|---|---|---|---|
| `academy_human_nova_original.json` | 15×14×13 | 651 | The Pack3 Academy as first imported (v750): only excess dirt and the display slab removed, nothing redrawn. The pack's own box is 15×14×16 (718 blocks including the dirt/slab); the import capped the depth at 13, so a few edge decorations are not in it. |
| `academy_human_nova_cut.json` | 9×10×10 | 461 | The slimmed version that was in the game from v785 to v811 (Nova V4 set, repeated lines cut). |

Format: the mod's building template JSON (`size`, `palette`, `blocks`; y=0 is the floor, `blue_*` blocks take the player colour). To put one back in the game, copy it over `src/main/resources/data/aoe2/buildings/university_human.json` and set the `human` / `university` frame in `Building.VARIANT_FRAMES` to the size above. The original probably needs its core cell checked (the core cell `(w/2, 0, d/2)` must be empty).
