PIGLIN TARKAN | Rise of Cubic Empire • Nether
Mở Piglin_Tarkan.bbmodel trong Blockbench (Free Model). Kết cấu đã nhúng. Mục Animate: gallop (0,55 giây, lặp), torch_strike (0,70 giây). Model gốc hướng -Z, trục Y lên, 16 đơn vị = 1 block.
Bản ráp sẵn đã có đủ hai vật phẩm, không gắn thêm lần nữa. Bốn file rời dùng khi muốn ghép riêng:
Ember_Hoglin.bbmodel: Hoglin gốc thu đồng đều 0,82, yên và dây cương. Đừng scale thêm 0,82 lần nữa.
Tarkan_Rider.bbmodel: Piglin tư thế cưỡi, gốc tại yên. Đặt ở (0,21,2) trên Hoglin.
Nether_Torch.bbmodel: tay phải, gốc tại cán. Đặt ở (-6,27,-6.55).
Nether_Shield.bbmodel: tay trái, đặt ở (7,27,-6.5). Các tọa độ trên đều tính theo gốc Hoglin trong Blockbench.
tarkan.png: atlas chung 256×128 cho toàn bộ model. piglin_tarkan_skin.png (64×64) và ember_hoglin.png (128×64) chỉ là lớp da nền theo UV của model nguồn, không bao gồm phụ kiện 3D. Vệt lửa và mắt là pixel màu sáng, không tự chiếu sáng thế giới.
Dữ liệu nguồn: MinecraftHoglin/Hoglin.fbx, hoglin.png và MinecraftPiglin/Piglin.fbx, piglin.png do bạn cung cấp. Khiên dựng lại theo tỷ lệ tấm khiên FBX và màu mẫu shiled.png. Đuốc là hình khối mới dựa trên bảng màu Diffuse.png. Preview là bản render model.
Đây là bộ asset Blockbench; cần chuyển qua pipeline renderer của bản mod và gắn animation khi tích hợp. Không thay Hoglin hoặc Piglin dùng chung trong mod.
