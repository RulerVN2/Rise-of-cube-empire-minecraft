package com.aoe2mod.game;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * v825: Overworld <-> Nether block conversion table, taken from Reign of Nether (nether/NetherBlocks.java, GPL-3.0).
 * Differs from RoN: ores do NOT convert (they are the match's gold), trees become normal Crimson Stem / Nether Wart Block (no falling / decaying blocks).
 */
public final class NetherBlocks {
    private static final Random RANDOM = new Random();
    private static final Map<Block, Block> FORWARD = new HashMap<>();   // Overworld block -> Nether block
    private static final Map<Block, Block> REVERSE = new HashMap<>();   // Nether block -> first Overworld block in the list
    private static final Map<Block, Block> PLANT_FORWARD = new HashMap<>();
    private static final Map<Block, List<Block>> PLANT_REVERSE = new HashMap<>();

    private NetherBlocks() {}

    private static void map(Block nether, Block... overworld) {
        for (Block o : overworld) FORWARD.put(o, nether);
        REVERSE.putIfAbsent(nether, overworld[0]);
    }

    private static void plant(Block nether, Block... overworld) {
        for (Block o : overworld) PLANT_FORWARD.put(o, nether);
        PLANT_REVERSE.put(nether, List.of(overworld));
    }

    static {
        map(Blocks.LAVA_CAULDRON, Blocks.WATER_CAULDRON, Blocks.POWDER_SNOW_CAULDRON);
        map(Blocks.MAGMA_BLOCK, Blocks.COBBLESTONE);
        map(Blocks.SHROOMLIGHT, Blocks.BEE_NEST);
        map(Blocks.SOUL_SOIL, Blocks.SAND, Blocks.RED_SAND);
        map(Blocks.AIR, Blocks.SNOW);
        map(Blocks.LAVA, Blocks.WATER, Blocks.BUBBLE_COLUMN, Blocks.OBSIDIAN, Blocks.SEAGRASS, Blocks.TALL_SEAGRASS, Blocks.KELP, Blocks.KELP_PLANT);
        map(Blocks.CRIMSON_NYLIUM, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.DIRT_PATH, Blocks.ROOTED_DIRT, Blocks.PODZOL, Blocks.MUD, Blocks.MOSS_BLOCK, Blocks.MYCELIUM);
        map(Blocks.NETHERRACK, Blocks.STONE, Blocks.GRANITE, Blocks.SNOW_BLOCK, Blocks.POWDER_SNOW, Blocks.MOSSY_COBBLESTONE, Blocks.PRISMARINE, Blocks.END_STONE);
        map(Blocks.NETHER_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.END_STONE_BRICKS);
        map(Blocks.CHISELED_NETHER_BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.CHISELED_DEEPSLATE);
        map(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.DEEPSLATE_BRICKS);
        map(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS);
        map(Blocks.RED_NETHER_BRICKS, Blocks.BRICKS, Blocks.MUD_BRICKS);
        map(Blocks.BASALT, Blocks.DIORITE, Blocks.ANDESITE, Blocks.CALCITE);
        map(Blocks.BLACKSTONE, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF);
        map(Blocks.SOUL_SAND, Blocks.GRAVEL, Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.FARMLAND, Blocks.CLAY);
        map(Blocks.CRIMSON_HYPHAE, Blocks.OAK_WOOD, Blocks.BIRCH_WOOD, Blocks.ACACIA_WOOD, Blocks.DARK_OAK_WOOD, Blocks.JUNGLE_WOOD, Blocks.MANGROVE_WOOD, Blocks.SPRUCE_WOOD, Blocks.CHERRY_WOOD);
        map(Blocks.STRIPPED_CRIMSON_HYPHAE, Blocks.STRIPPED_OAK_WOOD, Blocks.STRIPPED_BIRCH_WOOD, Blocks.STRIPPED_ACACIA_WOOD, Blocks.STRIPPED_DARK_OAK_WOOD, Blocks.STRIPPED_JUNGLE_WOOD, Blocks.STRIPPED_MANGROVE_WOOD, Blocks.STRIPPED_SPRUCE_WOOD, Blocks.STRIPPED_CHERRY_WOOD);
        map(Blocks.CRIMSON_STEM, Blocks.OAK_LOG, Blocks.BIRCH_LOG, Blocks.ACACIA_LOG, Blocks.DARK_OAK_LOG, Blocks.JUNGLE_LOG, Blocks.MANGROVE_LOG, Blocks.SPRUCE_LOG, Blocks.CHERRY_LOG);
        map(Blocks.STRIPPED_CRIMSON_STEM, Blocks.STRIPPED_OAK_LOG, Blocks.STRIPPED_BIRCH_LOG, Blocks.STRIPPED_ACACIA_LOG, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.STRIPPED_JUNGLE_LOG, Blocks.STRIPPED_MANGROVE_LOG, Blocks.STRIPPED_SPRUCE_LOG, Blocks.STRIPPED_CHERRY_LOG);
        map(Blocks.NETHER_WART_BLOCK, Blocks.OAK_LEAVES, Blocks.BIRCH_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.CHERRY_LEAVES, Blocks.MANGROVE_LEAVES, Blocks.SPRUCE_LEAVES, Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES);
        // Nether blocks created by old mod versions (warped nylium, warped stem...): still restorable
        REVERSE.putIfAbsent(Blocks.WARPED_NYLIUM, Blocks.GRASS_BLOCK);
        REVERSE.putIfAbsent(Blocks.WARPED_STEM, Blocks.OAK_LOG);
        REVERSE.putIfAbsent(Blocks.WARPED_WART_BLOCK, Blocks.OAK_LEAVES);

        plant(Blocks.CRIMSON_FUNGUS, Blocks.DANDELION, Blocks.SUNFLOWER, Blocks.CORNFLOWER, Blocks.BLUE_ORCHID, Blocks.POPPY, Blocks.PEONY, Blocks.LILAC, Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY,
                Blocks.LILY_OF_THE_VALLEY, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.RED_TULIP, Blocks.PINK_TULIP);
        plant(Blocks.CRIMSON_ROOTS, Blocks.GRASS, Blocks.TALL_GRASS);
        plant(Blocks.WEEPING_VINES_PLANT, Blocks.FERN, Blocks.LARGE_FERN, Blocks.ROSE_BUSH, Blocks.DEAD_BUSH, Blocks.MANGROVE_ROOTS, Blocks.MUDDY_MANGROVE_ROOTS, Blocks.AZALEA, Blocks.FLOWERING_AZALEA, Blocks.SUGAR_CANE, Blocks.CACTUS);
        plant(Blocks.RED_MUSHROOM, Blocks.SWEET_BERRY_BUSH);
        plant(Blocks.NETHER_WART, Blocks.WHEAT, Blocks.CARROTS, Blocks.POTATOES, Blocks.BEETROOTS, Blocks.PUMPKIN_STEM, Blocks.MELON_STEM);
    }

    private static boolean isWalkableMagma(Block b) { return b == com.aoe2mod.registry.ModBlocks.WALKABLE_MAGMA.get(); }

    /** Nether block replacing Overworld block `s` (null = unchanged). Keeps the log axis. */
    @Nullable
    public static BlockState toNether(BlockState s) {
        if (s.isAir()) return null;
        Block to = FORWARD.get(s.getBlock());
        if (to != null) return copyAxis(s, to.defaultBlockState());
        String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(s.getBlock()));
        if (id.contains("concrete_powder")) return Blocks.SOUL_SOIL.defaultBlockState();
        if (id.contains("concrete")) return Blocks.NETHERRACK.defaultBlockState();
        if (id.contains("terracotta") && !id.contains("glazed_terracotta")) return Blocks.NETHERRACK.defaultBlockState();
        if (id.contains("dead") && id.contains("coral_block")) return Blocks.BASALT.defaultBlockState();
        return null;
    }

    /** Overworld block restored for Nether block `s` (null = not a Nether-zone block). Like RoN: obsidian -> water, netherrack -> dirt. */
    @Nullable
    public static BlockState toOverworld(BlockState s) {
        if (s.isAir()) return null;
        Block b = s.getBlock();
        if (b == Blocks.OBSIDIAN) return Blocks.WATER.defaultBlockState();
        if (b == Blocks.NETHERRACK) return Blocks.DIRT.defaultBlockState();
        if (isWalkableMagma(b)) return Blocks.COBBLESTONE.defaultBlockState();
        Block to = REVERSE.get(b);
        if (to == null || to == Blocks.SNOW) return null;
        BlockState out = copyAxis(s, to.defaultBlockState());
        if (out.hasProperty(LeavesBlock.PERSISTENT)) out = out.setValue(LeavesBlock.PERSISTENT, true);   // restored leaves don't decay
        return out;
    }

    /** Nether plants / flowers / crops replacing Overworld plant `s` on a just converted block. */
    @Nullable
    public static BlockState plantToNether(BlockState s) {
        if (s.isAir()) return null;
        Block to = PLANT_FORWARD.get(s.getBlock());
        if (to == null) return null;
        BlockState out = to.defaultBlockState();
        if (to instanceof NetherWartBlock) out = out.setValue(BlockStateProperties.AGE_3, 3);
        return out;
    }

    /** Nether plant on a just restored block -> Overworld plant by RoN's climate (simplified: grass, sometimes flowers). */
    @Nullable
    public static BlockState plantToOverworld(BlockState s) {
        if (s.isAir() || !PLANT_REVERSE.containsKey(s.getBlock())) return null;
        int r = RANDOM.nextInt(100);
        if (r < 10) return Blocks.DANDELION.defaultBlockState();
        return Blocks.GRASS.defaultBlockState();
    }

    /** Nether blocks (zone-made or natural) that can be turned back into Overworld. */
    public static boolean isNetherBlock(BlockState s) {
        Block b = s.getBlock();
        if (b == Blocks.OBSIDIAN || isWalkableMagma(b)) return true;
        String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(b));
        if (id.contains("blackstone") || id.contains("nylium") || id.contains("warped") || id.contains("crimson") || id.contains("nether_brick")) return true;
        return !s.isAir() && REVERSE.containsKey(b);
    }

    private static BlockState copyAxis(BlockState from, BlockState to) {
        if (from.hasProperty(RotatedPillarBlock.AXIS) && to.hasProperty(RotatedPillarBlock.AXIS)) return to.setValue(RotatedPillarBlock.AXIS, from.getValue(RotatedPillarBlock.AXIS));
        return to;
    }
}
