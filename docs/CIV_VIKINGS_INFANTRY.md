# Vikings — dòng bộ binh rìu (thay Militia-line) (để sau này)

> Ý tưởng, chưa làm (mod chưa có Vikings). Tên tiếng Anh, cần kiểm lại lịch sử trước khi chốt.

## Quyết định
- **Dùng chung:** Vikings, Danes, Varangians. **Saxons không dùng**, giữ Militia-line thường (Saxons là civ bộ binh truyền thống).
- **Chỉ gồm rìu** (không có nhánh kiếm và khiên).
- **Không có hiệu ứng đặc biệt** (không "xông trận"); chỉ khác chỉ số.
- Tên cuối **Hirdman** đã chốt (thống nhất với dòng cung thủ Hird Bowman).

## Dòng 5 cấp (thay Militia → Man-at-Arms → Long Swordsman → Two-Handed Swordsman → Champion)
| Cấp | Tên | Ghi chú |
|---|---|---|
| Dark | **Raider** | Rìu nhỏ, khiên gỗ, áo da |
| Feudal | **Axe Raider** | Rìu một tay tốt hơn, mũ da hoặc sắt đơn giản |
| Castle | **Bearded Axeman** | Rìu râu (Dane axe), mũ sắt nasal, áo mail ngắn |
| Imperial | **Great Axeman** | Rìu lớn hai tay hoặc rìu râu, giáp thép |
| Champion | **Hirdman** | Thân binh tinh nhuệ, rìu khắc, mũ sắt, áo mail nặng hơn |

## Cân bản (so với Militia-line truyền thống hiện có trong mod)
Chiến binh "đột kích dữ dội, chịu đòn kém":
- **Tấn công:** cao hơn khoảng +15% mỗi cấp.
- **Máu:** thấp hơn khoảng -12%.
- **Giáp cận chiến và giáp tên:** thấp hơn khoảng -1 so với cấp tương ứng.
- **Tốc độ:** nhanh hơn chút (+5%).
- **Giá:** giữ giá Militia-line thường.
- Forging, Iron Casting, Blast Furnace, Gambesons (nếu civ có) vẫn áp dụng như Militia-line.
- Đây là tỉ lệ đề xuất; chốt số cụ thể khi làm.

## Phân biệt với đơn vị khác
- **Berserk** (unique, tự hồi máu) và **Varangian Guard** (xung kích nhanh, sinh Vàng) là đơn vị riêng; dòng này là bộ binh thường đánh theo hàng, không kỹ năng đặc biệt.

## Trang bị và hình ảnh
- Rìu nhỏ → rìu râu → rìu lớn → rìu khắc; khiên tròn gỗ (cấp thấp) đến thép; áo da → mail → mail nặng; mũ da → mũ sắt Viking có nasal; râu tết; palette nâu, xám thép, đỏ sẫm.
- Cần: vũ khí 5 cấp, giáp 4 món x 5 cấp (hoặc dùng chung vài cấp), khiên, icon 5 cấp, skin.

## Kỹ thuật
- Đổi nhãn/chỉ số 5 UnitType; cây Vikings, Danes, Varangians bỏ militia, man_at_arms, long_swordsman, two_handed_swordsman, champion và thay bằng dòng mới (cơ chế `lacks` / replace như Highlander, Fork Cart).
- Các hàm `MilTech.militiaLine(...)` (Gambesons) cần nhận cả dòng mới.
