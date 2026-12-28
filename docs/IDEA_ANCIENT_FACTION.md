# Future idea: fifth faction "The Forgotten | Ancient"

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
