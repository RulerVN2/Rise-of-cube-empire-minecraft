STEAM VANGUARD  /  VILLAGER  /  RISE OF CUBIC EMPIRE

Mở Blockbench/Steam_Vanguard.bbmodel (Free Model, texture xanh dương nhúng sẵn).
Chuyển sang Animate > idle để xem tư thế sẵn sàng. Trong Edit, giáo thẳng đứng là tư thế gốc.
Mặt hướng -Z. Chân ở Y=0. 16 đơn vị model = 1 block, đỉnh mũ cao khoảng 2,2 block.
Đầu và mũi giữ kích thước, vị trí của minecraft-villager. Thân giáp, tay tách rời.
Giáo dùng hình học từ minecraft-spear, khiên theo tỉ lệ và vân gỗ của minecraft-shield.

Tài nguyên cho mod
• roce:geo/steam_vanguard.geo.json — geometry.steam_vanguard
• roce:animations/steam_vanguard.animation.json
• roce:textures/entity/steam_vanguard/blue.png — thay blue bằng red, green, cyan, orange,
  yellow, gray, pink, brown theo màu người chơi.
• reignofnether:textures/mobheads/roce_steam_vanguard.png — icon HUD 64×64 nền trong.
Chép assets vào src/main/resources, tham chiếu các đường dẫn trên trong model/renderer và HUD.
Nếu dùng mod ID khác hãy đổi thư mục namespace và đường dẫn trong mã tương ứng.
Không vẽ thêm item cầm tay, giáp hay đầu Villager mặc định vì model đã có đủ.

Hoạt ảnh (GeckoLib, thời gian tính từ đầu clip, ở tốc độ 1×)
animation.steam_vanguard.idle     2,40 s   lặp    Thở, liếc nhẹ, xả hơi sau vai.
animation.steam_vanguard.move     0,80 s   lặp    Bước, giữ khiên trước ngực và giáo chếch lên.
animation.steam_vanguard.attack   1,20 s   1 lần  Nén hơi, xoay lưỡi, đẩy pít-tông, thu giáo.
animation.steam_vanguard.guard    1,40 s   1 lần  Đưa khiên ra giữa, giật lùi, mở van xả.

Dùng một controller chọn clip: attack hoặc guard ưu tiên hơn move/idle.
Cho idle chạy ngay khi tạo entity để ẩn các khối FX ở tư thế gốc. Chuyển clip ngắn.
Hiệu ứng là geometry động: jet_* ở giáo, bleed_* ở khiên, back_steam_* ở lưng,
cinder_* và impact ở mũi. Tia lóe là mốc thị giác cố định, kể cả khi đánh trượt.
Mốc gợi ý kiểm tra đòn đánh phía server: tick 11 (0,55 s) khi giáo gần vươn hết cỡ.
Đầu giáo cách tâm khoảng 2,6 block ở thời điểm đó. Không lấy khoảng cách này làm hitbox.
Kim đồng hồ ở bone needle. Cụm cơ khí: pressure_shield, steam_lance, ram.

Preview/Steam_Vanguard.png: mặt trước, lưng, góc RTS. MP4: các clip dựng từ file Blockbench.
Đã kiểm tra dữ liệu model, UV, liên kết bone, keyframe và render ngoài game.
Đây là bộ tài nguyên đồ họa, chưa gồm Java đăng ký đơn vị, AI, sát thương hoặc cơ chế đỡ đòn.
Chưa chạy thử trong client Minecraft của mod.
