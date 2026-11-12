# Dromon, Lou Chuan, Dragon Ship (nguồn: người dùng cung cấp, lưu 2026-11-11)
> Triển khai v427 (bản giản lược, CHƯA cân bằng): Dromon (Byzantines, Goths), Lou Chuan (Chinese), Dragon Ship (Chinese). Chỉ số: `tools/aoe2_sets.py` (SHIPS), giá: `TrainRecipe.DOCK`, Dragon Ship: nâng cấp từ Fire Ship (`Techs`, 340F 260G, cần Heavy Warships).

```
1. Dromon (Tàu Bắn Đá)

-   Phân loại: Tàu công thành tầm xa (Siege Warship) xuất hiện từ Đời IV (Imperial Age).

-   Cơ chế hoạt động: Dromon hoạt động giống hệt như một chiếc Mangonel/Onager trên mặt nước. Thay vì bắn từng viên đạn đại bác đơn mục tiêu như Cannon Galleon, Dromon cẩu những tảng đá lớn gây sát thương nổ lan diện rộng (Area of Effect - AoE). Khả năng này giúp Dromon không chỉ phá hủy tốt công trình ven biển mà còn cực kỳ nguy hiểm khi đối đầu với các đội hình tàu địch đứng xếp chồng khít lên nhau (như Galley hay Longship).

-   Nền văn minh sở hữu: Được trao cho các quốc gia lịch sử không có thuốc súng (hoặc để cân bằng game) thay thế cho Cannon Galleon, bao gồm: Byzantines, Romans, Goths, Huns, Armenians và Georgians.

Tương tác sức mạnh nổi bật:

-   - Byzantines: Dromon tấn công nhanh hơn 25%. Công nghệ đặc biệt Greek Fire tăng thêm +0.2 ô bán kính nổ lan.

-   - Armenians: Dromon bắn ra 2 tia đạn đá cùng lúc; công nghệ Cilician Fleet giúp tăng +1 tầm bắn.

-   - Romans: Dromon được cộng thêm +1 giáp cận chiến và +1 giáp tên.

2. Lou Chuan (Lâu Thuyền)

-   Phân loại: Chiến hạm công thành hạng nặng đa năng.

-   Cơ chế hoạt động: Đây là con tàu khổng lồ tích hợp 2 chức năng tấn công cùng lúc. Lâu Thuyền vừa tự động bắn tên vào các đơn vị lính hoặc tàu địch xung quanh, vừa sử dụng vũ khí công thành tầm xa (tương tự đòn ném của Trebuchet) để nã vào công trình ven bờ. Đơn vị này được dùng để thay thế hoàn toàn cho Cannon Galleon.

-   Nền văn minh sở hữu: Các nền văn minh Đông Á, tiêu biểu là Chinese (Trung Quốc) và các quốc gia mới trong các bản cập nhật mở rộng về khu vực này (như Jurchens).

-   Tương tác sức mạnh nổi bật (Chinese): Khi nâng cấp công nghệ đặc biệt Rocketry, Lâu Thuyền được tăng 25% sát thương. Đặc biệt hơn, đòn bắn tên chống lính của tàu sẽ được chuyển thành bắn hỏa tiễn (Rockets), gây sát thương nổ lan (AoE) cực kỳ uy lực.

3. Dragon Ship (Thuyền Rồng)

-   Phân loại: Tàu phun lửa đặc biệt cận chiến.

-   Cơ chế hoạt động: Thuyền Rồng hoạt động theo cơ chế phun lửa liên tục ở cự ly gần để thiêu rụi mục tiêu, đóng vai trò khắc chế cứng nhánh tàu bắn xa (Galley-line).

-   Nền văn minh sở hữu: Nằm trong đợt đại làm lại (rework) cây công nghệ của Chinese (để phản ánh sự phát triển thuốc súng đời Tống), Dragon Ship đóng vai trò là cấp nâng cấp độc quyền thay thế cho Fast Fire Ship (trước đây quân Chinese không thể nâng cấp Tàu Lửa lên cấp cuối). Việc sở hữu Dragon Ship giúp hạm đội cận chiến của Chinese trở nên cứng cáp và dồn sát thương mục tiêu đơn lẻ tốt hơn nhiều so với Tàu Lửa thông thường.

```

## Đã làm / chưa làm trong mod
- Dromon: tàu công thành Đời IV, nổ lan rộng (blast 3,4), tầm 20, thay Cannon Galleon; KHÔNG cần Chemistry. Chưa làm: Byzantines +25% tốc độ bắn, Greek Fire +0,2 bán kính nổ; Armenians / Romans / Huns / Georgians chưa có civ.
- Lou Chuan: tàu công thành Đời IV (HP 75, nổ lan, tầm 26, cần Chemistry). Chưa làm: tự bắn tên vào lính/tàu và Rocketry (+25% sát thương, tên thành hỏa tiễn nổ lan); Jurchens chưa có civ.
- Dragon Ship: tàu lửa cận chiến (HP 48, sát thương 3,6, hệ Tàu Lửa) thay Fast Fire Ship cho Chinese.
- Icon của ba tàu là hình vẽ tạm bằng code.
