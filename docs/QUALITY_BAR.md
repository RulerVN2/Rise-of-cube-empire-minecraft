# Tiêu chuẩn chất lượng trước khi công bố

Mục tiêu: người chơi và cộng đồng thấy đây là một mod có người chịu trách nhiệm, có định hướng riêng, có kiểm tra thật. Gắn nhãn "có nội dung do AI tạo" là cần, nhưng chưa đủ. Chất lượng mới là thứ quyết định.

Tài liệu này dùng chung cho chủ dự án và người test. Cập nhật mỗi khi một mục đổi trạng thái.

## 1. Ai chịu trách nhiệm cái gì
- **Chủ dự án (RulerVN2):** định hướng, thiết kế, cân bằng, quyết định cái gì vào bản phát hành, trả lời báo lỗi.
- **Nova Studio:** công trình, model đơn vị và vũ khí, icon (xem `CREDITS.md`).
- **Code:** viết với sự hỗ trợ của AI (Claude), kiểm bằng test tự động trên CI (JUnit và GameTest) và bằng người chơi thử.
- **Người test:** chơi thật, báo lỗi theo mẫu ở mục 5.

## 2. Điều kiện trước khi đăng lên Modrinth (hoặc nơi công khai khác)
1. Mỗi đơn vị và công trình trong menu của từng phe (Villager, Illager, The Horde, Nether) đã có ít nhất một người chơi thử trong game, và ghi vào mục 3.
2. Không còn lỗi làm hỏng trận: lính kẹt hoặc rơi khỏi công trình, đơn vị không huấn luyện được, game treo hoặc văng.
3. CI: `Build` xanh; `GameTest` chạy và chỉ còn các lỗi đã ghi ở mục 4.
4. Phần mặt tiền không dùng ảnh hay model do AI sinh: icon mod, banner, ảnh trong trang mod. Xác nhận tác giả logo.
5. Có danh sách lỗi đã biết, công khai (mục 4), và nơi nhận báo lỗi (GitHub Issues hoặc kênh khác chủ dự án chọn).
6. Trang mod gắn nhãn "Contains AI-generated content" và ghi rõ phần nào do AI (code, bài mô tả nếu có).
7. Danh sách model của người khác ghi "AI-used" đã được thay hoặc đã có quyết định rõ (mục 6).
8. Hỏi bên kiểm duyệt Modrinth về ngưỡng "chủ yếu do AI" và ảnh gallery. Không tự suy đoán.

### Luật Modrinth về AI (đọc trực tiếp ngày 2026-12-25, https://modrinth.com/legal/rules, mục 4 và 6)
- Mục 6.2: dự án không được đăng công khai nếu nội dung "primarily or entirely" do AI tạo. Không ảnh nào trên trang (icon, gallery, mô tả) được tạo từ AI.
- Mục 6.1: phải bật nhãn "Contains AI-generated content" khi phần lớn code, bất kỳ tài nguyên nào, hoặc phần mô tả trang dựa vào AI.
- Mục 4: bản fork phải khác bản gốc "substantially"; phải ghi nguồn đầy đủ. Còn có nhãn "Contains derivative content" (ghi Reign of Nether) và "Contains advertising".
- Gần như toàn bộ code thêm vào sau Reign of Nether viết bằng AI. Theo lời chủ dự án (2026-12-25): đã hỏi kỹ về mục 6, code viết bằng AI nhưng được kiểm soát kỹ thì không sao. Chưa ghi ai trả lời; nên lưu lại tin nhắn. Vẫn phải bật nhãn AI, và ảnh trên trang vẫn không được là ảnh AI.
- File jar đang mang theo phần quảng cáo "Essential Mod" của Reign of Nether (nút ở màn hình chính, bấm vào sẽ cài thêm mod khác). Chủ dự án quyết định GIỮ và khai báo (2026-12-25): phải bật nhãn "Contains advertising" khi đăng. Phần này gọi `api.essential.gg` khi mở game để lấy nội dung nút; chỉ cài Essential Mod khi người chơi bấm đồng ý; có nút để gỡ hẳn. Mod đối tác nhận phần chia từ tiền mua hàng, chưa rõ ai đang đứng tên.

## 3. Chưa ai xác nhận trong game (cần người chơi xem)
Các thay đổi này đã qua CI nhưng chưa có ai nhìn thấy trong game:
- Logo mới trên màn hình chính và trong danh sách mod; dòng phiên bản `0.1.0-beta.2`.
- Lính vào và ra khỏi công trình: Outpost (Illager), Guard Tower (Villager), Bastion (Nether).
- Model Lava Tank (Nether): bánh quay khi chạy, nòng giật khi bắn, không chìm đất, cỡ hiển thị.
- Model mới của Bonecrack Crawler và Flittermass Swarm (The Horde): chân bước, hàm cắn, đàn dơi, cỡ so với hitbox.
- Icon Mounted Catapult (Illager) trong menu và khung chọn.
- Khung mô tả (tooltip) của 36 công trình: có tràn khung hay không.
- Màu áo giáp theo màu đội.
- Nhịp độ chơi sau khi giảm giá công trình bậc cao và thêm tài nguyên khởi đầu.

## 4. Lỗi đã biết (nói thẳng, không giấu)
- Đơn vị cưỡi (Camel Rider, Knight) có thể trượt nhẹ sau khi tới nơi, nhất là trên bậc thang. Đã thêm phanh để giảm, nhưng chưa tìm ra nguồn đẩy. Bài kiểm tra cưỡi Camel qua bậc thang vẫn chập chờn.
- Fortified Outpost (Illager) có ô vào garrison nằm trong khối cửa sập. Công trình này đã bị bỏ khỏi menu.
- Wither Shrine và War Depot (Nether) dùng chung một khối làm icon (`gilded_blackstone`).
- Một số file ngôn ngữ không phải tiếng Anh chưa được cập nhật.
- File cấu hình cũ giữ giá trị cũ. Đổi phiên bản sẽ tạo file cấu hình mới.

## 5. Mẫu báo lỗi cho người test
Ghi đủ các dòng sau (ảnh và file `latest.log` rất hữu ích):
- Phiên bản mod (`0.1.0-beta.2`), phiên bản Forge, các mod khác đang cài.
- Phe nào, đơn vị hoặc công trình nào (dùng tên trong game).
- Làm gì thì xảy ra, mong đợi gì, thực tế ra sao.
- Có lặp lại được không, lặp lại bằng cách nào.

## 6. Model và tài nguyên của người khác bị đánh dấu "AI-used"
Do tác giả gốc ghi trên Blockbench Workshop (CC BY, đã ghi công): Corpse Wagon (The Horde) và Gilded Tusker (Nether) đã được @Hieu02 dựng lại từ đầu nhưng dựa trên model gốc của @yair (nhãn "AI-used"), nên vẫn là tác phẩm phái sinh của model đó và vẫn phải ghi công @yair. Quyết định cần làm: giữ kèm ghi công, hay nhờ làm một thiết kế hoàn toàn mới không dựa trên model cũ. War Bear (Illager) đã thay bằng model mới của @Hieu02, không dựa trên model của @yair (theo lời chủ dự án; cấu trúc cũng khác hẳn bản cũ). Đã thay bằng bản Nova Studio: Bonecrack Crawler, Flittermass Swarm, Boomhand Gunner và Wizard (Villager). Chainhook Brute (The Horde) đã thay bằng bản của Thắng Ngô (người trong cộng đồng Minecraft Việt Nam): thuê làm theo kiểu như Nova Studio; theo lời bạn ấy nói với chủ dự án thì không dùng AI. Nếu có tin nhắn xác nhận thì nên lưu lại. Lava Tank (Nether) trước đây là bản do AI làm, đã thay bằng bản của @Hieu02 (Nova Studio).

Cần quyết định: thay tiếp bằng bản của studio, hay giữ kèm ghi công rõ. Các mẫu công trình cũ của ba phe được thiết kế cùng GPT và Claude (xem `CREDITS.md`) cũng cần được xem xét.

Cập nhật 2026-12-25 (theo lời chủ dự án): Mounted Catapult (Illager) là model gốc của chủ dự án, chỉnh sửa có AI hỗ trợ. Stitched Hulk (The Horde, trước là Abomination) lấy ý tưởng từ Warcraft III, đã đổi tên. Acid Thrower (The Horde) là model riêng của Long, bạn của chủ dự án. Chainhook Brute mới do bạn của chủ dự án dựng: khung là mới (151 khối), chỉ tham khảo Mutant Zombie; nhưng phần da và áo rách trên texture (nửa trên tấm 128×256) có vẻ theo tấm texture của Mutant Zombie, còn mặt trùng zombie gốc của Minecraft. Các món khác: xem bảng trong `CREDITS.md`. Chủ dự án quyết định giữ nguyên texture (2026-12-25). `CREDITS.md` ghi rõ nguồn và việc chưa biết tên tác giả; khi có tên và link thì thêm vào. Stitched Hulk cũng do Long dựng.

## 7. Nguyên tắc giữ phạm vi
- Ít thứ nhưng chắc tay tốt hơn nhiều thứ nửa vời. Chỉ thêm tính năng khi có người kiểm.
- Mỗi thay đổi đều ghi vào `TESTING.md`. Không giấu bài kiểm tra chập chờn: ghi lại, theo dõi.
- Không viết điều chưa kiểm chứng vào tài liệu hay trang mod.

## 8. Bản nháp tuyên bố AI (AI disclosure) cho trang mod
Dùng làm nền cho trang Modrinth. Chủ dự án tự sửa theo giọng của mình, và phải cập nhật cho đúng thực tế vào ngày đăng (tên model còn "AI-used", ai làm logo, mức độ tham gia của từng người). Không chép lời của mod khác: chỉ ghi những điều đúng với dự án này.

```
AI disclosure

Vision and design: the direction of the mod is mine: the factions, units,
buildings, mechanics and balance decisions.

Art: buildings, unit models, weapon models and icons were made by artists I
commissioned (Nova Studio, @Hieu02, Thắng Ngô). Two models (Corpse Wagon and
Gilded Tusker) are based on CC BY models by @yair on the Blockbench Workshop,
which the author marks as AI-used; an artist rebuilt them by hand on top of
that base. All credits are listed in CREDITS.md.

Code: I'm not a programmer, and my job leaves me no time to learn. What I can
give this project is detailed design and direction. The code is written with
AI assistance (Claude Code) on top of the open-source code of Reign of Nether
(GPL-3.0), and every change goes through automated tests (JUnit and Minecraft
GameTests in CI) and community playtesting.
```

Việc cần kiểm lại trước khi đăng:
- Logo "Rise of Cubic Empire" và mọi ảnh trên trang mod do ai làm (nếu do AI thì không dùng làm icon, banner hay ảnh gallery).
- Danh sách model còn dựa trên model "AI-used" (mục 6) có đổi không; nếu đã thay hết thì sửa đoạn Art.
- Câu "I'm not a programmer..." là lựa chọn của chủ dự án; bỏ được mà phần còn lại vẫn đúng.
- Đã hỏi kiểm duyệt Modrinth về ngưỡng "chủ yếu do AI" và về model phái sinh từ model có nhãn "AI-used" chưa (mục 2.8).
