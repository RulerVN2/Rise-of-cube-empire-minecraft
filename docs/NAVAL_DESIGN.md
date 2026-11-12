# Hải quân — tài liệu thiết kế (bản sau beta đầu)

> Trạng thái (v414): **đã làm N1 (Dock Châu Âu + Châu Á, thực thể tàu, điều hướng nước) và N3 (ba dòng tàu chiến, tam giác khắc chế, Medium / Heavy Warships)**, chưa thử trong game. v415: đã làm N2 (Fishing Ship tự đánh cá + nộp ở Dock, Fishing Lines, Gillnets; khoang 24, mẻ 8 Thực / 20 tick theo thang của mod). v417: đã thêm N6 Transport Ship (20 chỗ, dùng lại cơ chế lên xe ram) và N4 Catapult / Cannon Galleon (SiegeAttackGoal). Chưa làm: N5 công nghệ University + bonus civ, thể loại bản đồ có nước. Khác thiết kế gốc: tầm Galley 20/22/24 block, Fire/Hulk đánh sát thân (tầm cận chiến), tàu chỉ đi ở nước sâu >= 2 và cách bờ 2 block (chưa có tàu vào bãi cạn). Dựa trên `docs/NAVAL_NOTES.md` (Naval Overhaul của AoE2:DE), `docs/CIV_VIKINGS.md`, `docs/DLC_VIKING_SAGAS.md`. Mọi con số là **đề xuất khởi điểm** theo thang của mod (máu lính ~1/3 AoE2, 1 ô AoE2 ~ 2 block), cần cân bằng bằng cách chơi thử.

## 0. Quyết định đã chốt
- Hải quân **không thuộc beta đầu**; làm ở bản sau khi 8 civ hiện có đã ổn định.
- **Bản đồ tùy thể loại:** hải quân chỉ xuất hiện ở các thể loại bản đồ có nước; Arabia (hiện có) vẫn không nước.
- **Tàu vận tải làm sau cùng** (sau tàu cá, tàu chiến, công thành, công nghệ).
- **Màu người chơi:** lá buồm của tàu đổi theo màu người chơi đã chọn (như màu đồng phục lính); **không cần họa tiết khác biệt** (buồm trơn một màu, không sọc / hoa văn riêng theo civ hay theo tàu). Cờ nhỏ trên cột buồm cũng theo màu này.
- Chỉ làm tam giác khắc chế **mới** (Galley / Fire / Hulk); không làm bản cũ (không Demolition Ship trong tam giác).

## 1. Phạm vi theo giai đoạn
| Giai đoạn | Nội dung |
|---|---|
| N1 Nền | Thể loại bản đồ có nước; Dock; thực thể tàu đi trên nước (di chuyển, chọn, ra lệnh); sương mù và minimap cho tàu |
| N2 Kinh tế | Fishing Ship thu Thực từ bãi cá, đem về Dock; Fishing Lines, Gillnets |
| N3 Chiến đấu | Galley-line, Fire-line, Hulk-line; tam giác khắc chế; Medium / Heavy Warships |
| N4 Công thành | Catapult Galleon, Cannon Galleon; Siege Engineers và Chemistry áp dụng |
| N5 Công nghệ và civ | University (Careening, Dry Dock, Carvel Hull, Clinker, Siphons, Incendiaries, Shipwright); bonus civ hải quân; Longship (Bắc Âu) |
| N6 Vận tải | Transport Ship (20 chỗ), lên / xuống tàu |
| Sau | Whaling, Trade Cog, Fish Trap thông minh, Unique Ship còn lại, Demolition Ship (nếu muốn) |

## 2. Thực thể tàu
- **Lớp riêng** `ShipUnit` (kế thừa nền đơn vị hiện có, nhưng điều hướng bằng nước): chỉ đi trên khối nước, nước sâu tối thiểu 2 block ("nước sâu"); 1 block là "bãi cạn" (chỉ Fishing Ship và Transport Ship tiến vào gần bờ).
- **Điều hướng:** điều hướng nước riêng (không dùng lại ground navigator); `WaterGuard` hiện giữ lính khỏi nước, nên tàu là thực thể "ngược": một "LandGuard" giữ tàu khỏi đất.
- **Mô hình:** mỗi họ tàu một model (thân + buồm); **chỉ lá buồm (và cờ) tô theo màu người chơi**, phần còn lại giữ màu gỗ / kim loại cố định; âm thanh gỗ / sóng. Texture buồm làm trắng-xám để tô màu như lớp tô giáp của lính (buồm trơn, không họa tiết).
- **Điều khiển:** dùng hệ chọn, ra lệnh, nhóm điều khiển và minimap của camera RTS (chuột phải để di chuyển / tấn công); không lái trực tiếp.
- **Hitbox:** lớn hơn lính (ví dụ 2x4 block), để chọn bằng khung kéo thả.
- **Chìm:** khi hết máu, tàu chìm (animation ngắn), có thể để xác tàu trang trí vài giây.

## 3. Dock (công trình)
- Đặt **sát nước** (ít nhất một cạnh chạm nước sâu); preview xanh/đỏ như các công trình khác (`BuildPreview`).
- Huấn luyện tàu (hàng chờ như Barracks); giá đề xuất ~ 150 Gỗ (đồng bộ AoE2), Team bonus Bắc Âu: rẻ hơn 15%.
- Là điểm nộp Thực của Fishing Ship.
- (Sau) đồn trú tối đa 5 Fishing Ship để bắn tên phòng thủ như Town Center.
- Máu, giáp, đời yêu cầu: theo các công trình quân sự khác (Dark Age mở được, tàu chiến mở theo Age).

## 4. Chỉ số khởi điểm (đề xuất; thang mod ~1/3 AoE2)
Giá theo AoE2, giữ nguyên số lượng tương đối; chỉ máu và sát thương thu nhỏ.

| Tàu | Đời | Vai trò | HP | Tấn công | Tầm | Ghi chú |
|---|---|---|---|---|---|---|
| Fishing Ship | Dark | Thu Thực | 15 | — | — | Mang 10 Thực; +Fishing Lines / Gillnets |
| Galley | Feudal | Bắn tên (Pierce) | 40 | 4 | 9 block | Giáp "Long Ranged Ship" |
| War Galley | Castle (Medium Warships) | như trên | 45 | 5 | 10 | |
| Galleon | Imperial (Heavy Warships) | như trên | 55 | 6 | 11 | |
| Fire Galley | Feudal | Cận chiến (Melee), + sát thương lên Long Ranged | 30 | 3 (+ lớn lên Galley) | 3 | |
| Fire Ship | Castle | như trên | 33 | 4 | 3 | |
| Fast Fire Ship | Imperial | như trên | 40 | 5 | 3 | |
| Hulk | Feudal | Móc câu cận chiến, giáp cận chiến cao | 28 | 3 | 2 | HP 85 / 110 theo bản vá gần nhất (ghi chú) → mod ~28 / 37 |
| War Hulk | Castle | | 37 | 4 | 2 | giáp cận chiến 3 → 4 |
| Carrack | Imperial | | 42 | 5 | 2 | giáp cận chiến 5 |
| Catapult Galleon | Imperial | Công thành tầm xa | 45 | 12 (vs công trình) | 14 | Civ không thuốc súng; Siege Engineers +1 tầm |
| Cannon Galleon | Imperial | Công thành (thuốc súng) | 45 | 14 | 13 | Civ có thuốc súng; Chemistry |
| Transport Ship | Feudal | Vận tải 20 | 35 | — | — | N6 |
| Longship | Castle | Bắn chùm tên, nhanh | 38 | 3 x nhiều mũi | 8 | Bắc Âu |

Tam giác (quan trọng nhất): Galley/Galleon > Hulk; Fire > Galley/Galleon; Hulk/Carrack > Fire. Cân bằng bằng hệ số sát thương cộng thêm giữa các lớp.
- **Pierce / Melee:** tàu bắn tên hưởng Fletching, Bodkin Arrow, Bracer, Chemistry; tàu Hulk hưởng nâng cấp Lò Rèn cận chiến (Forging, Iron Casting, Blast Furnace).
- **Giáp tàu:** giáp tên cộng thêm từ Careening (+1) và Dry Dock (+1); University.

## 5. Kinh tế biển
- **Fishing Ship:** thu Thực từ bãi cá (`DepositKind.FISH` đã có: 300 Thực, ô nhỏ); mang về Dock; tự động tìm bãi cá gần; xử lý khi cạn.
- **Bãi cá:** sinh ngẫu nhiên gần bờ trên các bản đồ có nước (xem mục 7).
- Fishing Lines (Feudal 50 Thực + 100 Gỗ, +10% tốc độ và +5 mang) và Gillnets (Castle 100 Thực + 125 Gỗ, thêm +10% và +5).
- **Sau:** Fish Trap, Whaling, Trade Cog.

## 6. Công nghệ
| Nơi | Tech | Đời | Giá | Tác dụng |
|---|---|---|---|---|
| Dock | Medium Warships | III | 150 Gỗ, 100 Vàng | Galley→War Galley, Fire Galley→Fire Ship, Hulk→War Hulk |
| Dock | Heavy Warships | IV | 400 Gỗ, 315 Vàng | →Galleon, Fast Fire Ship, Carrack |
| Dock | Fishing Lines | II | 50 Thực, 100 Gỗ | Tàu cá +10% tốc độ, +5 mang |
| Dock | Gillnets | III | 100 Thực, 125 Gỗ | Thêm +10% và +5 |
| University | Careening | III | 100 Thực, 200 Vàng | +1 giáp tên |
| University | Dry Dock | IV | 200 Thực, 400 Vàng | +1 giáp tên |
| University | Carvel Hull | III | 150 Thực, 100 Gỗ | +10% tốc độ tàu |
| University | Clinker Construction | IV | 350 Thực, 200 Gỗ | +10% tốc độ tàu |
| University | Siphons | III | 100 Thực, 175 Vàng | Fire Ship phun lửa tích tụ |
| University | Incendiaries | IV | 200 Thực, 325 Vàng | Fire Ship chìm sẽ nổ lan |
| University | Shipwright | IV | 1000 Thực, 300 Vàng | -20% giá Gỗ đóng tàu, +54% tốc độ đóng |
Chemistry (University) mở Cannon Galleon; Catapult Galleon mở thẳng ở Đời IV (xem `docs/CIV_VIKINGS.md`).

## 7. Bản đồ (tùy thể loại)
- **Arabia (hiện có):** không nước, không tàu.
- **Thể loại mới có nước (cần ArabiaChunkGenerator / RonMap bản mới):** gợi ý
  - **Coastal:** hai bên có biển, mỗi người một bờ, đánh trên đất liền và ven biển.
  - **Lakes / Rivers:** hồ lớn giữa bản đồ, tàu tranh quyền kiểm soát hồ; hợp nhất để thử hải quân.
  - **Islands / Archipelago:** mỗi người một đảo, cần Transport Ship (làm sau cùng).
- Mỗi thể loại cần: vùng nước sâu đủ rộng (tối thiểu ~24 x 24 block), bãi cạn ở bờ, bãi cá, vị trí Dock gợi ý; thông báo thể loại ở lobby.
- Giữ **bản đồ tối đa 384** và tối đa 4 người; nước không làm tăng đáng kể số chunk sinh.

## 8. Giao diện và điều khiển
- Panel lệnh của tàu dùng lưới nút như lính (di chuyển, tấn công, dừng, chế độ tấn công).
- Thanh build của Dock: lưới biểu tượng các tàu mở khóa theo Age và tech.
- Minimap: tàu hiện chấm theo màu người chơi, nước hiện màu xanh dương.
- Hotkey: nhóm điều khiển 1-9 áp dụng cho tàu; phím chọn tất cả tàu quân sự (nếu cần).
- Thông báo: "Tàu bị tấn công", "Dock hoàn thành", "Hết cá".

## 9. Dịch / hiển thị
- Lang en + vi cho tên tàu, tech, mô tả; icon tàu (tranh minh họa) và icon tech (pixel) — soạn prompt Gemini khi làm N1.
- Tài nguyên art: model tàu (Blockbench), skin; chưa có. Ảnh tham chiếu đã có ở `tools/art_future/naval/`. Lưu ý: một số ảnh tham chiếu có buồm sọc (Longship), buồm đỏ sẫm (Fire Ship) hoặc đen-kem (Fast Fire Ship); khi dựng model thì thay bằng buồm trơn theo màu người chơi.

## 10. Rủi ro và cách giảm
| Rủi ro | Giảm |
|---|---|
| Điều hướng nước: tàu kẹt bờ, đường đi lỗi | Lưới đường đi đơn giản (nước sâu >= 2 block); thử trên bản đồ nhỏ trước; có "LandGuard" tự gỡ kẹt |
| Hiệu năng ở bản đồ lớn | Giới hạn số tàu mỗi người (ví dụ 50); điều hướng chạy theo lô, không mỗi tick |
| Tàu đánh bờ / bộ binh đánh tàu | Dùng chung hệ mục tiêu và tầm; tàu bắn trúng đất liền trong tầm; bộ binh chỉ đánh tàu sát bờ |
| Phạm vi phình to | Bám lộ trình N1→N6; không thêm Unique Ship hay Whaling trước N5 |
| Lên / xuống tàu (N6) | Làm sau cùng; thiết kế riêng khi đến lúc |

## 11. Câu hỏi còn mở (không chặn việc làm N1)
- Thể loại bản đồ nào làm đầu tiên (đề xuất: Lakes / Rivers).
- Số tàu tối đa mỗi người.
- Tàu có tự động đánh trả khi bị tấn công, hay giữ vị trí (chế độ tấn công của lính đã có).
- Có thay Catapult Galleon / Cannon Galleon theo civ ngay N4 hay làm cả hai cùng lúc.
- Thông tin Longship chi tiết (do user gửi): docs/LONGSHIP_INFO.md
