# Varangian Guard: civs that have it (information supplied by the user, AoE2 DE after The Viking Sagas)

Regional unit, trained at the **Barracks from Age III** (Elite in Age IV). 5 civs have it:

1. **Varangians** (the main civ of this line)
2. **Vikings**  ← done (v425)
3. **Danes**  (civ not made)
4. **Saxons**  (civ not made)
5. **Byzantines**  ← had it before; the only older civ outside the Norse group (history: emperors hired Northern warriors as the Imperial Guard in Constantinople)

## Implementation notes
- Mod: `varangian_guard` and `elite_varangian_guard` are in `CIV_ONLY_UPGRADES["byzantines"]`; other civs are added to `SHARED_UPGRADES` (`tools/aoe2_civs.py`) so they are not put into `lacks`. Currently: Byzantines + Vikings.
- When adding Danes / Saxons / Varangians: add `"<civ>": ["varangian_guard", "elite_varangian_guard"]` to `SHARED_UPGRADES`.
- The Norse group also shares the Longship (see `docs/LONGSHIP_INFO.md`).
