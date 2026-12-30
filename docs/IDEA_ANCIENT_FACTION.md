# Future idea: fifth faction "The Forgotten | Ancient"

**Update 2026-12-30:** the eleven buildings and twelve units are now in the game, in the sandbox only (see `TESTING.md`). Still missing: the lobby, unit unlock order, Soul Forge upgrades, balance, the Warden and Sculk Catalyst move. The text below is the older record.

**Status (when written): ONLY AN IDEA KEPT FOR LATER, not made.** This faction is not in the code of `ron-core` (which has Villager, Illager, The Horde, Nether). No units, official names or rules yet. Only building blueprints and a set of display assets exist.

## Available (all only archived, not in the jar)
- **9 buildings** (Sponge schematics, Minecraft 1.20.1), supplied by the project owner: Ancient Heart, Ancient Dwelling, Ancient Vault, Ancient Pasture, Silent Barracks, Ancient Factory, Ancient Monastery, Ancient Watchtower, Ancient Fort. In `custom_buildings/ancient/` (its README lists sizes and purposes; Silent Barracks is in `custom_buildings/`).
- **The faction's signature block (decided): `oxidized_cut_copper`.** No faction uses it. Suggested secondary blocks: `ochre_froglight`, `verdant_froglight`. Avoid deepslate, `dark_prismarine` and sculk, because The Horde uses them (see `docs/FACTION_BLOCKS.md`).
- **Icons and stand-in blocks** in `custom_buildings/ancient/blocks_and_icons/`: 9 decorative blocks `*_core` (model, texture, loot table), flat icons (build buttons) and 3D icons, the registration patch `ancient_blocks.patch`. Convention: stand-in icons and portrait blocks are for display only; do NOT use stand-in starting blocks (a starting block is always a real block that matches the bottom layer of the schematic).
- **Pasture:** an idea of its own, see `docs/IDEA_PASTURE.md` (animals stand still, only the owner can kill them; feasibility tested with a GameTest, the test code `roce/PastureAnimals` is still in the code but has no effect).
- **Navy:** an idea of its own, see `docs/IDEA_NAVAL.md`. Which factions get a navy is not decided.

## Open decisions
- When to apply `ancient_blocks.patch` (it adds 9 blocks to every player's registry and creative tab, even while the faction does not exist).
- Units, building names (to be added to `docs/BUILDING_NAMES.md`), resources, which building unlocks which.
- Real starting blocks for each building: the bottom layer is `polished_deepslate` almost everywhere (`deepslate_tiles` for the Watchtower), the same as The Horde; changing that means editing the schematics, only if the owner clearly asks for it.
- Main menu background, mob head icons for the units, registration in `Factions.java`, and the other steps in "Adding a new faction" of `docs/FACTION_BLOCKS.md`.
- Whether the faction gets a navy and a Pasture.

## Notes
- Do not mix this up with `docs/CIV_*.md` and `docs/NAVAL_*.md`: those are documents of the old mod (`legacy/`).
- Nothing here has been play tested.

## Unit art, pack "Ancient Complete V4" (received, not integrated)
Sources are kept in `tools/art_packs/ancient/` (not in the jar). The pack is art only: no entity, combat, AI or building code. Its notes give the clips and release ticks.

| Unit | Intended mechanic (from the pack's notes) | Conversion check with `tools/gen_bbmodel_entity.py` |
|---|---|---|
| Peasant | worker, `work` clip; Ancient Heart | converts |
| Dark Footman | axe and shield, hit at about 0.65 s | converts |
| Shield Archer | arrow leaves at tick 15 | converts |
| Immortal | a button swaps spear and bow (16 ticks); thrust tick 8, shot tick 15 | converts; pixel size very uneven |
| Cataphract | cavalry, gallop and guard clips | FAILS: 5 mesh parts, the converter reads cubes only |
| Plague Doctor | poisons an enemy (tick 11), throws a heal flask at a wounded ally (tick 12) | converts |
| Organ Ballista | 7 bolts at once at tick 10 of 40 | converts; pixel size uneven |
| Demolisher | stone released at tick 16 of a 2.8 s swing | converts; pixel size uneven |
| Storm Roc | flying rider, throws a mace down at tick 15 | converts; pixel size uneven |
| Flamethrower | flame jet from 0.25 s to 1.45 s; Ancient Factory | converts |
| Gladiator | two axes: alternating hits, and a two-handed slam | converts |
| Dark Sheep | the Pasture's animal (idle, walk, graze) | converts |

Credits: only the Plague Doctor states its base (Beakmask Plague Doctor by @yair, CC BY 4.0). The notes also name third-party bases without a source or licence (bow, mace by Sapixcraft, iron golem, shield, spear, diamond axe). These need their sources before a release.

## Decisions by the owner
- Done in the sandbox (prototype): the Peasant and the Pasture (300 wood). Still missing for them: a storage building.
- The Pasture: its animal is the Dark Sheep, which stands still; 2 workers per Pasture slaughter it for food; it costs more than a normal Farm (a normal Farm is 150 wood).
- The Warden and the Sculk Catalyst belong to the Ancient faction. Not applied yet: in the code The Horde still builds the Sculk Catalyst (night source, 12 population, needed for its market upgrade), and the Warden is still in its survival waves.

