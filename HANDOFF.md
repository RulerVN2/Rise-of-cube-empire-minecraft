# HANDOFF - Mod Forge 1.20.1 "Rise of Cubic Empire" (mod id `aoe2`)

File này để bạn (hoặc Claude ở tài khoản khác) đọc và **làm tiếp dự án** mà không cần lịch sử chat.
Cứ dán nội dung file này vào chat mới, đính kèm cả thư mục dự án (hoặc file zip), rồi nói "tiếp tục từ bước tiếp theo".

## 1. Mục tiêu
Mod Minecraft **Forge 1.20.1** (Java 17, mappings official, Forge 47.3.0) đưa **vũ khí, khiên và giáp của các đơn vị AoE2:DE** vào game,
làm lần lượt theo công trình (Barracks -> Archery Range -> Stable...) và theo đời (Dark -> Feudal -> Castle -> Imperial).

## 2. Yêu cầu của người dùng (giữ nguyên khi làm tiếp)
- Mỗi lần làm xong một mục phải **gửi ảnh preview** cho người dùng xem (`python3 tools/gen_textures.py --preview ...`).
- **Mọi bộ giáp (và khiên) phải nhuộm được** bằng thuốc nhuộm như giáp da (lớp xám nhân màu + lớp overlay giữ màu).
- Đơn vị cầm kiếm/lao thì có **khiên**. Người dùng đã nhắc "quên khiên" một lần, hãy chủ động kiểm tra.
- **Trau chuốt hình ảnh** giáp và vũ khí (shading theo chất liệu, chi tiết nhỏ, 3 góc nhìn trên người).
- Người dùng nói tiếng Việt; trả lời tiếng Việt, ngắn gọn, nói rõ cái gì chưa test.
- Đã hỏi và xác nhận thông tin game bằng tìm kiếm web khi nghi ngờ (ví dụ Mounted Crossbowman thuộc DLC *The Viking Sagas*, ra 22/9/2026).

## 3. Đã làm xong (xem ảnh trong thư mục `previews/`)
| Công trình | Đời | Bộ | Vũ khí / khiên | Màu mặc định |
|---|---|---|---|---|
| Barracks | Dark Age | `militia` | Militia Spiked Club (chuỳ gai, không phải kiếm) + Militia Shield | #3D63B8 |
| Barracks | Feudal Age | `man_at_arms` | Man-at-Arms Sword + Man-at-Arms Shield | #B83D3D |
| Barracks | Feudal Age | `spearman` | Spearman Spear | #3DA04A |
| Barracks | Castle Age | `long_swordsman` | Longsword + Long Swordsman Shield | #E08A2E |
| Barracks | Castle Age | `pikeman` | Pike | #1F8F7A |
| Archery Range | Feudal Age | `archer` | Archer Bow | #D6B83A |
| Archery Range | Feudal Age | `skirmisher` | Skirmisher Javelin + Skirmisher Buckler | #3AB8C4 |
| Stable | Feudal Age | `scout_cavalry` | Scout Cavalry Lance | #8B4DB8 |
| Archery Range | Castle Age | `crossbowman` | Crossbow | #8FA82E |
| Archery Range | Castle Age | `elite_skirmisher` | Elite Javelin + Elite Skirmisher Shield | #C24E9A |
| Archery Range | Castle Age | `cavalry_archer` | Composite Bow | #A8472E |
| Archery Range | Castle Age (Viking Sagas) | `mounted_crossbowman` | Cranequin Crossbow | #2F72C8 |
| Stable | Castle Age | `knight` | Knight Lance + Knight Sword, Knight Shield | #4B3F9A |
| Stable | Castle Age | `camel_rider` | Camel Scimitar (kiếm cong, không phải giáo) + Camel Rider Targe | #D9A441 |
| Stable | Castle Age | `steppe_lancer` | Steppe Lance | #8B2F3C |
| Barracks | Imperial Age | `two_handed_swordsman` | Two-Handed Sword (không khiên) | #C8531F |
| Barracks | Imperial Age | `champion` | Champion Greatsword (không khiên) | #8E2A6B |
| Barracks | Imperial Age | `halberdier` | Halberd (không khiên) | #137A68 |
| Archery Range | Imperial Age | `arbalester` | Arbalest (nâng từ Crossbowman) | #5E8A2B |
| Archery Range | Imperial Age | `heavy_cavalry_archer` | Heavy Composite Bow (nâng từ Cavalry Archer) | #7E2A1C |
| Archery Range | Imperial Age | `hand_cannoneer` | Hand Cannon (cần thuốc súng, `HandCannonItem`) | #4A5568 |
| Stable | Imperial Age | `paladin` | Paladin Lance + Paladin Sword + Paladin Shield | #1F3A8A |
| Stable | Imperial Age | `hussar` | Hussar Sword (kiếm thẳng) | #2F9E8F |
| Stable | Imperial Age | `heavy_camel_rider` | Heavy Camel Scimitar + Heavy Camel Rider Targe | #B5651D |
| Stable | Imperial Age | `elite_steppe_lancer` | Elite Steppe Lance | #B0283A |

Tổng cộng 136 item (vũ khí, khiên, 4 món giáp mỗi bộ). Có cơ chế khắc chế trong `event/CombatEvents.java`
(giáo/pike/lạc đà khắc kỵ binh, thương/kiếm khi cưỡi ngựa mạnh hơn, cung/nỏ có hệ số sát thương).

## 4. Việc tiếp theo
Barracks và Archery Range đã xong đủ 4 đời (ảnh `previews/preview_imperial.png`, `preview_archery.png`).
- Đơn vị Imperial hai tay (Two-Handed, Champion, Halberdier) cố ý **không có khiên** (đúng AoE2); Hand Cannoneer không khiên.
- Militia dùng **chuỳ gai (spiked club)** chứ không phải kiếm (item `militia_mace`, vẫn là `SwordItem` trong Java); từ Man-at-Arms trở lên mới là kiếm.
- Tên đúng là **Heavy Cavalry Archer** (không có "Elite Cavalry Archer" như bản HANDOFF cũ ghi nhầm).
- Hand Cannon: bắn bằng chuột phải, mỗi phát tiêu 1 thuốc súng, cooldown 50 tick, đạn là mũi tên không nhặt lại. Chưa test trong game.
- **Toàn bộ sprite vũ khí đã vẽ lại theo phong cách Spartan Weaponry** (`tools/weapon_art.py`, ảnh `previews/weapons_v5.png`).
  Người dùng gửi ảnh chụp Spartan Weaponry làm mẫu: cán giáo/pike/halberd chỉ **1 pixel**, lưỡi kiếm ~2 pixel, chắn tay mỏng, đầu giáo nhỏ,
  màu **trầm** (xám sắt đục, nâu sẫm, dây quấn nâu đỏ, vàng xỉn), ít điểm trắng chói, viền tối theo màu chất liệu. Giữ đúng tinh thần đó khi vẽ vũ khí mới.
  Khiên và giáp chưa nâng cấp theo kiểu này.

Stable đời Imperial đã xong (ảnh `previews/preview_stable_imperial.png`). Hussar dùng thương (giả định theo Scout Cavalry, chưa xác minh game có sabre hay không).
Chưa làm ở Stable: **Cavalier** (nguồn tra cứu mâu thuẫn: có nơi ghi Castle, có nơi ghi Imperial), **Light Cavalry** (Castle), Battle Elephant / Elite Battle Elephant (voi, regional).
Các mục tiếp theo đề xuất: bù Cavalier + Light Cavalry, giáp ngựa, tu viện (Monastery), lâu đài (Castle: unique unit), Siege Workshop...

## 5. Chưa làm / hạn chế đã biết
- **Code chưa từng được build hay chạy thử** (môi trường tạo ra nó không có mạng/Forge). Khi build, đọc kỹ lỗi.
  Những chỗ dễ lỗi nhất: `UnitCrossbowItem`, `TintedShieldItem` (nhuộm khiên), `ClientModEvents` (property của cung/nỏ, màu item),
  `SpearItem` (dùng `ForgeMod.ENTITY_REACH`), cauldron rửa màu (`CauldronInteraction.WATER` trong `Aoe2Mod`).
- Thiếu **Gradle wrapper** (`gradlew`): chép từ Forge MDK 1.20.1 hoặc chạy `gradle wrapper`.
- Khiên cầm tay là model 2D (generated), chưa phải khiên 3D như vanilla.
- Lao đang bay dùng hình mũi tên vanilla (chưa có model/texture riêng).
- Chưa làm giáp ngựa, chưa làm Battle Elephant / Xolotl Warrior, chưa có kỹ thuật (Cranequins...).
- Texture sinh bằng code (Pillow), có thể thay bằng bản vẽ tay: ghi đè file cùng tên trong `src/main/resources/assets/aoe2/textures/`.
- Chỉ số, công thức chế tạo là số tạm của mình.

## 6. Cấu trúc và quy trình làm việc
```
build.gradle, gradle.properties, settings.gradle      # ForgeGradle 6, Forge 1.20.1-47.3.0
src/main/java/com/aoe2mod/
  Aoe2Mod.java                  # entry, đăng ký, rửa màu cauldron
  item/   ModTiers, ModArmorMaterials, TintedArmorItem, TintedShieldItem, SpearItem,
          ArcherBowItem, UnitCrossbowItem, JavelinItem, RangedBoost
  entity/ ThrownJavelin
  registry/ ModItems (thứ tự đăng ký = thứ tự trong creative tab), ModEntities, ModCreativeTabs
  event/  CombatEvents          # cơ chế khắc chế
  client/ ClientModEvents       # property cung/nỏ, màu nhuộm item, renderer lao
src/main/resources/             # TẤT CẢ là file sinh ra bởi tools/ (không sửa tay, sẽ bị ghi đè)
tools/
  aoe2_sets.py   # NGUỒN DỮ LIỆU: bộ đồ, tên (en/vi), kiểu dáng, màu, khiên, vũ khí phụ
  gen_data.py    # sinh model item, lang en_us/vi_vn, công thức chế tạo
  weapon_art.py  # vẽ sprite vũ khí 16x16 (kiếm, giáo, thương, rìu, cung, nỏ, súng)
  gen_textures.py# sinh icon giáp/khiên + giáp mặc trên người + ảnh preview
previews/        # ảnh xem trước các lần làm trước
```
**Thêm một đơn vị mới:**
1. Thêm `dict(...)` vào `SETS` trong `tools/aoe2_sets.py` (và `SHIELDS`/`SECOND_WEAPONS` nếu có). Chọn `helmet`/`chest`/`legs`/`boots` từ kiểu có sẵn
   hoặc viết kiểu mới trong `gen_textures.py` (hàm `helmet_icon`, `chest_icon`, `legs_icon`, `boots_icon` + bản mặc trên người `armor_*`).
2. Vũ khí mới: thêm hàm `make_*` trong `tools/weapon_art.py` (có sẵn các bộ phận `blade`, `guard`, `grip`, `shaft`, `head`, `band`, `disc`) và đăng ký vào dict `BUILDERS`; cung/nỏ là `make_bow`/`make_crossbow` có tham số `variant`.
3. Thêm công thức nâng cấp vào `gen_recipes()` của `gen_data.py` (script tự kiểm tra trùng công thức).
4. Chạy: `python3 tools/gen_data.py && python3 tools/gen_textures.py`
5. Java: thêm hằng vào `ModTiers`/`ModArmorMaterials`, đăng ký trong `ModItems` (dùng `registerArmorSet`/`registerShield`), cập nhật `CombatEvents` nếu có bonus.
6. Xem preview: `python3 tools/gen_textures.py --preview x.png` (hoặc `--preview-stable`, `--preview-stable-imperial`, `--preview-imperial`, `--preview-archery`, `--preview-weapons`) rồi gửi cho người dùng.
7. Kiểm tra: mọi item có lang + công thức + texture (xem đoạn kiểm tra ở cuối mỗi lượt trước đó: so khớp `ModItems.java` với resources).

Yêu cầu: `pip install pillow`. Build mod: cần JDK 17 + Gradle (`./gradlew build`).

## 7. Quy ước kỹ thuật quan trọng
- Item giáp/khiên dùng `layer0` (xám, được nhân màu) + `layer1` (`*_overlay`, giữ màu). Giáp mặc trên người cần đủ 4 file:
  `<name>_layer_1.png`, `_layer_1_overlay.png`, `_layer_2.png`, `_layer_2_overlay.png` (thiếu overlay sẽ ra texture tím).
- Tên vật liệu giáp là `aoe2:<name>` nên Forge tìm texture ở `textures/models/armor/<name>_layer_*.png`.
- Chỉ dùng `{a,b}` brace expansion khi chắc chắn shell là bash (shell mặc định là sh, từng gây lỗi tạo thư mục).
- Icon vũ khí vẽ dọc đường chéo `x+y=15`, mũi hướng lên-phải (hàm `Sprite.d(x, k, màu)`).


## Đơn vị lính (bước 1, kiểu Recruits) — CHƯA BIÊN DỊCH/CHẠY THỬ
- `unit/UnitType.java` (enum, thêm lính mới = thêm 1 dòng + 1 dòng trong `UNITS` của `tools/aoe2_sets.py`): đủ 25 lính (UnitType.java được SINH từ UNITS trong tools/aoe2_sets.py bằng tools/gen_units.py — đừng sửa tay).
- `entity/AoeUnitEntity.java` + `entity/goal/*`: tự thuộc về người chơi gần nhất khi spawn (mọi cách), chuột phải tay không đổi lệnh follow/hold/wander, KHÔNG tự hồi máu (sẽ dùng Monk sau), lính bắn xa (cung, nỏ, lao, pháo) bắn không tốn đạn; 15 loại kỵ binh spawn là có ngựa (MOUNTS trong aoe2_sets.py; ngựa thuần, có yên, giáp ngựa theo đơn vị; lạc đà tạm dùng ngựa) (sát thương nhân theo cung qua CombatEvents).
- Trứng spawn + Thẻ Triệu Hồi (tiêu hao, craft: giấy + vũ khí + gold nugget → 2 thẻ). `tools/gen_units.py` sinh skin, thẻ, lang, công thức.
- Việc sau: block/công trình tuyển lính (user dặn để sau cùng), monk (hồi máu), ngựa cho kỵ binh.

## LƯU Ý: mod chỉ phát hành TIẾNG ANH (user yêu cầu). Chạy `python3 tools/build_all.py`; bản Việt nằm ở tools/lang_vi/ (không đóng vào mod).

## Chọn nền văn minh (bước 2) — CHƯA BIÊN DỊCH/CHẠY THỬ
- Dữ liệu: `tools/aoe2_civs.py` (4 civ mẫu: britons, mongols, franks, byzantines). Thứ tự sinh file: `gen_data.py` → `gen_units.py` → `gen_civs.py` (gen_data ghi đè lang, hai cái sau thêm vào).
- `civ/Civ.java` SINH TỰ ĐỘNG. `civ/CivData.java` lưu civ trong persistent data của người chơi, áp bonus người chơi (max_health/armor/movement_speed), phát bộ vật phẩm khởi đầu MỘT lần.
- Lính: bonus theo tag của `UnitType` (hp/dmg/speed/armor/tầm bắn/tốc độ bắn), lấy civ của chủ lúc lính được gán chủ (lính cũ không tự đổi khi người chơi đổi civ).
- GUI `client/CivSelectScreen`, phím K (`CivKeys`), lệnh `/civ`, `/civ set <civ>`, `/civ reset <người>` (OP). Tự mở khi vào thế giới lần đầu. Gói tin trong `network/ModNetwork`.
- Bonus người chơi là PLACEHOLDER tự đặt; bonus kinh tế (nông dân, thợ săn, giá) để sau cùng hệ thống kinh tế. Danh sách civ dài hơn 7 cần thêm cuộn trong GUI.

## Bước 3 — Unique units theo civ (đang làm từng civ một)
- Britons: Longbowman (Castle) + Elite Longbowman (Imperial): `longbowman_bow` / `elite_longbowman_bow` (kind `bow_long`, `bow_long_elite`, sprite trong `make_bow`), mũ `robin` / `robin_elite` (mũ sắt + vành nhỏ / mũ sống mũi + trùm xích), áo choàng xanh dương có sư tử (emblem `lion`/`lion_gold`), tay áo trắng, nhuộm được; cũng là 2 lính mới (style LONGBOW, tầm 24, tag foot_archer nên được bonus +4 tầm của Britons).
- Còn lại: Mongols (Mangudai/Elite, Steppe Lancer đã có), Franks (Throwing Axeman/Elite), Byzantines (Cataphract/Elite). Regional unit của từng civ chưa xác minh, cần nguồn đáng tin.
- Franks: Throwing Axeman (Castle) + Elite Throwing Axeman (Imperial): `throwing_axeman_axe` / `elite_throwing_axeman_axe` (JavelinItem, ném và nhặt lại được; sprite `axe_throw`, `axe_throw_elite`), mũ `frank` / `frank_elite`, áo tabard trắng + tay áo xanh / áo xích (body `mail`), nhuộm được. Lính style AXE (tầm 9, ném rìu). Preview: `gen_textures.py --preview-franks <png>`.
- Byzantines: Cataphract (Castle) + Elite Cataphract (Imperial): kiếm (`sword_cata`, `sword_cata_elite`) + khiên tròn (`targe`/`targe_heavy`), mũ `cata`/`cata_elite` (chùm lông xanh, mạng che mặt xích), giáp vảy thép/brigandine, xanh nhuộm được; ×1.3 / ×1.4 sát thương khi cưỡi ngựa. Preview: `--preview-byzantines`. Lính hiện đi bộ, chưa có ngựa. Còn lại: Mongols (Mangudai/Elite).
- Mongols: Mangudai (Castle) + Elite Mangudai (Imperial): cung `bow_mangudai`/`bow_mangudai_elite` (kéo dây có 4 khung), mũ vàng `mangudai`/`mangudai_elite` + chùm lông/nhọn nhuộm được, áo dài trắng + vai da / giáp da đinh tán; lính style BOW, tag cavalry_archer nên được Mongols +25% tốc độ bắn. Preview `--preview-mongols`. => ĐỦ 4 civ mẫu có unique unit. Regional unit của từng civ chưa làm (cần nguồn xác minh).
- Light Cavalry (Stable, Castle) + Cavalier (Stable, Imperial): kiếm + khiên (buckler / kite), mũ `light_cav` / `sallet`; spawn có ngựa; preview `--preview-stable2`. Light Cavalry thuộc tag light_cavalry (Mongols +30% máu).
- Ngựa (AoeUnitEntity.spawnMount): sinh ngựa ở tick đầu, `startRiding`. Dựa vào việc Mob.getNavigation() trả navigation của vật cưỡi để goal điều khiển ngựa — CHƯA KIỂM CHỨNG, có thể ngựa tự đi lung tung/đứng yên; nếu vậy cần tự lái ngựa trong customServerAiStep. Chưa làm: Camel thật cho Camel Rider, ngựa chết thì lính không cưỡi lại.

## Kinh tế (bắt đầu) — CHƯA BIÊN DỊCH/CHẠY THỬ
- Bước 1 (xong): số dư 4 tài nguyên FOOD/WOOD/GOLD/STONE theo người chơi (`economy/ResourceData`, lưu persistent data, giữ khi chết), HUD góc trên trái (`client/ResourceHud`, icon `textures/gui/resource_*.png` sinh bởi `tools/gen_economy.py`), đồng bộ gói `SyncResources`, lệnh `/resources`, `/resources get <p>`, `/resources add|set <p> <loại> <số>` (OP). Người chơi tự thu hoạch (không tính ở creative): bảng tỉ lệ trong `economy/GatherRates.java` (log +5 gỗ, vàng +10, đá +2, đồng +6 đá, cây trồng chín +8 thức ăn, giết gia súc +8..25 thức ăn). Vật phẩm rơi vẫn giữ nguyên.
- Quyết định của user: villager thu thập cả hai kiểu (người chơi + villager mod), tài nguyên dùng để tuyển lính/tuyển villager/xây công trình + lên Age.
- Bước tiếp: (2) Villager entity (đi chặt/hái/đào, mang về nộp), (3) tuyển lính + villager tốn tài nguyên (giá AoE2), (4) công trình + lên Age, rồi bonus kinh tế của civ.
- Bước 2 (xong, chưa test): Villager (`entity/VillagerUnit`, `entity/goal/VillagerGatherGoal`, renderer `client/VillagerRenderer`, skin sinh bởi gen_economy). Chuột phải tay không: nhận chủ + đổi nghề (Idle → Lumberjack → Farmer → Gold Miner → Stone Miner). Khối `lumber_area`/`farm_area`/`gold_area`/`stone_area`/`drop_off` (`block/OwnedBlock` + `OwnedBlockEntity`, đăng ký trong `economy/AreaRegistry`): villager tìm Work Area cùng nghề của chủ (≤64 block), thu hoạch block khớp `GatherRates` trong bán kính 10, mang tối đa 30, rồi nộp ở Drop-off gần nhất (≤128) → cộng thẳng vào số dư của chủ (chủ phải online). Chưa có: giá tuyển villager/lính, bãi tài nguyên cạn dần, worldgen không hang (user chọn: datapack trong mod tắt hang + quặng, thêm bãi mặt đất; bãi cạn dần và hồi chậm), Town Center thật (Drop-off Post là tạm).

## Kinh tế bước 3a: bãi tài nguyên (chưa có động vật, chưa có worldgen)
- `economy/DepositKind` (gold 800/10 mỗi lần/hồi 1 đv mỗi 60 tick; stone 350/8/40; berries 200/5/100; fish 300/8/80), `block/DepositBlock` + `DepositBlockEntity` (trữ lượng, cạn -> `depleted=true`, hồi chậm).
- Người chơi đào bãi: không phá khối, chỉ lấy dần (ResourceEvents). Villager dùng `GatherRates.harvest`.
- Sinh asset: `tools/gen_economy.py::make_deposits`. Chưa biên dịch Java.
- Kế tiếp: lợn rừng / huơu / voi (thịt), datapack tắt hang + rải bãi trên mặt đất, VillagerGatherGoal cho nghề hunter/fisher.

## Worldgen datapack (tools/gen_worldgen.py, bước 3b)
- Tắt hang: 3 configured_carver (probability 0) + `minecraft:worldgen/noise_settings/overworld.json` ghi đè (final_density bỏ cheese/spaghetti/noodle cave; nguồn vanilla ở `tools/vanilla_src`). Chỉ có tác dụng với thế giới MỚI.
- Rải bãi bằng Forge biome modifier (`forge:add_features`, step vegetal_decoration): gold_field_rich (đồi/núi/badlands, 1/14 chunk), gold_field_rare (1/90), stone_field (1/9), berry_field (rừng/taiga/đồng bằng/savanna), fish_field (sông/đại dương/đầm lầy).
- `remove_gold_ore` bỏ quặng vàng overworld. Sắt/than/đồng... vẫn còn dưới đất (đào xuống, vì không có hang).
- CHƯA kiểm chứng trong game: tag `forge:is_overworld`, noise_settings override, mật độ bãi.

- Config `aoe2-common.toml`: disableVanillaMonsters (event/SpawnEvents.java, MobSpawnEvent.FinalizeSpawn; chưa kiểm chứng API). Thiết kế công trình: block đặt -> công trường + khung xanh/đỏ, chỉ dựng khi vùng trống (xem hội thoại).

## Thú săn (bước 3c) - tools/gen_game.py
- `entity/GameKind` (BOAR/DEER/ELEPHANT: máu, sát thương, food khi hạ), `entity/WildGameEntity` (lợn rừng + voi phản công, huơu bỏ chạy), `client/GameRenderer`, `client/GameModels` (SINH TỰ ĐỘNG), texture `textures/entity/{wild_boar,deer,wild_elephant}.png`, loot table, spawn egg, biome modifier `spawn_*` (tag biome trong gen_game: boar rừng/taiga/jungle/swamp, deer rừng/đồng bằng, elephant savanna/jungle).
- Người chơi hạ được: boar +55 Food, deer +25, elephant +130 (GatherRates.forKill). Model elephant dùng lại được cho Battle Elephant sau này (chia sẻ GameModels.createElephant).
- Preview 3D: `python3 tools/gen_game.py --preview out.png`.
- CHƯA có: Villager đi săn / đánh cá (cần nghề Hunter/Fisher), âm thanh riêng, âm thanh dùng tạm của pig/sheep/ravager. Java chưa biên dịch; QuadrupedModel constructor và SpawnPlacementRegisterEvent chưa kiểm chứng.
- Sửa: villager_spawn_egg trước đó thiếu item model, đã sinh thêm.

## Hunter / Fisher + gia súc (bước 3d)
- Profession thêm HUNTER (Hunting Area `hunt_area`, tay cầm cung) và FISHER (Fishing Area `fish_area`, cần câu); đổi nghề bằng chuột phải tay không (vòng IDLE→...→HUNTER→FISHER).
- Thợ săn (`VillagerGatherGoal.hunt`): tìm thú trong 16 block quanh Hunting Area: thú hoang (boar/deer/elephant) và cừu/lợn của chủ hoặc vô chủ; đánh 5 sát thương/14 tick, hạ xong cộng Food (GatherRates.forKill) vào túi rồi đem về Drop-off. Máu <9 thì bỏ chạy; không săn voi nếu máu <14.
- Ngư dân: chỉ lấy bãi cá (DepositKind.FISH), đứng bờ (tầm 4 block, nước bị chặn path); bãi quá xa bờ bị bỏ qua 30 giây. Farmer không lấy bãi cá nữa.
- Chuyển phe cừu/lợn (`event/LivestockEvents`): mỗi 2 giây, ai (lính/dân làng/người chơi) gần nhất trong 6 block thì thành chủ (NBT `Aoe2Owner`); hạt happy_villager khi đổi chủ. Gà giữ nguyên.
- Chưa kiểm chứng: Java chưa biên dịch; path ra bờ cho ngư dân; hunter vs voi.

## Camp thật (bước 4a) - hệ thống công trình đặt một lần
- Item bản vẽ `lumber_camp`, `mining_camp`, `mill` (tools/gen_buildings.py sinh `building/Building.java`, `data/aoe2/buildings/*.json`, icon, công thức). Dùng lên mặt đất (mặt trên block) -> trừ 100 Wood, đặt **Construction Site**; bản vẽ không mất. Mặt trước tự xoay về phía người chơi.
- `building/BuildingPlacement` (hình học + kiểm tra: nước, địa hình dốc >3, vướng block, độ cao; lấp đất nền), `BuildingTemplate` (đọc JSON), `block/ConstructionSiteBlock(+Entity)`: mỗi 10 tick kiểm tra; người chơi trong nền thì chờ (cảnh báo), mob/lính bị đẩy ra sau 3 giây; trống thì dựng 1 lớp/50 tick; chờ >5 phút thì hủy hoàn tài nguyên; phá khối công trường = hủy + dọn + hoàn.
- Lõi: `lumber_camp_core`, `mining_camp_core`, `mill_core` (AreaKind không placeable, không item). `AreaKind.accepts(ResourceType)`; `AreaRegistry.nearestDrop`: dân làng nộp đúng loại (Lumber Camp = Wood, Mining Camp = Gold+Stone, Mill = Food; Drop-off Post nhận tất cả).
- Client: `client/BuildPreview` vẽ khung nền xanh/đỏ + ô vàng mặt trước khi cầm bản vẽ.
- Chưa có: sập khi phá lõi (chỉ mất chức năng nộp), hoàn tài nguyên khi chủ offline, Town Center/Dock/Barracks..., dân làng tự xây (hiện chỉ chờ mob ra), xoay bằng phím. Java chưa biên dịch; BlockStateParser/renderLineBox/RenderLevelStageEvent chưa kiểm chứng.
- (Trau chuốt) Camp giờ 7x7 (Lumber/Mining cao 7-8, Mill cao 9): mái dốc bằng stairs (facing = phía cao), nền đường đất `y=-1` (template cho phép lớp y=-1, dựng cùng lớp 0, hủy thì trả dirt), gò đá + quặng + hầm ray ở Mining Camp, cối xay có cánh quạt. Preview 3D: `python3 tools/gen_buildings.py --preview out.png` (tools/block_render.py, xấp xỉ hình dạng).

- Lumber Camp tái thiết kế 9x9x7 theo mẫu AoE2: cổng + cờ xanh, hàng rào, giàn cẩu, cưa treo, stonecutter, giá gỗ, đống gỗ, thùng/rương/vạc. Hết 128 khối y=-1 nền.


## Quy luật hiển thị: dòng thay thế ghi đè đúng ô (v425)
Khi một civ có dòng/đơn vị THAY cho dòng chính phổ thông (Raider thay Militia, Norse Bowman thay Archer, Mounted Crossbowman thay Cavalry Archer, Catapult Galleon thay Cannon Galleon, Highlander thay Champion...), mọi ảnh tổng hợp / bảng hiển thị phải đặt đơn vị thay thế ĐÚNG Ô của dòng gốc (kèm nhãn "replaces ..."), không để ô gốc bị gạch X kèm một ô mới ở chỗ khác. Bảng cặp nằm ở `tools/aoe2_civs.py: REPLACES`; thêm cặp mới ở đó khi thêm civ. Đơn vị có "chủ chính" nhưng civ khác cũng có (Varangian Guard: Byzantines + Vikings) khai báo ở `SHARED_UPGRADES`.


## Việc chờ (ghi v433)
- Người dùng sẽ xin sau: prompt Gemini vẽ icon, vũ khí, khiên, giáp cho Scara (Franks) và icon Camara (Goths). Hiện dùng art tự sinh.
- Scara: Franks, Stable, Imperial, đứng riêng, tối đa 6 (TrainRecipe.maxAlive, check ở OwnedBlockEntity.enqueue; chỉ đếm hàng đợi của toà đang xếp + đơn vị sống). Camara: Goths, Dock, ship_camara. Dromon rẻ 10% cho Goths (MilTech.cost).

## Quy tắc prompt (user yêu cầu)
- Mọi prompt Gemini phải TỰ ĐỦ: mỗi code block chứa luôn khối phong cách chung (multi-view 2x2 FRONT/SIDE/BACK/TOP-DOWN, nền magenta #FF00FF, không bóng/nước/watermark, buồm trơn để nhuộm màu đội), để user copy một lần là xong. Không tách "khối chung" ra riêng.

## Mod vũ khí riêng (weapons-mod, mod id `aoe2weapons`)
- Thư mục `weapons-mod/` là mod độc lập chỉ có **vũ khí AoE2** (kiếm, giáo, cung, nỏ, lao, rìu ném, súng cầm tay), KHÔNG có khiên / giáp / lính / công trình.
- Nó **tự sinh** từ mod chính bằng `python3 tools/sync_weapons_mod.py` (đừng sửa tay `weapons-mod/`; phần viết tay nằm ở `tools/weapons_template/`).
- **QUY TẮC: mỗi lần thêm / sửa / xóa vũ khí trong `ModItems`, `ModTiers`, `SpearItem`, model, texture, lang, recipes hoặc số khắc chế ở `CombatEvents` thì chạy lại script và commit cả `weapons-mod/`.** CI có bước `--check` sẽ báo đỏ nếu quên.
- Món được coi là vũ khí nếu tạo bằng `SwordItem / SpearItem / ArcherBowItem / UnitCrossbowItem / HandCannonItem / JavelinItem` (hoặc nằm trong `EXTRA_WEAPONS` của script). Cơ chế mới gắn với vũ khí (ngoài bảng khắc chế đơn giản) phải thêm vào `tools/weapons_template/event/WeaponCombat.java`.
- Chạy thử: `cd weapons-mod && ../gradlew runClient`. Jar: `cd weapons-mod && ../gradlew build` (file ở `weapons-mod/build/libs/`).
