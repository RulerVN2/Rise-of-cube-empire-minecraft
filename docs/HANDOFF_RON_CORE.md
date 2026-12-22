# Bàn giao nhánh `ron-core` (đọc file này TRƯỚC khi làm gì)

Dành cho Claude Code (hoặc AI/người khác) làm tiếp trên máy của người dùng. Cập nhật: 2026-12-16 (cuối ngày: Horde / Nether, cân bằng giá, ngoại hình theo mod cũ, icon mặt).
Người dùng nói tiếng Việt: luôn trả lời bằng tiếng Việt. `AGENTS.md` nói chủ yếu về nhánh `main` (mod cũ); với `ron-core` thì file này được ưu tiên khi hai bên mâu thuẫn.

## 1. Dự án là gì
- Mod Forge 1.20.1 "Rise of Cubic Empire" (hiển thị "RoN - ROCE"), bản mở rộng không chính thức của Reign of Nether (RoN, GPL-3.0).
- Nhánh `main`: mod cũ (mod id `aoe2`), bản v965, chơi được, KHÔNG đụng vào.
- Nhánh `ron-core`: người dùng quyết định (2026-12-15) thay toàn bộ xương sống code bằng code và logic của RoN. Mod id `reignofnether`, package `com.solegendary.reignofnether`. Code mod cũ nằm ở `legacy/` (không build, chỉ để tham khảo khi chuyển).
- Giữ từ mod cũ: schematic công trình, phe/đơn vị/model/âm thanh, Lobby/Sandbox/bản đồ tuỳ chỉnh, cân bằng riêng.
- Mã nguồn RoN gốc để đối chiếu (chỉ đọc) nằm ngoài repo; nếu không có, dùng chính code đã có trong `src/main/java/com/solegendary/reignofnether/`.

## 2. Việc đã xong trên `ron-core`
- Phe **Villager** (xương sống RoN): 10 đơn vị cũ port sang (Swordman, Musketeer [id `ashigaru`], Field Medic, Knight [trước là Cavalry], Wizard, Rocket Soldier, Cannon, Boomhand Gunner, Llama, Gyrodyne) xếp vào đúng công trình. Có Wheat Farm.
- Phe **Illager** (phe thứ 4, `Factions.ILLAGERS`): thợ Slave, 12 công trình (Great Tent, Tent, Storage Pit, Potato Farm, War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent, Loot Market, Woodland Mansion, Outpost), 12 đơn vị (Raider, Vindicator, Pillager, Evoker, Windcaller, Ravager + Mounted Crossbowman, Camel Rider, Mounted Catapult, Airship, Nordic Troops, War Bear).
- Súng **Guild Musket** (model riêng của người dùng) cho Musketeer; **Potato Farm** mới cho Illager.
- **32 công nghệ** của mod cũ port thành nghiên cứu RoN (`roce/RoceTech.java`, `research/researchItems/RoceResearch.java`).
- **3 tài nguyên** (lương thực / gỗ / vàng; "ore" trong code = vàng). Giá đơn vị đã cân bằng lại có lương thực (bảng giá ở `config/ReignOfNetherCommonConfigs.java`, phần UnitCosts, và test `villagerUnitCostsMatchTheBalanceTable`).
- Sandbox của RoN có sẵn (tài nguyên 999999).
- CI: workflow `Build` (JUnit, 20 test nội dung) và `GameTest` (5 bài mô phỏng) đều xanh ở commit `1944be9`.

## 3. Chưa làm (roadmap)
1. Khoá phe **The Horde** (Monsters) và **Nether** (Piglins) theo danh sách đơn vị/công trình của mod cũ như đã làm cho Villager/Illager, kèm công nghệ cũ của hai phe này.
2. Tường và cổng (Palisade / Stone), viết mới.
3. Lobby, bản đồ tuỳ chỉnh, AI. Lỗi preview bản đồ cũ (map 2 người vẽ 4 người): nghi do code render cũ xung đột RoN; dùng `startpos` của RoN, không mang renderer preview cũ sang. Chưa điều tra.
4. GameTest riêng cho các thứ còn lại, rồi gộp `ron-core` vào `main` (người dùng là người merge).
5. Việc nhỏ: icon riêng cho Gyrodyne/Airship; Outpost kiểu Fortified/Guard Tower cho Illager; stats chiến đấu của 6 lính Illager gốc RoN vẫn là của RoN (chỉ đổi giá); cập nhật `AGENTS.md`/`TESTING.md` cho `ron-core`.

## 4. CHƯA kiểm chứng trong game (người dùng cần chơi thử)
Căn chỉnh model War Bear, xe Mounted Catapult + ngựa, Airship + người lái, khung Slave, vị trí garrison của Outpost; lạc đà có tự ngồi xuống giữa trận không (đã viết `keepUp` ép đứng); di chuyển/tấn công của kỵ binh trong địa hình đông; bay của Gyrodyne/Airship; đạn của siege; hiệu ứng công nghệ ngoài Hide Armor (đã có GameTest); phím tắt nghiên cứu ở hàng phụ (Breaching = V, Fortifying = L).
Xấp xỉ so với mod cũ: Light Packs trả đủ giá rồi hoàn 10% (chưa chắc, cần xem `adjustCost`/`getCost`); Vigor/Arcane Focus tăng tốc độ đánh thay vì rút hồi chiêu; Gunpowder chưa có phần "bắn chuẩn hơn"; Extended Muster bỏ (Call to Arms của RoN đã 60 ô); Multishot dùng nghiên cứu RoN.

## 5. Quy tắc bắt buộc (giữ nguyên)
- Chỉ dùng TÊN THẬT TRONG GAME khi nói chuyện, không dùng ID nội bộ; nếu buộc phải nhắc ID: "tên thật (ID `x`)". Luôn nói rõ phe nào. Bảng tên: `docs/BUILDING_NAMES.md` (trên `main`). Tên chính: Blacksmith / Forge Tent / Bone Pit (Villager / Illager / Horde); Governor Center / Loot Market / Brew Station; War Workshop / Siege Camp / Blight Forge; Castle / Woodland Mansion / Stronghold. Vindicator (id cũ `axeman`; Axeman đã bỏ), Musketeer (id `ashigaru`), Knight (Villager, trước là Cavalry).
- Không đổi ID nội bộ làm hỏng save cũ nếu chưa được người dùng đồng ý.
- Không sửa schematic công trình, trừ khi người dùng yêu cầu rõ.
- KHÔNG chạy `tools/gen_civs.py` (ghi đè `Civ.java` sửa tay) và KHÔNG chạy trọn `tools/import_ron36.py` (ghi đè JSON sửa tay); chỉ dùng `import_ron36.convert(path, has_base)` cho từng file.
- Không chạy script mà chưa rõ cách dùng dòng lệnh. Không dùng `rm -rf`. Không xoá `tools/__pycache__`; sau khi chạy tools: `git checkout -- tools/__pycache__`.
- Trên `main` (không phải `ron-core`): `python3 tools/sync_weapons_mod.py --check` phải xanh; `ModItems`, `ModArmorMaterials`, `CombatEvents`, `BonusArmor` giữ nguyên; `Aoe2Mod.DEV_CHEATS` phải là `false`.
- Mỗi AI một nhánh riêng; người dùng gộp vào `main`. Không để hai bên sửa cùng lúc `Civ.java`, `TrainRecipe.java`, `TESTING.md`.
- Commit kết thúc bằng dòng đồng tác giả của công cụ đang dùng.
- Người dùng dùng Windows + MSYS2 UCRT64, thư mục `~/Documents/Rise-of-cube-empire-minecraft`. Sau mỗi lần cập nhật code, đưa lệnh chạy thành HAI khối code riêng:
  ```
  cd ~/Documents/Rise-of-cube-empire-minecraft
  ```
  ```
  git fetch && git checkout ron-core && git pull && ./gradlew runClient
  ```
  Build: `git pull && ./gradlew build` (jar `build/libs/aoe2-0.1.0.jar`, bỏ qua `-sources.jar`).
- Cách trả lời trên app điện thoại: nêu kết quả trước, ngắn (khoảng một màn hình), danh sách ngắn, cách một dòng trống giữa nhãn và danh sách.
- Khi chạy local được: LUÔN chạy `./gradlew build` và `./gradlew runGameTestServer` trước khi nói "xong". Nếu không chạy được thì nói rõ là chưa kiểm chứng.

## 6. Cách repo được tổ chức (điểm chạm khi thêm nội dung)
- **Công trình**: file `.nbt` phải có ở CẢ HAI chỗ `src/main/resources/assets/reignofnether/structures/` và `.../data/reignofnether/structures/` (thiếu `data/` => NPE crash server). Đăng ký: lớp trong `building/buildings/{villagers,illagers,...}`, `Buildings.java`, switch trong `BuildingSaveData`, `ResourceCosts` + `ReignOfNetherCommonConfigs.BuildingCosts`, lang `buildings.reignofnether.<id>` + `.tooltipN`, menu qua `Factions.registerBuildings(faction, b, key)` (hiện trong menu) hoặc `registerBuilding` (ẩn). Ruộng kế thừa `AbstractFarm`; kho kế thừa `AbstractStockpile`.
- **Đơn vị**: lớp Unit + lớp Prod + renderer + `EntityRegistrar` (entity và `case XProd.itemName`) + `CommonModEvents` (thuộc tính) + `ClientModEvents` (renderer, layer) + `ResourceCosts` và `UnitCosts` (lương thực, gỗ, vàng ["ore"], giây, dân số) + `ProductionItems` (đăng ký + danh sách ALL) + `Factions.registerEntity` + `productions.add(...)` trong công trình + lang `entity.reignofnether.<id>_unit` và `.tooltip1/2`.
- **Phe**: `Factions` (có `ILLAGERS` thêm vào, `.noCubeMap()`, không có wave spawner), nút bắt đầu trong `StartButtons` + `UnitAction.STARTRTS_*`, `RTSPlayerSaveData`/`ScenarioRole`, danh sách phe ngẫu nhiên, `MatchStartScreen`.
- **Nghiên cứu**: lớp con `ProductionItem` đăng ký trong `ProductionItems`; hiệu ứng ở `roce/RoceTech.java` (đồng bộ thuộc tính mỗi giây, hệ số thu thập, bonus dân số, bonus công thành, giảm giá/thời gian, sát thương sự kiện).
- **Kỵ binh/thú cưỡi**: `unit/RoceMounts.java` (người cưỡi là đơn vị RoN, vật cưỡi bất tử gắn tag `roce_mount`, tự huỷ cùng người cưỡi). **Công thành**: `RoceShell` + `RoceSiegeUnit.getBuildingDamage()` hook ở `BuildingServerEvents.onExplosion`.
- **Máy sinh code (chạy lại an toàn, idempotent)**: `tools/gen_roce_villager_units.py`, `gen_roce_illager_buildings.py`, `gen_roce_illager_units.py`, `gen_roce_techs.py`, mẫu `gen_ron_unit.py`. Thứ tự chạy lại: techs -> buildings -> units (script techs sửa danh sách `productions` của script buildings). Sau khi chạy, kiểm `git diff` kỹ (đã từng có lỗi nuốt dòng mới ở file cấu hình giá).
- **Test**: JUnit trong `src/test/.../RoceContentTest.java` (20 test nội dung); GameTest trong `roce/RoceGameTests.java` (`@GameTestHolder("reignofnether")`, template `"empty"` [`empty.nbt` ở `data/`], batch `"roce"`); chạy bằng `./gradlew runGameTestServer`.

## 7. CI và các bẫy đã gặp
- Workflow `Build` (`./gradlew build`) và `GameTest` (`.github/workflows/gametest.yml`, chạy khi push `ron-core`). GameTest báo "All N required tests passed"; sau đó Gradle daemon đôi khi "disappeared unexpectedly" lúc tắt, và `server.properties NoSuchFileException`: cả hai vô hại.
- `Build` từng treo >15 phút trên runner CI: huỷ rồi chạy lại là xong (không phải lỗi code). GraphQL của GitHub bị chặn; dùng `gh api` (REST). `git push` in cảnh báo "repository moved": vô hại.
- Test hay chập chờn trên `main` (chạy lại là qua): `cavalryBeatsPillager`, `aiPlaysHorde`, `aiPlaysNether`, `detourCavalryGap2`, `pathcavalrygap4`, `lavaTankRules`, `netherZoneRestoresGround`, `nordictroopsrealticks`, `nordictroopsobeysmove`, `mountbuttonautofind`, `latencyMoveWhileFighting`, `detourcavalrygap`.
- Lỗi đã gặp (tránh lặp lại): thiếu `.nbt` trong `data/`; `set_line` của máy sinh code nuốt dấu xuống dòng làm dòng giá bị gộp; thiếu `import ResourceCosts` trong `ProductionItems`; `implements` vs `extends` khi dùng lớp RoN; mục giá trùng.

## 8. Gợi ý mở đầu phiên Claude Code
1. `git fetch && git checkout ron-core && git pull`.
2. Đọc file này và `docs/RON_CORE_PLAN.md`.
3. Chạy `./gradlew build` và `./gradlew runGameTestServer` để biết nền đang xanh trước khi sửa.
4. Làm mục 3.1 (khoá Horde và Nether) theo đúng mẫu đã làm cho Illager: viết/mở rộng máy sinh code, thêm test nội dung và GameTest, rồi báo người dùng mục cần chơi thử.

## 9. Icon, skin và model của các đơn vị (cập nhật sau đợt ngoại hình theo mod cũ)
Icon (mob head trong menu) nằm ở `src/main/resources/assets/reignofnether/textures/mobheads/`; skin ở `textures/entities/roce/`; model JSON ở `models/entity/roce/`. Icon do máy sinh code tham chiếu (`icon=` trong `tools/gen_roce_*_units.py`), nên không đổi tên file mà không sửa script.

**Icon kiểu RoN = mặt phía trước của đầu, phóng nguyên-điểm-ảnh lấp kín khung 64x64.** Icon Villager và Illager lấy từ gói `ROCE_unit_icons.zip` của người dùng (chép nguyên, KHÔNG sinh lại); icon The Horde và Nether sinh bằng `python3 tools/gen_roce_faces.py` (chạy từ gốc repo, chạy lại an toàn; dựng model bằng `tools/roce_bbicon.py`, khá chậm). Không dùng cho Mounted Catapult, Cannon (xe, theo yêu cầu), Gyrodyne và Airship (icon do người dùng vẽ, bộ "A / Huy hiệu"), Camel Rider (icon Vindicator gốc RoN), Cave Spider và Phantom (mặt vanilla), Mounted Crossbowman (skin dùng bố cục riêng, giữ icon cũ).

**Bộ binh Villager**: Swordman, Musketeer, Field Medic, Rocket Soldier dùng thân dân làng của RoN (như Militia), chỉ khác nghề và đồ cầm tay (Shepherd + Iron Sword + Shield; Leatherworker + Guild Musket; Cleric + Golden Carrot; Butcher + Rocket Launcher; nghề khác với 5 nghề của dân làng thợ và khác nhau giữa các lính). Không dùng skin vẽ sẵn của mod cũ. Chỉ Knight mặc giáp Villager Knight theo màu đội (`RoceKnightSkins`, `vk_*`); màu khác thì thân dân làng + nghề Armorer (Swordman = Shepherd, không dùng `vk_*` nữa để khỏi giống Knight). Illager: Slave model nhỏ `RoceSlaveModel`; Mounted Crossbowman và Nordic Troops dùng model RoN + skin riêng.

**Vũ khí / giáp theo mod cũ**: Swordman và Knight = kiếm sắt + khiên; Musketeer = Guild Musket; Rocket Soldier = Rocket Launcher; Field Medic = cà rốt vàng; Camel Rider = rìu sắt; Nordic Troops = Nordic Battleaxe; Chainhook Brute (The Horde, ID `zombie_brute_unit`, model Chainhook của @yair) = Brute Warhammer + bộ giáp nặng 4 món (`roce/RoceArmor`, nhuộm được; mũ chỉ để làm đẹp, vẫn cháy nắng). Mounted Crossbowman giữ nỏ vanilla. Vũ khí cận chiến chỉ để làm đẹp: bọc bằng `RoceWeapons.looksOnly(...)`, nếu không sát thương vanilla của vật phẩm bị cộng ngầm vào mỗi đòn.

**Model Blockbench (`RoceBbModel` + `RoceBbRenderer`)**: Wizard, Boomhand Gunner, War Bear, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Gilded Tusker, Lava Tank. Mounted Catapult, Airship, Cannon có renderer riêng. Cave Spider: `CaveSpiderUnitRenderer` (texture vanilla, tỉ lệ 0,7). Kích cỡ vẽ đã thu nhỏ cho Mounted Catapult, Airship, Boomhand Gunner, War Bear, Lava Tank; chân dung HUD của chúng chỉnh ở `PortraitRendererModifiers`.

**Trạng thái roadmap**: mục 3.1 (khoá Horde và Nether) đã xong; Gyrodyne và Airship đã có icon và đã đánh được công trình (Airship thả bom, Gyrodyne bắn loạt tên lửa nổ vào công trình / mặt đất); giá và chỉ số ROCE đã cân bằng lại theo logic RoN (xem `TESTING.md`). Còn lại: tường và cổng, AI, lobby và bản đồ, rồi gộp vào `main`. Chưa chơi thử trong game: toàn bộ các mục trong `TESTING.md` ghi "Chưa chơi thử".
