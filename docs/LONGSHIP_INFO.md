# Longship / Elite Longship (thông tin tham khảo, AoE2:DE, user cung cấp 2026-11-11)

Tàu chiến khu vực (Regional Unique Warship) của nhóm Bắc Âu sau bản cập nhật Hải quân + DLC The Viking Sagas (đổi tên và mở rộng từ Longboat). Rất nhanh, nhỏ gọn, mỗi đòn xả **loạt nhiều mũi tên**.

## Cơ bản
- Civ có: **Vikings, Danes, Saxons, Varangians**. Vì có Longship nên cả 4 civ này **không có Demolition Ship** (trong mod: Demolition chưa có, nhớ khi làm).
- Huấn luyện ở **Dock**, mở từ **Castle Age (Đời III)** mà không cần xây Castle.
- Volley: mỗi lần bắn **4 mũi tên**: 1 mũi chính (7 sát thương, Elite 8) + 3 mũi phụ (mỗi mũi 1 sát thương tên cố định, tối thiểu 1 dù giáp cao; có thêm sát thương cộng thêm lên tàu / công trình). Rỉa máu rất tốt vào mục tiêu giáp tên cao (Ram, công trình, Huskarl, tàu đã Careening / Dry Dock).

## Chỉ số
| | Longship (Castle) | Elite Longship (Imperial) |
|---|---|---|
| Giá | 100 gỗ 50 vàng | 100 gỗ 50 vàng |
| Thời gian huấn luyện | 25 s | 25 s |
| Máu | 130 | 160 |
| Mũi chính | 7 (pierce) | 8 |
| Mũi phụ | 3 mũi x 1 pierce | 3 mũi x 1 pierce |
| Bonus | +9 vs tàu, +7 vs công trình | +11 vs tàu, +8 vs công trình |
| Tầm | 6 | 7 (tối đa 9 -> 10 với Fletching, Bodkin, Bracer) |
| Nạp | 3,0 s | 3,0 s |
| Giáp cận chiến / tên | 0 / 6 | 0 / 8 (+0/+2 với Careening, Dry Dock) |
| Tốc độ | 1,54 ô/s (Galleon 1,43; +20% với Carvel Hull + Clinker) | như trái |
| Nâng cấp lên Elite | — | 750 thức ăn 475 vàng, 60 s, tại Dock, Imperial |
Rẻ hơn của Vikings: 85G/42V (Castle), 80G/40V (Imperial). Máu Saxons cao hơn.
Sát thương tối đa +4 từ Lò Rèn + Chemistry (+1 từ Bogsveigar của Vikings).

## Khác biệt theo civ
- **Vikings:** giảm giá 15% (Castle) / 20% (Imperial); tech Bogsveigar +1 sát thương -> Elite mũi chính 8+5 = 13.
- **Danes:** Longship nhanh hơn +10% (cộng Carvel Hull + Clinker = nhanh nhất game, thả diều tốt).
- **Saxons:** thêm máu qua các đời (trâu bò nhất).
- **Varangians:** bắn nhanh hơn 15% (nạp 3,0 s -> ~2,6 s), DPS cao nhất.

## Gợi ý khi làm vào mod
- Thang mod: máu ~1/3 AoE2 (130/160 -> ~45/55), tầm 6-7 ô ~ 12-14 block; dùng khung `ship_ranged` + volley 4 mũi (1 chính + 3 phụ 1 sát thương) thay vì 1 mũi; nhớ nhánh tam giác (ranged > hulk x1.75 ... xem NAVAL_DESIGN.md) và bonus vs tàu / công trình.
- Civ gating qua `lacks` (các civ khác không có Longship; 4 civ Bắc Âu không có Demolition).
