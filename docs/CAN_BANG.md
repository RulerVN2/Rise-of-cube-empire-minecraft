# Cân bằng 3 phe (v540)

Nguồn số duy nhất: `src/main/java/com/aoe2mod/unit/Balance.java`. Số đặt tay, có mô phỏng thô, **chưa cân bằng qua chơi thật**.

## 1. Kinh tế

- Không còn lương thực. Hai tài nguyên chính: **Vàng** (lính, dân) và **Gỗ** (công trình, lính cao cấp). Đá chỉ còn cho vài công trình cũ.
- **Chỗ ở** như Food của Warcraft 3: dân 1; lính thường 2; lính súng / kỵ xạ / máy bắn 3; kỵ binh nặng / Iron Golem / Rhino Ram 4. Lính thường của Horde chỉ 1.
  Town Center cho 12 chỗ, nhà 8 chỗ, trần dân số theo cài đặt phòng.
- Giá dân theo phe: Peasant (Human) 75 vàng, Slave (Nomad) 60, Zombie Worker (Horde) 50.

| Phe | Phong cách kinh tế |
|---|---|
| Human | Dân đắt nhưng lính bền: ít lính, mỗi lính nhiều chỗ ở. Cần nhiều vàng. |
| Nomad | Rẻ hơn Human, dùng nhiều gỗ hơn một chút, lính nhanh để cướp phá. |
| The Horde | Rất rẻ, lính thường 1 chỗ ở: đánh bằng số đông, nhưng từng con yếu. |

## 2. Mô hình sát thương (theo Warcraft 3)

Sát thương nhận = sát thương gốc × hệ số [loại đòn][loại giáp] × giảm theo điểm giáp.
Giảm theo giáp: `1 − 6%·giáp / (1 + 6%·giáp)` (5 giáp giảm ~23%).

| Đòn \ Giáp | Nhẹ | Vừa | Nặng | Công trình | Không giáp |
|---|---|---|---|---|---|
| Thường (cận chiến) | 100% | 150% | 100% | 70% | 100% |
| Xuyên (cung, nỏ, súng) | 200% | 75% | 100% | 35% | 150% |
| Công thành | 100% | 50% | 100% | 150% | 150% |
| Phép | 125% | 75% | 200% | 35% | 100% |

Hệ quả khắc chế:
- Cung / nỏ / súng mạnh lên lính **Nhẹ** (Raider, Mounted Crossbowman) và lính không giáp.
- Lính cận chiến mạnh lên lính giáp **Vừa** (cung thủ, Axeman, Musketeer).
- Phép (Field Medic, Summoner) mạnh lên giáp **Nặng** (Swordman, Cavalry, Iron Golem, Husk, Zombie Brute).
- Công thành mạnh lên công trình, yếu lên lính giáp Vừa.

## 3. Bảng đơn vị

Thang Minecraft: máu ≈ Warcraft 3 / 16, sát thương ≈ / 6, nhịp đánh tính bằng tick (20 tick = 1 giây).

| Phe | Đơn vị (id) | Vàng | Gỗ | Chỗ | Máu | Đòn | Sát thương / nhịp | Tầm | Giáp |
|---|---|---|---|---|---|---|---|---|---|
| Human | swordman | 135 | 0 | 2 | 30 | Thường | 2,4 / 27 | – | Nặng 2 |
| Human | ashigaru | 205 | 30 | 3 | 32 | Xuyên | 4,0 / 30 | 20 | Vừa 0 |
| Human | hand_cannoneer | 180 | 70 | 3 | 22 | Công thành | 9,0 / 70 | 26 | Vừa 0 |
| Human | knight | 245 | 60 | 4 | 46 | Thường | 4,6 / 28 | – | Nặng 4 |
| Human | field_medic | 135 | 10 | 2 | 22 | Phép | 1,6 / 40 | – | Không giáp 0 |
| Human | iron_golem | 300 | 80 | 4 | 56 | Thường | 5,2 / 40 | – | Nặng 4 |
| Nomad | axeman | 120 | 0 | 2 | 29 | Thường | 2,6 / 26 | – | Vừa 1 |
| Nomad | raider | 125 | 15 | 2 | 24 | Thường | 2,3 / 24 | – | Nhẹ 1 |
| Nomad | crossbowman | 125 | 15 | 2 | 19 | Xuyên | 3,4 / 30 | 22 | Vừa 0 |
| Nomad | mounted_crossbowman | 160 | 40 | 3 | 26 | Xuyên | 2,9 / 30 | 20 | Vừa 0 |
| Nomad | summoner | 140 | 20 | 2 | 22 | Phép | 2,4 / 30 | – | Không giáp 0 |
| Horde | husk | 75 | 0 | 1 | 16 | Thường | 1,5 / 22 | – | Nặng 0 |
| Horde | skeleton_archer | 70 | 10 | 1 | 11 | Xuyên | 2,0 / 28 | 20 | Vừa 0 |
| Horde | zombie_brute | 200 | 40 | 3 | 40 | Thường | 3,6 / 36 | – | Nặng 2 |
| Horde | witch | 85 | 15 | 1 | 18 | Phép | 1,8 / 32 | 14 | Không giáp 0 |
| Horde | slime | 110 | 0 | 2 | 28 | Thường | 1,9 / 26 | – | Vừa 0 |
| Horde | slime_small | 0 | 0 | 0 | 8 | Thường | 0,9 / 22 | – | Nhẹ 0 |
| Horde | spider | 110 | 10 | 2 | 22 | Thường | 2,2 / 22 | – | Nhẹ 1 |
| Horde | cave_spider | 105 | 15 | 2 | 17 | Thường | 1,5 / 22 | – | Nhẹ 0 |
| Horde | creeper | 110 | 20 | 2 | 20 | Công thành | 0,5 / 30 | – | Nặng 0 |
| Human | bombard_cannon | 195 | 60 | 3 | 44 | Công thành | 12,0 / 90 | 28 | Công trình 2 |
| Nomad | battering_ram | 220 | 80 | 4 | 80 | Công thành | – | – | Công trình 3 |
| Horde | corpse_wagon | 170 | 90 | 3 | 30 | Công thành | 8,0 / 110 | 22 | Công trình 1 |
| Nomad | mangonel | 190 | 70 | 3 | 19 | Công thành | 9,7 / 66 | 28 | Vừa 0 |

Công nghệ rèn (Blacksmith) và bonus civ vẫn cộng thêm trên các số này.

## 4. Kiểm tra

- `BalanceGameTests`: công thức, số trên lính thật, Cavalry thắng Crossbowman, 2 Husk vs 1 Swordman là trận sát nút.
- Mô phỏng thô (ngoài repo) dùng để chọn số ban đầu: quân hỗn hợp cùng số vàng của 3 phe thắng thua trong khoảng ±0,5 phần quân còn lại.

## 5. Thay đổi v543

- Sửa: lính cưỡi ngựa nay chém tới mục tiêu (tầm đánh tính theo thân ngựa + chênh độ cao).
- Sửa: lính đánh lính không còn khung miễn sát thương 0,5 giây của Minecraft (bầy đông mới đủ sức).
- Iron Golem yếu đi (56 máu, 5,2 sát thương, giáp 4, đắt hơn). Crossbowman / Mounted Crossbowman / Summoner / Field Medic mạnh lên; Mounted Crossbowman giáp Vừa.
- Raider phá công trình x2,5, Zombie Brute x1,5. Cave Spider rẻ hơn, độc cấp II. Creeper rẻ hơn, nổ mạnh hơn. Slime đắt hơn chút.

## 6. Chưa làm

- Cơ chế riêng Horde (Husk làm chậm, Slime tách, Creeper nổ...), kỹ năng Summoner / Field Medic theo bảng mới.
- Kỹ năng bắn rồi lùi (kite), sát thương lan của Rocket Soldier / Catapult theo loại giáp.
- Công trình chưa có loại giáp riêng trong bảng (vẫn dùng hệ máu / giáp công trình cũ).
