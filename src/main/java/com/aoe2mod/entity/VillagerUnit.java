package com.aoe2mod.entity;

import com.aoe2mod.economy.Profession;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.goal.VillagerGatherGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;
import java.util.Optional;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import java.util.UUID;

/**
 * Dân làng (Villager) của AoE2: thuộc về một người chơi, có nghề (chặt gỗ, làm ruộng, đào vàng, đào đá).
 * Làm việc quanh khối Work Area cùng loại của chủ rồi mang tài nguyên về Drop-off gần nhất.
 */
public class VillagerUnit extends PathfinderMob implements GarrisonAgent {
    /** v734: dùng chung bản vá điều hướng kiểu RoN với lính (không tự tính lại đường khi có khối đổi). */
    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(net.minecraft.world.level.Level level) {
        return new UnitNavigation(this, level);
    }

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER =
            SynchedEntityData.defineId(VillagerUnit.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> DATA_PROFESSION =
            SynchedEntityData.defineId(VillagerUnit.class, EntityDataSerializers.INT);
    /** Đang mang gì: 0 = không, ngược lại (loại + 1) * 1000 + số lượng (cho HUD ở client). */
    private static final EntityDataAccessor<Integer> DATA_CARRY =
            SynchedEntityData.defineId(VillagerUnit.class, EntityDataSerializers.INT);
    /** Việc đang làm (ACT_*) và tiến độ 0..100 của thao tác hiện tại (cho thanh tiến độ trên đầu). */
    private static final EntityDataAccessor<Integer> DATA_ACTIVITY =
            SynchedEntityData.defineId(VillagerUnit.class, EntityDataSerializers.INT);
    /** Khối đang được thu hoạch (cho thanh tiến độ vẽ ngay trên khối, như RoN). */
    private static final EntityDataAccessor<Optional<BlockPos>> DATA_WORK_BLOCK =
            SynchedEntityData.defineId(VillagerUnit.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Integer> DATA_PROGRESS =
            SynchedEntityData.defineId(VillagerUnit.class, EntityDataSerializers.INT);

    public static final int ACT_IDLE = 0, ACT_MOVING = 1, ACT_WORKING = 2, ACT_BUILDING = 3, ACT_DELIVERING = 4;

    public static final int CARRY_CAPACITY = com.aoe2mod.tech.EconBonuses.BASE_CARRY;

    private static final UUID ECON_HP = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0011");
    private static final UUID ECON_ARMOR = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0012");
    private static final UUID ECON_SPEED = UUID.fromString("b2f0a3d1-0c6e-4c1a-9a51-3e5b7f0c0013");
    /** Công nghệ kinh tế của chủ (bản sao, cập nhật khi nghiên cứu xong và mỗi 2 giây). */
    private java.util.Set<String> econTechs = java.util.Set.of();
    private boolean econInit;
    private boolean econLoom;
    private double econSpeed = Double.NaN;

    /** Hệ số tốc độ thu hoạch hiện tại của nghề `job` (Double-Bit Axe, Horse Collar, Gold Mining...). */
    public double gatherMult(Profession job) {
        double m = com.aoe2mod.tech.EconBonuses.gatherMult(job, econTechs);
        if (job == Profession.FARMER && teamFarm) m *= 1.10D;                      // bonus đồng đội Chinese: ruộng +10% thức ăn
        if (job == Profession.LUMBERJACK && "celts".equals(civId)) m *= 1.15D;    // Celts: thợ rừng làm nhanh hơn 15%
        return m;
    }

    /** Civ của chủ (lưu để bonus kinh tế còn hiệu lực khi chủ offline). */
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> DATA_CIV =
            net.minecraft.network.syncher.SynchedEntityData.defineId(VillagerUnit.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private String civId = "";
    private void setCiv(String c) { civId = c; if (!level().isClientSide) entityData.set(DATA_CIV, c); }
    public String civId() { return level().isClientSide ? entityData.get(DATA_CIV) : civId; }

    /** v546: tên theo phe (Peasant / Slave / Zombie Worker) thay cho "Villager". */
    @Override
    protected Component getTypeName() { return com.aoe2mod.unit.UnitNames.of("villager", civId()); }
    private boolean teamFarm;          // chủ hoặc đồng minh là Chinese (bonus đồng đội), cập nhật trong refreshEcon

    /** Sức mang tối đa hiện tại (Wheelbarrow, Hand Cart). */
    public int carryCapacity() {
        int c = com.aoe2mod.tech.EconBonuses.carryCapacity(econTechs) + (getProfession() == Profession.HUNTER && "goths".equals(civId) ? 15 : 0);
        return "horde".equals(civId()) ? Math.max(4, (int) Math.round(c * 0.6D)) : c;     // v590: Zombie Worker rẻ nhất nhưng mang ít (60%)
    }   // Goths: thợ săn mang +15

    /** Đọc lại công nghệ kinh tế của chủ: Loom (máu, giáp), Wheelbarrow / Hand Cart (tốc độ). Chỉ server. */
    public void refreshEcon() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        UUID owner = getOwnerUUID().orElse(null);
        econTechs = owner == null ? java.util.Set.of()
                : java.util.Set.copyOf(com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).techs(owner));
        net.minecraft.server.level.ServerPlayer ownerPlayer = owner == null ? null : sl.getServer().getPlayerList().getPlayer(owner);
        if (ownerPlayer != null) {                      // chủ đang online: cập nhật civ (đổi civ sau khi dân làng đã ra đời)
            com.aoe2mod.civ.Civ c = com.aoe2mod.civ.CivData.getCiv(ownerPlayer);
            setCiv(c == null ? "" : c.id);
        }
        teamFarm = owner != null && com.aoe2mod.civ.TeamBonus.has(sl.getServer(), owner, "chinese");
        boolean loom = econTechs.contains("civil_guard");
        double speed = com.aoe2mod.tech.EconBonuses.speedBonus(econTechs);
        if (econInit && loom == econLoom && speed == econSpeed) return;
        econInit = true;
        econLoom = loom;
        econSpeed = speed;
        econModifier(Attributes.MAX_HEALTH, ECON_HP, loom ? com.aoe2mod.tech.EconBonuses.LOOM_HP : 0, AttributeModifier.Operation.ADDITION);
        econModifier(Attributes.ARMOR, ECON_ARMOR, loom ? com.aoe2mod.tech.EconBonuses.LOOM_ARMOR : 0, AttributeModifier.Operation.ADDITION);
        econModifier(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), ECON_ARMOR, loom ? com.aoe2mod.tech.EconBonuses.LOOM_ARMOR : 0, AttributeModifier.Operation.ADDITION);
        econModifier(Attributes.MOVEMENT_SPEED, ECON_SPEED, speed, AttributeModifier.Operation.MULTIPLY_BASE);
        if (loom) heal((float) com.aoe2mod.tech.EconBonuses.LOOM_HP);
    }

    private void econModifier(net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID id, double amount,
                              AttributeModifier.Operation op) {
        AttributeInstance inst = getAttribute(attribute);
        if (inst == null) return;
        inst.removeModifier(id);
        if (amount != 0.0D) inst.addPermanentModifier(new AttributeModifier(id, "aoe2 econ", amount, op));
    }

    @Nullable
    private BlockPos farmOrder;        // ruộng đang được lệnh dựng (tâm)
    @Nullable
    private BlockPos farmPlot;         // ruộng của riêng villager này
    @Nullable
    private BlockPos workSite;         // nơi được lệnh (chuột phải) tới làm việc; null = tìm Work Area như thường
    @Nullable
    public boolean forceDeliver;       // lệnh "về kho" của người chơi: nộp ngay số đang mang
    public int huntTargetId = -1;      // id con thú được bấm để săn (RTS), -1 = tự chọn con gần nhất
    private BlockPos buildSite;        // công trường được lệnh tới xây (RTS)
    private boolean buildingNow;       // đang đứng ở công trường và làm (server)
    private int carried;
    @Nullable
    private ResourceType carriedType;

    public VillagerUnit(EntityType<? extends VillagerUnit> type, Level level) {
        super(type, level);
        this.noCulling = true;   // không bị cắt theo khối nhìn (camera RTS làm đơn vị nhấp nháy lúc mất lúc có)
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get(), 0.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_OWNER, Optional.empty());
        this.entityData.define(DATA_PROFESSION, Profession.IDLE.ordinal());
        this.entityData.define(DATA_CIV, "");
        this.entityData.define(DATA_CARRY, 0);
        this.entityData.define(DATA_ACTIVITY, ACT_IDLE);
        this.entityData.define(DATA_PROGRESS, 0);
        this.entityData.define(DATA_WORK_BLOCK, Optional.empty());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getOwnerUUID().ifPresent(id -> tag.putUUID("Owner", id));
        tag.putInt("Profession", getProfession().ordinal());
        if (scenarioSlot > 0) tag.putInt("ScenarioSlot", scenarioSlot);
        tag.putString("Civ", civId);
        tag.putInt("Carried", carried);
        if (farmOrder != null) tag.putLong("FarmOrder", farmOrder.asLong());
        if (farmPlot != null) tag.putLong("FarmPlot", farmPlot.asLong());
        if (workSite != null) tag.putLong("WorkSite", workSite.asLong());
        if (buildSite != null) tag.putLong("BuildSite", buildSite.asLong());
        tag.putBoolean("AutoRepair", autoRepair);
        if (carriedType != null) tag.putInt("CarriedType", carriedType.ordinal());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.scenarioSlot = tag.getInt("ScenarioSlot");
        this.entityData.set(DATA_OWNER, tag.hasUUID("Owner") ? Optional.of(tag.getUUID("Owner")) : Optional.empty());
        setProfession(Profession.byOrdinal(tag.getInt("Profession")));
        setCiv(tag.getString("Civ"));
        carried = tag.getInt("Carried");
        farmOrder = tag.contains("FarmOrder") ? BlockPos.of(tag.getLong("FarmOrder")) : null;
        farmPlot = tag.contains("FarmPlot") ? BlockPos.of(tag.getLong("FarmPlot")) : null;
        workSite = tag.contains("WorkSite") ? BlockPos.of(tag.getLong("WorkSite")) : null;
        buildSite = tag.contains("BuildSite") ? BlockPos.of(tag.getLong("BuildSite")) : null;
        autoRepair = !tag.contains("AutoRepair") || tag.getBoolean("AutoRepair");
        carriedType = tag.contains("CarriedType") ? ResourceType.values()[tag.getInt("CarriedType")] : null;
        updateCarryVisual();
    }

    public Optional<UUID> getOwnerUUID() { return this.entityData.get(DATA_OWNER); }

    /** Ghi đơn vị này vào dân số của chủ (idempotent). */
    private void trackPop() {
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            getOwnerUUID().ifPresent(o -> com.aoe2mod.pop.PopData.track(sl.getServer(), o, getUUID()));
        }
    }

    /** Chết / bị xóa thật sự thì trả lại chỗ ở; chỉ bị bỏ nạp (unload) thì vẫn tính. */
    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && level() instanceof net.minecraft.server.level.ServerLevel sl) {
            getOwnerUUID().ifPresent(o -> com.aoe2mod.pop.PopData.untrack(sl.getServer(), o, getUUID()));
            if (farmOrder != null) {                                   // v363: chết giữa chừng thì gỡ nền móng + nhả chỗ giữ
                com.aoe2mod.economy.FarmPlots.release(farmOrder);
                com.aoe2mod.economy.FarmPlots.clearFoundation(sl, farmOrder);
            }
        }
        super.remove(reason);
    }

    public void setOwner(@Nullable Player player) {
        UUID prevOwner = getOwnerUUID().orElse(null);
        this.entityData.set(DATA_OWNER, Optional.ofNullable(player).map(Player::getUUID));
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            com.aoe2mod.pop.PopData.retarget(sl.getServer(), prevOwner, player == null ? null : player.getUUID(), getUUID());
        }
        com.aoe2mod.civ.Civ ownerCiv = player == null ? null : com.aoe2mod.civ.CivData.getCiv(player);
        setCiv(ownerCiv == null ? "" : ownerCiv.id);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aoe2mod.civ.TeamColors.join(this, sp);
    }

    /** Ô người chơi do Map Builder gán (1..8, 0 = Gaia). */
    public int scenarioSlot;

    public void adoptScenario(UUID owner, com.aoe2mod.civ.Civ civ, com.aoe2mod.civ.PlayerColor color) {
        this.entityData.set(DATA_OWNER, Optional.of(owner));
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            com.aoe2mod.pop.PopData.retarget(sl.getServer(), null, owner, getUUID());
            com.aoe2mod.civ.TeamColors.joinColor(this, sl.getServer(), color);
        }
        setCiv(civ == null ? "" : civ.id);
    }

    public Profession getProfession() { return Profession.byOrdinal(this.entityData.get(DATA_PROFESSION)); }

    /** Người chơi vừa ra lệnh đi bộ (không phải làm việc): không tự đi nộp đồ sau khi tới nơi. */
    public boolean manualMove;

    public void setProfession(Profession p) {
        this.entityData.set(DATA_PROFESSION, p.ordinal());
        if (p != Profession.IDLE) manualMove = false;
        if (carriedType != null && p.resource != null && carriedType != p.resource) {   // đổi sang nghề khác loại tài nguyên: bỏ số đang mang (rảnh tay thì giữ lại để đi nộp)
            carried = 0;
            carriedType = null;
            updateCarryVisual();
        }
        refreshTool();
    }

    private static ItemStack toolOf(Profession p) {
        return switch (p) {
            case LUMBERJACK -> new ItemStack(Items.IRON_AXE);
            case FARMER -> new ItemStack(Items.IRON_HOE);
            case GOLD_MINER, STONE_MINER -> new ItemStack(Items.IRON_PICKAXE);
            case HUNTER -> new ItemStack(Items.BOW);
            case FISHER -> new ItemStack(Items.FISHING_ROD);
            default -> ItemStack.EMPTY;
        };
    }

    /** Dụng cụ trên tay: theo nghề; đang xây công trình thì cầm xẻng (dựng ruộng vẫn cầm cuốc). */
    public void refreshTool() {
        ItemStack want = getActivity() == ACT_BUILDING && getProfession() != Profession.FARMER ? new ItemStack(Items.IRON_SHOVEL) : toolOf(getProfession());
        ItemStack have = getItemBySlot(EquipmentSlot.MAINHAND);
        if (have.getItem() == want.getItem()) return;
        setItemSlot(EquipmentSlot.MAINHAND, want);
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    private BlockPos lastMoveGoal;
    private int lastMoveTick;

    /** Đi tới target mà không dựng lại đường mỗi vài tick (dựng lại làm dân làng khựng): chỉ tính đường mới khi đích đổi, đã tới nơi hoặc quá lâu. */
    public void moveToSmart(BlockPos target, double speed, int closeEnough) {
        var nav = getNavigation();
        if (lastMoveGoal != null && lastMoveGoal.distSqr(target) <= 4 && !nav.isDone() && tickCount - lastMoveTick < 80) return;
        if (lastMoveGoal != null && lastMoveGoal.distSqr(target) <= 4 && nav.isDone() && tickCount - lastMoveTick < 6) return;      // v924 (RoN getMinDistToRecalculate): đường vừa hết mà chưa tới tầm thì chờ một chút, không dựng lại đường MỖI tick (làm dân giật / khựng tại chỗ)
        lastMoveGoal = target.immutable();
        lastMoveTick = tickCount;
        net.minecraft.world.level.pathfinder.Path vp = nav.createPath(target, closeEnough);
        if (vp == null || !vp.canReach()) {                                          // v919: the vanilla search found no way: try the grid A* (RoN style)
            net.minecraft.world.level.pathfinder.Path fp = RtsPath.find(this, target, 6000);
            if (fp != null && fp.canReach()) { nav.moveTo(fp, speed); return; }
        }
        nav.moveTo(vp, speed);
    }

    @Nullable public BlockPos getWorkSite() { return workSite; }
    // ---- Garrison (v344)
    @Nullable private BlockPos garrisonCore;
    private int garrisonRam = -1;
    private int garrisonUntil;
    @Override @Nullable public BlockPos garrisonCore() { return garrisonCore; }
    @Override public int garrisonRam() { return garrisonRam; }
    @Override public int garrisonUntil() { return garrisonUntil; }

    @Override
    public void orderGarrison(@Nullable BlockPos core, int ramId, int untilTick) {
        this.garrisonCore = core;
        this.garrisonRam = ramId;
        this.garrisonUntil = untilTick;
        if (core != null || ramId >= 0) { setWorkSite(null); setBuildSite(null); setRepairTarget(null); buildQueue.clear(); manualMove = false; getNavigation().stop(); }      // v950 (RoN WorkerUnit.resetBehaviours)
        else getNavigation().stop();
    }

    public void setWorkSite(@Nullable BlockPos pos) { this.workSite = pos; if (pos != null) { manualMove = false; repairTarget = null; } }

    /** v685: tự đi sửa công trình hư khi rảnh (như RoN autocast repair); lưu cùng dân. */
    public boolean autoRepair = true;
    /** v685: hàng đợi công trường (Shift + chuột phải); không lưu. */
    public final java.util.ArrayDeque<BlockPos> buildQueue = new java.util.ArrayDeque<>();

    /** Dân rảnh tự tìm công trình hư của mình trong 24 block để sửa. */
    private void autoRepairTick() {
        if (!autoRepair || tickCount % 40 != 7 || getProfession() != Profession.IDLE || repairTarget != null || buildSite != null || workSite != null) return;
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        UUID owner = getOwnerUUID().orElse(null);
        if (owner == null) return;
        BlockPos best = null;
        double bd = 24.0D * 24.0D;
        for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.coresOf(sl, owner)) {
            if (!com.aoe2mod.building.BuildingHealth.needsRepair(be)) continue;
            double d = be.getBlockPos().distSqr(blockPosition());
            if (d < bd) { bd = d; best = be.getBlockPos(); }
        }
        if (best != null) setRepairTarget(best);
    }

    /** v684: lõi công trình đang được lệnh sửa (RTS); không lưu. */
    @Nullable private BlockPos repairTarget;
    @Nullable public BlockPos getRepairTarget() { return repairTarget; }
    public void setRepairTarget(@Nullable BlockPos core) { this.repairTarget = core; if (core != null) { manualMove = false; buildSite = null; workSite = null; } }

    @Nullable public BlockPos getBuildSite() { return buildSite; }
    public void setBuildSite(@Nullable BlockPos pos) { this.buildSite = pos; if (pos == null) this.buildingNow = false; else { manualMove = false; repairTarget = null; } }
    public boolean isBuildingNow() { return buildingNow; }
    public void setBuildingNow(boolean v) { this.buildingNow = v; }

    @Nullable public BlockPos getFarmOrder() { return farmOrder; }
    @Nullable public BlockPos getFarmPlot() { return farmPlot; }

    /** Chỉ dùng cho GameTest: gán lệnh dựng ruộng mà không kiểm tra địa hình (thế giới test có thể là biển). */
    public void debugSetFarmOrder(BlockPos site) { this.farmOrder = site; }

    /** v473: mỗi dân làng chỉ làm một ruộng. Ruộng cũ đã bị phá (ô nước/đất giữa mất) thì không tính nữa. */
    public boolean hasFarm() {
        if (farmOrder != null) return true;
        if (farmPlot == null) return false;
        if (level() instanceof net.minecraft.server.level.ServerLevel sl && sl.hasChunkAt(farmPlot)
                && !(sl.getBlockState(com.aoe2mod.economy.FarmPlots.cell(farmPlot, 1).below()).getBlock() instanceof com.aoe2mod.block.FieldSoilBlock)) {
            farmPlot = null;
            return false;
        }
        return true;
    }

    /**
     * Lệnh "Build Farm": tìm Mill/Town Center gần nhất của chủ, chọn chỗ phẳng cạnh đó, trừ 60 gỗ rồi đi dựng.
     * Gửi thông báo cho người chơi và trả về true nếu nhận lệnh.
     */
    public boolean orderFarm(net.minecraft.server.level.ServerPlayer player) {
        if (!com.aoe2mod.economy.FarmPlots.ENABLED) return false;
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl)) return false;
        if (farmOrder != null) {
            player.displayClientMessage(Component.translatable("message.aoe2.farm.busy"), true);
            return false;
        }
        if (hasFarm()) {
            player.displayClientMessage(Component.translatable("gui.aoe2.villager.has_farm"), true);
            return false;
        }
        BlockPos host = com.aoe2mod.economy.AreaRegistry.nearestFarmHost(sl, blockPosition(), player.getUUID(), 128.0D);
        if (host == null) {
            player.displayClientMessage(Component.translatable("message.aoe2.farm.nohost"), true);
            return false;
        }
        BlockPos site = com.aoe2mod.economy.FarmPlots.findSite(sl, host);
        if (site == null) {
            player.displayClientMessage(Component.translatable("message.aoe2.farm.nosite"), true);
            return false;
        }
        if (!com.aoe2mod.play.PlayStyleData.freeBuild(player) && !com.aoe2mod.economy.ResourceData.spend(player, 0,
                com.aoe2mod.economy.FarmPlots.COST_WOOD, 0, 0)) {
            player.displayClientMessage(Component.translatable("message.aoe2.farm.nowood",
                    com.aoe2mod.economy.FarmPlots.COST_WOOD), true);
            return false;
        }
        com.aoe2mod.economy.FarmPlots.reserve(site, sl.getGameTime() + 6000L, getUUID());
        com.aoe2mod.economy.FarmPlots.markFoundation(sl, site, com.aoe2mod.civ.CivData.getColor(player).dye());   // v363: nền móng để thấy chỗ dựng
        farmOrder = site;
        player.displayClientMessage(Component.translatable("message.aoe2.farm.started"), true);
        return true;
    }

    /** Người chơi máy: dựng ruộng cạnh Mill / Town Center gần nhất của chủ, trả gỗ từ kho chủ ảo. true nếu nhận việc. */
    public boolean orderFarmFor(UUID owner) {
        if (!com.aoe2mod.economy.FarmPlots.ENABLED) return false;
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl) || farmOrder != null || hasFarm()) return false;
        BlockPos host = com.aoe2mod.economy.AreaRegistry.nearestFarmHost(sl, blockPosition(), owner, 128.0D);
        if (host == null) return false;
        BlockPos site = com.aoe2mod.economy.FarmPlots.findSite(sl, host);
        if (site == null) return false;
        if (!com.aoe2mod.game.Economy.spend(sl.getServer(), owner, 0, com.aoe2mod.economy.FarmPlots.COST_WOOD, 0, 0)) return false;
        com.aoe2mod.economy.FarmPlots.reserve(site, sl.getGameTime() + 6000L, getUUID());
        com.aoe2mod.economy.FarmPlots.markFoundation(sl, site, com.aoe2mod.civ.Owners.color(sl.getServer(), owner).dye());
        farmOrder = site;
        return true;
    }

    /**
     * Lệnh dựng ruộng tại chỗ người chơi chọn (RTS): đặt ở đâu cũng được nếu địa hình đủ phẳng. Trừ 60 gỗ rồi đi dựng.
     */
    public boolean orderFarmAt(net.minecraft.server.level.ServerPlayer player, int cx, int cz) {
        if (!com.aoe2mod.economy.FarmPlots.ENABLED) return false;
        if (!(level() instanceof net.minecraft.server.level.ServerLevel sl)) return false;
        if (farmOrder != null) {
            player.displayClientMessage(Component.translatable("message.aoe2.farm.busy"), true);
            return false;
        }
        if (hasFarm()) {
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] farm refused: villager already has a farm", com.aoe2mod.Aoe2Mod.BUILD);
            player.displayClientMessage(Component.translatable("gui.aoe2.villager.has_farm"), true);
            return false;
        }
        com.aoe2mod.economy.FarmPlots.Check chk = com.aoe2mod.economy.FarmPlots.check(sl, cx, cz);
        if (!chk.ok()) {
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] farm refused at ({},{}): {}", com.aoe2mod.Aoe2Mod.BUILD, cx, cz, chk.bad());
            player.displayClientMessage(Component.translatable("gui.aoe2.farm.bad." + chk.bad()), true);
            return false;
        }
        BlockPos site = new BlockPos(cx, chk.y(), cz);
        boolean onBuilding = false;
        for (int[] o : new int[][]{{0, 0}, {-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
            if (com.aoe2mod.economy.AreaRegistry.isInsideBuilding(sl, site.offset(o[0], -1, o[1]))) onBuilding = true;
        }
        boolean resv = com.aoe2mod.economy.FarmPlots.taken(sl, site, sl.getGameTime());
        if (onBuilding || resv) {
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] farm refused at {}: building={} reserved={}", com.aoe2mod.Aoe2Mod.BUILD, site, onBuilding, resv);
            player.displayClientMessage(Component.translatable("gui.aoe2.farm.bad.taken"), true);
            return false;
        }
        if (!com.aoe2mod.play.PlayStyleData.freeBuild(player) && !com.aoe2mod.economy.ResourceData.spend(player, 0,
                com.aoe2mod.economy.FarmPlots.COST_WOOD, 0, 0)) {
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] farm refused at ({},{}): not enough wood", com.aoe2mod.Aoe2Mod.BUILD, cx, cz);
            player.displayClientMessage(Component.translatable("message.aoe2.farm.nowood", com.aoe2mod.economy.FarmPlots.COST_WOOD), true);
            return false;
        }
        com.aoe2mod.economy.FarmPlots.reserve(site, sl.getGameTime() + 6000L, getUUID());
        com.aoe2mod.economy.FarmPlots.markFoundation(sl, site, com.aoe2mod.civ.CivData.getColor(player).dye());   // v363: nền móng để thấy chỗ dựng
        farmOrder = site;
        setWorkSite(null);
        setBuildSite(null);
        player.displayClientMessage(Component.translatable("message.aoe2.farm.started"), true);
        return true;
    }

    /** Hủy lệnh dựng ruộng (quá hạn / không tới được); hoàn gỗ nếu chủ đang online. */
    public void cancelFarmOrder(boolean refund) {
        if (farmOrder == null) return;
        com.aoe2mod.economy.FarmPlots.release(farmOrder);
        if (level() instanceof net.minecraft.server.level.ServerLevel fl) com.aoe2mod.economy.FarmPlots.clearFoundation(fl, farmOrder);
        farmOrder = null;
        if (refund && getServer() != null) {
            getOwnerUUID().map(id -> getServer().getPlayerList().getPlayer(id)).ifPresent(p -> {
                com.aoe2mod.economy.ResourceData.add(p, ResourceType.WOOD, com.aoe2mod.economy.FarmPlots.COST_WOOD);
                p.displayClientMessage(Component.translatable("message.aoe2.farm.failed"), true);
            });
        }
    }

    public void finishFarmOrder() {
        if (farmOrder == null) return;
        com.aoe2mod.economy.FarmPlots.release(farmOrder);
        if (level() instanceof net.minecraft.server.level.ServerLevel fl) com.aoe2mod.economy.FarmPlots.clearFoundation(fl, farmOrder);
        farmPlot = farmOrder;
        farmOrder = null;
        setProfession(Profession.FARMER);
    }

    public int getCarried() { return carried; }

    /** Số đang mang / loại đang mang, đọc được ở cả client (đồng bộ). */
    public int shownCarried() { int v = this.entityData.get(DATA_CARRY); return v <= 0 ? 0 : v % 1000; }
    @Nullable public ResourceType shownCarriedType() { int v = this.entityData.get(DATA_CARRY); return v <= 0 ? null : ResourceType.values()[Math.max(0, Math.min(3, v / 1000 - 1))]; }
    public int getActivity() { return this.entityData.get(DATA_ACTIVITY); }
    public int getWorkProgress() { return this.entityData.get(DATA_PROGRESS); }
    @Nullable public BlockPos getWorkBlock() { return this.entityData.get(DATA_WORK_BLOCK).orElse(null); }

    /** Server: khối đang thu hoạch (null = không). */
    public void setWorkBlock(@Nullable BlockPos pos) {
        Optional<BlockPos> v = Optional.ofNullable(pos);
        if (!this.entityData.get(DATA_WORK_BLOCK).equals(v)) this.entityData.set(DATA_WORK_BLOCK, v);
    }

    /** Server: ghi việc đang làm + tiến độ 0..100 (chỉ gửi khi đổi). */
    public void setActivity(int activity, int progress) {
        if (this.entityData.get(DATA_ACTIVITY) != activity) this.entityData.set(DATA_ACTIVITY, activity);
        if (activity != ACT_WORKING) setWorkBlock(null);
        int p = Math.max(0, Math.min(100, progress));
        if (this.entityData.get(DATA_PROGRESS) != p) this.entityData.set(DATA_PROGRESS, p);
    }
    @Nullable public ResourceType getCarriedType() { return carriedType; }

    public void addCarried(ResourceType type, int amount) {
        if (carriedType != type) { carriedType = type; carried = 0; }
        carried += amount;
        updateCarryVisual();
    }

    public void clearCarried() {
        carried = 0;
        carriedType = null;
        updateCarryVisual();
    }

    /** Vật đang mang hiện ở tay trái: gỗ, thỏi vàng, đá, bánh mì (bỏ trống khi không mang gì). */
    private void updateCarryVisual() {
        if (level().isClientSide) return;
        this.entityData.set(DATA_CARRY, carried > 0 && carriedType != null ? (carriedType.ordinal() + 1) * 1000 + Math.min(999, carried) : 0);
        ItemStack stack = ItemStack.EMPTY;
        if (carried > 0 && carriedType != null) {
            stack = new ItemStack(switch (carriedType) {
                case WOOD -> Items.OAK_LOG;
                case GOLD -> Items.RAW_GOLD;
                case STONE -> Items.COBBLESTONE;
                case FOOD -> Items.BREAD;
            });
        }
        setItemSlot(EquipmentSlot.OFFHAND, stack);
        setDropChance(EquipmentSlot.OFFHAND, 0.0F);
    }

    /** Camera RTS: bị công trình / cây che thì hiện viền màu đội (chỉ phía client, xem ClientOcclusion). */
    @Override
    public boolean isCurrentlyGlowing() {
        if (level().isClientSide && net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()
                && com.aoe2mod.client.ClientOcclusion.hidden(this)) return true;
        return super.isCurrentlyGlowing();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LeafGuard.check(this);                                          // không đứng trên lá cây
        WaterGuard.check(this);                                         // không bước xuống nước, vòng qua
        if (this.tickCount % 20 == 7) getOwnerUUID().ifPresent(o -> com.aoe2mod.building.BuildingExits.escapeIfInside(this, o));
        if (this.tickCount % 40 == 3) { trackPop(); refreshEcon(); }
        if (this.tickCount % 5 == 0) refreshTool();
        autoRepairTick();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new com.aoe2mod.entity.goal.GarrisonGoal(this));
        if (getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation g) g.setCanOpenDoors(true);
        AoeUnitEntity.avoidWater(this);
        this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.OpenDoorGoal(this, true));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Monster.class, 8.0F, 1.0D, 1.25D));
        this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.FarmBuildGoal(this));
        this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.BuildSiteGoal(this));
        this.goalSelector.addGoal(1, new com.aoe2mod.entity.goal.RepairGoal(this));      // v684
        this.goalSelector.addGoal(2, new VillagerGatherGoal(this));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty()) return super.mobInteract(player, hand);
        if (getOwnerUUID().isEmpty()) {
            if (!level().isClientSide) setOwner(player);
        } else if (!player.getUUID().equals(getOwnerUUID().get())) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {            // Shift + chuột phải: mở bảng ra lệnh
            if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aoe2mod.network.ModNetwork.openVillagerMenu(sp, this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide) {
            workSite = null;
            buildSite = null;
            setProfession(getProfession().next());
            player.displayClientMessage(Component.translatable("message.aoe2.villager.profession",
                    Component.translatable("profession.aoe2." + getProfession().key())), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        if (getOwnerUUID().isEmpty()) {
            Player nearest = level.getNearestPlayer(this, 64.0D);
            if (nearest != null) setOwner(nearest);
        }
        return result;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() != null && getOwnerUUID().filter(id -> id.equals(source.getEntity().getUUID())).isPresent()) return false;
        boolean siegeBlast = source.getDirectEntity() instanceof SiegeBoulder sb && sb.isFriendlyFire();   // friendly fire máy công thành (Scorpion không)
        if (!siegeBlast && source.getEntity() != null && com.aoe2mod.diplomacy.DiplomacyData.alliedTo(this, getOwnerUUID().orElse(null), source.getEntity())) return false;
        return super.hurt(source, amount);
    }

    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return com.aoe2mod.unit.UnitVoices.of("villager", civId()).hurt(); }
    @Override protected SoundEvent getDeathSound() { return com.aoe2mod.unit.UnitVoices.of("villager", civId()).death(); }
    @Override protected SoundEvent getAmbientSound() { return com.aoe2mod.unit.UnitVoices.of("villager", civId()).ambient(); }
    @Override public int getAmbientSoundInterval() { return 320; }
    @Override protected float getSoundVolume() { return 0.6F; }
}
