# Britons Barracks unit - Watchman (DONE in v426 of the old mod; see TESTING.md; draft numbers, NOT balanced)

Inspired by the watchmen / sheriff's men of Robin Hood. Trained at the Barracks, Britons only.
Tiers: Watchman (Castle Age) -> Elite Watchman (Imperial Age). Class: shock infantry.

## Role
- Counter to Scout Cavalry line (large bonus) and Knight line (small bonus).
- Extra damage that scales with the target's pierce armor (punishes heavily pierce-armored units: Skirmisher line, Huskarl, Knight line).
- Weak to Militia line (swordsmen) and to archers / cavalry archers (low pierce armor, low HP for an infantry unit).

## Proposed (draft, unbalanced)
- Name ids: `watchman`, `elite_watchman`. Weapon: Watchman's Bill (hooked polearm used by night watchmen; pulls riders down) - `WATCHMAN_BILL`, `ELITE_WATCHMAN_BILL`.
- Pierce-armor bonus: + 0.5 damage per point of target pierce armor (Elite 0.75), added as bonus damage (not reduced by melee armor).
- Mounted bonus via the bonus system: Scout line x2.2, Knight line x1.25 (Elite x2.4 / x1.35). Cataphract bonus armor still applies.
- Armor 1 melee / 0 pierce, HP lower than Long Swordsman. Archers and swordsmen win because of that.

## To do when implemented
Unit definition + Britons civ data (Barracks list), item / model (MeleeStyle spear-like), bonus entries in CombatEvents, BaseArmor row, icon, lang keys, tech/age gating (Castle / Imperial).

## Why (design intent)
Britons are otherwise a pure archer civ (Longbowman, Yeoman, Warwolf). The Watchman gives them a melee answer to cavalry and to armored skirmishers / archers' counters, so they are not locked into one army composition.

## Cost (user note: shock infantry costs a fair amount of gold)
Draft: Watchman 50 food + 40 gold; Elite Watchman 55 food + 45 gold (cheaper than Huskarl-class, because it dies to archers and swordsmen). Since it costs gold it is NOT a Ninja "trash unit" target (the Ninja bonus list in CombatEvents.TRASH_IDS stays unchanged).
