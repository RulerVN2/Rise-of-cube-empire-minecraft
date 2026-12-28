# Stand-in blocks and icons for the fifth faction "The Forgotten | Ancient" (NOT integrated)

Only STORES the assets supplied by the project owner, not applied to the code. There is no fifth faction in the code, so no block or icon is registered. Outside `src/`, not in the jar.

## Contents
- `icons_flat/{16,32,64,128}/`: flat front icons of the 9 buildings (version V2, for the build buttons). `16` is the original pixel size, the larger ones are only scaled by whole pixels.
- `icons_3d/{32,64,128}/`: 3D block icons with a transparent background (version V1), in case the raised block style is wanted.
- `src/main/resources/...`: 9 decorative blocks `*_core`, each with a blockstate, block and item models, 3 textures of 16×16 (front/side/top) and a loot table. Merge them into the repository's `src/` when integrating.
- `ancient_blocks.patch`: registers the 9 blocks in `BlockRegistrar` (same hardness as `deepslate_bricks`, tab Building Blocks) and the English / Vietnamese names in `en_us.json`, `vi_vn.json`. `git apply --check` was run on the `ron-core` branch on the day it was stored: it applies, but it has NOT been applied.
- `IDs.txt`: `/give` commands, HUD texture paths, Java names of the blocks. `MenuBindings.txt`: the lines that assign `this.icon` for the 9 buildings.
- `Vanilla_Icons_1.20.1.zip`: a resource pack to look at them without Forge (paper items shown as blocks, CustomModelData 74201 to 74209).
- `previews/`: previews of the blocks and the menu.
- `pasture_menu.patch` is not stored: it edits `AncientPasture.java`, which does not exist in the repository.

## The nine blocks
Ancient Heart, Ancient Dwelling, Ancient Vault, Ancient Pasture, Silent Barracks, Ancient Factory, Ancient Monastery, Ancient Watchtower, Ancient Fort. The block id is `<name>_core` (for example `ancient_heart_core`).

## Notes
- Checked: every PNG file is a real PNG (a lesson from the `scroll_of_recall` bug), block textures are 16×16, icons have the four right sizes.
- The blocks are "decorative stand-ins": they build nothing and produce no resources. Do not put them into the core cell of a schematic.
- Not compiled or run with Forge. When integrating, try F3+T, placing and breaking each block, both languages.
- Applying the patch adds 9 blocks to every player's registry and creative tab even while the Ancient faction does not exist; this needs the owner's consent. `portraitBlock` must be read after the registry is ready (do not call `RegistryObject.get()` early).
- The faction's signature block is `oxidized_cut_copper` (see `../README.md`); these `*_core` blocks are separate stand-ins for icons and portraits.
