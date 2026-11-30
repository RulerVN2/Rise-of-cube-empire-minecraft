package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.civ.CivData;
import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.play.PlayStyle;
import com.aoe2mod.play.PlayStyleData;
import com.aoe2mod.world.ArabiaChunkGenerator;
import com.aoe2mod.world.ArabiaLayout;
import com.aoe2mod.world.ArabiaMapData;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Thế giới Arabia: lần đầu có người vào thì bật RTS, đặt biên map. Từ v122 người chơi vào PHÒNG CHỜ (MatchControl) và chỉ nhận
 * khu xuất phát (Town Center dựng sẵn, 3 dân làng, 1 Scout, 8 cừu, tài nguyên theo cài đặt) khi chủ phòng bấm Start.
 * Thế giới tạo trước v122 giữ cách cũ: đang chơi; người mới vào làm khán giả (chủ phòng xếp chỗ bằng /aoe2 slot).
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class MapEvents {
    private static final int START_VILLAGERS = 3;

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel ow = sp.server.overworld();
        if (!(ow.getChunkSource().getGenerator() instanceof ArabiaChunkGenerator gen)) {
            if (com.aoe2mod.game.MatchControl.custom(sp.server)) {             // Custom map: cùng phòng chờ, không có biên / vị trí cố định
                ArabiaMapData cd = ArabiaMapData.get(sp.server);
                if (!cd.initialized) {
                    cd.initialized = true;
                    cd.setDirty();
                    PlayStyleData.set(sp.server, PlayStyle.RTS);
                }
                com.aoe2mod.game.MatchControl.onArabiaLogin(sp, false);
            }
            return;
        }
        ArabiaLayout layout = gen.layout();
        ArabiaMapData data = ArabiaMapData.get(sp.server);
        boolean wasInitialized = data.initialized;
        if (!data.initialized) {
            data.initialized = true;
            data.setDirty();
            PlayStyleData.set(sp.server, PlayStyle.RTS);
            ow.getWorldBorder().setCenter(0.0D, 0.0D);
            ow.getWorldBorder().setSize(layout.size);
            ow.setDefaultSpawnPos(new BlockPos(layout.startX(0), layout.baseY() + 2, layout.startZ(0)), 0.0F);
        }
        com.aoe2mod.game.MatchControl.onArabiaLogin(sp, wasInitialized);
    }

    /** Phát khu xuất phát `slot` cho người chơi (Town Center, dân, Scout, cừu, tài nguyên) rồi đưa họ tới đó. */
    public static void giveStart(ServerLevel ow, ServerPlayer sp, ArabiaLayout layout, int slot, int resources) {
        try {
            setUpStart(ow, sp, layout, slot, resources);
        } catch (RuntimeException e) {
            LogUtils.getLogger().error("AoE2: failed to set up Arabia start for {}", sp.getName().getString(), e);
        }
        placeAt(ow, sp, layout, slot);
    }

    /** Đứng ở phía tâm map của Town Center ô `slot`, nhìn vào nó; đặt điểm hồi sinh ở đó. */
    public static void placeAt(ServerLevel ow, ServerPlayer sp, ArabiaLayout layout, int slot) {
        int sx = layout.startX(slot), sz = layout.startZ(slot);
        int px = sx, pz = sz + layout.towardCenterZ(slot) * 14;
        ow.getChunk(px >> 4, pz >> 4);
        int py = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, px, pz);
        float yaw = layout.towardCenterZ(slot) > 0 ? 180.0F : 0.0F;
        sp.teleportTo(ow, px + 0.5D, py, pz + 0.5D, yaw, 0.0F);
        sp.setRespawnPosition(ow.dimension(), new BlockPos(px, py, pz), yaw, true, false);
    }

    private static void setUpStart(ServerLevel ow, ServerPlayer sp, ArabiaLayout layout, int slot, int resources) {
        int sx = layout.startX(slot), sz = layout.startZ(slot);
        ow.getChunk(sx >> 4, sz >> 4);
        int y = ow.getHeight(Heightmap.Types.WORLD_SURFACE_WG, sx, sz);
        BlockPos origin = new BlockPos(sx, y, sz);
        Rotation rot = layout.towardCenterZ(slot) > 0 ? Rotation.CLOCKWISE_180 : Rotation.NONE;   // mặt trước hướng về tâm map
        setUpStartAt(ow, sp, origin, rot, resources);
    }

    /** Custom map: người chơi tự chọn chỗ đặt Town Center. Dựng + phát khu xuất phát tại đó, rồi đưa người chơi tới và đặt điểm hồi sinh. */
    public static void foundAt(ServerLevel ow, ServerPlayer sp, BlockPos origin, Rotation rot, int resources) {
        try {
            setUpStartAt(ow, sp, origin, rot, resources);
        } catch (RuntimeException e) {
            LogUtils.getLogger().error("AoE2: failed to found capital for {}", sp.getName().getString(), e);
        }
        int py = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, origin.getX(), origin.getZ() + 8);
        sp.teleportTo(ow, origin.getX() + 0.5D, py, origin.getZ() + 8.5D, 0.0F, 0.0F);
        sp.setRespawnPosition(ow.dimension(), new BlockPos(origin.getX(), py, origin.getZ() + 8), 0.0F, true, false);
    }

    private static void setUpStartAt(ServerLevel ow, ServerPlayer sp, BlockPos origin, Rotation rot, int resources) {
        BuildingPlacement.buildInstantly(ow, origin, Building.TOWN_CENTER, rot, sp.getUUID(), CivData.getColor(sp).ordinal());
        com.aoe2mod.civ.Civ startCiv = CivData.getCiv(sp);
        boolean chinese = startCiv != null && "chinese".equals(startCiv.id);                 // Chinese: +3 dân làng nhưng -200 thức ăn, -50 gỗ
        for (int i = 0; i < START_VILLAGERS + (chinese ? 3 : 0); i++) OwnedBlockEntity.spawnTrained(ow, origin, sp, "villager");
        OwnedBlockEntity.spawnTrained(ow, origin, sp, startCiv != null && "nomad".equals(startCiv.id) ? "mounted_crossbowman" : "knight");                   // như AoE2: mỗi người chơi có 1 Scout Cavalry lúc đầu
        for (ResourceType t : ResourceType.values()) {
            int amount = resources;
            if (chinese && t == ResourceType.FOOD) amount = Math.max(0, resources - 200);
            if (chinese && t == ResourceType.WOOD) amount = Math.max(0, resources - 50);
            ResourceData.set(sp, t, amount);
        }
        clearWildlife(ow, origin);
        spawnStartSheep(ow, sp, origin);
        spawnStartGame(ow, origin);
    }

    /**
     * v350: thú săn quanh khu xuất phát (mọi map, kể cả RoN Arabia): 2 lợn rừng + 3-5 hươu (một hai bầy nhỏ) cách Town Center 20-34 block,
     * cộng 0-2 con lạc ra xa hơn (38-58 block), loại ngẫu nhiên. Tổng tối đa 9 con mỗi người chơi: đủ thịt để mở đầu, không ngập bản đồ.
     */
    private static void spawnStartGame(ServerLevel ow, BlockPos origin) {
        var rnd = ow.random;
        double a0 = rnd.nextDouble() * Math.PI * 2.0D;
        double boarAng = a0 + (rnd.nextDouble() - 0.5D) * 0.6D;
        spawnGameAt(ow, origin, com.aoe2mod.entity.GameKind.BOAR, boarAng, 22.0D + rnd.nextDouble() * 8.0D, 2);
        int herds = 1 + rnd.nextInt(2);
        int deer = 3 + rnd.nextInt(3);
        for (int h = 0; h < herds && deer > 0; h++) {
            int n = h == herds - 1 ? deer : Math.max(1, deer / 2);
            deer -= n;
            spawnGameAt(ow, origin, com.aoe2mod.entity.GameKind.DEER, a0 + Math.PI * (0.45D + 0.7D * h) + rnd.nextDouble() * 0.5D, 20.0D + rnd.nextDouble() * 14.0D, n);
        }
        int extra = rnd.nextInt(3);
        for (int i = 0; i < extra; i++) {
            spawnGameAt(ow, origin, rnd.nextBoolean() ? com.aoe2mod.entity.GameKind.BOAR : com.aoe2mod.entity.GameKind.DEER,
                    rnd.nextDouble() * Math.PI * 2.0D, 38.0D + rnd.nextDouble() * 20.0D, 1);
        }
    }

    /** Đặt `count` con thú săn thành cụm quanh điểm cách `origin` một khoảng `r` theo góc `ang` (bỏ qua ô nước / không đứng được). */
    private static void spawnGameAt(ServerLevel ow, BlockPos origin, com.aoe2mod.entity.GameKind kind, double ang, double r, int count) {
        var type = com.aoe2mod.registry.ModEntities.GAME.get(kind).get();
        int cx = origin.getX() + (int) Math.round(Math.cos(ang) * r), cz = origin.getZ() + (int) Math.round(Math.sin(ang) * r);
        for (int i = 0; i < count; i++) {
            for (int tries = 0; tries < 6; tries++) {
                int x = cx + ow.random.nextInt(7) - 3, z = cz + ow.random.nextInt(7) - 3;
                if (!ow.getWorldBorder().isWithinBounds(new BlockPos(x, 0, z))) continue;
                ow.getChunk(x >> 4, z >> 4);
                int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos at = new BlockPos(x, y, z);
                if (!ow.getBlockState(at.below()).isSolid() || !ow.getFluidState(at).isEmpty() || !ow.getBlockState(at).isAir()) continue;
                var game = type.spawn(ow, at, net.minecraft.world.entity.MobSpawnType.EVENT);
                if (game != null) game.setPersistenceRequired();
                break;
            }
        }
    }

    /** Dọn thú hoang đã sinh sẵn quanh Town Center (chunk mới sinh sau đó bị SpawnEvents chặn). */
    private static void clearWildlife(ServerLevel ow, BlockPos origin) {
        var box = new net.minecraft.world.phys.AABB(origin).inflate(ArabiaLayout.BLEND_R, 40.0D, ArabiaLayout.BLEND_R);
        for (net.minecraft.world.entity.Mob m : ow.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box,
                e -> e instanceof net.minecraft.world.entity.animal.Animal || e instanceof com.aoe2mod.entity.WildGameEntity)) m.discard();
    }

    /** Như AoE2: 8 con cừu quanh Town Center ngay từ đầu (hai cụm bốn con), thuộc về người chơi. */
    private static void spawnStartSheep(ServerLevel ow, ServerPlayer sp, BlockPos origin) {
        spawnStartSheep(ow, sp.getUUID(), CivData.getColor(sp).dye(), origin);
    }

    private static void spawnStartSheep(ServerLevel ow, java.util.UUID owner, net.minecraft.world.item.DyeColor dye, BlockPos origin) {
        for (int i = 0; i < 8; i++) {
            double ang = Math.toRadians(30.0D + (i % 4) * 22.0D + (i / 4) * 180.0D);
            double r = 10.0D + (i % 2) * 1.5D + (i / 4) * 0.5D;
            int x = origin.getX() + (int) Math.round(Math.cos(ang) * r), z = origin.getZ() + (int) Math.round(Math.sin(ang) * r);
            ow.getChunk(x >> 4, z >> 4);
            int y = ow.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos at = new BlockPos(x, y, z);
            if (!ow.getBlockState(at.below()).isSolid() || !ow.getFluidState(at).isEmpty()) continue;
            net.minecraft.world.entity.animal.Sheep sheep = net.minecraft.world.entity.EntityType.SHEEP.spawn(ow, at, net.minecraft.world.entity.MobSpawnType.EVENT);
            if (sheep == null) continue;
            sheep.setColor(dye);
            sheep.setPersistenceRequired();
            sheep.getPersistentData().putUUID(LivestockEvents.OWNER_TAG, owner);
        }
    }

    /** Người chơi máy: khu xuất phát như người chơi (Town Center, dân, lính trinh sát, cừu, thú săn), tài nguyên vào kho chủ ảo. */
    public static void giveStartAi(ServerLevel ow, java.util.UUID owner, ArabiaLayout layout, int slot, int resources) {
        try {
            int sx = layout.startX(slot), sz = layout.startZ(slot);
            ow.getChunk(sx >> 4, sz >> 4);
            int y = ow.getHeight(Heightmap.Types.WORLD_SURFACE_WG, sx, sz);
            BlockPos origin = new BlockPos(sx, y, sz);
            Rotation rot = layout.towardCenterZ(slot) > 0 ? Rotation.CLOCKWISE_180 : Rotation.NONE;
            giveStartAiAt(ow, owner, origin, rot, resources);
        } catch (RuntimeException e) {
            LogUtils.getLogger().error("AoE2: failed to set up AI start for slot {}", slot, e);
        }
    }

    public static void giveStartAiAt(ServerLevel ow, java.util.UUID owner, BlockPos origin, Rotation rot, int resources) {
        net.minecraft.server.MinecraftServer server = ow.getServer();
        com.aoe2mod.civ.PlayerColor color = com.aoe2mod.civ.Owners.color(server, owner);
        BuildingPlacement.buildInstantly(ow, origin, Building.TOWN_CENTER, rot, owner, color.ordinal());
        com.aoe2mod.civ.Civ civ = com.aoe2mod.civ.Owners.civ(server, owner);
        for (int i = 0; i < START_VILLAGERS; i++) OwnedBlockEntity.spawnTrainedFor(ow, origin, owner, "villager", new net.minecraft.world.entity.Mob[1]);
        for (String scout : new String[]{"knight", "mounted_crossbowman", "husk"}) {
            if (civ == null || civ.has(scout)) { OwnedBlockEntity.spawnTrainedFor(ow, origin, owner, scout, new net.minecraft.world.entity.Mob[1]); break; }
        }
        for (ResourceType t : ResourceType.values()) {
            int have = com.aoe2mod.game.Economy.get(server, owner, t);
            com.aoe2mod.game.Economy.add(server, owner, t, resources - have);
        }
        clearWildlife(ow, origin);
        spawnStartSheep(ow, owner, color.dye(), origin);
        spawnStartGame(ow, origin);
    }
}
