# RoN Arabia import

Source: the fan-made world "[Tribute] RoN Arabia" (Rise of Nations style Arabia map; the author allowed free use).
Not included in the repo (26 MB); unzip it as `tools/ron_import/x/` then run, from `tools/ron_import`:

    pip install nbtlib scipy numpy pillow
    python3 scan.py          # region files -> cols.pkl
    python3 bake.py cols.pkl # -> src/main/resources/data/aoe2/maps/ron_arabia.bin

The baked file is what the mod reads (world/RonMap.java). The map is selected by generator size 304 (preset aoe2:ron_arabia).
Changes made while adapting: re-centred on 0, 70-high rim raised to 72, steps smoothed to 1 block, gold (22 mines) and iron (8 mines) turned into the mod's
Gold / Stone deposit shapes, pumpkin patches (8, 6x6x2) kept as vanilla pumpkins (they count as berry patches), spruce forests kept and ringed with low leaves
(ForestHalo) so they block paths like the procedural Arabia.
