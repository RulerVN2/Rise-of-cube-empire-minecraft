# Civ: The Pirates — Naval and Raid Civ

> **TRẠNG THÁI: HOÃN (21:37, 10/11/2026).** Lưu lại để làm sau beta. Người thiết kế nhận thấy civ này khó cân bằng.
> Các điểm dễ lệch cần cân bằng kỹ khi bắt đầu làm: (1) Horde (mass) làm "đông hơn thì thắng"; (2) Plunder làm kinh tế tự nuôi; (3) Prison Cart / Boarding đổi chủ đơn vị; (4) không kỵ binh, tường, tháp, Market nên rất dễ bị civ cơ động đánh sớm; (5) công thức sát thương AoE2 làm đơn vị sát thương thấp vô dụng trước giáp cao; (6) nặng máy khi đông quân.
> Gợi ý khi làm lại: làm cuối cùng, sau hải quân và bot AI; có chế độ chỉnh số trong config để thử cân bằng nhanh.

Ý tưởng của người thiết kế (ghi ngày 10/11/2026). Mục "Đề xuất" là gợi ý của Claude, CHƯA được duyệt. Số liệu chưa cân bằng.

## Tóm tắt
Tập hợp cướp biển từ khắp nơi trong thời đại AoE2. Mạnh nhất ở đánh nhanh và cướp phá, cơ chế chơi khác các civ truyền thống nhưng vẫn giữ lõi: dân làng, Town Center, Age, 4 tài nguyên, pop cap.
Không có hải quân trong bản beta đầu; Pirates hoàn chỉnh sau khi làm hải quân (xem NAVAL_DESIGN.md).

## Các ý tưởng đã chốt (từ người thiết kế)
1. **Không có tường phòng thủ và tháp canh.** Thay bằng **Bunker** giá rẻ: lính cung và lính súng nấp vào trong bắn ra ngoài với sát thương cao hơn.
2. **Pirate War Camp** = Barracks + Archery Range hợp thể: huấn luyện bộ binh và cung thủ, về sau cả lính súng.
3. **Không có Stable, không có kỵ binh.**
4. **Siege War Camp** thay Siege Workshop: chỉ huấn luyện đại bác và một vài loại công thành khác (xem đề xuất).
5. **Hệ thống binh sĩ cơ động giá rẻ, mass càng nhiều càng mạnh**: sức mạnh tối đa chỉ đạt khi đông quân.
6. **Hệ thống công nghệ khác truyền thống**; thay University bằng **Brethren Court** (Brethren Council Center, cảm hứng phim Cướp biển Caribbean).
7. **Không có Monastery**; thay bằng **Black Market** (Chợ đen): huấn luyện **Prison Cart** (xe tù binh) dùng bắt mục tiêu thấp máu của địch; khi unload, mục tiêu thành lính của bạn.
8. **Wooden Fort** thay Castle: rẻ hơn Castle, sát thương yếu hơn, máu thấp hơn.

## Đề xuất (chưa duyệt)
### Công thành (Siege War Camp)
- **Culverin → Cannon → Bombard Cannon**: dòng đại bác chính (cơ động hơn Bombard Cannon thường).
- **Powder Keg Cart**: xe thùng thuốc súng lăn vào tự nổ, sát thương công trình rất cao, chết sau khi nổ. Hợp phong cách cướp phá.
- **Swivel Gun Wagon**: xe bắn đạn chùm tầm ngắn, khắc bộ binh đông, yếu trước cận chiến.
- (Sau này, khi có hải quân) Fire Ship, Cannon Galleon thuộc Dock, không thuộc Siege War Camp.

### Mass mechanic ("Horde")
- Mỗi lính Pirate cùng nhóm trong bán kính ~8 block cộng thêm vài % sát thương và tốc độ, tối đa khoảng +25% khi có ~20 lính gần nhau.
- Lính Pirate rẻ hơn và ít máu hơn lính tương đương; đánh lẻ yếu, đánh bầy mạnh.
- Cần hiển thị rõ cho người chơi (vòng nhỏ hoặc số hiện ở panel).

### Công nghệ (Brethren Court)
- Không xếp theo dòng truyền thống "nâng cấp tuyến tính ở Blacksmith / University".
- Gợi ý: mỗi Age mở ra 1 cặp "Điều khoản" chọn 1 trong 2 (không lấy cả hai), tạo nhánh chiến thuật (raid nhanh / pháo / kinh tế cướp).
- Một phần tiền công nghệ trả bằng chiến lợi phẩm cướp được (Plunder), không chỉ 4 tài nguyên thường.

### Raid economy
- Cướp từ công trình, dân làng, xe buôn của địch (và Market / Dock) trả tài nguyên thật cho Pirate.

### Prison Cart / Black Market
- Chỉ bắt được mục tiêu dưới khoảng 25% máu; sức chứa nhỏ (khoảng 5).
- Unload tại Black Market (hoặc chỗ bất kỳ): dân làng thành dân làng, lính thành lính cùng loại, tính vào pop của Pirate.
- Không bắt được đơn vị anh hùng / đơn vị riêng cấp cao (cần quyết định).

### Bunker
- Giá rẻ (gỗ + đá ít), máu thấp, chứa khoảng 5 lính cung / súng, +40% sát thương từ trong bunker.
- Không có tường và tháp nên Bunker là phòng thủ duy nhất ngoài Wooden Fort.

## Đã chốt thêm (21:02, 10/11/2026)
- **Command Center** thay Town Center về mặt tên / kiểu dáng, vẫn hoạt động đúng như Town Center (dân, pop +5, nhận tài nguyên, huấn luyện dân làng, Age).
- **Cách thắng như bình thường** (diệt đối thủ).

## Đơn vị Pirate War Camp (người thiết kế mô tả; tên và số liệu là đề xuất)
Chung: rẻ hơn dòng truyền thống, cơ động, sát thương cơ bản thấp nhưng mass thì mạnh (Horde), HP / giáp nhìn chung thấp.

1. **Bộ binh cơ bản** (đề xuất tên: Deckhand → Buccaneer → Cutthroat → Reaver): 4 dạng, nâng cấp như bình thường (Blacksmith / công nghệ hiện hành). Sát thương cơ bản thấp, rẻ hơn Militia line, gây thêm một chút sát thương lên đơn vị kinh tế (dân làng, xe buôn).
2. **Cung thủ** (Pirate Bowman → Pirate Crossbowman): chỉ một lần nâng cấp, dừng ở Crossbowman; sát thương cao, máu và giáp thấp.
3. **Lính hàng giáo** (Boarding Pikeman → Sea Pikeman → Corsair Halberdier): 3 cấp. Sát thương thấp nhưng tầm đâm dài như Steppe Lancer, mạnh khi mass, thuộc nhóm trash unit (rẻ, không tốn vàng), vẫn khắc kỵ binh như thường.
4. **Lính phóng lao chống cung thủ** (Harpooner → Elite Harpooner, 2 cấp): sát thương cao hơn Skirmisher thường nhưng giáp và giáp xuyên thấp hơn.
5. **Lính súng**:
   - Đời 3 (Castle Age): **Pistoleer**, một tay súng ngắn với gậy hỗ trợ ngắm: bắn chậm, sát thương thấp, độ chuẩn xác rất cao.
   - Đời 4 (Imperial Age): **Musketeer**, súng musket, chạy nhanh, sát thương như Hand Cannoneer nhưng giáp thấp hơn, thêm chút sát thương lên kỵ binh.

Lưu ý cân bằng: sát thương theo công thức AoE2 (max(1, tấn công - giáp)) nên đơn vị "sát thương thấp" bị giáp cao hút gần hết; Horde bonus nên cộng vào sát thương gốc, không phải sau giáp.

## Đã xác nhận (21:04)
- Bộ binh cơ bản: 4 cấp nâng cấp (Dark → Imperial).
- Phóng lao: 2 cấp.
- Pirates chơi được trên map đất liền (beta đầu không cần hải quân).

## Đã chốt thêm (21:09)
- **Bán tù binh ở Black Market:** tù binh có thể bị bán, nhận 10% giá trị đơn vị (thay vì unload để thành lính).
- **Không có kỵ binh:** Pirates dựa vào lính phóng lao (Harpooner) để chống cung thủ và truy đuổi.
- **Công nghệ hải quân của DLC** vẫn giữ cho Pirates (áp dụng khi có hải quân).
- **Công nghệ University truyền thống:** Pirates chỉ giữ **Masonry, Chemistry và Ballistics** (thay University bằng Brethren Court có hệ công nghệ riêng; ba tech này nằm CÙNG HỆ với công nghệ riêng của Brethren Court, nghiên cứu tại Brethren Court).

## Công nghệ "Quan điểm chiến lược" (21:18)
Ngoài Masonry / Chemistry / Ballistics, các công nghệ còn lại của Brethren Court là dạng **Quan điểm chiến lược**: mỗi cặp là hai lựa chọn "A / B" (hiểu là chọn một trong hai, không lấy cả hai; cần xác nhận).
- **Castle Age:**
  - Tăng tốc thu nhập gỗ / Tăng tốc thu nhập thức ăn.
  - Thuyền đi nhanh hơn / Thuyền tấn công mạnh hơn (có hiệu lực khi có hải quân).
- **Imperial Age:**
  - Giảm nhẹ giá các đơn vị / Tăng tốc huấn luyện các đơn vị trong War Camp.
  - Battle Bunker rẻ hơn và hoàn trả chút tài nguyên sau khi bị phá / Battle Bunker trâu hơn và thêm slot garrison.
- Con số (đề xuất, chưa cân bằng): thu nhập +15%, giảm giá đơn vị -10%, huấn luyện nhanh +25%, Bunker rẻ -25% và hoàn 30% khi bị phá, Bunker +40% máu và +2 slot, thuyền +15% tốc độ / +20% sát thương.
- Tên công trình phòng thủ chính thức: **Battle Bunker**.

## Xác nhận (21:19)
- Mỗi cặp "A / B" của Quan điểm chiến lược là chọn một trong hai.
- Dark Age và Feudal Age không có Quan điểm chiến lược.

## Bonus civ (ĐÃ CHỌN 21:25; số liệu chưa cân bằng)
1. **Plunder (Cướp phá):** giết dân làng / xe buôn địch trả 20% giá đơn vị; phá công trình địch trả 10% giá công trình; giết lính địch trả 5% giá. Trần tối đa mỗi phút để tránh vòng lặp "nuôi quân bằng chiến lợi phẩm".
2. **Horde (Bầy đàn):** lính Pirate cùng chủ trong bán kính 8 block được +1% sát thương gốc và +0,5% tốc độ mỗi lính (tối đa +25% sát thương, +10% tốc độ ở 25 lính). Trừ dân làng, anh hùng và công thành.
3. **Sea Legs (Chân thủy thủ):** bộ binh, lính giáo, lính phóng lao Pirate di chuyển nhanh hơn 5%; Pirate War Camp huấn luyện nhanh hơn 10%.
- **Team bonus:** tàu của đồng minh rẻ hơn 10% (có hiệu lực khi có hải quân).
- Bỏ bonus "Smuggler's Cut" (Pirates không có Market). Bán tù binh 10% giá vẫn giữ, ở Black Market.
- **Điểm yếu (cố ý):** không kỵ binh, không tường / tháp, không Market, lính ít máu / giáp thấp, đánh lẻ yếu; Dark Age và Feudal Age chủ yếu dựa vào raid và mass sớm.

## Hệ quả của việc không có Market
- Không đổi tài nguyên được, không có xe buôn / thương mại, không cống nạp tài nguyên (mod hiện đòi có Market để mở Diplomacy tribute).
- Nguồn tài nguyên thiếu hụt phải bù bằng raid (Plunder), bán tù binh (Black Market) và đào mỏ.
- **Cống nạp tài nguyên được gán cho Black Market** (đã chốt 21:26): có Black Market thì mở Diplomacy tribute cho Pirates, thay cho Market (kỹ thuật: điều kiện hasMarket của Diplomacy phải nhận Black Market khi civ là Pirates).

## Hải quân Pirates (ĐỀ XUẤT của Claude, 21:28; người thiết kế đã chốt chắc chắn có Cannon Galleon)
Dùng tam giác khắc chế mới trong NAVAL_DESIGN.md (Galley > Hulk, Fire > Galley, Hulk > Fire). Pirates chuyên tàu nhỏ nhanh đánh rồi rút, ít tàu chiến hạng nặng.
- **Dock** tên là **Smuggler's Cove** (Vịnh buôn lậu): cũng là nơi đổi tù binh bán được 10% (hoặc chỉ ở Black Market, tùy chốt).
- **Sloop → Brigantine → Frigate** (thay dòng Galley): nhanh hơn, rẻ hơn, giáp thấp, bắn chùm gần; mass mới mạnh (Horde áp dụng cho tàu).
- **Fire Sloop → Fire Ship → Fast Fire Ship:** như dòng Fire chuẩn.
- **Boarding (đánh cướp tàu, đã duyệt 21:33, cần điểm yếu để tránh OP):**
  - Bắt tàu địch khi máu dưới ~20%; chỉ tàu cận chiến Pirates thực hiện, mỗi lần một tàu, không áp dụng cho Cannon Galleon / tàu lớn nhất / tàu vận tải đang chở quân.
  - Điểm yếu (đề xuất): (1) tàu đang "áp mạn" đứng yên ~4 giây, không di chuyển, không bắn, dễ bị tàu khác đánh; (2) hồi chiêu dài (~60 giây) cho mỗi tàu; (3) tàu cướp được có máu rất thấp, mất 50% Horde bonus và không nâng cấp được; (4) giới hạn tối đa 5 tàu cướp được cùng lúc; (5) tàu bị bắt trong vòng 10 giây sau khi bắt vẫn thuộc về chủ cũ nếu tàu Pirates bắt nó bị chìm.
- **Cannon Galleon (đã chốt):** tàu công thành chủ lực, tầm xa, sát thương cao lên công trình, yếu khi bị áp sát; mở ở Imperial Age cùng Chemistry. Pirates không có Catapult Galleon.
- **Tàu vận tải:** Transport Ship thường (để đưa Pirate Marauder đổ bộ); cướp biển ưu tiên đổ bộ nhanh.
- **Unique ship:** KHÔNG làm (đã chốt 21:33).
- **Wonder:** **Pirate Haven / Tortuga** (đề xuất tên) thay Wonder chuẩn.
- Công nghệ hải quân của DLC vẫn giữ cho Pirates (đã chốt); Quan điểm chiến lược Castle Age có lựa chọn tàu nhanh / tàu mạnh.

## Điều cần quyết định
- Duyệt / sửa điểm yếu của Boarding và danh sách tàu ở trên.
- Tên Wonder / Dock và đơn vị riêng khi có hải quân.

## Việc kỹ thuật mod cần làm (khi triển khai)
- Civ không có Stable (đã nhận ra trước đó cho Aztecs / Mayans, chưa được hỗ trợ) và không có tường / tháp.
- Công trình thay thế theo civ (War Camp thay Barracks + Archery Range, Siege War Camp, Brethren Court, Black Market, Wooden Fort, Bunker) và biểu tượng công trình theo civ (hiện chưa hỗ trợ).
- Cơ chế nấp: tận dụng hệ thống Garrison hiện có, thêm bonus sát thương khi lính bắn từ trong công trình.
- Mass bonus: tính theo lính cùng chủ trong bán kính (thêm attribute modifier theo thời gian, chú ý hiệu năng khi đông).
- Prison Cart + chuyển chủ đơn vị: đổi chủ thực thể, ngoại giao và pop tương ứng.
- Raid economy: sự kiện sát thương công trình / giết dân trả tài nguyên.
