# Credits

Mod này được phát hành theo **GNU General Public License v3.0** (xem `LICENSE`).

## Tài nguyên lấy từ Reign of Nether (GPL-3.0)
Nguồn: Reign of Nether (tác giả SoLegendary; port 1.20.1 bởi Goodbird), giấy phép GNU GPLv3.
- `src/main/resources/assets/aoe2/sounds/under_attack.ogg` (cảnh báo bị tấn công)
- `src/main/resources/assets/aoe2/sounds/victory.ogg` (thắng)
- `src/main/resources/assets/aoe2/sounds/defeat.ogg` (thua)

- `src/main/resources/assets/aoe2/textures/gui/hud/frames/*.png` (40 texture HUD: khung nút, khung đơn vị, thanh máu, tick, cross...), nguyên văn, commit e8e655ebf9fea17ffb47bb93cdbc51e6bb56ff70 nhánh 1.20.1-dev

Nhờ đó cả mod phải theo GPL-3.0. Không có file nào khác của Reign of Nether được chép; bố cục HUD, camera, chân dung là mã tự viết lại.

## Khác
- Bản đồ "RoN Arabia" dựa theo bản fan-made "[Tribute] RoN Arabia" (tác giả cho phép dùng tự do).
- Texture, âm thanh vanilla là tài sản của Mojang Studios; mod chỉ tham chiếu lúc chạy, không đóng gói lại.

## Công trình Human / Nomad / The Horde
Mẫu công trình của ba phe (`data/aoe2/buildings/*.json`) do chủ dự án cùng GPT và Claude tự thiết kế, không lấy từ tác giả hay mod ngoài; vì vậy không có dòng Credit nguồn ngoài trong game.

## Ảnh thu nhỏ công trình
`textures/gui/hud/buildings/*.png`: dựng từ schematic V3 của dự án (không lấy từ nguồn ngoài).

## Immersive Armors (GPL-3.0-only)
- Tác giả: Luke100000. Nguồn: https://modrinth.com/mod/immersive-armors , https://github.com/Luke100000/ImmersiveArmors
- Dùng: texture giáp `warrior` (layer_1, layer_2) làm lớp giáp của Swordman (bộ giáp man_at_arms) và Knight (warrior). Các file `assets/aoe2/textures/models/armor/{man_at_arms,knight}_layer_{1,2}_overlay.png`.
- Mã lớp giáp trên khung Villager / Illager (`client/UnitArmorLayer.java`) dựng theo `VillagerUnitArmorLayer` của Reign of Nether (GPL-3.0, solegendary).

## MusketMod (MIT)
- Tác giả: ewewukek. Nguồn: https://github.com/ewewukek/mc-musketmod . Copyright (c) 2021 ewewukek; giấy phép MIT (toàn văn trong repo gốc, giữ nguyên thông báo bản quyền).
- Dùng: model và texture súng hoả mai (`musket`) và súng nòng loe (`blunderbuss`) làm vũ khí của Ashigaru và Hand Cannoneer (`models/item/mm_*.json`, `textures/item/mm_*.png`); tiếng bắn `musket_fire.ogg`, `blunderbuss_fire.ogg`. Theo `credits.txt` của họ, các âm này dựa trên nguồn CC0 (freesound: straget 410552, unfa 609588...).

## Spartan Weaponry (Apache-2.0)
- Nguồn: https://github.com/Spartan-Weaponry (mod Spartan Weaponry, trang Modrinth / CurseForge). Giấy phép Apache-2.0 (toàn văn trong repo gốc); đã sửa: đổi tên tệp, bỏ phần thuộc tính, đặt vào namespace `aoe2`.
- Dùng: texture `stone_spear` (làm `raider_spear`) và `stone_battleaxe` (làm `axeman_battleaxe`), cùng bảng hiển thị trong tay của model `spear` và `battleaxe`.

- v583: bộ giáp `heavy` của Immersive Armors dùng cho Zombie Brute (đặt tại `zombie_brute_layer_N_overlay.png`, không sửa pixel).

## Illager Invasion (MIT)
- Tác giả: Fuzs (Fuzss), https://modrinth.com/mod/illager-invasion . Giấy phép MIT cho mã và asset (Copyright (c) 2022 Dricky, giữ nguyên thông báo bản quyền).
- Dùng: skin `savager` (cho Savager, tức Raider) và `provoker` (cho Mounted Crossbowman), đặt tại `textures/entity/unit/art/ii_*.png`, không sửa pixel.
- v584: texture `iron_warhammer` (làm `brute_warhammer` cho Zombie Brute) và bảng hiển thị của model `warhammer`.

## Pillager lumberjack (Nomad Slave skin)
- "Pillager lumberjack" by бобер (bober), https://skfb.ly/pzIYE, licensed CC BY 4.0 (http://creativecommons.org/licenses/by/4.0/). Texture remapped onto the vanilla Villager UV layout (`slave_lumberjack_skin.png`); v680: missing face / arms repainted by `tools/fix_slave_skin.py`.

## Elves (skin)
- "Rich's Races: Wood Elves" (mod của richcareylol, GPLv3 theo trang CurseForge, tác giả cho phép dùng lại texture trong mod, đề nghị ghi công và gửi link khi phát hành): skin `woodelf_male_2` (đã đổi tay slim sang tay thường) làm `elf_warden.png`. Texture của họ được chỉnh từ hai skin của tunatotumble (https://www.planetminecraft.com/skin/elf-d-6157060/) và leawyantha (https://www.minecraftskins.com/skin/22652895/wood-elf/).
- "Woodland Elf" (Planet Minecraft) của Braintous, https://www.planetminecraft.com/skin/woodland-elf/ (skin công khai cho tải): làm `elf_ranger.png` (đổi từ 64x32 sang 64x64, chi trái lật từ chi phải).
- Skin "Woodland Elf" thứ hai (https://www.planetminecraft.com/skin/woodland-elf-2137287/): tác giả The_Villager theo lời người dùng; chưa dùng trong mod.

## v605: Wagon Cannon (Bombard Cannon, Human)
- "Minecraft - Wagon Cannon (Free)" của Mr.Chilly, https://sketchfab.com/3d-models/minecraft-wagon-cannon-free-a2b7adacddf647cab2f8d12c75df5d64 . Tác giả để tải miễn phí nhưng KHÔNG ghi giấy phép bằng văn bản (file tải về tên "Minecraft - Old Cannon"). Dùng theo quyết định của chủ dự án; giấy phép chưa rõ, nếu tác giả yêu cầu gỡ thì thay model.
- Dữ liệu gốc ở `tools/art_human/wagon_cannon/`, chuyển sang Java bằng `tools/gen_wagon_cannon.py` (không sửa pixel texture 128x128).

## v606: Gyrodyne (Human, không quân)
- Model và texture "Gyrodyne" của mod Immersive Aircraft (https://www.curseforge.com/minecraft/mc-mods/immersive-aircraft , Luke100000 và cộng sự), giấy phép GPL-3.0 (theo LICENSE và mods.toml của repo). README ghi: stohun làm lại texture thực thể, 김작업 làm lại icon (icon chưa dùng). Dữ liệu ở `tools/art_human/gyrodyne/`, chuyển bằng `tools/gen_gyrodyne.py`, không sửa pixel.

## v607: Phantom (Horde)
- Khung, texture, tiếng của Phantom vanilla Minecraft (dùng trực tiếp tài nguyên của game, không sao chép vào mod).

## Nether (công trình, bản nháp chưa nối vào game)
- Công trình .litematic đăng trên 9Minecraft (người dùng xác nhận mọi công trình ở đó là free to use): "Nether Fantasy Hoglin Stable" và "Nether Fantasy House" của SussyFalcon; "Nether Torch Decoration" (Big Torch) của jjeroen (bản dùng đã cắt bớt 2 lớp thân trụ giữa). Chưa dùng: "Nether Geode Portal" của Miah5. Bản nháp ở `tools/art_nether/`, tạo bằng `tools/import_litematic.py`.
- v610: bản nháp `hoglin_stable` đổi sang bản thu gọn nền "Nether Hoglin Stable Compact 16x15x17" (người dùng cung cấp; chỉ bỏ 139 khối đất / nylium ở viền, phần nhà giữ nguyên hình học theo README của bản đó; công trình gốc vẫn của SussyFalcon). Lưu ý: metadata của file ghi nguồn là mcbuild.org/schematics/17135 (không phải 9Minecraft như các bản khác), cần xác nhận giấy phép của trang đó.
- v611: "Nether Portal Crimson / Warped 8x8x8" (bản phối lại vật liệu của người dùng cung cấp, từ mẫu "nether-portal-decoration-3" của F3deMatt25; tác giả gốc được giữ trong metadata, nguồn đăng của mẫu gốc chưa rõ, cần xác nhận giấy phép) làm Portal đỏ (trại lính) và Portal xanh (chỗ ở) của Nether; "Dark Nether Portal" của Legogdo làm Portal cơ bản. Bản nháp ở `tools/art_nether/portal_{basic,red,blue}.json`.

- **Airship** (Illager, không quân): model và texture từ mod Immersive Aircraft (GPL-3.0; texture do stohun làm lại). Nguồn: `tools/art_illager/airship/`, sinh bởi `tools/gen_airship.py`.
- Icon thẻ triệu hồi Airship / Gyrodyne: texture item của Immersive Aircraft (GPL-3.0), 16x16.

- **Villager Knight skins** (`vk_blue/red/green/purple.png`, Swordman và Knight của Villager): từ gói Fresh Animation của Annoying Villagers (pla_is_me; texture của MrLech, Blue_Hair030, Motschen, Unitypusheen, Hivane, Maximino, TheArix), dự án GPL-3.0. Giấy phép riêng của từng texture chưa xác minh, tạm theo giấy phép dự án.

## Central Portal (Nether)
`data/aoe2/buildings/central_portal.json`: mẫu "Nether Gate" của **Heavenly Road** (Planet Minecraft: https://www.planetminecraft.com/project/nether-gate-6737317/), bản đổi vật liệu Tuff -> Blackstone (Nether) do chủ dự án làm; đã đổi khối nether_portal thành kính tím và bỏ ô lõi.
Giấy phép: trang cá nhân của tác giả ghi "I'll share some of my creations for you to download and use them on your own worlds and servers. No credit required." (không có giấy phép riêng cho từng mẫu). Vẫn ghi công tác giả cho đúng nguồn gốc.

## Nether Fortress / Military Portal
- Fortress (`fortress.json`): "Nether Tower Castle #1" của **Shranter** (bản thu gọn "Nether Castle Compact V3 15x24x17" do chủ dự án cung cấp). Giấy phép gốc chưa xác nhận. Khối nether_portal đổi thành kính tím.
- Military Portal (`portal_military.json`): "Nether Portal Crimson" 8x8x8 (bản phối lại vật liệu từ mẫu "nether-portal-decoration-3" của F3deMatt25; nguồn đăng gốc chưa rõ, cần xác nhận giấy phép).
- Portal trơn (`portal_basic.json`, v667): "Nether Portal Plain 8x6x8" do người dùng cung cấp, bản trung tính Blackstone / Polished Blackstone Bricks giữ nền đỡ của mẫu "nether-portal-decoration-3" (F3deMatt25); bỏ tấm nền 8x8 dưới cùng (nằm trong đất). Khi biến đổi, viền gỗ của bản Crimson / Warped mọc dần lên trên nền trơn. Nguồn đăng gốc chưa rõ, cần xác nhận giấy phép.

## Zombified Piglin (dân kinh tế Nether)
Khung và skin Piglin / Zombified Piglin là tài nguyên vanilla của Mojang Studios; mod chỉ tham chiếu lúc chạy.

## Gloom (The Horde)
- Ý tưởng cơ chế lấy cảm hứng từ Night Source / ban đêm của phe Monster trong Reign of Nether (SoLegendary, https://github.com/SoLegendary/reignofnether). Mã và số liệu tự viết lại cho mod này (vùng cố định theo công trình, không dựa vào ngày đêm), không sao chép mã nguồn của RoN.

## Stray (The Horde)
- Mô hình và texture Stray của Minecraft vanilla (Mojang Studios), dùng qua tài nguyên có sẵn trong game, không đóng gói lại tài nguyên Mojang.

## Dark Tower (Nether)
- Mẫu Dark Wizard Tower (Nether) 11x18x11 (.schem) do chủ dự án gửi; tên tác giả và license CHƯA xác nhận, cần bổ sung. Khối nether_portal trong mẫu được đổi thành kính tím. Cơ chế (công trình phòng thủ có garrison, tên gốc Bastion) lấy cảm hứng từ Reign of Nether.

## Bộ công trình Pack1-3 (Illager, The Horde, Villager) — v750 / v752
- v752: bản thu theo tỉ lệ RoN "RoN_36_Cong_Trinh" (36 file .schem dựng từ Pack1-3, do chủ dự án gửi) nằm ở `tools/art_packs/ron36/`, nhập bằng `tools/import_ron36.py`. Bộ này tham chiếu kích thước mẫu NBT của Reign of Nether nhưng không chứa khối hay file nào của RoN.
- `tools/art_packs/Pack1.schem` (Illager), `Pack2.schem` (The Horde), `Pack3.schem` (Villager): file WorldEdit (.schem v3) do chủ dự án gửi; tác giả / nhà bán: **Nova Studio** (chủ dự án đã mua gói). Chủ dự án xác nhận được dùng tự do (theo lời chủ dự án; chưa có văn bản điều khoản đính kèm).
- Nhập bằng `tools/import_packs.py`: chỉ bỏ đất / cỏ thừa quanh chân và nền bê tông trưng bày, có thể xoay 90°, đổi len / thảm / cờ màu sang blue_* để nhận màu phe, kính tím sang kính hồng. Không vẽ lại hay sửa hình dạng công trình.
