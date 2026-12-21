# Ý tưởng tương lai: Phe thứ 5 "The Forgotten | Ancient"

**Trạng thái (ghi lại lúc này): CHỈ LÀ Ý TƯỞNG LƯU GIỮ, chưa làm.** Chưa có phe này trong code của `ron-core` (hiện có Villager, Illager, The Horde, Nether). Chưa có đơn vị, tên chính thức hay luật chơi. Chỉ đã có bản vẽ công trình và bộ tài sản hiển thị.

## Đã có (đều chỉ lưu trữ, không vào jar)
- **9 công trình** (Sponge schematic, Minecraft 1.20.1), do chủ dự án cung cấp: Ancient Heart, Ancient Dwelling, Ancient Vault, Ancient Pasture, Silent Barracks, Ancient Factory, Ancient Monastery, Ancient Watchtower, Ancient Fort. Ở `custom_buildings/ancient/` (README có kích thước và công dụng; Silent Barracks nằm ở `custom_buildings/`).
- **Khối đại diện của phe (đã chốt): `oxidized_cut_copper`** (đồng oxy hóa). Chưa phe nào dùng. Khối phụ gợi ý: `ochre_froglight`, `verdant_froglight`. Tránh deepslate, `dark_prismarine`, sculk vì The Horde đã dùng (xem `docs/FACTION_BLOCKS.md`).
- **Bộ icon và khối giả** ở `custom_buildings/ancient/blocks_and_icons/`: 9 khối trang trí `*_core` (model, texture, bảng rơi đồ), icon phẳng (nút xây) và icon 3D, bản vá đăng ký `ancient_blocks.patch`. Quy ước: icon giả và khối chân dung giả chỉ để hiển thị; KHÔNG dùng khối khởi đầu giả (khối khởi đầu luôn là khối thật khớp lớp đáy mẫu khối).
- **Pasture:** ý tưởng riêng, xem `docs/IDEA_PASTURE.md` (thú đứng yên, chỉ chủ giết được; đã thử khả thi bằng GameTest, mã thử `roce/PastureAnimals` vẫn trong mã nhưng không có tác dụng).
- **Hải quân:** ý tưởng riêng, xem `docs/IDEA_NAVAL.md`. Chưa quyết phe nào có hải quân.

## Quyết định còn mở
- Áp dụng `ancient_blocks.patch` khi nào (nó thêm 9 khối vào registry và tab sáng tạo của mọi người chơi, kể cả khi phe chưa tồn tại).
- Đơn vị, tên công trình theo phe (thêm vào `docs/BUILDING_NAMES.md`), tài nguyên, công trình nào khóa công trình nào.
- Khối khởi đầu thật cho từng công trình: lớp đáy gần như đều là `polished_deepslate` (Watchtower là `deepslate_tiles`), trùng The Horde; muốn khác phải sửa mẫu khối, chỉ khi chủ dự án yêu cầu rõ.
- Ảnh nền màn hình chính, icon đầu mob cho quân, đăng ký phe trong `Factions.java`, các việc khác trong mục "Khi thêm phe mới" của `docs/FACTION_BLOCKS.md`.
- Phe có hải quân và Pasture hay không.

## Lưu ý
- Không lẫn với các file `docs/CIV_*.md` và `docs/NAVAL_*.md`: đó là tài liệu của mod cũ (`legacy/`).
- Mọi thứ ở đây chưa chơi thử trong game.
