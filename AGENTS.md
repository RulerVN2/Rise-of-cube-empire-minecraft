# AGENTS.md — quy tắc làm việc cho AI / người đóng góp

> **Đang làm trên nhánh `ron-core`?** Đọc `docs/HANDOFF_RON_CORE.md` trước. Với `ron-core` file đó được ưu tiên khi mâu thuẫn (giữ lương thực + gỗ + vàng, mod id `reignofnether`, có phe Illager, có thể chạy Gradle cục bộ). Phần dưới chủ yếu nói về nhánh `main`.

Dự án: Forge 1.20.1 mod "Rise of Cubic Empire" (mod id `aoe2`, hiển thị "RoN - ROCE"). Bản mở rộng không chính thức lấy cảm hứng từ Reign of Nether (RoN, GPL-3.0). Repo theo GPL-3.0.

## Ngôn ngữ và cách viết
- Người dùng nói tiếng Việt: luôn trả lời bằng tiếng Việt.
- Dùng TÊN THẬT TRONG GAME, không dùng ID nội bộ khi trao đổi. Bảng tên theo phe: `docs/BUILDING_NAMES.md`.
  - Phe: Villager (`human`), Illager (`nomad`), The Horde (`horde`), Nether (`nether`).
  - Ví dụ: Governor Center / Loot Market / Brew Station; Blacksmith / Forge Tent / Bone Pit; War Workshop / Siege Camp / Blight Forge; Castle / Woodland Mansion / Stronghold.
  - Đơn vị: Pillager, Vindicator (id `axeman`), Rocket Soldier, Musketeer (id `ashigaru`), War Bear, Nordic Troops, Mounted Catapult, Ravager.
- Khi buộc phải nhắc ID: viết "tên thật (ID `x`)", tên thật đứng trước. Nói rõ phe nào, không gộp chung tên.

## Quyết định thiết kế đang giữ
- Không có Ages (minAge ép 0), chỉ vàng + gỗ, chưa làm Heroes, quặng không bị Nether lan chuyển, AI còn thử nghiệm.
- `Balance.Stat.age` chỉ là nhãn tier (kiểu Warcraft 3), không khóa theo tier. Khóa lính theo công trình: `TrainRecipe.requiredBuilding` / `needsBuilding`.
- Ưu tiên dùng code và cơ chế RoN khi có thể ("cứ lấy code RoN"), nhưng mod có bản sắc riêng.
- Fog of war của mod chỉ là lớp phủ phía client (giữ để thử beta). Mixin của RoN không port được.
- `Aoe2Mod.DEV_CHEATS` phải là `false`.

## Kiểm thử
- Không chạy được game hay Gradle cục bộ trong môi trường AI: CI là nơi kiểm tra duy nhất.
- Thành công = CI báo "All 226 required tests passed" (mod chính) và "All 6 required tests passed" (mod vũ khí).
- Test hay chập chờn (chạy lại là qua, không phải lỗi): `cavalryBeatsPillager`, `aiPlaysHorde`, `aiPlaysNether`, `detourCavalryGap2`, `pathcavalrygap4`, `lavaTankRules`, `netherZoneRestoresGround`, `nordictroopsrealticks`, `nordictroopsobeysmove`, `mountbuttonautofind`, `latencyMoveWhileFighting`. Chỉ coi là chập chờn nếu nằm trong danh sách và qua khi chạy lại.
- Mỗi thay đổi thêm một mục vào `TESTING.md`, tăng số BUILD (hiện v939).
- `python3 tools/sync_weapons_mod.py --check` phải xanh. Nếu lỗi thời: chạy `python3 tools/sync_weapons_mod.py`, kiểm tra lại, commit các file `weapons-mod/`. Sau khi chạy công cụ: `git checkout -- tools/__pycache__`.
- Trong lớp đồng bộ sang mod vũ khí, `ModItems`, `ModArmorMaterials`, `CombatEvents`, `BonusArmor` phải giữ nguyên. Code cần mod chính nằm giữa `// AOE2-ONLY-BEGIN` và `// AOE2-ONLY-END`.

## Cấm / thận trọng
- KHÔNG chạy `tools/gen_civs.py` (ghi đè `Civ.java` đã sửa tay).
- KHÔNG chạy trọn `tools/import_ron36.py` (ghi đè JSON công trình đã sửa tay, như bộ Human V4 và Governor Center). Chỉ chuyển từng file qua `import_ron36.convert(path, has_base)`.
- Không chạy script mà chưa rõ cách dùng dòng lệnh.
- Không xóa `tools/__pycache__` (đang được theo dõi bởi git).
- Không sửa mẫu khối (schematic) công trình, trừ khi người dùng yêu cầu rõ và khối màu đội `blue_*` đã duyệt ở v906.
- Đổi ID nội bộ công trình (tách theo phe) là thay đổi lớn, làm hỏng save cũ: chỉ làm khi người dùng đồng ý, theo từng đợt.

## Quy trình làm việc chung nhiều AI
- Mỗi AI làm trên nhánh riêng; người dùng gộp vào `main`. Luôn `git pull` trước khi làm.
- Không để hai bên sửa cùng lúc `Civ.java`, `TrainRecipe.java`, `TESTING.md`.
- Commit kết thúc bằng dòng đồng tác giả của công cụ đang dùng.
- Sau mỗi lần cập nhật code, đưa lệnh chạy thành HAI khối riêng (người dùng dùng MSYS2 UCRT64 trên Windows):
  ```
  cd ~/Documents/Rise-of-cube-empire-minecraft
  ```
  ```
  git pull && ./gradlew runClient
  ```
  Build: `git pull && ./gradlew build` (jar `build/libs/aoe2-0.1.0.jar`, bỏ qua `-sources.jar`).

## Điểm kiến trúc cần biết
- `Building` (enum slot), `AreaKind` (id lõi như `blacksmith_core`), `BuildingNames` (tên theo phe), `Civ.java` (tập lacks/whitelist quyết định phe có gì), `Building.VARIANT_FRAMES`, JSON `data/aoe2/buildings/<slot>_<civ>.json`, lang `building.aoe2.*`.
- Huấn luyện: `TrainRecipe` theo từng `AreaKind` (thứ tự = thứ tự UI và phím tắt); khóa tech `needsTech`, khóa công trình `needsBuilding`. Điểm chặn: `OwnedBlockEntity.enqueueCore`, `CommandScreen`, `TrainScreen`, `AiBrain.military`.
- Điều hướng và lệnh kiểu RoN: `UnitNavigation`, `UnitMoveGoal`, `AoeUnitEntity`, `RtsPath`, `UnitBuildingAttackGoal`, `VillagerGatherGoal`, `SiegeAttackGoal`, `GroupPace`.
- Hiệu ứng công trình: `BuildingHealth.damage/crumble/blast/collapse`.
- Chưa port từ RoN: animation windup, pathfinder bất đồng bộ có cache chunk, kéo thả đội hình, Call to Arms / Back to Work, lọc fog phía server.
