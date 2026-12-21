# Ý tưởng tương lai: Pasture (kiểu Khitans trong AoE2)

**Trạng thái: CHỈ LÀ Ý TƯỞNG LƯU GIỮ, chưa làm.** Không thuộc bản `ron-core` hiện tại và chưa gắn cho phe nào (Villager, Illager, The Horde, Nether). Khitans là phe của Age of Empires II, không phải phe của mod này. Đừng coi đây là việc đang làm dở.

## Ý tưởng (theo chủ dự án)
- Một công trình kiểu farm đặc biệt, **đắt gấp đôi Farm thường**.
- **Hai dân làm việc trên một Pasture** (Farm thường chỉ một).
- Pasture **đẻ thú** cho dân lấy thịt (lương thực).
- Thú **đứng yên trong một vùng, không chạy được**; **chỉ chủ sở hữu giết được** (kẻ khác không gây sát thương được).

## Tham khảo AoE2 (đã tra, chưa kiểm chứng số liệu)
- Trang chính thức của Khitans mô tả Pasture là nguồn thức ăn tái tạo riêng, hai dân làm cùng lúc, thay chỗ Farm cho phe này.
- Chi phí chính xác và cơ chế đẻ thú trong AoE2 chưa xác nhận được; dùng mô tả của chủ dự án làm thông số thiết kế.

## Đã thử khả thi (giả lập bằng GameTest)
- Mã thử: `roce/PastureAnimals` (thú vanilla có `setNoAi(true)` + `setPersistenceRequired()` + thẻ chủ; `LivingHurtEvent` hủy sát thương không đến từ đơn vị của chủ) và `NonUnitServerEvents.moveAnimalsOutOfWater` bỏ qua thú Pasture.
- Test `pastureAnimalStaysAndOnlyOwnerKills`: thú đứng yên; Villager của người khác không làm nó mất máu; Villager của chủ giết được và nhận thịt. Qua 4/4 lượt trên CI (53/53).
- Mã thử không có tác dụng trong game vì chưa có công trình nào sinh thú.

## Việc còn lại nếu làm thật
- Công trình (mẫu khối, icon, tên theo phe, giá gấp đôi Farm), gán hai dân, sinh thú theo chu kỳ có giới hạn số con.
- Dọn thú khi Pasture bị phá; kiểm tra thú tắt AI vẫn bị hất lùi khi bị đánh.
- Chọn loại thú, lượng lương thực mỗi con, phe nào có Pasture và có thay Farm không.
