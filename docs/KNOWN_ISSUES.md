> This page describes the OLD mod (`legacy/`). For the current version see `BETA_NOTES.md`.

# Rise of Cubic Empire - Known issues (first beta)

Build: see the `[aoe2 vNNN]` line in the log when you enter the RTS camera. Please include it in every report.

## Not in the first beta (planned later)
- **Naval (first steps only, from v414 / v415, untested):** the Dock and the three warship lines (Galley, Fire Galley, Hulk and their upgrades) exist. Fishing Ships were added in v415 (untested). Still missing: Transport Ships, siege ships, the University naval techs, civ naval bonuses and dedicated water maps (Arabia has no water; use a map or custom map with deep water). Ship icons are painted for the existing ships, but the Dock and the naval tech icons are still placeholders. Docs: `docs/NAVAL_DESIGN.md`.
- **Civilizations not playable yet:** Champa, Pirates (design only), and the DLC civs (Vikings, Ethiopians, Aztecs, Mayans...). See `docs/CIV_*.md`.
- **AI bots:** none. Matches need human players (2-4).
- **Limits:** max 4 players per match, max map side 384 blocks.
- **Per-civ building icons:** all civs share the same build-menu icons even when their buildings look different (Asian castle, etc.).
- **Civs without a Stable** (Aztecs, Mayans) are not supported by the build system yet.

## Known problems
- **Ships (v414):** land melee units cannot reach ships and may wait on the shore; ships only sail on water at least 2 blocks deep and 5 blocks wide, so narrow rivers are closed to them. Report any ship that gets stuck, takes damage near land, or stops before its destination.
- **Performance on weak PCs:** the RTS camera preloads the whole map (high render / simulation distance). On a 384 map this can use a lot of memory and lower FPS. Open Esc > "RoCE Settings...", press "Low-end PC preset", or turn off "Preload whole map".
- **Dedicated servers:** map preload only raises distance on integrated servers (single player / Open to LAN). A dedicated server should use a high `view-distance` and `simulation-distance` itself.
- **RTS camera recenter:** the "recenter on the player" action has not been seen working in logs yet; if the camera does not return to your base, drag the minimap.
- **"Order given" text** can overlap the unit info panel at the bottom.
- **Custom map:** only saves from Minecraft 1.18 or newer get a preview image; the preview draws one block per pixel column (rough colours). The save is copied, so a large map needs the disk space twice. If the world does not open by itself after "Create world", pick it in the normal world list.
- **Damage rule changed** (v404): damage vs units = max(1, attack - armor). Matchups have not been balanced with it yet; please report any pair that feels wrong. It can be turned off with `aoe2DamageFormula` in `config/aoe2-common.toml`.
- **Many recent features are untested:** every entry marked `(UNTESTED)` in `TESTING.md` (Chinese castle, Keep roof, smaller HUD, bow / crossbow poses, melee swing trails, settings screen, custom maps).

## How to report
Say: Minecraft + Forge version, build id (`[aoe2 vNNN]`), singleplayer / LAN / server, your civ, what you did, what happened vs what you expected, and attach `logs/latest.log` for crashes.
