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

    public record Gain(ResourceType type, int amount) {}

    /** Đào / chặt / thu hoạch một block. */
    @Nullable
    public static Gain forBlock(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof DepositBlock d) {
            return state.getValue(DepositBlock.DEPLETED) ? null : new Gain(d.kind.type, d.kind.chunk);
        }
        if (state.is(BlockTags.LOGS)) return new Gain(ResourceType.WOOD, 5);
        if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE) return new Gain(ResourceType.GOLD, 10);
        if (b == Blocks.NETHER_GOLD_ORE) return new Gain(ResourceType.GOLD, 6);
        if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE || b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) {
            return new Gain(ResourceType.GOLD, 20);                       // v441: kim cương / ngọc lục bảo cũng cho vàng, gấp đôi quặng vàng thường (10)
        }
        if (b == Blocks.RAW_GOLD_BLOCK) return new Gain(ResourceType.GOLD, 40);
        if (b == Blocks.STONE || b == Blocks.DEEPSLATE || b == Blocks.COBBLESTONE
                || b == Blocks.ANDESITE || b == Blocks.DIORITE || b == Blocks.GRANITE
                || b == Blocks.TUFF || b == Blocks.SANDSTONE || b == Blocks.BLACKSTONE) return new Gain(ResourceType.STONE, 2);
        if (b == Blocks.COPPER_ORE || b == Blocks.DEEPSLATE_COPPER_ORE) return new Gain(ResourceType.STONE, 6);
        if (b instanceof CropBlock crop && crop.isMaxAge(state)) return new Gain(ResourceType.FOOD, 8);
        if (b instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) >= 3) return new Gain(ResourceType.FOOD, 8);
        if (b == Blocks.MELON || b == Blocks.PUMPKIN || b == Blocks.CARVED_PUMPKIN) return new Gain(ResourceType.FOOD, 12);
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
            level.destroyBlock(pos, false);
            if (log) com.aoe2mod.world.ForestHalo.release(level, pos);
            if (log && level instanceof net.minecraft.server.level.ServerLevel sl) { com.aoe2mod.world.TreeFelling.fell(sl, pos); com.aoe2mod.world.LeafDecay.trigger(sl, pos); }   // thân trên đổ xuống như RoN           // chặt xong thì lớp lá quanh gốc cũng được dọn
        }
        return gain;
    }
}
