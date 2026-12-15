package com.aoe2mod.building;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.OwnedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * v664/v667 (như RoN): Nether xây Portal trơn (mẫu "Nether Portal Plain" của F3deMatt25 bản trung tính) rồi chọn biến nó thành Military Portal
 * (viền gỗ crimson) hoặc Civilian Portal (viền gỗ warped). Lõi, chủ và vùng Nether đổi ngay; phần gỗ "mọc" dần trên nền trơn trong khoảng 3 giây.
 */
public final class PortalTransform {
    private PortalTransform() {}

    public static boolean target(Building to) { return to == Building.PORTAL_MILITARY || to == Building.PORTAL_BLUE; }

    /** Giá biến đổi (gỗ, vàng) = giá công trình đích trừ giá Portal trơn. */
    public static int woodCost(Building to) { return Math.max(0, to.wood - Building.PORTAL_BASIC.wood); }
    public static int goldCost(Building to) { return Math.max(0, to.gold - Building.PORTAL_BASIC.gold); }

    private record Place(BlockPos pos, BlockState state) {}
    private static final class Growth {
        final ServerLevel level; final BlockPos core; final Block coreBlock; final List<Place> todo; int next;
        Growth(ServerLevel level, BlockPos core, Block coreBlock, List<Place> todo) { this.level = level; this.core = core; this.coreBlock = coreBlock; this.todo = todo; }
    }
    private static final List<Growth> GROWING = new ArrayList<>();
    static final int GROW_TICKS = 60;

    /** null nếu thành công; ngược lại là mã lỗi ("bad", "nores"). */
    public static String apply(ServerLevel level, BlockPos core, UUID owner, Building to) {
        if (!target(to) || !(level.getBlockEntity(core) instanceof OwnedBlockEntity be) || be.getBuilding() != Building.PORTAL_BASIC
                || owner == null || !owner.equals(be.getOwner())) return "bad";
        if (!com.aoe2mod.game.Economy.spend(level.getServer(), owner, 0, woodCost(to), goldCost(to), 0)) return "nores";
        Rotation rot = be.getBuildingRot();
        int color = com.aoe2mod.civ.Owners.color(level.getServer(), owner).ordinal();
        com.aoe2mod.game.NetherZone.retarget(level.getServer(), core, to);           // trước khi đổi lõi: vùng không bị coi là đã mất cổng
        level.setBlock(core, Blocks.AIR.defaultBlockState(), 3);                       // gỡ lõi cũ: bỏ chỗ ở và barrier của Portal trơn
        BuildingPlacement.buildInstantly(level, core, to, rot, owner, color, false);   // lõi mới, chủ, hitbox; khối mẫu đặt dần bên dưới
        // khác biệt giữa nền trơn đang có và mẫu đích: ô cần đặt khối gỗ / đá, ô trơn thừa thì thành barrier (vẫn kín như hitbox)
        BuildingTemplate t = BuildingTemplate.get(level.getServer(), to, BuildingTemplate.variantOf(level.getServer(), owner));
        java.util.Map<BlockPos, BlockState> want = new java.util.HashMap<>();
        for (BuildingTemplate.Entry e : t.entries) {
            if (e.x() == to.width / 2 && e.y() == 0 && e.z() == to.depth / 2) continue;
            want.put(BuildingPlacement.worldPos(core, to, e.x(), e.y(), e.z(), rot), com.aoe2mod.civ.PlayerColor.byOrdinal(color).recolor(e.state()).rotate(rot));
        }
        List<Place> todo = new ArrayList<>();
        for (int lx = 0; lx < to.width; lx++)
            for (int ly = 0; ly < to.height; ly++)
                for (int lz = 0; lz < to.depth; lz++) {
                    BlockPos p = BuildingPlacement.worldPos(core, to, lx, ly, lz, rot);
                    if (p.equals(core)) continue;
                    BlockState cur = level.getBlockState(p), w = want.get(p);
                    if (w != null && !cur.equals(w)) todo.add(new Place(p, w));
                    else if (w == null && !cur.isAir() && !cur.is(Blocks.BARRIER)) todo.add(new Place(p, Blocks.BARRIER.defaultBlockState()));
                }
        todo.sort(java.util.Comparator.comparingInt((Place pl) -> pl.pos().getY()).thenComparingInt(pl -> Math.floorMod(pl.pos().hashCode() * 31, 97)));
        GROWING.add(new Growth(level, core.immutable(), level.getBlockState(core).getBlock(), todo));
        level.playSound(null, core, SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.6F, 1.4F);
        org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] portal at {} transforming into {} (owner {}), {} blocks to grow", Aoe2Mod.BUILD, core, to.id, owner, todo.size());
        return null;
    }

    /** Đặt hết phần còn lại ngay (test / khi vùng chưa nạp). */
    public static void finishAll() { for (Growth g : GROWING) step(g, Integer.MAX_VALUE); GROWING.clear(); }

    private static boolean step(Growth g, int n) {
        if (!g.level.hasChunkAt(g.core) || g.level.getBlockState(g.core).getBlock() != g.coreBlock) return true;   // cổng bị phá giữa chừng: thôi
        for (int i = 0; i < n && g.next < g.todo.size(); i++, g.next++) {
            Place pl = g.todo.get(g.next);
            g.level.setBlock(pl.pos(), pl.state(), 2 | 16);
            if (i == 0 && !pl.state().is(Blocks.BARRIER) && g.level.random.nextInt(3) == 0)
                g.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIMSON_SPORE, pl.pos().getX() + 0.5D, pl.pos().getY() + 0.5D, pl.pos().getZ() + 0.5D, 4, 0.3D, 0.3D, 0.3D, 0.0D);
        }
        return g.next >= g.todo.size();
    }

    @Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
    public static class Events {
        @SubscribeEvent
        public static void onTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || GROWING.isEmpty()) return;
            GROWING.removeIf(g -> step(g, Math.max(1, (g.todo.size() + GROW_TICKS - 1) / GROW_TICKS)));
        }
    }
}
