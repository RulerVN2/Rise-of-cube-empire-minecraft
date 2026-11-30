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
| Human | Swordman (swordman) | 135 | 0 | 2 | 30 | Thường | 2,4 / 27 | – | Nặng 2 |
| Human | Musketeer (ashigaru) | 205 | 30 | 3 | 32 | Xuyên | 4,0 / 30 | 20 | Vừa 0 |
| Human | Rocket Soldier (hand_cannoneer) | 180 | 70 | 3 | 22 | Công thành | 9,0 / 70 | 26 | Vừa 0 |
| Human | Cavalry (knight) | 245 | 60 | 4 | 46 | Thường | 4,6 / 28 | – | Nặng 4 |
| Human | Field Medic | 135 | 10 | 2 | 18 | Phép | 1,2 / 40 | – | Không giáp |
| Human | Iron Golem | 280 | 70 | 4 | 66 | Thường | 6,0 / 40 | – | Nặng 5 |
| Human | Cannon (bombard_cannon) | 195 | 60 | 3 | 44 | Công thành | (máy công thành) | 28 | Công trình 2 |
| Nomad | Axeman | 120 | 0 | 2 | 29 | Thường | 2,6 / 26 | – | Vừa 1 |
| Nomad | Raider | 130 | 20 | 2 | 24 | Thường | 2,2 / 24 | – | Nhẹ 1 |
| Nomad | Crossbowman | 125 | 15 | 2 | 17 | Xuyên | 3,2 / 30 | 22 | Vừa 0 |
| Nomad | Mounted Crossbowman | 160 | 40 | 3 | 26 | Xuyên | 2,8 / 30 | 20 | Nhẹ 0 |
| Nomad | Summoner | 140 | 20 | 2 | 17 | Phép | 2,0 / 30 | – | Không giáp |
| Nomad | Rhino Ram (battering_ram) | 220 | 80 | 4 | 80 | Công thành | (đánh công trình) | – | Công trình 3 |
| Nomad | Mounted Catapult (mangonel) | 190 | 70 | 3 | 19 | Công thành | (máy công thành) | 28 | Vừa 0 |
| Horde | Husk | 75 | 0 | 1 | 16 | Thường | 1,5 / 22 | – | Nặng 0 |
| Horde | Skeleton Archer | 70 | 10 | 1 | 11 | Xuyên | 2,0 / 28 | 20 | Vừa 0 |
| Horde | Zombie Brute | 200 | 40 | 3 | 40 | Thường | 3,6 / 36 | – | Nặng 2 |

Công nghệ rèn (Blacksmith) và bonus civ vẫn cộng thêm trên các số này.

## 4. Kiểm tra

- `BalanceGameTests`: công thức, số trên lính thật, Cavalry thắng Crossbowman, 2 Husk vs 1 Swordman là trận sát nút.
- Mô phỏng thô (ngoài repo) dùng để chọn số ban đầu: quân hỗn hợp cùng số vàng của 3 phe thắng thua trong khoảng ±0,5 phần quân còn lại.

## 5. Chưa làm

- Cơ chế riêng Horde (Husk làm chậm, Slime tách, Creeper nổ...), kỹ năng Summoner / Field Medic theo bảng mới.
- Kỹ năng bắn rồi lùi (kite), sát thương lan của Rocket Soldier / Catapult theo loại giáp.
- Công trình chưa có loại giáp riêng trong bảng (vẫn dùng hệ máu / giáp công trình cũ).
