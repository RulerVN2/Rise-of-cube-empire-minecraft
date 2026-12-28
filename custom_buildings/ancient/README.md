# The 9 buildings of "The Forgotten | Ancient": concept of a fifth faction

Only STORES blueprints for the concept of a fifth faction (not in the code, does not belong to Villager, Illager, The Horde or Nether). The game does not read this folder (it is not in the jar). The project owner rebuilds them in game when needed. Supplied by the project owner.

Format: Sponge schematic v2, DataVersion 3465 (Minecraft 1.20.1). Sizes: width × height × length (checked from the files). Previews are in `previews/`.

| Building (file name) | Size | Blocks | Notes |
|---|---|---|---|
| `Ancient_Heart_V2.schem` | 13 × 11 × 13 | 394 | Main building (the largest) |
| `Ancient_Dwelling.schem` | 9 × 8 × 7 | 199 | House |
| `Ancient_Vault.schem` | 9 × 9 × 8 | 215 | Storage (15 barrels) |
| `Ancient_Pasture.schem` | 9 × 5 × 9 | 100 | Animal pen, closed gate; see `docs/IDEA_PASTURE.md` (future idea) |
| `../Silent_Barracks_V2.schem` | 9 × 11 × 9 | 328 | Barracks; the file is in the parent folder and identical to the one in the pack (compared) |
| `Ancient_Factory_V3.schem` | 9 × 10 × 9 | 268 | Workshop (blast furnace, anvil, grindstone) |
| `Ancient_Monastery.schem` | 11 × 12 × 10 | 328 | Monastery (bookshelves, lectern) |
| `Ancient_Watchtower_5x12x5.schem` | 5 × 12 × 5 | 176 | Watchtower, ladder, gate closed by hand |
| `Ancient_Fort.schem` | 11 × 11 × 11 | 398 | Fortress |

Not tested with the AI or built in game. The original pack also has a folder `Pasture/` (test code, NBT, sheep skin): NOT stored in the repository, because it was not asked for and is outside source code that has not been reviewed.

## Signature block of the faction (proposal, not in the code)

The real palette of this set: deepslate (polished, tiles, bricks, chiseled), dark prismarine, dark oak and spruce, sculk and sculk catalyst, soul lantern, oxidized copper (`oxidized_cut_copper`), ochre and verdant froglight, sea lantern, cyan wall banner.

**Careful, this overlaps with The Horde:** The Horde already uses the deepslate family (icons `deepslate_tiles`, `deepslate_bricks`; starting blocks `deepslate`, `polished_deepslate`...), `dark_prismarine` (Altar of Darkness, Monster Market) and the sculk catalyst (a mechanic of its own). So deepslate, dark prismarine and sculk should NOT be this faction's signature block.

**Signature block (decided by the owner): `oxidized_cut_copper`** (oxidized copper, blue-green). No faction uses it (not among the icons, portraits or starting blocks of the four factions), it appears in 8 of the 9 buildings and matches the set's cyan banner. Secondary blocks: `ochre_froglight` and `verdant_froglight` (also unused).

Suggested icon for each building (none is used by any faction, and none repeats within this one):

| Building | Suggested icon | Notes |
|---|---|---|
| Ancient Heart | `oxidized_cut_copper` | signature block |
| Ancient Dwelling | `ochre_froglight` | |
| Ancient Vault | `lodestone_side` | not in the schematic, but unused; suits a storage building |
| Ancient Pasture | `dark_oak_fence` | needs a prepared icon (fences have no nice flat side) |
| Silent Barracks | `iron_bars` | needs a prepared icon |
| Ancient Factory | `grindstone_side` | |
| Ancient Monastery | `verdant_froglight` | |
| Ancient Watchtower | `soul_lantern` | texture in `textures/item` |
| Ancient Fort | `stripped_spruce_log` | the Illager uses `stripped_dark_oak_log`, a different block |

The real starting block (bottom layer) of almost every schematic is `polished_deepslate` (Silent Barracks, Dwelling, Factory, Fort, Heart, Monastery, Pasture, Vault); the Watchtower has `deepslate_tiles`. This is the same as The Horde (`polished_deepslate` in the Slime Pit and Monster Market). To be different, the bottom layer could use oxidized copper or `chiseled_deepslate` / `dark_oak_planks`, but that means editing the schematics, which needs a clear request from the owner.

Full list of the blocks used by the four factions: `docs/FACTION_BLOCKS.md`.
