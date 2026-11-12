# Varangian Guard — civ sở hữu (thông tin do người dùng cung cấp, AoE2 DE sau The Viking Sagas)

Đơn vị khu vực, huấn luyện ở **Barracks từ Đời III** (Elite ở Đời IV). 5 civ có:

1. **Varangians** (civ chủ lực của dòng quân này)
2. **Vikings**  ← đã làm (v425)
3. **Danes**  (chưa làm civ)
4. **Saxons**  (chưa làm civ)
5. **Byzantines**  ← đã có từ trước; civ cũ duy nhất ngoài nhóm Bắc Âu (lịch sử: hoàng đế tuyển chiến binh Bắc Âu làm Cận vệ Hoàng gia ở Constantinople)

## Ghi chú triển khai
- Mod: `varangian_guard` và `elite_varangian_guard` nằm trong `CIV_ONLY_UPGRADES["byzantines"]`; civ khác được thêm vào `SHARED_UPGRADES` (`tools/aoe2_civs.py`) để không bị đưa vào `lacks`. Hiện: Byzantines + Vikings.
- Khi thêm Danes / Saxons / Varangians: thêm `"<civ>": ["varangian_guard", "elite_varangian_guard"]` vào `SHARED_UPGRADES`.
- Nhóm Bắc Âu cũng dùng chung Longship (xem `docs/LONGSHIP_INFO.md`).
