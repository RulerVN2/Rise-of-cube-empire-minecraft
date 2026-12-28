# Testing cheatsheet (Minecraft 1.20.1, Forge 47.3.0, Java 17)

## 1. Build / run
The project has **no Gradle wrapper** (no `gradlew`, no `gradle/` folder). Copy these from the official
Forge 1.20.1 MDK (https://files.minecraftforge.net, 1.20.1 -> 47.3.0 -> MDK) into the project root:
`gradlew`, `gradlew.bat`, `gradle/wrapper/*`. Keep our `build.gradle`, `gradle.properties`, `settings.gradle`.

```
./gradlew genIntellijRuns        # or genEclipseRuns, once
./gradlew runClient              # start the game with the mod
./gradlew runServer              # optional dedicated server
./gradlew build                  # jar goes to build/libs/aoe2-0.1.0.jar
./gradlew compileJava            # compile only, fastest way to see Java errors
```
Regenerating resources after editing anything in `tools/` (needs Python 3 + Pillow):
```
python3 tools/build_all.py
```

## 2. Test world setup (in game)
```
/gamemode creative
/time set day
/weather clear
/difficulty normal
/gamerule doMobSpawning false      # fewer surprises; use /summon for enemies
/gamerule mobGriefing false
```
Open the creative tab "Age of Empires II" for items, spawn eggs and summon cards.

## 3. Civilization menu
```
/civ                       open the menu (also key K)
/civ set britons           also: mongols, franks, byzantines
/civ reset <player>        OP only, reopens the menu for that player
```
The menu opens by itself the first time a player joins a world without a civ.
Check bonuses: `/attribute @s minecraft:generic.max_health get`, `/attribute @s minecraft:generic.armor get`,
`/attribute @s minecraft:generic.movement_speed get`.

## 4. Spawn units
Spawn eggs and summon cards are in the creative tab. A unit belongs to the nearest player.
```
/summon aoe2:militia
/summon aoe2:archer ~ ~ ~
/summon aoe2:knight ~2 ~ ~           # spawns with a horse
/execute as @p at @s run summon aoe2:mangudai ~3 ~ ~
```
All unit ids: militia, man_at_arms, spearman, long_swordsman, pikeman, archer, longbowman, elite_longbowman, throwing_axeman, elite_throwing_axeman, cataphract, elite_cataphract, mangudai, elite_mangudai, skirmisher, scout_cavalry, pillager, elite_skirmisher, cavalry_archer, mounted_crossbowman, knight, camel_rider, steppe_lancer, two_handed_swordsman, champion, halberdier, arbalester, heavy_cavalry_archer, rocket_soldier, paladin, hussar, heavy_camel_rider, elite_steppe_lancer
Mounted (spawn with a horse): cataphract, elite_cataphract, mangudai, elite_mangudai, scout_cavalry, cavalry_archer, mounted_crossbowman, knight, camel_rider, steppe_lancer, heavy_cavalry_archer, paladin, hussar, heavy_camel_rider, elite_steppe_lancer

Spawn many at once:
```
/execute as @p at @s run summon aoe2:champion ~3 ~ ~
/execute as @p at @s run summon aoe2:champion ~3 ~ ~2
/execute as @p at @s run summon aoe2:champion ~3 ~ ~-2
```
Give summon cards / eggs: `/give @s aoe2:knight_summon_card 16`, `/give @s aoe2:knight_spawn_egg`.

## 5. Controlling units
- Right-click a unit with an empty hand: cycles Follow -> Hold position -> Free roam (action bar message).
- Unowned unit: first player to right-click becomes its owner.
- Units fight hostile mobs and whoever hurts or is hurt by the owner. They do not heal by themselves.

Test enemies:
```
/summon minecraft:zombie ~5 ~ ~
/summon minecraft:skeleton ~8 ~ ~
/summon minecraft:pillager ~10 ~ ~
/summon minecraft:zombie ~5 ~ ~ {IsBaby:1b}
```
Inspect a unit: `/data get entity @e[type=aoe2:knight,limit=1,sort=nearest]`
(shows `Owner`, `Command`, `Civ`, `MountDone`, `Health`).

Heal / reset:
```
/effect give @e[type=aoe2:knight,distance=..10] minecraft:instant_health 1 10
/kill @e[type=aoe2:militia]
/kill @e[type=minecraft:horse,nbt={Tame:1b}]
```
Remove everything near you (units, horses, items): `/kill @e[type=!minecraft:player,distance=..40]`

## 6. Items / combat checks
```
/give @s aoe2:longbowman_bow
/give @s aoe2:throwing_axeman_axe 16
/give @s aoe2:camel_rider_scimitar
/give @s aoe2:cataphract_sword
/give @s aoe2:rocket_soldier_cannon
/give @s minecraft:gunpowder 32
/give @s minecraft:arrow 64
```
Dye armor: put a piece and a dye in the crafting grid. Wash colour: right-click a water cauldron.
Dyed colour test: `/give @s aoe2:knight_chestplate{display:{color:16711680}}`

## 7. What to look for (known risks, never compiled or run)
1. Compile errors: run `./gradlew compileJava` first and send me the output.
2. Mounted units: does the horse follow the owner and chase enemies, or stand still / wander?
3. Archers: do they shoot, keep distance, avoid wasting arrows (no arrow is consumed)?
4. Throwing axeman / skirmisher: thrown projectiles use the vanilla arrow model for now.
5. Civ GUI: layout fits, buttons work, bonus text wraps, key K opens it.
6. Armor textures on the player and on units (two layers + dye overlay).
7. Log: `run/logs/latest.log` and `run/crash-reports/`. Attach them when something breaks.

## 8. Economy / Villager
```
/give @s aoe2:villager_spawn_egg
/give @s aoe2:lumber_area
/give @s aoe2:farm_area
/give @s aoe2:gold_area
/give @s aoe2:stone_area
/give @s aoe2:drop_off
/summon aoe2:villager
/resources
/resources add @s food 500
/resources set @s wood 0
```
Setup: place a Work Area next to what the villager should gather (logs / mature crops / gold ore / stone), place a Drop-off Post within 128 blocks,
right-click the villager with an empty hand to claim it and cycle its profession. The owner must be online to receive deliveries.
Survival mode only counts for your own mining (creative does not). Collected totals show in the top-left HUD.

## Deposits
`/give @s aoe2:gold_deposit` (also stone_deposit, berry_bush, fish_shoal), place and mine: resources are added, block stays; when depleted the model changes and it refills slowly (1 unit per 40-100 ticks).

## Worldgen
Create a NEW world (old chunks keep their caves). Check: no caves/canyons, no underground gold ore, patches of gold/stone deposits on the surface (hills/mountains for gold), berry bushes in forests/plains, fish shoals in rivers/oceans. Locate: `/locate biome` won't help; fly around with creative. If the world fails to load, send latest.log (suspect noise_settings override).

## Disable vanilla monsters
Edit `config/aoe2-common.toml` -> `disableVanillaMonsters = true` (or world `serverconfig` copy is not used; it is a COMMON config). Natural/structure/spawner/patrol spawns of vanilla hostile mobs are cancelled; spawn eggs and `/summon` still work. Existing monsters stay until killed: `/kill @e[type=!player,type=!aoe2:villager,...]` or `/kill @e[type=minecraft:zombie]`.

## Wildlife
`/summon aoe2:wild_boar`, `/summon aoe2:deer`, `/summon aoe2:wild_elephant`. Spawn eggs in creative tab. Boar and elephant fight back; deer flees. Killing gives Food (55/25/130) and meat drops. Natural spawn: boar in forest/taiga/jungle/swamp, deer in forest/plains/taiga, elephant in savanna/jungle (weight 3).

## Hunter / Fisher / livestock
Craft or `/give @s aoe2:hunt_area` / `aoe2:fish_area` + `aoe2:drop_off`. Right-click a villager with an empty hand until the action bar says Hunter / Fisher. Place Hunting Area near sheep/pigs/`/summon aoe2:deer`; Fishing Area on a shore within ~18 blocks of a fish shoal. Livestock: stand within 6 blocks of a sheep/pig (green particles when it changes owner); another player/unit nearer takes it. Chickens unaffected.

## Camps (real buildings)
`/give @s aoe2:lumber_camp` (also mining_camp, mill), or craft. `/resources add @s wood 500` (or creative = free). Hold the item and look at the ground: a green/red outline appears (yellow cell = front). Right-click to start a Construction Site; stand outside, it builds one layer every ~2.5s. Cancel by breaking the site block (refund). Assign a villager (Lumberjack + `aoe2:lumber_area` near trees); it delivers to the nearest camp that accepts its resource. Mining Camp takes gold and stone, Mill takes food (farm, berries, hunting, fishing).

## Town Center (v51+)
`/give @s aoe2:town_center` (cost 275 wood + 100 stone, creative = free). Footprint 21x15x21 (front is where the red banners/stairs face), needs a clear box with no trees and flat ground (<=3 blocks of slope). Core sits in the hall; it accepts all resources and hosts farms. Same look for every civ for now.

## Unit commands (v51+)
- Shift + right-click an owned unit opens the order menu even while holding an item (summon-card units included).
- Starting kits were removed: civs no longer give summon cards on first choice.
- Archers hold their bow forward when idle (right arm raised); report if the bow looks wrong, tune `BOW_DISPLAY` in tools/gen_data.py and `AoeUnitModel.setupAnim`.

## Command mode (v54) - UNTESTED in game
Press **G** (rebindable). Cursor appears, game keeps running. Drag a box = select your soldiers; click = one; double-click = all of that type on screen; Ctrl+A = all; Shift = add/remove. Right-click ground = march there in a grid formation; right-click a monster/enemy unit = attack. Bottom buttons: Follow/Hold/Free, stances, Stop, Disband (2 clicks). WASD walks, arrow keys turn. G or Esc exits. If clicks land in the wrong place, the projection (`CommandView`, FOV from `ViewportEvent.ComputeFov`) needs tuning; send a screenshot.

## HD textures (v53)
tools/gen_hd.py upscales item/armor-layer/skin PNGs after the normal generators (build_all runs it last). Items 64x64, armor layers 128x64, skins 128x128. Preview: `python3 tools/gen_hd.py --preview out.png <dir-of-1x-textures>`.

## Hai cách chơi (v55) — CHƯA TEST TRONG GAME
Lệnh: `/aoe2 style` (xem), `/aoe2 style adventure|rts` (đổi, cần quyền OP/cheat). Áp dụng cho cả thế giới, lưu theo world, HUD góc trái hiện "Play style".
1. Mặc định Phiêu lưu: thẻ triệu hồi + trứng dùng bình thường; chuột phải lõi Town Center → thông báo "dùng thẻ/trứng".
2. `/aoe2 style rts`: dùng thẻ triệu hồi → bị chặn (creative vẫn dùng được). Chuột phải lõi Town Center (của mình) → mở bảng huấn luyện.
3. Bấm Villager/Militia/...: trừ tài nguyên ngay, vào hàng đợi (tối đa 10), thanh tiến độ chạy; xong → đơn vị xuất hiện ngoài trời gần Town Center, thuộc về bạn. Lính đứng yên (HOLD), dùng chế độ chỉ huy (G).
4. Bấm "x" ở hàng đợi → hủy, hoàn đủ tài nguyên; hủy món đầu thì tiến độ về 0.
5. Thoát game / chủ offline: hàng đợi tạm dừng, lưu qua save/load.
6. Người khác bấm chuột phải Town Center → "công trình của người khác".
Chưa có giới hạn dân số; tạm thời Town Center huấn luyện cả lính cơ bản (sau này chuyển sang Barracks/Archery Range/Stable).

## Map Arabia (v56) — CHƯA TEST TRONG GAME
Tạo world mới → nút "World Type" → chọn "AoE2: Arabia (Tiny, 2 players)" (256 block) hoặc "(Small, 4 players)" (384 block).
1. Tạo world: không crash, map sinh ra là đất vàng khô gần phẳng, biển ở ngoài biên, trời không mưa, không quái.
2. Vào world lần đầu: tự bật RTS (HUD "Play style: RTS"), world border = kích thước map, bạn đứng cạnh Town Center đã dựng sẵn (của bạn, màu theo civ), 3 dân làng, 200 mỗi loại tài nguyên. Chuột phải vào lõi Town Center → bảng huấn luyện.
3. Cạnh Town Center có: 6 bụi berry, 7 mỏ vàng, 5 mỏ đá, một cụm rừng. Giữa map có thêm rừng/mỏ rải đều và vài ao nhỏ.
4. Người thứ hai vào (LAN/server) → khu xuất phát đối diện. Người thứ năm trở đi: không có Town Center (có thông báo).
5. Hươu/heo rừng sinh ra ngoài đồng (tỉ lệ thấp).
6. Thoát rồi vào lại: không dựng lại Town Center, không cấp lại tài nguyên.
7. Ảnh xem trước bố cục: previews/arabia_tiny.png, arabia_small.png (tạo bằng tools/ArabiaPreview.java; độ cao trong ảnh là giả, cây/mỏ/khu xuất phát là đúng bố cục).
Rủi ro đã biết: bộ sinh viết từ trí nhớ API 1.20.1 nên có thể cần sửa vài chữ ký hàm khi compile; độ dốc/ao phụ thuộc noise thật; cây vanilla (oak/acacia) có thể bị cây khác che nếu quá sát.

## Barracks / Archery Range / Stable (v57) — CHƯA TEST TRONG GAME
Ba "bản vẽ" công trình mới (item `barracks`, `archery_range`, `stable`; creative tab hoặc craft shapeless: gạch đá/rơm + ván + kiếm sắt/cung/da). Giá 175 gỗ, dựng từng lớp như Town Center. Xem trước: previews/military_buildings.png.
1. Đặt từng công trình trên đất phẳng: Barracks cần hộp 15x13x19, Archery Range 19x17x15, Stable 15x11x11. Mẫu có chứa khối lạ (hình nộm bí, target, fletching table, calcite) - kiểm tra không có khối bị thiếu/lỗi hình.
2. Xây xong → lõi công trình (bục huấn luyện) xuất hiện: Barracks ở giữa sân, Archery Range trong sảnh, Stable trong chuồng.
3. RTS (`/aoe2 style rts`): chuột phải lõi → bảng huấn luyện. Barracks: Militia, Spearman. Archery Range: Archer, Skirmisher. Stable: Scout Cavalry. Town Center giờ chỉ huấn luyện Villager.
4. Đơn vị xuất hiện ngoài trời gần công trình (Barracks: trong sân, đi ra qua cổng). Kiểm tra không bị kẹt trên đầu tường.
5. Phiêu lưu: chuột phải lõi → thông báo dùng thẻ/trứng.
(Age và nâng cấp đơn vị: xem mục v58 bên dưới. Chưa có giới hạn dân số.)

## Age, nâng cấp lính, lệnh cheat (v58) — CHƯA TEST TRONG GAME
**Cheat** (cần "Allow Cheats" khi tạo world, hoặc quyền OP; gõ `/aoe2 cheat` rồi Tab để gợi ý):
- `/aoe2 cheat resources [số]` — thêm số (mặc định 1000) mỗi loại tài nguyên.
- `/aoe2 cheat age dark|feudal|castle|imperial` — đặt Age ngay.
- `/aoe2 cheat research <id|all>` — nghiên cứu xong ngay một nâng cấp (vd `man_at_arms`, `feudal_age`) hoặc tất cả.
- `/aoe2 cheat fast true|false` — huấn luyện / nghiên cứu / xây công trình nhanh gấp 20 lần.
- `/aoe2 cheat spawn <đơn vị> [số]` — tạo lính của bạn quanh chỗ đứng (đã áp dụng nâng cấp), đứng yên chờ lệnh.
- `/aoe2 cheat build <công trình>` — dựng NGAY công trình ở chỗ ngắm (đất phẳng, nhìn xuống mặt đất), thuộc về bạn.
- `/aoe2 cheat reset` — về Dark Age, xóa nâng cấp.

**Age** (HUD góc trái "Age: ..."; bảng Town Center có nút "Advance: ..."):
1. Feudal: 500 food, 130s; cần 2 LOẠI công trình Dark Age khác nhau (Lumber Camp, Mining Camp, Mill, Barracks). Castle: 800 food + 200 gold, 160s; cần Archery Range + Stable. Imperial: 1000 food + 800 gold, 190s; tạm dùng cùng điều kiện Castle (chưa có công trình Castle Age). Creative bỏ qua điều kiện công trình (không bỏ qua giá).
2. Nút bị xám khi chưa đủ điều kiện; rê chuột để xem lý do ("Requires Feudal Age", ...). Xong → thông báo "You reached the ...!", HUD đổi.
3. Chỉ RTS: Dark Age chỉ huấn luyện Villager, Militia; Archery Range và Stable chỉ xây được từ Feudal (thông báo nếu chưa đủ Age; creative bỏ qua). Spearman/Archer/Skirmisher/Scout: Feudal. Knight/Camel Rider/Cavalry Archer: Castle. Rocket Soldier: Imperial.

**Nâng cấp lính** (nút "Upgrade: ..." trong bảng Barracks/Archery Range/Stable, xếp chung hàng đợi với lính):
- Barracks: Militia→Man-at-Arms (Feudal)→Long Swordsman (Castle)→Two-Handed→Champion (Imperial); Spearman→Pikeman (Castle)→Halberdier (Imperial).
- Archery Range: Archer→Pillager (Castle)→Arbalester (Imperial); Skirmisher→Elite Skirmisher (Castle); Cavalry Archer→Heavy Cavalry Archer (Imperial).
- Stable: Scout→Light Cavalry (Castle)→Hussar (Imperial); Knight→Cavalier→Paladin (Imperial); Camel Rider→Heavy Camel Rider (Imperial).
1. Nghiên cứu xong: mọi lính cũ của bạn đang nạp trong world ĐỔI thành đời mới ngay (giữ vị trí, lệnh, thế đứng, % máu, tên; kỵ binh đổi ngựa). Lính mới huấn luyện ra là đời mới; nút huấn luyện hiện tên đời mới.
2. Lính ở chunk chưa nạp lúc nghiên cứu: được đổi khi chunk nạp lại (và thẻ/trứng triệu hồi của người đã có nâng cấp cũng ra đời mới).
3. Hủy mục trong hàng đợi (x) hoàn đủ tiền, kể cả nghiên cứu. Thanh tiến độ trong bảng tự cập nhật mỗi giây.
**Giá**: lên Age và Two-Handed đã tra; các giá nâng cấp khác nhớ theo AoE2 DE, CHƯA kiểm chứng — chỉnh ở `tech/Techs.java` (nâng cấp) và `economy/TrainRecipe.java` (lính). Rocket Soldier đặt ở Archery Range (chưa kiểm chứng).
Chưa có: Elite unique units, nâng cấp Blacksmith (giáp/vũ khí), điều kiện công trình Castle Age, giới hạn dân số.

## Camera RTS kiểu Reign of Nether (v59) — CHƯA TEST TRONG GAME
Ở thế giới RTS, vừa vào world là tự vào camera RTS (có thể thoát bằng Esc hoặc G, bấm G để vào lại). Nhân vật đứng yên, camera nhìn chéo từ trên cao xuống một điểm trên mặt đất.
1. WASD hoặc mũi tên = kéo camera; đưa chuột sát mép màn hình cũng kéo; Shift = nhanh gấp 2.5; Q/E = xoay camera; lăn chuột = zoom (8–64 block).
2. Camera đi xa nhân vật quá 40 block thì nhân vật tự được dời theo (server) để chunk quanh camera luôn nạp. Kiểm tra: kéo camera xa hết cỡ, không thấy khoảng trống/chunk chưa nạp; minimap theo kịp.
3. Kéo chuột trái = chọn lính (khung xanh), nhấp = chọn một, nhấp đúp = chọn cùng loại, Ctrl+A = chọn hết, chuột phải = đi tới / tấn công (như chế độ G cũ), thanh nút dưới = lệnh/thế.
4. Nhấp trái vào công trình của mình (tường, mái, sân...) khi không có lính dưới con trỏ → mở bảng huấn luyện/nghiên cứu. Đóng bảng thì quay lại camera RTS. Bảng của công trình người khác không mở.
5. Phiêu lưu (`/aoe2 style adventure`) thì G vẫn là chế độ chỉ huy cũ (góc nhìn thường).
6. Cảnh báo: camera dùng một thực thể giả gắn vào camera của Minecraft; nếu thấy màn hình đen/giật khi vào-ra, hoặc camera bị lún vào đất/cây, báo mình.
(Thanh dưới đáy, chuột phải dân làng, đặt công trình bằng chuột: xem mục v60.)

## Thanh giao diện dưới đáy, chuột phải dân làng, đặt công trình bằng chuột (v60) — CHƯA TEST TRONG GAME
Chỉ ở thế giới RTS (camera RTS). Thanh dưới đáy chừa góc phải cho minimap.
1. Thanh dưới: ô trái = số lượng và loại đang chọn (vd "5x Villager"); giữa = lệnh (Follow/Hold/Wander/Stop, thế Aggressive/Defensive/Passive, Disband, "Build Farm" cho dân làng); phải = nút "Build (B)".
2. Kéo chuột để chọn: giờ chọn được cả dân làng lẫn lính. Nhấp đúp = chọn cùng loại, Ctrl+A = chọn hết.
3. Chuột phải với dân làng đang chọn:
   - lên cây (cả tán lá) → nghề Lumberjack, chặt cây quanh đó (bán kính ~10) rồi mang về Drop-off/Town Center/Lumber Camp gần nhất;
   - lên mỏ vàng / đá, bụi berry, ruộng, bãi cá → đổi nghề tương ứng và làm quanh chỗ đó;
   - lên con thú (hươu, heo rừng, voi, bò...) → Hunter đi săn;
   - lên đất trống → đi tới đó và dừng làm việc (nghề Idle).
   Chọn lẫn lính và dân: dân làm việc, lính đi tới điểm đó. Dân sau khi được lệnh vẫn làm việc quanh điểm đã chỉ, không quay về Work Area.
4. Build (B): menu 7 công trình (Lumber Camp, Mining Camp, Mill, Town Center, Barracks, Archery Range, Stable). Rê chuột xem giá; công trình chưa đủ Age bị xám. Chọn → khung xem trước (xanh = đặt được, đỏ = vướng/dốc/nước, ô vàng = mặt trước) bám theo con trỏ trên mặt đất; R = xoay, nhấp trái = đặt (trừ tài nguyên và bắt đầu xây từng lớp), Shift giữ chế độ đặt liên tục, chuột phải hoặc Esc = hủy.
5. Kiểm tra: đặt công trình trong khi một người khác/lính đang đứng trong khu → bị chờ, như đặt bằng bản vẽ. Không đủ tài nguyên → thông báo giá.
Rủi ro đã biết: nhấp vào tán lá có thể chọn nhầm cây khác gần đó; dân làng đi ra khỏi vùng nạp chunk thì dừng; "Build Farm" dùng dân đầu tiên trong nhóm.

## Hiệu ứng làm việc, dân làng rảnh (v61) — CHƯA TEST TRONG GAME
Ảnh mô phỏng bố cục: previews/ui_mock_v61.png (vẽ tay bằng Python, không phải ảnh chụp game).
1. Dân làng khi làm việc: vung dụng cụ mỗi 8 tick kèm tiếng đánh theo loại khối (gỗ, đá, quặng...) và hạt vỡ khối; chặt cây/đào mỏ có vết nứt lớn dần trên khối đang đập (10 bậc, như người chơi phá khối); xong lượt thì tiếng vỡ + đám hạt lớn. Nông dân: hạt happy-villager + tiếng gieo; ngư dân: bọt, tiếng thả cần; thợ săn: tiếng đánh và hạt crit lên con mồi.
2. Vật đang mang hiện ở tay trái: gỗ (khúc log), vàng (thỏi), đá (cobblestone), thực phẩm (bánh mì); nộp xong thì biến mất, kèm tiếng nhặt và hạt ở điểm nộp.
3. Dân làng rảnh (nghề Idle): chữ "Zz" vàng trên đầu trong camera RTS, nút "Idle: N" ở thanh dưới (hoặc phím `.`) chọn hết dân rảnh và đưa camera tới người gần nhất. Dân mới huấn luyện / Arabia lúc đầu đều rảnh cho tới khi bạn giao việc (chuột phải).
4. Nếu dân được giao việc mà vẫn đứng yên: báo mình điểm đã chỉ (cây/mỏ/...), có Drop-off trong 128 block không, và thông báo trên màn hình.

## Sửa camera rung + bố cục thanh dưới theo GUI scale (v62) — CHƯA TEST TRONG GAME
- Camera: kéo/zoom có tăng-giảm tốc mượt, độ cao bám đất lấy trung bình lưới 3x3 rồi làm mượt chậm (trước đây độ cao nhảy theo từng bậc đồi/thân cây nên rung). Đi chéo không còn nhanh hơn. Chạm mép màn hình không kéo khi đang giữ chuột trái. Nếu vẫn rung: nói rõ rung lúc đứng yên hay lúc kéo/zoom, và GUI scale đang dùng.
- Thanh dưới: lưới lệnh 3x3 với nhãn ngắn (Follow/Hold/Roam, Stop/Disband/Farm, Attack/Defend/Passive), tự co theo bề rộng màn hình (kiểm tra ở GUI scale 2, 3, 4). Dòng gợi ý chuyển sang bên phải thanh tài nguyên và tự xuống dòng, không đè lên số tài nguyên nữa.

## v63 — Edge scroll, stuck villagers, minimap
- RTS camera: move the mouse to a screen edge (about 10px) and the camera scrolls (faster toward the edge). It does not scroll while the left button is held (box select).
- Villagers deliver at the building's edge, not inside it. Trained units spawn outside the footprint (>= half-size + 2 blocks).
- Units standing inside their own building's footprint for ~5 s are moved out automatically. `/aoe2 unstick` does it immediately.
- Units can open doors (wooden doors).
- Minimap (192px): shaded relief, building footprints (rotated), white camera rectangle, selected units with a white border, player marker. Left click = move camera; right click = move order to that point.
- UNTESTED in-game (cannot build in sandbox): all of the above; javac syntax check only.

## v64 — RoN-style controls, builders walk to site, small buildings, rally points
Camera (RTS world):
- WASD / arrows / screen edge: W = up the screen, A = left. Wheel = zoom (up = closer). Alt+wheel also zooms.
- Alt + hold left mouse + drag = grab the map. Alt + right mouse drag (or hold middle mouse) and drag left/right = rotate. Q/E = smooth rotate. Alt+Left/Right = snap 90 degrees.
- The camera is forced to first-person view while active (third-person F5 made it shake / mirror) and the player's hand is hidden. FOV is a fixed narrow 38 degrees (closer to RoN's orthographic look). Distance 20..96, default 48.
- If it still shakes or controls are mirrored, tell me exactly: which key/mouse action, which direction, and your F5 view / FOV / GUI scale.
Building:
- Select villagers first, then B or the Build button: an icon grid opens (hover = name, cost, footprint; grey X = age locked; red tint = cannot afford). Pick one, place with left click (R rotates, Shift keeps placing, right click / Esc cancels).
- The villagers you had selected walk to the site and build it. No builders = construction paused. More builders = faster (~n^0.7). Right-click a site with villagers selected to add builders. After finishing they return to their old job.
- Creative with no villager selected builds on a timer as before.
- Footprints are smaller (TC 11x11, Barracks 9x11, Archery 11x9, Stable 9x7, camps 5x5, Mill 5x5). Old worlds keep old buildings; new ones use the new templates.
Orders / groups / waypoints:
- Right-click ground = move (green dotted lines from the units). 1-9 recall a group, Ctrl+1-9 save, double-tap = jump there, Space = camera to selection.
- Click a building: training panel opens; "Set rally point" then click ground. With a building selected and no units, a plain right-click on the ground sets the rally. Units walk there; a new villager works if the point is a tree/mine/bush/field/fish.
- Minimap: the white trapezoid is exactly what the camera sees and rotates with it.
UNTESTED in game (no build possible in sandbox): everything above; javac syntax check only.

## v65 — Hiệu ứng làm việc, địa hình phẳng, né nước, HUD kiểu RoN, chỉ số + thanh máu — CHƯA TEST TRONG GAME
Chạy: `./gradlew runClient`, tạo thế giới mới (loại RTS / Arabia).
1. **Địa hình**: đi/zoom quanh bản đồ — không có bậc thang cao ≥2 block trên đất liền (đã kiểm bằng test Java riêng: bậc tối đa 1).
2. **Né nước**: ra lệnh đi qua hồ/sông cho lính, dân, ngựa — đơn vị phải đi vòng, không lội xuống nước.
3. **Hiệu ứng làm việc**: dân chặt cây (mảnh lá, tiếng chặt), đào mỏ (tia lửa/bụi đá), hái quả, săn, cày ruộng; khi giao hàng ở công trình hiện chữ nổi "+N tài nguyên"; xây thì có búa + bụi.
4. **Thanh dưới khi chọn công trình** (nhấp Town Center / Barracks...): các nút lệnh biến mất, hiện lưới biểu tượng huấn luyện/nghiên cứu. Bấm = xếp hàng, Shift = x5, chuột phải = hủy mục cuối cùng cùng loại; ô bên trái hiện tên, "Queue n/10", thanh tiến độ và biểu tượng hàng đợi (bấm để hủy). Nút "Rally" (Shift+bấm = xóa). Rê chuột vào ô: giá, thời gian, HP/tốc độ/tầm.
5. **Chọn 1 đơn vị**: ô trái hiện Máu/Công/Giáp/Tốc/Tầm và nghề + đang mang gì. Chọn nhiều: số lượng + tổng máu.
6. **Thanh máu**: hiện trên lính/dân đang chọn, đang rê chuột, hoặc bị thương (cả địch, thú săn). Dân đang làm: thanh tiến độ xanh dương + thanh tài nguyên mang theo. Rê chuột lên đơn vị bất kỳ → chú thích chỉ số.
Cần để ý: thanh máu nhấp nháy/lệch vị trí khi zoom xa; lưới biểu tượng bị tràn khi công trình có nhiều mục; TrainScreen cũ vẫn là dự phòng ngoài camera RTS.

## v66 — Mô tả đơn vị kiểu AoE2 — CHƯA TEST TRONG GAME
Dữ liệu: `tools/unit_info.py` (35 lính + dân làng; chỉ tiếng Anh).
1. Chọn Town Center / Barracks...: rê chuột vào ô huấn luyện → tooltip có tên, giá, chỉ số, mô tả, Strong vs / Weak vs, chuỗi nâng cấp.
2. Rê chuột lên một đơn vị ngoài bản đồ → tooltip chỉ số + mô tả.
3. Chọn đúng 1 đơn vị, rê chuột vào ô thông tin bên trái thanh dưới → tooltip đầy đủ.
Cần để ý: dòng bị tràn/cắt khi tooltip dài trên màn hình nhỏ.

## v67 — Icon đơn vị — CHƯA TEST TRONG GAME
Icon 32x32 sinh bằng `tools/gen_unit_icons.py` -> `textures/gui/unit/<id>.png` (35 lính + dân làng; chấm ◆ = bậc nâng cấp, vàng = bậc cuối).
1. Chọn công trình: ô huấn luyện và hàng đợi (ô nhỏ bên trái) dùng icon đơn vị thay vì vật phẩm vũ khí; nghiên cứu vẫn là đồng hồ/sách.
2. Chọn 1 đơn vị (màn hình đủ rộng): chân dung nhỏ cạnh chỉ số. Chọn nhiều: icon nhỏ trước mỗi loại.
3. `leftW()` đổi: 84 / 120 / 164 theo bề rộng GUI — kiểm tra các nút lệnh không đè lên nhau ở GUI scale 2, 3, 4.

## v68 — Icon dạng mặt đơn vị + huy hiệu cận chiến / tầm xa — CHƯA TEST TRONG GAME
Icon thay bằng mặt thật của từng đơn vị (cắt từ skin) + mũ sắt (dân làng: mũ rơm). Huy hiệu góc dưới phải: kiếm = cận chiến, cung/nỏ = tầm xa, cuốc = dân làng.
`tools/gen_unit_icons.py` chạy trong build_all sau gen_economy (cần skin có sẵn).
Kiểm: icon trong ô huấn luyện / hàng đợi / chân dung, huy hiệu còn nhìn rõ ở kích thước nhỏ (hàng đợi 12px, multi-select 10px).

## v69 — Nhà (House), giới hạn dân số, hitbox công trình  (CHƯA TEST TRONG GAME)
- **Dân số**: Town Center +5, House +5 (25 gỗ, 4x4). Trần cứng `maxPopulation` (mặc định 150), tắt bằng `populationLimit=false` trong config. Chỉ áp dụng chế độ RTS; creative bỏ qua.
- Khi đầy: hàng đợi huấn luyện giữ ở trạng thái "xong" (không mất tiền), HUD hiện `x/y` màu đỏ + "Need more houses". Xây nhà → tự chạy tiếp.
- Công trình bị phá giảm trần nhưng KHÔNG giết lính.
- Lệnh: `/aoe2 pop` (xem), `/aoe2 pop recount` (quyền 2, đếm lại nếu lệch).
- **Hitbox**: công trình (mới xây) lấp ô trống bằng BARRIER vô hình → lính không đi xuyên. Viền xanh/đỏ/vàng trên nền ở camera RTS; chọn công trình → khung 3D; phím **H** bật khung 3D mọi công trình.
- Cần test: xây House bằng item, đạt trần, phá nhà, đi vòng công trình, đặt TC rồi xem lính ra cửa, viền hiển thị, chơi nhiều người.
- Hạn chế: công trình từ world cũ không có hitbox (chưa lưu id/hướng); barrier trùng với barrier người chơi tự đặt; ray chuột RTS có thể trúng ô barrier ở sân trong.

## v70 — Blacksmith (nhà rèn) + 15 công nghệ  (CHƯA TEST TRONG GAME)
- **Blacksmith**: 150 gỗ, cần Feudal Age, 9x10x11, kiểu Tây Âu (đáy đá, sảnh nửa gỗ, mái ngói, ống khói có lửa). Lõi (bục rèn) ở giữa sân: chuột phải / chọn trong camera RTS để mở bảng nghiên cứu. Tính là công trình Feudal cho điều kiện lên Castle (Archery Range / Stable / Blacksmith).
- **Công nghệ** (cần công nghệ cấp trước; giá/thời gian nhớ theo AoE2 DE, CHƯA kiểm chứng; chỉnh ở `tech/Techs.java`, hiệu ứng ở `tech/SmithBonuses.java`):
  - Forging (Feudal) → Iron Casting (Castle) → Blast Furnace (Imperial): bộ binh + kỵ binh +1/+1/+2 sát thương cận chiến (lính ném rìu +0,5/+0,5/+1 đạn).
  - Fletching → Bodkin Arrow → Bracer: cung thủ, kỵ cung, lính phóng lao +0,5 sát thương đạn và +2 block tầm bắn mỗi cấp (KHÔNG áp dụng cho Rocket Soldier).
  - Scale/Chain/Plate Mail Armor: bộ binh +1/+1/+2 giáp. Scale/Chain/Plate Barding: kỵ binh (không gồm kỵ cung) +1/+1/+2.
  - Padded/Leather/Ring Archer Armor: cung thủ, kỵ cung, lính phóng lao và Rocket Soldier +1/+1/+2 giáp.
- Hiệu ứng áp cho lính đang có ngay khi nghiên cứu xong, và cho lính huấn luyện/nâng cấp sau đó (đồng bộ lại mỗi 2 giây). Chỉ số hiện trong ô thông tin/tooltip lính của mình (sát thương đạn, tầm bắn đã cộng; giáp lấy từ attribute).
- `/aoe2 cheat research_all` cũng nghiên cứu hết công nghệ rèn.
- Cần test: xây Blacksmith (có thấy hitbox, cửa ra vào), mở bảng, nghiên cứu từng cấp (khóa theo Age/tech trước), xem giáp/sát thương lính tăng, huấn luyện lính mới sau khi đã nghiên cứu, thoát/vào lại world.
- Lưu ý cân bằng: giáp Minecraft ~4%/điểm, đạn cung nhỏ nên +0,5 mỗi cấp; chỉnh nếu thấy yếu/mạnh.

## v71 — Icon pixel cho công nghệ  (CHƯA TEST TRONG GAME)
- 33 icon 32x32 (`textures/gui/tech/<id>.png`, sinh bởi `tools/gen_tech_icons.py`): công nghệ Blacksmith (kiếm / mũi tên / giáp / giáp ngựa / mũ cung thủ, nền theo nhóm, chấm = cấp, vàng = cấp cuối), lên Age (cờ / tháp / vương miện), nâng cấp lính (icon lính mới + mũi tên xanh lên).
- Hiện trong lưới nghiên cứu ở thanh dưới và ô hàng đợi của công trình (thay sách / đồng hồ / vật phẩm vanilla). Cần xem: hiển thị đúng, không méo ở các độ phân giải GUI khác nhau.

## v72 — University + 3 công nghệ  (CHƯA TEST TRONG GAME)
- **University**: 200 gỗ, cần Castle Age, 15x11x13 (gồm vành vườn 1 ô: cỏ, dương xỉ, hoa, bụi cây, dây leo tường), theo ảnh AoE2 Tây Âu: sảnh dài mái nâu, hiên cửa nhô ra có bậc gỗ và mái chữ thập, tháp mái chóp bên phải, dải xanh màu đội quanh tường, kệ sách/bục đọc bên trong; lõi (bục đọc) ở (6,0,5) trong sảnh chính, chuột phải / chọn trong camera RTS để nghiên cứu.
- **Điều kiện lên Imperial đổi**: cần công trình Castle Age (hiện chỉ có University) thay cho 2 công trình Feudal như trước (quy tắc chung: cần 2 loại khác nhau của Age liền trước, hoặc tất cả nếu Age đó có ít hơn 2 loại).
- **Công nghệ** (giá/thời gian nhớ theo AoE2 DE, CHƯA kiểm chứng; chỉnh ở `tech/Techs.java`):
  - Ballistics (Castle, 300 food 175 gold): đạn chụm hơn 50% cho cung thủ, kỵ cung, lính phóng lao, Rocket Soldier.
  - Treadmill Crane (Castle, 300 food 200 wood): dân làng xây nhanh hơn 20%.
  - Chemistry (Imperial, cần Ballistics, 300 food 200 gold): +0,5 sát thương đạn, cả Rocket Soldier.
- Chưa làm (mod chưa có tường/tháp/máy bắn đá/máu công trình): Masonry, Architecture, Fortified Wall, Guard Tower, Keep, Heated Shot, Arrowslits, Murder Holes, Siege Engineers, Bombard Tower.
- Icon pixel cho 3 công nghệ mới (bia bắn, bánh xe cẩu, bình hóa chất): tổng 36 icon trong `textures/gui/tech`.

## v75 — University có vườn  (CHƯA TEST TRONG GAME)
- Bỏ tượng; thêm vành vườn quanh University (`minecraft:grass`, fern, poppy/dandelion/cornflower/azure_bluet, bụi lá sồi, vine bám tường). Lõi chuyển sang (7,0,6) do vành mới.
- Cần xem trong game: cây cỏ không bị rụng do cập nhật khối (đất dưới là grass_block), dây leo bám đúng tường, hitbox vành vườn.

## v76 — Market + cơ chế chợ + Xe buôn  (CHƯA TEST TRONG GAME)
- **Market**: 175 gỗ, cần Feudal Age, 15x12x11, theo ảnh AoE2 (sảnh nửa gỗ mái dài + cột cẩu/tháp canh trên mái, hai dãy sạp mái che sọc xanh/trắng/cam chữ L quanh sân, thùng/bao/xe đẩy). Lõi (bục sạp) ở giữa sân; chuột phải / chọn trong camera RTS để mở bảng. Market tính vào điều kiện lên Castle (Feudal giờ có 4 loại: Archery, Stable, Blacksmith, Market; vẫn cần 2 loại khác nhau).
- **Mua/bán** (bảng chợ, ô có dấu `+` xanh = mua, `-` đỏ = bán; Shift = ×5): giá cơ sở food/wood/stone mỗi người chơi riêng (bắt đầu 100). Mua 100 tốn base×1,3 vàng, bán 100 nhận base×0,7 vàng. Mỗi lần mua base +3, bán −3 (giới hạn 20..9999). Giá cơ sở tự trôi 1 đơn vị về 100 mỗi 15 giây (số trôi là tự thiết kế, CHƯA kiểm chứng). Lưu trong `aoe2_market` (SavedData), đồng bộ gói `SyncMarket`.
- **Tribute**: đã chuyển sang menu ngoại giao (xem v77), không còn ô tribute trong bảng chợ.
- **Công nghệ chợ** (giá/thời gian/hiệu ứng nhớ theo AoE2 DE, CHƯA kiểm chứng; chỉnh ở `tech/Techs.java`, `MarketData`, `TradeCartEntity`): Caravan (Castle, 200 food 200 gold: xe buôn +20% tốc độ), Coinage (Castle, 150 food 50 gold: phí tribute 30→20%), Banking (Imperial, cần Coinage, 200 food 100 gold: phí tribute →10%), Guilds (Imperial, 300 food 200 gold: phí mua/bán 30→15%). 4 icon pixel mới (xe, đồng xu, chồng vàng, khiên).
- **Xe buôn (Trade Cart)**: huấn luyện ở Market (100 gỗ 50 vàng, 25 giây, tính 1 chỗ dân số). Tự đi giữa các Market CỦA BẠN: chọn Market xa nhất đang nạp chunk (≥30 block) làm đích, tới nơi nhận vàng ≈ (khoảng cách/3)² × 0,010 (tối đa 517, hệ số 0,010 là tự chỉnh để cùng bậc với AoE2, CHƯA kiểm chứng), rồi quay đầu. Cần ≥2 Market cách nhau ≥30 block; không có thì hiện thông báo trên thanh hành động. Không chọn/ra lệnh được trong RTS (tự động hoàn toàn). Model/texture tự vẽ (`TradeCartModel`, `textures/entity/trade_cart.png` sinh bởi `tools/gen_trade_cart.py`), bánh xe quay theo quãng đường.
- Cần test: xây Market (hitbox, cửa), bảng mở được, mua/bán thay đổi tài nguyên và giá, giá trôi dần, tribute giữa 2 người (cần 2 client), 4 công nghệ có hiệu lực, xe buôn ra khỏi chợ, đi được tới Market kia (địa hình gồ ghề/nước có thể kẹt; có cơ chế thử lối khác sau ~10 giây kẹt), nhận vàng + thông báo, xe buôn không bị mất khi thoát/vào lại world, tính đúng dân số.
- Giới hạn đã biết: xe chỉ đi khi chunk quanh nó được nạp (xa người chơi/camera RTS thì đứng yên); chưa có tính năng chọn đích thủ công; bảng chợ ngoài chế độ RTS (TrainScreen) chỉ nghiên cứu công nghệ, mua/bán chỉ có trong bảng RTS; giao thức mạng lên "13" nên client/server phải cùng bản.

## v77 — Menu ngoại giao + tribute + preview xe buôn  (CHƯA TEST TRONG GAME)
- **Menu ngoại giao**: phím **O** (đổi được trong Controls) hoặc nút **Dip** cạnh nút Build ở thanh dưới camera RTS. Liệt kê mọi người chơi khác đang online: đặt thái độ của MÌNH với họ (Ally / Neutral / Enemy), xem thái độ của họ với bạn, và tribute 100 food/wood/gold/stone (nút có icon vật phẩm). Esc / O / Done để đóng (trở về camera RTS nếu đang ở đó). Làm mới mỗi 2 giây.
- **Quy tắc** (`diplomacy/DiplomacyData`, lưu `aoe2_diplomacy`, mặc định Neutral = hành vi cũ, lính không tự đánh nhau):
  - Enemy: lính của bạn ở thế **Aggressive** tự đánh lính / dân / chính người chơi đã bị đặt Enemy, trong tầm 10 block.
  - Ally: chỉ có hiệu lực khi **cả hai cùng đặt Ally** (hiện chữ "Allied!"); khi đó lính/dân không bị làm đau bởi nhau và không đánh nhau.
  - Khi bạn đổi thái độ, người kia nhận thông báo chat.
- **Tribute** cần đã có Market xây xong (đang nạp chunk) — chưa có thì nút bị khóa kèm tooltip. Người nhận được 100 trừ phí 30% (Coinage 20%, Banking 10%). Tribute được cho cả kẻ thù.
- Cần test với 2 client: đặt Enemy rồi cho lính Aggressive lại gần; kết minh hai chiều rồi thử đánh nhau; tribute (kể cả khi chưa/đã có chợ); đổi key; mở bằng nút Dip trong RTS rồi đóng không bị kẹt camera.
- Giới hạn: quan hệ chỉ áp cho người chơi đang online trong danh sách; villager không tự chiến đấu nên Enemy chỉ ảnh hưởng lính; chưa có chia sẻ tầm nhìn/minimap giữa đồng minh; Market nằm ngoài chunk nạp không được tính là "đã có chợ"; giao thức mạng lên "14".
- **Xe buôn**: bánh xe đổi thành hình bát giác (3 tấm chồng nhau + trục); `tools/preview_cart.py` render ảnh xem trước từ đúng các hộp của model.

## v78 — Ngựa kéo xe buôn  (CHƯA TEST TRONG GAME)
- Xe buôn giờ có con ngựa Minecraft kéo phía trước (`client/TradeCartHorseLayer`): dùng model + texture ngựa vanilla (màu theo UUID xe: brown/chestnut/black/darkbrown/gray/creamy/white), chân ngựa chạy cùng nhịp với bánh xe. Thùng xe dời ra sau 14 px (`TradeCartModel.CART_SHIFT`), ngựa đặt ở `HORSE_Z` = -19 px; chỉnh hai số này nếu ngựa và càng xe bị hở/chồng.
- Hitbox xe tăng lên 1,5x1,6 (hình vuông, không bao hết ngựa: đầu ngựa có thể xuyên qua tường hẹp). Thêm âm thanh ngựa (tiếng kêu, bị thương, chết, bước chân).
- Cần xem trong game: ngựa/thùng xe thẳng hàng, đầu ngựa không bị lệch khi xe rẽ, không lỗi khi render (dùng HorseModel với thực thể ngựa giả), âm thanh không quá ồn, xe có luồn được qua cổng/đường hẹp không.
- `tools/preview_cart.py` vẽ ngựa bằng hộp màu phẳng (xấp xỉ, không có texture vanilla trong sandbox).

## v79 — Tu viện (Monastery) + Monk + công nghệ Tu viện + cây công nghệ theo civ  (CHƯA TEST TRONG GAME, CHƯA BIÊN DỊCH)
Nguồn số liệu: aoe2techtree `data.json` (giá, thời gian, civ nào có gì) + wiki AoE2 (hiệu ứng). Mọi hiệu ứng chiến đấu của Monk là số THU NHỎ cho Minecraft do mình tự đặt (placeholder, chỉnh ở `tech/MonkTech.java`).
- **Tu viện**: 175 đá (stone), cần Castle Age, 15x14x13 (nhà thờ đá, tháp có lỗ châu mai, cửa kính màu). Tính vào điều kiện lên Imperial cùng University (cần 2 loại khác nhau). Huấn luyện Monk (100 vàng, 51 giây, Castle).
- **Monk** (`AoeUnitEntity` với tag `monk`, 16 máu, chậm hơn lính, cầm gậy, mũ trùm + áo choàng nhuộm được):
  - Không chiến đấu; tránh quái vật trong 8 block.
  - **Chữa lành**: tự đi tới đồng đội bị thương (lính cùng chủ/đồng minh, dân làng của bạn, chính bạn) trong 16 block, chữa 1,5 máu/giây trong tầm 7 block.
  - **Cải đạo**: nhắm lính/dân của người bạn đặt **Enemy** (Aggressive tự tìm) hoặc mục tiêu bạn ra lệnh Attack: niệm ~3,5 giây trong tầm 9 block, thành công 90% (trừ kháng của đối phương) thì mục tiêu đổi chủ (đổi màu đội); sau mỗi lần thử nghỉ 30 giây. Monk địch chỉ cải đạo được khi có Atonement.
- **Công nghệ Tu viện** (giá/thời gian đúng data.json): Castle: Fervor 140g/50s, Sanctity 175g/60s, Redemption 475g/50s, Atonement 325g/40s, Herbal Medicine 200g/35s, Heresy 1000g/60s, Devotion 100f+200g/40s. Imperial: Faith 550f+750g/60s (cần Devotion), Illumination 120g/65s, Block Printing 200g/55s, Theocracy 200g/75s.
  - Có hiệu ứng: Fervor +15% tốc độ Monk; Sanctity +8 máu; Block Printing +3 block tầm; Illumination nghỉ nhanh hơn 40%; Theocracy (Monk khác cùng nhắm một mục tiêu không phải nghỉ); Atonement; Heresy (đơn vị bị cải đạo khỏi bạn chết); Devotion −10% và Faith −30% xác suất bị cải đạo (số tự đặt).
  - **KHÔNG có tác dụng**: Redemption (mod chưa có máy công thành / cải đạo công trình) và Herbal Medicine (chưa có đồn trú) — vẫn nghiên cứu được, mô tả ghi rõ.
- **Cây công nghệ theo civ** (`tools/aoe2_civs.py` mục `lacks`, sinh `Civ.lacks`): server từ chối (`message.aoe2.civ.unavailable`) và UI khóa kèm tooltip các mục civ KHÔNG có, theo data.json:
  - Britons: không có Cavalry Archer, Rocket Soldier, Camel Rider, Heavy Cavalry Archer, Hussar, Heavy Camel, Paladin, Redemption, Atonement, Heresy.
  - Mongols: không có Rocket Soldier, Paladin, Halberdier, Plate Barding, Ring Archer Armor, Guilds, Block Printing, Sanctity, Illumination, Theocracy, Redemption.
  - Franks: không có Cavalry Archer, Camel Rider, Arbalester, Heavy Cavalry Archer, Hussar, Heavy Camel, Bracer, Ring Archer Armor, Guilds, Redemption, Atonement.
  - Byzantines: không có Blast Furnace, Herbal Medicine.
  - Chưa chọn civ = không bị hạn chế. Client biết civ qua gói `SyncTech` (có thêm trường civ); giao thức mạng lên "15".
- **Sửa giá/thời gian công nghệ cũ theo data.json**: Long Swordsman 150f/40s, Two-Handed 200f/45s, Champion 650f/70s, Pikeman 160f/35s, Crossbow 175f+100g, Arbalest 450f+350g, Elite Skirmisher 230 gỗ + 130 vàng (không còn food), Cavalier 80s, Paladin 170s, Heavy Camel 105s, Fletching 30s, Scale Barding 45s, Chain Barding 250f+150g/60s, Plate Barding 75s, Leather Archer 55s, Ring Archer 70s, Chain Mail 200f, Ballistics 300 GỖ + 175 vàng (trước ghi nhầm food), Caravan 40s, Coinage 200f+100g/70s, Banking 300f+200g/70s. (Các dòng giá Market ở mục v76 đã lỗi thời.)
- Cần test: xây Tu viện (hitbox, cửa), huấn luyện Monk ra đúng chỗ + tính dân số, Monk chữa người chơi/lính/dân, cải đạo lính của người chơi thứ hai (2 client, đặt Enemy), Heresy làm lính chết, Atonement, Sanctity/Fervor áp lên Monk sẵn có, UI khóa đúng theo civ, không còn nút "tech" của civ khác, giá hiển thị đúng.
- Giới hạn: đơn vị đặc biệt của civ (Longbowman, Mangudai, Throwing Axeman, Cataphract) vẫn chưa huấn luyện được từ công trình; Monk không có hoạt ảnh niệm chú riêng (chỉ hạt); cải đạo cần chủ đang online; chỉ 4 civ nên mọi dữ liệu civ khác chưa có; chưa chạy Gradle nên có thể còn lỗi biên dịch (đã kiểm tra các ký hiệu do mình viết bằng javac, không kiểm được API Minecraft).

## v80 — Công nghệ kinh tế (13 công nghệ)  (CHƯA TEST TRONG GAME, CHƯA BIÊN DỊCH)
Giá, thời gian, Age, civ nào có: đối chiếu aoe2techtree `data.json`; phần trăm hiệu ứng theo wiki AoE2 (đã thu nhỏ/quy đổi cho Minecraft). Chuột phải vào công trình (hoặc chọn trong camera RTS) để mở bảng nghiên cứu: Mill, Lumber Camp, Mining Camp giờ có bảng (trước đây chỉ Town Center).
- **Town Center**: Loom (Dark, 50 vàng, 25s: dân làng +12 máu, +1 giáp), Wheelbarrow (Feudal, 175 food + 50 gỗ, 75s: mang +25%, chạy +10%), Hand Cart (Castle, cần Wheelbarrow, 300 food + 200 gỗ, 55s: mang thêm +50%, chạy thêm +10%).
- **Mill**: Horse Collar (Feudal, 75f+75w, 20s), Heavy Plow (Castle, 125f+125w, 40s), Crop Rotation (Imperial, 250f+250w, 70s) — mỗi cái nông dân làm nhanh hơn 20%.
- **Lumber Camp**: Double-Bit Axe (Feudal, 100f+50w, 25s, +20%), Bow Saw (Castle, 150f+100w, 50s, +20%), Two-Man Saw (Imperial, 300f+200w, 100s, +10%) — tiều phu chặt nhanh hơn.
- **Mining Camp**: Gold Mining / Stone Mining (Feudal, 100f+75w, 30s, +15%), Gold Shaft Mining / Stone Shaft Mining (Castle, 175f+75w, 75s, +15%).
- Chuỗi tiền đề: Wheelbarrow→Hand Cart, Horse Collar→Heavy Plow→Crop Rotation, Double-Bit→Bow Saw→Two-Man Saw, (Gold|Stone) Mining→Shaft Mining (tiền đề tự suy theo AoE2, wiki không ghi).
- **Khóa theo civ** (data.json): Britons không có Stone Shaft Mining, Crop Rotation; Mongols không có Two-Man Saw, Crop Rotation; Franks không có Stone Shaft Mining, Two-Man Saw; Byzantines có đủ.
- Cơ chế: `tech/EconBonuses` (số liệu) → `VillagerUnit.refreshEcon()` (mỗi 2 giây + khi nghiên cứu xong) áp Loom/tốc độ qua attribute, `VillagerGatherGoal` rút ngắn thời gian mỗi lượt thu hoạch theo hệ số nghề (tối thiểu 6 tick), sức mang đọc từ `carryCapacity()`; thanh mang trên HUD dùng sức mang theo công nghệ của chính bạn.
- **Không đúng AoE2 / tự đặt**: (1) AoE2 DE cho Horse Collar/Heavy Plow/Crop Rotation tăng SỨC CHỨA ruộng (+75/+125/+175 food); ruộng mod tái sinh vô hạn nên quy thành +20% tốc độ làm ruộng mỗi cấp. (2) Hand Cart cộng dồn +50% lên gốc (tổng +75%) — wiki không rõ cộng dồn hay thay thế. (3) Máu Loom +12 quy theo máu dân làng của mod (20), giáp +1 gộp melee/pierce. (4) Heavy Plow +1 sức mang bỏ qua.
- **Chưa làm**: Town Watch / Town Patrol (chỉ tăng tầm nhìn, mod chưa có sương mù chiến tranh nên vô nghĩa), Gillnets / Fishing Lines / công nghệ Dock (chưa có Dock), Husbandry (Stable), công nghệ riêng của Hunter; bonus kinh tế riêng của civ (chăn cừu Britons, săn bắn Mongols...) vẫn để sau.
- Cần test: Mill/Lumber/Mining mở được bảng (kể cả công trình xây từ bản cũ: lõi cũ có thể chưa có block entity, nên xây mới để thử), nghiên cứu xong dân làng hiện có đổi tốc độ trong ≤2 giây, thời gian chặt/đào ngắn hơn rõ rệt, sức mang tăng (thanh mang đầy ở mức mới), Loom tăng máu, UI khóa đúng theo civ, giá hiển thị đúng.

## v81 — Fog of war giai đoạn 1 + Town Watch / Town Patrol  (CHƯA TEST TRONG GAME, CHƯA BIÊN DỊCH, CHƯA XEM ĐƯỢC HÌNH)
Thuần hình ảnh, chỉ phía client, chỉ khi camera RTS bật (`client/Fog.java`). Phím **J** bật/tắt (đổi được trong Controls), có thông báo trên thanh hành động.
- **Ba trạng thái ô 2x2 block**: chưa khám phá = phủ đen hoàn toàn; đã khám phá nhưng không còn thấy = phủ đen 50% (`DARK_ALPHA`); đang thấy = bình thường. Dữ liệu tầm nhìn và vùng đã khám phá dùng chung với minimap (`Minimap.updateVision/isVisible/isExplored`), nên minimap và thế giới luôn khớp; vùng khám phá vẫn lưu theo từng world như trước.
- **Tầm nhìn**: người chơi 40, lính 30, dân làng 24, công trình 32 block (số cũ của minimap, tự đặt). Cập nhật mỗi 10 tick, quét công trình trong ±160 block quanh điểm nhìn camera. Chỉ tính thực thể/công trình của chính bạn (chưa chia sẻ tầm nhìn đồng minh).
- **Lớp phủ**: các hình chữ nhật đen đặt cách mặt trên địa hình 0,04 block theo heightmap, gộp theo hàng cùng độ cao/trạng thái (`RenderType.debugQuads`, vẽ ở `AFTER_TRANSLUCENT_BLOCKS`). Vùng vẽ = bốn góc màn hình chiếu xuống đất, tối đa ±110 block quanh điểm nhìn.
- **Ẩn thực thể**: `RenderLivingEvent.Pre` bị hủy cho mọi sinh vật (lính, dân làng, thú, người chơi khác) nằm ngoài vùng đang thấy. Công trình của người khác KHÔNG bị ẩn riêng: chúng chỉ bị phủ đen/tối như địa hình, và không được "nhớ" như AoE2.
- **Town Watch** (TC, Feudal, 75 food, 25s) và **Town Patrol** (TC, Castle, 300 food + 100 vàng, 40s, cần Town Watch): mỗi cái cộng 8 block tầm nhìn cho mọi công trình của bạn (AoE2: +4 ô). Giá/thời gian theo data.json; cả bốn civ đều có.
- Cần xem trong game (rủi ro lớn nhất): lớp phủ có hiện đúng chỗ, có z-fighting/nhấp nháy ở mép, mặt bên vách đá có lộ ra, có đè lên thực thể/hiệu ứng, có đè lên chữ nổi/thanh máu, FPS khi zoom xa nhất, shader (Iris/OptiFine) làm hỏng lớp phủ không, đổi dimension, bật/tắt J, thoát camera RTS thì fog biến mất.
- Giới hạn: không chống gian lận (client mod đã sửa vẫn thấy địch); không chia sẻ tầm nhìn đồng minh; công trình địch không để lại "bóng ma"; sương mù chỉ trong camera RTS (ngoài RTS chỉ minimap có fog như cũ); tầm nhìn không bị chắn bởi núi/công trình (hình tròn).

## v82 — Thanh máu khi chọn lính + ruộng mới (CHƯA TEST — chưa biên dịch với Minecraft thật)
- **Thanh máu**: (1) Trong màn hình lệnh (`CommandScreen`) thanh máu đơn vị lớn hơn (5px, viền đen, nền đỏ sẫm, vạch chia 1/4, số `máu/tối đa` khi chọn/rê chuột) và hiện cả khi không ở camera RTS. (2) Mới: `client/UnitBars.java` vẽ thanh máu 3D trên đầu mỗi lính đang chọn khi đã đóng màn hình lệnh (`RenderLivingEvent.Post`, `debugQuads`, xanh/vàng/đỏ theo máu). Cần xem: có hiện đúng khi chọn, hướng đầy/rỗng có đúng (trái→phải), kích thước/độ cao theo từng loại lính (ngựa, voi), bị che bởi tên/chữ nổi, shader làm hỏng màu, thanh có bị hiện xuyên tường không.
- **Ruộng**: khối mới `aoe2:field_soil` (đất cày có luống, cao 15/16) và `aoe2:field_crop` (lúa 8 giai đoạn, texture riêng, sinh bởi `tools/gen_field.py`). Villager dựng ruộng bằng 2 khối này thay farmland/wheat vanilla. Lúa mọc bằng randomTick riêng (đất luôn ẩm, tốc độ ≈ lúa vanilla trên đất ẩm, chia đôi vì ruộng liền khối) — tốc độ thực tế CHƯA đo. Thu hoạch/gieo lại dùng `CropBlock` nên không đổi.
- Cần xem: model `minecraft:block/crop` + `template_farmland` có nhận texture đúng khóa (`crop`, `dirt`, `top`), lúa không bị trong suốt sai (render layer cutout lấy từ BushBlock/CropBlock vanilla, chưa kiểm), ruộng cũ trong world cũ vẫn là farmland vanilla (không đổi), bấm phá/đặt khối, hạt lúa vanilla không đặt được lên `field_soil`, bột xương có hoạt động.
- Chưa có: item/đặt tay cho 2 khối này (chỉ Villager dựng), loot khi phá.

## v83 — Menu AoE2 riêng khi tạo thế giới (CHƯA TEST — chưa biên dịch với Minecraft thật)
- Màn hình "Create New World" có nút **Age of Empires II...** (góc trên trái, hiện ở mọi tab). Bấm → màn hình `Aoe2WorldScreen`: danh sách map bên trái (Arabia Tiny 2 người / Small 4 người), ảnh xem trước bên phải, nút **Use this map** / **Normal Minecraft** / **Cancel**.
- Nút World Type giờ chỉ còn 1 mục **Age of Empires II...**; chọn nó thì menu tự mở. Hai map Arabia chuyển sang danh sách phụ (`minecraft:extended` tag, giữ Alt khi bấm World Type vẫn thấy). Đóng menu khi chưa chọn map (Esc/Cancel) → trả World Type về Default.
- Ảnh xem trước (`world/ArabiaMapPreview`, pure Java): cây/mỏ vàng/đá/quả và vị trí xuất phát lấy ĐÚNG từ `ArabiaLayout` theo seed đang nhập ở tab World (không nhập seed → seed mẫu, có ghi chú); độ cao đồi chỉ minh họa. Ảnh mẫu: previews/aoe2_menu_maps.png (đã chạy thật bằng JDK; phần giao diện thì chưa).
- Cần xem: (1) nút có hiện và bấm được ở mọi tab (dùng `ScreenEvent.Init.Post.addListener`, nếu không hiện thì phải đổi sang addRenderableWidget qua accessor); (2) chọn mục AoE2 ở World Type có mở menu, không bị mở lặp / treo; (3) sau khi bấm Use this map, nút World Type hiển thị tên map (danh sách chính không chứa map đó → nhãn có thể không đổi, nhưng thế giới vẫn tạo đúng map — kiểm tra bằng việc vào world thấy Arabia và Town Center); (4) thử đổi seed rồi mở lại menu xem ảnh đổi; (5) GUI scale lớn/nhỏ, chữ có bị đè; (6) ảnh xem trước có nhấp nháy/đen (DynamicTexture), thoát menu không rò texture; (7) world cũ đã tạo bằng preset cũ vẫn load bình thường.
- API chưa kiểm với jar thật: `CreateWorldScreen.getUiState()`, `WorldCreationUiState.getNormalPresetList/getAltPresetList/setWorldType/addListener/getSeed`, `WorldTypeEntry.preset()`, `WorldOptions.parseSeed`.
- Chỉ có 2 map (cùng thuật toán Arabia, khác kích thước/số người). Thêm map: thêm vào `PRESETS` trong tools/gen_maps.py và `Aoe2WorldScreen.MAPS`.

## v84 — Rừng Arabia dày và liền nhau hơn (CHƯA TEST TRONG GAME)
- `ArabiaLayout`: rừng ngoài khu xuất phát bán kính 5–9 block (trước 5–10), số lần thử trồng ×5 (0,32→1,7 × bán kính²), rừng khởi đầu 40→70 lần thử. Khoảng cách tối thiểu giữa 2 cây không đổi (≥ √5 block). Đo bằng seed mẫu (code thật, JDK): cây 370→587 (map 256) và 771→1321 (map 384); cây đứng lẻ (không có cây nào trong 3 block) 41→3 và 112→7.
- Ảnh so sánh cũ/mới (cùng seed, cùng vùng): previews/trees_compare.png.
- Cần xem trong game: rừng có quá dày khiến lính/dân kẹt hoặc khó đi qua, tán acacia chồng nhau trông có đẹp không, thời gian sinh chunk (nhiều cây hơn), khu xuất phát có còn đủ chỗ xây (rừng khởi đầu cách TC ~28 block). Nếu quá dày: giảm hệ số 1.7 ở `cellSpots` hoặc số 70 ở `startSpots`.
- World đã tạo giữ nguyên rừng cũ ở chunk đã sinh; chỉ chunk mới (hoặc world mới) theo bố cục mới.

## v85 — Rừng chặn đường như AoE2 (CHƯA TEST TRONG GAME)
- Quy tắc AoE2: lính/dân không đi xuyên rừng. Mỗi cây Arabia mọc xong thì `world/ForestHalo.surround` bao quanh gốc bằng 2 lớp lá thấp (21 ô: hình vuông 5x5 bỏ 4 góc, cao 2 block — lính chỉ bước lên được 1 block nên không trèo qua; lá là `BlockPathTypes.LEAVES` = chặn đường mặc định). Cả khu rừng thành một mảng đặc, đi vòng ngoài hoặc chặt dần từ rìa vào. Chỉ áp dụng cho cây do map Arabia sinh (cây vanilla/người chơi trồng không có).
- Thứ tự: mọi cây mọc trước, lá bao sau (nếu bao trước, lá cây này chiếm chỗ cây kế bên).
- Lá không persistent, khoảng cách (distance) đặt sẵn ≤ 4: vanilla tự rụng khi hết gỗ gần đó. Dân đốn gỗ chặt một khúc thì `ForestHalo.release` dọn ngay các ô lá sát đất không còn khúc gỗ nào gần → rừng đã chặt thì đi qua được.
- Thợ đốn gỗ (Lumberjack) tầm làm việc tăng 3→4 block (đứng ngoài vành lá chặt cây ở rìa).
- Cần xem: (1) lính/dân/kỵ binh có thật sự không xuyên rừng, có đi vòng được (không kẹt/đứng im khi đích nằm sau rừng); (2) thợ đốn có chặt được cây rìa rừng, có bị "kẹt" ở cây sâu bên trong (bị đưa vào danh sách chặn 30 giây rồi chọn cây khác); (3) hình dạng rừng trông có quá "khối hộp"/quá cao, lá sát đất che khuất tầm nhìn camera RTS; (4) sau khi chặt hết, lá còn sót lại có rụng / dọn đúng không, có rơi nhiều vật phẩm (cây con, gậy) không; (5) cây ở sát biên chunk có bị mất vài cây do lá của chunk bên cạnh; (6) FPS/thời gian sinh chunk (nhiều lá hơn); (7) khu xuất phát, mỏ vàng/đá/quả có bị rừng bịt kín không (rừng cách TC ≥ ~21 block, mỏ cách rừng chưa kiểm).
- Giới hạn: người chơi cũng không đi xuyên rừng (lá là khối đặc, phải chặt); chunk đã sinh trước v85 vẫn rừng cũ (lính đi xuyên được kẽ giữa các thân cây).

## v86 — Siege Workshop + 3 vũ khí công thành tự vận hành + công trình có máu (CHƯA TEST — chưa biên dịch với Minecraft thật, chưa xem model trong game)
- **Siege Workshop** (Castle Age, 200 gỗ, cả 4 civ đều có theo data.json): nhà kho khung gỗ trên nền đá, tường vữa, mái ngói nhô ra trước, cửa lớn mở, bên trong đang lắp Ram + Mangonel, cần cẩu gỗ ngoài sân; 15x14x13 (đã làm lại ở bản v86b), ảnh previews/siege_workshop.png (render isometric từ chính template khối). Lõi "Assembly Post" mở bảng huấn luyện: **Battering Ram** (160 gỗ 75 vàng, 36s), **Mangonel** (160 gỗ 135 vàng, 46s), **Scorpion** (75 gỗ 75 vàng, 30s) — giá/thời gian theo data.json, đều mở ở Castle. Cả 4 civ có đủ 3 máy (đã đối chiếu data.json); chỉ đời 1 (chưa có Siege Ram / Onager / Heavy Scorpion...).
- **Tự vận hành, không người lái**: mỗi máy là một đơn vị `AoeUnitEntity` như lính (thuộc chủ, chọn bằng khung, ra lệnh đi/giữ/theo, tính 1 pop, có trứng + thẻ triệu hồi + biểu tượng). AI riêng `SiegeAttackGoal`:
  - Ram: chỉ đánh công trình; tự đi sát tường rồi húc mỗi 5s (150 sát thương/đòn). Không đánh lính.
  - Mangonel: ném đá vòng cung (nổ bán kính ~2,6 block, không phá khối) vào lính kẻ địch hoặc công trình; tầm 24 block, tầm tối thiểu 8 (bị áp sát thì tự lùi). Đá gây 14 sát thương lính (giảm theo khoảng cách), 35 lên công trình.
  - Scorpion: bắn tên nỏ lớn thẳng, xuyên tối đa 4 mục tiêu; tầm 24; lên công trình chỉ 4/phát.
- **Công trình có máu**: lưu ở lõi (`OwnedBlockEntity.hp`, NBT "Hp"; chưa bị đánh = đầy). Máu theo data.json: TC 2400, House 550, Lumber/Mining/Mill 600, Barracks 1200, Archery/Stable/Siege Workshop 1500, Blacksmith/Market 1800, Monastery/University 2100. Hết máu thì SẬP: xóa mọi khối trong vùng chiếm (không rơi đồ), hiệu ứng nổ, mất lõi (bỏ chỗ ở/pop, gỡ hitbox), chủ nhận thông báo. Chỉ công trình của người bạn đã đặt **Enemy** trong menu Ngoại giao mới bị đánh (đòn vào công trình bạn/đồng minh/trung lập bị bỏ qua).
- **Thanh máu công trình**: hiện lơ lửng trên công trình bị hỏng (`client/BuildingBars`), ẩn khi còn đầy máu. Máu gửi qua gói hitbox (`HitboxSync.Box.frac`) khi công trình bị đánh (gộp tối đa mỗi 0,5s).
- **Ra lệnh**: (1) tự động — thế AGGRESSIVE, không đang lệnh MOVE: máy tự tìm công trình kẻ thù gần nhất (Ram 24 block, máy bắn trong tầm). (2) Thủ công — ở màn hình chỉ huy chọn máy rồi **chuột phải lên công trình kẻ thù** (lệnh mới `GroupOrder.ATTACK_BUILDING`); lính khác trong nhóm chỉ đi tới gần. Chuột phải lên lính địch (lệnh ATTACK cũ) hoạt động như trước (Ram bỏ qua vì không đánh lính). Gói mạng đổi → `ModNetwork.VERSION` 15→16 (server/client phải cùng bản).
- **Model**: `client/SiegeModel` (3 model dựng bằng khối hộp, một texture chung `textures/entity/siege.png` 128x128 sinh bởi `tools/gen_siege_art.py`). Hoạt họa: bánh xe quay theo quãng đường, Ram: khúc gỗ đung đưa khi đang đánh, Mangonel: cần ném vung lên khi bắn, Scorpion: dây nỏ giật. Biểu tượng 32x32 (previews/siege_icons.png).
- **Cần xem trong game (rủi ro lớn nhất)**: (1) KHÔNG xem được model từ sandbox — hình dạng, tỉ lệ, hướng mặt (đầu xe quay ra -z), góc vung cần ném (dấu xRot có thể ngược), bánh xe có xoay đúng chiều/có lệch trục; texture có bị lệch UV không (vùng sắt/dây/đá tại v=64/80/96); (2) đá Mangonel rơi có đúng chỗ (đường bay tính bằng mô phỏng có lực cản 0,99 và trọng lực 0,03 của Snowball vanilla; chưa kiểm thực tế, sai lệch thêm ±0,8 block cố ý); đá có bị chặn giữa đường bởi tán lá/rừng v85; (3) Ram có tìm được đường tới tường công trình (đích là điểm cách mặt hitbox 1 block, chỗ đó phải đi được; công trình nằm sát rừng/vách có thể kẹt → máy bỏ mục tiêu 5 giây rồi tìm lại); (4) công trình sập có xóa hết khối, lõi biến mất, barrier không sót, không treo server với công trình lớn (TC 11x10x11 ~1,2k khối); lớp đất nền dưới sàn không bị xóa; (5) thanh máu công trình có hiện/đúng hướng/nhấp nháy; (6) tên đạn: Snowball vẽ ra viên cobblestone? (client chỉ biết `Snowball` vanilla + item đã đồng bộ); mũi tên nỏ có xuyên đúng, có cắm đầy đất; (7) hit sau khi chủ rời game: máy vẫn thuộc chủ nhưng `isEnemy` dùng UUID chủ nên vẫn hoạt động; (8) civ bonus theo tag (`siege`, `siege_ram`...) chưa có civ nào dùng; (9) unit bar HP của máy khi chọn (dùng chung cơ chế lính).
- Ảnh kiểm tra từ sandbox chỉ có: công trình Siege Workshop (render khối) + 3 biểu tượng. Model 3D và animation CHƯA có ảnh.
- Giới hạn đã biết: lính thường KHÔNG đánh được công trình (chỉ máy công thành); chưa có sửa chữa công trình (Villager repair); Ram không đánh lính (kể cả khi bị tấn công); Ram/Mangonel/Scorpion chưa nâng cấp (Siege Ram, Onager, Heavy Scorpion, Siege Engineers, Capped Ram...); chưa có Siege Tower/Bombard Cannon; công trình trung lập (không chủ, trang trí) không đánh được; công trình đã đặt trước v86 (chưa có "Hp") vẫn đánh được bình thường (xem như đầy máu); công trình đang xây (công trường) không đánh được; đá nổ KHÔNG gây sát thương lên lính của chính chủ/đồng minh (khác AoE2, đỡ phiền); không có vùng chết (min range) cho Scorpion.

## v87 — Imperial siege: Capped/Siege Ram, Onager/Siege Onager, Heavy Scorpion, Bombard Cannon + model siege làm lại (CHƯA TEST — chưa biên dịch với Minecraft thật, chưa xem model/animation trong game)
- **Nâng cấp ở Siege Workshop** (cùng cơ chế Techs.up như nâng cấp lính; máy cũ trên map tự đổi): Capped Ram (Castle; 300 thức ăn, 50s), Siege Ram (Imperial; 1000 thức ăn, 75s), Onager (Castle; 800 thức ăn 500 vàng, 75s), Siege Onager (Imperial; 1450 thức ăn 1000 vàng, 150s), Heavy Scorpion (Imperial; 800 thức ăn 750 gỗ, 50s). Chuỗi: Battering→Capped→Siege Ram; Mangonel→Onager→Siege Onager; Scorpion→Heavy Scorpion. Số liệu lấy từ data.json ở bước dữ liệu — nên đối chiếu lại.
- **Bombard Cannon**: huấn luyện trực tiếp ở Siege Workshop (225 gỗ + 225 vàng), chỉ có khẩu pháo (không người đẩy), tự vận hành như các máy khác. Tầm 41 block, tầm tối thiểu 13, đạn nổ bán kính 1,5 (sát thương lên lính 22, lên công trình 95), nạp đạn 130 tick; bắn có khói/lửa/âm nổ và nòng giật lùi. Đạn là Snowball vanilla mang item `siege_cannonball` (đạn pháo đen) — Mangonel dùng `siege_boulder`.
- **Hạn chế theo civ** (data.json): Britons thiếu Siege Onager, Siege Ram, Bombard Cannon; Mongols thiếu Bombard Cannon; Franks thiếu Siege Onager, Siege Ram; Byzantines thiếu Heavy Scorpion, Siege Onager.
- **Model làm lại hoàn toàn**: 9 model (ram x3, onager x3, scorpion x2, bombard) sinh bởi `tools/siege_models.py` → `client/SiegeModels.java` (đừng sửa tay), texture mới 128x216 (`tools/siege_tex.py`: gỗ/sắt/dây/đá/đồng/vải/sắt đen). Bánh xe có nan hoa 8 mảnh vành; vải cờ nhuộm theo màu team vanilla của chủ (`Entity.getTeamColor`, trắng → đỏ); Ram: khúc gỗ trượt tới lui khi đang đánh; Onager: cần ném nằm ngửa → quật lên khi bắn, đá biến mất lúc ném; Scorpion: hai nửa dây nỏ bật về trước, mũi tên ẩn lúc bắn; Bombard: nòng giật lùi 5px. Biểu tượng 32x32 dựng từ chính model 3D.
- Ảnh từ sandbox (previews/siege_*.png) là render bằng bộ rasterizer Python tự viết trên đúng texture + đúng dữ liệu khối, không phải Minecraft: hình dạng chắc chắn đúng dữ liệu, nhưng ánh sáng/bóng/UV thực tế trong game có thể khác chút.
- **Cần xem trong game**: (1) model có dựng được không (LayerDefinition 128x216, ~150 khối/model, tên part trùng với SiegeModel); khối có kích thước lẻ → UV có thể lệch nửa pixel; (2) hướng xoay: đầu xe có ra -z, cần ném quật có đúng chiều (dấu xRot), dây nỏ có bật đúng; (3) vải cờ có nhuộm đúng màu đội, không bị vẽ 2 lần; (4) bánh xe quay đúng chiều/tốc độ; (5) Bombard: đạn bay đường thẳng hơn (góc 14°) có đáp gần điểm ngắm không, có trúng công trình, khói/âm có quá to; tầm 41 block có quá xa (chunk chưa tải); (6) Onager/Siege Onager tầm 27, nổ 3,2/3,9 block có quá mạnh; (7) nâng cấp: máy cũ có đổi sang bản mới (giữ máu, chủ, thế); (8) tiêu hao: SiegeModels.java ~135KB — mỗi phương thức dưới giới hạn 64KB bytecode của JVM (đã ước lượng, chưa kiểm).
- Giới hạn đã biết: chưa có Siege Engineers (giảm giá/tầm), chưa có Siege Tower, civ bonus (Franks/Byzantines...) chưa tác động lên máy công thành; Bombard Cannon không thể bắn lên mục tiêu rất gần; item `siege_boulder`/`siege_cannonball` xuất hiện trong creative tab (chỉ để hiển thị đạn).

## v88 — Fog giai đoạn 2 (tầm nhìn đồng minh) + HUD gọn kiểu RoN + bụi quả mới + sửa camera/UI + hiệu ứng làm việc (CHƯA TEST — chưa biên dịch với Minecraft thật)
- **Sửa v87 lúc biên dịch**: `BuildingHealth` (instanceof thừa) và `MonkConvertGoal` (`setTarget` chỉ có ở Mob) — đã sửa ở bản v87 gửi lại.
- **Camera RTS không kéo xuống được**: mép dưới màn hình trước chỉ nhạy trong 3px cuối (cửa sổ có viền / thanh tác vụ không bao giờ chạm tới); nay dùng cùng vùng như mép trên (>= 14px, tăng dần tốc độ). Nếu vẫn không được, dùng S / mũi tên xuống. Cần thử: cửa sổ (windowed), toàn màn hình, độ phân giải/GUI scale khác nhau; vùng 14px có đè lên nút/ bảng dưới không.
- **Nút "Age of Empires II" ở màn Create New World**: dời từ (6,6) xuống (6,30) (dưới thanh tab Game/World/More) và thu hẹp theo bề rộng cửa sổ (54-150px) để không đè thanh tab và cột nội dung (rộng ~210px). Cần xem ở các GUI scale (nhất là 3-4, cửa sổ nhỏ): có đè ô nhập tên world / nút nào không (nếu đè, báo mình kích thước).
- **HUD gọn kiểu RoN** (chỉ client, `CommandScreen` + `ResourceHud` + `UnitBars`):
  - Bảng lệnh dưới CHỈ hiện khi đang chọn lính / công trình (hoặc đang mở menu Build, đặt công trình, đặt điểm tập hợp). Không chọn gì: chỉ còn dải nhỏ ba nút (Build, Diplomacy, Idle) cạnh minimap, nên khung chat góc dưới trái không bị che. Phần nút lệnh được ẩn bằng `visible=false`; vùng bấm của bảng cũng thu lại.
  - Gợi ý phím (dòng chữ dài ở trên) chỉ hiện 14 giây đầu sau khi mở màn chỉ huy (hoặc khi đang đặt công trình).
  - Thanh tài nguyên thu nhỏ còn một dải mỏng (icon 12px, số, dân số, tên Age); bỏ dòng "Play style" và dòng Age riêng.
  - Thanh máu trên đầu: 3px, không số, không vạch chia (số máu vẫn xem ở bảng thông tin / khi rê chuột). Thanh mang tài nguyên của dân làng: biểu tượng tài nguyên 8px + thanh mảnh 1px; tiến độ làm việc: ô xanh nhỏ + thanh mảnh. Thanh máu 3D khi đóng bảng chỉ huy cũng nhỏ hơn (0,6 block).
  - Cần xem: bảng có hiện/ẩn đúng lúc chọn/bỏ chọn, nút Build/Idle còn bấm được khi không chọn gì, popup Build vẫn mở bình thường (đặt phía trên dải nút), icon nhỏ có đọc được, kích thước chữ trên GUI scale lớn.
- **Fog giai đoạn 2 — chia sẻ tầm nhìn đồng minh**: mỗi giây server (`AllyVisionEvents`, gói mạng mới `SyncAllyVision`; `ModNetwork.VERSION` 16→17, server/client phải cùng bản) gửi cho từng người chơi vị trí người chơi/lính/dân làng/công trình xong của ĐỒNG MINH THẬT SỰ (cả hai cùng đặt Ally) trong cùng thế giới; client thêm chúng làm nguồn nhìn (cùng bán kính như của mình) nên sương mù, minimap và việc ẩn/hiện thực thể đều mở theo. Thưa hóa: một nguồn mỗi ô 6x6 block / loại, tối đa 700. Đồng minh bị bỏ/hủy: gửi một gói rỗng để xóa vùng nhìn. Chưa thử với nhiều người (chỉ lập luận từ code). Giới hạn: vùng đồng minh nhìn ở chunk client chưa tải thì không ghi nhớ địa hình (chỉ mở sương mù); Town Watch/Patrol của đồng minh không cộng vào; không có "bóng ma" công trình.
- **Bụi quả**: mô hình khối mới (8 cụm lá chồng nhau, to hơn một ô — nhô ra ngoài khối tới 3px, cao 16px — kèm ~20 quả đỏ 2x2x2 gắn quanh), texture lá mới (`berry_leaf`, `berry_leaf_dry`, `berry_fruit`, cutout). Bản cạn quả: chỉ 4 cụm lá úa vàng, không quả. Icon vật phẩm `berry_bush.png` vẽ lại (bụi tròn có bóng). Hitbox đổi 2..14 → 0..16 (cao 15). Ảnh xem trước từ sandbox (`previews/bush.png`) là render Python, không phải Minecraft: cần xem: model có hiện đúng (render_type cutout, các mặt không bị biến mất do culling), phần nhô ra ngoài ô có bị cắt/tối (ánh sáng lấy theo ô chính), nó có đè lên khối bên cạnh, hạt khi phá, và tốc độ khung hình với nhiều bụi (mỗi bụi ~30 khối con).
- **Hiệu ứng dân làng**: hái quả riêng (tiếng hái quả, mảnh bụi quả, quả bay ra, ánh vui vẻ); xây dựng: dân làng gõ búa dày hơn (mỗi 6 tick thay vì 10; thêm tia lửa), công trường có bụi lơ lửng ở tầng đang xây, mảnh vật liệu bắn lên khi mỗi tầng được đặt, âm thanh đặt theo loại khối, và khi xong có tiếng "level up", vòng bụi quanh chân, pháo hoa nhỏ trên nóc. Cần xem: mật độ hạt có quá nhiều/lag với nhiều công trường, âm thanh có ồn.

## v89 — Góc nhìn RoN + lưới biểu tượng công trình cho dân làng (CHƯA TEST — chưa biên dịch với Minecraft thật)
- **Camera RTS**: góc cúi 55° → 33° (thấp như RoN / AoE2: ruộng thành hình thoi ~2:1, thấy mặt bên công trình), vào camera luôn ở góc chéo 45° (yaw = 45 + 90k gần hướng người chơi nhất; Q/E xoay trơn, Alt+←/→ xoay 90° vẫn như cũ), khoảng cách mặc định 48 → 44. FOV 38° không đổi. Hệ quả cần xem: (1) ở sườn đồi/núi sau lưng điểm nhìn camera có thể nằm trong khối (không có va chạm camera) → thấy xuyên mặt trong; nếu khó chịu mình sẽ nâng camera theo địa hình; (2) công trình cao che nhau nhiều hơn; (3) khung nhìn xa hơn về phía trước (mép trên màn hình chiếu xuống đất ~60 block sau điểm nhìn) có thể chạm biên chunk đã tải / vùng vẽ fog tối đa ±110 block; (4) kéo bản đồ Alt+chuột trái, cuộn mép màn hình, khung camera trên minimap: công thức dùng chung nên chỉ cần xem có lệch không; (5) cảm giác tốc độ di chuyển camera.
- **Thanh build của dân làng**: khi chỉ chọn dân làng (không lẫn lính), bảng dưới hiện lưới biểu tượng TẤT CẢ công trình hiện có (ô 26px, 2 hàng; cửa sổ hẹp thì ô 19px, 3 hàng) — biểu tượng chính là icon isometric render từ mẫu khối của từng công trình (cùng icon vật phẩm 16x16, `gen_buildings.make_icon`). Bấm một ô = vào chế độ đặt công trình (như chọn trong menu Build cũ): ô mờ đen = chưa đủ Age, ô đỏ nhạt = thiếu tài nguyên, ô đang đặt viền xanh; rê chuột ra chú thích (tên, giá, kích thước, Age cần). Cột bên cạnh có nút Stop và Farm; nút Build cũ ẩn khi lưới hiện (vẫn dùng được khi không chọn dân làng, ví dụ Creative). Không có phím tắt QWERT như RoN vì Q/E đang là xoay camera. Cần xem: lưới có vừa bảng dưới ở các GUI scale, icon 16x16 phóng 1,25x có đủ rõ để phân biệt các công trình (nhiều công trình icon hơi giống nhau do render nhỏ), bấm xong có vào chế độ đặt, nút Stop/Farm có hoạt động.

## v90 — Castle, Trebuchet, unique unit vào Castle, dòng tháp (Watch/Guard/Keep/Bombard), tech University còn lại (CHƯA TEST — chưa biên dịch với Minecraft thật; chỉ có javac kiểm cú pháp, không lỗi ngoài thiếu class Minecraft)
- **Castle** (Castle Age, 650 đá, HP 4800; v91 làm lại chi tiết: 21x32x21, ~3000 khối, 80 tick/lớp): 4 tháp góc tròn + tường rèm dày 2 có lỗ châu mai, cổng chính có lưới sắt, tòa chính giữa chóp xanh, cờ màu đội. Lõi ở giữa tòa chính. Huấn luyện: Trebuchet (200 gỗ 200 vàng, 50s), Longbowman (35g/40v, 18s), Mangudai (55g/65v, 26s), Throwing Axeman (55 thức ăn/25v, 13s), Cataphract (70 ăn/75v, 20s) — mỗi civ chỉ thấy unit unique của mình (civ khác bị ẩn, id nằm trong `lacks`). Nâng cấp Elite ở Castle (Imperial): Elite Longbowman 850F/850G, Elite Throwing Axeman 850F/550G, Elite Cataphract 1200F/800G, Elite Mangudai 1100F/675G.
- **Tháp**: Watch Tower (Feudal, 125 đá + 35 gỗ, HP 850), Guard Tower (cần tech Guard Tower, HP 1500), Keep (cần tech Keep, HP 2250; Mongols/Franks không có), Bombard Tower (cần tech Bombard Tower, 125 đá + 100 vàng, HP 2220; chỉ Byzantines có). Mỗi tháp là công trình RIÊNG (xây mới sau khi nghiên cứu tech), KHÔNG nâng cấp tại chỗ công trình cũ như AoE2. Khác AoE2: không có garrison nên số mũi tên là mức cân bằng riêng.
- **Tự bắn** (`BuildingDefense`, tick ở lõi mỗi 5 tick khi hết hồi chiêu 40 tick): chọn kẻ thù gần nhất (lính/dân/người chơi của chủ ĐÃ đặt ENEMY trong menu ngoại giao, và quái vật vanilla) trong tầm 26-30 block; bắn `TowerArrow` (Arrow vanilla chỉ trúng kẻ thù). Watch/Guard 1 mũi, Keep 2, Castle 3 (từ 4 tháp góc thay nhau); sát thương = sát thương AoE2 (5/7/8/11) x0,75. Bombard Tower: đạn đại bác nổ 1,8 block mỗi 6s, tầm tối thiểu 8. Tầm tối thiểu 2,5 block tính từ mép công trình (Murder Holes bỏ).
- **Trebuchet** (Castle): tầm 54 block, tầm tối thiểu 14, nổ 2,4, 175 sát thương công trình, nạp 10s, HP 84, chậm (0,15). Bắn lính lệch nhiều (jitter 3,2). Model mới (`siege_models.trebuchet`, khung chữ A, hộp đối trọng, cần dài + gáo), dùng cùng hoạt họa cần ném như Onager (xRot -1,3 → quật). Chỉ có dạng "đã dựng", không có chế độ đóng gói/mở như AoE2.
- **Tech University** (giá/thời gian theo data.json; Age + tech tiên quyết nhớ theo AoE2 DE — CHƯA kiểm chứng): Masonry (Castle, 150F 175W) +10% máu công trình; Architecture (Imperial, 300F 200W, cần Masonry) +10% nữa; Guard Tower / Keep / Bombard Tower (mở khóa công trình; Keep cần Guard Tower, Bombard cần Chemistry); Arrowslits (+1 sát thương mũi tên tháp, không áp lên Castle); Murder Holes (200F 100 đá, bỏ tầm chết); Siege Engineers (500F 600W: máy công thành tầm xa +3,4 block tầm và mọi máy +20% sát thương công trình). Đã có từ trước: Ballistics, Treadmill Crane, Chemistry. KHÔNG làm: Fortified Wall (mod chưa có tường/cổng), Heated Shot (chống tàu = hải quân), Hoardings/Sappers (là tech của Castle chứ không phải University).
- **Hạn chế civ** (data.json): Britons thiếu Bombard Tower; Mongols thiếu Architecture, Treadmill Crane, Arrowslits, Keep, Bombard Tower; Franks thiếu Keep, Bombard Tower; Byzantines thiếu Masonry, Architecture, Siege Engineers. Tòa chưa nghiên cứu / civ không có: ô xây mờ đen + dòng đỏ giải thích; server cũng chặn.
- **Cần xem trong game**: (1) biên dịch (đặc biệt `BuildingDefense`, `TowerArrow` — Arrow(Level,x,y,z), `SiegeBoulder` constructor mới dùng Snowball(Level,x,y,z)); (2) Castle/tháp có thật sự bắn (ticker chạy cho lõi `defends()`), tên có trúng kẻ thù mà không trúng quân mình, độ lệch tên/độ rơi ở tầm 26-30; (3) xây Castle 19x25x19 (layerTicks 120): dây leo `vine` trong tháp có bị rụng khi đặt (dây chỉ đặt cạnh khối đá đúng hướng); công trình có chỗ đặt đủ phẳng (19x19); (4) thanh máu Castle; (5) bảng Castle có đủ ô (Trebuchet + unique của mình + Elite), icon Trebuchet; (6) Trebuchet bắn 54 block: đạn có tới nơi (chunk chưa tải), có quá mạnh/yếu; (7) Masonry/Architecture đổi máu tối đa — công trình đang sẵn có giữ nguyên số máu hiện tại nhưng trần tăng; (8) lưới build của dân làng giờ có 18 công trình: có vừa bảng không; (9) Keep/Bombard chỉ hiện ở civ có; (10) Elite unit của civ khác đã ẩn; (11) Imperial Age cần 2 loại công trình Castle Age: nay có thêm Castle.
- Giới hạn đã biết: không garrison (không nhét lính vào Castle/tháp), không Hoardings/Sappers/unique tech/Conscription-style, Castle không phát hiện địch đang chiếm, tháp không đánh công trình, tường/cổng chưa có (nên không có Fortified Wall), chưa nâng cấp tháp tại chỗ.

## v91 — Castle làm kỹ hơn (CHƯA TEST trong game)
- Làm lại hoàn toàn mẫu Castle (`tools/castle_building.py`): 21x32x21; chân vát bậc đá + trụ chống (buttress) quanh tường; gạch trộn (mossy/cracked/cobble) và dải đá chạm; 4 tháp góc tròn có gờ đỡ machicolation (bậc úp + lỗ ném song sắt), lỗ châu mai, khe bắn tên, cửa vào từ sân, cột cờ đỉnh vàng + cờ nheo xanh; tường rèm có sàn đi bộ + lan can + cầu thang đá hai bên; nhà cổng cao hơn tường có vòm chạm, lưới sắt, đèn treo, 3 cờ xanh, cầu gỗ phía trước; tòa chính nhiều tầng (dải đá, cửa sổ kính + song sắt, cửa chính vòm), lầu nhỏ có cửa sổ trên nóc + chóp xanh nhọn đỉnh vàng, cờ xanh treo quanh; sân: lát đá, giếng có mái, cọc tập, thùng, rơm, cột đèn; ngoài tường: bụi cây, hoa.
- Cần xem: (1) `water_cauldron`, `gold_block`, `chiseled/cracked_stone_bricks` ghép đúng (preview Python không vẽ gold đúng màu); (2) `layerTicks` 80 x 32 lớp ≈ 2 phút; (3) chân vát (stairs) có tạo vật cản nhỏ quanh công trình làm khó lính đi vào/ra không; (4) vùng 21x21 phải phẳng mới đặt được (Castle chiếm nhiều chỗ hơn v90).

## v92 (UNTESTED - no Gradle/Minecraft in sandbox)
- Black fields: crop models now `render_type: cutout` (transparent pixels were drawn black).
- Clicking: RTS ray passes through leaves/bushes; own buildings are picked by their hitbox (easier clicks).
- Villager "teleporting": the anti-stuck push-out used the bounding square of a building (not the real footprint) and fired after 5 s; now uses the real hitbox and 8 s.
- Tech menus show only the next tech of each chain (researched / locked-by-chain / other civ's / far-future hidden; only the next Age).
- Command buttons are icons (hover = name + description); single-unit panel shows icons for HP, attack, melee armor, pierce armor, speed, range. Melee and pierce armor currently show the same value (the mod has one armor stat).
- Work reach 5 blocks (RoN value). RoN's visual details could not be read online (source not reachable).

## v93 (UNTESTED)
- Auto-work: when a Lumber Camp / Mining Camp / Mill finishes, the villagers that built it switch to lumberjack / gold (else stone) miner / food gatherer and work on the nearest matching resource within 24 blocks of the building. Nothing happens if no resource is in range.

## v94 (UNTESTED)
- Builders now walk up to ~1 block from the real footprint edge (was ~3-4 blocks from the bounding square) and hammer from there; look at the footprint centre.

## v95 (UNTESTED)
- In RTS worlds NO player model is rendered (RenderPlayerEvent.Pre cancelled for every player), like RoN.

## v97 (UNTESTED)
- Right-click ground with villagers: only resources within 1 block of the clicked block count; natural stone only if the clicked block itself is exposed stone. Leaves click still finds the trunk below. Plain ground = walk there (no more stone mining).
- Hunting: the villager hunts the exact animal clicked (huntTargetId); the client picks the animal closest to the mouse ray, not closest to the camera.
- Construction sites: the footprint is drawn as a yellow grid on the ground and right-clicking anywhere in the site volume with villagers selected sends them to build.

## v98 (UNTESTED) - control polish
- Own building under the cursor gets a bright 3D outline (hover).
- Minimap: hold left button and drag to move the camera.
- Ctrl+click a unit = select all of that type on screen (same as double-click).
- Box select with soldiers and villagers mixed keeps only soldiers (Shift keeps all).
- Esc deselects first; a second Esc leaves the screen.

## v99 (UNTESTED) - RoN controls (from DeepWiki's RoN docs)
- V = select idle villagers (was "."), Backspace = deselect all, "," and "." = rotate camera 90 degrees, Ctrl+D = selected villagers return carried resources to the nearest stockpile (plain D stays camera-right).
- Context icon next to the cursor: sword over enemies, bow over huntable animals, hammer over own construction site, axe / pickaxe / hoe / rod over resources (villagers selected).
- Not done: Shift-queued commands, attack-move, follow other units, repair, Tab cycling, hotkeys Q-Y on the command card (they clash with WASD camera).

## v100 (UNTESTED) - RoN work effects (only what RoN's public docs state; visuals/animations/sounds are not documented there)
- Gather progress bar is drawn on the block being worked (yellow) instead of over the villager's head (new synced work block).
- Chopping a log makes connected logs above fall (FallingBlockEntity, no item drops); they land as blocks that can be chopped again.
- Foundation (template layer y=-1) is placed the moment a building is placed; the upper layers still need builders.

## v101 (UNTESTED) - scaffolding
- Ground gaps under a building deeper than 3 blocks (up to 8, was refused as "steep") are filled with vanilla scaffolding columns when the site is placed. On completion the edge columns become a cobblestone plinth and the inside is cleared; cancelling removes all scaffolding. Gaps of 1-3 blocks still get dirt.
- Check: place a building on a steep slope, make sure scaffolding does not fall / break (placed with distance 0 on solid ground).

## v102 (UNTESTED) - villager build menu icons
- New 32x32 building icons (isometric render of each building with a dark outline) in textures/gui/building/<id>.png, generated by gen_buildings.py.
- Villager build grid: cells 38px (icon 32px, drawn 1:1), 2 rows; falls back to 32 / 26 / 22px cells on narrow windows. Build popup (B) cells are 38px too. Bottom panel is 80px tall (was 62).

## v103 (UNTESTED) - villager stutter
- Goals no longer call navigation.stop() when they end (a new move order given while a villager was working got cancelled one tick later, so the villager froze).
- Path re-creation every 8-12 ticks (restarted movement -> stutter) replaced by VillagerUnit.moveToSmart: new path only when the goal changes by >2 blocks, the path is finished, or after 4 s.

## v104 (UNTESTED)
- Lumberjacks / miners ignore blocks inside any building footprint, construction site or the plinth/scaffolding area just below (AreaRegistry.isInsideBuilding); also used by click-to-gather and AutoWork.
- Builders: "near" radius 2.4 (was 1.9); if they cannot get closer (nav done, within 5 blocks) for 1.5 s they count as working; site builder count also includes villagers in ACT_BUILDING and a 2-block wider search. Fixes "Construction paused".
- Each player starts with 1 Scout Cavalry (MapEvents.setUpStart).
- Chat: T or / in RTS mode opens chat, closing returns to the command screen (first typed char swallowed).

## v105 - HUD kiểu RoN (UNTESTED)
- ResourceHud: cột dọc góc trên trái; mỗi hàng = icon | số lượng | ô nhỏ số dân đang thu (food/wood/gold/stone), hàng dân số (ô nhỏ = dân rảnh), tên Age. Kiểm tra số dân thu đổi khi đổi nghề / giao việc.
- CommandScreen: bỏ thanh nền to. Thẻ 24px ở góc dưới trái: dân làng = lưới 6x3 icon công trình (icon tự vẽ trong textures/gui/bicon) + nút Stop/Farm; lính = lưới lệnh 3x3; công trình = lưới huấn luyện/nghiên cứu (tối đa 9 cột x 3 hàng).
- Khung thông tin bên phải thẻ: tên trên chân dung, thanh máu dưới chân dung, ô chỉ số (attack, range, armor melee/pierce, speed, hp), ô mang đồ + rương (bấm = đem về kho, như Ctrl+D). Nhiều đơn vị: mỗi loại 1 ô icon + số lượng + tổng máu. Công trình: icon công trình, hàng đợi 16px, thanh tiến độ.
- Cột nút mép phải trên: Build (B), Diplomacy, Idle (V, huy hiệu số), Rally (khi chọn công trình huấn luyện).
- Menu Build (B) neo trái phía trên thẻ. Không chọn gì: chỉ còn cột nút phải + minimap.
- Cần thử: click xuyên qua vùng UI (overUi), đặt công trình khi click gần thẻ, hover tooltip ô lưới, hàng đợi (click ô = hủy), màn hình hẹp (ô mang đồ tự ẩn nếu chạm minimap), chế độ không-RTS vẫn dùng được 3x3 lệnh.
- Chưa có phím tắt chữ cái trong ô (WASD/Q/E đang dùng cho camera); chỉ B, V, Ctrl+D như cũ.

## v106 (UNTESTED)
- Train / nghiên cứu thỉnh thoảng không ăn: server từng bỏ im lặng lệnh nếu người chơi (không phải camera) cách công trình > 40 block; nay 400 block. Ô bị khóa / thiếu tài nguyên giờ báo lý do trên action bar. Thử: kéo camera xa rồi bấm train / nâng cấp liên tục.
- Dân làng: VillagerModel tự giơ dụng cụ lên rồi giáng xuống liên tục khi ACT_WORKING (rìu / hoe / cuốc) và ACT_BUILDING (xẻng; dựng ruộng vẫn hoe), thân hơi cúi. Tay cầm tự đổi theo hoạt động (refreshTool mỗi 5 tick). FarmBuildGoal giờ đặt ACT_BUILDING. Thử: nhịp tay có khớp tiếng / hạt (chu kỳ 8 tick làm việc, 12 tick xây), thanh tiến độ ruộng.
- Cừu: lúc vào game có 8 cừu quanh Town Center (bán kính 10-12 block, hai cụm, đúng màu người chơi). Thú hoang / gia súc tự sinh trong bán kính 52 block quanh mỗi khu xuất phát bị chặn (SpawnEvents) và dọn thú sẵn có khi tạo khu. Thử: chunk quanh TC mới có thật sự không còn heo / bò / hươu, và cừu có đi lạc xa không.
- HUD đặt công trình: bỏ dòng chữ dài, chỉ còn một dòng ngắn trên cùng + chip cạnh con trỏ (icon + giá từng loại, đỏ nếu thiếu). Menu B chỉ còn lưới icon 6 cột (không tiêu đề).
- Camera: pitch 45 độ, FOV 24 (gần trực giao), yaw 135 lần đầu vào, zoom theo chiều cao vùng nhìn 16..90 block (mặc định 34), tắt sương mù khi ở camera RTS, giới hạn độ cao camera theo build height. KHÔNG phải ma trận trực giao thật như RoN và chưa có ẩn lá quanh đơn vị. Thử: zoom xa nhất có bị cắt / mờ không, tốc độ cuộn mép, minimap khung nhìn.

## v107 (UNTESTED)
- Ruộng đặt ở đâu cũng được (RTS): bấm nút Farm -> ghost 5x5 theo con trỏ (xanh = được, đỏ = không), bấm trái để đặt, chuột phải / Esc hủy; dân làng đang chọn gần nhất sẽ đi dựng, trừ 60 gỗ khi đặt (hoàn lại nếu quá hạn). Không còn cần Mill / Town Center bên cạnh.
- Điều kiện chỗ đặt (FarmPlots.checkCenter, dùng cả client và server): lệch độ cao tối đa 2 block, không đè nước / thân cây / khối có block entity, phía trên thoáng, không trùng ruộng đang giữ chỗ, không nằm trong công trình. Chỗ thấp được đắp đất khi dựng. Thử: đặt trên cát, đồi dốc nhẹ, sát nước, sát rừng, hai ruộng sát nhau.
- Gói mới RtsFarm (id thêm vào cuối danh sách đăng ký trước SetRally => client và server phải cùng bản mod).
- Lệnh BUILD_FARM cũ (tự tìm chỗ cạnh Mill / TC) vẫn còn cho chế độ không-RTS.

## v108 (UNTESTED)
- Đặt công trình / ruộng không trừ tài nguyên: nguyên nhân là người chơi ở chế độ Creative, mà code coi Creative là miễn phí. Nay trong chế độ RTS, Creative vẫn phải trả tài nguyên, phải chọn dân làng để xây, kiểm tra Age / civ / tech và bị giới hạn dân số (PlayStyleData.freeBuild chỉ miễn ngoài RTS). Huấn luyện đơn vị vốn đã trừ tiền; chỉ vẫn bỏ qua điều kiện Age khi Creative (để test).
- Thử: ở Creative và Survival, đặt House => gỗ giảm 25 và hiện ngay trên HUD; hủy công trình => hoàn lại; đặt ruộng => trừ 60 gỗ; train đủ dân tới trần => bị chặn.

## v109 (UNTESTED)
- Ruộng không đặt được: nới điều kiện (lệch độ cao tối đa 3, cho đè cỏ / hoa), FarmPlots.check trả về LÝ DO và hiện ngay dưới chip cạnh con trỏ (đỏ) + trên action bar khi server từ chối. Nếu vẫn không đặt được, ghi lại dòng lý do đó. Server còn kiểm tra không trùng ruộng / công trình ở 5 điểm.
- Minimap kiểu RoN (camera RTS): vuông, cố định cả bản đồ (không chạy theo camera nữa => bấm vào không còn làm bản đồ "nhảy"), bắc ở trên, kích thước theo chiều cao màn hình (112-168px), công trình là ô vuông tối thiểu 5px, đơn vị chấm 3x3 viền đen (chọn = viền trắng), khung camera trắng. Ngoài camera RTS vẫn dùng minimap thoi cũ. Texture 256px, dựng lại mỗi 1 giây.
- Bấm minimap tới chỗ xa: RtsRecenter trước đây bị server bỏ nếu > 150 block hoặc chunk chưa nạp => camera nhìn vào chỗ trống. Nay server nạp chunk đích (trong biên bản đồ), camera bay thẳng tới độ cao mới. Thử: bấm góc đối diện bản đồ, xem có thấy địa hình ngay không, có bị giật độ cao không.
- Dân làng thu hoạch xong đứng im: (1) nông dân đang giữ lúa mà ruộng chưa chín giờ nộp trước rồi mới chăm lúa; (2) nếu đường đi tới điểm nộp kết thúc mà chưa tới mép công trình thì sau 1,5 giây coi như tới nếu đã sát (<= nửa cạnh + 7 block), còn không thì bỏ điểm nộp đó 30 giây để thử điểm khác; (3) không có điểm nộp nào => báo trên action bar (message.aoe2.villager.nodrop) thay vì đứng im lặng. Nếu vẫn đứng im, xem tin nhắn action bar nói gì.

## v110 (UNTESTED)
- Lá cây không còn làm đặt móng báo "vướng": BuildingPlacement.check bỏ qua LEAVES trong khối xây (thân cây / log vẫn chặn); khi bắt đầu tầng 0 lá nằm trong khối xây bị dọn. Thử: đặt móng sát / dưới tán rừng; log vẫn phải báo vướng.
- Động vật, lính và dân làng tự né khỏi móng: mỗi 0,5 giây công trường bảo mọi sinh vật (trừ người chơi và thợ đang được lệnh xây chính công trường đó) đi bộ ra mép gần nhất + 2 block; sau ~1,5 giây vẫn kẹt thì bị dịch tới chỗ đó. Người chơi vẫn phải tự bước ra (có tin nhắn chờ). Thử: đặt móng đè lên bầy cừu / lính đang đứng yên / dân đang chặt gỗ; xem có đi ra gọn không, có bị kẹt vào tường / nước không.
- Zoom giống RoN hơn: mặc định gần hơn (vùng nhìn cao 22 block, trước là 34), zoom gần nhất 10, xa nhất 80. Dân, lính và thú to hơn 1,2 lần khi ở camera RTS (renderer scale; hitbox giữ nguyên). Thử: có dễ chọn bằng khung kéo không, bóng/ thanh máu có lệch không. Xe công thành (SiegeRenderer) chưa phóng to.
- Bỏ thanh tiến độ làm việc của dân (cả thanh vàng trên khối đang thu hoạch lẫn thanh xanh dưới chân). Vẫn giữ thanh máu và thanh lượng đồ đang mang; nói nếu muốn bỏ nốt thanh đồ mang.

## v111 (UNTESTED)
- Không còn ban đêm: DaylightEvents tắt gamerule doDaylightCycle khi server khởi động, đặt giờ về trưa (6000) và mỗi 5 giây kéo về trưa nếu ai đó /time set night. Thử: thế giới cũ đang đêm có sáng lại ngay không.
- Tech Barracks: Supplies (Feudal 150F 100G: dòng Militia -15 food, cả giá hiện trên thẻ), Gambesons (Feudal 100F 50G: dòng Militia +1 giáp), Squires (Castle 200F: bộ binh +10% tốc độ), Arson (Castle 150F 50G: CHƯA có hiệu ứng vì bộ binh chưa đánh công trình).
- Tech Archery Range: Thumb Ring (Castle 300F 250W: cung thủ + kỵ cung bắn nhanh 18%, chụm hơn), Parthian Tactics (Imperial 200F 250G: kỵ cung +2 giáp).
- Tech Stable: Bloodlines (Feudal 150F 100G: kỵ +6 máu), Husbandry (Castle 150F: kỵ +10% tốc độ, cả con ngựa đang cưỡi), Steppe Lancer (Castle 70F 40G, chỉ Mongols) + Elite Steppe Lancer (Imperial 900F 550G).
- Unique tech ở Castle: Britons Yeomen (cung thủ đi bộ +2 block tầm, tháp +2 sát thương) / Warwolf (Trebuchet nổ rộng 50%); Mongols Nomads (nhà bị phá giữ chỗ ở) / Drill (vũ khí Siege Workshop +50% tốc độ); Franks Bearded Axe (Throwing Axeman +2 tầm) / Chivalry (Stable huấn luyện nhanh 40%); Byzantines Greek Fire (CHƯA có hiệu ứng: chưa có tàu) / Logistica (Cataphract gây 25% sát thương lan).
- Giá / Age / civ nào thiếu tech: nhớ theo AoE2 DE, CHƯA kiểm chứng (không truy cập được aoe2techtree). Đã đặt: Franks không có Thumb Ring, Parthian; Britons không Parthian; chỉ Mongols có Steppe Lancer.
- Wall: Palisade Wall (Dark Age, 2 gỗ / đoạn, 250 HP) và Stone Wall (Feudal, 5 đá / đoạn, 1800 HP). Mỗi đoạn 2x2 block (= 1 ô AoE2). RTS: chọn dân, bấm nút tường trong menu B, bấm lần 1 = điểm đầu, rê chuột thấy dãy khung (xanh/đỏ từng đoạn), bấm lần 2 = đặt cả dãy (tối đa 40 đoạn, đi chéo thành bậc thang). Shift + bấm = nối tiếp từ cuối dãy. Chuột phải = bỏ điểm đầu / hủy. Hết tài nguyên giữa chừng thì dừng ở đoạn đó. Gói mới RtsWall (cuối danh sách đăng ký). CHƯA có Gate và Fortified Wall: tường kín sẽ chặn cả lính mình.
- Thợ xây xong một công trình tự sang công trường chưa xong gần nhất (14 block) của cùng chủ (như AoE2) — dùng cho dãy tường.
- Dân làng làm xong việc mà còn mang đồ (bị đổi sang rảnh, hết tài nguyên, xây xong...) tự đi nộp ở điểm nộp gần nhất. Lệnh đi bộ của người chơi thì không tự đi nộp. Đổi sang rảnh không còn làm mất đồ đang mang (chỉ đổi sang nghề khác loại tài nguyên mới mất).
- Mượt hơn: dân làng / lính / thú gửi vị trí mỗi 2 tick (trước là 3). Lệnh MOVE: lính không còn tự quay ra đánh giữa đường (nguyên nhân khựng), chỉ tính lại đường khi đích đổi / hết đường / lâu không tiến. Model: tư thế làm việc, ôm đồ, giương cung, thủ thế cận chiến đều chuyển dần trong ~5-6 tick (AnimBlend) thay vì giật; đi bộ có lắc vai nhẹ.
- Đơn vị bị công trình / cây / đồi che khỏi camera RTS hiện viền phát sáng màu đội (ClientOcclusion, tia mỗi 4 tick). Thử: số lượng lớn (100+ đơn vị) có tụt FPS không; viền có nhấp nháy khi đi sát mép nhà không.
- Tỉ lệ: giữ đơn vị x1.2 khi ở camera RTS (từ v110). Công trình là khối Minecraft nên không phóng được; cỡ công trình đã là bản thu nhỏ kiểu RoN.

## v112 (UNTESTED) — theo bản AoE2 DE mới nhất
- Bỏ Supplies (bản 04/2025, theo tổng hợp của cộng đồng trên Steam): dòng Militia giá gốc 50F 20G (trước 60F 20G). Arson xuống Feudal Age, 75F 25G.
- Franks (Update 185872, 22/09/2026, patch notes chính thức): bỏ Bearded Axe, thêm Ordonnance Companies (Castle Age, 400F 250G, 40s: Mounted Crossbowman rẻ hơn 40% vàng). Throwing Axeman tầm 3 -> 5 ô (mod: 9 -> 15 block), Elite 6 ô (+3 block). Chivalry 600W 500G, Imperial, 40s (theo aoe2insights).
- Mounted Crossbowman (Archery Range, Castle Age, 40W 65G, 40s — giá theo aoe2counterhub) cho Britons và Franks, thay Cavalry Archer; Mongols và Byzantines vẫn dùng Cavalry Archer.
- CHƯA làm: Heavy Mounted Crossbowman và Cranequins (+1 tầm, +2 vs bộ binh) vì không tìm được giá chính xác (trang fandom không truy cập được).
- Logistica khớp bản mới (chỉ còn trample, bỏ +6 vs bộ binh).

## v113 (UNTESTED)
- Heavy Mounted Crossbowman: đơn vị mới (55 HP / 8 tấn công AoE2 -> mod 29 máu, đạn 2.3; dùng chung nỏ + giáp của Mounted Crossbowman, ngựa giáp sắt, skin riêng). Nâng cấp ở Archery Range, Imperial. GIÁ NÂNG CẤP TẠM = Heavy Cavalry Archer (900F 500G 50s) vì không đọc được trang fandom — cần sửa khi có số đúng.
- Cranequins (Archery Range, Imperial, 300F 200G 70s, theo issue aoe2mc #2161 trích infobox wiki): Mounted Crossbowman / Heavy +4 block tầm (+1 ô), +0.6 sát thương đạn lên bộ binh (AoE2 +2). Chỉ Britons, Franks (thay Parthian Tactics); Mongols, Byzantines không có.
- v114: giá nâng cấp Heavy Mounted Crossbowman sửa thành 1000F 650G, 50s (theo ảnh chụp wiki fandom người dùng gửi).

## v115 (UNTESTED) — Oil Smithy (Britons)
- Đơn vị mới Oil Smithy, mượn từ *Empires: Dawn of the Modern World* (trang Empire Earth wiki chỉ ghi: vũ khí dã chiến của người Anh, huấn luyện ở Siege Factory, mạnh với nhóm đông, yếu với từng đơn vị, kỹ năng Boiling Oil đổ dầu cháy lên một vùng). Trang KHÔNG có chỉ số/giá, nên mọi con số là mod tự đặt, CHƯA cân bằng.
- Huấn luyện ở Siege Workshop, Castle Age, 140W 110G, 40s. Chỉ Britons có (3 civ còn lại trong `lacks`).
- Chỉ số: 30 máu, tầm 13 block, tầm tối thiểu 3, nổ rộng 4,2 block, sát thương 7 + đốt cháy 6 giây (lửa bỏ qua giáp), đánh công trình rất yếu (5). Siege Engineers / Drill / Smith vẫn áp dụng như vũ khí công thành khác.
- Model 3D riêng (xe đẩy, nồi sắt có vành đồng, lò than, thùng dầu); nồi nghiêng về trước khi bắn. Đạn hiện bằng viên fire charge, bay vòng cung như đá Mangonel.
- Cần thử trong game: Britons thấy Oil Smithy ở Siege Workshop và 3 civ kia KHÔNG thấy; đạn rơi đúng chỗ, lính địch bốc cháy, lính phe mình không bị đốt; nồi nghiêng đúng chiều; icon + tooltip hiển thị; đốt có làm cháy cây/nhà gỗ không (lý thuyết là không).

## v116 (UNTESTED) — Oil Smithy thành đơn vị hỗ trợ
- Thay thiết kế v115: dầu KHÔNG gây sát thương nữa. Bình dầu rơi chỉ "đánh dấu" kẻ địch trong vùng nổ 4,2 block trong 12 giây (hạt nhỏ giọt tối màu trên người để nhận biết).
- Kẻ địch đang dính dầu bị foot archer (Archer, Pillager, Arbalester, Longbowman...) hoặc Trebuchet của phe mình bắn trúng thì chịu +50% sát thương và cháy 4 giây (chỉ kẻ địch bị đốt; mỗi lần đánh dấu kích hoạt một lần). Mangonel, Scorpion, tháp, kỵ cung... KHÔNG được tăng. Cận chiến không tính.
- Không đánh công trình (không tự tìm công trình để bắn). Tầm 16 block (tối thiểu 3). Giá hạ còn 100W 75G, 35s. Không làm chậm kẻ địch.
- Code mới: event/OilEvents.java (bảng đánh dấu theo UUID trên server, LivingHurtEvent + hạt). Dấu không lưu khi tắt game.
- Cần thử: tăng sát thương đúng cho Trebuchet (đá nổ đi qua `thrown(boulder, shooter)`) và cung thủ; không đốt quân bạn; Oil Smithy không tự lao vào công trình; dầu không làm cháy cây / nhà.

## v117 (UNTESTED) — 2 lệnh cheat mới (cần quyền 2 / bật Allow Cheats)
- `/aoe2 cheat pop [số]`: đặt NGAY giới hạn dân số (mặc định 200, tối đa 1000), bỏ qua nhà và trần `maxPopulation` trong config. `/aoe2 cheat pop reset` trả về tính theo nhà. Giá trị lưu cùng thế giới. HUD cập nhật trong khoảng nửa giây.
- `/aoe2 cheat finish`: mọi công nghệ đang nghiên cứu (đầu hàng đợi) ở công trình của mình xong ngay ở tick kế tiếp. Không đụng tới lính đang huấn luyện. Muốn nghiên cứu thẳng một công nghệ cụ thể (không cần đặt hàng) dùng lệnh đã có `/aoe2 cheat research <id>`.

## v118 (UNTESTED) — thợ xây trễ sau khi hết vướng; minimap không theo dõi Scout
- Xây dở sau khi vướng: nghi can chính là THÂN người chơi. Ở chế độ RTS, thân người chơi bị dời tới chỗ camera (RtsRecenter, chỉ dời lại khi camera cách >40 block), thường nằm ngay trên móng nên công trường dừng "chờ người chơi tránh ra" (chỉ hiện thông báo mỗi 5 giây) cho tới khi camera đi xa. Giờ ở RTS, công trường nhấc thân người chơi ra mép gần nhất và KHÔNG dừng. Thêm: khi hết vướng, thợ dựng lại đường ngay (không đợi). CHƯA tái hiện được lỗi gốc, nếu vẫn trễ hãy cho biết hoàn cảnh (có thú / lính / dân làng đứng trong móng không, bao lâu).
- Minimap: server gửi (mỗi 0,5 giây) vị trí lính / dân làng của MÌNH cách người chơi >70 block (client không có thực thể của chúng: tầm theo dõi giới hạn). Minimap vẽ chấm và coi chúng là nguồn nhìn (mở sương mù) như khi ở gần. Gói mới `SyncOwnFar` (đăng ký cuối cùng).
- Đơn vị đang đi ở xa (cách >70 block, đang có đường đi) được giữ chunk quanh nó nạp (ticket 2 chunk, sống 2 giây) để không đứng khựng khi ra khỏi vùng mô phỏng. Chú ý hiệu năng: Scout đi xa làm sinh chunk liên tục.
- Giới hạn: màu địa hình minimap vùng xa vẫn lấy từ chunk client đã nạp (cần chunk nằm trong tầm client), nên vùng Scout đi qua có thể có chấm + tầm nhìn nhưng nền đen nếu client chưa từng nạp chunk đó.

## v119 (UNTESTED) — cheat aegis
- `/aoe2 cheat aegis [true|false]` (không tham số = đảo bật/tắt, quyền 2): như mã aegis của AoE2. Khi bật: lính huấn luyện và công nghệ nghiên cứu xong ở tick kế tiếp (thanh tiến độ nhảy thẳng tới đích); công trường xây liền mọi tầng trong một lượt và KHÔNG cần dân làng đứng làm. Vẫn trừ tài nguyên và vẫn bị chặn bởi giới hạn dân số (dùng `/aoe2 cheat pop`). Lưu theo thế giới, độc lập với `fast`.
- Cần thử: xây Town Center / tường xong ngay, đặt hàng đợi nhiều lính ra liên tiếp, công nghệ xong ngay, và tắt aegis xong mọi thứ về tốc độ thường.

## v120 (UNTESTED) — Đầu hàng (kiểu Reign of Nether)
- Tham chiếu RoN (theo trang deepwiki của repo SoLegendary/reignofnether): lệnh `/rts-surrender` "Surrender and leave the game"; thua khi hết công trình hoặc đầu hàng; thắng khi mọi đối thủ bị đánh bại. Tài liệu KHÔNG nói rõ đơn vị / công trình của người đầu hàng bị gì: mod chọn xóa hết (theo trí nhớ về RoN, chưa kiểm chứng).
- `/aoe2 surrender` (mọi người chơi, chỉ cách chơi RTS) và nút "Surrender" trong bảng Ngoại giao (có hộp xác nhận): thông báo cho cả server, mọi lính / dân / xe buôn của mình biến mất, công trình sập (hiệu ứng nổ), công trường hủy, người đó thành Spectator, hiện tiêu đề "DEFEAT". Đăng nhập lại vẫn là Spectator; không đặt được công trình, không xếp hàng huấn luyện / nghiên cứu.
- Đồ ở chunk chưa nạp được dọn dần (quét lại mỗi 5 giây).
- `/aoe2 cheat revive`: xóa trạng thái đã thua (về Survival), không trả lại đồ đã mất.
- Chưa làm: thua khi mất hết công trình, thông báo thắng, kết thúc ván (chờ bạn chọn luật).

## v121 (UNTESTED) — luật thắng / thua
- Thua: (1) đầu hàng (v120), hoặc (2) mất HẾT công trình quan trọng: Town Center, Castle, Barracks, Archery Range, Stable, Siege Workshop (nhà dân, tường, tháp... KHÔNG tính; công trường của loại đó đang dựng vẫn tính là còn). Lúc hết công trình hiện thông báo, đếm ngược 60 giây (thanh trên cùng mỗi 10 giây); dựng lại kịp thì "You are safe again", hết giờ thì thua như đầu hàng (mất lính + công trình còn lại, thành Spectator).
- Chỉ xét người "đã vào ván" (từng có ít nhất một công trình quan trọng xong), đang online và đang ở cách chơi RTS. Người offline không bị xử thua lúc đang offline.
- Danh sách công trình quan trọng lưu theo vị trí (giống PopData) nên công trình ở chunk chưa nạp vẫn được tính. Thế giới cũ: danh sách được điền khi chunk chứa công trình nạp lại.
- Thắng: có >= 2 người đã vào ván, ít nhất một người đã thua, và mọi người còn lại là đồng minh của nhau (cả hai chiều). Gửi chat toàn server "<tên> won the game!" và tiêu đề VICTORY cho người thắng online; chỉ báo một lần (cờ lưu trong thế giới).
- Cheat: `/aoe2 cheat rematch` trả mọi người thua về ván và xóa cờ kết thúc.
- Cần thử đặc biệt: phá hết công trình quan trọng của người kia (đếm ngược có hiện không), xây lại trong 60 giây có cứu được không, 2 phe + thắng; phá Town Center khi người chơi còn công trường Castle đang dựng.
- Chưa làm: chế độ Wonder / King of the Hill (để sau theo yêu cầu).

## v122 (UNTESTED) — Multiplayer giai đoạn 1: phòng chờ, bắt đầu đồng loạt, vào giữa ván, ván mới
- Thế giới Arabia MỚI: không còn phát Town Center lúc đăng nhập. Ai vào cũng là Spectator bay trên tâm map và thấy màn hình Phòng chờ (Esc để đóng, `/aoe2 lobby` mở lại). Người vào đầu tiên là chủ phòng (op luôn có quyền chủ phòng).
- Phòng chờ: mỗi hàng là một vị trí xuất phát (số vị trí = số người chọn khi tạo map, tối đa 4), bản đồ xem trước đánh số vị trí theo màu người ngồi. Người chơi: Ngồi vào / x (rời), Civ (Random hoặc 4 civ), Màu (màu trống kế tiếp), Đội (- = tự do, T1-T4), Sẵn sàng.
- Cài đặt (chỉ chủ phòng, đổi cài đặt thì mọi người phải Sẵn sàng lại như AoE2): Tài nguyên 200/500/1000, Age khởi đầu Dark-Imperial (chỉ đặt Age, CHƯA phát thêm dân / công trình như AoE2), Giới hạn dân số 75-200 (mặc định 150), Cho phép cheat (mặc định BẬT, tắt thì `/aoe2 cheat` biến mất kể cả với op), Sương mù (tắt = thấy mọi đơn vị), Khóa đội (mặc định bật: không đổi ngoại giao trong ván), Lộ Town Center (kiểu RoN).
- Nút: Xáo chỗ, Bắt đầu (cần >= 2 người ngồi và đều Sẵn sàng), Bắt đầu ngay (chơi một mình / bỏ qua Sẵn sàng), Hủy bắt đầu khi đang đếm. Lệnh tương đương: `/aoe2 start [force]`.
- Bắt đầu: đếm ngược 5 giây (tiêu đề giữa màn hình), rồi trong cùng một tick mọi người ngồi trong phòng nhận civ (Random được bốc), màu, Town Center + 3 dân + Scout + 8 cừu + tài nguyên theo cài đặt, chuyển Survival, camera RTS tự bật. Ngoại giao: cùng đội = Ally, còn lại = Enemy. Người không ngồi ở lại làm khán giả.
- Vào giữa ván: làm khán giả; chủ phòng / op dùng `/aoe2 slot <người chơi> <chỗ 1-4>` để cho họ một vị trí còn trống (đánh tự do với mọi người, civ đã chọn trước đó hoặc ngẫu nhiên).
- Người trong ván thoát quá 5 phút (server vẫn chạy) bị xử thua như đầu hàng ("left the game for too long").
- `/aoe2 newgame` (chủ phòng / op): dọn lính, dân, công trình của mọi người, xóa civ / tài nguyên / công nghệ / ngoại giao / thắng thua, về Phòng chờ. Đồ ở chunk chưa nạp bị dọn khi chunk nạp lại (mỗi ván có "thế hệ", đồ thế hệ cũ bị xóa). Địa hình (cây đã chặt, mỏ đã đào) KHÔNG phục hồi: muốn map mới hoàn toàn thì tạo thế giới mới. Minimap quên vùng đã khám phá.
- Thế giới Arabia CŨ (đã chơi trước v122): coi như đang chơi, giữ nguyên mọi thứ, cheat bật; người mới vào làm khán giả (chủ phòng xếp chỗ bằng `/aoe2 slot`). Người cũ offline > 5 phút trên server đang chạy sẽ bị xử thua.
- Soát server riêng (chỉ đọc code): lớp dùng chung không import net.minecraft.client; hai chỗ gọi ClientOcclusion trong entity có chặn bằng FMLEnvironment.dist. Cần chạy thử server riêng thật.
- Cần thử nhiều nhất (cần 2 máy hoặc 2 client LAN): ngồi / đổi civ / màu / đội đồng bộ cho người kia; Start chỉ sáng khi đủ điều kiện; đếm ngược; cả hai cùng nhận Town Center; cùng đội là đồng minh (chia sẻ tầm nhìn), khác đội đánh nhau; khóa đội chặn đổi ngoại giao; tắt cheat làm mất lệnh cheat; vào giữa ván + /aoe2 slot; thoát 5 phút; /aoe2 newgame rồi chơi ván thứ hai.

## v123 (UNTESTED) — nút "Mở cho bạn bè" trong phòng chờ
- Chỉ hiện ở máy đang chạy thế giới (chủ phòng chơi đơn): bấm mở màn hình Open to LAN của game (chọn chế độ, Allow Cheats nếu muốn dùng cheat), bấm Start LAN World xong thì phòng chờ tự mở lại. Sau khi mở: nút chuyển thành "Open to friends (port N)" (tắt) và có dòng nhắc bạn bè vào bằng Multiplayer > Direct Connect.
- Mod KHÔNG tự tạo đường hầm Internet: cùng Wi-Fi thì dùng được ngay; qua Internet cần chủ phòng cài e4mc (địa chỉ hiện trong chat, bạn bè không cần e4mc) hoặc Essential / World Host / VPN (Radmin, ZeroTier, Tailscale). Mọi người cần cùng Forge + cùng bản mod.
- Bố cục phòng chờ: sửa chiều cao bảng (trước đây hàng cài đặt có thể đè lên hàng nút khi ít vị trí); dòng "Starting..." chuyển lên hàng tiêu đề.
- Cần thử: bấm nút khi chưa mở LAN, Cancel trong màn hình Open to LAN (quay lại phòng chờ), Start LAN World (phòng chờ mở lại, nút hiện cổng), có e4mc thì địa chỉ hiện trong chat.

## v124 (UNTESTED) — công nghệ Castle còn thiếu (Hoardings, Sappers, Conscription, Spies)
- Đối chiếu aoe2techtree data.json: 4 civ (Britons, Mongols, Franks, Byzantines) đều có Hoardings, Conscription, Spies; Sappers chỉ Byzantines KHÔNG có. Heated Shot (University, chỉ Britons, đánh tàu) và Stronghold (chỉ Celts) bỏ qua vì mod chưa có tàu / civ đó.
- Giá / thời gian lấy từ data.json: Hoardings 400F 400W 75s, Sappers 400F 200W 10s, Conscription 150F 150G 60s, Spies 200G. Age (Hoardings, Sappers = Castle; Conscription, Spies = Imperial) NHỚ THEO AoE2 DE, CHƯA kiểm chứng.
- Hoardings: Castle +20% máu tối đa (BuildingHealth, như Masonry).
- Conscription: Barracks, Archery Range, Stable, Siege Workshop, Castle huấn luyện nhanh hơn 33% (cộng dồn với Chivalry). Không ảnh hưởng nghiên cứu công nghệ.
- Spies: nhận thêm tầm nhìn của kẻ địch (đặt ENEMY): lính, dân, công trình địch mở sương mù quanh chúng, minimap hiện quân địch. Dùng chung gói SyncAllyVision (mỗi giây). AoE2 tính 200 vàng MỖI dân/xe buôn địch; mod dùng giá cố định 200 vàng.
- Sappers: CHƯA có tác dụng (dân làng chưa đánh công trình), giống Arson; chỉ để đủ cây công nghệ.
- Icon mới: hoardings, sappers, conscription, spies (vẽ tay bằng code, chưa xem trong game).
- Cần thử: 4 tech hiện ở Castle đúng Age; Byzantines không thấy Sappers; Hoardings tăng máu Castle (thanh máu); Conscription rút ngắn thời gian huấn luyện (so sánh đồng hồ); Spies với 2 người: thấy quân địch ngoài tầm nhìn của mình trên minimap và trong thế giới.

## v125 (UNTESTED) — ngựa chết cùng người, ruộng, thanh tiến trình, Gate, khai thác nhầm, knockback
- Kỵ binh: ngựa chết thì người chết, người chết thì ngựa chết (MountEvents, chặn đệ quy bằng cờ). Ngựa của kỵ binh không rớt yên / giáp (cờ `aoe2_mount` trong NBT riêng; ngựa tạo từ bản cũ không có cờ nên vẫn rớt đồ, nhưng vẫn chết cùng người). Cần thử: đánh chết người, đánh chết ngựa (Spearman dùng +dame lên ngựa), kiểm tra không còn ngựa trơ trọi / người đứng một mình.
- Ruộng (RTS): bỏ gần hết điều kiện. Chỉ từ chối: chunk chưa nạp, chênh cao > 8 block, có nước, hoặc đè công trình / ruộng khác (server). Ruộng tự san phẳng theo độ cao ở tâm: dọn cây, cỏ, đất nhô lên, đắp đất chỗ trũng (FarmPlots.build). Lý do bản cũ "ở đâu cũng không được" chưa tái hiện được; nếu vẫn đỏ, chụp màn hình + chữ báo lý do (gui.aoe2.farm.bad.*). Cần thử: sa mạc, đồi, giữa rừng, sát công trình.
- Thanh tiến trình: bỏ thanh tài nguyên mang theo trên đầu dân làng (vết nứt trên khối đang khai thác được GIỮ LẠI ở v126). Lượng mang vẫn xem ở bảng thông tin. (Nếu "thanh tiến trình" bạn nói là cái khác, cho mình biết nó hiện ở đâu.)
- Gate: Palisade Gate (30 gỗ, Dark Age) và Stone Gate (30 đá, Feudal): đặt như công trình thường (R để xoay), 6 rộng x 2 sâu, lối đi 2 ô rộng 3 cao ở giữa, lõi nằm trong lối đi nhưng KHÔNG va chạm. Cánh cổng là khối của mẫu: mặc định MỞ, ĐÓNG khi có kẻ địch trong 10 block, trừ khi quân mình / đồng minh đứng sát cổng (2,5 block) thì giữ mở. Máu: Palisade 400, Stone 2750 (nhớ theo AoE2, CHƯA kiểm chứng). Chưa có: gắn cổng vào tường (đặt đúng khe tường tay), nâng cấp. Cần thử: đặt, xây xong, quân mình đi qua, địch lại gần thì đóng, địch đánh được cổng, cổng đổ, đường đi của lính có tính lại khi cổng đóng, ngựa / xe công thành có lọt lối 2x3 không.
- Khai thác nhầm: vùng "trong công trình" nới lề 0,8 block ngang và 1,5 block phía trên; thêm chốt chặn lúc thu hoạch; cây đổ không kéo gỗ của công trình đổ theo (TreeFelling).
- Knockback: không còn knockback với nạn nhân vừa bị lính / dân làng đánh, và với mọi lính / dân làng (LivingKnockBackEvent); bỏ cờ knockback của đạn cannon. Hiệu ứng đánh (HitEvents): đòn cận chiến có tia chí mạng, máu bắn, vệt chém (lính) và tiếng đòn; tên trúng có tia nhỏ. Cần thử: dân làng săn thú (thú không bị hất), lính đánh nhau (đứng yên tại chỗ), cannon, hiệu ứng có quá rối khi đông quân không.

## v127 (UNTESTED) — âm báo bị tấn công, lính cận chiến đánh công trình, hư hại công trình
- Âm báo: khi lính / dân / bạn / công trình của bạn bị kẻ địch (đặt ENEMY, hoặc quái) đánh: tiếng tù và (tự tổng hợp bằng Python, sounds/alert.ogg, KHÔNG phải âm thanh AoE2), dòng chữ "You are under attack!", chấm đỏ nhấp nháy 6 giây trên minimap (cả minimap tròn và bản đồ lớn) tại chỗ bị đánh. Tối đa 1 lần / 12 giây / người. Cần thử: âm lượng, có phát khi RTS camera và khi không, công trình bị bắn bởi máy công thành / lính, quái đánh.
- Lính cận chiến (bộ binh, kỵ binh; KHÔNG cung thủ, Monk, máy công thành) chuột phải lên công trình địch (cần đặt chủ đó là Enemy) thì chạy tới và đánh: 80% sát thương thường mỗi giây (+2 nếu bộ binh có Arson). Số liệu tự đặt, chưa cân bằng. Thấy lính địch thì quay sang đánh lính, xong thì tiếp tục công trình. Không tự đánh công trình khi rảnh. Cung thủ vẫn chỉ đi tới gần.
- Hư hại công trình (kiểu RoN): mảnh vỡ đúng loại khối ở mặt bị đánh + bụi + tiếng vỡ của vật liệu; dưới 75% máu bốc khói, dưới 50% khói đen + lửa, dưới 25% cháy dữ dội + dung nham, thỉnh thoảng có tiếng lửa cháy. Cần thử: nhiều công trình hư cùng lúc có giật không.

## v128 (UNTESTED) — giáp công trình (cận chiến / giáp cung) như AoE2
- Chỉ số lấy từ aoe2techtree data.json (melee / pierce): Town Center 3/5, House -2/7, Lumber / Mining Camp / Mill / Barracks / Blacksmith / Monastery 0/7, Archery Range / Stable / Siege Workshop / Market 1/8, University 2/9, Castle 8/11, Watch Tower 1/7, Guard Tower 2/8, Keep và Bombard Tower 3/9, Palisade Wall 2/5, Stone Wall 8/10, hai loại cổng 0/0 (đúng như data). Masonry và Architecture mỗi cái +1/+1 (AoE2: +1/+1). Máu cổng đổi theo data: Palisade Gate 240, Stone Gate 1650 (trước đó mình đoán 400 / 2750).
- Cách tính (mình tự đặt, AoE2 trừ thẳng điểm giáp vì số sát thương của nó lớn hơn): sát thương sau giáp = đòn - giáp/3 (mod có máu lính khoảng 1/3 AoE2), tối thiểu còn 10% đòn gốc. Đòn cận chiến của lính trừ giáp cận chiến, bolt Scorpion trừ giáp cung, máy công thành (Ram, đá ném Mangonel / Trebuchet, đại bác) bỏ qua giáp. Nhà ở giáp cận chiến -2 nên bị đánh mạnh hơn.
- Hiện giáp ở bảng công trình (cạnh tiến độ): "HP <tối đa>   Armor <cận chiến> / <cung>".
- Tên tên (cung thủ, tháp) trong mod vốn không gây sát thương lên công trình nên giáp cung chỉ ảnh hưởng Scorpion.
- Cần thử: so sánh lính đánh House (giáp -2) với Castle (8): thời gian phá khác rõ; Masonry làm giáp tăng; bảng hiện đúng.

## v129 — Trebuchet packed/unpacked + crown icons (UNTESTED)
- Trebuchet starts packed (can move, cannot fire). Ordered to attack: stops, unpacks for 4 s (80 ticks), then fires. When the target is gone it packs again for 4 s, and only then can move. Check the arm/frame animation (A-frame legs splay when unpacked) and dust/sound at the end of each transition.
- Castle unique techs: silver crown (Castle Age: Yeomen, Nomads, Ordonnance Companies, Greek Fire), gold crown (Imperial Age: Warwolf, Drill, Chivalry, Logistica). Pixel art drawn by me, not the original art.
- Not covered: move order while unpacked just waits for packing, no progress bar; only Trebuchet (not Mangonel etc.).

## v130 — Farm "Area not loaded yet" fix (UNTESTED)
- Cause: FarmPlots.check used the MOTION_BLOCKING_NO_LEAVES heightmap, which the server never sends to the client, so the client saw the world floor and reported "chunk". Now both sides use FarmPlots.groundTop (WORLD_SURFACE, skipping leaves/logs/plants).
- Test: farm ghost should turn green on flat ground, under trees, and on slopes up to 8 blocks; click places it and a villager builds it.

## v131 — overlap, castle size, XP bar, build tabs, lobby layout (UNTESTED)
- Buildings can no longer be placed overlapping another building/construction site (server check + red ghost on client; message "Another building is already here."). Touching edges is allowed (walls).
- Castle 21x21 -> 19x19 (two columns/rows removed from the generated layout; core still centred). Check the walls/towers/gate still look right.
- Vanilla XP bar hidden (client overlay cancelled).
- Build menu split into Civil / Military tabs (both the villager grid at the bottom and the B popup). Military: barracks, archery, stable, siege workshop, castle, towers, keep, bombard tower, walls, gates. Others are Civil.
- Lobby: layout shrinks for large GUI scale (preview hidden, rows compacted, settings 4 columns). If buttons still overlap, tell me the window size + GUI scale.

## v132 — smaller minimap, visible thrown weapons (UNTESTED)
- Minimap 96 -> 74 (diamond ~105 px wide).
- Throwing Axeman / Elite: the projectile is now the axe item, tumbling in flight. Skirmishers: javelin item pointing along flight. Rocket Soldier / Janissary: a dark ball with smoke trail, muzzle flame + smoke; ball disappears on hitting the ground. Bows/crossbows still use vanilla arrows (already visible).
- Check: damage values unchanged (cannon still gets the gun multiplier); projectiles can still be picked up? (axes/javelins: unchanged behaviour, pickup disallowed).

## v133 — compile fix (UNTESTED)
- v132 failed to compile: duplicate old `addTabButtons(vx, y0 + 50, 22, 11)` call left in CommandScreen. Removed. My javac check cannot resolve Minecraft classes, so it misses this kind of error; real compile is only on your side.

## v134 — siege effects, oil, resource-field effects, farm harvesting (UNTESTED, never compiled by me)
- Siege projectiles are now their own entity types (siege_boulder, siege_bolt) so they can be drawn bigger: Trebuchet stone x3.8 (smoke + flame trail, spinning), Mangonel family x2.4, cannonball x1.6, Scorpion bolt = arrow x2.6 with crit/spark trail. Impact: TNT-style explosion particles (Trebuchet = big explosion emitter), smoke, flames, block debris, explode sound. No block damage.
- Oil Smithy: pot is a fire charge with flame + lava + black-smoke trail; impact leaves a burst of flames/lava/smoke; oil-marked enemies show flames + smoke for 12 s.
- Resource fields: ambient client particles (gold sparkle, stone dust/sparks, berry leaves + berries, fish bubbles); burst + sound when a deposit is depleted, chime when it regrows.
- Farm: root causes found: (1) farmers only "tended" crops once every ~30 ticks (search cooldown) so a crop took ~20 min to grow and the villager looked idle; (2) clicking a farm with young crops did nothing because only mature crops counted as work; (3) a farmer without own plot never tended. Fixes: continuous tending (1 growth step per second, swing + sound + particles), clicking young crops or field soil assigns Farmer, tends the clicked farm; switches to harvesting as soon as a crop is mature.
- If farming still fails, tell me: does the villager walk to the farm? Does the crop grow? Is the farm within 3 blocks of another building (cells inside a building are skipped)?

## v135 — Shift+click Mill / Town Center to place farms around it (UNTESTED, never compiled by me)
- In farm placement mode, hold Shift over one of your Mill / Town Center and click: every selected idle villager gets one farm in a free spot around it (nearest ring, ~1 block gap, no overlap with buildings, other farms or reserved spots; up to 12). Placement mode stays active so you can click again. 60 wood each; stops when wood or space runs out.
- Server re-checks that the clicked spot is inside a Mill/Town Center owned by you (packet RtsFarmAround, appended last).

## v136 — projectiles pass through trees (UNTESTED, never compiled by me)
- New ProjectileEvents: arrows from AoE units, tower arrows, javelins/axes, Scorpion bolts and siege boulders ignore leaves and logs (ProjectileImpactEvent cancelled). Blocks belonging to a building (isInsideBuilding) still stop them. Player-fired vanilla arrows are unchanged.
- Check: shooting through a forest hits the target behind it; a log wall of a building still blocks; the client arrow may briefly stop/skip near buildings (client does not know building boxes).

## v137 — farmer animation/effects, villager voices, RTS camera polish, ore deposits (UNTESTED, never compiled by me)
- Farmer: new pose (bent over, both hands digging/pulling with a slight sway, knees bent, 16-tick cycle) instead of the lumberjack overhead chop. Effects: soil kicks up where it hoes, crop leaves rustle, compost sparkles, seeds fly on harvest, crop-break sound.
- Voices (temporary): every non-siege unit uses villager hurt/death sounds and a quiet idle "hmm" (every ~16 s, only when it has no target); villagers too. Ordering a group plays the villager "yes" once (lower pitch for attack orders).
- RTS camera: survival HUD hidden (hotbar, hearts, food, armor, air, crosshair, item name, vignette); scroll zooms toward the cursor (ground point under the cursor stays put).
- Gold deposit uses vanilla gold_ore texture, stone deposit vanilla iron_ore texture (depleted rubble textures unchanged). If you also want the depleted state to look different, tell me what.

## v138 — RTS camera pan speed (UNTESTED)
- Pan speed (WASD / edge scroll) = 7 + 0.24 * camera distance blocks/s (was 10 + 0.37 * distance; ~35% slower, ~18 vs 29 at default zoom). Shift = x2. Constants SCROLL_BASE / SCROLL_PER_DIST in RtsCamera.java.
- Pitch unchanged: fixed 45 degrees (set earlier to match RoN).

## v139 — Celts civilization (UNTESTED, never compiled by me)
- New civ **Celts** (pick it in the civ screen). Tech tree = aoe2techtree data.json + patch 22.09.2026 (Celts gain Mounted Crossbowman, lose Cavalry Archer / Treadmill Crane). The Tree wiki page could not be fetched, so the lacks list comes from data.json only: no Rocket Soldier, Bombard Cannon, Camel line, Steppe Lancer line, Arbalester, Cavalry Archer line, Thumb Ring, Parthian Tactics, Cranequins, Bracer, Squires, Bloodlines, Plate Barding, Crop Rotation, Two-Man Saw, Architecture, Treadmill Crane, Bombard Tower, Block Printing, Illumination, Redemption, Atonement, Theocracy. Other civs lack Woad Raider / Stronghold / Furor Celtica.
- Bonuses implemented: infantry (incl. Woad Raider) +15% speed; Siege Workshop weapons fire 25% faster (existing civ rate hook, applies to Mangonel/Scorpion/Trebuchet...). Player +1 heart is a placeholder. NOT implemented (no economy yet): lumberjacks 15% faster, herdable conversion, team bonus (Siege Workshops 20% faster).
- Woad Raider (Castle, 70F 25G, 10 s) and Elite Woad Raider (Imperial, 1000F 800G, 45 s): fast infantry swordsmen (HP 34/42, speed 0.32, no shield, claymore). New items: woad_raider_sword + armor set (+elite), summon cards, spawn eggs, skins, icons.
- Stronghold (Castle Age, 250F 200G, 30 s): Castles and towers fire 25% faster (BuildingDefense cooldown / 1.25). Furor Celtica (Imperial, 750F 450G, 50 s): Siege Workshop units +40% max HP (MilTech.total, base HP x 0.4). Silver / gold crown icons.
- Check: Celts appear in the civ list with a green triskele shield; Castle shows Woad Raider only for Celts and not for other civs; the Elite upgrade appears in Imperial; Stronghold speeds up castle arrows; Furor Celtica raises siege HP (existing siege units update on research).
- Unit stats / Elite upgrade cost: Elite Woad cost is from data.json; stats scaled to the mod's HP / speed scale (not exact AoE2 numbers).

## v140 — Woad Raider redesigned from your reference art + Celts lumberjack bonus (UNTESTED, never compiled by me)
- Lumberjack +15% for Celts: VillagerUnit.gatherMult multiplies wood gathering speed by 1.15 when the villager's owner is Celts (civ id is now stored on the villager: set in setOwner, saved in NBT "Civ", refreshed every 2 s while the owner is online). Check: Celts villager chops noticeably faster than another civ's; a villager that existed before you picked Celts picks it up within ~2 s.
- Woad Raider now uses an AXE (woad_raider_axe, renamed from the claymore) and a tall wooden shield with a player-colored cross; Elite: gold-crested helmet with player-colored plume, round stone-grey shield with a player-colored center + gold spirals, gold torc and gold bracers. Bare muscular chest, long auburn hair, vertical striped trousers (player color / white), dark belt, as in your pictures.
- New armor texture options: helmet styles "bare" (no helmet) and "celtic_helm", chest body "none" (bare torso), torc / bracer_gold, legs "stripes"; new shield kinds "woad" / "woad_elite"; new skin options bare / stripes. Armor item icons are white until dyed (same as other sets).
- Check in game: the Woad Raider holds the axe (right hand) and shield (left hand), torso stays bare, trousers show stripes in your color; the Elite shows the helmet + plume. If the look is off in game (the layer-2 stripes over the belt, plume position), send a screenshot.
- Recipe changed: woad_raider_axe = iron axe + lapis + leather (summon card recipe uses it).

## v141 — Celts herdable bonus (UNTESTED, never compiled by me)
- LivestockEvents: sheep/pigs are claimed by the nearest unit within 6 blocks as before; Celtic soldiers (AoeUnitEntity with civ "celts", not villagers) claim them within 12 blocks, even if an enemy owns them or stands closer. Taking an enemy-owned animal shows enchant particles (neutral claim: the usual green sparkle). Wool takes the new owner's color. New getter AoeUnitEntity.getCivId().
- Check: place a Celtic soldier ~10 blocks from an enemy-owned sheep: it should switch within ~2 s; a non-Celtic soldier 10 blocks away should not take it. Celts team bonus (Siege Workshop +20% speed) is still not implemented.

## v142 — Highlander replaces Champion for Celts (UNTESTED, never compiled by me)
- Celts no longer have the Champion upgrade (added to their lacks); the Barracks upgrade Two-Handed Swordsman -> **Highlander** (650F 350G, 70 s, same as Champion) is Celts-only. Other civs lack Highlander. Existing Two-Handed Swordsmen convert like any upgrade.
- Highlander: HP 40, speed 0.29 (+15% Celts infantry bonus applies), claymore tier damage a bit below Champion (4.0 vs 4.5) since it hits more. Ability: every 3rd successful melee hit, a second swing lands 6 ticks later (swing animation, crit particles, sweep sound) for 50% of its current attack (attribute value incl. tech/civ bonuses). The second hit resets the target's invulnerability frames so it really deals damage. Only against living targets within 4 blocks; buildings are not affected.
- Look: the fandom page has no appearance description, so this is MY interpretation (kilted Highland warrior): long red hair and beard, bare chest with a player-colored sash, tartan kilt (player color / white plaid), steel helm with player-colored band and feather, big claymore with red-wrapped grip, no shield. If you have the actual reference picture, send it and I'll redraw.
- Check: Celts Barracks shows Highlander (no Champion); other civs show Champion only; 3rd hit double strike; recipe highlander_claymore = Two-Handed sword + 2 iron + red dye.

## v143 — Highlander redrawn from your reference picture (UNTESTED, never compiled by me)
- Weapon is now a short broadsword (item highlander_sword, was highlander_claymore) + a round dark-wood targe (highlander_shield, player-colored boss). Ability unchanged (every 3rd hit strikes twice, 2nd at 50%).
- Look: auburn braided hair + full beard, red short-sleeved shirt (player-colored on the armor layer), brown leather crossed-strap harness + belt, fixed green tartan kilt (dark lines, red dots; NOT recolored by team), argyle stockings (player color / black), plain leather shoes, no helmet. Armor item icons are white until dyed.
- Recipe: highlander_sword = Two-Handed sword + 2 iron + red dye.
- Check: the kilt reads green and the stockings/shirt show your team color; if the proportions look off in game, send a screenshot.

## v144 — Chinese civilization (UNTESTED, never compiled by me)
Cần kiểm tra:
1. Chọn Chinese: bắt đầu có 3 dân làng thêm; kho khởi đầu bị trừ 200 Food, 50 Wood.
2. Town Center của người Chinese cho +15 dân số tối đa (đặt, phá, thoát/vào lại world vẫn giữ).
3. Công nghệ (không phải lên đời) giảm giá 5% / 10% / 15% ở Dark / Feudal / Castle — chỉ trừ lúc trả tiền, menu vẫn hiện giá gốc.
4. Chu Ko Nu (Castle, 40W 35G) bắn 3 mũi tên mỗi loạt; Elite Chu Ko Nu (1300F 1300G) lên từ Chu Ko Nu.
5. Great Wall (Castle, 400W 200S): tường, cổng, Watch/Guard Tower, Keep, Bombard Tower +30% máu.
6. Rocketry (Imperial, 1100F 900G): Scorpion / Heavy Scorpion +25% sát thương.
7. Kiểm tra danh sách thiếu của Chinese (không có Rocket Soldier, Camel, Hussar, Paladin, Redemption, Heresy, Guilds, Crop Rotation, Gambesons, Hoardings, Siege Engineers, Mangonel line, Bombard Cannon, Heavy Cav Archer…).
8. Craft: Chu Ko Nu helmet = leather + brick; Elite = iron_ingot + redstone.
Chưa làm: TC +7 tầm nhìn, Fire Lancer/Rocket Cart/Lou Chuan/Dragon Ship, Fire Ship/Fire Lancer speed, team bonus (farm +10%).

## v145 — Fire Lancer + Elite Fire Lancer (Chinese) (UNTESTED, never compiled by me)
Cần kiểm tra:
1. Barracks của Chinese huấn luyện Fire Lancer (Castle, 45W 45G, 35 s); civ khác không thấy. Elite Fire Lancer: 750F 400G, 50 s, nâng từ Fire Lancer (Imperial).
2. Lính cầm Hỏa Thương (giáo có ống thuốc súng xanh), mũ chùm lông, giáp đinh tán xanh; Elite có mũ giáp cổ xích và đai vàng.
3. Đánh kỵ binh: ×1.9 (Elite ×2.1) và mục tiêu bị đốt 2 giây mỗi đòn trúng.
4. Texture vũ khí, giáp, icon; công thức craft: fire_lancer_spear = spearman_spear + gunpowder + iron_ingot + blue_dye; elite = fire_lancer_spear + gunpowder + gold_nugget.
Chưa làm: bắn phát súng ngắn trước khi cận chiến, +1 sát thương công trình; Rocket Cart; Lou Chuan; Dragon Ship.

## v146 — Rocket Cart + Heavy Rocket Cart (Chinese) (UNTESTED, never compiled by me)
Hiệu ứng làm theo kiểu "Nest of Bees" (mod Hundred Years Warfare) — mình KHÔNG xem được video nên chỉ đoán: bắn cả loạt tên lửa nhỏ, có vệt lửa/khói, nổ nhỏ.
Cần kiểm tra:
1. Siege Workshop của Chinese train Rocket Cart (Castle, 135W 155G, 40 s); Heavy Rocket Cart nâng cấp ở Imperial (800W 600G, 75 s). Civ khác không thấy.
2. Model 3D: xe hai bánh, giá tên lửa nghiêng (6x4 ống, Heavy 7x5 bọc sắt), cờ màu đội; bánh quay khi chạy.
3. Khi tấn công: một loạt 8 quả tên lửa, mỗi quả cách nhau 2 tick, từ các ống ngẫu nhiên, bay thẳng (không rơi), tản quanh mục tiêu; vệt lửa + khói + tia lửa; nổ nhỏ (bán kính ~1.5 block) gây sát thương lên lính, giảm máu công trình.
4. Rocketry: sát thương tên lửa +25%.
5. Tên lửa hụt tự biến mất sau 4 giây; quân mình không bị trúng.
Chưa làm: hoạt họa giá tên lửa (ống biến mất khi bắn), Lou Chuan, Dragon Ship.

## v147 — Friendly fire của máy công thành (UNTESTED, never compiled by me)
- Mangonel / Onager / Siege Onager / Bombard Cannon / Trebuchet / Rocket Cart: vụ nổ giờ gây sát thương cả lên quân mình và đồng minh (lính, dân làng), KHÔNG lên người chơi.
- Scorpion / Heavy Scorpion: KHÔNG friendly fire (mũi tên nỏ bỏ qua quân mình như cũ).
- Oil Smithy (Britons) KHÔNG friendly fire; lính thường (cung, giáo, kiếm...) và tháp/Bombard Tower KHÔNG friendly fire (không đổi).
- Kiểm tra: đặt Mangonel bắn vào chỗ đang có lính mình đứng gần mục tiêu → lính mình mất máu; Oil Smithy thì không.

## v149 — Huo Hu Gunner (súng Hỏa Hổ) cho Chinese (UNTESTED, never compiled by me)
Đơn vị do người dùng thiết kế (Chinese, sau này Vietnamese). Mọi chỉ số/giá đều do mình tự đặt, CHƯA cân bằng.
1. Archery Range của Chinese train Huo Hu Gunner (Imperial, 45F 55G, 30 s); civ khác không thấy.
2. Bắn chùm 5 viên đạn chì toả hình nón (kiểu shotgun), nạp 100 tick (chậm hơn Rocket Soldier 70 tick).
3. Sát thương mỗi viên theo khoảng cách lúc bắn: ≤2 block ×1.7, giảm dần tới ×0.35 ở 10 block (tầm tối đa 10 block). Đạn toả nên xa thì còn trượt nhiều.
4. AI: áp sát tới ~5 block rồi mới bắn, KHÔNG lùi giữ khoảng cách như các xạ thủ khác.
5. Hình: mũ tròn nhuộm màu đội, áo dài xám, đai đỏ, súng báng đỏ miệng loe. Craft: huo_hu_gun = rocket_soldier_cannon + red_dye + iron_ingot.
6. Tag "cannoneer": ăn nâng cấp Blacksmith của súng.

## v150 — Ẩn đơn vị civ không có + tooltip gọn hơn (UNTESTED, never compiled by me)
1. Mở bảng huấn luyện (Barracks, Archery Range, Stable, Siege Workshop, Castle...): đơn vị mà civ của bạn không có KHÔNG còn hiện (trước đây chỉ Castle ẩn, các toà khác hiện mờ). Ví dụ Chinese không thấy Camel Rider, Rocket Soldier, Cavalry Archer...
2. Tooltip đơn vị: mô tả giờ chỉ 1 câu ngắn; dòng "Upgrades: Does not upgrade." bị bỏ. Vẫn còn dòng Strong vs / Weak vs / chuỗi nâng cấp (nếu có).
3. Bảng cũ TrainScreen cũng lọc theo civ.

## v151 — Goths (UNTESTED, never compiled by me)
Cây công nghệ lấy từ data.json (trang Tree trên wiki không tải được). Chỉ số Huskarl do mình tự đặt, CHƯA cân bằng.
1. Chọn civ Goths: không có Steppe Lancer, Mounted Crossbowman, Cranequins, Thumb Ring, Parthian Tactics...
2. Huskarl (Castle, 75F 35G) train ở Castle; Barracks chỉ hiện Huskarl SAU KHI nghiên cứu Anarchy (Castle, Feudal+, 450F 250G). Elite Huskarl (Imperial, 1200F 550G) nâng từ Castle.
3. Huskarl nhận sát thương đạn bắn (mũi tên, lao, đạn) chỉ còn 55% (Elite 40%); đánh cận chiến xạ thủ/skirmisher/kỵ cung +60% (Elite +80%).
4. Goths: bộ binh rẻ hơn 15/20/25/30% theo Age (cả menu và lúc trả tiền); Loom xong ngay; thợ săn mang +15; +10 dân số khi lên Imperial (chủ phải online); Perfusion (Castle, Imperial, 400W 600G) làm Barracks train nhanh gấp đôi.
5. Hình: Huskarl mũ thép chùm lông xanh + khiên tròn trắng-xanh; Elite mũ vảy mạ vàng + giáp vảy vàng.
6. Chưa làm: bộ binh +dame vs công trình, săn bắn lâu hơn, team bonus (Barracks +20% nhanh).

## v152 — Lính tầm xa cũng đánh được công trình (UNTESTED, never compiled by me)
Trước đó (v127) chỉ lính cận chiến (bộ binh, kỵ binh) đánh công trình khi chuột phải lên công trình địch. Giờ thêm cung thủ, skirmisher, kỵ cung, súng (không Monk, không villager).
1. Chọn lính tầm xa rồi chuột phải công trình địch: lính tiến tới trong ~80% tầm bắn rồi bắn (âm thanh cung/súng + hạt), theo tốc độ bắn của chính nó.
2. Sát thương = 80% sát thương đạn (+ nâng cấp Blacksmith), tính giáp xuyên của công trình (thường rất nhỏ) nên đánh chậm, đúng tinh thần AoE2.
3. Gặp lính địch thì quay sang đánh lính (như lính cận chiến).

## v153 — Icon civ mới cho Goths / Chinese / Celts (UNTESTED)
Vẽ lại theo hình tham khảo của người dùng: khiên tròn. Goths = ván xanh dương, chim đỏ viền trắng, núm thép. Chinese = nền đỏ chấm, nút thắt vàng. Celts = ván xanh lục, triskele trắng. Chỉ đổi texture gui/civ (32x32), không đổi code.

## v154 — Icon Chinese đổi hình nút thắt (UNTESTED)
Hình cũ (sao tám cánh) dễ nhầm với Saracens. Giờ là nút thắt vàng gồm bốn vòng tròn đan vào nhau + thoi nhỏ ở giữa, nền đỏ chấm. Chỉ đổi texture gui/civ/chinese.png.

## v156 — Bonus đồng đội (team) + bộ binh Goths đánh công trình mạnh hơn (UNTESTED, never compiled by me)
Hệ thống đội đã có sẵn từ phòng chờ (cùng đội = hai bên đặt ALLY). Mới thêm civ/TeamBonus.java: bonus đồng đội của civ X áp cho chính người chơi civ X và mọi đồng minh thật sự (civ của người offline lấy từ bộ nhớ đệm, chỉ biết sau khi họ chọn civ / đăng nhập trong lần chạy server này).
1. Britons: Archery Range nhanh hơn 20%. Byzantines: Monastery nhanh hơn 20%. Celts: Siege Workshop nhanh hơn 20%. Goths: Barracks nhanh hơn 20%. (Chỉ huấn luyện lính, không tính nghiên cứu tech.) Kiểm tra: đo thời gian train cùng một lính khi có / không có đồng minh civ đó.
2. Chinese: thợ làm ruộng của bạn và đồng minh làm nhanh hơn 10% (dân làng cập nhật mỗi ~2 giây).
3. Goths: bộ binh đánh công trình +1 / +2 / +3 sát thương ở Feudal / Castle / Imperial (cộng thêm Arson +2). Chỉ tính khi chủ là Goths.
4. Chưa làm: team bonus Mongols, Franks (tầm nhìn), TC +7 LOS của Chinese, săn bắn lâu hơn của Goths.

## v157 — Hiệu ứng bắn tầm xa + icon siege mới (UNTESTED, never compiled by me)
Chỉ thêm hạt (particle) / âm thanh, không đổi sát thương hay tốc độ.
1. Lúc bắn (entity/ShotFx): súng = chớp sáng + lửa + khói đen toả hình nón + tia lửa; nỏ = tia sáng ngắn + gió; lao/rìu = vệt vung (sweep) + gió; cung = tia sáng nhỏ. Huo Hu Gunner nổ lớn hơn.
2. Đạn đang bay (event/ProjectileFxEvents): mũi tên có vệt sáng mảnh, lao/rìu có luồng gió trắng, đạn chì có khói + tia lửa. Server theo dõi tối đa 600 mũi tên cùng lúc.
3. Trúng đích: người = tia sáng (đạn chì thêm khói / lửa); khối = mảnh vỡ của khối bị trúng.
4. Siege: đạn đá / đạn pháo nổ có thêm vòng bụi xung kích toả ra + mảnh vỡ; Mangonel / Onager / Trebuchet bật lên có bụi tung ở chân máy; Scorpion có tia sáng + gió lúc nhả dây.
5. Icon siege (13 icon): dựng 3D to hơn, viền mực quanh hình, bóng đổ dưới bánh xe, nền gradient có điểm sáng, chấm thoi bậc nâng cấp (vàng = bậc cuối).
6. Lưu ý hiệu năng: nếu thấy lag khi nhiều lính bắn cùng lúc, báo mình để giảm số hạt.

## v158 — Lính không đứng trên lá cây (UNTESTED, never compiled by me)
Lá chạm đất cao 1 block nên lính nhảy lên được rồi leo theo tán cây. Thêm entity/LeafGuard.java, gọi từ AoeUnitEntity, VillagerUnit, TradeCartEntity (mỗi 3 tick, chỉ server).
1. Nếu một đơn vị đang đứng trên khối lá (tag leaves) thì bị đưa xuống ô mặt đất gần nhất không phải lá (quét vòng tròn mở rộng tới 6 block, xuống tối đa 14 block), dừng đường đi để goal tìm lại đường.
2. Lính cưỡi thú: dịch chuyển cả cụm (vật cưỡi).
3. Kiểm tra: ra lệnh cho lính đi sát cây có lá chạm đất / đẩy lính vào bụi lá. Lính có thể "nhảy lên rồi bị kéo xuống" trong khoảng 3 tick; nếu thấy giật thì báo mình để chặn ngay từ lúc nhảy.

## v159 — Lính trên bộ không xuống nước, vòng qua (UNTESTED, never compiled by me)
Pathfinding đã cấm nước từ trước (lính, dân làng); v159 thêm entity/WaterGuard.java (mỗi tick, server) làm lưới an toàn cho các đường đi vẫn đưa lính xuống nước (đường đi một phần, cung thủ lùi, bị đẩy, đuổi mục tiêu). Xe buôn cũng được cấm đường qua nước.
1. Ô phía trước ~0,8 block (hoặc mép bờ rơi xuống nước trong 2 block) là nước: lính dừng lại và hủy đường đi, goal tìm đường vòng.
2. Lính lỡ ở dưới nước (spawn, bị đẩy): cho bơi vào bờ; sau 3 giây chưa lên thì bị đưa lên mặt đất khô gần nhất.
3. LeafGuard cũng không còn đáp xuống nước khi kéo lính khỏi lá.
4. Hạn chế: nếu đích nằm hẳn bên kia sông không có đường bộ, lính sẽ đứng ở bờ (không bơi qua). Thợ câu cá vẫn đứng ở bờ bình thường; nếu thợ câu bị kẹt thì báo mình.

## v160 — Sửa 2 lỗi compile của v158 (log người dùng gửi)
1. VillagerUnit.carryCapacity(): dùng getProfession() thay cho biến `job` không tồn tại.
2. Techs.java: Elite Fire Lancer gọi nhầm up() với 9 tham số; đổi thành upw() (food, wood, gold, giây).
Các thay đổi v159 (WaterGuard) vẫn CHƯA được compile.

## v161 — Fire Lancer phun lửa rõ hơn, tiếng Pillager khi chọn, Rocket Cart chụm hơn (UNTESTED, never compiled by me)
1. Fire Lancer (cả Elite): mỗi đòn đánh (lính hoặc công trình) có luồng lửa phun từ mũi giáo tới mục tiêu (hạt lửa + khói dọc đường, chớp sáng đầu giáo, bùng lửa ở mục tiêu, tiếng Blaze phụt lửa). Sát thương không đổi.
2. Chọn đơn vị (click, khung chọn, nút chọn dân rảnh): phát tiếng "ừm" của Pillager, âm cao thấp hơi ngẫu nhiên. Chỉ phát khi tập chọn thay đổi và không rỗng. Nếu thấy phiền / to quá, báo mình để giảm hoặc thêm tuỳ chọn tắt.
3. Rocket Cart: độ tản quanh điểm ngắm giảm từ ±2,2 xuống ±1,15 block (Ballistics giảm thêm tới 70%), độ lệch lúc bắn 1,5 -> 0,5 độ (Ballistics giảm thêm); bắn đón đầu mục tiêu sống đang chạy: 60% quãng di chuyển khi chưa có Ballistics, 100% khi có. Kiểm tra: bắn thử vào động vật đang chạy / đứng yên so với bản trước.

## v162 — Danh sách chọn civ trong phòng chờ + icon công trình 16px (UNTESTED, never compiled by me)
1. Phòng chờ (/aoe2 lobby): bấm nút civ của hàng mình ngồi -> hiện danh sách (Random + 7 civ, có khiên nhỏ, civ hiện tại tô xanh); bấm một dòng để chọn; bấm ra ngoài hoặc Esc để đóng (Esc đóng danh sách trước, bấm lần nữa mới đóng phòng chờ). Hàng cuối sát đáy màn hình thì danh sách mở lên trên.
2. Icon công trình trong lưới xây dựng (khi chọn dân làng) và bảng chọn công trình: vẽ 16x16 (cỡ icon ô vật phẩm) đặt giữa ô, thay vì 20x20. Chưa đổi: icon lớn 32px của công trình đang chọn ở bảng thông tin, và item công trình trong inventory / creative (vẫn là texture 64x64 hiển thị ở cỡ ô thường).

## v163 — Một nút đổi qua lại công trình Dân sự / Quân sự (UNTESTED, never compiled by me)
Menu xây dựng (nút Build khi chọn dân làng, và lưới xây khi chỉ chọn dân làng): hai tab Civil / Military được gộp thành MỘT nút "<> Military" / "<> Civil" (nhãn là trang sẽ chuyển tới). Bấm để đổi qua lại; chú thích cho biết trang đang xem. Nút chiếm đúng chỗ hai tab cũ.

## v164 — UNTESTED (chưa biên dịch, chưa chạy)
- **Tư thế cung thủ**: bỏ tư thế "tay giơ ngang" lúc nghỉ → dùng tư thế cầm vật của vanilla (tay buông tự nhiên, hơi thở nhẹ). Khi giao chiến: cung = BOW_AND_ARROW (tay trái kéo dây, rung nhẹ), nỏ = CROSSBOW_HOLD (hai tay nâng nỏ). Kiểm tra: Archer, Pillager, Chu Ko Nu, Mangudai (trên ngựa) — nghỉ, đi bộ, bắn.
- **Watch Tower / Guard Tower** thiết kế lại: chân 9x9 (trước là 7x7), thân tròn, ban công, mái nón, cờ. Kiểm tra: đặt công trình, kích thước nền, cửa ra vào, không đè lên công trình khác.
- **Menu xây ẩn công trình cũ**: Watch Tower ẩn sau khi nghiên cứu Guard Tower; Guard Tower ẩn sau Keep; Stone Wall ẩn sau Fortified Wall (công trình đã xây vẫn còn).
- **Fortified Wall** (mới): tech University "Fortified Wall" (200F 100W, 50s, Castle... Feudal Age) mở công trình Fortified Wall (HP 3000, giáp 12/12 — số tự đặt, chưa đối chiếu DE). Kiểm tra: tech xuất hiện ở University, sau nghiên cứu thì Fortified Wall có trong tab Military, Stone Wall biến mất; đặt tường liền mạch, cổng nối được; icon + lang.
- **Voice**: chọn dân làng → tiếng villager vanilla (VILLAGER_YES); lính vẫn tiếng pillager.

## v165 — UNTESTED (chưa biên dịch, chưa chạy)
- **Keep** thiết kế lại: nền 11x11 (trước 9x9), cao 22; thân vuông 7x7, bốn tháp góc có mái nhọn + cờ, cửa vòm có chấn song, cửa sổ có cánh chớp, lỗ châu mai nhô ra, chòi gác giữa nóc. Kiểm tra: đặt công trình, kích thước nền/hitbox, cửa ra vào, không đè công trình khác, ảnh icon.

## v166 — UNTESTED (chưa biên dịch, chưa chạy)
- **Thu nhỏ tháp**: Watch Tower 7x22x7 (v164: 9x26x9), Guard Tower 7x23x7 (v164: 9x27x9), Keep 9x18x9 (v165: 11x22x11). Kiểm tra: kích thước nền/hitbox khi đặt, cửa vào, không đè công trình khác, icon công trình.

## v167 — UNTESTED (chưa biên dịch, chưa chạy)
- **Hiệu ứng đánh cận chiến** (event/HitEvents.meleeFx): theo loại vũ khí cầm trên tay.
  - Kiếm: cung chém ~100° quanh nạn nhân + tia enchanted hit, vệt quét.
  - Rìu / chùy / đao: vệt quét rộng hơn, bụi đất dưới chân, tiếng đập nặng.
  - Thương / đinh ba / lance: vệt đâm thẳng từ người đánh tới nạn nhân, tiếng trident.
  - Vũ khí khác: cung chém nhỏ như cũ.
  Kiểm tra: Men-at-arms / Long Swordsman (kiếm), Militia / Woad Raider (rìu), Spearman / Pikeman (thương), và đòn của dân làng.

## v168 — UNTESTED (chưa biên dịch, chưa chạy) — "Better Combat" kiểu, không có hệ thống cấp vũ khí
- **Kiểu vung theo vũ khí** (client/AoeUnitModel.meleeSwing): kiếm = chém ngang (đòn kế tiếp vung ngược chiều), rìu / chùy / đao = bổ từ trên xuống, thương = kéo về rồi đâm thẳng. Vũ khí khác giữ vung vanilla.
- **Quét nhiều mục tiêu** (entity/AoeUnitEntity.sweepExtra): kiếm gây 50%, rìu/chùy/đao gây 60% sát thương cơ bản cho địch đứng cạnh, trong cung 2.2 block phía trước người đánh (thêm vào đòn chính).
- Phân loại vũ khí dùng chung: combat/MeleeStyle.kind (client + server, cũng dùng cho hiệu ứng đánh của v167).
- **Chưa làm**: hệ thống cấp / thành thạo vũ khí (phần lên level đã bỏ theo yêu cầu), tăng tầm đánh cho thương, đánh hai tay, tốc độ đánh riêng từng vũ khí.
- Kiểm tra: Men-at-arms / Long Swordsman (chém ngang, đổi chiều), Militia / Woad Raider (bổ), Spearman / Pikeman (đâm), đánh 2 địch đứng gần nhau (có trúng cả hai), đồng đội không bị quét trúng, công trình không bị ảnh hưởng.

## v169 — UNTESTED (chưa biên dịch, chưa chạy) — chỉ hiệu ứng, không đánh lan
- Bỏ hoàn toàn sát thương quét nhiều mục tiêu của v168 (AoeUnitEntity.sweepExtra đã xóa). Đòn đánh chỉ mục tiêu chính như cũ.
- Giữ: kiểu vung theo vũ khí (chém ngang đổi chiều / bổ từ trên / đâm thẳng) và hiệu ứng đòn của v167.
- Đánh lan chỉ dành cho đơn vị / nâng cấp cụ thể về sau (chưa làm).

## v170 — UNTESTED (chưa biên dịch, chưa chạy) — Royal Saiones thay Cavalier cho Goths (MOD-ONLY, không khớp AoE2 DE)
- **Royal Saiones**: kỵ binh Imperial Age ở Stable, nâng cấp từ Knight (240F 220G, 70s — tự đặt, rẻ hơn Cavalier ~20%). Máu 34 (Cavalier 40), tốc độ 0.32 (Cavalier 0.30), giáp da [2,4,3,1] (Cavalier sắt [3,7,5,2]), thương nhẹ (sát thương 2.0, Steppe Lancer 3.0), khiên tròn tái dùng kiểu kite, màu đỏ-trắng-vàng theo ảnh tham khảo.
- **Goths**: không còn Cavalier, Rocket Soldier, Bombard Cannon. Huskarl, Anarchy, Perfusion không đổi. Civ khác vẫn có Cavalier; civ khác không thấy Royal Saiones.
- File chính đã sửa: tools/aoe2_sets.py (SETS, _U, MOUNTS, _TAGS, SHIELD), tools/aoe2_civs.py (lacks Goths + CIV_ONLY_UPGRADES), tools/skins.py, tools/unit_info.py, tools/gen_unit_icons.py, ModArmorMaterials, ModItems (thương + khiên + giáp), Techs (up STABLE).
- Kiểm tra: Goths có Stable Imperial -> nâng Knight thành Royal Saiones; Goths không đặt được Cavalier / Rocket Soldier / Bombard; civ khác không có Royal Saiones; hình người (đỏ-trắng-vàng, thương dài, khiên tròn) và icon; công thức chế tạo giáp (ingredient redstone) không trùng.

## v171 — UNTESTED (chưa biên dịch, chưa chạy) — Royal Saiones chỉnh lại
- **Sát thương**: thương 3.5 + tier 1.0 = 4.5, hơn Steppe Lancer (4.0), kém Cavalier (6.0). Vẫn là kỵ binh hạng nặng.
- **Hình ảnh**: mũ kettle, áo giáp vảy thép + bảo vệ cẳng tay, ủng cao hơn, tóc nâu và râu đầy để khác Steppe Lancer. Giáp vẫn nhuộm theo màu người chơi.
- Kiểm tra: so sánh sát thương với Steppe Lancer và Cavalier; hình người trên ngựa trong game.

## v172 — UNTESTED (chưa biên dịch, chưa chạy) — Smoke Bomber (Mông Cổ, MOD-ONLY, không có trong AoE2 DE)
- **Smoke Bomber**: lính đi bộ hỗ trợ ở Archery Range, Castle Age, chỉ Mông Cổ (civ khác bị khóa). 0F 40W 45G, 28s (giá tự đặt). Máu 24, tốc độ 0.29, giáp da. KHÔNG có đòn đánh.
- **Cơ chế**: cứ 6 giây (120 tick) ném một bình gốm vào địch trong 10 block, ưu tiên kẻ chưa bị khói. Bình bay vòng cung (hạt khói + vụn gốm), nổ khói khi chạm. Địch trúng bị hiệu ứng **Smoked** 8 giây: sát thương gây ra giảm 40% (cận chiến, tên, đạn, công thành; event/SmokeEvents). Khói lởn vởn quanh địch bị dính.
- **Hình**: giáp nâu đỏ theo ảnh (mũ lông, áo choàng da, vảy), bình gốm có băng sắt + ngòi cháy; tay ném kiểu giơ cao rồi vung (AoeUnitModel, kind "throw").
- File mới: registry/ModEffects, effect/SmokedEffect, event/SmokeEvents, entity/goal/SmokeThrowGoal, tools/gen_effect_icons.py. Sửa: Aoe2Mod, AoeUnitEntity (goal), TrainRecipe, ModArmorMaterials, ModItems, tools (sets, civs, skins, unit_info, gen_data, gen_units, weapon_art).
- Kiểm tra: Mông Cổ train được ở Archery Range sau khi lên Castle, civ khác không thấy; ném đúng 6s/lần; lính địch bị khói đánh yếu đi (so sánh sát thương trước/sau); không bị ném lại khi còn khói; không tự đánh cận chiến; lệnh tấn công / HOLD hoạt động; hiệu ứng hiện trên HUD khi người chơi bị trúng (icon textures/mob_effect/smoked.png).

## v173 — UNTESTED (chưa biên dịch, chưa chạy) — Smoke Bomber chỉnh lại
- Giảm sát thương gây ra còn **30%** (trước 40%), vẫn 8 giây, hồi 6 giây.
- Chuyển sang **Imperial Age** (TrainRecipe tuổi 3, SETS "Imperial Age").
- **Giáp tốt hơn**: [3,6,4,2] giáp xích (trước [2,3,2,1] da), áo vảy thép, nguyên liệu sắt + đất sét; máu 30 (trước 24).
- Kiểm tra: không train được trước Imperial; số sát thương địch giảm 30% khi dính khói; công thức giáp (iron + clay) không trùng.

## v174 — UNTESTED (chưa biên dịch, chưa chạy)
- Smoke Bomber: thời gian khói (Smoked) giảm còn **5 giây** (100 tick; trước 8 giây). Vẫn giảm 30% sát thương gây ra, ném mỗi 6 giây.

## v175 — Chinese Fork Cart line (UNTESTED, uncompiled)
- Chinese lose Battering/Capped/Siege Ram; Siege Workshop trains Fork Cart (Castle, 120W 60G) -> Heavy Fork Cart (Imperial, 500W 400G). Mod-only addition (source: Empires: Dawn of the Modern World wiki; not in AoE2 DE). All numbers are my own guesses, unbalanced.
- HP 60 / 80 (rams 90/102/138); building damage 95 / 115, reload 90 ticks. Only attacks buildings.
- Every 3rd hit on the same building adds +12% damage to later hits (max +96%); resets on target change/stop.
- Check: Chinese cannot train rams; other civs cannot train Fork Cart; model/icon look; damage escalation visible via building HP; Heavy upgrade works.

## v176 — Fork Cart redesigned (Empire Earth style) (UNTESTED, uncompiled)
- New model: gantry + lever arm with counterweight; heavy iron blade (Heavy: wider, 3 prongs) is held raised, slammed down onto the building, held ~2 ticks, then hauled up slowly (16-tick client animation per hit, SiegeModel.FORK_START). Removed the old thrusting prong beam.
- Hits: stone-brick debris particles per hit; every 3rd hit (the damage-escalation hit) spawns more debris, smoke and a stone-break sound.
- Check: blade rest pose raised; slam lines up with damage/sound; blade doesn't clip the cart; per-entity animation independent between several carts.

## v177 — Opening music at match start (UNTESTED, uncompiled)
- User-supplied shamburger6.wav converted to OGG (vorbis q4, 44.1 kHz stereo, 5:06, 4.7 MB) -> sounds/match_start.ogg (stream:true), event `aoe2:match_start`.
- Played once to every online player right when the match begins (MatchControl.begin, next to the "GO" title) through ClientboundSoundEntityPacket on the MUSIC channel (volume follows the Music slider).
- Check: plays at match start; stops/not looping; Music slider controls it; vanilla music doesn't overlap badly; (not yet: stop on defeat/leave, loop). Copyright of the track is the user's responsibility.

## v178 — Smoke Bomber + Fork Cart effects polish (UNTESTED, uncompiled)
- Smoke Bomber: fuse lit on throw (flint sound + sparks), burning-fuse + long smoke trail while the pot flies, flash + ground smoke ring on impact, a lingering smoke cloud at the impact point (~3 s), and the Smoked victim now has a swirling smoke ring around the body (SmokedEffect). Gameplay unchanged (−30% damage, 5 s, 6 s cooldown).
- Fork Cart: damage + debris are now delayed ~3 ticks to match the blade's fall (forkImpact); chain-release sound on drop, chain-pull sound ~3 ticks after impact; sparks, dust ring on the ground, stone-break sound; every 3rd hit adds more debris, smoke and a boom; the cart body rocks slightly on impact (client, damped, SiegeModel base.xRot).
- Check: timing of damage vs blade; the cart rock direction/size; too many particles with several units (perf).

## v179 — Fog leak fix, HUD row, Civ Info screen (UNTESTED, uncompiled)
1. Fog leak: jumping/dragging the camera on the minimap showed unexplored terrain un-fogged for up to 0.5 s (fog grid refreshed only every 10 ticks, and not at all for chunks arriving later). Now `RtsCamera.focusOn` calls `Fog.invalidate()`; Fog updates every tick while the focus moves, every 3 ticks while some cells have no chunk yet, else every 10. Check: drag on the minimap into black areas: terrain should stay black. Watch FPS while dragging (grid rebuild each tick).
2. Top-right buttons (Build, Diplomacy, Idle, Civ info, Rally) are now a horizontal row of 16 px buttons (was a 22 px column). Minimap smaller (square 80–116 px, was 112–168); command panel reserve MINIMAP_W 182 -> 134.
3. New Civ info button (flag icon) -> CivInfoScreen: tab Bonuses (civ bonus text) and tab Tech tree (per building rows of unit/tech icons; green frame = available, red = not in civ tree; hover for name; mouse wheel scrolls). Reads ClientTech.civ / civHas. Check: icon availability (some tech icons may be missing -> purple/black), text overflow, scrolling, Esc/Close returns to the command screen.

## v180 — Dummy Target (UNTESTED, uncompiled)
- New mob `aoe2:dummy_target` (class DummyTarget: Mob + Enemy, 2000 HP, no AI, no knockback, no pushing, never despawns). Straw-man look: vanilla humanoid model (ModelLayers.PLAYER) + generated texture textures/entity/dummy_target.png (UV layout guessed: red/white target on chest, X eyes).
- Name above it shows the last hit's damage ("-12.3"); full heal + name reset after 5 s without hits; invulnerableTime reset to 0 so every hit counts.
- Spawn egg `dummy_target_spawn_egg` (creative tab) and `/aoe2 cheat dummy` (spawns where you aim, like `cheat build`: 60 blocks, uses the player's view ray, NOT the RTS mouse cursor — in RTS camera mode it may land somewhere else; use the egg there).
- Units/towers/siege of your own treat it as an enemy (Enemy mobs). Check: units auto-attack it; damage numbers appear; no riding/pushing; renderer texture ok.

## v181 — Vanilla bow / crossbow poses and shooting cycle (UNTESTED, uncompiled)
- AoeUnitModel: for BOW / LONGBOW / CROSSBOW units holding a bow/crossbow, the arms now use pure vanilla poses (no custom blending): bow = BOW_AND_ARROW while aggressive/using, else ITEM; crossbow = CROSSBOW_CHARGE while loading, CROSSBOW_HOLD when loaded or aggressive, else ITEM. Javelin/axe/cannon units keep the old custom aim blend.
- UnitRangedAttackGoal: units now really "use" the item like vanilla mobs: bow draws for ~20 ticks (startUsingItem) then releases and fires; crossbow loads ~20 ticks (charged bolt shown via setCharged), is held loaded ~6 ticks, then fires and unloads. Goal stops/loses target -> string released.
- ClientModEvents: pull/pulling/charged/firework item predicates now registered for EVERY aoe2 BowItem/CrossbowItem (before: only some; Chu Ko Nu and Mangudai crossbows/bows were missing for crossbows).
- Check: archers on foot and on horse (cavalry archer, mangudai), pillager, arbalester, Chu Ko Nu (3-bolt volley: only first shot's visual), mounted crossbowman; bow texture changes while drawing; no weird head/arm poses; no arrow spam/desync; units still fire with the same interval.

## v182 — Units acquire targets behind buildings (UNTESTED, uncompiled)
- AoeUnitEntity target goals #4 (Enemy mobs, e.g. Dummy Target) and #5 (diplomatic enemies): `mustSee` true -> false. With mustSee=true vanilla requires line of sight to pick AND keep a target (drops it after 3 s unseen), so targets behind buildings/trees were ignored or abandoned. Range is unchanged (FOLLOW_RANGE 32).
- Still limited by: stance must be AGGRESSIVE; melee units need a walkable path (fully walled-in target = no attack); ranged units still need line of sight to actually shoot, so they walk around until they see it; DefendOwner goals (#1/#2) can pull units onto whatever the player last hit.
- Check: Dummy Target behind a house, units set to Aggressive should walk around and attack it.

## v183 — RTS default: units idle but aggressive (UNTESTED, uncompiled)
- Cause of "units sometimes don't attack": RTS-trained units (OwnedBlockEntity.spawnAt) started with command HOLD, which stops navigation every tick (stand ground), so melee units only hit what walks into reach; arriving at a MOVE rally point also set HOLD.
- New `UnitCommand.IDLE` (appended after MOVE): stands still, no follow/wander, but chases and attacks per stance. RTS spawns now use IDLE + stance AGGRESSIVE (explicit); reaching a rally point -> IDLE. The Stop button / right-click cycle still give real HOLD. UnitOrderScreen shows only the first 4 commands (IDLE has no button).
- Existing saved units keep their old command (HOLD) until you press an order.
- Check: train/cheat-spawn units, they should engage a Dummy Target behind a house; Stop button makes them stand ground again; units that finish MOVE now chase nearby enemies.

## v184 — Dummy Target is attacked only on command (UNTESTED, uncompiled)
- Units no longer auto-acquire the Dummy Target (auto-target goal #4 excludes DummyTarget; Smoke Bomber's victim scan also skips it unless it is the unit's current target). Attack orders from the player (and "defend owner" targets: whatever you last hit) still work.
- Towers/Keeps/Castles (BuildingDefense.isFoe) still shoot it, so you can test tower effects; say if you want that off too.

## v185 — Archers face the target (UNTESTED, uncompiled)
- Suspected cause of "still wrong" bow poses: vanilla BOW_AND_ARROW / CROSSBOW poses aim the arms along the HEAD yaw, but our archers only turned the head (up to 75° from the body, mounted riders only ±60° from the horse), so the bow pointed sideways while the body stayed put.
- UnitRangedAttackGoal: foot bow/crossbow units now rotate yRot + yBodyRot toward the target (max 35°/tick) while they can see it.
- AoeUnitEntity.tick: mounted bow/crossbow riders (aggressive) turn the torso up to ±110° from the horse toward the target (yHeadRot follows within ±10°); other riders keep ±60°.
- Not changed: item display transforms use the vanilla bow/crossbow rotations/translations but scale 1.4 (vanilla 0.9); if the bow still looks too big, change BOW_DISPLAY / CROSSBOW_DISPLAY in tools/gen_data.py.
- Check: foot archers/crossbowmen aim straight at the target; cavalry archers sit turned toward the target while the horse faces elsewhere; no jitter when the target moves; if still off, screenshot from the side + say which unit.

## v186 — Dummy Target shows "Smoked" status (UNTESTED, uncompiled)
- Smoke Bomber deals no damage, so the Dummy Target gave no feedback. Its name now reads "Dummy Target - Smoked 4.3s" while the Smoked effect is active (shown when no hit in the last 5 s).
- Reminder: since v184 units never auto-target the Dummy Target; select the Smoke Bomber and give an attack order on it (it must be within ~18 blocks with a line of sight to throw; throws every 6 s). Report if the name never changes after a direct attack order.

## v187 — Smoke Bomber throw range 18 (UNTESTED, uncompiled)
- Throw range raised from 10 to 18 blocks (same as Cavalry Archer / Style.BOW). It approaches to 16 blocks, keeps min distance 4. Flight time capped at 30 ticks (was 22) so long throws still arc.

## v188 — Weapon shading pass + remaining economy bonuses (UNTESTED, uncompiled)
- **Weapon visuals** (tools/gen_hd.py `hd_item`): Phong-style specular highlight from the top-left light on a blurred height map (metal strongest, gold/wood subtle), cavity darkening for crevices (crossguards, wraps, rivets), bottom-right edge shading. Applies to all weapon/shield/armor item icons (64x64). Checked in a contact sheet: blades are brighter, details crisper. Check in-game in hand and in the inventory; if metal looks too white, lower the 62.0 / 34.0 / 12.0 multipliers in gen_hd.py.
- **Britons**: Town Center costs 50% less wood (137 instead of 275); shepherds (hunters killing livestock: sheep, cows, pigs, chickens) hit 25% faster.
- **Mongols**: hunters work 40% faster (attack cooldown 14 -> 10 ticks) on all prey.
- **Franks**: Castle costs 15% less (552 stone); Horse Collar / Heavy Plow / Crop Rotation cost no food (wood still paid).
- **Byzantines**: Imperial Age costs 33% less (menu shows the full price, you pay less, same as the Chinese/Goths tech discount).
- **Goths**: wild game (deer, boar...; not livestock) gives 20% more meat. This stands in for "hunting lasts 20% longer" (a simplified, mod-adapted version).
- New `economy/BuildCost.java` used by BuildingItem.placeAt, RTS wall placement, construction refund, and the client afford/cost display (reads ClientTech.civ). Check: as Britons place a Town Center, the cost tooltip and the deducted wood show 137; cancel the site and the same amount is refunded.
- Not done: Chinese Town Center +7 LOS, Byzantine stronger buildings, Franks/Mongols team bonuses.

## v189 — Remaining bonuses: Chinese TC LOS, Byzantine building HP, Franks/Mongols team LOS (UNTESTED, uncompiled)
- **Chinese**: own Town Centers reveal fog +14 blocks (7 tiles x 2 blocks; Minimap `collectSources`, `Marker.tc`). Check: radius around a TC is 46 (32+14) instead of 32.
- **Byzantines**: building max HP x1.10 / 1.20 / 1.30 / 1.40 in Dark / Feudal / Castle / Imperial (`BuildingHealth.civMul`, applied in OwnedBlockEntity.getMaxHp and the building stats line in CommandScreen). Check: a Byzantine Barracks shows more HP than another civ's, and it rises on the next Age.
- **Franks team bonus**: own Knight / Cavalier / Paladin see +4 blocks farther. **Mongols team bonus**: Scout / Light Cavalry / Hussar +4 blocks. Applies when you or an ally is that civ. The "team civs" list rides on SyncTech after the civ id (`chinese;franks,mongols`), so it refreshes on the next tech/age sync, not instantly when an ally changes. Allies' own units already share their vision at the base radius (no bonus added for them).
- **Unverified**: the Mongols team bonus is written from memory (Scout line +2 LOS); the Franks one is Knights +2 LOS. Please compare with aoe2techtree.net if you can.

## v190 — Wild game no longer despawns when the camera moves away (UNTESTED, uncompiled)
- Cause: in RTS mode the player entity is teleported to the camera (RtsRecenter), so deer/boar/elephants near the old spot counted as "far from the player" and vanilla despawned them (instantly beyond 128 blocks, randomly beyond 32). WildGameEntity now never despawns (like vanilla Animals). Vanilla livestock was already persistent.
- Caveats: only entities in loaded chunks move; game in chunks nobody loads stands still until the camera comes back. Existing already-despawned animals do not return. If animals still vanish, report whether the whole herd disappears at once and the distance.

## v191 — RTS camera matched to Reign of Nether, simpler move marker (UNTESTED, uncompiled)
Numbers read from the RoN 1.5.1 jar (OrthoviewClientEvents) and checked against the video: orthographic projection, pitch 45, default yaw 135, zoom = visible height in blocks (default 30, min 10, max 90, scroll step 1), the screen shows ground lines at ~35 degrees (matches the video).
- **Zoom**: default 30 (was 22), range 10-90 (was 10-80), linear step of 1 per scroll notch (was x0.88 per notch). Pan speed scales with the zoom the same as before.
- **Projection**: vanilla has no orthographic mode without a mixin (RoN uses one). The camera is now a fixed 150 blocks from the focus point and the vertical FOV is computed so the visible height equals the zoom (FOV ~11 at zoom 30, ~33 at zoom 90), instead of the old fixed FOV 24 with a close camera. Perspective is roughly halved but NOT zero: far parts of the screen are ~10-15% smaller than near parts. Going further needs a mixin (extra build setup); say if you want that.
- **Check**: at default zoom the screen should show about 30 blocks vertically (a villager about 1/15 of the screen height); buildings should look as in the RoN video. If thin layers flicker (z-fighting), lower CAM_DIST in RtsCamera.java (150) to ~110; if the view is still too "perspective", raise it (max safe ~200).
- **Move marker** (CommandScreen): replaced the expanding yellow outline + dotted line with RoN's solid green square on the ground and a thin solid green line from each selected unit; it disappears once the units reach it (max 9 s). Attack orders show a red square for 1.2 s. Selection outline (green box, white/colored hover) is unchanged: RoN uses the same kind of box outline.

## v192 — True orthographic RTS camera through a Mixin, like RoN (UNTESTED, uncompiled)
- New: `mixin/GameRendererMixin` (replaces `GameRenderer.getProjectionMatrix` with an orthographic matrix while the RTS camera is on: height = zoom blocks, near/far +-3000, same as RoN) and `mixin/FrustumMixin` (skips `offsetToFullyIncludeCameraCube` in ortho, same as RoN). Config: `src/main/resources/aoe2.mixins.json`, registered by `[[mixins]]` in mods.toml and `MixinConfigs` in the jar manifest. No Mixin Gradle plugin / refmap: the target method is given with both names (`getProjectionMatrix`, SRG `m_253088_`; `offsetToFullyIncludeCameraCube`, `m_194441_`) and `remap=false`. `required:false` + `defaultRequire:0`, so if a mixin cannot apply the game still starts and the camera falls back to the v191 near-orthographic perspective (`RtsCamera.orthoWorking()` stays false).
- Ortho mode: camera 100 blocks from the focus point; `CommandView.origin(mx,my)` / `ray` / `project` and `RtsCamera.groundCorners` (minimap frame) use parallel rays; entity occlusion test (`ClientOcclusion`) starts its ray `originFor(target)` 100 blocks behind along the view direction. Picking, selection boxes, markers, placement previews must line up with the world: this is the main thing to test (click a unit/building/ground at the screen corners and the centre).
- Check the log at startup for `Mixin` errors mentioning aoe2.mixins.json. If the build fails with "package org.spongepowered.asm does not exist", add `compileOnly 'org.spongepowered:mixin:0.8.5'` to build.gradle dependencies (the repository https://repo.spongepowered.org/repository/maven-public/ may be needed). If the game crashes at startup because of the mixin, delete the `[[mixins]]` block in mods.toml and the `MixinConfigs` line in build.gradle to get back to v191 behaviour.
- Visible result when it works: straight parallel lines, no perspective at all, identical to RoN at the same zoom (30 default).

## v193 — Lower Castle and Siege Workshop (UNTESTED, uncompiled)
- Castle 32 -> 28 blocks tall: main keep body 2 lower (KEEP_Y 15 -> 13), the flagpole on top 1 shorter, and the template trimmed to the real top. Towers, walls, gatehouse unchanged.
- Siege Workshop 14 -> 13: one wall layer removed (`drop_layer` in bgrid.py): the walls are now plaster at y2-3 with the beam at y4, the roof drops with them; the hanging lanterns were re-placed. The big door is now 3 tall.
- Footprints unchanged (Castle 19x19, SW 15x13). Old placed buildings keep their old shape; place new ones. The hitbox height shrinks too (28 / 13). Check: the door of the SW is still walkable (3 high), units still spawn out of it, nothing floats.

## v194 — Tower / Castle / Bombard arrows and far units invisible from the RTS camera (UNTESTED, uncompiled)
- Server side of tower fire (BuildingDefense) was re-read and is unchanged and consistent (targets, range, cooldown), so the shots were most likely happening but not drawn: vanilla only renders an entity within (average bounding-box size x 64 x Entity Distance scale) blocks of the camera. An arrow is 0.5 -> 32 blocks, a villager/soldier ~1.05 -> ~67 blocks, a boulder ~1-2 -> 64-128, while the RTS camera sits 50-150 blocks from the ground (100 in orthographic mode, v192) -> arrows never drawn, units would disappear at the default zoom in v191/v192.
- Fix: while the RTS camera is on, `Entity.setViewScale(5.0)` (the maximum of the Entity Distance option; restored on exit). Arrows now render up to 160 blocks, units ~336.
- Check: stand an enemy/Dummy Target near a Watch Tower, Castle and Bombard Tower; arrows / cannonballs should be visible and the dummy should take damage numbers. If arrows are still invisible but the dummy takes damage, tell me and I will look at the arrow renderer; if it takes no damage, the problem is on the server side (tell me the owner / stance setup).

## v195 — Cobblestone ammo + Chemistry fire effects (UNTESTED, uncompiled)
- Mangonel, Onager, Siege Onager and Trebuchet (everything that threw the custom boulder item) now throw a cobblestone block item (spinning, scaled as before). Cannons (Bombard Cannon, Bombard Tower) still use the cannonball.
- After Chemistry (University) is researched: (a) arrows, crossbow bolts, javelins, throwing axes and Scorpion bolts of that player get sparks at the tip in flight (`entity/ChemistryFx`, server sends SMALL_FLAME + FIREWORK particles; gun units - Rocket Soldier, Huo Hu Gunner - and Rocket Carts are excluded); (b) Mangonel line + Trebuchet stones burn: vanilla fire block drawn around the cobblestone (BoulderRenderer) + flame/lava particles + a bigger flame burst on impact. Visual only: no extra damage, targets are not set on fire. The old always-on flame trail of plain boulders was removed (now only when burning).
- Check: before Chemistry the stone is a plain cobblestone with a smoke trail; after it, fire around it. Sparks on arrows should be visible from the RTS camera (v194 raised the entity render distance, the particles are separate). If the fire block looks too large/small, change `s * 0.6F` in ClientModEvents.BoulderRenderer. If the fire block shows as a flat/dark quad, tell me and I will switch to particles only.

## v196 — Camera diagnostics + FOV hardening, and no vanilla music in RTS (UNTESTED, uncompiled)
- The user's screenshot showed a wide, strongly perspective view (like FOV ~70 from a close camera) instead of RoN's flat 30-block view. The code path (Mixin ortho, or the fallback FOV ~11 deg from 150 blocks) should not look like that, so this build (a) sets the FOV at both HIGHEST and LOWEST priority, (b) makes `CommandView` picking use `RtsCamera.fov()` directly, and (c) writes a line to `logs/latest.log` every 5 s while the RTS camera is on: `[aoe2 v196] RTS camera: view=.. fovWanted=.. fovUsed=.. camDist=.. ortho=.. focusY=..`.
- A small `aoe2 v196` stamp is drawn at the bottom-left of the command screen so you can confirm the new jar is really the one running (an old jar would explain the screenshot).
- Check: expect `ortho=true` (Mixin working: perfectly parallel lines, 30 blocks tall) or, if the Mixin did not apply, `ortho=false fovWanted~11 fovUsed~11`. If `fovUsed` differs from `fovWanted`, something overrides the FOV: send me that log line. Also send any `Mixin` / `aoe2.mixins.json` lines from the log.
- New `client/MusicGuard`: while the world is RTS, every MUSIC-source sound that is not from `aoe2` (vanilla background music) is cancelled and the vanilla MusicManager is stopped each tick, so only the game's own opening track (`match_start`) plays. Discs and ambient sounds are unaffected.
- Check: no Minecraft background tune should start in an RTS world, even after waiting several minutes; the opening track still plays at match start.

## v197 — Flicker hardening, resource info on click, no tutorial toast, no "Zz" (UNTESTED, uncompiled)
- Units / animals that blink in and out: cause not confirmed (not reproducible here). Changes that should remove the likely causes: `noCulling = true` on soldiers, villagers, wild game, trade carts and the Dummy Target (no more frustum culling flicker with the narrow/orthographic camera); the "hidden behind a building/tree" outline (`ClientOcclusion`) now needs 2 identical checks in a row before it switches; fog-of-war (`Fog`) keeps drawing an entity for 0.4 s after it leaves the visible area; javelin entity tracking range 4 -> 10 and update interval 20 -> 2; wild game tracking range 8 -> 10. If it still blinks, say which units (own / enemy / animals), whether it is only at the edge of the screen, and send the v196+ `RTS camera:` log lines.
- Click a resource in the RTS camera (a small panel at the top centre, 9 s or until the next click): tree (Wood = 5 per connected log, the whole tree is counted), gold / stone / berry bush / fish shoal (`current / max`, asked from the server with the new `ResourceQuery` / `ResourceReply` packets; they regenerate so the number can go up), wild game (Food you get when it is killed + its HP). New files: `client/ResourceInfo`, two records in `ModNetwork`.
- The white tutorial toast is turned off (`client/NoTutorial`, sets the tutorial step to NONE once a world is loaded; this also saves tutorialStep:none in options.txt).
- Removed the yellow "Zz" over idle villagers (the idle-villager button in the top bar is unchanged).
- Check: click a tree, a gold/stone mine, a berry bush, a deer: panel shows the numbers; after a villager mines, click again: the number is lower. Check that clicking your own building still opens its training panel and that unit selection still works.

## v198 — Flicker while moving the camera (UNTESTED, uncompiled)
- User report: units blink in and out constantly whenever the camera moves. Likely causes handled: (1) the "hidden behind a building/tree" outline was recomputed every 4 ticks from the moving camera, so units at the edge of a hider toggled constantly; now the result is frozen while the camera moves/rotates/zooms (`RtsCamera.stillFor(250)`) and recomputed once it is still, on top of the 2-in-a-row hysteresis from v197. (2) Orthographic camera distance 100 -> 64 blocks (`ORTHO_DIST`): the image is identical in orthographic projection, but the camera now sits inside the chunk area vanilla keeps compiled around the camera, so far sections/entities are not dropped and rebuilt while the focus moves (suspected, not confirmed). Fallback (no Mixin) distance is unchanged (150).
- Check: drag the camera with WASD / screen edge over units: they must not blink. If they still do, send the `RTS camera:` log line (ortho=true/false) and say whether the blinking units are own units, enemies or animals, and whether the terrain also pops in and out at the far edge of the screen.

## v199 — Mixin loaded in runClient + render-distance cap on the fallback camera (UNTESTED, uncompiled)
- From the user's v198 log: `ortho=false fovWanted=11.42 fovUsed=70.00 camDist=150`. So in `runClient` the Mixin was NOT applied (no error, it just never ran) and the observed FOV stayed at 70.
- `build.gradle`: client run now has `args '-mixin.config=aoe2.mixins.json'` (the standard MixinGradle-less recipe), so the orthographic camera should switch on in `gradlew runClient`. (The built jar already lists it in the manifest.) Expected log: `ortho=true`.
- Fallback camera (no Mixin): `camDist` is now also capped to the render distance: horizontal offset must stay inside renderDistance*16 - 48 blocks (far screen edge was probably outside the chunk area vanilla keeps, which makes terrain/units pop while moving). Log shows `renderDist=`.
- New log fields: `fovEvents` (how many ComputeFov events fired), `fovIn` (value before our handler), `fovOut` (value after the last handler). If `fovEvents=0` the Forge FOV event never reaches us; if `fovOut` is not ~11.4 something overrides it.
- Check: `ortho=true` in the log, picture without any perspective, units stable while dragging the camera.

## v200 — Clouds off by default (UNTESTED, uncompiled)
- `client/NoTutorial` also sets Options > Video Settings > Clouds to Off the first time a world is loaded after each game start (saved to options.txt). If you turn clouds back on during that session they stay on until the next launch.

## v201 — Diagonal stripes over the screen + sudden exit from RTS mode (UNTESTED, uncompiled)
- Screenshot (v199, orthographic camera now working): the whole scene is covered by regular diagonal dark stripes. Cause (probable): in orthographic projection the near plane is -3000, so things BEHIND the camera are still drawn, in front of the scene: the cloud layer (y~192) above the camera. Fix: the RTS camera saves the Clouds option, forces it Off while active, and restores it on exit/logout. If stripes remain, it is probably rain/snow (also drawn around the camera): tell me the weather.
- Sudden exit from RTS: the camera used to leave RTS whenever the screen became null for any reason (a container-close packet, another screen closing, ...). Now, if the screen was closed by something other than G / Esc (those call exit() themselves first), the Command screen is reopened and a log line `RTS screen was closed by something else (last screen: X)` is written; `RtsCamera.exit()` now logs a stack trace (`who called exit`) so the real caller shows up in latest.log.
- Check: rotate a lot (Q/E, Alt+drag, middle drag). If it still leaves RTS, send the lines around `RtsCamera.exit() called` / `closed by something else`.

## v202 — UNTESTED (not compiled)
- Crossbow units (Chu Ko Nu, Arbalester...) always hold the crossbow with both hands like a Pillager (CROSSBOW_HOLD), also while idle/walking.
- Chu Ko Nu / Elite: new plumed dome helm, cream robe + player-colour trim, ornate gold embroidery on Elite.
- Fire Lancer / Elite: orange flame-crest helm + flame trim; Smoke Bomber: goggled hood, dark leather; Royal Saiones: spangenhelm. Check in-game that these armors look distinct.
- Villagers/horses/units inside berry bushes / fish shoals take no damage (new HazardEvents + non-suffocating blocks).
- Resource info on click: new OUTLINE-based picking (ResourceInfo.pick). Click gold / stone / berry bush / fish / tree in RTS camera: panel at top-centre. Log line: "resource click: deposit ...".
- Occlusion outline: glows if feet/mid/top blocked; ON immediately, OFF after 2 clear checks.
- Camera log line now also prints fogCulled= and glowing= (send latest.log if units still flicker).

## v203 — UNTESTED (not compiled)
- New mod-only Franks unit: Oriflamme Bearer (Castle, Castle Age; 60F 50G). It does not fight: it carries the royal banner and avoids monsters.
- Aura (radius 8 blocks, same owner, only Franks units that are Foot Soldiers [infantry/pike tags] or Light Horsemen [scout/light cavalry/hussar tags]): +12% attack speed and +1 pierce armor (projectile damage x0.94). Refreshed every 0.5 s, lasts 1.5 s after leaving. Gold sparkles above the bearer.
- Melee units now use AoeMeleeGoal (own 20-tick cooldown divided by 1 + unit.getCivRate()); ranged goals already used getCivRate. Check that normal melee units still attack at the same speed outside the aura.
- Test: summon as Franks (Castle / summon card), stand next to Militia/Spearman/Scout and compare attack speed with and without the bearer; other civs must not be able to train it.
- Not done: the stat panel does not show the +1 pierce armor from the aura.

## v204 — UNTESTED (not compiled)
- Oriflamme Bearer is now trained at the Barracks (Castle Age, Franks only) instead of the Castle. Check it appears in the Barracks list for Franks only and no longer in the Castle list.

## v205 — UNTESTED (not compiled)
- Carnyx Player (Celts only, Barracks, Castle Age; 50F 40G). Does not fight. When a foe is within 16 blocks it blows the carnyx (roar + notes), then every unit of the same owner within 10 blocks takes x0.70 damage from the first hit by an enemy living entity (melee or projectile) and x0.90 from the second; buff lasts at most 10 s; 15 s cooldown. Does not affect villagers or siege.
- Wagon Laager (Goths only, Siege Workshop, Castle Age; 120W 30G). Siege-pipeline unit with its own 3D model. Does not fight. Command Hold = planted: it stops, blocks (collidable) and takes up to 4 foot archers. Boarding ONLY by order: select foot archers, right-click the planted wagon (they walk over and climb on within 4.5 blocks, 30 s timeout). Moving the wagon out of Hold drops everyone; giving an archer a Move order drops that archer. Archers stand (not sit) on the deck.
- Things to check: passenger positions/height on the deck, archers actually shooting from the wagon, the wagon not drifting when archers' goals try to move it, planted wagon blocking enemy/own units, "Plant the wagon first" message, unit panel/icon for both new units.

## v206 — UNTESTED (not compiled)
- Wagon Laager is now a mobile wall: HP 260 (about 2x Palisade Wall's 250 on the unit HP scale; not calibrated against real damage numbers). No armor stat (the unit system has one armor value and siege units have none).
- Planting is PERMANENT: only the Hold order sent from the command panel (GroupOrder) plants it. After that the wagon never moves again (setCommand is ignored, travel is zero), blocks the way, and foot archers can board it (right-click the planted wagon with archers selected). Before planting, archers cannot board.
- Hold from the old right-click command cycle outside RTS does not plant. A Hold order on a mixed selection that includes a wagon will plant it.
- Test: Hold order on the wagon (message "Wagon Laager planted"), then try Move on it (must stay), board archers, kill it and check it blocks enemies meanwhile.

## v207 — UNTESTED (not compiled)
- Wagon Laager has its own "Plant" button: it takes the Farm slot of the order grid while a not-yet-planted wagon is selected (Farm comes back otherwise). Click twice to confirm (4 s window), sends GroupOrder.PLANT. The Hold button no longer plants it.
- Wagon armor 6 (vanilla armor points, one value for melee and pierce) as "slightly better than a Palisade Wall"; the AoE2 palisade is 2 melee / 5 pierce, which has no direct equivalent in this mod. Tune WAGON_ARMOR in AoeUnitEntity.
- New icon textures/gui/cmd/plant.png and lang keys gui.aoe2.panel.plant(.tip/.confirm).

## v208 — Xenon Hospital (Byzantines) — UNTESTED (chưa compile, chưa chạy)
- Công trình mới **Xenon Hospital** (chỉ Byzantines; tab quân sự của menu xây; Castle Age (đã đổi ở v209); 150 gỗ + 50 đá). Civ khác: không hiện trong menu, đặt bằng cách khác sẽ báo "civ unavailable".
- Hồi máu: mỗi giây +0.5 máu cho quân/dân làng/chủ của mình trong bán kính 8 ô quanh công trình (Monk = 1.5/giây).
- Huấn luyện Skirmisher (25F 35W, Castle Age). Hiện ở Tech tree của Byzantines.
Cần thử: (1) xây được, công trường hoàn thành, lõi ở giữa sảnh; (2) quân bị thương đứng cạnh hồi chậm; (3) mở bảng huấn luyện ra Skirmisher; (4) civ khác không thấy công trình; (5) công trình bị phá thì ngừng hồi.

## v209 — Hospital mở từ Castle Age + Monastery train Spearman (Byzantines) — UNTESTED (chưa compile, chưa chạy)
- Xenon Hospital và Skirmisher ở đó yêu cầu Castle Age (trước là Feudal).
- Byzantines: Monastery huấn luyện thêm dòng Spearman (35F 25W, Castle Age; tự thành Pikeman/Halberdier theo công nghệ Barracks đã có). Civ khác không thấy món này (TrainRecipe.civBlocked, kiểm ở server + TrainScreen + CommandScreen + CivInfoScreen).
Cần thử: Byzantines train spearman ở Monastery và lên đúng Pikeman/Halberdier; civ khác không thấy; hospital bị chặn ở Feudal.

## v210 — Varangian Guard + Elite Varangian Guard (Byzantines) — UNTESTED (chưa compile, chưa chạy)
- Đơn vị mới ở Castle (Castle Age): 65F 45G; Elite Varangian Guard nâng cấp ở Castle (Imperial, 750F 475G, 50s). Chỉ Byzantines.
- Chỉ số (theo wiki bạn gửi, quy đổi sang máu Minecraft như Huskarl/Woad ×0.6): máu 42 / 48 (gốc 70/80), sát thương tier 4/5 (gốc 13/17), tốc độ .29 (gốc 1.05), giáp 3-5-4-2 / 3-6-5-2 (gốc melee 2, pierce 1/2). Không có khiên.
- Khả năng: đánh trúng đơn vị địch thì chủ nhận vàng: 35/phút (Elite 42/phút), tính theo đòn đánh cách nhau 2 giây (VarangianEvents). Đánh công trình không sinh vàng.
- Vũ khí mới `axe_dane` (rìu Dane hai tay, sprite tự vẽ); mũ regular dùng kiểu "nasal", elite dùng "huskarl_elite" (tạm).
Cần thử: train ở Castle (Byzantines), vàng tăng khi đánh địch, upgrade Elite chuyển đúng unit, civ khác không thấy, skin/icon/trứng hiển thị đúng.

## v211 — Tách giáp cận chiến / giáp xuyên — UNTESTED (chưa compile, chưa chạy)
- Thuộc tính mới `aoe2:pierce_armor` (registry/ModAttributes, đồng bộ client). Thuộc tính ARMOR của vanilla = giáp cận chiến (melee armor).
- Giáp gốc từng đơn vị theo bảng AoE2 DE trong `unit/BaseArmor.java` (số theo trí nhớ, CHƯA kiểm chứng; đơn vị không có trong bảng giữ giáp trang bị cho cả hai). Giáp trang bị chỉ còn để hiển thị: AoeUnitEntity.refreshBaseArmor bù trừ cho tổng đúng bảng. Wagon Laager: 6/6. Varangian Guard 2/1, Elite 2/2.
- Sát thương đạn (IS_PROJECTILE) lên lính/dân làng tính theo giáp xuyên (ArmorEvents, công thức quy đổi từ giáp vanilla). Cận chiến vẫn dùng giáp cận chiến. Huskarl vẫn còn hệ số giảm đạn riêng (0.55/0.40) và Oriflamme (0.94) chồng thêm.
- Blacksmith: mỗi cấp giáp +1 cận chiến, xuyên +1/+1/+2; Gambesons +1 xuyên; Parthian +1 cận chiến +2 xuyên; Loom +1/+1; bonus civ "+giáp" cộng cả hai.
- UI: dòng thông tin hiện `MEL x  PRC y`; tooltip có hai dòng giáp.
LƯU Ý: lính đã có trong save cũ sẽ nhận giáp mới khi refresh lần đầu; nhiều đơn vị giảm giáp mạnh so với trước (trước dùng tổng giáp trang bị ~10-20) nên cần cân bằng lại.
Cần thử: tooltip hai số đúng, lính bị bắn mất máu theo giáp xuyên (Huskarl/skirmisher trâu hơn Archer), cận chiến theo giáp cận chiến, Blacksmith tăng đúng số.

## v212 — War Engineer (Chinese, Siege Workshop) — UNTESTED (chưa compile, chưa chạy)
- Đơn vị hỗ trợ mới, huấn luyện ở Siege Workshop (Castle Age), giá 60F 40W (tự đặt), chỉ Chinese. Không có tấn công.
- **Thuốc nổ:** chọn kỹ sư, chuột phải vào công trình kẻ thù: đi tới, đặt bọc, ngòi 4 giây rồi nổ gây 15% máu tối đa (bỏ qua giáp công trình). Mỗi kỹ sư 15 giây mới chuẩn bị được bọc khác; công trình đang có bọc thì không đặt thêm (diễn giải: một bọc tại một thời điểm, sau khi nổ có thể đặt lại). Kỹ sư chạy ra xa 7 block sau khi đặt.
- **Xây tường:** chọn kỹ sư, mở Build, chọn Palisade Wall / Stone Wall, kéo thả như dân làng; kỹ sư không đặt được công trình khác. Kỹ sư tính là thợ ở công trường (tốc độ xây như dân làng).
- **Sửa chữa:** khi rảnh tự đi sửa vũ khí công thành của mình / đồng minh trong 16 block, 6 máu/giây. (Dân làng trong mod hiện chưa sửa được gì nên chỉ kỹ sư sửa.)
- Không có cơ chế chui vào Ram: chỉ Wagon Laager có chỗ ngồi (chỉ foot archer), nên kỹ sư không lên được xe nào.
Cần thử: right-click công trình địch, kỹ sư đặt bọc và công trình mất 15% máu; chọn kỹ sư + Build + tường; sửa ram/mangonel bị thương; ra lệnh đi thì hủy việc đang làm; civ khác không thấy.

## v213 — Xenon Hospital trang trí lại — UNTESTED (chưa compile, chưa chạy)
- Công trình lớn hơn: 13x14x13 (trước 11x8x11). Sảnh thạch anh có cột + cửa sổ vòm, hiên cột + bậc thềm phía trước, mái ngói đỏ, mái vòm trung tâm có thập tự vàng, thập tự đỏ mặt tiền; bên trong có thảm đỏ, 6 giường, kệ sách, bục sách, bàn thuốc; sân có tường thấp + đèn, vườn hoa trước, giếng và vườn thảo dược sau.
- Lưu ý: kích thước đổi nên chiếm nhiều chỗ hơn khi đặt; hitbox/HP không đổi. Công trình đã xây theo bản v208-v212 giữ hình cũ.
Cần thử: đặt được, lõi ở giữa sảnh (6,0,6) đúng chỗ, không kẹt cửa, quân đi ra vào được, các khối nước/composter/cauldron đặt đúng trạng thái.

## v214 — art_override + kiếm Cataphract vẽ bằng AI — UNTESTED (chưa compile, chưa chạy)
- Cơ chế mới: thư mục `tools/art_override/`. File PNG vuông, nền trong suốt, kích thước tự nhiên (16/32/40...), tên trùng texture trong `textures/item` (hoặc có `_layer_` cho giáp) sẽ thay ảnh do script sinh; `tools/apply_overrides.py` chạy cuối `build_all.py`, phóng nguyên số lần (nearest) tới >= 64 px.
- Ảnh đầu tiên: `cataphract_sword.png` (40x40, vẽ bằng Gemini, đã bỏ nền caro, lấy lại lưới 40x40, gom 14 màu) -> ra file 80x80.
- Chưa đổi: Elite Cataphract Sword vẫn là ảnh script.
Cần thử: kiếm Cataphract hiện đúng trong inventory, tay cầm góc nhìn thứ nhất / thứ ba (model handheld giữ nguyên), không viền sáng quanh kiếm khi thu nhỏ.

## v215 — kiếm Elite Cataphract dùng chung kiểu kiếm mới — UNTESTED (chưa compile, chưa chạy)
- `art_override/elite_cataphract_sword.png`: cùng hình kiếm Cataphract (bỏ bản script xấu), thêm đường khảm vàng chạy dọc lưỡi và một dải vàng gần chắn tay. Cataphract thường: dùng bảng màu 26 màu mới (giữ màu chuôi xanh rõ hơn v214).
Cần thử: hai kiếm hiện đúng trong inventory và trên tay, phân biệt được Elite nhờ lưỡi vàng.

## v216 — rìu Varangian + mũ War Engineer vẽ bằng AI — UNTESTED (chưa compile, chưa chạy)
- `art_override/varangian_guard_axe.png` (80x80), `elite_varangian_guard_axe.png` (cùng hình + viền vàng ở lưỡi), `war_engineer_helmet_overlay.png` (120x120). Ảnh AI đã bỏ nền caro, lấy lại lưới pixel, gom màu.
- Icon mũ giáp là 2 lớp: lớp 0 xám được nhuộm theo màu, lớp 1 overlay giữ nguyên. Ảnh mũ nhiều màu nên đặt ở lớp overlay, lớp 0 để trong suốt (`war_engineer_helmet.png` trống). Hệ quả: nhuộm mũ chỉ đổi màu giáp mặc trên người, icon mũ không đổi màu.
- Giáp mặc trên người (layer 64x32) vẫn do script vẽ; chỉ icon vật phẩm đổi.
Cần thử: rìu hiện đúng trong inventory / trên tay (model handheld giữ nguyên), mũ hiện đúng màu không bị nhân màu nhuộm, mũ không còn mảng xám thừa.

## v217 — giáp mặc Chu Ko Nu / Elite Chu Ko Nu từ gói UV — UNTESTED (chưa compile, chưa chạy)
- 8 file `art_override/*chu_ko_nu_layer_{1,2}[_overlay].png` (64x32, theo khuôn UV giáp vanilla) thay lớp giáp mặc trên người do script vẽ; được phóng gấp đôi nearest thành 128x64 như các lớp giáp HD khác.
- Chỉ đổi giáp mặc; icon mũ/áo/quần/giày trong inventory của Chu Ko Nu vẫn do script vẽ.
Cần thử: lính Chu Ko Nu đội mũ/mặc áo hiện đúng chỗ (đầu, thân, tay, chân không lệch UV), Elite khác bản thường, lớp overlay không bị nhuộm sai màu, không lộ vùng trong suốt trên thân.
- (cập nhật v217) Lớp nền giáp bị NHÂN màu nhuộm trong game, nên gói Chu Ko Nu (nền nhiều màu) được `apply_overrides.py` gộp nền + overlay thành overlay, nền để trong suốt. Hệ quả: giáp Chu Ko Nu hiện đúng màu vẽ, không đổi theo màu nhuộm. Cần thử: màu giáp đúng như ảnh xem trước, không bị đỏ/tối hơn.

## v218 — giáp mặc Varangian Guard / War Engineer / Cataphract từ gói UV — UNTESTED (chưa compile, chưa chạy)
- 12 file `art_override/{varangian_guard,war_engineer,cataphract}_layer_{1,2}[_overlay].png` thay lớp giáp mặc trên người (64x32 -> 128x64). Lớp nền nhiều màu được gộp vào overlay như v217 (không bị nhân màu nhuộm).
- Elite Varangian Guard và Elite Cataphract vẫn dùng giáp do script vẽ (chưa có gói).
Cần thử: mũ War Engineer trên đầu khớp icon mũ, Varangian/Cataphract đúng vị trí UV, không lộ vùng trong suốt trên thân, màu không bị tối.

## v219 — liên nỏ Chu Ko Nu vẽ bằng Retro Diffusion — UNTESTED (chưa compile, chưa chạy)
- 12 file `art_override/{,elite_}chu_ko_nu_crossbow{,_pulling_0,_pulling_1,_pulling_2,_arrow,_firework}.png` (128x128): cùng một ảnh cho mọi trạng thái nên MẤT hiệu ứng kéo dây/lắp tên. Ảnh gốc 256 pixel được lật ngang, xoay 30 độ để nòng hướng lên phải, thu về 128x128 và gom 28 màu.
- Cần thử: nỏ hiện đúng trong inventory; góc cầm tay (model cha `minecraft:item/crossbow` với display tùy chỉnh) có thể lệch so với sprite cũ chéo 45 độ — nếu lệch cần chỉnh `display` trong models/item/*chu_ko_nu_crossbow*.json; kích thước 128x128 làm model 3D cầm tay nhiều mặt hơn (kiểm tra FPS khi nhiều lính).

## v220 — icon đơn vị Varangian Guard từ chân dung vẽ tay — UNTESTED (chưa compile, chưa chạy)
- `gen_unit_icons.py` hỗ trợ chân dung: `tools/art_override/portrait_<id>.png` (128x128). Icon 32x32 (gui/unit/<id>.png) cắt vùng mũ + vai của chân dung, thu về 28x28, vẫn giữ nền màu, khung, chấm bậc và huy hiệu kiếm. Bản elite dùng chung chân dung bản thường (khung vàng).
- Mới có chân dung `varangian_guard` (và elite dùng lại). Các đơn vị khác vẫn dùng mặt cắt từ skin.
Cần thử: icon hiện đúng trong bảng huấn luyện / bảng lệnh, nhìn rõ ở cỡ nhỏ; huy hiệu kiếm không che mặt quá nhiều.
- (sửa lỗi) `apply_overrides.py` bỏ qua file `portrait_*` (trước đó làm build_all dừng giữa chừng).

## v221 — icon đơn vị Cataphract / Elite Cataphract từ chân dung — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_cataphract.png`, `portrait_elite_cataphract.png` (256x256). Icon 32x32: cắt theo khung bao toàn thân kỵ binh (Cataphract), Elite cắt bỏ mũi kiếm giơ cao (CROP_FRAC trong gen_unit_icons.py), thu về 28x28, giữ nền/khung/chấm bậc/huy hiệu kiếm.
Cần thử: icon trong bảng huấn luyện/lệnh nhận ra được kỵ binh vàng; huy hiệu kiếm che chân ngựa nhưng không che kỵ sĩ.

## v222 — icon đơn vị Halberdier từ chân dung — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_halberdier.png` (256x256, lưới gốc chỉ 32x32 nên khá thô). Cắt lấy người lính (bỏ lưỡi kích), thu về 28x28 trong khung icon.
Cần thử: icon hiện đúng ở Barracks / bảng lệnh, nhận ra được lính giáp xám đội mũ vàng.

## v223 — icon đơn vị Huskarl / Elite Huskarl từ chân dung — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_huskarl.png`, `portrait_elite_huskarl.png` (256x256). Icon cắt nửa người trên (CROP_FRAC "huskarl"), thu về 28x28, giữ nền/khung/chấm bậc/huy hiệu kiếm. Elite khung vàng.
Cần thử: icon hiện ở Castle/bảng lệnh, phân biệt được Huskarl (xanh xám) và Elite (nâu xanh lá).

## v224 — icon Longbowman / Elite Longbowman từ chân dung — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_longbowman.png`, `portrait_elite_longbowman.png` (256x256). Icon cắt vùng người + cung (CROP_FRAC "longbowman"), thu về 28x28.
- Icon có chân dung dùng nền xám đậm trung tính thay cho nền màu đơn vị, để áo xanh và nâu không bị chìm. Elite khung vàng.
Cần thử: icon Longbowman dễ đọc ở bảng huấn luyện, cung hiện rõ, nền không làm mờ người.

## v225 — icon Throwing Axeman / Elite Throwing Axeman từ thẻ có khung — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_throwing_axeman.png` và `portrait_elite_throwing_axeman.png` là cắt sát đầu và thân từ ảnh thẻ (đã bỏ chữ NORMAL/ELITE, còn một phần khung gỗ/đá phía trên). Elite khung vàng.
- Ảnh thẻ nhỏ nên icon 32x32 vẫn còn mờ; lần sau nên gửi chân dung đơn lẻ.
Cần thử: icon Throwing Axeman đọc được ở bảng huấn luyện; bản Elite (giáp đen, sừng vàng) tách khỏi bản thường.

## v226 — icon giáp Chu Ko Nu / Elite (nhóm 1, 8 ảnh 32x32) — UNTESTED (chưa compile, chưa chạy)
- 8 file `art_override/{,elite_}chu_ko_nu_{helmet,chestplate,leggings,boots}_overlay.png` (32x32 -> 64x64) là icon nhiều màu nên đặt vào lớp overlay (không nhuộm). Lớp nền `X.png` để trong suốt, giống cách làm mũ War Engineer.
- Hệ quả: icon giáp Chu Ko Nu không đổi màu theo nhuộm; chỉ giáp mặc trên người mới nhuộm.
Cần thử: 4 icon mỗi bản hiện đúng trong inventory, không bị nhân màu; Elite khác bản thường.

## v227 — icon Mangudai / Elite Mangudai từ ảnh kỵ binh pixel — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_mangudai.png` (cắt quanh kỵ binh, nền trắng đã thành trong suốt); `portrait_elite_mangudai.png` là bản tăng sáng các chi tiết vàng (khác nhẹ), khung vàng.
- Nền icon Mangudai dùng màu xám be sáng (ngựa đen cần nền sáng để tách).
Cần thử: icon đọc được ở bảng huấn luyện; Elite khác bản thường (hiện chênh lệch nhỏ, có thể cần chỉnh màu tay).

## v228 — icon liên nỏ Chu Ko Nu / Elite (5 trạng thái, 32x32 -> 64x64) — UNTESTED (chưa compile, chưa chạy)
- 10 file `art_override/{,elite_}chu_ko_nu_crossbow{,_pulling_0,_pulling_1,_pulling_2,_arrow}.png` từ gói nhóm 2 (32x32, thay bản 128x128 của v219).
- Gói không có ảnh bắn pháo hoa (`_firework`): tạm dùng ảnh nghỉ cho hai file này. Cần vẽ riêng nếu dùng.
Cần thử: nỏ hiện đúng trong inventory; khi kéo dây đổi trạng thái đúng; cầm trên tay ở góc nhìn thứ ba không bị lệch hay quá nhỏ (ảnh 32 px nên chi tiết ít hơn bản 128 px cũ).

## v229 — icon Militia và Man-at-Arms từ ảnh full-body (Retro) — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_militia.png`, `portrait_man_at_arms.png`: ảnh toàn thân, nền trắng đã thành trong suốt, cắt bbox rồi thu về khung icon 28x28 (không cắt chân dung).
- Chưa làm: Long Swordsman, Two-Handed Swordsman, Champion (chờ chọn ảnh).
Cần thử: icon toàn thân đọc được ở cỡ 32 px; militia và man-at-arms khác nhau.

## v230 — icon Long Swordsman, Two-Handed Swordsman, Champion từ ảnh Retro — UNTESTED (chưa compile, chưa chạy)
- Chọn theo vũ khí và tông: Long Swordsman = mũ đỏ cầm kiếm dài (lưới 3x2, dưới giữa); Two-Handed Swordsman = lính giáp nâu cầm rìu lớn (lưới 2x2, trên trái); Champion = giáp vàng mũi nhọn (lưới 3x2, trên giữa). Các hình còn lại không dùng.
- Icon toàn thân, cắt bbox, thu về 28x28. Pip bậc: Long 2, Two-Handed 3, Champion 3 vàng (theo TIER trong gen_unit_icons.py).
Cần thử: 3 icon phân biệt được; Champion nổi bật ở bảng huấn luyện.

## v231 — giáp mặc nhóm 3 (Elite Varangian Guard, Elite Cataphract, và bản làm lại Varangian/Cataphract/War Engineer) — UNTESTED (chưa compile, chưa chạy)
- 20 file `art_override/*_layer_{1,2}[_overlay].png` (64x32 -> 128x64) từ gói nhóm 3. Đây là lần đầu có giáp mặc cho Elite Varangian Guard và Elite Cataphract; bản thường ba đơn vị được thay bằng bản mới.
- Lớp nền nhiều màu được gộp vào overlay như các bản trước (không bị nhân màu nhuộm).
Cần thử: Elite Varangian và Elite Cataphract đúng vị trí UV; màu không tối; mũ War Engineer khớp icon.

## v232 — icon đơn vị Chu Ko Nu từ chân dung tròn — UNTESTED (chưa compile, chưa chạy)
- `art_override/portrait_chu_ko_nu.png` (1024, nền trắng thành trong suốt); CROP_FRAC "chu_ko_nu" cắt vùng mũ + người + nỏ. Elite Chu Ko Nu dùng lại chân dung này (khung vàng, chấm bậc vàng); huy hiệu nỏ ở góc dưới phải.
Cần thử: icon đọc được ở bảng huấn luyện; nhận ra lính áo giáp đỏ cầm nỏ.

## v233 - Woad Raider icons (UNTESTED)
- New `tools/art_override/portrait_woad_raider.png` (spear replaced by an axe, trousers added) and `portrait_elite_woad_raider.png` (gold-edged blade); crop set in `CROP_FRAC`.
- Regenerated `textures/gui/unit/woad_raider.png` and `elite_woad_raider.png`.
- Check in game: both icons are readable in the Castle/Barracks menu and the Elite has the gold frame.
- NOT compiled or run in the sandbox.

## v234 - Yam Network replaces Nomads (UNTESTED)
- Mongols' Castle Age unique tech Nomads is now **Yam Network** (400F 300G, 50s): cavalry and cavalry archers +5% speed (MilTech.total), Stable trains ~10% faster (OwnedBlockEntity.serverTick).
- The Nomads effect is now a Mongols civ bonus from Imperial Age: destroyed Houses keep their population room (OwnedBlockEntity.onDestroyed; needs the owner online to read the civ).
- Check: Mongols see Yam Network in the Castle, other civs do not; Yam speeds up cavalry; a Mongol player in Imperial Age keeps pop room after a House is destroyed, a non-Mongol does not, a Mongol in Castle Age does not; the civ bonus list shows the new line.
- NOT compiled or run in the sandbox.

## v235 - Archer icon (UNTESTED)
- New `tools/art_override/portrait_archer.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/archer.png`.
- Check in game: the Archer icon is readable in the Archery Range menu.
- NOT compiled or run in the sandbox.

## v236 - Pillager icon (UNTESTED)
- New `tools/art_override/portrait_pillager.png`, crop in `CROP_FRAC`, light beige-grey background (the armor is near-black); regenerated `textures/gui/unit/pillager.png`.
- Check in game: the icon is readable in the Archery Range menu.
- NOT compiled or run in the sandbox.

## v237 - Arbalester icon (UNTESTED)
- New `tools/art_override/portrait_arbalester.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/arbalester.png`.
- Check in game: the icon is readable in the Archery Range menu.
- NOT compiled or run in the sandbox.

## v238 - Knight icon (UNTESTED)
- New `tools/art_override/portrait_knight.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/knight.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v239 - Cavalier icon (UNTESTED)
- New `tools/art_override/portrait_cavalier.png` (broken horse and shield fragments removed, rider only), crop in `CROP_FRAC`; regenerated `textures/gui/unit/cavalier.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v240 - Paladin icon (UNTESTED)
- New `tools/art_override/portrait_paladin.png` (kite shield with a gold cross added by me, drawn on the 128 px grid), crop on the rider in `CROP_FRAC`; regenerated `textures/gui/unit/paladin.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v241 - Light Cavalry icon (UNTESTED)
- New `tools/art_override/portrait_light_cavalry.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/light_cavalry.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v242 - Scout Cavalry icon (UNTESTED)
- New `tools/art_override/portrait_scout_cavalry.png`: the rider from the user's image composited by me onto a brown horse (horse reused from the Paladin art, recoloured, rider removed; a leg and boot added), crop in `CROP_FRAC`, light background; regenerated `textures/gui/unit/scout_cavalry.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v243 - Lobby "Play style" setting (UNTESTED)
- New lobby setting button (8th) "Play style: RTS / Adventure" (`MatchData.S_STYLE`, 0 = RTS default, 1 = Adventure); host-only like the other settings, changing it clears Ready.
- It is applied when the match starts (`MatchControl.tryStart` -> `PlayStyleData.set`) and is then locked: the button is disabled once the match is PLAYING, the server ignores the change, and `/aoe2 style ...` refuses with a message while a match is playing. `/aoe2 newgame` returns to the lobby and unlocks it.
- Old saves keep working (the settings array is padded with the default RTS).
- Check: host changes the button in the lobby, other players see it, Start applies the style (cards disabled in RTS, adventure behaviour otherwise); after Start the button is greyed and /aoe2 style is refused; /aoe2 newgame unlocks it.
- Not decided yet: Adventure lobbies still use the same Arabia start (Town Center, villagers, resources).
- NOT compiled or run in the sandbox.

## v244 - Spectator option in the lobby civ list (UNTESTED)
- The civ list (click a seated row's civ button) has a new last entry "Spectator" (`MatchData.SPECTATOR = -2`). Chosen by the player on their own seat.
- A Spectator seat does not count as a player and does not need to press Ready (`MatchControl.tryStart`), does not block a colour (`MatchData.colorUsed`), and at match start gets no start area: the player is moved to the centre of the map in Spectator mode, with the "spectating" message, and the seat is released (`MatchControl.begin`).
- Players who never sit were already spectators; this option just lets a seated player say so in the lobby (useful for hosts who only want to watch).
- Check: the new list entry shows and can be selected; a lobby of 1 player + 1 spectator can start with "Start now"; the spectator flies, is not given a Town Center and does not appear in match slots afterwards.
- Known limit: a Spectator still takes one of the 4 seats while in the lobby.
- NOT compiled or run in the sandbox.

## v245 - Play style resync + border effect option (UNTESTED)
- Reported: "chose RTS in the lobby but the match started as Adventure". The cause was NOT found by reading the code (the lobby value 0 maps to RTS and `begin` sets it). Hardening: the server now re-sends the play style to the player every time the lobby/match state is synced (`MatchControl.sync`), and the match start prints "Match started in <RTS|Adventure> mode." in chat so the real value can be read. If it still says Adventure after choosing RTS, report that chat line.
- New lobby setting #9 "Border effect: On/Off" (`MatchData.S_BORDER`, default On): Off sets the world border warning distance/time to 0 (no red screen edge), applied on change and on every Arabia login (`MatchControl.applyBorder`). It is locked after Start like Play style.
- Client option `hideBorderEffect` in `config/aoe2-client.toml` (new `ClientConfig`): hides the border wall for this player only, works in any world.
- New `LevelRendererMixin` cancels `LevelRenderer.renderWorldBorder` (official name, `remap=false`) when `ClientMatch.borderEffectOn()` is false. Only the official name is listed, so in a built jar (SRG names) it may not apply; in `runClient` it should. A wrong name is silently ignored (defaultRequire 0).
- Check: the setting shows and is greyed after Start; with Off, standing near the edge shows no red tint and, in runClient, no striped wall; `hideBorderEffect = true` hides the wall in any world.
- NOT compiled or run in the sandbox.

## v246 - Log fixes (UNTESTED)
- From the user's v244 log: 5 recipe load errors on every world load ("Unknown item 'aoe2:monk_helmet / boots / leggings / chestplate / staff'"). Monk is a unit only (no gear items registered), so `tools/build_all.py` now deletes the stale `monk_*.json` recipes after generating.
- The same log showed the RTS camera active (`ortho=true`) for the whole match and RTS research messages, i.e. the client style was RTS in that run; the "became Adventure" report could not be reproduced from it (see v245 notes for the added chat line).
- Harmless warning left alone: `aoe2:item/war_engineer_helmet` is 120x120 so the mip level is limited from 4 to 3.
- Check: world load log has no `RecipeManager` errors.
- NOT compiled or run in the sandbox.

## v247 - Play style taken from room settings during a match (UNTESTED)
- Reported: right at match start the game "falls back to default Minecraft" (no RTS camera). Cause not proven. Hardening: `ClientMatch.apply` now sets `PlayStyle.client` straight from the room setting `S_STYLE` whenever the match is PLAYING (no wait for the separate `SyncPlayStyle` packet) and re-arms the RTS auto-camera; logs "play style fixed from room settings" if it had to correct it.
- Check: start a match with Play style = RTS; the RTS camera should open by itself. If it still does not, send latest.log (look for "play style fixed", "RtsCamera.exit() called") and the chat line "Match started in ... mode."
- Also: armor UV template for the Gemini brief (`aoe2_armor_uv_template.png`, not part of the mod).
- NOT compiled or run in the sandbox.

## v248 - Group 4 armor icons from Gemini (UNTESTED)
- New 32x32 inventory icons (helmet/chestplate/leggings/boots) for cataphract, elite_cataphract, varangian_guard, elite_varangian_guard, plus war_engineer chestplate/leggings/boots, copied to `tools/art_override/` and applied by `build_all`. War Engineer helmet was not in the batch and is unchanged.
- Check: icons show in the inventory and the unit icon/GUI pages; they are items only (worn layers unchanged).
- NOT compiled or run in the sandbox.

## v249 - Group 4 worn armor layers from Gemini (UNTESTED)
- `<id>_layer_1.png` / `_layer_2.png` replaced for cataphract, elite_cataphract, varangian_guard, elite_varangian_guard, war_engineer (cut from 64x64 sheets drawn on the UV template; pixels outside the UV islands cleared). Applied by `build_all`/`apply_overrides` (colorful layers go to the untinted overlay).
- Check: wear each set and look from front, side and back for seams between faces, wrong parts (arms vs body) and missing pieces. Plumes were drawn outside the UV on the head sheet and were cleared, so helmets have no plume on the worn model.
- NOT compiled or run in the sandbox.

## v250 - Barracks batch 1 from Gemini: Militia + Man-at-Arms (UNTESTED)
- Replaced: weapon/shield items, 4 armor icons each and worn layers `layer_1/2` for militia and man_at_arms (cut from 2048x1024 / 4096x1024 / 1024x1024 sheets with exact 32/16-px blocks; all blocks were uniform).
- The two Gemini portraits were NOT installed: they are plain faceless busts (no weapon), weaker than the current unit icons. Kept in scratchpad `work/hold/`.
- Check: items in the inventory, worn armor from front/side/back.
- NOT compiled or run in the sandbox.

## v251 - Barracks batch 2 from Gemini: Spearman, Long Swordsman, Pikeman (UNTESTED)
- Replaced: weapons/shield, 4 armor icons each and worn layers `layer_1/2` (all blocks uniform). Portraits again not installed (same faceless-bust problem as batch 1).
- Check: inventory icons, worn armor from front/side/back.
- NOT compiled or run in the sandbox.

## v252 - Barracks batch 3 from Gemini: units 6-13 (UNTESTED)
- Replaced weapons/shield, 4 armor icons and worn layers for two_handed_swordsman, champion, halberdier, fire_lancer, elite_fire_lancer, oriflamme_bearer, carnyx_player, highlander (all blocks uniform). Portraits intentionally NOT installed (user's decision).
- With this, all 13 Barracks units have the new item art (portrait/unit-icon art unchanged).
- Check: inventory icons and worn armor (front/side/back); Fire Lancer vs Elite Fire Lancer should look different (gold).
- NOT compiled or run in the sandbox.

## v253 - Archery Range batch 1 from Gemini, 128 px icons (UNTESTED)
- New: archer (bow + 3 pulling frames), skirmisher and elite_skirmisher (javelin + shield), plus 4 armor icons and worn layers for archer, skirmisher, elite_skirmisher, pillager, arbalester. Item icons are now 128x128 (8-px blocks, all uniform). Crossbow weapon frames were NOT replaced (user: old ones are fine). Portraits not installed.
- Check: 128-px items look right in the inventory and in hand (the 3D model uses the same texture; bow pulling frames switch while drawing); no mip/atlas warnings in the log.
- NOT compiled or run in the sandbox.

## v254 - Militia unit icon (UNTESTED)
- New `portrait_militia.png` (user's bearded militiaman; black background removed by edge flood fill) with `CROP_FRAC["militia"] = (0.24, 0, 0.96, 0.60)` in `gen_unit_icons.py`; the 32x32 icon is regenerated by `build_all`.
- Check: Militia GUI icon in the train menu shows helmet and beard, not a blur.
- NOT compiled or run in the sandbox.

## v255 - Man-at-Arms unit icon (UNTESTED)
- New `portrait_man_at_arms.png` (full-body soldier with sword and round shield; white background removed by edge flood fill), `CROP_FRAC["man_at_arms"] = (0.28, 0.06, 0.98, 0.50)` (helmet + shield) and added to the light-background list in `gen_unit_icons.py` because the grey helmet vanishes on the dark gradient.
- Check: the 32x32 icon shows a helmeted head and a round shield.
- NOT compiled or run in the sandbox.

## v256 - Long Swordsman unit icon (UNTESTED)
- New `portrait_long_swordsman.png` (transparent PNG from the user; legs cropped out via `CROP_FRAC["long_swordsman"] = (0.24, 0.11, 0.88, 0.58)`, helmet + torso + shield). Default dark background (silver armor reads best on it).
- NOT compiled or run in the sandbox.

## v257 - Two-Handed Swordsman unit icon (UNTESTED)
- New `portrait_two_handed_swordsman.png` (transparent PNG from the user), `CROP_FRAC["two_handed_swordsman"] = (0.06, 0.03, 0.96, 0.66)`; default dark background.
- NOT compiled or run in the sandbox.

## v258 - Champion unit icon (UNTESTED)
- New `portrait_champion.png` (mini figure at top-left erased), `CROP_FRAC["champion"] = (0.26, 0.08, 0.95, 0.50)` (helmet, face, shoulder, sword; the gold shield is cropped out).
- NOT compiled or run in the sandbox.

## v259 - Skirmisher unit icon (UNTESTED)
- New `portrait_skirmisher.png` (transparent PNG from the user), `CROP_FRAC["skirmisher"] = (0.06, 0.02, 0.74, 0.62)` (spear head, face, tunic; most of the shield is outside the crop).
- NOT compiled or run in the sandbox.

## v260 - Elite Skirmisher unit icon (UNTESTED)
- New `portrait_elite_skirmisher.png` (transparent PNG from the user), `CROP_FRAC["elite_skirmisher"] = (0.08, 0, 0.86, 0.56)`: legs and base cut off (helmet, beard, spear head, shoulder).
- NOT compiled or run in the sandbox.

## v261 - Rocket Soldier unit icon (UNTESTED)
- New `portrait_rocket_soldier.png`, mirrored so the soldier faces left like the other icons (the gun and muzzle flash point to the left); `CROP_FRAC["rocket_soldier"] = (0.04, 0.15, 0.96, 0.62)`; added to the light-background list in `gen_unit_icons.py` (grey helmet).
- NOT compiled or run in the sandbox.

## v262 - Camel Rider unit icon (UNTESTED)
- New `portrait_camel_rider.png` (transparent PNG from the user), `CROP_FRAC["camel_rider"] = (0.04, 0, 0.98, 0.64)`: legs cut off (turban, face, sword, armor). Heavy Camel Rider is a separate unit id and keeps its old icon.
- NOT compiled or run in the sandbox.

## v263 - Heavy Camel Rider unit icon (UNTESTED)
- New `portrait_heavy_camel_rider.png`, `CROP_FRAC["heavy_camel_rider"] = (0.10, 0, 1.0, 0.60)`: legs cut off (hat, visor, armor).
- NOT compiled or run in the sandbox.

## v264 - Unit icons without the weapon-class badge (UNTESTED)
- `tools/gen_unit_icons.py`: new `SHOW_BADGE = False`; the bottom-right badge (melee/ranged/crossbow/monk) is no longer drawn, so portraits are fully visible. Tier diamonds (bottom-left) and the gold/bronze frame stay. Set `SHOW_BADGE = True` and rebuild to bring it back.
- Check: unit icons in the train menu and command bar show the full portrait.
- NOT compiled or run in the sandbox.

## v265 - Highlander unit icon (UNTESTED)
- New `portrait_highlander.png` (transparent PNG from the user), `CROP_FRAC["highlander"] = (0.12, 0, 0.88, 0.56)`: head, torso, sword hilt and round shield.
- NOT compiled or run in the sandbox.

## v266 - Pillager icon with the crossbow in front (UNTESTED)
- `portrait_pillager.png` edited from the user's image: the crossbow slung behind the back was erased and a new pixel-art crossbow (wood stock, steel prod, string, bolt; drawn on a 128 grid) is held across the chest, with the left glove drawn over it. `CROP_FRAC["pillager"] = (0.20, 0.04, 0.85, 0.68)`; removed from the light-background list (dark background shows the helmet and crossbow better).
- Check: the 32x32 icon shows a helmeted face and a diagonal crossbow across the body.
- NOT compiled or run in the sandbox.

## v267 - Pikeman unit icon (UNTESTED)
- New `portrait_pikeman.png` (transparent PNG from the user), `CROP_FRAC["pikeman"] = (0.16, 0, 1.0, 0.62)`: pointed helmet, beard, upper armor and the pike head.
- NOT compiled or run in the sandbox.

## v268 - Archery Range batch 2 from Gemini (UNTESTED)
- Installed 128-px weapons/bows (cavalry_archer and heavy_cavalry_archer bows with 3 pulling frames, rocket_soldier_cannon, huo_hu_gun, smoke_pot), plus 4 armor icons and worn layers for cavalry_archer, heavy_cavalry_archer, mounted_crossbowman, rocket_soldier, huo_hu_gunner, smoke_bomber. Mounted Crossbowman crossbow frames were NOT replaced (user keeps the old ones). No portraits in this batch.
- Archery Range is now fully covered for items and armor.
- Check: bows switch frames while drawing; cannon / gun / pot appear correctly in hand.
- NOT compiled or run in the sandbox.

## v269 - Spearman unit icon (UNTESTED)
- New `portrait_spearman.png` (user's image; the blue-white shield was erased, keeping the spear), `CROP_FRAC["spearman"] = (0.27, 0.07, 0.70, 0.50)`: helmet, torso and spear tip.
- NOT compiled or run in the sandbox.

## v270 - Stable batch 1 from Gemini: scout, light cavalry, hussar, knight (UNTESTED)
- Installed 128-px weapons/shields (scout lance; light cavalry sabre + shield; hussar sabre + eagle shield; knight lance, sword, shield), 4 armor icons and worn layers for the four units. Portraits in the zip were NOT installed (user: no unit icons from now on).
- Check: lance/sword/shield in hand, rider armor from front/side/back.
- NOT compiled or run in the sandbox.

## v271 - Mounted and Heavy Mounted Crossbowman unit icons (UNTESTED)
- New `portrait_mounted_crossbowman.png` and `portrait_heavy_mounted_crossbowman.png` (transparent PNGs from the user) with crops `(0.02,0.04,0.80,0.68)` and `(0.06,0.04,1.0,0.66)`; the heavy one uses the light background (silver plate).
- NOT compiled or run in the sandbox.

## v272 - Cavalry Archer and Heavy Cavalry Archer unit icons (UNTESTED)
- New `portrait_cavalry_archer.png` (blond archer drawing a bow) and `portrait_heavy_cavalry_archer.png` (plumed helmet, lamellar), crops `(0.10,0.03,0.98,0.62)` and `(0.30,0,1.0,0.62)`; dark background for both.
- NOT compiled or run in the sandbox.

## v273 - Monk unit icon (UNTESTED)
- New `portrait_monk.png` (bald bearded monk in a fur-trimmed blue robe, transparent PNG from the user), `CROP_FRAC["monk"] = (0.30, 0, 0.94, 0.52)` (head and shoulders). The old drawn cream hood is only used when no portrait exists.
- NOT compiled or run in the sandbox.

## v274 - Stable batch 2 from Gemini: units 5-11 (UNTESTED)
- Installed 128-px weapons/shields, 4 armor icons and worn layers for camel_rider, heavy_camel_rider, cavalier, paladin (lance, sword, shield), steppe_lancer, elite_steppe_lancer, royal_saiones. Tiny stray specks (<= 32 px, or isolated <= 64 px) removed from the armor icons. Portraits NOT installed.
- With this, all 11 Stable units have the new item art.
- Check: lances/swords/shields in hand, rider armor from front/side/back.
- NOT compiled or run in the sandbox.

## v275 - Steppe Lancer + Elite Steppe Lancer unit icons (UNTESTED)
- New `portrait_steppe_lancer.png` (blue-surcoat knight with banner; floating sword and stray speck removed) and `portrait_elite_steppe_lancer.png` (dark rider with red scarf; horse is cropped out). `CROP_FRAC` steppe_lancer `(0.30,0,0.80,0.50)`, elite_steppe_lancer `(0.43,0,1.0,0.44)`; elite uses the light background.
- NOT compiled or run in the sandbox.

## v276 - Huo Hu Gunner renamed Tiger Gunner + unit icon (UNTESTED)
- Display names only: "Huo Hu Gunner"/"Huo Hu Gun" -> "Tiger Gunner"/"Tiger Gun" (hat, robe, skirt, sandals, spawn egg, summon card, civ bonus text). Registry ids (`huo_hu_gunner`, `huo_hu_gun`) unchanged, so saves and recipes keep working.
- New `portrait_huo_hu_gunner.png` (red-plumed hat, dark robe, gun), crop `(0.22,0.03,0.98,0.58)`, light background.
- NOT compiled or run in the sandbox.

## v277 - Smoke Bomber unit icon (UNTESTED)
- New `portrait_smoke_bomber.png` (green vest, grey trousers, flail ball), crop `(0.32,0.10,0.70,0.46)` (head and chest), dark background.
- NOT compiled or run in the sandbox.

## v278 - Fire Lancer + Elite Fire Lancer unit icons (UNTESTED)
- New `portrait_fire_lancer.png` (spiked wide-brim hat, blue cloak, flaming lance) and `portrait_elite_fire_lancer.png` (plumed helmet, plate shoulders). Crops `(0.25,0,0.98,0.60)` and `(0.30,0,0.95,0.60)`, dark background.
- NOT compiled or run in the sandbox.

## v279 - Oriflamme Bearer unit icon (UNTESTED)
- New `portrait_oriflamme_bearer.png` (largest of three poses: helmet with wing crest, blue scarf, ochre tabard, blue pole), crop `(0.10,0.10,0.60,0.50)`, dark background.
- NOT compiled or run in the sandbox.

## v280 - Carnyx Player unit icon (UNTESTED)
- New `portrait_carnyx_player.png` (moustached warrior in a bell-topped helmet, blue cloak, braids); the image is already a bust, so no crop fraction is set (whole figure, padded square), dark background.
- NOT compiled or run in the sandbox.

## v281 - Elite Longbowman + Villager unit icons (UNTESTED)
- New `portrait_elite_longbowman.png` (replaces the shared Longbowman image for the Elite; 128x128 with its own grey background) and `portrait_villager.png` (128x128 with its own black background and frame). Crops `(0.12,0.08,0.92,0.70)` and `(0.07,0.07,0.93,0.93)` (inside the frame).
- The user states both images were drawn by Gemini.
- NOT compiled or run in the sandbox.

## v282 - Royal Saiones unit icon (UNTESTED)
- New `portrait_royal_saiones.png` (Goth rider with red round shield; made with Retro Diffusion by the user, 128x128; white sky flood-filled to transparent). Crop `(0.42,0,0.92,0.50)`, dark background.
- NOT compiled or run in the sandbox.

## v283 - Bombard Cannon unit icon (UNTESTED)
- New `portrait_bombard_cannon.png` (close-up of a bronze cannon on a wheeled carriage, brightness +25%), whole image used (no crop).
- `tools/gen_siege_art.py` now uses `gen_unit_icons.make_icon` for a siege unit when `portrait_<id>.png` exists in `art_override/`; otherwise it still renders the icon from the 3D model. This lets the other siege machines get hand-made icons later.
- NOT compiled or run in the sandbox.

## v284 - Hussar unit icon (UNTESTED)
- New `portrait_hussar.png` (winged hussar with a sabre, 128x128 Retro Diffusion image, kept with its own dark background), crop `(0.20,0,0.80,0.60)` (helmet and sabre).
- NOT compiled or run in the sandbox.

## Tool note (no build bump) - tech tree images
- New `tools/gen_tech_tree_images.py`: one PNG per civ in the style of a tech-tree board (card per building, column per age, arrows for upgrades/prerequisites, red X = civ lacks it, gold star = unique to the civ). Reads Techs.java, TrainRecipe.java, aoe2_civs.py and en_us.json, and uses the mod's own icons. Output: `../tech_trees_aoe_style/<civ>_tech_tree.png`.
- `tools/gen_tech_trees.py` (Graphviz version) now also parses the Blacksmith, Market and Monastery techs (smith/mkt/mon), which it missed before.
- Not part of the game: no change to the jar.

----

## v285 - Trebuchet icon (UNTESTED, not compiled)
- Unit GUI icon for Trebuchet from the Gemini image (portrait_trebuchet.png). Check the icon in the Siege Workshop menu.

## v286 - RTS camera auto-enter hardening (UNTESTED, not compiled)
- Log from v285 showed the match started at 12:27:03 but the RTS camera only became active at 12:27:19 (no errors). v286 re-opens the RTS screen ~1 s after the match starts if it is still not active (unless you closed it yourself with G), and logs "auto-opening RTS screen" / "RTS camera was not active during a running match".
- Test: host lobby, Start, and check the camera enters by itself within ~1 s. Press G (exits), confirm it does NOT re-enter on its own; press G again to re-enter. Send latest.log (lines with `aoe2`) if it still does not enter.

## v287 - Varangian Guard to Barracks, red attack lines, tower arrows, glow flicker (UNTESTED, not compiled)
- Varangian Guard (and the Elite Varangian Guard upgrade) are now trained/researched at the Barracks, not the Castle (Byzantines only).
- Attack orders: red 2-px lines from every selected unit to the target, a pulsing red square around it (follows a moving target), fades after ~2.2 s.
- Castle/Tower vs Dummy Target: the arrow starts at the building top, probably inside roof blocks, so it may have hit the building itself. Arrows now ignore block hits inside the shooter's own hitbox. Server log prints "[aoe2] CASTLE at ... fires at ..." once per building. If you still see no damage, send latest.log: no such line = target not found; line present = arrow problem.
- Unit flicker while rotating with Q/E: the "hidden behind a building" glow outline is now off while the camera moves and returns 0.25 s after it stops. If units still flicker, it is not the glow; tell me whether it is the units, the shadows or the outlines.
- Chat then no selection: could not find the cause in code or log (v285 log had no chat/camera event). v287 logs "chat closed: reopening command screen"; please repeat: press T, type, Enter, then try selecting; send latest.log.
- Includes v286 camera auto-enter hardening (the log you sent was still v285: check the first line shows "[aoe2 v287]" in the RTS camera log).

## v288 - Camera still not entering after Start: direct open + diagnostics (UNTESTED, not compiled)
- v287 log: after "The game has started" no "auto-opening" / "was not active" line appeared and no camera log, so the per-tick auto-enter never ran its branches; cause not found by reading code.
- v288: when the match starts (lobby -> playing) ClientMatch.apply now opens the RTS command screen directly (log: "match started: opening the RTS command screen directly"). RtsCamera also logs every 5 s while the camera is not active: "camera idle: style=... lobby=... autoDone=... userExited=... screen=...".
- Test: lobby -> Ready -> Start, expect the camera to enter by itself. If not, send latest.log (lines with `aoe2`, especially "camera idle" and "match started").

## v289 - Return to the command screen immediately after chat / cheat commands (UNTESTED, not compiled)
- Reported: after typing in chat (or a cheat command) clicking in RTS mode does nothing until G is pressed again. Cause not confirmed (the logs sent so far had no chat in them). v289 closes the RTS chat by going straight back to the SAME command screen in the same frame (before: a new screen one tick later, with a tick in between with no screen and the mouse grabbed). Log line: "chat closed: back to the command screen at once".
- Test: T, type, Enter, then click-select a unit; same with "/" and a cheat command; same with Esc to cancel the chat. If it still fails, send latest.log right after doing it once (lines with `aoe2`).

## v290 - Castle / tower arrows start outside the building (UNTESTED, not compiled)
- Screenshot (v287): 4 arrows hang motionless in the air at the corner points above the Castle when it "fires". Probable cause: the arrow is a vanilla Arrow on the client, which does not know about v287's "ignore blocks of the shooter" rule, so it collides/sticks client-side; or it spawns inside blocks.
- v290: each arrow now starts at the point where the line to the target leaves the building's hitbox (inflated 0.8), so it never touches the building. Same-line direction as before.
- Check: Castle / Watch Tower vs Dummy Target: arrows should leave the building and hit the dummy (damage numbers above it); no arrows left hanging. Server log line "[aoe2] CASTLE at ... fires at ..." (v287) is printed once per building; send latest.log if arrows still hang or the dummy takes no damage.

## v291 - Gates, tower focus fire, flicker switch (UNTESTED, not compiled)
- v287 log: CASTLE/KEEP did fire at the Dummy Target (server log "[aoe2] CASTLE ... fires at ... dummy_target"), so automatic fire works.
- Gates: found why they never opened: the block entity of a gate had NO ticker (OwnedBlock.getTicker only allowed buildings that train/research or defend), so GateLogic never ran and the gate stayed closed. Fixed. The gate is also wider: 8 blocks wide (was 6), opening 4 wide x 4 high (was 2 x 3); both gates regenerated (new template + icon). OLD placed gates keep the old shape: place new ones.
- Tower focus fire: towers / Keep / Bombard Tower / Castle can now be selected (click them; before only buildings with a menu could be). With one selected, right-click an enemy (e.g. Dummy Target) to make it the building's priority target for 20 s (message "Focus fire ordered."; red lines from the building to the target). Right-click on the ground still sets the rally point for the Castle.
- Flicker while moving the camera: the "hidden behind a building" outline is now OFF by default (config/aoe2-client.toml -> occlusionGlow = false). If units still flash while panning with this off, the outline was not the cause: tell me whether it is the whole unit or only the colour/outline, own or enemy units, and whether trees/terrain also blink.
- Check: place a Palisade Gate and a Stone Gate, walk units through; select a Watch Tower, right-click the Dummy Target.

## v292 - Civ info screen compacted like the tech tree images (UNTESTED, not compiled)
- The Civ info screen (small button, top right of the command screen) -> "Tech tree" tab is now a window up to 720 x 420 that scales with the screen, with one CARD per building (3 columns, cards packed into the shortest column), 16 px icons: units first, then techs. Green frame = available, gold frame + star = only your civ has it, dimmed + red X = not in your tech tree. Hover an icon for its name (gold / green / red). Scroll with the wheel if it does not all fit (small windows / high GUI scale).
- "Only your civ" is computed from the civ data: every other civ lacks the item. The Bonus tab is unchanged except it uses the larger window.
- Check: open it for a civ with many unique items (Chinese, Byzantines, Celts) and one with few; check nothing overlaps at GUI scale 2 and 3 and the star/X are readable.

## v293 - Militia-line icons (UNTESTED, not compiled)
- New art for Militia, Man-at-Arms, Long Swordsman, Two-Handed Swordsman, Champion (tools/art_override/portrait_*.png).
- Check: open the Barracks training menu and the civ info screen; icons should show the new helmets/faces with tier diamonds.

## v294 - Spearman and Halberdier icons (UNTESTED, not compiled)
- New art for Spearman and Halberdier. Pikeman still old/unchanged.

## v295 - Pillager icon (UNTESTED, not compiled)
- New art for Pillager only (Archer, Arbalester unchanged).

## v296 - Smoke Bomber icon (UNTESTED, not compiled)
- New art for the Mongol Smoke Bomber only.

## v297 - Fire Lancer + Elite Fire Lancer icons (UNTESTED, not compiled)

## v298 - Woad Raider + Elite Woad Raider icons (UNTESTED, not compiled)

## v299 - trade_cart icon + flicker diagnostics (UNTESTED, not compiled)
- Fixed missing aoe2:textures/gui/unit/trade_cart.png (log error in civ info screen).
- New FlickerDiag: while RTS camera is on, logs "[FlickerDiag] LEAVE/JOIN <unit> ... distFocus distPlayer reason" for units removed/re-added on the client. If flickering units show LEAVE+JOIN pairs, the cause is server entity tracking, not rendering.

## v300 - civ info filter, upgrade icons, Byzantines, gates/walls (UNTESTED, not compiled)
- Civ info screen hides units/techs that only one OTHER civ has (their unique units/techs).
- Byzantines no longer have Parthian Tactics (aoe2_civs.py MIL_LACKS, Civ.java regenerated).
- Upgrade icons regenerated from the new unit art (build_all.py).
- Gates/walls: now selectable by click in RTS (bottom panel shows their name + HP); towers/houses got titles too.
- Gate panel button cycles Auto / Held open / Held shut (new packet GateMode, saved in NBT). Opening/closing now also spawns cloud/poof particles plus the door sound.

## v301 - looping match music (UNTESTED, not compiled)
- match_start music now loops for the whole RTS match (client/MatchMusic.java); server no longer sends the one-shot sound. Stops when the match ends / lobby / leaving the world. Volume follows the Music slider.

## v302 - University grid, map border guard, animal fog hysteresis (UNTESTED, not compiled)
- Building panel grid grows to the screen width / shrinks cells (min 14px) so every University tech is shown and clickable.
- RTS camera focus is clamped to the world border; new BorderGuard pushes units/villagers/carts/animals back inside the border every 0.5 s (works with border effect off).
- Fog: entities keep being drawn within 5 blocks outside the vision edge once seen (animal edge flicker). FlickerDiag now also logs animals (LEAVE/JOIN).

## v303 - controllable Trade Carts, vertical upgrade lines in civ info (UNTESTED, not compiled)
- Trade Carts can be selected (click / box / Ctrl+A) and ordered to move with right-click. While under manual control they stop auto-trading; they resume once parked within 14 blocks of one of your Markets.
- Civ info screen: unit lines are vertical columns, lowest tier on top, highest at the bottom, with a down arrow between tiers.

## v304 - occlusion outline back on, edge flicker mixin (UNTESTED, not compiled)
- Units/villagers hidden behind buildings/trees get an outline in their player's colour again, enemies too. New config key `occlusionOutline` (default true) in aoe2-client.toml; the old `occlusionGlow` key is ignored. While the camera moves the last outline state is kept.
- New EntityRenderDispatcherMixin: with the ortho RTS camera no entity near the view is frustum-culled (covers mount horses, animals) to stop edge flicker.
- FlickerDiag ignores the first 20 s of RTS camera (match-start spawn burst filled the old log).

## v305 - minimap markers (UNTESTED, not compiled)
- Construction-site markers use the owner's colour instead of grey; building squares drawn at 60% size; unit dots shrunk (r=0: 1px + 1px border) in both minimap styles.

## v306 - melee attack display (UNTESTED, not compiled)
- Vanilla does not sync generic.attack_damage to clients, so every melee unit showed "Attack 1". UnitStats.attack now computes base + main-hand weapon modifiers + Blacksmith melee bonus. (Real damage was already correct server-side.)

## v307 - stat display includes civ bonuses (UNTESTED, not compiled)
- Melee attack = (base + weapon + Blacksmith) x (1 + civ damage bonus); ranged range also includes the civ range bonus. HP, armor, pierce armor, speed already come from synced attributes (they update on unit/Blacksmith upgrades).

## v308 - University slots, minimap colours, civ info of other civs (UNTESTED, not compiled)
- Chemistry and Bombard Tower get their own University slot (shown dimmed with the reason until the prerequisite is researched) instead of sharing Ballistics' / Guard Tower's slot.
- Minimap: owner colour now falls back to the lobby colour slot / colours learned from the owner's units; footprints in the rotated map are opaque squares with a black border.
- Civ info: < > buttons cycle through every civ (selection kept). Hovering a unit shows HP/attack/armor/speed/range etc., hovering a tech shows cost + description.

## v309 - civ info: civ list bar (UNTESTED, not compiled)
- The < > buttons are replaced by a vertical bar of civ buttons (name + icon) on the left, like the civ select screen; the selected civ is greyed. Content moved right by 104 px.

## v310 (UNTESTED)
- Attack alert: sound + minimap border flashes red + shrinking red square at attack spot (both minimap styles). Neutral attackers now alert too; cooldown 5s; log line "[aoe2] AttackAlert".

## v311 (UNTESTED)
- Minimap building squares never grey (team chat colour / UUID-stable fallback colour).
- Chu Ko Nu / Elite: 3 arrows fanned +-8 degrees (visible volley).

## v312 (UNTESTED)
- Chemistry no longer needs Ballistics.
- Thrown axe sits still when stuck in the ground (spin uses position delta).
- Building prerequisites: Archery Range/Stable need Barracks, Market needs Mill, Siege Workshop needs Blacksmith (server check in BuildingItem + red tooltip line). Age-up already needs 2 different buildings of previous Age.

## v313 (UNTESTED)
- New icons: War Engineer, Huo Hu (Tiger) Gunner.

## v314 (UNTESTED)
- New icons: Mangudai, Elite Mangudai.

## v315 (UNTESTED)
- New icons: Cataphract, Elite Cataphract.

## v316 (UNTESTED)
- Parthian Tactics icon redrawn (horse archer shooting backwards).

## v317 (UNTESTED)
- Parthian Tactics icon now uses the supplied art (tools/art_tech/parthian_tactics.png; tech art lives in tools/art_tech, not art_override).

## v318 (UNTESTED)
- Lobby: Open to LAN is now a normal-size cell in the settings grid (shorter label, hint in tooltip) so it no longer overlaps the bottom buttons.

## v319 (UNTESTED)
- ROOT CAUSE of grey minimap buildings: OwnedBlockEntity / ConstructionSiteBlockEntity never synced to the client (owner always null). Added getUpdateTag/getUpdatePacket + sendBlockUpdated on setOwner/start. Check: minimap squares now player coloured (own = lobby colour).
- Occlusion outline hysteresis: on after 2 consecutive checks, off after 6 (less flicker along building edges).

## v320 (UNTESTED)
- Vanilla tutorial toast (Find a tree) switched off by the mod (tutorialStep=NONE).

## v321 (UNTESTED)
- Gold/stone deposits get a 1.5-block-tall collision box (like fences): nobody can jump on / climb over piles.
- Gold and stone miners work within 2.5 blocks of the block (was 5 for every job).

## v322 (UNTESTED)
- Canopy leaves vanish quickly after a tree is chopped (world/LeafDecay: scans at +0.6/2/4.5 s, removes DISTANCE=7 non-persistent leaves, 8 per tick).

## v323 (UNTESTED)
- NEW MAP "RoN Arabia" (create world > Age of Empires II... > RoN Arabia, 304x304, 4 players; baked from the fan-made tribute map, see tools/ron_import/README.md).
  Check: world generates (sand, mounds, spruce forests, gold/stone mines, pumpkin patches), 4 starts (slots 0/1 opposite), lobby preview, TCs placed flat, no trees on start areas, border at 304.
- Pumpkins / melons / carved pumpkins count as a berry patch: villagers forage them (12 food each), click shows patch total, orange / green on minimap.

## v324 (UNTESTED)
- Flicker fix attempt: LevelRendererMixin forces vanilla's isChunkCompiled check to true in the ortho RTS camera (entities no longer skipped while their chunk section recompiles after leaf decay / felling / building).
- RTS camera log line now ends with uncompiledFixed=N distCulled=M (N>0 means this was the cause; M>0 means entities were dropped by view distance). Send latest.log if units still flicker, and say which units / where on screen.

## v325 (UNTESTED)
- Franks and Byzantines no longer get Bloodlines (Stable tech hidden / locked for them); other civs unchanged.
- Yeomen (Britons) now gives +2 blocks range to Skirmishers (all tiers) as well as foot archers; description updated.

## v326 (UNTESTED)
- New user-made icons: Scorpion, Heavy Scorpion, Elite Steppe Lancer, Paladin (portrait_*.png + CROP_FRAC). Check the unit icons in the build menus / unit panel.

## v327 (UNTESTED)
- New user-made Arbalester icon (watermark removed, CROP_FRAC squared).

## v328 (UNTESTED)
- New user-made Bombard Cannon icon.

## v329 (UNTESTED)
- NEW CIV: Japanese (lobby civ list now has 8). Bonuses: infantry attack 33% faster from Feudal; Mill / Lumber Camp / Mining Camp 50% cheaper; Cavalry Archers +0.7 dmg vs archers (not Skirmishers).
  Not implemented: Fishing Ships, Galley team bonus (no ships).
- Samurai (Castle, 60F 30G) + Elite Samurai (Castle upgrade, 1000F 600G): x2.2 / x2.4 damage vs other civs' unique units. Armor + katana art from tools/art_override (armor built by tools/art_staging/samurai/gen_samurai_armor.py). Icon is the default generated one until the user's art arrives.
- Yasama (Castle Age): Watch / Guard Tower and Keep fire 2 extra arrows. Kataparuto (Imperial): Trebuchet packs/unpacks 4x faster and fires 33% faster. Prices are guesses.
- Tech tree: lacks Hussar, Paladin, Camels, Steppe Lancer, Mounted Crossbowman line, Cranequins, Siege Ram, Siege Onager, Bombard Cannon, Plate Barding, Architecture, Bombard Tower, Heresy, Herbal Medicine, Sappers, Crop Rotation, Stone Shaft Mining, Guilds.
- Also in this build since v324: flicker fix attempt (isChunkCompiled), Bloodlines removed for Franks/Byzantines, Yeomen affects Skirmishers.

## v330 (UNTESTED)
- New user-made Samurai and Elite Samurai icons.

## v331 (UNTESTED)
- Japanese civ icon replaced with the user's tomoe shield (tools/art_civ/japanese.png, auto circle-cropped to 32x32 by gen_civs.py; any civ can be overridden the same way).

## v332 (UNTESTED)
- NEW UNIT: Ninja (Japanese, Barracks, Castle Age, 45F 25G, 28 HP, fast) and Elite Ninja (Barracks upgrade, Imperial, 700F 450G, 36 HP). Placeholder armor/weapon art until the user's art arrives; icons are the user's.
  Ninja hits x2.0 (Elite x2.2) vs Scout / Light Cavalry / Hussar, Spearman / Pikeman / Halberdier, Skirmisher / Elite Skirmisher. Against Skirmishers it throws shuriken (3-9 blocks) while closing in, then slashes.
  Check: Barracks menu (Japanese only, hidden for other civs), shuriken flight + damage, x2 hit numbers, Elite upgrade at Barracks.

## v333 (UNTESTED)
- User art for Ninja / Elite Ninja ninjato and shuriken (held weapon + thrown projectile sprites).

## v334 (UNTESTED)
- Ninja / Elite Ninja armour textures built from the user's reference sheets (tools/art_staging/ninja/gen_ninja_armor.py): hood + mask, crossed wraps, navy (Elite: crimson) sash, studded bracers, leg wraps; Elite adds gold trim, steel pauldrons / greaves, shuriken bandolier.

## v335 (UNTESTED)
- Tools only: tech-tree images now mark Ninja / Elite Ninja as Japanese-unique (aoe2_civs.CIV_ONLY_UPGRADES); no gameplay change.

## v336 (UNTESTED)
- NEW UNIT: Ashigaru (Japanese, Archery Range, Imperial Age, 40F 40G, 54s) REPLACES the Rocket Soldier for Japanese (Rocket Soldier now in Japanese lacks; other civs lack Ashigaru).
  vs Rocket Soldier: 7.2 dmg (HC 9.0), reload 60 ticks (HC 70), spread 3 (HC 1), 22 HP (HC 20), ~15% cheaper. Same "cannoneer" tag (Ballistics/Chemistry/smithy upgrades apply), NOT infantry (no Japanese infantry attack bonus). No Elite, no volley bonus.
  Art: user's icon, matchlock musket sprite, armour built from the reference sheet (tools/art_staging/ashigaru/gen_ashigaru_armor.py).
  Check: Archery Range menu (Japanese only; HC hidden), musket in hand, jingasa/cuirass/greaves on the unit, shot smoke/damage, tech tree image.

## v337 (UNTESTED)
- NEW UNIT: Taiko Drummer (Japanese support, Barracks, Imperial Age only, 35F 60G, 30 HP, 0/0 armor). Fights no one, avoids monsters. Beats a war drum: Japanese infantry (+ spearman/pike line) within 8 blocks of the owner attack +12% faster (additive with the +33% Japanese infantry bonus; does not stack with more drummers). Beat = base-drum sound + note particles + arm swing once per second, only while at least one infantry unit is in range.
  Art: user's icon, bachi sticks, armour built from the sheet (tools/art_staging/taiko/gen_taiko_armor.py: hair + crimson hachimaki, indigo hanten with drum on the chest, black wrist/leg wraps).
  Check: Barracks menu (Japanese only, Imperial only), aura visibly speeds up Samurai/Ninja swings, no stacking, drummer does not wander into fights.

## v338 (UNTESTED)
- Support units now show a ring on the ground (RTS camera only) marking their reach: Taiko Drummer 8 blocks (gold), Oriflamme Bearer 8 (red), Carnyx Player 10 (green), Smoke Bomber 18 = throw range (grey). Only your own units; faint when unselected, bright when selected.
  New: client/SupportAuraRenderer.java, AoeUnitEntity.auraRadius(). Check: ring size matches the real buff range, no flicker/z-fighting on slopes, no ring for enemy units.

## v339 (UNTESTED)
- University no longer requires a Market (Techs.requiredBuilding). Market still needs Mill, Siege Workshop still needs Blacksmith.
- Flicker after clicking the minimap: log v338 showed distCulled jumping 0 -> ~1300 per 5 s right after minimap jumps. Cause: the ortho camera sits 64 blocks from the focus point, and vanilla Entity.shouldRender culls units farther than ~64 x hitbox size (~67) from the camera, so units a few blocks below / behind the focus point (new terrain height) popped in and out. Fix: inside the RTS focus radius the distance check is skipped too (EntityRenderDispatcherMixin). distCulled in the log now = how many of those were rescued per 5 s, not a problem.
  Check: click around the minimap on hills/valleys, units must stay steady.

## v340 (UNTESTED)
- Bottom-panel unit stats: the Pierce Armor box was showing the MELEE armor value (CommandScreen used armorValue() for both boxes), so e.g. Huskarl (0 melee / 6 pierce) displayed 0 pierce. It now reads the real pierce armor attribute (UnitStats.pierceValue). Gameplay damage was already using the correct pierce value (ArmorEvents), this was display only.
  Check: select Huskarl (expect 0 / 6), Elite Huskarl (0 / 8), Knight (2 / 2), Skirmisher (0 / 3), Samurai (1 / 1) and after Blacksmith armour techs both boxes rise correctly.

## v341 (UNTESTED)
- NEW: Asian architecture set for House, Barracks, Archery Range (same footprint and core position as the normal ones), used when the building owner is Japanese, Chinese or Mongols. Red mangrove pillars, calcite walls, two-tier hip roofs (dark-prismarine lower tier, deepslate-tile upper tier) with stone-brick "horns" at the corners, lanterns, racks, dummies, targets, team-colour banners (blue_wool, recoloured as before).
  Mechanism: tools/asian_buildings.py -> data/aoe2/buildings/<id>_asia.json; BuildingTemplate.get(server, building, variant) falls back to the normal template when no _asia file exists; the construction site stores the variant ("Variant" NBT) so a half-built site keeps its set; buildInstantly (map start / cheats) picks it by the owner's civ. Only picked when the owner is online (otherwise the normal set).
  Preview of the blocks: `python3 tools/preview_asia.py out.png [yaw]` (isometric render, approximate colours).
  Check: place a House / Barracks / Archery Range as Japanese, Chinese, Mongols (Asian look) and as Britons etc. (old look); doors open (units come out of Barracks / Archery Range), build-up layers look right, cancelling a site cleans up correctly, roof blocks not floating/missing.
  Not done yet: other buildings (Town Center, Mill, camps, Stable, Blacksmith, Market, Monastery, University, Siege Workshop) and the Castle keep the normal set.

## v342 (UNTESTED)
- NEW: Asian set also for Town Center (11x10x11, stone platform with railings, two-tier roof, small watchtower in the back-right corner, hall door at x4..6 with steps), Lumber Camp, Mining Camp and Mill (5x5x5 / 5x5x5 / 5x7x5, open four-post pavilions with tiled roofs; Mill has a gable roof, grindstone, hay racks). Same footprints and core positions as the normal ones; used for Japanese / Chinese / Mongols when the owner is online.
  Check: start a map as Japanese (the starting Town Center is built by buildInstantly -> should be Asian), place camps/mill as Asian and non-Asian civ; units can still reach the core and drop off (Town Center door, Mill side openings, camp fronts); farms around Mill/TC still place; Town Center railings do not trap units; tower does not overlap neighbours.
  Preview: `python3 tools/preview_asia.py out.png`.
  Not done: Stable, Blacksmith, Market, Monastery, University, Siege Workshop, Castle (normal set).


## v343 (UNTESTED)
- NEW: Asian set for the remaining buildings: Stable (9x7x7), Blacksmith (9x10x11, forge + chimney behind), Market (15x12x11, red / light-blue wool stalls, two-tier gatehouse at the back, fence ring), Monastery (15x14x13, two halls + 4-tier pagoda, gate), University (15x11x13, back hall with bookshelves, front range with gate, observatory with copper sphere + lightning rod on the right), Siege Workshop (15x13x13, open pillared hall, green hip roof + grey gable on top, forge, engine frames). Castle and walls/towers/gates keep the normal set. Same footprints and core positions; used for Japanese / Chinese / Mongols when the owner is online.
  New roof helpers in tools/asian_buildings.py: gable() / gable_fill().
  Check: place each as an Asian civ and as a non-Asian civ; units trained from Stable / Siege Workshop / Monastery appear outside and can walk away (railings in Market / Monastery are only around the edge); villagers can still deliver / research; no floating blocks while a site is being built layer by layer; block states valid (lava_cauldron, lightning_rod, potted_oak_sapling, spruce_trapdoor open, furnace lit).
  Only Castle (and defensive structures) remain without an Asian variant.


## v344 (UNTESTED)
- NEW: Garrison (AoE2 table). Town Center 15 / Castle 20 / Watch-Guard Tower-Keep 5 take villagers, infantry, foot archers, monks (Castle also cavalry / cavalry archers; towers + TC refuse mounted units and siege). Military buildings (Barracks, Archery Range, Stable, Siege Workshop) hold 10 units trained there: select the building, right-click ON the building itself to set the rally onto it -> new units are stored directly inside instead of walking out. Rams (Battering 4 / Capped 5 / Siege 6, Fork Cart 4 / Heavy 5) take villagers, infantry, foot archers.
  Orders: select units, right-click own TC / Castle / tower (villagers: Ctrl + right-click) -> they walk to the edge and vanish inside; right-click own ram with infantry/villagers/foot archers selected -> they board. Unload: select the building, click the green "Garrison n/N" line in the bottom panel or press U; with rams selected, U unloads them. Garrisoned units stay in the population count and are saved in the building / ram NBT; when the building collapses or the ram dies everyone pops out.
  Effects: extra arrows = floor(total ranged DPS inside / building shot damage), villager = 2.5 DPS, capped TC 10 / Castle 20 / towers base + 4 (melee infantry and cavalry add nothing). Town Center now shoots 1 base arrow at enemies in 24 blocks. Heal: towers 0.1 HP/s, Castle 0.2 HP/s (x0.55 mod HP scale), Herbal Medicine x6, TC and rams no heal. Rams: each infantry / villager inside +10% speed and +10 building damage (foot archers give nothing).
  Check: enter / exit TC with 15 villagers (pop count must not change, none lost on /reload or relog); archers in a tower -> more arrows per volley; cavalry ride out with a fresh horse; kill the TC -> units spawn outside; ram with 6 infantry is visibly faster and breaks buildings quicker; ram killed -> riders appear.
  Not implemented (no such content in the mod): Monastery relics, Khmer House, Folwark, Harbor, Transport Ship, Siege Tower, Hussite Wagon, Krepost / Donjon, Teutons TC heal.


## v345 (UNTESTED)
- RENAME: the mod is now called "Rise of Cubic Empire" everywhere the player sees it (mod list name/description, pack.mcmeta, creative tab, key bindings category, world-type entry and menu title, map names, lobby message, a few tooltips that mentioned AoE2). Mod id `aoe2`, package names, lang keys, `/aoe2` commands and the `[aoe2 vNNN]` log tag are unchanged, so existing worlds keep working.
  Check: Mods screen shows the new name; creative tab title; Controls screen category; Create New World -> World Type entry + menu title; map list names are not cut off (they are longer now: "Rise of Cubic Empire: Arabia (Small, 4 players)").


## v346 (UNTESTED)
- FIX: compile error in ConstructionSiteBlockEntity.serverTick (static method used the instance field `variant`; now `be.variant`). It came from the Asian-variant change (v341+), so v341-v345 did not compile.


## v347 (UNTESTED)
- FIX (camera stutter while scrolling): the RTS camera height followed the AVERAGE heightmap of a 3x3 grid, so scrolling over tall buildings / trunks made the target height jump by several blocks and the camera bobbed. Now it samples a 5x5 grid (4 blocks apart), takes the lower quartile (≈ ground), lets the target rise at most 2.5 blocks above the current height, and smooths by velocity (soft start). Minimap jumps (>12 blocks) still snap.
- NEW diagnostic: latest.log prints `frame hitch N ms while scrolling (...)` (max once per second) whenever a render frame takes >60 ms while the camera is moving. If the stutter remains, send the log: the lines tell whether it is frame-time hitches (chunk meshing / server load) or something else.
  Check: scroll over the Town Center / Castle / forests; the view should no longer bob up and down.


## v348 (UNTESTED)
- UI: the bottom info block (name, stats, queue, garrison line; for single units, groups, villagers and every building) now sits on a dark translucent framed backdrop so the text is readable over sand / grass / buildings. Backdrop spans from the info column to infoX+192 (clamped to the minimap edge), card top to screen bottom.
  Check: select a Keep / Town Center / Barracks, a single unit, a villager (with carry box), a mixed group of 6 types: text fully inside the frame, nothing clipped, grid / queue clicks still work.


## v349 (UNTESTED)
- INVESTIGATION (blank blue screen after sending a Scout far away; the v348 log has no exception, but focusY stays 83.0 and no entities are rendered -> the client has no terrain around the camera focus). Not yet root-caused; this build adds diagnostics + a retry:
  - Client: when the 5x5 height sampling finds < 9 terrain samples for 0.8 s, the screen shows "Loading terrain..." and latest.log prints `no terrain near focus (x, z): focusChunkLoaded=... player=(...) distToPlayer=... worldBorder=[...]` every 3 s.
  - Client: while terrain is missing, the recenter request (player teleport so the chunks load) is re-sent even if the player is only >12 blocks from the focus (was: only >40).
  - Server: logs every RtsRecenter (`recenter: player -> ...`), refusals outside the world border, and refuses to teleport the player into a void column (no blocks) with a WARN.
  Check: send a Scout to the far south island, scroll the camera there. If the screen is still blank, send latest.log: the `no terrain near focus` / `recenter` lines tell whether the chunks never arrive (server / teleport), the target is void, or it is outside the border.


## v350 (UNTESTED)
- NEW: starting hunt around every player (all maps, including RoN Arabia tribute): 2 wild boars (one pair, 22-30 blocks from the Town Center) + 3-5 deer in one or two small herds (20-34 blocks) + 0-2 random strays (boar or deer, 38-58 blocks). Max 9 animals per player, spawned in MapEvents.setUpStart after the sheep. Spots over water / non-solid ground / the world border are skipped (6 tries each).
  Check: start a match on RoN Arabia and a generated Arabia map: animals appear around the Town Center (not inside buildings / water), villagers can hunt them, numbers are not excessive with 2-4 players.

## v351 (UNTESTED)
- FIX: the "Loading terrain..." text no longer appears while terrain is visible. Now only shown when fewer than 9 of the 25 height samples around the focus point are loaded (before it also compared against the player's height).
  Check: start a match, scroll around, send a Scout far away: no false text over visible terrain; if the screen is truly blank the text appears and the log shows "no terrain near focus".
- NEW: soldiers / villagers / trade carts are moved off pumpkin, melon and carved pumpkin blocks (same guard as leaves: LeafGuard, every 3 ticks) and these blocks are no longer valid ground when picking a safe spot.
  Check: walk units through a pumpkin/melon field: they should not stay on top (they may briefly hop and get put back beside); villagers can still harvest them.
- NEW: minimap: hunt animals, unowned (no-team) units are 2x2 dots without border; unowned buildings are smaller (min 2-3 px, 0 extra in the square minimap).

## v352 (UNTESTED)
- CHANGE: the "Loading terrain..." text is now a small grey label (with a dark backdrop) at the top-left, under the resource bar, instead of white text in the middle of the screen.

## v353 (UNTESTED)
- NEW: whole-map preload (client/MapPreload): when the RTS camera is on, render distance and simulation distance are raised to cover the whole map border from any player position (map size/16 + 2 chunks, 12..32). The integrated server follows these client options each tick. The player's original values are restored on leaving the world. Log: "map preload: view distance A -> B".
  Check: start a RoN Arabia / Arabia match, send a Scout far away and jump with the minimap: no blank screen, no "Loading terrain...". Units/fields far from the camera keep working (simulation distance). Watch memory/FPS on the 384 map (view distance 26).
  Not done: dedicated servers still need view-distance=25 / simulation-distance=25 in server.properties (as Reign of Nether recommends).
- CHANGE: fog of war: unexplored areas are now ~80% dark (terrain faintly visible) instead of pure black; explored-but-not-visible stays 50%.

## v354 (UNTESTED)
- DIAG: when a military unit entity is destroyed on the server, the log prints "unit removed: <id> id=<n> reason=<KILLED|DISCARDED|...> pos=(x, y, z) hp=.. lastDamage=<source>" (to find out why a Scout vanished: killed by void/outside world, by an enemy, or discarded).

## v355 (UNTESTED)
- FIX (root cause of "samples=0" / permanent "Loading terrain..."): the camera and minimap-move read ground height with Heightmap MOTION_BLOCKING_NO_LEAVES, which the server never sends to the client (client chunks only get MOTION_BLOCKING / WORLD_SURFACE), so every sample was "void" and the camera focus height stayed at the start height (75). Now uses MOTION_BLOCKING (lower-quartile of a 5x5 grid still ignores most roofs). Side effect: the camera now really follows the ground height (smoothed), also over forests a little.
  Check: scroll over hills / the south island: camera height follows the ground, no "Loading terrain..." label when terrain is visible.
- FIX: Scout vanished at 175 blocks from the player (FlickerDiag "LEAVE scout_cavalry ... reason=DISCARDED" = the entity went out of tracking range 10 chunks and the client dropped it; the player body was NOT moved to the camera because no recenter happened, see below). Entity tracking range of villagers, trade carts, game and all military units is now 20 chunks (capped by the server view distance).
- DIAG: log lines "recenter request sent: focus=.. player=.." (client) and "recenter ignored: play style is not RTS" (server). In the v354 log there was NO recenter at all even at 180 blocks from the camera: this must be found. Send latest.log again after scrolling > 40 blocks away from the Town Center.

## v356 (UNTESTED)
- NEW: scrollable text. Tooltips (hover over the unit portrait, buttons, tech/unit cells in the civ info screen...) now word-wrap to at most 240 px and, when taller than the screen, show only a window of lines with a "↕ a-b / n" footer; scroll them with the mouse wheel (the wheel scrolls the tooltip instead of zooming the camera while such a tooltip is visible). New client/ScrollTip.
- NEW: Civ info screen: the bonus tab (long bonus lists) is clipped inside its frame and scrolls with the wheel; both tabs get a thin scrollbar. Civ select screen: same for the bonus list.
  Check: hover the unit portrait of a unit with a long description, scroll; open the civ info (bonuses + tech tree) and the civ select screen with a long civ; resize the window small to force overflow.
  Not covered yet: other long texts if you still see any overflow, tell me which screen.
- Seen in the v355 log: no "no terrain near focus" line any more and the camera height follows the ground; the Scout no longer vanishes. No "recenter request sent" line either because the camera never went > 40 blocks from the player in that run: still to check by scrolling far from the Town Center.

## v357 (UNTESTED)
- FIX: the green selection square, health bar and hover tooltip of units were only drawn for units within 90 blocks of the PLAYER body (which does not follow the camera in the log), so a Scout far from the Town Center had no green square. Now the search area is centred on the camera focus point and selected units are always included. myUnits() (idle villager / select-all style commands) now spans 400 blocks around the player (whole map).
  Check: send a Scout far away, select it there: green square + HP bar; hover other units far from the base.

## v358 - New crossbow art (Gemini) + own weapon for Heavy Mounted Crossbowman (UNTESTED)
- New 40x40 pixel art (scaled to 80x80) for `pillager_crossbow` and `mounted_crossbowman_crossbow`, 5 frames each (idle, 3 draw stages, loaded); the firework frame was derived by script (red rocket along the bolt). Sources in `tools/art_override/`.
- Heavy Mounted Crossbowman now has its OWN item `heavy_mounted_crossbowman_crossbow` (before it shared the Mounted one): `ModItems` registration, `tools/gen_heavy_xbow.py` (models, base textures, lang, recipe; added to `build_all.py`), `aoe2_sets.py` weapon id. Recipe: Mounted crossbow + 3 iron ingots. Summon card recipe now uses the new crossbow.
- Check: Pillager / Mounted / Heavy Mounted show the new weapon in hand, the draw/loaded frames change while shooting, the firework frame looks OK, no "missing model" in the log, Heavy Mounted still spawns and shoots.

## v359 - New Arbalester crossbow art (Gemini) (UNTESTED)
- `arbalester_crossbow` + `_pulling_0/1/2` + `_arrow` + `_firework` from the new sheet (40x40, scaled to 80x80; the sheet was smooth art, so it was box-downscaled and re-quantized to 32 colours, not grid-snapped). Firework frame derived by script. Sources in `tools/art_override/`.
- Known: the source frame 4 (fully drawn) has an almost invisible string, so it looks bare. Check in game and redraw if it bothers.

## v360 - New Huskarl / Elite Huskarl sword + shield art (Gemini) (UNTESTED)
- `huskarl_sword`, `elite_huskarl_sword` (32x32, scaled to 64) and the round shields. The shields are dyeable items (layer0 is tinted by the unit colour), so the full-colour art goes into `huskarl_shield_overlay.png` / `elite_huskarl_shield_overlay.png` (not tinted) and layer0 is left transparent.
- Check: Huskarl holds the blue shield and steel sword, Elite the gold-trim shield and gold-hilt sword; the shield colour does NOT change with the team colour (it is full-colour art); no pink or black squares.

## v361 - New Woad Raider / Samurai / Mangudai weapon art (Gemini) (UNTESTED)
- Woad Raider + Elite: `woad_raider_axe`, `elite_woad_raider_axe` (32 -> 64 px); the shields are dyeable items, so the full-colour art is in `*_shield_overlay.png` and layer0 is transparent (same as Huskarl, v360).
- Samurai + Elite: `samurai_katana`, `elite_samurai_katana` (40 -> 80 px). The blades are thin after the downscale.
- Mangudai + Elite: `mangudai_bow` and `_pulling_0/1/2`, same for `elite_mangudai_bow` (40 -> 80 px). The source idle frame of the Elite bow has no blue paint (it looks like the plain bow); the three drawn frames are blue.
- Check: each weapon in hand, the bows animate while drawing, no pink or black squares, the shields keep their painted colours whatever the team colour is.

## v362 - New Longbowman / Elite Longbowman bow art (Gemini) (UNTESTED)
- `longbowman_bow` and `elite_longbowman_bow`, each idle + `_pulling_0/1/2` (64x64; downscaled with finer sampling than the other bows so the 1-2 px string stays unbroken). Same orientation as the Mangudai bows.
- Check: the long bow looks right in hand, the draw animation changes frames, the string is continuous, no pink or black squares, no watermark left on the Elite frame 4.

## v363 - Farm foundation marker (UNTESTED)
- When a villager accepts "Build Farm" (button, RTS placement or Shift around a Mill / Town Center) the 5x5 plot is covered with carpet in the player's colour (`FarmPlots.markFoundation`), so the player can see where the farm is going. Each cell's carpet disappears as the villager builds that cell (`FarmPlots.build` already clears the crop layer); leftovers are removed on cancel / timeout / finish (`clearFoundation`) and when the villager is killed mid-order (`VillagerUnit.remove`).
- Carpet is only placed on empty, solid-floored cells that are not inside a building.
- Check: order a farm -> a coloured 5x5 carpet appears at once; it vanishes cell by cell as the farmland appears; cancel (villager killed, no wood path) leaves no carpet; units can walk over it; 2 farm orders do not overlap.

## v364 (UNTESTED)
- Thú hoang (WildGameEntity) giờ có LeafGuard: không đứng trên lá, bí ngô, dưa, bụi dâu (vanilla + DepositBlock); bị đẩy xuống đất.
- Kiểu RTS (đã chốt ở lobby): Esc mở menu tạm dừng (PauseScreen) rồi tự quay lại màn RTS; G không thoát RTS. Kiểm tra: Esc -> Resume quay về RTS; Esc -> Save and Quit vẫn thoát được.

## v365 (UNTESTED)
- Monk có skin riêng (tools/skins.py profile "monk"): đầu hói, râu bạc, áo choàng trắng viền đỏ, dây lưng đỏ; không còn giống dân làng.

## v366 (UNTESTED)
- Icon tài nguyên (HUD, ô mang đồ, giá ruộng, giá xây) vẽ bằng item vanilla: beef / oak log / gold ingot / cobblestone (ResourceHud.draw). Kiểm tra độ nét ở size 10-11 px.

## v367 (UNTESTED)
- Nhãn phong cách civ (vd Celts: Infantry and Siege Civ) hiện cạnh tên ở CivSelectScreen và đầu tab Bonuses của CivInfoScreen (lang civ.aoe2.<id>.role, en + vi).

## v368 (UNTESTED)
- Nhãn Chinese đổi thành Archer and Gunpowder Civ.

## v369 (UNTESTED)
- Kiếm cong Camel Rider / Heavy Camel Rider vẽ lại (art_override camel_rider_scimitar, heavy_camel_rider_scimitar, 64x64).

## v372 (UNTESTED)
- Màn hình chính: logo Minecraft/edition thay bằng ảnh trong suốt (assets/minecraft/textures/gui/title) + tiêu đề tự vẽ "Rise Of Cubic Empire" (TitleBranding); splash vàng = "Also play Reign Of Nether and AOE2:DE" (assets/minecraft/texts/splashes.txt). Kiểm tra: logo cũ biến mất, splash luôn hiện đúng dòng này, tiêu đề không đè nút.

## v373 (UNTESTED)
- Tiêu đề màn hình chính dùng ảnh Gemini textures/gui/title_logo.png (996x305) thay chữ tự vẽ; co theo cỡ cửa sổ, không đè hàng nút đầu. Kiểm tra splash vàng không đè logo.

## v377 (UNTESTED)
- Cranequins chỉ nâng giáp: Mounted + Heavy Mounted Crossbowman +2 giáp xuyên, +1 giáp cận chiến (số liệu ước lượng, như Parthian Tactics). Bỏ +1 tầm và +2 sát thương lên bộ binh (MilTech.total, UnitRangedAttackGoal). Kiểm tra: nghiên cứu Cranequins thì bảng thông tin Kỵ Nỏ hiện giáp tăng; mô tả tech trong menu đã đổi.

## v398 (UNTESTED)
- Castle kiểu Trung Hoa cho civ Chinese (castle_chinese.json, 19x28x19): tường đá + lỗ châu mai, nhà cổng đỏ có đèn lồng, 4 đình góc mái cong, đại điện chùa 5 tầng đỉnh vàng + cờ đội, sân có giếng. Chinese đặt Castle phải ra mẫu này (Japanese/Mongols vẫn Castle chung); lõi huấn luyện vẫn nằm giữa đại điện, đi qua cổng vào được; xem có tầng nào đè/hở bất thường không.

## v399 (UNTESTED)
- Castle Trung Hoa chỉnh lại: mái hiên rộng vểnh cong ở 4 góc + đèn lồng treo, xà đỏ dưới mỗi tầng mái, trụ chống + khe bắn (iron bars) + lan can đỏ + cờ đội trên tường, bệ đá và bậc thềm quanh đại điện. Kiểm tra mái không đè cổng/đình, đường từ cổng tới cửa đại điện còn thông.

## v400 (UNTESTED)
- Castle Trung Hoa v3: đại điện thân tầng cao 4-5 khối (lộ cột đỏ, tường trắng, cửa sổ), thu nhỏ vành mái; 2 đình sau thấp hơn 2 đình trước. Chùa cao tới y26. Xem đại điện có quá cao/lệch so với tường, lõi huấn luyện còn vào được.

## v401 (UNTESTED)
- Castle Trung Hoa dùng tạm cho cả Japanese và Mongols (castle_asia.json = castle_chinese.json); sau này có castle riêng thì thay file *_asia / thêm variant.

## v402 (UNTESTED)
- Menu chọn map (Rise of Cubic Empire... ở màn Create World): thay hàng nút bằng một thanh "Tên map ▼"; bấm mở danh sách thả xuống (6 dòng, cuộn chuột khi nhiều map), bấm map để chọn, bấm ngoài để đóng. Kiểm tra danh sách che đúng lên chữ phía dưới, preview đổi theo map, Esc/Use this map vẫn chạy.

## v403 (UNTESTED)
- Custom map: màn "Rise of Cubic Empire..." có hai nút Standard map / Custom map. Custom: thanh thả xuống liệt kê các save trong thư mục saves (mới nhất trước), nút "Preview map" vẽ ảnh nhìn từ trên xuống từ file region (chỉ save 1.18+), nút "Create world" sao chép save (bỏ playerdata, dữ liệu aoe2_*, thêm aoe2_custom.json) rồi mở thế giới (nếu không tự mở được thì về danh sách thế giới, bấm Play).
- Vào thế giới Custom: phòng chờ 4 ô, không có ảnh xem trước/biên map; sau Start, mỗi người tự đặt Town Center miễn phí ở bất cứ đâu (chuột trái, không cần dân, chuột phải không hủy được), rồi nhận dân/Scout/cừu/tài nguyên. Kiểm tra: xoay bằng phím, chỗ đặt xấu báo "cannot build here", 2 người đặt gần nhau, thoát vào lại giữa chừng (pendingTc lưu trong MatchData).

## v404 (UNTESTED)
- Cài đặt: menu Esc có nút "RoCE Settings..." (góc trên trái): tải sẵn cả map bật/tắt + giới hạn chunk, khoảng vẽ đơn vị, chu kỳ minimap, sương mù cập nhật chậm, viền đơn vị bị che, vệt vung vũ khí, ẩn tường biên; hai nút preset (máy yếu / mặc định). Kiểm tra giá trị lưu lại sau khi thoát game, tắt tải sẵn thì render distance trở về giá trị cũ.
- Sát thương kiểu AoE2 (config chung aoe2DamageFormula, mặc định bật): lên lính / dân = max(1, tấn công - giáp), cận chiến dùng giáp cận chiến, đạn dùng giáp xuyên, tính sau mọi hệ số khắc chế. Thử: Archer bắn Huskarl / Skirmisher phải gần như 1 sát thương; Militia đánh Knight; lính có Blacksmith; tháp / công thành bắn lính. So lại thời gian giết của các cặp đấu chính, xem có cặp nào quá lệch.
- Vệt vung vũ khí (Better Combat style): kiếm = cung ngang, rìu/chùy = cung dọc, thương = vệt đâm; tắt được trong Settings. Xem hướng cung có khớp chiều tay vung, có bị vẽ xuyên sương mù không.
- HUD: ô lưới (xây dựng, huấn luyện, công nghệ) và nút lệnh 24 -> 18px; minimap RTS 80..116 -> 64..92px, minimap thường 74 -> 60. Kiểm tra chữ / badge trong ô không bị đè, khung thông tin không chồng lên lưới, bấm minimap vẫn đúng vị trí.
- Tư thế cung / nỏ: nỏ ôm thấp khi nghỉ, nâng lên khi giao chiến; cung đứng nghiêng người, tay kéo dây lùi theo độ căng. Xem cả kỵ cung và Chu Ko Nu.

## v405 (UNTESTED)
- Keep: bốn tháp góc có mái nhọn bậc thang (y13-15) + cột cờ; chòi gác giữa nóc lên thêm một tầng cửa kính, mái chóp 3 bậc nhô ra, đỉnh vàng + cờ đội (cao hơn bốn tháp góc). Kích thước giữ 9x18x9. Xem mái không đè lan can nóc, đèn lồng trong chòi.

## v408 (UNTESTED)
- Sát thương khắc chế kiểu AoE2: phần bonus (giáo/lạc đà vs kỵ binh, xung phong, Samurai...) không bị giáp thường trừ; giáp chỉ trừ phần tấn công thường. Thử: Halberdier đánh Knight / Paladin (giáp 2) - sát thương phải >= tấn công thường (tối thiểu) + bonus; lính thường đánh Champion vẫn ~ min 1. Tắt `aoe2DamageFormula` thì quay lại công thức cũ.

## v409 (UNTESTED)
- Giáp chống bonus (`unit/BonusArmor.java`): Cataphract giảm 75% phần bonus từ Spearman/Pikeman/Halberdier và Camel (Elite 90%). Thử Halberdier vs Cataphract so với vs Knight - phải gần như chỉ còn sát thương thường. Số chưa kiểm chứng.

## v411 (UNTESTED)
- Menu xây tách thành hai nút ở hàng nút góc trên phải: xẻng sắt = công trình dân sự (phím B), kiếm sắt = quân sự (Shift+B). Bấm lại nút đang mở thì đóng menu; bấm nút kia thì chuyển ngay. Menu hiện tiêu đề "Dân sự / Quân sự" ở đầu; nút chuyển tab cũ trong menu đã bỏ (lưới của dân làng vẫn giữ nút chuyển). Hàng nút giờ có 6 nút (dịch sang trái 1 ô): kiểm tra không đè lên minimap / chữ tài nguyên, tooltip đúng, Esc đóng menu, rally vẫn hiện khi chọn công trình.

## v412 (UNTESTED)
- Hai nút xây (xẻng = dân sự B, kiếm = quân sự Shift+B) chuyển xuống góc dưới trái: nằm ngay trên bảng lệnh khi đang chọn gì đó, sát đáy màn hình khi không chọn gì; menu công trình mở ngay phía trên hai nút. Mở menu xây không còn bật cả bảng dưới. Hàng nút góc trên phải trở lại 4 nút (Diplomacy, Idle, Civ info, Rally). Kiểm tra: nút đổi chỗ đúng khi chọn / bỏ chọn, bấm nút không bị coi là bấm xuống đất / chọn lính, khung chat góc dưới trái không bị che nặng.

## v413 (UNTESTED)
- Ô công trình (menu xây xẻng/kiếm và lưới công trình khi chọn dân làng) thu từ 18 xuống 16px (icon 14px). Ô huấn luyện / công nghệ giữ 18px vì vẽ vật phẩm 16px. Kiểm tra: icon vẫn rõ (Wall / Gate / Keep không lẫn), bấm đúng ô, lưới dân làng không đè khung thông tin / nút Stop-Farm bên phải lưới.

## Xác nhận từ tester (2026-11-11, bản v413)
- 4 người thử cơ bản "phần 1", chơi map RoN, chưa ghi nhận lỗi.
- Máy yếu dùng cài đặt thấp (Settings > low-end preset) chạy khá mượt: màn hình cài đặt + preset máy yếu hoạt động.
- Chưa xác nhận: map 384, Custom map, công thức sát thương mới (cân bằng), hai nút xẻng/kiếm, vệt chém, lâu đài Châu Á.

## v414 (UNTESTED) - Hải quân bước đầu (N1 + N3 trong docs/NAVAL_DESIGN.md)
Cần bản đồ có nước sâu (>= 2 block, rộng >= 5 block); Arabia không có nước. Thử nhanh: Custom map có biển / hồ, hoặc thế giới thường + trứng / thẻ triệu hồi tàu.
- **Dock** (150 gỗ, Dark Age, tab quân sự - nút kiếm): đặt lõi trên bờ, cầu tàu tự quay ra phía nước (RTS). Báo đỏ + thông báo khi không đủ nước ("dock_shore") hoặc nước nông / hẹp ("dock_deep"). Bản Châu Âu (nhà thuyền gỗ + cần cẩu) và Châu Á (cổng torii, mái ngói) cho Chinese / Japanese / Mongols. Kiểm tra: dân làng xây được, cọc gỗ đóng xuống đáy, không lấp đất xuống nước, phá Dock xong nước trở lại bình thường.
- **Tàu** huấn luyện ở Dock từ Feudal: Galley (90 gỗ 30 vàng), Fire Galley (75 gỗ 45 vàng), Hulk (85 gỗ 40 vàng). Hạ thủy ở ô nước sâu gần Dock nhất. Medium Warships (Castle, 150 gỗ 100 vàng) và Heavy Warships (Imperial, 400 gỗ 315 vàng) nâng cả ba dòng, tàu đang có cũng đổi đời.
- **Di chuyển**: chọn / kéo khung / chuột phải như lính. Tàu quay mũi dần rồi mới tiến, trượt nhẹ khi dừng. Bấm lên bờ: tàu tới ô nước gần nhất rồi dừng. Đường dài (qua cả bản đồ, vòng đảo) đi theo từng chặng: kiểm tra tàu không dừng giữa chừng. Kiểm tra KHÔNG mắc cạn, KHÔNG mất máu khi sát bờ / cầu tàu / chen nhau, chui gầm cầu cao được; bị đẩy vào chỗ cạn thì sau ~3 giây tự về nước sâu.
- **Chiến đấu / cân bằng** (bảng mô phỏng tay đôi: Fire thắng Galley còn ~65% máu, Hulk thắng Fire còn ~75%, Galley thắng Hulk còn ~25%; đấu gương 13-45 giây): Galley bắn tên tầm 20 / 22 / 24, bắn được lính và (khi ra lệnh) công trình ven bờ; Fire phun lửa sát thân x2 lên dòng Galley; Hulk giáp cận chiến 2 / 3 / 4, x1.5 lên Fire; Galley x1.75 lên Hulk. Blacksmith: Fletching / Bodkin / Bracer + Ballistics / Chemistry áp cho dòng Galley, Forging / Iron Casting / Blast Furnace áp cho dòng Hulk; tàu lửa không hưởng. Tháp / Castle bắn được tàu. Lính cận chiến trên bờ không với tới tàu (có thể đứng chờ ở mép nước).
- **Hình ảnh**: ba model (galley có mái chèo, fire có ống phun đồng, hulk bầu có lầu), buồm + cờ theo màu người chơi; nhấp nhô nhẹ, buồm căng khi chạy, mái chèo khua; chết thì nghiêng và chìm trong 2 giây. Icon tàu / Dock / công nghệ là hình tạm vẽ bằng code.
- Chưa có: tàu cá, vận tải, tàu công thành, công nghệ University cho tàu, bonus civ hải quân, giới hạn số tàu.

## v415 (UNTESTED) - Tàu cá (N2)
- **Fishing Ship** ở Dock từ Dark Age: 75 gỗ, 40 giây, 15 máu, không đánh. Tự đánh cá khi rảnh: tìm bãi cá (fish shoal) còn cá trong 28 block, tới ô nước sâu gần bãi nhất, thả lưới (với tới 7,5 block vì tàu không vào chỗ cạn), đầy khoang (24 Thực) thì về Dock gần nhất của chủ (trong 160 block), hiện chữ "+N Food", rồi quay lại. Bãi cạn thì tự sang bãi khác; quanh đó hết cá thì đem phần đang có về rồi 5 giây tìm lại một lần.
- Điều khiển: chuột phải tới vùng có cá -> tới nơi tàu tự bắt đầu đánh. Hold = ngừng đánh cá. Không có Dock: tàu đứng chờ, vẫn giữ cá. Chủ thoát game: giữ cá, nộp khi chủ vào lại.
- **Fishing Lines** (Feudal, 50 thực 100 gỗ) và **Gillnets** (Castle, 100 thực 125 gỗ, cần Fishing Lines) ở Dock: mỗi cái mẻ lưới nhanh hơn ~10% (20 -> 18 -> 16 tick / 8 Thực) và chở thêm 8.
- Kiểm tra: tốc độ thu so với dân câu cá trên bờ (8 Thực / 24 tick) có hợp lý không; tàu cá có đi vòng vèo / kẹt khi bãi cá sát bờ; bãi nằm sâu trong chỗ cạn (không có nước sâu trong 5 block) sẽ bị bỏ qua; nhiều tàu cùng một bãi; lượng Thực cộng đúng; tàu chiến địch tự đánh tàu cá.
- Model tàu cá: thuyền nhỏ một buồm (màu người chơi), thùng cá, cần lưới bên mạn phải. Icon tạm.

## v416 (UNTESTED)
- Icon tàu: tranh vẽ tay (Gemini) cho Fishing Ship, dòng Galley, Fire, Hulk (nguồn nền trong suốt 256px: tools/art_override/portrait_<id>.png, sinh icon 32x32 bằng tools/gen_naval_art.py). Kiểm tra ở ô huấn luyện Dock (14-18px) và thanh chọn: tàu cao nên chiếm dải hẹp, xem có đủ nhận ra từng cấp; icon công nghệ Medium / Heavy Warships dùng lại icon War Galley / Galleon + mũi tên.

## v417 (UNTESTED) — Transport Ship + Catapult / Cannon Galleon
- Dock giờ huấn luyện thêm: **Transport Ship** (125 gỗ, Feudal), **Catapult Galleon** (150 gỗ 125 vàng, Imperial), **Cannon Galleon** (200 gỗ 150 vàng, Imperial, cần Chemistry). Icon là hình vẽ bằng code (tạm), chưa có tranh Gemini.
- Lên tàu vận tải: chọn lính / dân làng (kể cả kỵ binh, Monk; không máy công thành), chuột phải vào tàu của mình → họ đi tới bờ gần tàu (tối đa 7 block) và lên tàu, tối đa 20 người. Kiểm tra: người biến mất khỏi thế giới nhưng dân số vẫn tính.
- Đổ bộ: chọn tàu, dùng nút thả người (như xe ram) → lính ra ở bờ gần nhất (trong 16 block); không có bờ thì giữ nguyên. Tàu bị chìm thì người trên tàu chết.
- Tàu công thành: tự bắn lính / công trình địch trong tầm (20 / 22 block), tự di chuyển trên nước gần mục tiêu nhất. Siege Engineers và Chemistry áp dụng. Cannon Galleon đạn nhanh, Catapult Galleon nổ rộng hơn. Cần xem: tàu có đứng yên mà không bắn khi công trình quá xa bờ không.

## v418 (UNTESTED) — Elite Cannon Galleon + icon tàu công thành
- Dock có công nghệ nâng cấp **Elite Cannon Galleon** (Imperial, 525 thức ăn 400 vàng, 60 giây): Cannon Galleon đang có chuyển hết thành bản Elite (60 máu, sát thương 20, tầm 24). Kiểm tra: icon công nghệ có hiện không (có thể là ô trống), tàu cũ đổi đúng loại.
- Icon tranh vẽ (Gemini) của Catapult Galleon, Cannon Galleon, Elite Cannon Galleon đã cài; Transport Ship vẫn là icon tạm.

## v419 (UNTESTED) — Vikings (giai đoạn 1) + Longship
- **Civ Vikings** có trong bảng chọn civ (khiên teal-kem). Bonus đã làm: bộ binh +15% máu (thay 10/15/20% theo đời), tàu chiến rẻ 10/15/20% theo đời (menu vẫn hiện giá gốc), Wheelbarrow / Hand Cart miễn phí (nghiên cứu 1 tick), bonus đồng đội Dock rẻ 15% (cho cả đồng minh). Cây công nghệ theo `docs/CIV_VIKINGS.md` (thiếu Halberdier, Thumb Ring, Hussar, Paladin, Lạc Đà, Bloodlines, Husbandry, Keep, Bombard Tower, Arrowslits, Redemption..., không có Cannon Galleon).
- **Longship / Elite Longship** (Dock, Castle Age; 100 gỗ 50 vàng; Elite 750 thức ăn 475 vàng, 60 s): chỉ Vikings thấy trong menu Dock (7 civ cũ không có). Mỗi loạt 4 mũi tên xoè quạt (1 chính, 3 phụ sát thương 0,5). Chưa có: bonus +9 / +7 vs tàu / công trình, Danes / Saxons / Varangians. Model dùng chung họ galley (chưa có model rồng riêng).
- CHƯA LÀM: Berserk / Elite Berserk, Chieftains, Bogsveigar, dòng Norse Bowman và dòng bộ binh rìu (Vikings dùng Archer / Militia thường).

## v420 (UNTESTED) — menu hiện đúng giá sau giảm
- Mọi menu huấn luyện / nghiên cứu (bảng công trình trong HUD RTS, màn TrainScreen) giờ hiện **giá và thời gian thật** như server trừ: Goths (bộ binh -15/20/25/30%), Chinese (công nghệ -5/10/15%), Byzantines (lên Imperial -33%), Franks (tech Mill 0 thức ăn), Vikings (tàu chiến -10/15/20%, Wheelbarrow / Hand Cart 0 tiền, 1 tick), Supplies, Ordonnance Companies. Trước đây hiện giá gốc.
- Giá xây công trình hiện kèm bonus đồng đội Vikings (Dock -15%, cả đồng minh): client nhận cờ team "vikings" qua sync. Kiểm tra: đồng minh chơi Vikings, Dock của mình hiện 128 gỗ (thay vì 150) và đúng số tiền bị trừ.
- Chưa đổi: tooltip giá trong màn xem cây công nghệ của civ khác (CivInfoScreen) vẫn là giá gốc.

## v421 (UNTESTED) — Vikings giai đoạn 2: đơn vị riêng + tech riêng
- **Dòng bộ binh rìu** (Barracks, thay Militia-line cho Vikings): Raider, Axe Raider, Bearded Axeman, Great Axeman, Hirdman; nâng cấp giá như Militia-line. Máu -12%, sát thương +15%, giáp 0/0, chạy nhanh hơn một chút. Gambesons áp dụng. **Dòng cung thủ** (Archery Range, thay Archer-line): Norse Bowman, Hird Bowman, Marksman of the Hird (trâu hơn, chậm hơn, đánh nhẹ hơn). Vikings không còn Militia / Archer line; 8 civ khác không có dòng mới.
- **Berserk / Elite Berserk** (Castle, 65 thức ăn 25 vàng; Elite 750 thức ăn 550 vàng tại Castle): nhanh, tự hồi ~0,37 máu/giây không cần Monk. Cũng tính là đơn vị riêng (Samurai đánh bonus). Kiểm tra: tự hồi có chạy, icon và giáp/khiên hiện đúng tranh Gemini.
- **Chieftains** (Castle, 600 thức ăn 450 vàng, 40 s): mọi bộ binh (cả lính giáo) +5 sát thương lên kỵ binh, +4 lên lạc đà (thang mod x0,55); hạ dân làng +5 vàng, Monk hoặc xe buôn +20 vàng. **Bogsveigar** (Imperial, 650 thức ăn 500 vàng, 45 s): cung thủ đi bộ và Longship +1 sát thương tên (0,5 theo thang mod).
- **Bonus +15% máu bộ binh của Vikings KHÔNG áp cho lính giáo** (cơ chế mới: tag `"!pike"` trong bonus civ). Chieftains vẫn áp cho lính giáo.
- Chưa có: khiên cho dòng cung thủ (tranh khiên cung thủ chưa dùng), icon riêng 5 đơn vị bộ binh rìu (dùng icon sinh tự động), mô hình rìu / cung có animation riêng, Danes / Saxons / Varangians, bonus +9 / +7 của Longship.

## v422 (UNTESTED) — bonus của Longship
- Longship / Elite Longship: mũi tên chính +4,5 / +5,5 sát thương lên tàu, mỗi mũi phụ +1,0 (AoE2 +9 / +11, thang mod x0,5); bắn công trình +3,5 / +4,0 (AoE2 +7 / +8). Kiểm tra: bầy Longship hạ Galleon nhanh rõ so với Galleon cùng số lượng; bắn công trình ven bờ có đáng kể không (cần thử cân bằng).

## v423 (UNTESTED) — cân bằng lại dàn cung Bắc Âu
Sau mô phỏng 1v1/10v10/30v30 (tools: scratchpad tt/archer_sim.py): giáp xuyên +1/+2 quá mạnh (thắng 100%) nên bỏ. Chỉ số mới: Norse Bowman 18hp, dmg 1.8, bắn 40 tick; Hird Bowman 19hp, 1.8, 50 tick; Marksman of the Hird 23hp, 1.9, 36 tick. Giáp xuyên 0 cả ba. Kỳ vọng: ngang Archer/Pillager/Arbalester (~50–60%), Bogsveigar (+0,5) tạo lợi thế rõ.
- Kiểm: đấu 10v10 Norse vs Archer, Hird vs Pillager, Marksman vs Arbalester; thử có/không Bogsveigar.

## v424 (UNTESTED) — khiên cung thủ Bắc Âu + chân dung bộ binh rìu
- Norse Bowman / Hird Bowman / Marksman of the Hird nay cầm khiên tay trái (item *_shield + overlay, chỉ là trang trí, không đổi chỉ số). Kiểm: khiên hiện đúng trên lính, cung vẫn kéo/bắn bình thường.
- Chân dung 5 bộ binh rìu (Raider → Hirdman) đã có trong menu huấn luyện/thẻ.

## v425 (UNTESTED) — Varangian Guard cho Vikings, công nghệ hải quân
- Vikings nay có Varangian Guard / Elite Varangian Guard (Barracks), không còn nằm trong `lacks`.
- Công nghệ mới: University — Carvel Hull (Đời III, +10% tốc độ mọi tàu), Clinker Construction (Đời IV, thêm +10%), Siphons (Fire Ship +30% sát thương lên tàu), Incendiaries (Fire Ship chìm nổ 4 sát thương trong 4 block; Vikings KHÔNG có). Dock — Careening (+0,5 giáp xuyên mọi tàu), Dry Dock (+0,5 nữa), Shipwright (tàu -20% Gỗ, đóng nhanh 54%; Vikings KHÔNG có). Cần thử: tốc độ tàu đổi, giáp tàu tăng trong thanh chỉ số, giá/thời gian đóng tàu sau Shipwright, Fire Ship nổ lan.
- Thêm tên/mô tả (EN + VI) cho 4 công nghệ Dock cũ (Fishing Lines, Gillnets, Medium/Heavy Warships) vốn chưa có chuỗi lang.

## v426 (UNTESTED) — Britons: Watchman / Elite Watchman
- Watchman: Barracks, Castle Age, 50 Thực + 40 Vàng, 26 HP, giáo móc (SpearItem, tầm +2.0), giáp {1,0}. Elite Watchman: nâng cấp ở Barracks Đời IV (500 Thực + 300 Vàng, 45s), 33 HP, giáp {1,1}. Chỉ Britons có (civ khác `lacks`).
- Bonus (CombatEvents, một hệ số gộp): Scout/Light Cavalry/Hussar x2,2 (Elite x2,4); Knight/Cavalier/Paladin x1,25 (Elite x1,35); thêm 0,5 sát thương (Elite 0,75) cho MỖI điểm giáp xuyên của mục tiêu (cộng như bonus, không bị giáp cận chiến trừ). Bonus giáp Cataphract vẫn áp dụng.
- Art: giáo, khiên (overlay), chân dung từ Gemini; giáp (mũ/áo/quần/giày) là icon tự sinh tạm. Kiểm: ra lính ở Barracks sau khi lên Castle, khiên + giáo hiện đúng, đấu với Scout/Knight/Skirmisher, nâng Elite; Mongols/Franks... không thấy Watchman.

## v427 (UNTESTED) — cây công nghệ hải quân theo tài liệu 9 civ + Dromon / Lou Chuan / Dragon Ship
- Fast Fire Ship tách khỏi Heavy Warships thành nâng cấp riêng (Dock, Đời IV, 280F 200G, cần Heavy Warships); Celts, Franks, Goths, Chinese không có. Chinese có Dragon Ship thay thế (340F 260G). Heavy Warships chỉ còn nâng War Galley → Galleon, War Hulk → Carrack. Kiểm: nghiên cứu Heavy rồi Fast Fire, tàu lửa cũ đổi sang đúng loại.
- `lacks` hải quân từng civ theo `docs/NAVAL_CIV_TREES.md` (Goths / Franks không Heavy Warships; Britons / Mongols / Japanese... thiếu Elite Cannon, Shipwright, Dry Dock, Clinker, Siphons, Incendiaries tùy civ). Goths thêm thiếu Bracer. Catapult Galleon nay CHỈ Vikings có.
- Tàu mới (icon tạm bằng code): Dromon (Byzantines, Goths; 160G... 160 Gỗ + 110 Vàng, Đời IV, nổ lan), Lou Chuan (Chinese; 220 Gỗ + 200 Vàng, cần Chemistry), Dragon Ship. Kiểm: ra tàu ở Dock đúng civ, bắn công trình ven bờ, Dragon Ship phun lửa như Fast Fire Ship.

## v428 (UNTESTED)
- Model riêng cho Dromon (máy ném đá + mỏ đồng), Lou Chuan (3 tầng, tháp, 2 buồm, texture ship_cn.png), Dragon Ship (đầu rồng vàng, 2 buồm, ship_cn.png). Kiểm tra: không crash khi spawn, buồm nhuộm màu đội, mái chèo quay, kích thước hợp lý, icon sơn từ tranh Gemini.

## v429 (UNTESTED)
- Dromon/Lou Chuan/Dragon Ship: model chi tiết hơn (mũi bậc thang, hàng khiên, lỗ châu mai + mái cong, cổ rồng cong + râu + sừng, đuôi cuộn, vây lưng, 4 cặp chèo Dromon/Lou Chuan). Cần ngắm bắn đá nằm ở đầu cần. Lou Chuan size 1.2.

## v430 (UNTESTED)
- Dromon: buồm latin tam giác chéo (sào chéo từ mũi thấp lên đuôi cao), cột thấp hơn, thêm chèo lái ở đuôi. Kiểm tra buồm nhuộm màu đội và lắc nhẹ khi chạy, không cắt xuyên máy ném đá.

## v431 (UNTESTED)
- Lou Chuan: dồn lầu 3 tầng về phía lái, buồm đặt trước lầu (z=-10) và sau lầu (z=42) nên không còn xuyên vào khoang; còn 2 cột buồm.

## v432 (UNTESTED)
- Dragon Ship: chỉ còn 1 cột + 1 buồm nhỏ phía trước, thêm 1 mái rơm cỡ vừa (4 bậc, 4 cột) giữa thuyền; vùng texture rơm mới ở (0,92) trong ship_cn.png.

## v433 (UNTESTED)
- Franks: đơn vị mới Scara (Stable, Imperial Age, 100F 80G, 50 máu, đứng riêng không nâng cấp từ đâu, tối đa 6 con tính cả hàng đợi ở toà đang xếp). Thử: huấn luyện con thứ 7 phải báo "Unit limit reached"; civ khác không thấy Scara.
- Goths: tàu Camara (Dock, Feudal, 70W 25G, 22 máu, nhanh, x2 sát thương lên Fishing/Transport Ship; không thay Fire Galley); Dromon của Goths rẻ hơn 10% (Byzantines giữ giá gốc).
- Camara dùng model riêng (mũi/đuôi cong, 5 khiên mỗi bên, 4 chèo); ShipModel nay quản lý 4 cặp chèo.
- Art Scara/Camara là bản tự sinh tạm; chờ prompt vũ khí/giáp/icon (người dùng sẽ xin sau).

## v434 (UNTESTED)
- Scara: art thật (thương, khiên, icon do người dùng gửi, đã cài). Aura mới: Knight / Cavalier / Paladin cùng chủ trong 6 block được +1 sát thương cận chiến (không cộng dồn), vòng aura bán kính 6 hiện như các đơn vị hỗ trợ. Giá tăng lên 140F 110G, 50s. Thử: đứng cạnh Scara, so sát thương Knight có/không có Scara; lùi ra >6 block thì mất buff sau ~1,5s.

## v435 (UNTESTED)
- Camara (Goths): icon tranh do người dùng gửi (portrait_camara.png); Scara icon cắt gần mặt.

## v436 (UNTESTED)
- Dựng lại model 4 tàu theo bảng tham chiếu: Dromon (buồm lateen chéo bậc thang, 8 khiên/bên, 7 mái chèo, cần ném có muỗng), Lou Chuan (2 pagoda, máy ném ở mũi, 2 cột buồm), Dragon Ship (đầu rồng 3 bậc, đuôi xoắn, 1 mái rơm + 1 buồm nhỏ), Camara (thân dài hẹp, sừng mũi cao/đuôi thấp, 1 buồm).
- Kiểm tra: không xuyên cabin, buồm đung đưa quanh tâm, mái chèo không lệch, log `[aoe2 v436]`.

## v437 (UNTESTED)
- Model mới theo bảng tham chiếu: Fishing (buồm tam giác nghiêng, lưới, thùng, giỏ), Galley/War Galley/Galleon (bục cung thủ mũi, mỏ đồng, 7 khiên + 7 chèo/bên, đài đuôi), Fire Galley/Fire Ship/Fast Fire Ship (2 ống phun đồng, thùng dầu, than, 4 chèo/bên), Hulk/War Hulk/Carrack (bảng thứ 4 là Hulk: thân tròn, ván dựng ở mũi, nhà đuôi, kiện hàng, không chèo). Transport tạm dùng chung model Hulk, chờ bảng riêng.
- Kiểm tra: tàu Transport không còn dùng model Hulk; log `[aoe2 v437]`; buồm tam giác Fishing đung đưa quanh tâm.

## v438 (UNTESTED)
- Mỗi biến thể tàu có model riêng (thêm family): War Galley (sàn giữa + cột mũi nhỏ, 9 khiên), Galleon/Elite Cannon Galleon (3 tầng, lỗ pháo, 2 cột, cột xiên mũi), Fire Galley (1 ống phun), Fast Fire Ship (thêm cột mũi), War Hulk (hàng khiên), Carrack (lầu lái cao + cột lái). Transport vẫn dùng model Hulk.
- Kiểm tra: mỗi id tàu hiện đúng model, không crash khi đăng ký layer; log `[aoe2 v438]`.

## v439 (UNTESTED)
- Sửa nhầm bảng: bảng có cầu đổ bộ là Transport Ship (family "transport" riêng); Hulk dựng lại theo bảng mới (mũi cong + neo treo, lầu mũi/lái có răng cưa, thúng quan sát trên cột, nắp hầm). War Hulk = Hulk + hàng khiên; Carrack = Hulk + lầu lái thêm tầng + cột lái.
- Kiểm tra: Transport hiện cầu đổ bộ, Hulk/War Hulk/Carrack đúng model; log `[aoe2 v439]`.

## v440 (UNTESTED)
- NÚT PHÒNG CHỜ TRONG TRẬN: màn chỉ huy RTS có nút command block (icon mới `lobby.png`, do `tools/gen_cmd_icons.py` sinh) ở GÓC TRÊN PHẢI NGOÀI CÙNG. Bấm: mở `LobbyScreen` ở chế độ xem (bản đồ xem trước, danh sách người chơi, civ/màu/đội), mọi nút đổi cài đặt bị khóa (kể cả chủ phòng), trận vẫn chạy. Nút "Về trận" hoặc Esc quay lại ĐÚNG màn chỉ huy cũ (camera RTS không thoát). Chủ phòng cũng dùng như vậy.
- CHAT TRONG PHÒNG CHỜ: bấm T hoặc / trong phòng chờ (cả lúc chờ ván lẫn xem giữa trận) mở chat; Enter / Esc xong quay lại phòng chờ.
- Kiểm tra: nút hiện đúng góc, không đè nút Diplomacy; bấm qua lại nhiều lần không mất camera; có tin nhắn chat vẫn thấy; ván kết thúc / newgame khi đang xem phòng chờ thì không bị kẹt màn hình; chế độ Adventure (không có màn chỉ huy) CHƯA có nút này; log `[aoe2 v440]`.

## v441 (UNTESTED)
- Quặng kim cương và ngọc lục bảo (cả bản deepslate) giờ cho VÀNG khi đào: 20 vàng mỗi khối, gấp đôi quặng vàng thường (10). Áp dụng cho người chơi đào tay, dân làng và khai thác tự động (đều qua `GatherRates.forBlock`).
- Kiểm tra: đào Diamond / Emerald ore thấy +20 vàng; quặng vàng thường vẫn +10; dân làng nhận cùng lượng; không nhận thêm vật phẩm kim cương / ngọc rơi ra nếu đã có luật cấm rơi đồ khi đào.

## v442 (UNTESTED)
- Sửa lỗi biên dịch: thiếu `import java.io.File;` trong `Aoe2WorldScreen.java` (phát hiện bằng GitHub Actions, javac cú pháp bỏ sót).

## v443 (UNTESTED)
- HUD dưới trái: lưới công trình không còn hiện sẵn khi chọn dân làng (VILLAGER_GRID=false); hai nút xây dời xuống đáy, xếp dọc, dùng vật phẩm Minecraft (xẻng sắt / kiếm sắt) kèm tên đầy đủ (Dân sự / Quân sự); thẻ lệnh dời sang phải; menu xây mở ngay trên thẻ lệnh.

## v444 (UNTESTED)
- Khung chat vanilla được nâng lên trên HUD dưới trái khi ở màn chỉ huy RTS (ChatLift) nên chữ "Researched: ..." không đè icon.
- Hiệu ứng đòn cận chiến (hạt, vệt, âm thanh) vẽ bù từ AoeMeleeGoal sau mỗi đòn trúng (HitEvents.ensureMeleeFx), để đánh động vật / Dummy Target luôn có hiệu ứng; thử: ra lệnh lính cận chiến đánh Dummy Target và một con thú.

## v445 (UNTESTED)
- Màn chọn map (Create World): cột trái / thanh chọn map + danh sách save rộng tối đa 250px (tuỳ màn hình) để hiện đủ tên map / tên save; cắt chữ chỉ khi vẫn quá dài. Thử: Custom map với save có tên dài, và map chuẩn "RoN Arabia (fan-made tribute)".

## v446 (UNTESTED)
- Thêm 37 chuỗi tên còn thiếu trong lang (trước đây game hiện nguyên khoá thô): màn Create World chế độ Custom map (Standard maps / Custom map, chọn save, xem trước, tạo thế giới, các thông báo), tin nhắn đặt Town Center ở Custom map, nút Military buildings (xây quân sự) + chú thích, toàn bộ màn Cài đặt client (nút, chú thích, mẫu). Kiểm tra: mở Create World > Rise of Cubic Empire > Custom map; vào Custom map và đặt TC; rê chuột lên nút Quân sự; mở Cài đặt client.

## v447 (UNTESTED)
- Tên người chơi trong chat hiện đúng màu người chơi (PlayerEvent.NameFormat, màu RGB của PlayerColor; làm mới tên khi đổi màu). Thử: 2 người chơi chọn màu khác nhau ở phòng chờ rồi chat (cả trong phòng chờ lẫn trong trận); đổi màu giữa chừng thì tên đổi theo.

## v448 (UNTESTED)
- Hiệu ứng cận chiến rõ hơn: cung chém nhiều tia hơn (tối đa 11), thêm 2 vệt SWEEP_ATTACK hai bên + khói; dân làng săn thú dùng kiểu chém như kiếm; katana / halberd được nhận diện (trước là "other"); ensureMeleeFx cũng gọi khi dân làng săn. Log mới mỗi 2 giây: `[aoe2 v448] melee fx: <attacker> -> <victim> kind=... dmg=...`. Thử: lính cận chiến và dân làng săn nai / lợn rừng, xem log có dòng melee fx.

## v449 (UNTESTED)
- `/aoe2 cheat dummy`: Dummy Target bay lơ lửng theo con trỏ chuột trong camera RTS (gửi vị trí mặt đất dưới con trỏ ~20 lần/giây qua DummyMove); nhấp trái = đặt xuống (rơi nhẹ), nhấp phải / Esc = hủy (xóa bia). Dòng gợi ý ở giữa phía trên. Ngoài camera RTS: đặt ngay chỗ đang nhắm như cũ. Thử: vào trận RTS, gõ lệnh, di chuột, nhấp trái; thử hủy; thử khi đang đứng trên thanh giao diện (không gửi vị trí).

## v450 (UNTESTED)
- NGUYÊN NHÂN hiệu ứng cận chiến (và mọi hạt) không thấy trong camera RTS: vanilla chỉ gửi hạt cho người chơi trong 32 block quanh THÂN và client bỏ hạt cách CAMERA hơn 32 block (camera RTS cách 64). Mixin mới `ServerLevelMixin` ép longDistance khi play style = RTS (tầm 512, client bỏ giới hạn 32). Log v449 đã chứng minh server chạy hiệu ứng (dòng "melee fx: hirdman -> dummy_target"). Thử: lính đánh Dummy Target / thú, xem cung chém + hạt máu; khói / tia lửa tháp cũng phải thấy.
- Town Center không còn tên gốc: chỉ bắn khi có lính tầm xa garrison bên trong (dân làng không tính). Tháp / Castle giữ tên gốc. Thử: Dummy Target đứng gần TC không bị bắn; garrison cung thủ vào TC thì bắn.
- Âm thanh đòn đánh vẫn theo khoảng cách tới THÂN người chơi (chưa sửa).

## v451 (UNTESTED)
- HUD nhiều lính được chọn: mỗi người một ô nhỏ (icon 16px) có thanh máu nhỏ ngay dưới, tối đa 3 hàng (số cột theo bề rộng bảng), phần dư hiện "+N"; tổng máu ở cùng dòng "Selected: N". Bấm ô = chọn riêng người đó, Shift+bấm = bỏ khỏi nhóm; rê chuột hiện tên + máu. Thử: chọn 7+ lính khác loại, bấm từng ô, Shift+bấm; chọn >24 lính xem "+N".

## v452 (UNTESTED)
- Hai nút xây (xẻng/kiếm) chỉ hiện khi đang chọn dân làng; chỉ còn icon, đặt ngang nhau góc dưới trái. Không chọn dân: nút ẩn, popup đóng, thẻ lệnh dịch sát trái. Thử: chọn lính thường (không thấy nút), chọn dân (thấy 2 icon), bấm xẻng/kiếm mở menu.

## v453 (UNTESTED)
- Tên/lao/đạn của lính (AbstractArrow, ThrownJavelin, SiegeBolt) bay xuyên qua lính cùng chủ và đồng minh, không còn bị chặn giữa đường (ProjectileEvents, hủy impact khi trúng thực thể cùng phe). Máy bắn đá (SiegeBoulder) giữ friendly fire. Thử: xếp 2 hàng cung thủ, hàng sau bắn qua hàng trước vào dummy; thử với đồng minh.

## v454 (UNTESTED)
- HUD gọn kiểu RoN. (1) Menu xây mở ra nằm ở góc dưới trái, ngay trên hai nút xẻng/kiếm, thay chỗ lưới lệnh 3x3 (không còn nổi phía trên bảng). (2) Một đơn vị: khung vuông nhỏ cạnh lưới lệnh: tên, chân dung 34px, thanh máu có số "hp/max" ngay trên thanh, cột chỉ số hẹp (icon + số); dân làng thêm ô mang đồ + rương. (3) Nhiều đơn vị: ô 18px cỡ ô inventory, nền đen trong suốt, thanh máu 2px ở đáy ô, khung co theo số lính, quá 3 hàng hiện "+N". (4) Minimap RTS: bỏ khung vàng nhiều lớp và chữ N, chỉ còn viền đen 1px (đỏ khi báo động). (5) Tin "Researched ..." / lên đời trong camera RTS không vào chat mà hiện một dòng (5 giây, mờ dần) giữa khung thông tin và minimap (`HudNotice`). Nhãn bản dựng chuyển lên góc trên phải dưới hàng nút.
- Thử: chọn 1 lính / 1 dân / 3 lính / 40 lính; chọn dân rồi bấm xẻng, kiếm; bấm ra đất ngay cạnh khung (phải ra lệnh được, không bị HUD chặn); nghiên cứu 1 tech xem dòng thông báo; chọn công trình (bảng công trình giữ bố cục cũ, nền đen mờ).

## v455 (UNTESTED)
- Phòng chờ: "Border effect" mặc định TẮT khi tạo world mới (MatchData.DEFAULTS). World cũ giữ giá trị đã lưu. Thử: tạo world mới, mở lobby xem Border effect = Off, đi sát biên không có viền đỏ / tường biên; bật lại thì hiện.

## v456 (UNTESTED)
- Lệnh RTS rút còn 4 nút (lưới 2x2): Stop, Disband / Attack, Defend. Bỏ Follow, Roam, Passive khỏi giao diện RTS (chế độ Adventure giữ lưới 3x3 cũ). Farm (khi chọn dân làng) và Plant (Wagon Laager chưa cắm) thành nút phụ ở hàng dưới cùng cạnh xẻng + kiếm.
- Bỏ đội hình: nhóm lính / dân làng được ra lệnh đi thẳng tới đúng điểm bấm, không còn xếp lưới cách 1,6 khối. Thử: chọn 20 lính, bấm đất xa xem có chen nhau / kẹt dồn một chỗ không (nếu tệ, thêm lại độ lệch nhỏ ngẫu nhiên); Attack / Defend vẫn đổi tư thế; Stop dừng lính; Disband hỏi xác nhận; chọn dân làng thấy 3 nút phụ (xẻng, kiếm, Farm); chọn Wagon Laager thấy Plant.

## v457 (UNTESTED)
- Menu xây có nút X đỏ nhỏ ở góc trên phải: bấm để đóng menu khi không cần xây nữa (trước chỉ đóng bằng bấm lại xẻng/kiếm hoặc Esc). Thử: mở menu, bấm X thì đóng và lưới lệnh hiện lại; rê chuột lên X không hiện tooltip công trình.

## v458 — UNTESTED
- Added ChatGPT-generated art: weapon/shield/armor icons (downscaled to 128px) and 20 ship portraits; existing shield overlays kept. Check item icons and ship icons in game.

## v459 — UNTESTED
- ChatGPT UV art: 72 armor sets (layers 1/2, cloth split into tinted base + overlay) and new ship.png / ship_cn.png atlases (apply_overrides: entity_ prefix). Check worn armor seams, team-color tint and ship textures in game.

## v460 — UNTESTED
- Melee sprite effects (ChatGPT art, textures/fx): sword combo of 3 slashes, heavy overhead chop + ground impact, spear thrust, hit sparks; replace the old trail (MeleeFxRenderer.ENABLED). Check: visible in RTS camera, size/timing, effects face the right way, no FPS drop in big fights.

## v461 — UNTESTED
- Armor tint split redone (tools/split_armor_tint.py): cloth tinted by team color, steel/mail keeps 60% of its real color with a light team tint; no more red speckles. Check team color is readable at RTS distance.

## v462 — UNTESTED
- Team color on steel/mail armor made stronger (70% team color). Check it still looks like armor and that teams are easy to tell apart at RTS distance.

## v463 — UNTESTED
- 29 armor sets without dyeable cloth (Mangudai, Chu Ko Nu, Longbowman, Paladin, Cataphract...) now get a team-colored shoulder band and waist sash. Check they look fine and not too chunky.

## v464 — UNTESTED
- Lobby now has 8 slots (MAX_SLOTS 8, teams 0..8, 8 start points on generated Arabia, new map "Arabia (Medium, 8 players)" 512). RoN Arabia stays 4. Check: lobby with 8 rows fits the screen at GUI scale 2/3, colors/teams work, start of an 8-slot match, Arabia Medium world creation (World Type menu).

## v465 — UNTESTED
- Scenario support (Map Builder `aoe2_scenario.json` + entity tag `ScenarioSlot`). A world with `aoe2_scenario.json` next to level.dat counts as a Custom map (lobby + 8 slots). At match start: lobby slots are forced to the scenario's civ/color/team, resources and starting age are applied, fog setting follows the scenario, slots switched off become spectators, diplomacy is set by scenario teams (also for empty slots). Units tagged `ScenarioSlot` 1..8 get the seated player as owner, or a fixed synthetic owner when nobody sits in that slot (they get that slot's civ, team color, pop count, enemy/ally stance). Units tagged 0 stay Gaia. Check: export a world from Map Builder with units on slots 1 and 2 plus one empty slot 3, start with 1 player, confirm: own units follow you, slot-2/3 units are enemy and have team color, fog follows the scenario toggle, resources/age match. `/aoe2 slot` now accepts 1..8.
- Known limits: scenario worlds still make the player place a Town Center (no editor buildings yet); synthetic-owner slots have no economy or AI; stale entities loaded before Start stay unowned until Start.

## v468 — UNTESTED
- Campaign layer + new UI built from the ChatGPT "Step 2A" sprites (`tools/slice_ui_2a.py` → `textures/gui/ui/*.png` + `client/ui/UiSprites.java`; the in-game HUD is NOT reskinned). New screens: Campaign selection (button on the title screen), Mission briefing, Victory/Defeat. Format: `docs/CAMPAIGN.md`; campaigns live in `.minecraft/aoe2_campaigns/`.
- Starting a mission copies the level world to `saves/roce_<campaign>_<level>`, writes the difficulty into `aoe2_scenario.json` and `aoe2_campaign.json`; the server then auto-seats the player (`humanSlot`, default 1) and starts the match (`MatchControl.campaignAutoStart`, 5 s countdown, no lobby).
- Trigger action Result now sends a `ScenarioResult` packet and the client shows the Victory/Defeat screen (the old title text + chat line are gone). Win records progress; Continue = next mission, Try again = fresh copy.
- Check first: (1) title button position (right of Singleplayer) does not overlap, (2) campaign screen layout at 720p / 1080p / guiScale 2-4 (text inside the plates, nodes on the map), (3) Start copies + opens the world and the match starts by itself, (4) Result screen appears on win/lose, Continue/Retry/Menu work and leaving the world is clean, (5) progress.json is written and the next level unlocks.
- Not done: dialogue box (b4 sprites are unused for now), HUD reskin, campaign editor tab in the Map Builder, objective list on the in-game HUD.

## v467 — UNTESTED
- Scenario start like the AoE2 Scenario Editor (aoe2_scenario.json v3 from the Map Builder). New editor-only objects (never become entities): **pre-placed buildings** (`buildings[]`: slot, building, x, z, rot) and an **invisible placeholder** (`placeholders[]`: slot). `players[].start` = first Town Center of the slot, else first building, else first unit, else placeholder.
- When the match starts (`MatchControl.scenarioStart` → `ScenarioStart`): every pre-placed building is built instantly and free (`BuildingPlacement.buildInstantly`, owner = seated player or the slot's synthetic owner, slot colour). Each seated player is teleported next to their start point (8 blocks behind a Town Center) and gets it as respawn. A slot that has a pre-placed Town Center is no longer asked to place a starting Town Center (`pendingTc` cleared).
- Placeholder (`DefeatData.hasKey` → `ScenarioData.hasPlaceholder`): a slot with a placeholder is never defeated for having no key building.
- Check first: (1) building appears complete with the right colour/owner and is selectable/trainable, (2) player camera starts on it, no "place Town Center" prompt, (3) placement on trees/slopes (`check` fails → warning in the log, nothing placed), (4) destroying all buildings of a slot with a placeholder does not defeat it, (5) AI slot with a pre-placed Town Center: villagers gather and drop off without any aiBuild.
- Not done: no instant start units/villagers (place units in the editor), placeholder is not a real entity (triggers cannot target it).

## v466 — UNTESTED
- Scenario triggers + AI (aoe2_scenario.json v2 from the Map Builder). Every second the server evaluates triggers (conditions → actions): conditions timer / unitCount / buildingCount / inZone / detect (sight radii like the client fog: unit 30, villager 24, building 32, player 40) / resource / flag / teamDead; actions createTeam / teamOrder / aiJobs / aiCheat / aiBuild / giveRes / diplomacy / objective / result (win-lose) / message / setFlag / trigger (enable, disable, run with delay).
- Empty scenario slots now have their own economy (`Economy`, stored in `ScenarioState`): villagers of a synthetic owner deposit into it, TaskForce units cost resources + pop (units that cannot be afforded are skipped, see log), foundations placed by `aiBuild` cost resources.
- AI (`AiDirector`, only for slots with `ai.enabled` and nobody seated): cheat income per minute (toggle by trigger), sends N villagers to each of its foundations, splits idle villagers over food/wood/gold/stone by the job table (needs a drop-off building of that slot + a deposit near it).
- Commands: `/aoe2 difficulty 0|1|2` (before Start), `/aoe2 objectives`. Objectives and win/lose are chat + title only (no HUD yet).
- Check first: (1) createTeam spawns + pays, (2) teamOrder move/attack/guard/hold/home, (3) AI villagers actually gather and deliver, (4) aiBuild places a foundation and villagers build it, (5) detect and inZone fire, (6) /aoe2 objectives. Orders `attack` = walk to zone then stand guard and fight what comes (no active search for enemy buildings yet).

## v469 — chẩn đoán dân không nộp tài nguyên + sửa map test
- Log mới (`latest.log`): `[aoe2 v469] villager #N mang X vàng nhưng không có điểm nộp: owner=... điểm nộp bất kỳ chủ=... chủ của nó=...` (mỗi 10 giây) và `không tới được điểm nộp`. Nếu `owner` khác `chủ của nó` thì Town Center đặt sẵn đang thuộc chủ khác dân; nếu điểm nộp bất kỳ là null thì Town Center chưa vào AreaRegistry.
- Map test: cụm vàng của địch dời từ (135,25) sang (130,31) vì đè lên nền Town Center ở (140,20) ("blocked"), nên địch không có Town Center và đội tấn công 0/7.

## v470 — icon công trình / ruộng mới (ChatGPT, bản HUD đơn giản) + sửa nút Farm đè khung thông tin
- 25 icon công trình mới (64x64) thay `textures/gui/bicon/*` (menu xây) và `textures/gui/building/*` (Civ info). Cần thử: menu xây dân sự / quân sự, bảng Civ info, kiểm tra icon rõ và không bị vỡ. Lưu ý `tools/gen_building_icons.py` sẽ ghi đè icon mới nếu chạy lại.
- `cmd/farm.png` (hoẹ + ruộng) và `cmd/plant.png` (xe + mầm) mới, thu về 32x32; `bicon/farm.png` (ruộng 64x64) thêm sẵn, chưa dùng.
- Sửa: khi chọn dân làng (hoặc Wagon Laager chưa cắm) có hàng nút phụ ở dưới cùng bên trái (xẻng, kiếm, Farm / Plant). Nút thứ ba vươn tới x=56 trong khi khung thông tin bắt đầu ở x=46 nên bị đè; giờ khung thông tin dời sang phải 18px khi có hàng nút phụ. Cần thử: chọn dân làng, thấy nút Farm không đè khung thông tin; chọn lính thường thì khung vẫn ở chỗ cũ.
- Khung HUD (panel, button, info, minimap) và mockup lưu ở `tools/art_staging/hud_simplified/`, CHƯA áp dụng vào HUD trong game.

## v471 — sửa crash "/ by zero" khi vẽ bảng chọn nhiều đơn vị
- Crash `ArithmeticException: / by zero` ở `CommandScreen.drawPanel` (nhánh nhiều đơn vị): danh sách thực thể đang chọn rỗng (đơn vị đã chết hoặc chưa nạp) làm số cột bằng 0. Giờ tối thiểu 1 cột. Cần thử: chọn một nhóm lính rồi để chúng chết / đi xa, bảng không còn làm game sập.

## v472 — HUD skin kiểu RoN
- Nền bảng lệnh/thông tin, nút lệnh (IconButton: thường/rê/bấm) và các ô tài nguyên góc trái dùng khung đồng nâu chín mảnh (`client/HudSkin`, `textures/gui/hud/*.png`).
- Minimap vẫn là hình thoi. Chưa chạy trong game: kiểm tra viền không bị méo ở GUI scale 2/3/4, chữ trong ô tài nguyên còn đọc được.

## v473 — ruộng, Dummy Target
- Ruộng báo "Another farm or building is here" oan: giữ chỗ ruộng giờ gắn với dân làng đang có lệnh dựng (chết / đổi lệnh là nhả), xoá khi vào thế giới mới; log `farm refused at ...: building=? reserved=?` cho biết lý do thật nếu vẫn bị từ chối.
- Mỗi dân làng chỉ một ruộng (nút Farm, đặt ruộng RTS, Shift+click Mill/TC đều bỏ qua người đã có ruộng; ruộng bị phá thì tính lại được).
- Lính ở thế AGGRESSIVE tự đánh Dummy Target (trước đây chỉ khi được lệnh).

## v474 — GameTest trên CI
- `./gradlew runGameTestServer` chạy sau `build` trong CI; test hỏng thì CI đỏ (đã thử bằng một test "canary" cố ý hỏng: CI đỏ, gỡ đi thì xanh). Test nằm ở `test/Aoe2GameTests.java`, mỗi lỗi từng gặp thành một test.
- Hiện có 2 test (giữ chỗ ruộng mồ côi, dân mới chưa có ruộng). Log của bước này không in tên test hỏng, cần thêm báo cáo nếu muốn xem chi tiết.

## v476 — GameTest (5 test, CI xanh)
- Có: giữ chỗ ruộng mồ côi không chặn; dân mới chưa có ruộng; dân giao vàng vào Town Center (chủ ô kịch bản); lính cận chiến (Hirdman, AGGRESSIVE) tự đánh Dummy; mỗi dân chỉ một ruộng (ruộng đã dựng thì lệnh thứ hai bị từ chối).
- CI in "All N required tests passed" hoặc tên + lý do test hỏng (bước "Kết quả GameTest"). Thế giới GameTest nằm dưới địa hình thật nên không test được việc dân đi bộ tới ruộng.
- Chưa phủ: lỗi vàng với chủ là người chơi thật / mỏ xa, HUD, camera RTS.

## v477
- Bảng trữ lượng mỏ (bấm vào mỏ vàng / đá) tự hỏi lại server mỗi giây, nên số giảm theo khi dân đào. Test `goldDepositAmountDrops` (6/6 GameTest xanh) xác nhận server trừ trữ lượng đúng.
- Dân làng tự dừng việc: log `[aoe2 v477] villager #N (JOB) dừng việc: <lý do>` (không có khu làm việc / không còn tài nguyên trong 10 block quanh khu). Cần log này từ lần chơi tiếp theo để biết lý do thật.
- Chưa đổi: Fire Lancer vẫn cận chiến thuần (đốt cháy mục tiêu).

## v482–v483 — tìm đường (GameTest, 22/22 xanh)
- Test: đồng trống, khe tường 1 block, rừng thân gỗ khe 1 block, bậc thang lên cao nguyên, đi vòng Town Center, kỵ binh qua khe 2/3/4 block, đường vòng dài dọc tường (bộ binh + kỵ binh).
- Lỗi tìm thấy và đã sửa: người cưỡi dùng navigation của NGỰA (Mob.getNavigation) và ngựa vanilla có tầm tìm đường 16, nên kỵ binh không vòng qua được vật cản cách đích > ~16 block (đứng sát tường rồi dừng). Giờ ngựa có tầm 64; bộ binh / dân làng cũng nâng từ 32 lên 64 (đường vòng dài hơn ~30 block bị cắt).
- Chưa test: nước / hồ, vách đá lớn, đám đông chen nhau, tàu thuyền, địa hình thật của map.

## v484 — thêm test tìm đường (26/26 xanh)
- Ao nước chắn đường (bộ binh đi vòng, không lội), 20 bộ binh qua khe 2 block (>= 18 tới nơi), tàu Galley đi vòng đảo: đều xanh.
- Vách đá không có lối lên: đơn vị bỏ lệnh (IDLE) và không chui vào đá; nhưng vị trí cuối của nó nằm ngoài vùng test (toạ độ tương đối lạ), nên coi kết quả này là chưa chắc.
- Chưa test: địa hình thật của map, cầu / bến tàu / cảng, nhiều tàu chen nhau, kỵ binh đông chen khe.

## v487 — Trigger mới, HUD Mục tiêu, GameTest trigger + AI
- Điều kiện mới: Đã lên thời đại (`ageReached`), Đã nghiên cứu xong (`techDone`), Dân số (`population`), Số địch đã hạ (`kills`, đọc cờ `kills_<ô>` do `ScenarioKillEvents` ghi khi lính/dân của ô hạ địch không đồng minh), Số quân còn sống của đội (`teamCount`).
- Hành động mới: Đặt thời đại (`setAge`), Cho công nghệ (`research`), Diệt cả đội (`killTeam`), Đổi thế đánh của đội (`setStance`), Phát âm thanh (`sound`: horn/bell/growl). Hành động Mục tiêu có thêm `goal` + `flag` (đếm tiến độ theo cờ, ví dụ `kills_1`).
- HUD Mục tiêu (góc trên phải, `ObjectivesHud`): ➤ đang làm kèm (x/y), ✔ xong, ✘ thất bại; server gửi `ScenarioObjectives` mỗi khi danh sách đổi. CHƯA thấy trong game (CI không vẽ được HUD).
- `ScenarioRuntime.run(server, sc, st, secs)` tách khỏi `tick` để GameTest chạy trigger trực tiếp; `ScenarioData.parseForTest`.
- 8 GameTest mới (batch "scenario", 37/37 xanh): scenarioCondsBasic, scenarioCondsEntities, scenarioActionsBasic, aiTriggerTeamMarches (trigger lập đội, trừ tiền, đội đi tới vùng B), aiTriggerStanceAndKill, aiTriggerAssignsJobs (AI đứng yên tới khi trigger chia việc, rồi đào vàng, kho tăng), aiTriggerBuildsFoundation (công trường + dân đi xây), aiTriggerCheatOnOff.
- Chưa test: HUD Mục tiêu, âm thanh, đếm kills trong giao tranh thật (chỉ test đọc cờ), AI trên map thật (test dùng sàn phẳng).

## v488 — Mục tiêu kiểu AoE2
- Editor: khung "Mục tiêu (hiện trong game)" ở đầu tab [Kịch bản]: danh sách mục tiêu (nội dung, hiện từ đầu, cờ đếm + đích) kèm bản xem trước HUD. Trigger dùng mục tiêu bằng danh sách chọn: hành động "Đổi trạng thái mục tiêu" (Hiện / Hoàn thành / Thất bại / Ẩn) và điều kiện "Trạng thái mục tiêu". Tệp cũ (text/goal/flag nằm trong hành động) tự chuyển thành mục tiêu khai báo.
- Mod: `aoe2_scenario.json` có mảng `objectives`; đầu ván nạp vào ScenarioState (không hiện từ đầu = ẩn, state 3). HUD góc trên phải: • đang làm (x/y), ✔ xong + chữ bị gạch ngang, ✘ thất bại đỏ, ẩn thì không có dòng. Mục tiêu có `goal` tự hoàn thành khi cờ đạt đích.
- Map test: `node scripts/make-sample.js out/MapBuilderTest 1024` nay kèm kịch bản mẫu (Ô 1 đấu AI Ô 2; 3 mục tiêu; 5 trigger: Barracks xong → gạch, 2 phút địch đánh → hiện mục tiêu đợt 1 → diệt xong gạch rồi ẩn sau 20 giây, thắng khi xong 2 mục tiêu).
- GameTest mới: scenarioObjectives (38 test). HUD chưa xem trong game.

## v490-v491 — Test lỗi tiềm năng
- Tên đạn xuyên đồng minh: 2 test (cùng chủ, đồng minh thật) cung thủ bắn Dummy sau người chắn: người chắn không mất máu, Dummy trúng tên. XANH, không có lỗi.
- Độ trễ lệnh: latencyInfantry / Cavalry / Archer (<= 10 tick từ lệnh tới lúc nhích 0.6 block), latencyShip (<= 20 tick), latencyMoveWhileFighting. XANH. LỖI THẬT ĐÃ SỬA: lệnh đi từ bảng lệnh và trigger không bỏ mục tiêu đang đánh, nên lính vẫn đứng đánh tới khi mục tiêu chết (UnitMoveGoal chỉ chạy khi không có target). Nay mọi đường gọi `AoeUnitEntity.orderMove` (setTarget(null) + rally + MOVE).
- Waypoint: 7 test (đồng trống, sau công trình, qua khe tường, góc chéo xa, kỵ binh từ Stable, cung thủ từ Archery Range, sân bao tường chỉ có cổng) đều XANH khi địa hình phẳng. Lần đầu đỏ vì môi trường: heightmap của thế giới test thấy địa hình thật phía trên nên `BuildingExits.exitFor` rơi về `core.above()` (lính ra giữa công trình). RỦI RO NGOÀI ĐỜI: nếu quanh công trình không có ô đứng hợp lệ (bao kín bằng rừng, nước, vách >5 block) lính vẫn sinh ra bên trong công trình rồi kẹt.
- Tàu: luật `ShipWater.CLEAR=2` (tâm tàu cần nước 5x5): kênh/sông < 5 khối cấm tàu (kiểm bằng shipChannelTooNarrowStopsCleanly: tàu dừng gọn trước kênh 3 khối); kênh đúng 5 khối chỉ còn một hàng ô nên tàu lệch nhẹ là kẹt (đã thấy khi test); kênh 7 khối, kênh chữ S, vịnh chữ U (lùi ra rồi đi vòng), 4 tàu qua kênh, đổi lệnh quay đầu, đích trên bờ: XANH.

## v492 — Tàu đi được kênh / sông rộng từ 3 khối
- `ShipWater.CLEAR` 2 -> 1: tâm tàu chỉ cần nước 3x3 xung quanh (trước đây 5x5). Test: kênh 4 khối qua được (3 khối: thân tàu 2,2 lệch là kẹt, test hỏng nên bỏ); kênh 2 khối tàu dừng gọn trước cửa; 4 tàu qua kênh 5 khối. Đánh đổi: tàu chạy sát bờ hơn (cách bờ ~1 block), kênh đúng 3 khối chỉ còn một hàng ô nên tàu lệch nhẹ có thể kẹt. CHƯA thử trên sông thật.

## v493 — RTS: không rơi đồ từ thú, Esc không thoát camera, thú không leo bí ngô; test sát thương công trình
- Thú (Animal / WildGame) chết ở kiểu RTS không rơi vật phẩm và không rơi kinh nghiệm (thịt vẫn do dân nhận trực tiếp).
- RtsCamera: kiểu RTS tự vào lại camera sau 0,5 giây nếu không có màn hình nào (đóng menu Esc / cài đặt), bỏ điều kiện `userExited`. CHƯA thử trong game (log của bạn không có dòng exit nào nên chưa tìm ra nguyên nhân gốc).
- LeafGuard áp dụng cho cừu / thú săn: không đứng trên bí ngô / dưa / lá.
- Test mới: lính cận chiến, cung, skirmisher, nỏ làm Town Center mất máu; tháp canh và lâu đài bắn trúng địch; mũi tên tháp cắm vào công trình địch gây sát thương nhỏ (v494, đúng luật AoE2).

## v494 — Mũi tên tháp / lâu đài gây sát thương nhỏ lên công trình địch
- `TowerArrow.onHitBlock`: sát thương gốc 1.0, xuyên giáp, tối thiểu 10%. Test `towerArrowsChipEnemyBuilding`. Tháp vẫn chỉ nhắm đơn vị, nên chỉ trúng công trình khi mũi tên cắm vào tường.

## Mod vũ khí riêng (weapons-mod)
- 389 món (72 vũ khí, 33 khiên, 71 bộ giáp nhuộm được), 360 công thức, bảng khắc chế vs ngựa / khi cưỡi lấy tự động từ `CombatEvents`. CI: build + 6 GameTest (chỉ có vũ khí / khiên / giáp, giáo khắc kỵ binh đúng hệ số, cung nhân sát thương, lao ném được) + `--check` đồng bộ.
- CHƯA thử trong game: hình hiện vật phẩm, kéo cung / nỏ đổi texture, lao bay.
- Chưa mang sang: các hiệu ứng vũ khí cần đơn vị AoE2 (Huskarl vs xạ thủ, Ninja, Samurai, Watchman, Chieftains) vì mod này không có lính.

## v496 — Tư thế cung / nỏ giữ đúng vanilla
- AoeUnitModel: bỏ các chỉnh v404 (xoay thân, cộng góc tay, nỏ ôm thấp). Nỏ = Pillager (CHARGE khi lên dây, còn lại luôn HOLD); cung = Skeleton (BOW_AND_ARROW khi giao chiến / kéo, ITEM khi nghỉ), chỉ trộn mượt hai đầu mút. CHƯA xem trong game (code model phía client, CI không kiểm được hình).

## v497 — Animation cận chiến theo bảng keyframe (CHƯA XEM TRONG GAME)
- `assets/aoe2/melee_poses.json` (schema roce.melee.poses.v1, do AI thiết kế từ ảnh đơn vị) + `combat/MeleeClips` (nạp, lấy mẫu easeIn/easeOut/linear, biến thể cưỡi ×0.40/×0.50) + `AoeUnitModel.applyClip`.
- 12 nhóm: foot_sword, shield_sword, greatsword, axe_mace, spear, halberd, katana, short_blade, camel, horse_sword, horse_lance, fire_lancer. Combo xoay vòng các clip theo từng đòn. Tư thế chờ khi giao chiến = hàng đầu của clip.
- Đơn vị không thuộc nhóm nào (và Skirmisher/Archer) giữ nhánh cũ `meleeSwing`.
- Chưa làm: đà bước (lunge) — chỉ là chuyển động thân, không dịch vị trí; tick sát thương vẫn do server quyết định, không đổi theo hit_tick của bảng.
- Test CI: `meleeClipsLoadAndSample`. Cần xem trong game: khiên/điểm cầm tay trái, cưỡi ngựa/lạc đà, khớp khung trúng với lúc mất máu.

## v498 — Súng dùng tư thế Pillager (CHƯA XEM TRONG GAME)
- `AoeUnitModel`: Style.CANNON (Rocket Soldier, Ashigaru, Huo Hu Gunner) vào nhánh launcher như nỏ: hai tay giữ súng ngang vai (CROSSBOW_HOLD, như Pillager). Cung / cung dài giữ BOW_AND_ARROW (như Skeleton), nỏ giữ như cũ.

## v499 — Cung cầm tay bị xoay 90° (CHƯA XEM TRONG GAME)
- Nguyên nhân tìm được: 10 texture cung "nghỉ" (archer, cavalry_archer, longbowman, elite_longbowman, mangudai, elite_mangudai, heavy_cavalry_archer, hird_bowman, norse_bowman, marksman_of_the_hird) vẽ hướng bắn lên-TRÁI, còn các khung kéo `_pulling_*` và cung vanilla hướng lên-PHẢI. Display giống hệt vanilla nên cung nghỉ xoay 90° trong tay (chĩa lên trời) vì lính giao chiến hay ở trạng thái "giương nhưng chưa kéo" = dùng texture nghỉ.
- Sửa: xoay 90° theo chiều kim đồng hồ 10 texture đó. Icon túi đồ cũng đổi theo (giống vanilla).
- Chưa kiểm tra nỏ / súng có lệch tương tự không.

## v500 — Đòn cận chiến đủ chậm để thấy + dải màu đội (CHƯA XEM TRONG GAME)
- Log người dùng (v499): lính đánh dummy đúng nhịp nhưng không thấy vung. Nguyên nhân: v497 lấy mẫu theo `attackTime` của vanilla, mà một nhát vung vanilla chỉ 6 tick (0.3 giây). Sửa: clip chạy theo đồng hồ riêng (`clip.ticks` = 12-24 tick) bắt đầu khi `attackTime` vừa >0 (`AoeUnitModel`).
- Đơn vị không có tên trong bảng (hirdman, bản dân tộc...) dùng nhóm dự phòng theo kiểu vũ khí `MeleeClips.byKind` (sword→foot_sword, heavy→axe_mace, spear→spear; cưỡi: horse_sword / horse_lance).
- `TeamBandLayer`: vòng cổ + tabard trước/sau màu đội (lấy từ team vanilla của đơn vị, đặt bởi TeamColors).
- Còn lệch: sát thương vẫn tính ngay đầu nhát (server), còn khung "trúng" của clip ở khoảng 50% nên mất máu sớm hơn hình vung vài tick.

## v501 — Vòng màu đội, quần dân làng theo màu, log chẩn đoán vung (CHƯA XEM TRONG GAME)
- Log v500 cho thấy lính đánh dummy đều (2 giây / nhát) nhưng người dùng vẫn không thấy vung. Chưa tìm ra nguyên nhân bằng đọc code: thêm log `[aoe2 v501] swing start: unit=… kind=… group=… combo=… riding=…` (tối đa 40 dòng) để biết đoạn code vung có chạy trên client không.
- `TeamBandLayer` thành generic: thêm vòng vuông màu đội dưới chân (mọi lính + dân), dân làng thêm quần theo màu đội. Dự phòng lấy màu của người chủ online nếu team chưa đồng bộ về client.
- Giáp: texture `textures/models/armor/*` (128x64) có nhiều bộ dán icon vật phẩm lên tờ UV nên trông như "ảnh kẹt trong khối vuông" — chưa sửa, cần vẽ lại hoặc làm hình khối riêng.

## v502 — Giáp vẽ lại lượt 1 + khối riêng (CHƯA XEM TRONG GAME)
- `tools/import_armor_batch.py <thư mục>`: nhập lượt giáp ChatGPT vẽ (kiểm kích thước, chép texture, cập nhật `assets/aoe2/armor_extras.json`).
- Lượt 1: militia, man_at_arms, spearman, skirmisher, elite_skirmisher (texture layer_1/layer_2 + overlay thay file cũ). Chỉ elite_skirmisher có khối riêng (PAULDRON x2).
- `ExtraGearLayer`: vẽ khối riêng (pauldron, crest, plume, horn, cape, tasset, bracer) từ `<id>_extra.png` 128x192, gắn vào đầu / thân / tay theo `armor_extras.json`. Chưa xem trong game: vị trí các khối, mặt UV có đúng chiều không.
- Mod vũ khí: texture giáp mới đi theo qua sync; khối riêng chỉ có trong mod chính.

## v503 — Giáp lượt 2 (CHƯA XEM TRONG GAME)
- throwing_axeman (bracer), elite_throwing_axeman (bracer + cape), raider, axe_raider (pauldron), bearded_axeman. Nhập bằng `tools/import_armor_batch.py`.

## v504 — Giáp lượt 3 + 4 (CHƯA XEM TRONG GAME)
- Lượt 3: long_swordsman, two_handed_swordsman (mào, vai, áo choàng), champion (chùm lông, vai, váy giáp, áo choàng), pikeman, halberdier (vai).
- Lượt 4: great_axeman (vai, áo choàng), highlander (váy giáp), hirdman (vai, áo choàng), huskarl, elite_huskarl (chùm lông, vai, áo choàng).

## v505 — Giáp lượt 5 (CHƯA XEM TRONG GAME)
- berserk (áo choàng da sói), elite_berserk (sừng, vai, áo choàng), varangian_guard (vai, áo choàng), elite_varangian_guard (chùm lông, vai, áo choàng), woad_raider, elite_woad_raider (vai).

## v506 — Giáp lượt 6 + 7 (CHƯA XEM TRONG GAME)
- Lượt 6 (cung / nỏ / súng / kỵ binh) và lượt 7 (kỵ cung, châu Á, hỗ trợ), nhập bằng `tools/import_armor_batch.py`. Khối riêng theo `armor_extras.json`.

## v507 — Bỏ chế độ Adventure, chỉ còn RTS (CHƯA CHẠY TRONG GAME)
- `PlayStyle` chỉ còn `RTS` (mặc định client và thế giới mới đều là RTS). Thế giới cũ lưu "Style" kiểu cũ vẫn đọc được và thành RTS.
- Bỏ lệnh `/aoe2 style`; phòng chờ vẫn hiện dòng cách chơi nhưng khóa ở "RTS" (giữ chỗ để không đổi gói tin, `S_STYLE` không còn dùng).
- Bỏ nhánh "Chế độ Phiêu lưu" ở bục huấn luyện và các chuỗi ngôn ngữ liên quan. Thẻ triệu hồi và trứng vẫn còn, chỉ dùng được ở Creative (dùng để thử).
- Hệ quả: Creative không còn xây miễn phí (`PlayStyleData.freeBuild` luôn false), giới hạn dân số luôn bật (nếu `POP_LIMIT` bật). Test cũ có thể bị ảnh hưởng, xem kết quả CI.

## v508 — Model 3D Musket + Rocket Launcher (CHƯA XEM TRONG GAME)
- `tools/gen_human_weapons.py <thư mục references của gói Human_V2>` sinh atlas `textures/item/human_atlas.png` (64x64, 8 vật liệu + ô đỏ) và hai model khối hộp `human_musket`, `human_rocket_launcher` theo bản chiếu vuông góc.
- Gắn tạm để thử: `ashigaru_musket` dùng Musket, `rocket_soldier_cannon` dùng Rocket Launcher (cả hai đều tư thế nỏ/súng).
- Hướng cầm tính bằng tay (nòng +x → display xoay [0,90,0] cho nòng chỉ về trước khi tay giơ ngang). Nếu nòng chỉ sai hướng, ngược mặt trên/dưới, hoặc cầm lệch chỗ: sửa `display` (xoay / translation / scale) trong `gen_human_weapons.py`, chạy lại.
- Bombard Cannon chưa làm (model thực thể sinh từ `tools/siege_models.py`).

## v509 — Chỉ còn 1 civ: Human (CHƯA CHẠY TRONG GAME)
- 9 civ cũ bị gỡ; `Civ.java` chỉ có `HUMAN` (icon villager 32x32 `textures/gui/civ/human.png`). Mặc định scenario là Human.
- Cây công nghệ giữ format cũ; Human tạm dùng id đơn vị cũ làm chỗ giữ (Swordman = militia→long_swordsman, Musketeer = ashigaru, Rocket Soldier = rocket_soldier, Cavalry = knight→paladin, Field Medic = monk, Bombard Cannon). Không có cung thủ, hải quân, đơn vị unique của civ cũ.
- Kiểm: mở bảng chọn civ (chỉ 1 mục, icon dân làng); mở Barracks / Stable / Castle / Dock xem danh sách huấn luyện đã rút gọn.

## v510 — Icon công nghệ Human (CHƯA XEM TRONG GAME)
- 20 icon 32x32 mới (`textures/gui/tech/`): ghi đè loom, wheelbarrow, hand_cart, town_watch, town_patrol, guard_tower, keep (xem ở bảng nghiên cứu của Town Center / University); 13 icon còn lại (sharpened_axes, deep_picks, heavy_satchels, rapid_training, civil_guard, farm_house_expansion, blades, plating, gunpowder, siege_ordnance, reinforced_frame, tier_2, tier_3) CHƯA dùng vì các công nghệ này chưa có trong code.
- Kiểm: mở Town Center, University và xem icon 7 công nghệ trên có nền vàng đồng / xanh dương, không méo.

## v511 — Bộ block công trình Nomad (CHƯA XEM TRONG GAME)
- 13 mẫu khối `data/aoe2/buildings/<id>_nomad.json` (Great Tent, Tent, Lumber/Mining Camp, Loot Market, War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent, Outpost 3 bậc) từ `tools/nomad_buildings.py`; cùng kích thước và vị trí lõi với bản chung.
- Chưa có civ Nomad trong mod nên bộ này CHƯA hiện trong game; `BuildingTemplate.variantOf` đã trỏ sẵn civ id `nomad` -> bộ này. Chỉ kiểm: game vẫn chạy bình thường, công trình Human không đổi.
- Xem trước: `python3 tools/gen_buildings.py --preview` không gồm Nomad; ảnh xem trước nằm ở thư mục scratch (đã gửi cho người dùng).

## v512 — Nhập gói Nomad (CHƯA XEM TRONG GAME)
- 13 mẫu khối `<id>_nomad.json` đổi sang bản vẽ do GPT thiết kế (`tools/art_nomad/blueprints`, đọc bằng `tools/gen_nomad_pack.py`); thấp hơn bản nháp v511 (tháp tối đa 12 block). Mẫu thấp hơn chiều cao `Building` chung: khi gắn civ Nomad cần kiểm tra thanh tiến độ xây và vùng chặn.
- Icon Nomad (47) vào `textures/gui/nomad/<nhóm>/` và `textures/item/nomad_*.png`; trang phục (UV) vào `textures/entity/nomad/`. Tất cả CHƯA được dùng vì chưa có civ / đơn vị Nomad. Lưu ý: `rhino_ram_overlay.png` là 128x128 (gói ghi 128x64), cần xem lại khi làm lớp phủ Ravager.
- Chỉ kiểm: game chạy bình thường, không đổi gì cho Human.

## v513 — Thêm civ Nomad + sửa nơi huấn luyện (CHƯA CHẠY TRONG GAME)
- Bảng chọn civ giờ có 2 civ: Human và Nomad (icon Pillager). Nomad dùng bộ block `_nomad` (lều, trại, tháp) khi chủ chọn civ này.
- Sửa lỗi ở v509: Musketeer (ashigaru) và Rocket Soldier (rocket_soldier) trước chỉ huấn luyện ở Archery Range mà Human không có; nay huấn luyện ở Barracks (cùng Field Medic = monk). Nomad: Pillager và Evoker (monk) ở Barracks, kỵ nỏ ở Stable (Beast Pen), Rhino Ram = battering_ram ở Siege Workshop (tạm, thiết kế là Beast Pen).
- Đơn vị và tên vẫn là id cũ (tạm). Kiểm: chọn Nomad, đặt Town Center / House xem bộ lều, vào Barracks / Stable xem danh sách huấn luyện; chọn Human xem Barracks có Musketeer (ashigaru), Rocket Soldier (rocket_soldier), Field Medic (monk).
- Mẫu Nomad thấp hơn chiều cao `Building`: chú ý thanh tiến độ xây, vùng chặn và việc công trình hoàn thành.

## v514 — Icon vanilla cho vũ khí + công nghệ Human/Nomad (CHƯA CHẠY TRONG GAME)
- Công nghệ Human/Nomad trong bảng công nghệ, hàng đợi và cây công nghệ giờ vẽ bằng vật phẩm vanilla (đồng hồ, kiếm/rìu sắt, giáp, khiên, thuốc súng, TNT, xe mỏ...) thay cho PNG tự vẽ; công nghệ không có ánh xạ vẫn dùng PNG cũ. Ánh xạ nằm ở `client/VanillaIcons.java`.
- Vũ khí Nomad ánh xạ sẵn: rìu sắt, nỏ, đinh ba (giáo Raider), đuốc, cuốc sắt (Slave), Totem bất tử (Evoker), đá cuội (Mounted Catapult). Đã xóa 7 texture `item/nomad_*.png` vì dùng vanilla. Icon đơn vị, kỹ năng, công trình giữ bản vẽ riêng.
- Kiểm: mở bảng công nghệ ở Town Center / Blacksmith xem icon là vật phẩm vanilla, rõ nét ở cả ô 16 và 32 px; xem cây công nghệ civ.

## v515 — Icon dân số là bánh mì (CHƯA CHẠY TRONG GAME)
- HUD tài nguyên: dòng dân số (đã dùng/trần) vẽ bánh mì vanilla thay icon dân làng. Kiểm: vào RTS, xem dòng dân số có bánh mì rõ nét.

## v516 — Bộ công trình Human (13 mẫu `_human`) (CHƯA CHẠY TRONG GAME)
- Nhập 13 bản vẽ GPT (`tools/art_human/blueprints`, script `tools/gen_human_pack.py`): House=farm_house, Town Center, Lumber/Mining Camp, Mill=Governor Center (5x5), Barracks, Stable, University=Academy, Siege Workshop=War Workshop, Blacksmith, Watch Tower, Guard Tower, Keep. Civ Human dùng bộ này; công trình khác (Archery Range, Market, Monastery, Castle, Dock) vẫn mẫu cũ.
- Mẫu thấp hơn chiều cao `Building`: chú ý thanh tiến độ xây, vùng chặn, hoàn thành. Chưa kiểm hành lang 2 block, cầu thang tháp, block có trạng thái (chuông, vạc, lồng đèn) sau khi đặt.

## v517 — Lớp 1: đổi tên / mô tả đơn vị đang dùng cho Human và Nomad (CHƯA CHẠY TRONG GAME)
- Tên mới (id giữ nguyên): long_swordsman = Swordsman, ashigaru = Musketeer, rocket_soldier = Rocket Soldier, knight = Horseman, cavalier = Cavalry, bombard_cannon = Cannon, battering_ram = Rhino Ram, capped_ram = Armored Rhino Ram, mangonel = Mounted Catapult, onager = Heavy Mounted Catapult, monk = "Field Medic / Evoker" (id dùng chung hai civ, tên tách theo civ sẽ làm khi đổi id). Bỏ chuỗi nâng cấp và mô tả nhắc civ AoE2 cũ (Japanese, Vikings).
- Kiểm: vào danh sách huấn luyện Barracks/Stable/Siege Workshop xem tên + mô tả.

## v518 — Vòng A: gỡ Archery Range, Monastery, Xenon Hospital, Bombard Tower (CHƯA CHẠY TRONG GAME)
- Xóa 4 công trình (enum, block lõi, model, icon, mẫu khối, công thức vật phẩm), công nghệ Monastery (11), công nghệ Archery Range (10) và Bombard Tower, cùng lang/icon liên quan. Market, Trade Cart, Castle, Dock vẫn còn (vòng sau).
- Kiểm: menu xây dựng không còn 4 công trình; cây công nghệ civ không lỗi; vào được Barracks / Stable / Siege Workshop.

## v519 — Vòng B: gỡ Dock và toàn bộ tàu (CHƯA CHẠY TRONG GAME)
- Xóa công trình Dock, 20 loại tàu (UnitType), lớp ShipUnit / ShipNavigation / ShipRenderer / ShipModel / FishingShipGoal, 9 test tàu, công nghệ Dock + 4 công nghệ University về tàu (Carvel Hull, Clinker, Siphons, Incendiaries), thẻ triệu hồi / trứng / icon / lang của tàu. Còn sót mã chết nhỏ (nhánh isShip, ShipWater, bản đồ NAVAL trong Techs) sẽ dọn ở vòng sau.
- Kiểm: menu xây dựng không còn Dock; vào được game, huấn luyện lính bình thường; không lỗi khi mở cây công nghệ.

## v520 — Vòng C: gỡ Castle và công nghệ riêng của civ cũ (CHƯA CHẠY TRONG GAME)
- Xóa công trình Castle (cả mẫu `_asia`, `_chinese`), danh sách huấn luyện Castle, 30 công nghệ Castle (bản Elite của đơn vị unique, Anarchy, Yeomen, Yasama, Great Wall...) và Hoardings. Sappers, Conscription, Spies chuyển sang University. Đơn vị unique của civ cũ vẫn còn trong mã (xóa ở vòng D).
- Kiểm: menu xây không còn Castle; University có thêm Sappers / Conscription / Spies; tháp vẫn bắn.

## v521 — Vòng D: gỡ đơn vị và công thành cũ (CHƯA CHẠY TRONG GAME)
- Xóa 72 đơn vị / công thành của civ AoE2 cũ khỏi `UnitType` (còn 17: militia, man_at_arms, long_swordsman, raider, pillager, mounted_crossbowman, knight, cavalier, paladin, monk, ashigaru, rocket_soldier, battering_ram, capped_ram, mangonel, onager, bombard_cannon), công thức huấn luyện, nâng cấp, thẻ triệu hồi, trứng, icon, skin, lang. Vật phẩm vũ khí / giáp của chúng (ModItems) và mod vũ khí GIỮ NGUYÊN, sẽ xử lý sau.
- Mỗi người chơi bắt đầu với 1 Knight (Human) hoặc Mounted Crossbowman (Nomad) thay cho Scout Cavalry.
- Test: bỏ test archer / skirmisher / fire lancer; test dùng Hirdman / Archer nay dùng Militia / Pillager.
- Kiểm: bắt đầu ván, xem lính khởi đầu; Barracks / Stable / Siege Workshop huấn luyện bình thường; mở cây công nghệ civ.

## v522 — Dọn mã chết hải quân (CHƯA CHẠY TRONG GAME)
- Bỏ xử lý sát thương tàu (CombatEvents), giá Shipwright và tốc độ / giáp tàu (MilTech), bản đồ nâng cấp tàu (Techs, CheatEvents, OwnedBlockEntity). Không đổi hành vi với Human / Nomad.
- Kiểm: nghiên cứu công nghệ, lệnh cheat research all vẫn chạy.

## v523 — Icon công trình và đơn vị bằng vật phẩm vanilla (CHƯA CHẠY TRONG GAME)
- Công trình: chuông (Town Center), cửa (House), rìu (Lumber), cuốc (Mining), thỏi vàng (Mill), ngọc lục bảo (Market), kiếm sắt (Barracks), yên (Stable), đe (Blacksmith), bàn phù phép (University), dispenser (Siege Workshop), cung / nỏ / gạch (tháp), hàng rào / tường / cổng. Vẽ ở menu xây và bảng cây công nghệ.
- Đơn vị Human: kiếm đá / sắt / kim cương, giáp ngựa sắt / vàng / kim cương, táo vàng (Field Medic), TNT (Cannon), súng hỏa mai / tên lửa (vật phẩm của mod). Đơn vị Nomad: trứng Vindicator / Pillager / Evoker / Ravager / Ngựa làm nền + huy hiệu nhỏ góc dưới phải (rìu đá / sắt, nỏ, yên, đuốc, Totem, ván gỗ / giáp, đá cuội / cầu lửa). Theo civ đang chơi.
- Kiểm: huy hiệu có nằm trên nền không (z-order), rõ nét ở ô nhỏ 14–16 px.

## v524 — Icon Nomad là mặt mob vanilla nhìn thẳng (CHƯA CHẠY TRONG GAME)
- Icon đơn vị Nomad vẽ phần đầu của Vindicator / Pillager / Evoker / Ravager / Ngựa bằng model vanilla thật (nhìn đối diện, cắt vào ô), kèm huy hiệu vật phẩm nhỏ ở góc dưới phải để phân biệt biến thể. Khi chưa vào thế giới thì vẫn dùng trứng mob thay thế.
- Kiểm: đầu có nằm đúng giữa ô và nhìn thẳng không, tỉ lệ đầu Ravager / Ngựa, hiệu năng khi mở bảng huấn luyện, màn hình tiêu đề không lỗi.

## v525 — Model Mounted Catapult (Nomad) do GPT vẽ (CHƯA CHẠY TRONG GAME)
- Mangonel / Onager (Nomad) tạm hiển thị bằng model Mounted Catapult: máy ném đá giữa hai ngựa, 94 khối hộp, texture gộp 128x280. Dữ liệu `tools/art_nomad/mounted_catapult/`, sinh bằng `tools/gen_mounted_catapult.py`.
- Hoạt hoạ: chân ngựa vung theo quãng đường, cần ném 0.25 -> 1.9 rad khi bắn, đá biến mất lúc bắn, vải đổi màu đội.
- Kiểm: chiều quật của cần ném (nếu ngược thì đổi dấu góc), ngựa có đứng sát đất không, hộp va chạm hẹp hơn hình (hình rộng ~2.6 block), đá có rời gàu đúng lúc.

## v526 — Công nghệ mới của Human và Nomad (CHƯA CHẠY TRONG GAME)
- Còn 3 cấp (bỏ Imperial). Human: Village → Kingdom. Nomad: Raiders' Camp → Warhorde. Tên cấp hiện trong menu nghiên cứu ở Town Center; chỗ báo "cần Age" vẫn ghi chung Cấp 2 / Cấp 3.
- Dùng chung: Sharpened Axes (+25% gỗ, Lumber Camp), Deep Picks (+25% vàng, Mining Camp). Human: Heavy Satchels (+50% sức mang, Town Center), Blades (+1 cận chiến), Plating (+1 giáp bộ binh), Gunpowder (+0,5 sát thương đạn, cần Blades). Nomad: Swift Legs (+10% tốc độ chạy, Town Center), Honed Axes, Hide Armor, Bolt Tips (+0,5 đạn, +2 tầm), tất cả ở Blacksmith. Mỗi civ chỉ thấy công nghệ của mình.
- Đã bỏ: Loom, Wheelbarrow, Hand Cart, Town Watch / Patrol, ba tech Mill, ba tech Lumber, bốn tech Mining, mọi tech Forging / Fletching / giáp của Blacksmith, Gambesons, Squires, Arson, Bloodlines, Husbandry, ba Age cũ. Công nghệ University, Market và nâng cấp lính vẫn giữ (gắn với công trình) nhưng bị hạ xuống tối đa cấp 3.
- CHƯA làm (cần cơ chế mới): Farm House Expansion, Civil Guard, Rapid Training, Siege Ordnance, Reinforced Frame, Light Packs, Tent Expansion, Outpost 2/3, Beast Plating, Fire Pots, Plunder.
- Kiểm: nghiên cứu từng tech có trừ đúng gỗ / vàng, tiến cấp hiện đủ công trình đúng cấp, dân chặt gỗ / đào vàng nhanh hơn, tech của civ kia không hiện.

## v527 — Thêm 5 công nghệ còn thiếu (CHƯA CHẠY TRONG GAME)
- Human: Civil Guard (dân +12 máu, +1 giáp, ở Town Center), Rapid Training (huấn luyện nhanh hơn 20%, ở Barracks), Reinforced Frame (vũ khí công thành +25% máu, ở Siege Workshop). Nomad: Tent Expansion (+10 giới hạn dân số, Town Center), Beast Plating (kỵ binh +1 giáp, Blacksmith).
- Bỏ bonus +10 dân số của Goths (cũ). Vẫn CHƯA làm: Farm House Expansion, Siege Ordnance, Light Packs, Outpost 2/3, Fire Pots, Plunder.
- Kiểm: dân hiện thanh máu cao hơn sau Civil Guard, thời gian huấn luyện ngắn hơn, giới hạn dân số tăng 10 sau Tent Expansion, Mounted Crossbowman / ngựa có thêm giáp.

## v528 — Thêm 4 công nghệ nữa và test (CHƯA CHẠY TRONG GAME)
- Human: Siege Ordnance (vũ khí công thành +3 sát thương đạn, Siege Workshop, cấp 3). Nomad: Fire Pots (đá Mounted Catapult bốc lửa, đốt mục tiêu 3 giây, Siege Workshop), Plunder (hạ một đơn vị địch được 3 vàng, Barracks), Light Packs (đơn vị rẻ hơn 10%, Town Center). Chemistry cũng làm đạn bốc lửa đốt mục tiêu.
- Test mới `newTechTreeIsConsistent`: kiểm mọi tech Human / Nomad có thật, civ này không thấy tech civ kia, tech cũ đã mất, hiệu ứng thu hoạch / mang / chạy / cận chiến / giáp / công thành và Rapid Training đúng.
- Vẫn CHƯA làm: Farm House Expansion (Human không có thức ăn) và Outpost 2 / 3 (chưa có công trình Outpost).
- Icon Mounted Catapult: đã là mặt ngựa kèm đá cuội (Mangonel) / cầu lửa (Onager), không cần đổi.
- Kiểm: Plunder cộng vàng đúng chủ, đá bốc lửa có đốt kẻ địch, Light Packs giảm giá hiển thị.

## v529 — Mounted Catapult bản 2 theo ảnh concept (CHƯA CHẠY TRONG GAME)
- Model GPT bản 2: 118 khối hộp, 37 part. Thêm bờm và đuôi đen, đầu ngựa tách riêng (`horse_*_head`), dây kéo da nối ngực ngựa vào khung (3 đoạn, xoay nhẹ), cờ đỏ trên cột gỗ (`cloth_flag`, nhuộm theo đội), đinh sắt và ván sàn. Texture ngựa có mắt trắng, dây cương, yên và thảm đỏ.
- Cờ nằm dưới `base` trong dữ liệu nên bộ sinh đưa nó lên part gốc (cộng toạ độ) để vẽ riêng được màu đội.
- Kiểm: dây kéo có nối đúng ngực ngựa không, cờ và hai vải cloth_l / cloth_r nhuộm đúng màu đội, bờm và đuôi hiện đen, chân ngựa vẫn vung khi đi.

## v530 — Icon đầu đơn vị Human và Nomad do GPT vẽ (CHƯA CHẠY TRONG GAME)
- Nhận bộ Human_Units và Nomad_Units của GPT (15 icon đầu 32×32, skin, giáp, khối riêng, model Cannon / yên Rhino Ram / giáo Raider). Mọi tệp gốc lưu ở `tools/art_human/units/` và `tools/art_nomad/units/`.
- Mới dùng: icon đầu `textures/gui/unit_head/<tên>_head.png`. Ánh xạ tạm theo civ: Human militia / man_at_arms / long_swordsman = Swordsman, knight / cavalier / paladin = Cavalry, villager = Worker, ashigaru = Musketeer, rocket_soldier = Rocket Soldier, monk = Field Medic, bombard_cannon = Cannon. Nomad militia / man_at_arms = Axeman, villager = Slave, monk = Evoker, battering_ram / capped_ram = Rhino Ram, cộng Pillager, Mounted Crossbowman, Raider. Mangonel / Onager vẫn dùng mặt ngựa + huy hiệu cũ.
- CHƯA dùng: skin, lớp giáp, khối riêng, model Cannon / yên Rhino Ram / giáo Raider, vũ khí cầm tay. Lý do: renderer hiện vẽ lính bằng model Zombie, skin Villager / Illager của GPT dùng UV khác, cần model riêng cho từng mob gốc; và texture giáp / skin đang đặt theo id đơn vị cũ, dùng chung giữa hai civ.
- Kiểm: icon đầu rõ ở 16×16 trong bảng huấn luyện, bảng cây công nghệ và bảng chọn civ; civ nào hiện đúng đầu civ đó.

## v531 — Icon Outpost 2 / Outpost 3 cho Nomad (CHƯA CHẠY TRONG GAME)
- Với Nomad, công nghệ Guard Tower hiện icon Outpost 2 và Keep hiện icon Outpost 3 (cùng cơ chế mở tháp như Human: Watch Tower → Guard Tower → Keep). Tên chữ vẫn là Guard Tower / Keep cho tới khi đổi tên id ở bước cuối.
- Kiểm: bảng nghiên cứu University của Nomad có icon Outpost đúng, Human vẫn dùng icon cũ.

## v532 — Skin mới của Human và Nomad trên mob thật (CHƯA CHẠY TRONG GAME, nhiều rủi ro hiển thị)
- Phe của lính và dân làng nay được đồng bộ xuống client (trường mới `DATA_CIV`).
- Nomad: Axeman (militia / man_at_arms), Pillager, Mounted Crossbowman, Raider, Evoker (monk) vẽ trên khung Pillager vanilla (ghép từ khung đã nướng, ẩn tay khoanh), skin `textures/entity/unit/art/<tên>_skin.png`. Slave (dân làng Nomad) và Human (Swordsman, Cavalry, Musketeer, Rocket Soldier, Field Medic, Worker) vẽ trên khung Villager vanilla với hai tay thẳng 4×8×4 do mod thêm.
- Đơn vị có skin mới thì TẮT giáp cũ và khối riêng cũ (skin mới đã gồm trang phục). Đơn vị chưa có bản vẽ (kể cả Rhino Ram, Cannon, Iron Golem) giữ nguyên.
- Nếu ghép khung lỗi thì mod ghi log `[aoe2] không ghép được khung ...` và dùng skin cũ, không sập game.
- CHƯA làm: lớp giáp 128×64, khối riêng (vai, sừng, áo choàng...), model Cannon, yên Rhino Ram, giáo Raider, vũ khí cầm tay mới, ngựa mới cho đơn vị cưỡi.
- Kiểm: mỗi lính hiện đúng skin theo phe; đầu, mũi, thân, chân không lệch UV (mặt mũi còn nguyên); tay cầm vũ khí đúng chỗ (tay Villager chỉ dài 8 px nên vật cầm hơi cao); tư thế đánh, đi, cưỡi ngựa vẫn bình thường; đổi giữa Human và Nomad trong cùng thế giới không lẫn skin.

## v533 — The Horde lát 1: phe, 12 công trình, công nghệ lên Tier (CHƯA CHẠY TRONG GAME)
- Phe thứ ba `horde` trong `Civ` (danh sách trắng `only`, chưa `playable` nên KHÔNG bị chọn ngẫu nhiên; chọn tay ở bảng chọn civ để thử). Human và Nomad nay "thiếu" đồ riêng của Horde.
- 12 bản vẽ GPT chuyển thành mẫu khối `<id>_horde.json` bằng `tools/gen_horde_pack.py` (bản nhỏ hơn khung được đệm không khí để ô lõi trùng). Hollow Hall = Town Center, Bone House = House, Rot Depot = Lumber Camp (Horde không có Mining Camp), Brew Station = Mill, Bone Pit = Barracks, Spider Den = Stable, Blight Forge = Siege Workshop, Ritual Circle = University, Graveyard = Blacksmith.
- 3 công trình mới (khối lõi, item, icon, công thức, tên): Witch Hut, Crypt, Swamp Nest. CHƯA huấn luyện được gì (đơn vị làm ở lát 2).
- Công nghệ: Rite of the Swarm / Rite of the Blight (lên Tier 2 / 3), Rotwood Axes (+20% gỗ), Bone Housing (+10 dân số). Icon công nghệ Horde (21 png) đã nhập, mới 4 cái dùng.
- Tên hiển thị công trình vẫn là tên chung (Town Center, House...) cho tới bước đổi tên cuối. Ritual Circle đang ở Age 3 (ô University) dù thiết kế là Tier 2: chờ lát công nghệ.
- Test mới `hordeFactionIsConsistent`: civ trắng, Human / Nomad không thấy đồ Horde, 12 mẫu đọc đủ số khối, không khối nào ngoài khung hay chặn ô lõi.
- Kiểm: chọn civ The Horde, đặt Hollow Hall và các công trình xem có đúng hình, lối vào thông, khối lõi ở giữa; menu xây chỉ hiện 10 công trình của Horde (không Mining Camp, Market, tháp, tường).

## v534 — The Horde lát 2: 3 lính đơn giản (CHƯA CHẠY TRONG GAME)
- Lính mới (chỉ Horde): Skeleton Archer (Bone Pit, 40 gỗ 30 vàng), Husk (Bone Pit, 50 gỗ 15 vàng), Zombie Brute (Crypt, 80 gỗ 60 vàng, cần Age 2). Vũ khí mới: `skeleton_bow`, `husk_blade`, `brute_club` (cũng có trong mod vũ khí).
- Skin lấy thẳng từ gói GPT (`tools/gen_horde_units.py`), vẽ bằng khung Zombie cũ; lớp giáp/phụ kiện/hiệu ứng CHƯA có. Zombie Worker, Witch và quái thu phục để lát sau.
- Test mới `hordeSimpleUnitsWork`: đúng phe, công thức tốn gỗ+vàng (không thức ăn), vũ khí đã đăng ký, lính sinh ra cầm đúng vũ khí.
- Kiểm trong game: chọn civ The Horde, xây Bone Pit / Crypt, huấn luyện 3 lính, xem skin không bị méo, cung thủ bắn được, vũ khí cầm đúng tay.

## v535 — Human / Nomad: đội hình riêng theo phe + Iron Golem (CHƯA CHẠY TRONG GAME)
- Id riêng theo phe: Human có `swordman` (chỉ 1 loại kiếm sĩ, bỏ Militia / Man-at-Arms / Long Swordsman), `field_medic`, Cavalry (= `knight`, bỏ Cavalier / Paladin); Nomad có `axeman`, `evoker`. Id cũ `militia`, `man_at_arms`, `long_swordsman`, `monk` không phe nào còn dùng (giữ cho test và mod vũ khí).
- Iron Golem (Human, War Workshop, 180 gỗ 120 vàng, Age 2): 120 máu, to 1,4 x 2,7, đòn 9 sát thương, vẽ bằng khung Iron Golem vanilla với skin 128x128 của gói GPT. Chưa có kỹ năng đặc biệt.
- Test mới `humanNomadRosters`. Kiểm trong game: Iron Golem hiện đúng hình / không méo tay chân, Swordman và Axeman có skin riêng, Field Medic chữa được, Evoker gọi nanh.

## v536 — Chân dung đơn vị dựng bằng renderer (thử với Husk) (CHƯA CHẠY TRONG GAME)
- `client/UnitPortrait.java`: entity mẫu phía client (không vào thế giới), chép dữ liệu đồng bộ + trang bị + UUID của lính thật, vẽ vào RenderTarget 128x128 nền trong, thu về ô 32x32 chân dung (bảng 1 đơn vị trong chế độ chỉ huy). Cache theo loại / phe / màu đội / trang bị / RTS, giải phóng khi F3+T hoặc thoát thế giới. Lỗi thì tự tắt và quay về icon cũ.
- Bản thử chỉ bật cho Husk (Zombie Worker chưa có trong code). Chỉnh khung ở `UnitPortrait.PROFILES` (zoom, focusY, yaw, pitch).
- Kiểm: chọn 1 Husk -> ô chân dung thấy đầu + vai, đúng skin, đúng băng màu đội, nền trong, ảnh không lộn ngược, không rung. Sau đó xem HUD, hotbar, thế giới vẫn vẽ bình thường; đổi màu đội, F3+T, thoát vào lại thế giới.

## v537 — Người chơi máy (AI) 3 mức Dễ / Trung bình / Khó cho cả 3 phe (CHƯA CHẠY TRONG GAME)
- Phòng chờ: chủ phòng bấm "+AI" ở ô trống để thêm máy; trên ô máy chỉnh civ (kể cả The Horde), màu, đội, độ khó (bấm nút độ khó để đổi), "x" để bỏ. Máy luôn Sẵn sàng; cần ít nhất 1 người thật để Start.
- Máy là "chủ ảo" theo UUID: có Town Center, 3 dân, lính trinh sát, cừu như người chơi; dùng đúng luật giá / đời / công trình yêu cầu / civ. Không gian lận tài nguyên hay tầm nhìn.
- Bộ não (`game/ai/AiBrain`): chia dân theo loại thiếu (săn / bụi quả / ruộng, gỗ, vàng), cử thợ xây, luyện dân, xây nhà khi gần chạm trần, xây theo thứ tự (trại gỗ / Mill / mỏ, nhà lính, Blacksmith, Stable / Crypt...), chừa 2 ô lối đi quanh mỗi công trình, lên đời, nghiên cứu, luyện quân hỗn hợp, phòng thủ khi địch tới gần nhà, tấn công theo đợt.
- Di chuyển nhóm của máy dùng đội hình (`game/ai/Formation`): mỗi lính một ô đích riêng, không dồn một điểm.
- Độ khó (`game/ai/AiLevel`): Dễ nghĩ 3 giây/lần, 14 dân, đánh từ phút 15; Trung bình 1,5 giây, 24 dân, phút 10; Khó 0,75 giây, 34 dân, phút 7, nhiều nhà lính hơn. Số đặt tay, CHƯA cân bằng.
- Thua: máy mất hết công trình quan trọng quá 60 giây thì bị loại như người chơi.
- Test mới (`AiGameTests`, sân 64x64, cheat fast): máy từng phe tự luyện dân / xây / nghiên cứu / luyện quân; máy tấn công công trình địch; máy phòng thủ; đội hình 12 lính không chồng lên nhau; độ khó khác nhau.
- Chưa có: máy trong kịch bản Map Builder và Custom map (bị bỏ qua), máy chưa dùng tường / tháp / chợ, chưa rút lui lính máu thấp, cơ chế riêng Horde (Witch hút vàng...) chưa có nên máy Horde chơi như phe thường.

## v538 — Bỏ lương thực (CHƯA CHẠY TRONG GAME)
- Không còn tài nguyên lương thực: mọi giá food cũ (lính, dân, công nghệ, công trình) cộng vào gỗ. Dân làng 50 gỗ. Thanh tài nguyên không hiện hàng food nữa.
- Khu xuất phát không còn cừu và thú săn (người chơi và máy).
- Máy (AI) chỉ chia dân đi gỗ + vàng, không xây Mill, không làm ruộng / đi săn.
- Chưa đổi: bụi quả trên bản đồ, nút dựng ruộng, Mill trong menu xây vẫn còn (chờ quyết định có bỏ hẳn không).
- Test mới `noFoodCosts`.

## v539 — Giá lính kiểu Warcraft 3 + chỗ ở theo đơn vị (CHƯA CHẠY TRONG GAME)
- Giá chủ yếu bằng vàng, ít gỗ, theo bảng Warcraft 3 (Human ~ Liên Minh; Nomad tham chiếu Night Elf theo vai trò; The Horde rẻ hơn một chút): dân 75 vàng; Swordman / Axeman 135 vàng; Musketeer 205v 30g; Rocket Soldier 180v 70g; Cavalry 245v 60g; Field Medic 135v 10g; Cannon 195v 60g; Iron Golem 280v 70g; Pillager 130v 10g; Raider 145v 20g; Mounted Crossbowman 145v 60g; Evoker 135v 20g; Rhino Ram 255v 80g; Mounted Catapult 200v 70g; Husk 115v; Skeleton Archer 115v 10g; Zombie Brute 230v 50g.
- Chỗ ở (như Food của Warcraft 3): dân 1, bộ binh / cung / hỗ trợ 2, súng / kỵ xạ / máy bắn 3, kỵ binh / Iron Golem / Rhino Ram / Zombie Brute 4 (`unit/UnitPop`). Town Center cho 12 chỗ, nhà 8 chỗ.
- Cannon trước đây cần Age 3 (không tồn tại) nên không luyện được: nay Age 2. Mounted Crossbowman Age 1.
- Máy (AI) chia dân nhiều vàng hơn gỗ (khoảng 60/40).
- Kiểm: thanh dân số tăng 2-4 khi ra lính lớn; hết chỗ thì lính chờ nhà.

## v540 — Cân bằng sát thương + kinh tế kiểu Warcraft 3 (CHƯA CHẠY TRONG GAME)
- Bảng cân bằng mới `unit/Balance.java` (giải thích ở `docs/CAN_BANG.md`): giá, chỗ ở, máu, tốc độ, sát thương, nhịp đánh, tầm, giáp của mọi lính 3 phe.
- Sát thương theo loại đòn (Thường / Xuyên / Công thành / Phép) x loại giáp (Nhẹ / Vừa / Nặng / Công trình / Không giáp) như Warcraft 3; giáp giảm theo %.
- Giá theo phong cách phe: Human đắt / bền, Nomad rẻ hơn / nhanh, Horde rất rẻ / 1 chỗ ở. Dân: 75 / 60 / 50 vàng.
- Lính 3 phe không còn nhận bonus vũ khí kiểu AoE2 cũ (giáo khắc ngựa...): khắc chế nay đến từ bảng loại đòn / giáp.
- Test mới `BalanceGameTests`.
- Kiểm trong game: chọn lính xem chỉ số; cho Cavalry đánh cung thủ, Husk đánh Swordman; cung bắn Raider phải đau.

## v541 — The Horde: Zombie Worker + Witch (CHƯA CHẠY TRONG GAME)
- Zombie Worker: dân của Horde vẽ bằng khung Zombie với skin GPT; 50 vàng; chỉ chặt gỗ (không đào vàng / đá).
- Witch (Witch Hut, 85 vàng 15 gỗ, 1 chỗ): đánh xa bằng bình phép (đòn Phép, mạnh lên giáp Nặng), khung Villager với skin phù thủy. Đứng cạnh mỏ vàng (5 block) thì hút ~1 vàng/giây cho chủ; mỗi mỏ tối đa 5 Witch. Mỏ CHƯA bị cạn.
- Ảnh đầu (HUD) cho Zombie Worker, Witch, Husk, Skeleton Archer, Zombie Brute.
- Máy chơi Horde: xây Witch Hut, luyện Witch (Dễ 3 / TB 5 / Khó 8) và đưa tới mỏ vàng, dân chỉ chặt gỗ.
- Test mới `witchesDrainGold`; test máy Horde phải luyện Witch.
- Kiểm trong game: chọn civ The Horde, xây Witch Hut, luyện Witch, cho đứng cạnh quặng vàng: thấy hạt linh hồn và vàng tăng.

## v542 — The Horde: Slime, Spider, Cave Spider, Creeper (CHƯA CHẠY TRONG GAME)
- Swamp Nest luyện: Slime (95 vàng, chết tách 3 Slime nhỏ không tính chỗ ở), Spider (110v 10g, nhanh), Cave Spider (120v 20g, Age 2, mỗi đòn gây độc 3 giây), Creeper (140v 30g, Age 2, áp sát lính / công trình địch thì châm ngòi 1,5 giây rồi nổ: đòn Công thành lan 3,5 block, đánh mạnh công trình, không nổ quân mình).
- Renderer mới `MonsterUnitRenderer`: khung Slime / Nhện / Creeper vanilla + skin GPT + vòng màu đội dưới chân; Creeper phồng lên khi châm ngòi.
- Witch: giới hạn 5 Witch tính theo cả cụm mỏ; máy đặt Witch ở thế Phòng thủ khi đứng hút vàng.
- Test mới: Slime tách, Creeper nổ, Cave Spider gây độc, một đòn thật đúng bảng sát thương. Hai trận tay đôi (Cavalry vs Pillager, Husk vs Swordman) chuyển sang "không bắt buộc" vì phụ thuộc đường đi; kết quả vẫn ghi trong log CI.
- Kiểm trong game: luyện từng con ở Swamp Nest, xem hình (Slime 2 lớp, Nhện đúng hướng, Creeper phồng), cho Creeper lao vào nhà địch.

## v543 — Sửa kỵ binh + cân bằng lại (CHƯA CHẠY TRONG GAME)
- Sửa lỗi kỵ binh không chém được: tầm đánh cận chiến tính theo thân ngựa và chênh độ cao khi cưỡi.
- Lính đánh lính không còn khung miễn sát thương 0,5 giây (nhiều lính vây một mục tiêu đều gây đủ sát thương).
- Cân bằng lại (chi tiết `docs/CAN_BANG.md` mục 5): giảm Iron Golem; tăng Pillager, Mounted Crossbowman (giáp Vừa), Evoker, Field Medic; Raider x2,5 lên công trình; Cave Spider rẻ hơn + độc cấp II; Creeper rẻ hơn + nổ mạnh hơn; Slime đắt hơn.
- Test: `cavalryBeatsCrossbow` bắt buộc lại; mới `swarmHitsStack`.

## v547 — Barracks Human mới (CHƯA CHẠY TRONG GAME)
- Đặt Barracks khi chơi Human: doanh trại khung gỗ 9 x 11 x 8, tường vữa sandstone + khung gỗ sồi, chân tường gạch đá, mái hai dốc vân sam, cửa gỗ ở mặt tiền, 2 bảng len xanh dương hai bên cửa (đổi theo màu đội), cột cờ màu đội, hiên nhỏ.
- Sân trước 3 ô là CỎ (không còn lát đá / sỏi), có hàng rào, 2 bia tập bắn trên rơm, thùng gỗ; lối đường đất vào cửa. Sàn trong sảnh là ván.
- Kiểm tra: dựng theo từng tầng không bị rơi khối, ô lõi giữa vẫn trống để đặt khối điều khiển, lính ra đúng phía mặt tiền, đổi màu đội đúng.
- Sinh bởi tools/gen_barracks_human.py (không chạy gen_human_pack.py hay gen_buildings.py).

## v546 — Icon đầu vanilla + tên theo phe (CHƯA CHẠY TRONG GAME)
- Icon mọi đơn vị = mặt trước đầu cắt thẳng từ skin của chính đơn vị theo UV vanilla (Villager / Illager / Zombie / Skeleton / Creeper / Spider có mắt đỏ / Slime / Iron Golem), góc dưới phải có huy hiệu vật phẩm vanilla (kiếm, nỏ, rìu, đuốc, yên ngựa...). Rhino Ram = mặt Ravager; Cannon = TNT; Corpse Wagon = đầu Zombie; Mounted Catapult = Dispenser.
- Dân làng: Peasant (Human), Slave (Nomad), Zombie Worker (The Horde) ở tooltip, hàng chờ, bảng civ, thông báo luyện xong, tên trên đầu.
- Đầu trận không còn đơn vị ngựa (Scout): chỉ Town Center + 3 dân làng + tài nguyên (cả người chơi lẫn AI).
- Ngựa của kỵ binh bỏ AI riêng: bị bắn không còn hoảng chạy loạn.
- Mô tả Mạnh / Yếu viết lại cho cả 3 phe theo bảng giáp mới (bỏ tên AoE2 cũ: spearmen, camels, hunting...).

## v545 — Corpse Wagon: đèn lồng tự sáng, gai đâm lại (CHƯA CHẠY TRONG GAME)
- Ban đêm / trong hang: đèn lồng trên xe vẫn sáng rõ (full bright), phần còn lại tối theo ánh sáng.
- Cho lính cận chiến địch chém xe: mỗi đòn chúng mất ~1,3 máu (gai 1,5, qua bảng giáp). Đòn bắn xa và máy công thành không bị gai.
- Kỵ binh (Cavalry) đã tự chém khi địch vào tầm (sửa ở v544).

## v544 — The Horde: Corpse Wagon V2 (CHƯA CHẠY TRONG GAME)
- v543 đã xanh: Cavalry nay thắng Pillager trong trận tay đôi thật (lỗi tầm đánh khi cưỡi ngựa đã hết).
- Nhập model Corpse Wagon V2 của GPT: `tools/gen_corpse_wagon.py` -> `client/CorpseWagon.java` (103 cube / 23 part, kích thước lẻ giữ nguyên, xoay X/Y/Z đủ, y-up -> ModelPart: pivot -y, cube -(y+h), đổi dấu góc X/Z). Texture riêng `textures/entity/corpse_wagon.png` 128x216.
- base đứng yên nên các con trực tiếp của base (swing, recoil, cloth_flag, wheel_l/r, rope, spike_0..4, lantern) được đưa lên gốc; cargo_head_0..7 vẫn dưới recoil, rock vẫn dưới swing.
- Hoạt ảnh nối vào SiegeModel: gàu nghỉ 0,32 rad, quật 1,65 rad lúc ném (theo xung đòn sẵn có), đầu zombie trong gàu ẩn lúc ném, thùng giật lùi 0,7 px; bánh quay theo quãng đường; cờ nhuộm màu đội.
- Lính: Corpse Wagon (Blight Forge, 170 vàng 90 gỗ, 3 chỗ, Age 2): ném đầu zombie vòng cung tầm 22, nổ 2,4 block, trúng gây độc 4 giây. 5 gai chỉ là hình (chưa húc). Đèn chưa phát sáng riêng (renderer chưa hỗ trợ fullbright từng cube).
- Test mới `corpseWagonPoisons`.
- Kiểm trong game (góc trước-phải): 8 đầu trong thùng, 1 đầu trong gàu, 2 bánh, 5 gai, cờ đúng màu đội; gàu quật khi ném, đầu trong gàu biến mất đúng lúc đạn bay ra.

## v548 — Tên công trình theo phe, bỏ tài nguyên Đá, bí/dưa cho gỗ (CHƯA CHẠY TRONG GAME)
- `building/BuildingNames` (như UnitNames): tên theo phe, khóa `building.aoe2.<slot>.<civ>` và tiêu đề bảng `gui.aoe2.train.title.<core>.<civ>`. Human: Town Center, Farm House, Governor Center (slot mill), Barracks, Stable, Academy (slot university), War Workshop, Blacksmith. Nomad: Great Tent, Tent, Loot Market, War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent, Outpost / Fortified / Great Outpost. Horde: Hollow Hall, Bone House, Brew Station, Bone Pit, Spider Den, Ritual Circle, Blight Forge, Graveyard. Lumber Camp và Mining Camp đều tên Storage Pit (Lumber Camp nhận cả gỗ + vàng; Mining Camp ẩn khỏi menu xây).
- Dùng ở: menu xây, tooltip, bảng huấn luyện, Tech tree (theo civ đang xem), thông báo thiếu công trình / bị phá.
- Đá: Building / Tech / TrainRecipe cộng giá đá vào gỗ; không còn gom đá / quặng đồng, không sinh mỏ đá ở map, HUD ẩn hàng đá, nghề STONE_MINER bị bỏ khỏi vòng đổi nghề, AI không tìm đá. Hằng số STONE vẫn còn (tương thích save / mạng).
- Bí ngô, dưa hấu, bí khắc: cho 12 gỗ mỗi khối (thợ đốn gỗ hái).
- Cần xem: giá tháp / tường tăng gỗ (tháp 160, tường đá 5, cổng đá 30), test AI xây tháp. Map Builder không thay đổi.

## v549 — Nhập bộ Concept Revamp (35 mẫu công trình 3 phe) (CHƯA CHẠY TRONG GAME)
- `tools/import_schem.py <thư mục Faction_Concept_Revamp>`: đọc .schem Sponge v2 (Offset y=-1 = lớp móng), đặt giữa khung `Building`, kiểm lõi trống + có blue_wool, ghi `<slot>_<civ>.json`. Ánh xạ: Human 11 (trừ Barracks giữ bản v547), Nomad 12, Horde 12 (kể cả crypt / witch_hut / swamp_nest -> `_horde`).
- Storage Pit ghi cho cả `lumber_camp_<civ>` và `mining_camp_<civ>` (Mining Camp gộp). Horde: Bone Pit 9x9 nằm giữa khung 9x11, Ritual Circle 11x11 nằm giữa khung 15x13, Rot Depot / Brew Station nhỏ hơn khung.
- Cần xem trong game: chiều cao mẫu thấp hơn khung `Building` (thanh tiến độ xây), nước ao Swamp Nest (nằm ở lớp móng y=-1), chuông / đầu lâu / vạc / lò, tháp và Keep (cầu thang, vùng chặn), kính màu đội ở Brew Station bị đổi theo màu đội.
- Chưa làm: 3 trạng thái mỏ vàng chung (Shared/gold_mine_*), tháp Horde (dùng mẫu chung). Map Builder không thay đổi.

## v550 — Icon phe trong lobby (CHƯA CHẠY TRONG GAME)
- `textures/gui/civ/{human,nomad,horde}.png` (32x32) dùng ảnh do người chơi gửi: Human = đầu Villager, Nomad = đầu Pillager (nền trong suốt), The Horde = đầu Zombie. Hiện ở Lobby, màn chọn civ và Civ Info. Map Builder không thay đổi.

## v551 — Công trình Nomad bản mới từ Kodari (8 mẫu) (CHƯA CHẠY TRONG GAME)
- `tools/import_schem.py <thư mục> Nomad` đọc cả Sponge v3 (Kodari: Blocks.Palette / Blocks.Data, lớp đầu là móng). Nhập: Tent, Great Tent, Storage Pit (cả Lumber và Mining Camp), War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent. Đã kiểm: vừa khung, lõi trống, có blue_wool, không xanh khác.
- Chưa có: Outpost 1 (file sai: 12x15x16, 512 khối đá, bị bỏ qua nên Watch Tower Nomad vẫn dùng bản cũ), Outpost 2, Outpost 3.
- Lưu ý xem trong game: vài ô đá / lá vân sam rải trên nền làm đồ trang trí; Great Tent và Forge Tent mở cửa hơi hẹp ở hàng y=1. Map Builder không thay đổi.

## v552 — Công trình Nomad bản 2 (11 mẫu, có bậc thang / hàng rào) (CHƯA CHẠY TRONG GAME)
- Thay toàn bộ 8 mẫu v551 và thêm Outpost 1/2/3 (Watch Tower / Guard Tower / Keep Nomad). Mẫu dùng stairs, slab, fence nên mái dốc; chưa xem trong game đúng hướng bậc thang (facing) và hàng rào có nối đúng không.
- Storage Pit vẫn ghi cho cả Lumber Camp và Mining Camp. Loot Market (slot Mill) không có mẫu mới, vẫn dùng bản cũ.
- Map Builder không thay đổi.

## v553 — Swordman và Cavalry dùng kiếm sắt và khiên vanilla (CHƯA CHẠY TRONG GAME)
- Swordman, Knight, Cavalier cầm `minecraft:iron_sword` + `minecraft:shield`; Paladin cầm `minecraft:diamond_sword` + khiên. `equip()` hiểu tên có `namespace:` là vật phẩm vanilla. Sát thương không đổi (bảng cân bằng trừ phần vũ khí).
- Khiên vanilla được đặt nền banner theo màu nhuộm vanilla gần nhất với màu đội (nên có thể lệch nhẹ so với màu đội gốc). Cần xem trong game: khiên có hiện đúng màu và cầm đúng tay trái không, tư thế đỡ đòn của Swordman / Cavalry.
- Chưa làm: skin mới từ bộ concept 26 đơn vị (cần bộ chuyển concept sang UV). Map Builder không thay đổi.

## v554 — Công trình The Horde bản mới (12 mẫu) (CHƯA CHẠY TRONG GAME)
- Nhập `The_Horde_12_Buildings` bằng `tools/import_schem.py <thư mục> Horde` (thêm tên `storage_pit` -> Lumber Camp và Mining Camp). 12 mẫu: Hollow Hall, Bone House, Storage Pit, Brew Station, Bone Pit, Spider Den, Ritual Circle, Blight Forge, Graveyard, Witch Hut, Crypt, Swamp Nest. Đã kiểm: vừa khung, lõi trống, có blue_wool.
- Số khối nhiều mẫu ít hơn bản Concept Revamp (Hollow Hall 457 -> 389, Crypt 267 -> 191, Witch Hut 178 -> 110, Bone House 60 -> 48), nên chi tiết có thể thô hơn; cần xem trong game (bậc thang đúng hướng, ánh đèn soul, lối vào hướng nam).
- Tháp Horde (Watch Tower, Guard Tower, Keep) vẫn dùng mẫu chung. Map Builder không thay đổi.

## v555 — Gỡ đơn vị cũ, vũ khí vanilla, skin mới từ concept (CHƯA CHẠY TRONG GAME)
- Gỡ: bỏ các công nghệ nâng cấp Man-at-Arms, Long Swordsman, Cavalier, Paladin, Capped Ram, Onager; bỏ trứng và thẻ triệu hồi của Militia, Man-at-Arms, Long Swordsman, Cavalier, Paladin, Monk, Capped Ram, Onager. Các id này còn trong mã nội bộ (GameTest dùng Militia, tag "monk" của Field Medic / Evoker) nhưng người chơi không gặp được.
- Vũ khí vanilla: Swordman, Knight, Cavalier: iron_sword + khiên; Axeman: iron_axe (bỏ khiên); Raider: stone_sword + đuốc (torch) tay trái. Cung / nỏ vẫn dùng vật phẩm riêng của mod vì có hệ số sát thương riêng.
- Skin: 12 skin (Swordman, Cavalry, Musketeer, Rocket Soldier, Field Medic, Peasant, Slave, Axeman, Pillager, Raider, Evoker, Mounted Crossbowman) được dựng tự động từ bộ concept bằng `tools/concept_skin/batch.py`. Khung dân làng dùng UV tay (44,22), khung Pillager (40,46). Mũ / vành mũ / áo choàng ngoài không có lớp riêng nên bị gộp vào đầu và thân.
- Chưa làm: skin quái (Husk, Skeleton Archer, Zombie Brute, Zombie Worker, Creeper, Spider, Cave Spider, Slime), Witch, Iron Golem, ngựa và các máy công thành. Map Builder không thay đổi.

## v556 — 7 công trình The Horde bản nâng cấp (CHƯA CHẠY TRONG GAME)
- Nhập `The_Horde_7_Cong_Trinh_Nang_Cap` bằng `tools/import_schem.py <thư mục> Horde`: Hollow Hall 389 -> 705 khối, Crypt 191 -> 332, Swamp Nest 162 -> 209, Witch Hut 110 -> 144, Brew Station 85 -> 106, Storage Pit 61 -> 77, Bone House 48 -> 64. Năm công trình còn lại (Bone Pit, Spider Den, Ritual Circle, Blight Forge, Graveyard) giữ bản v554.
- Bone House, Witch Hut, Storage Pit và Brew Station chưa đạt số khối mục tiêu (khung nhỏ, thể tích khung chỉ 80 / 245 / 125 / 175 ô). Muốn chi tiết hơn phải nới khung `Building`, việc đó đổi cả vùng chiếm chỗ nên cần bạn quyết.
- Cần xem trong game: bậc thang đúng hướng, dải len xanh, lối vào hướng nam. Map Builder không thay đổi.

## v557 — Khung công trình cao hơn theo tỉ lệ Reign of Nether (CHƯA CHẠY TRONG GAME)
- Camera: đã khớp thông số RoN từ trước (trực giao, nghiêng 45 độ, yaw 135, zoom 10–90 mặc định 30, kéo mép màn hình, chuột giữa, xoay), nên không đổi. Chưa có tuỳ chọn ẩn lá cây quanh quân / con trỏ của RoN (hiện chỉ cho tia chọn đi xuyên lá).
- Khung `Building`: House 4×5×4 -> 4×7×4, Witch Hut 7×5×7 -> 7×13×7, Crypt 9×5×9 -> 9×9×9, Swamp Nest 9×4×9 -> 9×6×9. `layerTicks` giảm theo tỉ lệ để tổng thời gian xây gần như giữ nguyên.
- Mẫu hiện có thấp hơn khung mới (đặt sát đáy), nên thanh tiến độ xây chạy trọn khung cao; mẫu mới cao hơn cần làm lại bằng prompt mới. House khung này dùng chung với Human / Nomad: mẫu của họ vẫn nguyên, chỉ khung cao thêm 2 ô.
- Map Builder không thay đổi.

## v558 — Nâng chiều cao khung cho các công trình còn lại (CHƯA CHẠY TRONG GAME)
- Khung `Building` (chỉ đổi chiều cao, giữ Rộng và Sâu): Town Center 10 -> 12, Lumber / Mining Camp 5 -> 6, Mill 7 -> 9, Blacksmith 10 -> 11, University 11 -> 14, Barracks 8 -> 10, Stable 7 -> 9, Keep 18 -> 20. Watch / Guard Tower, Siege Workshop, Market giữ nguyên.
- `layerTicks` giảm theo tỉ lệ (làm tròn) để tổng thời gian xây gần như giữ nguyên.
- Mẫu hiện có thấp hơn khung mới nên đứng sát đáy; mẫu cao hơn cần làm lại theo file prompt 3 phe. Map Builder không thay đổi.

## v559 — Camera RTS: ẩn lá cây như RoN (CHƯA CHẠY TRONG GAME)
- Đối chiếu RtsCamera với thông số RoN: trực giao, nghiêng 45 độ, yaw 135, zoom 10–90 mặc định 30, tỉ lệ khung theo cửa sổ, kéo mép / chuột giữa (tốc độ theo zoom), bám độ cao địa hình: đã có sẵn từ trước, không đổi.
- Mới: phím L trong camera RTS ẩn / hiện toàn bộ lá cây (`LeavesHideMixin` làm `getRenderShape` của lá trả INVISIBLE khi đang ở camera RTS, rồi `levelRenderer.allChanged()` dựng lại). Ra khỏi camera RTS thì lá hiện lại. Chỉ đổi hiển thị, không đổi va chạm.
- Chưa làm: chế độ ẩn lá chỉ quanh quân / con trỏ như RoN (cần dựng lại từng mảnh chunk theo con trỏ). Tên SRG của mixin (m_7514_) chưa kiểm trong bản chạy thật; nếu sai thì mixin không áp dụng (defaultRequire 0) và phím L không có tác dụng. Map Builder không thay đổi.

## v560 — 39 công trình mới, khung nới theo RoN (CHƯA CHẠY TRONG GAME)
- Nhập `Rise_of_Cubic_Empire_39` (Human 12, Nomad 12, Horde 15) bằng `tools/import_schem.py <thư mục> <Phe>`; thêm ánh xạ Human `great_hall`, `barracks` và Horde `watch_tower`, `guard_tower`, `keep`. Horde giờ có tháp và Keep riêng (trước dùng mẫu chung). Barracks Human thay bản v547.
- Khung `Building` nới Rộng/Sâu: House 7×7×5, Storage Pit 6×6×6, Mill 7×9×7, Barracks 10×10×11, Stable 10×9×8, Blacksmith 10×11×11, Keep 11×20×11, Crypt 10×13×10 (layerTicks 33 -> 23). Ô lõi dời tới (W/2, D/2) mới; mọi mẫu đã kiểm vừa khung, lõi trống, có blue_wool.
- Số khối chưa đạt mục tiêu (do khung / lối đi): Farm House 160 / 330, Storage Pit 127 / 230, Governor Center 281 / 430, Tent 97 / 330, Loot Market 209 / 430, Bone House 161 / 330, Brew Station 239 / 430. Các công trình còn lại đạt.
- `hordeFactionIsConsistent` kiểm 15 mẫu Horde với số khối mới. Map Builder không thay đổi.

## v561 — Thử nghiệm texture vanilla thay skin riêng (CHƯA CHẠY TRONG GAME)
- Bốn đơn vị dùng texture vanilla: Swordman (Human) = Villager + nghề weaponsmith, Field Medic (Human) = Villager + cleric, Axeman (Nomad) = Vindicator, Pillager (Nomad) = Pillager. Lớp nghề là texture vanilla trong suốt vẽ chồng lên `villager.png` (`ProfessionOverlayLayer`).
- Tuỳ chọn client `vanillaUnitTrial` (config/aoe2-client.toml, mặc định true): đặt false để quay về skin riêng, so sánh hai bản trong game. Màu đội vẫn do TeamBandLayer và khiên nhuộm.
- Chưa kiểm: lớp mũ (hat) của Villager với texture nghề, vị trí tay cầm vũ khí trên khung Villager, khả năng phân biệt từ camera RTS. Map Builder không thay đổi.

## v562 — Phù phép kiểu Reign of Nether cho Nomad (CHƯA CHẠY TRONG GAME)
- RoN có hai cơ chế: nghiên cứu một lần cho cả người chơi, và phù phép trả phí cho từng lính ở Library (changelog 1.0.7). Mod này đã có kiểu nghiên cứu một lần ở công trình, nên ba phù phép mới của RoN được làm thành công nghệ Barracks của Nomad (không làm bảng phù phép từng lính).
- Sharpness (+1 sát thương) đã có sẵn là Honed Axes (+1 cận chiến), nên không thêm. Mới: Quick Charge (nỏ + nỏ cưỡi ngựa bắn nhanh hơn 15%, Feudal, 75 gỗ 100 vàng, 40s), Maiming (Axeman, Raider làm chậm 3 giây khi đánh trúng, Castle, 100 gỗ 150 vàng, 45s), Multishot (cần Quick Charge, Pillager bắn 3 mũi, hai mũi phụ 60% sát thương, Castle, 150 gỗ 150 vàng, 50s).
- Human không có ba công nghệ này (thêm vào NOMAD_ONLY, sinh lại Civ.java bằng `tools/gen_civs.py`). Giá RoN (25 gỗ 40 quặng ...) rẻ hơn nhiều so với thang giá của mod, nên đặt theo giá công nghệ Blacksmith (~100 vàng).
- Cân bằng chưa thử trong game: Multishot nhân 2,2 lần sát thương tối đa mỗi loạt nếu cả 3 mũi trúng (1 + 0,6 + 0,6), cộng Quick Charge nhanh 15% có thể quá mạnh cho Pillager. Cần xem lại sau khi thử. Map Builder không thay đổi.

## v563 — 16 công trình làm lại (CHƯA CHẠY TRONG GAME)
- Nhập `Rise_of_Cubic_Empire_Rework_16_Full_39` (bộ 39 đầy đủ, 16 mẫu dựng lại theo prompt làm lại): Tent Nomad, Witch Hut và Swamp Nest Horde, Keep Human, và bốn công trình quân sự (Barracks, Stable, Blacksmith, War Workshop / Siege) của cả ba phe. Khung `Building` không đổi so với v560.
- Số khối nhóm quân sự giảm vì sân, chuồng và xưởng mở được trả lại không gian rỗng: Barracks 582 -> 382 (Human) / 389 (Horde), Stable 430 -> 325 / 328, Blacksmith 523 -> 306 / 318, Siege 862 -> 552. Tent Nomad 97 -> 148 (chưa đạt 215; gói giải thích do hình nón rỗng mâu thuẫn với mục tiêu số khối). Keep Human 1333 khối, đá chiếm 90%.
- `hordeFactionIsConsistent` cập nhật số khối Horde theo 15 mẫu. Map Builder không thay đổi.

## v564 — Ô lõi chỉ còn một ô (CHƯA CHẠY TRONG GAME)
- `tools/import_schem.py` không còn từ chối mẫu có khối ở ô lõi: khối ở đúng `(W/2, 0, D/2)` bị bỏ (khối lõi thay vào), còn phía trên (y1 trở lên) được xây tự do. Trước đây prompt yêu cầu trống y0–y2 chỉ là quy ước; code (`BuildingHitbox.seal`, `buildInstantly`) chỉ bỏ qua đúng ô y0.
- Chưa kiểm trong game: bấm vào lõi trong camera RTS khi y1, y2 phía trên bị lấp bởi bàn / lò / mái. Nếu khó bấm thì quay về yêu cầu trống y0–y1. Test Horde vẫn kiểm ô lõi y0 không bị chặn. Map Builder không thay đổi.

## v565 — Bỏ cơ chế Market (CHƯA CHẠY TRONG GAME)
- Market không còn trong cây công nghệ của Human / Nomad (`market`, `caravan`, `coinage`, `banking`, `guilds` thêm vào `lacks`, sinh lại `Civ.java` bằng `tools/gen_civs.py`); bốn công nghệ thương mại bị xoá khỏi `Techs.java`. Horde vốn không có Market.
- Tribute (bảng ngoại giao) không còn đòi có Market: `MarketData.hasMarket` luôn true, phí cố định 30% (Banking / Coinage đã bỏ).
- Chưa xoá mã chết: `Building.MARKET`, `AreaKind.MARKET`, `MarketData` (mua bán), `TradeCartEntity`, `MarketEvents` còn trong mã nhưng không còn đường nào xây Market. Nếu muốn dọn sạch thì làm ở bản riêng.
- Test `newTechTreeIsConsistent` kiểm Market và bốn công nghệ không còn. Chưa kiểm trong game: bảng xây không còn Market, bảng ngoại giao cho tribute ngay. Map Builder không thay đổi.

## v566 — Nhập bộ V3 (23 công trình) và nới khung (CHƯA CHẠY TRONG GAME)
- Nhập `Rise_of_Cubic_Empire_V3_23_Full_39`: 7 Human, 6 Nomad, 9 Horde (nhà, kho, Mill, Swamp Nest, công trình quân sự và xưởng). Loot Market bị bỏ theo yêu cầu: Mill Nomad giữ mẫu cũ, chỉ dời vào khung mới (+1,+1) để lõi đúng tâm.
- Khung `Building` mới: House 9,9,7; Lumber / Mining Camp 8,7,8; Mill 9,10,9; Swamp Nest 9,8,9. Mẫu chung và mẫu Asia cũ nhỏ hơn khung nên lệch tâm hơn trước (không thuộc ba phe mới).
- `hordeFactionIsConsistent` cập nhật số khối Horde. `layerTicks` giữ nguyên.
- Chưa kiểm trong game: lõi bấm được ở nhà 9×9×7, chân công trình đủ chỗ cho Mill / kho mới, cảm giác thời gian xây. Map Builder không thay đổi.

## v567 — Bố trí mỏ vàng kiểu Warcraft 3 (CHƯA CHẠY TRONG GAME)
- Mô hình WC3: mỗi người một mỏ chính sát căn cứ (sau lưng, đi ngắn), một mỏ expansion ở phía trước (phải ra ngoài mới lấy), rồi mỏ trung lập giữa map.
- Map tự sinh (Arabia tiny / small / medium): mỏ chính ~20 block sau lưng Town Center, expansion ~42 block phía trước (đối xứng gương), cộng năm bãi vàng trung lập ở giữa map (tâm + bốn mỏ trên hai trục, cách tâm size/8). Vàng rải ngẫu nhiên theo ô 40 block bị bỏ.
- RoN Arabia: 22 mỏ của bản gốc thay bằng 16 mỏ (`RonMap.GOLD_SITES`): 4 mỏ chính (cách khu xuất phát ~16, sau lưng), 4 expansion (~40) và 8 mỏ trung lập xếp thành 4 cặp đối xứng xoay 180° (khu xuất phát cũng đối xứng 180°). Khu 1 trước đây không có mỏ nào trong 60 block. Vị trí đã kiểm trên dữ liệu: nền phẳng, không đè cây.
- Test mới `goldLayoutIsDesigned`: mỗi khu xuất phát có >= 6 khối vàng trong 45 block, có vàng trung lập, RoN đúng 16 mỏ. Chưa kiểm trong game: mỏ có bị cây / đá đè, mỏ chính có đủ chỗ đặt Storage Pit 8x7x8, preview map hiện đúng. Map Builder không thay đổi.

## v568 — Âm thanh cảnh báo / thắng / thua như Reign of Nether (CHƯA CHẠY TRONG GAME)
- Chép ba file âm từ Reign of Nether (GPL-3.0): `under_attack.ogg` (thay `alert` trong `sounds.json`, âm lượng 0,6), `victory.ogg`, `defeat.ogg` (0,7). Vì có chép nên thêm `LICENSE` (GPL-3.0), `CREDITS.md`, và `mod_license=GNU GPLv3` trong `gradle.properties`. File `alert.ogg` cũ không còn dùng nhưng giữ lại.
- Gói mới `MatchResultSound(win)` (đăng ký cuối danh sách): `DefeatData.defeat` gửi "thua" cho người bị loại, `checkVictory` gửi "thắng" cho phe còn lại. Client phát bằng `AlertClient.resultSound` (âm UI). Cảnh báo tấn công giữ cooldown 12 giây phía server như cũ, chưa có điều kiện "chỉ khi ngoài màn hình" của RoN.
- Test mới `matchSoundsArePresent`. Chưa kiểm trong game: độ lớn so với nhạc nền, thắng/thua có phát đúng người khi nhiều người chơi, và đơn vị thua do AI / offline (không có client nên không phát). Map Builder không thay đổi.

## v569 — Chỉ còn Wood và Gold (CHƯA CHẠY TRONG GAME)
- Kiểm lại thì mod đã chỉ còn hai tài nguyên từ trước: v538 bỏ lương thực (giá food cũ cộng vào gỗ), v548 bỏ đá (giá đá cũ cộng vào gỗ); chi phí đơn vị vốn đã chỉ gồm vàng và gỗ, HUD không hiển thị Food / Stone, AI chỉ dùng gỗ và vàng. Câu trả lời trước của tôi (mod còn 4 tài nguyên, tháp tốn 125 đá) là sai.
- Chỗ còn lệch: ruộng, berry, săn bắn, câu cá, và mỏ đá vẫn cộng vào kho Food / Stone, hai kho ẩn không ai tiêu nên nghề nông, thợ săn, thợ câu cho ra số 0 hữu ích. Sửa: `ResourceType.credited()` đổi FOOD / STONE thành WOOD tại bốn chỗ thu hoạch (`ResourceEvents` x3, `VillagerGatherGoal` x2). Giống bí ngô / dưa từ v548 (12 gỗ).
- Số liệu thu: ruộng 8, berry 6, thú 8-25, cá 10 gỗ mỗi lần (cây 5, vàng 10). Chưa cân bằng lại số liệu: cần chơi để biết nông dân có quá hời so với tiều phu không.
- Chưa dọn mã chết: hằng `FOOD` / `STONE` trong `ResourceType`, mỏ đá do `ArabiaLayout` / bản đồ RoN vẫn đặt trên map (không ai khai thác trực tiếp được; nay nếu khai thác sẽ ra gỗ).
- Test mới `onlyWoodAndGoldAreCredited`. Map Builder không thay đổi.

## v570 — Khung RoN và ảnh thu nhỏ công trình (CHƯA CHẠY TRONG GAME)
- Nhập từ gói HUD của GPT phần dùng được: 40 khung HUD của Reign of Nether (nguyên byte, GPL-3.0, ghi trong CREDITS.md) vào `textures/gui/hud/frames/`, và 38 ảnh thu nhỏ công trình 32x32 dựng từ schematic V3 vào `textures/gui/hud/buildings/` (bỏ Loot Market). Các icon lệnh lấy từ `icons/items` (texture vanilla), 30 icon công nghệ (không khớp công nghệ thật) và chân dung AI chưa nhập.
- `CommandScreen`: ô công trình trong bảng xây và bảng nổi dùng khung `icon_frame` (hover / đang chọn dùng `icon_frame_selected`), icon thu vào giữa 16/22 như RoN. Ảnh thu nhỏ theo phe (`HudThumbs`, theo `ClientTech.civ`) được thử trước; Mill Nomad và các phe khác không có ảnh thì vẫn dùng icon vật phẩm / ảnh cũ.
- Test `hudArtIsPresent` kiểm khung, ảnh và ánh xạ. Chưa kiểm trong game: khung có nhìn lệch ở GUI scale khác, ảnh 32 px có mờ khi phóng lên 32+, độ tương phản của ô bị khoá. Map Builder không thay đổi.

## v571 — Icon lệnh và trạng thái mới + khung RoN cho nút lệnh (CHƯA CHẠY TRONG GAME)
- Nhập từ gói `aoe2_HUD_Corrected`: 18 icon lệnh (move, attack, stop, hold, patrol, rally, build, repair, gather, return, train, research, cancel, melee_up, armor_up, ranged_up, speed_up, autocast) vào `textures/gui/cmd/` (ghi đè attack, stop, hold, rally, build cũ; `idle` lấy từ `idle_worker`), và 5 icon trạng thái (wood, gold, population, idle_worker, army) vào `textures/gui/hud/status/`. Chưa nhập 26 icon đơn vị và 46 icon công nghệ (đợi GPT sửa).
- `IconButton`: nút chỉ có biểu tượng vẽ khung `icon_frame` của RoN (rê chuột: `icon_frame_selected`), icon thu vào giữa 16/22. Nút có vật phẩm và nhãn giữ kiểu cũ.
- `ResourceHud.draw`: Gỗ và Vàng dùng icon pixel art mới thay cho khúc gỗ / thỏi vàng vanilla.
- Test `commandIconsArePresent`. Chưa kiểm trong game: nút nhỏ (dưới 16 px) bị khung nuốt mất icon, độ tương phản trên nền tối, và các nơi khác dùng chung khoá `cmd/*.png` (ví dụ `chest`, `farm`) không đổi. Map Builder không thay đổi.

## v572 — Xoá 11 công nghệ AoE2 cũ (CHƯA CHẠY TRONG GAME)
- Bỏ khỏi `Techs`: Sappers, Conscription, Spies, Ballistics, Treadmill Crane, Chemistry, Masonry, Architecture, Arrowslits, Murder Holes, Siege Engineers. Hiệu ứng tương ứng ở xây dựng, tháp, công thành, tầm nhìn đồng minh, Blacksmith đã tắt. Giữ Guard Tower / Keep / Fortified Wall vì là công nghệ mở công trình của mod.
- Chưa dọn: khoá lang `tech.aoe2.*` của các công nghệ đó, `ChemistryFx`, và các nhánh civ AoE2 trong `MilTech` (không còn đường nào kích hoạt). Test `oldAoe2TechsAreGone`. Map Builder không thay đổi.

## v573 — Xuất chân dung đơn vị ra PNG (CHƯA CHẠY TRONG GAME)
- `/aoe2 cheat spawnall` tạo mỗi loại lính một con cạnh bạn (cần pop đủ: gõ `/aoe2 cheat pop` trước). Đổi phe bằng `/civ` rồi lặp lại cho từng phe.
- `/aoe2chandung` (lệnh client) chụp mọi đơn vị đang hiển thị thành PNG 256x256 nền trong, khung tự tính theo hộp va chạm, góc 3/4 (yaw 25, pitch 8), lưu ở `run/aoe2_portraits/<phe>_<đơn vị>.png`.
- Chưa kiểm: khung hình từng loại (kỵ binh, Ravager, Cave Spider), lính cầm cung có kéo dây không, pixel đọc lại bị lật hay mờ. Map Builder không thay đổi.

## v574 — Vũ khí cận chiến vanilla và texture vanilla cho thêm lính (CHƯA CHẠY TRONG GAME)
- Vũ khí: Militia stone_sword + shield, Man-at-Arms / Long Swordsman iron_sword + shield, Monk stick, Field Medic golden_carrot, Evoker blaze_rod (trước đó trỏ tới `monk_staff` đã bị xoá, nên tay không), Husk stone_sword, Zombie Brute iron_axe. Cung / nỏ / súng / bình độc giữ item riêng vì mang cơ chế bắn.
- Texture vanilla (cấu hình `vanillaUnitTrial`, mặc định bật): Human thêm Militia, Man-at-Arms, Long Swordsman, Knight/Cavalier/Paladin, Monk, Ashigaru, Rocket Soldier (khung Villager + áo nghề). Nomad thêm Militia, Man-at-Arms, Raider (Vindicator), Mounted Crossbowman (Pillager), Evoker và Monk (Evoker).
- Chưa đổi: quái Horde (Husk, Zombie Brute, Skeleton, Witch, nhện, Creeper, Slime, Iron Golem), dân làng, máy công thành. Ảnh chụp chân dung rộng hơn không bị cắt (`/aoe2chandung`). Map Builder không thay đổi.

## v575 — Giáp Immersive Armors trên khung Villager / Illager kiểu Reign of Nether (CHƯA CHẠY TRONG GAME)
- Trước đây lớp giáp bị `GatedLayer` tắt cho mọi lính đã có bản vẽ mới (Villager / Illager) nên chúng không mặc giáp. Thêm `UnitArmorLayer` (dựng theo `VillagerUnitArmorLayer` của Reign of Nether): model giáp chuẩn trong / ngoài, lấy tư thế từ model lính bằng `copyPropertiesTo`. Chỉ vẽ bốn bộ trong `UnitArmorLayer.ARMORS`.
- Texture: `heavy` -> Long Swordsman, Paladin; `warrior` -> Man-at-Arms, Knight, đặt ở file `_overlay` (không nhuộm), lớp nhuộm để trống. Chưa làm: bộ `bone` cho Skeleton Archer / Husk (hai đơn vị này chưa có item giáp), các bộ còn lại.
- Chưa kiểm trong game: giáp có khớp thân Villager (rộng hơn Humanoid) và tay không, mũ có đè lên mũi, và Knight / Paladin có vẽ cho kỵ binh. Chụp lại bằng `/aoe2 cheat spawnall` + `/aoe2chandung`. Map Builder không thay đổi.

## v575b — Bỏ giáp thử khỏi lính cũ (CHƯA CHẠY TRONG GAME)
- Long Swordsman, Paladin, Militia, Man-at-Arms, Cavalier đã bị loại khỏi Human và Nomad nên không dùng giáp thử cho chúng nữa. Trả lại texture cũ cho `long_swordsman`, `paladin`. Bộ giáp `man_at_arms` là giáp của Swordman (Human), bộ `knight` là của Knight. `UnitArmorLayer.ARMORS` chỉ còn hai bộ này, cùng dùng texture `warrior` của Immersive Armors. Map Builder không thay đổi.

## v576 — Ram = Ravager vanilla (CHƯA CHẠY TRONG GAME)
- Đơn vị `battering_ram` (và `capped_ram`) vẽ bằng model và texture Ravager vanilla (`RavagerRamRenderer`, chép tư thế chân/đầu từ RavagerModel) thay cho xe ram gỗ. Tên hiển thị đổi từ Rhino Ram thành Ravager. Chỉ đổi hình và tên: máu, tốc độ, sát thương công trình và hộp va chạm 1,5x1,6 giữ nguyên.
- Sửa lỗi v575b: dấu `;` của `UnitArmorLayer.ARMORS` bị nằm trong chú thích nên không biên dịch.
- Chưa kiểm: Ravager phóng 1,0 (nhỏ hơn 1,95x2,2 của mob gốc) có lọt khỏi hộp va chạm, hoạt cảnh húc (chỉ há miệng), băng màu đội chưa có trên Ravager. Map Builder không thay đổi.

## v577 — Súng và tiếng súng của MusketMod (CHƯA CHẠY TRONG GAME)
- Ashigaru cầm model `musket`, Rocket Soldier cầm `blunderbuss` của MusketMod (MIT). Thay model súng tự làm trước đó (`human_musket`, `human_rocket_launcher` vẫn còn trong thư mục, không dùng nữa). Tiếng nổ chung `GENERIC_EXPLODE` đổi thành `musket_fire` / `blunderbuss_fire` ở bắn lính và bắn công trình.
- Chưa kiểm: hướng nòng súng trong tay (model dùng bảng display của MusketMod, bản ngắm), kích thước, âm lượng 0,9. Chưa dùng Spartan Weaponry (Apache-2.0). Test `gunAssetsArePresent`. Map Builder không thay đổi.

## v578 — Xoá hẳn đơn vị cũ và Rocket Soldier (CHƯA CHẠY TRONG GAME)
- Gỡ khỏi `UnitType`: Militia, Man-at-Arms, Long Swordsman, Cavalier, Paladin, Monk, Capped Ram, Onager, Rocket Soldier. Gỡ công thức huấn luyện Militia / Monk / Rocket Soldier, chỉ số cân bằng của Rocket Soldier, và 8 công thức thẻ triệu hồi tương ứng. Công thức thẻ Evoker / Field Medic dùng `minecraft:stick` thay `monk_staff` đã bị xoá (trước đó lỗi nạp công thức).
- Test dùng Swordman thay cho Militia. Giữ lại: item vũ khí / giáp / khiên của các đơn vị này (bộ giáp `man_at_arms`, `knight` vẫn dùng cho Swordman / Knight), chuỗi lang, và vài chuỗi id nằm trong bảng (UnitPop, BaseArmor, icon). Không ảnh hưởng chơi. `/aoe2 cheat spawnall` và `/aoe2chandung` chỉ còn đơn vị đang dùng. Map Builder không thay đổi.

## v579 — Raider cầm giáo, Axeman cầm battle axe (Spartan Weaponry) (CHƯA CHẠY TRONG GAME)
- Item mới `raider_spear` (SwordItem đá, chỉ số như stone_sword cũ) và `axeman_battleaxe` (AxeItem sắt, như iron_axe cũ); texture đá của Spartan Weaponry, model dùng bảng hiển thị gốc (giáo phóng khoảng 2 lần). Raider chuyển sang nhóm đòn đâm giáo trong `melee_poses.json`. Chỉ hai vũ khí này, theo yêu cầu.
- Chưa kiểm: kích thước / góc cầm giáo trên khung Illager, đuốc tay trái của Raider có vướng giáo không, animation đâm. Map Builder không thay đổi.

## v580 — Skin Illager Invasion, đổi tên hiển thị (CHƯA CHẠY TRONG GAME)
- Raider hiển thị là "Savager" (skin Savager của Illager Invasion); Mounted Crossbowman dùng skin Provoker; Evoker hiển thị là "Evoker" (skin Evoker vanilla như trước). Chỉ đổi tên hiển thị trong en_us.json, id nội bộ (`raider`, `evoker`) giữ nguyên.
- Chưa kiểm: skin có khớp khung Illager (UV 64x64 chuẩn), mũ / mũi có vướng giáp không. Map Builder không thay đổi.

## v581 — Mounted Crossbowman hiển thị là "Provoker" (CHƯA CHẠY TRONG GAME)
- Theo tên gốc của Illager Invasion (skin Provoker). Chỉ đổi tên hiển thị trong en_us.json; id `mounted_crossbowman` giữ nguyên. Map Builder không thay đổi.

## v582 — The Horde dùng texture vanilla (như Reign of Nether) (CHƯA CHẠY TRONG GAME)
- Bật bởi `ClientConfig.VANILLA_UNIT_TRIAL` (mặc định true; tắt thì về skin GPT cũ). Tham chiếu texture của Minecraft, không sao chép file.
- Husk -> `zombie/husk.png`, Zombie Brute và Zombie Worker -> `zombie/zombie.png` (khung Zombie giữ nguyên). Skeleton Archer -> `skeleton/skeleton.png` trên khung Skeleton (64x32). Witch -> `witch.png` trên khung Witch (đầu / mũ / mũi vanilla + hai tay thẳng thêm). Slime, Spider, Cave Spider, Creeper -> texture vanilla trên khung cũ.
- Corpse Wagon giữ model riêng. Icon / chân dung UI của Horde chưa đổi (VanillaIcons vẫn dùng ảnh cũ).
- Chưa kiểm: khung Skeleton / Witch có khớp tư thế đánh và cầm cung, mũ Witch, Slime nhỏ. Map Builder không thay đổi.

## v583 — Zombie Brute to hơn và có giáp nặng (CHƯA CHẠY TRONG GAME)
- Brute vẽ to 1.25 lần (hitbox giữ nguyên 0.6x1.95) và có bộ giáp mới `zombie_brute_*` (giáp `heavy` của Immersive Armors, GPL-3.0). Giáp vẽ bằng lớp giáp cũ trên khung Zombie, đội màu nhuộm vào lớp nền trong suốt.
- Chưa kiểm: giáp có hiện đúng trên khung Zombie, kích thước so với hitbox, chỉ số giáp thực tế (chỉ số trận vẫn lấy từ Balance). Map Builder không thay đổi.

## v584 — Zombie Brute cầm Warhammer (Spartan Weaponry) (CHƯA CHẠY TRONG GAME)
- Item `brute_warhammer` (AxeItem sắt, chỉ số như iron_axe cũ), texture `iron_warhammer` + bảng hiển thị của Spartan Weaponry (Apache-2.0). Chỉ một vũ khí này, theo yêu cầu. Chưa kiểm: kích thước / góc cầm trên khung Zombie phóng 1.25, animation đánh. Map Builder không thay đổi.

## v585 — Mounted Catapult và Corpse Wagon to hơn (CHƯA CHẠY TRONG GAME)
- `SiegeRenderer.scale`: Mounted Catapult (id mangonel) và Corpse Wagon vẽ x1.4; hitbox 1.5 giữ nguyên. Chưa kiểm: tỉ lệ có hợp, hitbox có thấp hơn hình, bóng đổ. Map Builder không thay đổi.

## v586 — Nomad đúng bản vẽ vanilla khi spawn bằng cheat, nỏ dùng texture vanilla (CHƯA CHẠY TRONG GAME)
- `UnitArt.of`: nếu civ của lính không có bản vẽ cho id đó thì tìm ở phe khác (Nomad, Horde, Human). Trước đây lính Nomad spawn bởi `/aoe2 cheat spawnall` mang civ của người chơi (Human) nên rơi về skin cũ. Một số id dùng chung giữa phe (militia, man_at_arms, monk) vẫn ưu tiên civ thật của lính.
- Mọi model nỏ của lính (`*_crossbow*.json`) đổi texture sang `minecraft:item/crossbow_*` (tham chiếu, không sao chép). Musketeer (ashigaru) đã dùng `mm_musket` của MusketMod từ v577 (kiểm tra file, chưa kiểm trong game). Map Builder không thay đổi.

## v587 — Giọng mob vanilla cho từng quân, Slime nhảy khi di chuyển (CHƯA CHẠY TRONG GAME)
- `UnitVoices`: giọng (ambient / hurt / death) theo loại lính: Villager (Human, mặc định), Iron Golem, Pillager (Pillager, Mounted Crossbowman), Vindicator (Raider, Axeman), Evoker (Evoker), Ravager (Ram), Skeleton, Husk, Zombie (Brute), Witch, Slime (nhỏ có tiếng riêng), Spider / Cave Spider, Creeper. Máy công thành vẫn tiếng gỗ. Dùng event âm thanh vanilla, không sao chép file.
- Slime / Slime nhỏ: `MonsterUnitRenderer.scale` nhún nhảy theo vận tốc đi (nén lúc chạm đất, giãn khi bật lên); chỉ là hiệu ứng vẽ, hitbox không đổi.
- Animation đi bộ của các khung vanilla (Villager / Illager / Zombie / Skeleton / Witch / Spider...) đã là animation vanilla từ v574-v582; không có animation nào khác của RoN được sao chép (RoN dùng chính mob vanilla). Map Builder không thay đổi.

## v588 — Husk / Zombie Brute dùng skin vanilla bất kể civ của chủ (CHƯA CHẠY TRONG GAME)
- Kiểm tra lại v586-v587 phát hiện `vanillaZombieSkin` còn đòi civ Horde nên lính spawn bằng cheat dưới civ khác vẫn mang skin cũ. Đã bỏ điều kiện đó. Kiểm tĩnh: 23 UnitType đều có bản vẽ hoặc renderer riêng; 36 model nỏ hợp lệ, dùng texture `minecraft:item/crossbow_*`. Map Builder không thay đổi.

## v589 — Slime nhảy thật như vanilla (CHƯA CHẠY TRONG GAME)
- `SlimeHopControl` thay MoveControl của Slime / Slime nhỏ: chạm đất chờ 3 tick rồi `jump()`, chỉ tiến khi ở trên không (như SlimeMoveControl vanilla), tốc độ trên không nhân 1.9 để bù thời gian đứng. Hiệu ứng vẽ chuyển sang nén / giãn theo vận tốc dọc thật (bỏ hiệu ứng giả của v587).
- Rủi ro chưa kiểm: tốc độ trung bình, pathfinding qua bậc thềm, tấn công trong lúc nhảy (Slime không đánh khi đang bay?), chọn / đi theo nhóm. Chỉnh `GROUND_WAIT` và `AIR_BOOST` nếu chậm / nhanh. Map Builder không thay đổi.

## v590 — Horde: Zombie Worker đào vàng, Witch chỉ ném bình (CHƯA CHẠY TRONG GAME)
- Bỏ cơ chế Witch hút vàng (xoá `WitchDrain`); AI Horde luyện Witch như quân chiến đấu, không còn gửi ra mỏ vàng. Zombie Worker đào được vàng (giá vẫn 50, rẻ nhất) nhưng sức mang 60% (tối thiểu 4). Test `witchesDrainGold` đổi thành `witchNoDrainZombieMinesGold`. Chưa kiểm: tốc độ đào của Zombie Worker so với Peasant / Slave, Witch có còn bị AI cho đứng yên không. Map Builder không thay đổi.

## v591 — Witch ném bình như Reign of Nether (CHƯA CHẠY TRONG GAME)
- `WitchPotions`: Witch tự dùng (kiểu autocast của RoN, chưa có nút bấm / bật tắt): bình độc đọng (vũng 5 giây, 2.5 sát thương / giây lên kẻ địch trong bán kính 2.5, hồi 10 giây) vào mục tiêu đang đánh; bình hồi máu (+10 cho đồng minh quanh người trúng, hồi 12 giây) cho đồng minh dưới 60% máu trong 14 block; bình hồi phục đọng (vũng 1.5 máu / giây, hồi 15 giây) khi ≥3 đồng minh dưới 90% máu đứng gần nhau. Bình thật là bình nước không hiệu ứng, chỉ để có đường bay; hiệu ứng tính riêng sau 20 tick. Không có bình nước của RoN. Witch vẫn giữ đòn ném bình thường cũ.
- Chưa có: nút kỹ năng + tuỳ chọn tự dùng, Witch Hut không đổi. Test `witchThrowsPotions`. Map Builder không thay đổi.

## v592 — Peasant (Human) dùng skin Villager vanilla (CHƯA CHẠY TRONG GAME)
- `UnitArt.villagerSkin`: Human -> `minecraft:textures/entity/villager/villager.png` (khung Villager vanilla, không áo nghề) khi `VANILLA_UNIT_TRIAL` bật; tắt thì về skin GPT cũ. Slave (Nomad) giữ nguyên. Map Builder không thay đổi.

## v593
- Nomad Slave dùng skin Pillager lumberjack (remap UV sang khung Villager). Chưa chạy trong game: kiểm tra mắt/mũi khớp, tay thẳng.

## v594
- Icon đơn vị Human/Nomad/Horde dùng chân dung render (textures/gui/portrait, 24 ảnh, đã bỏ ô xanh); Slave/Zombie Worker và đơn vị thiếu ảnh giữ icon mặt cũ. Chưa chạy game: kiểm tra kích thước/độ rõ ở thanh huấn luyện và bảng thông tin.

## v595
- Horde: Zombie vanilla (id `zombie`) là tier 1 ở Barracks (50 vàng, 1 chỗ ở, tuổi 0); Husk lên tier 2 (tuổi 1). Zombie Worker vẽ bằng khung + skin Zombie Villager vanilla.
- Skeleton Archer cầm cung vanilla `minecraft:bow`.
- Menu xây gộp 1 trang (bỏ nút Dân sự/Quân sự); Tường và Cổng ẩn khỏi menu (code vẫn còn, sẽ xoá riêng); tháp chỉ 1 ô: Watch -> Guard (sau tech guard_tower) -> Keep (sau tech keep).
- Chưa chạy game: kiểm tra Zombie Worker (nhất là mũ/tóc, tay), cung vanilla kéo dây, menu xây.

## v596
- Khôi phục Rocket Soldier (`rocket_soldier`) ở Barracks Human, tier 2 (180 vàng + 70 gỗ, 3 chỗ ở): cầm Blunderbuss của MusketMod (MIT, đã ghi CREDITS), tiếng bắn blunderbuss_fire. Skin Villager "toolsmith" (bản vanilla) + giáp Rocket Soldier cũ.
- Chưa làm: đạn pháo hoa vanilla (hiện vẫn là đạn súng như Musketeer, sát thương Siege 9).

## v597
- Horde bỏ Stable và University khỏi danh sách công trình (chỉ nâng cấp nhện để đơn vị cưỡi, như RoN: chưa làm). Human vốn đã không có Battering Ram / Mounted Catapult (danh sách loại trừ của Human chứa chúng), không đổi.
- v598: sửa test hordeFactionIsConsistent (Horde không còn stable/university).

## v599
- Horde, theo RoN: nghiên cứu "Spider Jockeys" ở Swamp Nest (age 1, 200 gỗ + 150 vàng, 100 s) mở đơn vị Spider Jockey (Skeleton Archer cưỡi Spider): 190 vàng + 40 gỗ, 2 chỗ ở, 28 s, máu 30, tốc 0.30, bắn cung vanilla tầm 20 (xuyên, giáp nhẹ). Cân bằng thô: ≈ Skeleton (70) + Spider (110) cộng phí cưỡi; chưa chơi thật.
- Vẽ: một thực thể (khung Spider vanilla + Skeleton vanilla ngồi trên lưng, cung vanilla trong tay). Chưa chạy game: kiểm tra độ cao ngồi, tay cầm cung, hitbox 1.2x1.8, nút nghiên cứu ở Swamp Nest.

## v600
- Icon công nghệ: Horde dùng vật phẩm vanilla (Rotten Flesh, Wither Rose, Stone Axe, Bone Block, Spider Eye); xoá 112 ảnh GPT cũ (gui/horde/tech, gui/tech, gui/nomad/technology): Human và Nomad vốn đã dùng vật phẩm vanilla, phần lớn ảnh đó là công nghệ không còn trong game. Chưa chạy game: xem icon trong menu nghiên cứu.

## v601: Elves (xem trước)
- Thêm 2 đơn vị Elf Warden (kiếm sắt) và Elf Ranger (cung vanilla), skin Wood Elf / Woodland Elf đổi sang tay thường 64x64. Chỉ có trứng và Summon Card, chưa có phe, công trình hay nghiên cứu.
- Chưa chạy trong game: skin trên khung Zombie có khớp tay/chân không, cung kéo có đúng tư thế không.

## v602: xoay công trình bằng con lăn (như RoN)
- Đang đặt công trình (chế độ RTS): cuộn lên xoay thuận 90 độ, cuộn xuống xoay ngược; Ctrl + con lăn vẫn zoom camera; phím R vẫn xoay. Tường không xoay.
- Chưa chạy trong game: cần thử bản xem trước xoay đúng chiều và camera có còn zoom bình thường khi không đặt công trình.

## v603: Wolf (Human tier 1, Barracks)
- Wolf: 60 vàng, 1 chỗ ở, máu 12, tốc độ 0.40 (nhanh nhất lính thường), sát thương nhỏ 1.2. Khung Wolf vanilla (WolfUnitModel dựng lại từ ModelLayers.WOLF vì WolfModel vanilla đòi thực thể Wolf), texture vanilla, tiếng Wolf vanilla. Nomad và Horde không có.
- Chưa chạy trong game: Wolf chạy / đầu xoay / đuôi đúng chưa, kích thước hitbox 0.6 x 0.85, chân dung chưa có (dùng icon mặc định). Cơ chế "dò" hiện chỉ nhờ tốc độ, chưa có tầm nhìn riêng.

## v604: giọng nói theo phe
- Human: toàn bộ tiếng Villager (trừ Wolf = tiếng Wolf; Iron Golem cũng dùng tiếng Villager theo yêu cầu). Nomad: họ Illager (cung / nỏ / Slave = Pillager, cận chiến = Vindicator, Evoker / Field Medic = Evoker, Ram = Ravager). Horde: tiếng mob gốc từng con, Zombie Worker = Zombie Villager. Lính chưa rõ phe giữ bảng cũ theo id.
- Chưa nghe trong game: cần thử từng phe có đúng giọng không (ambient mỗi ~16 giây khi không có mục tiêu).

## v605: Bombard Cannon dùng model Wagon Cannon (Mr.Chilly)
- Thay model Bombard Cannon (Human) bằng Wagon Cannon: 98 cube, texture 128x128 riêng (`wagon_cannon.png`), bánh xe quay theo quãng đường, nòng giật lùi khi bắn. Không còn bánh nhỏ và cờ đội màu.
- Chưa xem trong game: hướng nòng (đã tính nòng ở -z = phía trước), kích thước so với lính, độ giật, bóng đổ, ảnh icon/portrait cũ vẫn là TNT.
- Giấy phép model chưa rõ (xem CREDITS.md).

## v606: Gyrodyne (Human, không quân, Siege Workshop)
- Mới: Gyrodyne lơ lửng 4.5 block trên mặt đất / mái nhà, bay thẳng (AirMoveControl, AirNavigation), bắn đạn tầm 18. Lính cận chiến, Monk và vũ khí công thành không nhắm được nó (AoeUnitEntity.canAttack / setTarget); lính tầm xa (cung, nỏ, súng) đánh được. UnitMoveGoal tính khoảng cách ngang cho không quân.
- GameTest mới: gyrodyneAirRules (luật nhắm, chỉ Human, có công thức), archerShootsAirUnit (cung thủ bắn trúng Gyrodyne lơ lửng).
- Chưa xem trong game: model vẽ đúng chưa (mặt UV tự do vẽ trực tiếp bằng quad, hướng nhìn / mặt bị lật / sáng tối), cánh quạt quay, độ cao lơ lửng có mượt không, bay qua công trình, hitbox 1.6 x 1.3 bị vẽ ở độ cao khác, chọn bằng chuột trong camera RTS, icon dùng mặc định, Gyrodyne tự đánh địch ở xa (AI), thẻ summon dùng ảnh tạm của Wolf.

## v607: Phantom (Horde, không quân, Crypt)
- Phantom: 85 vàng, 15 gỗ, 1 chỗ ở, Age 1, máu 14, tốc độ 0.38, đánh cận chiến 2.0. Khung, texture và tiếng Phantom vanilla (PhantomUnitModel dựng lại từ ModelLayers.PHANTOM: vỗ cánh, vẫy đuôi). Luyện ở Crypt, chỉ Horde. Dùng chung cơ chế không quân của Gyrodyne: lính cận chiến, Monk, công thành không nhắm được; lính tầm xa đánh được.
- Khác Gyrodyne: không quân cận chiến lao xuống ngang mục tiêu khi cách dưới 10 block ngang (AirMoveControl) để đánh được, rồi lại bay lên khi mất mục tiêu.
- GameTest mới: phantomAirRules.
- Chưa xem trong game: Phantom lao xuống / bay lên mượt không, vỗ cánh đúng, kích thước hitbox 1.0 x 0.6 so với model vanilla, mắt phát sáng (chưa có layer), cánh nghiêng theo hướng bay (chưa có), thẻ summon dùng ảnh tạm.

## v608: Witch giống hệt Witch vanilla / Reign of Nether
- Witch không còn cầm vật phẩm trên tay (trước đây cầm `witch_flask` nên nhìn lạ, nhất là ở chân dung). Bình ném vẫn là đạn bay ra như cũ.
- Luôn dùng texture và khung Witch vanilla (không còn nhánh skin atlas Villager): đầu, mũ, mũi, thân, chân và hai tay khoanh trước ngực như vanilla (`ArtModels.witchRoot` giữ part "arms" của model Witch, hai tay giả ẩn để AoeUnitModel không lỗi).
- Chưa xem trong game: mũ và mũi đúng chỗ, tay khoanh có theo thân khi quay / đi không, chân dung Witch, tư thế khi ném bình (không còn vung tay, chỉ đứng và bình bay ra), có bị mất khung trả về zombie không (nếu có sẽ thấy dòng `[aoe2] không ghép được khung Witch` trong log).

## v609: bộ đọc .litematic + bản nháp công trình Nether (chưa nối vào game)
- `tools/import_litematic.py` đọc .litematic, bỏ khối nền / địa hình, dời công trình về góc, cắt lớp theo bảng, ghi JSON (cùng định dạng data/aoe2/buildings) và ảnh xem trước ba góc vào `tools/art_nether/`. Không thay đổi code game, Map Builder không thay đổi.
- Bản nháp: flame_spire 11x13x11 (Torch bỏ 2 lớp thân, lõi trống), hoglin_stable 18x10x19 (lõi trống), nether_house 13x13x9 (lõi đang bị khối chiếm, cần mở lối / dọn trước khi dùng).
- Chưa làm: Civ Nether, khung Building riêng cho Nether, vùng chuyển đổi khối Nether, dặm lại ô lõi và blue_wool, nhìn thử trong game.

## v610: Hoglin Stable bản thu gọn (bản nháp, chưa nối vào game)
- Dùng bản Compact 16x15x17 (chỉ bỏ nền viền): sau khi bỏ địa hình còn 16x10x17, 510 khối, lõi (8,0,8) trống. Nhỏ hơn bản trước 18x10x19 và nằm trong trần 19x19 đã đề xuất. Chưa nối vào game, Map Builder không thay đổi.

## v611: ba Portal Nether (bản nháp, chưa nối vào game)
- `tools/import_litematic.py` nhập thêm `portal_basic` (5x7x8, 88 khối), `portal_red` (Crimson) và `portal_blue` (Warped) (8x7x7, 132 khối mỗi bản, sau khi bỏ nylium / netherrack nền). Chuyển cho 1.20.1: `iron_chain` (tên từ 1.21.9) -> `chain`; `nether_portal` -> `purple_stained_glass` (khối portal thật dịch chuyển lính sang Nether).
- Cả ba đều có ô lõi (giữa mặt nền) bị khối chiếm: cần quyết cách xử lý (đổi ô lõi thành khối không cản, dời công trình, hoặc cho phép lõi nằm trong khung cổng) trước khi đặt `blue_wool`. Chưa nối vào game, Map Builder không thay đổi.

## v612 (chưa chạy trong game, CI chỉ biên dịch + GameTest)
- Đổi tên hiển thị: Human→Villager, Nomad→Illager (id nội bộ `human`/`nomad` giữ nguyên).
- Gỗ/vàng thu hoạch x3 (cây 15, quặng vàng 30, bãi tài nguyên x3); icon HUD: oak log + raw gold.
- Cầu (Bridge, 3x9, dùng chung mọi phe): đặt được trên nước, đóng cọc gỗ. Chưa kiểm tra: kéo thả nối nhiều đoạn, đặt trên nước sâu.
- Villager ngồi lái Gyrodyne (chỉ hình ảnh); vị trí ghế/tỉ lệ cần chỉnh sau khi xem trong game.

## v613 Airship (chưa chạy trong game)
- Illager huấn luyện Airship ở Siege Workshop (200 vàng/120 gỗ, pop 4). Bay chậm (0,14), thả TNT khi tới ngay trên mục tiêu: chỉ sát thương, KHÔNG phá khối; Pillager ngồi trên bắn tên tự vệ (≤14 block).
- Cần kiểm tra: model/khí cầu đúng hướng và màu; tỉ lệ (scale 2.0); vị trí ghế Pillager; bom rơi đúng chỗ, TNT không phá block; hover; đánh công trình khi được lệnh.

## v614 (từ log người chơi, chưa chạy trong game)
- AI đặt công trình: vùng chồng chéo giờ kéo dài hết chiều cao (như RoN), AI né cây (thân + lá) quanh nền.
- Witch: không còn đòn đánh thường (hết "ném vũ khí lỗi"), chỉ ném bình như RoN; mũ không còn vẽ hai lần (lệch).
- Bỏ nút Farm cũ cạnh lưới xây.
- Thợ chặt: hết cây quanh khu làm việc thì tự tìm cây gần nhất (bán kính 20 quanh dân, rồi 32 quanh khu) thay vì đứng yên.
- Thêm model spawn egg Airship + icon GUI Airship/Gyrodyne (log báo thiếu).

## v615 (chưa chạy trong game)
- Swordman / Knight / Cavalier / Paladin của Villager mặc skin Villager Knight theo màu đội (xanh dương, đỏ, xanh lá, tím); màu khác giữ skin cũ. Cần xem: màu theo đội đúng không, skin khớp khung Villager và áo giáp, đầu / mũ.

## v616 Nether bước 1 (làm dở, chưa chạy trong game)
- Thêm phe `nether` (playable=false, chọn tay được): công trình trung tâm là Nether Portal (mẫu `town_center_nether.json`, khung Town Center 11x12x11, cổng nether brick trên sân blackstone, ô lõi để trống), thợ là "Piglin Laborer" (tạm dùng khung Villager, chưa có model Piglin). Chỉ có Portal, Villager, House, Lumber Camp, Bridge.
- Cần xem: Portal có hiện đúng khi bắt đầu trận, lõi đặt ở đâu, thợ nộp tài nguyên vào Portal, civ có xuất hiện trong chọn phe.
- Lưu ý: tools/gen_civs.py đã lỗi thời so với Civ.java (đã sửa tay nhiều lần); đừng chạy lại.

## v617
- Them cong trinh Portal rieng cho Nether (5x7x8, 100 go): diem nop go + vang. Town Center Nether doi ten Central Portal. Chua chay trong game.

## v618
- Khung 10 đơn vị Nether (Grunt, Headhunter, Marksman, Brute, Hoglin, Hoglin Rider, Wither Skeleton, Blaze, Ghast, Magma Cube): chỉ số + tên + trứng/thẻ. Chưa có công trình luyện. Render: Wither Skeleton/Blaze/Ghast dùng model vanilla; còn lại tạm khung dân làng. Chưa chạy trong game.

## v619
- Central Portal (Town Center Nether) dùng mẫu Nethergate Dark Nether 16x20x15 (Building.CENTRAL_PORTAL, đổi khối nether_portal -> kính tím). tools/import_schem_one.py đọc một .schem. Chưa chạy trong game; giấy phép mẫu chưa xác nhận.

## v620
- Mô tả công trình (tooltip menu xây) + dòng "Credit:" nguồn model/texture/skin cho đơn vị và công trình có tài nguyên ngoài. Chưa chạy trong game. Công trình nhập từ bộ riêng của dự án (Human/Nomad/Horde) chưa có credit vì chưa ghi nguồn.

## v621
- Nether theo RoN: Military Portal huấn luyện hầu hết quân (Headhunter, Marksman, Brute, Hoglin, Hoglin Rider, Wither Skeleton, Blaze, Ghast, Magma Cube); Central Portal huấn luyện Laborer + Grunt. Fortress (mẫu Nether Castle V3) là công trình Age 2, chưa có công nghệ. Chưa chạy trong game.

## v622
- Nether nối nốt: Hoglin Stable (mở Hoglin Rider), Flame Spire (mở Ghast), Nether House (+10 dân số), Warped Portal (nhà ở), Fortress mở Wither Skeleton; Age Hellfire/Infernal; Charred Axes / Gilded Picks (+25
## v622
- Nether nối nốt: Hoglin Stable (mở Hoglin Rider), Flame Spire (mở Ghast), Nether House (+10 dân số), Warped Portal (nhà ở), Fortress mở Wither Skeleton; Age Hellfire/Infernal; Charred Axes / Gilded Picks (+25 phần trăm). Chưa có NetherZone (vùng nền), chưa chạy trong game.

## v623
- NetherZone: Central Portal mở vùng Nether bán kính 6, lớn dần tới 30 (1 block mỗi 5 giây), mặt đất đổi sang netherrack / soul sand / blackstone...; công trình Nether (trừ Central Portal, Portal nhỏ, Bridge) chỉ xây trong vùng của chủ (thông báo message.aoe2.building.nether_zone). Chưa trả đất khi Central Portal bị phá; RTS preview chưa biết luật (server từ chối khi đặt).
- Model: Piglin (Grunt, Headhunter, Marksman, Brute) dùng khung Piglin vanilla; Hoglin, Hoglin Rider (Piglin Brute ngồi trên lưng, độ cao chưa kiểm), Magma Cube dùng khung vanilla dựng lại; tiếng riêng cho Nether.
- Biểu tượng phe: Illager = mặt Vindicator, Nether = mặt Piglin Brute (vẽ thật bằng model vanilla lúc chạy). Icon đơn vị Nether = mặt mob + huy hiệu vũ khí. Chưa chạy trong game.
- Kiểm tra trong game: dựng Central Portal bằng /cheat rồi xem vùng lớn dần; đặt Military Portal ngoài vùng phải bị từ chối.

## v624
- Piglin Laborer dùng khung và skin Piglin vanilla (VillagerRenderer, civ nether). Chưa chạy trong game: xem tay cầm dụng cụ có đúng chỗ không.

## v625
- Piglin Laborer dùng skin Zombified Piglin (cùng khung Piglin) để phân biệt với Grunt / lính Piglin. Chưa chạy trong game.

## v626
- Dân kinh tế của Nether đổi tên thành "Zombified Piglin" (đúng tên vanilla, đã dùng skin Zombified Piglin từ v625). Mọi mô tả công nghệ / công trình đổi theo.

## v627
- Sửa mô tả Zombified Piglin: luyện ở Central Portal, nâng cấp thu hoạch nghiên cứu ở Nether Portal.

## v628
- Khung chú thích kiểu Reign of Nether (ScrollTip.render): nền tối mờ + viền gradient vẽ bằng fill (không dùng ảnh), đường kẻ ngang sau tên và giữa khối mô tả / mạnh-yếu / credit. Vẫn cuộn bằng con lăn. Chưa làm: chân khung có icon chỉ số. Chưa chạy trong game: xem chữ có tràn khung, đường kẻ có đúng chỗ, tooltip có bị che bởi nút.

## v629
- Icon mặt kiểu RoN, không vẽ model 3D mỗi khung hình: biểu tượng phe Illager (mặt Vindicator) và Nether (mặt Piglin Brute), icon đơn vị Nether (Zombified Piglin, Grunt, Headhunter, Marksman, Brute, Hoglin, Hoglin Rider, Wither Skeleton, Blaze, Ghast) cắt thẳng từ skin vanilla lúc chạy (đã dùng sẵn cơ chế drawFace của mod). Magma Cube vẫn dùng mặt vẽ live. Vị trí cắt (mũi Piglin, mặt Hoglin, Ghast) chưa kiểm trong game, có thể lệch vài điểm ảnh.

## v630
- Gloom của The Horde (cảm hứng từ Night Source của Reign of Nether, thiết kế lại vì ván luôn ban ngày): Town Center (bán kính 24) và Crypt (40) của Horde tạo vùng; lính Horde của chủ trong vùng +10% tốc độ, hồi 1 máu / 8 giây; ngoài vùng -1 giáp (không slow, không cháy). Vùng không cộng dồn, mất khi công trình nguồn bị phá. Dân làng không bị ảnh hưởng. Vòng linh hồn ở mép vùng. Mới qua GameTest hordeGloomRules, chưa chạy trong game. Lưu ý: thuộc tính giáp của Minecraft không xuống dưới 0 nên lính vốn 0 giáp không bị phạt thật.
- Kiểm tra trong game: dựng Crypt / Town Center Horde, xem vòng hạt linh hồn, kéo lính ra xa rồi xem tốc độ giảm.

## v631
- Gloom: phạt ngoài vùng giờ có tác dụng thật: -1 giáp được trừ trực tiếp trong ArmorEvents (giáp có thể âm, tăng sát thương nhận), không phụ thuộc giới hạn >= 0 của thuộc tính giáp Minecraft.
- Tiếng xác nhận khi chọn / ra lệnh (CommandScreen.playSelectVoice, ModNetwork) dùng UnitVoices.ack: giọng của chính đơn vị theo phe (Human = Villager, Nomad = Illager, Horde = mob gốc, Nether = Piglin...), máy công thành = gỗ. Trước đây luôn Pillager (lính) / Villager (ra lệnh). Chưa chạy trong game.

## v632
- Stray (Horde): đơn vị riêng song song với Skeleton Archer (không thay thế), luyện ở Barracks (Age 1). Khung Skeleton + texture Stray vanilla (không có lớp áo overlay), tiếng Stray vanilla. Đạn làm chậm: Slowness II 2 giây (StrayEvents, chỉ đạn của Stray). Số liệu nháp: 85 gỗ/vàng theo bảng Balance, 13 máu, 1,8 sát thương xuyên, tầm 20. Mới qua GameTest strayRules, chưa chạy trong game.
- Kiểm tra trong game: bắn Stray vào lính địch phải thấy chậm lại; icon mặt Stray; Stray có hiện trong menu Barracks của Horde.

## v633
- Dark Tower (Nether, tên RoN là Bastion): tháp phòng thủ 11x18x11 từ mẫu Dark Wizard Tower (schem bạn gửi, đã đổi nether_portal thành kính tím). Tự bắn trong 28 block (7 sát thương, hồi chiêu 36 tick), garrison 5 người (hồi máu như tháp khác), 1800 máu, mở ở Age 1, giá 175 gỗ + 50 vàng. Phải nằm trong vùng Nether. Số liệu nháp, mới qua GameTest darkTowerRules. Chưa làm: 3 nâng cấp kiểu RoN (Brute Shields, Greedy Tridents, Cleaving Flails), đạn lửa riêng, tường / cổng Nether.
- Kiểm tra trong game: mẫu 11x18x11 có vừa chỗ không, ô lõi, tháp có bắn, lính vào garrison được.

## v634
- Tháp theo kiểu Reign of Nether: tháp KHÔNG tự bắn, chỉ bắn khi có lính tầm xa garrison bên trong (tối đa 5, mỗi lính tầm xa bên trong = 1 mũi tên, tối đa 5 mũi; dân làng KHÔNG tính ở tháp, vẫn tính ở Town Center). Tháp trống hoặc chỉ có dân làng thì vô hại, nên không còn trò đẩy tháp sát nhà đối phương.
- Mỗi phe chỉ còn một tháp: Villager (human), Illager (nomad), Horde = Watch Tower (Horde được thêm Watch Tower, vốn chưa có); Nether = Dark Tower. Guard Tower và Keep bị bỏ khỏi Human / Nomad, xoá hai tech University guard_tower và keep. Watch Tower tăng máu lên 1500 (giáp 2 / 8) vì là tháp duy nhất, đạn 6 sát thương.
- Test mới: watchTowerShootsEnemy / darkTowerShootsEnemy (có Pillager), emptyTowerHoldsFire, emptyDarkTowerHoldsFire, villagerOnlyTowerHoldsFire, singleTowerPerCiv. Mẫu khối (enum Building, template) của Guard Tower / Keep còn trong mã nhưng không phe nào xây được. Chưa chạy trong game.
- v634 (sửa): CI đầu fail vì công thức "DPS / sát thương mũi tên" làm 1 Pillager (DPS 2,2) ra 0 mũi tên với sát thương 6. Tháp giờ tính MỖI lính tầm xa = 1 mũi (Garrison.extraArrows withVillagers=false); Town Center giữ công thức DPS cũ. Test tháp dùng cặp chủ riêng (slot 30..39) để tháp của test khác không bắn nhầm.
- v634 (sửa 2): archerShootsAirUnit từng dựa vào việc test tháp cũ đặt Stance ENEMY cho slot 1 / 2; test tháp giờ dùng slot riêng nên test này tự đặt stance.
- v634 (sửa 3): archerShootsAirUnit / cavalryBeatsCrossbow nhạy với bố cục các test chạy song song (cung thủ bỏ mục tiêu để đuổi DummyTarget của test bên cạnh). Test mới của v634 (darkTowerShootsEnemy, 3 test tháp trống, singleTowerPerCiv) chạy ở batch riêng "v634_towers" để không làm xê dịch bố cục batch mặc định.
- v634 (sửa 4): archerShootsAirUnit dùng stance DEFENSIVE (giữ mục tiêu Gyrodyne được chỉ định) thay vì AGGRESSIVE, vì AGGRESSIVE làm cung thủ chạy đi bắn DummyTarget của test bên cạnh (chẩn đoán CI: target=DummyTarget, khoảng cách 12,3).

## v635
- Icon Magma Cube (Nether): ghép lúc chạy từ chính texture vanilla `entity/slime/magmacube.png` (không đóng gói gì của Mojang): nền 8x8 đỏ sẫm từ thân (8,8) + 2 mắt (cam ở (33,18) / (37,18), vàng ở hàng 27), thay cho render 3D. RoN không cắt lúc chạy mà dùng ảnh dựng sẵn `mobheads/magma_cube.png`; ảnh đó không được chép sang. Toạ độ lấy từ texture 1.17.1, chưa xem trong game 1.20.1: nếu mắt lệch thì chỉnh case MAGMA trong VanillaIcons.drawFace.

## v636
- HUD đổi sang kiểu vanilla / RoN đơn giản: `HudSkin.panel` = nền tối bán trong suốt + viền tím nhạt như tooltip Minecraft (cùng tông ScrollTip); `HudSkin.button` = nút xám kiểu Minecraft (viền đen, sáng trên-trái, tối dưới-phải; rê chuột ngả xanh, bấm lõm xuống). Vẽ bằng màu, không dùng ảnh nâu cũ (ảnh textures/gui/hud còn trong repo nhưng không còn được panel/button dùng). Mới qua biên dịch CI, chưa xem trong game; chỉnh màu ở HudSkin nếu thấy chưa hợp. Ảnh nút cũ nằm trong HUD có thể cần bỏ nền nâu nếu icon có sẵn khung riêng.

## v637
- Lobby, popup chọn phe, màn chọn phe (CivSelectScreen) và thông tin phe (CivInfoScreen) bỏ nền nâu, dùng HudSkin.panel (nền tối + viền tím nhạt kiểu tooltip Minecraft) như HUD v636; ô chọn dùng tông xanh tím, chữ phụ đổi từ nâu be sang xám nhạt. Chữ tiêu đề vẫn vàng (E9C46A). Chỉ đổi màu và khung, không đổi bố cục. Mới qua biên dịch CI, chưa xem trong game; chỉnh ở LobbyScreen / CivSelectScreen / CivInfoScreen nếu thấy chưa hợp.

## v638
- Sửa từ latest.log của bạn: (1) central_portal.json có 4 block đầu lâu Wither Skeleton dùng thuộc tính `powered` không tồn tại ở 1.20.1 nên bị bỏ khi dựng: đã bỏ `powered=...`; (2) Dark Tower thiếu icon (`textures/gui/bicon/dark_tower.png` FileNotFound): dùng icon vật phẩm vanilla (Soul Lantern) như các công trình Nether khác; (3) tên dân làng: Human "Peasant" -> "Villager", Nomad "Slave" -> "Pillager" (đúng skin đang dùng). Cảnh báo khác trong log (texture thiếu của zombie_brute_*#inventory, goat horn sound, texture war_engineer_helmet_overlay 120x120) chưa sửa, không ảnh hưởng chơi.
- Test mới templatesParseAndWorkerNames: mọi palette trong data/aoe2/buildings/*.json phải parse được bằng BlockStateParser.

## v639
- Sửa test `templatesParseAndWorkerNames` (bỏ qua JSON không có palette).
- RtsUse không còn từ chối khi người chơi cách điểm bấm > 160 block (camera sát biên bản đồ không kéo được người chơi lại gần); danh sách hitbox gửi cho client tăng 400 → 1500.
- Wolf có icon riêng (xương) thay vì thẻ evoker.
- Chưa chạy trong game; nguyên nhân gốc của lỗi "không select được gần border" chưa xác nhận bằng log.

## v640
- Icon đơn vị của Villager / Illager / Horde chuyển sang mặt cắt thẳng từ skin vanilla (villager, pillager, vindicator, evoker, zombie_villager, zombie, husk, skeleton, stray, witch, creeper, spider, cave_spider, slime, iron golem) + huy hiệu vật phẩm, giống Nether. Chân dung PNG cũ tắt bằng `USE_PORTRAITS=false`. Zombie Brute vẫn dùng skin của mod.
- Chưa chạy game: cần xem mắt thật Witch (mũi) và Slime (lớp vỏ) có cắt đúng không.

## v641
- Rocket Soldier đổi huy hiệu sang Fire Charge, Musketeer (Ashigaru) sang Crossbow để dễ phân biệt. Chưa chạy game.

## v642
- Tech Siege Ordnance đổi icon từ TNT sang Piston (TNT chỉ còn dành cho Bombard Cannon). Chưa chạy game.

## v643
- Vùng Nether: Central Portal có sẵn (không đi qua BuildingPlacement) trước đây không đăng ký vùng nên mọi công trình Nether bị từ chối "nether_zone". Nay `NetherZone.heal` đăng ký bù khi kiểm luật và mỗi 5 giây; thêm vòng lửa linh hồn ở mép vùng. Test `netherZoneHealsExistingPortal`. Chưa chạy game.

## v644
- Gloom của Horde: Town Center / Crypt có sẵn không đăng ký vùng (cùng lỗi Nether v643) nên lính Horde bị trừ giáp suốt; thêm `GloomZone.heal`. Vòng khói chỉ hiện cho người chơi Horde. Test `gloomHealsExistingTownCenter`. Chưa chạy game.

## v645
- Kỵ binh đang cưỡi: tầm đánh tăng thêm 0,8 block (giả thuyết cho test chập chờn cavalryBeatsCrossbow: ngựa lượn ở cách 3,3-4 block, meleeHits=0). Chưa chạy game.

## v646
- Gloom của Horde nay làm tối mặt đất (podzol / đất thô / sỏi) trong vùng để thấy được từ camera RTS; NetherZone nhận thêm sa thạch / tag cát-đất; RtsPlace/RtsWall bỏ giới hạn 160 block; thêm log `Nether zone opened`, `nether_zone refused`, `Gloom zone opened` để dò lỗi lần sau. Chưa chạy game.

## v647
- Hai test mô phỏng thật: `netherStartBaseOpensZoneAndConverts` (dựng Central Portal bằng buildInstantly như điểm xuất phát, kiểm vùng, đổi cát, luật xây) và `gloomDarkensGround`. Chưa chạy trên client.

## v649
- Nguyên nhân thật của "Nether không xây được": vùng Nether bắt đầu bán kính 6 nhưng Central Portal rộng 16x15 nên cả vùng nằm dưới chân công trình. Nay bán kính đầu 18, tối đa 40, lớn thêm 1 block mỗi 3 giây. Hai test v646 sửa lại để dùng mặt đất thật của thế giới thử nghiệm (khu test nằm sâu dưới mặt đất nên getHeight trả về mặt đất ở trên). Chưa chạy client.

## v650
- Vùng Nether theo cơ chế RoN: bán kính 12 -> 30 (0,4 block/giây), đổi đất ngẫu nhiên dần (gần tâm nhanh hơn, chỉ mặt đất), luật xây theo nền (trên 80% cột nền là khối Nether), ghi khối gốc và trả đất khi Central Portal bị phá. Tests: netherStartBaseOpensZoneAndConverts, netherZoneHealsExistingPortal, netherZoneRestoresGround. Chưa chạy client.

## v651
- Đêm cục bộ của Horde như RoN: server gửi vùng Gloom (GloomSync), client trượt giờ về nửa đêm khi camera RTS ở trong vùng +6 block, ra khỏi vùng thì về trưa; không có vùng nào thì vanilla. Không dùng mixin (chỉnh giờ ở cuối mỗi tick client, sau khi gói giờ của server đã xử lý). Test `localNightSteps` chỉ kiểm tính toán; độ sáng thật chưa chạy client.

- v652: sửa lỗi biên dịch của v651 (instanceof thừa trong LocalNight).

## v653
- Chạy lại CI 4 lần cùng một bản (v652): netherZoneRestoresGround / netherZoneHealsExistingPortal lỗi chập chờn (2/4). Nguyên nhân là test: mặt đất thế giới thử nghiệm đổi theo vị trí lưới (cây, nước, cát) và lõi mồ côi từ test trước bị heal đăng ký lại. Đã làm phẳng nền trước và dọn lõi sau.

## v654
- HUD nhỏ hơn ở camera RTS: tùy chọn "RTS HUD size" (GUI scale tối đa 2/3/4, mặc định 2, 0 = giữ của người chơi) trong cài đặt; HudScale hạ GUI scale khi vào camera RTS và trả lại khi rời. Bảng mô tả (ScrollTip) rộng tối đa 200 và cao tối đa 55% màn hình, dài hơn thì cuộn. Chưa chạy client.

## v655
- Khung ô HUD đổi sang kiểu ô vật phẩm vanilla (xám, viền sáng/tối), rê chuột thì phủ trắng mờ.
- Icon công trình dùng block vanilla (không dùng ảnh thu nhỏ). Chưa chạy trong game.

## v656
- Khung ô HUD dùng khung thanh nhanh (hotbar) vanilla thay vì ô túi đồ; chọn/rê chuột dùng khung chọn trắng. Chưa chạy trong game.

## v657
- Creeper có nút Detonate (RTS, hàng nút dưới cạnh Plant): tự châm ngòi, nổ sau 1,5 giây. GameTest creeperDetonateOrder. Chưa chạy trong game.

## v658
- Bảng lệnh lính (UnitOrderScreen) của Creeper có nút Detonate cạnh Disband; áp cho cả nhóm nếu bật chọn nhóm. Chưa chạy trong game.

## v659
- Icon nút Detonate đổi sang vật phẩm vanilla Flint and Steel (bỏ ảnh tự vẽ). Chưa chạy trong game.

## v660
- Vùng Nether mở đầu bán kính 24 (trước 12 nằm gần như dưới chân Central Portal nên log v659 báo "25% nền Nether" và không xây được), lớn dần tới 40. Chưa chạy trong game.

## v661
- Ground Horde tối đi theo mảng 4x4 thưa dần về mép (trước rải từng khối nên giống bàn cờ xanh/nâu), cát -> coarse dirt, ít sỏi. Chưa chạy trong game.

## v662
- Vùng Nether / Gloom đổi cả mặt đất nằm dưới chân công trình (trước bỏ qua cột trong khung công trình nên quanh nhà còn viền cát cũ). Chưa chạy trong game; ván đã mở cần tạo lại để vùng đổi đất.

## v663
- Mọi công trình Nether (cổng, chuồng hoglin, flame spire, nhà, dark tower) cũng lan vùng Nether (tầm 20, Central Portal 40) như RoN.
- Đổi khối theo thể tích (từ ngọn cây xuống 4 block dưới đất) với bảng đa dạng hơn (nylium, soul sand/soil, blackstone, basalt, thân/lá, quặng); tìm đất thật dưới khối hộp công trình (groundY).
- Kính tím trên cổng thay bằng NetherGateBlock (cổng sáng trang trí, không dịch chuyển, không sinh quái). Chưa chạy trong game.

## v664
- Gỡ Farm khỏi mọi phe (FarmPlots.ENABLED = false: nút, lệnh, AI).
- Nether: Portal trơn (portal_basic, +4 dân) như RoN; chọn nó để biến thành Military Portal (viền crimson) hoặc Civilian Portal (đổi tên từ Warped Portal, viền warped, +8 dân). Hai cổng này không còn trong menu xây. GameTest portalBasicTransforms.
- Icon: mặt Hoglin lấy mặt trên đầu (mắt + mõm + nanh); Wolf (Villager) dùng mặt sói vanilla.
- Rà công nghệ: Deep Picks chuyển sang Storage Pit (Mining Camp đã ẩn nên trước đây không nghiên cứu được); Portal / Portal trơn tính cho điều kiện lên Age. GameTest everyTechResearchable. Chưa chạy trong game.

## v665
- Portal trơn chọn được (TrainRecipe.usable gồm PORTAL_BASIC; trước đó RtsUse bỏ qua nên không bấm vào được).
- Đất dưới / quanh chân công trình: dùng đúng hitbox (AreaRegistry.isInsideBuilding nới lề 0,8 và kéo xuống tới tầng giàn giáo nên bãi cát quanh Central Portal không bao giờ đổi). Áp cho cả Gloom.
- Không đổi cây (thân, lá) nữa; khối biến thể chọn theo mảng 4x4 cho liền mảng. Chưa chạy trong game.

## v666
- GameTest netherConvertKeepsHeight: vùng Nether chỉ thay khối có sẵn (như RoN), không cột nào cao lên, không thêm khối, cây giữ nguyên.

## v667
- Portal trơn dùng mẫu "Nether Portal Plain" người dùng gửi (nền đá đen, khung obsidian). Biến đổi: lõi/chủ/vùng đổi ngay, viền gỗ crimson (Military) / warped (Civilian) mọc dần trong 3 giây trên nền trơn.
- Cây trong vùng Nether đổi tại chỗ như RoN: thân -> Crimson Stem, lá -> Nether Wart Block (thỉnh thoảng Shroomlight); trả lại khi vùng co (lá giữ không rụng). Chưa chạy trong game.

## v668
- Vùng Nether không đổi quặng nữa (trước đổi Gold Ore -> Gilded Blackstone, Emerald -> Gilded, Diamond -> Ancient Debris: mỏ vàng biến mất nên dân Piglin không đào được, bấm lệnh đào cũng không nhận). Test netherConvertKeepsHeight kiểm tra mỏ vàng giữ nguyên.

## v669
- Sửa mặt cổng sáng xoay sai: model nether_gate axis=x dùng nether_portal_ns, axis=z dùng nether_portal_ew (giống blockstate vanilla); trước đó đảo ngược nên mặt tím chiếu dọc qua khung.

## v670
- Đổi tên cho khỏi lẫn: Portal nộp tài nguyên -> Nether Storehouse; Portal trơn -> Basic Portal (còn Central / Military / Civilian Portal).
- AI phe Nether không xây House của người nữa (houses() luôn đặt Building.HOUSE, mẫu nhà cũ nhất của mod): nhà theo phe (Basic Portal), place() bỏ công trình phe không có và kiểm luật nền Nether. GameTest aiHouseMatchesCiv.
- Nether bỏ "house", "lumber_camp" khỏi danh sách phe (sót từ v616): đây là lý do Piglin xây được House kiểu cũ (cả người chơi lẫn AI).

## v671
- AI phe Nether (Easy / Normal / Hard dùng chung AiLevel): Nether Storehouse cạnh rừng rồi cạnh mỏ vàng, Basic Portal (nhà) và biến đổi: đủ Military Portal theo số dân (1 khi >= 9 dân, level.barracks() khi >= 18) trước, còn lại thành Civilian Portal; Hoglin Stable, Flame Spire, Nether House (Normal+), Dark Tower (Normal 1, Hard 2), Fortress (Normal+). Nghiên cứu kinh tế ở Storehouse / Nether House; không chọn đơn vị chưa mở khoá. GameTest aiPlaysNether.

- v672–v676: ore cho vàng (than/sắt/đá đỏ/đồng/lapis/thạch anh/gilded/debris, số lớn), dân làm việc 50 vàng mọi phe, hết khựng sau mỗi khối thu hoạch, quặng sát công trình vẫn đào được (log `[aoe2 v675] lệnh thu hoạch`), Husk/Zombie đi kiểu zombie vanilla, Hoglin Stable hẹp 16→13, tech Fungus Feed (+15 máu Hoglin), vùng Nether công trình phụ 12→32, mũi tên lính/tháp là entity riêng tầm đồng bộ 160 block (camera RTS xa thân). Chưa chạy trong game.

- v679: Llama (Human Stable, khạc nhổ bằng UnitSpit/LlamaSpit tầm 14) và Camel Rider (Nomad Stable, Vindicator cưỡi Camel). Chưa kiểm trong game: độ cao người ngồi trên Camel, tên bộ phận của ModelLayers.CAMEL trong QuadrupedUnitModel (thiếu bộ phận nào thì bỏ qua), vùng cắt UV mặt icon Camel/Llama.

- v680: bãi vàng 10000 (hồi 1 / 20 tick); thợ mỏ chọn khối khác nhau (CLAIMS, bãi vàng tối đa 2 thợ), tầm làm việc 4 block, đứng im >4 giây thì đổi khối; AirMoveControl nhìn trước để leo qua công trình (Airship cao hơn 2 block); Pillager trên Airship phóng to; skin Slave vẽ lại mặt / tay; thêm model spawn egg / summon card cho Llama và Camel Rider. Chưa kiểm trong game.

- v681: bấm công trình của mình bất kỳ (kể cả nhà, trại gỗ / mỏ, Mill, Nether House: trước đây server chỉ mở menu cho công trình huấn luyện / tháp / tường / cổng nên bấm không thấy gì) sẽ chọn nó: hiện thanh máu lơ lửng + bảng tên và máu hiện / tối đa ở giữa phía trên (như RoN); rê chuột lên công trình cũng hiện thanh máu. HitboxSync.Box có thêm hp, max, id. Chưa kiểm trong game: vị trí bảng so với thanh tài nguyên.

- v682 (theo RoN HealthBarClientEvents): rê chuột lên công trình bất kỳ chủ hiện thanh máu lơ lửng, bấm công trình địch hiện bảng máu; màu thanh máu chuyển liên tục xanh → vàng → đỏ. Chưa làm: RoN còn phá dần từng khối khi công trình mất máu (mod này giữ cách khói / lửa rồi sập một lần vì sửa chữa chưa dựng lại được khối). Chưa kiểm trong game.

- v683: công trình mất máu thì mất dần từng khối ở mặt ngoài (BuildingHealth.crumble, tối đa 55% số khối khi máu về 0, sập hẳn như cũ); tường / cổng không đổi.  Chưa kiểm trong game: tốc độ rụng khối với từng vũ khí công thành, tải khi nhiều tên bắn cùng lúc.

- v684: sửa chữa như RoN: chọn dân làng, chuột phải công trình của mình đang hư (máu < 100%) thì dân tới sát, dựng lại từng khối đã mất (lưu trong lõi, NBT "Lost") và hồi máu, miễn phí. RepairGoal, BuildingHealth.needsRepair/repairStep, ModNetwork.assignRepair. Chưa làm: dân rảnh tự sửa (autocast). Chưa kiểm trong game: dân đứng sát có tới được mọi mặt công trình, tốc độ sửa.

- v685 (theo RoN): dân rảnh tự sửa công trình hư trong 24 block (nút Auto-repair bật/tắt); nhóm lính đi chung theo tốc độ người chậm nhất (GroupPace: tụt >3 block thì chạy hết tốc độ, đi trước >3 thì chậm lại); Shift + chuột phải công trường = xếp hàng xây; Call to Arms (dân vào Town Center gần nhất, không biến thành Militia như RoN) và Back to Work (chỉ thả dân ra). 3 nút mới nằm dưới nút Stop khi chọn dân. Chưa kiểm trong game: vị trí nút, tự sửa có kéo dân khỏi việc không mong muốn khi đang bị tấn công, đội hình bám nhau lúc đường vòng.

- v686 (từ log a6949c92, log không có lỗi, sửa theo mô tả): Airship ra lệnh bay mỗi tick + AirMoveControl tăng/giảm tốc mềm (cả Gyrodyne), tự nhấc ra khi kẹt trong khối; Witch ném bình màu theo loại (CustomPotionColor); Creeper nổ khi cách mục tiêu / công trình ≤3,6 / 3,5 block (AI trước đây dừng xa hơn 2,6); Mounted Catapult (id mangonel) tốc độ 0,18 → 0,36; thanh máu công trình chuyển xuống HUD (trên thẻ lệnh); tên lửa và dầu cũng nổ như TNT (hiệu ứng); Cannon vẽ 1,6x; lính kẹt >160 tick khi đi được nhấc sang ô đứng cách 3 block. Chưa kiểm trong game: tất cả; Phantom kẹt dưới đất chỉ phỏng đoán (kẹt trong khối).

- v687: đơn vị không quân miễn sát thương rơi (override causeFallDamage + chặn DamageTypeTags.IS_FALL trong hurt). Log a6949c92 có 2 Phantom chết lastDamage=fall. Chưa tìm ra vì sao chúng rơi (mất lệnh bay?); chưa kiểm trong game.

- v688: đọc map Reign of Nether: thế giới có rtsmap.json (cạnh level.dat) được xem là Custom map (phòng chờ, chọn văn minh, tự đặt Town Center), người ngồi ô N xuất hiện ở startPositions id N (RtsMapData). Chưa dùng `modes` (1v1/2v2/3v3: đội do phòng chờ chọn) và chưa có AI cho map này. Cách dùng: giải nén map vào thư mục saves, mở như thế giới thường. Chưa kiểm trong game; Crossings_V1.0.rar chưa mở được trong môi trường này (không có công cụ giải nén rar).

- v689: map RoN không có rtsmap.json (Crossings V1.0, 2 điểm xuất phát) lấy điểm xuất phát từ data/saved-start-pos-data.dat (thứ tự trong danh sách = ô 1, 2). Chưa kiểm trong game.

- v690 (bước 1 kiểu RoN): map RoN trong phòng chờ có cột bụi sáng tại mỗi điểm xuất phát (trắng = trống, màu người chơi = đã ngồi); bấm chuột (trái hoặc phải) vào cột để ngồi ô đó (SyncStarts, ClientMatch.onClick, MatchControl.startMarkers); số ô = số điểm xuất phát. Phòng chờ cũ vẫn dùng để chọn văn minh / màu / bắt đầu. Chưa làm: bỏ màn hình tạo thế giới Custom, nút sẵn sàng ngay trong thế giới. Chưa kiểm trong game: độ chính xác khi nhắm cột, cột có thấy từ xa không.

- v691: sửa tên Slave (entity.aoe2.villager_nomad = Slave, trước là Pillager); AI chơi được trên map RoN: ô có điểm xuất phát thì AI dựng Town Center + dân tại đó (trước đây begin() xoá AI ở mọi Custom map). Chưa kiểm trong game: địa hình quanh điểm xuất phát có đủ chỗ cho Town Center không (buildInstantly không kiểm chỗ).

- v692: sửa sập server ở GloomZone.hordeOwner khi người chơi chưa có văn minh (log f425af16, vào map RoN trong phòng chờ): CivData.getCiv trả null. Chưa kiểm trong game; các chỗ khác gọi getCiv(...).id chưa rà hết.

- v693: vào lại thế giới đang chơi: gói SyncMatch đầu tiên (state=PLAYING, đã có ô) tự đặt PlayStyle RTS, resetAuto và mở CommandScreen, để không phải bấm G. Chưa tái hiện được lỗi gốc (không có log), nên đây là cách chữa phòng ngừa: nếu vẫn phải bấm G, cần latest.log có dòng 'camera idle: style=...'.
- v694: thanh máu công trình chuyển vào khung HUD dưới, ngay dưới ô biểu tượng (như thanh máu dưới chân dung đơn vị); bỏ bảng nổi v686. Công trình địch/không có menu có khung HUD riêng (tên, biểu tượng, thanh máu). Chưa chạy game, chỉ CI.
- v695: hết trận (thắng) hiện dòng chat bấm được "Chơi lại" chạy /aoe2 newgame (chỉ chủ phòng; dọn đơn vị/công trình, về phòng chờ). Giống RoN: không khôi phục địa hình. Chưa chạy game.
- v696: Chơi lại khôi phục địa hình: mixin Level.setBlock ghi khối gốc từ lúc begin(); newGame trả khối về 20k khối/tick (MapRestore). Chỉ trong bộ nhớ, không khôi phục nội dung rương; test mapRestoreWorks kiểm logic ghi/khôi phục, mixin chỉ kiểm được khi chạy game thật.
- v697: AI đặt TC trên map RoN dùng heightmap MOTION_BLOCKING_NO_LEAVES (khối thật) thay vì WORLD_SURFACE_WG (địa hình gốc): log v696 cho thấy TC ở y=-33 trong khi mặt đất ~ -28 nên thợ không tới được. Chưa chạy game.
- v698: cheat /aoe2 win (OP, quyền 2): mọi đối thủ (AI / người) thua ngay, người gõ thắng, để thử màn Victory và nút Chơi lại. Chưa chạy game.
- v699: icon chỉ số đơn vị (tấn công, tầm, giáp cận chiến, giáp xuyên, tốc độ) dùng item của game (kiếm, cung, giáp ngực, khiên, giày) thay ảnh riêng. HUD tài nguyên góc trên trái đã là kiểu RoN (icon item | số | số dân đang thu). Chưa chạy game.
- v700: khai thác theo RoN: gỗ phải có chỗ đứng trong tầm với (loại khúc gỗ treo cao), tìm thất bại liên tục thì thưa dần (60..300 tick). Chưa chạy game.
- v701: MapRestore lưu ra SavedData (palette + vị trí): vào lại thế giới giữa ván vẫn tiếp tục ghi / khôi phục. Phần đã đổi TRƯỚC v701 (móng cũ, hố do TC AI đặt lỗi) không có bản gốc nên không tự về được. Chưa chạy game.
- v702: khung HUD theo ảnh RoN (nền xám đen, viền đen + sáng/tối kiểu nổi); HUD tài nguyên mỗi hàng có ô biểu tượng vuông, ô số, ô số dân. Chưa chạy game.
- v703: khung đơn vị đơn lẻ: chân dung và cột chỉ số có khung HudSkin.panel riêng (như RoN). Chưa chạy game.
- v704: HudSkin.panel cắt chín mảnh từ ô hotbar vanilla (widgets.png) để mọi khung HUD giống hệt thanh hotbar như RoN. Chưa chạy game.
- v705: sảnh chờ trở lại khung cũ (panelClassic); dòng đồn trú không tràn ngoài khung; bỏ khung lồng khung / nền đen thừa trong khung đơn vị và công trình (dùng ô hotbar). Công trình còn sót từ các phiên TRƯỚC v701 không có bản ghi gốc nên phải nạp lại map sạch một lần. Chưa chạy game.
- v706: ô icon đơn vị (hàng đợi, nhóm chọn, rương, nút có item nhỏ) dùng ô hotbar vanilla thay nền đen / nút xám. Chưa chạy game.
- v707: nút rương "mang về kho" của dân làng nhỏ lại (18px) và lùi ra sau cột chỉ số để không chèn. Chưa chạy game.
- v708: nút mang về kho vẽ item rương của game (3D) thay icon phẳng. Chưa chạy game.
- v709: chân dung đơn vị: đầu quay ngẫu nhiên như RoN (chọn hướng mới mỗi 2-5 giây, xoay dần); mọi đơn vị (không chỉ zombie/husk) có chân dung với khung tự tính. Dân làng (VillagerUnit) chưa có. Chưa chạy game; nếu dựng lỗi thì quay về icon cũ.
- v710: tên Age theo phe (Villager: Hamlet/Village/Kingdom, Illager: Wanderers/Raiders Camp/Warhorde, Horde: The Gathering/The Swarm/The Blight, Nether: Ember/Hellfire/Infernal; tên Age 1 là tên tạm do mình đặt); bảng chọn phe: The Villager, The Illager. Chưa chạy game.
- v711: gỗ: bỏ khúc gỗ chôn kín và chỗ đứng trên tán lá (log v710: thợ không tới được oak_wood y=-20 / spruce_log y=-29); chân dung 3D ghi log "chân dung 3D: ..." mỗi lần chọn đơn vị mới để biết nó có chạy không. Chưa chạy game.
- v712: lính đồn trú trong tháp (watch / guard / dark tower, keep) hiện trên nóc tháp như RoN (bản hiển thị không chủ, không AI, bất tử, tối đa 5; lính thật vẫn nằm trong kho). Mỗi khúc gỗ chứa 4 lượt thu hoạch, mỗi khối quặng 3 lượt (đếm trong bộ nhớ). Chưa chạy game.
- v713: mặc định hudMaxScale = 0 (mod không ép GUI scale, dùng đúng GUI Scale của người chơi như RoN). Người đã có file config cũ giữ giá trị 2 cho tới khi đổi trong cài đặt hoặc xóa file config. Chưa chạy game.
- v714: đổi khóa config hudMaxScale -> hudScaleCap (mặc định 0) để bỏ giá trị 2 cũ đang ép GUI scale ở camera RTS. Chưa chạy game.
- v715: chân dung 3D: g.flush() trước khi blit (log v713 cho thấy hàm vẽ chạy, không lỗi; nghi khung ô trong bộ đệm GUI đè lên ảnh). Chưa chạy game.
- v716: log "chân dung 3D probe: <id> pixel không trong suốt = n / 16384" để biết ảnh dựng ra rỗng hay có hình (v715 vẫn thấy ô trống). Chưa chạy game.
- v717: chân dung 3D vẽ thẳng vào khung hình như RoN (drawEntityOnScreen: modelview translate(x,y,1050) scale(1,1,-1), không offscreen/không đổi projection, cắt bằng scissor) vì bản offscreen vẫn ra ô trống. Chưa chạy game.
- v718: bỏ toàn bộ mái watch tower / guard tower của 3 phe (human, horde, nomad; chỉ còn cột cờ xanh); lính đồn trú hiện trên sàn gỗ của tháp thay vì trên nóc cũ. Các file này sinh từ tools/ nên chạy lại tools sẽ khôi phục mái. Chưa chạy game.
- v719: sửa số khối mẫu Horde watch/guard tower trong test (609 / 667) sau khi bỏ mái.
- v720: bỏ mái Dark Tower (Nether), từ tầng y=12 trở lên (82 khối); lính đồn trú đứng trên sàn đá đen. Chưa chạy game.
- v721: bảng tổng kết cuối trận kiểu RoN (MatchEndScreen): MatchStats đếm công trình xây xong, lính huấn luyện (quân chiến đấu riêng), tài nguyên nộp về; gửi gói MatchSummary cho mọi người khi có người thắng và mở bảng. Dân khởi đầu / lính do cheat / tài nguyên từ nguồn khác không tính. Chưa chạy game, chỉ test logic đếm bằng GameTest (matchStatsCount).
- v722: log "chân dung 3D đo pixel màn hình": so pixel khung hình chính trong ô chân dung trước/sau khi vẽ để biết entity có được vẽ không (v717 vẫn ra ô trống). Chưa chạy game.
- v723: chân dung 3D đổi sang cách vanilla InventoryScreen.renderEntityInInventory (PoseStack của GuiGraphics) vì v722 đo được entity không vẽ gì (0 byte đổi); log đo thêm số byte khác 0. Chưa chạy game.
- v724: NGUYÊN NHÂN chân dung 3D trống: Fog.onRenderLiving và UNIT_DRAW_DISTANCE huỷ vẽ thực thể mẫu vì nó đứng ở (0,0,0) (chỉ hiện khi camera đi gần gốc toạ độ). Thêm cờ UnitPortrait.drawing để các handler bỏ qua. Chưa chạy game.
- v725: xây xong / mất công trình thì sync PlayerTechData cho client ngay (trước đó chỉ sync khi lên Age / đăng nhập nên War Workshop mở khoá trễ sau khi xây Blacksmith). Chưa chạy game.
- v726: khung chân dung 3D kiểu RoN cho MỌI đơn vị: tâm theo độ cao mắt (getEyeHeight) thay vì giữa hitbox (Llama trước chỉ thấy thân), vùng nhìn = clamp(0,6 x cao, 1,05..2,6 block). Dân làng cũng có chân dung. Bỏ log đo pixel. Chưa chạy game.
- v727: chân dung 3D chép sát RoN PortraitRendererUnit: vẽ CHÍNH đơn vị đang sống (giữ động tác), ô 60px quy đổi, 46px/block, chân ở y + eye/1.74*105, bảng PortraitRendererModifiers (golem, spider, slime, wolf, phantom, blaze, ghast, hoglin, piglin, wither skeleton; llama/camel dùng số Horse; xe công thành dùng số Ravager), thân quay về camera + nhìn quanh theo tick như RoN. Bù phóng 1,2 của RTS. Chưa chạy game.
- v728: chân dung xe công thành (ram, mangonel, bombard cannon, corpse wagon, gyrodyne, airship): bỏ số Ravager (-54 làm Bombard Cannon trồi lên khỏi ô), đặt chân ở 50/60 ô theo độ cao mắt từng xe. Chưa chạy game.
- v729: chân dung 3D: mọi lính của mod có hitbox cỡ người (eye 1,74) nên công thức RoN đặt sai Ghast / Slime / Hoglin / Spider / Creeper / Phantom / Camel...; thêm bảng visualEye (eye của mob vanilla x hệ số phóng của MonsterUnitRenderer). Chưa chạy game.
- v730: độ cao chỗ ngồi người cưỡi theo công thức vanilla (ridingOffset của thú + myRidingOffset của người): Spider Jockey +0,15 (cũ -0,45), Hoglin Rider -0,80 (cũ -0,75), Camel Rider -1,30 (cũ -0,95, Vindicator bị lẫn trong bướu). Chưa chạy game.
- v731: Camel Rider: người cưỡi vẽ bằng model Vindicator vanilla (IllagerModel + ModelLayers.VINDICATOR, Vindicator mẫu để lấy tư thế tay; rìu chỉ hiện khi giao chiến như vanilla) thay khung ghép AoeUnitModel (chỉ còn thấy rìu). Chưa chạy game.
- v732: cưỡi kiểu RoN (MountGoal): chọn Skeleton Archer / Stray rồi chuột phải Spider / Cave Spider của mình (cần Spider Jockeys), hoặc Piglin Headhunter -> Hoglin (cần Hoglin Cavalry); lính tự đi tới trong 2 block rồi startRiding. Nút Eject (yên ngựa) thả người cưỡi. Lệnh cho người cưỡi chuyển sang con thú, người cưỡi tự bắn. Máy tự cưỡi thú trống trong 16 block. Spider Jockey / Hoglin Rider gộp bỏ khỏi danh sách huấn luyện (loại đơn vị vẫn giữ). Người cưỡi được nâng theo hệ số vẽ của thú. GameTest mountLikeRoN. Chưa chạy game.
- v733: Slime kiểu RoN (SlimeUnit / ConsumeSlime): cỡ 1..6 (ra đời cỡ 2), hitbox 0,52 x cỡ, máu theo bảng RoN 15/50/90/135/180/225 quy theo máu gốc của mod, sát thương x cỡ/2; bị đánh tụt ngưỡng thì nhỏ lại và bắn ra Slime nhỏ (1/2/3 con theo cỡ cũ), chết không tách nữa. Chọn Slime rồi chuột phải Slime khác của mình = ăn (lớn thêm nửa cỡ con bị ăn, hồi máu). Renderer / chân dung theo cỡ. Chưa làm: tự ăn (autocast) và chỗ ở theo cỡ. Chưa chạy game.
- v734: điều hướng kiểu RoN (PathNavigationMixin) bằng lớp UnitNavigation cho lính và dân: không tự tính lại đường khi khối đổi (vanilla tính về đích cũ => đi giật lùi / lắc); đơn vị rộng > 1 block (Hoglin, Camel, Golem, Ram, Mangonel...) nới ngưỡng cao 3,5 khi sang nút kế và tự bước qua mép khi nút kế thấp hơn. GameTest wideUnitDropsOffLedge. Chưa chạy game.

## v735 — Mũi tên không bị chính công trình chặn (đối chiếu RoN AbstractArrowMixin)
- RoN: tên của lính đồn trú bỏ qua khối của tòa nhà mình đang đồn trú, ở CẢ server lẫn client (hook getCollisionShape trong tick). Mod chỉ làm phía server, nên client thấy tên cắm vào tường / đứng hình.
- `UnitArrow` và `TowerArrow` tự dò hộp công trình chứa điểm xuất phát (`AreaRegistry.boxAround`, client dùng khung hitbox đồng bộ) ở tick đầu; khối trong hộp (nới 1 block) không chặn tên, cả hai phía.
- Tên bay xuyên khối lá / gỗ / công trình mình mà dừng ngay trong khối thì vanilla coi là "cắm đất" và đứng hình: `ProjectileEvents.freeIfStuckInPassable` thả ra và đẩy đi tiếp.
- Test mới `arrowPassesOwnBuildingAndLeaves`. Chưa chạy trong game. Lưu ý: lính đứng sát (<1 block) tường công trình ĐỊCH thì tên của họ cũng xuyên tường đó.
- Thử: Castle / tháp có lính, bắn địch đứng sát chân tường; cung thủ đứng trên tường; bắn xuyên rừng.

## v736 — Khung chân dung chỉ một viền
- Chân dung đơn vị / công trình không còn vẽ ô hotbar (viền nhỏ) bên trong khung HUD lớn; chỉ còn khung ngoài (như RoN: một khung, nền đặc). Nền chân dung là màu đặc, không còn lộ nền hotbar trong suốt gây "nhoè". Chưa chạy trong game.
- Thử: chọn 1 lính, 1 dân, 1 công trình: chân dung chỉ nằm trong một viền, nền tối đồng màu.

## v737 — Tách khung chân dung và khung chỉ số (như RoN)
- Khi chọn một đơn vị: tên ở trên, một ô viền cho chân dung + thanh máu, một ô viền riêng cho cột chỉ số (không còn một khung lớn bao cả hai). Chưa chạy trong game.
- Thử: chọn 1 lính và 1 dân (dân có thêm ô đồ mang / nút về kho trong ô chỉ số). Nếu số liệu bị cắt ở mép phải ô chỉ số, báo mình để nới.

## v738 — Cỡ khung HUD đơn vị khớp RoN
- Ô chân dung 60x60 (thanh máu + số máu nằm trong ô, chân dung 42x42), ô chỉ số 44x60 (hàng cách 10px), dân làng thêm ô đồ mang 44x60 với nút về kho ở (x+10, y+38); các ô sát nhau, tên nằm phía trên. Số liệu theo `PortraitRendererUnit` của RoN. Chưa chạy trong game.
- Thử: chọn 1 lính, 1 dân đang mang đồ: chân dung có bị cắt không, số trong ô chỉ số có tràn không.

## v739 — Bỏ map dựng sẵn và Campaign khỏi giao diện (chuẩn bị beta)
- Menu chính: nút Campaign ẩn (`CampaignEvents.ENABLED = false`, code giữ nguyên).
- Tạo thế giới: các map Arabia / RoN Arabia không còn trong danh sách World Type (hai tag preset để trống). Nút "Age of Empires II..." chỉ còn chế độ Custom map: chọn một save người chơi tự tải về trong thư mục saves, mod sao chép ra thế giới mới có đánh dấu. Map RoN có `rtsmap.json` trong save thì tự bật chế độ ván như cũ.
- Chưa chạy trong game. Thử: Create New World, bấm nút AoE2, chọn một save, xem trước, tạo; kiểm tra menu chính không còn nút Campaign và World Type không còn mục AoE2.

## v740 — Vindicator, Headhunter đinh ba, Ravager 0,25, Town Center chỉ chứa dân
- Tên hiển thị Axeman đổi thành Vindicator (id nội bộ `axeman` giữ nguyên).
- Piglin Headhunter cầm đinh ba (RoN: lính ném đinh ba).
- Ravager (`battering_ram`) tốc độ 0,25 như RoN (trước 0,15).
- Town Center chỉ cho dân làng garrison (`Garrison.canEnter`).
- Spider Jockey: Skeleton nâng lên 0,23 block so với v729; chân dung Phantom cúi mũi 35° để không còn là một vạch. Cả hai chỉ là ước lượng, chưa xem trong game.

## v741 — Pillager / Evoker cưỡi Ravager (RoN MountGoal)
- Pillager (Pillager) và Evoker cưỡi được Ravager / Armored Ravager / Siege Ram như lính cưỡi Spider / Hoglin: chuột phải vào Ravager, người cưỡi HIỆN trên lưng thú (khác kiểu "ngồi trong xe" ẩn của bộ binh và dân làng, vẫn giữ). Không cần nghiên cứu. Độ cao chỗ ngồi = ridingOffset Ravager 2,1 - 0,6.
- Chưa chạy trong game. Thử: chọn Pillager + chuột phải vào Ravager; chọn Vindicator + chuột phải vào Ravager (vẫn lên xe ẩn như cũ). Hoglin: chưa tìm ra nguyên nhân rider biến mất, cần ảnh / log lúc xảy ra.

## v742 — Vạch đỏ đánh dấu mép vực trong camera RTS
- `CliffMarker`: quét cột bề mặt trong 48 block quanh tiêu điểm camera (mỗi 0,5 giây), vẽ vạch đỏ mảnh dọc mép chỗ đất đổ xuống từ 4 block trở lên (nơi lính đi qua sẽ rơi). Bỏ qua công trình và cột nhọn như thân cây.
- Chưa chạy trong game. Thử: nhìn góc map có gờ cao; vạch đỏ có bám mép không, có bị nhiễu quanh cây / công trình / hồ không; FPS khi zoom xa. Nếu nhiễu, báo mình để chỉnh ngưỡng (hiện 4 block).

## v743 — Sửa sập game khi Piglin Headhunter bắn (lỗi do v740)
- v740 đổi vũ khí Headhunter thành `minecraft:trident` nhưng `UnitRangedAttackGoal.shootOne` luôn thêm tiền tố `aoe2:`, gây `ResourceLocationException` và sập server. Nay tên có dấu ":" được dùng nguyên. CI bắt được ở v742 (GameTest sập), nên v740 và v741 KHÔNG nên dùng.

## v744 — Phòng chờ kiểu RoN
- Phòng chờ bố cục như RoN `MatchStartScreen`: tiêu đề (số sẵn sàng / "Starting in N"), bản đồ bên trái với nút vị trí bấm được + thanh gợi ý, danh sách bên phải (ô civ x4 + Random + Spectator, đội, màu, ô sẵn sàng), thanh nút dưới cùng. Cài đặt chủ phòng mở bằng nút "Game settings".
- Server tự đếm ngược 5 giây khi mọi người ngồi đều Sẵn sàng (>=1 người thật, >=2 ô). Chưa chạy thử trong game, chỉ CI.
- Cần xem: kích thước ô ở GUI scale lớn, cuộn danh sách, chat vẫn mở bằng T.

## v745 — Khung chat trong phòng chờ
- Khung chat dưới danh sách (ChatLog + EditBox, Enter gửi, / lệnh, cuộn chuột, nút -/+ thu gọn; tự thu gọn khi màn hình thấp). Chưa chạy trong game, chỉ CI.

## v746
- Nút Idle Villager dùng mặt Villager của civ đang chơi thay icon cũ (chưa xem trong game, chỉ CI).

## v747 — Bảng thông tin faction kiểu HUD
- CivInfoScreen: bỏ kiểu AoE2 (viền xanh/đỏ/vàng, sao, mũi tên nâng cấp, ô X đỏ); chỉ còn ô icon dùng HudSkin.slot 22px như nút RoN, nhóm theo công trình, chỉ hiện đơn vị/tech civ có. Tooltip giữ nguyên chỉ số. Chưa xem trong game, chỉ CI.
- v747: sửa crash server UnitNavigation.followThePath (advance() làm hết đường rồi vanilla đọc nút kế => IndexOutOfBounds); trước đó bị coi là test chập chờn.

## v748
- Phím F9 (đổi được trong Controls) bật / tắt phòng chờ: ngoài màn hình thường, trong màn chỉ huy RTS và đóng ngay trong phòng chờ. Chưa thử trong game, chỉ CI.
- v748: HudSkin.panel: ruột khung đặc (0xE6141210) thay vì kéo giãn ô hotbar 16x16 (gây mảng vuông nhòe ở HUD và phòng chờ).

## v749
- Nền khung như RoN: HUD 0xA0000000, phòng chờ 0xDC000000 (HudSkin.panel có tham số bg). Chưa xem trong game, chỉ CI.

## v750 — Bộ công trình mới (Pack1-3)
- 27 mẫu mới cho Illager (Pack1), The Horde (Pack2), Villager (Pack3), nhập bằng tools/import_packs.py (cắt đất thừa, giữ trang trí).
- Khung công trình nới (mỗi cạnh tối đa +4, House +2): TC 11x11->14x14, House 9x7->11x9, Lumber/Mining 8x8->10x11, Barracks 10x11->13x14, Stable 10x8->13x10, Blacksmith 10x11->10x13, Keep 11x11->13x15, Watch/Guard Tower 7x7->9x9, Witch Hut 7x7->9x10, Swamp Nest 9x9->9x11.
- Giữ mẫu cũ (thân nhà vượt giới hạn): TC Illager/Villager, Keep/House/Mill/Stable/Siege Workshop Villager, Watch/Guard Tower Illager.
- BuildingTemplate canh giữa mẫu nhỏ hơn khung theo ô lõi.
- Cần xem trong game: căn cứ có quá rộng không, AI xếp nhà, khoảng cách điểm xuất phát Arabia, mẫu Horde nhỏ (Bone Pit, Graveyard) trong khung lớn. Chưa chạy trong game, chỉ CI.
- v750: đổi khối 1.21+ trong pack sang 1.20.1 (short_grass->grass, iron_chain->chain, tuff_bricks/polished_tuff->tuff, tường/bậc/phiến tuff->cobbled_deepslate, cửa sập đồng->iron_trapdoor, bỏ cracked của decorated_pot); import_packs.py dùng khung gốc v749 cố định.

## v751 — Khung riêng cho The Horde
- Mẫu Horde (Pack2) cắt sát hộp bao bằng tools/horde_frames.py (chạy sau import_packs.py); Building.HORDE_FRAMES giữ khung riêng của Horde (Barracks 6x6x7, House 6x9x7, TC 14x10x14...). Phe khác giữ khung v750.
- Building.w/h/d(variant) và các hàm BuildingPlacement / BuildingHitbox / BuildingExits nhận thêm tham số bộ kiến trúc; OwnedBlockEntity lưu BuildingVariant để gỡ hitbox đúng khung; ConstructionSite dùng variant của chủ.
- Thời gian xây của công trình Horde thấp ngắn hơn (số tầng ít hơn). Chưa chạy trong game, chỉ CI. Cần xem: đặt / xây / phá công trình Horde, hitbox, AI Horde xếp nhà, lính ra khỏi Barracks.

## v752 — Bộ 36 công trình tỉ lệ RoN
- Nhập tools/art_packs/ron36 (Human / Nomad / Horde, mỗi phe 12 file, đã thu sẵn theo tỉ lệ RoN) bằng tools/import_ron36.py: chuyển nguyên khối, lớp đất y=0 thành móng y=-1, không cắt / xoay thêm.
- Building.VARIANT_FRAMES: khung riêng cho human / nomad / horde (thay HORDE_FRAMES của v751). Khung chung trở lại cỡ v749 (TC 11x11, House 9x7...) cho Nether và các civ khác.
- Bỏ Keep của Villager (giữ mẫu cũ) theo yêu cầu. Bỏ tools/horde_frames.py.
- Chưa chạy trong game, chỉ CI. Cần xem: hướng cửa, móng đất, màu phe, AI xếp nhà, lính ra khỏi công trình.

## v753 — Dễ bấm chọn công trình nhỏ
- ClientHitboxes.pickBox: khung BẤM CHỌN công trình tối thiểu cao 6, rộng 8x8 quanh tâm (chỉ khi chọn / nhắm bằng chuột trong CommandScreen; va chạm, viền vẽ và hình dáng giữ nguyên). Chủ yếu giúp bộ Horde thấp (Bone Pit, Ritual Circle, Swamp Nest).
- Bộ Horde giữ nguyên cỡ v752. Keep Villager vẫn chưa nhập (tech tree hiện chỉ dùng Watch Tower). Chưa chạy trong game, chỉ CI.

## v754 — Menu xây kiểu RoN
- Thứ tự ô menu xây (CommandScreen.BUILD_ORDER): nhà chính, nhà ở, kho / kinh tế, tháp, quân sự (sớm -> muộn), Blacksmith, University, Fortress, Market, Bridge (theo Factions.registerBuildings của RoN).
- Chọn toàn dân làng là menu xây tự mở (không cần nút xẻng); đặt xong / hủy đặt công trình thì mở lại; đóng bằng X / Esc thì giữ đóng tới lần chọn sau. Nút xẻng và phím B vẫn dùng được.
- Menu xây mở thì thay chỗ lưới lệnh như trước (lệnh lính của dân làng vẫn dùng được bằng phím tắt / đóng menu). Chưa chạy trong game, chỉ CI.

## v755 — Bố cục menu xây như RoN
- Thứ tự ô theo đúng Factions.registerBuildings của RoN: nhà chính, kho (Stockpile), nhà ở, Mill (Farm), tháp, quân sự (sớm -> muộn), Blacksmith, University (Library), Fortress, Bridge, Market. 6 ô / hàng như MAX_BUTTONS_PER_ROW của RoN.
- Lưới công trình nằm TRÊN lưới lệnh (Stop / Disband / Attack / Defend vẫn hiện), như RoN đặt nút công trình trên hàng nút hành động. Khung thông tin vẫn bên phải lưới công trình; chat nâng theo.
- Chưa chạy trong game, chỉ CI. Cần xem: lưới có đè chat / khung thông tin ở các GUI scale không.

## v756 — Hiệu ứng spawn / bị đánh / sập như RoN
- Spawn đơn vị: 35 hạt POOF (OwnedBlockEntity.spawnTrained / spawnScenario).
- Bị đánh: mỗi khối rụng có 20% nổ nhỏ (chỉ hạt + âm thanh, không phá địa hình, không làm đau lính); dưới 75% máu có thêm lửa.
- Sập: nổ rải theo khung (x chẵn, z lẻ, tối đa 14 vụ) thay vì chỉ một vụ lớn ở tâm; vẫn giữ vụ nổ lớn ở giữa.
- Chưa chạy trong game, chỉ CI. Cần xem: có quá chói / giật khi nhiều nhà bị đánh cùng lúc không.

## v757 — Nổ thật như RoN (không đau lính)
- Thay hạt giả bằng level.explode thật (không người gây nổ, BlockInteraction NONE): bị đánh bán kính 2.0 (20%/khối, tối đa 2 vụ mỗi đòn, lửa khi <75% máu); sập bán kính 1.0 tối đa 14 vụ ở cột x chẵn z lẻ, không lửa.
- BuildingHealth.onBuildingBlast (ExplosionEvent.Detonate) xoá thực thể + khối bị ảnh hưởng, chỉ với vụ nổ do BuildingHealth gây ra (cờ inBuildingBlast), nên nổ của nguồn khác không bị ảnh hưởng.
- Khác RoN: sập dùng NONE thay vì TNT để không phá địa hình / nhà bên cạnh và không rơi vật phẩm.
- Cần xem trong game: lính đứng cạnh có thật sự không mất máu / không bị hất; lửa có lan sang nhà bên cạnh không.

## v758 — English-only text, fan-made credits
- CREDITS.md rewritten in English with the fan-made / RoN-as-foundation statement; new README.md.
- All player-visible and log strings translated to English (objectives HUD, scenario messages, commands, portrait tool, campaign / villager logs, GameTest messages). melee_poses.json notes translated.
- Code comments and the design docs under docs/ are still partly Vietnamese (not shown in game).

## v759 — Subtitle
- Kept the name "Rise of Cubic Empire"; added the subtitle "An unofficial, fan-made expansion for Reign of Nether" to README, CREDITS and the mod description (mods.toml via gradle.properties).

## v760 — Author consent recorded
- CREDITS.md / README.md: RoN's author agreed on Discord (2026-12-08) that this expansion can be posted as an addon in the RoN server. No code change.

## v761 — Villager V2 set (slimmed)
- Imported Villager_RoN_V2_12_Cong_Trinh (11 of 12; Keep still skipped): town center 11x12x11, house 8x8x8, mill 11x13x11, barracks 11x8x9, stable 9x8x10, university 9x10x10, siege 9x9x9, blacksmith 9x9x9, watch/guard tower unchanged size. Per-variant frames updated in Building.VARIANT_FRAMES.
- import_packs.load now reads Sponge v2 as well as v3.
- To check in game: the watch tower and blacksmith previews show small gaps/floating pieces under the base; door/core cell alignment; AI placement with the smaller frames.

## v762 — Villager V4
- Updated the Villager set to V4 (V3: fixed outer faces of academy, war workshop, watch tower, keep; V4: reconnected the two sloped roofs of the war workshop). Only siege_workshop, university and watch_tower templates changed; frames unchanged. Keep still not imported.

## v763-v764 — Nether: Fortress, Hoglin Stable, Basic / Military Portal from Reign of Nether
- Converted RoN structures (GPL-3.0, see CREDITS.md) with tools/import_ron_nether.py: fortress 11x19x11 (was 15x24x17, 746 blocks vs 1850), hoglin_stable 10x6x8 (128 blocks), portal_basic / portal_military centered in the unchanged 8x7x7 frame (55 blocks each, purple glass opening).
- Building.FORTRESS and HOGLIN_STABLE frames changed; portals keep 8x7x7 so Basic -> Military / Blue transform is unchanged.
- To check in game: Basic -> Military and Basic -> Blue Portal transformation still looks right (Blue Portal keeps the older template, taller than the new Basic); the fire blocks on the fortress braziers; the Hoglin Stable is lower now (spawn exit position); fortress door side.
- v764: test thresholds for 'template loaded' lowered to 50 blocks (the RoN portals are 55 blocks by design).

## v765 — The Horde: Watch Tower and Keep from Reign of Nether
- watch_tower_horde = RoN dark_watchtower (5x14x5, 181 blocks, was 609); keep_horde = RoN stronghold (11x22x11, 651 blocks, was 1258). Both deepslate / blackstone with soul lanterns. Added one blue_wool on top for the player color.
- New per-variant frames in Building.VARIANT_FRAMES for horde watch_tower and keep. Guard Tower Horde unchanged (667 blocks, shared frame 7x23x7), so Watch Tower is now much narrower than the Guard Tower.
- To check in game: does the dark-stone stronghold fit next to the dark-wood Horde buildings; ladders / entrance of the tower and keep; the single blue wool on top is readable as player color.
- v766: hordeFactionIsConsistent block counts updated (watch_tower 181, keep 651).

## v767 — Horde guard tower from RoN, Nova versions archived
- guard_tower_horde = RoN dark_watchtower too (5x14x5, 181 blocks, was 667); new horde frame for guard_tower. Watch Tower and Guard Tower Horde are now the same model.
- The original Nova Horde watch tower / guard tower / keep are saved in tools/art_future/custom_buildings/horde_nova/ (not in the jar) for a future Sandbox custom-building feature.
- To check in game: the two towers look identical; consider a differentiating variant later.

## v768 — The Horde: University from Reign of Nether
- university_horde = RoN laboratory (10x10x8 frame, 242 blocks, was 9x4x9 / 110): spruce / dark oak with blackstone, brewing stands, cobwebs and glow lichen. One blue wool on top. The old Nova version is archived in tools/art_future/custom_buildings/horde_nova/.
- To check in game: the cobwebs do not slow or trap units walking past the building; the template fits the new frame next to its neighbours.

## v769 — The Horde: Siege Workshop from Reign of Nether (Dungeon)
- siege_workshop_horde = RoN dungeon (7x5x7 frame, 63 blocks, was 8x6x7 / 170): deepslate bricks, mossy stone, soul lanterns. The empty spawner block of the original was replaced by iron bars (an unset spawner spawns pigs). One blue wool on top. Mechanics unchanged: it is still the Horde Siege Workshop (rams, mangonel, cannon, golem, corpse wagon, airship...). The Nova version is archived in tools/art_future/custom_buildings/horde_nova/.
- To check in game: a 7x5x7 building as the Horde siege production building is the smallest of all three factions; units must exit cleanly.

## v770 — Creeper trained with the Corpse Wagon
- Creeper moved from the Swamp Nest to the Siege Workshop recipes (right after Corpse Wagon); only the Horde civ has creeper, so other civs are unaffected. Swamp Nest now trains Slime, Spider, Cave Spider. Lang descriptions updated.
- To check in game: the Horde AI still produces Creepers (it needs a Siege Workshop, built from step 20 and only when the AI level allows siege); the train menu of the Dungeon shows Corpse Wagon + Creeper.

## v771 — Rocket Soldier holds the "Rocket Luncher" model (NOT RUN IN GAME)
- Rocket Soldier / Rocket Soldier weapon model: `rocket_soldier_cannon.json` now parents `aoe2:item/rocket_launcher` (6 cubes, 6 textures from the CC BY model by @wildgamer, see CREDITS.md) instead of the MusketMod blunderbuss. Converter: `tools/import_bbmodel_item.py`.
- Not checked in game: barrel direction in the hand (display values copied from the old `human_rocket_launcher`: rotation y 90, scale 0.55; muzzle assumed at +x), size, whether the red/white tip faces forward. Shot sound is still `blunderbuss_fire`. The Workshop page link was not given, so CREDITS names the page only. Map Builder unchanged.
- v771 CI note: the first run failed only at the "weapons mod in sync" step; fixed by running `tools/sync_weapons_mod.py` (the weapons-mod copy now ships the Rocket Luncher files and its README carries the credit).

## v772 — Nether gets Marauder and Strider (from RoN; NOT RUN IN GAME)
- **Marauder** (Military Portal, Age 2): 100 HP, 5.3 damage every 2.5 s, heavy armour, pop 4, 40 s, 230 gold + 70 wood. Every 3rd hit stuns the target 1.5 s and knocks it back (as RoN). Uses the Piglin Brute model and skin, scaled 1.2x (no RoN model ported yet). RoN's Bloodlust ability and its Bastion requirement are NOT implemented.
- **Strider** (Central Portal, Age 0): 30 HP, speed 0.32, 50 gold, 15 s, pop 1, almost no attack, fire-immune, stands and walks on lava (`LavaNavigation`, `canStandOnFluid`, lava malus 0). Vanilla Strider model and texture. RoN's "right-click to switch to Baby Hoglin" is NOT implemented.
- Both are Nether-only (`Civ`): Human and Nomad lists exclude them, Horde never had them. Icons use the vanilla spawn eggs; the Strider face icon is a placeholder (square cut from the body texture).
- Tests: `striderCrossesLava` (5-block lava strip), `marauderThirdHitStuns`, extended `netherUnitFrames`.
- Not checked in game: Strider on real lava lakes / pathing back out of lava, whether the AI Nether builds either unit, Marauder size and stun feel, Strider model animation with the vanilla `StriderModel`, portraits. Map Builder unchanged.

## v773 — Corpse Wagon uses the Grave Hauler model (NOT RUN IN GAME)
- New model for the Horde Corpse Wagon: 243-cube "Grave Hauler" (variant of Breakwall Catapult by @yair, CC BY; see CREDITS.md, note: the original Workshop page is marked "AI-used"). `tools/gen_grave_hauler.py` turns the bbmodel into `GraveHaulerQuads.java` + `textures/entity/grave_hauler.png` (512x512); `GraveHaulerModel` / `GraveHaulerRenderer` draw it (wheels spin with distance, arm / bucket / winch swing on each shot, boulder hidden while throwing). A square team-colour ring is drawn under the wagon (the model has no cloth).
- Checked offline: a software render of the rest pose matches the preview image of the bbmodel (geometry, rotation convention, UVs). The gen script has `--preview out.png`.
- Not checked in game: size (scale 0.30 = about 2.3 blocks long, 1.5 wide; hitbox unchanged 1.5 x 1.6), swing direction and timing, wheel spin direction, lighting / normals, texture memory (512x512), ring colour. The old siege-model corpse wagon code is still in the repo, unused. The glowing lantern of the old model is gone.
- v773 CI note: the first push failed to compile ("code too large": 1,400 quads as Java array literals exceed the 64 KB method limit); the quad data now lives in `models/grave_hauler_quads.bin`, read once at class load.

## v774 — Corpse Wagon bigger (NOT RUN IN GAME)
- Grave Hauler is drawn 1.4x bigger (about 3.2 blocks long, 2.1 wide, 3 tall; `GraveHaulerRenderer.SCALE`) and the Corpse Wagon hitbox is 1.8 x 2.0 (was 1.5 x 1.6). Not checked in game: whether the wagon now blocks narrow gaps or bridges, selection box vs the visible model, the team ring size. Map Builder unchanged.

## v775 — Corpse Wagon hitbox back to 1.5 x 1.6 (NOT RUN IN GAME)
- The hitbox is back to the original 1.5 x 1.6; the Grave Hauler stays drawn 1.4x bigger (`GraveHaulerRenderer.SCALE`). The team ring is based on the hitbox width. Not checked in game: whether the visible wagon looks too big for its selection box. Map Builder unchanged.

## v776 — Corpse Wagon icon = Zombie head (NOT RUN IN GAME)
- `VanillaIcons.FACE_HORDE["corpse_wagon"]` now cuts the face from the vanilla Zombie skin (same as the Zombie unit) with a rotten-flesh badge to tell them apart. Before, it fell back to the Zombie Head item. Only the unit icon changed (train menu / queue / command card); the selection portrait still renders the 3D model, the spawn egg and summon card are untouched. Not checked in game: whether the badge is readable at small sizes. Map Builder unchanged.

## v777 — Corpse Wagon icon without badge (NOT RUN IN GAME)
- The Corpse Wagon icon is the plain Zombie face cut from the vanilla skin, with no item badge, the same way the Creeper icon is a plain face (v776 had a rotten-flesh badge). It now looks identical to the Zombie unit icon; the two are trained in different buildings (Barracks vs Siege Workshop). Map Builder unchanged.

## v778 — Corpse Wagon icon = the 3D Zombie Head item (NOT RUN IN GAME)
- Removed the flat-face override of v776/v777: the Corpse Wagon icon is back to the vanilla Zombie Head item (the isometric green head, `VanillaIcons.SIEGE_ITEM`), which is what the unit icon code already used before v776. If the in-game icon is still something else in some menu (spawn egg, summon card, train queue), that menu uses another code path and needs a separate fix. Map Builder unchanged.

## v779 — Villager buildings re-shrunk without losing blocks; Watch Tower back to the RoN-scale model (NOT RUN IN GAME)
- Town Center, House, Mill, Barracks, Stable, Academy (University), War Workshop and Blacksmith are rebuilt from the full-size v752 models (`ron36` Pack3) with `tools/cut_lines.py`: whole repeated rows/columns/floors are removed (mirrored pairs on X and Z, cheapest first, outer walls never removed) instead of the V2/V4 slimmed schematics that dropped single blocks. Same footprints as before, so the frames are unchanged; they keep 20-45% more blocks (e.g. Mill 386 -> 540, Academy 326 -> 461).
- Villager Watch Tower is the v752 model again (375 blocks, 7x13x7). Guard Tower, Keep, Lumber/Mining Camp unchanged. Not checked in game: how the cut buildings look (roof rhythm, doors). Map Builder unchanged.

## v780 — Villager Watch Tower = the actual Reign of Nether watchtower (NOT RUN IN GAME)
- `watch_tower_human.json` is now converted straight from RoN's `watchtower.nbt` (GPL-3.0, SoLegendary) with `import_ron_nether.convert` plus the blue wool team marker: 5x14x5, 181 blocks. The Human frame for `watch_tower` is 5x14x5. Replaces the v779 7x13x7 model. Not checked in game: the ladder access and where garrisoned units stand. Map Builder unchanged.

## v781 — fix: block names of the re-cut Villager buildings converted to 1.20.1 (NOT RUN IN GAME)
- The v752 sources still held 1.21 blocks (crafter, oxidized lightning rod), so the v779 CI failed `templatesparseandworkernames`. The re-cut palettes now go through `import_packs.to_1201` (crafter -> crafting table, oxidized lightning rod -> lightning rod). Map Builder unchanged.

## v782 — Governor Center (Mill) no longer floats one block above the ground (NOT RUN IN GAME)
- The v752 Mill source had its floor on y=1 (no foundation row), unlike the other Villager buildings, so the v779 re-cut model sat one step above the terrain. The cut model is now shifted down by 1 (floor on y=0, as in the old slim model). Same footprint, 539 blocks. Not checked in game: how the entrance meets the ground. Map Builder unchanged.

## v783 — Villager buildings back to Reign of Nether's own structures (NOT RUN IN GAME)
- Town Center, Lumber Camp, Mining Camp, Mill (Governor Center), University (Academy) and Keep are now RoN's `town_centre`, `stockpile_oak` (both camps), `market_villagers1`, `library` and `castle`, converted by `tools/import_ron_human.py`, with the Human frames updated (Town Center 11x11x11, camps 6x7x6, Mill 12x10x11, University 7x7x7; Keep frame unchanged). Watch Tower is already RoN's (v780). House, Barracks and Blacksmith keep the Nova models. Stable, Siege Workshop and Guard Tower keep the Nova models because RoN has no Villager structure for them. Not checked in game: placement on slopes (RoN floors sit at y=0, no foundation row), the Keep's 19-high castle inside the 20-high frame, and the 6x7x6 camps' drop-off area. Map Builder unchanged.

## v784 — Villager House, Barracks and Blacksmith also RoN's own structures (NOT RUN IN GAME)
- `villager_house`, `barracks` and `blacksmith` from RoN replace the Nova Farm House, Barrack and Blacksmith (frames House 7x9x5, Barracks 10x9x8, Blacksmith 10x10x8). Now only Stable, Siege Workshop and Guard Tower (no Villager structure in RoN) keep the Nova models. The Nova models for the three are still in git history (v783) if a "custom building" mode is added later. Map Builder unchanged.

## v785 — Governor Center (Mill) = Nova v782 cut, Academy (University) = Nova v779 cut (NOT RUN IN GAME)
- Villager Mill is the Nova cut model on the ground (v782, 539 blocks, frame 11x12x11) and University is the Nova cut model (v779/v781, 461 blocks, frame 9x10x10), replacing the RoN `market_villagers1` (a market) and `library` (7x6x7). Everything else of the v784 set stays RoN's. Map Builder unchanged.

## v786 — Villager Militia: Villagers near a Town Center become Militia, unlocked by the Governor Center (NOT RUN IN GAME)
- New unit `militia` (RoN stats: 30 HP, 3.0 damage, 0.28 speed, 1 pop; mace, wooden shield, militia armour set), Villager (Human) only, not trained anywhere. New "Militia" button in the Villager panel (`GroupOrder.MILITIA`, `game/MilitiaConversion`): selected Villagers within 30 blocks of a finished Town Center turn into Militia, but only if the player owns a finished Governor Center (Mill); otherwise "Build a Governor Center to unlock the Militia." Like RoN's temporary Militia, they turn back into Villagers once they are more than 30 blocks from every Town Center (checked once a second), and Back to Work also turns selected called Militia back. Differences from RoN, not implemented: no walking to the Town Center first, Villager cargo / profession is not kept, no Bell of Arms, no Militia Bows research. The existing Call to Arms (garrison in the Town Center) is unchanged. Not checked in game: the button (it only shows when Villagers are selected, so Militia alone cannot be reverted by the button, only by walking away from the Town Center), the Militia model, voice and icon. GameTest `militiaNeedsGovernorCenter` only checks the roster, that the call is refused without a Governor Center, and that the entity exists. Map Builder unchanged.

## v787 — The Horde basic monster building = RoN Graveyard; old Bone Pit set aside as a custom building (NOT RUN IN GAME)
- The Horde Barracks slot (trains the basic monsters) is now RoN's `graveyard.nbt` (8x6x8 frame, 99 blocks) and is named "Graveyard" ("Graveyard - Train"). The old Bone Pit model is not deleted: it is kept in `tools/art_custom/horde/bone_pit.json` (+ `bone_pit_thumb.png`) for a future custom-building mode (there is no such mode in the mod yet, so for now it is not loaded). The name "Graveyard" that the Horde Blacksmith slot used is replaced by "Bone Pit" ("Bone Pit - Research"); that slot keeps its model. Menu images swapped to match (`horde_graveyard.png` = new drawing of the RoN model, made with a rough colour table, `horde_bone_pit.png` = the old Blacksmith image). Not checked in game: the Graveyard on slopes (floor on y=0), its small footprint vs the other Horde buildings, and the thumbnail. Map Builder unchanged.

## v788 — Villager Iron Golem is trained at the Blacksmith (NOT RUN IN GAME)
- `TrainRecipe.BLACKSMITH = [iron_golem]`; removed from the Siege Workshop list. Only the Villager civ has the Iron Golem, so the Nomad and Horde Blacksmith menus (Forge Tent, Bone Pit) stay research-only. The Villager panel title is now "Blacksmith - Train / Research" and the Iron Golem info text says "Trained at the Blacksmith." The GameTest roster check now expects the recipe at the Blacksmith and not at the Siege Workshop. Not checked in game: the Blacksmith menu with both train and research items, the golem spawn exit, and the rally point. Map Builder unchanged.

## v789 — Shaman Hut trains the Evoker; Fortified Wall removed (NOT RUN IN GAME)
- The Illager Shaman Hut (the University slot) now trains the Evoker (moved from the War Camp; `TrainRecipe.UNIVERSITY`), title "Shaman Hut - Train". The RoN Evoker does not exist in this mod (the Evoker is the Evoker-style caster), so only the Evoker moved. The Fortified Wall tech was the only tech of the University slot: it is deleted and "fortified_wall" is blacklisted for Human and Nomad (the Horde and Nether whitelists never had it), so no civ can build the Fortified Wall. Side effect, not decided with the project owner: the Villager Academy and the Horde Ritual Circle now have nothing to train or research. Not checked in game: the Evoker needs Age 2 (the Shaman Hut's Age) instead of the earlier War Camp availability, the AI's Evoker use, and the empty Academy / Ritual Circle menus. Map Builder unchanged.

## v790 — The Horde: Husk and Stray only after their research (like RoN's Laboratory) (NOT RUN IN GAME)
- New Horde techs at the Ritual Circle (University slot): `husks` and `strays`; `spider_jockeys` moved there from the Swamp Nest (it was the only existing Horde unit gate of this kind). `TrainRecipe.needsTech`: the Graveyard (Barracks slot) cannot train Husk until "Husk Zombies" is done, nor Stray until "Strays" is done (hidden/refused like Spider Jockeys). Costs are placeholders scaled from RoN (Husks 500F+500G, Strays 500F+500W, 200 s in RoN) to the mod's wood/gold economy (150W 250G / 250W 150G, 120 s) and are NOT balanced. Not done: RoN also converts existing Zombies into Husks when the research ends; here the Husk stays a separate unit. RoN's other Laboratory research (Drowned, Bogged, Poison Spiders, Possession, Mass Burials, Silverfish, Slime Conversion, Spider Webs, Sculk Amplifiers) has no unit or mechanic in the mod yet. Not checked in game: the Ritual Circle menu, locked Husk / Stray buttons, and the Horde AI (it does not train Husk or Stray by name). Map Builder unchanged.
- Also needed for this to be reachable: "university" added to the Horde whitelist (the Ritual Circle was not buildable by the Horde before) and the University building age lowered from 2 to 1 (Husk / Stray research is minAge 1; the Villager Academy and Illager Shaman Hut have nothing age-sensitive left there, the Evoker itself still needs Age 2). Not checked in game: how early the Horde can now build the Ritual Circle.

## v791 — Age system removed (NOT RUN IN GAME)
- Per the project owner: no more Ages (RoN has none; things unlock through buildings and research). Removed the 8 age techs (village / kingdom, raiders camp / warhorde, rite of the swarm / blight, hellfire / infernal), so the Town Center no longer shows an age-up button and the research menu no longer draws the age tag. `Tech` and `TrainRecipe` force `minAge = 0` (every unit / tech is available as soon as its building and research requirements are met), `Techs.buildingAge()` always returns 0 (every building can be built from the start, e.g. Guard Tower still needs its own tech, Siege Workshop still needs the Blacksmith), and the AI no longer saves up for an age-up (it used to stop training Villagers and keep a minimal army while "saving"). The Age class, `setAge` cheat / scenario action, and the `age` field in saves stay, unused (still 0). The old AoE2 age-linked civ bonuses (Japanese, Goths, Byzantines, Mongols) are inert as before. Left over: unused Age lang strings, tech icons, and the age ids in the generated `Civ` lists. Not checked in game: the Town Center menu without the age row, the whole early game now having Siege Workshop / Stable / Crypt etc. buildable at the start (they are only gated by their prerequisite buildings), the AI's build order pace, and balance (the Ages used to pace the match). Map Builder unchanged.

## v792 — Chainhook Brute replaces the Zombie Brute; new Stray Goat (NOT RUN IN GAME)
- Two Blockbench models added with a generic pipeline (`tools/gen_bbmodel_entity.py` → `models/entity/<name>.json` + `textures/entity/<name>.png`, drawn by `client/BbEntityModel` with CPU skinning and Blockbench animations). Previewed only with a software renderer (`tools/preview_bbentity.py`): both show the right shape and texture in rest pose; nothing was seen in game.
- Chainhook Brute (@yair, CC BY): replaces the Zombie Brute model at the Crypt and renames it (display name only; the id stays `zombie_brute`, so saves and recipes are unchanged). Plays the file's idle / walk / attack / hurt / death clips (attack and death are squeezed into the vanilla swing / death time). Scale 0.8 (about 2.6 blocks tall), hitbox 0.9 x 2.5.
- Stray Goat (@elma_taburlas, CC BY): new Horde unit `stray_goat` (20 HP, speed 0.33, pop 2, ranged, slowing arrows like the Stray), trained at the Graveyard only after the `strays` research. The file has no animations, so legs swing with the walk and the head follows the look direction.
- To check in game: both models' size and facing, team ring under the feet, Brute walk/attack/death clips look sane, goat legs swing the right way (diagonal pairs), the Stray Goat button appears at the Graveyard only after Strays is researched, Chainhook Brute name in the Crypt menu / info page / spawn egg.
- New game test `strayGoatAndChainhookBrute`.

## v793 — Economy and prices rebalanced to Reign of Nether's pace (NOT RUN IN GAME)
- Why: villagers gathered about 10x (wood) to 100x (ore) faster than RoN while unit prices were already close to RoN's, so everything was nearly free once a few villagers worked.
- Gathering (`GatherRates.workTicks`, `GatherRates` amounts, `DepositKind.GOLD` chunk 15): per worker about 1.2-2 resources per second like RoN (RoN: wood 15 per 12 s, wheat 4 per 2 s, ores 50-120 per 45-60 s). Log 8 wood per 6 s (4 hits per log), vanilla ores 12-24 gold per 10 s (3 hits per block), crops 8 per 4 s, berries 6 per 3 s, gourds 12 per 8 s, gold deposit 15 per 10 s. The player's own instant harvesting gets the same smaller amounts per block.
- Buildings (RoN wood / ore -> wood / gold): Town Center and Central Portal 350 wood 250 gold, House 90 wood, camps 75, Barracks / Graveyard 150, Blacksmith 100 + 300 gold, Watch Tower 100 + 75, Keep / Fortress 400 + 300, Stable and Hoglin Stable 150 + 50, Witch Hut 200 + 50, Crypt and Swamp Nest 150 + 75, Flame Spire 150 + 200, others in between. No building uses stone any more.
- Research: Husks 1000 gold, Strays 500 wood + 500 gold, Spider Jockeys 250 wood + 300 gold (all RoN, 200 / 200 / 100 s); every other tech costs 2.5x the old price and takes 2x as long (RoN-sized).
- Units with a RoN equivalent use its price / population / training time (gold = food + ore, wood = wood): Zombie and Husk 75 gold (18 s), Skeleton Archer and Stray 50 + 45, Spider 100 + 20, Slime / Magma Cube 80 + 40, Creeper 160, Iron Golem 250 + 50, Ghast 350 + 100, Wither Skeleton 325, Hoglin 210, Marauder 250 + 75, Militia 50 gold, Wolf 50 (scout dog), Battering Ram 550 + 50, Witch 130 + 40, Axeman 130 (still cheaper than Swordman 135). Units without an equivalent keep their old price.
- To check in game: a villager's income feels slow but steady (about 1-2 per second), a Barracks cannot be kept busy by 2-3 villagers, the first minutes are about villagers + a house + camps, not instant armies. AI games (Hard AI) still get past their first buildings. If it feels too slow or too fast change `GatherRates.workTicks` / amounts in one place.

## v794 — Windcaller for the Illager (Shaman Hut) (NOT RUN IN GAME)
- Note: the Evoker already exists in the mod as the `evoker` (named "Evoker" in game, heals + magic, trained at the Shaman Hut since v789); only the Windcaller was missing.
- New Illager unit `windcaller` (RoN Windcaller): 32 HP, speed 0.28, 3 pop, 200 gold + 60 wood, 35 s, magic attack 3.6 every 3 s, range 22, unarmored. Trained at the Shaman Hut. Style `MAGIC`: fires a crit-trail bolt through the normal arrow pipeline (so the damage table and armour apply); each hit pushes the target back (`StrayEvents.apply`). Vanilla Illusioner skin, illusioner voice, spawn egg and summon card.
- Not done from RoN: flying toggle, Evoker fang lines / Vex research.
- To check in game: Shaman Hut shows Windcaller next to Evoker, bolt trail visible, knockback strength feels fine, Illusioner texture displays on the Illager frame, button icon.
- New game test `windcallerRules`.

## v795 — Villager Wizard (Wizard Npc model) at the Academy (NOT RUN IN GAME)
- New Villager (Human) unit `wizard`: 28 HP, speed 0.26, 3 pop, 180 gold + 40 wood, 32 s, magic bolt 3.2 every 2.5 s, range 20, unarmoured; trained at the Academy (University slot, the Illager Shaman Hut and Horde Ritual Circle do not get it). Same bolt pipeline as the Windcaller (no knockback).
- Model: "Wizard Npc" by @phillay (CC BY, AI-used) through `BbEntityModel`; clips idle / walk / attack / cast / death (cast loops while it has a target). Scale 0.62 (about 1.8 blocks plus the hat). Previewed only with the software renderer (rest pose looks right); nothing seen in game.
- To check in game: Academy shows Wizard, model size and facing, cast / attack / walk clips look sane, bolt visible, team ring, name and icon (icon is the villager face with a blaze rod for now).
- New game test `wizardRules`.

## v796 — Wizard throws fire and cleanses allies (NOT RUN IN GAME)
- The Wizard's bolt is now a burning one (`UnitRangedAttackGoal`: arrow on fire 5 s, blaze-shoot sound), so every hit sets the target ablaze.
- Dispel (`AoeUnitEntity.wizardDispel`): every 2 s the Wizard removes all harmful effects (poison, slowness, wither, weakness...) and extinguishes fire on itself and on allied units / villagers within 7 blocks (happy-villager sparkles, cast sound). Helpful effects stay. Strays' slow, Cave Spider poison and Witch drain are cleansed too, so the Wizard counters the Horde's status effects.
- To check in game: bolt shows flames and burns, burning ticks do not look too strong against low-HP units, cleanse sparkles appear on poisoned/slowed allies, Strays' slow gets removed fast.
- `wizardRules` now also tests the cleanse.

## v797 — Gilded Tusker (Nether ballista) (NOT RUN IN GAME)
- New Nether siege unit from the "Stormbolt Ballista" model by @yair (Piglin version supplied by you). Trained at the Military Portal: 280 gold + 120 wood, pop 3, 45 s, 40 HP, range 26, direct-fire siege bolts (same code as the old Scorpion path in `SiegeAttackGoal`), hits units and buildings. Nether only.
- Clips: loaded_idle at rest, roll_out while moving, aim when it has a target, loose on each shot. wind_back (reload) is not wired.
- To check in game: model size (0.9 scale, hitbox 1.8 x 1.6), which way the bolt points, wheels turning, bolt hits buildings, Military Portal shows the card with its (placeholder Piglin face) icon, death tips the cart over.
- New game test `gildedTuskerRules`.

## v798 — Unit icons no longer magenta; Governor Center back to the RoN model (NOT RUN IN GAME)
- Icons: a unit of another civ (Nether Piglins / Hoglin / Ghast / Blaze / Marauder..., Horde units, Nomad units) in a mixed selection now uses its own face (`VanillaIcons.face` also searches the Nether table). If a unit still has no icon file, `UnitStats.drawIcon` draws its weapon item (or an iron sword) instead of the missing-texture square. Log showed missing `textures/gui/unit/<id>.png` for wither_skeleton, strider, piglin_*, phantom, marauder, magma_cube, hoglin(_rider), gilded_tusker, ghast, blaze, elf_warden, elf_ranger.
- Governor Center (Mill) is back to the v784 model, RoN `market_villagers1` with frame 12x10x11 (the Nova cut from v782/v785 had the floor problem). University keeps the Nova cut. Map Builder unchanged.
- To check in game: select a mixed army, no magenta squares; Governor Center sits flat on the ground.

## v799 — Wizard drawn bigger (NOT RUN IN GAME)
- Wizard model scale 0.62 -> 0.82 (about 2.4 blocks tall with hat and staff, like the other full-size units), hitbox 0.65 x 2.2, shadow 0.6.
- Gilded Tusker scale 0.9 -> 1.3 (about 3.6 blocks long), hitbox 2.2 x 2.0, shadow 1.6.

## v800 — Spider Jockey rider raised again (NOT RUN IN GAME)
- RoN has no Spider Jockey unit: the "Spider Jockeys" research only lets Skeletons / Strays mount a Spider, with vanilla seat offsets (Spider bbHeight x 0.5, Skeleton -0.6; RoN overrides nothing for them). This mod already did the same since v732, but the rider still sank into the Spider's back (only the head showed).
- Mounted Skeleton / Stray seat on a Spider is now 0.40 blocks higher than vanilla (Cave Spider 0.28), and the old merged Spider Jockey model (egg / scenario only) is raised to the same height. The number is an estimate: check in game that the torso shows above the back and the rider does not float; tell me up or down and by how much.

## v801 — Icons of 3D-model units show the model's real face (NOT RUN IN GAME)
- Chainhook Brute (`zombie_brute`), Stray Goat and Wizard now use icons rendered from their own models (`tools/render_bbicon.py`: head / sack / hat+beard bones seen from the front, 64x64, `textures/gui/head3d/<id>.png`) in every civ view, instead of vanilla skins with badges. Siege units (Gilded Tusker, Grave Hauler...) are left as they were.
- Game test `head3dIcons` checks the three files exist. To check in game: the selection grid, training buttons and unit panel show the sack-head brute, the grey stray with horns and the bearded wizard in a blue hat.

## v802 — Governor Center back to the Nova cut (NOT RUN IN GAME)
- Governor Center (Mill) uses the Nova v782 cut again (11 x 12 x 11 model, 539 blocks, frame 11 x 12 x 11) instead of RoN's `market_villagers1` (12 x 9 x 11). v782 had made it sit at ground level; check the floor in game again.

## v803 — Governor Center = the original Nova model (NOT RUN IN GAME)
- Governor Center (Mill) is the original Nova model again (v752 import with 1.20.1 block names: 13 x 15 x 13, 714 blocks, frame 13 x 16 x 13), not the cut-down 11 x 12 x 11 version. v782 had cut it because the whole building sat one block above the ground; check the floor again and tell me if it still floats.

## v804 — Governor Center lowered 1 block; Witch rebuilt on RoN's numbers (NOT RUN IN GAME)
- Governor Center (original Nova model) is shifted down one block: the 8 loose dirt blocks of the bottom layer are dropped and the floor block at the centre is left empty for the core, model 13 x 15 x 13 (705 blocks), frame 13 x 15 x 13. Check that the floor now sits on the ground.
- Witch (Horde, Witch Hut) now follows RoN's WitchUnit: 40 HP (was 18), speed 0.25, throw range 8 (was 14), 180 gold + 90 wood (RoN 90 food + 90 wood + 90 ore), pop 3, 35 s, takes 40% of magic damage (RoN magicDamageResist 0.6: tagged magic damage and attackers with Magic attack type, e.g. Evoker, Wizard, Blaze, Ghast).
- Potions: lingering harming pool radius 3, 5 s, 6 damage per second to enemies, never thrown at undead; lingering regeneration pool gives Regeneration II to allies in it (cooldown 10 s); Healing Potion heals 8 with falloff in radius 4 (cooldown 12 s); new Water Potion puts out burning allies (cooldown 8 s).
- Three new Witch Hut researches like RoN: Extended Lingering Potions (250 wood + 250 gold, 140 s, pools last 10 s), Healing Potions (350 + 350, 180 s, needed to throw the healing potion), Water Potions (250 + 250, 140 s, needed for the water potion). Horde only.
- Not copied from RoN yet: the player's manual potion buttons (targeted throws), garrisoned Witch range 16.
- Game tests: `witchThrowsPotions` now grants healing_potions first; new `witchRonRules`.

## v805 — RoN production queue: global panel + behaviour (NOT RUN IN GAME)
- New server→client `QueueSync`: every building of the player pushes its queue (on enqueue/cancel/finish and every second while training). Client `GlobalQueue` merges all queues into one panel under the resource bar: 5 icons per row, identical items stacked with a count, grey overlay that drains with progress, tooltip with name + percent, click selects the building (cycles between buildings holding that item) and centres the camera.
- Behaviour: queue limit 10 → 30; a collapsing building refunds its whole queue; the old per-building queue row is unchanged.
- Test: `queueRonRules`. Check in game: queue units in two barracks, see both on the panel; click an icon; destroy a building with a queue and see the refund.

## v806 — Villager economy techs (NOT RUN IN GAME)
- New Villager-only techs (Illager / Horde / Nether do not get them): Golem Smithing (Blacksmith, 200 gold + 150 wood, 90s; Iron Golem can no longer be trained until researched, like RoN), Resource Capacity (Town Center, 200 gold + 200 wood, 90s, +75% carry on top of Heavy Satchels). No food-gathering techs (removed on request).
- Test: `villagerEconTechs`. Check in game: Iron Golem button is hidden until Golem Smithing is done; carry limit rises after Resource Capacity.

## v807 — Age leftovers removed, tech renames (NOT RUN IN GAME)
- Removed the Age line from the resource column, the "Start age" lobby setting and the `/aoe2 ... age` cheat command (the Age system itself was already inert since v791).
- Renamed 16 techs that still had Age of Empires II names (ids unchanged, so saves keep working): Masonry→Stonecutting, Architecture→Buttressing, Murder Holes→Boiling Oil, Conscription→Drill Orders, Spies→Informants, Caravan→Pack Mules, Coinage→Tax Collectors, Banking→Treasury, Guilds→Merchant Guild, Ballistics→Aim Tables, Chemistry→Alchemy, etc.
- README now states the design: no Ages, two resources (Warcraft III style), own tech tree.
- Check in game: the lobby settings list has no Age row and the buttons are evenly spaced; the resource column ends with the population row.

## v808 — core block blends into the building (NOT RUN IN GAME)
- The coloured core cube is gone: core blocks are now invisible blocks drawn by `CoreBlockRenderer`, which shows the template block at the core cell (nearest solid floor block, rotated) so the building looks continuous. The mimic block is stored in the block entity (`Mimic` NBT) and synced to clients. A core with no known template block (placed by hand) still draws the old coloured model.
- Check in game: Town Center, Barracks, Governor Center and a freshly built (construction-finished) building show a floor block instead of a coloured cube; walking/selecting is unchanged; reload the world and it still looks the same; the mimic block must not flicker with Gloom/Nether zone spreading.

## v809 — dead Age of Empires II tech leftovers deleted (NOT RUN IN GAME)
- The old AoE2 techs (Masonry, Architecture, Chemistry, Banking, ...) were already absent from the tech registry since v572 (test `oldAoe2TechsAreGone`); this build removes what was left behind: their 22 lang entries (the v807 renames are gone with them), the unused Chemistry projectile-spark effect and its hooks, and the Age-name tech entries. No gameplay change; the remaining techs (unit/ability unlocks, Resource Capacity, Golem Smithing, stat and economy techs) are untouched.

## v810 — RoN techs: Nether (Piglin), Horde, Villager enchants (NOT RUN IN GAME)
- Nether (10): Resource Capacity (Civil Portal), Brute Shields, Cleaving Flails, Greedy Tridents, Cube Magma (Military Portal), Bloodlust, Soul Fireballs, Charred Bones, Wither Death Clouds (Fortress), Blaze Firewall (Flame Spire). RoN's manual abilities are automatic here: Brute Shields = a standing Brute takes 34% of projectile damage; Bloodlust = below half health, speed and strength; Cube Magma / Blaze Firewall = burning the enemies around the target; Soul Fireballs = slowness around the impact; Wither Clouds = on death. Not copied: Advanced Portals and Item Backpacks, Commercial Portal (no equivalent mechanics).
- Horde: Mass Burials (Graveyard keeps up to 8 finished units while population is full, releases them when room frees up) and Slimy Conversion (enemy killed by a slime becomes a slime, big or small by size).
- Villager (Library = University): Vigor (mage cooldown -25%), Zeal (+25% damage), Breaching (melee hit makes target take +20% damage for 5s), Fortifying (+2 absorption per 5s up to 6).
- Costs are RoN's, converted to gold (= food + ore) and wood. Test `ronTechSets`.

## v811 — three Piglin buildings for the Nether from Reign of Nether (NOT RUN IN GAME)
- New Nether buildings (RoN structures converted by the existing importer): **Bastion** (9x13x9, 175 wood + 150 gold; researches Brute Shields, Greedy Tridents, Cleaving Flails), **Wither Shrine** (9x9x9, 150 wood + 200 gold; Charred Bones, Wither Death Clouds), **Basalt Springs** (10x8x9, 150 wood + 200 gold; Cube Magma). They spread the Nether zone like the other Nether buildings and appear in the build menu after the Flame Spire. The research moved there from the Military Portal / Fortress, so those buildings lose the techs.
- Not added: Piglin Market (Commercial Portal), Netherwart Farm, Transport Portal, Infernal Portal and Pocket Portal (the mod has no matching mechanics: no food, no heroes, no teleport network). Magma Cubes are still trained at the Military Portal.
- Check in game: all three buildings place and finish; the Nether zone grows around them; the research panel opens and lists the techs; the structures look right (the Wither Shrine has a skull, Basalt Springs a lava cauldron).

## v812 — Villager Academy = Reign of Nether's Library (NOT RUN IN GAME)
- `university_human.json` replaced by RoN's `library` (7x5x7 plus a team-colour marker: frame 7x7x7, 99 blocks). The previous Nova version (9x10x10) is replaced; bigger options considered and not used: Nova original 15x14x16, RoN `library_grand` 7x6x7.
- Check in game: the Academy places and finishes, units trained there (Wizard, Windcaller, Evoker) come out at a sensible spot, the team marker on top shows the player colour, and the core cell (centre of the floor) looks like the floor.

## v813 — Nova Academy archived as a custom building (no game change)
- Added `tools/art_future/custom_buildings/villager_nova/` with the Nova Academy (original import 15x14x13, 651 blocks; and the slim 9x10x10 version used in v785-v811) next to a README, like `horde_nova/`. Not loaded by the mod; the in-game Academy stays RoN's Library.

## v814 — Evoker becomes the pure RoN Evoker (NOT RUN IN GAME)
- Illager `evoker` (still trained at the Shaman Hut) is a ranged MAGIC caster with the "mage" tag (Vigor/Zeal apply): 40 HP, 260 gold, 3 pop, 35 s; the Monk heal/convert behaviour is gone.
- Attack copies RoN's EvokerUnit: line fangs (10 fangs, 1.25 apart, range 10) or, when the target is within 3 blocks, circle fangs (5 at r1.5 + 8 at r2.5); 8 s cycle; vanilla fangs skip allies.
- Shaman Hut tech Evoker Vexes (800 gold, 120 s): Evokers auto-summon 3 vexes for 30 s, 60 s cooldown (RoN's autocast). The channel times and manual toggle/ability buttons are not copied.
- Not verified in game: fang damage vs. balance, vex behaviour, AI use of the unit.

## v815 — RoN day/night, attack warnings, range circles (NOT RUN IN GAME)
- Day/night copied from RoN: the vanilla cycle runs again (the mod used to freeze noon). Day = (500, 12500]. Dusk/dawn are announced to everyone with RoN's wolf howl / rooster (copied .ogg, CREDITS).
- Night sources = Horde Town Centers (RoN Mausoleum): the oldest of each owner 60 blocks, others 40. The Crypt is no longer a source; the v630 Gloom buffs (+10% speed, regen, -1 armor outside) and the v646 darkened ground are removed (RoN has none of them).
- Undead units (zombie, zombie brute, skeleton archer, stray, wither skeleton, phantom, and the coming drowned/zoglin/witherborn) burn every 10 ticks in daylight under open sky unless in water/rain/snow or inside any night source (RoN NightUtils). Husks do not burn. GameTest server is frozen at midnight so fights in tests are not decided by sunburn.
- Client sky follows the real server time; inside a night source it slides to midnight (100/tick, 500 in RTS far from dawn/dusk). RoN clock on the minimap corner with tooltip (time, time until night/day, "time is distorted").
- Range circles (RoN BlockClientEvents): night sources always drawn (black, culled where another night circle covers), green when selected; a selected building shows its arrow range (Town Center 24, towers 26-28) or the Villager Call to Arms range (30); the ghost being placed shows the same (Horde Town Center: 40 night).
- Attack warning follows RoN: warn only when off-screen (farther than 2x the view), 15 s cooldown, flickering "!" button under the idle-villager button for 30 s: left click = move the camera there, right click = ignore 30 s.
- Not verified in game: sky darkness at night in RTS view, circle placement/height, clock and alert button positions, whether undead burn sensibly in real matches.
- v815 units (RoN): Drowned (Horde; research Drowned at the Ritual Circle turns every Zombie into a Drowned, Drowned kills of Villagers/Piglins rise as your Zombies), Zoglin (Horde Barracks/Graveyard, 140 gold), Silverfish (Horde research: 10% per hit a damaged building releases a silverfish living 10 s), Baby Hoglin (Nether Central Portal scout, 50 gold), Witherborn (Nether hero at the Wither Shrine: free, 5 pop, max 1, hits wither, does not burn; hero levels/abilities/revive not done yet). Vanilla models/textures/sounds. Not verified in game.
- v815 abilities (RoN buttons + autocast): a row of ability buttons above the command grid for the selected units. Left click casts (targeted: then left click the ground, right click / Esc cancels), right click toggles autocast (green frame); yellow frame = active mode / raised shield; dark overlay = cooldown. Evoker: Fangs Line/Circle (mode, default line; circle range 3), Summon Vexes (Evoker Vexes research, 60 s, 3 vexes 30 s, autocast when enemies within 20). Brute/Headhunter/Hoglin/Marauder: Bloodlust (research, 5 s cd, costs health, +20% speed +60% attack speed 10 s, regen). Brute: Raise Shield toggle (research; half speed, -66% projectile damage). Wither Skeleton: Wither Cloud (research, 50 s, 15 s of Wither II + Weakness clouds). Blaze: Firewall Shot (research, 20 s, fire line up to 15). Witch: Healing/Water (research)/Regeneration/Harming potions (cooldowns 12/8/10/10 s, autocast on by default = the previous automatic behaviour). Spiders: Spin Webs (new Swamp Nest research, 30 s, cobwebs 6 s, range 8). The former automatic versions (shield when standing, bloodlust under half HP, wither cloud on death, blaze splash fire) are removed. Not done: Attack Ground, Roar, Call Lightning, Enchant/Equip, hero abilities. Not verified in game: button placement, targeting, visuals.

## v816 - Castle (Villager) and Stronghold (The Horde) names - NOT RUN IN GAME
- The Villager Keep was already the Reign of Nether `castle` structure and the Horde Keep the RoN `stronghold` (v765); re-running `tools/import_ron_horde.py` gives byte-identical files. Only the displayed names changed: Villager "Castle", Horde "Stronghold", Illager stays "Great Outpost". The internal id is still `keep`. No Ravager and no Warden were added.
- To check: the build menu, the training panel title and the University tech "Castle / Stronghold" show the right names per faction.

## v817 - Iron Golem built as a structure, like RoN - NOT RUN IN GAME
- The Iron Golem is no longer trained at the Blacksmith. As in RoN, the Villager places a small "Iron Golem" structure (RoN `iron_golem` structure, 50 wood + 250 gold, needs a Blacksmith and the Golem Smithing tech); builders construct it and when it is finished it disappears and an Iron Golem unit of the owner appears in its place. Villager only (the structure is hidden for Illager, Horde and Nether). The AI no longer builds Iron Golems (it trains units, it does not place this structure).
- Stats set to the RoN values: 120 HP, 10 damage, one hit every 2.5 s, speed 0.22, no armor (Balance row; armor type stays Heavy but with 0 armor points). Cost of the unit stays 4 pop.
- To check in game: the Iron Golem button in the Villager build menu (after Golem Smithing), the build time (25 ticks per layer, 5 layers, maybe too slow or fast), the golem appearing at the right spot and not stuck in the removed blocks, the 5x5x3 shape with the blue wool on top.

## v818 - Bonecrack Crawler and Flittermass Swarm at the Stronghold - NOT RUN IN GAME
- The Horde's Stronghold (Keep) now trains two monsters (models by @yair, CC BY): **Bonecrack Crawler** (190 gold + 50 wood, 3 pop, 34 HP, fast 0.35, 4.2 damage; max 4 alive) and **Flittermass Swarm** (220 gold + 80 wood, 4 pop, 45 HP, 0.24, fast weak bites; max 2 alive). The limit counts units alive plus queued. The numbers are guesses, not balanced.
- Abilities (button + autocast, on by default): Crawler **Scream** (25 s, enemies within 7 blocks get Slowness II + Weakness for 5 s); Swarm **Bat Swarm** (30 s, range 12, enemies within 4 blocks of the target get Wither + Slowness for 8 s) and passive **Siphon** (heals half the damage of every bite). Neither unit burns in daylight (not in the undead list).
- The Villager Castle and the Illager Great Outpost train nothing (the rally button is hidden for them).
- To check in game: the Stronghold training panel, the two models in game (scale: Crawler 1.0, Swarm 0.9; the Crawler is about 2.6 blocks long), the scream clip playing when the ability fires, the face icons, the unit cap message when the 5th crawler is queued, whether Scream is too strong when autocast every 25 s.

## v820 - Boomhand Gunner at the Villager Castle, Stronghold as a night source - NOT RUN IN GAME
- The Villager **Castle** (Keep) trains the **Boomhand Gunner** (model by @yair, CC BY): 300 gold + 100 wood, 4 pop, 45 s, 48 HP, speed 0.27 (was 0.22), Heavy armour 1; **max 3 alive** (alive + queued). Horde and Illager do not get it.
- Close combat: a burst of 5 **fire charge** pellets (2.7 damage each, Siege attack; was 5): x1.9 point-blank falling to x0.3 at 9 blocks, so about 25 total at point-blank, 16 at 5 blocks; targets burn 4 s; shot every 4.5 s. It walks up to about 5 blocks before firing.
- Against buildings: shells from about 13 blocks, 10 x 0.8 x 2.2 = 17.6 damage per shot every 4.5 s (about 2x a Rocket Soldier).
- Ability **Powder Burst** (button + autocast, 22 s): ring blast, 8 damage, knockback and burning to every enemy within 4 blocks; autocast when 2 enemies are close (or 1 below half health).
- The **Stronghold** is now a night source like RoN (radius 60, fixed; only for the Horde). To check in game: the night zone around a Stronghold, the range circle while placing it, the muzzle flash in the fire clip, whether 47 point-blank damage is too much, the unit cap message when the 4th is queued.

## v822 - Unit price rebalance (gold + wood only) - NOT RUN IN GAME
- Prices were re-derived from a rough power score, sqrt(effective HP x damage per second) x (1 + range/60), at about 19-22 resources per point (Villager 22, Illager 20, Horde 19, Nether 20), then adjusted by hand for roles and abilities. Only gold and wood are used; no RoN resource is converted. Stats, pop and training times are unchanged. Elf Warden / Elf Ranger, Militia, Iron Golem, Field Medic, Witherborn, Silverfish and the other cheap utility units were left as they were.
- Cheaper: Ashigaru stays near, Rocket Soldier 160g+70w, Bombard 220g+70w, Gyrodyne 180g+70w, Zombie Brute 160g+40w, Flittermass Swarm 180g+60w, Witch 150g+70w, Spider Jockey 150g+40w, Corpse Wagon 150g+70w, Wither Skeleton 190g+30w, Ghast 260g+75w, Hoglin 150g+25w, Battering Ram 260g+120w (was 550g+50w), Gilded Tusker 230g+100w, Boomhand 280g+90w.
- Dearer: Piglin Grunt 75g+15w (was 50g), Piglin Brute 150g+30w (was 120g), Swordman 150g+20w, Magma Cube 130g+60w, Evoker now 200g+60w (was 260g, no wood).
- To check in game: the opening build of each faction (can a player afford a first army with only gold + wood?), the Horde swarm cost per pop, Battering Ram value, Nether Grunt spam.

## v823 - Marauder, Magma Cube and Slime back to the RoN code and model - NOT RUN IN GAME
- **Marauder**: RoN model, texture and animations (idle, walk, run while Bloodlust, slam attack, swing attack for every third hit; hitbox 1.4 x 2.7 like RoN). Stats as RoN: 140 HP, 7 damage every 2.5 s, speed 0.28, no armour points. Big hit (every 3rd attack): +3 damage, knockback, 2 s stun. Cleaving Flails now only on the big hit: the 2 nearest enemies within 2 blocks take 2 less damage and are stunned 1 s. Price 300 gold + 100 wood, 4 pop, 40 s.
- **Slime**: size 2 = 50 HP, 2 damage per size every 2 s (row: 50 HP, 4 damage, 40 ticks), speed 0.25; size 1 = 15 HP, 2 damage. Price 110 gold + 50 wood. Sizes 1..6 HP 15 / 50 / 90 / 135 / 180 / 225 as before.
- **Magma Cube** is now a sized unit like the Slime (starts at size 2, 1..6, eats friendly Slimes / Magma Cubes, shrinks when hurt without spawning small ones). Targets hit by size 2+ burn for 40 ticks per size; melee attackers that hit it burn for 20 ticks per size; it is immune to fire damage. Cube Magma now needs size 4+. Price 130 gold + 60 wood.
- To check in game: the Marauder model scale and walk / run / slam / swing clips against the attack timing (the hit lands a few ticks into the clip), the stun and cleave, the Magma Cube growing and rendering at larger sizes, the Consume button for Magma Cubes, the face icon (RoN's 12 x 12 head enlarged).

## v824 - the rest of the RoN Marauder / Slime / Magma Cube behaviour - NOT RUN IN GAME
- **Slime and Magma Cube movement as RoN**: rolling in bursts (12 ticks rest, 4 wind-up, 6 burst) when far from the target, hopping when the target is within 6 blocks; the body rolls a quarter turn per ~3 blocks (renderer rotation about X), settles on the nearest quarter at rest; squish on landing / take-off as vanilla Slime (the Magma Cube's body slices spread with it); particles and squish sound on landing; units float in water / lava; step height 1.15.
- **Cube Magma as RoN**: a size 4+ Magma Cube with the research leaves walkable magma (new block `walkable_magma_block`, 1 / 5 / 9 / 13 / 21 blocks around it by size) every second and on landing, on natural ground (dirt, sand, stone, gravel, soul sand, nether stone) for 5 s; it hurts everyone but sneaking, fire-proof creatures and Nether units for 3 every second. The old burn-around-the-target effect is gone.
- **Marauder** now crossfades between its clips like RoN (8 ticks, a third of that into attacks).
- Not ported: the netherite chestplate texture of RoN's Brute / Marauder (no such item here), RoN's per-unit "forceJumping" flag, the Slime / Magma Cube consume autocast scan (the Consume button works).
- To check in game: that rolling units still reach their targets and attack (attack range for big cubes), that the roll does not look sideways when hopping, the magma floor appearing and vanishing, the Magma Cube's slices spreading when it squishes.

## v825 - Nether spread exactly like Reign of Nether's Piglin NetherZone

- The Nether faction's ground conversion now follows RoN's `NetherZone`: every 5 ticks the range grows by 0.1 (the mod keeps its own ranges, Central Portal 24 -> 40 and every other spreading building 12 -> 32, because with RoN's 6 -> 30 and 3 -> 20 the Nether AI could not find a building spot and failed `aiplaysnether`), and each step scans a 3D volume (x/z +-range, y +-range/2) converting blocks with chance `(1 - d^2/max^2) / 10`. Water touching 3 or more obsidian blocks converts for sure, blocks inside buildings are skipped, plants above a converted block become Nether plants, water <-> lava keeps its flow level, and after reaching the max range the zone scans 60 more times.
- When the building is destroyed (or the new game rule `aoe2DoNetherConversion` is set to false) the zone shrinks by 0.05 per step and gives blocks back to the Overworld: 10% of the Nether blocks outside range + 5 per step, skipping blocks held by another zone that is still spreading; it finishes after 60 more steps. The block table is RoN's `NetherBlocks` (netherrack <- stone, crimson nylium <- grass/dirt, soul soil <- sand, soul sand <- gravel/clay/farmland, blackstone <- deepslate/tuff, basalt <- andesite/diorite, nether bricks <- stone bricks, crimson stem / nether wart block <- logs / leaves, lava <- water, ...).
- Differences kept on purpose: ores are NOT converted (gold ore etc. are the match's gold mines), the old per-block memory of original blocks is gone (RoN's reverse table is used, so netherrack goes back to dirt), and the placement rule "more than 80% Nether ground" for Nether buildings is unchanged. A new zone still converts its small start radius instantly so the first building has ground.
- Not verified in game, only by CI GameTests. To check: how fast the ground turns around a new Central Portal (conversion is now random per block instead of per column), server load while two or three zones are spreading, and that destroying the portal slowly turns the land back.

## v826 - Gilded Tusker moves to the Fortress

- The Nether Ballista (Gilded Tusker) is now trained at the Fortress instead of the Military Portal. The Military Portal keeps RoN's set (Brute, Headhunter, Marauder, Hoglin, Blaze, Wither Skeleton, Magma Cube, Ghast) plus the mod's own Piglin Marksman. Central Portal (Grunt, Baby Hoglin, Strider) already matched RoN. Hoglin Rider still comes from the Hoglin Cavalry research, as in RoN.
- Removed the leftover `camel_rider` from the Nether whitelist (it could never be trained: Nether has no Stable).
- To check in game: the Fortress shows a training button for the Tusker, and the Nether AI still builds a working army (it may now need a Fortress for its siege).

## v827 - Lava Tank (Nether flame tank)

- New Nether unit, trained at the Fortress with the Gilded Tusker: 260 gold + 110 wood, 4 pop, 80 HP, armour Heavy 2, speed 0.2. It uses the owner-supplied "Piglin Lava Tank" model.
- Attack: a short fire cone (range 6, about 40 degrees either side of the target) every 12 ticks, 1.2 damage on the magic damage table (x2 against Heavy armour, x0.75 against Medium) to every foe inside plus 3 s of fire; foes behind it are untouched. Against buildings it must drive up close (4.5 blocks) and deals about 10 damage per second with a fire jet. Allies are never hit; fire-immune units only take the direct damage.
- The wheels roll while it moves and the cannon follows the look pitch. There are no animation clips in the model, and the unit icon is still a Piglin face placeholder.
- Also changed: `tools/gen_bbmodel_entity.py` accepts Blockbench files that keep groups only in the outliner tree.
- To check in game: the model size and facing (hitbox 2.4 x 2.2, drawn at scale 0.55), that the fire cone looks right, that the tank walks up to buildings, and whether the price and damage feel right next to the Gilded Tusker. Nothing has been run in game.

## v828 - Dead AoE2 code cleanup, batch 1 (no behaviour change)

- `BaseArmor`: removed 83 entries of old AoE2 units that no longer exist in `UnitType` (Cataphract, Longbowman, ships, ...); 12 entries for the current units stay. `BonusArmor`: its two Cataphract rows are gone, the table is empty.
- `Civ`: removed 20 ids that appear nowhere else in the code (old ship / archer-armor / fletching techs).
- Audit result for the next batches (nothing removed yet): 61 current units are all available to some faction; 4 buildings are available to none (`market`, `guard_tower`, `keep`, `fortified_wall`); about 100 more old ids are still referenced in `CombatEvents`, `ModItems` / `ModArmorMaterials` (armour and spear items of removed units), `SiegeModels` (AoE2 siege models), `VanillaIcons` (old Age icons), `Garrison`, `UnitPop` and `AoeUnitEntity`.
- To check: the game still starts and units keep their armour values (only units listed in `BaseArmor` changed nothing).

## v829 / v830 - Dead AoE2 code cleanup, batch 2 (no behaviour change)

- Removed `ChieftainsEvents` and `VarangianEvents` (their unit / tech no longer exist).
- NOT removed, on purpose (v830): the old held-item bonus table in `CombatEvents` (and `BonusArmor`). No current unit uses it, but `tools/sync_weapons_mod.py` reads it to build the standalone "AoE2 Weapons Only" mod (`weapons-mod/`, bonus vs mounted / when riding); deleting it made the CI sync check fail and would have emptied that mod's bonuses. The old weapon and armour items in `ModItems` / `ModArmorMaterials` are that mod's content too, so they stay as well.
- Cleanup that remains safe for later: `SiegeModels` (old AoE2 siege models), `VanillaIcons` Age icons, `AoeMeleeGoal` fire lancer / ninja branches, `Garrison`, `UnitPop`, and the 4 buildings no faction can build. Anything that touches `ModItems`, `ModArmorMaterials` or `CombatEvents` must keep `python3 tools/sync_weapons_mod.py --check` green.

## v831 - Dead AoE2 code cleanup, batch 3 (no behaviour change)

- Removed 13 unused AoE2 siege models from `SiegeModels` (wagon_laager, capped_ram, siege_ram, onager, siege_onager, scorpion, heavy_scorpion, trebuchet, oil_smithy, rocket_cart, heavy_rocket_cart, fork_cart, heavy_fork_cart). Kept: battering_ram, mangonel, bombard_cannon, mounted_catapult, corpse_wagon.
- Removed the dead fire lancer / shuriken branches in `AoeMeleeGoal` and `UnitBuildingAttackGoal`, 8 old Age / rite icons in `VanillaIcons`, and fork_cart / onager entries in `Garrison` / `UnitPop`.
- Left alone on purpose: the 4 buildings no faction can build, `ModItems` / `ModArmorMaterials` / `CombatEvents` (weapons-only mod), and small `capped_ram` / `siege_ram` tag checks (harmless).
- To check: all siege units (Battering Ram, Mangonel, Bombard Cannon, Mounted Catapult, Corpse Wagon) still render with their models.

## v832 - Lava Tank icon placeholder

- Lava Tank icons (unit badge and portrait) now show a plain Lava Bucket item (same way as the other siege units). Visual only.
- To check: the Lava Tank shows a Lava Bucket icon on its Fortress training button and in its unit frame.

## v833 - Start-of-match placement chip and missing item models (from the first in-game log)

- The Custom-map starting Town Center / Central Portal is free, but the placement chip showed 350 wood / 250 gold in red. The chip now shows "FREE".
- Added the missing item models `marauder` and `strider` (spawn egg + summon card); the log warned "Unable to load model" for them (purple-black item icon).
- Log review: no crash. The `java.lang.Throwable: who called exit` trace is a deliberate debug trace, and the "Object did not get ID it asked for" lines are normal Forge registry warnings in dev.
- Still to look at: `zombie_brute` armour item models have missing textures (warning only); the red X marker seen on the grass while placing the Town Center (the chip border was green, so the spot was valid).
- To check: start a Custom map, pick the Town Center, the chip says FREE; marauder / strider eggs show an icon in the creative tab.

## v834 - Portrait framing, RoN command icons, bigger Boomhand Gunner (from owner's screenshots)

- Portrait frame: Bonecrack Crawler and Baby Hoglin showed only a sliver at the bottom of the portrait (their hitbox eye height is much higher than the visible model). Added visible-eye heights (and a bit of zoom for Baby Hoglin) in `UnitPortrait`. These numbers are estimates made without seeing the result: please send a new screenshot to fine-tune.
- Command icons copied from RoN (GPL-3.0, see `CREDITS.md`): Stop (barrier), Repair (shovel), Detonate (creeper_explode). The button frames were already RoN's `icon_frame`.
- Boomhand Gunner: model scale 1.0 -> 1.7, hitbox 0.7x1.9 -> 1.0x2.6.
- Slime / Magma Cube: the size math is the same as RoN's (size 2 = hitbox 1.04, model scaled by size, plus this mod's x1.2 in RTS view). Nothing changed here; need an example of how RoN looks to compare.
- To check: Crawler and Baby Hoglin portraits are framed on the body; Stop / Repair / Detonate buttons show RoN icons; Boomhand Gunner is clearly bigger.

## v835 - Units stuck inside a building pop out

- Cause seen in the owner's log: the 62 cheat-spawned units were standing on the ground where a Town Center was then placed, and the wide Gilded Tusker (hitbox 2.2 x 2.0) stayed inside the building blocks.
- Now every unit checks itself once per second: if its hitbox is inside solid blocks twice in a row (not riding, not flying), it moves to the nearest free ground within 12 blocks. Garrisoned units are removed from the world, so they are not affected.
- New GameTest `unitInsideBuildingPopsOut` (Gilded Tusker buried in a stone cube).
- To check: place a building over a few units (cheat `/aoe2 cheat spawnall` style); they end up next to it, not inside. Normal units walking next to buildings are not moved.

## v836 - Black block in the middle of buildings

- The building core block draws itself as a floor block of the template (v808). It is a full block, so the light inside it is 0 and it was drawn black (the dark square in the middle of the Barracks). The renderer now uses the brightest light of its 6 neighbours.
- Not changed yet: the Governor Center standing one block above the ground. Cause found: Reign of Nether places a building with its bottom layer IN the ground (origin = the block under the cursor, `BuildingUtils.getBuildingOriginPos`), this mod places it ON the ground (`BuildingItem.originFor` = one block above). The Governor Center's bottom layer is grass / dirt / stone floor, so it looks raised. Waiting for the owner's choice: sink only the Governor Center, or all buildings like RoN.
- To check: the centre of the Barracks (and other buildings) shows a normal floor block, not a black one, by day and by night.

## v837 - Governor Center sinks into the ground (like RoN), owner's choice: this building only

- `Building.sinks(b, variant)`: only the Villager Governor Center (`mill`, variant `human`). Its origin is the ground block under the cursor (RoN `BuildingUtils.getBuildingOriginPos`), so its bottom layer (grass / dirt / stone floor) replaces the ground instead of standing on it. The core sits in the floor, at ground level.
- Changed: `BuildingItem.originFor(level, clicked, building, variant)` (RTS placement, preview, building item, cheat), `BuildingPlacement.check` (a sinking building may replace the ground in its bottom layer), AI site search tries one block lower first for it.
- All other buildings are unchanged (still placed on top of the ground).
- New GameTest `governorCenterSinksIntoGround`.
- To check: build a Governor Center on flat grass: its floor is level with the ground, no raised dirt step; the preview box matches where it is built; the AI also builds it level.

## v838 - The Horde buildings like RoN Monsters, Baby Hoglin / Slime render from RoN

- Main building: RoN `mausoleum` template, name "Mausoleum" (frame 10x15x10). The old Hollow Hall template is stored unused in `tools/art_packs/custom/hollow_hall_horde.json`.
- Swamp Nest: RoN `spider_lair` template (frame 8x7x8), renamed "Slimeweb Lair" (one name for spiders and slimes). Old template stored in `tools/art_packs/custom/`.
- University of The Horde is named "Laboratory" everywhere (was "Ritual Circle").
- Stronghold added to The Horde (trains Bonecrack Crawler and Flittermass Swarm); needs a finished Laboratory (RoN asks for 3 of Laboratory / Spider Lair / Dungeon / Slime Pit). The removed "keep" tech requirement is gone.
- Brew Station (mill) removed from The Horde (no food in this mod, it did nothing).
- Bone Pit (blacksmith) gets 3 upgrades: Serrated Bones (+1 melee), Bone Plating (+1 infantry armor), Bone Arrowheads (+0.5 projectile, +2 range), 250 gold / 80 s each.
- Baby Hoglin: vanilla baby Hoglin layout (big head, half body) and slow legs like RoN; shadow 0.7. Slime / Magma Cube shadow = 0.25 x size like RoN. Their size math was already RoN's (size 2 at spawn, model x size, squish and roll), plus this mod's x1.2 in RTS view.
- To check: Horde start: the Mausoleum is the main building; the Slimeweb Lair, Laboratory and Stronghold names and pictures in the build menu; no Brew Station; the Bone Pit shows 3 research buttons; Baby Hoglin looks like a vanilla baby hoglin.

## v839 - Strider face, siege weapons climb 1-block steps

- Strider face icon: it cropped the 8x8 square at (8,8) of the 64x128 Strider texture, which is empty (the face vanished). It now uses the front of the Strider body (16x14 at 16,16).
- Siege / wide ground units (siege tag or wider than 1 block, not air, not ships) step up 1 block (`maxUpStep` 1.0 like a vanilla Ravager / horse). Vanilla MoveControl never makes a mob wider than about 1.5 blocks jump, so they pushed against 1-block ledges forever.
- New GameTest `siegeClimbsOneBlockStep` (Gilded Tusker drives up a 1-block ledge).
- To check: Strider face in its portrait / buttons; Battering Ram, Mangonel, Gilded Tusker, Lava Tank drive up 1-block steps.

## v840 - Core disguised as its neighbours, click a foundation to see progress (RoN)

- When a building is finished, its core block copies the most common block around it (4 sides first, then below) instead of the template's floor block nearest the centre.
- Click a foundation (any player's building under construction): the HUD shows its name, picture, "Under construction" and a progress bar in %. The foundation progress is sent with the building outlines and refreshed each time a layer is built.
- To check: finished buildings show no odd block in the middle; clicking a foundation shows the progress panel and it goes up while villagers build.

## v841 - HUD step 1 like RoN: frames, production queue, idle workers button

- New `client/RonHud`: RoN `renderFrameWithBg` (unit_frame_left/right/top/bottom, "_small" sides under 50 px, dark 0xA0000000 fill) and `renderIconFrameWithBg` + selected frame (icon_frame / icon_frame_selected), with RoN's own frame textures. `HudSkin.panel` (HUD panels) and `HudSkin.slot` (every icon slot / button) now use them instead of the vanilla hotbar pieces.
- Production queue like RoN: a framed box, top row = the item in progress (its icon greyed for the part not done, "NN% Name" beside it), bottom row = up to 7 waiting items, "+X" when more. Click an icon to cancel it as before. The old "Queue x/y" line and green bar are gone.
- Idle workers button like RoN: on the right edge at y 130 (22 px frame, worker face), hidden when nobody is idle, count drawn at its lower left. The "Go to alert" button stays just below it. The top-right row keeps Lobby / Diplomacy / Civ info.
- To check: all HUD frames and buttons have the RoN look; queue 3+ units in a building and look at the queue box; the idle button appears only with idle villagers.

## v842 - Global queue under the resources, RoN frames everywhere in the bottom panel, short building title

- The global production queue (top left) overlapped the resource panel; it now starts 6 px under it like RoN (`resourcePanelBottomY + 6`), moving down when the "need houses" line shows.
- Old brown AoE2-style boxes replaced by RoN frames: the training / research grid cells, the building picture box, the stat boxes and the unit portrait background.
- Building panel title is only the building name (no "- Train / Research").
- To check: queue something in two buildings: the queue box sits under the wood / gold / population rows; the grid buttons and boxes have the grey RoN frame; the title fits.

## v843 - Faction info: tech tree lists the faction's own buildings

- The Tech tree tab used a fixed AoE2 list (Town Center, Barracks, Stable, Siege Workshop, Market, Blacksmith, University), so the Nether showed only Central Portal and Stable, The Horde missed Crypt / Witch Hut / Slimeweb Lair / Stronghold, and the Villager showed a Market it cannot build.
- Now it lists every building the selected faction can build that trains or researches something, main building first, in building order, with that faction's building names.
- To check: open Civ info > Tech tree for each of the 4 factions; Nether shows its portals, Fortress, Bastion, etc.; no Market for anyone.

## v844 - Horde Stronghold in the build menu, no red cliff lines, faction descriptions

- The Horde Stronghold was hidden in the build menu (it was still treated as the old Keep tower upgrade that needed the removed "keep" tech). It now shows for The Horde (needs a Laboratory).
- The thin red cliff lines (v742 `CliffMarker`, drawn where the ground drops 4+ blocks, e.g. around flattened start areas) are turned off: RoN has no such marker and it looked like a bug at new game.
- Building descriptions: a faction can have its own text (`building.aoe2.desc.<id>.<faction>`), so factions no longer read each other's notes. The Horde got its own Mausoleum, Graveyard, Bone Pit, Blight Forge, Laboratory, Stronghold texts; the shared texts lost the "Horde: ..." parts.
- Removed leftover AoE2 words from descriptions: "advances the Age", "Age 1 / Age 2", "food / farms", "stone" for workers, the old "Archery Range, Castle, Dock" military tip.
- To check: The Horde build menu shows the Stronghold; hover buildings of each faction and read their descriptions; no red lines at new game.

## v845 - Governor Center research

- The Governor Center now has two Villager-only researches: Drill Training (250 wood, 250 gold, 80 s: Militia +12 health, +1 armor) and Extended Muster (200 wood, 200 gold, 60 s: Call to Arms reaches 40 blocks from the Town Center instead of 30). Icons: Netherite Sword and Goat Horn (not used by any other tech).
- Game test `governorCenterResearch`; `ronTechSets` also checks both are Villager only.
- To check: build a Governor Center, open it: both researches show; research Drill Training, Call to Arms: Militia have 42 health; Extended Muster: villagers 31 to 40 blocks away can now be called. The Town Center range circle still draws 30 (it does not know the research yet).

## v846 - Resource drop text like RoN

- When a villager drops resources the owner now sees "+N" with the resource icon at the drop-off, drawn by the client like RoN: it starts 2.5 blocks above the building, rises 1 block per second, stays 10 seconds and fades out (alpha like RoN). Bigger in RTS view (scale 0.075, normal 0.05). Only the owner sees it.
- Replaces the old server-side text entity (TextDisplay), which showed the word ("+10 Wood") on every drop for every nearby player. Network version is now 19, so client and server must both be v846.
- To check: send villagers to chop wood and mine gold: each drop shows "+N" and the wood / gold icon above the Town Center or camp, rising and fading; also in the first-person view.

## v847 - The Horde house: RoN Haunted House

- The Horde house is now the RoN Haunted House (`haunted_house`, converted with `tools/import_ron_horde.py`, 7 x 9 x 5, 139 blocks, one blue wool on top). The old Bone House template and its HUD icon are kept as custom art in `tools/art_packs/custom/` (`bone_house_horde.json`, `horde_bone_house_thumb.png`), not used.
- Renamed: build menu / info title "Haunted House", the +10 population tech "Haunted Housing". New HUD icon `horde_haunted_house.png`.
- To check: The Horde build menu: the house looks like a haunted house with the new icon; place one: it fits the footprint and gives population.

## v848 - Siege shots fly faster

- Thrown shots (Mounted Catapult, Corpse Wagon, Cannon) now use flatter arcs, so they reach the target sooner: catapults 58 / 48 deg -> 36 / 30 deg, cannons 14 / 22 deg -> 8 / 10 deg. Flight time is about 30-40% shorter (catapult at 28 blocks: 50 -> 37 ticks; cannon at 28 blocks: 30 -> 20 ticks). The range is unchanged; the aim still solves the speed for the exact landing spot.
- A target higher than the shooter (more than 1.5 blocks) makes the arc steeper, so the low arc does not fall short on hills.
- The direct-fire bolts (Gilded Tusker ballista, Scorpion) already fly at 3 blocks per tick and were not changed.
- To check: fire the catapult, cannon and Corpse Wagon at a building and at a unit: the shot should look flatter and faster and still land on the target, also uphill; if shots hit walls or trees in front of the target, say so and the angle can go back up a little.

## v849 - Logs hold 5x wood, ore blocks hold 3x gold

- A log now takes 20 harvests to chop down (was 4), so one log holds 160 wood instead of 32. An ore block takes 9 harvests (was 3): gold ore holds 162 gold instead of 54, iron / coal / copper ore 135 / 108 / 135, diamond / emerald 198.
- The amount per harvest and the harvest time are unchanged, so income per villager per second is the same; only how long a log or ore block lasts changed (the mod's gold and stone piles are not affected).
- To check: send villagers to a single log or ore block: it lasts about 5x / 3x longer before it disappears. Harvest counts live in memory and reset when the game is closed.

## v850 - Plague Cloud (The Horde, Corpse Wagon upgrade)

- New Horde-only research at the siege workshop: Plague Cloud (300 wood, 250 gold, 90 s, icon Dragon's Breath). After it, every Corpse Wagon shot also leaves a green poison cloud (radius 3, 8 seconds, shrinks slowly). Without the research the shot works as before (blast + 4 s poison on enemies hit).
- The cloud is a vanilla lingering cloud for the look, but it carries no effect itself (a vanilla cloud would poison everyone, your own army too). The mod applies Poison I for 3 s once a second only to enemies inside it: enemy players' units at war and hostile mobs. Own units, allies and neutral players are never touched; undead (most of the Horde, Wither Skeletons) are immune as in Minecraft, and poison never kills (stops at 1 health), as in Minecraft.
- Game test `plagueCloudPoisonsOnlyEnemies`; `ronTechSets` checks it is Horde only.
- To check: research Plague Cloud, fire a Corpse Wagon at enemy Villagers / Illagers: a green cloud stays; enemies walking through get poisoned; your own units standing in it do not.

## v851 - Zombie Brute armor icons

- Found by reading `run/logs/latest.log` on the player's machine (v841 run): 4 warnings "Missing textures in model aoe2:zombie_brute_helmet / chestplate / leggings / boots" (purple-black inventory icons). The four armor items had worn-armor textures only.
- Added the 8 item icons (`zombie_brute_<piece>.png` + `_overlay.png`), copied from the Knight armor icons; the base layer is dyed green-grey in game by the armor colour (0x4F6B3A). Synced into the weapons mod.
- To check: creative inventory (Zombie Brute armor) shows icons, and latest.log no longer has "Missing textures in model aoe2:" lines.

## v853 - Chainhook Brute stays

- v852 removed the Chainhook Brute by mistake: it is the same unit as the old Zombie Brute (id `zombie_brute`, drawn with the Chainhook Brute model since v792), so removing "the Zombie Brute" removed the new unit too. v852 is reverted.
- The 4 Zombie Brute armor icons found missing in `latest.log` (v851) are back (copied from the Knight armor icons, dyed green-grey in game), so the "Missing textures in model aoe2:zombie_brute_*" warnings are gone.
- To check: the Crypt trains the Chainhook Brute and the Phantom; the Brute armor pieces show icons in the creative inventory.

## v854 - Core block flicker

- Report: the core block flickers inside buildings. Likely cause (not seen in game): the disguised core is drawn by a block entity renderer, and vanilla skips those beyond 64 blocks of the camera; the RTS camera is 64 blocks away in ortho view (150 in perspective), exactly on that limit, so the core blinked in and out. `CoreBlockRenderer.getViewDistance()` is now 512.
- To check: zoom and pan the RTS camera over a building: the core cell should stay the same as the surrounding floor and not flicker. If it still flickers, say whether it happens only far away / only when moving, or all the time (then it is z-fighting with the neighbouring faces and a different fix is needed).

## v855 - Face icons for Gilded Tusker and Cannon

- Gilded Tusker (Nether) and Cannon (Human) now have a face icon rendered from their own models with `tools/render_bbicon.py`, like the Chainhook Brute / Stray Goat / Wizard: the Tusker shows its crossbow arms, strings and bolt seen from the front, the Cannon its barrel, cart and wheels (`textures/gui/head3d/gilded_tusker.png`, `bombard_cannon.png`). They replace the old Piglin face with a crossbow badge and the TNT item. The Cannon model is `tools/art_human/wagon_cannon/wagon_cannon.bbmodel` converted with `tools/gen_bbmodel_entity.py` (not kept in the mod, only used to render the face).
- Game test `head3dIcons` checks both files exist.
- To check: select a Gilded Tusker / Cannon: the portrait chip, the selection icon and the train button show the new faces.

## v856 - "+N" drop text uses the real item icon

- The floating "+N" at the villager drop point now draws the vanilla item (oak log for wood, raw gold for gold) like the top-left resource bar and like RoN, instead of the hand-drawn PNG icon.
- To check: drop wood/gold at a building: "+10" with the log / raw gold item next to it.

## v857 - HUD cleanup closer to RoN

- Removed the long key-hint line at the top (and the "aoe2 vNNN" build label on screen; the build is still in the log).
- Population row is one wide box like RoN (the third number box was a duplicate of the idle-villager button).
- Garrison line is short ("Garrison 0/15"), so it is not cut off; the U / click hint stays in the hover tooltip.
- Civ info screen: only the tech tree remains (the Bonuses text tab is gone); civ names no longer sit under their icons.

## v858 - Building HUD split into frames like RoN

- Selecting a building now shows two frames sitting on the bottom edge, like the unit panel: a 60x60 portrait frame (name above it, building icon, HP bar inside) and a separate production-queue frame (progress row, waiting row, garrison line). Armor / HP details moved to the portrait hover tooltip.
- Enemy buildings, walls and foundations use the same 60x60 portrait frame (foundations show the build % in the bar).
- To check: select a Town Center / Barracks / enemy house / a foundation: frames line up with the unit panel; queue slots, cancel-by-click, gate button and the garrison line (U / click) still work.

## v859 - Multi-selection like RoN

- Selecting several units: a frame with 2 rows of 22px icon frames (up to 8 per row, from the screen width like RoN), a small HP bar above each icon, the last cell turns into "+N" (hover: "xN name" for the hidden units). The "Selected: N" and total HP text are gone.
- With more than 12 units selected the per-unit green box and HP bar are no longer drawn in the world (still shown on hover or when damaged), so a big army is not a green blob.
- To check: Ctrl+A with a big army; click an icon = select only that unit, Shift+click = remove it.

## v860 - Multi-selection keeps the 3D portrait; abilities no longer overlap

- With several units selected the portrait + stats frames (and the carry frame for villagers) of the first unit are shown again, and the group frame sits right next to them, like RoN.
- The ability row moves above the bottom frames when it is longer than the free space on the left, so it does not cover the unit icons.

## v861 - Multi-selection matched to RoN's HudClientEvents more exactly

- Portrait/stats/carry/building frames now sit on the very bottom edge (RoN y = screenHeight - 60; they were 4 px higher).
- The group frame starts where RoN puts it: 9 px after the stats frame, or touching the carry frame for villagers.
- Group icons: every unit of the same type as the portrait gets the selected frame (RoN isSelected); clicking an icon of ANOTHER type switches the portrait to that type, clicking one of the same type selects only that unit, Shift+click removes it. HP bars are 4 px tall right above each icon like RoN; the "+N" text is 1 px lower.

## v862 - Detonate / Eject buttons no longer cover the Defend button

- The Creeper "Detonate" and the "Eject" buttons sit in the extra button row under the command grid; that row was only reserved for villagers / a Wagon Laager, so with a Creeper (or a mounted unit) selected they were drawn on top of the Defend slot. The row is now reserved for them too, and the command grid moves up one row.

## v863 - RoN command set (action row + ability grid + hotkeys)

- Removed from the RTS HUD: Disband, Aggressive / Defensive stance buttons, the extra button row (shovel / sword build menu, Farm, Detonate, Eject, Plant) and the build popup.
- Action row like RoN `HudClientEvents` / `ActionButtons`: at the bottom-left corner (x 0, screen bottom - 22), 22 px RoN buttons with the hotkey letter: Attack (A, soldiers), Build/Repair (B) and Gather (G, villagers), Garrison (N) or Ungarrison (N, loaded ram), Hold Position (H, not villagers), Stop (S), Call to Arms (V, villagers). Icons are RoN's (sword, shovel, axe / pickaxe / no_gather, barrier, chestplate) and vanilla ladder / trapdoor / bell.
- Ability rows above (screen bottom - 48, 6 per row, extra rows go up): villagers = their building buttons with RoN's hotkeys (Q W E R T Y U I O P L F C X H), then Farm, Militia, Back to Work; other units = their abilities (Q, W, E...), then Detonate (Creeper), Eject (mounts), Plant (Wagon Laager). Cooldowns grey the button from the top like RoN.
- Attack / Build-Repair / Garrison arm the next left click (cursor shows the icon; right click or Esc cancels; Shift keeps it armed). Attack on the ground = attack-move: units walk there but fight enemies on the way. Build/Repair: click a foundation or a damaged building; right-click the button = auto-repair on/off. Gather toggles the villagers between wood and gold.
- Stop drops the order (soldiers stand but still fight; villagers stop working). Hold Position stops and stays.
- Keys like RoN: camera = arrow keys + screen edge (WASD and Q/E no longer move / rotate; Alt+arrows and < > still rotate). Chat = Enter (T is an ability key), / = command. J = idle villagers, K = all military, D = return resources (also shown on the chest button). Hitbox toggle is now Ctrl+H, leaves Ctrl+L.
- Portrait frames start at x 143 like RoN (hudStartingXPos), leaving the left part for the buttons.
- Fixed: the Militia order shared its id with Mount (43), so right-clicking a Spider / Hoglin with riders selected ran the Militia call instead of mounting.
- Game test `attackMoveAndOrderIdsLikeRon`.

## v864 - Balance duels (real fights)
`BalanceDuelTests`: 16 optional duels, equal cost (800 gold+wood per side), abilities run for real. Each test logs one `BALANCE|...` line (winner, survivors, hp left) in the CI log; they are not required, so they never block the build. They only run in the manual workflow "Balance duels" (env AOE2_BALANCE=1): `gh workflow run balance.yml`, then read the "Kết quả trận" step.

## v865 - Crossbowman renamed to Pillager (RoN name)
Unit id, entity, items (pillager_crossbow, armor, summon card, spawn egg), textures, recipes and lang all use `pillager` now. Mounted Crossbowman (Provoker) keeps its id. Old saves with `aoe2:crossbowman` will not load that unit.

## v866 - Hand Cannoneer id renamed to Rocket Soldier
Unit id `rocket_soldier` (entity, items, armor, summon card, textures, recipes, lang). Old saves with `aoe2:hand_cannoneer` will not load that unit.

## v867 - scenarioCondsEntities isolated
The test used slot 7, which other tests (Lava Tank, Balance) also fill with units; leftover pop made `population >= 7` true. It now uses private slot 71.

## v868 - Summoner renamed to Evoker (RoN name)
Unit id `evoker` (entity, spawn egg, summon card, textures, lang, tests). Old saves with `aoe2:summoner` will not load that unit.

## v869 - (reverted in v873) retries
`attempts = 3` on the flaky tests had no effect in 1.20.1 (the test count did not change) and hid their failure message, so it was removed again in v873. The flaky tests are diagnosed from their real failure text instead.

## v870 - Balance pass 1
Duel results (800 res per side, v864) showed Boomhand Gunner and Rocket Soldier too strong for their price. Boomhand: 320 gold + 110 wood, 42 HP (was 280+90, 48). Rocket Soldier: 180 gold + 80 wood, 7.5 damage (was 160+70, 9.0). 12 more duels added to the manual workflow.

## v871 - Balance pass 2
Second duel run: Marauder, Piglin Brute and Hoglin Rider lost to the Knight, Boomhand still beat Swordman. Marauder 240+70 (was 300+100), Piglin Brute 46 HP / 4.3 dmg (was 40 / 3.8), Hoglin Rider 150+30, 42 HP, 3.9 dmg (was 170+40, 38, 3.6), Boomhand pellet damage 2.3 (was 2.7).

## v874 - Flaky tests with real messages
`cavalryBeatsPillager` log showed a 1v1 Knight vs Pillager is a coin flip (arrows kill the horse, rider dies with it; Knight lands 2 of the 3 hits it needs). Test is now 2 Knights vs 2 Pillagers. `lavaTankRules` failed once with no damage on the foe: the message now prints health, fire, armour, invulnerability, positions to find out why.

## v875 - Building blocks like RoN
`building/RonBuildingBlocks`: for Villager, The Horde and Nether, each building shows RoN's own `portraitBlock` as its big 3D portrait (HUD frame) and RoN's `icon` texture on its button (e.g. Villager Barracks = fletching table, Mausoleum = deepslate tiles, Central Portal = obsidian). Not changed: Illager, and buildings RoN does not have (Governor Center, Stable of the Villagers, War Workshop, Guard Tower, Bone Pit, Crypt, Nether House, Dark Tower, Nether Storehouse, walls and gates). Test `ronBuildingBlocks`.

## v877 - Illager building blocks (our picks)
RoN has no Illager buildings, so the Illager blocks are chosen by us: Great Tent red wool, Tent brown wool, Storage Pit barrel, Loot Market gold block, Market copper block, War Camp target block, Beast Pen hay block, Shaman Hut enchanting table, Siege Camp TNT, Forge Tent blast furnace, Outpost spruce planks, Fortified Outpost stripped spruce log, Great Outpost dark oak planks, Bridge spruce fence. Table now has 54 entries.

## v878 - Duplicate check + Mounted Catapult face
- Checked every faction for two buildings sharing one block. Old icons clashed with new RoN blocks in four places, now fixed with our own picks: Villager Guard Tower (chiseled stone bricks), Palisade Wall (birch fence), Stone Gate (iron bars); Nether Storehouse (chest, like every RoN stockpile), Dark Tower (blackstone). Test `ronBuildingBlocksUnique` guards it (lumber / mining camp and Central Portal / Nether Town Center are the same building, so they may share). Table: 59 entries.
- Mounted Catapult (`mangonel`) has a face icon rendered from its own model (`tools/gen_mangonel_face.py` + `tools/render_bbicon.py`, `textures/gui/head3d/mangonel.png`): the machine seen from the front between its two horses. `head3dIcons` checks the file.

## v879 — Menu xây của dân theo RoN
- `CommandScreen.RON_ORDER`: thứ tự nút xây theo `Factions.registerBuildings` của RoN cho từng phe (human/horde/nether), phím Q..P rồi L F C X H; phe khác dùng thứ tự cũ. Chỉ phía client, CI chỉ kiểm biên dịch.
- v880: bỏ nút xẻng (Build/Repair) khỏi hàng hành động; chọn dân là hiện luôn lưới xây (đã là ô khả năng). Phím B vẫn bắt đầu lệnh Build/Repair.
- v881: theo ảnh RoN: hàng hành động có lại xẻng (B) như RoN; lưới khả năng của dân chỉ còn nút công trình (bỏ Farm / Militia / Back to Work).
- v882: Governor Center (mill_human.json) thay bằng mẫu Polished (388 khối, 11x12x11), nhập nguyên bản qua import_ron36.convert, không sửa công trình. Nguồn: tools/art_packs/ron36_extra/.
- v883: chú thích của nút / thẻ HUD dưới nằm phía trên khung HUD đơn vị (ScrollTip.render có bottomLimit); dòng thông báo dài (Population limit reached) nâng cao hơn để không đè tên đơn vị. Chỉ client.
- v884: minimap RTS theo cơ chế RoN: cửa sổ bản đồ cỡ cố định (nhỏ 256 block, lớn 512 bằng phím [ ]), tâm chỉ dịch khi camera ra khỏi cửa sổ, Shift+chuột trái đặt lại tâm, phím khoá tâm (chưa gán, key.aoe2.minimap_lock). Trước đây luôn hiện cả bản đồ. Chỉ client.
- v885: âm thanh RoN: ally / enemy / chat khi đổi quan hệ ngoại giao (chỉ hai người trong cuộc nghe), sell_item khi giao dịch Market và tribute, chuông BELL khi Call to Arms, UI_BUTTON_CLICK (0.2) khi bấm nút RoN. Test ronSounds. Âm riêng của hero / đơn vị RoN không có trong mod nên không thêm.

## v886 — Ghost đặt công trình theo RoN, gỡ nhạc nền match_start
- `BuildPreview`: khi tìm chỗ đặt, vẽ chính các khối của công trình (mẫu đọc từ jar qua `BuildingTemplate.getClient`) nhuộm xanh / đỏ theo đặt được hay không, rồi khung phẳng + tấm mờ dưới chân (RoN `drawBuilding`); bỏ khối khung cao 15 ô, đường dọc xuống đáy và lưới ô. Ô vàng = mặt trước vẫn còn.
- Khung Governor Center (human) thu về 11x13x11 đúng mô hình Polished, kiểm tra vị trí khớp với hình thấy được.
- Gỡ nhạc nền cũ: xoá `client/MatchMusic`, âm `match_start` (sự kiện, sounds.json, phụ đề, file ogg 4.7 MB). `MusicGuard` vẫn chặn nhạc vanilla trong thế giới RTS.
- Chỉ client, CI chỉ kiểm biên dịch + test cũ.

## v887 — Chỗ ở dân số theo RoN
- RoN: trần cứng 150 (mod đã đúng 150); Town Centre, Villager House, Haunted House đều +10; Civilian/Pocket Portal +15, Central Portal +10, Basic Portal 0.
- Mod: Town Center 12→10, House 8→10, Basic Portal (nhà Nether) 4→10. Trần giữ 150. Số chỗ ở mỗi quân vẫn theo bảng Warcraft/mod (RoN: dân 1, Pillager/Vindicator/Evoker 3, Iron Golem 4, Ravager 7).

## v888 — Công tắc cheat cho bản beta
- `Aoe2Mod.DEV_CHEATS` (hiện `true`). Đặt `false` khi ra beta / release: `/aoe2 cheat ...` không còn dùng được, kể cả với op. Các lệnh `unstick`, `surrender`, `pop` thường vẫn giữ.

## v889 — Castle luôn hiện trong menu xây (Villager / Illager)
- Trước đây Castle (KEEP) bị ẩn cho tới khi nghiên cứu xong tech "Castle / Stronghold" ở University. Nay luôn hiện như RoN, mờ có dấu x và dòng đỏ "cần tech" cho tới khi nghiên cứu. Vẫn cần University đã xây xong. The Horde (Stronghold) không đổi.

## v890 — Castle của Villager theo điều kiện RoN
- Castle (human) cần đã xây xong Witch Hut + Blacksmith + University (University thay Arcane Tower của RoN) và không còn cần tech "Castle / Stronghold". Menu hiện mờ + dòng đỏ cho từng công trình còn thiếu; server (BuildingItem) và AI cũng kiểm tra cùng luật (`Techs.extraBuildings`). Illager và The Horde không đổi.

## v891 — Villager Castle thật sự xây được (Great Outpost của Illager đã gỡ ở v892)
- Nguyên nhân thật: danh sách thiếu (`lacks`) của human và nomad trong `Civ.java` có `keep`, nên `civ.has("keep")` sai, menu ẩn nút và server từ chối đặt (v889 / v890 chỉ sửa điều kiện tech không còn tồn tại). Đã bỏ `keep` khỏi hai danh sách. Test `singleTowerPerCiv` cập nhật: human / nomad / horde đều có `keep`, Nether không.
- Điều kiện xây Castle / Great Outpost: University + Barracks + Blacksmith đã xây xong (RoN: Witch Hut + Blacksmith + Arcane Tower, nhưng Witch Hut chỉ có ở Horde). Menu mờ + dòng đỏ cho mỗi công trình còn thiếu; server (`BuildingItem`) và AI kiểm tra cùng luật (`Techs.extraBuildings`).
- Great Outpost huấn luyện Ravager Ram (`battering_ram`, như Castle của RoN huấn luyện Ravager); `TrainRecipe.civBlocked` chỉ cho nomad dùng ở Keep. AI tôn trọng luật này.
- Thêm thứ tự menu kiểu RoN cho Illager (nomad).
- Lưu ý: `Civ.java` bị sửa tay (bản sinh từ `gen_civs.py` đã lệch với file hiện tại; không chạy lại `gen_civs.py`).

## v892 — Gỡ Great Outpost của Illager
- Theo yêu cầu: Illager không có công trình Keep nữa (`keep` quay lại danh sách thiếu của nomad); gỡ luôn việc Great Outpost huấn luyện Ravager Ram và điều kiện xây riêng cho nó. Villager Castle (+ điều kiện University + Barracks + Blacksmith) và The Horde Stronghold giữ nguyên. Mẫu `keep_nomad.json` và chuỗi tên vẫn nằm trong repo nhưng không dùng tới.

## v893 — Vòng vùng tối (night circles) của The Horde trên minimap, như RoN
- RoN: `MinimapClientEvents.updateNightCircles` vẽ đường tròn đen dày 2 pixel quanh mỗi nguồn đêm (Mausoleum / Stronghold), 3 chế độ ALL / NO_OVERLAPS (mặc định) / OFF đổi bằng nút trên bản đồ lớn.
- Mod: `Minimap.drawNightCircles` vẽ thẳng vào texture bản đồ từ `LocalNight.zones()` (Town Center và Stronghold của The Horde, của mọi phe vì server gửi cho cả làng). Đổi chế độ bằng phím `\` (Controls: "Minimap night circles mode"), có thông báo trên thanh hành động. Chưa có nút bấm trên màn hình.
- Chưa kiểm tra trong game (CI chỉ kiểm biên dịch).

## v894 — Minimap RTS to bằng RoN
- Camera RTS: cạnh minimap 120 px GUI (nhỏ) / 240 px (lớn, phím `]`/`[` hoặc Shift+click... xem v884), giống `mapGuiRadius` 60 / 120 của RoN; giới hạn 45% chiều cao màn hình. Trước đây tối đa 92 px. Minimap ngoài chế độ RTS giữ 92 px.

## v895 — Công nghệ lẫn giữa các phe
- Kiểm tra bằng cách biên dịch `Civ.java` rồi hỏi `civ.has(id)` cho 65 công nghệ. Lỗi thật duy nhất: Serrated Bones, Bone Plating, Bone Arrowheads (Bone Pit của The Horde) lọt sang Human và Nomad (nên ở Blacksmith Villager có hai bộ nâng cấp công / giáp). Đã thêm vào danh sách thiếu của Human, Nomad (và `HORDE_ONLY` trong `aoe2_civs.py`); test `hordeFactionIsConsistent` kiểm tra thêm ba id này.
- Gunpowder của Villager vẫn có (`has` = true) nhưng bị ẩn cho tới khi nghiên cứu Blades (chuỗi tiên quyết). Nay Gunpowder (và Multishot của Illager) hiện mờ kèm dòng đỏ "cần Blades" / "cần Quick Charge" như Bombard Tower, thay vì biến mất.

## v896 — Mỗi phe một bộ công nghệ riêng, không dùng chung
- Trước: Sharpened Axes / Deep Picks dùng chung Human + Nomad. Nay Human giữ hai tech đó, Nomad có Tribal Axes / Tribal Picks (+25% gỗ / vàng cho Slave, cùng hiệu ứng trong `EconBonuses`, 250 gỗ + 125 vàng và 250 gỗ + 200 vàng như bản Human). Mô tả Sharpened Axes, Vigor, Zeal chỉ nói đúng quân của phe sở hữu (Vigor / Zeal chỉ nhắc Wizard của Villager).
- Test mới `techsBelongToOneFaction`: mỗi tech trong `Techs.ALL` chỉ có ở tối đa một civ.
- Nomad vẫn không có nâng cấp cho Windcaller / Ram / Mangonel (Illager chỉ có Fire Pots, Quick Charge, Maiming, Multishot...). Muốn thêm thì cần thiết kế riêng.

## v897 — Vigor và Zeal trả về cho Illager
- Trong RoN, Vigor / Zeal là enchant của Evoker; mod: tag `mage` có cả Evoker và Windcaller (Illager). v896 gán nhầm sang Villager (Wizard) nên nay chuyển lại: chỉ Nomad có, mô tả "Evokers and Windcallers". Villager mất hai tech này (Wizard chưa có nâng cấp riêng). Test `ronTechSets` cập nhật.

## v898 — Nâng cấp bù cho Illager và Wizard (Villager)
- Kiểm tra khả thi (đọc code): mỗi hiệu ứng đều dùng cơ chế có sẵn, nên không thêm hệ thống mới. Siege +sát thương: `SmithBonuses` nhóm SIEGE (như Siege Ordnance); +máu: `MilTech` (như Reinforced Frame); giáp cung thủ: nhóm ARCHER_ARMOR đã có; tốc độ: `MilTech.speed` (như Yam Network); hồi chiêu / sát thương Wizard: cùng chỗ Vigor / Zeal kiểm tra.
- Illager (Nomad): Heavy Stones (Siege Workshop, 400 gỗ + 400 vàng, 110 s, Mangonel +2 sát thương), Iron Bindings (375 + 250, 90 s, Ram / Mangonel +25% máu). (Raider's Hide và Fleet Hooves bỏ ở v899.)
- Villager: Arcane Focus (University, 250 + 300, 90 s, Wizard hồi chiêu -25%), Arcane Surge (250 + 300, 90 s, Wizard +25% sát thương), bản Villager của Vigor / Zeal.
- Cân bằng: giá đối chiếu tech Human cùng loại (Siege Ordnance 500/500, Reinforced Frame 375/250, Plating 250, Vigor / Zeal 250/300); Heavy Stones +2 (+21% trên Mangonel 9,7) thay vì +3 vì chỉ một quân hưởng. Số công nghệ (đếm bằng cách biên dịch Civ.java), sau v899: Villager 18, Illager 19, Horde 17, Nether 17. Chưa chơi thử để kiểm chứng.
- Test mới `illagerAndWizardTechs` (đúng phe, hiệu ứng thật); `techsBelongToOneFaction` vẫn bảo đảm không dùng chung.

## v899 — Bỏ Fleet Hooves và Raider's Hide, icon công nghệ không trùng trong cùng phe
- Gỡ hai tech (kèm hiệu ứng, icon, chuỗi lang, test).
- Icon các tech mới: Heavy Stones = Flint, Iron Bindings = Chain, Arcane Focus = Glowstone Dust, Arcane Surge = Amethyst Shard, Tribal Axes = Wooden Axe. Đã quét toàn bộ 69 tech: không còn icon trùng trong cùng một phe. Đổi icon cho các tech từng trùng: Vigor Sugar -> Honey Bottle (trùng Swift Legs), Breaching Iron Sword -> Diamond Sword (trùng Blades), Bone Housing Bone Block -> Bone Meal (trùng Bone Plating).
- Còn trùng khác phe (không đổi): Iron Axe (Sharpened Axes / Cleaving Flails / Maiming), Chest (Resource Capacity / Portal Capacity), Shield (Reinforced Frame / Brute Shields), Fire Charge (Soul Fireballs / Fire Pots), Bone (Fire Resistance / Serrated Bones), Arrow (Multishot / Bone Arrowheads), Netherite Sword (Breaching đã đổi, Drill Training giữ).

## v900 — Musketeer dùng súng của Musket Mod, Gunpowder thành nâng cấp riêng
- Chân dung Musketeer (`ashigaru`, Villager) vẫn là mặt Villager nhưng huy hiệu nhỏ góc dưới nay là súng `ashigaru_musket` (mô hình Musket Mod của ewewukek) thay cho cái nỏ cũ (`VanillaIcons.drawFace`, so sánh với `FACE_HUMAN.get("ashigaru")`).
- Gunpowder không còn đòi Blades (`requires = null`), nên luôn hiện ở Blacksmith; mô tả chỉ nói đúng quân hưởng (Musketeer, Rocket Soldier, Boomhand Gunner: tag `cannoneer`). Bỏ khỏi `SEPARATE_SLOT`. Chưa kiểm trong game.

## v901 — Tạo thế giới và xem trước map trong phòng chờ theo RoN
- Thế giới loại **Default** (Create New World, không phải Custom map) sinh như RoN: preset `minecraft:normal` dùng noise `aoe2:custom_overworld` (chép từ RoN: chiều cao sinh 160, độ sâu và `sloped_cheese` riêng, không hang), danh sách quần xã chỉ có đất liền (sa mạc, rừng, đồng bằng, savanna, taiga, núi thấp...; gần như không biển, không rừng rậm/đầm lầy/tuyết). Mỏ vàng / đá / bụi quả của mod vẫn sinh như cũ. Bỏ qua phần RoN thêm quặng than / sắt / đồng... trên mặt đất (mod chỉ dùng vàng + gỗ).
- Thế giới Default mới này có phòng chờ như Custom map (`MatchControl.ronDefaultWorld`). Thế giới cũ tạo trước v901 không đổi.
- Phòng chờ Custom map / Default: ô bản đồ hiện địa hình thật như RoN (`MatchStartScreen.renderMap` → minimap 480 block), dựng lại mỗi giây từ chunk đã tải; tâm = giữa các điểm xuất phát (map RoN) hoặc vị trí người chơi lúc mở. Điểm xuất phát vẽ ô số, bấm để ngồi. Chưa có chunk thì hiện "Loading map...".
- Test mới `ronDefaultWorldgen`. Chưa kiểm trong game: tạo thế giới Default mới, xem địa hình, mở phòng chờ xem ảnh bản đồ.

## v902 — Chơi nhiều người theo RoN
- RoN chơi nhiều người bằng server Minecraft thường (LAN hoặc server riêng), mọi thứ do server quyết định; mod mình đã có sẵn phần đó (phòng chờ, nút LAN, khán giả vào muộn, vào lại tiếp tục ván, thoát lâu thì đầu hàng). Bổ sung những chỗ RoN có mà mình thiếu:
  - Mixin `ServerGamePacketListenerImplMixin` (y RoN): bỏ kiểm tra "moved too quickly" cho người chơi khách, khỏi bị kéo ngược khi bay nhanh / bị dời theo camera RTS. Gamerule `disableElytraMovementCheck` bật khi server mở.
  - Chủ LAN luôn là chủ phòng (`isSingleplayerOwner`, như RoN `isOpOrHost`).
  - Tin nhắn: chủ phòng / op thấy danh sách lệnh của mình khi vào phòng chờ; người trong ván vào lại thấy "Welcome back".
- Lưu ý: các Mixin của mod (cả cái mới) dùng tên Mojang (`remap = false`), chạy trong `runClient`; bản jar phát hành cần thêm MixinGradle để có refmap. Chưa kiểm trong game: mở LAN, cho máy thứ hai vào, bay nhanh bằng creative, thoát rồi vào lại giữa ván.

## v903 — MixinGradle (refmap cho bản jar phát hành)
- `build.gradle`: plugin `org.spongepowered.mixin` 0.7.+, annotation processor `mixin:0.8.5:processor`, khối `mixin { add sourceSets.main, 'aoe2.refmap.json'; config 'aoe2.mixins.json' }` (thay cho tham số `-mixin.config` tự thêm ở runClient). `aoe2.mixins.json` có `"refmap"`. Các Mixin bỏ `remap = false` và tên SRG viết tay; tên được dịch tự động sang SRG trong jar.
- Nay Mixin cũng nạp trong `runServer` / `runGameTestServer` (trước chỉ runClient). Test mới `serverMixinsApplied`; CI kiểm `aoe2.refmap.json` trong jar có đủ 8 Mixin.
- Chưa kiểm bằng jar trong Minecraft thật: bỏ jar ở nhánh `jars` vào mods/ của bản Forge 1.20.1 thường, xem camera RTS, ẩn lá, hạt ở xa, LAN không bị kéo ngược.

## v904 — Woodland Mansion (lâu đài Illager) và War Bear
- Illager có lại công trình loại Keep: **Woodland Mansion**, mẫu `Woodland_Mansion_Mini_11x13x11.schem` nhập nguyên bản (khung 11x14x11, mặt tiền +Z, ô lõi (5,0,5)). Điều kiện như Castle của Villager: University + Barracks + Blacksmith. Ảnh thu nhỏ cắt từ hình xem trước.
- Lính đầu tiên: **War Bear** (mô hình "Bramblehide Bear" của @yair, CC BY), tối đa 5 con, 300 vàng + 120 gỗ, 5 dân, 50 s, 220 máu, giáp nặng 2, tốc độ 0.30. Cú vả: 14 sát thương lên mục tiêu, kẻ địch trong 2.5 block quanh mục tiêu (tối đa 6) ăn 75%, tất cả bị hất lùi và **choáng 1.5 s** (không đi, không đánh, không bắn được). Hoạt ảnh: paw_swipe khi đánh, gallop khi chạy nhanh, walk, hit, death, stand_roar khi có mục tiêu, idle.
- Test mới `warBearRules`, `warBearSwipeStuns`. Chưa kiểm trong game: xây Woodland Mansion bằng Illager, huấn luyện 5 gấu (con thứ 6 bị chặn), đánh vào đám lính địch xem choáng và hoạt ảnh.

## v905 — Governor Center và Outpost mới
- Governor Center (Villager) thay bằng `Governor_Center_RTS_11x12x11.schem` (nhập nguyên bản, mặt tiền +X, khung vẫn 11x13x11, vẫn lún lớp đáy xuống đất như RoN). Mẫu Polished cũ giữ trong `tools/art_packs/ron36_extra/`.
- Outpost (tháp canh Illager, `watch_tower_nomad`) thay bằng `Pillager_Outpost_Open_5x12x5.schem` (cửa +Z, khung 7x13x7 -> 5x13x5).
- Ảnh nhỏ trên thanh xây dựng cắt lại từ hình xem trước. Chưa kiểm trong game: đặt cả hai, xem bóng đặt, xây xong, lính đứng trên sàn canh.

## v906 — Khối màu đội cho ba công trình mới
- Governor Center (Villager): một bụi hoa ở góc ban công mặt trước (10,4,3) thành len xanh. Woodland Mansion (Illager): ô giữa đỉnh mái (4,12,4) thành len xanh. Outpost (Illager): lá cờ trắng thành cờ xanh cùng hướng. Game tự đổi mọi khối `blue_*` sang màu người chơi (`PlayerColor.recolor`). Test mới `newBuildingsHaveTeamBlock`.
- Chưa kiểm trong game: đặt công trình bằng người chơi màu đỏ / vàng, xem khối đổi màu, bóng đặt vẫn xanh.

## v907 — Nordic Troops (Illager, Woodland Mansion)
- Lính mới của Woodland Mansion: **Nordic Troops** (skin từ model "Nordic Pillager" của chủ dự án, khung Illager). 200 vàng + 60 gỗ, 3 dân, 36 s, 40 máu, giáp vừa 2, tốc độ 0.28, **không giới hạn số lượng**. Cầm **khiên vanilla** + **Battleaxe** (Spartan Weaponry `iron_battleaxe`).
- Cơ chế: cứ 20 giây cầm **Javelin** (Spartan Weaponry `iron_javelin`) ném một cây (6 sát thương, thấy được địch cách 2.5-16 block), ném xong rút Battleaxe đánh tiếp tới khi lao sẵn sàng lại. Lúc mới ra lính, lao sẵn sàng ngay. Cooldown là 400 tick, `NordicJavelinGoal`.
- Test mới `nordicTroopsRules`, `nordicTroopsJavelinThenAxe`. Chưa kiểm trong game: huấn luyện ở Mansion, thấy lính cầm lao khi chưa có địch, ném lao khi địch vào tầm, đổi sang rìu, khiên vẽ đúng ở tay trái, icon trên bảng huấn luyện.
- Cảm hứng: **Hearth Troop** của Saxon (AoE2 DE The Viking Sagas): ném lao rồi đánh cận chiến, giáp xuyên cao. Nordic Troops chỉ nhận 65% sát thương từ đạn bắn (cùng hàm với Huskarl, `onHuskarlShot`). Chưa kiểm trong game: bắn cung vào Nordic Troops so với Swordman, thấy máu mất ít hơn.
- Tư thế ném lao như Drowned cầm trident (`ArmPose.THROW_SPEAR`): khi lao sẵn sàng và đang giao chiến, tay phải giơ thẳng lên; ném xong chuyển sang rìu (tay hạ xuống, vung rìu). Chỉ là code client, CI không kiểm được. Chưa kiểm trong game: tay giơ đúng, khiên bên trái không bị che, lao đúng hướng.
- Sửa sau thử game: (1) tay giơ lên mỗi khi lính cầm lao (không cần đang giao chiến) và có 10 tick lấy đà trước khi lao rời tay; (2) đạn của lính xuyên qua đồng đội theo kiểu RoN (`SKIP_ENTITY`, trừ khi nhắm thẳng vào họ), áp cho mọi loại đạn lính bắn chứ không riêng tên / lao; (3) lao ném từ trong / trên công trình của mình bay xuyên công trình đó như tên (RoN chỉ cho xuyên công trình đang đồn trú). Test mới `javelinsPassThroughOwnUnit`, `javelinsPassThroughAlliedUnit`, `javelinPassesOwnBuilding`, `nordicTroopsObeysMove`. Chưa kiểm trong game: lính cung / lao bắn xuyên đồng đội đứng chắn, xuyên tường công trình mình đứng trên, Nordic Troops vẫn nghe lệnh đi sau khi ném lao.
- Phần 4: đạn của lính (mọi loại, không riêng tên / lao) xuyên công trình mà người bắn đang đứng trong / trên (hộp công trình + 1 block quanh vị trí người bắn). Test `fireballPassesOwnBuilding`. Chưa kiểm trong game: lính đứng trên tường / trong tháp bắn cung, lao, bình ném, cầu lửa ra ngoài.

## v908 — Mount buttons (RoN) and removal of Spider Jockey / Hoglin Rider (NOT RUN IN GAME)
- Removed the two leftover standalone units `spider_jockey` and `hoglin_rider` (neither could be trained any more): UnitType, Balance, TrainRecipe tech gate, Civ lacks sets, icons, portraits, voices, the two rider render layers, spawn eggs, summon cards, recipe, lang keys. Riding is now only the RoN way: a real Skeleton / Stray / Headhunter entity sitting on a real Spider / Cave Spider / Hoglin.
- New ability buttons like RoN `MountSpider` / `MountHoglin` / `MountRavager`: `mount_spider` (Skeleton Archer, Stray; needs Spider Jockeys), `mount_hoglin` (Piglin Headhunter; needs Hoglin Cavalry), `mount_ravager` (Pillager, Evoker; no research, Ravager = Battering Ram / Capped Ram). One press: the unit finds the nearest free mount of its own player within 30 blocks (RoN MountGoal.SEARCH_RANGE), walks up and climbs on at 2 blocks. No mount in range: the action bar says so. Right-click mounting, Eject and the AI's auto-mount still work (the AI now shares `AoeUnitEntity.autoMount`, range 16, research required).
- Fungus Feed now boosts `hoglin` only (a Headhunter on a Hoglin rides the boosted Hoglin).
- New GameTest `mountButtonAutofind`: nearest own Spider is chosen over a farther own Spider and a closer enemy Spider; a Hoglin 60 blocks away is ignored; Headhunter then mounts after being moved within range; the two removed ids no longer exist as units.
- Not testable here: how the buttons look (icons Spider Eye / Saddle / Ravager egg), and the Ravager still is the Battering Ram (no separate RoN Ravager unit).

## v909 — Ravager like RoN (NOT RUN IN GAME)
- New unit `ravager` (RoN RavagerUnit: 250 HP, 7 damage, 0.6 attacks/s, 400 food + 50 wood + 150 ore, 60 s, 7 pop; scaled here to 110 HP, 4 damage, 350 gold + 60 wood, 5 pop, 60 s). Trained at the Illager Keep (Woodland Mansion), drawn with the vanilla Ravager model (same renderer as the rams). Human lacks it.
- Research `ravager_cavalry` (RoN RESEARCH_RAVAGER_CAVALRY, Castle) at the Keep: 200 wood + 400 gold, 140 s. It gates the Mount Ravager button and right-click mounting.
- The Battering Ram / Capped Ram are no longer mounts: Pillager and Evoker ride only the new Ravager (mountPair, seat height, tech).
- A Pillager riding a Ravager: +2 damage on a base of 6 (x1.333 on the table damage) and its arrows explode on impact (RoN EXPLOSIVE_ARROW_TAG): 3 damage in 2 blocks to enemy units and 4 to enemy buildings, once per arrow, never to friends (`RavagerEvents`). Pillagers on foot are unchanged (this mod lets every ranged unit shoot buildings, RoN only lets the mounted Pillager).
- Roar (20 s cooldown): enemy units within 5 blocks take 4 damage, Slowness II for 10 s and a hard knockback (reduced by knockback resistance); enemy buildings in range take 8.
- New GameTests: `ravagerRiderPerks` (data, Keep recipe, research, Pillager climbs on and sits at seat height, mounted vs foot arrow damage and explosive tag) and `ravagerRoarAndBlast` (Roar hits only enemies in range, cooldown, blast spares friends).
- Not in this version (planned for v910): Siege Mode (burrow, doubled range, minimum range, lobbed arcs, front-only arc) and Attack Ground. Not seen in game: the Ravager's size, the Roar particles and the Roar button icon (goat horn).

## v910 — Ravager Siege Mode (NOT RUN IN GAME)
- New `siege_mode` toggle button on the Ravager (RoN ToggleSiegeMode). It only works while a Pillager rides the Ravager (otherwise the action bar says so). 2 s burrow animation: the Ravager sinks 0.75 blocks (rider sinks with it), can no longer move, be pushed or knocked back, keeps the facing it had, and only fights targets in the 120 degree arc in front of it.
- The Pillager on a sieged Ravager: attack range x2 (RoN +100%), minimum range 6 blocks, shoots exploding arrows in a high lobbed arc (`ArrowLob`: launch angle 62 degrees, speed solved against the vanilla arrow physics) with a larger blast (3.5 blocks instead of 2), plus the mounted +2 damage.
- Pressing the button again, giving a move order, or losing the Pillager (dead / ejected) digs the Ravager out again (2 s). State survives saving.
- Tests: `ravagerSiegeMode` (needs a rider, burrow completes, no movement, the rider is sunk and counted as sieging, button mirrored, a move order digs out) and `siegeArrowLob` (a lobbed arrow lands within 3 blocks of a target 30 blocks away and peaks 10+ blocks above it).
- Not done: Attack Ground, lobbing at buildings (shots at buildings stay direct), the dig animation beyond the sink and the open mouth. Look and feel of the burrow and the sink depth were not seen in game.

## v911 — Damage calculation like RoN (NOT RUN IN GAME)
- Damage now follows RoN's `LivingEntityMixin.actuallyHurt`: `damage x (1 - armour%)`, where armour% is Minecraft's own armour formula (`CombatRules.getDamageAfterAbsorb(1, armour, toughness)`), and projectiles are also multiplied by `1 - ranged resist`. Magic hits (Atk.MAGIC) ignore armour. The Warcraft-3 table (damage type x armour class) and the 6% armour formula are gone.
- Armour classes are converted once into Minecraft armour points when a unit spawns (`Balance.armorPoints`: Light/Unarmored 0, Medium 2, Heavy 6, Fortified 10, plus 2 per old armour point). Heavy and Fortified units also get 15% / 30% ranged resist (`Balance.rangedResist`). HP, damage, cost and speed are unchanged. These conversion numbers are guesses and have not been balanced by play.
- Removed all counter bonuses (spear/pike/halberd/camel/lancer vs cavalry, charge bonuses, Chieftains, Japanese cavalry archer vs archers) and the bonus share logic. Kept: Cave Spider poison, Nordic Troops taking 65% from projectiles, the Witch's 60% magic resist, exact projectile damage.
- Not ported: RoN's crit chance (x3), worker damage multipliers and multishot damage splitting; no unit uses them here yet.
- Tests changed: `balanceFormula`, `balanceStatsOnUnits`, and the two damage-table duels now expect the new formula.

## v912 — Aureon II for the Rocket Soldier, RoN - ROCE name, cheats off (NOT RUN IN GAME)
- Rocket Soldier weapon: `rocket_soldier_cannon` now parents `aoe2:item/aureon_ii` (184 cubes, one 256x256 texture) in place of the old Rocket Luncher (model and 6 textures removed; weapons mod re-synced). `tools/import_bbmodel_item.py` now handles rotated cubes: the 90-degree part is baked into from/to and the face UVs, the 45-degree part becomes a Minecraft element rotation (152 face rotations, 32 rotated elements). The converter's UV-rotation direction and the muzzle direction in the hand are unchecked in game; if the muzzle points backwards or the small round ring pieces look scrambled, that is the place to look. The model is much taller than the old launcher (about 10 px against 6), the display scale was kept.
- Name: `mod_name` is now "RoN - ROCE" (shown in the mod list); the same text replaces "Rise of Cubic Empire" in the English and Vietnamese lang files, `pack.mcmeta` and the README title. The mod id (`aoe2`) and the jar name (`aoe2-*.jar`) stay as they were.
- `Aoe2Mod.DEV_CHEATS = false`: the `/aoe2 cheat` commands no longer work for anyone, including ops. Set it back to true in a dev build if you need them.

## v913 — Rocket Soldier moves to the War Workshop (NOT RUN IN GAME)
- The Rocket Soldier is now trained at the Human War Workshop (Siege Workshop list) instead of the Barracks, like the Warcraft 3 Mortar Team (suggested by a player). Cost, stats and age are unchanged; the faction filters are by unit id, so nobody else gains or loses the unit. The Barracks keeps Wolf, Swordsman, Musketeer and Field Medic for the Human.
- New test `rocketSoldierAtWorkshop` (in the Siege Workshop list, not in the Barracks list).

## v914 — Wolf to the Town Center, Grunt to the Military Portal, Horde Bat (NOT RUN IN GAME)
- Wolf: trained at the Town Center (Human Villager) instead of the Barracks. The Barracks keeps Swordsman, Musketeer, Field Medic.
- Nether: the Piglin Grunt (fighting unit) moves to the Military Portal; the Central Portal goes back to RoN's list: Laborer, Strider, Baby Hoglin (RoN's own Central Portal trains Grunt, Baby Hoglin and Strider; here the Laborer is the worker). The old "Grunt at the Central Portal" setup is left for a custom building later.
- Horde Bat (RoN BatUnit, trained at the Mausoleum = Horde Town Center): 10 HP, speed 0.28, 50 gold, 15 s, 1 pop, flying spy that does not fight. Vanilla Bat model (rebuilt in `client/BatUnitModel`, wing flap as vanilla), vanilla bat sounds, Horde only. Not ported: RoN's "slower in sunlight", and the RoN anchor/eating behaviour. The portrait, icon and badge fall back to the defaults (like the Phantom); unit damage is 0, so it should not hurt anything, but whether it still chases enemies on its own is not checked.
- Test `nethersoldiers` (Nether unit lists) updated; it now also checks the Wolf and Bat rules.

## v915 — Bat finished like RoN (NOT RUN IN GAME)
- The Bat is passive from its second tick and gets Slowness I (15 ticks, refreshed every 10) in daylight outside every night source, as RoN's `Unit.tick` does for `SunlightEffect.SLOWNESS_I` (day = RoN's (500, 12500], no open-sky check, `GloomZone.sunSlows`). RoN's anchor / eating fields on the Bat are sandbox-only features and are not ported.
- New test `batRules` (passive, slowed at noon).

## v916 — Cheaper units and unstick on terrain (NOT RUN IN GAME)
- Gold cost of every unit in `Balance` is now 65% of what it was, rounded to 5, minimum 25 (61 units; free units stay free; wood cost, housing, build time and stats unchanged). Examples: Swordsman 150 to 100 (test traindeductscost now expects 100), Pillager 100 to 65, Rocket Soldier 180 to 115, Ravager 350 to 230, Bat / Strider / Baby Hoglin 50 to 30. The Laborer / villager stays at 50. The factor is a guess for the RoN pace with only gold and wood; if units still feel dear or cheap, change one number.
- Terrain unstick (`AoeUnitEntity.tickStuck`): every 10 ticks, a unit that has an active path but moved less than 0.2 block jumps after 1.5 s and 3 s, recomputes the path after 4 s, and after 8 s is set down on the path node after the next one (only if the box fits there). Works for every command (move, attack-move, chase, gather), not just the Move order. Flyers, ships, passengers and burrowed Ravagers are skipped. This does not fix a path that does not exist, and a unit stuck behind a crowd may hop through it.
- New test `stuckUnitHops` (a frozen unit with a path is set down more than 1 block along it). Not seen in game: whether the hop looks ugly; the 8 s delay may need tuning.
- RoN comparison: RoN avoids terrain stalls with its own grid A* (step 1 up, drops up to 3), a path snapped to the nearest node, repath with backoff when the path ends short of the target, and step height 1.15. This mod already has the drop limit (UnitNavigation), step 1.15 and the repath (UnitMoveGoal); v916 adds the missing "no progress" recovery for every order.
- Start: 5 villagers instead of 3 (MapEvents.START_VILLAGERS).

## v917 — Workers get their own standing cell (NOT RUN IN GAME)
- Report: with an ore pile on top of some block only one villager mined, the others stood idle. Cause (guess, not reproduced): every worker walked to "next to the block" and the same single cell was crowded or unreachable, so the others timed out and skipped the block.
- RoN comparison: RoN picks a reachable STAND cell (solid floor, 2 free cells above, within 5 blocks of the block, `hasReachableStandSpot`), several workers may share one block, a block that cannot be reached is dropped after a timeout and an adjacent one is searched next.
- Now (`VillagerGatherGoal.standFor`): each worker walks to its own free standing cell within 4 blocks of the block (cells with a unit on them are avoided), refreshed every 5 s; gather reach is 5 blocks for every job (miners were 4); ore blocks (not deposit piles) must also have a stand cell, like logs.
- To check in game: 3-5 villagers on one ore block / small pile all work at once and spread around it; ore on a raised block still gets mined; nobody walks into the pile.

## v918 — Attack-building order, stuck in foundations, AI on ore (NOT RUN IN GAME)
- Attack Building for ordinary soldiers (reported: the order is ignored except by Siege): RoN walks the unit to the closest GROUND cell next to the building (`getClosestGroundPos`) and attacks when within 2 blocks of the building. This mod aimed at a point 1 block away from the hitbox, which was often inside a foundation / on a stair with no path, and the order was dropped after about 1 second (`fail > 6`). Now `UnitBuildingAttackGoal.standCell` picks a real standing cell (solid floor, 2 free blocks, no water) inside the attack reach of the hitbox, nearest to the unit, with a reachable path (checks the 5 closest); the old guess is the fallback.
- Soldiers stuck inside a building footprint (`AoeUnitEntity.evictFromBuilding`): if a non-villager unit stays inside a building's hitbox for 4 s it is set down on free ground just outside. Gates are skipped.
- AI no longer places a building over an ore block or a resource pile (`AiBrain.oreIn`, reason "ore" in the placement log).
- New test `soldierEvictedFromFoundation`. Not seen in game: whether an ordered group still piles onto one stand cell (each unit picks its own nearest cell, so they should spread).

## v919 — RoN-style grid pathfinder as a fallback (NOT RUN IN GAME)
- RoN review (what the mod already has / still lacks). Already here: GroupPace, chunk tickets for far units, `PathNavigationMixin` equivalents (`UnitNavigation`: no recompute on block change, wide-unit drop reach), MountGoal autofind, stand-cell gathering (v917), attack-building stand cells (v918), stuck recovery (v916). Still not here: RoN's full async chunk-cached RTS pathfinder (this release adds a smaller one, below), Attack Ground, formation drag-move and checkpoint markers, Call to Arms / Back to Work.
- New `entity/RtsPath` (derived from RoN GridAStar / GridNeighbors, GPL-3.0): synchronous A* over standing cells, 8 directions, +1 step up, drops up to 3, no corner cutting, wide bodies need a free 2x2, fire / cactus / magma / cobweb avoided, max radius 64 and a node budget; returns a normal vanilla Path (a partial path to the closest cell when the goal is unreachable).
- It is only the FALLBACK: used when the vanilla search gives no reaching path (Move order, villager moves, attack-building approach) and as the repath after 4 s of standing still (v916 stuck recovery). Normal paths are unchanged.
- New test `rtsPathAroundWall`. Not seen in game: cost on big maps (budget 6000 nodes per search, only on failures), and whether units now cross places the vanilla search refused.

## v920 — Minimap and lobby preview follow the camera direction (NOT RUN IN GAME)
- Report: dragging / clicking on the minimap moved the camera the opposite way. Cause (found by reading, not seen): the minimap was always north-up, but the RTS camera turns (default yaw 135, then Q/E or Alt-drag). At the default yaw "up" on screen is north-west and at other yaws it can be the opposite of north, so a point on the minimap lay in a different screen direction than the same point in the view.
- RoN comparison: RoN draws the square minimap content rotated -45 degrees to match its camera, scaled so the rotated texture covers the visible square, and the match-start map preview reuses that same minimap drawing.
- Now: the square minimap is rotated by (180 - camera yaw) degrees about its centre (so "up" on the minimap is always "up" on screen), scaled by |cos|+|sin| to fill the square, clipped to it. Units, buildings, alerts and the camera quad use the same transform (`sq`), and clicks / drags use its inverse (`screenToWorld`). The lobby map preview (generated and live) is rotated by 45 degrees (the default yaw 135) and shrunk to fit, start markers use the same transform, so slot positions match what the player sees in game.
- To check in game: at the default view and after rotating the camera, click or drag on the minimap: the view moves to exactly where you point and the white quad stays centred under the cursor; the lobby preview shows the start markers where they will appear on screen. Client drawing code only, no automated test.

## v921 — No suffocation for players (NOT RUN IN GAME)
- Report: the player suddenly died "suffocated in a wall". Guess (not reproduced): the player body (it follows the RTS camera) ended up inside a block, e.g. a building or terrain change landed on it. RoN makes every unit and player immune to the in-wall damage (`EntityMixin.isInvulnerableTo`); the mod already did that for units and villagers, now players too (`HazardEvents`).
- Not done: moving the player out of the block. If it happens again, tell me what was built or changed around the camera just before.

## v922 — 12 new buildings (RoCE 12 pack: Nomad 9, Villager War Workshop V5, Horde Crypt and Blight Forge) (NOT RUN IN GAME)
- Replaced the building art of: Illager (nomad) Great Tent (Town Center), Tent (House), Storage Pit (Lumber Camp and Mining Camp), Loot Market, War Camp V2 (Barracks), Beast Pen (Stable), Shaman Hut (University), Siege Camp (Siege Workshop), Forge Tent (Blacksmith); Villager War Workshop V5 (Siege Workshop); Horde Crypt and Blight Forge (Siege Workshop). Outposts and everything else are untouched.
- Converted with the existing `tools/import_ron36.convert` (Sponge v2 read, blue wool = team colour, core cell cleared at (W/2, 0, L/2)), written only for these slots (not the whole import, so earlier hand edits to other buildings are not overwritten). The pack has no foundation layer: y = 0 is the wall base, laid straight on the ground. Source .schem files replaced in `tools/art_packs/ron36/<Human|Nomad|Horde>/`, pack notes and CSVs in `tools/art_packs/roce12/`.
- New frames (`Building.VARIANT_FRAMES`): Nomad TC 11x12x11, House 7x7x7, Lumber/Mining 7x7x7, Market 9x9x9, Barracks 11x10x9, Stable 9x7x9, University 9x11x9, Siege 11x8x9, Blacksmith 9x9x9; Villager Siege 9x10x9; Horde Crypt 9x9x9, Blight Forge 8x9x7. The footprints change, so the buildings are smaller than before for the Illager TC / House / Camps and the Blight Forge is bigger; the Horde Blight Forge is no longer 7x5x7.
- Not seen in game: that the new blocks all exist in 1.20.1 (the pack says it was checked), the wooden hatch on the War Camp core, team-colour block position, door side (the pack faces South for Nomad and East for Villager / Horde; the mod turns buildings by the player's look, so the door may face another way).

## v923 — đại bác / siege nghe lệnh như RoN (NOT RUN IN GAME)
- Lỗi: `SiegeAttackGoal` giữ công trình đã nhắm (`building`) trong bộ nhớ; lệnh Move / Stop xoá `siegeTarget` nhưng công trình đã nhớ vẫn còn nên đại bác đứng bắn tiếp, không đi. RoN thì lệnh mới thay lệnh cũ ngay.
- Sửa: nhớ công trình đến từ lệnh người chơi (`ordered`); lệnh bị huỷ thì bỏ công trình + loạt tên lửa. Đang có lệnh MOVE thì không tự tìm công trình để bắn.
- Test mới `siegeObeysMoveOrder` (bombard_cannon bắn Town Center, ra lệnh Move, phải ngừng bắn và đi).

## v924 — Slave = Wild Pillager, dân bớt khựng / đi đường lạ khi khai thác (NOT RUN IN GAME)
- Model: Slave (Illager) dùng file Blockbench `Wild Pillager` (@octopuslab, CC BY). Dựng lại bằng `ArtModels.slaveRoot()` (đầu 8x10x8 + vành nón + mũi, thân + áo choàng, tay chân thẳng, texOffs lấy từ file; x đảo dấu, y = 24 - y), texture `slave_wild_pillager.png`. Vẫn là khung Humanoid nên cầm dụng cụ + tư thế chặt / đào / cuốc của `VillagerModel` dùng được như cũ. Không dùng clip animation của file (idle / walk / crossbow). Vành nón ở file có UV vượt 64 px (mặt nam / đáy) nên có thể lem nhẹ.
- Dân khai thác (đối chiếu `GatherResourcesGoal` của RoN):
  - RoN tìm khối gần NGƯỜI nhất (mắt dân, tầm tăng dần), còn mod tìm quanh Work Area rồi mới tới gần người, nên dân đứng xa khu làm việc đi vòng qua cây gần để tới cây giữa khu. Nay dân đứng xa khu (> 6 block) tìm trong 8 block quanh mình trước.
  - `moveToSmart` dựng lại đường MỖI tick khi đường đã hết mà dân chưa tới tầm (tới khi bỏ khối sau 2 giây): nay chờ 6 tick giữa hai lần dựng (tương tự `getMinDistToRecalculateSqr` của RoN).
- Chưa chắc nguyên nhân gốc của "khựng" ngoài hai điểm trên: cần log trong game nếu còn.

## v925 — Illager Great Tent V2 (NOT SEEN IN GAME)
- Thay `town_center_nomad` bằng Great Tent V2 (11x11x11, 397 khối, 4 cửa rộng 3 block, cờ quay Nam; khung vẫn 11x12x11 như v922 nên `VARIANT_FRAMES` không đổi). Chuyển bằng `import_ron36.convert(path, False)` (không có lớp đất đệm), thêm 1 khối blue_wool làm màu đội, ô lõi (5,0,5) để trống. File gốc: `tools/art_packs/ron36/Nomad/01_Great_Tent.schem`.
- Tác giả pack nói chưa chạy thử AI trong mod: cần xem AI Illager ra / vào cửa Town Center được không.

## v926 — Woodland Mansion Mini V2 (Illager Keep) (NOT SEEN IN GAME)
- Thay `keep_nomad` bằng Woodland Mansion Mini V2 (11x13x11, 819 khối, mặt chính +Z, 4 cửa rộng 3 block, thảm đỏ giữ nguyên, 1 khối blue_wool làm màu đội đặt trên sống mái (5,13,5) vì test cần đúng một khối màu đội, ô lõi (5,0,5) trống, nắp vân sam đóng ở (5,1,5), thang ở X=3 Z=3). Chuyển bằng `import_ron36.convert(path, False)` (không có nền đất); khung `VARIANT_FRAMES` keep nomad vẫn 11x14x11. Mẫu V1 giữ ở `tools/art_packs/illager_castle/`, V2 cạnh đó.
- Tác giả pack nói chưa chạy thử AI tìm đường / quy trình xây: cần xem dân xây được tầng trên và AI ra vào cửa.

## v927 — mô tả công trình theo phe, Loot Market đúng slot (NOT SEEN IN GAME)
- Lỗi: mô tả chung `building.aoe2.desc.mill` là chữ của Governor Center (Villager) nên Loot Market (Illager) và Brew Station (Horde) hiện sai. Nay `desc.mill` chung chỉ nói "nơi nộp thức ăn, ruộng xây cạnh", và Governor Center / Loot Market / Brew Station có khóa riêng `desc.mill.<phe>`.
- Kiểm toàn bộ: thêm mô tả theo phe (khóa `building.aoe2.desc.<slot>.<phe>`, ưu tiên hơn mô tả chung) cho Barracks, Stable, University, Siege Workshop, Keep của Villager và Illager, ghi đúng quân huấn luyện được theo `Civ` + `TrainRecipe` (vd. War Camp: Vindicator, Savager, Pillager; Beast Pen: Provoker, Camel Rider; Siege Camp: Ravager, Mounted Catapult, Airship; War Workshop: Cannon, Rocket Soldier, Gyrodyne; Castle: Boomhand Gunner; Woodland Mansion: War Bear, Nordic Troops, Ravager). Mô tả chung của Horde / Nether giữ nguyên (đã có khóa riêng).
- Nhầm slot ở v922: pack ghi "Loot Market" nhưng tên Loot Market trong game thuộc slot Mill của Illager (mill_nomad), còn mẫu v922 nằm ở slot Market (Illager không có Market). Nay mẫu Loot Market mới cũng chép vào `mill_nomad.json` (khung 9x9x9, trước đó 9x10x9 mẫu cũ).

## v928 — tier lính xếp lại theo giá (NOT SEEN IN GAME)
- Kiểm: mod đã bỏ Age từ v791 (`TrainRecipe.minAge` luôn 0), nên "tier" của lính chỉ còn hai nơi: số `age` trong `Balance` (chỉ là nhãn) và THỨ TỰ món trong bảng huấn luyện / phím tắt. Hai nơi này đang lệch (vd. Boomhand Gunner 320 vàng + gỗ ghi tier 1, Field Medic ghi tier 2, thứ tự Barracks Illager: Vindicator, Raider, Pillager).
- Nhãn tier theo tổng giá vàng + gỗ: <= 120 = 0 (tier 1), <= 200 = 1, <= 280 = 2, > 280 = 3. 27 lính đổi nhãn (vd. Boomhand Gunner 1 -> 3, War Bear / Ravager / Ravager Ram 2 -> 3, Field Medic 2 -> 0, Evoker / Windcaller / Wizard 0 -> 1, Husk / Stray / Phantom / Creeper 1 -> 0). Không ảnh hưởng chơi (Age đã bỏ), chỉ để bảng cân bằng nhất quán.
- Thứ tự món (tăng dần theo tier trong từng phe): Barracks Illager Raider, Vindicator, Pillager; Barracks Horde Zombie, Husk, Skeleton Archer, Stray, Zoglin, Stray Goat; Stable Llama, Cavalry (Villager), Provoker, Camel Rider (Illager); University Wizard, Windcaller, Evoker; Siege Workshop Villager Gyrodyne, Rocket Soldier, Cannon, Illager Mounted Catapult, Airship, Ravager, Horde Creeper, Corpse Wagon; Keep Illager Nordic Troops, Ravager, War Bear; Crypt Phantom, Chainhook Brute. Phím tắt trong bảng huấn luyện đổi theo thứ tự mới.

## v929 — tier lính theo Warcraft 3 (thay nhãn tier theo giá của v928) (NOT SEEN IN GAME)
- Nhãn `age` trong `Balance` nay là tier kiểu Warcraft 3 (0 = tier 1, 1 = tier 2, 2 = tier 3; chỉ là nhãn + thứ tự, Age vẫn đã bỏ): tier 1 = lính cơ bản ở Barracks và trinh sát (Footman / Rifleman, Grunt / Headhunter, Ghoul / Crypt Fiend); tier 2 = pháp sư, kỵ binh nhẹ, công thành nhẹ, đơn vị đặc biệt (Priest / Sorceress / Mortar, Shaman / Catapult / Wind Rider, Gargoyle / Necromancer / Meat Wagon); tier 3 = tinh nhuệ và công thành lớn (Knight / Gryphon / Siege Engine, Tauren / Kodo, Abomination).
- Villager: Swordman, Musketeer, Wolf, Militia = 1; Field Medic, Wizard, Llama, Rocket Soldier = 2; Cavalry, Gyrodyne, Cannon, Boomhand Gunner, Iron Golem = 3. Illager: Raider, Vindicator, Pillager = 1; Provoker, Evoker, Windcaller, Mounted Catapult, Airship, Nordic Troops = 2; Camel Rider, Ravager, War Bear, Ravager Ram = 3. Horde: Zombie, Drowned, Husk, Skeleton Archer, Slime, Spider = 1; Stray, Stray Goat, Zoglin, Phantom, Cave Spider, Witch, Creeper, Corpse Wagon, Bonecrack Crawler = 2; Chainhook Brute, Flittermass Swarm = 3. Nether: Grunt, Headhunter, Bat, Baby Hoglin, Strider = 1; Marksman, Brute, Hoglin, Blaze, Magma Cube, Wither Skeleton = 2; Marauder, Ghast, Gilded Tusker, Lava Tank = 3.
- Thứ tự món chỉ đổi ở Siege Workshop Villager: Rocket Soldier, Gyrodyne, Cannon (các bảng khác đã theo thứ tự tier từ v928). Không có khoá theo tier: ai xây được công trình thì luyện được món; nếu muốn như Warcraft 3 (tier 2 / 3 cần nâng Town Center) phải làm thêm hệ nâng cấp.

## v930 — nộp tài nguyên, lính tầm xa, preview lobby theo RoN (NOT SEEN IN GAME)
- Nộp tài nguyên (RoN `ReturnResourcesGoal.returnToClosestBuilding`): công trình nộp gần nhất nay đo tới MÉP công trình (nửa cạnh trừ đi) thay vì tới tâm, nên dân đứng sát rìa Town Center không chạy qua một kho nhỏ xa hơn. Phần nộp / quay lại điểm khai thác đã giống RoN từ trước.
- Lính tầm xa (RoN `UnitRangedAttackGoal`): tiến tới khi xa hơn (tầm - 1) hoặc không thấy mục tiêu, vào tầm thì đứng bắn; bỏ đi lùi khi bị áp sát và bỏ đi ngang. Dựng lại đường đi mỗi 5 tick thay vì mỗi tick. Lính ngắn (shotgun) vẫn áp sát ~5 block. Lính cận chiến đã dùng vòng đuổi theo như RoN.
- Preview lobby: chunk ngoài tầm tải của client trước đây để xám nên 2 vị trí xuất phát nằm trong vùng không thấy gì; nay chỗ chưa tải lấy màu từ bản đồ dựng sẵn (tối hơn 20%).
- Kiểm trong game: preview lobby thấy đủ bản đồ và mọi vị trí; cung thủ đứng bắn ở mép tầm, không chạy lùi; dân thả đồ ở công trình gần nhất theo mép.

## v931 — đối chiếu nốt goal RoN: GroupPace, đánh công trình (NOT SEEN IN GAME)
- GroupPace (RoN): "vị trí đội hình" nay là khoảng cách TB của lính cận chiến (không có cận chiến thì tính tất cả); lính bắn xa đi sau đó 4 block.
- Đánh công trình (RoN MeleeAttackBuildingGoal): dựng lại đường mà không gần thêm thì giãn nhịp gấp đôi (10 -> tối đa 100 tick), gần thêm thì về 10.
- Đã giống RoN từ trước, không đổi: nhịp đuổi cận chiến, mục tiêu chỉ định (lệnh đánh gỡ lệnh cũ, không tự bỏ), tầm đánh công trình.
- Chưa port: animation windup riêng của RoN (mod dùng nhịp đánh + hiệu ứng riêng).

## v932 — Attack Ground của RoN cho lính bắn xa (NOT SEEN IN GAME)
- Đối chiếu hiệu ứng công trình bị đánh / bị phá với RoN: mod đã có (rụng khối ngẫu nhiên v683, nổ khi mất khối + lửa dưới 75% máu v757, nổ rải khi sập v756, khói lửa khi hỏng, cảnh báo tấn công v815, hoàn tiền hàng đợi, lính đồn trú ra). Không đổi.
- Mới: RoN `RangedAttackGroundGoal` = nút Attack Ground (phím G, chỉ hiện khi chọn lính bắn xa không phải công thành): bấm rồi click mặt đất, lính tiến tới (tầm - 1) và bắn xuống điểm đó theo nhịp đánh cho tới khi có lệnh khác. Có địch thì đánh địch trước rồi quay lại bắn đất. Cung, nỏ, lao, rìu ném, súng; không áp dụng cho phép thuật, Evoker, Llama khạc, súng chùm, súng phun lửa.
- Kiểm trong game: chọn cung thủ, bấm G, click đất: đi tới tầm rồi bắn liên tục xuống đó; ra lệnh đi / đánh thì dừng.

## v933 — hiệu ứng nổ công trình bị đánh / sập hiện rõ hơn (NOT SEEN IN GAME)
- Báo lỗi: test hôm qua không thấy nổ khi công trình bị đánh hoặc phá. Không xác định được nguyên nhân chắc chắn (không chạy được game), nên không dựa vào gói nổ của game nữa: mỗi vụ nổ nay tự gửi hạt nổ + khói (+ lửa khi dưới 75% máu) và tiếng nổ.
- Mỗi đòn trúng có 30% nổ tại điểm trúng (RoN explodeChance 0.3, bán kính 2). Khi sập: thêm 10 vụ nổ rải ngẫu nhiên khắp công trình (trước đây các vụ nổ dồn về phía x nhỏ).
- Kiểm trong game: đánh một công trình bằng vài lính: thấy nổ tại chỗ trúng, nổ + lửa khi máu thấp, và sập có nhiều vụ nổ khắp công trình.

## v934 — Nordic javelin: mũi lao không còn chĩa ra sau khi giương (NOT SEEN IN GAME)
- Nguyên nhân (suy ra từ cách game đặt vật phẩm cầm tay, chưa nhìn thấy trong game): display của lao dùng tư thế kiếm (mũi chĩa về phía trước khi tay buông); tư thế THROW_SPEAR giơ tay thẳng lên nên "phía trước" thành "phía sau". Nay lao nằm dọc theo cánh tay: rotation thirdperson [0, ±90, ∓45], translation [0, 0, -8] để mũi hướng lên khi giơ tay.
- Kiểm trong game: Nordic Troops cầm lao giơ cao, mũi chĩa lên; nếu mũi chúc xuống hoặc tay nắm sai chỗ, chỉnh translation z trong `models/item/nordic_javelin.json`.

## v935 — Mounted Catapult đổi ID, bỏ Battering Ram (NOT SEEN IN GAME)
- ID nội bộ `mangonel` đổi thành `mounted_catapult` ở mọi nơi (UnitType, Balance, TrainRecipe, Civ, lang, spawn egg, summon card, công thức, icon / chân dung, test, tools). Tên hiển thị vẫn "Mounted Catapult". Lệnh `/summon aoe2:mangonel` và vật phẩm `aoe2:mangonel_*` cũ không còn.
- Battering Ram ("Ravager" giả) bỏ khỏi Siege Workshop Illager: Ravager đúng RoN (Roar, Siege Mode cần Pillager cưỡi) chỉ luyện ở Keep / Woodland Mansion. Loại đơn vị `battering_ram` vẫn còn trong code (test, spawn egg) nhưng không luyện được.
- Kiểm trong game: Siege Workshop Illager chỉ còn Mounted Catapult, Airship; Mounted Catapult có đủ model, icon, chân dung, mô tả.

## v936 — rà code RoN chống lỗi (NOT SEEN IN GAME)
- Rà các mixin và sự kiện của RoN liên quan độ ổn định. Mod ĐÃ có: không dựng lại đường khi khối đổi (UnitNavigation), huỷ sát thương kẹt tường, giữ chunk quanh lính xa (UnitTrackEvents), lính không bị xoá khi xa, bỏ giới hạn "moved too quickly", tên bắn trúng đồng minh bị bỏ qua, fangs không đánh đồng minh.
- Thêm từ RoN: (1) AbstractArrowMixin: mũi tên của lính cắm đất quá 10 giây thì xoá (vanilla 60 giây) để trận lớn không giật vì hàng trăm mũi tên; (2) sét chỉ gây nửa sát thương lên lính / dân của mod.
- Không áp dụng: PanicGoal cap (lính không hoảng loạn), fog of war, fire mixin, các mixin của đơn vị riêng RoN (Vex, Witch, Wolf, Hoglin...), đồng bộ unit ticket theo từng lính (mod dùng cách riêng).
- Kiểm trong game: trận lớn nhiều cung thủ: mũi tên cắm đất biến mất sau ~10 giây; sét đánh gần lính không giết cả cụm.

## v937 — lính tầm xa ở Barracks cần Blacksmith (kiểu Warcraft 3) (NOT SEEN IN GAME)
- Musketeer (Villager), Pillager (Illager), Skeleton Archer (Horde) chỉ luyện được khi đã có Blacksmith / Forge Tent / Bone Pit; chưa có thì ẩn khỏi bảng Barracks và server từ chối ("Ranged units need a Blacksmith first"). Lính cận chiến, Stray (đã cần nghiên cứu) và các công trình khác không đổi. Người chơi sáng tạo không bị chặn. AI bỏ qua các lính này cho tới khi có Blacksmith (AI vốn xây Blacksmith sớm).
- Kiểm trong game: mở Barracks mới xây: chỉ thấy lính cận chiến; xây Blacksmith xong thì lính tầm xa hiện ra; phá Blacksmith thì lính tầm xa ẩn lại (hàng đợi đã xếp vẫn chạy).
- Cân bằng cần xem: Horde mất Skeleton Archer rẻ đầu trận; nếu quá yếu có thể đổi Horde sang chỉ cần Bone Pit rẻ hơn hoặc bỏ khoá riêng Horde.

## v938 — thêm khoá theo công trình phụ (kiểu Warcraft 3) (NOT SEEN IN GAME)
- Thêm vào khoá Blacksmith của v937: Field Medic (Barracks Villager) cần University; Cavalry (Stable Villager), Camel Rider (Stable Illager), Bombard Cannon và Gyrodyne (Siege Workshop Villager), Zombie Brute (Crypt Horde) cần Keep (Castle / Woodland Mansion / Stronghold). Chưa có công trình thì món bị ẩn khỏi bảng và server từ chối kèm thông báo. Người chơi sáng tạo không bị chặn.
- AI: thêm bước xây Keep (Normal và Hard) để vẫn luyện được lính tier 3.
- Không khoá: Llama, Mounted Crossbowman, Rocket Soldier, Mounted Catapult, Airship, Creeper, Corpse Wagon, Phantom, đơn vị Nether (đã có hệ nghiên cứu riêng), và lính vốn luyện tại Keep.
- Kiểm trong game: Stable chưa có Keep chỉ thấy Llama, Mounted Crossbowman; Siege Workshop chưa có Keep thiếu Cannon và Gyrodyne; xây Keep thì hiện ra. Nếu Villager thấy khoá Cannon quá nặng (Keep tốn 400 vàng + 300 gỗ), nới sang University.

## v939 — Witch Hut V2, Bone Pit V2 lô cốt, Mounted Catapult "Rook", Corpse Wagon V2 (NOT SEEN IN GAME)
- Witch Hut V2 (The Horde, 10x10x9, 300 khối, 2 giường màu đội, cửa rộng 1 block hướng Đông) thay `witch_hut_horde`; Bone Pit V2 (6x4x7, 97 khối) thay `blacksmith_horde`, khung Horde `blacksmith` đổi 8x5x8 -> 6x5x7. Chuyển bằng `import_ron36.convert(path, False)` cho từng file (không chạy cả bộ); schem gốc chép vào `tools/art_packs/ron36/Horde/`.
- **Bone Pit là lô cốt** (chỉ Blacksmith của The Horde, nhận biết qua bộ kiến trúc "horde"): chứa đúng 1 Skeleton Archer (Pillager, dân làng, lính khác bị từ chối), bắn 1 mũi tên mỗi lượt (tầm 22, sát thương 6, +1 khi có Bone Arrowheads), chỉ bắn khi có lính bên trong, KHÔNG hồi máu, khi công trình sập lính ra ngoài nguyên máu (`releaseAll` chạy trước khi sập). Blacksmith của Villager và Forge Tent của Illager không đổi. Vẫn nghiên cứu Serrated Bones / Bone Plating / Bone Arrowheads như cũ.
  - Mã: `Garrison.bonePit / capacityOf / enterable / canEnterBe`, `BuildingDefense.stats(be)`, `OwnedBlockEntity.getBuildingVariant()`, `ModNetwork` (lệnh vào), `CommandScreen` (dòng đồn trú, phím U, vào bằng chuột), `RangeCircles` (vòng tầm 22).
  - Test mới: `bonePitRules`, `bonePitShootsAndDoesNotHeal`, `emptyBonePitHoldsFire`, `bonePitCollapseKeepsArcher` (cần 4 test này xanh).
- Corpse Wagon V2 (Ossuary): cùng nhóm và hoạt ảnh với Grave Hauler nên chỉ thay dữ liệu: `tools/art_horde/grave_hauler/Grave_Hauler.bbmodel` + `grave_hauler.png`, chạy `tools/gen_grave_hauler.py` (sinh lại `grave_hauler_quads.bin` và texture). Không đổi mã Java.
- Mounted Catapult "Rook" (Illager): model Blockbench mới, đi qua đường BbEntityModel (như War Bear): `tools/gen_rook.py` -> `models/entity/mounted_catapult_rook.json`. Bỏ ngựa mẫu và vệt bay của đá. Mới: `MountedCatapultModel` (clip idle / move / attack, attack chạy 1,8 s khi xe bắn), `MountedCatapultRenderer` (chọn 1 trong 9 texture theo màu đội, tím dùng bản hồng; ngựa kéo là Horse vanilla chỉ để vẽ). Model cũ `MountedCatapult.java` vẫn nằm trong repo nhưng không còn dùng cho đơn vị này.
- Kiểm trong game (chưa ai xem): (1) Witch Hut và Bone Pit mới dựng đúng, đúng chiều cửa, không đè lên nhau; (2) chọn Bone Pit, ra lệnh Skeleton Archer vào: chỉ 1 người vào được, bắn kẻ địch trong tầm, phá Bone Pit thì lính ra còn sống; (3) Corpse Wagon: bánh quay, gàu quật, đá biến mất lúc ném; (4) Mounted Catapult: ngựa đứng ĐÚNG phía trước xe, xoay cùng xe, chân ngựa chạy khi di chuyển, đá rời gàu lúc bắn, đúng màu đội, kích thước (SCALE 1.5 trong `MountedCatapultRenderer`) so với lính.

## v940 — Kiểm tra xe công thành (chưa chạy client)
- python tools/check_cart_render.py: hình học, hướng kéo, asset và animation. Khi xuất lại Rook dùng python tools/gen_rook.py.
- Illager: thử Mounted Catapult ở 4 hướng, đi chéo, quay qua ±180°, bật/tắt RTS khi di chuyển. Một ngựa nâu phía trước, hai càng ôm ngang hông, không xoay theo đầu khi đổi mục tiêu. Kiểm tra bánh, bụi, màu đội và chân dung.
- The Horde: Corpse Wagon cạnh lính và cửa nhà, dài gần 3 block ở tư thế nghỉ. Kiểm tra lúc xoay, bắn và khi bị loại. Không thay hitbox.

## v941 — Nether: tier và mở khoá theo công trình (theo RoN)
- Military Portal: Grunt, Headhunter, Brute luyện ngay (T1). Marksman và Marauder cần Bastion; Hoglin cần Hoglin Stable; Blaze cần Flame Spire; Magma Cube cần Basalt Springs; Ghast cần Fortress (+ tech Ghast Summoning); Wither Skeleton cần Wither Shrine (+ tech Wither Rites).
- Danh sách xếp theo tier; Wither Skeleton chuyển T2 -> T3. AI Nether xây thêm Bastion (mọi mức) và Basalt Springs (chỉ AI khó).
- Test mới: `netherNeedsBuildings` (tổng 217 test mod chính).

## v942 — Nether: công trình cần công trình (cơ chế `Techs.requiredBuilding` / `extraBuildings` có từ trước)
- Military Portal -> Bastion, Hoglin Stable; Bastion -> Wither Shrine, Basalt Springs; Hoglin Stable -> Flame Spire; Fortress cần Flame Spire và Bastion.
- Test mới: `netherBuildingChain` (tổng 218 test mod chính).

## v943 — Lobby: nút chọn phe + QoL phím RoN (client, CI chỉ kiểm biên dịch)
- Lobby: mỗi hàng người chơi/AI có MỘT nút chọn phe (icon + tên + mũi tên); bấm mở danh sách cuộn được (Random, 4 phe, Spectator cho người thật); bấm mục để chọn, Esc / bấm ra ngoài để đóng, lăn chuột để cuộn.
- Phím RoN mới: 0 = nhóm điều khiển thứ 10; Shift+số = thêm vào nhóm; Alt+số = chuyển hẳn sang nhóm; Tab / Shift+Tab = đổi loại đơn vị đang hiện chân dung; ~ = bỏ chọn; Shift+F4..F7 = lưu vị trí camera, F4..F7 = nhảy tới.
- Cần thử trong game: danh sách phe mở đúng vị trí (lật lên khi hết chỗ), tooltip không đè, bấm nút khi đã sẵn sàng bị khoá.

## v944 — Sandbox (chế độ thử)
- Lobby (chủ phòng): cài đặt "Sandbox (test mode)", mặc định TẮT. Khi bật trong ván: mỗi loại tài nguyên luôn được đẩy lên 5000 (mỗi giây), mở khoá mọi lính (bỏ điều kiện công trình và tech) và mọi công trình (bỏ điều kiện công trình trước, công nghệ tháp), lệnh `/aoe2 cheat ...` dùng được không cần quyền (resources, research all, spawn <đơn vị> [số], build, finish, pop, ...).
- Test mới: `sandboxSettingDefaultsOff` (tổng 219). Cần thử trong game: bật Sandbox ở lobby, vào ván, xem tài nguyên, nút lính khoá có hiện không, `/aoe2 cheat spawn piglin_brute 5`.

## v945 — Lobby Custom map: ảnh nền cho bản đồ xem trước (client, CI chỉ kiểm biên dịch)
- Lỗi: bản đồ xem trước chỉ vẽ chunk client đã tải (quanh chỗ người chơi), các điểm xuất phát xa bị đen.
- Sửa: server đọc file region của save ở luồng nền (`CustomMapPreview.renderWindow`), dựng ảnh 640x640 block (2 block/điểm ảnh) quanh các điểm xuất phát, gửi một lần cho mỗi người (`LobbyFill`); client vẽ ảnh đó (tối đi 20%) ở chỗ chưa tải chunk.
- Cần thử: mở lobby Custom map, ô 2 và 3 phải hiện địa hình thay vì đen; sau khi bay camera tới đó thì chuyển sang ảnh thật. Chunk chưa từng được lưu vào file region vẫn có thể đen.

## v946 — Stable V5 của Villager
- Thay `stable_human.json` bằng bản V5 (9x8x10, 279 block, cửa phía Đông, ô lõi (4,0,5) trống) và `tools/art_packs/ron36/Human/06_Stable.schem`.
- Cần thử trong game: hướng cửa, vị trí lõi, ngựa (Knight, Camel Rider) ra khỏi Stable không bị kẹt, không chồng lên công trình bên cạnh.

## v947 — Sandbox bước 2: thả quân và xây cho phe khác
- `/aoe2 cheat spawn <đơn vị> [số] [ô]`: thêm tham số ô (1..8) để thả quân cho phe của ô đó (người chơi hoặc AI), tại chỗ bạn đứng. Không có ô = thả cho chính bạn như cũ.
- `/aoe2 cheat build <công trình> [ô]`: xây tức thì cho ô khác tại chỗ bạn ngắm, đúng mẫu công trình và màu của phe đó.
- Cần thử trong game: bật Sandbox, thêm AI ở ô 2, `/aoe2 cheat spawn zombie 10 2` rồi xem quân ra đúng phe và màu, bị AI/bạn đánh nhau.

## v948 — Lobby Custom map: sửa ảnh nền quá tối
- Nguyên nhân (đọc thẳng save Battlebase của người dùng): toàn bộ chunk quanh các ô đều đã tạo đầy đủ trong file region, nhưng bản v945 đổ bóng theo độ cao tuyệt đối (mốc 64) nên map ở y = -60 bị nhân 0,6 và tối thêm 20%, gần như đen.
- Sửa: độ sáng theo độ cao tương đối trong cửa sổ ảnh (0,85–1,15), client chỉ tối 12%.

## v949 — Lính nghe một lệnh rồi đứng yên (RoN resetBehaviours)
- Nguyên nhân: lệnh đi chỉ xoá mục tiêu và đích; lệnh vào đồn trú (60 giây, mục tiêu ưu tiên 0), lên xe, cưỡi, ăn Slime, đặt thuốc nổ vẫn còn sống ngầm và chiếm quyền điều khiển.
- Sửa như RoN `Unit.resetBehaviours`: `AoeUnitEntity.resetBehaviours()` huỷ hết; mọi lệnh từ bảng lệnh (trừ đổi thế trận) gọi nó trước, `moveTo` cũng gọi.
- Test mới `moveCancelsGarrisonOrder` (220 test).

## v950 — Lệnh di chuyển đối chiếu RoN + bảng Sandbox
- Mọi lệnh có chủ đích (đồn trú, lên xe, cưỡi, ăn Slime, đi) đều gọi `resetBehaviours()` trước khi nhận việc mới (RoN `Unit.resetBehaviours`); lính dân làng huỷ thêm sửa chữa, hàng đợi xây, đi thủ công. Monk không tự chữa khi đang có lệnh đi.
- Test mới `newOrderCancelsOldOnes` (221 test).
- Sandbox: phím F10 (hoặc trong bảng lệnh) mở bảng chọn lính / công trình, chọn ô người chơi (S), số lượng (C), Tab đổi tab; bấm một dòng để gọi.
  Cần thử trong game: bật Sandbox ở phòng chờ, vào trận, F10.

## v951–v952 — Mounted Catapult + giao tranh theo RoN
- v951: test `mountedCatapultFires` (đạn đá thật sự bay ra khi có địch trong tầm): CI xanh, tức phía server bắn bình thường.
- v952: lệnh đánh công trình (forced) không bị đánh trả kéo đi (RoN AttackerUnit.tick); choáng thì mất hết lệnh (RoN STUN -> fullResetBehaviours); test `mountedCatapultDamagesBuilding`.

## v953 — kiểm tra mọi vũ khí công thành bắn được
- Test `everySiegeWeaponFires`: từng loại vũ khí công thành (trừ xe ram / xe vây / tàu / kỹ sư) phải làm mục tiêu mất máu trong 560 tick.
- Thêm chẩn đoán vào `nordicTroopsObeysMove` (hay rớt: lính không đi tiếp sau khi ném lao).

## v954 — `everySiegeWeaponFires` chạy riêng một lô (batch) để không làm nhiễu các test công thành khác.

## v955 — Siege: Attack on the ground + công trình quá gần
- Vũ khí công thành (trừ ram, fork cart, xe vây, kỹ sư) nhận lệnh "Attack on the ground" thì bắn xuống điểm đã bấm từ xa và đứng bắn tới khi có lệnh khác (trước đây chúng đi tới điểm đó). Test `siegeAttackGround`.
- Đang ở trong tầm tối thiểu mà không lùi ra được (bị chặn) thì bắn luôn sau ~4 giây thay vì đứng im.

## v956 — Nổ công trình khi bị công thành bắn trúng
- Đạn công thành trúng công trình địch thì luôn có vụ nổ lớn tại điểm trúng, mảnh vỡ bung ra đúng mặt bị trúng (trước đây mảnh vỡ ở giữa công trình, nổ chỉ 30%).
- Cần thử trong game: bắn Mounted Catapult / Corpse Wagon / đại bác vào công trình địch.

## v957 — mọi đơn vị đi bộ nghe ba lệnh đi liên tiếp
- Test `everyUnitObeysThreeMoves` (lô riêng): từng loại đơn vị nhận ba lệnh đi qua lại sàn thử và phải tới gần đích mỗi lần; liệt kê các loại đứng yên giữa chừng (báo lỗi Boomhand Gunner chỉ nhận một lệnh).

## v958 — chuột phải đơn vị sát công trình + chẩn đoán lệnh đi thứ hai
- Client: đơn vị địch đứng sát / sau công trình địch vẫn được nhắm bằng chuột phải và lệnh "tấn công" (trước đây tia bị khối công trình chặn nên lệnh trượt sang công trình).
- Test `everyUnitObeysThreeMoves` in thêm trạng thái (lệnh, đích, mục tiêu, nav) của từng đơn vị đứng yên: CI v957 cho thấy đơn vị tầm xa (cả Boomhand Gunner) không nghe lệnh đi thứ hai.

## v959
- `everyUnitObeysThreeMoves` đo tiến độ 50 tick sau mỗi lệnh (>= 2.5 block) thay vì chờ tới đích: lính AGGRESSIVE tới nơi sẽ đuổi địch lạc (CI v958 cho thấy đuổi một gyrodyne), không phải lỗi lệnh.

## v960
- `everyUnitObeysThreeMoves`: Boomhand Gunner và mọi lính tầm xa PASS ba lệnh đi liên tiếp; bỏ silverfish/creeper/spider/cave_spider/nordic_troops khỏi bài (nổ, leo tường, đã có test riêng).

## v961
- Bài đi ba lệnh: lính còn ở lệnh MOVE chỉ cần nhích >= 0.2 block (đông đúc / chậm), lính đã về IDLE phải tiến >= 1 block.

## v962
- Client: chọn đơn vị địch khi chuột phải / lệnh tấn công theo RoN (CursorClientEvents): tia chỉ cần cắt hộp chọn đơn vị, không bị khối công trình che, đơn vị ưu tiên hơn công trình.

## v963 — lệnh bị server bỏ qua khi lính ở xa người chơi
- Nguyên nhân gốc của "chỉ nghe một lệnh": ở chế độ RTS thân người chơi đứng xa bãi chiến (log: distPlayer 229-242 block) mà server bỏ qua mọi lệnh nhóm tới lính cách người chơi >= 200 block (lệnh đi, tấn công, khả năng...). Lính đi ra khỏi vòng 200 block là hết nghe lệnh, siege không nhận lệnh bắn nên không có đá bay.
- Sửa: giới hạn khoảng cách các gói lệnh nâng lên 1024 block (chủ sở hữu mới là điều kiện chính).

## v964
- Bài đi ba lệnh: lính còn ở lệnh MOVE chỉ bị coi là hỏng khi LÙI hơn 3 block (đông đúc không phải lỗi).

## v965
- Bài đi ba lệnh: lính đang đuổi địch (có mục tiêu) sau khi tới nơi không bị tính là hỏng.

## ron-core — The Horde và Nether (bước 1)
- The Horde: Altar of Darkness và Monster Market ra khỏi menu xây; bỏ Bogged, Poison Spider, Wraith, Warden khỏi công trình huấn luyện (kèm nghiên cứu Bogged, Poison Spiders ở Laboratory), theo danh sách của mod cũ.
- Nether: Infernal Portal (Piglin Merchant, Wildfire) và Piglin Market ra khỏi menu xây.
- Test mới `hordeAndNetherMenusAndUnitsFollowTheOldMod`. Chưa có đơn vị mới của Horde/Nether (Zombie Brute, Phantom, Gilded Tusker, Lava Tank...): bước sau. Chưa chơi thử trong game.

## ron-core — The Horde và Nether (bước 2: đơn vị mới và công trình)
- Horde, 6 đơn vị mới: Zombie Brute (Graveyard), Stray Goat (Graveyard), Cave Spider (Spider Lair), Bonecrack Crawler (Stronghold, tối đa 4), Flittermass Swarm (Stronghold, tối đa 2), Corpse Wagon (Blight Forge). Nether, 2 đơn vị: Gilded Tusker và Lava Tank (Portal Military). Chỉ số lấy từ bảng cân bằng mod cũ, giá chia lương thực / gỗ / vàng (`tools/gen_roce_horde_units.py`).
- Model Blockbench của mod cũ đã chuyển cho Stray Goat, Bonecrack Crawler, Flittermass Swarm, Gilded Tusker, Lava Tank. Corpse Wagon dùng tạm model xe của Mounted Catapult (không có ngựa). Zombie Brute và Cave Spider dùng model Zombie / Spider của Minecraft.
- Chưa làm: Phantom (đơn vị bay đánh cận chiến, cần thân bay mới), kỹ năng Scream của Bonecrack Crawler, Bat Swarm của Flittermass Swarm, tầm nón lửa đúng nghĩa của Lava Tank (hiện bắn đạn lửa tầm 6).
- Horde, 3 công trình mới (schematic của mod cũ): Brew Station (cần Mausoleum; chưa có nghiên cứu), Bone Pit (cần Graveyard; Serrated Bones, Bone Plating, Bone Arrowheads), Blight Forge (cần Graveyard; Corpse Wagon). Hiệu ứng ba công nghệ ở `RoceTech`.
- Test `hordeAndNetherNewUnitsAndBuildingsFromTheOldMod`. Chưa chơi thử trong game.

## ron-core — The Horde (bước 3)
- Thay mẫu hai công trình của The Horde bằng bản mới của người dùng (Horde_Forge_Brew.zip): Brew Station (5×7×9) và Blight Forge (8×9×7), `.nbt` cả `assets/` lẫn `data/`; ảnh xem trước `docs/Horde_Views.jpg`. Test kiểm kích thước.
- Lava Tank: bắn nón lửa tầm 6 (trúng mọi đơn vị địch phía trước, đốt 3 giây); công trình vẫn bị đạn lửa.
- Bonecrack Crawler: Scream (cắn trúng thì làm chậm địch trong 6 block, 20 giây một lần). Flittermass Swarm: Bat Swarm (cắn trúng thì làm héo địch trong 4 block, 30 giây một lần).
- Chưa làm: Phantom, Crypt, Witch Hut của Horde (cần thân bay riêng); Swamp Nest của mod cũ chính là Slime Pit / Spider Lair đã có của RoN.

## ron-core — Swamp Nest và công nghệ cũ của Horde / Nether (bước 4)
- The Horde: Swamp Nest (mẫu `roce_swamp_nest_horde`, cần Graveyard) thay Spider Lair và Slime Pit trong menu xây. Huấn luyện Slime, Spider, Cave Spider; nghiên cứu Spider Webs và Slimy Conversion (chuyển từ Laboratory). Spider Jockeys và điều kiện Stronghold (3 trong Laboratory / Swamp Nest / Spider Lair / Dungeon / Slime Pit) tính cả Swamp Nest. Spider Lair và Slime Pit vẫn đăng ký nhưng ẩn.
- Công nghệ cũ mới: Horde: Rotwood Axes (Dark Stockpile; Zombie Worker chặt gỗ +20%), Haunted Housing (Mausoleum; +10 dân số). Nether: Charred Axes, Gilded Picks (Grunt chặt gỗ / đào vàng +25%), Nether Housing (+10 dân số), tất cả ở Central Portal; Fungus Feed (Hoglin Stables; Hoglin +15 máu).
- Chưa làm: Plague Cloud (Corpse Wagon, mây độc chỉ hại địch), ba công nghệ thuốc của Witch Hut (cần Witch Hut), Hoglin Cavalry / Ghast Summoning / Wither Rites vì RoN đã có bản nghiên cứu riêng của hai thứ đó.
- Test `hordeAndNetherNewUnitsAndBuildingsFromTheOldMod` mở rộng. Chưa chơi thử trong game.

## ron-core — Phantom, Crypt, Witch Hut, Plague Cloud (bước 5)
- The Horde: Phantom (Crypt; 14 máu, nhanh, bắn tầm xa 14) BAY THẬT: dùng thân và code bay của Gyrodyne (FlyingUnitMoveControl, pathfinder bay trèo qua tường và mái, lính cận chiến được cộng tầm với mục tiêu bay), bay cách đất 4 block (Gyrodyne 10), không bị Disarm khi sát đất, không có miễn nhiễm, không cháy dưới nắng. Hình = thân (đã bỏ nâng giả trong renderer). Nhận bonus Bone Arrowheads như lính bắn của Horde, không nhận tech công thành của Villager. Khi không bật rtsPathfinding (mặc định), Phantom tự nhìn trước 6 block, thấy khối nào cao hơn thì bay thẳng lên cao hơn khối đó 2 block rồi mới tiến (`FlyingMoveToTargetGoal.clearanceAhead`; Gyrodyne bay 10 block nên không dùng). GameTest mới `phantomFliesOverWall` (tường 8 block chắn cả khu, lệnh bay sang bên kia) và `phantomShootsFromTheAir` (bắn trúng Militia). Cần chơi thử: độ cao 4 có vướng cây / mái nhà không, vỗ cánh khi đứng yên, nút Attack Ground (tầm 18 kế thừa từ Gyrodyne).
- The Horde: Crypt (mẫu `roce_crypt_horde`, cần Graveyard, huấn luyện Phantom). Witch Hut (mẫu `roce_witch_hut_horde`, cần Graveyard): huấn luyện Witch, nghiên cứu Lingering / Healing / Water Potions của RoN (đã có sẵn, mở khóa cách ném của Witch).
- Plague Cloud (Blight Forge): sau khi nghiên cứu, mỗi phát của Corpse Wagon để lại mây độc bán kính 3 trong 8 giây, chỉ đầu độc đơn vị địch không phải undead (`roce/PlagueClouds`). Mây bắt đầu sau một độ trễ tính theo khoảng cách bắn, không bám theo điểm đạn thực sự rơi.

## ron-core — Việc nhỏ (mục 3.5)
- Icon riêng cho Gyrodyne (Villager) và Airship (Illager): `textures/mobheads/roce_gyrodyne.png`, `roce_airship.png` (vẽ tay 32x32, thay icon dân làng / pillager tạm). Cần xem trong game xem có đủ rõ ở nút huấn luyện không.
- Illager: Fortified Outpost (mẫu `roce_guard_tower_nomad` của mod cũ, hotkey4, cần War Camp; 150 gỗ, 100 vàng; 360 máu; chứa 5 lính, Outpost thường chứa 3). Test menu Illager cập nhật. Cần chơi thử: lính vào/ra tháp đúng vị trí (vị trí vào/ra tính tự động từ mẫu, chưa xem trong game).
- Không làm: Tường và Cổng (người dùng cho bỏ qua), AI máy (bỏ qua).

## ron-core — Brew Station dùng được, Corpse Wagon đúng model, GameTest tổng thể Horde / Nether
- Mod cũ: Mill (Governor Center / Loot Market / Brew Station) là điểm nộp thức ăn và tài nguyên của thợ; Brew Station của The Horde không có nghiên cứu riêng (mọi công nghệ mod cũ đã nằm ở công trình khác). Giờ cả ba công trình nhận tài nguyên (`canAcceptResources`): thợ nộp tại đó. Cần chơi thử: thợ Horde / Slave / dân làng có tự đi nộp ở Brew Station / Loot Market / Governor Center gần nhất không.
- Corpse Wagon (The Horde) dùng đúng model Grave Hauler của mod cũ (biến tấu Breakwall Catapult của @yair, CC BY, đã ghi ở `CREDITS.md`): `models/entity/roce/corpse_wagon.json` + texture, loại `RoceBbModel.Kind.WAGON` (clip fire / roll / idle), vẽ tỉ lệ 0,33. Chưa có vòng màu đội dưới chân như mod cũ. Cần xem trong game: kích thước so với hitbox 1,5, cần ném quật khi bắn, bánh quay.
- GameTest mới: `hordeAndNetherUnitsSpawn` (9 đơn vị mới đúng phe), `hordeBuildingsLoad` (6 công trình Horde tải mẫu, Brew Station / Loot Market / Governor Center nhận tài nguyên), `bonePitTechsChangeZombies`, `lavaTankBurnsFoe`, `corpseWagonShellsFoe`, `plagueCloudPoisonsFoes`.

## ron-core — Hiệu ứng của Loot Market, Governor Center, Brew Station (`roce/RoceBuildingPerks`)
- Loot Market (Illager): khi lính Illager của người chơi có Loot Market đã xây xong phá hủy một công trình của người khác, người chơi nhận 15% giá công trình đó (lương thực, gỗ, vàng) kèm chữ nổi tại công trình. Chỉ tính đơn vị Illager; công trình trung lập vẫn dùng tiền thưởng riêng của RoN.
- Governor Center (Villager): dân làng trong 30 block quanh một Governor Center đã xây xong (của cùng chủ) thu hoạch nhanh hơn 15% và xây / sửa công trình của người chơi đó nhanh hơn 15% (công trình nằm trong 30 block).
- Brew Station (The Horde): hiệu ứng XẤU do đơn vị Horde gây ra (độc, chậm, héo, nhiễm...) kéo dài thêm 10% khi chủ có Brew Station đã xây xong; mây độc Plague Cloud cũng được cộng. Chỉ tăng thời gian, không tăng cấp độ; không áp dụng cho hiệu ứng có lợi hay đồng minh cùng chủ. Hiệu ứng không có nguồn gây ra rõ ràng (ví dụ đạn từ ngoài mod) có thể không được cộng.
- GameTest mới: `lootMarketPaysForDestroyedBuildings`, `governorCenterSpeedsUpNearbyVillagers`, `brewStationLengthensHordeEffects`. Chưa chơi thử: hiện chữ nổi, cảm giác 15% khi thu hoạch / xây, tooltip chưa nhắc các hiệu ứng này.
- Ghi chú test: GameTest `lavaTankBurnsFoe`, `corpseWagonShellsFoe`, `phantomShootsFromTheAir` chạy ở batch riêng (`roce_lava`, `roce_wagon`, `roce_phantom`) vì các sàn thử nằm sát nhau và đơn vị của test khác (khác chủ nên là kẻ địch) lao vào đánh nhau, làm bài thử chập chờn khi nhiều bài chạy cùng lúc.
- Lỗi thật tìm ra nhờ GameTest: (1) Lava Tank không gây sát thương nón lửa vì thân illager (`AbstractIllager.isAlliedTo`) coi mọi illager không đội là đồng minh, kể cả Militia; nay dùng quan hệ của RoN (`getUnitToEntityRelationship`). (2) Corpse Wagon ném quá tầm vì góc ném cố định 0,32; nay tính góc ném để rơi đúng mục tiêu (`RoceShell.launchSlope`). Cần xem trong game: đạn Corpse Wagon rơi trúng mục tiêu ở các cự ly 8 / 15 / 22.

## ron-core — Nâng tier Governor Center, Loot Market, Brew Station
- Vì ba công trình giờ có hiệu ứng mạnh (tốc độ +15%, tiền phá công trình +15%, hiệu ứng xấu +10%) mà giá chỉ 75 gỗ + 75 vàng và mở ngay từ đầu, mở khóa chuyển sang tier 2: Governor Center (Villager) cần Barracks (trước là Town Center), Loot Market (Illager) cần War Camp (trước là Great Tent), Brew Station (The Horde) cần Graveyard (trước là Mausoleum). Giá, máu và hiệu ứng giữ nguyên; chỉ đổi điều kiện xây và tooltip. Chưa chơi thử: nhịp mở công trình có còn mượt không (Governor Center giữ nghiên cứu Drill Training cho Militia nên đi cùng Barracks là hợp lý).

## ron-core — Cân bằng đợt 1 cho đơn vị ROCE (chỉ số nhỏ, có giới hạn)
- So sức mạnh (sát thương/giây × máu ÷ tổng giá) của mọi đơn vị mới với mốc RoN (Zombie 0,96, Vindicator 1,86, Pillager 1,18, Ravager 3,6). Chỉ chỉnh các điểm lệch rõ, giữ nguyên giá, máu, tốc độ của phần còn lại.
- Illager — War Bear: máu 220 → 200, giáp 10 → 6 (trước đó mạnh hơn Ravager khoảng 1,5 lần dù giá tương đương; vẫn là đơn vị tanker số 1 của phe).
- The Horde — Cave Spider: sát thương 1,5 → 2,0. Stray Goat: 1,8 → 2,4. Phantom: 2,0 → 2,6 (cùng giá; trước đó cả ba yếu nhất bảng).
- Villager — Rocket Soldier: sát thương 7,5 → 9. Boomhand Gunner: sát thương mỗi viên 2,3 → 3,0 (5 viên mỗi loạt, tổng 15 mỗi loạt; giá 320 mà trước đó chỉ gây ~11).
- Nether (Gilded Tusker, Lava Tank), Knight, Swordman, Musketeer, Camel Rider, Nordic Troops, Mounted Catapult, Airship, Zombie Brute, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon: giữ nguyên (nằm trong khoảng hợp lý so với giá).
- Công trình: giá, máu, điều kiện mở khóa đã rà, không đổi (Brew Station / Loot Market / Governor Center vừa nâng tier ở mục trước).
- Chưa chơi thử: đây là cân bằng theo bảng số, không phải theo trận thật; cần chơi vài trận để chỉnh tiếp.

## ron-core — Cân bằng lại giá đơn vị / công trình ROCE theo logic RoN
- Logic RoN áp dụng: giá tổng tỉ lệ với giá trị chiến đấu = sát thương/giây × máu hiệu dụng (tính cả giáp) × hệ số tầm đánh (+3% mỗi block tầm trên 2), chia hệ số 0,95; giữ nguyên tỉ lệ lương thực/gỗ/vàng cũ của từng đơn vị (bộ binh nặng lương thực, bắn xa nặng gỗ, công thành nặng vàng); thời gian huấn luyện ≈ 10 + 0,17 × giá tổng (trần 60 giây như Ravager). Mỗi thay đổi bị chặn ở ±25% so với giá cũ để tránh đảo lộn; dân số giữ nguyên.
- Villager: Swordman 120→90, Musketeer 185→150, Knight 215→270, Rocket Soldier 195→145, Cannon 215→270, Boomhand Gunner 320→260, Gyrodyne 185→155.
- Illager: Mounted Crossbowman 140→105, Camel Rider 175→215, Mounted Catapult 195→145, Airship 250→230, Nordic Troops 190→140, War Bear 315→395.
- The Horde: Zombie Brute 145→135, Cave Spider 70→50, Stray Goat 105→80, Bonecrack Crawler 175→135, Flittermass Swarm 175→155, Corpse Wagon 170→135, Phantom 70→50.
- Nether: Gilded Tusker 250→240, Lava Tank 280→350.
- Công trình: Governor Center, Loot Market, Brew Station 75 gỗ + 75 vàng → 150 gỗ + 75 vàng (khớp với tier 2 như Graveyard, Dungeon). Các công trình còn lại đã khớp thang giá RoN nên giữ nguyên.
- Bảng giá JUnit `villagerUnitCostsMatchTheBalanceTable` đã cập nhật theo giá mới. Chưa chơi thử: giá chỉ theo bảng số, chưa qua trận thật; War Bear / Lava Tank / Knight đắt hơn rõ rệt, cần xem có còn đáng dùng không.

## ron-core — Icon mới cho Gyrodyne (Villager) và Airship (Illager)
- Thay `roce_gyrodyne.png` và `roce_airship.png` (32×32) bằng bộ "A / Huy hiệu" của người dùng (điểm màu nhận diện phe) (vẽ theo model Immersive Aircraft, đã có trong CREDITS.md). Bộ "B / Nguyên mẫu" (giống model hơn) là bản thay thế nếu cần. Chưa xem trong game: kích thước hiển thị trên HUD.

## ron-core — Thu nhỏ đơn vị lớn và khung chân dung
- Chân dung HUD của Mounted Catapult (Illager) tràn ra khỏi khung: thêm hệ số riêng trong `PortraitRendererModifiers` cho Mounted Catapult, Airship (Illager), Boomhand Gunner (Villager), War Bear (Illager), Lava Tank (Nether).
- Kích cỡ trong thế giới: Mounted Catapult 1,5 → 1,1; Airship 2,0 → 1,5; Boomhand Gunner 1,7 → 1,3; War Bear 1,25 → 1,0; Lava Tank 1,0 → 0,85. Chỉ đổi hình vẽ, hitbox và chỉ số giữ nguyên. Chưa xem trong game: cần kiểm tra chân dung vừa khung và đơn vị không bị lún / lơ lửng so với mặt đất.

## ron-core — GameTest `villagerBuildingsKeepTheirOwnStructure` (nghi vấn công trình Villager ra kiến trúc Governor Center trong sandbox)
- Báo cáo từ chơi thử: công trình Villager mới khi spawn trong sandbox đều ra khối nhà của Governor Center. Đọc code chưa thấy chỗ gán nhầm (mỗi công trình có `structureName`, mẫu `.nbt` và đăng ký riêng, mẫu khác nhau về khối). GameTest mới kiểm tra 10 công trình Villager: mẫu tải được, bộ khối không trùng nhau, và `createBuildingPlacement` giữ đúng công trình. Nếu GameTest xanh mà trong game vẫn sai thì nguyên nhân nằm ở phía client / sandbox, cần thêm mô tả hoặc ảnh chụp.

## ron-core — Đạn pháo ngắm chính xác cho mọi đơn vị bắn đạn cầu (`RoceShell.launchSlope`)
- Báo cáo từ sandbox: Mounted Catapult (Illager) bắn thiếu chính xác. Nguyên nhân giống Corpse Wagon trước đó: góc ném cố định (0,32) nên chỉ trúng ở một cự ly. Nay Mounted Catapult, Cannon, Boomhand Gunner, Rocket Soldier (Villager) và Gilded Tusker (Nether) tính góc ném theo cự ly và chênh cao để đạn rơi đúng mục tiêu (cùng công thức với Corpse Wagon; vượt tầm với thì bắn 45°). Lava Tank là súng phun lửa nên giữ nguyên.
- Chưa chơi thử: cần bắn Mounted Catapult ở cự ly gần / xa (8, 15, 28 block) và lên / xuống dốc, kiểm tra đạn rơi đúng chỗ; Gilded Tusker vì đạn nhanh (2,8) nên có thể còn lệch nhẹ do va chạm giữa đường.
- Cách quay lại menu đặt lính trong sandbox: menu chỉ hiện khi không chọn gì; bỏ chọn bằng phím `~` (phím dấu huyền, trên Tab) hoặc bấm vào chỗ trống.

## ron-core — Gyrodyne và Airship nhận lệnh tấn công công trình
- Lỗi báo từ chơi thử: Gyrodyne (Villager) và Airship (Illager) không nhận lệnh tấn công công trình (do `canAttackBuildings` trả về false và không có goal đánh công trình).
- Sửa: cả hai dùng `RangedAttackBuildingGoal` (bay tới tầm rồi bắn). Airship thả bom TNT nổ khi chạm (sẵn có, nay đánh được công trình). Gyrodyne vẫn bắn đạn pháo xoay vào đơn vị, nhưng khi bắn vào công trình / mặt đất sẽ phóng loạt tên lửa nổ (bán kính 1,6, góc ném tính theo cự ly) vì tên thường không phá được khối. Phantom (bay lượn) giữ nguyên, không đánh công trình.
- GameTest mới `airUnitsCanAttackBuildings`. Chưa chơi thử: cần ra lệnh chuột phải lên công trình địch bằng Gyrodyne / Airship, xem chúng bay tới, thả / bắn, và máu công trình giảm với tốc độ hợp lý (có thể phải chỉnh sát thương).

## ron-core — Đợt 1 & 2: giáp, vũ khí, ngoại hình theo mod cũ (Villager / Illager / The Horde)
- Skin vẽ của mod cũ (khung Villager, giáp và đồ vẽ sẵn trên skin) nay dùng cho Swordman (`swordsman`), Knight (`cavalry`), Field Medic, Musketeer, Rocket Soldier. Swordman và Knight vẫn mặc giáp Villager Knight theo màu đội (xanh dương / đỏ / xanh lá / tím) như mod cũ; màu khác mới dùng skin vẽ. Lớp nghề dân làng bị tắt khi có skin (cơ chế sẵn của `RoceKnightSkins`).
- Vũ khí: Camel Rider (Illager) cầm rìu sắt (trước là kiếm sắt); Nordic Troops (Illager) cầm Nordic Battleaxe (vật phẩm mới, model và texture từ mod cũ); Zombie Brute (The Horde) cầm Brute Warhammer và mặc bộ giáp nặng 4 món (`RoceArmor`, nhuộm được, màu mặc định 0x4F6B3A như mod cũ). Mũ chỉ để làm đẹp: Zombie Brute vẫn cháy dưới nắng như Zombie thường (không đổi cân bằng).
- Đã kiểm tra khác biệt còn lại: Swordman / Knight (kiếm sắt + khiên), Musketeer, Rocket Soldier, Boomhand Gunner, Wizard đã trùng mod cũ. Nỏ của Mounted Crossbowman trong mod cũ là nỏ vanilla đổi hình tay cầm nên giữ nỏ vanilla; Stray Goat dùng cung trên model riêng.
- GameTest mới `oldModGearAndLook`. Chưa chơi thử: cần nhìn trong game Swordman / Knight đủ màu đội, Field Medic / Musketeer / Rocket Soldier đúng skin cũ, Zombie Brute đủ giáp nhuộm xanh, Nordic Battleaxe và Brute Warhammer cầm đúng tay.
- Cave Spider (The Horde) nay dùng texture Cave Spider vanilla với tỉ lệ 0,7 như mod cũ (trước là nhện thường kích cỡ đầy đủ). Chưa chơi thử.

## ron-core — Đợt 3: icon mặt đơn vị theo kiểu RoN (`tools/gen_roce_faces.py`)
- Quy tắc RoN: mặt phía trước của đầu, phóng nguyên-điểm-ảnh lấp kín khung 64×64. Làm lại icon từ ngoại hình cuối cùng (sau đợt 1 & 2) cho: Swordman, Knight, Field Medic, Musketeer, Rocket Soldier, Nordic Troops, Slave (cắt từ skin; Slave bỏ lớp mũ trùm để lộ mặt), War Bear, Wizard, Boomhand Gunner, Bonecrack Crawler, Stray Goat, Flittermass Swarm, Lava Tank (dựng từ model Blockbench), Gilded Tusker và Corpse Wagon (không có mặt nên dựng toàn thân), Zombie Brute (mặt Zombie dưới mũ giáp nặng nhuộm xanh).
- Không đổi: Mounted Catapult và Cannon (theo yêu cầu), Gyrodyne và Airship (icon bộ A do người dùng gửi), Camel Rider (skin Vindicator vanilla của RoN), Cave Spider và Phantom (mặt vanilla đúng với hình dáng), Mounted Crossbowman (skin dùng bố cục riêng, giữ icon cũ).
- `ZombieBruteProd`, `StrayGoatProd`, `BonecrackCrawlerProd`, `FlittermassSwarmProd`, `CorpseWagonProd`, `GildedTuskerProd`, `LavaTankProd` và `tools/gen_roce_horde_units.py` trỏ tới icon mới (trước đó mượn icon của mob khác: zombie, stray, spider, bat, hoglin, magma cube, xe ném đá). Cave Spider dùng `CaveSpiderUnitRenderer` (class riêng thay cho đoạn lambda trong `ClientModEvents`).
- Chưa chơi thử: xem các icon trên thanh lệnh và hàng đợi huấn luyện có rõ và vừa khung không.

## ron-core — Cập nhật `docs/HANDOFF_RON_CORE.md` (mục 9)
- Thêm mục 9 mô tả icon kiểu RoN và `tools/gen_roce_faces.py`, skin và vũ khí / giáp theo mod cũ, model Blockbench, trạng thái roadmap. Gói icon `ROCE_unit_icons.zip` người dùng gửi là bộ icon cũ (trùng icon trước đợt làm lại mặt), nên không ghi đè icon mới.

## ron-core — Dùng bộ icon `ROCE_unit_icons.zip` cho Villager và Illager
- Theo yêu cầu: icon Swordman, Musketeer, Field Medic, Knight, Wizard, Rocket Soldier, Cannon, Boomhand Gunner (Villager) và Slave, Mounted Crossbowman, Nordic Troops, War Bear (Illager) lấy nguyên từ gói của người dùng, thay các icon mặt mình dựng trước đó. Icon The Horde và Nether (Zombie Brute, Stray Goat, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Gilded Tusker, Lava Tank) giữ bản dựng mới vì gói không có. Gyrodyne và Airship giữ bộ A, Mounted Catapult giữ như cũ.
- `tools/gen_roce_faces.py` không còn sinh icon Villager / Illager nữa để không ghi đè gói này.

## ron-core — Sửa lại: bộ binh Villager dùng thân dân làng RoN (không dùng skin vẽ của mod cũ)
- Theo mô tả của người dùng: Swordman, Musketeer, Field Medic, Rocket Soldier = thân dân làng của RoN (như Militia) + nghề + đồ cầm tay. Đã gỡ phần skin vẽ sẵn (`swordsman`, `cavalry`, `field_medic`, `musketeer`, `rocket_soldier`) mình thêm ở đợt trước; `RoceKnightSkins` trở lại như cũ (chỉ giáp Villager Knight theo màu đội cho Swordman và Knight). Vũ khí và giáp của Camel Rider, Nordic Troops, Zombie Brute (mục trước) giữ nguyên. GameTest `oldModGearAndLook` nay kiểm tra ba bộ binh kia không có skin vẽ riêng. Các file skin vẽ sẵn đã xoá khỏi repo.

## ron-core — Tách ngoại hình bộ binh Villager (phương án 1)
- Trước đó Musketeer (Fletcher), Rocket Soldier (Toolsmith), Swordman (Weaponsmith) trùng nghề với thợ chặt gỗ / thợ đào / thợ săn; Swordman và Knight dùng chung skin `vk_*`. Nay: Swordman = Shepherd, Musketeer = Leatherworker, Rocket Soldier = Butcher, Field Medic = Cleric (giữ), Knight = Armorer nhưng mặc giáp `vk_*` theo màu đội và có ngựa (Swordman không còn dùng `vk_*`). Cầm đồ giữ nguyên.
- GameTest `oldModGearAndLook` kiểm tra năm lính có nghề khác nhau và khác nghề của dân làng thợ (farmer, fletcher, toolsmith, mason, weaponsmith). Chưa chơi thử: màu áo thực tế của Armorer / Leatherworker / Butcher có dễ phân biệt không; icon Swordman, Musketeer và Rocket Soldier trong gói của người dùng vẽ theo nghề cũ nên có thể lệch nhẹ với thân mới (chưa đổi icon).

## ron-core — Phím xoay trùng phím Governor Center + kiểm tra đặt Stable
- `Button.checkPressed`: khi đang cầm công trình để đặt, các nút xây dựng bỏ qua phím trùng với phím xoay camera (`rotCW`/`rotCCW`), nên bấm xoay không còn bật Governor Center (phím R) trong sandbox. Chưa chơi thử; nếu phím xoay của bạn là phím khác thì cho mình biết tên phím.
- GameTest mới `villagerBuildingsPlaceOnFlatGround`: Governor Center, Stable, War Workshop, Barracks, Blacksmith, Library đều đặt được trên đất phẳng theo `getPlacementValidityError`. Nếu Stable fail ở đây thì lỗi nằm ở khối kiến trúc; nếu pass mà trong game vẫn không đặt được thì nguyên nhân nằm ở phía client (chuột/HUD).

## ron-core — Thu nhỏ Lava Tank (Nether)
- Kích thước hiển thị Lava Tank 0.85 → 0.6, ảnh chân dung trong HUD (scale -8 → -5) để không tràn khung. Chỉ đổi hiển thị, không đổi hitbox hay chỉ số. Chưa chơi thử; nếu vẫn to/nhỏ thì cho mình biết.

## ron-core — Icon công trình trùng và tên đơn vị
- Icon trùng trong cùng một phe, đã tách: Villager Stable (yên ngựa, thay cho khối rơm trùng Wheat Farm), War Workshop (dispenser, trùng Blacksmith), Guard Tower (gạch đỏ, trùng Watchtower); Illager Woodland Mansion (gỗ sồi đen đã bóc vỏ, trùng War Camp); The Horde Brew Station (chai thuỷ tinh, gần giống Laboratory). Icon trùng giữa các phe khác nhau (vd Blacksmith / Forge Tent) giữ nguyên vì không xuất hiện cùng menu.
- Tên: Scout Dog (ID `scout_dog_unit`) hiển thị "Wolf" → "Scout Dog"; Villager Llama (ID `villager_llama_unit`) hiển thị "Llama" → "Villager Llama". Đã đối chiếu mọi entity mới với file lang: không thiếu khoá nào của đơn vị.
- Chưa chơi thử; nếu còn công trình/đơn vị nào sai thì cho mình tên cụ thể.

## ron-core — Bỏ Fortified Outpost, lấp lỗ thang Outpost (Illager)
- Fortified Outpost (Illager) bị gỡ khỏi menu xây dựng của phe (bỏ dòng đăng ký trong `Factions.java`). Class, ID và chi phí giữ lại để save cũ vẫn đọc được. JUnit `illagerBuildMenuHasTheOldModBuildings` cập nhật danh sách menu (không còn FORTIFIED_OUTPOST).
- Outpost (Illager): khối thang ở tâm sàn trên cùng (`roce_watch_tower_nomad`, ô 2,9,2) đổi thành ván spruce, hết lỗ; thang bên trong thân tháp (tầng 1–8) giữ nguyên. Đã sửa cả hai bản `assets` và `data`. Điểm vào/ra garrison không đổi. Chưa chơi thử.
- Skin villager trong `minecraft-villager.zip`: mesh là villager vanilla và skin gần như trùng `villager_unit.png` hiện tại (mặt giống hệt), nên chưa áp vì không thay đổi gì đáng kể.

## ron-core — Tên "Militia Archer" và Lava Tank
- HUD: tên "Militia Archer" chỉ còn dành cho Militia dùng cung; Swordman, Musketeer, Rocket Soldier, Field Medic và Knight (Villager) không còn bị đổi thành "Militia Archer" khi đang ở chế độ tầm xa. Chưa chơi thử.
- Lava Tank (Nether): kích thước 3D 0.6 → 0.42. Chưa chơi thử.

## ron-core — Thu nhỏ Cannon (Villager)
- Cannon: kích thước 3D 1.6 → 1.0 (`RoceCannonRenderer`), ảnh chân dung HUD thu nhỏ (scale -14). Tên "Militia Archer" của Cannon và các lính Villager mới đã được sửa ở commit trước (Cannon kế thừa `RoceVillagerSoldier`); cần `git pull` bản mới. Chưa chơi thử.

## ron-core — Chẩn đoán "ground not flat" (Stable)
- Mọi GameTest đặt công trình Villager (cả Stable, 4 hướng, 4 loại nền) đều qua, nhưng người dùng vẫn gặp lỗi khi đặt Stable trên cỏ phẳng. Thêm log chẩn đoán `[GroundDebug]` trong `BuildingValidators`: khi báo "ground not flat" sẽ ghi vào `latest.log` kiểm tra nào hỏng (support hay clipping), khối đáy và khối nền bên dưới, hoặc khối thế giới đang cắt vào công trình. Không đổi hành vi đặt công trình.

## ron-core — Giáp Villager V3, icon vẽ lại bằng công cụ, icon chọn nhiều đơn vị
- Giáp V3 (port từ mod cũ): Swordman, Musketeer, Knight và Field Medic (Villager) mặc thân giáp 256x256 (`RoceOath.java`, `RoceOathLayer.java`, 16 texture `oath_*.png`, màu đội xanh/đỏ/lục/tím). Đầu và mặt vẫn là mặt Villager gốc do model nền vẽ (model nền chỉ vẽ đầu khi `oathRole != 0`), nên không có mặt kép; lớp nghề (profession) tắt cho bốn đơn vị này. Vũ khí cầm tay vẫn do lớp cầm đồ của mod vẽ. Chưa chơi thử: cần xem chính diện, quay đầu, đi bộ, cưỡi ngựa (Knight), camera RTS, tay lúc đánh/bắn.
- Icon (`textures/mobheads/roce_*.png`) vẽ lại bằng công cụ, không dùng icon ChatGPT: `tools/gen_roce_oath_icons.py` (mặt Villager + mũ giáp) cho bốn lính giáp; `tools/gen_roce_faces.py` cho Slave, Nordic Troops, Mounted Crossbowman (đầu từ skin, bỏ lớp mũ vì che mặt) và Wizard, Boomhand Gunner, War Bear (render từ model Blockbench). Giữ nguyên: Rocket Soldier (icon trong gói của người dùng, thiếu texture nghề để dựng lại), mọi vũ khí công thành, Gyrodyne, Airship, và icon Horde / Nether đã render từ trước.
- Lỗi ô tím-đen khi chọn nhiều đơn vị: danh sách chọn nhóm tìm `mobheads/<tên>.png` nhưng icon mới tên `roce_<tên>.png`. Nay `HudClientEvents.unitHeadPath` thử `<tên>`, `roce_<tên>` rồi bảng alias (Musketeer, Cannon, Camel Rider, Cave Spider, Raider, Villager Llama), không còn ô thiếu texture. Chưa chơi thử.
- Stable "ground not flat": GameTest vẫn qua; khi lỗi, game nay in thêm dòng `[GroundDebug]` vào khung chat (và log) kèm khối đáy và khối nền. Cần dòng đó để sửa đúng chỗ.
- JUnit `villagerArmourV3TexturesAndIconsExist`.

## ron-core — Provoker (Mounted Crossbowman, Illager) và Rocket Soldier: skin và mặt
- Mounted Crossbowman (tên gốc Provoker): skin cũ (atlas thiết kế riêng) có nhiều mảng trong suốt nên thân dễ biến mất/mặt dị. Đổi sang skin Provoker gốc của mod cũ (`ii_provoker.png`, UV Illager) trên model Pillager của RoN; icon vẽ lại từ đầu skin này. Vẫn có ngựa kèm theo. Chưa chơi thử: cần xem lúc spawn trong sandbox có hiện cả kỵ sĩ lẫn ngựa không; nếu vẫn chỉ thấy ngựa thì báo mình để xem tiếp phía cưỡi (`RoceMounts`).
- Rocket Soldier (Villager): icon vẽ lại bằng công cụ từ đầu skin Rocket Soldier của mod cũ (`rocket_soldier_skin.png`, `tools/gen_roce_faces.py`), thay icon trong gói của người dùng. Thân vẫn là thân dân làng RoN.

## ron-core — Sửa lỗi "ground not flat" của Stable (Villager) và Spider Lair (The Horde)
- Nguyên nhân (đọc từ `latest.log` của người dùng, dòng `[GroundDebug]`): cấu trúc từ mod cũ có thêm một hàng móng ở y=-1 (16 khối cobblestone / coarse dirt cho Stable, 45 khối cho Spider Lair). Cộng độ lệch +1 của RoN, hàng này nằm đúng trong khối cỏ nên bị tính là "cắt vào đất" (`clipping`), dù đất phẳng. GameTest trước không bắt được vì ... (chưa rõ; thêm kiểm tra y<0 trực tiếp).
- Sửa: `BuildingBlockData` bỏ các khối y<0 của cấu trúc `roce_*` khi nạp (không sửa file schematic). Công trình giờ đứng trên mặt đất như mọi công trình RoN; chỉ mất mảng móng trang trí dưới chân. GameTest `villagerBuildingsPlaceOnFlatGround` kiểm tra thêm Stable và Spider Lair không còn khối dưới gốc.
- Các dòng log khác trong file là đặt thật sự sai chỗ (nền là khối barrier hoặc không khí của map), không phải lỗi.

## ron-core — Lính ra cạnh công trình, lấp lỗ giữa sàn
- Lính mới của ROCE (Swordman, Musketeer, Knight, Field Medic, Rocket Soldier, Wizard, Boomhand Gunner, Cannon, Gyrodyne, Slave, Mounted Crossbowman, Camel Rider, Nordic Troops, War Bear, Mounted Catapult, Airship, Zombie Brute, Cave Spider, Stray Goat, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Phantom, Gilded Tusker, Lava Tank) luôn xuất hiện NGOÀI công trình, ở điểm ngoài mặc định (góc dưới của công trình) hoặc điểm tập kết nếu có, thay vì ở tâm công trình. `ProductionPlacement.produceUnit` bỏ `spawnIndoors` cho nhóm này. Lính gốc RoN giữ nguyên. Chưa chơi thử: cần xem từng công trình lính có ra đúng chỗ trống, kể cả công trình đặt sát tường.
- Lỗ một khối giữa sàn: cấu trúc `roce_*` của mod cũ có khối lõi (core) ở giữa sàn bị đổi thành không khí khi import. Khi nạp, nếu ô giữa tầng đáy (trừ cổng portal) là không khí và bốn ô bên cạnh là khối đặc thì lấp bằng khối sàn xung quanh (`BuildingBlockData.fillCentreHole`). Không sửa file schematic. Chưa chơi thử; các lỗ lệch tâm (Hoglin Stable, University Illager, Siege Workshop Illager, Wither Shrine) mình để nguyên vì có thể chủ ý.

## ron-core — Hiệu ứng bắn Musketeer (Villager) và Gyrodyne (Nether) (v941, port từ mod cũ)
- `roce/RoceVolleyFx.java`: chớp nòng, vệt hạt theo mũi tên và tia nổ khi trúng; Musketeer màu hổ phách (lửa + khói), Gyrodyne màu xanh lam (tia điện). Chỉ là hạt do server gửi, không đổi sát thương, nhịp bắn hay mũi tên. Khói thừa cũ của Musketeer đã bỏ để khỏi bị đôi.
- Khác bản gốc: mod cũ vẽ sprite (musket_spark, gyro_spark) bằng renderer riêng cho đạn; ron-core dùng mũi tên vanilla nên mình dùng hạt thay vì sprite, 4 PNG fx trong gói chưa dùng. Rocket của Gyrodyne bắn vào công trình (`RoceShell`) chưa có hiệu ứng này. Chưa chơi thử: cần xem ở nhiều góc camera RTS, và kiểm tra không giật khi có nhiều lính bắn cùng lúc.

## ron-core — Stable V6 và 4 model giáp Villager mới (v945)
- Stable (Villager): thay `roce_stable_human.nbt` (cả `assets` và `data`) bằng bản V6 (9x8x10, 263 khối, không còn hàng móng y=-1, không có khối màu đội, cửa +X, lối giữa 2x3). Chuyển từ JSON của gói bằng `tools/json_to_nbt.py`. Công trình khác không đổi.
- Model giáp Swordman, Musketeer, Knight, Field Medic: dựng lại từ 4 file `.bbmodel` mới bằng `tools/gen_roce_oath_models.py` (UV từng mặt, kiểm tra đúng dạng box-UV; mặt Villager tham chiếu trong file bị bỏ qua). Bộ chuyển đổi khớp 100% khối cũ của Swordman và Field Medic; khác ở Musketeer (2 khối) và Knight (12 khối + texture mới). Texture Knight mới kèm 3 màu đội (đỏ, xanh lá, tím) suy ra từ bảng đổi màu của bản cũ; texture 3 đơn vị còn lại không đổi.
- Icon: chạy lại `gen_roce_oath_icons.py` và `gen_roce_faces.py`; icon Knight và Musketeer đổi, các icon còn lại ra giống hệt nên không đổi.
- Chưa chơi thử: cần xem Stable đặt được và cửa/ngựa, giáp mới (nhất là Knight và Musketeer) ở mặt trước, khi quay, khi đi, và tư thế tay.

## ron-core — Bấm vào kỵ binh chọn ra con ngựa (Knight, Mounted Crossbowman / Provoker, Camel Rider)
- Nguyên nhân: kỵ sĩ là hành khách của ngựa/lạc đà (không phải Unit), mà `addPreselectedUnit` / `addSelectedUnit` bỏ mọi hành khách, nên bấm trúng thân ngựa chọn ra "Horse" thay vì lính.
- Sửa: `UnitClientEvents.rocePickRider` đổi mount (không phải Unit, đang chở một Unit) thành người cưỡi; `isRoceRider` cho phép kỵ sĩ trên mount không phải Unit được chọn/preselect/viền chọn. `CursorClientEvents`: hộp bấm trúng mount là hộp ngựa gộp hộp người cưỡi. Chọn khung cũng đưa kỵ sĩ vào, không còn lấy ngựa. Ravager + Pillager của RoN không đổi vì Ravager là Unit.
- `latest.log` mới của người dùng: các dòng `[GroundDebug]` đều là đặt thật sự sai chỗ (không khí/barrier bên dưới hoặc cắt vào đá, công trình khác), không phải lỗi Stable mới.
- Chưa chơi thử: bấm vào ngựa, bấm vào người cưỡi, chọn khung, ra lệnh đi/đánh cho cả đội kỵ binh.

## ron-core — Portrait 3D của Lava Tank (The Nether) bị tụt xuống đáy khung HUD
- Sau khi thu nhỏ (scale -5) mô hình nằm sát đáy khung; thêm `yOffset = -14` trong `PortraitRendererModifiers` để nâng lên giữa khung. Giá trị đoán theo Cannon (-4 ở scale -14), chưa nhìn trong game: nếu còn lệch, báo hướng lệch để chỉnh tiếp.

## ron-core — Portrait 3D của Corpse Wagon (The Horde) trồi ra ngoài khung
- Thêm nhánh `CorpseWagonUnit` trong `PortraitRendererModifiers` (`yOffset = -10`, `scale = -10`) để thu nhỏ và nâng vào trong khung. Giá trị đoán theo ảnh chụp, chưa nhìn trong game: nếu còn tràn hoặc lệch, báo hướng để chỉnh tiếp.

## ron-core — Rocket Soldier (Villager) bản mới v946
- Rocket Soldier giờ dùng cùng hệ giáp với Swordman/Musketeer/Knight/Field Medic: vai trò 5 trong `RoceOath` (mô hình 83 khối từ `Rocket_Soldier.bbmodel` qua `tools/gen_roce_oath_models.py`), 4 texture `oath_rocket_soldier[_red|_green|_purple].png` lấy nguyên từ gói. Đầu/mặt/mũi vẫn là của Villager, kính bảo hộ và mũ do giáp vẽ; lớp nghề (profession) và gear cũ tắt cho đơn vị này. Vật phẩm cầm tay vẫn do lớp tay quản lý, không đổi.
- Icon: `gen_roce_oath_icons.py` có thêm Rocket Soldier, vẽ chính xác mặt Villager + mũ + kính từ chính mô hình (thay icon cũ lấy từ skin mod cũ).
- Chưa chơi thử: xem mặt trước và đầu/mũi, kính nằm trên mắt, tư thế cầm vật phẩm, màu đội, xoay vai, góc camera 45 độ.

## ron-core — War Bear (Illager) to hơn và portrait HUD bị tụt
- Model 3D: `RoceBbRenderer` scale 1.0 → 1.3 (bóng 1.3 → 1.5).
- Portrait: `PortraitRendererModifiers` War Bear `yOffset = -12`, `scale = -9` (trước đó chỉ có scale -8 nên bị kéo xuống đáy khung). Giá trị đoán theo cách chỉnh Lava Tank/Cannon, chưa nhìn trong game: báo hướng lệch nếu còn sai.

## ron-core — Thêm lại Bogged và dùng Chainhook Brute thay cho Zombie Brute (The Horde)
- Bogged: thêm lại vào Graveyard (cùng phím với Skeleton/Stray) và thêm lại nghiên cứu Bogged ở Laboratory (như RoN gốc; Bogged vẫn phải nghiên cứu mới huấn luyện được). Nghiên cứu Poison Spiders và Poison Spider ở Spider Lair vẫn bị loại như trước.
- Chainhook Brute: đơn vị của Graveyard (ID `zombie_brute_unit` giữ nguyên để không hỏng save) đổi tên thành "Chainhook Brute" (kể cả 4 món giáp: Helm / Plate / Greaves / Boots) và dùng đúng model 3D của @yair từ mod cũ (`models/entity/roce/chainhook_brute.json`, texture `entities/roce/chainhook_brute.png`, scale 0.8, clip idle / walk / attack / death; clip hurt chưa dùng vì kiểu CREATURE chưa có). Icon vẽ lại từ mặt model thật.
- JUnit `RoceContentTest` cập nhật: Graveyard phải có Bogged, Laboratory phải có nghiên cứu Bogged, model Chainhook Brute phải tồn tại.
- Chưa chơi thử: model có đứng/đi/đánh đúng, kích cỡ so với lính khác, vũ khí và giáp trang bị (không còn hiện vì model tự có), tooltip.

## ron-core — Raider và Provoker (Illager) bản mới v947/v948, Poison Spider quay lại
- Raider (Illager) và Provoker (Mounted Crossbowman): model thân đầy đủ (92 khối mỗi cái, đã gồm đầu Illager và mũi) lấy từ Java trong gói, qua `RoceOath` vai trò 6 và 7. Khác 5 đơn vị giáp Villager: đầu và mặt lấy từ chính model nên lớp thân gốc của mod không vẽ gì (`VillagerUnitModel.renderToBuffer` thoát sớm khi vai trò >= 6). `RoceOathLayer` được thêm vào `RaiderUnitRenderer` và `PillagerUnitRenderer`; chỉ Mounted Crossbowman nhận vai trò 7, Pillager thường không đổi. 8 texture mới `oath_raider[_red|_green|_purple].png`, `oath_provoker[...]`. Ngựa vẫn là ngựa vanilla riêng.
- Icon: `gen_roce_oath_icons.py` vẽ mặt Raider (icon mới `roce_raider.png`, dùng cả ở nút huấn luyện và danh sách chọn nhiều) và Provoker (`roce_mounted_crossbowman.png`) từ chính model, không thêm mặt Villager; `gen_roce_faces.py` không còn vẽ Provoker bằng skin cũ.
- Poison Spider quay lại ở hai chỗ: đơn vị Poison Spider trong Swamp Nest (The Horde; Spider Lair đã ra khỏi menu) và nghiên cứu Poison Spiders ở Laboratory. Nút huấn luyện vẫn đòi nghiên cứu như RoN gốc. JUnit cập nhật theo.
- Chưa chơi thử: tư thế cưỡi và tay cầm nỏ của Provoker, quay đầu, góc camera 45 độ, màu đội, vật phẩm cầm tay của Raider, và Poison Spider có hiện trong Swamp Nest sau khi nghiên cứu.

## ron-core — Model mới cho Gyrodyne (Steam Gyro, Nether) và Airship (Nomad Airship, Illager)
- Hai model `.bbmodel` mới (111 và 92 khối, đã có sẵn người lái Villager / Pillager trong model) được đổi sang JSON bằng `tools/gen_bbmodel_entity.py` (thêm tham số thư mục xuất) và vẽ bằng `RoceBbRenderer`. Kind mới `GYRO` (cánh quạt trên "propeller" quay quanh trục dọc) và `AIRSHIP` (cánh quạt trước quay quanh trục trước-sau). Scale: Gyrodyne 1.0 (cùng kích thước thực với bản cũ: 80 đơn vị x 0.8), Airship 1.4 (bản cũ 28 đơn vị x 1.5).
- Xóa code cũ: `RoceGyrodyneModel/Quads`, `RoceAirshipModel/Quads`, `RoceAirshipRenderer`, `GyrodyneUnitRenderer`, texture `airship_color.png`. Lớp nhuộm màu đội của khí cầu cũ không còn: model mới vẽ khí cầu bằng texture riêng. Icon của hai đơn vị giữ nguyên (do người dùng vẽ).
- JUnit kiểm tra có đủ JSON và texture của hai model.
- Chưa chơi thử: kích cỡ so với đơn vị khác, hướng đầu (mũi quay -Z), cánh quạt quay đúng trục và tốc độ, người lái nhìn thấy, vị trí bay so với mặt đất và bóng, portrait HUD (offset cũ -6 / scale -18 của Airship có thể cần chỉnh), bắn rocket / thả bom từ đúng chỗ.

## ron-core — War Wagon (Illager) ⇄ Mini War Camp
- **War Wagon** (đơn vị Illager, huấn luyện ở **Siege Camp**, phím ô 6): 0 thức ăn / 160 gỗ / 90 vàng, 45 giây, 4 dân. Không đánh nhau (không có goal tấn công / chọn mục tiêu; `RoceVillagerSoldier.armed()` mới). Nút **Deploy War Camp** (`UnitAction.DEPLOY_WAR_WAGON`).
- **Deploy**: dùng đúng kiểm tra đặt công trình của menu xây (`BuildingValidators.getPlacementValidityError`, không bỏ qua rào), rồi `placeBuilding(fromCommand)` → **Mini War Camp** (7×7, schematic `roce_mini_war_camp_nomad`, 164 khối, cửa nằm sau xe: hướng xe → `Rotation`). Chống lag: xếp hàng toàn bộ khối một lần, xây 2 khối/tick (~4 giây); walkability chỉ đánh dấu chunk bẩn nên không tính lại từng khối. Xe bị xoá, dân số 4 được giữ lại (`UnitServerEvents.getCurrentPopulation` cộng 4 cho mỗi Mini War Camp).
- **Mini War Camp** (không có trong menu xây, đăng ký ở `Buildings` + `BuildingSaveData`): máu 120, huấn luyện Raider / Vindicator / Pillager (không có tech). Nút **Pack Up**: bị từ chối khi hàng đợi huấn luyện còn lính hoặc camp chưa xây xong; chờ 3 giây (60 tick, có hạt khói) rồi gỡ khối một lượt, không nổ, không kiểm tra thua (`BuildingPlacement.removeSilently`), xe mới xuất hiện tại chỗ với máu = min(% khối còn lại, % máu lúc deploy) nên Deploy → Pack không hồi máu.
- Model `war_wagon` (Blockbench, clip `travel` chạy khi di chuyển, kind `WAGON`) + icon `roce_war_wagon.png` (vẽ từ model).
- JUnit: `warWagonAndMiniWarCampAreWiredUp` (menu, productions, schematic, save data, lang). GameTest: `warWagonDeploysAndPacksUp` (deploy → xây xong < 7 s → dân số → pack → xe + không sót khối → deploy lần hai).
- Chưa chơi thử: kích cỡ model và hướng đầu xe, cửa camp có thật sự ở phía sau xe, lính ra khỏi camp có đứng được, nút HUD (icon, phím tắt), thông báo lỗi khi đất không phẳng, chọn lại xe sau khi Pack (xe là thực thể mới, mất lựa chọn), lưu / tải giữa lúc đang deploy hoặc pack (pack bị huỷ, camp vẫn còn), portrait HUD.

## ron-core — Acid Thrower (The Horde, Blight Forge)
- **Acid Thrower**: xe bánh xích ném bình axit, huấn luyện ở **Blight Forge** (ô 2; Plague Cloud dời sang ô 3). 0 thức ăn / 45 gỗ / 55 vàng, 28 giây, 2 dân. Máu 28, giáp 4, tầm 20, 1 phát mỗi 4 giây, sát thương 3 (không đánh công trình, không nổ).
- **Bình axit** (`AcidBottle`): vẽ bằng item thuốc vanilla màu xanh `0x76E51A`; lúc trúng phát hiệu ứng vỡ bình vanilla (`levelEvent 2002`: tiếng kính vỡ + khói / xoáy thuốc cùng màu), trên đường bay có hạt xoáy thuốc. Vỡ tại điểm trúng, bán kính 2,5 block (nới từ 1,6 để dính cả cụm), chỉ ảnh hưởng **đơn vị địch** (không phe mình).
- **Corroded** (`MobEffectRegistrar.ACID_CORRODED`): −3 giáp trong 100 tick (5 giây); trúng lần nữa chỉ làm mới thời hạn, cùng một modifier nên không cộng dồn; giáp không xuống dưới 0 (clamp của thuộc tính). Hiệu ứng vanilla tự hiện hạt xoáy xanh trên nạn nhân.
- Bình rời xe ở tick 7 của clip `fire` (arm thả bình); clip `fire` chạy một lần đủ 1,5 giây (`Kind.ACID`), `travel` khi chạy. Model `acid_thrower` + icon `roce_acid_thrower.png` vẽ từ model. Portrait War Wagon / Acid Thrower: offset đoán (-10 / -10).
- JUnit: model + icon + Blight Forge có Acid Thrower. GameTest `acidBottleCorrodesArmour`: địch giảm đúng 3 giáp sau hai bình (không cộng dồn), lính cùng phe không bị.
- Chưa chơi thử: cỡ model (scale 0,8), vị trí bình rời tay, quỹ đạo tới đích, hạt xoáy trên đường bay, cân bằng (giá, sát thương), portrait HUD, hướng bình 3D (dùng item thuốc 2D thay bình 3D trong `Acid_Bottle.bbmodel`).

## ron-core — Tắt Heroes tạm thời
- `roce/RoceHeroes.ENABLED = false` (đổi thành `true` để bật lại). Heroes vốn đã không có trong menu xây của phe nào; cờ này chặn nốt các đường còn lại: (1) không xếp hàng huấn luyện được Royal Guard, Enchanter, Necromancer, Wretched Wraith, Piglin Merchant, Wildfire, Witherborn và các nút Revive (`ProductionPlacement.startProductionItem`, AI cũng đi qua đây); (2) không đặt được Shrine of Prosperity, Altar of Darkness, Infernal Portal (`BuildingServerEvents.placeBuilding`, kể cả lệnh); (3) không gọi được các hero từ menu Sandbox (`SandboxServer.spawnUnit`).
- Không đụng tới save cũ: công trình hero đã có sẵn trong save vẫn tải, chỉ là không huấn luyện được thêm. Trứng spawn trong creative và lệnh `/summon` thô của Minecraft không bị chặn.
- JUnit `heroesAreSwitchedOff`. Chưa chơi thử.

## ron-core — Siege: đạn nổ giữa đường
- Báo lỗi: Siege weapon bắn công trình, phát 1 trúng, phát 2–3 nổ giữa đường như vướng, phát 4 lại trúng. Nguyên nhân nghi (chưa tái hiện được trong game): (1) `RoceShell` va chạm với **đơn vị cùng phe** đi ngang đường bay rồi nổ; (2) `launchSlope` chọn cung thấp nhất (độ dốc ~0) nên đạn bay gần như thẳng, sượt qua quân mình và địa hình.
- Sửa: `RoceShell` và `AcidBottle` bỏ qua va chạm với đơn vị cùng chủ (`canHitEntity`); `launchSlope` bắn cung cao hơn khi mục tiêu xa ≥ 10 block (độ dốc tối thiểu 0,22), gần hơn thì giữ như cũ. Ảnh hưởng mọi đạn dùng `RoceShell`: Mounted Catapult, Corpse Wagon, Cannon, Rocket Soldier, Boomhand Gunner...
- Chưa chơi thử: nếu vẫn nổ giữa đường thì có thể là đạn chạm khối địa hình / tường / cây; báo mình vị trí cụ thể (xa gần, có vật cản) để chỉnh tiếp. Đạn bay cao hơn nên lâu hơn một chút và dễ trượt hơn với mục tiêu đang chạy.

## ron-core — GameTest thêm cho Loot Market, Governor Center, Brew Station
- Đã có từ trước: `lootMarketPaysForDestroyedBuildings`, `governorCenterSpeedsUpNearbyVillagers`, `brewStationLengthensHordeEffects` (cơ bản).
- Mới: `lootMarketRealFlowAndEdgeCases` (phá công trình địch thật sự cộng đúng 15% vào kho Illager; không cộng khi phá công trình của chính mình, khi kẻ phá là Horde, khi Loot Market chưa xây xong hoặc của người khác), `governorCenterEdgeCases` (chưa xây xong = 0; trong 30 block có +15%, ngoài 30 block thì không; Slave của Illager không nhận), `brewStationEdgeCases` (chưa xây xong = 0; chỉ nguồn Horde; hiệu ứng lên lính cùng chủ không bị kéo dài; hiệu ứng Corroded của Acid Thrower cũng được +10%: 100 → 110 tick).
- Chưa chơi thử: các perk này trong trận thật (cộng tài nguyên hiện chữ nổi, tốc độ làm việc cảm nhận được).

## ron-core — War Depot (Nether): giảm giá bộ binh 15%
- Công trình mới của phe **Nether**, ngang hàng Loot Market / Governor Center / Brew Station: **War Depot** (150 gỗ + 100 vàng, máu 200 theo thang của mod này; bản 1500 HP trong README là thang của mod cũ). Hiện trong menu xây sau khi có **Bastion** (giống Barracks / War Camp / Graveyard của các phe kia), phím `hotkey3`. Schematic từ `nether_war_depot.json` → `roce_war_depot_nether.nbt` (9×7×7, lõi (4,0,3)); không dùng file `.patch` đi kèm (viết cho mod cũ).
- Hiệu lực: khi chủ có **một War Depot đã xây xong**, chi phí huấn luyện **mới** của Grunt, Headhunter, Brute, Marauder, Wither Skeleton, Magma Cube và Hoglin trưởng thành giảm ×0,85 (làm tròn từng loại tài nguyên). Không đổi dân số, thời gian, chi phí tech; nhiều kho không cộng dồn; Baby Hoglin, Ghast, Blaze, Strider... không giảm. Cài ở `RoceTech.adjustCost` (client và server cùng tính nên nút bấm đúng). Witherborn là hero, đang tắt.
- Sửa kèm: hoàn tiền khi huỷ hàng chờ giờ trả đúng số đã trả lúc xếp hàng (`ActiveProduction.paid`), nên xây rồi phá kho giữa chừng không tạo lời / lỗ. Hàng chờ đã lưu từ trước thì quay về công thức cũ (giá hiện tại).
- JUnit `warDepotIsWiredUp`; GameTest `warDepotDiscountsNetherInfantry` (đủ 7 đơn vị, chưa xây xong = 0, chủ khác = 0, hai kho không cộng dồn, các đơn vị khác không giảm, huỷ hàng chờ hoàn đúng số đã trả dù kho đã mất).
- Chưa chơi thử: model / cửa vào công trình, tooltip nút huấn luyện vẫn ghi giá gốc (tiền trừ thật đã đúng; Light Packs cũng vậy), cần mở lại menu sau khi xây / phá kho, hai người chơi cùng lúc.

## ron-core — Tooltip giá theo giá thật (War Depot, Light Packs, Rapid Training)
- Kiểm tra: tooltip nút huấn luyện dùng `ResourceCosts.getFormattedCost(<giá tĩnh>)` nên **không đổi** khi xây War Depot (đúng như mình đã ghi). Sửa tập trung, không đụng 82 file Prod: `ResourceCosts.getFormattedCost` / `getFormattedPopAndTime` (chỉ chạy phía client) đổi giá tĩnh thành giá thật của người chơi cục bộ qua `RoceClientCost.forDisplay` → `RoceTech.adjustCost` (tìm item bằng `ProductionItems.byDefaultCost`). Nhờ vậy Light Packs và Rapid Training (thời gian) cũng hiện đúng.
- Chưa chơi thử: tooltip các nút Nether sau khi xây / phá War Depot (tooltip chỉ dựng một lần lúc tạo công trình / nạp lại tài nguyên, nên thêm `ProductionPlacement.tick` so `RoceTech.costSignature` mỗi 10 tick và dựng lại nút khi giảm giá đổi: cập nhật trong ≤ 0,5 giây); các tooltip công trình, nghiên cứu không bị ảnh hưởng.

## ron-core — Kiểm tra cân bằng 3 tài nguyên + sửa Potato Farm (Illager)
- Potato Farm (Illager): 4 ô góc trong ruộng là slab acacia (nhầm sang gỗ) → đổi thành **nước**, thêm **lá sen** phía trên. Sửa cả 2 bản `.nbt` (assets + data).
- Cân bằng giá: "cân bằng" nghĩa là cả phe dùng đủ 3 tài nguyên (không bắt từng lính có đủ 3 giá, theo RoN). Tỉ lệ thực/gỗ/quặng theo phe: Villager 26/29/45, Illager 26/35/39, The Horde 43/25/32, Nether 48/17/35 → cả 4 phe đều dùng đủ 3 loại nên **không đổi giá nào** (đã hoàn lại bản chỉnh sai trước đó).
- Chưa chơi thử trong game.

## ron-core — Đưa giá về bảng RoN; đơn vị mới cân giá kiểu RoN
- Về đúng giá RoN gốc: Vindicator 160/0/0, Pillager 110/80/0, Evoker 140/0/120, Windcaller 140/60/60, Ravager 400/50/150, Militia 50, Scout Dog 50.
- Đơn vị mới đặt lại kiểu RoN (1–2 loại tài nguyên: cận chiến = thực, xạ thủ = thực + gỗ, phép / cưỡi = thực + vàng; công thành giữ thực = 0): Field Medic 50/0/50; Knight 150/0/120; Wizard 45/0/100; Boomhand Gunner 100/80/80; Swordman 70/20/0; Musketeer 70/80/0; Rocket Soldier 55/90/0; Villager Llama 100/40/0; Mounted Crossbowman 45/60/0; Camel Rider 140/0/75; Acid Thrower 45/0/55; Nordic Troops 90/50/0; War Bear 250/50/95; Raider 75/20/0; Chainhook Brute 100/35/0; Cave Spider 40/10/0; Stray Goat 60/20/0; Bonecrack Crawler 95/0/40; Flittermass Swarm 55/100/0; Phantom 20/0/30. Tổng giá mỗi đơn vị giữ gần như cũ.
- Không đổi: Bombard Cannon, War Wagon, Mounted Catapult, Airship, Corpse Wagon, Lava Tank, Gilded Tusker, Gyrodyne (công thành / cơ giới, thực = 0), thợ, thú trung lập, các đơn vị Horde / Nether gốc RoN.
- JUnit `villagerUnitCostsMatchTheBalanceTable` cập nhật theo bảng mới. Chưa chơi thử trong game.

## ron-core — /rts-reset khôi phục địa hình (port `MapRestore` của mod cũ)
- Từ lúc đếm ngược kết thúc (ván bắt đầu) mixin `LevelSetBlockMixin` ghi trạng thái GỐC của mọi khối bị đổi ở Overworld (lần đổi đầu tiên thắng). `/rts-reset` và `/rts-hard-reset` (trừ Sandbox / Scenario) dọn công trình xong thì trả các khối về, 20.000 khối mỗi tick; chat báo "Restoring terrain (N blocks)...". Ghi xuống đĩa (`roce_maprestore`) nên khởi động lại giữa ván vẫn khôi phục được. Tối đa 4 triệu khối.
- Khôi phục: công trình (cả nền bị san), cây / quặng bị khai thác, hố do công thành, nước / dung nham chảy. Không khôi phục: nội dung rương (block entity), vật phẩm rơi, thực thể (đã có phần dọn của `resetRTS`).
- Công trình sống sót sau reset (custom building tắt `shouldDestroyOnReset`) tự đếm lại khối (`initPlacedBlocks`).
- GameTest `terrainRestoresOnReset`: khối đổi sau khi bắt đầu quay về; đổi 2 lần vẫn về trạng thái đầu; khối đổi trước ván và sau reset không bị đụng.
- Chưa chơi thử trong game: reset sau một ván thật (công trình, đốn cây, công thành), ván lớn có lag hay không.

## ron-core — Piglin Doctor (Nether), Healing Ward, Scout Eye (từ `Piglin_Doctor.zip`)
- **Piglin Doctor**: huấn luyện ở **Basalt Springs** (cần Bastion, phím ô 2), 50 thực / 0 gỗ / 60 vàng, 30 s, 2 dân. Cầm **rìu đá** (đã thêm vào model, tay trái, vung khi đánh): HP 36, sát thương 2 (thấp), 0.7 đòn/giây. Model, texture, icon đầu (`roce_piglin_doctor.png`) từ zip; `Kind.DOCTOR` chạy clip `walk` khi đi và `place_ward` khi cắm.
- **Cọc hồi máu** (nút 1): chọn điểm trên mặt đất, Doctor đi tới (tầm 4 block) rồi cắm sau 10 tick của clip. Hồi **2 HP / giây** cho lính phe mình trong 5 block, sống **20 s**. Tối đa **3 cọc**, cọc thứ 4 làm cọc cũ nhất biến mất. **Không cộng dồn**: một lính chỉ được hồi 1 lần mỗi giây dù nằm trong nhiều cọc. Hồi chiêu 8 s, giá 15 gỗ + 10 vàng.
- **Mắt do thám** (nút 2): tầm nhìn **12 block** cho chủ, sống **2 phút**, tối đa **3 mắt** (mắt cũ nhất biến mất), **phá được** (8 HP). Địch **chỉ thấy** mắt khi một lính địch đi trong 4 block quanh nó; chủ và đồng minh luôn thấy (mờ). Hồi chiêu 10 s, giá 10 gỗ + 5 vàng.
- Số liệu (hồi máu, thời gian, tầm) theo yêu cầu của bạn, **không** theo gợi ý README của zip (15 s / 40 s). Icon nút từ zip (16×16 phóng 64×64).
- Test: JUnit (model / texture / icon, giá 50/0/60, Basalt Springs có Doctor); GameTest `piglinDoctorPlantsWardsAndEyes` (trả giá, hồi chiêu, tối đa 3 và thay cọc cũ, hồi máu không cộng dồn, mắt ẩn / lộ / ẩn lại).
- Chưa chơi thử: cỡ model (scale 1.0), khung chân dung HUD (chưa chỉnh offset), vị trí rìu trên tay, hiệu ứng mờ của mắt với chủ, mắt có thật sự mở sương mù, chọn điểm cắm bằng chuột, âm thanh.

## ron-core — GameTest `slaveWorksPotatoFarm` (Slave làm việc ở Potato Farm, Illager)
- Báo lỗi từ log sandbox: Slave chưa làm việc ở Potato Farm. Log không có lỗi nào liên quan, nên thêm GameTest chạy trọn luồng: dựng Potato Farm (đủ khối), Slave được gán (`assignNearestIdleWorker`), tự trồng khoai trên ruộng trống (tốn gỗ), rồi thu hoạch một củ chín.
- Kết quả test sẽ cho biết lỗi ở logic (gán / trồng / thu hoạch) hay ở thao tác giao diện (nút Assign Worker, chuột phải vào ruộng).

## ron-core — Slave (Illager): tên riêng và không có Call to Arms
- HUD: Slave không còn bị gọi là "Villager" / "Farmer"... (tên nghề của Villager) mà giữ tên **Slave**.
- Slave không còn nút / lệnh **Call to Arms** (chỉ Villager, ở Town Centre). Call to Arms của Town Centre cũng bỏ qua Slave. GameTest `illagerFactionSlaveAndBuildings` kiểm Slave không có ability nào.
- Về Potato Farm trong sandbox (log 618ddd2a): gỗ giảm đều (999600 → 999584) tức là có thợ đang trồng lại khoai (1 gỗ mỗi lần). Khoai cần ~91 s mỗi giai đoạn × 7 giai đoạn (~10 phút) mới chín nên chưa thấy thu hoạch.
- Chưa chơi thử.

## ron-core — GameTest `slaveReturnsFoodToStockpile` (Slave trả lương thực về Illager Stockpile)
- Slave cầm 10 củ khoai, gọi `returnToClosestBuilding()`, đi tới Illager Stockpile đã xây và thả: `food > 0`.
- Mục đích: kiểm tra khâu "trả tài nguyên" của Slave sau báo cáo Slave không trả đồ ở sandbox.

## ron-core — Camel Rider (Illager) không còn "hoảng"
- `RoceMounts.keepUp` mỗi tick xóa `lastHurtByMob`, lửa, đóng băng và ký ức HURT_BY/AVOID_TARGET của con lạc đà/ngựa mount, để PanicGoal / brain của vanilla không kích hoạt.
- Chưa kiểm tra trong game (log không có dòng nào về nguyên nhân); cần chơi thử.

## ron-core — Fjord Arms (Raider, Nordic Troops) + skin Camel Rider (Illager)
- `RoceFjordArms` (lớp render, chỉ hình ảnh): Raider cầm giáo tay phải, đuốc + khiên tròn ngoài cẳng tay trái; Nordic Troops hiện kiếm thay Nordic Battleaxe và khiên Hearth thay khiên vanilla. Không đổi item, chỉ số, AI. 6 model `models/item/fjord_*.json` + `textures/item/fjord_arms.png`, đăng ký bằng `ModelEvent.RegisterAdditional`.
- Raider bỏ lớp cầm đồ mặc định (tránh vẽ kép); Vindicator-renderer bỏ lớp cầm đồ cho Nordic Troops.
- Camel Rider dùng skin `textures/entities/roce/camel_rider.png` (renderer `RoceIllagerSkinRenderers.CamelRider`).
- Chưa làm: hình ngọn lao Nordic khi bay (lao là mũi tên có tag, client không thấy tag). Chưa xem trong game: vị trí cầm, 4 hướng, vẽ kép.

## ron-core — Nordic Troops: lao cầm tay + lao bay (model Fjord), Camel Rider hết hoảng (lần 2)
- Nordic Troops (Illager): mỗi 20 s lao sẵn sàng (cờ đồng bộ `JAVELIN_READY`): giơ tay phải thẳng lên (tư thế Drowned cầm đinh ba), cầm lao thay kiếm, giơ 10 tick rồi ném mục tiêu cách 2.5 đến 16 block thấy được; sau khi ném cất lao, cầm kiếm lại. Lao là thực thể `ThrownJavelin` (cùng luật mũi tên, sát thương 6 qua tag `roce_javelin`) vẽ bằng model `fjord_nordic_javelin`.
- Mounts (Camel Rider, kỵ binh khác): gỡ hết goal của vanilla (PanicGoal, đi lang thang) và hành vi não lạc đà mỗi tick, vì người cưỡi tự điều khiển. Chưa thử trong game.
- Raider: chưa có cơ chế riêng nào trong mod cũ ngoài giáo và đuốc (chỉ hình ảnh, đã port).

## ron-core — NGUYÊN NHÂN Slave không thu hoạch Potato Farm (đã sửa)
- Thợ tìm cây chín bằng cách duyệt danh sách khối của farm. Schematic Potato Farm (từ mod cũ) không có khối air ở tầng cây (y+1) nên danh sách chỉ có farmland: Slave chỉ trồng lại (trừ gỗ) mà không bao giờ thấy củ chín. Wheat Farm có 44 khối air nên không bị.
- Sửa ở `FarmPlacement` (mọi farm): thêm khối air ở tầng cây nếu danh sách chưa có. Không sửa schematic. Áp dụng cả công trình đã lưu khi nạp lại.
- GameTest `slaveWorksPotatoFarm` kiểm tra thêm danh sách khối có tầng cây.

## ron-core — Kỵ binh quay vòng: chẩn đoán (chưa tìm ra nguyên nhân)
- GameTest `camelRiderFollowsMoveOrder`, `camelRiderStaysCalmWhenIdle`, `camelRiderDetoursWithChangingOrders`, `knightDetoursWithChangingOrders` (đi vòng tường, đổi lệnh liên tục) đều xanh trên CI: chưa tái hiện được lỗi quay vòng của Camel Rider / Knight.
- `RoceMounts.watchSpin`: nếu con mount quay hơn 540° trong 5 s mà dịch chuyển dưới 3 block thì ghi một dòng `[MountSpin] ...` vào latest.log (mục tiêu, trạng thái navigation, va chạm, tốc độ...) và dừng navigation.

## ron-core — Đạn súng Villager (v954 mod cũ): Musketeer, Gyrodyne, Rocket Soldier
- Đạn của Musketeer (hổ phách), Gyrodyne (xanh lơ) và Rocket Soldier (đỏ than) vẽ thành "viên đạn sáng + vệt" thay mô hình mũi tên/tên lửa (sprite luôn quay về camera). Texture `textures/fx/{musket,gyro,rocket}_{round,streak}.png`.
- `GunArrowRenderer` thay renderer mũi tên vanilla (chỉ đổi khi chủ là Musketeer/Gyrodyne, còn lại gọi lại bản vanilla), `RocketShellRenderer` cho đạn Rocket Soldier. Chủ đạn lấy từ `getOwner()` phía client, không thêm trường đồng bộ.
- `RoceVolleyFx`: thêm kiểu Rocket Soldier (chớp nòng, vệt, nổ bằng hạt đỏ than); theo dõi mọi `Projectile`. Sát thương, nhịp bắn và quỹ đạo không đổi.
- Chưa làm: súng cầm tay của người chơi (mod này chưa có). Chưa xem trong game: kích thước, độ sáng, vệt khi bắn ở 4 hướng, đạn người khác bắn không bị đổi hình.

## ron-core — Kỵ binh quay vòng: log `[MountSpin]` đầu tiên và bản chẩn đoán 2
- Log `13416c3c`: Camel Rider đứng yên không có mục tiêu (`target=null`, `wanted=false`, `nav.done`) mà con lạc đà quay hàng nghìn độ trong 5 s (~1100°/s) và dịch chuyển chỉ 0-2.4 block, có lúc nhún lên (`delta.y=+0.16`). Không phải hoảng chạy (không di chuyển xa): hướng của con mount bị đổi liên tục.
- Bản chẩn đoán 2: khi phát hiện, ghi 30 dòng `[MountSpin-trace]` mỗi tick (yRot của mount và người cưỡi, zza/xxa, ai đang điều khiển) rồi cho người cưỡi xuống và lên lại để xóa trạng thái. Cần log tiếp để biết bên nào đặt hướng.

## ron-core — Musketeer / Gyrodyne vẫn hiện mũi tên: đạn có entity riêng
- Báo cáo: Musketeer (Villager) vẫn bắn ra mũi tên. Ghi đè renderer của `EntityType.ARROW` không ăn chắc, nên bỏ `GunArrowRenderer`.
- Mới: entity `GunRound` (kế thừa `AbstractArrow`, luật sát thương như mũi tên, chủ vẫn là đơn vị bắn; trường đồng bộ `STYLE`: 1 Musketeer, 2 Gyrodyne) và `GunRoundRenderer` luôn vẽ sprite đạn súng. `AshigaruUnit.getArrow` và `GyrodyneUnit.fireCannon` tạo `GunRound`. Rocket Soldier vẫn dùng `RoceShell`.
- Chưa kiểm trong game: chỉ CI. Cần xem trong game đạn có là sprite sáng, và sát thương Musketeer / Gyrodyne vẫn đúng.

## ron-core — Kỵ binh quay vòng: bước 1 (chỉ con vật giữ hướng) + cân bằng lại máu đơn vị mới
- `RoceMounts.keepHeading`: người cưỡi bỏ goal nhìn người chơi / nhìn ngẫu nhiên (`LookAtPlayerGoal`, `RandomLookAroundGoal`); khi cả cặp đứng yên (không mục tiêu, không đường đi) thì hướng, đầu, thân người cưỡi bị ghim theo hướng con vật. Đang đi hoặc đánh thì không đụng vào. Giả thuyết: vanilla chép hướng người cưỡi vào con vật và kẹp người cưỡi theo con vật nên hai bên giằng nhau. Chưa kiểm trong game. Bản chẩn đoán `[MountSpin]` giữ nguyên.
- GameTest mới `camelRiderStaysCalmNextToAUnit` (Camel Rider đứng yên cạnh một Villager của đội khác, hướng quay tổng < 120° trong 450 tick).
- Máu mới của đơn vị ROCE (trước → sau), kéo lên gần đơn vị gốc RoN (Pillager 45, Vindicator 65, Skeleton 30, Zombie 40, Ghast 50): Villager: Musketeer 32→50, Rocket Soldier 22→40, Boomhand Gunner 42→55, Field Medic 22→35, Wizard 28→40, Swordman 30→55, Knight 46→95, Bombard Cannon 44→55, Villager Llama 28→50, Raider 19→50. Illager: Nordic Troops 40→70, Camel Rider 42→85, Mounted Crossbowman 26→55, Mounted Catapult 19→45, War Bear 200→260, War Wagon 40→70. Nether: Gyrodyne 34→50, Piglin Doctor 36→40, Gilded Tusker 40→60, Lava Tank 80→110. Acid Thrower 28→40, Corpse Wagon 30→55. Sát thương, tốc độ, giáp, giá giữ nguyên.
- Cần chạy lại GameTest (một số bài cân bằng như `cavalryBeatsPillager` có thể đổi kết quả vì máu đổi).

## ron-core — Raider (Illager) ném đuốc vào công trình từ xa
- `TorchBuildingGoal` (kế thừa `MeleeAttackBuildingGoal`) thay goal đánh công trình của Raider: đi tới cách công trình ≤ 7 block thì đứng lại và ném `ThrownTorch` theo chu kỳ đánh cũ. Sát thương mỗi cú = sát thương đánh công trình cũ (cân bằng không đổi). Đánh đơn vị vẫn cận chiến như cũ. Đuốc không làm gì với đơn vị, chạm công trình đúng đích (hoặc rơi cách ≤ 6 block) thì trừ máu một lần, có lửa, khói, âm thanh.
- `ThrownTorchRenderer` vẽ model `raider_torch` xoay trên đường bay. Chưa có tư thế ném riêng (dùng động tác vung tay).
- GameTest mới `raiderThrowsTorchesAtBuilding`: Raider đứng xa một Outpost của đội khác, đuốc xuất hiện, máu công trình giảm, Raider không đi vào trong công trình.
- Chưa kiểm trong game: tầm 7 block, quỹ đạo, độ chính xác, hiệu ứng.

## ron-core — Kỵ binh quay vòng: nguyên nhân từ log 471ca7c0 và bộ chặn vòng tròn
- Log mới (Camel Rider đứng yên, không mục tiêu): người cưỡi giữ nguyên hướng, còn hướng của con lạc đà tăng đúng 90° mỗi tick (cao nhất `MoveControl` cho phép) trong khi `zza` = 0,32 (đang đẩy tới). Tức là `MoveControl` của con vật đang đi vòng quanh một điểm đến cách nó chưa tới 0,2 block và không bao giờ tới được (bán kính vòng = bước đi 0,3 / quay 90° mỗi tick). Giả thuyết "hai bên chép hướng của nhau" bị loại; `keepHeading` vẫn giữ vì vô hại.
- `RoceMounts.breakOrbit`: 6 tick liên tiếp quay ≥ 45° thì dừng đường đi của con vật, `zza` / `xxa` = 0 và xóa lệnh đi của người cưỡi (`setMoveTarget(null)`), ghi `[MountOrbit]` vào log. Chưa biết điểm đến gần sát đó từ đâu ra (nghi đường RTS hoặc đích tính theo kích thước con vật 1,7 block); nếu `[MountOrbit]` còn hiện nhiều, cần log để lần tiếp.
- Chưa kiểm trong game, chưa tái hiện được trong GameTest.
- Giả thuyết cập nhật (từ nhận xét của người chơi: chỉ xoay khi lên/xuống chênh 1 block): `RoceMounts.reachNodes` coi con vật đã tới một nút đường đi khi cách nút < 0,85 block theo chiều ngang và chênh cao 1–2,5 block (vanilla đòi chênh cao < 1, nên con vật to đứng lệch nút một tầng sẽ quay quanh nút mãi và nảy lên). `breakOrbit` giữ làm lưới an toàn.
- `[MountOrbit]` ghi thêm: độ cao con vật, nút đường đi đang nhắm (x,y,z), chênh cao, khoảng cách ngang, chỉ số nút, bước lên tối đa của con vật và của người cưỡi, kích thước con vật. Dùng để phân biệt: nút lệch đúng 1 block (điều kiện tới nơi) / bước lên của con vật nhỏ hơn người cưỡi (đường tính theo người cưỡi) / nút sai tầng.
- Tìm thấy khi đối chiếu `PathNavigationMixin` (đã có từ RoN): các nới lỏng cho thân to (cổng chiều cao dọc `MAX_FALL_DROP + 0,5` thay vì 1, tự tiến nút khi xuống bậc, tắt tính lại đường của vanilla khi dùng đường RTS) chỉ áp dụng cho `Unit`, mà con ngựa / lạc đà (tag `roce_mount`) không phải `Unit`, nên nó dùng luật vanilla `|dy| < 1`. Giờ `reignofnether$isUnitOrMount()` cho mount hưởng cùng luật. Đây khớp giả thuyết "chỉ xoay khi lên/xuống 1 block". `reachNodes` / `breakOrbit` giữ làm lưới an toàn. Chưa kiểm trong game.

## ron-core — Witch chỉ thuộc phe Horde
- `Factions`: đơn vị Witch đăng ký cho Horde (trước là Villager), do Witch Hut của Horde sản xuất. Witch Hut của Villager vốn đã ẩn khỏi menu (chỉ giữ cho save cũ), không đổi; ID nội bộ giữ nguyên.
- Hệ quả: những thứ xét theo phe của đơn vị (khóa phe, Loot Market, ...) giờ coi Witch là của Horde.
- GameTest mới `witchIsAHordeUnit`. Chưa kiểm trong game.

## ron-core — GameTest ngựa / lạc đà với tìm đường RTS bật và địa hình bậc thang
- Lý do: các bài ngựa / lạc đà cũ chạy với `rtsPathfinding` tắt trên đất phẳng, không giống game (map có world border ≤ 1024 tự bật RTS; lỗi xoay chỉ xảy ra khi lên xuống chênh 1 block).
- `camelRiderCrossesStepsWithRtsPaths` và `knightCrossesStepsWithRtsPaths` (batch `roce_rts`): bật `rtsPathfinding`, dựng đất bậc +1, +2, +1 và một slab, đổi lệnh đi ba lần. Kiểm: `RoceMounts.orbitBreaks` không tăng (không phải dùng bộ chặn vòng), tới đích cuối, tổng độ quay < 3000° trong 50 giây. Cờ `rtsPathfinding` được trả về như cũ.
- Nếu bài này đỏ khi gặp lỗi thì đã tái hiện được lỗi quay trên CI; nếu xanh mà trong game vẫn xoay thì điều kiện (navmesh RTS, nhiều đơn vị cùng lúc) còn khác.

## ron-core — CI GameTest báo xanh dù test đỏ (đã sửa workflow)
- `gametest.yml` chạy `./gradlew runGameTestServer ... | tee gametest.log` không có `pipefail`, nên bước "Run GameTests" luôn trả mã của `tee` (0) và cả run luôn hiện "success" dù có test đỏ. Đã thêm `set -o pipefail`: từ giờ run đỏ khi có test đỏ.
- Khi đọc kết quả phải đọc log (`required tests failed` / `All N required tests passed` và các dòng `LogTestReporter ... failed!`), không tin vào màu của run cũ. Các lần báo "GameTest xanh" gần đây dựa vào màu run nên không đáng tin.
- Đọc lại log các run từ sáng 17/12: bốn bài đỏ liên tục `slaveWorksPotatoFarm` (Slave không được gán vào Potato Farm: built=true, idle=false), `slaveReturnsFoodToStockpile`, `acidBottleCorrodesArmour`, `piglinDoctorPlantsWardsAndEyes`; từ lúc gỡ goal / brain của mount: `camelRiderDetoursWithChangingOrders` đỏ; `camelRiderStaysCalmNextToAUnit` và `camelRiderStaysCalmAtNight` đỏ (lạc đà xoay 780–2240° khi đứng gần một đơn vị khác); `knightDetoursWithChangingOrders` (Knight "vehicle null", dừng cách đích ~20 block) và `raiderThrowsTorchesAtBuilding` (không có đuốc nào được ném) đỏ ở lần chạy cuối.

## ron-core — Lạc đà quay khi có địch sát bên (tái hiện trên CI) và sửa tầm đánh của kỵ binh
- Tái hiện: `camelRiderStaysCalmNextToAUnit` đỏ (lạc đà xoay 780–2000°). Log `[MountSpin]` / `-trace`: người cưỡi nhắm Villager địch đứng cách 1,55 block, `nav.done=true`, hướng người cưỡi đứng yên, còn hướng lạc đà nhảy 90° mỗi tick theo từng loạt 1–3 tick (zza 0,32 rồi 0).
- Nguyên nhân: `AbstractMeleeAttackUnitGoal.getAttackReachSqr` tính tầm theo bề rộng của người cưỡi (0,6), tầm chỉ ~1,43 block. Thân lạc đà rộng 1,7 không thể đưa tâm người cưỡi vào gần hơn ~1,5 block, nên không bao giờ "tới nơi", cứ tính đường lại tới mục tiêu sát bên và đi vòng quanh nó hết cỡ quay.
- Sửa: tầm đánh của đơn vị đang cưỡi cộng thêm nửa phần bề rộng mount vượt quá người cưỡi (lạc đà ≈ 2,4 block, ngựa ≈ 2,1). Bài `camelRiderStaysCalmNextToAUnit` cho phép quay tối đa 450° (quay mặt về địch một lần là chính đáng), bài đứng yên giữ 120°.
- Chưa kiểm trong game; cần đọc log CI (workflow đã có pipefail).
- Lần chạy GameTest 50211982562 (đọc log thật): bài lạc đà đứng cạnh đơn vị hết xoay vòng (còn đỏ vì kiểm "trôi < 3 block", sai khi nó đang đuổi địch → bỏ kiểm này cho ca có đơn vị bên cạnh); bài ban đêm xoay 218° (quay mặt về địch vừa xuất hiện, không phải xoay vòng) → ngưỡng chung 450°.
- Knight (Villager) và Mounted Crossbowman (Illager) có code cưỡi riêng không gọi `RoceMounts.keepUp`, nên không hưởng các sửa mount (bỏ goal, chặn vòng, ghim hướng). Knight giờ dùng `RoceMounts.horse` + `keepUp` + `dismiss` như Camel Rider; Mounted Crossbowman thêm `keepUp`. Hy vọng cũng sửa Knight "vehicle null" trong `knightDetoursWithChangingOrders` (chưa rõ nguyên nhân mất ngựa).
- Lần chạy GameTest 50214933168 (đọc log thật, 6 bài đỏ): `camelRiderStaysCalmNextToAUnit`, `camelRiderStaysCalmAtNight`, `camelRiderDetoursWithChangingOrders`, `camelRiderCrossesStepsWithRtsPaths`, `knightCrossesStepsWithRtsPaths` và `cavalryKeepsItsHorse` đều xanh. Còn đỏ: `knightDetoursWithChangingOrders` (Knight đã chết "alive false" ngay gần chỗ xuất phát, không phải lỗi quay; đã thêm nguyên nhân chết vào thông báo; bài ban đêm giờ trả đồng hồ thế giới về ban ngày vì mọi test dùng chung), `acidBottleCorrodesArmour`, `piglinDoctorPlantsWardsAndEyes`, `slaveWorksPotatoFarm`, `slaveReturnsFoodToStockpile`, `raiderThrowsTorchesAtBuilding`.
- Knight "chết" trong `knightDetoursWithChangingOrders` (log 50217564227): `killed by SwordmanUnit` đứng sát chỗ xuất phát, tức một Swordman còn sót của bài test khác (các test dùng chung một thế giới, hai chủ khác nhau là địch) giết Knight, không phải lỗi của Knight. Hai bài đi vòng / bậc thang của kỵ binh đặt người cưỡi bất tử để chỉ đo chuyển động.
- Log 50218812116: Knight sống và còn trên ngựa nhưng `knightDetours...` / `knightCrossesSteps...` xoay 1400° và dừng xa đích; `[MountSpin]` ghi mục tiêu của Knight là một `KnightUnit` khác sát bên: các bài trong cùng một batch chạy song song ở những ô test sát nhau, nên các kỵ binh của hai bài khác chủ đánh nhau. Mỗi bài đi vòng / bậc thang của lạc đà và Knight giờ có batch riêng (`roce_rts_camel`, `roce_rts_knight`, `roce_mount_camel`, `roce_mount_knight`) để chạy một mình.
- Bài Slave / Raider đuốc / Acid / Piglin Doctor chuyển sang batch riêng (cùng lý do: các test song song ở ô sát nhau làm nhiễu, Slave có thể đang nhắm một đơn vị địch của bài khác nên không "idle"). Thông báo lỗi của `slaveWorksPotatoFarm` và `raiderThrowsTorchesAtBuilding` ghi chi tiết từng điều kiện để lần sau biết đúng chỗ.
- Log 50225149497: `raiderThrowsTorchesAtBuilding` xanh khi chạy một mình (lỗi trước là nhiễu giữa các test song song; khớp với việc người dùng thấy Raider ném đuốc được trong sandbox). `slaveWorksPotatoFarm`: Slave mới sinh chưa tính là "idle" (`GatherResourcesGoal.isIdle` đòi `ticksIdle > IDLE_TIMEOUT`, bắt đầu đúng bằng IDLE_TIMEOUT) nên `assignNearestIdleWorker` bỏ qua ngay lúc đó: test lệch với game, giờ đợi 40 tick trước khi gán. `slaveReturnsFoodToStockpile`: Slave dừng cách Storage Pit ~7 block vì công trình giả không có khối nào trong thế giới; test giờ đặt khối thật và `initPlacedBlocks()`.

## Piglin Doctor eye test + Acid bottle diagnostics
- `piglinDoctorPlantsWardsAndEyes`: the Scout Eye was ordered 11 blocks away and checked after 26 ticks, before the Piglin Doctor (Nether) had walked into reach. Now 4 blocks away, checked after 80 ticks, with a detailed failure text.
- `acidBottleCorrodesArmour`: failure text now prints the Knight's state (alive, hp, effects, vehicle) to find why the Corroded effect is missing.

- Acid Thrower (Horde) bottle: the splash measured distance to the target's feet, so a bottle that burst on a mounted Knight's top (>2.8 blocks above its feet) corroded nobody. Now measured to the nearest point of the body. `acidBottleCorrodesArmour` covers it.

## Loot Market pays for every unit
- Loot Market (Illager building): the 15% loot now goes to the owner of the market for a building destroyed by ANY of their units (e.g. Villager Bombard Cannon), not only Illager units. Still needs the attacker owner's own finished Loot Market. Tests `lootMarketPaysForDestroyedBuildings` and `lootMarketRealFlowAndEdgeCases` updated.

## ron-core — Hiệu ứng tên lửa của Gyrodyne (Villager) khi bắn công trình
- Tên lửa bắn vào công trình (`RoceShell.rocketFx()`): vệt lửa + khói suốt đường bay, khi nổ có thêm lửa, tia pháo hoa, khói đặc và tiếng nổ pháo hoa; lúc bắn có luồng lửa + mây ở nòng. Chỉ là hiệu ứng hạt/âm thanh, sát thương và quỹ đạo giữ nguyên. Đạn bắn vào lính vẫn là đạn súng như cũ.
- Chưa xem trong game: mật độ hạt có quá nhiều/ít, tiếng nổ có to quá không. Chỉ CI biên dịch.

## ron-core — Camel Rider (Illager) thành MỘT thực thể (không còn người cưỡi + lạc đà thật)
- Lý do: vòng xoay của lạc đà/ngựa sinh ra vì hai thực thể (người cưỡi là đơn vị RTS, con vật không phải) giành quyền điều khiển. Giờ Camel Rider là một đơn vị Vindicator RoN có thân rộng 1,5 x 2,4 (cỡ lạc đà), bước được bậc cao 1 block. Mọi luật RTS (đường đi, chạm đích, tầm đánh) chạy trên một thân duy nhất. Không còn lạc đà thật, không còn `RoceMounts` cho đơn vị này.
- Hiển thị (client): `RoceIllagerSkinRenderers.CamelRider` vẽ một Camel vanilla "giả" (không thêm vào thế giới, chép hướng và nhịp chân của đơn vị) rồi vẽ Vindicator nâng lên lưng (`RIDER_LIFT` 1,45). Nếu vẽ camel lỗi thì bỏ qua, đơn vị vẫn hiện.
- Chưa xem trong game: độ cao người ngồi, tư thế chân (đứng thẳng, chưa ngồi), cỡ so với lạc đà, chân dung HUD (offset đoán -12 / -10), save cũ có lạc đà thật mồ côi. Knight và Mounted Crossbowman (Villager / Illager) vẫn dùng ngựa thật như cũ.
- Test sửa: `illagerUnitsSpawnWithMounts` (Camel Rider không có vehicle, thân rộng), các bài lạc đà đi theo thân đơn vị.

## ron-core — Camel Rider (một thực thể rộng) quay vòng tại điểm đến: tìm ra nguyên nhân thật
- Test `camelRiderCrossesStepsWithRtsPaths` (RTS pathfinder bật, địa hình bậc thang) báo Camel Rider xoay 17 000° / 47 000° trong 50 s dù chỉ còn MỘT thực thể. Log cho thấy đơn vị đậu ngay điểm nhắm của node cuối (nhắm = tâm node + lệch góc trống của đơn vị rộng, `PathConverter.CenteredPath`), đường đi kẹt ở node 23/24, `nav.isDone()` luôn false, MoveControl quay 90° mỗi tick quanh điểm đó. Nghĩa là lỗi "xoay" của ngựa/lạc đà thực ra là lỗi của đơn vị rộng trong đường đi RTS, không phải của việc cưỡi.
- Sửa: `PathNavigationMixin.reignofnether$reachAimPoint`: đơn vị rộng tới cách điểm nhắm < 0,35 block (phẳng) thì coi như đã tới node. Chưa xem trong game; test bậc thang chạy lại trên CI.

## ron-core — Test: Gyrodyne (Villager) có phá được công trình không
- Mới `gyrodyneRocketsDamageBuildings` (batch riêng `roce_gyro_siege`): Gyrodyne bất tử ra lệnh tấn công một Outpost địch cách ~26 block, sau 800 tick kiểm tra có bắn ít nhất một tên lửa và máu công trình giảm. Nghi vấn: `BuildingServerEvents.onExplosion` chỉ tính sát thương công trình cho chủ nổ là `RoceSiegeUnit`, Creeper, Pillager, Ghast RoN hoặc TNT, còn Gyrodyne không nằm trong đó. Nếu test đỏ ở dòng "máu vẫn giữ" thì xác nhận lỗi.
- Resultado CI: `gyrodyneRocketsDamageBuildings` đỏ: "bắn 43 tên lửa nhưng máu công trình vẫn 240" → xác nhận lỗi: tên lửa Gyrodyne không gây sát thương công trình. Sửa: `GyrodyneUnit` implement `RoceSiegeUnit`, `getBuildingDamage()` = 2,0 mỗi tên lửa (x2 trong onExplosion; khoảng 4,4 sát thương công trình/giây, ngang Rocket Soldier giá tương đương). Số này chọn theo so sánh, chưa chơi thử.
- Vòng 2 của `gyrodyneRocketsDamageBuildings`: một vụ nổ đặt thẳng lên khối công trình làm máu 240 → 236 (2,0 x 2 đúng như tính), nhưng 55 tên lửa thật không làm giảm thêm. Tên lửa nổ ở rìa ngoài công trình, vụ nổ bán kính 1,6 quá yếu để phá khối nên không có khối nào "bị ảnh hưởng" và không có sát thương. Sửa trong `BuildingServerEvents.onExplosion`: với đạn siege ROCE, công trình trong 2 block quanh điểm nổ cũng bị tính (một lần mỗi vụ nổ). Ảnh hưởng cả Bombard Cannon, Rocket Soldier, Mounted Catapult, Airship...: chưa cân lại số, chưa chơi thử.

## ron-core — Cận chiến mới theo hình dạng số của RoN (sát thương mỗi phát cao hơn, đòn chậm hơn, DPS giữ nguyên)
- Lý do: đơn vị cận chiến ROCE trung bình 3,6 sát thương mỗi phát và 0,78 đòn/giây, RoN gốc 5,1 và 0,47 (DPS tương đương: 2,7 so với 2,4). Đổi sang đòn ~0,5/giây, sát thương mỗi phát = DPS cũ / 0,5 (Bonecrack Crawler 0,6): Swordman (Villager) 2,4 → 3,6 (0,741 → 0,5); Knight (Villager) 4,6 → 6,6 (0,714 → 0,5); Camel Rider (Illager) 4,2 → 6,0 (0,714 → 0,5); Nordic Troops (Illager) 3,4 → 5,2 (0,769 → 0,5); Zombie Brute (Horde) 3,6 → 4,0 (0,556 → 0,5); Bonecrack Crawler (Horde) 4,2 → 6,4 (0,909 → 0,6). DPS không đổi (±1%), máu, giáp, giá giữ nguyên.
- Không đổi: Cave Spider và Flittermass Swarm (Horde, kiểu bầy đánh nhanh), Raider và War Bear (Illager, đã có dạng RoN), đơn vị tầm xa.
- Giáp kiểu Minecraft giảm ít hơn khi mỗi phát to hơn, nên Swordman / Knight / Camel Rider chịu sát thương hơi nhiều hơn một chút so với trước. Chưa cân lại, chưa chơi thử. Script so sánh: scratchpad của phiên (sim.py), không có trong repo.
- Swordman (Villager) hợp concept lính kiếm hơn: sát thương mỗi phát 3,6 → 5,0 (0,5 đòn/giây, DPS 1,8 → 2,5), giá 70 thức ăn + 20 gỗ → 100 thức ăn + 20 gỗ để bù. Máu 55 và giáp 10 giữ nguyên. Chưa chơi thử. Lưu ý: giá nằm trong config; người có file config cũ phải xóa dòng giá Swordman (hoặc file config) mới nhận giá mới.

## ron-core — Cân bằng lại đơn vị ROCE theo hệ tham chiếu RoN (giá, sát thương, máu, giáp)
- Cách làm: chuẩn là đơn vị RoN gốc (cận chiến: 5,1 sát thương/phát, 0,47 đòn/giây, giáp 0; tầm xa tương tự). Sức mạnh = √(máu hiệu dụng × DPS) ÷ giá; giá mỗi đơn vị suy ra từ chỉ số và mục tiêu theo vai trò và đặc trưng phe (lính cơ bản rẻ ~10, tầm trung ~8–8,5, nặng ~7–7,5; trung vị RoN cận chiến 7,3, tầm xa 6,6). Chia lại thức ăn / gỗ / vàng giữ đúng tỉ lệ cũ. Giáp hạ về tầm RoN (đa số RoN không có giáp).
- Villager: Swordman 60 máu / 5,0 x 0,5 / giáp 4 / giá 125; Knight 90 / 7,0 x 0,5 / giáp 6 / giá 255; Musketeer 45 / 8,0 x 0,4 / giáp 1 / giá 195; Bombard Cannon giáp 14 → 6; Boomhand Gunner giáp 8 → 4. Illager: Raider 50 / 6,0 x 0,5 / giá 115; Nordic Troops 70 / 6,0 x 0,5 / giáp 3 / giá 170; Camel Rider 80 / 6,0 x 0,5 / giáp 2 / giá 195; War Bear 260 / 14 x 0,333 / giáp 3 / giá 505. Horde: Zombie Brute 45 / 5,0 x 0,5 / giáp 5 / giá 140; Bonecrack Crawler 38 / 6,4 x 0,6 / giá 150; Stray Goat 25 / 3,5 x 0,5 / giáp 1 / giá 110; Corpse Wagon giáp 12 → 8. Nether: Lava Tank giáp 10 → 6.
- Không đổi: Provoker (hoãn), Boomhand / Wizard / Field Medic / Villager Llama / Gyrodyne / Acid Thrower / Cave Spider / Flittermass Swarm / Piglin Doctor / Gilded Tusker (vai trò hỗ trợ hoặc kiểu bầy), siege (giá và sát thương công trình).
- Giá nằm trong config: file config cũ trong thế giới giữ giá cũ cho đến khi xóa dòng giá. Chưa chơi thử; đây là mô phỏng trên giấy.

## ron-core — Cân siege và hỗ trợ theo hệ tham chiếu RoN
- Siege: đo sát thương công trình mỗi giây (sát thương x 2 x tốc độ) trên 100 giá; điều chỉnh theo tầm bắn và độ dai (máu x giáp). Chuẩn ~2,5 sát thương công trình/giây trên 100 giá. Chỉ đổi giá, không đổi sát thương: Mounted Catapult (Illager) 145 → 230 (lệch nhất: 4,1/100 giá), Gilded Tusker (Nether) 240 → 290, Lava Tank (Nether) 350 → 400, Gyrodyne (Villager) 155 → 185. Giữ nguyên: Bombard Cannon 270, Airship 230, Corpse Wagon 135 (đã gần chuẩn).
- Hỗ trợ (chuẩn: Evoker / Windcaller RoN 45 máu, 5 x 0,3, giá 260 nhưng kỹ năng mạnh): máu lên 45 cho Field Medic (35), Wizard (40), Piglin Doctor (40), Acid Thrower (40); Acid Thrower giáp 4 → 1; Wizard 3,2 x 0,4 → 5,0 x 0,3 (DPS 1,28 → 1,5). Giá: Field Medic 100 → 130, Wizard 145 → 190, Piglin Doctor 110 → 140, Acid Thrower 100 → 125. Chưa đo giá trị kỹ năng, chỉ ước theo chuẩn caster; chưa chơi thử. Giá nằm trong config: file config cũ giữ giá cũ.

## ron-core — Provoker (Mounted Crossbowman, Illager): bắn xuyên và nghiên cứu Fire Arrows
- Mọi mũi tên của Provoker xuyên thêm tối đa 1 mục tiêu phía sau (dùng cơ chế xuyên có sẵn: mục tiêu thứ hai chịu 50% sát thương). Đồng minh bị bỏ qua, mũi tên vẫn dừng ở công trình và nổ như cũ khi Provoker đang cưỡi ngựa.
- Nghiên cứu mới Fire Arrows (Beast Pen, ô kỹ năng 3, 150 vàng): bolt bốc cháy, đơn vị trúng đòn bị đốt 5 giây (cơ chế cháy của mũi tên có sẵn); đòn nổ lên công trình mạnh hơn 50% (`BuildingServerEvents.onExplosion`, `RoceTech.fireArrows`).
- Cân lại Provoker: sát thương nền 2,9 → 3,5 (nhớ đang cưỡi ngựa được cộng thêm +2, nên mỗi phát thật là 5,5), tốc độ bắn 0,667 → 0,6 đòn/giây, DPS một mục tiêu 3,3 giữ nguyên (xuyên là phần thưởng thêm). Giá 45 thức ăn + 60 gỗ → 55 thức ăn + 80 gỗ. Máu 55, giáp 2, tầm 20 không đổi.
- Giá nằm trong config: file config cũ giữ giá cũ cho đến khi xóa dòng giá Mounted Crossbowman. Nghiên cứu mới cũng tự thêm dòng config.
- Test mới (GameTest): `provokerBoltPiercesOneExtraTarget` (hai Militia xếp hàng, người đứng sau phải mất máu nhưng ít hơn người đứng trước), `provokerFireArrowsBurnAndHitBuildings` (không có nghiên cứu thì không kích hoạt; có nghiên cứu thì đòn nổ lên Outpost mạnh hơn và mục tiêu bị cháy). JUnit `RoceContentTest` kiểm tra nghiên cứu mới được nối đủ (ProductionItems, giá, config, lang, Beast Pen).
- Chưa chơi thử: cảm giác bắn xuyên, hiệu ứng mũi tên lửa, biểu tượng nghiên cứu (đang dùng ảnh Flint and Steel tạm).
- Sửa bảng giá trong `RoceContentTest.villagerUnitCostsMatchTheBalanceTable` cho khớp các đợt cân bằng giá vừa rồi (bảng cũ còn giá trước đó nên Build báo đỏ từ đợt cân bằng đầu; GameTest không bị ảnh hưởng).

## ron-core — Camel Rider (Illager) trở lại kiểu Knight: người cưỡi + lạc đà thật
- Hoàn tác đợt "một thực thể rộng": Camel Rider lại là Vindicator ngồi trên một con lạc đà thật (`RoceMounts.camel`), giống Knight (Villager) ngồi trên ngựa. Lý do: người chơi báo Knight không còn xoay vòng nữa (nhờ sửa điều hướng và mount), nên không cần giữ thực thể đơn.
- Giữ nguyên chỉ số mới (80 máu, 6,0 x 0,5, giáp 2, giá 125 thức ăn + 70 vàng). Bỏ lệch hình (RIDER_LIFT, camel vẽ giả) và offset chân dung đã thêm cho thực thể đơn. Các test ngựa/lạc đà trở về kiểm tra có vật cưỡi thật.
- Chưa chơi thử Camel Rider có xoay hay không; GameTest `camelRiderStaysCalmAtNight`, `camelRiderDetoursWithChangingOrders`, `camelRiderCrossesStepsWithRtsPaths` là chỗ kiểm tra.

## ron-core — Gyrodyne (Villager) bắn công trình trật nhiều block: sửa công thức ngắm
- Nguyên nhân: `RoceShell.launchSlope` (độ dốc ngắm của mọi đạn siege) chỉ thử độ dốc từ 0 trở lên và với mục tiêu xa ≥ 10 block còn ép tối thiểu 0,22, nên đạn luôn bay chếch lên. Gyrodyne bay cao bắn xuống công trình thấp hơn nhiều block thì đạn bay vọt qua mục tiêu 10–20 block; các đơn vị mặt đất bắn cùng tầm cao cũng vọt khoảng 6 block (ví dụ cách 20 block: ngắm 0,22 thay vì ~0,165).
- Sửa: thử độ dốc từ -1 đến 1 và chọn độ dốc thấp nhất để đạn đúng độ cao mục tiêu khi bay đủ khoảng cách (nội suy trong tick). Mô phỏng ngoài repo: sai số còn dưới 0,1 block cho mọi trường hợp thử (tốc độ 1,1 / 1,4 / 1,6 / 2,8, mục tiêu cao hơn hoặc thấp hơn tới 10 block).
- Ảnh hưởng chung: Bombard Cannon, Rocket Soldier, Boomhand Gunner (Villager), Mounted Catapult (Illager), Corpse Wagon, Acid Thrower (Horde), Gilded Tusker (Nether) cũng dùng công thức này nên cùng trúng chính xác hơn. Đổi lại đạn bay thẳng hơn, không còn vòng cung cao (trước đây vòng cung cao chỉ là hệ quả của lỗi ngắm), nên có thể va vào vật cản trước mặt sớm hơn.
- Test mới (GameTest): `siegeAimHitsTargetsAboveAndBelow` (độ cao đạn đúng bằng độ cao mục tiêu khi đến nơi, với nhiều khoảng cách, tốc độ và chênh cao). Chưa chơi thử trong game.

## ron-core — Central Portal, Basic Portal và Military Portal (Nether) về mẫu khối gốc RoN
- Đổi lại mẫu khối (schematic) của Central Portal, Basic Portal (cha của Civilian Portal) và Military Portal từ bản chuyển từ mod cũ (`roce_central_portal`, `roce_portal_basic`, `roce_portal_military`) về bản gốc RoN (`central_portal`, `portal_basic`, `portal_military`). Civilian Portal vốn đã dùng mẫu gốc `portal_civilian`; lý do gộp: Basic Portal (mẫu cũ, không có khối không khí) được nâng cấp thành Civilian Portal (mẫu RoN) nên hai bản trộn lẫn khi nâng cấp và để lại khối thừa. Theo báo cáo người chơi, Civilian Portal bị lẫn khối của mod cũ và trông như có dung nham chảy; nguyên nhân dung nham chưa tìm được trong log, chưa chơi thử sau khi đổi.
- Giữ nguyên phần chức năng đã thêm: Central Portal vẫn có 3 nghiên cứu Charred Axes / Gilded Picks / Nether Housing, Military Portal vẫn ra Gilded Tusker và Lava Tank (nếu bỏ thì các đơn vị và nghiên cứu này không còn chỗ làm).
- Các file `roce_*portal*.nbt` vẫn nằm trong repo nhưng không dùng nữa (không xóa).

## ron-core — Piglin Tarkan (Nether), Nether Stable, siege weapon của Nether chuyển sang Bastion
- Đính chính: Headhunter (Nether) là đơn vị tầm xa (ném trident, tầm 14), không phải cận chiến như mình nói nhầm trước đó. Cận chiến Nether là Brute, Marauder, Hoglin, Wither Skeleton, Magma Cube.
- Đơn vị mới Piglin Tarkan (Nether): Piglin cầm khiên và đuốc cưỡi Ember Hoglin, model Blockbench do người dùng đưa (`tools/art_nether/piglin_tarkan/`, chuyển bằng `tools/gen_bbmodel_entity.py` ra `models/entity/roce/piglin_tarkan.json` và `textures/entities/roce/piglin_tarkan.png`, clip `gallop` và `torch_strike`; icon `textures/mobheads/roce_piglin_tarkan.png` làm từ đầu Piglin bằng `tools/roce_bbicon.py`). Là MỘT thực thể rộng (1,4 x 2,5), người cưỡi và Hoglin chỉ để vẽ, nên mọi lệnh RTS chạy trên một thân (cùng kiểu Camel Rider đã sửa xoay). Chạy trên lớp `RoceVillagerSoldier` như Gilded Tusker; không phải HoglinUnit nên không bị Headhunter cưỡi hay Piglin Merchant chuyển đổi.
- Chỉ số: 80 máu, 6,0 sát thương x 0,5 đòn/giây, giáp 3, giảm 15% sát thương tầm xa (khiên), tốc độ 0,34 (nhanh hơn Hoglin 0,31). Đuốc đốt mục tiêu 3 giây mỗi đòn trúng. Giá 150 thức ăn + 90 vàng (240 tổng, ~8,2 điểm sức mạnh theo công thức cân bằng, ngang mức kỵ binh nặng; trong config, người có file config cũ không bị ảnh hưởng vì đây là dòng mới). Chưa chơi thử, chưa cân trong trận.
- Hoglin Stables đổi tên hiển thị thành Nether Stable (ID nội bộ `hoglin_stables` giữ nguyên, save cũ không hỏng; chữ "Requires Hoglin Stables" trong tooltip cũng đổi). Nether Stable giờ huấn luyện Piglin Tarkan (ô 1), nghiên cứu Hoglin Cavalry và Fungus Feed lùi sang ô 2 và 3.
- Gilded Tusker và Lava Tank (siege Nether) chuyển từ Military Portal sang Bastion (ô 4 và 5, sau ba nghiên cứu). Ghast vẫn ở Military Portal (đơn vị gốc RoN). Cần xây Bastion để ra siege.
- Test mới (GameTest): `piglinTarkanFightsAndBurns` (đúng phe Nether, một thực thể rộng, đánh chết/gây sát thương và đốt mục tiêu), `piglinTarkanCrossesStepsWithRtsPaths` (đi qua bậc thang bằng đường RTS, không xoay vòng). JUnit `RoceContentTest` cập nhật: Tarkan trong bảng giá, model, texture, tooltip, phe Nether; Bastion có siege, Military Portal không còn.

## ron-core — Viết lại mô tả (tooltip) của các công trình trong menu xây: ghi rõ huấn luyện và nghiên cứu gì
- Cập nhật mô tả của 36 công trình theo đúng chức năng hiện tại, mỗi cái ghi rõ "Trains: ..." (đơn vị huấn luyện) và "Researches: ..." (nghiên cứu), kèm dòng "Requires ..." đúng điều kiện thật trong code:
  - Villager: Town Center, Storage Pit (Oak Stockpile), Governor Center, Barracks, Blacksmith, Stable, War Workshop, Academy (Library), Castle.
  - Illager: Great Tent, Storage Pit (Illager Stockpile), War Camp, Forge Tent, Beast Pen (thêm Fire Arrows), Siege Camp (thêm War Wagon), Shaman Hut, Woodland Mansion.
  - Horde: Mausoleum, Spruce Stockpile, Graveyard (thêm Chainhook Brute, Stray Goat, Husk/Drowned/Stray/Bogged mở ở Laboratory), Dungeon (bỏ "Wraiths" cũ), Crypt, Swamp Nest (thêm Poison Spider), Blight Forge (thêm Acid Thrower, Plague Cloud), Bone Pit, Witch Hut, Laboratory, Stronghold (bỏ "wardens" cũ, ghi Bonecrack Crawler và Flittermass Swarm; điều kiện ghi theo thực tế là Laboratory + Dungeon + Swamp Nest vì Spider Lair và Slime Pit không còn trong menu).
  - Nether: Central Portal, Basic Portal (ghi rõ ba hướng nâng cấp Civilian / Military / Transport và Military Portal ra những đơn vị nào), Bastion (Gilded Tusker, Lava Tank, ba nghiên cứu), Nether Stable (Piglin Tarkan, Hoglin Cavalry, Fungus Feed), Flame Sanctuary, Wither Shrine, Basalt Springs (Piglin Doctor), Fortress.
- Chỉ đổi chữ hiển thị và số dòng tooltip trong code (các dòng có tham số %d như tầm đêm của Mausoleum/Stronghold, sức chứa garrison của Castle/Bastion/Fortress được giữ nguyên biểu thức). ID nội bộ không đổi. Chỉ sửa `en_us.json`; các ngôn ngữ khác vẫn theo bản cũ (khóa tooltip đã đánh số lại nên người chơi ngôn ngữ khác có thể thấy dòng cũ lệch chỗ; dự án đang dùng tiếng Anh).
- Không đụng: cầu, nông trại, nhà dân, Watch Tower, Outpost, Illager Tent, Loot Market, War Depot, Iron Golem building, Beacon và các công trình trung lập (không huấn luyện gì, mô tả vẫn đúng).
- Test mới (JUnit `RoceContentTest.buildingDescriptionsExistAndNameWhatTheyTrain`): mọi khóa `buildings.reignofnether.*.tooltipN` mà code công trình gọi đều có trong lang, và các công trình chính nhắc đúng tên đơn vị/nghiên cứu chúng huấn luyện (Bastion có Gilded Tusker và Lava Tank, Nether Stable có Piglin Tarkan, Beast Pen có Fire Arrows, Siege Camp có War Wagon, Graveyard có Chainhook Brute, ...).
- Chưa xem lại trong game: độ dài dòng tooltip có thể tràn khung ở vài công trình có nhiều dòng (Basic Portal 9 dòng, Laboratory).

## ron-core — Beast Pen (Illager) đổi tên hiển thị thành Rider Pen
- Chỉ đổi tên hiển thị (lang `buildings.reignofnether.beast_pen` và `BeastPen.buildingName`), ID nội bộ `beast_pen` giữ nguyên nên save cũ không hỏng; mô tả đã viết ở đợt trước (Mounted Crossbowman, Camel Rider, Fire Arrows) không đổi. Chưa chơi thử.
- Chainhook Brute (Horde) trong code đang huấn luyện ở Graveyard (ô 4), không phải Crypt; Crypt chỉ ra Phantom. Mô tả giữ đúng code; nếu muốn chuyển sang Crypt thì cần đổi riêng.

## ron-core — Chainhook Brute (Horde) chuyển từ Graveyard sang Crypt
- Chainhook Brute (ID `zombie_brute`) giờ huấn luyện ở Crypt (ô 2, sau Phantom), không còn ở Graveyard. Graveyard còn Zombie, Skeleton, Stray Goat (cộng Husk/Drowned/Stray/Bogged mở ở Laboratory) và nghiên cứu Overflowing Graveyard. Giá, chỉ số, model không đổi.
- Mô tả Crypt và Graveyard cập nhật. JUnit `RoceContentTest` cập nhật: Crypt phải có Phantom + Chainhook Brute, Graveyard không được có Chainhook Brute, test mô tả công trình đổi theo.
- Lưu ý: Crypt phải có sẵn Graveyard mới xây được. Chưa chơi thử vị trí lính xuất hiện quanh Crypt (đơn vị đi bộ ra từ công trình dùng cho Phantom bay); AI Horde (`AiBrain`) không đổi, chưa kiểm xem nó có tự ra Chainhook Brute không.

## ron-core — Giáp Musketeer (Villager) đỏ dù đội mình xanh: giáp theo màu hiển thị
- Nguyên nhân (suy ra từ code, log không có lỗi liên quan): giáp Oath (Swordman, Musketeer, Knight, Field Medic, Rocket Soldier, Raider, Provoker) và áo Knight chọn màu theo màu người chơi nội bộ (`PlayerColors.getPlayerColorId`), trong khi vòng đội, công trình và minimap theo màu HIỂN THỊ (`getPlayerDisplayColorHex`, mặc định là "màu liên minh": mình xanh lá, đồng minh xanh dương, địch đỏ). Người chơi có màu nội bộ đỏ nhưng thấy đội mình xanh thì giáp vẫn đỏ.
- Sửa: giáp và áo Knight chọn bộ texture (xanh dương / đỏ / xanh lá / tím) theo màu hiển thị, qua lớp mới `roce/RoceTeamColor` (phân loại theo sắc độ, màu xám/trắng dùng bộ xanh dương mặc định; Knight không có màu đội vẫn giữ áo dân thường). Chỉ có 4 bộ texture nên các màu khác (cam, vàng, hồng...) chọn bộ gần nhất.
- Test mới (JUnit `RoceTeamColorTest`): các màu người chơi và màu liên minh mặc định ra đúng bộ giáp. Chưa chơi thử; nếu vẫn đỏ thì cho mình biết đang bật chế độ "player colors" hay "alliance colors" (nút toggle trên minimap lớn) và màu người chơi của bạn.

## ron-core — Quặng (ore) và gỗ cho nhiều hơn mỗi khối khai thác
- Người chơi thấy ore rồi đến gỗ cạn quá nhanh. Tăng lượng nhận mỗi khối (không đổi tốc độ khai thác, nên thợ không phải đi thêm): ore x1,3, gỗ x1,2. Hằng `ResourceSources.ORE_YIELD_PERCENT = 130` và `WOOD_YIELD_PERCENT = 120`; số gốc RoN trong danh sách giữ nguyên, hàm `ore()` / `wood()` nhân vào.
- Ore (đơn vị là vàng/"ore" của game): Tier 1 50 → 65, Tier 2 65 → 85, Tier 3 (vàng, emerald) 80 → 104, Tier 4 (kim cương) 100 → 130; Nether Tier 1..4: 60 → 78, 78 → 101, 96 → 125, 120 → 156. Gỗ: log và roots 15 → 18, stem Nether 17 → 20. Không đổi: đá, thạch nhũ, sapling, lá, dây leo, thức ăn.
- Mọi phe dùng chung bảng này (Slave, Zombie worker, Grunt, Villager đều được lợi), và lượng nhận khi thợ nộp kho cũng theo cùng giá trị (HUD, Storage Pit, Portal). Không đụng giá đơn vị. Tay thợ giờ đầy nhanh hơn một chút nên Heavy Satchels / Resource Capacity vẫn có ích.
- Test mới (GameTest): `gatheredBlocksGiveBoostedOreAndWood` (vàng 104, than 65, sắt 85, kim cương 130, nether gold 101, ancient debris 156, log 18, stem 20, lá vẫn 1). Chưa chơi thử cảm giác cân bằng, nếu thấy dư hoặc vẫn thiếu thì đổi hai hằng trên.

## ron-core — Điều tra test Knight (`knightCrossesStepsWithRtsPaths`) hay không qua: lỗi nằm ở địa hình của test, không phải Knight xoay
- Kết quả điều tra: Knight KHÔNG xoay trong lần hỏng. Quỹ đạo ghi lại (thêm vào thông báo lỗi của test) cho thấy Knight đến đích đúng lúc (tick 440, vị trí 26,3 x 20,5, đích 26 x 20), lệnh đi xong (không còn move target, không còn goal nào chạy), rồi con ngựa bò dần +1 block theo trục z mỗi ~120 tick (các đường đi một nút) tới z 26,3, cách đích 6 block, và test báo "dừng cách đích". Cả ba lần hỏng có cùng điểm cuối. Tổng góc xoay ~1.300–1.450° chỉ là cộng dồn cả hành trình (ngưỡng spin là 3000°).
- Nguyên nhân gần nhất: `flat()` chỉ trải cỏ cho x, z < 24, nhưng đích g1/g3 nằm ở x = 26, ngoài sân. Ngoài sân nền thấp hơn một block, nên đích trôi cao hơn mặt đất một block; sau khi đến nơi, ngựa lại bò đi chỗ khác. Chưa tìm ra chính xác thành phần nào tạo các đường đi một nút sau khi đã đến đích (move goal của lính đã rỗng; hướng nghi vấn là điều hướng của chính con ngựa); đây là hành vi nhẹ khi đích lơ lửng và không phải lỗi người chơi đã báo.
- Sửa: test (`mountedSteps`) trải thêm cỏ dưới các đích (x 24–33, z 24–33) để đích nằm cùng mặt với phần còn lại. Sau sửa, GameTest chạy 3 lần: 2 lần "All 48 required tests passed", 1 lần chỉ hỏng `raiderThrowsTorchesAtBuilding` (test hay chập chờn đã biết). Trước sửa, trên cùng mã, Knight hỏng 3 trong 3 lần vì cùng triệu chứng nên mình coi nguyên nhân đã đúng. Cũng ghi thêm vào thông báo lỗi quỹ đạo tick-by-tick (đích, goal đang chạy, nút đường) cho các lần sau.
- Còn mở: Piglin Tarkan `piglinTarkanCrossesStepsWithRtsPaths` và Knight `knightDetoursWithChangingOrders` đã hỏng một lần trong cùng đợt (Tarkan kẹt ở bậc đá, Knight kẹt ở đường vòng) nhưng qua trong các lần chạy khác; nếu chúng hỏng lại thì điều tra riêng.

## ron-core — Bỏ log chẩn đoán đặt công trình `[GroundDebug]`
- Xóa hàm `logGroundDebug` (và hai chỗ gọi) trong `BuildingValidators`: không còn dòng `[GroundDebug]` trong `latest.log` hay khung chat khi đặt công trình báo "ground not flat". Hành vi kiểm tra đặt công trình không đổi; thông báo lỗi người chơi vẫn hiện như cũ.

## ron-core — +100 tài nguyên khởi đầu và +100 mỗi khối gỗ / quặng
- Tài nguyên khởi đầu (người chơi thường): thức ăn 150 → 250, gỗ 500 → 600, ore 300 → 400 (`ResourcesServerEvents.STARTING_*`). Emerald vẫn 0. Không đổi: chế độ tutorial, sandbox (999999) và kịch bản (tự đặt số).
- Mỗi khối gỗ và ore khai thác được cộng thêm 100 sau hệ số x1,3 (ore) / x1,2 (gỗ) của đợt trước (`ResourceSources.BLOCK_BONUS = 100`), ở mọi nguồn có khối: log, roots, stem Nether, lá, dây leo, thạch nhũ, than/sắt/đồng/lapis/redstone, vàng/emerald ore, kim cương và 4 bậc ore Nether. Ví dụ log 118, stem Nether 120, vàng 204, kim cương 230, ancient debris 256, lá/dây leo 101. Nguồn chỉ là vật phẩm (stick, sapling, đá, emerald) và thức ăn không đổi. Lượng nộp ở Storage Pit / Portal / HUD đều theo cùng giá trị.
- Lưu ý cân bằng: lá và dây leo mất 8 tick mỗi khối nhưng cho 101 gỗ, nên chặt lá nhanh hơn chặt cây nhiều lần; nếu không muốn vậy thì bỏ bonus ở hai nguồn này. Đây là mức rất cao (gần như quy về chế độ thử nghiệm); chỉnh bằng `BLOCK_BONUS` và `STARTING_*`.
- Test: `gatheredBlocksGiveBoostedOreAndWood` cập nhật số mới (vàng 204, than 165, sắt 185, kim cương 230, nether gold 201, ancient debris 256, log 118, stem 120, lá 101) và kiểm thêm tài nguyên khởi đầu 250 / 600 / 400. Chưa chơi thử.

## ron-core — Chọn 1 Knight hiện 2 icon trong khung chọn
- Nguyên nhân (suy ra từ code và ảnh chụp, log không có lỗi liên quan): Knight, Camel Rider và Mounted Crossbowman gồm hai thực thể (người cưỡi là Unit, ngựa/lạc đà là vật cưỡi thường). Khi quét chuột hoặc kéo khung chọn, cả người cưỡi lẫn con ngựa đều được thêm vào, và `rocePickRider` đổi con ngựa thành người cưỡi, nên cùng một Knight bị thêm hai lần vào `selectedUnits` / `preselectedUnits`, khung chọn vẽ hai icon.
- Sửa: `addPreselectedUnit`, `addSelectedUnit` và `addSelectedUnitNoSort` (`UnitClientEvents`) bỏ qua đơn vị đã có trong danh sách (so theo id thực thể). Chỉ là phần client (HUD), không có GameTest cho phần này; chưa chơi thử. Kiểm khi chơi: chọn 1 Knight / Camel Rider / Mounted Crossbowman ra đúng 1 icon, kéo khung nhiều kỵ binh ra đúng số lượng, điều khiển và nhóm phím số vẫn chạy.

## ron-core — Nhịp lên tier: khai thác về 80% RoN, giữ +100 khởi đầu, giảm giá công trình chốt tier
- Người chơi nhận ra RoN phá khối ngay khi thợ gom xong (mỗi cây, mỗi mạch quặng chỉ dùng một lần) nên cạn là đúng thiết kế; bỏ hai đợt tăng khai thác trước (x1,3 / x1,2 và +100 mỗi khối).
- Lượng mỗi khối gỗ và ore: 80% giá trị RoN (`ORE_YIELD_PERCENT` = `WOOD_YIELD_PERCENT` = 80, `BLOCK_BONUS` = 0). Người dùng nói "trừ đúng 20"; vì log gốc chỉ là 15 nên trừ thẳng 20 sẽ ra số âm, mình hiểu là giảm 20% (nếu muốn khác thì nói). Ví dụ: log 15 → 12, stem Nether 17 → 14, than 50 → 40, sắt 65 → 52, vàng/emerald ore 80 → 64, kim cương 100 → 80, nether gold 78 → 62, ancient debris 120 → 96; lá, dây leo, thạch nhũ vẫn 1 (làm tròn). Stick, sapling, đá, emerald dạng vật phẩm và thức ăn không đổi.
- Giữ +100 thức ăn / gỗ / ore lúc bắt đầu (250 / 600 / 400).
- Giảm 20% giá công trình chốt tier (config `BuildingCosts`): Castle, Woodland Mansion, Stronghold, Fortress từ 400 gỗ + 300 ore xuống 320 + 240; Academy (Library) và Shaman Hut từ 275 + 125 xuống 220 + 100. Lưu ý: file config đã tạo trước đó giữ giá cũ cho đến khi xóa dòng giá tương ứng.
- Test (GameTest): `gatheredBlocksGiveBoostedOreAndWood` cập nhật theo số mới (tên test giữ nguyên) và vẫn kiểm tài nguyên khởi đầu 250 / 600 / 400. Chưa chơi thử nhịp lên tier.

## ron-core — Đính chính về test kỵ binh đi qua bậc thang
- Sau khi trải cỏ dưới đích, Knight qua nhiều lần liên tiếp, nhưng ở lần chạy GameTest của đợt giảm khai thác thì `camelRiderCrossesStepsWithRtsPaths` hỏng với cùng kiểu: lạc đà đến đích (tick 440), lệnh xong, không còn đường đi và không còn goal, rồi tự trôi đều tốc độ 0,06 theo trục x từ x=26,7 tới 32,0 (mép bãi cỏ) và dừng. Vậy nguyên nhân "đích lơ lửng ngoài sân" mình nêu trước đó chỉ là một phần: có một lực đẩy đều lên vật cưỡi sau khi đã đến nơi, chưa tìm ra nguồn (không phải đường đi, không phải goal của lính; nghi vấn là điều khiển của chính con vật cưỡi hoặc lực đẩy từ thực thể khác). Test này vẫn hay chập chờn; chưa có báo cáo lỗi tương ứng trong game.
- Cùng lần chạy đó `corpsewagonshellsfoe` hỏng (hay chập chờn đã biết, mục tiêu là một Camel Rider còn sót lại từ test khác); các test còn lại qua, gồm test lượng khai thác mới.

## ron-core — Ngựa/lạc đà đã tới đích vẫn trượt đều ~0.056 khối/tick: phanh khi đứng yên + ghi nhật ký
- Dữ liệu từ GameTest `knight/camelRiderCrossesStepsWithRtsPaths` (chạy chập chờn): sau khi tới đích, không còn path, MoveControl không có đích, `zza`/`xxa` của ngựa lẫn người cưỡi đều 0, không có thực thể nào quanh đó, mà ngựa vẫn mang tốc độ ngang không đổi ~0.056 (Camel) cho tới khi hết cỏ. Mod không có đoạn nào tự ghi tốc độ đó (đã grep `setDeltaMovement`/`moveTo`/`push`), nên chưa rõ nguồn.
- `RoceMounts.brakeIdle` (gọi trong `keepHeading` khi đơn vị rảnh: không mục tiêu, không đích di chuyển, path xong): nếu ngựa đứng trên đất và tốc độ ngang > 0.02 thì đặt về 0, đếm `idleBrakes`, và cứ 100 tick ghi một dòng `[MountIdlePush]` (delta, số lần phanh liên tiếp, wanted, ô đứng). Số lần phanh liên tiếp lớn nghĩa là có nguồn đẩy mỗi tick; nhỏ nghĩa là chỉ là quán tính cũ.
- Thông báo lỗi của test bậc thang cưỡi thêm `idleBrakes` và dòng phanh cuối. Chưa chơi thử trong game; kết quả GameTest ghi ở lượt sau.
- Kết quả CI (commit a4eee84): Build xanh; 4 lần GameTest: 3 lần "All 48 required tests passed", 1 lần chỉ hỏng `raiderthrowstorchesatbuilding` (chập chờn đã biết). Cả Knight, Camel Rider (và các test bậc thang cưỡi khác) đều qua. Dòng `[MountIdlePush]` chỉ xuất hiện với tốc độ 0.05–0.07 ngay lúc vừa tới đích (một lần mỗi đơn vị trong log), nên có vẻ là quán tính/tốc độ còn sót, không phải lực đẩy mỗi tick; nguồn chính xác vẫn chưa xác định, phanh khi rảnh là cách chữa.

## ron-core — Gỡ phần ghi vết chẩn đoán khỏi test bậc thang cưỡi
- Xóa hai bộ ghi vết tạm (`trace`, `drift`) trong `mountedSteps` (`RoceGameTests`), vì lực trượt đã được phanh xử lý. Giữ `spinLog` cũ; thông báo lỗi vẫn kèm số lần phanh `idleBrakes` và dòng phanh cuối. Logic test không đổi.

## ron-core — Logo Rise of Cubic Empire ở màn hình chính và danh sách mod
- Màn hình chính: `assets/minecraft/textures/gui/title/minecraft.png` (trước là logo Reign of Nether) thay bằng logo "Rise of Cubic Empire", 1980×660 (đúng tỉ lệ 3:1 của khung 330×110 mà `TitleScreenMixin` vẽ), logo thu nhỏ vào phần trên để dòng "RTS IN MINECRAFT" (`edition.png`) vẫn nằm dưới logo như cũ. Không đổi code.
- Danh sách mod (Forge): thêm `logo.png` (1000 px rộng) ở gốc jar, `mods.toml` đặt `logoFile="logo.png"` (trước trỏ tới `examplemod.png` không tồn tại).
- Chưa chơi thử: cần nhìn trong game xem logo có đè lên nút hay dòng "RTS IN MINECRAFT" không. CI chỉ kiểm Build.

## ron-core — Số phiên bản riêng: 0.1.0-beta.1
- `build.gradle` `version` và `ReignOfNether.VERSION_STRING` đổi từ `1.5.1e` (số của Reign of Nether) sang `0.1.0-beta.1`; jar thành `reignofnether-0.1.0-beta.1.jar`. Mod id vẫn `reignofnether`.
- Dòng phiên bản góc trái dưới màn hình chính đổi từ "Reign of Nether 1.5.1e" sang "Rise of Cubic Empire 0.1.0-beta.1".
- Tên file config có kèm `VERSION_STRING` (`reignofnether-common-<phiên bản>.toml`, `reignofnether-client-<phiên bản>.toml`) nên bản này tạo file config mới: người đang có file `...-1.5.1e.toml` sẽ mất chỉnh sửa config cũ nhưng nhận giá/khai thác mặc định mới (kể cả giá công trình chốt tier đã giảm). File cũ vẫn nằm đó, xóa được.
- Chưa chơi thử trong game; CI chỉ kiểm Build.

## ron-core — Outpost (Illager): lính garrison rơi xuống chân tháp (đã tìm ra, sửa)
- Báo cáo: lính vào garrison Outpost (Illager) rồi lại rơi xuống dưới chân.
- Nguyên nhân (GameTest `outpostGarrisonStaysOnPlatform` tái hiện, log đo khối thật): khối công trình được đặt cao hơn `originPos` một tầng (tầng y=0 của schematic nằm ở origin+1; min corner y = +1), nên sàn ván spruce của `roce_watch_tower_nomad` (schematic y=9) nằm ở origin+10, mặt sàn ở y=11. `Outpost.getEntryPosition` dịch lính tới (2,10,2), tức là NGAY TRONG khối ván sàn (và đúng ở chỗ trước đây là lỗ thang): lính kẹt trong khối rồi tụt xuống giếng thang và ra ngoài. Lần "lấp lỗ thang" trước chỉ đổi khối, không sửa điểm vào nên không hết lỗi.
- Sửa: điểm vào của Outpost thành (2,11,2) (đứng trên mặt sàn). Điểm ra (2,1,2) giữ nguyên (ô không khí ở chân tháp). Watchtower (Villager) dùng (2,11,2) cho sàn ở cùng độ cao nên đã đúng. Fortified Outpost (không còn trong menu) và các công trình garrison khác chưa kiểm.
- Test: `outpostGarrisonStaysOnPlatform` giờ yêu cầu những lính đã vào garrison (ít nhất 2 trong 3: 2 Pillager, 1 Vindicator; lính bị kéo đi đánh đơn vị lạc của test khác thì không tính) còn ở độ cao mặt sàn (+11) sau 600 tick; thông báo lỗi kèm vị trí từng lính theo thời gian và các khối trong cột giữa tháp. Chưa chơi thử trong game.

## ron-core — Điểm vào / ra garrison của mọi công trình: sửa 3 chỗ sai
- GameTest `garrisonEntryAndExitCellsAreStandable` dựng khối thật của 8 công trình có garrison trong menu (Outpost, Watchtower, Guard Tower, Castle, Stronghold, Dark Watchtower, Bastion, Fortress); mỗi điểm vào phải trống chân + đầu và có nền rắn ngay dưới, mỗi điểm ra phải trống chân + đầu và có nền trong 2 ô dưới. Lưu ý quan trọng: `BuildingBlockData.fillCentreHole` lấp lỗ giữa sàn tầng 0 của các schematic `roce_*`, và khối đặt cao hơn gốc một tầng, nên đo bằng schematic thô sẽ sai; phải đo trên khối thật.
- Ba chỗ sai tìm được và đã sửa:
  - Outpost (Illager) điểm ra: nằm trong khối cobblestone lấp lỗ giữa sàn. Chuyển ra lối vào phía nam, ngay cạnh thang (2,2,4).
  - Guard Tower (Villager) điểm vào: nằm trong cột tường gạch bùn giữa sàn. Chuyển sang ô kế bên (3,12,2) trên sàn.
  - Bastion (Nether) điểm ra: nằm trong khối blackstone của chân tường. Chuyển ra ngoài tường phía trước (4,1,1), đứng trên mặt đất.
- Không đổi: Watchtower, Castle, Stronghold, Dark Watchtower, Bastion điểm vào, Fortress đều đạt. Fortified Outpost (Illager, đã gỡ khỏi menu) điểm vào nằm trong cửa sập; chưa sửa vì công trình này không còn xây được, có save cũ mới gặp.
- Chưa chơi thử trong game.

## ron-core — Bảng khối đã dùng theo phe (tài liệu)
- Thêm `docs/FACTION_BLOCKS.md`: với mỗi phe (Villager, Illager, The Horde, Nether), bảng công trình trong menu với icon, khối chân dung và khối khởi đầu; danh sách trùng lặp (trong cùng phe chỉ còn Nether: Wither Shrine và War Depot cùng icon `gilded_blackstone`; giữa các phe thì chấp nhận) và ghi chú các bước khi thêm phe mới.
- Bảng lập bằng script đọc code (`Buildings.java`, `Factions.java`, các lớp công trình), không đổi code game; chưa tự kiểm với hình ảnh trong game.

## ron-core — Ghi công Nova Studio và cách làm mod
- `mods.toml` (`credits`, `authors`) và `CREDITS.md` (thêm mục "Rise of Cubic Empire team" ở đầu, giữ nguyên toàn bộ ghi công cũ; lần commit đầu mình lỡ ghi đè cả file, đã khôi phục) ghi: công trình Illager, model đơn vị và model vũ khí do Nova Studio (Vietnam) làm; thiết kế và định hướng do RulerVN2; code viết với sự hỗ trợ của AI (Claude) và được kiểm bằng test tự động; mod nền Reign of Nether (SoLegendary, Goodbird, GPL-3.0).
- Phạm vi ghi theo đúng lời người dùng ("công trình của Illager mới, và các model đơn vị, vũ khí theo sau"), ở mức nhóm; chưa liệt kê từng đơn vị hay công trình cụ thể. Chưa có xác nhận bằng văn bản từ Nova Studio trong repo (người dùng tự lo).

## ron-core — Đính chính ghi công: The Horde và Nova Studio được thuê
- Theo lời người dùng: công trình The Horde là công trình Reign of Nether kết hợp bản dựng lại của Nova Studio; Nova Studio do người dùng thuê. `CREDITS.md` (mục "Rise of Cubic Empire team", câu cũ "Human / Nomad / The Horde ... không lấy từ tác giả ngoài" đã ghi là lỗi thời, và dòng Pack1-3) và `credits` trong `mods.toml` cập nhật theo.
- Còn mâu thuẫn trong `CREDITS.md` mà mình chưa tự sửa vì không biết sự thật: phần Pack1-3 ghi "người dùng mua gói, đồng ý dùng miễn phí, không có điều khoản bằng văn bản", còn lời mới là "thuê làm". Cần người dùng chốt hai việc có phải cùng một thỏa thuận hay không, và xin Nova Studio xác nhận bằng văn bản.

## ron-core — Chốt thỏa thuận Nova Studio
- Người dùng đính chính: mua dịch vụ, Nova Studio làm hộ, người dùng được dùng thoải mái theo điều khoản của họ; Pack1-3 và các việc sau là cùng một thỏa thuận thuê. `CREDITS.md` (dòng Pack1-3) sửa theo, bỏ cách nói "mua gói" và "không có điều khoản bằng văn bản". Vẫn nên giữ tin nhắn xác nhận của Nova Studio.

## ron-core — Lava Tank (Nether) thay bằng bản redesign của @Hieu02 (Nova Studio)
- Thay model AI cũ bằng `Lava_Tank_V2.bbmodel` ("Lava Tank II - Ashmaw", @Hieu02, Nova Studio): 391 khối, 8 nhóm (body, 4 bánh, h_head, canon, tag_), hai clip `roll` (bánh, lặp) và `fire` (nòng giật, một lần). Tạo lại `models/entity/roce/lava_tank.json` và `textures/entities/roce/lava_tank.png` bằng `tools/gen_bbmodel_entity.py`, vẽ lại icon `mobheads/roce_lava_tank.png` bằng `tools/roce_bbicon.py`. Xóa file nguồn AI cũ trong `tools/art_nether/lava_tank/`, thêm `Lava_Tank_V2.bbmodel`.
- Code: renderer của Lava Tank đổi `Kind.STATIC` thành `Kind.WAGON` (đã có sẵn nhánh `fire` khi đánh, `roll` khi chạy). Kích thước hiển thị giữ `scale 0.42`: model mới rộng 71, cao 56, dài 90 đơn vị (cũ 71 / 54 / 115), nên gần như cùng cỡ nhưng ngắn hơn.
- Credit: `CREDITS.md` mục Lava Tank viết lại, ghi rõ thỏa thuận bằng lời, không có tin nhắn (theo lời người dùng).
- Chưa chơi thử trong game: cần nhìn xem bánh có quay khi chạy, nòng có giật khi bắn, không bị lệch hay chìm đất, icon trong menu và khung chọn.

## ron-core — Icon Mounted Catapult (Illager) của @Hieu02
- Thay `textures/mobheads/roce_mounted_catapult.png` (32x32, nền trong, người cưỡi ngựa kéo máy bắn đá) bằng icon @Hieu02 (Nova Studio) gửi qua người dùng. Giữ nguyên kích thước 32x32 vì thư mục `mobheads` đã có nhiều icon không phải 64x64 và game tự co. Bản cũ là hình khối đơn giản (nguồn gốc không rõ trong repo).
- Ghi công trong `CREDITS.md` (mục mới "Mounted Catapult icon"). Chưa nhìn trong game: cần xem icon trong menu huấn luyện và khung chọn có rõ và không bị méo.

## ron-core — Bonecrack Crawler và Flittermass Swarm (The Horde) bản mới của Nova Studio
- Thay model của hai quái giới hạn của The Horde (huấn luyện ở Stronghold) bằng bản redesign của Nova Studio (gói `The_Horde_Monsters_V2.zip`). Sinh lại `models/entity/roce/bonecrack_crawler.json`, `flittermass_swarm.json` và texture `textures/entities/roce/*.png` bằng `tools/gen_bbmodel_entity.py`; vẽ lại icon `mobheads/roce_bonecrack_crawler.png` (đầu + hàm) và `roce_flittermass_swarm.png` (thân + hàm) bằng `tools/roce_bbicon.py`. Xóa file nguồn cũ của @yair trong `tools/art_horde/`, thêm hai file `_V2.bbmodel`.
- Code: file mới có clip `idle`, `move`, `attack` (không có `walk`, `scream`, `death`), nên nhánh `Kind.CREATURE` trong `RoceBbModel` chơi `move` khi di chuyển nếu không có `walk` (Stray Goat và các model cũ vẫn dùng `walk`). Chết: không có clip, nên renderer chỉ lật nghiêng như các đơn vị khác (`tipOnDeath` đã bật). Kích thước hiển thị và hitbox giữ nguyên: Bonecrack Crawler rộng 31, cao 20, dài 30 đơn vị (cũ 25 / 22 / 42); Flittermass Swarm rộng 44, cao 29, sâu 22 (cũ 44 / 36 / 42).
- Credit: `CREDITS.md` bỏ dòng của @yair, thêm mục "Bonecrack Crawler and Flittermass Swarm (The Horde) - Nova Studio". Chưa chơi thử trong game: cần xem chân có bước khi di chuyển, hàm cắn khi đánh, đàn dơi bay quanh khi đứng yên, cỡ hiển thị so với hitbox, icon trong menu và khung chọn.

## ron-core — docs/QUALITY_BAR.md
- Thêm `docs/QUALITY_BAR.md`: tiêu chuẩn chất lượng trước khi công bố (điều kiện đăng Modrinth, danh sách thay đổi chưa ai xác nhận trong game, lỗi đã biết, mẫu báo lỗi cho người test, danh sách model "AI-used" còn lại). Chỉ là tài liệu, không đổi code. Nội dung lấy từ `CREDITS.md`, `TESTING.md` và các ghi chú trước; điều khoản Modrinth chưa đối chiếu với trang gốc.

## ron-core — Boomhand Gunner V3 và Wizard V2 (Villager) của Nova Studio
- Thay model của Boomhand Gunner (Castle) và Wizard (Academy) của Villager bằng bản redesign của Nova Studio (gói `Villager_Boomhand_V3_Wizard_V2.zip`). Sinh lại `models/entity/roce/boomhand_gunner.json`, `wizard.json` và texture `textures/entities/roce/*.png` bằng `tools/gen_bbmodel_entity.py`; vẽ lại icon `mobheads/roce_boomhand_gunner.png` và `roce_wizard.png` (phần đầu) bằng `tools/roce_bbicon.py`. Xóa file nguồn cũ trong `tools/art_villager/`, thêm `Boomhand_Gunner_V3.bbmodel` và `Wizard_V2.bbmodel`.
- Code: file mới chỉ có clip `idle`, `move`, `attack` (cũ: `march`, `fire`, `walk`, `cast`, `death`). `RoceBbModel`: Wizard chơi `move` khi không có `walk`; Boomhand Gunner (nhánh mặc định) chơi `attack` khi không có `fire` và `move` khi không có `march`. Wizard không còn clip chết nên renderer bật `tipOnDeath` (lật nghiêng khi chết như các đơn vị khác).
- Kích thước: để chiều cao hiển thị gần như cũ, scale Boomhand Gunner 1.3 xuống 0.95 (model cao 36, cũ 27); Wizard 0.82 lên 0.88 (model cao 43, cũ 47). Hitbox giữ nguyên.
- Credit: `CREDITS.md` bỏ hai mục cũ (Boomhand Gunner, Wizard Npc), thêm mục "Boomhand Gunner V3 and Wizard V2 (Villager) - Nova Studio". Model gốc Boomhand ghi @yair; Wizard gốc là @phillay (chủ dự án đã xác nhận). Chưa chơi thử trong game: cần xem cỡ hiển thị so với đơn vị khác, đại bác Boomhand khi bắn và khi chạy, Wizard cầm gậy và sách khi đi, icon trong menu.

## ron-core — Chainhook Brute V3 (The Horde) của Thắng Ngô
- Thay model Chainhook Brute (The Horde, id `zombie_brute`) bằng bản của Thắng Ngô (gói `Chainhook_Brute_V3.zip`). Sinh lại `models/entity/roce/chainhook_brute.json` và `textures/entities/roce/chainhook_brute.png`; vẽ lại icon `mobheads/roce_zombie_brute.png` (phần đầu) bằng `tools/roce_bbicon.py`. Thay file nguồn cũ của @yair trong `tools/art_horde/chainhook_brute/` bằng `Chainhook_Brute_V3.bbmodel`. Icon `mobheads/brute.png` là của Brute (Nether), không đổi.
- Code: file mới có clip `idle`, `move`, `attack` (cũ: `walk`, `hurt`, `death`); nhánh `Kind.CREATURE` đã chơi `move` từ lần trước. Không còn clip chết nên renderer bật `tipOnDeath`. Cỡ: model cao 38 (cũ 53 ở scale 0.8, tức 42), nên scale 0.8 lên 1.1 để chiều cao hiển thị gần như cũ (~42). Hitbox giữ nguyên.
- Credit: `CREDITS.md` bỏ mục của @yair cho Chainhook Brute, thêm mục "Chainhook Brute V3 (The Horde) - Thắng Ngô". Chưa có thỏa thuận sử dụng bằng văn bản và chưa rõ có dùng AI sinh nội dung hay không; đã ghi trong `CREDITS.md` và `docs/QUALITY_BAR.md`. Chưa chơi thử trong game: cần xem cỡ, chuỗi móc xích khi đánh, icon trong menu.

## ron-core — Icon Chainhook Brute (The Horde)
- Thay `textures/mobheads/roce_zombie_brute.png` bằng icon 32x32 chủ dự án gửi (đầu zombie có móc xích), để khỏi nhầm với Zombie thường; bản trước là icon vẽ từ model (64x64, đầu zombie trơn). `mobheads` đã có nhiều icon không phải 64x64 nên game tự co.
- `CREDITS.md` và `docs/QUALITY_BAR.md`: Thắng Ngô được thuê làm như Nova Studio, theo lời chủ dự án bạn ấy nói không dùng AI (chưa có tin nhắn xác nhận). Chưa ghi tác giả icon vì chưa được nói rõ. Chưa nhìn trong game: icon trong menu huấn luyện và khung chọn.

## ron-core — Corpse Wagon III (The Horde) và Gilded Tusker II (Nether) của @Hieu02
- Thay model Corpse Wagon (The Horde) và Gilded Tusker (Nether) bằng bản cải tiến của @Hieu02 (Nova Studio), gói `ROCE_Heavy_Siege.zip`. Sinh lại `models/entity/roce/corpse_wagon.json`, `gilded_tusker.json` và texture `textures/entities/roce/*.png` bằng `tools/gen_bbmodel_entity.py`; vẽ lại icon `mobheads/roce_corpse_wagon.png` và `roce_gilded_tusker.png` (nhìn từ phía trước) bằng `tools/roce_bbicon.py`. Thêm file nguồn `Corpse_Wagon_V3.bbmodel`, `Gilded_Tusker_V2.bbmodel`; file nguồn cũ giữ lại bên cạnh vì đây là bản chỉnh trên model cũ.
- Kiểm trước khi thay: chạy cùng lệnh sinh trên file nguồn cũ cho ra đúng từng byte file hiện tại, nên quy trình giống hệt. Hai model mới có cùng tên xương và cùng clip (Corpse Wagon: `idle`, `fire`, `roll`; Gilded Tusker: `loaded_idle`, `wind_back`, `loose`, `aim`, `roll_out`) và gần cùng kích thước (Corpse Wagon rộng 91 thay vì 81; Gilded Tusker gần như bằng), nên không đổi code, scale (0.33 và 1.0) hay hitbox.
- Credit: `CREDITS.md` thêm mục "Corpse Wagon III and Gilded Tusker II - improved versions by @Hieu02"; giữ nguyên credit @yair của model gốc vì đây là bản chỉnh trên model đó. `docs/QUALITY_BAR.md` ghi rõ điểm này. Chưa chơi thử trong game: cần xem bánh xe quay, cần bắn của Corpse Wagon, nỏ của Gilded Tusker kéo và bắn, cỡ hiển thị, icon trong menu.

## ron-core — Làm rõ credit Corpse Wagon III và Gilded Tusker II
- Chủ dự án xác nhận @Hieu02 dựng lại từ đầu nhưng dựa trên model của @yair. `CREDITS.md` đổi từ "bản cải tiến" sang "dựng lại dựa trên model của @yair (tác phẩm phái sinh)"; `docs/QUALITY_BAR.md` ghi đây vẫn là phái sinh của model nhãn "AI-used" và nêu quyết định cần làm. Chỉ sửa tài liệu.

## ron-core — Bản nháp AI disclosure trong docs/QUALITY_BAR.md
- Thêm mục 8 vào `docs/QUALITY_BAR.md`: bản nháp tuyên bố AI cho trang mod (tầm nhìn và thiết kế của chủ dự án, nghệ thuật do artist được thuê, các model dựa trên model CC BY của @yair, mã viết với AI và kiểm bằng test và người chơi), kèm danh sách việc cần kiểm lại trước khi đăng. Chỉ là tài liệu, không đổi code.

## ron-core — War Bear V2 (Illager) của @Hieu02
- Thay model War Bear (Illager, Woodland Mansion) bằng bản "Armored Grizzly" của @Hieu02 (gói `Illager_War_Bear_V2.zip`). Sinh lại `models/entity/roce/war_bear.json`, `textures/entities/roce/war_bear.png`; vẽ lại icon `mobheads/roce_war_bear.png` (đầu + hàm) bằng `tools/roce_bbicon.py`. Thêm `tools/art_illager/war_bear/War_Bear_V2.bbmodel`, giữ file nguồn cũ để đối chiếu. Model mới có 8 nhóm xương và 3 clip (`idle`, `move`, `attack`), khác hẳn bản cũ (26 nhóm, 10 clip).
- Code: nhánh `Kind.WAR_BEAR` trong `RoceBbModel` trước đây gọi thẳng `death`, `paw_swipe`, `hit`, `gallop`, `walk`, `stand_roar` (thiếu clip sẽ lỗi). Nay mỗi clip được kiểm tra trước khi dùng: `attack` thay `paw_swipe`, `move` thay `walk`, bỏ qua `death`, `hit`, `gallop`, `stand_roar` nếu không có. Với file cũ hành vi không đổi. Không còn clip chết nên renderer vẫn lật nghiêng (`tipOnDeath` đã bật).
- Kích thước: model mới dài 40, rộng 19, cao 23 (cũ 29 / 15 / 24); scale 1.3 giảm xuống 1.15 để thân không dài quá hitbox 1.7 x 1.9 (chiều dài hiển thị ~46, chiều cao ~27; cũ 38 và 32). Hitbox giữ nguyên.
- Credit: `CREDITS.md` thay mục cũ của @yair bằng mục "War Bear V2 (Illager) - @Hieu02 (Nova Studio)", ghi rõ chưa biết model mới có dựa trên model của @yair không (cấu trúc khác hẳn) và cần khôi phục credit @yair nếu có. Chưa chơi thử trong game: cần xem cỡ so với hitbox, bước đi, đòn đánh, icon trong menu.

## ron-core — Xác nhận War Bear V2 không dựa trên model của @yair
- Chủ dự án xác nhận War Bear V2 (@Hieu02) không dựa trên model "Bramblehide Bear" của @yair. `CREDITS.md` bỏ câu điều kiện về việc khôi phục credit; `docs/QUALITY_BAR.md` cập nhật. Chỉ sửa tài liệu. Model còn dựa trên model "AI-used" của @yair chỉ còn Corpse Wagon và Gilded Tusker (giữ kèm ghi công).

## ron-core — Tên file jar và tên hiển thị riêng
- `build.gradle`: `archivesBaseName` từ `reignofnether` thành `riseofcubicempire`, nên file jar là `riseofcubicempire-0.1.0-beta.1.jar` (bỏ qua `-sources.jar`), khác tên với file của Reign of Nether. `mods.toml`: `displayName` từ "RoN - ROCE" thành "Rise of Cubic Empire". Mô tả mod đã nói đây là bản mở rộng không chính thức, không liên kết với tác giả RoN.
- Không đổi: mod id `reignofnether` (vẫn trùng RoN, nên không cài chung được với RoN; quyết định riêng, nên làm trước khi đăng công khai nếu muốn), `rootProject.name`, tên refmap `reignofnether.refmap.json`, số phiên bản. Chưa chơi thử trong game: cần xem tên mod trong danh sách mod.

## ron-core — Boomhand Gunner (Villager) to hơn
- Người chơi thấy Boomhand Gunner V3 nhỏ hơn bản cũ. Scale hiển thị tăng từ 0.95 lên 1.15 (cũ 1.3 với model thấp hơn; model V3 cao 36 đơn vị, cũ 27). Chiều cao hiển thị còn khoảng 41 đơn vị, lớn hơn bản cũ khoảng 20%. Hitbox giữ nguyên.
- Lỗi khung chân dung 3D (HUD) của Boomhand Gunner bị trống khi chọn đơn vị: chưa tìm ra nguyên nhân (cần xem trong game); portrait dùng chung renderer nên cỡ mới cũng áp dụng cho nó. Cần chụp lại màn hình và gửi `latest.log` sau bản này.

## ron-core — Icon riêng cho Camel Rider (Illager) và Raider (Villager)
- Lỗi: Camel Rider (Illager), Raider (Villager) và Vindicator (Villager) cùng dùng icon `mobheads/vindicator.png` ở nút huấn luyện và nút hủy huấn luyện. Raider đã có `roce_raider.png` (đầu người mũ sắt) nhưng chỉ dùng ở nút đặt, không dùng ở nút huấn luyện.
- Sửa: `RaiderProd` dùng `roce_raider.png` ở nút huấn luyện và nút hủy. `CamelRiderProd` dùng icon mới `mobheads/roce_camel_rider.png`, cắt từ mặt trước đầu (ô 8x8 tại (8,8), lớp mũ tại (40,8) trong suốt) của skin thật đang dùng trong game `textures/entities/roce/camel_rider.png` rồi phóng 8 lần, cùng cách làm của `vindicator.png`. (Bản đầu của icon này ghép từ ảnh trong `tools/art_override` của mod cũ nên không khớp với đơn vị trong game, đã thay.) Danh sách chọn nhiều đơn vị (`HudClientEvents.unitHeadPath`) tìm `roce_<tên>.png` trước bí danh nên Camel Rider cũng nhận icon mới ở đó.
- Không dùng 1024x1024 `portrait_camel_rider.png` trong `tools/art_override` (tranh toàn thân, khác kiểu, chưa rõ nguồn). Icon Camel Rider lấy từ skin thật của đơn vị, không phải do artist vẽ riêng. Vindicator (Villager) vẫn dùng `vindicator.png`. Chưa nhìn trong game: cần xem icon ở nút huấn luyện, nút hủy và danh sách chọn nhiều.

## ron-core — Xóa ảnh mod cũ đã dùng nhầm
- Xóa `tools/art_override/camel_rider_layer_1_overlay.png` (ảnh lớp phủ giáp của mod cũ, đã dùng nhầm cho bản đầu của icon Camel Rider; icon hiện nay cắt từ skin thật của đơn vị). Các file khác trong `tools/art_override` giữ nguyên vì một số công cụ trong `tools/` còn tham chiếu thư mục này. Không ảnh hưởng game. Lịch sử git vẫn giữ file nếu cần lấy lại.

## ron-core — Khung chân dung 3D của Boomhand Gunner bị trống
- Nguyên nhân (từ ảnh chụp và log của người chơi; `latest.log` không có lỗi vẽ): `PortraitRendererUnit` đặt chân nhân vật tại `y + eyeHeight/1.74 * 105`. Hitbox Boomhand Gunner cao 2.6 nên mắt cao 2.21 và chân nằm ở y+133, trong khi khung chân dung chỉ cao 60. Model cao khoảng 2.6 block (khoảng 93 px khi vẽ) nên đỉnh đầu nằm ở y+41 và chỉ còn mũ lộ ra mép dưới khung. Không phải lỗi model hay texture.
- Sửa: `PortraitRendererModifiers` thêm `yOffset = -35` cho `BoomhandGunnerUnit` (giữ `scale = -10`), để đầu và thân trên nằm trong khung. Mình tính vị trí của các đơn vị có model mới khác (Wizard, War Bear, Chainhook Brute, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Gilded Tusker) bằng cùng công thức: đều nằm trong hoặc sát khung như trước, không cần sửa. Chưa nhìn lại trong game: cần xem đầu Boomhand Gunner có nằm gọn trong khung không (nếu cần, chỉnh `yOffset` thêm vài đơn vị).
- Ghi chú từ log (không do thay đổi này, thuộc phần RoN): `reignofnether:item/scroll_of_recall` không đọc được (file `textures/item/scroll_of_recall.png` chỉ 184 byte), thiếu `sounds/world_of_rot.ogg`, và thư mục chặn `drowned_head.json` báo thiếu model. Chưa xử lý.

## ron-core — Cannon (Villager) model mới của @Hieu02 (bước 1 của Greatbolt)
- Thay model Cannon (Villager) bằng "Steam Cannon" của @Hieu02 (gói `Villager_Cannon_Greatbolt.zip`). Sinh `models/entity/roce/villager_cannon.json` và `textures/entities/roce/villager_cannon.png` bằng `tools/gen_bbmodel_entity.py`; vẽ lại icon `mobheads/roce_cannon.png` (nhìn từ phía trước) bằng `tools/roce_bbicon.py`. Renderer của Cannon đổi sang `RoceBbRenderer` với `Kind.CATAPULT` (clip `idle`, `move`, `attack`; `attack` chạy một lần từ lúc bắn), scale 1.0 (model mới rộng 25, cao 19, dài 46; cũ 21 / 22 / 44).
- Xóa model Java cũ `RoceCannonModel`, `RoceCannonRenderer`, dòng đăng ký layer trong `ClientModEvents` và texture `wagon_cannon.png` (bản của Mr.Chilly trên Sketchfab, giấy phép không rõ) khỏi mod; file nguồn cũ vẫn ở `tools/art_human/wagon_cannon/`. `RoceContentTest` kiểm `villager_cannon.png` và `villager_cannon.json` thay cho `wagon_cannon.png`.
- Portrait HUD: `PortraitRendererModifiers` cho Cannon `yOffset` từ -4 thành -20 (hitbox cao 1.4 nên mắt thấp; tính ra model nằm gọn trong khung 60 px).
- Credit: `CREDITS.md` thêm mục "Cannon V2 (Villager) - @Hieu02 (Nova Studio)" và giữ credit Mr.Chilly vì chủ dự án nói đây là bản reform của Cannon cũ.
- Cất để dùng cho bước sau (chưa nối vào game): clip `greatbolt`, mũi tên `greatbolt.bbmodel`, icon kỹ năng và dải hiệu ứng trong `tools/art_human/villager_cannon/`. Kỹ năng Greatbolt chưa làm. Chưa chơi thử trong game: cần xem model, bánh xe quay khi chạy, giật khi bắn, icon, cỡ hiển thị và khung chân dung.

## ron-core — Dark Stockpile (The Horde) về schematic gốc của RoN
- `SpruceStockpile` (hiển thị "Dark Stockpile", tên gốc RoN là Spruce Stockpile) dùng lại `structureName = "stockpile_spruce"`, chính là file `structures/stockpile_spruce.nbt` nhập từ RoN (không đổi từ commit nhập `e14d170`). Trước đó nó dùng `roce_lumber_camp_horde` (bản chuyển đổi của ROCE).
- Giữ nguyên: nghiên cứu Rotwood Axes ở ô kỹ năng 3 và dòng tooltip2 (đây là kỹ năng ROCE của The Horde, `RoceTech` và `RoceContentTest` vẫn kiểm tra). Chỉ đổi hình dáng công trình. Nếu chủ dự án muốn bỏ luôn cả Rotwood Axes khỏi công trình này thì làm riêng.
- File `roce_lumber_camp_horde.nbt` (cả `assets` và `data`) vẫn nằm trong repo, không còn công trình nào dùng.
- Chưa chơi thử trong game: cần xem Dark Stockpile của The Horde lên đúng hình RoN và đặt được bình thường.

## ron-core — Cannon (Villager): kỹ năng Greatbolt
- Ý tưởng của chủ dự án: Cannon bắn 1 mũi tên gỗ bọc đầu sắt lớn, gấp đôi tầm nổ và sát thương, hồi 1 phút, tốn ít tài nguyên. Làm theo bản mình đề xuất: **bỏ phần tốn tài nguyên** (khung kỹ năng RoN không có chi phí tài nguyên cho kỹ năng) và chỉ dùng hồi chiêu 60 giây.
- Mới: `UnitAction.SHOOT_GREATBOLT`, `ability/abilities/Greatbolt` (hồi 60 s, tầm 28 = tầm bắn của Cannon, vòng nổ 4; phím tắt ô kỹ năng 1, bấm rồi chọn đích bằng chuột trái). `BombardCannonUnit` có `ABILITIES` riêng (đơn vị khác không đổi): `startGreatbolt` quay nòng về đích (đích xa hơn 28 bị kéo về 28), animation 24 tick (đồng bộ qua `GREATBOLT_AGE`), hơi nước ở tick 0/4/8/12, mũi tên rời nòng ở tick 8, trong lúc bắn không bắn đạn thường.
- `RoceShell` thêm cờ `greatbolt` (đồng bộ). Vòng nổ 4 (đạn thường 2): sát thương lên đơn vị tăng theo bán kính của vụ nổ vanilla (khoảng gấp đôi tại tâm, chưa đo trong game). Sát thương lên công trình nhân 2 qua `BombardCannonUnit.blastBuildingMult` (đặt đúng trong lúc nổ rồi trả về 1).
- Hiển thị: `RocketShellRenderer` vẽ mũi tên bằng `RoceBbModel` (model `greatbolt.json`) xoay theo hướng bay, kèm dải trail (lặp) và flash (8 tick đầu) kiểu sprite hướng camera; clip `greatbolt` của Cannon chạy từ bộ đếm tick. Steam và impact dùng hạt vanilla, chưa dùng dải ảnh `steam`/`impact` của studio.
- Mới: lang `abilities.reignofnether.greatbolt*` (en_us), icon `roce_greatbolt.png` 64x64, `textures/fx/greatbolt_flash.png`, `greatbolt_trail.png`.
- Test mới: `RoceGameTests.cannonFiresGreatbolt` (cần chạy GameTest thủ công: Cannon có đúng 1 kỹ năng, bắn xong có hồi chiêu, bắn lần 2 khi đang bắn bị từ chối, đúng 1 mũi tên cờ greatbolt, đếm tick về -1, hệ số công trình về 1, mục tiêu mất máu); `RoceContentTest` kiểm tra thêm các file model, ảnh, icon, FX.
- Chưa chơi thử trong game: hướng quay của flash/trail (ảnh đầu mũi nhọn hướng trái, đang giả định đó là hướng bay), vị trí mũi tên khi rời nòng, bắn có vòng nổ 4 có làm hại quân mình hay không (đạn thường vốn đã như vậy), giữ phím tắt.

## ron-core — Tạm tắt nút Discord ở màn hình chính
- Nút Discord ở `TitleScreenMixin` trỏ tới Discord của Reign of Nether, dễ làm người chơi nhầm là cộng đồng của dự án này. Thêm cờ `SHOW_DISCORD_BUTTON = false`, nút không còn được thêm vào màn hình. Code nút và ảnh `textures/gui/title/discord.png` vẫn giữ để bật lại sau (đổi cờ thành `true` và đổi link khi dự án có Discord riêng).
- Không đổi: nút "Get RTS maps!" (vẫn trỏ tới gói bản đồ RoN trên CurseForge). Nhắc: cần quyết định giữ hay bỏ trước khi phát hành.
- Chưa kiểm trong game: màn hình chính không còn biểu tượng Discord ở góc dưới phải và không có lỗi khi mở.

## ron-core — Bỏ Stray Goat (The Horde)
- Theo ý chủ dự án (đơn vị không có vai trò rõ), xóa hẳn Stray Goat khỏi mod: `StrayGoatUnit`, `StrayGoatProd`, đăng ký entity `stray_goat_unit`, renderer, thuộc tính, chi phí (`ResourceCosts`, config), mục sản xuất (`ProductionItems`), nút huấn luyện ở Graveyard, dòng trong `Factions`, danh sách id trong `ProductionPlacement`, 4 dòng lang, và 3 file tài nguyên (model `stray_goat.json`, texture, icon `roce_stray_goat.png`).
- Graveyard vẫn huấn luyện Zombie, Husk, Drowned, Skeleton, Stray (của RoN) và Bogged. Stray thường của RoN không đổi. Tooltip Graveyard đổi thành "Trains: Zombie, Skeleton."
- `RoceContentTest`: bỏ Stray Goat khỏi các danh sách kiểm tra; thêm kiểm tra ngược (Graveyard không được còn `STRAY_GOAT`). `RoceGameTests.hordeAndNetherUnitsSpawn` bỏ Stray Goat khỏi danh sách.
- Giữ lại: file nguồn `tools/art_horde/stray_goat/Stray_Goat.bbmodel` và credit của @elma_taburlas trong `CREDITS.md` (ghi chú "removed from the mod"). Các script `tools/gen_roce_*.py` vẫn nhắc Stray Goat, không chạy lại các script đó.
- Ảnh hưởng: save cũ có Stray Goat sẽ mất những con này khi mở (entity không còn đăng ký). Chưa chơi thử trong game: mở Graveyard xem bảng huấn luyện không còn Stray Goat và không lỗi.

## ron-core — Test chập chờn: phanh ngựa/lạc đà và chẩn đoán test Raider
- Phân tích 3 lần GameTest sau khi bỏ Stray Goat: lần 1 hỏng `camelridercrossesstepswithrtspaths`, lần 2 hỏng `raiderthrowstorchesatbuilding`, lần 3 qua 51/51.
- Camel: sau khi đến đích, lạc đà trôi ~6 khối (log `[MountIdlePush] delta=0.020,0.000 consecutive=1` lặp lại, mỗi dòng cách nhau 100 tick), dừng cách đích 6,1 khối (ngưỡng test là dưới 6). Tốc độ trôi đúng bằng ngưỡng phanh `h < 0.02` trong `RoceMounts.brakeIdle`, nên phanh lúc chạy lúc bỏ qua. Sửa: ngưỡng thành hằng `BRAKE_MIN_SPEED = 0.003`. Nguồn gây lực đẩy 0.02 vẫn chưa biết; đây chỉ là xử lý triệu chứng cho đơn vị đang rảnh.
- Raider: log lần hỏng cho thấy mục tiêu đơn vị là một Mounted Catapult đã chết và mục tiêu công trình là null; chỉ `illagerUnitsSpawnWithMounts` sinh Mounted Catapult, nên nhiều khả năng là đơn vị sót lại từ bài kia. Chưa sửa gốc. Thêm vào thông báo lỗi của test danh sách các đơn vị trong 45 khối quanh Raider (`nearbyUnits`: loại, chủ, còn sống, vị trí) để lần hỏng sau có dữ liệu.
- Kiểm chứng: xem kết quả nhiều lần chạy GameTest ghi ở lượt sau. Chưa chơi thử trong game: ngựa/lạc đà đã đến đích có đứng yên hẳn không.

## ron-core — Chẩn đoán lực đẩy ngựa/lạc đà đã tới đích
- Kết quả kiểm chứng ngưỡng phanh 0.003 (commit 863118e): GameTest 3 lần, 2 lần qua 51/51, 1 lần vẫn hỏng `camelridercrossesstepswithrtspaths` (trôi 6 khối). Phanh giờ chạy mọi tick (390 lần liên tiếp) nhưng lạc đà vẫn nhận ~0.02 vận tốc mỗi tick (log `delta=0.011,0.000` = 0.02 x ma sát 0.546; 0.02 là hằng số tốc độ trên không của game gốc), vì lực được cộng trong chính tick đó trước khi phanh.
- Thêm chẩn đoán: `RoceMounts.keepHeading` chụp lại đầu vào của ngựa/lạc đà và người cưỡi (`xxa`, `yya`, `zza`, `speed`, `jump`, có đúng là người điều khiển không, `dash`, `onGround`, MoveControl, navigation) NGAY TRƯỚC khi đặt về 0, rồi nối vào dòng `[MountIdlePush]` và vào thông báo lỗi của test bậc thang cưỡi. Không đổi hành vi.

## ron-core — Kết quả chẩn đoán lực đẩy ngựa/lạc đà (commit 78fa5d0, 4 lần GameTest)
- 3 lần qua 51/51; 1 lần hỏng `camelriderfollowsmoveorder` ("Camel Rider stuck at (220,-58,104), goal (220,-59,99)", cách đích hơn 5 khối; kiểu hỏng khác với test bậc thang). Test bậc thang cưỡi không hỏng lần nào trong 4 lần này.
- Dòng `[MountIdlePush]` mới cho thấy khi lạc đà "trôi" (ví dụ `delta=0.011,0.000 consecutive=101`), MỌI đầu vào đều bằng 0: `xxa=yya=zza=0`, người cưỡi `xxa=zza=0`, `speed=0.000`, không dash, đứng trên đất, MoveControl không có đích, navigation xong, người cưỡi đúng là người điều khiển. Vậy lực 0,02 mỗi tick KHÔNG đến từ lệnh di chuyển của ngựa hay người cưỡi.
- Loại trừ: lệnh tiến (zza), dash, MoveControl, navigation, nhảy. Còn lại cần kiểm: lực đẩy giữa các thực thể chồng lên nhau (`Entity.push`, nếu có đơn vị khác đứng sát), hoặc lực từ khối bên dưới. Chưa kiểm được vì log không ghi các thực thể xung quanh.
- Chưa sửa gốc. Phương án dự phòng (chưa làm): khi đơn vị rảnh, ghi nhớ vị trí và kéo lại nếu trôi quá nửa khối (bỏ qua lúc đang bị đánh để không mất knockback).

## ron-core — Ngựa/lạc đà rảnh giữ nguyên vị trí (`RoceMounts.holdPosition`)
- Chẩn đoán trước đó không tìm ra nguồn lực đẩy ~0,011 khối/tick lên ngựa/lạc đà đã tới đích (mọi đầu vào đều 0). Phương án dự phòng: khi đơn vị rảnh (không mục tiêu, không đích, path xong), nhớ vị trí ngang lúc bắt đầu rảnh và đặt lại mỗi tick nếu lệch quá 0,03 khối. Không áp dụng khi mount hoặc người cưỡi đang bị đánh (`hurtTime > 0`, giữ knockback) hay không đứng trên đất (neo bị xóa). Neo bị xóa ngay khi đơn vị có lệnh mới.
- Test mới `idleMountHoldsItsPosition` (batch `roce_mount_hold`): Camel Rider đứng yên, mỗi tick bị dịch 0,011 khối; sau 200 tick phải lệch dưới 0,35 khối (không có phanh giữ thì khoảng 2 khối). Chỉ kiểm tra cơ chế giữ, không chứng minh nguồn lực thật.
- Không sửa: `camelriderfollowsmoveorder` hỏng 1 lần (dừng cách đích hơn 5 khối, kiểu khác).
- Chưa chơi thử trong game: lạc đà/ngựa đã tới đích đứng yên, vẫn bị hất lùi khi bị đánh, và đi tiếp bình thường khi có lệnh mới.

## ron-core — Nguyên nhân test chập chờn: đơn vị sót lại giữa các test (và cách dọn)
- Kết quả GameTest của commit 32b1e9b (thêm `holdPosition` và test mới): 4 lần chạy đều hỏng `corpsewagonshellsfoe`, một lần thêm `raiderthrowstorchesatbuilding`. Log: mục tiêu của Corpse Wagon là một **Camel Rider còn sót lại** cách 15 khối (hp Militia vẫn 30/30, không viên đạn nào bay) — đúng kiểu đã gặp ở các ghi chú cũ.
- Nguyên nhân gốc (đã đối chiếu code): nhiều test sinh đơn vị rồi kết thúc mà không xóa chúng; đơn vị của chủ khác nhau là kẻ thù, nên chúng bị đơn vị của test khác tự nhắm tới. `illagerUnitsSpawnWithMounts` (cùng batch `roce`) sinh một Camel Rider, một Mounted Catapult và 4 đơn vị Illager khác rồi bỏ mặc: Camel Rider thành mục tiêu của Corpse Wagon, Mounted Catapult thành mục tiêu của Raider ở batch sau. Test mới của mình (`idleMountHoldsItsPosition`) cũng thêm một Camel Rider sót lại nên làm lỗi này hiện ra đều đặn hơn.
- Sửa: (1) `discardAll` (xóa đơn vị và vật cưỡi) ở cuối `illagerUnitsSpawnWithMounts`, `hordeAndNetherUnitsSpawn` và `idleMountHoldsItsPosition`; (2) `@AfterBatch` cho cả 21 batch gọi `clearLeftovers`: sau mỗi batch xóa mọi thực thể trừ người chơi.
- Còn lại chưa chắc: ba test spawn đơn vị khác trong batch `roce` vẫn chạy song song với nhau; nếu hỏng nữa thì dọn thêm cuối từng test.

## ron-core — Kết quả 4 lần GameTest sau khi dọn đơn vị sót lại (commit 7330d68)
- 2 lần qua 52/52; 2 lần chỉ hỏng `raiderthrowstorchesatbuilding`. `corpsewagonshellsfoe` (hỏng 4/4 lần trước khi dọn) không hỏng lần nào; bậc thang cưỡi và `idleMountHoldsItsPosition` đều qua cả 4 lần.
- Raider hỏng KHÔNG phải do đơn vị sót lại: thông báo lỗi mới cho thấy "units within 45 blocks: none", Raider có mục tiêu công trình nhưng đứng ở (161,-58,112) hoặc (159,-57,115), cách công trình (172,-53,122) khoảng 11 khối và cao hơn nền 2 khối, `attacking false`, không ném đuốc trong 800 tick. Nghi ngờ nằm ở việc di chuyển tới công trình (kẹt trên địa hình hoặc không vào được tầm ném), chưa điều tra. Đây là nguyên nhân thứ hai, khác với nguyên nhân đơn vị sót lại.

## ron-core — Chẩn đoán thêm: vì sao `holdPosition` vẫn để Knight (Villager) trượt 6 khối
- Lần chạy trước (commit 5b85fd0): `knightcrossesstepswithrtspaths` hỏng 1/4 lần, Knight dừng cách đích 6 khối dù có `holdPosition`; 3 lần còn lại qua 52/52. `raiderthrowstorchesatbuilding` qua cả 4 lần nên chưa bắt được đường đi (`trail`) của Raider.
- Thêm bộ đếm `RoceMounts.holdResets` (neo bị bỏ vì: không đứng yên / bị đánh / không chạm đất); thông báo lỗi của test bậc thang giờ in `holds` và bộ đếm này. Chỉ là chẩn đoán, không đổi hành vi.
- Chưa chơi thử trong game.

## ron-core — Nguyên nhân `raiderthrowstorchesatbuilding` chập chờn: test đặt Outpost (Villager) ngoài vùng đã san phẳng
- Lần chạy 50625958469 (commit d324de2) bắt được đường đi (`trail`): Raider (Illager) đi từ (155,-59,127) tới (165.5,-57,139.5), đứng trên SỎI cao hơn mặt đất 2 khối, dừng hẳn từ tick 300 (`nav.done=true`), cách điểm đất gần công trình nhất 14,6 khối (tầm ném là 7) và không bao giờ vào tầm. 5 lần chạy còn lại qua.
- Nguyên nhân: `flat()` chỉ san phẳng ô 24×24, nhưng test đặt Outpost ở x=30, ngoài ô đó. Đất quanh Outpost là địa hình tự nhiên (sỏi, gò thấp); đường đi của Raider kết thúc ở đỉnh gò, và lần tính lại đường cho cùng nút cuối thì tăng thời gian chờ, nên đứng yên. Đây là lỗi của môi trường test, không phải của Raider khi chơi trên đất bằng.
- Sửa: thêm `flatArea(h, sizeX, sizeZ)` (`flat` gọi nó với 24×24) và test này san phẳng 72×48 trước khi đặt công trình. Test chạy trong batch riêng nên không đụng test khác.
- Chưa chơi thử trong game; cần vài lần chạy GameTest để chắc chắn hết chập chờn.
- Kết quả sau khi sửa (commit d9cc74c): 8 lần chạy GameTest đều qua 52/52, không còn `raiderthrowstorchesatbuilding` hỏng (trước đó hỏng khoảng 1 trong 3–6 lần).

## ron-core — Haunted House (The Horde) bị ẩn, Flame Sanctuary (Nether) tự hủy khi đang xây
- Haunted House (The Horde): nút xây có cờ "ẩn" là `!SandboxClientEvents.isSandboxPlayer()`, tức ẩn với mọi người chơi thường, chỉ hiện ở chế độ sandbox. Sửa: không ẩn nữa (vẫn cần Mausoleum xây xong). Đây là điều đọc từ code, chưa xem trong game.
- Flame Sanctuary (Nether): khi đặt, game chỉ xếp sẵn các khối tầng đáy nằm trong `startingBlockTypes`. Bản vẽ ROCE (`roce_flame_spire`) có tầng đáy toàn `nether_bricks`, còn danh sách chỉ có `red_nether_brick_stairs` (của bản RoN cũ). Không khối nào được đặt, nên `shouldBeDestroyed` (không có khối nào đã đặt, hàng đợi trống) coi công trình là đã bị phá. Sửa: thêm `nether_bricks` vào danh sách. Suy ra từ code, chưa bắt được lỗi bằng test trước khi sửa.
- Quét mọi công trình theo cùng quy tắc: còn bốn công trình khác có tầng đáy không khớp danh sách khối đầu (không tính cổng Portal): Spider Lair (The Horde, đáy `coarse_dirt`), Guard Tower, War Workshop và Governor Center (Villager). Chưa sửa vì chưa có bằng chứng; GameTest mới `buildingsSurviveBeforeTheFirstBuilder` đặt 8 công trình không thợ rồi chờ 100 tick, in công trình nào biến mất.
- Chưa chơi thử trong game.
- Kết quả GameTest `buildingsSurviveBeforeTheFirstBuilder` (commit c395ea1, 3 lần chạy giống nhau): Flame Sanctuary (Nether) và Haunted House (The Horde) sống sót, nhưng Spider Lair (The Horde), War Workshop và Governor Center (Villager) bị phá ngay khi chưa có thợ (cả tám công trình bắt đầu với 0 khối đã đặt). Guard Tower và Barracks (Villager) và Mausoleum (The Horde) sống sót.
- Sửa chung: `BuildingPlacement.shouldBeDestroyed` không còn coi công trình "chưa từng có khối nào" là đã bị phá (chỉ phá khi đã từng có khối, từng bị phá khối, hoặc đã xây xong). Hủy công trình bằng nút hủy vẫn hoạt động như cũ. Chưa chơi thử trong game.
- Sau sửa chung (commit 2281e9c): 4 lần GameTest đều qua 53/53, kể cả `buildingsSurviveBeforeTheFirstBuilder`.

## ron-core — Ô tím đen của vật phẩm `scroll_of_recall`
- Log chạy thử: "Using missing texture, unable to load reignofnether:item/scroll_of_recall ... Image not of any known type, or corrupt". Nguyên nhân: file `textures/item/scroll_of_recall.png` thật ra là ảnh WebP đổi đuôi `.png` (từ RoN). Đã đổi thành PNG thật (16×16, cùng điểm ảnh). Quét toàn bộ `.png` trong `src`: chỉ file này sai.
- Thêm JUnit `everyPngTextureIsReallyAPng` (mọi `.png` dưới `assets` phải bắt đầu bằng chữ ký PNG) để lỗi này không quay lại.
- Chưa xem trong game (mong sẽ hết ô tím đen).

## ron-core — Test Knight (Villager) bậc thang: chưa tái hiện lại được
- Lần hỏng duy nhất còn lại (commit 5b85fd0): Knight tới đích rồi lệch dần ~0,011 khối/tick suốt khoảng 500 tick, dừng cách đích 6 khối. Lúc hỏng `consecutive=37` (không phải liên tục), nghĩa là có lúc đơn vị không còn "rảnh", nên neo vị trí của `holdPosition` bị bỏ rồi đặt lại tại chỗ đã lệch. Giả thuyết (chưa kiểm chứng): lệnh di chuyển "persistent" của đơn vị đặt lại đường đi khi bị đẩy khỏi đích, làm neo bị gỡ.
- Từ đó đến commit 4e2db4d: 8 lần chạy cuối đều qua 53/53; cộng các lần chạy trước đó, 29 lần liên tiếp không hỏng, nên chưa bắt được thêm dữ liệu. Thông báo lỗi của test đã in `holds` và bộ đếm neo bị bỏ [không rảnh, bị đánh, không chạm đất] để lần hỏng sau lộ nguyên nhân.
- Nguồn lực đẩy 0,011 khối/tick vẫn chưa tìm ra. Không đổi hành vi nào ở lần này.

## ron-core — Test Knight (Villager) bậc thang: bắt được 2 lần hỏng trong 12 lần chạy (commit bee812f)
- Cả hai lần: Knight tới đích (138,136) rồi tiếp tục trượt về +x khoảng 0,013 khối/tick và dừng ở x≈144,8, cách đích 6 khối (đúng mép bãi cỏ mở rộng của test). `holds` ≈ 297 (cơ chế giữ vị trí đã kéo lại ~300 lần), neo bị bỏ vì "không rảnh" ~4050 lần, vì "bị đánh" 13–15 lần, vì "không chạm đất" 34 lần.
- Thông báo lỗi giờ in thêm: mọi thực thể trong 6 khối quanh con ngựa (kẻ có thể đẩy), đơn vị trong 45 khối, và đường trôi mỗi 25 tick từ tick 350 (vị trí, vận tốc, bị đánh, mục tiêu, trạng thái đường đi). Chỉ là chẩn đoán, không đổi hành vi.
- Kết quả 14 lần chạy tiếp theo (commit d264c05): 13 lần đã xong đều qua 53/53, 1 lần chưa xong khi ghi; không bắt được lần hỏng nào với chẩn đoán mới. Nguồn lực đẩy Knight/Camel Rider vẫn chưa tìm ra; lần hỏng sau sẽ in danh sách thực thể quanh con ngựa và đường trôi.
- Cũng trong đợt này: lưu `custom_buildings/Silent_Barracks_V2.schem` (9×11×9, Sponge schem v2) và README, để chủ dự án dựng lại bằng tay sau này; không nằm trong jar.

## ron-core — Test Knight (Villager) bậc thang: nhờ chẩn đoán mới, thấy Knight tự đi tiếp sau khi đã tới đích (commit 960c91a)
- 3 lần hỏng trong 16 lần chạy. Cả ba giống nhau: không có thực thể nào trong 6 khối, không ai đánh hay nhắm Knight (`hurt=0`, `target=-`). Knight tới đích (138,4; 136,4) lúc tick ~450 và đứng yên hoàn toàn (`dm=0`) 25–175 tick, rồi TỰ BẮT ĐẦU một đường đi mới về phía đông, tới (143,6–144,9; 138,0), loay hoay ở đó rồi dừng cách đích 6 khối.
- Vậy không phải lực đẩy: là một lần tính đường lại sau khi đã đứng yên. Chưa biết mục tiêu của đường đi đó và goal nào tạo ra nó, nên mẫu chẩn đoán giờ in thêm: đích của lệnh di chuyển, đích và nút cuối của đường đi, và các goal đang chạy của người cưỡi lẫn con ngựa.
- Lần chạy b59c363 (2 lần hỏng trong 18): chẩn đoán cho thấy sau khi tới đích, `goal=-` (lệnh di chuyển đã xong), KHÔNG goal nào chạy, vậy mà đường đi mới xuất hiện với đích ngẫu nhiên gần đó ((139,-59,135) → (141,-59,133) → (143,-59,135)) hoặc đúng ô đích (138,-59,136) nhưng đi vòng sang phía đông trước. Không phải lực đẩy, không phải goal của người cưỡi.
- Thêm chẩn đoán: `PathNavigationMixin` ghi lại ngăn xếp gọi hàm mỗi khi con ngựa bắt đầu một đường đi từ trạng thái đứng yên (`RoceMounts.moveStarts`, 12 lần gần nhất); thông báo lỗi của test in ra. Chỉ ghi, không đổi hành vi.

## ron-core — Nguyên nhân test Knight (Villager) bậc thang chập chờn: con ngựa bị "đuổi ra khỏi nước"
- Commit 089ba3a ghi lại ngăn xếp gọi hàm khi con ngựa bắt đầu đi từ trạng thái đứng yên. Trong 3 lần hỏng, đường đi sau khi tới đích đều do `NonUnitServerEvents.moveAnimalsOutOfWater` (dòng 116) tạo ra: hàm này đẩy mọi `Animal` "săn được" đang ở trong nước ra ô khô gần nhất. Con ngựa của Knight (và con lạc đà của Camel Rider) là Animal cho ra đồ ăn nên bị tính là thú hoang; nó không phải "hành khách" nên bị bỏ lọt bộ lọc `isPassenger`.
- Vì sao chỉ thỉnh thoảng: khu thử nghiệm đôi khi nằm cạnh nước tự nhiên, nước chảy vào các ô vừa dọn, ngựa đứng trong nước. Nước chảy cũng đẩy ngựa ~0,014 khối/tick, đúng con số "trôi" 0,011–0,014 khối/tick đã thấy từ đầu. Vậy lực đẩy bí ẩn nhiều khả năng là dòng nước, và `holdPosition` chỉ là cách vá triệu chứng.
- Sửa thật (cả khi chơi): `moveAnimalsOutOfWater` bỏ qua con vật đang chở người hoặc mang thẻ `roce_mount`. Trước đây Knight / Camel Rider đang đứng yên trong nước nông cũng bị tự đi ra chỗ khô.
- Chẩn đoán thêm cờ `water=` vào đường trôi. Chưa chơi thử trong game; cần ~18 lần GameTest không hỏng Knight/Camel Rider để kết luận.
- Kết quả sau khi sửa (commit 07285dd): 20 lần GameTest đều qua 53/53, không hỏng Knight hay Camel Rider lần nào (trước đó ~5 lần hỏng trong 36 lần chạy cùng kiểu). `holdPosition` vẫn còn; có thể bỏ sau nếu chủ dự án muốn dọn.

## ron-core — Gỡ `holdPosition` (neo vị trí con ngựa đứng yên)
- Theo yêu cầu của chủ dự án: gỡ `RoceMounts.holdPosition`, bộ đếm `holds` / `holdResets` và test `idleMountHoldsItsPosition` (cùng `@AfterBatch` của batch riêng). Lý do: nguyên nhân thật của việc ngựa "đi lạc" là hàm đuổi động vật ra khỏi nước (đã sửa ở 07285dd) và dòng nước; cơ chế neo chỉ vá triệu chứng.
- Giữ nguyên `brakeIdle` (xóa vận tốc thừa của ngựa đứng yên) và các chẩn đoán còn lại.
- Kiểm tra: Build + GameTest 20 lần (xem mục kết quả bên dưới).

## ron-core — Gỡ `holdPosition`: kết quả lần 1 và cách sửa môi trường test
- Sau khi gỡ (6eda680): 20 lần GameTest, 15 lần qua 52/52, 5 lần hỏng `camelridercrossesstepswithrtspaths`: Camel Rider (Illager) đứng yên ở đích, tới khoảng tick 550 thì `water=true` xuất hiện và dòng nước đẩy nó khoảng 0,014 khối mỗi tick (khoảng 6 khối). Không có path mới nào bắt đầu. Nghĩa là `holdPosition` đã che lỗi môi trường test: địa hình tự nhiên quanh khu thử có nước chảy vào các ô khí vừa dọn.
- Sửa: `mountedSteps` (dùng chung cho Knight, Camel Rider và Piglin Tarkan) bao khu thử 34x34 bằng tường đá và xóa mọi chất lỏng còn trong khu trước khi chạy.
- Kết quả lần 2 (497665d, có tường đá): 10/19 lần hỏng (9 lần Camel Rider, 1 lần Piglin Tarkan). Tường không giúp: nhật ký cho thấy nước vẫn xuất hiện ngay tại chỗ con lạc đà đứng (khoảng tick 575) bên trong khu đã bao. Nghi ngờ nguồn là các test khác cùng lượt chạy (hồi sinh nền của vùng Nether đổi obsidian thành nước, bán kính vài chục khối), chưa chứng minh. Nước không liên quan tới việc dò đường cần kiểm.
- Sửa tiếp: `mountedSteps` kết luận ngay khi con ngựa/lạc đà đã đứng yên ở đích 3 giây (60 tick liên tiếp, cách đích dưới 3 khối), thay vì đợi tới tick 1000 như trước; mốc 1000 vẫn là dự phòng nếu nó chưa tới đích hoặc bị trượt đi trước đó. Các kiểm tra vòng quanh điểm đường và xoay vòng giữ nguyên.
- Kết quả lần 3 (ba824e2): 19 lần đã xong, 18 lần qua 52/52, 1 lần hỏng `camelridercrossesstepswithrtspaths` theo kiểu KHÁC, không liên quan nước: Camel Rider (Illager) đứng yên ở điểm 138,10 từ tick ~200, `water=false`, nav chưa xong, đường mới được tạo lại mỗi ~100 tick nhưng con lạc đà không bước (đường 0/11 nút). Chưa rõ nguyên nhân (lạc đà không ngồi: `keepUp` đã dựng dậy). Chưa biết có liên quan tới việc gỡ `holdPosition` hay là lỗi hiếm có sẵn; cần thêm chẩn đoán nếu muốn truy tiếp.
- Kiểm tra: Build xanh; GameTest 18/19 xanh.

## ron-core — Pasture (Khitans) bản thử: thú đứng yên và chỉ chủ giết được
- Chưa có công trình Pasture, chỉ thử phần con thú theo yêu cầu của chủ dự án (thú không chạy được, chỉ chủ giết được) để biết có khả thi không.
- Thêm `roce/PastureAnimals`: sinh thú vanilla với `setNoAi(true)`, `setPersistenceRequired()` và thẻ chủ; bắt `LivingHurtEvent` hủy mọi sát thương không đến từ đơn vị của chủ (trừ loại bỏ qua bất tử như /kill, hư không). `NonUnitServerEvents.moveAnimalsOutOfWater` bỏ qua thú Pasture.
- GameTest mới `pastureAnimalStaysAndOnlyOwnerKills` (batch `roce_pasture`): một con cừu của `pasture_owner`; Villager của người khác tấn công 240 tick, cừu phải còn đủ máu và đứng yên (dưới 0,6 khối); rồi Villager của chủ tấn công, cừu phải chết và người đó nhận thịt vào túi.
- Kết quả: Build xanh (dff0ea9); GameTest 4/4 lần qua 53/53 (có `pastureAnimalStaysAndOnlyOwnerKills`). Chưa chơi thử trong game, chưa có công trình Pasture.

## ron-core — Ghi chú: Pasture chỉ là ý tưởng tương lai
- Theo chủ dự án: Pasture (kiểu Khitans trong AoE2) là ý tưởng lưu giữ cho sau, không thuộc phe nào của bản hiện tại. Đã chép vào `docs/IDEA_PASTURE.md`. Mã thử `roce/PastureAnimals` và test của nó vẫn còn trong mã nhưng không có tác dụng trong game.
- Kiểm tra: chỉ thêm tài liệu, không đổi mã.

## ron-core — Lưu bộ 9 công trình "The Forgotten | Ancient" (concept phe thứ 5)
- Chỉ thêm tài liệu và bản vẽ: `custom_buildings/ancient/` (8 file `.schem` mới cùng ảnh xem trước; `Silent_Barracks_V2.schem` giữ ở thư mục cha, đã so sánh giống hệt bản trong gói) và `README.md` có bảng khối đại diện đề xuất (`oxidized_cut_copper`, không trùng bốn phe; deepslate, dark prismarine, sculk bị The Horde dùng). Cập nhật `docs/FACTION_BLOCKS.md`.
- Không đổi mã, không sửa mẫu khối công trình trong mod. Thư mục `Pasture/` (mã thử) trong gói chưa lưu.
- Đã đọc từng schematic (Sponge v2, DataVersion 3465), kích thước khớp bảng trong gói.
- Kiểm tra: chỉ tài liệu, không cần GameTest.

## ron-core — Chốt khối đại diện phe thứ 5
- Chủ dự án chốt `oxidized_cut_copper` làm khối đại diện của concept phe "The Forgotten | Ancient". Cập nhật `custom_buildings/ancient/README.md` và `docs/FACTION_BLOCKS.md`. Chỉ tài liệu, không đổi mã.

## ron-core — Lưu ý tưởng hải quân vào tài liệu
- Chỉ thêm `docs/IDEA_NAVAL.md` (ý tưởng tương lai, tham khảo mod Nations 2.1.0, giấy phép GPLv3), không đổi mã. Chưa ghi tác giả gốc vào file nào, chờ chủ dự án xác nhận.
- Kiểm tra: chỉ tài liệu, không cần GameTest.

## ron-core — Lưu bộ khối giả và icon của phe thứ 5 (Ancient)
- Chỉ lưu tài sản vào `custom_buildings/ancient/blocks_and_icons/` (icon phẳng V2, icon 3D V1, 9 khối `*_core` với model, texture, bảng rơi đồ, bản vá đăng ký, ID, ảnh xem trước). Không đổi mã, không áp dụng bản vá.
- Đã kiểm: mọi PNG là PNG thật; `git apply --check ancient_blocks.patch` áp dụng được trên nhánh hiện tại.
- Kiểm tra: chỉ tài liệu và tài sản, không cần GameTest.

## ron-core — Lưu tổng hợp ý tưởng phe thứ 5 (Ancient)
- Chỉ thêm `docs/IDEA_ANCIENT_FACTION.md`: tổng hợp trạng thái hiện tại (bản vẽ, khối đại diện đã chốt, bộ icon và khối giả, liên kết sang ý tưởng Pasture và hải quân, các quyết định còn mở). Không đổi mã.
- Kiểm tra: chỉ tài liệu, không cần GameTest.

## ron-core — Ghi chú: không có mã nguồn công khai của mod Nations
- Chủ dự án báo không tìm thấy GitHub của bản Nations. Cập nhật `docs/IDEA_NAVAL.md`: nguồn duy nhất là jar đã biên dịch. Chỉ tài liệu, không đổi mã.

## ron-core — Test đo sát thương Boomhand Gunner (Villager)
- Nghi ngờ khi đọc mã: `BlazeUnitFireball` chỉ gây sát thương trực tiếp khi chủ là Wildfire hoặc Blaze, nên 5 viên đạn của Boomhand Gunner (Villager) có thể chỉ gây cháy. Chưa có test nào đo.
- Thêm GameTest `boomhandVolleyHurtsDirectly` (batch `roce_boomhand`): bắn một loạt vào Villager đứng yên cách 6 khối, không giáp. Cháy chỉ gây 1 sát thương mỗi giây và chỉ bắt đầu sau khi trúng, nên mất hơn 2 máu trong 25 tick sau loạt đạn chỉ có thể là sát thương trực tiếp.
- Test viết trước, chưa sửa mã: nếu đúng nghi ngờ thì test HỎNG và in số đo. Chưa gộp vào `main`.
- KẾT QUẢ ĐO (3/3 lần chạy): `boomhandVolleyHurtsDirectly` HỎNG đúng như nghi ngờ. Một loạt 5 viên đạn vào Villager (25 máu) đứng yên cách 6 khối chỉ làm mất 1,0 máu sau 25 tick và 4,0 máu sau 110 tick, cháy còn 68 tick: tức chỉ có sát thương từ lửa, KHÔNG có sát thương trực tiếp.
- Sửa: `BlazeUnitFireball.onHit` thêm nhánh cho Boomhand Gunner (Villager): mỗi viên gây sát thương bằng sát thương tấn công của đơn vị (3,0), như ghi chú trong mã. Chưa chơi thử trong game; chưa chỉnh cân bằng (loạt 5 viên có thể mất vài viên vì tản đạn).
- Sau sửa (436d7e7): GameTest 3/3 lần "All 54 required tests passed", gồm `boomhandVolleyHurtsDirectly`. Build xanh.

## ron-core — Quét đo sát thương của các đơn vị tầm xa
- Boomhand Gunner (Villager) hóa ra không gây sát thương trực tiếp. Đọc mã thấy Wizard (Villager) dùng cùng cầu lửa `BlazeUnitFireball` nên nghi bị lỗi y hệt (sát thương tấn công 5 nhưng cầu lửa chỉ gây cháy).
- Thêm GameTest `rangedUnitsDamageSweep` (batch `roce_dmgsweep`): từng đơn vị tầm xa bắn 1 lần vào Villager 400 máu đứng yên cách 7 khối; log dòng `ROCEDMG` ghi máu mất sau 100 tick, thời gian cháy còn lại và sát thương tấn công của đơn vị. Test chỉ đo, luôn qua. Cháy chỉ mất khoảng 1 máu mỗi giây.
- Kết quả quét (1 lần chạy, "All 55 required tests passed"): Boomhand Gunner sau sửa mất 19 (5 viên x 3 + cháy). Wizard (Villager): mất 5,0 mà cháy còn 14 tick, tức gần như toàn bộ là cháy, không có sát thương trực tiếp dù sát thương tấn công là 5. Đạn nổ (Rocket Soldier 5/9, Gilded Tusker 3/14, Ghast 5,25/8) gây sát thương theo bán kính nổ, không theo sát thương tấn công của đơn vị. Mounted Crossbowman, Lava Tank, Llama đo được 0 nhưng có thể do cách gọi trong test (nỏ cần nạp, đạn Lava Tank bay quá); chưa kết luận.

## ron-core — Sửa Wizard (Villager): cầu lửa gây sát thương trực tiếp
- Quét đo cho thấy cầu lửa của Wizard (Villager) chỉ gây cháy (mất 5,0 máu, gần như toàn bộ là cháy). `BlazeUnitFireball.onHit` thêm nhánh cho Wizard: gây thêm sát thương bằng sát thương tấn công của đơn vị (5), cháy vẫn giữ.
- Thêm GameTest `wizardFireballHurtsDirectly`: một quả cầu lửa vào Villager đứng yên phải làm mất hơn 3 máu trong 25 tick sau khi bắn (cháy chỉ 1 máu mỗi giây và bắt đầu muộn). Chưa chơi thử trong game; chưa chỉnh cân bằng (Wizard giờ gây khoảng 5 trực tiếp cộng cháy khoảng 5).
- Sau sửa (8fb1332): GameTest 3/3 lần "All 56 required tests passed", gồm `wizardFireballHurtsDirectly`. Quét đo: Wizard mất 10,0 máu (5 trực tiếp + 5 cháy), trước sửa là 5,0.

## ron-core — Đo đạn nổ: có làm bị thương quân mình không
- Đọc mã: đạn nổ của `RoceShell` gây sát thương nổ kiểu vanilla (theo bán kính và khoảng cách tới tâm), không theo sát thương tấn công của đơn vị. Chặn bắn nhầm quân mình trong `UnitServerEvents` chỉ áp cho sát thương đạn (`IS_PROJECTILE`), còn sát thương nổ thì không thấy bị chặn. Nghi đạn nổ làm bị thương cả quân cùng đội.
- Thêm GameTest `shellFriendlyFireSweep` (batch `roce_friendly`): mỗi đơn vị bắn đạn nổ vào một Villager địch; một Villager cùng đội với xạ thủ đứng cạnh mục tiêu 1 khối. Log dòng `ROCEFF` ghi máu mất của địch và của quân mình. Test chỉ đo, luôn qua.
- Kết quả đo (2 lần chạy, đều "All 57 required tests passed"): đạn nổ LÀM BỊ THƯƠNG QUÂN CÙNG ĐỘI đứng cạnh mục tiêu 1 khối. Bombard Cannon: địch mất 18, quân mình mất 15. Mounted Catapult 13/11, Airship 13/11, Corpse Wagon 12-13/10-11, Rocket Soldier 4-5/2-3, Gilded Tusker 4/2, Ghast 4,5-4,9/3-3,4. Boomhand Gunner không làm bị thương quân mình (0). Lava Tank đo 0 cả hai bên (đạn không trúng trong test này). Chưa sửa.

## ron-core — Chặn đạn nổ làm bị thương quân cùng đội
- `UnitServerEvents.onEntityHurt`: sát thương nổ (`EXPLOSION` / `PLAYER_EXPLOSION`) từ một đơn vị lên thực thể cùng đội bị hủy, trừ khi đó đúng là mục tiêu đang nhắm (giống luật chặn bắn nhầm cho đạn thường). Sát thương lên địch và lên công trình không đổi.
- Thêm GameTest `shellsSpareOwnSide`: Bombard Cannon (Villager) và Rocket Soldier (Villager) bắn vào Villager địch có Villager cùng đội đứng cạnh 1 khối; quân mình phải mất 0 máu, địch vẫn phải mất máu. Chưa chơi thử trong game.
- Sau sửa (d8c4af4): GameTest 3/3 lần "All 58 required tests passed", gồm `shellsSpareOwnSide`. Quét lại: quân mình mất 0 máu, địch vẫn mất như cũ (Bombard Cannon 17-18, Rocket Soldier 5, Mounted Catapult 12-13).

## ron-core — Lưu hồ sơ hải quân Nations 2.1.0 vào ý tưởng
- Chỉ thêm tài liệu: `docs/IDEA_NAVAL.md` có thêm mục bổ sung từ hồ sơ kỹ thuật chủ dự án cung cấp (Flagship, xưởng, đổ quân, đạn, sửa chữa, bài thử). Không đổi mã.

## ron-core — Lava Tank đo ra 0: không phải lỗi
- Đọc mã `LavaTankUnit.performUnitRangedAttack`: đòn đánh đơn vị là nón lửa tầm 6 khối (`attackRange = 6`), không phải đạn bay. Bài quét đo đặt mục tiêu cách 7 khối nên nằm ngoài tầm, vì thế 0 sát thương. Test cũ `lavaTankBurnsFoe` (mục tiêu cách 4 khối) vẫn đo đúng đòn này và qua. Đạn bay của Lava Tank chỉ dùng khi bắn công trình hoặc mặt đất. Không đổi mã.

## ron-core — Đo đường đánh thật của Mounted Crossbowman và Llama
- Bài quét một-phát gọi `performUnitRangedAttack` trực tiếp cho 0 sát thương ở Mounted Crossbowman (Illager) và Llama (trung lập); nỏ cần nạp đạn nên có thể do cách gọi. Thêm GameTest `crossbowAndLlamaRealAttack` (batch `roce_realatk`): AI của đơn vị bật, giao mục tiêu bằng `getTargetGoal().setTarget`, đối chứng với Pillager (Villager) thường. Log dòng `ROCEREAL` ghi máu mất sau 300 tick. Test chỉ đo, luôn qua.
- Lần đo đầu sai thiết kế: ba xạ thủ mang tên chủ khác nhau nên bắn lẫn nhau (máu xạ thủ tụt, Mounted Crossbowman 0 sát thương). Đã đặt cả ba cùng chủ và cả ba mục tiêu cùng chủ khác, đo lại.
- Kết quả đo lại (2 lần chạy, đều "All 59 required tests passed"): đường đánh thật hoạt động. Sau 300 tick mục tiêu mất: Pillager 24, Mounted Crossbowman 22, Llama 4 đến 12 (Llama bắn nhổ nước bọt, ít và dao động). Các số 0 trước đó là do cách đo (gọi trực tiếp và xạ thủ khác chủ bắn lẫn nhau), không phải lỗi của đơn vị. Không đổi mã.

## ron-core — Steam Tank (Villager), đơn vị mới ở War Workshop
- Đơn vị mới theo mô hình Ironvale V2 của chủ dự án (nguồn Blockbench ở `tools/art_human/steam_tank/`, đã đổi bằng `tools/gen_bbmodel_entity.py`; icon `roce_steam_tank.png`). Cần Castle, huấn luyện ở War Workshop (ô 6). Giá 100 thức ăn + 250 gỗ + 350 vàng, 6 dân, 80 giây (đắt hơn Lava Tank 400 và Ravager 600 vì có ba vai trò; chỉnh được trong config).
- Chỉ số: 300 máu, giáp 8, kháng đạn 20%, tốc độ 0,17 (chậm), cận chiến 14 sát thương mỗi 2 giây, tầm 3, sát thương công trình x5.
- Cán qua: mỗi 10 tick, khi xe đang chạy, mỗi đơn vị địch dưới thân xe nhận 6 sát thương (giáp vanilla) và bị hất; không ai đẩy lùi được xe, quân mình bỏ qua, đơn vị bay bỏ qua.
- Phòng không: hai súng luân phiên, mỗi 10 tick bắn đơn vị bay địch gần nhất trong 18 khối, 4 sát thương mỗi phát; chạy clip `attack_air` của mô hình.
- GameTest mới: `steamTankCrushesFoesNotFriends`, `steamTankFlakShootsFlyers`, `steamTankWrecksBuildings`; `RoceContentTest` thêm Steam Tank ở War Workshop và giá. Chưa chơi thử trong game, chưa cân bằng. Chưa làm: 9 màu theo đội (model BB chỉ có một texture, dùng màu xanh lam), âm thanh riêng, nút/hotkey, công nghệ War Workshop áp lên xe.
- Hai lỗi tìm thấy khi chạy GameTest lần đầu (3/3 lần hỏng đúng hai test `steamTankCrushesFoesNotFriends` và `steamTankWrecksBuildings`, `steamTankFlakShootsFlyers` qua): (1) test cho lệnh đi nhưng xe tự nhắm một Villager địch cách 7 khối và đứng đánh nó (lỗi của test, giờ gọi `resetBehaviours` như lệnh đi thật); (2) xe không đánh được công trình: `MeleeAttackBuildingGoal.isAttacking` chỉ tính khi tâm xe cách công trình tối đa 2 khối, nhưng thân rộng 2,4 không bao giờ đứng sát tường được (đường đi chừa nguyên chỗ cho thân), tâm xe dừng cách tường khoảng 2,4 đến 3. Sửa: tầm tính thêm +1 mỗi khối rộng quá 1 (Steam Tank +2; War Bear, Ravager +1 do rộng hơn 1). Thêm `steamTankMoveDiag` (chỉ đo vị trí) để biết xe đi bình thường: băng qua 18 khối khoảng 300 tick.
- Sau lần chạy thứ hai (23abbe1): xe đã phá được công trình (cả 240 máu). Test cán vẫn hỏng vì lệnh đi bị AI của xe cắt ngang: xe tự nhắm Villager địch cách 7 khối và đứng đánh nó (hành vi chung của mọi lính cận chiến trong tầm 10 khối, không riêng xe). Đổi test cán sang xe tắt AI, được script đẩy đi 19 khối; điều kiện "đang chạy" của cán giờ tính theo vị trí thật đổi trong 10 tick thay vì vận tốc. Test phá công trình đo ở tick 700 và chặn máu về 0 (công trình đã sập vẫn tính là mất hết).
- Lần chạy 04d8b60: GameTest 2/3 lần "All 63 required tests passed". Lần còn lại hỏng `steamTankWrecksBuildings` vì phép so sánh "gấp đôi Swordman" quá nhạy (Swordman đến sớm, mất 192 trong khi xe phá hết 240). Đổi điều kiện: xe phải phá sập cả công trình trong 700 tick và gây nhiều hơn Swordman.
- Sau sửa (867220b): GameTest 3/3 lần "All 63 required tests passed", gồm `steamTankCrushesFoesNotFriends`, `steamTankFlakShootsFlyers`, `steamTankWrecksBuildings` (xe phá hết 240 máu công trình, Swordman cùng lúc mất 52) và `steamTankMoveDiag`. Build xanh. Chưa chơi thử trong game.

## ron-core — Đo sát thương thật của lính cận chiến
- Test đo `meleeUnitsRealDamageSweep` (luôn qua, chỉ ghi log `ROCEMELEE`): 41 đơn vị cận chiến của 4 phe và thú trung lập, mỗi con bật AI, được giao đánh một Villager đứng yên 1000 máu (vanilla chặn máu tối đa ở 1024, lần đo đầu dùng 2000 nên bị cắt về 1024 và số lệch 976) trong 200 tick (10 giây), chia 4 đợt 10 con. Log: máu mất, sát thương mỗi giây, sát thương kỳ vọng (chỉ số sát thương × số đòn mỗi giây), tầm đánh, khoảng cách. Số nào ra 0 hoặc thấp hơn hẳn kỳ vọng là nghi lỗi, cần xem lại bằng đường đánh thật trước khi sửa.
- Kết quả đo (b01ccf5, 2 lần chạy cho cùng số, GameTest "All 64 required tests passed"): MỌI đơn vị đánh được, không con nào ra 0. Chỉ `Baby Hoglin` (Nether) không phải đơn vị tấn công (lost=0, đúng thiết kế, là trinh sát). Tổng mất trong 10 giây (số đòn thật tính = mất ÷ sát thương mỗi đòn): Swordman 50 (sát thương 5), Knight 60 (7), Royal Guard 26,4 (6,6), Iron Golem 30 (10), Vindicator 30 (6), Raider 30 (6), Nordic Troops 76 (6), War Bear 42 (14), Ravager 35 (7), Camel Rider 70 (6), Zombie/Husk/Drowned 15 (3), Zombie Brute 52 (5), Spider 37,5 (5), Poison Spider 45,5 (5), Cave Spider 23 (2), Wraith 20 (5), Silverfish 8 (2), Warden 32 (8), Bonecrack Crawler 48 (6,4), Skeleton Vanguard 14 (7), Grunt 4 (1), Brute 25 (5), Marauder 24 (7), Hoglin/Armoured Hoglin/Zoglin 15 (5), Piglin Tarkan 39 (6), Wither Skeleton 23 (3), Witherborn 31,1 (8,7), Magma Cube 23 (4), Slime 12 (4), Wretched Wraith 21 (7), Polar/Grizzly Bear 27 (9), Panda 24 (8), Wolf 25 (5), Killer Rabbit 300 (100).
- Điểm lạ cần xem: Nordic Troops (76 so với 30 của Vindicator cùng sát thương 6), Camel Rider (70), Swordman (50, gấp đôi Vindicator và Raider), Zombie Brute (52, gấp đôi Brute cùng sát thương 5), Knight (60). Có thể do vũ khí cầm tay cộng sát thương hoặc đòn chí mạng (lõi RoN có thuộc tính chí mạng), hoặc hiệu ứng độc/héo/lửa ở Spider, Cave Spider, Wither Skeleton, Magma Cube. Chưa tìm nguyên nhân, chưa sửa gì.
- Nguyên nhân (đo từng đòn bằng sự kiện sát thương, f7681d9, GameTest "All 64 required tests passed"): phần lớn là thiết kế, không phải lỗi. (1) Vũ khí cầm tay cộng sát thương cho đòn cận chiến (trừ lính thợ): Swordman 5+5=10 mỗi đòn, Knight 7+5=12, Camel Rider 6+8=14, Zombie Brute 5+8=13, Nordic Troops 6+8=14, Grunt 1 (vũ khí gỗ +3 không thấy áp dụng, ra đúng 1). Vindicator và Raider cầm rìu sắt nhưng là lính thợ nên không được cộng, ra đúng 6. Bảng sát thương trong tooltip chỉ là chỉ số gốc, chưa cộng vũ khí. (2) Hiệu ứng liên tục theo thiết kế: Poison Spider và Cave Spider (độc 1 mỗi lần), Piglin Tarkan và Magma Cube (lửa), Wither Skeleton và Witherborn (héo). (3) Nordic Troops còn phóng thêm một mũi tên 6 sát thương ở đầu giao tranh.
- Chưa giải thích: Spider (Horde) đánh 7,5 mỗi đòn thay vì 5, Cave Spider 3 thay vì 2, Bonecrack Crawler 9,6 thay vì 6,4, đều đúng ×1,5, ổn định mọi đòn, không chí mạng, không có đoạn code nào ×1,5 mà mình tìm thấy. Marauder (Nether) có một đòn 10 giữa các đòn 7. Chưa sửa gì.
- Đã giải thích hết điểm chưa rõ (chỉ đọc code, không đổi code): Spider, Cave Spider, Bonecrack Crawler (The Horde) và Flittermass Swarm có thuộc tính "sát thương thêm lên lính thợ" +50% (`WORKER_DAMAGE_BONUS` 0,5, nhân ở `UnitServerEvents.onEntityHurt`), và mục tiêu đo là Villager, là lính thợ, nên ra ×1,5. Đòn lên lính thường vẫn đúng chỉ số gốc. Tooltip đơn vị đã có dòng này (`Unit.java`). Marauder (Nether) có đòn lớn +3 theo thiết kế (`bigHitDamageMod`, 7 thành 10). Grunt (Nether) là lính thợ nên không được cộng vũ khí, ra đúng 1. Không còn điểm lạ nào trong đợt đo cận chiến.

## ron-core — Đo máu và giáp của mọi đơn vị
- Test đo `unitHealthAndArmourSweep` (luôn qua, chỉ ghi log `ROCEARM`): với từng đơn vị của 4 phe, đánh một đòn cận chiến rồi một đòn đạn từ một Zombie đứng yên khác phe có sát thương 5, qua đường tính giáp thật. Log: máu tối đa, giáp vật lý, giáp đạn, giáp phép khai báo, sát thương thật nhận ở mỗi đòn và tỉ lệ (1,0 = không giáp). Số nào lệch với khai báo là nghi lỗi.
- Kết quả đo máu và giáp (9bfb45b, GameTest "All 65 required tests passed"): 69 đơn vị, MỌI con đều ra đúng công thức: tỉ lệ nhận đòn cận chiến = 1 − giáp vật lý, đòn đạn = (1 − giáp vật lý)(1 − giáp đạn). Không có lệch giữa số khai báo và sát thương thật. Máu: Villager và Slave 25, Zombie Villager 25, Phantom 14, Silverfish 10, Cave Spider 17, Skeleton/Stray/Bogged 30, Spider 30, Zombie/Husk/Drowned 40, Swordman 60, Knight 90, Royal Guard 125, Iron Golem 120, War Bear 260, Ravager 250, Steam Tank 300, Marauder 140, Warden 150, Witherborn 150, Wretched Wraith 140, Wildfire 120, Lava Tank 110. Giáp vật lý: Zombie Brute 80%, Steam Tank 30%, Corpse Wagon 30%, Armoured Hoglin 30%, Knight 22%, Bombard Cannon 22%, Lava Tank 22%, Militia 18%, Swordman 14%, Boomhand Gunner 14%, War Wagon 14%, Nordic Troops/War Bear/Piglin Tarkan 10%. Giáp đạn cao: Iron Golem 40%, Skeleton Vanguard 40%, Nordic Troops 35%, Bombard Cannon 30%; Enderman né hết đạn (tỉ lệ 0). Giáp phép: Witch 60%, Ghast/Magma Cube/Slime 50%, Royal Guard/Necromancer/Wildfire/Witherborn/Wretched Wraith 30%.
- Điểm đáng chú ý: Zombie Brute (The Horde) khai báo giáp 5 nhưng bộ giáp "heavy" mặc sẵn cộng 3+6+5+2 = 16, tổng 21 nên giảm 80% đòn cận chiến và 84% đòn đạn, tương đương 225 máu trước cận chiến (Knight chỉ khoảng 115, Swordman 70). Có thể là chủ ý "lính giáp nặng" của mod cũ, nhưng là con tank mạnh nhất phe nếu đánh cận chiến. Chưa sửa.

## ron-core — Zombie Brute (The Horde) bớt giáp
- Bộ giáp nặng của Zombie Brute giảm từ 3+6+5+2 = 16 xuống 2+3+2+1 = 8 (`RoceArmor.Material.ZOMBIE_BRUTE`). Cộng giáp gốc 5 thành 13, đòn cận chiến giảm khoảng 50% (trước là 80%), đòn đạn giảm khoảng 60% (trước 84%). Tương đương khoảng 90 máu trước cận chiến (trước 225), cao hơn Swordman (70) và thấp hơn Knight (115). Máu, sát thương, giá không đổi.
- Test mới `zombieBruteArmourIsModerate`: giáp vật lý của Zombie Brute phải trong khoảng 40% đến 60%.
- Sau sửa (60e2636): GameTest 2/2 lần "All 66 required tests passed"; đo lại Zombie Brute: giáp vật lý 50%, đòn cận chiến nhận 0,5, đòn đạn nhận 0,4. Chưa chơi thử trong game.

## ron-core — Đo tốc độ di chuyển thật của mọi đơn vị
- Test đo `unitMoveSpeedSweep` (luôn qua, chỉ ghi log `ROCESPEED`): mỗi đơn vị nhận một lệnh đi thẳng trên đường 58 khối, không có địch; đọc vị trí ở giây thứ 2 và thứ 4 sau lệnh, tính khối mỗi giây thật so với tốc độ khai báo. Chia 6 đợt 12 con.
- Kết quả đo tốc độ (84259cb, GameTest "All 67 required tests passed", 71 đơn vị, khối mỗi giây thật): nhanh nhất Mounted Catapult (Illager) 5,6, Piglin Tarkan 5,0, Knight và Mounted Crossbowman 4,9, Camel Rider 4,6, Hoglin và Armoured Hoglin 4,2, War Bear, Zoglin, War Wagon 3,9, Phantom 3,85, Gyrodyne 3,55. Lính bộ binh thường 3,4 (Zombie, Vindicator, Nordic Troops, Militia, Brute, Marauder, Wraith...), Swordman, Musketeer, Boomhand Gunner 3,15, Wizard và Rocket Soldier 2,9, Villager, Slave, Ravager, Grunt, Evoker, Witch 2,7, Pillager và các Skeleton 2,5, Zombie Brute và Iron Golem 2,1, Lava Tank, Bombard Cannon, Gilded Tusker, Acid Thrower 1,7, Warden 1,66, Creeper 1,5, Skeleton Vanguard và Zombie Villager 1,3, Corpse Wagon và Steam Tank 1,25 (chậm nhất). Tốc độ thật tỉ lệ đều với tốc độ khai báo (khoảng 10,8 khối/giây cho mỗi 0,25; thú cưỡi nhanh hơn), không có đơn vị nào lệch.
- Lần đo đầu (7682f75) ra vài con rất chậm hoặc đứng yên (Gyrodyne, Airship, Phantom, Ghast 0; Slime, Magma Cube, Piglin Doctor, Strider, Wretched Wraith dưới 1) là do cách đo, không phải lỗi game: lính bay phải nhận đích ở mặt đất (đích trên không không được nhận), và lần đo đầu một số con khai báo tốc độ bị trừ như đang trong nước. Đo lại với đích mặt đất cho số bình thường (Slime và Magma Cube nhảy nên chậm hơn khai báo một chút: 1,6 và 2,2 đến 2,4). Lần đọc muộn (6 đến 10 giây sau lệnh) cho cùng số, nên không có con nào dừng giữa đường. Mounted Catapult nhanh hơn cả Knight (5,6 so với 4,9), có thể là chủ ý của mod cũ, chưa sửa.

## ron-core — Mounted Catapult (Illager) chạy chậm lại
- Tốc độ khai báo giảm từ 0,36 xuống 0,30, bằng War Wagon (Illager). Trước đó nó nhanh nhất game (5,6 khối/giây) dù bắn xa 28, nên không kỵ binh nào đuổi kịp. Máu, sát thương, tầm bắn, giá không đổi. Kiểm bằng `unitMoveSpeedSweep` (log `ROCESPEED`).
- Sau sửa (36607a3): Build xanh, GameTest "All 67 required tests passed"; đo lại Mounted Catapult 3,9 khối/giây (trước 5,6), bằng War Wagon 3,9, chậm hơn Knight 4,9. Chưa chơi thử trong game.

## ron-core — Steam Vanguard (Villager), bộ binh tier 3 ở Castle
- Đơn vị mới, model và ý tưởng của chủ dự án (`Steam_Vanguard.zip`, nguồn chép vào `tools/art_human/steam_vanguard/`). Huấn luyện ở Castle, phím ô 2. Giá 150 lương thực, 140 vàng, 55 giây, 4 dân số. Máu 110, sát thương 7, 0,5 đòn mỗi giây, giáp 6, giảm đạn 20%, tốc độ 0,25.
- Tích hơi: mỗi đòn đánh trúng (lính hay công trình) cộng +1 sát thương cho các đòn sau, không giới hạn; 10 giây không giao tranh (không đánh trúng ai và không bị địch đánh) thì về 7. Số hiện trên HUD tăng theo (đồng bộ sang client).
- Giơ khiên: dùng lại nút Shield Stance của Brute (Nether) qua giao diện chung `ShieldStanceUnit`: giảm 66% sát thương đạn, chậm lại, không bị đẩy lùi. Không cần nghiên cứu. Brute giữ nguyên hành vi.
- Model: 26 khớp, clip idle / move / attack, và tư thế khiên của clip guard chồng lên khi giơ khiên (vừa đi hay vừa đánh vẫn thấy khiên giơ). 9 màu đội theo màu người chơi (`RoceTeamBbRenderer`); màu không có trong bộ ảnh dùng màu gần nhất.
- Test mới: `steamVanguardDamageGrowsAndResets`, `steamVanguardShieldStance`, `steamVanguardGrowsOnBuildings` (log `ROCEVANGUARD`).
- Kết quả (cdc6d1f): Build xanh, GameTest 2/2 lần "All 70 required tests passed". 6 đòn trong 11 giây gây 57 sát thương (7+8+9+10+11+12), đúng công thức. Đòn đạn 20 sát thương: hạ khiên nhận 12,5, giơ khiên nhận 4,2; cận chiến 15,6 không đổi. Tốc độ 2,7 khối/giây, giơ khiên 1,35. Đánh công trình 15 giây được +9. Chưa chơi thử trong game: chưa xem hoạt ảnh, màu đội, khung chân dung. Cần để ý: +1 không giới hạn, đánh liên tục 1 phút sẽ được khoảng +30.
- Đặt trần (chủ dự án chọn): cộng dồn tối đa +10, tức 17 sát thương mỗi đòn (`MAX_STEAM_DAMAGE`). `steamVanguardGrowsOnBuildings` kiểm thêm trần này.
- Chuyển chỗ huấn luyện (chủ dự án yêu cầu): từ Castle sang Barracks (phím ô 5), phải có Castle xây xong mới mở khóa, giống Steam Tank ở War Workshop. Tooltip ghi "Requires a Castle."
- Kết quả (118a68b): Build xanh. GameTest 7 lần: 5 lần "All 70 required tests passed", 2 lần trượt 1 test, đều là Camel Rider (Illager) đứng yên cách đích vài khối: `camelRiderCrossesStepsWithRtsPaths` (đường 0/11 nút, giống kiểu đã ghi ở ba824e2) và `camelRiderDetoursWithChangingOrders` (trượt kiểu này lần đầu ghi nhận). `main` (dd08013) cùng lúc qua 4/4. Thay đổi giữa 73651fc (qua 70/70) và 118a68b chỉ là danh sách huấn luyện, điều kiện mở khóa, chữ và chú thích, không đụng phần di chuyển. Nguyên nhân Camel Rider đứng yên chưa tìm ra.

## ron-core — Camel Rider (Illager) đứng yên giữa đường: lỗi của môi trường test, không thấy lỗi của đơn vị
- Hai test trượt ở mục Steam Vanguard (118a68b). Tìm được hai lỗi trong môi trường test:
  1. Chunk chưa tải kịp: máy chủ GameTest chạy hàng trăm tick mỗi giây còn chunk tải theo thời gian thật, nên đơn vị bước sang chunk mới có thể không được xử lý suốt hàng trăm tick (bắt được: `tickCount` của lạc đà đứng ở 424 trong khoảng 235 tick; Ravager (Illager) tuổi 0 tick). Xảy ra với mọi đơn vị, không riêng Camel Rider.
  2. Sân bậc thang `mountedSteps` chỉ dọn 6 khối phía trên ở phần mở rộng (x, z từ 24): đếm được 11125–15895 khối địa hình treo trên sân, trong đó 406–746 khối sỏi/cát có thể rơi. Lạc đà kẹt ở x+24,15, nửa thân 0,85, tức hông đúng mép khối x+25.
- Mức chắc chắn: nguyên nhân 1 đã bắt tận tay trong bài thử mới. Nguyên nhân 2 là suy luận từ vị trí kẹt và số khối treo, chưa bắt được đúng lúc khối rơi. Lần trượt `camelRiderDetoursWithChangingOrders` không có đủ nhật ký để gán chắc cho nguyên nhân nào.
- Sửa (chỉ phần test, không đổi hành vi trong game): `GameTestPace` cho máy chủ GameTest nghỉ 10 ms mỗi tick khi có đơn vị đang chờ chunk (tối đa 30 giây mỗi lần chạy); `mountedSteps` dọn sân 34x34 tới tận trên cùng và kiểm tra không còn khối treo.
- Test mới, đều dùng Camel Rider, một số có Knight (Villager) và Ravager: `camelRidersNeverFreeze(WithRtsPaths)` (12 con, 161 lệnh), `wideUnitsLeaveObstacles(WithRtsPaths)` (7 loại vật cản), `mountsHandleBlocksDroppedOnTheirWay` (khối đá, sỏi rơi trước mặt hoặc lên người). Khi trượt, thông báo in trạng thái lạc đà và các khối xung quanh (`MOUNTSTATE`).
- Kết quả: trước khi sửa 2/7 lần chạy trượt; sau khi sửa GameTest 12/12 lần "All 75 required tests passed", Build xanh. Chưa chơi thử trong game.

## ron-core — Knight (Villager) mở khóa ngay ở Stable
- Một người chơi thử nhận xét Villager hơi yếu và khó chơi (trước khi có Steam Vanguard). Đọc số liệu: Villager là phe duy nhất chỉ có lính cận chiến ở công trình lính đầu tiên, và phải có Castle (cần Barracks, Library, Blacksmith, tổng khoảng 1430 tài nguyên) mới có kỵ binh, trong khi Camel Rider và Mounted Crossbowman (Illager) chỉ cần Beast Pen (200).
- Chủ dự án chọn: Knight chỉ cần Stable (150 gỗ, 50 vàng), bỏ điều kiện Castle. Giá và chỉ số giữ nguyên (140 lương thực, 115 vàng, 56 giây, 4 dân số). Tooltip ghi "Requires only a Stable."
- Chỉ đổi điều kiện của nút huấn luyện, nên chỉ kiểm bằng Build; chưa chơi thử trong game. Cần để ý: Knight ra sớm có quá mạnh ở đầu trận không.

## ron-core — Raider (Illager) cần Forge Tent, sát thương 6 → 8
- Theo yêu cầu chủ dự án: Raider chỉ huấn luyện được khi đã có Forge Tent (100 gỗ, 150 vàng, cần War Camp). Áp dụng cho cả War Camp và Mini War Camp. Lúc mới có War Camp, Illager có Vindicator và Pillager.
- Sát thương mỗi đòn 6 → 8 (DPS 3 → 4, nhịp đánh 0,5 giữ nguyên); đòn vào công trình cũng tăng theo. Giá (90 lương thực, 25 gỗ), máu 50 và dân số 2 giữ nguyên.
- So sánh: Swordman (Villager) đo được 10 mỗi đòn (DPS 5); Vindicator (Illager) 6 mỗi đòn (DPS 3).
- Kiểm: Build và GameTest (dòng ROCEMELEE Raider phải ghi dmg=8.0). Chưa chơi thử trong game.

## ron-core — Vindicator (Illager): sát thương 6 → 7, dân số 3 → 2
- Theo yêu cầu chủ dự án, vì sau khi Raider lên 8 sát thương thì Vindicator lép vế (đắt hơn, tốn dân số hơn, đánh yếu hơn). DPS 3 → 3,5. Giá 160 lương thực, máu 65, 32 giây giữ nguyên.
- Dân số nằm trong file config (`reignofnether-common-*.toml`): file đã tạo trước đó giữ giá trị cũ (3) cho tới khi sửa dòng dân số của Vindicator hoặc xóa file để tạo lại.
- Kiểm: Build và GameTest (dòng ROCEMELEE Vindicator phải ghi dmg=7.0). Chưa chơi thử trong game.

## ron-core — Số phiên bản 0.1.0-beta.2
- Chủ dự án chọn đây là bản beta chính thức tiếp theo; chủ dự án tự chơi thử trước, chưa phát hành. `build.gradle` và `ReignOfNether.VERSION_STRING` đổi từ `0.1.0-beta.1` sang `0.1.0-beta.2`; jar là `riseofcubicempire-0.1.0-beta.2.jar`.
- Tên file config có kèm số phiên bản nên game tạo file mới với giá và dân số mới (ví dụ Vindicator 2 dân số); chỉnh sửa trong file beta.1 không được chuyển sang. Máy khách và server phải cùng số phiên bản mới vào được nhau.
- Cần chơi thử: dòng phiên bản ở màn hình chính, Steam Vanguard, Steam Tank, Knight ra sớm từ Stable, Raider cần Forge Tent, Vindicator 7 sát thương và 2 dân số.

## ron-core — Musketeer (Villager) mở khóa ngay ở Barracks, nerf nhẹ
- Chủ dự án đồng ý: Villager là phe duy nhất không có lính bắn xa ở công trình lính đầu tiên, nên bỏ điều kiện Blacksmith của Musketeer.
- Nerf kèm theo để không quá mạnh đầu trận: tầm bắn 20 → 16 và tốc độ 0,27 → 0,24 (bằng Pillager của Illager). Giá 195, 45 máu, 8 sát thương x 0,4, 3 dân số giữ nguyên.
- Tooltip Musketeer ghi "Requires only a Barracks."; tooltip Barracks thêm Steam Vanguard (trước đây thiếu).
- Ý định của chủ dự án: sẽ có thêm nâng cấp riêng cho Musketeer về sau (chưa thiết kế, chưa làm).
- Kiểm: Build và GameTest (dòng ROCESPEED Musketeer phải ghi declared=0.24, ROCEDMG vẫn 8.0). Chưa chơi thử trong game. Nếu vẫn quá mạnh: cân nhắc sát thương 8 → 7.

## ron-core — Giả lập trận lính tầm xa (workflow "Balance duels")
- `roce/RangedDuels.java` (namespace riêng `rocebalance`, GameTest thường không chạy nó): hai đội cùng khoảng 960 tài nguyên, cách nhau 35 ô, tự tiến đánh trên sân phẳng ban đêm, không nghiên cứu, không ai điều khiển (không thả diều, không dồn hỏa lực). Mỗi cặp đánh từ cả hai phía. Chạy: Actions > Balance duels (6 máy song song, khoảng 3 phút) hoặc `./gradlew runGameTestServer -PgameTests=rocebalance`.
- Dòng log: `BALANCE|trái|phải|số lính trái|số lính phải|bên thắng|máu còn lại trái|máu còn lại phải|tick`.
- Kết quả (3 lượt, 966 trận, không trận nào hết giờ; số là phần máu còn lại của Musketeer (Villager)): thắng Pillager 53%, Skeleton 46%, Headhunter 57%, đều 6/6. Musketeer trước nerf (tầm 20, tốc độ 0,27) cho kết quả gần như y hệt, vì không thả diều thì tầm và tốc độ ít ảnh hưởng.
- Đội trộn Swordman + Musketeer thắng mọi đội trộn đầu trận của ba phe kia, còn 50–65% máu (24/24 trận).
- Pillager (Illager) thua Skeleton 0/6, Headhunter 1/6. Rocket Soldier (Villager) và Blaze (Nether) thua mọi đối thủ đã thử. Acid Thrower (The Horde) và Mounted Crossbowman (Illager) mạnh nhất nhóm tầm xa.
- Cùng số tài nguyên, gần như mọi lính tầm xa đứng một mình đều thua lính cận chiến khi không ai điều khiển.
- Chưa đổi chỉ số nào theo kết quả này.

## ron-core — Hai công nghệ Musketeer, chỉnh Musketeer / Pillager, sửa đạn Rocket Soldier
- Musketeer (Villager): sát thương 8 → 7. Hai công nghệ mới, icon do chủ dự án vẽ (`textures/icons/research/`):
  - Pressure Gauge, ở War Workshop (phím U): tầm bắn +4 (16 → 20). Giá 250 gỗ, 250 vàng, 90 giây.
  - Imbued Gunpowder, ở Blacksmith (phím I): sát thương +1,5. Giá 200 gỗ, 400 vàng, 120 giây. Nút ẩn cho tới khi xong Gunpowder, rồi thay đúng chỗ nút Gunpowder (`RoceResearch.requires` giờ ẩn nút thay vì chỉ khóa; chưa công nghệ nào khác dùng). Đủ Gunpowder + Imbued: 7 → 9.
- Pillager (Illager): sát thương 6 → 7; bắn công trình khi cưỡi cũng tăng theo.
- Rocket Soldier (Villager), nguyên nhân bắn yếu: (1) đạn chỉ gây sát thương nổ bán kính 1 (4–5), bỏ qua chỉ số sát thương và cả công nghệ Gunpowder; (2) ngắm vào chỗ mục tiêu đang đứng nên trượt lính đang chạy. Sửa: trúng trực tiếp gây đúng sát thương của lính (không cộng thêm nổ vào cùng mục tiêu), và bắn đón đầu. Với 9 sát thương thì thành quá mạnh (thắng Musketeer còn 70% máu) nên hạ xuống 6. Sát thương lên công trình (7,5) không đổi.
- Test mới: `musketeerTechsRaiseDamageAndRange`, `rocketDirectHitDealsAttackDamage`. GameTest 2/2 "All 77 required tests passed".
- Giả lập (3 lượt, 1320 trận, phần máu còn lại): Musketeer thắng Pillager 36% (trước 53%), Skeleton 24% (trước 46%), Headhunter 49% (trước 57%); đủ công nghệ thì 54% / 51% / 65%. Pillager thắng Headhunter 6/6 (trước 1/6), vẫn thua Skeleton. Rocket Soldier thắng bốn lính tầm xa đầu trận, vẫn thua mọi lính cận chiến đã thử.
- Phát hiện: Swordman (Villager) thắng Vindicator, Raider, Zombie, Brute 24/24 trận cùng giá, còn 50–65% máu; đây là lý do chính các đội có Swordman luôn thắng. Chưa chỉnh.
- Cần xem trong game: hai icon, vị trí nút, đạn Rocket Soldier đón đầu.

## ron-core — Steam Tank đổi tên thành Steam Engine; Pressure Gauge mở khóa súng phòng không của nó
- Theo yêu cầu chủ dự án: đơn vị Steam Tank (Villager, War Workshop) có tên mới là Steam Engine (ID nội bộ `steam_tank_unit`, lớp `SteamTankUnit` và dòng config "Steam Tank Config" giữ nguyên). Các mục cũ trong file này vẫn ghi tên cũ.
- Hai súng phòng không của Steam Engine chỉ bắn khi chủ đã nghiên cứu Pressure Gauge (`RoceTech.flakGuns`); Steam Engine có sẵn trên sân cũng bắn được ngay khi nghiên cứu xong. Pressure Gauge vẫn cho Musketeer +4 tầm bắn, giá 250 gỗ + 250 vàng, 90 giây. Cận chiến, phá công trình và cán lính không đổi.
- `steamTankFlakShootsFlyers` kiểm cả hai: chưa nghiên cứu thì không bắn, nghiên cứu xong thì bắn quân bay địch và tha quân mình.
- Chưa chơi thử trong game.

## ron-core — Vũ khí không còn cộng sát thương ngầm
- Nguyên nhân: đòn cận chiến = sát thương gốc + sát thương của vật phẩm cầm tay (`AttackerUnit.getWeaponDamageModifier`). RoN đặt phần của vật phẩm về 0 cho lính của họ; 6 đơn vị ROCE thiếu bước đó. (Mục đo cận chiến cũ ghi "phần lớn là thiết kế" là kết luận sai.)
- Sát thương mỗi đòn, cũ → mới: Swordman (Villager) 10 → 7, Knight (Villager) 12 → 9, Nordic Troops (Illager) 14 → 9 (lao ném vẫn 6), Camel Rider (Illager) 14 → 9, Zombie Brute (The Horde) 13 → 9, Piglin Doctor (Nether) 10 → 2.
- Sát thương lên công trình chỉ tính theo số gốc, nên khi số gốc bằng số thật thì tăng theo: Swordman 5 → 7, Knight 7 → 9, Camel Rider 6 → 9, Zombie Brute 5 → 9. Nordic Troops giữ 6 (gốc 6, rìu cộng rõ ràng +3).
- Lính cận chiến mới: dùng `RoceWeapons.looksOnly(...)` cho vũ khí. Test `weaponsAddNoHiddenDamage` quét mọi đơn vị tấn công (trừ lính thợ) và báo tên con nào bị cộng ngầm. GameTest 2/2 "All 78 required tests passed".
- Giả lập (3 lượt, 1644 trận, cùng giá, không công nghệ, phần máu còn lại): Swordman thắng Vindicator 51% (trước 65%), Raider 21% (trước 50%), Zombie 46% (trước 60%), Brute 51% (trước 63%), hòa Camel Rider, thua Zombie Brute 28%. Swordman 6 sát thương vẫn thắng Raider 6/6. Swordman + Musketeer: thắng Raider + Pillager 31% (trước 45%), Vindicator + Pillager 41% (trước 56%), Zombie + Skeleton 45% (trước 58%), Brute + Headhunter 52% (trước 64%); hòa Nordic Troops + Pillager; thua Zombie Brute + Skeleton 5/6.
- Còn lệch: Zombie Brute mạnh nhất nhóm cận chiến (thắng mọi đối thủ đã thử trừ Camel Rider, 2/6); Vindicator và Brute yếu nhất. Chưa chỉnh. Giả lập chạy 8 phần song song.

## ron-core — Zombie Brute (The Horde) sát thương 9 → 7
- Lý do: sau khi bỏ sát thương vũ khí ngầm, Zombie Brute mạnh nhất nhóm cận chiến (giáp 50%). Sát thương lên công trình cũng theo số gốc: 9 → 7 (trước đợt sửa vũ khí là 5). Máu, giáp, giá không đổi. GameTest 2/2 "All 78 required tests passed".
- Giả lập (3 lượt, 1716 trận, cùng giá, không công nghệ, phần máu còn lại): Zombie Brute gặp Swordman 8% (trước 28%), Knight 35% (trước 52%), Raider 26% (trước 45%), Vindicator 54% (trước 61%), Brute 58% (trước 61%), Zombie 51% (trước 64%), Piglin Tarkan 9% (trước 33%); hòa Nordic Troops (trước thắng 32%); thua Camel Rider 31% (trước gần hòa). Zombie Brute + Skeleton gần hòa Swordman + Musketeer (7%, 5/6), thua Nordic Troops + Pillager 35%, thắng Raider + Pillager 30%, Vindicator + Pillager 54%, Brute + Headhunter 62%.
- Bản thử 8 sát thương vẫn thắng Swordman 6/6 và Nordic Troops 6/6 nên giữ 7. Còn lệch: Vindicator (Illager) và Brute (Nether) yếu nhất nhóm cận chiến. Chưa chơi thử trong game.

## ron-core — HUD hiện đúng sát thương thật của nhóm đạn nổ và Boomhand Gunner
- Đạn nổ gây sát thương theo vụ nổ, không theo chỉ số gốc, nên HUD hiện sai. Giờ hiện sát thương khi trúng trực tiếp lính không giáp (số đo): Bombard Cannon (Villager) 12 → 18, Mounted Catapult (Illager) 9,7 → 13, Airship (Illager) 9 → 13, Corpse Wagon (The Horde) 8 → 13, Gilded Tusker (Nether) 14 → 4. Boomhand Gunner (Villager) hiện "3x5" (5 viên mỗi loạt). Chỉ đổi số hiển thị, không đổi sức mạnh.
- Ghast (Nether) giữ số 8 của RoN: code RoN đã chỉnh để trúng trực diện ra khoảng 8; số đo 4,5–5,6 là do bắn chéo từ trên xuống.
- `AttackerUnit.getShownDamage()` / `getShownProjectiles()`; test `hudDamageMatchesRealHits` so số trên HUD với sát thương thật (sai lệch tối đa 1,1). Đổi bán kính nổ của các đơn vị này thì phải sửa số theo.
- Cần xem trong game: chữ "3x5" có vừa khung không.

## ron-core — Gilded Tusker (Nether) đánh lính mạnh hơn
- Trúng trực tiếp gây đủ sát thương gốc 14 (trước khoảng 4, chỉ có vụ nổ nhỏ), và bắn đón đầu lính đang chạy, cùng cách với Rocket Soldier (`DirectHitShooter`). Vụ nổ nhỏ vẫn làm bị thương địch đứng cạnh. HUD hiện 14 trở lại, đúng số thật. Sát thương lên công trình, tầm bắn, tốc độ bắn, giá không đổi. GameTest 2/2 "All 79 required tests passed" (`hudDamageMatchesRealHits` đo Gilded Tusker trúng ra 14 ± 1,1).
- Giả lập (3 lượt, 2076 trận, cùng giá, không công nghệ, phần máu còn lại): 3 Gilded Tusker đứng một mình thắng Pillager 5/6 (15%), Headhunter 6/6 (36%), thua Musketeer, Skeleton và mọi lính cận chiến. Brute + Gilded Tusker thắng Vindicator + Pillager 22%, Zombie + Skeleton 25%, Brute + Headhunter 36%; ngang Raider + Pillager; thua Swordman + Musketeer 24%, Nordic Troops + Pillager 36%. Bản thử 10 sát thương thua cả Pillager; bản 18 thắng cả bốn lính tầm xa đầu trận.
- Phát hiện, chưa chỉnh: Corpse Wagon (The Horde, giá 135) một mình thắng MỌI đối thủ đã thử 6/6, còn 58–94% máu; Cannon (Villager) và Mounted Catapult (Illager) cũng thắng gần hết. Lưu ý giả lập: quân đi thành cụm, không né đạn, nên vũ khí nổ lan được lợi hơn so với người chơi thật.
- Chưa chơi thử trong game.

## ron-core — Corpse Wagon (The Horde) gây ít sát thương nổ lên lính hơn
- Vụ nổ của Corpse Wagon gây 8 lên lính khi trúng trực tiếp (trước 13), các lính đứng cạnh cũng giảm cùng tỉ lệ (`CorpseWagonUnit.blastUnitMult`, áp ở `UnitServerEvents.onEntityDamaged`). HUD hiện 8. Sát thương lên công trình, đám mây dịch bệnh, máu, tầm bắn, giá không đổi. GameTest 2/2 "All 79 required tests passed".
- Giả lập (3 lượt, 2136 trận, cùng giá, không công nghệ, phần máu còn lại của đội toàn Corpse Wagon): gặp Swordman 32% (trước 72%), Knight 12% (trước 58%), Camel Rider 39% (trước 65%), Nordic Troops 23% (trước 58%), Raider 46% (trước 74%), Vindicator 64% (trước 79%), Musketeer 74% (trước 88%). Giờ ngang Cannon (Villager) và Mounted Catapult (Illager) khi gặp lính cận chiến. Bản thử 6: thua Nordic Troops 0/6 và Swordman 2/6; bản thử 10: vẫn thắng hết 6/6.
- Còn lệch: Zombie + Corpse Wagon vẫn thắng mọi đội hình đã thử 6/6 (23–58% máu). Cả ba xe công thành nổ lan đều rất mạnh trong giả lập vì quân đi thành cụm và không né; chưa đo đội hình có Cannon hoặc Mounted Catapult. Cần chơi thử trước khi giảm tiếp.

## ron-core — Corpse Wagon (The Horde) có tầm bắn tối thiểu 6 khối
- Vai trò theo chủ dự án: như Meat Wagon (Warcraft 3), khắc chế bộ binh và lính tầm xa đi thành cụm. Vì vậy địch trong vòng 6 khối thì xe không bắn được; xe tự quay sang địch ở xa hơn, không có thì ngừng bắn. Dùng cơ chế `getMinAttackRange` của RoN, nối thêm vào `UnitBowAttackGoal`. Sát thương 8, bắn công trình, giá không đổi. HUD hiện tầm "6-22"; chú thích đơn vị ghi rõ điểm mạnh và yếu.
- Test `corpseWagonHasMinimumRange`: ra lệnh bắn địch ở 4 khối thì xe quay sang địch ở xa và không làm địch gần mất máu; chỉ còn địch gần thì không bắn. GameTest 2/2 "All 80 required tests passed".
- Giả lập (3 lượt, 2436 trận, cùng giá, phần máu còn lại của Corpse Wagon; không tầm tối thiểu → có, đo cùng lượt): Knight 23% (5/6) → 16% (3/6), Camel Rider 36% (6/6) → 24% (5/6), Piglin Tarkan 41% (6/6) → 9% (3/6), Nordic Troops 10% → 5%, Swordman 29% → 19%, Raider 45% → 41%, Musketeer 71% → 73%. Tầm tối thiểu 4 gần như không có tác dụng. Thử thêm giáp 8 → 3: Knight thắng 6/6, Piglin Tarkan thắng 5/6, Camel Rider 3/6, Corpse Wagon vẫn thắng cả bốn lính tầm xa đầu trận còn 68–86%. Chưa áp dụng.
- Đội hình: Swordman + Cannon và Raider + Mounted Catapult cũng thắng mọi đội hình không có xe nổ lan, và đều thắng Zombie + Corpse Wagon 6/6. Nên đây là đặc điểm chung của xe nổ lan trong giả lập, không riêng The Horde.
- Cần xem trong game: chữ "6-22" có vừa khung không.

## ron-core — Corpse Wagon (The Horde) giáp 8 → 3
- Giảm sát thương nhận từ 30% xuống 10% để kỵ binh khắc được xe. Mọi thứ khác không đổi.
- Giả lập (3 lượt, 2094 trận, cùng giá; thiếu một phần log do GitHub trả lỗi 502 nên vài cặp chỉ có 4 trận): Corpse Wagon thua Knight 0/6, Piglin Tarkan 1/6, Nordic Troops 1/6, Swordman 0/6; ngang Camel Rider 3/6; vẫn thắng Raider 4/6, Vindicator, Zombie, Brute, Zombie Brute và cả bốn lính tầm xa đầu trận (66–87% máu). Zombie + Corpse Wagon vẫn thắng các đội hình không có xe nổ lan, nhưng sát hơn trước Swordman + Rocket Soldier (8%, 4/6).
- Test `wideUnitsLeaveObstacles` thỉnh thoảng hỏng (3 lần trong các log còn giữ, hai lần từ trước thay đổi này) vì vùng đất test rộng chưa được nạp ("chunk ticking=false"), lính đứng im. `flatArea` giờ ép nạp các chunk của vùng test. Không liên quan đến game.
- Chưa chơi thử trong game.

## ron-core — Đánh giá cân bằng quân sự 4 phe (giả lập đội hình trọn phe)
- Workflow "Balance duels" có thêm lựa chọn `set=factions` (`RangedDuels.factionDuels`): đội hình từng phe cùng tổng giá theo giai đoạn, và các quân lớn đấu nhau. 1328 trận, 16 trận mỗi cặp. Chỉ để đo, không đổi chỉ số nào. Không công nghệ, không anh hùng, không phép bấm tay, không điều khiển, gần như không có quân bay (chỉ một Ghast trong đội Nether cuối trận).
- Đầu trận: Villager thắng cả ba phe 16/16; The Horde thắng Illager và Nether 16/16; Illager ngang Nether (10/16).
- Giữa trận, không xe công thành: Villager ngang The Horde (8/16), cả hai thắng Illager (14/16, 16/16); Nether thua cả ba phe 0/16.
- Có xe công thành: Villager (Cannon, cần Castle), Illager và The Horde sát nhau; Villager chưa có Castle (Rocket Soldier) thua Illager và The Horde 0/16; Nether thua cả ba 0/16.
- Cuối trận: Illager thắng cả ba phe 16/16; Villager thắng The Horde và Nether 16/16; The Horde thắng Nether 14/16.
- War Bear (Illager) thắng mọi quân lớn khác 16/16, còn 61–94% máu: mỗi đòn 14 sát thương cộng 10,5 cho tối đa 6 địch xung quanh, lại làm chậm. Ravager (Illager), Hoglin, Marauder (Nether) ở cuối bảng.
- Xu hướng chung: đơn vị ROCE thêm vào (Swordman, Zombie Brute, Nordic Troops, Camel Rider, War Bear, Steam Vanguard) mạnh hơn đơn vị gốc RoN cùng giá (Brute, Vindicator, Headhunter, Hoglin, Marauder, Ravager). Nether dùng nhiều quân gốc nhất nên yếu nhất.
- Warden, Wraith và Skeleton Vanguard (The Horde) còn trong mã nhưng không công trình nào huấn luyện, nên không đưa vào đội hình.

## ron-core — Cân bằng đợt 2: War Bear yếu đi, quân Nether và Vindicator mạnh lên
- Lỗi đã sửa: đòn lan của War Bear (Illager) khai báo 75% nhưng `LivingEntityMixin` luôn thay sát thương cận chiến bằng sát thương gốc, nên cả 6 địch xung quanh đều ăn đủ 14. (Mục đánh giá phía trên ghi 10,5 là sai.) Giờ tỉ lệ khai báo có tác dụng thật.
- War Bear: máu 260 → 220, đòn lan 40% (5,6) cho tối đa 3 địch.
- Nether: Brute sát thương 5 → 7, máu 55 → 60; Headhunter sát thương 4,5 → 6; Hoglin sát thương 5 → 8, máu 75 → 100; Marauder sát thương 7 → 11, máu 140 → 200; Piglin Tarkan sát thương 6 → 8; Gilded Tusker bán kính nổ 1,2 → 2,0 (bằng Cannon).
- Vindicator (Illager): sát thương 7 → 8, máu 65 → 75. Giá mọi đơn vị giữ nguyên. Sát thương lên công trình của các lính này tăng theo sát thương gốc.
- GameTest 2/2 "All 81 required tests passed"; test mới `warBearSwipeIsWeakerThanItsBite`.
- Giả lập (`set=factions`, 672 trận, 8 trận mỗi cặp, số là phần máu còn lại hơn địch): khi có xe công thành và chưa có công nghệ, cả bốn phe nằm trong ±16%. Cuối trận Illager và Villager ngang nhau (5/8), trước đó Illager thắng hết. Đầu trận Nether thắng The Horde và Illager 8/8, thua Villager 0/8. Giữa trận không xe, Nether vẫn thua cả ba phe 0/8 (25–34%, trước đó 36–44%).
- Có công nghệ (nâng cấp chiến đấu của từng phe): Nether tụt lại rõ, thua cả ba phe 0/8 ở giữa trận và khi có xe (26–53%), vì không có công nghệ tăng sát thương hay giáp cho lính.
- The Horde cuối trận vẫn thua Villager 28% và Illager 38%. Đã thử thêm 2 Warden thay Bonecrack Crawler: vẫn thua (17% và 30%), 5 Warden thua mọi quân lớn cùng giá, nên chưa đưa Warden trở lại (giả lập không bấm Sonic Boom). Bonecrack Crawler tăng máu và sát thương cũng gần như không đổi kết quả, nên giữ nguyên.
- Villager vẫn thắng cả ba phe 8/8 ở đầu trận (38–47%).
- Bộ `set=factions` giờ có cả trận bật công nghệ; workflow chạy 16 phần song song.
- Chưa chơi thử trong game.

## ron-core — Hai công nghệ mới của Nether ở Bastion: Netherite Forging và Magic Fire
- Netherite Forging (200 gỗ, 300 vàng, 100 giây, phím Y): Brute, Marauder, Hoglin (cả Armoured Hoglin), Piglin Tarkan, Wither Skeleton +1 sát thương và +2 giáp.
- Magic Fire (150 gỗ, 350 vàng, 110 giây, phím U): Headhunter, Ghast, Gilded Tusker đốt cháy địch trúng đòn 3 giây, không đốt quân mình. Blaze +1 sát thương thay cho đốt, vì đạn của nó vốn đã đốt 5 giây.
- Icon do chủ dự án gửi (64x64). Chú thích Bastion ghi thêm hai công nghệ. Giá nằm trong config, file config cũ tự thêm mục mới.
- Test mới `netherTechsForgeAndBurn` (chỉ số trước và sau, cháy khi có công nghệ, không cháy khi chưa có, không đốt quân mình). GameTest 2/2 "All 82 required tests passed".
- Giả lập có công nghệ (`set=factions`, 720 trận, 8 trận mỗi cặp; phần máu Nether thua, trước → sau): giữa trận gặp Villager 53% → 36%, The Horde 44% → 23%, Illager 35% → 17%; có xe công thành gặp Villager 35% → 17%, The Horde 48% → 11%, Illager 26% → 7%; cuối trận gặp Villager 47% → 36%, Illager 42% → 36%, còn The Horde thì từ thua 17% thành ngang (6/8 trận, hơn 4%).
- Blaze vẫn thua Musketeer, Skeleton và Zombie 0/8 cả khi có Magic Fire. Chưa chỉnh.
- Cần xem trong game: icon, vị trí hai nút ở Bastion, dòng chú thích nghiên cứu của Bastion có tràn khung không.

## ron-core — Magic Fire (Nether): Blaze +2 sát thương
- Blaze được +2 thay vì +1 (theo chủ dự án). Các hiệu ứng khác của Magic Fire giữ nguyên. GameTest 2/2 "All 82 required tests passed", `netherTechsForgeAndBurn` kiểm tra số mới.
- Giả lập (768 trận, 8 trận mỗi cặp), Blaze có Magic Fire thua sát hơn nhưng vẫn 0/8: Zombie 36% → 14%, Skeleton 45% → 33%, Musketeer 70% → 56%; đo thêm Pillager 33%, Headhunter 39%, Swordman 67%.
- Nguyên nhân Blaze yếu: sát thương gốc trong mã gốc RoN chỉ 0,01 mỗi phát (1 phát/giây), gần như toàn bộ sát thương là lửa cháy. Chưa đổi.
- Đội hình Nether trong giả lập không có Blaze nên kết quả gần như lượt trước. Có xe và có công nghệ: thua Villager 25% (lượt trước 17%), The Horde 13%, Illager 2%; chênh giữa hai lượt là dao động của giả lập.

## ron-core — Blaze (Nether): sát thương gốc 0,01 → 2
- Sát thương trực tiếp mỗi phát 2, có Magic Fire là 4, cộng với lửa cháy 5 giây như cũ. Giá, máu, tầm và tốc độ bắn giữ nguyên.
- Test mới `blazeFireballHitsOnce`: một quả cầu lửa gây đúng 2 cho lính thường, lính đang cháy (đạn xuyên qua) và khi bắn Firewall Shot, không trúng nhiều lần. GameTest 2/2 "All 83 required tests passed".
- Giả lập (768 trận, 8 trận mỗi cặp). Chưa có Magic Fire vẫn thua 0/8 nhưng sát hơn: Zombie 59% → 19%, Skeleton 69% → 32%, Pillager 68% → 35%, Headhunter 69% → 39%, Musketeer 80% → 58%, Swordman 84% → 70%. Có Magic Fire: thắng Zombie 7/8, Skeleton 5/8, ngang Pillager 3/8, thua Headhunter 1/8, Musketeer 0/8, Swordman 0/8.
- Chưa chơi thử trong game.

## ron-core — Nâng cấp cờ chuyển từ Castle (Villager) sang Woodland Mansion (Illager)
- Castle Flag đổi tên thành Captain's Banner, nằm ở Woodland Mansion (phím T). Giá giữ nguyên: 200 lương thực, 150 gỗ, 150 vàng, 90 giây. Castle không còn nghiên cứu này và nút Promotion.
- Nghiên cứu xong thì nút Promotion hiện ở mọi Woodland Mansion: phong một Pillager, Vindicator hoặc Evoker trong tầm 20 ô làm Captain, tăng tốc quân mình trong 10 ô. Mỗi Mansion một Captain, hồi 120 giây. Bỏ Militia khỏi danh sách vì đó là lính Villager.
- Sửa lỗi kèm theo: ở Castle, nghiên cứu xong không mở được gì, vì mã đi tìm len trắng, đỏ hoặc xám nhạt mà mẫu Castle của mod chỉ có len xanh. Giờ xét theo công nghệ của người chơi, không sửa mẫu nhà.
- Test mới `mansionPromotesOneCaptain`. GameTest 2/2 "All 84 required tests passed".
- Cần xem trong game: nút nghiên cứu và nút Promotion ở Mansion, cờ trên đầu Captain, độ rộng chú thích.

## ron-core — Skeleton Vanguard (The Horde) trở lại ở Crypt; Zombie Piglin và Zoglin lấy ở đâu
- Skeleton Vanguard: phím E ở Crypt, giá RoN 100 lương thực, 75 gỗ, 35 giây, 3 dân số. 60 máu, 7 sát thương, giảm 40% sát thương tầm xa. Nhận thêm Serrated Bones và Bone Plating của Bone Pit (trước đó không được tính). Test mới `skeletonVanguardGetsBonePitTechs`.
- Giả lập cùng giá, 8 trận mỗi cặp: thắng Pillager 8/8, Headhunter 8/8, Musketeer 7/8; thua 0/8 trước Swordman, Vindicator, Brute, Zombie, Chainhook Brute. Đội hình giữa trận đổi 4 Chainhook Brute lấy 3 Skeleton Vanguard yếu đi rõ (gặp Illager từ thắng 8/8 còn 1/8, gặp Nether từ 8/8 còn 1/8). Chưa chỉnh số.
- Zombie Piglin và Zoglin không huấn luyện được, đúng cơ chế RoN: Drowned (mở ở Laboratory) giết Grunt, Brute, Headhunter, Marauder thì thành Zombie Piglin; giết Hoglin, Armoured Hoglin thì thành Zoglin, thuộc chủ của Drowned. Chỉ gặp khi đấu với Nether. Piglin Tarkan và các lính Nether mới khác chưa có trong danh sách. Test mới `drownedRaisesZombiePiglinsAndZoglins`.
- Khung test: hai test cũ (`corpseWagonShellsFoe`, `knightDetoursWithChangingOrders`) hỏng khi thứ tự chạy đổi, vì lính sót của nhóm test trước và vì đất quanh khu test chưa tạo xong. Giờ mọi nhóm test đều dọn lính (có unit test canh), và đất quanh khu test được tạo trước. GameTest 2/2 "All 86 required tests passed".

## ron-core — The Horde: Chainhook Brute mới và Abomination; sửa hoạt ảnh bị ngược
- Chainhook Brute (Crypt): mẫu, hoạt ảnh, icon mới của chủ dự án, có 10 màu đội. Chỉ số và giá giữ nguyên. Clip phóng móc `hook_cast` có trong tệp nhưng chưa dùng vì chưa có kỹ năng.
- Abomination (Stronghold, phím E): 280 lương thực, 60 gỗ, 120 vàng, 60 giây, 6 dân số. 250 máu, giáp 4, 8 sát thương, 0,5 đòn/giây, giảm 20% sát thương tầm xa, đi chậm, cháy dưới nắng như Zombie. Đòn thứ ba là Double Chop: dao thứ hai chém thêm mục tiêu và tối đa 2 địch bên cạnh, 60% sát thương. Hưởng Serrated Bones và Bone Plating của Bone Pit.
- Giả lập (960 trận, 8 trận mỗi cặp). Đánh riêng cùng giá: thắng Headhunter, Musketeer 8/8, ngang Vindicator 4/8, thua Swordman, Knight, Brute, Steam Vanguard, War Bear 0/8. The Horde cuối trận khi thay 4 Bonecrack Crawler và 6 Chainhook Brute bằng 3 Abomination: gặp Villager từ thua 8/8 thành thắng 8/8, gặp Nether từ thua 8/8 thành thắng 7/8, gặp Illager vẫn thua nhưng sát hơn (35% → 18%). Bản đầu 260 máu, 10 sát thương mạnh quá nên đã giảm.
- Sửa lỗi hiển thị cũ: tệp Blockbench 4.x lưu góc xoay ngược dấu, công cụ chuyển đổi chưa xử lý. Steam Vanguard đâm giáo ra sau, tay ném của Acid Thrower cắm vào thân xe, Piglin Tarkan và War Bear đánh ngược. Đã sửa Steam Vanguard, Steam Engine, Wizard, Boomhand Gunner, Cannon, War Bear, Piglin Tarkan, Piglin Doctor, Acid Thrower, Bonecrack Crawler, Flittermass Swarm, Scout Eye; bánh Corpse Wagon không còn quay lùi.
- Sửa lỗi: nghiên cứu Husk và Drowned biến cả Chainhook Brute thành Husk/Drowned. Giờ chỉ biến Zombie.
- Test mới `abominationDoubleChopsEveryThirdBlow`, `huskResearchKeepsTheHordeHeavies`. GameTest 2/2 "All 88 required tests passed".
- Cần xem trong game: cỡ hai mẫu, nhịp chém so với lúc mất máu, icon, nút ở Stronghold, và hoạt ảnh các lính vừa sửa.

## ron-core: Hook Pull (Chainhook Brute) and Poison Aura (Abomination), The Horde
Art: the owner's "Horde FX V2" pack (`tools/art_horde/horde_heavies/FX_VI.txt`): new clips `hook_pull` and `poison_aura`; geometry, texture and the old clips are unchanged. Ability icon drawn from the model's own hook.
- **Hook Pull** (Chainhook Brute, key Q, right click for auto-cast, 20 s cooldown, reach 7): click an enemy unit. The Brute walks into reach, stops, throws; the hook lands after 0.9 s, the target is stunned for about 0.75 s and dragged to 1.75 blocks from the Brute, who then attacks it. No damage of its own.
- It must refuse: heroes, flyers, cavalry and riders, engines (Steam Engine, Mounted Catapult, Corpse Wagon...), units as wide as a War Bear or wider, buildings, allies. A wall between them makes the hook miss or stops the pull. A new order does not cancel a thrown hook; Stop, a stun or death does.
- Look at: the chain reaches exactly to the target near (3 blocks) and far (7), the target slides smoothly, and after a miss the chain comes back.
- **Poison Aura** (Abomination, always on): green ring; living enemy units inside about 3 blocks get Poison I (about 1 damage a second, never kills), gone 2 s after leaving. Not the undead, engines, allies or neutral animals. Several Abominations do not add up.
- GameTests: `hookPullDragsAnEnemy`, `hookPullPicksItsTargets`, `abominationAuraPoisonsLivingEnemies` (batch `roce_hook`).
- Abomination damage 8 -> 7 to pay for the aura. Simulation (1104 fights, 8 per pairing, equal cost): alone it beats Headhunter, Musketeer, Vindicator, Brute 8/8 and Knight 7/8, loses 0/8 to Swordman, Steam Vanguard, War Bear, Wither Skeleton, Chainhook Brute. Late game The Horde army with 3 of them: Villager 7/8, Nether 6/8, Illager 0/8 (17% left). Hook Pull on auto-cast changes the result of whole armies very little (it is worth more when aimed by hand).
- Fixed: a rare crash while loading on the first launch of a new version ("ResourceCostConfigEntry.getWood() is null", seen once in over 100 CI runs): Forge re-read the cost config it had just written while the mod was reading it.

## ron-core: gold border on every upgrade button
All upgrade (research) buttons of the four factions, 52 classes, now use `textures/hud/icon_frame_gold.png` (new, shiny gold) in place of the bronze frame; the icons inside are untouched. Unit, building and ability buttons keep the grey frame, so upgrades stand out. Seen in the running game on the Bone Pit (The Horde): three buttons and a tooltip. To check: the same frame while an upgrade is in the queue, and greyed out when it cannot be researched.

## ron-core: Steam Engine drives smoothly, HUD portraits of the big units fit their frame
- Steam Engine (Villager): the unit itself moved evenly (0.062 blocks per tick, measured); the twitching came from the drawing. The hull turned 4 to 15 degrees per tick at every bend of the block path, and the `move` and `idle` clips replaced each other at each start and halt, so wheels and hull jumped.
- Now the drawn hull follows its heading softly (at most 8 degrees per tick), the wheels turn exactly with the distance driven and keep their angle when it halts, the rocking fades in and out, and the steam trails behind while driving. Visual only: speed, path, reach and damage are unchanged.
- HUD portraits that were too low or too big now show the whole unit: Steam Engine (Villager); War Bear, War Wagon, Airship, Mounted Catapult (Illager); Chainhook Brute, Abomination, Corpse Wagon, Acid Thrower (The Horde); Lava Tank, Gilded Tusker (Nether). The Abomination's poison ring is not drawn in the portrait.
- Check in game: select each of these units and look at the portrait; send a Steam Engine around a building and stop it halfway.

## ron-core: Steam Engine flak aims at the flyer it shoots
- Steam Engine (Villager, with Pressure Gauge): the rockets of the flak used to burst at a fixed spot in front of the hull, even when the enemy flyer was behind it. They now leave the two launch tubes and burst on the flyer, and the gun on the roof turns and lifts towards it (it holds its aim for 1.5 s, then returns). If the flyer dies the rockets finish at its last place. The spark trail starts at the launch tubes too.
- Damage (4), rate (every 10 ticks) and range (18) are unchanged. The HUD portrait no longer plays the rockets.
- `steamTankFlakShootsFlyers` also checks that the client is told which flyer is the target.
- Check in game: research Pressure Gauge, let an Airship or a Gyrodyne of an enemy circle a Steam Engine.

## ron-core: release check for the beta (names, jar, notes)
- The welcome message, the key binding category and the config screen said "Reign of Nether"; they now say "Rise of Cubic Empire" (all languages). The hint about server hosting still points to Reign of Nether's own page.
- Jar: carries the GPL-3.0 text (`META-INF/LICENSE`), real vendor name, link to GitHub Issues. Two unused structures of unconfirmed origin (`roce_dark_tower`, `roce_portal_blue`) are left out of the jar; the source files stay.
- Persian (`fa_ir`): three missing commas made the whole language file unreadable; fixed.
- `README.md` and `BETA_NOTES.md` rewritten: they still described the old mod (id `aoe2`, two resources).
- Checked: the release jar on a real Forge 47.4.0 dedicated server; one client joined, RTS camera, minimap and a small battle worked. A client with another mod version is refused with a clear message.
- Not checked: several players at once, a full match, sounds.

## ron-core: explosive shells burst on the target
- Bug: a shell burst where it was before its last step, up to 1.6 blocks short of the unit it hit. Its damage therefore depended on the distance: Cannon (Villager) 11 to 16 where the HUD said 18, Mounted Catapult (Illager) 10 to 17 where it said 13. It also made `hudDamageMatchesRealHits` fail once in a while (1 of 5 runs), so that was not a flaky test.
- Now the shell bursts at the point where it touches the unit. The full blast is about 18, so the damage to units is scaled to keep the old average: Cannon 14 (HUD now 14), Mounted Catapult 13, Corpse Wagon (The Horde) 8, at every distance. Damage to buildings and the Greatbolt are not scaled. Shots that land on the ground are unchanged.
- New GameTest `shellsBurstOnTheTarget`: 8 distances from 5 to 16 blocks; it fails on the old code. GameTest 3/3 "All 92 required tests passed".
- Balance runs (728 duels, 1104 army fights): Corpse Wagon about as before. Cannon and Mounted Catapult do a little better against cavalry than before (Cannon beat Knight and Camel Rider 2/2, was 1/2 and 0/2; few fights). Late The Horde army with Abomination against Villager 8/8 -> 4/8, against Nether 7/8 -> 2/8. Nether is still the weakest army in the middle and late game.

## ron-core: Essential Mod buttons stay and are declared
- Owner's decision: the Essential Mod buttons inherited from Reign of Nether stay in the release. `BETA_NOTES.md` says what they do; the Modrinth page needs the "Contains advertising" disclosure. No code change. Not clicked through in game.

## ron-core: credits of the current version
- `CREDITS.md`: table of who made the newer unit models, weapons, logo and icons (from the owner), and a correction: the current version is built on Reign of Nether's source code, the file still said that no code was copied. The jar now carries `CREDITS.md` too. Still open: maker of the new Chainhook Brute, origin of its Mutant Zombie reference, name for the Acid Thrower.

## ron-core: Abomination (The Horde) is now called Stitched Hulk
- New name in the unit tooltip, the Stronghold's list and the production button. Internal id (`abomination_unit`), config line and older notes keep the old name, so saves and configs are not affected.
- Credits: Acid Thrower is Long's own model; Chainhook Brute after a CC BY "Mutant Zombie". The author of that model is not known yet; add name and link when found.
- Check in game: Stronghold menu and the unit's name on the HUD.

## ron-core: credits say that AI tools were used on the models
- `CREDITS.md` and `README.md`: models by Nova Studio, @Hieu02 and Long were made by the artists and then refined with AI tools (told to the owner by the artists). Text only. Still open: which models exactly.

## ron-core: documents in English
- Owner's rule (2026-12-28): credits and documents in the repository are written in English. The rule is in `AGENTS.md` and `docs/HANDOFF_RON_CORE.md`.
- Translated: `AGENTS.md`, the documents about the current mod in `docs/` (handoff, plan, quality bar, building names, faction blocks, future ideas) and the READMEs in `custom_buildings/`. `docs/QUALITY_BAR.md` also says now that models were refined with AI tools.
- Not translated yet: older entries of this file, the documents of the old mod (`docs/CIV_*`, `docs/NAVAL_*`, `docs/PROMPTS_*`, `HANDOFF.md`, `DESIGN_IDEAS.md` and others), comments in `tools/`. Text only, no code change.

## ron-core: faces that shared a plane, stray blue pixels on the Cannon
- All 23 unit and prop models and 3 weapons (Nordic Troops' javelin and sword, Raider's spear; Illager) had faces lying exactly in the same plane, which can flicker when the camera moves. Worst: Acid Thrower (The Horde). They are now 0.002 blocks apart (a few stacked ones up to 0.014); the detail goes on top. Shapes, UVs and animations are unchanged. New tool `tools/separate_coplanar.py`: run it after `tools/gen_bbmodel_entity.py` for every new model (`--check` only reports).
- Cannon (Villager) and its Greatbolt: 5 bright blue pixels in the brown wood of the textures are brown again. The artists' source files in `tools/art_*` are not changed, so converting them again brings both faults back until the tool is run and the pixels are repainted.
- New unit test `modelFacesDoNotShareAPlane` (fails on the old models).
- Check in game: Acid Thrower, Corpse Wagon, War Bear, War Wagon, Lava Tank and Cannon from the RTS camera while rotating; the inside of the Cannon's barrel is dark.
- Known, not changed: stretched textures on Mounted Catapult, Gyrodyne, Steam Engine and Gilded Tusker; uneven pixel size on Piglin Doctor, Corpse Wagon and Acid Thrower.

## ron-core: War Wagon (Illager) texture no longer stretched
- Every face showed one whole 16x16 swatch whatever its size, so long beams were smeared up to 45 times and small bolts were squeezed. Each face now has its own piece of texture at 2 pixels per model unit, painted from the same swatches: same colours, frames, rivets and plank lines. The deck now shows its boards and the grain runs along the beams. Model shape and animation unchanged.
- New tool `tools/even_texels.py <name> <pixels per unit>`, for models that use a swatch palette. The model by Nova Studio is not kept in the repository as a .bbmodel, so the converted files are the only copy; converting it again needs this tool afterwards.
- `CREDITS.md`: noted that the texture layout was redone with this tool.
- Check in game: War Wagon close up and from the RTS camera, also with the awning folded (deployed as a War Camp and packed up again).

## ron-core: the no-slop rules
- New section 0 in `docs/QUALITY_BAR.md` with the owner's rules against careless AI work (code, models and textures, words, scope), a short version in `AGENTS.md` and a pointer in `docs/HANDOFF_RON_CORE.md`. Documents only, no code changed.

## ron-core: even pixel size on the last seven unit models
- Mounted Catapult (Illager), Steam Engine and Gyrodyne (Villager), Gilded Tusker and Piglin Doctor (Nether), Acid Thrower and Corpse Wagon (The Horde): textures laid out again with `tools/even_texels.py`, so no face is stretched or squeezed. Mounted Catapult and Steam Engine use 4 pixels per model unit because their swatches are drawn at 32 px (badges, studs, ropes keep their own pixels); the others use 2. Shapes and animations unchanged.
- New unit test `repaintedModelsKeepAnEvenPixelSize` (fails on an old texture layout).
- Checked: unit tests and local build; all eight repainted models seen in the RTS view. Not checked in game: the models while moving, shooting or turning their rotors, and close up.


## ron-core: more documents translated to English

- Translated: DESIGN_IDEAS.md, HANDOFF.md, DANH_GIA_PACK.md, BUILD.txt, the civ notes (Pirates, Lionforge), the navy notes, the Castle and ChatGPT prompt files, the old weapons mod README (and the script that writes it), two workflow labels and two code comments.
- Text only; no game behaviour changed. TESTING.md's older entries are still partly Vietnamese.
