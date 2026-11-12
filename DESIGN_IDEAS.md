# Design ideas (NOT implemented; for after the first tested build)

Fan-made differentiators from AoE2. Ages: Dark / Feudal / Castle (3rd age) / Imperial.

## Sanguo (Three Realms) - separate civ from Chinese
- One civ, three branches: Cao Wei, Shu Han, Eastern Wu. Branch is chosen ONCE when advancing to Castle Age (3rd age): the single "advance" button becomes three buttons, each costs the normal Castle price + an extra fee (proposal: +200 gold, tune after testing). Other branches become locked.
- Each branch: army bonus + its own unique unit (draft: Tiger Cavalry / Rattan Guard / River Marine) + a small eco bonus.
- Sanguo also keeps a civ-wide eco bonus from Dark Age (draft: villagers gather a little faster, eco techs 10% cheaper).
- Needs: mutually exclusive tech group in Techs, per-player branch data, 3 variants of castle_age, UI, sync, tech-tree card.

## Siam (Xiang La / Ayutthaya) - elephant + infantry civ (trade on the side)
Bonuses (from the user):
- Battle Elephant: +1 / +2 attack vs buildings in Castle / Imperial Age.
- Mills are replaced by the Wheat Stockpile: every 200 food deposited there, the player gets +50 food (draft: may need tuning to +40).
- Infantry techs (Barracks + Blacksmith) cost 20% less and research 25% faster.
- Trade Cart: +10% speed, and each trade also yields wood equal to 10% of the gold earned.
Unique techs (names are drafts):
- Tusk Blades (Castle Age): Battle Elephant +5 attack vs cavalry, +3 vs camel units.
- Matchlock Sidearms (Imperial Age): the Castle unique infantry fires one short gun shot every 20 seconds.
Open: unique infantry name, the Battle Elephant unit itself (new model), Wheat Stockpile building (model, icon, techs), `lacks` list, Siam art prompts.

## Krabi Guard (Siam unique infantry, Castle Age trained at the Castle; Elite in Imperial)
- Name is invented, inspired by the Thai martial art Krabi-Krabong (twin swords); no known historical unit with this exact name.
- Role: fast skirmishing swordsman, strong vs infantry and archers, weak vs ranged/gunpowder. LOW HP (thin), light armor.
- Abilities: Twin Blades (faster attacks, lower damage per hit than Man-at-Arms) and Parry (the first melee hit it takes is reduced; draft: reset after a few seconds out of melee).
- Unique tech Matchlock Sidearms (Imperial): one short gun shot every 20 seconds, armor-piercing, short range.
- Elite Krabi Guard (Imperial): more HP and armor, stronger Parry.
- Stats are drafts; balance after the first tested build.

## Persian civ (WHEN the user adds it) - unique unit swap: Immortal instead of War Elephant
Requested by the user on 2026-11-08 (v344 session). Do this when/if the Persian civ is added.
- Unique unit = **Immortal** (replaces War Elephant as the Persian UU, trained at the Castle; Elite in Imperial).
  - ONE unit with TWO separate weapons, chosen by what it attacks:
    - Target is an ARCHER-type unit (foot archers, cavalry archers, skirmishers, ranged units) -> it THROWS A JAVELIN like the Skirmisher, but with MORE damage than a Skirmisher (ranged mode).
    - Target is a MELEE unit -> it DRAWS A SWORD and fights in melee (melee mode).
  - Needs: weapon switching per target class (held item + animation + goal logic that picks ranged vs melee), own model / icons / lang / tech tree entry. Stats are drafts; balance after the first test.
- **War Elephant** becomes a normal unit **trained at the Stable** (not a UU any more), with:
  - a **cap of 5 War Elephants alive/queued at the same time** per player (train button locks at 5, tooltip says why);
  - a **slight nerf to HP and attack** versus the old War Elephant stats.

## Champa civ (idea, not implemented; user is drawing concept art)
Theme: sea trade + mobile raiding. Southeast Asia civ distinct from the AoE2 Khmer / Vietnamese / Malay / Burmese (Champa = Cham kingdom, separate from Khmer; Majapahit/Srivijaya belong to Malay so are not used).
Bonuses (user's draft):
- Archery Range units cost -5% / -6% / -7% in Feudal / Castle / Imperial Age.
- Gold Miners mine gold 5% faster, and walk 10% faster when carrying gold to a drop-off building.
- Light Cavalry and Hussar deal bonus damage to villagers, trade carts, monks and economic buildings (amount and building list still to decide, e.g. +25%).
- Get 1 free trade cart when building a Market; 1 free trade cog when building a Harbor (no ships/harbor in the mod yet: postpone, or replace by a gold reward).
Unique Unit: **Shilashva** (Elite: **Shilashva Mahavira**), name invented from Sanskrit shila "stone" + ashva "horse" (not verified).
- Cavalry with 2 modes: mode 1 throws stones at range, mode 2 draws a sword for melee. Fragile, damage in both modes is mediocre, only strong when massed, but trains very fast and is cheap.
- Mode switch is MANUAL (a button, a few seconds to switch) to differ from the Persian Immortal (automatic switch by target type, see the Persian section above).
Suggested identity: strong economy and mobility, weak heavy infantry and siege. Visual: red-orange fired-brick Cham towers, blue/white for harbor and ships (to stay apart from Khmer grey stone).

### Champa tech tree (draft, user: "cũng ok"; names are AoE2 standard, check against the mod's tech ids)
Strong: Archery Range (all, incl. Thumb Ring / Parthian Tactics / Bracer; no Hand Cannoneer), Stable light cavalry (Scout, Light Cavalry, Hussar, Shilashva, Battle Elephant; Bloodlines + Husbandry; NO Knight line, NO Chivalry), economy (Gold Shaft Mining, Wheelbarrow, Hand Cart, Caravan, Guilds; no Stone Shaft Mining / Crop Rotation), Market and trade.
Weak: Barracks stops at Man-at-Arms / Long Swordsman / Pikeman (no Two-Handed / Champion / Halberdier), Siege Workshop only Scorpion + Mangonel, Blacksmith without Plate Mail, defence only Watch Tower / Guard Tower + Palisade / Stone Wall (no Keep, no Fortified Wall), Monastery without Block Printing / Theocracy.
Identity: strong economy + mobility + raiding; weak heavy infantry, heavy cavalry, siege, static defence.

### Champa unique techs (user)
- Tech 1 (Castle Age): Battle Elephants deal +25% damage to buildings and siege weapons (Champa still has war elephants; Battle Elephant is available at the Stable).
- Tech 2 (Imperial Age): the Castle cavalry (Shilashva in stone-throwing mode) and the Archer line have PIERCING attacks (projectiles pass through targets). Balance idea: hits up to 2 targets in a line, second target takes reduced damage (e.g. 50%), so it is strong against mass infantry but not a free double damage.
Names (invented from Sanskrit roots, not verified): Tech 1 = **Gajaprahara** (gaja "elephant" + prahara "strike"); Tech 2 = **Vajrabhedana** (vajra "thunderbolt" + bhedana "piercing"). Piercing balance as proposed above (max 2 targets in a line, second target ~50% damage).

Status: Champa is postponed to a later version (not in the first shared beta). Naval units / harbor also postponed (the free trade cog bonus needs them).
