# Nhánh `ron-core`: RoN làm xương sống

Trạng thái: giai đoạn 1 xong (RoN gốc biên dịch được trên CI). Mod cũ nằm ở `legacy/` để tham khảo khi chuyển; nhánh `main` vẫn là bản chơi được.

## Giữ lại từ mod cũ (người dùng chọn)
- 4 phe, đơn vị, model, âm thanh
- Schematic công trình của người dùng -> thành công trình hoàn chỉnh kiểu RoN (không còn lõi công trình)
- Lobby, Sandbox, bản đồ tuỳ chỉnh
- Cân bằng riêng: vàng + gỗ, không Ages, giá x0,65

## Các giai đoạn
1. RoN gốc chạy được trên nhánh mới (xong).
2. Đổi nhận diện: mod id `aoe2`, tên "RoN - ROCE", package, GPL ghi công.
3. Công trình: chuyển schematic của người dùng sang lớp `Building` / `BuildingPlacement` của RoN.
4. Đơn vị và phe: đưa từng phe (Villager, Illager, Horde, Nether) vào khung `Unit` / goal của RoN, thay logic cũ.
5. Kinh tế: bỏ Ages, chỉ vàng + gỗ, giá x0,65.
6. Lobby, Sandbox, bản đồ tuỳ chỉnh, AI.
7. Test: GameTest cho lệnh, giao tranh, công trình trên khung mới; gộp vào main khi đạt.
