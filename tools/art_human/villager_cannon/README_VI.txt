RISE OF CUBIC EMPIRE  /  VILLAGER
Cannon dựng lại từ ảnh đơn vị 07. Mở .bbmodel ở Blockbench Free Model. PNG đã nhúng, có bản rời. Trục +Y lên, -Z trước. 16 đơn vị model = 1 block trước scale.
villager_cannon: idle, move, attack thường và greatbolt (1,2 s). Khi chạy, điều chỉnh tốc độ bánh theo quãng đường, 1 vòng ~44 đơn vị model. Giữ điểm gốc mặt đất.
Greatbolt / Đại Tiễn: Bắn một mũi tên gỗ lớn bọc sắt về phía mục tiêu.
Dùng renderer riêng greatbolt.bbmodel thay mũi tên mặc định. Đầu nhọn -Z, tâm cục bộ tại 0, xoay theo vận tốc. Tâm miệng nòng (0,14,-22.35) tương đối root. Khi xuất hiện ở miệng nòng, phần đuôi vẫn nằm trong nòng.
Tick 0,4,8,12: steam tại (0,17.5,12) bay lên. Tick 8 (0,40 s): sinh đạn và flash tại nòng, sau đó nòng giật. Tick 10: steam ở nòng. Trail theo sau đuôi (+Z 11), impact khi trúng, không hẹn giờ va chạm theo GIF.
4 dải PNG RGBA: mỗi dải 32×256, đọc từ trên xuống, 8 frame 32×32, 1 tick/frame. Trail lặp; còn lại phát một lần. Flash, trail hướng sang phải trên ảnh; quay theo hướng bay. Icon 32 và 128 dùng nguyên viền, lọc nearest.
GIF là minh họa ghép sprite. Cần nối animation, FX và xử lý skill trong mod, không phải bản mod cài trực tiếp.