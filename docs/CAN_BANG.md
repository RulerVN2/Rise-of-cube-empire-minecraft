# Balance of the three factions (v540)

Single source of the numbers: `src/main/java/com/aoe2mod/unit/Balance.java`. The numbers were set by hand with rough simulation and are **not balanced through real play**.

## 1. Economy

- There is no food any more. The two main resources are **Gold** (soldiers, villagers) and **Wood** (buildings, high-tier soldiers). Stone is only used by a few old buildings.
- **Housing**, like Warcraft 3 Food: a villager takes 1; a normal soldier 2; gunners / mounted archers / siege engines 3; heavy cavalry / Iron Golem / Rhino Ram 4. A normal Horde soldier takes only 1.
  The Town Center gives 12, a house 8; the population cap follows the room settings.
- Villager price by faction: Peasant (Human) 75 gold, Slave (Nomad) 60, Zombie Worker (Horde) 50.

| Faction | Economic style |
|---|---|
| Human | The most expensive villagers, but tough soldiers: few units, each takes more housing. Needs a lot of gold. |
| Nomad | Cheaper than Human, uses a bit more wood, fast soldiers for raiding. |
| The Horde | Very cheap, normal soldiers take 1 housing: wins by numbers, but each one is weak. |

## 2. Damage model (after Warcraft 3)

Damage taken = base damage × factor [attack type][armour type] × reduction from armour points.
Armour reduction: `1 − 6%·armour / (1 + 6%·armour)` (5 armour cuts about 23%).

| Attack \ Armour | Light | Medium | Heavy | Building | Unarmoured |
|---|---|---|---|---|---|
| Normal (melee) | 100% | 150% | 100% | 70% | 100% |
| Pierce (bows, crossbows, guns) | 200% | 75% | 100% | 35% | 150% |
| Siege | 100% | 50% | 100% | 150% | 150% |
| Magic | 125% | 75% | 200% | 35% | 100% |

What counters what:
- Bows / crossbows / guns are strong against **Light** units (Raider, Mounted Crossbowman) and unarmoured units.
- Melee units are strong against **Medium** armour (archers, Axeman, Musketeer).
- Magic (Field Medic, Evoker) is strong against **Heavy** armour (Swordman, Cavalry, Iron Golem, Husk, Zombie Brute).
- Siege is strong against buildings and weak against Medium armour.

## 3. Unit table

Minecraft scale: health ≈ Warcraft 3 / 16, damage ≈ / 6, attack rate in ticks (20 ticks = 1 second).

| Faction | Unit (id) | Gold | Wood | Housing | Health | Attack | Damage / rate | Range | Armour |
|---|---|---|---|---|---|---|---|---|---|
| Human | swordman | 135 | 0 | 2 | 30 | Normal | 2.4 / 27 | – | Heavy 2 |
| Human | ashigaru | 205 | 30 | 3 | 32 | Pierce | 4.0 / 30 | 20 | Medium 0 |
| Human | rocket_soldier | 180 | 80 | 3 | 22 | Siege | 7.5 / 70 | 26 | Medium 0 |
| Human | knight | 245 | 60 | 4 | 46 | Normal | 4.6 / 28 | – | Heavy 4 |
| Human | field_medic | 135 | 10 | 2 | 22 | Magic | 1.6 / 40 | – | Unarmoured 0 |
| Human | iron_golem | 300 | 80 | 4 | 56 | Normal | 5.2 / 40 | – | Heavy 4 |
| Nomad | axeman | 120 | 0 | 2 | 29 | Normal | 2.6 / 26 | – | Medium 1 |
| Nomad | raider | 125 | 15 | 2 | 24 | Normal | 2.3 / 24 | – | Light 1 |
| Nomad | pillager | 125 | 15 | 2 | 19 | Pierce | 3.4 / 30 | 22 | Medium 0 |
| Nomad | mounted_crossbowman | 160 | 40 | 3 | 26 | Pierce | 2.9 / 30 | 20 | Medium 0 |
| Nomad | evoker | 140 | 20 | 2 | 22 | Magic | 2.4 / 30 | – | Unarmoured 0 |
| Horde | husk | 75 | 0 | 1 | 16 | Normal | 1.5 / 22 | – | Heavy 0 |
| Horde | skeleton_archer | 70 | 10 | 1 | 11 | Pierce | 2.0 / 28 | 20 | Medium 0 |
| Horde | zombie_brute | 200 | 40 | 3 | 40 | Normal | 3.6 / 36 | – | Heavy 2 |
| Horde | witch | 85 | 15 | 1 | 18 | Magic | 1.8 / 32 | 14 | Unarmoured 0 |
| Horde | slime | 110 | 0 | 2 | 28 | Normal | 1.9 / 26 | – | Medium 0 |
| Horde | slime_small | 0 | 0 | 0 | 8 | Normal | 0.9 / 22 | – | Light 0 |
| Horde | spider | 110 | 10 | 2 | 22 | Normal | 2.2 / 22 | – | Light 1 |
| Horde | cave_spider | 105 | 15 | 2 | 17 | Normal | 1.5 / 22 | – | Light 0 |
| Horde | creeper | 110 | 20 | 2 | 20 | Siege | 0.5 / 30 | – | Heavy 0 |
| Human | bombard_cannon | 195 | 60 | 3 | 44 | Siege | 12.0 / 90 | 28 | Building 2 |
| Nomad | battering_ram | 220 | 80 | 4 | 80 | Siege | – | – | Building 3 |
| Horde | corpse_wagon | 170 | 90 | 3 | 30 | Siege | 8.0 / 110 | 22 | Building 1 |
| Nomad | mounted_catapult | 190 | 70 | 3 | 19 | Siege | 9.7 / 66 | 28 | Medium 0 |

Blacksmith technologies and civ bonuses still add to these numbers.

## 4. Checks

- `BalanceGameTests`: the formula, the numbers on real units, Cavalry beats Pillager, 2 Husks vs 1 Swordman is a close fight.
- A rough simulation (outside the repo) was used to pick the first numbers: mixed armies of equal gold from the three factions win or lose within ±0.5 of the remaining share of the army.

## 5. Changes in v543

- Fix: mounted units now reach their targets (attack range counts the horse's body and the height difference).
- Fix: unit-against-unit fighting no longer has Minecraft's 0.5 second damage immunity (needed for large groups to work).
- Iron Golem weakened (56 health, 5.2 damage, armour 4, more expensive). Pillager / Mounted Crossbowman / Evoker / Field Medic strengthened; Mounted Crossbowman has Medium armour.
- Raider deals x2.5 to buildings, Zombie Brute x1.5. Cave Spider is cheaper, poison level II. Creeper is cheaper with a stronger blast. Slime slightly more expensive.

## 6. Not done

- Horde's own mechanics (Husk slows, Slime splits, Creeper explodes...), Evoker / Field Medic skills according to the new table.
- Shoot-and-retreat (kiting), splash damage of Rocket Soldier / Catapult by armour type.
- Buildings do not have their own armour type in the table yet (the old building health / armour system is still used).
