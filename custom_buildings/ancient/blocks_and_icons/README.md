# Khối đại diện và icon cho phe thứ 5 "The Forgotten | Ancient" (CHƯA tích hợp)

Chỉ LƯU bộ tài sản do chủ dự án cung cấp, chưa áp dụng vào mã. Chưa có phe thứ 5 trong code, nên chưa đăng ký khối hay icon nào. Nằm ngoài `src/`, không vào jar.

## Nội dung
- `icons_flat/{16,32,64,128}/`: icon mặt trước phẳng của 9 công trình (bản V2, dùng cho nút xây dựng). `16` là pixel gốc, các cỡ lớn chỉ phóng theo điểm ảnh.
- `icons_3d/{32,64,128}/`: icon khối 3D nền trong (bản V1), để dùng nếu muốn kiểu khối nổi.
- `src/main/resources/...`: 9 khối trang trí `*_core`, mỗi khối có blockstate, model block và item, 3 texture 16×16 (front/side/top) và bảng rơi đồ. Chép gộp vào `src/` của repo khi tích hợp.
- `ancient_blocks.patch`: đăng ký 9 khối trong `BlockRegistrar` (cùng độ cứng với `deepslate_bricks`, tab Building Blocks) và tên Anh/Việt trong `en_us.json`, `vi_vn.json`. Đã chạy `git apply --check` trên nhánh `ron-core` ngày lưu: áp dụng được, nhưng CHƯA áp dụng.
- `IDs.txt`: lệnh `/give`, đường dẫn texture HUD, tên Java của từng khối. `MenuBindings.txt`: dòng gán `this.icon` cho 9 công trình.
- `Vanilla_Icons_1.20.1.zip`: gói tài nguyên xem thử không cần Forge (item giấy giả khối, CustomModelData 74201 đến 74209).
- `previews/`: ảnh xem trước bộ khối và menu.
- Không lưu `pasture_menu.patch`: sửa file `AncientPasture.java` chưa tồn tại trong repo.

## Chín khối
Ancient Heart, Ancient Dwelling, Ancient Vault, Ancient Pasture, Silent Barracks, Ancient Factory, Ancient Monastery, Ancient Watchtower, Ancient Fort. Id khối là `<tên>_core` (ví dụ `ancient_heart_core`).

## Ghi chú
- Đã kiểm: mọi file PNG là PNG thật (bài học từ lỗi `scroll_of_recall`), texture khối 16×16, icon đúng bốn cỡ.
- Khối là "đại diện trang trí", không thi công hay sinh tài nguyên. Không chèn vào ô lõi của schematic.
- Chưa biên dịch hay chạy Forge với bộ này. Khi tích hợp cần thử F3+T, đặt và đập từng khối, hai ngôn ngữ.
- Áp dụng patch sẽ thêm 9 khối vào registry và tab sáng tạo của mọi người chơi ngay cả khi phe Ancient chưa có; cần chủ dự án đồng ý. `portraitBlock` phải lấy sau khi registry sẵn sàng (không gọi `RegistryObject.get()` sớm).
- Khối đại diện của phe đã chốt là `oxidized_cut_copper` (xem `../README.md`); các khối `*_core` này là khối giả riêng để làm icon và chân dung.
