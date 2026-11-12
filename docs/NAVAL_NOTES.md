# Hải quân (Naval Warfare) AoE2 DE — ghi chú thiết kế cho sau này

> Nguồn: ghi chú do người dùng cung cấp (chưa kiểm chứng với bản vá mới nhất). Mod hiện **chưa có** tàu / Dock / Hải quân (beta đầu không có). Dùng làm tài liệu gốc khi bắt đầu làm hải quân.

Hệ thống hải quân trong AoE2:DE đã được cải tổ toàn diện (Naval Overhaul): cơ chế khắc chế, nhánh nâng cấp tàu chiến, công nghệ Dock / University và kinh tế biển đều đổi so với bản truyền thống.

## 1. Tam giác khắc chế mới và các nhánh tàu chiến

Bỏ cơ chế "Tàu nổ (Demolition) nằm trong tam giác cơ bản"; thay bằng tam giác khắc chế thực thụ, tách rõ Sát thương tên (Pierce) và Sát thương cận chiến (Melee).

| Nhánh | Chuỗi nâng cấp | Đặc điểm | Vai trò |
|---|---|---|---|
| Tàu chiến tầm xa | Galley → War Galley → Galleon | Bắn tên, Pierce, giáp *Long Ranged Ship*. Hưởng Fletching, Bodkin Arrow, Bracer và Chemistry. | Khắc chế Hulk (tầm xa, Hit & Run); bị Fire Ship khắc chế. |
| Tàu lửa | Fire Galley → Fire Ship → Fast Fire Ship | Sát thương chuyển hẳn sang Melee, cộng thêm lớn lên nhóm Long Ranged Ship. | Khắc chế Galley; thua nặng trước Hulk. |
| Tàu móc câu cận chiến **[MỚI]** | Hulk → War Hulk → Carrack | Di chuyển nhanh, tấn công tầm cực gần (Melee), giáp cận chiến cao. Hưởng nâng cấp cận chiến của Lò Rèn (Forging, Iron Casting, Blast Furnace). Bản vá gần nhất: HP Hulk/War Hulk 85/110, giáp cận chiến 3/4/5. | Khắc chế Fire Ship (giáp cận chiến dày); sợ bị Galley rỉa máu. |
| Tàu cảm tử | Demolition Ship (một dòng duy nhất) | Không còn 3 cấp Raft/Ship/Heavy; nâng cấp 25 Gỗ + 75 Vàng. Sát thương nổ giảm, mang tính tình huống. | — |

Lưu ý: civ có Unique Ship (Vikings, Koreans, Portuguese...) không còn mua được Demolition Ship.

## 2. Tàu công thành và tàu đặc biệt

**Tàu công thành tầm xa**
- Cannon Galleon / Elite Cannon Galleon: civ có thuốc súng.
- Dromon: tàu bắn đá tầm xa (từ Đời III) của La Mã, Byzantines, Armenians, Georgians, Huns, Goths.
- Lou Chuan (Lâu Thuyền): tàu chiến kiêm công thành đa năng của nhóm Đông Á / Tam Quốc.
- Catapult Galleon **[MỚI]**: dành cho civ không có thuốc súng, trước thiếu tàu bắn phá bờ (Aztecs, Maya, Inca, Cumans).

**Unique Ships**
- Longship (đổi tên từ Longboat): bắn nhiều mũi tên; mở rộng cho Vikings, Danes, Saxons, Varangians.
- Turtle Ship (Koreans): tàu bọc thép tầm gần.
- Caravel (Portuguese): bắn xuyên thấu nhiều mục tiêu trên một đường thẳng.
- Thirisadai (Dravidians): chiến hạm khổng lồ, trâu bò, bắn nhiều loạt tên.

## 3. Kinh tế biển và đồn trú Dock

- **Giao diện Dock** gộp vào một trang (không còn tab trang 2).
- **Đồn trú và bắn tên:** tối đa 5 Fishing Ship vào Dock; khi có tàu cá bên trong, Dock bắn tên phòng thủ như Town Center.
- **Whaling:** có bãi Cá Voi ngoài khơi; Fishing Ship khai thác cá voi tự đổi thành Whaling Ship và thu **Vàng** thay vì Thực.
- **Trade Cog:** nút chuyển chế độ ngay trên tàu: 100% Vàng, 100% Gỗ, hoặc 50% Vàng + 50% Gỗ.
- **Smart Fish Trap:** tự xây lại bẫy cá điều khiển ngay trên Fishing Ship; Shift + chuột phải vào Dock để rải bẫy cá quanh Dock (giống rải ruộng ở Town Center).
- **Transport Ship:** không cần Careening / Dry Dock để tăng chỗ chứa; mặc định sức chứa 20 đơn vị.

## 4. Công nghệ hải quân mới (Dock và University)

Nâng cấp tàu không còn lẻ từng loại; nhiều công nghệ cũ ở Dock chuyển sang University.

| Nơi | Công nghệ | Đời | Giá | Tác dụng |
|---|---|---|---|---|
| Dock | Medium Warships (mới) | III | 150 Gỗ, 100 Vàng | Nâng cả 3 nhánh: Galley → War Galley, Fire Galley → Fire Ship, Hulk → War Hulk. |
| Dock | Heavy Warships (mới) | IV | 400 Gỗ, 315 Vàng | Nâng cả 3 nhánh lên cấp cuối: Galleon, Fast Fire Ship, Carrack. |
| Dock | Fishing Lines (mới) | II | 50 Thực, 100 Gỗ | Tàu cá làm nhanh hơn +10%, chở thêm +5. |
| Dock | Gillnets (làm lại) | III | 100 Thực, 125 Gỗ | Tàu cá nhanh hơn thêm +10%, chở thêm +5. |
| University | Careening (đổi chỗ) | III | 100 Thực, 200 Vàng | +1 giáp tên (Pierce) cho tàu. |
| University | Dry Dock (làm lại) | IV | 200 Thực, 400 Vàng | Thêm +1 giáp tên cho tàu (tăng tốc độ cũ tách sang nhánh mới). |
| University | Carvel Hull (mới) | III | 150 Thực, 100 Gỗ | Tàu di chuyển nhanh hơn +10%. |
| University | Clinker Construction (mới) | IV | 350 Thực, 200 Gỗ | Tàu nhanh hơn thêm +10%. |
| University | Siphons (mới) | III | 100 Thực, 175 Vàng | Fire Ship có đòn phun lửa tích tụ (explosive charge) gây sát thương lớn. |
| University | Incendiaries (mới) | IV | 200 Thực, 325 Vàng | Fire Ship bị đánh chìm sẽ phát nổ, sát thương lan cho tàu địch xung quanh. |
| University | Shipwright (đổi chỗ) | IV | 1000 Thực, 300 Vàng | Giảm 20% giá Gỗ đóng tàu, tăng 54% tốc độ đóng tàu. |

## Ghi chú cho mod (khi bắt đầu làm)
- Ràng buộc hiện tại: tối đa 4 người chơi/trận, bản đồ tối đa 384; beta đầu chưa có tàu / Dock / Champa / bot.
- Mod đã có cơ chế bãi cá (DepositBlock FISH) và WaterGuard giữ lính khỏi nước, cần xem lại khi thêm tàu.
- Cần quyết định: mô hình tàu (entity riêng, không dùng ngựa/ván), giao thông qua nước, Dock đồn trú như Town Center.

## Bổ sung: Catapult Galleon của Vikings
Vikings (cùng Danes, Saxons, Varangians) dùng Catapult Galleon thay Cannon Galleon, mở khóa ngay Đời IV, hưởng giảm giá tàu 20% và Siege Engineers. Chi tiết: `docs/CIV_VIKINGS.md`.
