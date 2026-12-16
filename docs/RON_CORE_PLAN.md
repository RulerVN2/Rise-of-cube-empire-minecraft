# Nhánh `ron-core`: RoN làm xương sống

Trạng thái: giai đoạn 1 xong (RoN gốc biên dịch được trên CI). Mod cũ nằm ở `legacy/` để tham khảo khi chuyển; nhánh `main` vẫn là bản chơi được.

## Giữ lại từ mod cũ (người dùng chọn)
- 4 phe, đơn vị, model, âm thanh
- Schematic công trình của người dùng -> thành công trình hoàn chỉnh kiểu RoN (không còn lõi công trình)
- Lobby, Sandbox, bản đồ tuỳ chỉnh
- Cân bằng riêng: vàng + gỗ, không Ages, giá x0,65

## Các giai đoạn
1. RoN gốc chạy được trên nhánh mới (xong).
2. Đổi nhận diện (xong): tên hiển thị "RoN - ROCE", mô tả và ghi công GPL. Giữ mod id `reignofnether` và package RoN bên trong để mọi asset/code RoN chạy nguyên (đổi id sẽ làm hỏng hàng nghìn đường dẫn asset).
3. Công trình: chuyển schematic của người dùng sang lớp `Building` / `BuildingPlacement` của RoN.
4. Đơn vị và phe: đưa từng phe (Villager, Illager, Horde, Nether) vào khung `Unit` / goal của RoN, thay logic cũ.
5. Kinh tế: bỏ Ages, chỉ vàng + gỗ, giá x0,65.
6. Lobby, Sandbox, bản đồ tuỳ chỉnh, AI.
7. Test: GameTest cho lệnh, giao tranh, công trình trên khung mới; gộp vào main khi đạt.

## Tiến độ (cập nhật)
- Giai đoạn 1, 2 xong. Giai đoạn 3 (công trình): 91 schematic đã đổi sang `.nbt`; 7 công trình Villager, 8 Horde, 9 Nether đã dùng schematic của người dùng trong logic RoN.
- Còn chờ giai đoạn đơn vị: Stable, War Workshop, Governor Center, Guard Tower, Market, tường, cổng, Dungeon, Slime Pit, Witch Hut, Bone Pit, toàn bộ phe Illager.

## Giai đoạn 4: đơn vị (chưa làm)
RoN đã có sẵn lớp cho: piglin (grunt, headhunter, marksman, brute, hoglin, blaze, ghast, wither skeleton, strider, magma cube), zombie, husk, drowned, skeleton, stray, spider, creeper, slime, bat, witch, evoker, vindicator, pillager, ravager, iron golem... Dùng nguyên các lớp này.
Cần viết mới theo khung `Unit` / goal của RoN (đơn vị riêng của người dùng, không có trong RoN): raider, llama, camel_rider, mounted_crossbowman, knight, ashigaru, rocket_soldier, swordman, axeman, field_medic, elf_warden, elf_ranger, wolf, gyrodyne, airship, stray_goat, wizard, marauder, phantom, zoglin, silverfish, baby_hoglin, witherborn, boomhand_gunner, bonecrack_crawler, flittermass_swarm, zombie_brute, gilded_tusker, lava_tank, nordic_troops, war_bear, battering_ram, mounted_catapult, bombard_cannon, corpse_wagon.
Phe Illager = phe thứ 4 đăng ký qua `Factions.register` (xem `faction/New Faction.md`), cần đơn vị thợ riêng (Slave) và công trình riêng.
Thứ tự: (a) khung phe Illager + thợ, (b) nhóm đơn vị bộ binh, (c) kỵ binh/thú, (d) công thành, (e) hiệu ứng, âm thanh, model.

## Cập nhật 2026-12-16
Giai đoạn 4 xong cho Villager và Illager (đơn vị, công trình, 32 công nghệ). Giữ lương thực (3 tài nguyên) theo quyết định của người dùng, thay cho "chỉ vàng + gỗ". Còn Horde, Nether, tường/cổng, lobby/bản đồ/AI. Chi tiết và quy tắc: `docs/HANDOFF_RON_CORE.md`.
