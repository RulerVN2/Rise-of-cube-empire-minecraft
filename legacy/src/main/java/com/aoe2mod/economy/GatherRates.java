package com.aoe2mod.economy;

import com.aoe2mod.block.DepositBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** Harvest table: how much resource players (and later Villagers) get per action. */
public final class GatherRates {
    private GatherRates() {}

    /** v712: harvests per log / ore block (was 1: ran out too fast). Counted in memory, lost on game exit. */
    /** v849: a log holds 5x more (4 -> 20 harvests = 160 wood), an ore block 3x more (3 -> 9 harvests, e.g. 162 gold from gold ore). The amount per harvest and the work time are unchanged. */
    public static final int LOG_HITS = 20, ORE_HITS = 9;
    private static final java.util.Map<Long, Integer> HITS = new java.util.concurrent.ConcurrentHashMap<>();

    public record Gain(ResourceType type, int amount) {}

    /**
     * v793: time of one harvest (ticks) by block type, Reign of Nether pace (about 1.2-2 resources per second per villager; previously 10-100x faster).
     * RoN: wood 15 / 12 s, wheat 4 / 2 s, berries 20 / 5 s, ore 50-120 / 45-60 s. Here: wood 8 / 6 s, ore 12-24 / 10 s, wheat 8 / 4 s.
     */
    public static int workTicks(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof DepositBlock d) return switch (d.kind) { case GOLD -> 200; case STONE -> 160; case BERRIES -> 60; case FISH -> 80; };
        if (state.is(BlockTags.LOGS)) return 120;
        if (b instanceof CropBlock || b instanceof NetherWartBlock) return 80;
        if (b == Blocks.MELON || b == Blocks.PUMPKIN || b == Blocks.CARVED_PUMPKIN) return 160;
        if (b == Blocks.SWEET_BERRY_BUSH) return 60;
        Gain g = forBlock(state);
        if (g != null && g.type() == ResourceType.GOLD) return 200;        // vanilla ores
        return 24;
    }

    /** Vanilla ore blocks (not the mod's deposits) give gold. */
    public static boolean isOre(BlockState state) {
        Gain g = forBlock(state);
        return g != null && g.type() == ResourceType.GOLD && !(state.getBlock() instanceof DepositBlock);
    }

    /** Mine / chop / harvest one block. */
    @Nullable
    public static Gain forBlock(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof DepositBlock d) {
            return state.getValue(DepositBlock.DEPLETED) ? null : new Gain(d.kind.type, d.kind.chunk * 3);
        }
        if (state.is(BlockTags.LOGS)) return new Gain(ResourceType.WOOD, 8);
        if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE) return new Gain(ResourceType.GOLD, 18);
        if (b == Blocks.NETHER_GOLD_ORE) return new Gain(ResourceType.GOLD, 15);
        if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE || b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) {
            return new Gain(ResourceType.GOLD, 22);                       // v441: diamond / emerald give gold too, double normal gold ore (10)
        }
        // v672: coal, iron, redstone (deepslate and lit/unlit too) also give gold
        if (state.is(BlockTags.COAL_ORES)) return new Gain(ResourceType.GOLD, 12);
        if (state.is(BlockTags.IRON_ORES) || state.is(BlockTags.REDSTONE_ORES)) return new Gain(ResourceType.GOLD, 15);
        // v675: like RoN, every ore is minable (copper, lapis, Nether quartz, gilded blackstone, ancient debris) and gives gold
        if (state.is(BlockTags.COPPER_ORES) || state.is(BlockTags.LAPIS_ORES) || b == Blocks.NETHER_QUARTZ_ORE) return new Gain(ResourceType.GOLD, 15);
        if (b == Blocks.GILDED_BLACKSTONE) return new Gain(ResourceType.GOLD, 20);
        if (b == Blocks.ANCIENT_DEBRIS) return new Gain(ResourceType.GOLD, 24);
        if (b == Blocks.RAW_GOLD_BLOCK) return new Gain(ResourceType.GOLD, 30);
        // v548: no more stone resource: stone, copper ore can't be collected
        if (b instanceof CropBlock crop && crop.isMaxAge(state)) return new Gain(ResourceType.FOOD, 8);
        if (b instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= 3) return new Gain(ResourceType.FOOD, 8);
        if (b == Blocks.MELON || b == Blocks.PUMPKIN || b == Blocks.CARVED_PUMPKIN) return new Gain(ResourceType.WOOD, 12);   // v548: pumpkins / melons give wood
        if (b == Blocks.SWEET_BERRY_BUSH && state.getValue(net.minecraft.world.level.block.SweetBerryBushBlock.AGE) >= 2) {
            return new Gain(ResourceType.FOOD, 6);
        }
        return null;
    }

    /** v323: Minecraft pumpkins and melons are a berry patch (like berry bushes): villagers pick, click shows Food, own colour on the minimap. */
    public static boolean isForage(BlockState state) {
        Block b = state.getBlock();
        return b == Blocks.PUMPKIN || b == Blocks.MELON || b == Blocks.CARVED_PUMPKIN;
    }

    /** Kill livestock / game. */
    @Nullable
    public static Gain forKill(EntityType<?> type) {
        for (com.aoe2mod.entity.GameKind kind : com.aoe2mod.entity.GameKind.values()) {
            if (type == com.aoe2mod.registry.ModEntities.GAME.get(kind).get()) return new Gain(ResourceType.FOOD, kind.food);
        }
        if (type == EntityType.COW || type == EntityType.MOOSHROOM) return new Gain(ResourceType.FOOD, 25);
        if (type == EntityType.PIG) return new Gain(ResourceType.FOOD, 20);
        if (type == EntityType.SHEEP || type == EntityType.GOAT) return new Gain(ResourceType.FOOD, 20);
        if (type == EntityType.CHICKEN || type == EntityType.RABBIT) return new Gain(ResourceType.FOOD, 8);
        if (type == EntityType.COD || type == EntityType.SALMON) return new Gain(ResourceType.FOOD, 10);
        return null;
    }

    /**
     * Harvest one block the Villager way: deposits drain the reserve, crops are replanted,
     * others broken. Returns the amount received (null if nothing left).
     */
    @Nullable
    public static Gain harvest(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Gain gain = forBlock(state);
        if (gain == null) return null;
        if (state.getBlock() instanceof DepositBlock) {
            int got = DepositBlock.harvest(level, pos);
            return got > 0 ? new Gain(gain.type(), got) : null;
        }
        if (state.getBlock() instanceof CropBlock crop) level.setBlock(pos, crop.getStateForAge(0), 3);
        else {
            boolean log = state.is(BlockTags.LOGS);
            int hits = log ? LOG_HITS : gain.type() == ResourceType.GOLD ? ORE_HITS : 1;
            if (hits > 1) {                                           // v712: each log / ore block holds several harvests, vanishing only when used up
                long key = pos.asLong();
                int used = HITS.merge(key, 1, Integer::sum);
                if (used < hits) return gain;
                HITS.remove(key);
            }
            level.destroyBlock(pos, false);
            // v479: simple trees like RoN: only the chopped block vanishes (no upper trunk falling)
            if (log && level instanceof net.minecraft.server.level.ServerLevel sl) com.aoe2mod.world.LeafDecay.trigger(sl, pos);   // v481: only clear orphan leaves (no logs within 6 cells) to unblock
        }
        return gain;
    }
}
