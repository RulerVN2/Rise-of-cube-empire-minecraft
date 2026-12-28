# Blocks used for icons and buildings, per faction

This table was made from the code (version `0.1.0-beta.1`). Use it to pick blocks for a new faction without repeating existing ones. Each building has three kinds of blocks:

- **Icon**: the texture on the button in the build menu. From Minecraft's `textures/block/*.png` or `textures/item/*.png`, or the mod's `textures/icons/blocks/*.png` (prepared block pictures).
- **Portrait block** (`portraitBlock`): the block drawn in the portrait frame when the building is selected.
- **Starting blocks** (`startingBlockTypes`): the blocks that the foundation is made of when construction starts. Buildings that do not declare them show "(default)" (taken from the parent class).

Building names are the in-game names; only buildings in the faction's menu are listed (the shared Beacon is left out, bridges and storage buildings are included).


## Villager

| Building | Icon | Portrait block | Starting blocks |
|---|---|---|---|
| Town Centre | `polished_granite` | `polished_granite` | `stone_brick_stairs`, `grass_block`, `polished_andesite_stairs` |
| Stockpile | `chest` | `-` | `oak_log` |
| Villager House | `oak_log` | `oak_log` | `spruce_planks`, `oak_planks`, `oak_log` |
| Governor Center | `lectern_sides` | `lectern` | `oak_planks` |
| Watchtower | `stone_bricks` | `stone_bricks` | `stone_bricks`, `stone_brick_slab` |
| Barracks | `fletching_table_front` | `fletching_table` | `polished_andesite_stairs` |
| Blacksmith | `smithing_table_front` | `smithing_table` | `oak_planks`, `cobblestone` |
| Stable | `saddle` | `hay_block` | `spruce_planks` |
| War Workshop | `dispenser_front` | `smithing_table` | `polished_andesite` |
| Library | `enchanting_table_top` | `enchanting_table` | `oak_log`, `spruce_stairs` |
| Castle | `cobblestone` | `cobblestone` | `stone_bricks`, `stone_brick_wall`, `spruce_slab`, `spruce_planks`, `dark_oak_planks` |
| Oak Bridge | `oak_fence` | `oak_fence` | `oak_log` |
| Wheat Farm | `hay_block_side` | `hay_block` | `oak_log` |
| Iron Golem | `iron_block` | `iron_block` | `jungle_fence` |

Icons in use (14): `chest`, `cobblestone`, `dispenser_front`, `enchanting_table_top`, `fletching_table_front`, `hay_block_side`, `iron_block`, `lectern_sides`, `oak_fence`, `oak_log`, `polished_granite`, `saddle`, `smithing_table_front`, `stone_bricks`.

Starting blocks in use (15): `cobblestone`, `dark_oak_planks`, `grass_block`, `jungle_fence`, `oak_log`, `oak_planks`, `polished_andesite`, `polished_andesite_stairs`, `spruce_planks`, `spruce_slab`, `spruce_stairs`, `stone_brick_slab`, `stone_brick_stairs`, `stone_brick_wall`, `stone_bricks`.

## Illager

| Building | Icon | Portrait block | Starting blocks |
|---|---|---|---|
| Great Tent | `dark_oak_log` | `dark_oak_log` | `spruce_planks`, `cobblestone`, `cobblestone_stairs` |
| Illager Stockpile | `chest` | `barrel` | `oak_log`, `barrel`, `cobblestone` |
| Illager Tent | `gray_wool` | `gray_wool` | `cobblestone`, `spruce_planks`, `light_gray_wool` |
| Loot Market | `barrel_side` | `barrel` | `barrel`, `spruce_planks`, `cobblestone` |
| Outpost | `cobblestone` | `dark_oak_log` | `cobblestone`, `stone_bricks`, `mossy_cobblestone` |
| War Camp | `dark_oak_planks` | `spruce_planks` | `spruce_planks`, `dark_oak_planks`, `stone_bricks` |
| Forge Tent | `smithing_table_front` | `smithing_table` | `cobblestone`, `stone_bricks`, `polished_andesite` |
| Rider Pen | `hay_block_side` | `hay_block` | `spruce_fence`, `cobblestone`, `hay_block` |
| Siege Camp | `oak_log` | `oak_log` | `oak_log`, `spruce_planks`, `cobblestone` |
| Shaman Hut | `bookshelf` | `bookshelf` | `stone_bricks`, `cobblestone`, `bookshelf` |
| Woodland Mansion | `stripped_dark_oak_log` | `dark_oak_planks` | `birch_planks`, `stone_bricks`, `deepslate_bricks` |
| Potato Farm | `potato` | `composter` | `stripped_acacia_log`, `farmland`, `acacia_log` |

Icons in use (12): `barrel_side`, `bookshelf`, `chest`, `cobblestone`, `dark_oak_log`, `dark_oak_planks`, `gray_wool`, `hay_block_side`, `oak_log`, `potato`, `smithing_table_front`, `stripped_dark_oak_log`.

Starting blocks in use (18): `acacia_log`, `barrel`, `birch_planks`, `bookshelf`, `cobblestone`, `cobblestone_stairs`, `dark_oak_planks`, `deepslate_bricks`, `farmland`, `hay_block`, `light_gray_wool`, `mossy_cobblestone`, `oak_log`, `polished_andesite`, `spruce_fence`, `spruce_planks`, `stone_bricks`, `stripped_acacia_log`.

## The Horde

| Building | Icon | Portrait block | Starting blocks |
|---|---|---|---|
| Mausoleum | `deepslate_tiles` | `deepslate_tiles` | `stone`, `stone_brick_stairs`, `stone_bricks` |
| Dark Stockpile | `chest` | `-` | `spruce_log` |
| Sculk Catalyst | `sculk_catalyst_side` | `sculk_catalyst` | `polished_blackstone` |
| Pumpkin Farm | `pumpkin_side` | `pumpkin` | `dark_oak_log` |
| Dark Watchtower | `deepslate_bricks` | `deepslate_bricks` | `deepslate_bricks`, `deepslate_brick_slab`, `cracked_deepslate_bricks` |
| Graveyard | `mossy_stone_bricks` | `mossy_stone_bricks` | `deepslate_bricks` |
| Dungeon | `spawner` | `spawner` | `deepslate_brick_stairs` |
| Swamp Nest | `slime_block` | `slime_block` | `cobbled_deepslate`, `deepslate`, `mud` |
| Laboratory | `brewing_stand` | `brewing_stand` | `spruce_planks`, `blackstone` |
| Stronghold | `reinforced_deepslate_side` | `reinforced_deepslate` | `polished_blackstone`, `deepslate_tile_slab`, `polished_blackstone_wall`, `deepslate` |
| Spruce Bridge | `spruce_fence` | `dark_oak_fence` | `spruce_log` |
| Brew Station | `glass_bottle` | `brewing_stand` | `mossy_stone_bricks`, `stone_brick_stairs`, `spruce_planks` |
| Bone Pit | `bone_block_side` | `bone_block` | `deepslate_bricks`, `mossy_stone_bricks`, `smooth_sandstone_stairs` |
| Blight Forge | `cauldron_side` | `cauldron` | `deepslate_bricks`, `mossy_stone_bricks`, `deepslate_brick_stairs` |
| Crypt | `soul_sand` | `soul_sand` | `deepslate_bricks`, `deepslate_brick_stairs`, `mossy_stone_bricks` |
| Horde Witch Hut | `mossy_cobblestone` | `mossy_cobblestone` | `mossy_cobblestone`, `oak_leaves`, `dark_oak_planks` |
| Haunted House | `dark_oak_log` | `dark_oak_log` | `spruce_planks`, `dark_oak_log` |

Icons in use (17): `bone_block_side`, `brewing_stand`, `cauldron_side`, `chest`, `dark_oak_log`, `deepslate_bricks`, `deepslate_tiles`, `glass_bottle`, `mossy_cobblestone`, `mossy_stone_bricks`, `pumpkin_side`, `reinforced_deepslate_side`, `sculk_catalyst_side`, `slime_block`, `soul_sand`, `spawner`, `spruce_fence`.

Starting blocks in use (22): `blackstone`, `cobbled_deepslate`, `cracked_deepslate_bricks`, `dark_oak_log`, `dark_oak_planks`, `deepslate`, `deepslate_brick_slab`, `deepslate_brick_stairs`, `deepslate_bricks`, `deepslate_tile_slab`, `mossy_cobblestone`, `mossy_stone_bricks`, `mud`, `oak_leaves`, `polished_blackstone`, `polished_blackstone_wall`, `smooth_sandstone_stairs`, `spruce_log`, `spruce_planks`, `stone`, `stone_brick_stairs`, `stone_bricks`.

## Nether

| Building | Icon | Portrait block | Starting blocks |
|---|---|---|---|
| Central Portal | `obsidian` | `obsidian` | `nether_bricks` |
| Basic Portal | `gray_glazed_terracotta` | `gray_glazed_terracotta` | (default) |
| Netherwart Farm | `nether_wart_stage2` | `nether_wart_block` | `warped_stem` |
| Bastion | `chiseled_polished_blackstone` | `chiseled_polished_blackstone` | `polished_blackstone`, `polished_blackstone_bricks`, `cracked_polished_blackstone_bricks` |
| Nether Stable | `crimson_stem` | `crimson_stem` | `nether_brick_fence` |
| Flame Sanctuary | `magma` | `magma_block` | `red_nether_brick_stairs` |
| Wither Shrine | `gilded_blackstone` | `gilded_blackstone` | `polished_blackstone_stairs` |
| Basalt Springs | `polished_basalt_top` | `polished_basalt` | `basalt`, `polished_blackstone` |
| Fortress | `chiseled_nether_bricks` | `chiseled_nether_bricks` | `netherrack`, `nether_bricks`, `polished_basalt`, `nether_brick_stairs` |
| War Depot | `gilded_blackstone` | `gilded_blackstone` | `polished_blackstone_bricks`, `polished_blackstone_brick_stairs`, `crimson_planks` |
| Blackstone Bridge | `netherbrick_fence` | `nether_brick_fence` | `chiseled_polished_blackstone` |

Icons in use (10): `chiseled_nether_bricks`, `chiseled_polished_blackstone`, `crimson_stem`, `gilded_blackstone`, `gray_glazed_terracotta`, `magma`, `nether_wart_stage2`, `netherbrick_fence`, `obsidian`, `polished_basalt_top`.

Starting blocks in use (15): `basalt`, `chiseled_polished_blackstone`, `cracked_polished_blackstone_bricks`, `crimson_planks`, `nether_brick_fence`, `nether_brick_stairs`, `nether_bricks`, `netherrack`, `polished_basalt`, `polished_blackstone`, `polished_blackstone_brick_stairs`, `polished_blackstone_bricks`, `polished_blackstone_stairs`, `red_nether_brick_stairs`, `warped_stem`.

## Repeated blocks to know about

- **Within one faction**: only Nether is left, where Wither Shrine and War Depot both use the icon `gilded_blackstone`. They are in the same menu, so one of them should be changed when there is time (nobody has reported confusion yet). All other factions have separate icons (the Villager Stable uses a saddle, the War Workshop a dispenser, the Guard Tower red bricks, the Woodland Mansion stripped dark oak, the Brew Station a glass bottle).
- **Between factions** (acceptable, because the menus of two factions are never shown together):
  - `chest`: Illager, The Horde, Villager
  - `cobblestone`: Illager, Villager
  - `dark_oak_log`: Illager, The Horde
  - `hay_block_side`: Illager, Villager
  - `oak_log`: Illager, Villager
  - `smithing_table_front`: Illager, Villager

## Adding a new faction

1. **Choose a material theme** different from the four existing factions. Quick hints from the tables: Villager leans to oak, stone, andesite; Illager to dark oak, cobblestone, hay; The Horde to deepslate, moss, bone, slime; Nether to blackstone, nether brick, basalt, magma. Not used in any menu: quartz, plain terracotta, ice and snow, end stone, purpur, copper blocks, bamboo, cherry, mangrove, light prismarine; sandstone appears only once (The Horde's Bone Pit).
2. **Give every building in the menu its own icon** (not shared with another building of the same faction), one portrait block, and 2 to 4 starting blocks of the same theme.
3. **Starting blocks** should match the main material of the building's schematic, so that the foundation fits the body (no hard rule yet; the current factions chose by eye).
4. **Prepared icons**: if a block has no nice flat texture (doors, fences, crops), add a picture to `assets/reignofnether/textures/icons/blocks/` and use that.
5. Besides blocks: building names (`docs/BUILDING_NAMES.md`, lang `buildings.reignofnether.<id>` and `.tooltipN`), main menu background (`textures/gui/title/background/<faction>/panorama`; there are folders for villagers, monsters, piglins), mob head icons for the units (`textures/mobheads/`), and registration of the faction and its buildings in `Factions.java`.

## Concept of the fifth faction "The Forgotten | Ancient" (not in the code)
- A set of 9 buildings is archived in `custom_buildings/ancient/` (see the README there).
- Signature block (decided by the owner): `oxidized_cut_copper` (no faction uses it). Secondary blocks: `ochre_froglight`, `verdant_froglight`. Avoid deepslate, `dark_prismarine` and sculk, because The Horde uses them.
