ANCIENT / PLAGUE DOCTOR • Blockbench 5 Free Model
Ancient_Plague_Doctor.bbmodel: 5 clip nguồn + animation.ancient.plague_doctor.cast_poison (1,6 s) và animation.ancient.plague_doctor.throw_heal (1,4 s).
Doctor_Demo.bbmodel: chạy riêng từng clip trong Animate để xem mô phỏng khói độc và bình máu bay. Hiệu ứng minh họa theo tọa độ cục bộ, không tự bám mục tiêu.
Healing_Flask.bbmodel: bình máu độc lập. Model hướng −Z, 16 đơn vị = 1 block trước khi scale. Vị trí nhả bình tick 12: (−5.63, 35.12, −13.46). Điểm phát độc tick 11: (14.74, 30.01, −12.54). Xoay và scale theo entity.
DoctorCast.java: mẫu logic Java độc lập. Cài đặt World cho mod, gọi begin(target,false) để gây độc cho địch hoặc begin(target,true) để ném máu cho đồng đội bị thương. Tick phía máy chủ 20 lần/giây. Khi bình va chạm gọi impact(hit) một lần rồi hủy đạn. Đăng ký renderer, AI, mục tiêu, tầm sử dụng, mức hồi máu, thời gian độc và đồng bộ do mod xử lý. Không có trong gói: bản Forge đã biên dịch.
Giữ CREDITS.txt khi phân phối model đã chỉnh.
