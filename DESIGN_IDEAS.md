# Design ideas (NOT implemented; for after the first tested build)

Fan-made differentiators from AoE2. Ages: Dark / Feudal / Castle (3rd age) / Imperial.

## Sanguo (Three Realms) - separate civ from Chinese
- One civ, three branches: Cao Wei, Shu Han, Eastern Wu. Branch is chosen ONCE when advancing to Castle Age (3rd age): the single "advance" button becomes three buttons, each costs the normal Castle price + an extra fee (proposal: +200 gold, tune after testing). Other branches become locked.
- Each branch: army bonus + its own unique unit (draft: Tiger Cavalry / Rattan Guard / River Marine) + a small eco bonus.
- Sanguo also keeps a civ-wide eco bonus from Dark Age (draft: villagers gather a little faster, eco techs 10% cheaper).
- Needs: mutually exclusive tech group in Techs, per-player branch data, 3 variants of castle_age, UI, sync, tech-tree card.

## Siam (Xiang La / Ayutthaya) - elephant + infantry civ (trade on the side)
Bonuses (from the user):
- Battle Elephant: +1 / +2 attack vs buildings in Castle / Imperial Age.
- Mills are replaced by the Wheat Stockpile: every 200 food deposited there, the player gets +50 food (draft: may need tuning to +40).
- Infantry techs (Barracks + Blacksmith) cost 20% less and research 25% faster.
- Trade Cart: +10% speed, and each trade also yields wood equal to 10% of the gold earned.
Unique techs (names are drafts):
- Tusk Blades (Castle Age): Battle Elephant +5 attack vs cavalry, +3 vs camel units.
- Matchlock Sidearms (Imperial Age): the Castle unique infantry fires one short gun shot every 20 seconds.
Open: unique infantry name, the Battle Elephant unit itself (new model), Wheat Stockpile building (model, icon, techs), `lacks` list, Siam art prompts.

## Krabi Guard (Siam unique infantry, Castle Age trained at the Castle; Elite in Imperial)
- Name is invented, inspired by the Thai martial art Krabi-Krabong (twin swords); no known historical unit with this exact name.
- Role: fast skirmishing swordsman, strong vs infantry and archers, weak vs ranged/gunpowder. LOW HP (thin), light armor.
- Abilities: Twin Blades (faster attacks, lower damage per hit than Man-at-Arms) and Parry (the first melee hit it takes is reduced; draft: reset after a few seconds out of melee).
- Unique tech Matchlock Sidearms (Imperial): one short gun shot every 20 seconds, armor-piercing, short range.
- Elite Krabi Guard (Imperial): more HP and armor, stronger Parry.
- Stats are drafts; balance after the first tested build.

## Persian civ (WHEN the user adds it) - unique unit swap: Immortal instead of War Elephant
Requested by the user on 2026-11-08 (v344 session). Do this when/if the Persian civ is added.
- Unique unit = **Immortal** (replaces War Elephant as the Persian UU, trained at the Castle; Elite in Imperial).
  - ONE unit with TWO separate weapons, chosen by what it attacks:
    - Target is an ARCHER-type unit (foot archers, cavalry archers, skirmishers, ranged units) -> it THROWS A JAVELIN like the Skirmisher, but with MORE damage than a Skirmisher (ranged mode).
    - Target is a MELEE unit -> it DRAWS A SWORD and fights in melee (melee mode).
  - Needs: weapon switching per target class (held item + animation + goal logic that picks ranged vs melee), own model / icons / lang / tech tree entry. Stats are drafts; balance after the first test.
- **War Elephant** becomes a normal unit **trained at the Stable** (not a UU any more), with:
  - a **cap of 5 War Elephants alive/queued at the same time** per player (train button locks at 5, tooltip says why);
  - a **slight nerf to HP and attack** versus the old War Elephant stats.

## Champa civ (idea, not implemented; user is drawing concept art)
Theme: sea trade + mobile raiding. Southeast Asia civ distinct from the AoE2 Khmer / Vietnamese / Malay / Burmese (Champa = Cham kingdom, separate from Khmer; Majapahit/Srivijaya belong to Malay so are not used).
Bonuses (user's draft):
- Archery Range units cost -5% / -6% / -7% in Feudal / Castle / Imperial Age.
- Gold Miners mine gold 5% faster, and walk 10% faster when carrying gold to a drop-off building.
- Light Cavalry and Hussar deal bonus damage to villagers, trade carts, monks and economic buildings (amount and building list still to decide, e.g. +25%).
- Get 1 free trade cart when building a Market; 1 free trade cog when building a Harbor (no ships/harbor in the mod yet: postpone, or replace by a gold reward).
Unique Unit: **Shilashva** (Elite: **Shilashva Mahavira**), name invented from Sanskrit shila "stone" + ashva "horse" (not verified).
- Cavalry with 2 modes: mode 1 throws stones at range, mode 2 draws a sword for melee. Fragile, damage in both modes is mediocre, only strong when massed, but trains very fast and is cheap.
- Mode switch is MANUAL (a button, a few seconds to switch) to differ from the Persian Immortal (automatic switch by target type, see the Persian section above).
Suggested identity: strong economy and mobility, weak heavy infantry and siege. Visual: red-orange fired-brick Cham towers, blue/white for harbor and ships (to stay apart from Khmer grey stone).

### Champa tech tree (draft, user: "cũng ok"; names are AoE2 standard, check against the mod's tech ids)
Strong: Archery Range (all, incl. Thumb Ring / Parthian Tactics / Bracer; no Rocket Soldier), Stable light cavalry (Scout, Light Cavalry, Hussar, Shilashva, Battle Elephant; Bloodlines + Husbandry; NO Knight line, NO Chivalry), economy (Gold Shaft Mining, Wheelbarrow, Hand Cart, Caravan, Guilds; no Stone Shaft Mining / Crop Rotation), Market and trade.
Weak: Barracks stops at Man-at-Arms / Long Swordsman / Pikeman (no Two-Handed / Champion / Halberdier), Siege Workshop only Scorpion + Mangonel, Blacksmith without Plate Mail, defence only Watch Tower / Guard Tower + Palisade / Stone Wall (no Keep, no Fortified Wall), Monastery without Block Printing / Theocracy.
Identity: strong economy + mobility + raiding; weak heavy infantry, heavy cavalry, siege, static defence.

### Champa unique techs (user)
- Tech 1 (Castle Age): Battle Elephants deal +25% damage to buildings and siege weapons (Champa still has war elephants; Battle Elephant is available at the Stable).
- Tech 2 (Imperial Age): the Castle cavalry (Shilashva in stone-throwing mode) and the Archer line have PIERCING attacks (projectiles pass through targets). Balance idea: hits up to 2 targets in a line, second target takes reduced damage (e.g. 50%), so it is strong against mass infantry but not a free double damage.
Names (invented from Sanskrit roots, not verified): Tech 1 = **Gajaprahara** (gaja "elephant" + prahara "strike"); Tech 2 = **Vajrabhedana** (vajra "thunderbolt" + bhedana "piercing"). Piercing balance as proposed above (max 2 targets in a line, second target ~50% damage).

Status: Champa is postponed to a later version (not in the first shared beta). Naval units / harbor also postponed (the free trade cog bonus needs them).

## Elves (phe thứ 5, lấy cảm hứng Twilight Forest) — ý tưởng đã lưu 02/12/2026
Trạng thái: chưa có phe. Mới có 2 đơn vị xem trước (Elf Warden, Elf Ranger, v601, chỉ trứng và Summon Card). Phe Nether làm trước Elves; Steampunk đã gạt đi.

Nguyên tắc: chỉ lấy cảm hứng chủ đề, không copy asset Twilight Forest (chưa xác minh được giấy phép). Dùng mob vanilla, skin có ghi công, hoặc tự vẽ.

### Đơn vị đề xuất
| Đơn vị | Khung / nguồn | Vai trò |
|---|---|---|
| Elf Gatherer | Villager, skin xanh lá tự vẽ | Dân lao động: chặt gỗ nhanh, đào vàng chậm |
| Elf Warden | Khung humanoid + skin Wood Elf (đã có) | Bộ binh kiếm sắt |
| Elf Ranger | Khung humanoid + skin Woodland Elf (đã có), cung vanilla | Cung thủ tầm xa |
| Wolf Rider | Một thực thể Wolf kèm người cưỡi (giống Spider Jockey) | Kỵ binh nhanh |
| Elf Cavalry | Horse có sẵn | Kỵ binh nặng |
| Druid | Witch hoặc Evoker | Hồi máu |
| Shadow Mage | Illusioner | Pháp sư tầm trung, gây choáng / làm chậm |
| Treant | **Ưu tiên:** model Treant của Wandering Orc (MIT theo trang dự án, chuyển sang cube Java); dự phòng: Iron Golem phủ rêu hoặc model CC BY bake sang cube | Tank lớn nhất, chống công trình |
| Spriggan | Model Spriggan của Wandering Orc (MIT theo trang dự án, có animation cast / dig) | Pháp sư / hỗ trợ thần rừng, thay hoặc bổ sung Shadow Mage / Druid |
| Sprite Scout | Allay hoặc Bee | Trinh sát bay, máu thấp |

### Công trình đề xuất
Town Center (nhà trên cây: oak, cherry, azalea), Grove Barracks, Archery Glade (cung thủ + Wolf Rider + Cavalry, không có Stable), Druid Grove (Druid, Shadow Mage, nghiên cứu), Ent Nest (Treant), Lumber Camp, Gold Mine, Living Watchtower (tháp gộp 1 ô). Không tường, không cổng.

### Cơ chế riêng
- Rừng ban phước: hồi máu chậm khi đứng gần cây / lá (đọc khối trong game).
- Ẩn mình: Ranger trong lá khó bị phát hiện hơn (chưa chắc khả thi với AI hiện tại, cần xem code).
- Kinh tế vẫn Gỗ + Vàng.

### Nghiên cứu gợi ý
Elven Longbow, Forest Armor, Wolf Bond, Rite of Thorns (Treant), Sprite Swarm.

### Nguồn và ghi công (đã dùng / ứng viên)
- Dùng rồi (CREDITS.md): Rich's Races: Wood Elves (richcareylol, GPLv3 theo trang CurseForge; texture chỉnh từ skin của tunatotumble và leawyantha); Woodland Elf của Braintous (Planet Minecraft). Tác giả mod nhờ gửi link khi phát hành.
- Chưa dùng: skin Woodland Elf thứ hai (link woodland-elf-2137287, tác giả The_Villager theo lời người dùng); 6 texture tai (`*_ears_texture.png`, cần viết lại lớp tai bằng code của mình); texture Elven Bow.
- Ứng viên model CC BY 4.0 trên Sketchfab (cần ghi công nếu dùng): Treeman (DJMaesen), Ancient Forest Golem (LBruene), Dryad Guardian (Skodvirr), Some Minecraft creatures (VoxelBear), Low Poly Forest Druid (Roflan).
- Đã loại: Friends & Foes (CC BY-NC-ND), Simple Wooden Armor (ARR), Alfheim (1.7.10), Elder Origins (ARR), Forest Defender / Archer / Elf Minecraft Girl / Blockbench Dryad (không rõ giấy phép hoặc hàng bán).

### Việc còn mở
- Viết lại lớp tai nhọn cho Elf (cube nhỏ ở đầu).
- Treant và Spriggan: dùng model Wandering Orc (xem mục riêng bên dưới, chỉ khi lấy đúng dòng bản quyền MIT của tác giả); phương án dự phòng là Iron Golem phủ rêu hoặc bake model CC BY.
- Quyết định cơ chế Ẩn mình và Rừng ban phước có làm không.
- Elf Gatherer cần skin tự vẽ trên khung Villager.
- Chốt tên và bố cục công trình Elves, rồi mới đặt hàng bản vẽ.

## Orc (phe về sau) — ý tưởng đã lưu 02/12/2026
Trạng thái: chỉ là ý tưởng, chưa làm. Người dùng gửi gói "Orc Pack Models" (công khai trên 9Minecraft). Chưa chép gì từ gói này vào repo.

### Trong gói có gì
- 7 model Blockbench (.bbmodel, toàn cube nên hợp phong cách Minecraft, có animation): orc_minion (63 cube, 5 anim), orc_warrior (115 cube, 8 anim), orc_archer (130 cube, 4 anim, kèm crossbow), orc_shield (2 cube), orc_giant (117 cube, 9 anim), orc_king (259 cube, 12 anim), orc_boar (80 cube, 3 anim, thú cưỡi cho Orc King).
- Texture lớn: warrior, giant, king, boar 256x256; minion 128x128; archer 64x64 (dùng chung texture warrior và crossbow).
- Định dạng dành cho server Spigot: ModelEngine + MythicMobs + MCPets (file .yml và resourcepack `modelengine`). Không phải mod Forge, nên không dùng thẳng được; muốn dùng phải mở .bbmodel trong Blockbench rồi xuất sang model Java của Forge và tự viết animation / renderer (như AoeUnitRenderer hiện có).
- Tên tác giả trong file MythicMobs: "samus2002". Có thêm dòng "User: Twillight_L1" (nhiều khả năng là dấu của người tải).

### Giấy phép: gói này là hàng bán, KHÔNG dùng (cập nhật 02/12/2026)
- Nguồn gốc tìm được: https://mcmodels.net/model/orc-pack , cửa hàng "SamusDev", giá 34,99 USD, không có bản miễn phí. Nội dung khớp gói người dùng gửi (Minion, Warrior, Archer, Giant, King, Boar, kèm resource pack và âm thanh).
- Trang bán không nêu điều khoản dùng lại hay phát hành lại. Bản trên 9Minecraft là bản đăng lại (không phải kênh chính thức của tác giả), nên không đủ làm cơ sở xin phép.
- Kết luận: không đưa model, texture hay âm thanh của gói này vào mod. Muốn dùng phải mua hoặc xin phép bằng văn bản từ SamusDev (mod này GPL-3.0 và có thể công khai nên phải hỏi rõ điều khoản).
- Hướng thay thế cho phe Orc: tự vẽ trên khung vanilla (Vindicator, Piglin, Iron Golem phủ da xanh, Ravager làm thú cưỡi) hoặc tìm model CC BY.

### Gợi ý ánh xạ (chỉ khi có giấy phép hợp lệ)
Minion = tier 1, Warrior = bộ binh, Archer = cung / nỏ thủ, Shield = vật phẩm khiên, Giant = tank, Boar = kỵ binh, King = đơn vị hero / cuối cùng. Cần cân nhắc: model lớn nên đặt hitbox và tỉ lệ cho đơn vị cho hợp.

### Elves: ứng viên Treant và Spriggan từ mod Wandering Orc — ý tưởng đã lưu 02/12/2026
Hai mob "cây" của mod Wandering Orc có thể làm đơn vị Elves: **Treant** (tank lớn, hợp thay phương án Iron Golem phủ rêu) và **Spriggan** (pháp sư / hỗ trợ kiểu thần rừng, có đòn cast và đào xuống đất). Chưa chép gì vào repo.

Dữ liệu đọc từ `wandering_orc-1.2.7-1.20.1.jar` (người dùng gửi):
- Treant: 25 cube, 10 bone, animation: walk, idle, attack, attack2, planting. Texture `treant.png` 128x128. Có thêm khối `treant_sapling`, `treant_essence_dirt`, vật phẩm `treant_essence`, tiếng `treant_ambience` x3.
- Spriggan: 23 cube, 16 bone, animation: idle, walk, walk_back, cast, cast_go_transition, cast_end_transition, attack, attack2, dig. Texture `spriggan.png` 128x128, kèm projectile và glowmask.
- Định dạng GeckoLib (`.geo.json` + `.animation.json`), nên cần chuyển sang model cube Java và viết lại animation, hoặc thêm GeckoLib vào mod.

**Giấy phép: chưa rõ, đang mâu thuẫn, KHÔNG dùng khi chưa xác nhận**
- Trang CurseForge file 1.2.0 ghi MIT (1.20.1, Forge và Fabric).
- Nhưng `fabric.mod.json` của chính jar 1.2.7 ghi `"license": "ARR"` (All Rights Reserved), tác giả "Malfu!". Có thể mod đã đổi giấy phép ở bản sau, hoặc trang CurseForge ghi khác với tệp. Jar 1.2.7 này là bản Fabric, phụ thuộc fabric-api, geckolib >= 4.4 và azurelib armor >= 2.0.14.
- Việc cần làm: hỏi tác giả Malfu! (hoặc đọc trang chính thức của 1.2.7) xem điều khoản hiện tại. Nếu ARR thì không dùng. Nếu MIT cho cả bản 1.2.7 thì ghi công vào CREDITS.md.
- Cập nhật 02/12/2026: đã kiểm thêm jar 1.2.1 và gửi lại 1.2.7 (cùng mã băm với bản trước): cả hai đều là bản Fabric (chỉ có `fabric.mod.json`, không có `mods.toml`) và đều ghi `"license": "ARR"`. Chưa có bản Forge nào để đối chiếu. Mục `contact` trong jar còn là giá trị mẫu của Fabric (fabricmc.net, fabric-example-mod), nên metadata có thể chưa được tác giả chỉnh kỹ. Kết luận: giữ nguyên, chưa dùng asset cho đến khi tác giả Malfu! xác nhận.
- Cập nhật 02/12/2026 (ảnh chụp trang dự án CurseForge do người dùng gửi): ô Details của dự án Wandering Orc (Project ID 1204701) ghi **License: MIT License**, Mod Loaders: Fabric và Forge, Game Version 1.20.1; danh sách file (1.2.0 đến 1.2.7) đều gắn nhãn Forge +1. Người dùng chốt lấy trang dự án làm căn cứ. Vì vậy Treant và Spriggan **khả thi** về giấy phép: coi là MIT theo khai báo chính thức trên trang tải, dù `fabric.mod.json` trong jar ghi "ARR" (jar bản 1.2.1 và 1.2.7 chỉ có mã Fabric, không có `mods.toml`; nhiều khả năng là giá trị mẫu chưa chỉnh).
- Khi dùng thật: ghi Wandering Orc (Malfu!, MIT, https://www.curseforge.com/minecraft/mc-mods/wandering-orc) vào CREDITS.md, kèm toàn văn giấy phép MIT và dòng bản quyền của tác giả (cần lấy từ trang giấy phép của dự án trước khi đưa vào repo). Rủi ro còn lại: mâu thuẫn giữa trang và jar, nên cân nhắc nhắn tác giả một lời xác nhận khi phát hành.
- Cách làm đề xuất: chỉ lấy texture và `*.geo.json`, chuyển sang model cube Java của Forge và tự viết animation (không thêm GeckoLib / AzurLib vào mod).

## Chiến lược nội dung cho phe mới (người dùng chốt 02/12/2026)
Cách làm về sau: **phối hợp** tài nguyên miễn phí có giấy phép rõ (vanilla, mod mở, Sketchfab CC BY) cho phần có thể, rồi **thuê người giá rẻ** làm phần còn thiếu (thường là model, skin riêng, bản vẽ công trình). Không tự vẽ bằng AI (kết quả không đẹp, đã thử), không dùng gói trả phí lấy lại từ trang đăng lại.

Quy ước kiểm tra trước khi dùng bất kỳ tài nguyên nào: (1) đọc giấy phép ở trang gốc, không tin trang đăng lại; (2) nếu jar và trang ghi khác nhau thì ghi cả hai và hỏi tác giả khi phát hành; (3) ghi công trong CREDITS.md; (4) chỉ lấy texture / model, không lấy mã của mod khác.

### Elves: đã có và còn thiếu
| Hạng mục | Đã có (free) | Còn thiếu (cần thuê hoặc tìm) |
|---|---|---|
| Người (Warden, Ranger) | 6 skin Wood Elf (mod Rich's Races) + skin Woodland Elf (Braintous) | Tai nhọn (viết lại bằng code), Druid, Shadow Mage, Gatherer (skin trên khung Villager) |
| Hộ vệ lớn | Treant, Spriggan (Wandering Orc, MIT theo trang dự án) | Chuyển model GeckoLib sang cube Java (việc của mod, không phải thuê) |
| Kỵ binh, bay | Vanilla (Wolf, Horse, Allay, Bee) | Skin người cưỡi riêng cho Wolf Rider |
| Công trình | Chưa có | Bản vẽ công trình Elves (nhà cây): Town Center, House, Barracks, Archery Glade, Druid Grove, Ent Nest, trại, tháp |
| Âm thanh, icon | Vanilla | Icon nghiên cứu riêng nếu cần |

### Ghi nhận cho các phe sau
- Nether: roster đã ghi (Piglin, Hoglin, Blaze, Strider...), phần lớn dùng khung vanilla; chưa tìm tài nguyên ngoài.
- Orc: gói Orc Pack của SamusDev là hàng bán, không dùng. Cần tìm model/skin free hoặc thuê.

## Pháo cổ cho Human (Cannon / Bombard) — ý tưởng đã lưu 02/12/2026
Người dùng gửi `Minecraft - Old Cannon.zip` (chưa rõ tác giả; không kèm giấy phép trong gói). Trước đó đã gửi link Sketchfab "Minecraft - Wagon Cannon (Free)" của Mr.Chilly (tải qua Mega, không ghi giấy phép). Chưa chép gì vào repo.
- Nội dung gói: model Blockbench kiểu Minecraft, 98 cube, 1 animation, texture 128x128, kích thước khoảng 21 x 22 x 44 px (≈ 1,3 x 1,4 x 2,75 khối), có bản OBJ/FBX và ảnh minh hoạ. Ngoại hình: nòng sắt xám, thân gỗ, bánh xe vàng, có ngòi nổ trên cùng. Hợp vai Cannon (`bombard_cannon`) của Human.
- Cập nhật 02/12/2026: người dùng xác nhận tên file "Old Cannon" chỉ là tên đặt trong gói; đây chính là model "Minecraft - Wagon Cannon (Free)" của **Mr.Chilly** (Sketchfab, tải miễn phí qua Mega). Trang Sketchfab không ghi giấy phép và không có nhãn NoAI. Chưa rõ điều khoản dùng trong mod công khai: nên nhắn Mr.Chilly (Discord ghi trên trang) xin xác nhận một câu, rồi ghi công vào CREDITS.md.
- Kỹ thuật khi dùng: chuyển model sang model Java của Forge (vẽ bằng renderer riêng như `SiegeRenderer`); animation duy nhất có thể là hiệu ứng bắn, cần xem lại bằng Blockbench.

## Steam Engine (Human, Siege Workshop) - ý tưởng, chưa làm
- Lấy cảm hứng từ Siege Engine của Human Warcraft 3 (Human của mod một phần lấy từ WC3 nên steam không lạc tông). Tên đơn vị đề xuất `steam_engine`.
- Vai trò: xe công thành hạng nặng, rất trâu, đánh mạnh vào công trình, yếu vào lính (cần hộ tống). Gợi ý: ~190 vàng, 60 gỗ, dân số 4, Age 3, Siege Workshop, chỉ Human. Số liệu cần cân bằng sau. Mở rộng: bắn trúng đơn vị bay (kiểu Barrage) khi có đơn vị bay.
- Model: "Steam Tank" trên Sketchfab, https://sketchfab.com/3d-models/steam-tank-14d0c0df2d4e49dabca8d62a5f1831ce . Người dùng nói đã lọc CC BY và không có nhãn NoAI (Claude chưa đọc được trang, chưa xác nhận tác giả/số tam giác). Cần dựng lại bằng cube (không import trực tiếp), đi qua SiegeModels như Wagon Cannon.
- Việc còn lại: người dùng gửi file model (glTF/OBJ/FBX) + ảnh nhiều góc + tên tác giả; sau đó làm một lượt như Wolf (UnitType, Balance, TrainRecipe, lang, spawn egg, card, giọng nói, model, CREDITS.md).
- NHẮC người dùng: cần gửi file model Steam Tank và tác giả.

## Nether (Piglin) - công trình và cơ chế mở rộng Nether (ý tưởng, chưa làm)
- Người dùng quyết: với Nether sẽ nới khung `Building` cho vừa công trình (không thu nhỏ công trình, vì thu nhỏ theo tỉ lệ làm mất chi tiết), và muốn áp dụng cơ chế mở rộng Nether trên overworld như phe Piglin của Reign of Nether (RoN).
- Cơ chế RoN (đọc từ mã nguồn dev trong máy; chỉ lấy ý tưởng, tự viết lại): công trình trung tâm (CentralPortal) tạo một `NetherZone` tâm dưới chân, bán kính khởi đầu 6, tối đa 30; vùng lan dần và đổi khối overworld sang khối Nether (bảng ánh xạ `NetherBlocks`: cỏ -> nylium, đá -> netherrack ...), có chế độ co lại (restoring) khi công trình mất. Công trình Piglin khác chỉ được xây khi phần lớn ô bên dưới đã là khối Nether (`isOnNetherBlocks`, ngưỡng MIN_NETHER_BLOCKS_PERCENT), trừ Portal cơ bản/Pocket và CentralPortal. Có gamerule bật tắt chuyển đổi.
- Công trình ứng viên (file .litematic người dùng gửi 02/12): Nether Fantasy Hoglin Stable (SussyFalcon, 18x10x19, crimson) -> Stable cho Hoglin Cavalry; Nether Fantasy House (SussyFalcon, 13x13x9, có 143 bedrock nền cần bỏ) -> House / Barracks; Nether Torch Decoration (jjeroen, 11x15x11) và Nether Geode Portal (Miah5, 19x15x9) -> trang trí hoặc công trình đặc biệt; Decorative Nether Portal (nikos) và Warped Village #1 (WitchMorgana00) không hợp (vật liệu overworld).
- Việc còn lại: cần công cụ đọc .litematic (import_schem.py hiện chỉ đọc .schem Sponge v2); xác nhận nguồn đăng và giấy phép từng bản trước khi dùng, ghi tác giả vào CREDITS.md; nới khung Building cho Nether; Civ Nether; NetherZone và bảng khối; đơn vị Nether (Piglin, Piglin Brute, Hoglin, Wither Skeleton, Blaze, Strider, Magma Cube, Ghast; Hoglin Cavalry); không quân Nether (Blaze / Ghast) dùng cơ chế không quân của v606.
- Quyết định (02/12): Nether Torch Decoration (jjeroen, 11x15x11, nether brick + lửa) sẽ là công trình huấn luyện Blaze của phe Nether (RoN có công trình tương tự là Flame Sanctuary; tên trong mod đề xuất tự đặt, ví dụ "Flame Spire"). Blaze là lính bay nên dùng cơ chế không quân của v606 (lơ lửng, chỉ lính tầm xa đánh được; Blaze bắn cầu lửa nên tự nhiên là đơn vị tầm xa). Khung Building cần nới (cao 15+). Cần xác nhận giấy phép bản của jjeroen trước khi dùng.

## Nether - bản sắc và cân bằng (ý tưởng đã chốt hướng, chưa làm)
- Lối chơi: phòng thủ theo lãnh thổ, đẩy chậm về phía địch (như Piglin trong RoN, tương tự "creep"): công trình chỉ xây được trên khối Nether nên muốn tiến phải mở rộng vùng Nether trước (Portal / công trình mở rộng vùng); vùng co lại khi công trình mở rộng mất.
- Đề xuất cân bằng (chưa thử, cần mô phỏng / chơi thử): mạnh hơn trong vùng Nether của mình (hồi máu, máu cao hơn, công trình phòng thủ rẻ hơn), yếu hơn khi ra ngoài; công trình to, chắc, xây chậm; tấn công chủ yếu bằng không quân (Blaze, Ghast) và công thành, quân mặt đất giữ đường.
- Công trình to hơn khi nới khung: giữ tổng thời gian xây gần như không đổi bằng cách giảm layerTicks theo tỉ lệ lớp (như Witch Hut / Crypt / Swamp Nest); giá chỉ tăng khoảng 20-40% (không tăng tuyến tính theo thể tích); máu tăng theo kích thước; vùng huấn luyện / tập kết tính từ khung mới; ít công trình loại to (Stable, Barracks, Town Center).
- Phân biệt với phe khác: Human cân bằng nhiều đường; Nomad cơ động quấy rối; Horde đông, rẻ, tấn công bầy; Nether ít nhưng chắc, tiến theo lãnh thổ.
- Rủi ro: người chơi bị động kéo dài trận (cần lý do bắt buộc phải tiến lên, ví dụ tài nguyên chỉ có ngoài vùng); công trình mở rộng vùng sẽ là mục tiêu số một nên phải đủ chắc; Nether thiệt nếu không có bù trừ cho xây chậm.
- Portal nhỏ làm điểm nộp tài nguyên + mở vùng Nether (02/12): "Dark Nether Portal" của Legogdo (9Minecraft, .litematic, 5x7x8, 88 khối: nether brick + 10 obsidian + 6 nether_portal) sẽ là Portal cơ bản của Nether: công trình đầu tiên, rẻ, xây nhanh, vừa mở rộng vùng Nether vừa là điểm nộp tài nguyên. Kỹ thuật: mod chọn điểm nộp bằng `AreaKind.accepts(ResourceType)` + `AreaRegistry.nearestDrop`, nên chỉ cần thêm một AreaKind mới cho Nether khai báo nhận gỗ và vàng (chưa chốt gộp một loại hay tách hai như Lumber / Mining Camp; phe chỉ có gỗ + vàng nên gộp một loại là đơn giản nhất). Khi nhập phải thay 6 ô `nether_portal` bằng khối trang trí khác (khối portal thật có thể kích hoạt cơ chế vanilla). Portal chỉ nộp được ở khối Nether; muốn khai thác ngoài vùng phải mở vùng trước. Thêm tên công trình vào tools/import_litematic.py, ghi Legogdo vào CREDITS.md khi nhập.
- Ba loại Portal chung khung / chung cổng (02/12): cổng giữa giữ nguyên, chỉ khác trang trí bên ngoài và chức năng: Portal cơ bản (điểm nộp tài nguyên + mở vùng Nether), Portal trang trí XANH = tăng chỗ ở (thay House), Portal trang trí ĐỎ = trại lính (thay Barracks, huấn luyện bộ binh). Mỗi loại xây riêng từ đầu (không nâng cấp tại chỗ, vì mod chưa có cơ chế đổi mẫu khối của công trình đã xây). Cách làm: ba công trình cùng kích thước khung, mỗi cái có AreaKind riêng và mẫu khối riêng (`<id>_nether.json`). Gợi ý vật liệu cho dễ nhìn trong camera RTS: xanh = warped (warped planks / nylium, soul lantern, đèn xanh), đỏ = crimson (crimson planks / nether wart block, lửa, cờ đỏ). Art: chỉnh từ bản Dark Nether Portal của Legogdo (thêm tường, đèn, mái), hoặc giao thợ nếu muốn đẹp hơn. Kiểm tra ô lõi trống + blue_wool khi nhập. Nether House (SussyFalcon) có thể dành cho công trình khác (không còn là House / Barracks).
- Nether House (SussyFalcon, 13x13x9, crimson + blackstone + basalt, soul lantern) = công trình nghiên cứu công nghệ của Nether (02/12), vai như University / Blacksmith của phe khác. Kỹ thuật: công nghệ của mod gắn theo `AreaKind` (xem `Techs.mil(AreaKind.X, ...)`), nên chỉ cần một AreaKind mới cho Nether và khai báo các công nghệ vào đó. Lõi bản nháp đang bị khối chiếm: phải mở lối / dọn ô (6,0,4) trước khi đặt blue_wool. Tên công nghệ cần quyết sau (bản sắc: lãnh thổ / phòng thủ / hỏa).

## Ghi chú: đơn vị KHÔNG có trong game (chỉ còn id cũ trong code)
- Không có: Man-at-Arms, Long Swordsman, Militia, Cavalier, Paladin (và các đời nâng cấp kiểu AoE2 tương tự). Mod chỉ có một đơn vị mỗi dòng: Swordman, Knight, Axeman, Pillager, Raider, Ashigaru, Rocket Soldier...
- Khi làm skin / icon / cân bằng, chỉ xét đơn vị thật trong `UnitType`. Các id cũ trong `UnitArt` / `Civ` chỉ là tàn dư, đừng thêm nội dung mới cho chúng.

## Nether - đề xuất đơn vị, công trình, công nghệ (gộp mọi ý đã lưu; 03/12/2026, chưa làm)
Kinh tế: chỉ Gỗ + Vàng, nộp tại Portal. Khung: vanilla (Piglin, Hoglin, Wither Skeleton, Blaze, Ghast, Magma Cube); không quân dùng cơ chế v606. Mọi công trình (trừ Portal cơ bản) chỉ xây trên khối Nether (vùng Nether bán kính 6 -> 30 như RoN).

### Công trình (gắn với những gì đã chọn)
| Công trình | Nguồn mẫu | Vai trò |
|---|---|---|
| Portal (cơ bản) | Dark Nether Portal (Legogdo) | Điểm nộp gỗ + vàng, mở vùng Nether; công trình đầu tiên |
| Portal Xanh (warped) | cùng khung portal | Tăng chỗ ở (thay House) |
| Portal Đỏ (crimson) | cùng khung portal | Trại lính: Grunt, Headhunter, Marksman, Brute |
| Hoglin Stable | Compact Hoglin Stable | Hoglin (Headhunter cưỡi bằng nút Mount) |
| Flame Spire | Nether Torch Decoration (jjeroen) | Blaze, Ghast (không quân) |
| Nether House ("Bastion" trong RoN) | Nether Fantasy House (SussyFalcon) | Nghiên cứu công nghệ (thay Blacksmith / University) |
| Fortress (Citadel) | ứng viên: Citadel của Bygone Nether (MIT) hoặc city_tower BetterNether (MIT) | Tháp phòng thủ lớn + Wither Skeleton, Magma Cube (cần xem trước nbt) |

### Đơn vị (11)
| Đơn vị | Khung | Nơi luyện | Vai trò |
|---|---|---|---|
| Piglin Laborer | Piglin (không vũ khí) | Portal | Dân: chặt gỗ, đào vàng (đào vàng nhanh hơn dân thường) |
| Piglin Grunt | Piglin + kiếm vàng | Portal Đỏ | Bộ binh nền tảng, rẻ |
| Piglin Headhunter | Piglin + lao | Portal Đỏ | Skirmisher, khắc kỵ binh / Hoglin |
| Piglin Marksman | Piglin Brute-skin + nỏ | Portal Đỏ | Tầm xa nền tảng, đánh được không quân |
| Piglin Brute | Piglin Brute + rìu | Portal Đỏ (Age 2) | Tank cận chiến, trâu, chậm |
| Hoglin | Hoglin | Hoglin Stable | Kỵ binh húc, mạnh vào bộ binh |
| Hoglin Rider | Hoglin + Piglin ngồi | Hoglin Stable (Age 3) | Kỵ binh nặng (cơ chế người cưỡi như Spider Jockey) |
| Wither Skeleton | Wither Skeleton | Fortress (Age 3) | Bộ binh nặng, đòn gây héo (sát thương theo thời gian) |
| Blaze | Blaze | Flame Spire | Không quân tầm xa, bắn lửa, mong manh |
| Ghast | Ghast | Flame Spire (Age 3) | Không quân công thành: cầu lửa nổ diện rộng, chậm, đắt |
| Magma Cube | Magma Cube | Fortress (Age 3) | Phá công trình, tách thành 2 con nhỏ khi chết |

Tùy chọn từ Bygone Nether (MIT, cần chuyển model sang cube Java): Wither Skeleton Horse (làm "Wither Rider"), Wraither (pháp sư hồn), Piglin Hunter (thay Headhunter bằng model riêng). BetterNether: Flying Pig làm trinh sát bay rẻ, Naga làm hero cuối; chưa cần.

### Công nghệ (nghiên cứu tại Nether House, tên theo bản sắc lãnh thổ + lửa)
Lãnh thổ (đặc trưng):
- Crimson Spread (Age 1): +4 bán kính vùng Nether tối đa, vùng lan nhanh hơn.
- Warped Roots (Age 2): công trình xây nhanh hơn 15% khi nằm trong vùng.
- Hellfire Ward (Age 2): lính trong vùng hồi máu chậm.
- Soul Foundry (Age 3): +4 bán kính nữa, công trình trong vùng +15% máu.
Kinh tế:
- Gold Sense (Age 1): +25% vàng đào. Ember Axes (Age 1): +25% gỗ. Piglin Barter (Age 2): mỗi lần nộp vàng thêm 10% (kiểu Piglin mê vàng).
Quân sự (thay cho Blacksmith):
- Gilded Blades (+1/+2 sát thương cận chiến, Age 1/2), Blackstone Plating (+1/+2 giáp cận chiến), Netherite Fletching (+1/+2 sát thương tầm xa), Basalt Shields (+giáp xuyên).
- Piglin Fury: Brute / Grunt nổi giận dưới 50% máu (+sát thương). Hoglin Charge: Hoglin / Rider lao nhanh hơn. Blaze Rods (+tầm Blaze), Ghast Tears (+bán kính nổ Ghast), Wither Touch (+sát thương héo), Fireproof (miễn sát thương lửa / dung nham, Magma Cube hồi máu khi đứng dung nham).
Kinh nghiệm cân bằng: mọi công nghệ lãnh thổ phải tốn gỗ + vàng và thời gian; xây ngoài vùng là không thể nên Crimson Spread là mục tiêu số một.

### Việc còn mở
- Importer .nbt (BetterNether / Bygone Nether) để xem trước city / Citadel, rồi chọn cho Fortress, Piglin Marksman house...
- Quyết định lõi Portal (ô lõi bị chiếm), loại điểm nộp (gỗ + vàng một loại), công nghệ nào có thật sự cần, cân bằng số.
- Làm theo thứ tự: Civ Nether + Piglin Laborer + Portal -> NetherZone -> Portal Đỏ / Xanh + Grunt, Marksman -> Hoglin Stable -> Flame Spire + Blaze -> Nether House + công nghệ -> Fortress + Wither / Magma / Ghast.

### Xem trước công trình .nbt (03/12/2026, tools/preview_nbt.py, ảnh trong tools/art_nether/nbt_preview/)
Đã dựng bộ xem trước .nbt (chưa nhập vào game). Màu trong ảnh chỉ gần đúng. Kích thước thật (rộng x cao x sâu), tất cả đều to hơn mọi công trình hiện có, nên khung Building Nether cần nới (đã chốt hướng):
- BetterNether city (MIT, trừ danh sách trong LICENSE.ASSETS): building_15 13x16x13, building_03 / 14 15x16x15, building_07 / 08 17x16x17 (nhà nhiều tầng, mái đỏ hoặc sân thượng xanh, trụ nâng); enchanter_01 / 02 9x18x12 và 9x15x12 (tháp hẹp, ứng viên Nether House hoặc Flame Spire thay thế); library_01 23x13x23; tower_01..04 17-19 x 30-32 x 17-19 (tháp cao, ứng viên Fortress / tháp phòng thủ); park 19-21 x 10-12 x 19-31 (trang trí); center 29x20x29 (quá lớn, ứng viên Town Center / Capitol nếu muốn). Phong cách: Nether "thành phố" nhiều màu, hợp hơn phong cách Piglin thô nên cân nhắc.
- Bygone Nether (MIT): citadel_base 15x11x15 (xanh warped, dáng pháo đài vuông, ứng viên Fortress), piglin_manor_1 / 2 28x20x23 (nhà đỏ lớn kiểu crimson, ứng viên Portal Đỏ / Barracks hoặc Town Center), large_skull 24x24x24 và catacomb là trang trí / hầm mộ.
- Nhận xét: BetterNether city_building_15 (13x13) và enchanter hợp làm House / Nether House; tower_01 hợp Fortress; Piglin Manor hợp Portal Đỏ nhưng quá to, có thể cắt bớt phần chân. Việc nhập thật cần: bộ đọc palette 1.20.1 (một số khối BetterNether là khối của mod BetterNether, không có trong vanilla, phải đổi sang khối vanilla gần nhất).

## Note: the opponent AI is experimental (v825)

- The AI in this mod (`game/ai/AiBrain`) is our own experiment. Reign of Nether has no opponent AI yet: its README roadmap lists "Bots for PvP" last, and its `sandbox/` and `survival/` packages are a manual test mode and PvE waves, not a bot that plays the RTS.
- When RoN releases its own opponent AI, compare it with ours (build order, army control, handling of faction mechanics such as Nether zones, unit caps, abilities) and learn from it. Until then do not treat AI behaviour or its test results as a design reference.
