# Bộ 9 công trình "The Forgotten | Ancient" — concept phe thứ 5

Chỉ LƯU bản vẽ cho concept phe thứ 5 (chưa có trong code, chưa thuộc Villager, Illager, The Horde hay Nether). Game không đọc thư mục này (không nằm trong jar). Chủ dự án tự dựng lại trong game khi cần. Do chủ dự án cung cấp.

Định dạng: Sponge schematic v2, DataVersion 3465 (Minecraft 1.20.1). Kích thước: rộng × cao × dài (đã kiểm từ file). Ảnh xem trước nằm trong `previews/`.

| Công trình (tên file) | Kích thước | Số khối | Ghi chú |
|---|---|---|---|
| `Ancient_Heart_V2.schem` | 13 × 11 × 13 | 394 | Công trình trung tâm (lớn nhất) |
| `Ancient_Dwelling.schem` | 9 × 8 × 7 | 199 | Nhà ở |
| `Ancient_Vault.schem` | 9 × 9 × 8 | 215 | Kho (15 thùng barrel) |
| `Ancient_Pasture.schem` | 9 × 5 × 9 | 100 | Chuồng thú, cổng đóng; xem `docs/IDEA_PASTURE.md` (ý tưởng tương lai) |
| `../Silent_Barracks_V2.schem` | 9 × 11 × 9 | 328 | Trại lính; file nằm ở thư mục cha, giống hệt bản trong gói (đã so sánh) |
| `Ancient_Factory_V3.schem` | 9 × 10 × 9 | 268 | Xưởng (blast furnace, anvil, grindstone) |
| `Ancient_Monastery.schem` | 11 × 12 × 10 | 328 | Tu viện (bookshelf, lectern) |
| `Ancient_Watchtower_5x12x5.schem` | 5 × 12 × 5 | 176 | Tháp canh, thang leo, cổng đóng thủ công |
| `Ancient_Fort.schem` | 11 × 11 × 11 | 398 | Pháo đài |

Chưa kiểm thử AI hay dựng trong game. Gói gốc còn thư mục `Pasture/` (mã thử, NBT, skin cừu): CHƯA lưu vào repo vì không thuộc yêu cầu và là mã nguồn bên ngoài chưa xem xét.

## Khối đại diện cho phe (đề xuất, chưa gắn vào code)

Bảng màu thật của bộ này: deepslate (polished, tiles, bricks, chiseled), dark prismarine, gỗ sồi đen và vân sam, sculk và sculk catalyst, soul lantern, đồng oxy hóa (`oxidized_cut_copper`), froglight ochre và verdant, sea lantern, cyan wall banner.

**Cẩn thận trùng với The Horde:** The Horde đã dùng họ deepslate (icon `deepslate_tiles`, `deepslate_bricks`; khối khởi đầu `deepslate`, `polished_deepslate`...), `dark_prismarine` (Altar of Darkness, Monster Market), sculk catalyst (cơ chế riêng). Vì vậy KHÔNG nên lấy deepslate, dark prismarine hay sculk làm khối đại diện của phe này.

**Khối đại diện (chủ dự án đã chốt): `oxidized_cut_copper`** (đồng oxy hóa xanh lục lam). Không phe nào dùng (không có trong icon, chân dung hay khối khởi đầu của bốn phe), xuất hiện trong 8 trên 9 công trình, và ăn màu với cyan banner của bộ. Khối phụ: `ochre_froglight` và `verdant_froglight` (cũng chưa phe nào dùng).

Gợi ý icon riêng cho từng công trình (mỗi cái chưa dùng ở bất kỳ phe nào, và không trùng nhau trong cùng phe):

| Công trình | Icon đề xuất | Ghi chú |
|---|---|---|
| Ancient Heart | `oxidized_cut_copper` | khối đại diện |
| Ancient Dwelling | `ochre_froglight` | |
| Ancient Vault | `lodestone_side` | không có trong schematic nhưng chưa ai dùng; hợp công trình kho |
| Ancient Pasture | `dark_oak_fence` | cần ảnh icon dựng sẵn (hàng rào không có mặt phẳng đẹp) |
| Silent Barracks | `iron_bars` | cần ảnh icon dựng sẵn |
| Ancient Factory | `grindstone_side` | |
| Ancient Monastery | `verdant_froglight` | |
| Ancient Watchtower | `soul_lantern` | texture trong `textures/item` |
| Ancient Fort | `stripped_spruce_log` | Illager đang dùng `stripped_dark_oak_log`, khác khối |

Khối khởi đầu (lớp đáy) thật của từng schematic gần như đều là `polished_deepslate` (Silent Barracks, Dwelling, Factory, Fort, Heart, Monastery, Pasture, Vault), riêng Watchtower là `deepslate_tiles`. Khối này trùng The Horde (`polished_deepslate` ở Slime Pit và Monster Market), nên nếu muốn khác thì dùng khối đồng oxy hóa hoặc `chiseled_deepslate`/`dark_oak_planks` cho lớp đáy, nhưng việc đó đòi sửa mẫu khối, cần chủ dự án yêu cầu rõ.

Tài liệu đầy đủ khối đã dùng của bốn phe: `docs/FACTION_BLOCKS.md`.
