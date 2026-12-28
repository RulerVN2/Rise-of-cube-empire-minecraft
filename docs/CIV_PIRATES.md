# Civ: The Pirates (naval and raiding civ)

> **STATUS: POSTPONED (21:37, 10/11/2026).** Saved for after the beta. The designer found this civ hard to balance.
> The points that easily go wrong and need careful balancing when work starts: (1) Horde (mass) makes "more units wins"; (2) Plunder lets the economy feed itself; (3) Prison Cart / Boarding changes a unit's owner; (4) no cavalry, walls, towers or Market, so easy to beat early with a mobile civ; (5) the AoE2 damage formula makes low-damage units useless against high armour; (6) heavy on the machine with large armies.
> Suggestion for when it is resumed: do it last, after the navy and the bot AI; have a config mode for tuning numbers to test balance quickly.

The designer's idea (written 10/11/2026). Sections marked "Proposal" are Claude's suggestions, NOT yet approved. Numbers are not balanced.

## Summary
A band of pirates from all over the AoE2 era. Strongest at fast attacks and plunder, plays differently from the traditional civs but keeps the core: villagers, Town Center, Ages, 4 resources, population cap.
No navy in the first beta; the Pirates are completed after the navy is made (see NAVAL_DESIGN.md).

## Ideas decided (by the designer)
1. **No walls and no watch towers.** Replaced by a cheap **Bunker**: archers and gunners hide inside and shoot out with higher damage.
2. **Pirate War Camp** = Barracks + Archery Range combined: trains infantry and archers, later gunners too.
3. **No Stable, no cavalry.**
4. **Siege War Camp** instead of the Siege Workshop: trains only cannons and a few other siege types (see proposals).
5. **A cheap, mobile army system, stronger the more you mass**: full strength only with large numbers.
6. **A technology system different from tradition**; University replaced by the **Brethren Court** (Brethren Council Center, inspired by the Pirates of the Caribbean films).
7. **No Monastery**; replaced by the **Black Market**: trains a **Prison Cart** used to capture low-health enemy targets; on unload the target becomes your soldier.
8. **Wooden Fort** instead of the Castle: cheaper than a Castle, weaker damage, lower health.

## Proposals (not approved)
### Siege (Siege War Camp)
- **Culverin → Cannon → Bombard Cannon**: the main cannon line (more mobile than a normal Bombard Cannon).
- **Powder Keg Cart**: a gunpowder barrel cart that rolls in and explodes, very high damage to buildings, dies after exploding. Fits the plundering style.
- **Swivel Gun Wagon**: a wagon firing short-range grapeshot, counters massed infantry, weak against melee.
- (Later, with a navy) Fire Ship, Cannon Galleon belong to the Dock, not the Siege War Camp.

### Mass mechanic ("Horde")
- Each Pirate soldier of the same group within ~8 blocks adds a few % damage and speed, at most about +25% with ~20 soldiers together.
- Pirate soldiers are cheaper and have less health than equivalents; weak alone, strong in a swarm.
- Must be shown clearly to the player (a small ring or a number in the panel).

### Technology (Brethren Court)
- Not arranged in the traditional "linear upgrade at Blacksmith / University" way.
- Suggestion: each Age opens a pair of "Articles", pick 1 of 2 (not both), creating strategy branches (fast raid / cannon / plunder economy).
- Part of a technology's price is paid in plunder, not only the 4 normal resources.

### Raid economy
- Raiding enemy buildings, villagers, trade carts (and Market / Dock) gives real resources to the Pirates.

### Prison Cart / Black Market
- Captures only targets below about 25% health; small capacity (about 5).
- Unload at the Black Market (or anywhere): villagers become villagers, soldiers become soldiers of the same kind, counting in the Pirates' population.
- Heroes / high-rank unique units cannot be captured (to be decided).

### Bunker
- Cheap (little wood + stone), low health, holds about 5 archers / gunners, +40% damage from inside.
- With no walls and towers, the Bunker is the only defence besides the Wooden Fort.

## Further decisions (21:02, 10/11/2026)
- **Command Center** replaces the Town Center in name / look, works exactly like a Town Center (villagers, +5 population, takes resources, trains villagers, Ages).
- **Victory as normal** (destroy the opponent).

## Pirate War Camp units (designer's description; names and numbers are proposals)
General: cheaper than the traditional lines, mobile, low base damage but strong in mass (Horde), generally low HP / armour.

1. **Basic infantry** (proposed names: Deckhand → Buccaneer → Cutthroat → Reaver): 4 forms, upgraded as normal (Blacksmith / existing technologies). Low base damage, cheaper than the Militia line, a little extra damage to economic units (villagers, trade carts).
2. **Archers** (Pirate Bowman → Pirate Pillager): only one upgrade, stops at Pillager; high damage, low health and armour.
3. **Spearmen** (Boarding Pikeman → Sea Pikeman → Corsair Halberdier): 3 tiers. Low damage but long thrusting reach like the Steppe Lancer, strong in mass, a trash unit (cheap, no gold), still counters cavalry as usual.
4. **Anti-archer javelineers** (Harpooner → Elite Harpooner, 2 tiers): more damage than a normal Skirmisher but less armour and pierce armour.
5. **Gunners**:
   - Age 3 (Castle): **Pistoleer**, a pistol gunner with an aiming rest: slow fire, low damage, very high accuracy.
   - Age 4 (Imperial): **Musketeer**, musket, runs fast, damage like a Rocket Soldier but less armour, a little extra damage to cavalry.

Balance note: damage follows the AoE2 formula (max(1, attack - armour)), so "low damage" units lose almost everything to high armour; the Horde bonus should add to base damage, not after armour.

## Confirmed (21:04)
- Basic infantry: 4 upgrade tiers (Dark → Imperial).
- Javelineers: 2 tiers.
- The Pirates can be played on land maps (the first beta needs no navy).

## Further decisions (21:09)
- **Selling prisoners at the Black Market:** prisoners can be sold for 10% of the unit's value (instead of unloading as soldiers).
- **No cavalry:** the Pirates rely on Harpooners against archers and for chasing.
- **The DLC naval technologies** are kept for the Pirates (applied once there is a navy).
- **Traditional University technologies:** the Pirates keep only **Masonry, Chemistry and Ballistics** (University replaced by the Brethren Court with its own technology system; these three sit in the SAME SYSTEM as the Brethren Court's own technologies and are researched there).

## "Strategic stance" technologies (21:18)
Besides Masonry / Chemistry / Ballistics, the other Brethren Court technologies are **strategic stances**: each pair is two choices "A / B" (understood as pick one, not both; to be confirmed).
- **Castle Age:**
  - Faster wood gathering / Faster food gathering.
  - Faster ships / Stronger ship attack (effective once there is a navy).
- **Imperial Age:**
  - Slightly cheaper units / Faster unit training in the War Camp.
  - Cheaper Battle Bunker that refunds some resources when destroyed / Tougher Battle Bunker with more garrison slots.
- Numbers (proposals, unbalanced): gathering +15%, unit cost -10%, training +25% faster, Bunker -25% cost and 30% refund when destroyed, Bunker +40% health and +2 slots, ships +15% speed / +20% damage.
- Official name of the defensive building: **Battle Bunker**.

## Confirmed (21:19)
- Each "A / B" stance pair is pick one of two.
- Dark Age and Feudal Age have no strategic stances.

## Civ bonuses (CHOSEN 21:25; numbers unbalanced)
1. **Plunder:** killing an enemy villager / trade cart returns 20% of the unit's price; destroying an enemy building returns 10% of its price; killing an enemy soldier returns 5%. A per-minute cap to prevent a "feed the army with plunder" loop.
2. **Horde:** Pirate soldiers of the same owner within 8 blocks get +1% base damage and +0.5% speed per soldier (at most +25% damage, +10% speed at 25). Excluding villagers, heroes and siege.
3. **Sea Legs:** Pirate infantry, spearmen and javelineers move 5% faster; the Pirate War Camp trains 10% faster.
- **Team bonus:** allies' ships 10% cheaper (effective once there is a navy).
- The "Smuggler's Cut" bonus is removed (the Pirates have no Market). Selling prisoners at 10% stays, at the Black Market.
- **Weaknesses (deliberate):** no cavalry, no walls / towers, no Market, low health / armour soldiers, weak alone; Dark and Feudal Age rely mainly on raiding and early mass.

## Consequences of having no Market
- No resource exchange, no trade carts / trading, no tribute (the mod currently requires a Market to open the Diplomacy tribute).
- Missing resources must be made up by raiding (Plunder), selling prisoners (Black Market) and mining.
- **Tribute is given to the Black Market** (decided 21:26): with a Black Market the Diplomacy tribute opens for the Pirates, instead of the Market (technical: Diplomacy's hasMarket condition must accept the Black Market when the civ is the Pirates).

## Pirate navy (Claude's PROPOSAL, 21:28; the designer has firmly decided there is a Cannon Galleon)
Uses the new counter triangle in NAVAL_DESIGN.md (Galley > Hulk, Fire > Galley, Hulk > Fire). The Pirates specialise in small fast hit-and-run ships, few heavy warships.
- The **Dock** is called **Smuggler's Cove**: also the place to sell prisoners for 10% (or only at the Black Market, to be decided).
- **Sloop → Brigantine → Frigate** (instead of the Galley line): faster, cheaper, low armour, short-range volley; strong only in mass (Horde applies to ships).
- **Fire Sloop → Fire Ship → Fast Fire Ship:** like the standard Fire line.
- **Boarding (capturing ships, approved 21:33, needs weaknesses to avoid being overpowered):**
  - Capture an enemy ship below ~20% health; only Pirate melee ships do it, one ship at a time, not on Cannon Galleons / the largest ship / transports carrying troops.
  - Weaknesses (proposal): (1) a ship "boarding" stays still ~4 seconds, does not move or shoot, easy to hit by other ships; (2) long cooldown (~60 seconds) per ship; (3) a captured ship has very low health, loses 50% of the Horde bonus and cannot be upgraded; (4) at most 5 captured ships at once; (5) a ship captured stays with its old owner if the capturing Pirate ship is sunk within 10 seconds.
- **Cannon Galleon (decided):** the main siege ship, long range, high damage to buildings, weak when closed on; unlocked in the Imperial Age with Chemistry. The Pirates have no Catapult Galleon.
- **Transport:** normal Transport Ship (to land Pirate Marauders); pirates favour fast landings.
- **Unique ship:** NOT made (decided 21:33).
- **Wonder:** **Pirate Haven / Tortuga** (proposed name) instead of the standard Wonder.
- DLC naval technologies are kept for the Pirates (decided); the Castle Age stance offers faster / stronger ships.

## To be decided
- Approve / change the Boarding weaknesses and the ship list above.
- Wonder / Dock names and unique units once there is a navy.

## Technical work in the mod (when implementing)
- A civ without a Stable (noticed before for Aztecs / Mayans, not yet supported) and without walls / towers.
- Per-civ replacement buildings (War Camp for Barracks + Archery Range, Siege War Camp, Brethren Court, Black Market, Wooden Fort, Bunker) and per-civ building icons (not supported yet).
- Hiding mechanic: reuse the existing Garrison system, add a damage bonus for soldiers shooting from a building.
- Mass bonus: count soldiers of the same owner within a radius (add a timed attribute modifier, watch performance with many).
- Prison Cart + ownership change: change the entity's owner, diplomacy and population accordingly.
- Raid economy: events for building damage / villager kills that pay resources.
