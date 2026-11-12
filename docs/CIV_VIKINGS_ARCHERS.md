# Vikings — dòng cung thủ riêng (để sau này)

> Ý tưởng, chưa làm (mod chưa có Vikings). Tên tiếng Anh, cần kiểm lại lịch sử trước khi chốt.

## Quyết định
Vikings **bỏ cả Archer, Crossbowman và Arbalester**, thay bằng dòng cung chiến Bắc Âu (phương án A):
- Feudal: **Norse Bowman** (thay Archer)
- Castle: **Hird Bowman** (thay Crossbowman)
- Imperial: **Marksman of the Hird** (thay Arbalester)
"Hird" = đội thân binh của lãnh chúa. Cơ sở: cung thủ Viking là chiến binh bộ binh mang cung săn gỗ du/tần bì, bắn từ thuyền và sau tường khiên; nỏ gần như không dùng thời Viking.

## Đề xuất chỉnh riêng và cân bằng (so với Archer 16 HP / Crossbowman / Arbalester hiện có trong mod)
Khác Britons (cung dài, tầm xa), Ethiopians (bắn nhanh +18%) và Chinese (đa tiễn), dòng Vikings là **cung thủ trâu, đánh vừa phải, đứng tuyến giữa**:
- **Trâu hơn:** máu cao hơn dòng Archer thường khoảng +25% / +30% / +35% (ba cấp); mang khiên tròn nhỏ nên +1 giáp tên (từ Castle +2).
- **Chậm hơn một chút:** tốc độ di chuyển khoảng -8% (nặng áo mail và khiên): khó kite, hợp đánh đồng đội dưới thế phòng thủ.
- **Tầm bắn trung bình:** bằng Archer ở Feudal, +1 block ở Castle, +1 block nữa ở Imperial (vẫn ngắn hơn Longbowman của Britons).
- **Tấn công thấp hơn** (người dùng chốt: trâu hơn thì đánh nhẹ hơn): sát thương mỗi phát khoảng -15% so với Crossbowman / Arbalester ở cấp tương ứng (gần mức Archer thường ở Feudal), tốc độ nạp tên không nhanh hơn.
- **Đánh đổi:** sát thương trên giây thấp hơn rõ so với cung thủ của civ chuyên cung; đổi lại sống lâu hơn nhiều, hợp với bonus kinh tế/đồn lũy của Vikings.
- **Giá:** giữ giá Archer / Crossbowman / Arbalester thường (không giảm giá) để không ép cân bằng; nếu Vikings thiếu cung thủ rẻ thì bù bằng bonus khác.
- Tùy chọn cấp cuối: cho "Marksman of the Hird" bắn từ trên Longship tốt hơn (khi có hải quân).

## Trang bị và hình ảnh
- Cung gỗ lớn, ống tên da; khiên tròn gỗ đeo lưng hoặc cầm tay (cấp cao viền thép); áo da / mail ngắn; mũ sắt Viking (nasal) cấp cao; râu tết; palette nâu-xám, đỏ sẫm, thép.
- Cần: cung (idle + kéo 0/1/2 như các cung khác), giáp 4 món, khiên (overlay), icon (3 cấp), skin.

## Kỹ thuật
- Đổi nhãn/chỉ số ba UnitType và cây công nghệ Vikings: bỏ archer, crossbowman, arbalester (cơ chế `lacks`/replace như Highlander, Fork Cart); bonus tech cung (Fletching, Bodkin Arrow, Bracer...) vẫn áp dụng.
- **Chốt:** Vikings, Danes và Varangians **dùng chung** dòng cung thủ này (Norse Bowman → Hird Bowman → Marksman of the Hird). **Saxons không dùng**, giữ dòng Archer / Crossbowman / Arbalester thường.
