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

/** Bảng thu hoạch: người chơi (và sau này Villager) nhận bao nhiêu tài nguyên cho mỗi hành động. */
public final class GatherRates {
    private GatherRates() {}

    /** v712: số lượt thu hoạch mỗi khúc gỗ / khối quặng (trước đây 1: hết quá nhanh). Đếm trong bộ nhớ, mất khi tắt game. */
    /** v849: a log holds 5x more (4 -> 20 harvests = 160 wood), an ore block 3x more (3 -> 9 harvests, e.g. 162 gold from gold ore). The amount per harvest and the work time are unchanged. */
    public static final int LOG_HITS = 20, ORE_HITS = 9;
    private static final java.util.Map<Long, Integer> HITS = new java.util.concurrent.ConcurrentHashMap<>();

    public record Gain(ResourceType type, int amount) {}

    /**
     * v793: thời gian một lượt thu hoạch (tick) theo loại khối, nhịp Reign of Nether (khoảng 1,2-2 tài nguyên mỗi giây mỗi dân; trước đây 10-100 lần nhanh hơn).
     * RoN: gỗ 15 / 12 giây, lúa 4 / 2 giây, quả 20 / 5 giây, quặng 50-120 / 45-60 giây. Ở đây: gỗ 8 / 6 giây, quặng 12-24 / 10 giây, lúa 8 / 4 giây.
     */
    public static int workTicks(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof DepositBlock d) return switch (d.kind) { case GOLD -> 200; case STONE -> 160; case BERRIES -> 60; case FISH -> 80; };
        if (state.is(BlockTags.LOGS)) return 120;
        if (b instanceof CropBlock || b instanceof NetherWartBlock) return 80;
        if (b == Blocks.MELON || b == Blocks.PUMPKIN || b == Blocks.CARVED_PUMPKIN) return 160;
        if (b == Blocks.SWEET_BERRY_BUSH) return 60;
        Gain g = forBlock(state);
        if (g != null && g.type() == ResourceType.GOLD) return 200;        // quặng vanilla
        return 24;
    }

    /** Khối quặng vanilla (không phải bãi tài nguyên của mod) cho vàng. */
    public static boolean isOre(BlockState state) {
        Gain g = forBlock(state);
        return g != null && g.type() == ResourceType.GOLD && !(state.getBlock() instanceof DepositBlock);
    }

    /** Đào / chặt / thu hoạch một block. */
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
            return new Gain(ResourceType.GOLD, 22);                       // v441: kim cương / ngọc lục bảo cũng cho vàng, gấp đôi quặng vàng thường (10)
        }
        // v672: than, sắt, đá đỏ (cả bản deepslate, redstone sáng/tắt) cũng cho vàng
        if (state.is(BlockTags.COAL_ORES)) return new Gain(ResourceType.GOLD, 12);
        if (state.is(BlockTags.IRON_ORES) || state.is(BlockTags.REDSTONE_ORES)) return new Gain(ResourceType.GOLD, 15);
        // v675: như RoN, mọi loại quặng đều đào được (đồng, lapis, thạch anh Nether, gilded blackstone, ancient debris) và cho vàng
        if (state.is(BlockTags.COPPER_ORES) || state.is(BlockTags.LAPIS_ORES) || b == Blocks.NETHER_QUARTZ_ORE) return new Gain(ResourceType.GOLD, 15);
        if (b == Blocks.GILDED_BLACKSTONE) return new Gain(ResourceType.GOLD, 20);
        if (b == Blocks.ANCIENT_DEBRIS) return new Gain(ResourceType.GOLD, 24);
        if (b == Blocks.RAW_GOLD_BLOCK) return new Gain(ResourceType.GOLD, 30);
        // v548: không còn tài nguyên đá: đá, quặng đồng không thu được nữa
        if (b instanceof CropBlock crop && crop.isMaxAge(state)) return new Gain(ResourceType.FOOD, 8);
        if (b instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= 3) return new Gain(ResourceType.FOOD, 8);
        if (b == Blocks.MELON || b == Blocks.PUMPKIN || b == Blocks.CARVED_PUMPKIN) return new Gain(ResourceType.WOOD, 12);   // v548: bí ngô / dưa cho gỗ
        if (b == Blocks.SWEET_BERRY_BUSH && state.getValue(net.minecraft.world.level.block.SweetBerryBushBlock.AGE) >= 2) {
            return new Gain(ResourceType.FOOD, 6);
        }
        return null;
    }

    /** v323: bí ngô và dưa hấu của Minecraft là một bãi quả (như bụi berry): dân làng hái, bấm xem được lượng Food, hiện màu riêng trên minimap. */
    public static boolean isForage(BlockState state) {
        Block b = state.getBlock();
        return b == Blocks.PUMPKIN || b == Blocks.MELON || b == Blocks.CARVED_PUMPKIN;
    }

    /** Giết động vật nuôi / thú săn. */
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
     * Thu hoạch một block theo cách của Villager: bãi tài nguyên thì lấy dần trữ lượng, cây trồng thì trồng lại,
     * còn lại thì phá. Trả về lượng thực nhận (null nếu không còn gì).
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
            if (hits > 1) {                                           // v712: mỗi khúc gỗ / khối quặng chứa nhiều lượt thu hoạch, hết lượt mới biến mất
                long key = pos.asLong();
                int used = HITS.merge(key, 1, Integer::sum);
                if (used < hits) return gain;
                HITS.remove(key);
            }
            level.destroyBlock(pos, false);
            // v479: cây đơn giản như RoN: chặt khối nào thì chỉ khối đó biến mất (không đổ thân trên)
            if (log && level instanceof net.minecraft.server.level.ServerLevel sl) com.aoe2mod.world.LeafDecay.trigger(sl, pos);   // v481: chỉ dọn lá mồ côi (không còn thân gỗ nào trong 6 ô) cho đỡ vướng
        }
        return gain;
    }
}
