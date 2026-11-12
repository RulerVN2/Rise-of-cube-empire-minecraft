# Civ: Lionforge (Liên Minh Sư Tử Rèn) — loài người Stormhold + người lùn thợ rèn

> **TRẠNG THÁI: THIẾT KẾ ĐANG CHỐT (bản gộp 23:05, 11/11/2026). Chưa làm code.**
> Cảm hứng: phim Warcraft 2016, nhưng **đặt lại tên theo thế giới mod** (không dùng tên/đơn vị gốc). Khuôn mẫu: như Pirates (CIV_PIRATES.md): công trình riêng, cơ chế gameplay riêng, hệ công nghệ riêng, nhưng lõi RTS giữ nguyên (dân làng, Town Center, Age, 4 tài nguyên, pop cap, thắng bằng diệt đối thủ).
> Nguyên tắc: **đa dạng** (đủ bộ binh, cung thủ, kỵ binh, công thành), **đủ 4 đời**, điểm yếu chỉ lệch nhẹ. Bản beta đầu: không hải quân, không đơn vị bay (Sky Gryphon để sau).
> Trạng thái từng mục: [CHỐT] người thiết kế đã đồng ý; [ĐỀ XUẤT] Claude đề xuất, chờ duyệt; số liệu đều chưa cân bằng trong game.

## 1. Tóm tắt
Civ bộ binh giáp nặng và kỵ binh, mạnh nhờ rèn. Cơ chế riêng: **Great Forge + Rune Slots**. Yếu ở cung thủ (dừng ở Crossbowman) và kỵ binh nhẹ / kỵ binh cuối game (không Hussar, không Paladin).

## 2. Công trình
| Công trình | Lionforge | Ghi chú |
|---|---|---|
| Town Center | **giữ nguyên** [CHỐT] | |
| Blacksmith | **Great Forge** [CHỐT] | Rune Slots; mọi tech rèn rẻ hơn 15%, nhanh hơn 15% |
| Mining Camp | **Deepmine Hall** [ĐỀ XUẤT] | đào vàng/đá nhanh hơn 15% |
| Barracks / Stable | **Lionhold Barracks / Lionhold Stable** (đổi tên, chạy như chuẩn) | |
| Archery Range, Siege Workshop, Castle, Monastery, University | giữ chuẩn | xem từng mục |

## 3. Đơn vị theo công trình (4 đời)
Máu theo thang mod (Militia 22, Man-at-Arms 26, Long Swordsman 30, Champion 40, Archer 16, Hand Cannoneer 20 / sát thương 9). Mỗi dòng tăng đều ~+15%/nấc. Giá: F thực phẩm, W gỗ, G vàng.

**Lionhold Barracks**
| Dòng | Đời | Tên | Máu | Ghi chú | Giá |
|---|---|---|---|---|---|
| Kiếm (thay Militia→Champion) | Dark | Lion Recruit | 22 | như Militia | 50F 20G |
| | Feudal | Lion Guard | 27 | +1 giáp thường | 55F 20G |
| | Castle | Lion Warden | 32 | +1 giáp thường | 55F 25G |
| | Imperial | Lion Marshal | 38 | thêm sát thương lên công trình nhẹ | 60F 30G |
| Giáo (chuẩn) | Feudal / Castle | Spearman → Pikeman | chuẩn | **thiếu Halberdier** | chuẩn |
| **Delver (trash)** | Dark | Delver | 14 | lùn cầm cuốc, đào mỏ ~70% dân làng, đánh được; **tối đa 25 cùng lúc** (`maxAlive`); đứng cạnh Ironclad +1 sát thương | 30F 10W |
| | Castle | Seasoned Delver | 18 | | nâng ở Great Forge |
| | Imperial | Delver Sapper | 22 | đánh công trình khá | nâng ở Great Forge |
| **Ironclad** (lùn giáp nặng) | Castle | Ironclad | 38 | chậm (0,24), giáp rất cao | 70F 40G |
| | Imperial | Elite Ironclad | 44 | +1 giáp, +1 tấn công | nâng ở Great Forge |

**Archery Range** — [CHỐT hướng, số liệu chờ duyệt]
- Archer (Feudal) → Crossbowman (Castle), chuẩn. **Thiếu Arbalester, Cavalry Archer, Hand Cannoneer.**
- **Hammerthrower → Elite Hammerthrower** (lùn ném búa, thay Skirmisher → Elite Skirmisher; chống cung thủ, giữ bonus vs cung thủ): Hammerthrower 20 máu, khoảng bắn 34, dmg 2,4, vận tốc đạn 1,5 (tầm ngắn hơn Skirmisher); Elite 25 máu, 28, dmg 3,0, vận tốc 1,6. Giá 25F 35W; Elite nâng ở Great Forge.

**Lionhold Stable**
- Scout Cavalry (Feudal) → Light Cavalry (Castle), chuẩn. **Thiếu Hussar.**
- **Lion Knight** (Castle, thay Knight): 36 máu, như Knight, 60F 75G.
- **Lionheart Knight** (Imperial, thay Cavalier): 42 máu (Cavalier 40), tấn công +1, **giảm 15% bonus damage nhận vào** (bảng `BonusArmor`; Cataphract 75%) [CHỐT]. 65F 80G. **Không có Paladin.** Không có Camel / Elephant / Steppe Lancer.

**Castle** (công trình chuẩn): huấn luyện **Deep Gunner** (UU) và **Thunder Crash Mortar** (thay Trebuchet).
- **Deep Gunner** (lùn bắn súng, UU chính) [CHỐT]: Castle, 20 máu, dmg 6, interval 80, spread 2 (~58% DPS Hand Cannoneer), 45F 55G. **Elite Deep Gunner** (Imperial, nâng ở Great Forge): 22 máu, dmg 8, interval 75, spread 1 (~85% DPS Hand Cannoneer). **Không có súng ở Feudal** (đã bỏ Gun Apprentice vì DPS ~1,7× Archer).

**Siege Workshop** (giữ công trình; dòng công thành lùn thay hết, không còn đơn vị chuẩn) [CHỐT hướng dòng hơi nước, 08:30 12/11; số liệu ĐỀ XUẤT]:
- **Dòng hơi nước** thay hẳn dòng Mangonel (người lùn chế tạo xe tăng hơi nước, lấy cảm hứng phim): **Steam Engine → Steam Artillery → Steam Tank**. Theo REPLACES, ghi đè đúng 3 ô Mangonel / Onager / Siege Onager ("replaces ...").
  - **Steam Engine** (Castle, thay Mangonel): xe hơi nước bắn đạn nổ vòng cung; 34 máu (Mangonel 28), chậm (0,17), khoảng bắn 110 (Mangonel 120), sát thương 12 (14), vận tốc đạn 1,3 (1,5, **tầm ngắn hơn**). Giá như Mangonel (160W 135G).
  - **Steam Artillery** (nâng cấp ở Siege Workshop, Imperial, thay Onager): 40 máu (34), khoảng bắn 110, sát thương 17 (19), vận tốc 1,4. Giá nâng như Onager.
  - **Steam Tank** (nâng cấp cuối, thay Siege Onager): 48 máu (40), khoảng bắn 105, sát thương 23 (26), vận tốc 1,5. Giá nâng như Siege Onager. **Giáp tên cao hơn và tự vệ tốt hơn** (lớp vỏ thép rèn).
  - Ý đồ cân bằng: **trâu hơn, bắn nhanh hơn một chút, nhưng sát thương và tầm kém Mangonel line** (đánh đổi), hợp Great Forge: nhận nâng cấp giáp / sát thương từ Phù Văn (Rune of Stone, Rune of Iron).
  - Cần tính khi làm: bonus sát thương lên bộ binh đông (như Mangonel) giữ nguyên hệ số.
- **Forge Ram → Heavy Forge Ram** thay Battering Ram → Capped Ram (ram bọc thép, giáp ném/tên cao hơn ~25%, chậm hơn). **Deep Mortar đã bỏ** (thay bằng dòng hơi nước).
- **Bombard Mortar** (lùn pháo cối, Imperial, thay Bombard Cannon, "replaces Bombard Cannon") [CHỐT hướng; số liệu ĐỀ XUẤT]: pháo bắn vòng cung, **tầm xa hơn Bombard** (thêm ~10%) nhưng **nhẹ máu hơn** (38 máu, Bombard 45), nạp đạn chậm (interval 140, Bombard 130), sát thương vừa (như Bombard) và nổ lan; **không bắn được mục tiêu sát gần** (điểm chết tối thiểu) nên cần quân bảo vệ. Giá như Bombard Cannon.
- **Thunder Crash Mortar** (thần công lùn, thay Trebuchet, "replaces Trebuchet") [CHỐT hướng; chỉ số **na ná Trebuchet**]: bắn tảng đá lớn, **sát thương lớn lên công trình**; cần dựng / thu lại như Trebuchet, tầm xa, yếu khi bị cận chiến. Giá, máu, tầm, sát thương, thời gian dựng lấy theo Trebuchet; chỉ đổi tên, mô hình (xe gỗ bánh tròn, nòng cối lớn, dây thừng, như ảnh) và hiệu ứng nổ / tảng đá. Train ở Castle như Trebuchet.
- **Không còn dòng chuẩn nào:** bỏ Scorpion / Heavy Scorpion [CHỐT].

**Monastery** (giữ): Monk chuẩn + Relic; nâng cấp: Fervor, Sanctity, Redemption, Illumination, Atonement; **thiếu Block Printing, Theocracy, Heresy**. Phù Văn Rune of Mending (Castle): Monk hồi máu +20%, thêm 10% cho đơn vị giáp nặng.

**University** (giữ): Masonry / Architecture rẻ hơn 15%; **Chemistry giữ giá chuẩn** (tránh trùng Bohemians) [CHỐT]; **thiếu Heated Shot**; giữ Ballistics, Siege Engineers, Treadmill Crane, Murder Holes, Arrowslits, Guard Tower, Keep. Công nghệ riêng ở University (Imperial): Deep Siege Doctrine (Forge Ram / dòng hơi nước +10% sát thương lên công trình) [ĐỀ XUẤT].

**Great Forge:** đủ dòng nâng cấp tấn công / giáp bộ binh, kỵ binh, giáp tên như Blacksmith; **thiếu Bracer và Leather Archer Armor**; giữ Blast Furnace.

## 4. Cơ chế riêng: Rune Slots (Ô Phù Văn) [CHỐT]
- Great Forge có ô Phù Văn giới hạn: **2 ô Feudal, 3 ô Castle, 4 ô Imperial** (Dark chưa có). Mỗi ô gắn 1 Phù Văn; muốn đổi phải đục bỏ rồi gắn lại (~50% giá cũ, có hồi chiêu).
- Phù Văn đề xuất: **Feudal:** Edge (+1 tấn công bộ binh), Plate (+1 giáp bộ binh), Haste (+3% tốc độ). **Castle:** Range (+0,5 tầm Deep Gunner), Stone (+2 giáp ném bom/đá), Mine (Deepmine +10%), Mending (Monk). **Imperial:** Ward (Lionheart giảm thêm 5% bonus nhận vào, tổng 20%), Fury (+10% sát thương Delver), Iron (+2 giáp Ironclad), Spark (Deep Gunner nạp nhanh +10%).
- Công nghệ Blacksmith truyền thống vẫn nghiên cứu ở Great Forge; Phù Văn là lớp thêm.

## 5. Thưởng civ và thưởng đồng đội
1. Great Forge: tech rẻ hơn 15%, nhanh hơn 15%.
2. Deepmine Hall: đào vàng/đá nhanh hơn 15%.
3. Bộ binh Lionforge (dòng Lion, Ironclad, Delver) +1 giáp thường từ Castle Age.
4. Rune Slots mở dần theo đời (mục 4).
- **Thưởng đồng đội:** Mining Camp của đồng đội đào vàng/đá nhanh hơn **5%** [CHỐT 5%].
- Cần người thiết kế kiểm tra thưởng 2 và thưởng đồng đội có trùng civ khác trong mod không.

## 6. Công nghệ riêng (UT) [ĐỀ XUẤT]
1. **Castle — Master Runesmith:** gắn Phù Văn nhanh hơn 50%; lần đục bỏ / gắn lại đầu tiên mỗi đời miễn phí. 300F 200G.
2. **Imperial — Lion Doctrine:** bộ binh và kỵ binh **+1 giáp tên** (giáp thường đã có từ thưởng civ). 700F 450G.

## 7. Điểm yếu (tóm tắt)
Cung thủ dừng ở Crossbowman; không Scorpion / Heavy Scorpion; không Hussar / Paladin / Halberdier / Arbalester; Heated Shot, Bracer, Block Printing, Theocracy, Heresy thiếu; Ironclad chậm; quân đắt hơn chút.

## 8. Còn phải quyết định / việc code sau
- Duyệt tên civ "Lionforge" và tên đơn vị mới; duyệt số liệu từng đơn vị.
- Danh sách Phù Văn cuối cùng, giá gắn / đục bỏ.
- Code (khi làm): REPLACES trong `aoe2_civs.py` (dòng kiếm → Lion, Skirmisher → Hammerthrower, Knight / Cavalier → Lion Knight / Lionheart, Ram → Forge Ram, Mangonel / Onager / Siege Onager → Steam Engine / Steam Artillery / Steam Tank, Bombard Cannon → Bombard Mortar, Trebuchet → Thunder Crash Mortar); `BonusArmor` cho Lionheart; `maxAlive` Delver = 25; hệ Rune Slots (UI + dữ liệu Great Forge); hiệp đồng Delver–Ironclad.
- Sau beta: Sky Gryphon (đơn vị bay), hải quân.
