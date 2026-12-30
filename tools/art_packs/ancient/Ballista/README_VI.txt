ANCIENT / ORGAN BALLISTA
Mở Blockbench > Free Model. Chạy riêng idle, move, attack. Mặt trước -Z.
Organ_Ballista_Demo: attack mô phỏng đường bay của cả loạt, chỉ dùng xem thử.
Organ_Ballista: bản cho renderer. Cả 7 tên thuộc nhóm volley. Tại tick 10/40 của attack, sinh đồng thời 7 projectile độc lập, mỗi projectile dùng Bolt.bbmodel. Không bắn nối tiếp. Dùng các tâm cục bộ trong volley.json, chia 16, xoay theo hướng xe rồi cộng vị trí xe. Các mũi cùng hướng; hiệu chỉnh góc nâng theo tầm mục tiêu. Tên giữa trên giá dài hơn một chút để dễ phân biệt. Mẫu projectile rời dùng chung một chiều dài.
Nạp lại ở tick 32–37. Chu kỳ hoạt ảnh 2 giây. File JSON là dữ liệu tham khảo, không tự đăng ký trong mod. Cần viết phần chiến đấu, va chạm, đồng bộ và đăng ký entity trong mod.