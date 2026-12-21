IRONVALE   /   VILLAGER STEAM TANK
Bản 02 • Phòng không • Minecraft Java • Mô hình và hoạt ảnh cho đơn vị RTS

ĐIỂM MỚI
Chọn attack_air trong Animate để xem ba chùm pháo hoa có vệt khói. Các nhóm sky_0_*, sky_1_*, sky_2_* đi cùng model. Không cần plugin hạt để xem. Clip phát một lần rồi trở về tư thế nghỉ. Ironvale_Air.mp4 minh họa clip mới; Base_Ironvale.mp4 minh họa ba clip cũ.
Để cập nhật bản 01, thay cả geo và animation JSON đồng bộ. Chín PNG giữ nguyên. Nếu chỉ thay file animation, bản geometry cũ sẽ thiếu các nhóm sky_*.
Đây là hiệu ứng hình ảnh cố định theo xe. Nó không tự tìm mục tiêu, không tự đổi hướng theo vị trí vật thể trên không và không có logic sát thương.

MỞ TRONG BLOCKBENCH
Mở Blockbench/Ironvale_Air.bbmodel bằng File > Open Model. Dự án Free có sẵn texture xanh lam 256 × 256 và bốn clip trong Animate. Chọn từng clip riêng rồi nhấn Play. Để đổi màu, chọn texture blue.png và dùng Replace Texture với một PNG khác trong assets/roce/textures/entity/steam_tank/. Các mảng gỗ, đồng và thép giữ nguyên.
Phía trước là −Z, Y hướng lên, tâm ở mặt đất. Rộng khoảng 2,42 block, dài khoảng 2,97 block và cao khoảng 2,53 block ở tỉ lệ 16 đơn vị/block, không tính hiệu ứng. Xe chuyển động tại chỗ để mod tự xử lý vị trí.

CLIP                      GECKOLIB                                THỜI LƯỢNG
idle                      animation.steam_tank.idle               2,40 s • lặp
move                      animation.steam_tank.move               1,60 s • lặp
attack                    animation.steam_tank.attack             1,20 s • một lần
attack_air                animation.steam_tank.attack_air         2,40 s • một lần

Các cụm steam_*, flash, spark_* và cloud_* là khối hiệu ứng có keyframe, không cần ảnh hạt riêng. Khi sửa mô hình, chúng nằm trong thân xe ở tư thế gốc. Chớp sáng xuất hiện khoảng 0,30 giây trong clip attack. Mặt đường di chuyển, quầng sáng mềm và chữ là lớp minh họa trong video. Xem góc RTS và mặt sau ở Base_Ironvale.jpg.

ĐƯA VÀO DỰ ÁN
Nhánh assets/roce/ chứa geometry, animation và 9 màu. Đặt assets trong src/main/resources của dự án Java dùng GeckoLib, thay namespace roce nếu mod đang dùng mã khác. Trỏ renderer tới geo/steam_tank.geo.json và animations/steam_tank.animation.json, chọn textures/entity/steam_tank/<màu>.png theo màu phe. Dùng một clip tại một thời điểm: chọn attack_air cho hoạt ảnh phòng không hoặc attack cho mặt đất, sau đó move khi xe di chuyển và idle khi dừng. Tốc độ chuẩn của move là một vòng bánh mỗi 1,60 giây. Điều chỉnh tốc độ phát theo vận tốc trên bản đồ nếu cần.

Đây là bộ tài nguyên, không phải file JAR. Chưa bao gồm entity, mã renderer, AI, âm thanh hoặc logic chiến đấu. Đã kiểm tra cấu trúc, UV, vòng lặp và thanh truyền từ dữ liệu xuất; preview dựng từ hình học và keyframe của dự án. Chưa mở trực tiếp trong Blockbench hay chạy trên Minecraft.

