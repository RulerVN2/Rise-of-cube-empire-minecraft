# Civ: Lionforge (Alliance of the Forged Lion): Stormhold humans + dwarf smiths

> **STATUS: DESIGN BEING SETTLED (merged version 23:05, 11/11/2026). No code yet.**
> Inspiration: the 2016 Warcraft film, but **renamed to the mod's own world** (no original names/units). Modelled like the Pirates (CIV_PIRATES.md): own buildings, own gameplay mechanic, own technology system, but the RTS core is unchanged (villagers, Town Center, Ages, 4 resources, population cap, win by destroying the opponent).
> Principles: **variety** (infantry, archers, cavalry, siege), **all 4 ages**, weaknesses only mildly skewed. First beta: no navy, no flying units (Sky Gryphon later).
> Status of each item: [DECIDED] the designer agreed; [PROPOSAL] Claude's proposal, awaiting approval; all numbers unbalanced in game.

## 1. Summary
A civ of heavily armoured infantry and cavalry, strong through forging. Own mechanic: **Great Forge + Rune Slots**. Weak in archers (stops at Pillager) and light / late cavalry (no Hussar, no Paladin).

## 2. Buildings
| Building | Lionforge | Note |
|---|---|---|
| Town Center | **unchanged** [DECIDED] | |
| Blacksmith | **Great Forge** [DECIDED] | Rune Slots; all forge techs 15% cheaper and 15% faster |
| Mining Camp | **Deepmine Hall** [PROPOSAL] | gold/stone mining 15% faster |
| Barracks / Stable | **Lionhold Barracks / Lionhold Stable** (renamed, run as standard) | |
| Archery Range, Siege Workshop, Castle, Monastery, University | standard | see each section |

## 3. Units by building (4 ages)
Health follows the mod's scale (Militia 22, Man-at-Arms 26, Long Swordsman 30, Champion 40, Archer 16, Rocket Soldier 20 / damage 9). Each line rises about +15% per step. Price: F food, W wood, G gold.

**Lionhold Barracks**
| Line | Age | Name | Health | Note | Price |
|---|---|---|---|---|---|
| Sword (replaces Militia→Champion) | Dark | Lion Recruit | 22 | like Militia | 50F 20G |
| | Feudal | Lion Guard | 27 | +1 normal armour | 55F 20G |
| | Castle | Lion Warden | 32 | +1 normal armour | 55F 25G |
| | Imperial | Lion Marshal | 38 | extra light damage to buildings | 60F 30G |
| Spear (standard) | Feudal / Castle | Spearman → Pikeman | standard | **no Halberdier** | standard |
| **Delver (trash)** | Dark | Delver | 14 | a dwarf with a pickaxe, mines at ~70% of a villager, can fight; **at most 25 at once** (`maxAlive`); +1 damage next to an Ironclad | 30F 10W |
| | Castle | Seasoned Delver | 18 | | upgraded at Great Forge |
| | Imperial | Delver Sapper | 22 | fair against buildings | upgraded at Great Forge |
| **Ironclad** (heavily armoured dwarf) | Castle | Ironclad | 38 | slow (0.24), very high armour | 70F 40G |
| | Imperial | Elite Ironclad | 44 | +1 armour, +1 attack | upgraded at Great Forge |

**Archery Range** [direction DECIDED, numbers await approval]
- Archer (Feudal) → Pillager (Castle), standard. **No Arbalester, Cavalry Archer, Rocket Soldier.**
- **Hammerthrower → Elite Hammerthrower** (dwarf hammer thrower, replaces Skirmisher → Elite Skirmisher; counters archers, keeps the bonus vs archers): Hammerthrower 20 health, firing range 34, dmg 2.4, projectile speed 1.5 (shorter range than the Skirmisher); Elite 25 health, 28, dmg 3.0, speed 1.6. Price 25F 35W; Elite upgraded at the Great Forge.

**Lionhold Stable**
- Scout Cavalry (Feudal) → Light Cavalry (Castle), standard. **No Hussar.**
- **Lion Knight** (Castle, replaces Knight): 36 health, like the Knight, 60F 75G.
- **Lionheart Knight** (Imperial, replaces Cavalier): 42 health (Cavalier 40), attack +1, **takes 15% less bonus damage** (the `BonusArmor` table; Cataphract 75%) [DECIDED]. 65F 80G. **No Paladin.** No Camel / Elephant / Steppe Lancer.

**Castle** (standard building): trains the **Deep Gunner** (UU) and the **Thunder Crash Mortar** (replaces the Trebuchet).
- **Deep Gunner** (dwarf gunner, main UU) [DECIDED]: Castle, 20 health, dmg 6, interval 80, spread 2 (~58% of the Rocket Soldier's DPS), 45F 55G. **Elite Deep Gunner** (Imperial, upgraded at the Great Forge): 22 health, dmg 8, interval 75, spread 1 (~85% of Rocket Soldier DPS). **No gunner in Feudal** (the Gun Apprentice was dropped because its DPS was ~1.7× the Archer's).

**Siege Workshop** (building kept; the dwarf siege lines replace everything, no standard units left) [steam line direction DECIDED 08:30 12/11; numbers PROPOSAL]:
- **The steam line** replaces the Mangonel line entirely (the dwarves build steam tanks, film-inspired): **Steam Engine → Steam Artillery → Steam Tank**. By REPLACES it takes exactly the 3 cells Mangonel / Onager / Siege Onager ("replaces ...").
  - **Steam Engine** (Castle, replaces Mangonel): a steam vehicle lobbing explosive shot; 34 health (Mangonel 28), slow (0.17), firing range 110 (Mangonel 120), damage 12 (14), projectile speed 1.3 (1.5, **shorter range**). Price as Mangonel (160W 135G).
  - **Steam Artillery** (upgrade at the Siege Workshop, Imperial, replaces Onager): 40 health (34), range 110, damage 17 (19), speed 1.4. Upgrade price as Onager.
  - **Steam Tank** (final upgrade, replaces Siege Onager): 48 health (40), range 105, damage 23 (26), speed 1.5. Upgrade price as Siege Onager. **Higher arrow armour and better self-defence** (forged steel shell).
  - Balance intent: **tougher and fires a little faster, but less damage and range than the Mangonel line** (trade-off); suits the Great Forge: receives armour / damage upgrades from Runes (Rune of Stone, Rune of Iron).
  - To compute when building: the damage bonus against massed infantry (like the Mangonel) keeps the same factor.
- **Forge Ram → Heavy Forge Ram** replaces Battering Ram → Capped Ram (armoured ram, ~25% more throw/arrow armour, slower). **Deep Mortar dropped** (replaced by the steam line).
- **Bombard Mortar** (dwarf mortar, Imperial, replaces Bombard Cannon, "replaces Bombard Cannon") [direction DECIDED; numbers PROPOSAL]: lobs in an arc, **longer range than the Bombard** (+~10%) but **less health** (38, Bombard 45), slow reload (interval 140, Bombard 130), moderate damage (as Bombard) with splash; **cannot shoot targets very close** (minimum dead zone) so needs protection. Price as the Bombard Cannon.
- **Thunder Crash Mortar** (dwarf great gun, replaces the Trebuchet, "replaces Trebuchet") [direction DECIDED; stats **close to the Trebuchet**]: throws a big stone, **heavy damage to buildings**; must be deployed / packed like the Trebuchet, long range, weak in melee. Price, health, range, damage, setup time taken from the Trebuchet; only name, model (wooden cart with round wheels, big mortar barrel, ropes, as in the picture) and the explosion / stone effects change. Trained at the Castle like the Trebuchet.
- **No standard line left:** Scorpion / Heavy Scorpion dropped [DECIDED].

**Monastery** (kept): standard Monk + Relic; upgrades: Fervor, Sanctity, Redemption, Illumination, Atonement; **no Block Printing, Theocracy, Heresy**. Rune of Mending (Castle): Monk healing +20%, another 10% for heavy armoured units.

**University** (kept): Masonry / Architecture 15% cheaper; **Chemistry stays at the standard price** (to avoid duplicating the Bohemians) [DECIDED]; **no Heated Shot**; keeps Ballistics, Siege Engineers, Treadmill Crane, Murder Holes, Arrowslits, Guard Tower, Keep. Own University technology (Imperial): Deep Siege Doctrine (Forge Ram / steam line +10% damage to buildings) [PROPOSAL].

**Great Forge:** all infantry and cavalry attack / armour upgrades and arrow armour like the Blacksmith; **no Bracer and Leather Archer Armor**; keeps Blast Furnace.

## 4. Own mechanic: Rune Slots [DECIDED]
- The Great Forge has limited rune slots: **2 in Feudal, 3 in Castle, 4 in Imperial** (none in Dark). Each slot holds 1 rune; to change you must chisel it out and set another (~50% of the old price, with a cooldown).
- Proposed runes: **Feudal:** Edge (+1 infantry attack), Plate (+1 infantry armour), Haste (+3% speed). **Castle:** Range (+0.5 Deep Gunner range), Stone (+2 armour against bombs/stones), Mine (Deepmine +10%), Mending (Monk). **Imperial:** Ward (Lionheart takes a further 5% less bonus damage, 20% total), Fury (+10% Delver damage), Iron (+2 Ironclad armour), Spark (Deep Gunner reloads +10% faster).
- Traditional Blacksmith technologies are still researched at the Great Forge; runes are an extra layer.

## 5. Civ and team bonuses
1. Great Forge: techs 15% cheaper, 15% faster.
2. Deepmine Hall: gold/stone mining 15% faster.
3. Lionforge infantry (Lion line, Ironclad, Delver) +1 normal armour from the Castle Age.
4. Rune Slots open with each age (section 4).
- **Team bonus:** allies' Mining Camps mine gold/stone **5%** faster [DECIDED 5%].
- The designer should check whether bonus 2 and the team bonus duplicate another civ in the mod.

## 6. Unique technologies (UT) [PROPOSAL]
1. **Castle: Master Runesmith:** setting runes 50% faster; the first chisel-out / reset per age is free. 300F 200G.
2. **Imperial: Lion Doctrine:** infantry and cavalry **+1 arrow armour** (normal armour already from the civ bonus). 700F 450G.

## 7. Weaknesses (summary)
Archers stop at Pillager; no Scorpion / Heavy Scorpion; no Hussar / Paladin / Halberdier / Arbalester; no Heated Shot, Bracer, Block Printing, Theocracy, Heresy; Ironclad is slow; units a bit more expensive.

## 8. Still to decide / later code work
- Approve the civ name "Lionforge" and the new unit names; approve each unit's numbers.
- Final rune list, setting / chiselling prices.
- Code (when done): REPLACES in `aoe2_civs.py` (sword line → Lion, Skirmisher → Hammerthrower, Knight / Cavalier → Lion Knight / Lionheart, Ram → Forge Ram, Mangonel / Onager / Siege Onager → Steam Engine / Steam Artillery / Steam Tank, Bombard Cannon → Bombard Mortar, Trebuchet → Thunder Crash Mortar); `BonusArmor` for Lionheart; `maxAlive` Delver = 25; Rune Slot system (UI + Great Forge data); Delver–Ironclad synergy.
- After the beta: Sky Gryphon (flying unit), navy.
