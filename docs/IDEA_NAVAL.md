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

## Bổ sung từ hồ sơ kỹ thuật Nations 2.1.0 (tài liệu do chủ dự án cung cấp)
Phân tích tĩnh từ jar, chưa chạy thử trong game. Số liệu khớp phần đọc mã ở trên, thêm các điểm sau. Tên phe dùng theo mod này (Villager, Illager, The Horde, Nether), không dùng "Nomad" / "Piglin" như tài liệu gốc.

### Ba tàu
| Tàu | Thức ăn / Gỗ / Quặng | Thời gian | Dân số | Máu | Giáp | Mớn nước | Xoay tối đa mỗi tick | Pháo một mạn |
|---|---|---|---|---|---|---|---|---|
| Transport Ship | 75 / 225 / 0 | 35 s | 2 | 140 | 4 | 0,35 | 4,5° | không |
| Warship | 345 / 960 / 690 | 60 s | 6 | 220 | 8 | 0,50 | 3° | 4 |
| Flagship | 690 / 1925 / 1650 | 110 s | 10 | 520 | 12 | 0,60 | 2,2° | 8 |
- Tốc độ (thuộc tính điều khiển): 0,26 / 0,20 / 0,17. Tầm tự tìm địch / tầm bắn: Warship 28 / 30, Flagship 32 / 34.
- Chỉ được có 1 Flagship mỗi người chơi (tính cả tàu đang chờ sản xuất ở mọi xưởng). Hai Warship bằng giá thức ăn một Flagship, tổng 440 máu so với 520.

### Xưởng tàu (Shipyard)
- 250 gỗ + 100 quặng, không cộng dân số. Khung 11 x 11 x 13. Đặt được ven bờ: 85% ô nền đáy phải có đất đỡ hoặc nước (dò xuống tối đa 4); cọc đỡ cách 3 khối dưới nền.
- Điểm hạ thủy: mặt nước 3 x 3 cùng cao độ, quét rộng 5 khối ngoài khung, 9 ô phía trên phải thoáng. Không kiểm tra nước có thông ra biển: một ao nhỏ vẫn qua phép thử nhưng nhốt tàu. Cần thử đường từ điểm sinh ra luồng chính.
- Tàu quay mũi ra xa xưởng rồi tự đi tiếp khoảng 6 khối hoặc theo điểm tập kết.

### Đổ quân
- Lính phải đang Follow đúng tàu, cách tối đa 4,5 khối ngang và 4 khối cao mới tự lên (quét mỗi 5 tick). Lên bằng làm hành khách thật, 8 chỗ xếp 2 cột x 4 hàng.
- Unload: từng lính tìm ô đứng gần nhất trong 7 khối ngang (từ cao độ tàu +3 xuống -2); chỉ có 3 ô thì thả 3 và giữ 5 trên tàu. Không kiểm tra đường đi tiếp vào đất liền.
- Tàu chìm trong khoảng 5 giây, hành khách ra mặt nước và nhận sát thương bằng 40% máu tối đa.

### Tìm đường và lái
- Xét 3 x 3 ô nước có khoảng thoáng phía trên, 8 hướng, cấm cắt góc, phạt 0,8 ô không thoáng, có ngoại lệ trong 4 ô quanh điểm xuất phát để thoát kẹt. Cửa sổ 401 x 401, tối đa 60.000 nút. Dò lại sau 20 / 60 / 100 tick tùy trường hợp.
- Lệch hướng trên 70° thì chỉ dùng 15% lực tiến; giảm ga trong 3 khối cuối; vận tốc dịch 12% mỗi tick về giá trị đích. Chạy đều 3 giây được +20% lực. Va ngang khi còn ga, kẹt 15 tick thì lùi 20 tick.

### Chiến đấu
- Bắn mục tiêu: Warship 4 viên cách 3 tick, Flagship 8 viên cách 2 tick, hồi 100 tick cho cả loạt. Ưu tiên tàu địch gần nhất khi đang tự ngắm.
- Tìm điểm bắn: ô nước cách mục tiêu khoảng `sqrt(max(9, (tầm - 3)^2 - chênh cao^2))`; kiểm tra tầm nhìn bằng tia từ 4 khối trên thân tàu, hai điểm ở mục tiêu, lưu 5 tick. Bỏ mục tiêu sau khoảng 60 tick không bắn được, danh sách bỏ qua 200 tick.
- Xoay mạn: chọn hướng vuông góc quay ít nhất; bắt đầu bắn khi sai số dưới 35° hoặc đã chờ 50 tick.
- Đạn: trọng lực 0,05, giữ vận tốc 0,99 mỗi tick, bay khoảng 12 + 0,9D tick (D = khoảng cách), lệch ngẫu nhiên ±(0,3 + 0,025D), bù chuyển động mục tiêu 85% (tối đa 8 khối). Nổ khi trúng thực thể, block hoặc nước.
- Sát thương nổ bán kính 3: B x (1 - 0,6 x d / 3), nhân 1,5 nếu nạn nhân là tàu. B = 9 (thường), 10,8 (có hào quang Flagship), 10 (Grand Salvo). Có kiểm tra cùng chủ / đồng minh trước khi gây sát thương (không bắn nhầm quân mình).
- Công trình: mỗi viên phá ngẫu nhiên tối đa 12 khối (10 với Grand Salvo; cầu 6 / 5), quân đồn trú nhận thêm B/3. Công trình nhỏ gọn sẽ mất tỉ lệ lớn hơn, cần thử lại sức chịu pháo.
- Flagship: mạn phụ tự bắn thêm 8 viên sang địch ở mạn đối diện (trong 34 khối); hào quang 20 khối cho +20% sát thương pháo thường của tàu khác; Grand Salvo tầm 36, 3 đợt x 8 viên vào đĩa bán kính 6, hồi 60 giây, không bù chuyển động.
- Sửa chữa: +4 máu mỗi 2 giây trong 20 khối quanh Shipyard (kể cả đang đánh, nhiều xưởng không cộng dồn), thủy thủ +1,5 mỗi 2 giây sau hơn 200 tick không bị đánh; đủ cả hai là 5,5 mỗi 2 giây.

### Gợi ý áp dụng (của tài liệu gốc, chưa phải quyết định)
- Tách phần di chuyển, tìm bãi, va chạm thành logic chung; mỗi phe khai báo riêng hình dáng, vị trí nòng, loại đạn, chỉ số.
- Hướng tạo hình: Villager tàu buồm đại bác; Illager thuyền dài cơ động, đổ quân nhanh; The Horde tàu xác sống phóng dịch bệnh; Nether tàu bọc giáp Blackstone, pháo dung nham, quay chậm; Ancient thân tàu Deepslate (lưu ý: Deepslate đang là khối của The Horde, nên cân nhắc).
- Thứ tự thử: bờ và tàu vận tải, tàu chiến (mục tiêu đứng yên rồi di động), Flagship (giới hạn ở máy chủ), tích hợp phe.
- Bài thử nên có: ao kín, kênh rộng 2 / 3 / 5 khối, cua 90°, gầm cầu thấp, chọn 9 lính cho 8 chỗ, bãi chỉ 3 ô, hai bờ gần nhau, nhà 200 và 400 khối, hai xưởng có và không có Flagship, nhiều tàu rỗng để đo thời gian tick.

### Việc cần làm riêng cho mod này (rút ra khi đối chiếu)
- Đạn nổ của mod này đã được chặn bắn nhầm quân mình (sửa gần đây, `UnitServerEvents.onEntityHurt`), cùng nguyên tắc với tàu.
- Sát thương đạn nổ hiện theo bán kính nổ, không theo chỉ số đơn vị; nếu làm pháo tàu nên chọn rõ tính theo chỉ số hay bán kính, và đo trước.
- Vẫn chỉ là ý tưởng, chưa viết mã. Tên tác giả gốc chỉ ghi khi chủ dự án xác nhận.
