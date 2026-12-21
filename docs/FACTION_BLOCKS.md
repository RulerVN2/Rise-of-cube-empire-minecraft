# Khối đã dùng cho icon và công trình theo phe

Bảng này lập từ code (bản `0.1.0-beta.1`), dùng để chọn khối cho phe mới mà không bị trùng. Ba loại khối của mỗi công trình:

- **Icon**: texture hiện ở nút trong menu xây. Lấy từ `textures/block/*.png`, `textures/item/*.png` của Minecraft hoặc `textures/icons/blocks/*.png` của mod (ảnh khối dựng sẵn).
- **Khối chân dung** (`portraitBlock`): khối vẽ trong khung chân dung công trình khi chọn nó.
- **Khối khởi đầu** (`startingBlockTypes`): khối mà nền móng công trình được dựng bằng khi bắt đầu xây. Công trình không tự khai báo thì cột này ghi "(mặc định)" (lấy từ lớp cha).

Tên công trình là tên hiển thị trong game; chỉ liệt kê công trình có trong menu của phe (không có Beacon dùng chung, cầu và kho vẫn có).


## Villager

| Công trình | Icon | Khối chân dung | Khối khởi đầu |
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

Icon đã dùng (14): `chest`, `cobblestone`, `dispenser_front`, `enchanting_table_top`, `fletching_table_front`, `hay_block_side`, `iron_block`, `lectern_sides`, `oak_fence`, `oak_log`, `polished_granite`, `saddle`, `smithing_table_front`, `stone_bricks`.

Khối khởi đầu đã dùng (15): `cobblestone`, `dark_oak_planks`, `grass_block`, `jungle_fence`, `oak_log`, `oak_planks`, `polished_andesite`, `polished_andesite_stairs`, `spruce_planks`, `spruce_slab`, `spruce_stairs`, `stone_brick_slab`, `stone_brick_stairs`, `stone_brick_wall`, `stone_bricks`.

## Illager

| Công trình | Icon | Khối chân dung | Khối khởi đầu |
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

Icon đã dùng (12): `barrel_side`, `bookshelf`, `chest`, `cobblestone`, `dark_oak_log`, `dark_oak_planks`, `gray_wool`, `hay_block_side`, `oak_log`, `potato`, `smithing_table_front`, `stripped_dark_oak_log`.

Khối khởi đầu đã dùng (18): `acacia_log`, `barrel`, `birch_planks`, `bookshelf`, `cobblestone`, `cobblestone_stairs`, `dark_oak_planks`, `deepslate_bricks`, `farmland`, `hay_block`, `light_gray_wool`, `mossy_cobblestone`, `oak_log`, `polished_andesite`, `spruce_fence`, `spruce_planks`, `stone_bricks`, `stripped_acacia_log`.

## The Horde

| Công trình | Icon | Khối chân dung | Khối khởi đầu |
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

Icon đã dùng (17): `bone_block_side`, `brewing_stand`, `cauldron_side`, `chest`, `dark_oak_log`, `deepslate_bricks`, `deepslate_tiles`, `glass_bottle`, `mossy_cobblestone`, `mossy_stone_bricks`, `pumpkin_side`, `reinforced_deepslate_side`, `sculk_catalyst_side`, `slime_block`, `soul_sand`, `spawner`, `spruce_fence`.

Khối khởi đầu đã dùng (22): `blackstone`, `cobbled_deepslate`, `cracked_deepslate_bricks`, `dark_oak_log`, `dark_oak_planks`, `deepslate`, `deepslate_brick_slab`, `deepslate_brick_stairs`, `deepslate_bricks`, `deepslate_tile_slab`, `mossy_cobblestone`, `mossy_stone_bricks`, `mud`, `oak_leaves`, `polished_blackstone`, `polished_blackstone_wall`, `smooth_sandstone_stairs`, `spruce_log`, `spruce_planks`, `stone`, `stone_brick_stairs`, `stone_bricks`.

## Nether

| Công trình | Icon | Khối chân dung | Khối khởi đầu |
|---|---|---|---|
| Central Portal | `obsidian` | `obsidian` | `nether_bricks` |
| Basic Portal | `gray_glazed_terracotta` | `gray_glazed_terracotta` | (mặc định) |
| Netherwart Farm | `nether_wart_stage2` | `nether_wart_block` | `warped_stem` |
| Bastion | `chiseled_polished_blackstone` | `chiseled_polished_blackstone` | `polished_blackstone`, `polished_blackstone_bricks`, `cracked_polished_blackstone_bricks` |
| Nether Stable | `crimson_stem` | `crimson_stem` | `nether_brick_fence` |
| Flame Sanctuary | `magma` | `magma_block` | `red_nether_brick_stairs` |
| Wither Shrine | `gilded_blackstone` | `gilded_blackstone` | `polished_blackstone_stairs` |
| Basalt Springs | `polished_basalt_top` | `polished_basalt` | `basalt`, `polished_blackstone` |
| Fortress | `chiseled_nether_bricks` | `chiseled_nether_bricks` | `netherrack`, `nether_bricks`, `polished_basalt`, `nether_brick_stairs` |
| War Depot | `gilded_blackstone` | `gilded_blackstone` | `polished_blackstone_bricks`, `polished_blackstone_brick_stairs`, `crimson_planks` |
| Blackstone Bridge | `netherbrick_fence` | `nether_brick_fence` | `chiseled_polished_blackstone` |

Icon đã dùng (10): `chiseled_nether_bricks`, `chiseled_polished_blackstone`, `crimson_stem`, `gilded_blackstone`, `gray_glazed_terracotta`, `magma`, `nether_wart_stage2`, `netherbrick_fence`, `obsidian`, `polished_basalt_top`.

Khối khởi đầu đã dùng (15): `basalt`, `chiseled_polished_blackstone`, `cracked_polished_blackstone_bricks`, `crimson_planks`, `nether_brick_fence`, `nether_brick_stairs`, `nether_bricks`, `netherrack`, `polished_basalt`, `polished_blackstone`, `polished_blackstone_brick_stairs`, `polished_blackstone_bricks`, `polished_blackstone_stairs`, `red_nether_brick_stairs`, `warped_stem`.

## Trùng lặp cần biết

- **Trùng trong cùng một phe**: chỉ còn Nether, Wither Shrine và War Depot cùng dùng icon `gilded_blackstone`. Hai công trình này nằm cùng menu nên nên đổi một trong hai khi rảnh (chưa ai báo là gây nhầm). Các phe khác đã tách hết icon (Villager Stable dùng yên ngựa, War Workshop dùng dispenser, Guard Tower dùng gạch đỏ, Woodland Mansion dùng gỗ sồi đen đã bóc vỏ, Brew Station dùng chai thuỷ tinh).
- **Trùng giữa các phe** (chấp nhận được vì menu hai phe không hiện cùng lúc):
  - `chest`: Illager, The Horde, Villager
  - `cobblestone`: Illager, Villager
  - `dark_oak_log`: Illager, The Horde
  - `hay_block_side`: Illager, Villager
  - `oak_log`: Illager, Villager
  - `smithing_table_front`: Illager, Villager

## Khi thêm phe mới

1. **Chọn chủ đề vật liệu** khác bốn phe hiện có. Gợi ý nhanh từ bảng: Villager thiên về gỗ sồi, đá, andesite; Illager thiên về gỗ sồi đen, cobblestone, rơm; The Horde thiên về deepslate, rêu, xương, slime; Nether thiên về blackstone, nether brick, basalt, magma. Chưa phe nào dùng trong menu: quartz, terracotta thường, băng và tuyết, end stone, purpur, các khối đồng, bamboo, cherry, mangrove, prismarine sáng; sa thạch chỉ xuất hiện một lần (Bone Pit của The Horde).
2. **Mỗi công trình trong menu một icon riêng** (không trùng với công trình khác cùng phe), một khối chân dung, và 2 đến 4 khối khởi đầu cùng chủ đề.
3. **Khối khởi đầu** nên khớp vật liệu chính của schematic công trình cho nền móng nhìn liền với thân (chưa có quy tắc cứng; các phe hiện tại chọn theo cảm quan).
4. **Icon dựng sẵn**: nếu khối không có texture mặt phẳng đẹp (cửa, hàng rào, cây trồng), thêm ảnh vào `assets/reignofnether/textures/icons/blocks/` và dùng ảnh đó.
5. Ngoài khối: tên công trình (`docs/BUILDING_NAMES.md`, lang `buildings.reignofnether.<id>` và `.tooltipN`), ảnh nền màn hình chính (`textures/gui/title/background/<phe>/panorama`; hiện có thư mục cho villagers, monsters, piglins), icon đầu mob cho quân (`textures/mobheads/`), và đăng ký phe/công trình trong `Factions.java`.

## Concept phe thứ 5 "The Forgotten | Ancient" (chưa có trong code)
- Bộ 9 công trình đã lưu ở `custom_buildings/ancient/` (xem README trong đó).
- Khối đại diện (chủ dự án đã chốt): `oxidized_cut_copper` (chưa phe nào dùng). Khối phụ: `ochre_froglight`, `verdant_froglight`. Tránh deepslate, `dark_prismarine`, sculk vì The Horde đã dùng.
