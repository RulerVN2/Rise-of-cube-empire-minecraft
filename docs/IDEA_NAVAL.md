# Ý tưởng tương lai: Hải quân (tham khảo mod "Reign of Nether: Nations")

**Trạng thái: CHỈ LÀ Ý TƯỞNG LƯU GIỮ, chưa làm.** Dành cho nhánh `ron-core` (mod id `reignofnether`). Không lẫn với các file `docs/NAVAL_*.md` và `docs/LONGSHIP_INFO.md`, đó là ghi chú của mod cũ (`legacy/`). Chưa quyết phe nào có hải quân (Villager, Illager, The Horde, Nether).

## Nguồn tham khảo
- Jar "Reign of Nether: Nations" 2.1.0 của SoLegendary (tác giả RoN), giấy phép GNU GPLv3 (ghi trong `mods.toml`), cùng giấy phép với repo này. Chủ dự án xác nhận giấy phép là GPL.
- Đã dịch ngược các lớp tàu để đọc (chỉ đọc, không chạy). Mod đó cùng mod id `reignofnether` nên không cài chung được với mod này.
- Mã nguồn công khai của bản Nations: chủ dự án tìm trên GitHub nhưng KHÔNG thấy (chỉ có repo RoN gốc của SoLegendary, không chứa mã tàu). Nên nguồn duy nhất hiện có là jar đã biên dịch (đọc qua dịch ngược, tên bị làm rối). Nếu muốn mã gốc, cách đúng là hỏi tác giả; chưa làm.
- Ghi tác giả gốc vào đầu các file nếu có chuyển mã từ họ: CHƯA làm, chờ chủ dự án xác nhận.

## Cách họ làm (tóm tắt)
- Tàu là `PathfinderMob` có chuyển động riêng: nổi về `mặt nước − mớn nước` (Transport 0,35, Warship 0,5), đẩy theo hướng với "ga" và quán tính, không bị dòng nước đẩy, không nhận sát thương rơi, mắc cạn 15 tick thì lùi 20 tick.
- Lái tàu có bán kính quay (Transport 4,5°/tick, Warship 3°/tick), giảm ga khi cua gắt hoặc gần đích, chạy thẳng 60 tick được cộng 20% tốc độ, tự tránh tàu khác.
- Dò đường riêng `ShipNavigation`: A* theo lưới ô nước (tối đa 60.000 nút, tầm 200 khối, ô sát bờ bị phạt, cần khoảng trống thân tàu), làm mượt đường bằng kiểm tra đường thẳng, dò lại cách nhau 20 đến 100 tick. Chạy đồng bộ trên luồng chính.
- Transport Ship: 140 máu, giáp 4, tốc độ 0,26, chở 8 lính. Lính "theo" tàu thì tự lên, nút Unload thả lính lên bờ gần nhất (bán kính 7). Tàu chìm thì thủy thủ mất 40% máu.
- Warship: 220 máu, giáp 8, tầm bắn 30, đạn 9 sát thương (12 vào công trình, nổ lan 3 khối), bắn hai mạn lệch nhau vài tick. Tìm điểm đứng bắn có tầm nhìn thông, bỏ mục tiêu nếu quá xa khoảng 60 tick. Có thêm chiêu Ship Bombard và Flagship.
- Shipyard: tìm ô nước thoáng gần nhất quanh công trình (tối đa 5 khối) để hạ thủy, rồi cho tàu đi tới điểm tập kết. Tàu được sửa gần Shipyard (+4 mỗi 2 giây trong 20 khối), thủy thủ tự sửa chậm sau 10 giây không bị đánh.
- Có kèm bản đồ có biển (`big_island`, `crown_archipelago`).

## Rủi ro khi đưa vào mod này
- Giao diện `Unit` khác: của mod này mới hơn (`Abilities`, hồi chiêu, điện tích, tự dùng, vai kịch bản, lệnh khi chết). Mã của họ đời cũ, phải viết lại theo mã này (như `AirshipUnit`), không chép dán được.
- Dò đường: mod này có A* bất đồng bộ (`RtsPathfinder`). `MoveToTargetBlockGoal.useRtsPathfinding()` ghi đè được để tàu dùng dò đường riêng. Đã có sẵn `MobilityClass.AQUATIC` và phân loại ô nước.
- Lính trên tàu: `Mob.getNavigation()` của người cưỡi trả về của vật chở, giống lỗi Knight và ngựa đã sửa. Lính trên tàu phải bị khóa lệnh.
- Mod này chưa có luật đặt công trình sát nước (chưa thấy); Shipyard cần kiểm tra thêm.
- AI (`AiBrain`) và sương mù chưa biết tàu.
- Cần bản đồ có biển, và quyết định thiết kế phe nào có hải quân.

## Kế hoạch đề xuất (theo giai đoạn)
1. Tàu thử trên hồ nhân tạo: `ShipUnit` + dò đường lưới ô + GameTest tự đào hồ (đi A đến B vòng đảo, không mắc cạn, không trôi, chìm khi chết). Kiểm thử được bằng CI.
2. Shipyard và hạ thủy (mẫu khối do chủ dự án dựng, khối khởi đầu là khối thật).
3. Tàu chở quân: lên tàu, Unload, khóa lệnh lính trên tàu.
4. Tàu chiến: pháo mạn, kiểm tra tầm nhìn bắn, bắn công trình bờ (dùng sẵn `UnitBowAttackGoal`, `RangedAttackBuildingGoal`).
5. AI, sương mù, cân bằng, hiệu ứng, mô hình 3D.
- Đánh giá: giai đoạn 1 đến 2 kiểm thử được bằng CI; giai đoạn 3 vừa; giai đoạn 4 đến 5 rủi ro cao hơn vì cần chơi thử.
