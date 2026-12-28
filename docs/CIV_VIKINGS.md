# Vikings: civ notes (for later)

> Source: notes supplied by the user (AoE2:DE after the Naval Overhaul and The Viking Sagas DLC). v419: the Vikings civ is in the mod (stage 1: bonuses, tech tree, Longship; v421: Berserk, Chieftains, Bogsveigar, the Norse Bowman archer line and the Raider to Hirdman axe infantry line). This file is the **original game** data; the mod's own changes (the replacement archer and axe lines) are at the end.

## Civ bonuses
- **Superior economy:** free **Wheelbarrow** and **Hand Cart** on reaching Age II (Feudal) and Age III (Castle): saves 475 Food + 250 Wood and Town Center research time (like being 3–5 villagers ahead).
- **Tough infantry:** all infantry +10% health in Age II, +15% in Age III, +20% in Age IV.
- **Cheap navy:** all warships cost 10% (Age II), 15% (Age III), 20% (Age IV) less.
- **Team bonus:** Dock costs 15% less (128 Wood instead of 150).

## Special and regional units
- **Berserk** (Elite Berserk, Castle): runs fast, hits hard, heals 40 health/minute by itself without a Monk.
- **Longship** (Elite Longship, Dock from Age III): very fast war boat that fires volleys of arrows, strong in groups and for chipping buildings / troops on the shore.
- **Varangian Guard** (Barracks; 5 civs have it: see docs/VARANGIAN_GUARD_INFO.md): shock infantry with a great axe, runs fast, earns Gold in combat.
- **Mounted Crossbowman** (Archery Range): slow-firing mounted crossbow with high single-target damage, counters infantry (replaces the Cavalry Archer line).

## Unique Techs
- **Chieftains** (Age III, 600 Food + 450 Gold): infantry +5 damage against cavalry, +4 against camels; earns Gold when killing enemy villagers, trade carts or Monks.
- **Bogsveigar** (Age IV, 650 Food + 500 Gold): +1 damage for the foot archer line and Longships.

## Tech tree (original game)
| Building | HAS | LACKS |
|---|---|---|
| Barracks | Champion, Elite Varangian Guard, Pikeman, Squires, Arson, Gambesons | Halberdier (Vikings Pikemen have 20% more health; Chieftains makes up for it) |
| Archery Range | Arbalester, Elite Skirmisher, Mounted Crossbowman | Thumb Ring, Rocket Soldier, Parthian Tactics, Cranequins |
| Stable | Light Cavalry, Cavalier | Bloodlines, Husbandry, Hussar, Paladin, camels, elephants |
| Siege Workshop | Siege Ram, Onager, Heavy Scorpion, Siege Tower | Siege Onager, Bombard Cannon |
| Blacksmith | All infantry and archer attack/armour (Blast Furnace, Plate Mail Armor, Bracer, Ring Archer Armor) | Plate Barding Armor |
| University | Architecture, Masonry, Fortified Wall, Ballistics, Chemistry, Siege Engineers, Treadmill Crane, Murder Holes, Heated Shot, Carvel Hull, Clinker Construction, Siphons | Keep, Bombard Tower, Arrowslits, Incendiaries |
| Monastery | Sanctity, Fervor, Faith, Illumination, Block Printing, Herbal Medicine | Redemption, Atonement, Heresy, Theocracy |
| Dock | Galleon, Fast Fire Ship, Carrack, Heavy Warships, Elite Longship, **Catapult Galleon**, Fishing Lines, Gillnets, Careening, Dry Dock | Cannon Galleon, Elite Cannon Galleon, Demolition Ship, Shipwright |
| Castle | Elite Berserk, Trebuchet, Hoardings, Conscription, Spies, Sappers | (nothing) |
| Economy | Wheelbarrow and Hand Cart (free), Two-Man Saw, Crop Rotation, Gold Shaft Mining, Caravan | Stone Shaft Mining, Guilds |

Source note: the Archery Range row lists Cranequins, "the Age IV upgrade of mounted crossbows", as missing. In the mod today Cranequins only raise the armour of Mounted / Heavy Mounted Crossbowman (see `docs/DLC_VIKING_SAGAS.md`). The Dock row was corrected by the user (the first version wrongly listed Cannon Galleon): Vikings use the **Catapult Galleon** and have no Cannon Galleon.

## Weaknesses (derived)
- Very limited cavalry: no Hussar, Paladin, camels or elephants; no Bloodlines or Husbandry.
- No Halberdier, Parthian Tactics, Thumb Ring, Rocket Soldier or Bombard Cannon.
- Weak defence: no Keep, Bombard Tower or Arrowslits; no Guilds.
- Monks lack Redemption, Atonement, Heresy, Theocracy.
- Navy has no Cannon Galleon, Demolition Ship or Shipwright.

## The Vikings' Catapult Galleon (correction)
After the Naval Overhaul and The Viking Sagas, Vikings moved entirely from the Cannon Galleon to the **Catapult Galleon**, like the Norse group (Vikings, Danes, Saxons, Varangians) and civs without gunpowder.
- **Unlocked in Age IV (Imperial):** no need to research Chemistry and then unlock the ship at the Dock as with the old Cannon Galleon; the Catapult Galleon is available as soon as Age IV starts, to bombard coastal buildings.
- **Gets the Vikings bonus:** 20% discount in Age IV (like every warship in the Vikings Dock).
- **Gets Siege Engineers** (Vikings have it in the University): +20% damage to buildings and +1 range, because it is a mechanical stone thrower (no gunpowder).
- **Comment:** in practice a hidden buff to sea siege: the old Vikings Cannon Galleon could not reach Elite, so it fired slower and shorter than the gunboat civs.
- The Vikings Dock today: HAS Galleon, Fast Fire Ship, Carrack (final Hulk), Heavy Warships, Elite Longship, Catapult Galleon, Fishing Lines, Gillnets, Careening, Dry Dock; LACKS Cannon Galleon / Elite Cannon Galleon, Demolition Ship, Shipwright.

## The mod's own changes (decided)
- **Own archer line** instead of Archer / Pillager / Arbalester: Norse Bowman → Hird Bowman → Marksman of the Hird (see `docs/CIV_VIKINGS_ARCHERS.md`). Shared with Danes and Varangians; not Saxons. Bogsveigar (+1 damage for the archer line) applies to the new line.
- **Own axe infantry line** instead of the Militia line: Raider → Axe Raider → Bearded Axeman → Great Axeman → Hirdman (see `docs/CIV_VIKINGS_INFANTRY.md`). Shared with Danes and Varangians; not Saxons. The "infantry +% health" bonus and Chieftains apply to the new line. This line has less health than the Militia line; the Vikings health bonus makes up for part of it.
- **Navy** (Longship, Dock, cheaper ships, Fire Ship...) comes later, see `docs/NAVAL_NOTES.md`.
- Check for overlap: Berserk (unique) and Varangian Guard (regional) are separate units and belong to neither replacement line.

## Technical notes for building it
- Free Wheelbarrow / Hand Cart on age-up: set the tech as researched on completing the age-up (like Goths getting Loom at once, Chinese cheap techs).
- Infantry health by age and cheaper ships by age: use the per-age modifier mechanism, like the Goths / Chinese age discounts.
- Chieftains: bonus damage by target (cavalry, camels) and Gold on killing villagers / trade carts / Monks: hook into the kill handling (CombatEvents).
- Berserk self-heal 40 health/minute: like the Monk healing mechanism but self-applied (converted to mod health, about 1/3).
