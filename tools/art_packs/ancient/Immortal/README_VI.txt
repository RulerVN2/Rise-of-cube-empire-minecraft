ANCIENT / IMMORTAL — tài sản độc lập
Mở Immortal.bbmodel trong Blockbench dạng Free Model. Chọn Animate, chạy từng clip riêng. Ở Edit cung được thu vào găng. Không xóa các nhóm vũ khí. Khi xuất qua plugin khác cần giữ scale của nhóm con.
Giáo + khiên: guard / march / thrust. Đâm ở tick 8.
Cung: bow_ready / bow_walk / shoot. Nhả ở tick 15. Mũi tên trong model ẩn khi nhả; tạo projectile riêng trong game.
Đổi: to_bow và to_spear (16 tick). Không chồng clip, chuyển ngay về tư thế tương ứng khi hết clip.
ImmortalController.java là mẫu logic độc lập, chưa gắn Forge. Gọi toggle() khi bấm đổi, attack() khi có mục tiêu hợp lệ. Gọi tick() mỗi tick máy chủ; xử lý THRUST bằng kiểm tra lại tầm và sát thương, SHOOT bằng sinh tên, CHANGED bằng đồng bộ chế độ. Dùng animation(moving) để lấy khóa clip, chỉ phát lại khi đổi khóa. Khóa di chuyển khi busy(). Phần đăng ký đơn vị, nút HUD, đồng bộ và chiến đấu thực hiện trong mod.
Giáo: chuyển từ 60 khối của spear.bbmodel trong minecraft-spear.zip. Cung: dựng lại theo lưới pixel Bow.png và độ dày của Bow.fbx, dây tách riêng để kéo. Giáp dùng nền Ancient Dark Footman.
