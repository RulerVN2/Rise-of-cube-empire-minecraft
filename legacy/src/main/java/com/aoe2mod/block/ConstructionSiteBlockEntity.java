package com.aoe2mod.block;

import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingExits;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.building.BuildingTemplate;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.registry.ModBlocks;
import com.aoe2mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * Construction site state. Every 10 ticks: if a player stands in the footprint, wait (other mobs are pushed out after 3 seconds);
 * when clear, build one layer every Building.layerTicks ticks. After 5 minutes of waiting, cancel and refund.
 */
public class ConstructionSiteBlockEntity extends BlockEntity {
    private static final int TIMEOUT_TICKS = 6000;

    private String buildingId = "";
    private String variant = "";          // architecture set by the owner's civ at placement ("" = common template, "asia")
    private int rotation;
    @Nullable
    private UUID owner;
    private boolean paid;
    private int color;
    private int layer;
    private int buildTimer;
    private int waited;
    private int gen = -1;              // match generation (MatchControl)
    private boolean finished;
    private boolean needBuilders;      // RTS: only builds while villagers stand beside it
    private int builders;              // number of workers working (updated every 10 ticks)

    public ConstructionSiteBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SITE.get(), pos, state);
    }

    public void start(Building b, Rotation r, @Nullable UUID owner, boolean paid, int color) {
        this.color = color;
        this.buildingId = b.id;
        this.rotation = r.ordinal();
        this.owner = owner;
        this.paid = paid;
        if (level instanceof ServerLevel sl) {                       // like RoN: the foundation appears at placement, upper layers rise as workers work
            this.variant = BuildingTemplate.variantOf(sl.getServer(), owner);
            BuildingTemplate t = BuildingTemplate.get(sl.getServer(), b, variant);
            for (BuildingTemplate.Entry e : t.entries) {
                if (e.y() != -1) continue;
                sl.setBlock(BuildingPlacement.worldPos(worldPosition, b, variant, e.x(), e.y(), e.z(), r),
                        com.aoe2mod.civ.PlayerColor.byOrdinal(color).recolor(e.state()).rotate(r), 3);
            }
        }
        setChanged();
        syncToClients();
    }

    public boolean isFinished() { return finished; }

    /** v751: the owner's architecture set at placement (decides the frame). */
    public String variant() { return variant; }

    @Nullable public UUID getOwner() { return owner; }

    public boolean needsBuilders() { return needBuilders; }

    public void setNeedBuilders(boolean v) { needBuilders = v; setChanged(); }

    /** Area (box) of the building under construction. */
    public AABB area() {
        Building b = building();
        return b == null ? new AABB(worldPosition) : BuildingPlacement.footprint(worldPosition, b, variant, rot());
    }

    /** Largest half side of the footprint (for workers standing at the edge). */
    public int half() {
        Building b = building();
        return b == null ? 2 : BuildingExits.half(b, variant);
    }

    /** Progress 0..1 by layers built. */
    public float progress() {
        Building b = building();
        return b == null ? 0F : Math.min(1F, (layer + buildTimer / (float) Math.max(1, b.layerTicks)) / (float) b.h(variant));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            AreaRegistry.addSite(level, worldPosition);
            com.aoe2mod.network.HitboxSync.markDirty(level);
            if (owner != null && com.aoe2mod.game.MatchControl.isStale(level, gen)) com.aoe2mod.game.MatchControl.queueStale(level, worldPosition);
            else if (gen < 0) { gen = com.aoe2mod.game.MatchControl.generation(level); setChanged(); }
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) {
            AreaRegistry.removeSite(level, worldPosition);
            com.aoe2mod.network.HitboxSync.markDirty(level);
        }
    }

    /** Number of the owner's villagers working at this site. */
    private int countBuilders(ServerLevel sl) {
        if (owner == null) return 0;
        int n = 0;
        AABB search = area().inflate(6.0D, 6.0D, 6.0D);
        for (VillagerUnit v : sl.getEntitiesOfClass(VillagerUnit.class, search.inflate(2.0D), e -> e.isAlive() && (e.isBuildingNow() || e.getActivity() == VillagerUnit.ACT_BUILDING))) {
            BlockPos site = v.getBuildSite();
            if (site != null && site.equals(worldPosition) && owner.equals(v.getOwnerUUID().orElse(null))) n++;
        }
        for (com.aoe2mod.entity.AoeUnitEntity u : sl.getEntitiesOfClass(com.aoe2mod.entity.AoeUnitEntity.class, search.inflate(2.0D), x -> x.isAlive() && x.isEngineer() && x.isBuildingNow())) {
            BlockPos site = u.getBuildSite();
            if (site != null && site.equals(worldPosition) && owner.equals(u.getOwnerUUID().orElse(null))) n++;     // The War Engineer is also a worker (walls only)
        }
        return n;
    }

    /** The owner's workers ordered to build this site: standing in the foundation doesn't block either. */
    private boolean isOwnBuilder(LivingEntity e) {
        if (e instanceof com.aoe2mod.entity.AoeUnitEntity u && u.isEngineer()) return u.getBuildSite() != null && u.getBuildSite().equals(worldPosition);
        return e instanceof VillagerUnit v && v.getBuildSite() != null && v.getBuildSite().equals(worldPosition);
    }

    @Nullable
    public Building building() { return Building.byId(buildingId); }

    private Rotation rot() { return Rotation.values()[Math.floorMod(rotation, 4)]; }

    public Rotation rotation() { return rot(); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ConstructionSiteBlockEntity be) {
        if (be.finished || !(level instanceof ServerLevel sl) || level.getGameTime() % 10 != 0) return;
        Building b = be.building();
        if (b == null) return;
        Rotation r = be.rot();
        AABB box = BuildingPlacement.footprint(pos, b, be.variant, r);
        List<LivingEntity> inside = level.getEntitiesOfClass(LivingEntity.class, box.inflate(0.05), e -> !e.isSpectator() && !be.isOwnBuilder(e));
        boolean playerInside = false;
        if (com.aoe2mod.play.PlayStyleData.current(level) == com.aoe2mod.play.PlayStyle.RTS) {
            // RTS: the player's body is moved to the camera spot (RtsRecenter), often right on the foundation; the player cannot "step out" themself so
            // don't stall the site waiting for them: move the body to the nearest edge and treat it as nobody there (otherwise the building stalls until the camera is > 40 blocks away)
            for (java.util.Iterator<LivingEntity> it = inside.iterator(); it.hasNext(); ) {
                LivingEntity e = it.next();
                if (!(e instanceof Player)) continue;
                double[] to = outside(sl, box, e);
                e.teleportTo(to[0], to[1], to[2]);
                it.remove();
            }
        }
        for (LivingEntity e : inside) {
            if (e instanceof Player) playerInside = true;
        }
        if (!inside.isEmpty()) {
            be.waited += 10;
            if (playerInside && be.waited % 100 == 10) be.tell("message.aoe2.building.waiting");
            // animals / soldiers / villagers move off the foundation: walk to the nearest edge, pushed out if still stuck after 2 seconds
            for (LivingEntity e : inside) {
                if (e instanceof Player) continue;
                double[] to = outside(sl, box, e);
                double nx = to[0], ny = to[1], nz = to[2];
                if (be.waited >= 30 || !(e instanceof net.minecraft.world.entity.Mob mob)) {
                    e.teleportTo(nx, ny, nz);
                } else {
                    mob.getNavigation().moveTo(nx, ny, nz, 1.4D);
                }
            }
            if (be.waited >= TIMEOUT_TICKS) be.cancel(true);
            return;
        }
        be.waited = 0;
        boolean aegis = com.aoe2mod.tech.CheatData.aegis(level);
        int speed = aegis ? Math.max(1, b.layerTicks) : com.aoe2mod.tech.CheatData.speed(level);   // aegis: each check is enough to finish one layer
        if (be.needBuilders && !aegis) {
            be.builders = be.countBuilders(sl);
            if (be.builders == 0) {
                if (level.getGameTime() % 100 == 0) be.tell("message.aoe2.building.need_builders");
                return;                                                // no worker yet: the site stands still
            }
            // more workers build faster (RTS style: 2 workers ~1.6x, 4 workers ~2.6x)
            speed = Math.max(1, Math.round(speed * (float) Math.pow(be.builders, 0.7D)));
        }
        int step = 10 * speed;
        sl.sendParticles(ParticleTypes.POOF, box.getCenter().x, pos.getY() + be.layer + 0.4D, box.getCenter().z, 3,
                box.getXsize() * 0.35D, 0.25D, box.getZsize() * 0.35D, 0.01D);        // construction dust floating at the layer being built
        be.buildTimer += step;
        if (be.buildTimer < b.layerTicks) return;
        be.buildTimer = 0;
        if (be.layer == 0) BuildingPlacement.fillBase(level, pos, b, be.variant, r);
        if (be.layer >= b.h(be.variant)) {
            be.finish(sl, b);
            return;
        }
        BuildingTemplate t = BuildingTemplate.get(sl.getServer(), b, be.variant);
        int placed = 0;
        BlockState first = null;
        for (BuildingTemplate.Entry e : t.entries) {
            if (e.y() != be.layer && !(be.layer == 0 && e.y() == -1)) continue;   // the base layer (y=-1) is built together with layer 0
            if (e.x() == b.w(be.variant) / 2 && e.y() == 0 && e.z() == b.d(be.variant) / 2) continue;   // core cell
            BlockPos wp = BuildingPlacement.worldPos(pos, b, be.variant, e.x(), e.y(), e.z(), r);
            BlockState placedState = com.aoe2mod.civ.PlayerColor.byOrdinal(be.color).recolor(e.state()).rotate(r);
            level.setBlock(wp, placedState, 3);
            if (!placedState.isAir()) {
                if (first == null) first = placedState;
                if (placed++ % 4 == 0 && placed < 90)                               // every few blocks: bits of material fly up on placing
                    sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, placedState),
                            wp.getX() + 0.5D, wp.getY() + 0.6D, wp.getZ() + 0.5D, 2, 0.3D, 0.3D, 0.3D, 0.05D);
            }
        }
        sl.sendParticles(ParticleTypes.CLOUD, box.getCenter().x, pos.getY() + be.layer + 0.3D, box.getCenter().z, 12,
                box.getXsize() * 0.45D, 0.15D, box.getZsize() * 0.45D, 0.02D);      // a ring of dust sweeps out when a layer is finished
        net.minecraft.world.level.block.SoundType st = first != null ? first.getSoundType() : null;
        level.playSound(null, pos, st != null ? st.getPlaceSound() : SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.9F);
        be.layer++;
        com.aoe2mod.network.HitboxSync.markDirty(level);                          // v840: foundation progress shown in the HUD
        be.setChanged();
        if (aegis && !be.finished) serverTick(level, pos, state, be);     // aegis: build all remaining layers in one go
    }

    /** A point 2 blocks outside the nearest edge of the foundation (x, ground y, z), to move an entity off the foundation. */
    private static double[] outside(ServerLevel sl, AABB box, LivingEntity e) {
        double dxl = e.getX() - box.minX, dxr = box.maxX - e.getX(), dzl = e.getZ() - box.minZ, dzr = box.maxZ - e.getZ();
        double m = Math.min(Math.min(dxl, dxr), Math.min(dzl, dzr));
        double nx = e.getX(), nz = e.getZ();
        if (m == dxl) nx = box.minX - 2.0D; else if (m == dxr) nx = box.maxX + 2.0D;
        else if (m == dzl) nz = box.minZ - 2.0D; else nz = box.maxZ + 2.0D;
        int ny = sl.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(nx), (int) Math.floor(nz));
        return new double[]{nx, ny, nz};
    }

    /** Blocked (something standing in the foundation) at the last check. */
    public boolean isBlocked() { return waited > 0; }

    /** Debug (AI / test): state of the construction site. */
    public String debug() { return building() + " layer " + layer + " timer " + buildTimer + " builders " + builders + " waited " + waited + " need " + needBuilders + " fin " + finished; }

    /** v817 (like RoN IronGolemBuilding.onBuilt): when finished the building vanishes and an Iron Golem appears there for the builder. */
    private void finishGolem(ServerLevel level, Building b) {
        finished = true;
        BuildingTemplate t = BuildingTemplate.get(level.getServer(), b, variant);
        Rotation r = rot();
        for (BuildingTemplate.Entry e : t.entries) {
            if (e.y() < 0) continue;
            level.setBlock(BuildingPlacement.worldPos(worldPosition, b, variant, e.x(), e.y(), e.z(), r), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), 3);
        BuildingPlacement.clearScaffold(level, worldPosition, b, variant, r, false);
        if (owner != null) {
            net.minecraft.world.entity.Mob[] made = new net.minecraft.world.entity.Mob[1];
            OwnedBlockEntity.spawnAtFor(level, worldPosition, owner, "iron_golem", made);
        }
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8F, 0.9F);
    }

    private void finish(ServerLevel level, Building b) {
        if (b == Building.IRON_GOLEM_BUILDING) { finishGolem(level, b); return; }
        finished = true;
        BlockState core = ModBlocks.AREAS.get(b.core).get().defaultBlockState();
        level.setBlock(worldPosition, core, 3);
        Building built = building();
        if (level.getBlockEntity(worldPosition) instanceof OwnedBlockEntity owned) {
            if (built != null) owned.setBuilding(built, rot(), variant);
            owned.setOwner(owner);
        }
        if (built != null) BuildingPlacement.clearScaffold(level, worldPosition, built, variant, rot(), true);
        if (built != null) com.aoe2mod.building.BuildingHitbox.seal(level, worldPosition, built, variant, rot());
        if (level.getBlockEntity(worldPosition) instanceof OwnedBlockEntity owned2) owned2.mimicNeighbours();      // v840: disguise the core as the blocks around it
        if (built != null && com.aoe2mod.game.NetherZone.spreads(built)) com.aoe2mod.game.NetherZone.register(level, worldPosition, owner, built);      // v623: open the Nether zone
        if (built != null) com.aoe2mod.game.GloomZone.onBuilt(level, worldPosition, built, owner);      // v630: The Horde's Gloom
        if (built != null && owner != null) com.aoe2mod.building.AutoWork.onBuilt(level, worldPosition, built.core, owner);
        if (built != null) com.aoe2mod.game.MatchStats.building(owner);
        if (built != null && owner != null && level.getServer() != null)
            level.getServer().execute(() -> com.aoe2mod.tech.PlayerTechData.sync(level.getServer(), owner));      // v725: tell the client at once about a new building (unlocks War Workshop after building a Blacksmith)
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.6F, 1.2F);
        level.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, 1.25F);
        if (built != null) {                                          // finished: dust ring at the base, a small firework and happy sparkles on top
            AABB fp = BuildingPlacement.footprint(worldPosition, built, variant, rot());
            double cx = fp.getCenter().x, cz = fp.getCenter().z;
            level.sendParticles(ParticleTypes.CLOUD, cx, fp.minY + 0.4D, cz, 40, fp.getXsize() * 0.55D, 0.2D, fp.getZsize() * 0.55D, 0.04D);
            level.sendParticles(ParticleTypes.FIREWORK, cx, fp.minY + built.h(variant) + 0.5D, cz, 36, fp.getXsize() * 0.3D, 0.6D, fp.getZsize() * 0.3D, 0.08D);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, cx, fp.minY + built.h(variant) * 0.6D, cz, 24, fp.getXsize() * 0.5D, built.h(variant) * 0.35D, fp.getZsize() * 0.5D, 0.0D);
        }
    }

    /** Cancel: clear built layers and refund (if the player paid). */
    public void cancel(boolean timeout) {
        if (finished || level == null || level.isClientSide) return;
        finished = true;                                           // avoid calling again
        Building b = building();
        if (b == null) return;
        Rotation r = rot();
        BuildingTemplate t = BuildingTemplate.get(((ServerLevel) level).getServer(), b, variant);
        for (BuildingTemplate.Entry e : t.entries) {
            if (e.y() >= layer) continue;
            if (e.x() == b.w(variant) / 2 && e.y() == 0 && e.z() == b.d(variant) / 2) continue;
            level.setBlock(BuildingPlacement.worldPos(worldPosition, b, variant, e.x(), e.y(), e.z(), r),
                    (e.y() < 0 ? Blocks.DIRT : Blocks.AIR).defaultBlockState(), 3);
        }
        if (paid && owner != null) {
            ServerPlayer p = ((ServerLevel) level).getServer().getPlayerList().getPlayer(owner);
            if (p != null) {
                int[] bc = com.aoe2mod.economy.BuildCost.of(b, p);
                ResourceData.add(p, com.aoe2mod.economy.ResourceType.FOOD, bc[0]);
                ResourceData.add(p, com.aoe2mod.economy.ResourceType.WOOD, bc[1]);
                ResourceData.add(p, com.aoe2mod.economy.ResourceType.GOLD, bc[2]);
                ResourceData.add(p, com.aoe2mod.economy.ResourceType.STONE, bc[3]);
            }
        }
        BuildingPlacement.clearScaffold(level, worldPosition, b, variant, r, false);
        tell(timeout ? "message.aoe2.building.timeout" : "message.aoe2.building.cancelled");
        if (timeout) level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), 3);
    }

    private void tell(String key) {
        if (owner == null || level == null || level.isClientSide) return;
        ServerPlayer p = ((ServerLevel) level).getServer().getPlayerList().getPlayer(owner);
        if (p != null) p.displayClientMessage(Component.translatable(key), true);
    }


    /** v319: send state (owner, building type...) to the client: the minimap needs the owner to colour it; before, the client always saw owner = null so grey cells. */
    @Override
    public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    private void syncToClients() {
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("Building", buildingId);
        tag.putString("Variant", variant);
        tag.putInt("Rotation", rotation);
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putBoolean("Paid", paid);
        tag.putBoolean("NeedBuilders", needBuilders);
        tag.putInt("Color", color);
        tag.putInt("Layer", layer);
        tag.putInt("Waited", waited);
        if (gen >= 0) tag.putInt("Gen", gen);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        buildingId = tag.getString("Building");
        variant = tag.getString("Variant");
        rotation = tag.getInt("Rotation");
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        paid = tag.getBoolean("Paid");
        needBuilders = tag.getBoolean("NeedBuilders");
        color = tag.getInt("Color");
        layer = tag.getInt("Layer");
        waited = tag.getInt("Waited");
        gen = tag.contains("Gen") ? tag.getInt("Gen") : -1;
    }
}
