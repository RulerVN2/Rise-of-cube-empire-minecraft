THE HORDE • CHAINHOOK BRUTE & ABOMINATION
Bộ model và hoạt ảnh cho Rise of Cubic Empire / Minecraft.

MỞ FILE
Blockbench/*.bbmodel (Free Model, 4.10): chọn Animate, chạy idle để xem tư thế chuẩn.
Góc nhìn: mặt trước -Z, đứng ở y=0, 16 đơn vị = 1 block. Bàn tay và vũ khí đã gắn sẵn.
Preview/Horde_Duo.png: model và icon; Angles.png: lưng và góc RTS.
Horde_Motion.mp4: đứng, đi, đánh chính và động tác riêng. Render ngoài game.
Bên trái là Brute, bên phải là Abomination.

CHAINHOOK BRUTE • chainhook_brute
Dựng khung mới theo tỷ lệ và UV của Mutant Zombie trong ZIP được cung cấp.
Mắt xanh, nẹp sắt một bên, hàm song sắt và khoen treo thuộc bone head. Tay phải vung móc.
animation.chainhook_brute.idle       2,40 s  lặp
animation.chainhook_brute.walk       1,00 s  lặp
animation.chainhook_brute.attack     1,20 s  bổ từ trên xuống, mốc va chạm khoảng tick 13
animation.chainhook_brute.hook_cast  1,60 s  phóng móc; vươn xa nhất khoảng tick 18, sau đó thu về
chain là phần dây, meat_hook là móc riêng; chỉ dây co giãn. Tầm hình ảnh tối đa khoảng
4,5 block tính từ tâm model khi scale = 1. Nếu dùng projectile riêng, tránh vẽ trùng móc.

ABOMINATION • abomination
Mẫu khối dựng theo ảnh người dùng gửi. Gồm dao lớn, tay mang móc và tay ghép trên lưng.
animation.abomination.idle          2,40 s  lặp
animation.abomination.walk          1,20 s  lặp
animation.abomination.attack        1,40 s  bổ dao, mốc va chạm khoảng tick 15–16
animation.abomination.double_chop   1,60 s  dao chính khoảng tick 18, tay phụ khoảng tick 24
Không có hoạt ảnh hoặc logic ăn xác. Tay phụ gắn ở graft, dao nhỏ ở hatchet.

TÍCH HỢP
Đặt cây assets vào src/main/resources của dự án. Đổi namespace nếu dự án dùng ID khác.
roce:geo/<id>.geo.json
roce:animations/<id>.animation.json
roce:textures/entity/horde_heavies/purple.png
reignofnether:textures/mobheads/roce_<id>.png (PNG 64×64, nền trong, chưa gắn khung)
Mỗi model nhúng bản tím mặc định. Hai model dùng chung atlas 128×256 để đổi màu đai, vải
và phù hiệu: blue, brown, cyan, gray, green, orange, pink, red, yellow. Trong Blockbench
thay texture đang có, không cần tạo UV mới. Phần áo rách xanh ngọc của Brute giữ nguyên.

Chạy 1 clip toàn thân mỗi lần, ưu tiên đòn đánh rồi mới đến walk/idle. Các mốc tính với
20 tick/giây ở tốc độ 1×, dùng để đồng bộ sự kiện với hoạt ảnh phía client. Tách hitbox
khỏi kích thước bao trùm vũ khí. Gói không có mã Java đăng ký đơn vị, AI, kéo mục tiêu
hay xử lý sát thương. Chưa kiểm tra trong client Minecraft.

