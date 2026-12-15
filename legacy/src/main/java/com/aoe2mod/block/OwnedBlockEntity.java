package com.aoe2mod.block;

import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import com.aoe2mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Lưu chủ sở hữu của Work Area / Drop-off và tự đăng ký vào AreaRegistry để Villager tìm thấy. */
public class OwnedBlockEntity extends BlockEntity {
    @Nullable
    private UUID owner;
    /** Hàng đợi huấn luyện (chỉ Town Center): id món, và tiến độ của món đầu hàng (tick). */
    private final List<String> queue = new ArrayList<>();
    /** v810 (RoN Mass Burials): lính đã luyện xong nhưng hết chỗ ở được cất lại (Graveyard của Horde), ra khi có chỗ. */
    private final List<String> stored = new ArrayList<>();
    public static final int MAX_STORED = 8;
    private int progress;
    private int gen = -1;              // thế hệ ván (MatchControl): công trình của ván cũ bị dọn khi nạp lại
    public static final int MAX_QUEUE = 30;
    /** Điểm tập hợp (waypoint): lính mới ra tới đây; dân làng mới ra tới đó làm việc nếu đó là tài nguyên. */
    @Nullable
    private BlockPos rally;

    /** Công trình mà lõi này thuộc về (id Building) và hướng xoay; rỗng với Work Area / Drop-off hoặc công trình cũ chưa lưu. */
    private String buildingId = "";
    private int buildingRot;
    /** v808: khối của bản mẫu nằm đúng ô lõi (sàn...): lõi được vẽ giống nó nên không còn khối màu lạc quẻ giữa công trình. */
    @Nullable
    private BlockState mimic;
    @Nullable public BlockState getMimic() { return mimic; }
    /** v751: bộ kiến trúc lúc dựng ("horde" có khung riêng); lưu để hitbox và gỡ hitbox dùng đúng khung. */
    private String buildingVariant = "";
    /** Máu công trình (âm = chưa bị đánh, còn đầy). Vũ khí công thành giảm máu qua BuildingHealth; hết máu thì sập. */
    private float hp = -1F;

    /** Hồi chiêu bắn của Castle / tháp (tick, không lưu). */
    public int defCool;
    public int focusId = -1;       // v291: mục tiêu dồn bắn do người chơi chỉ định (tháp / Castle)
    public long focusUntil;
    public int gateMode;           // v300: cổng — 0 = tự động, 1 = giữ mở, 2 = giữ đóng
    public boolean defLogged;     // v287: chẩn đoán, chỉ ghi log lần bắn đầu tiên

    /** v683: số khối thân công trình (tính lần đầu bị đánh, không lưu) và phần khối còn "nợ" chưa phá, để phá dần từng khối theo máu mất (như RoN). */
    /** v684: khối đã bị phá (vị trí + trạng thái) để dân sửa dựng lại đúng chỗ; lưu cùng lõi, tối đa 4000. */
    public final java.util.ArrayList<BlockPos> lostPos = new java.util.ArrayList<>();
    public final java.util.ArrayList<net.minecraft.world.level.block.state.BlockState> lostState = new java.util.ArrayList<>();
    public int blockTotal;
    public float blockDebt;

    public float getHp() {
        float max = getMaxHp();
        return hp < 0F ? max : Math.min(hp, max);
    }

    public float getMaxHp() {
        com.aoe2mod.building.Building b = getBuilding();
        if (b == null) return 1000F;
        if (owner != null && level instanceof net.minecraft.server.level.ServerLevel sl) {   // Masonry / Architecture của chủ
            var ptd = com.aoe2mod.tech.PlayerTechData.get(sl.getServer());
            return com.aoe2mod.building.BuildingHealth.maxHp(b.core, ptd.techs(owner))
                    * com.aoe2mod.building.BuildingHealth.civMul(com.aoe2mod.civ.TeamBonus.civOf(sl.getServer(), owner), ptd.age(owner));   // Byzantines: công trình bền hơn theo Age
        }
        return com.aoe2mod.building.BuildingHealth.maxHp(b.core);
    }

    public void setHp(float v) { this.hp = v; setChanged(); }

    public void setBuilding(com.aoe2mod.building.Building b, net.minecraft.world.level.block.Rotation r) { setBuilding(b, r, ""); }

    public void setBuilding(com.aoe2mod.building.Building b, net.minecraft.world.level.block.Rotation r, String variant) {
        this.buildingVariant = variant;
        this.buildingId = b.id;
        this.buildingRot = r.ordinal();
        if (level instanceof net.minecraft.server.level.ServerLevel sl) {
            try {
                com.aoe2mod.building.BuildingTemplate t = com.aoe2mod.building.BuildingTemplate.get(sl.getServer(), b, variant);
                int cx = b.w(variant) / 2, cz = b.d(variant) / 2, bestD = Integer.MAX_VALUE;
                BlockState best = null;
                for (com.aoe2mod.building.BuildingTemplate.Entry e : t.entries) {       // ô sàn gần tâm nhất, ưu tiên khối đặc nguyên
                    if (e.y() != 0 || e.state().isAir()) continue;
                    int d = Math.abs(e.x() - cx) + Math.abs(e.z() - cz) + (e.state().isSolidRender(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO) ? 0 : 1000);
                    if (d < bestD) { bestD = d; best = e.state(); }
                }
                mimic = best == null ? null : best.rotate(r);
            } catch (RuntimeException ex) { mimic = null; }
        }
        setChanged();
        syncToClients();
    }

    /** v840: once the building is finished, look like the blocks actually around the core (most common of the 4 side neighbours, then below), so the core does not stand out. */
    public void mimicNeighbours() {
        if (level == null) return;
        java.util.Map<BlockState, Integer> n = new java.util.LinkedHashMap<>();
        for (net.minecraft.core.Direction d : new net.minecraft.core.Direction[]{net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.WEST, net.minecraft.core.Direction.DOWN}) {
            BlockState s = level.getBlockState(worldPosition.relative(d));
            if (s.isAir() || s.getBlock() instanceof com.aoe2mod.block.OwnedBlock || !s.isSolidRender(level, worldPosition.relative(d))) continue;
            n.merge(s, d == net.minecraft.core.Direction.DOWN ? 1 : 2, Integer::sum);      // sides first: the core is part of the floor
        }
        BlockState best = null;
        int bestN = 0;
        for (var e : n.entrySet()) if (e.getValue() > bestN) { bestN = e.getValue(); best = e.getKey(); }
        if (best != null) { mimic = best; setChanged(); syncToClients(); }
    }

    @Nullable
    /** v939: bộ kiến trúc lúc dựng ("human", "nomad", "horde"...); client cũng có (lưu trong thẻ cập nhật). */
    public String getBuildingVariant() { return buildingVariant; }
    public com.aoe2mod.building.Building getBuilding() { return buildingId.isEmpty() ? null : com.aoe2mod.building.Building.byId(buildingId); }

    public net.minecraft.world.level.block.Rotation getBuildingRot() { return net.minecraft.world.level.block.Rotation.values()[Math.floorMod(buildingRot, 4)]; }

    /** Khối hộp hitbox của công trình này, hoặc null nếu chưa biết (công trình cũ). */
    @Nullable
    public net.minecraft.world.phys.AABB hitbox() {
        com.aoe2mod.building.Building b = getBuilding();
        return b == null ? null : com.aoe2mod.building.BuildingHitbox.box(worldPosition, b, buildingVariant, getBuildingRot());
    }

    /** Ghi chỗ ở (population) mà công trình này cho chủ của nó. */
    private void registerHousing() {
        if (owner != null && level instanceof net.minecraft.server.level.ServerLevel sl) {
            if (getKind().housing() > 0) com.aoe2mod.pop.PopData.setHousing(sl, owner, worldPosition, getKind().housing());
            if (getKind() == com.aoe2mod.economy.AreaKind.TOWN_CENTER) {                 // Chinese: Town Center cho thêm 15 chỗ ở (chỉ cập nhật khi chủ online để biết civ)
                net.minecraft.server.level.ServerPlayer op = sl.getServer().getPlayerList().getPlayer(owner);
                if (op != null) {
                    com.aoe2mod.civ.Civ oc = com.aoe2mod.civ.CivData.getCiv(op);
                    com.aoe2mod.pop.PopData.setBonusHousing(sl, owner, worldPosition, oc != null && "chinese".equals(oc.id) ? 15 : 0);
                }
            }
            if (com.aoe2mod.game.DefeatData.isKeyKind(getKind())) com.aoe2mod.game.DefeatData.setKey(sl, owner, worldPosition, true);   // công trình quan trọng cho luật thua
        }
    }

    /** Lõi bị phá: bỏ chỗ ở, gỡ hitbox, báo client. */
    public void onDestroyed(net.minecraft.server.level.ServerLevel sl) {
        if (owner != null && getKind() == com.aoe2mod.economy.AreaKind.HOUSE
                && com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).age(owner) >= 3) {          // bonus Mongols từ Imperial Age (trước là tech Nomads)
            net.minecraft.server.level.ServerPlayer mp = sl.getServer().getPlayerList().getPlayer(owner);
            com.aoe2mod.civ.Civ mc = mp == null ? null : com.aoe2mod.civ.CivData.getCiv(mp);
            if (mc != null && "mongols".equals(mc.id)) com.aoe2mod.pop.PopData.keepAsNomad(sl, owner, worldPosition);   // nhà mất vẫn giữ chỗ ở
        }
        com.aoe2mod.pop.PopData.removeHousing(sl, worldPosition);
        com.aoe2mod.game.DefeatData.removeKey(sl, worldPosition);
        com.aoe2mod.building.Building b = getBuilding();
        if (b != null) com.aoe2mod.building.BuildingHitbox.unseal(sl, worldPosition, b, buildingVariant, getBuildingRot());
    }

    /** Lính đang đồn trú trong công trình này (Garrison, v344). */
    public final com.aoe2mod.building.GarrisonStore garrison = new com.aoe2mod.building.GarrisonStore();

    public int getGarrisonCount() { return garrisonCount; }
    private int garrisonCount;

    /** Kho đổi: lưu và báo client (số lính hiển thị trên bảng). */
    /** v712: id các bản hiển thị lính đồn trú trên nóc tháp (không lưu; xem GarrisonDisplay). */
    public final java.util.List<java.util.UUID> garrisonDisplay = new java.util.ArrayList<>();

    public void garrisonChanged() {
        garrisonCount = garrison.size();
        if (level instanceof net.minecraft.server.level.ServerLevel gl) com.aoe2mod.building.GarrisonDisplay.sync(gl, this);
        setChanged();
        syncToClients();
    }

    @Nullable public BlockPos getRally() { return rally; }

    public void setRally(@Nullable BlockPos pos) { this.rally = pos == null ? null : pos.immutable(); setChanged(); }

    public OwnedBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OWNED.get(), pos, state);
    }

    public AreaKind getKind() {
        return ((OwnedBlock) getBlockState().getBlock()).kind;
    }

    @Nullable
    public UUID getOwner() { return owner; }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
        syncToClients();
        registerHousing();
    }


    /** v319: gửi trạng thái (chủ, loại công trình...) xuống client: minimap cần chủ để tô màu; trước đây client luôn thấy chủ = null nên ô xám. */
    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag t = saveWithoutMetadata();
        t.remove(com.aoe2mod.building.GarrisonStore.KEY);              // client chỉ cần số lượng, không cần NBT của từng lính
        t.putInt("GarrisonN", garrison.size());
        return t;
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    private void syncToClients() {
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            AreaRegistry.add(level, this);
            if (owner != null && com.aoe2mod.game.MatchControl.isStale(level, gen)) {
                com.aoe2mod.game.MatchControl.queueStale(level, worldPosition);       // của ván trước /aoe2 newgame: dọn, không tính chỗ ở / công trình quan trọng
            } else {
                if (gen < 0) { gen = com.aoe2mod.game.MatchControl.generation(level); setChanged(); }
                registerHousing();
            }
            com.aoe2mod.network.HitboxSync.markDirty(level);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof net.minecraft.server.level.ServerLevel dl) com.aoe2mod.building.GarrisonDisplay.clear(dl, this);
        if (level != null && !level.isClientSide) {
            AreaRegistry.remove(level, worldPosition);
            com.aoe2mod.network.HitboxSync.markDirty(level);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (owner != null) tag.putUUID("Owner", owner);
        if (rally != null) tag.putLong("Rally", rally.asLong());
        if (!stored.isEmpty()) { net.minecraft.nbt.ListTag sl2 = new net.minecraft.nbt.ListTag(); for (String x : stored) sl2.add(net.minecraft.nbt.StringTag.valueOf(x)); tag.put("Stored", sl2); }
        if (mimic != null) tag.put("Mimic", net.minecraft.nbt.NbtUtils.writeBlockState(mimic));
        if (!buildingId.isEmpty()) { tag.putString("Building", buildingId); tag.putInt("BuildingRot", buildingRot); tag.putString("BuildingVariant", buildingVariant); }
        if (hp >= 0F) tag.putFloat("Hp", hp);
        if (gen >= 0) tag.putInt("Gen", gen);
        if (gateMode != 0) tag.putInt("GateMode", gateMode);
        if (!lostPos.isEmpty()) {
            net.minecraft.nbt.ListTag ll = new net.minecraft.nbt.ListTag();
            for (int i = 0; i < lostPos.size(); i++) {
                CompoundTag c = new CompoundTag();
                c.putLong("P", lostPos.get(i).asLong());
                c.put("S", net.minecraft.nbt.NbtUtils.writeBlockState(lostState.get(i)));
                ll.add(c);
            }
            tag.put("Lost", ll);
        }
        garrison.save(tag);
        if (!queue.isEmpty()) {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            for (String q : queue) list.add(net.minecraft.nbt.StringTag.valueOf(q));
            tag.put("Queue", list);
            tag.putInt("Progress", progress);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        rally = tag.contains("Rally") ? BlockPos.of(tag.getLong("Rally")) : null;
        mimic = tag.contains("Mimic") ? net.minecraft.nbt.NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("Mimic")) : null;
        stored.clear();
        for (net.minecraft.nbt.Tag x : tag.getList("Stored", 8)) stored.add(x.getAsString());
        buildingId = tag.getString("Building");
        buildingRot = tag.getInt("BuildingRot");
        buildingVariant = tag.getString("BuildingVariant");
        hp = tag.contains("Hp") ? tag.getFloat("Hp") : -1F;
        gen = tag.contains("Gen") ? tag.getInt("Gen") : -1;
        gateMode = tag.getInt("GateMode");
        lostPos.clear(); lostState.clear();
        for (net.minecraft.nbt.Tag t : tag.getList("Lost", 10)) {
            CompoundTag c = (CompoundTag) t;
            lostPos.add(BlockPos.of(c.getLong("P")));
            lostState.add(net.minecraft.nbt.NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), c.getCompound("S")));
        }
        garrison.load(tag);
        garrisonCount = tag.contains("GarrisonN") ? tag.getInt("GarrisonN") : garrison.size();
        queue.clear();
        for (net.minecraft.nbt.Tag t : tag.getList("Queue", 8)) queue.add(t.getAsString());
        progress = tag.getInt("Progress");
    }

    // ------------------------------------------------------------------ huấn luyện (RTS)
    public List<String> getQueue() { return queue; }

    /** v805: đẩy hàng đợi của công trình này vào bảng hàng đợi chung của chủ (nếu chủ đang online). */
    public void syncGlobalQueue() {
        if (owner == null || !(level instanceof net.minecraft.server.level.ServerLevel sl)) return;
        net.minecraft.server.level.ServerPlayer op = sl.getServer().getPlayerList().getPlayer(owner);
        if (op != null) com.aoe2mod.network.ModNetwork.sendQueue(op, worldPosition, this);
    }

    /** v810: thả một lính đã cất khi có chỗ ở. */
    private void releaseStored(net.minecraft.server.level.ServerLevel sl, BlockPos pos) {
        String item = stored.get(0);
        int need = com.aoe2mod.unit.UnitPop.of(item);
        net.minecraft.server.level.ServerPlayer op = sl.getServer().getPlayerList().getPlayer(owner);
        boolean ai = op == null && com.aoe2mod.game.ai.AiPlayers.isAi(sl.getServer(), owner);
        if (op == null && !ai) return;
        if (op != null ? com.aoe2mod.pop.PopData.capped(op, need) : com.aoe2mod.pop.PopData.capped(sl.getServer(), owner, need)) return;
        stored.remove(0);
        setChanged();
        if (op != null) { spawnTrained(sl, pos, op, item); com.aoe2mod.game.MatchStats.unit(owner, item); }
        else { spawnTrainedFor(sl, pos, owner, item, new net.minecraft.world.entity.Mob[1]); com.aoe2mod.game.MatchStats.unit(owner, item); }
    }

    public List<String> getStored() { return stored; }

    /** v805 (RoN): công trình sập thì hoàn tiền cả hàng đợi (người chơi online). */
    public void refundQueue() {
        if (owner == null || queue.isEmpty() || !(level instanceof net.minecraft.server.level.ServerLevel sl)) return;
        net.minecraft.server.level.ServerPlayer op = sl.getServer().getPlayerList().getPlayer(owner);
        if (op == null) return;
        com.aoe2mod.civ.Civ civ = com.aoe2mod.civ.CivData.getCiv(op);
        com.aoe2mod.tech.PlayerTechData td = com.aoe2mod.tech.PlayerTechData.get(sl.getServer());
        java.util.List<String> all = new ArrayList<>(queue);
        all.addAll(stored);
        stored.clear();
        for (String it : all) {
            int[] c = com.aoe2mod.tech.MilTech.cost(it, td.techs(owner), civ == null ? "" : civ.id, td.age(owner));
            if (c == null) continue;
            com.aoe2mod.economy.ResourceData.add(op, com.aoe2mod.economy.ResourceType.FOOD, c[0]);
            com.aoe2mod.economy.ResourceData.add(op, com.aoe2mod.economy.ResourceType.WOOD, c[1]);
            com.aoe2mod.economy.ResourceData.add(op, com.aoe2mod.economy.ResourceType.GOLD, c[2]);
            com.aoe2mod.economy.ResourceData.add(op, com.aoe2mod.economy.ResourceType.STONE, c[3]);
        }
        queue.clear();
        progress = 0;
        com.aoe2mod.network.ModNetwork.sendQueue(op, worldPosition, this);
    }
    public int getProgress() { return progress; }

    /** Cheat: nếu mục đang nghiên cứu ở đầu hàng đợi là công nghệ thì cho xong ngay ở tick kế tiếp. Trả về true nếu có. */
    public boolean finishResearchNow() {
        if (queue.isEmpty() || !com.aoe2mod.tech.QueueItems.isTech(queue.get(0))) return false;
        int[] c = com.aoe2mod.tech.QueueItems.cost(queue.get(0));
        if (c == null) return false;
        progress = c[4];
        setChanged();
        return true;
    }

    /**
     * Xếp một mục (id đơn vị hoặc "tech:<id>") vào hàng đợi, trừ tiền ngay.
     * Trả về khóa lang của lỗi hoặc null nếu được. Chế độ Creative bỏ qua điều kiện Age và công trình (không bỏ qua giá).
     */
    @Nullable
    public String enqueue(net.minecraft.server.level.ServerPlayer player, String item) {
        String err = enqueueCore(player.server, player.serverLevel(), player.getUUID(), com.aoe2mod.civ.CivData.getCiv(player),
                player.getAbilities().instabuild, c -> com.aoe2mod.economy.ResourceData.spend(player, c[0], c[1], c[2], c[3]), item);
        if (err == null && com.aoe2mod.tech.QueueItems.tech(item) == null && com.aoe2mod.pop.PopData.capped(player)) {
            player.displayClientMessage(Component.translatable("message.aoe2.pop.full"), true);       // vẫn xếp hàng, nhưng sẽ chờ nhà mới
        }
        return err;
    }

    /** Người chơi máy (AiPlayers): xếp hàng theo UUID, trả tiền từ kho chủ ảo (Economy). Cùng luật như người chơi, không Creative. */
    @Nullable
    public String enqueueFor(net.minecraft.server.MinecraftServer server, java.util.UUID id, String item) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) return "message.aoe2.train.invalid";
        return enqueueCore(server, sl, id, com.aoe2mod.civ.Owners.civ(server, id), false,
                c -> com.aoe2mod.game.Economy.spend(server, id, c[0], c[1], c[2], c[3]), item);
    }

    @Nullable
    private String enqueueCore(net.minecraft.server.MinecraftServer server, net.minecraft.server.level.ServerLevel lvl, java.util.UUID id,
                               @Nullable com.aoe2mod.civ.Civ civ, boolean creative, java.util.function.Predicate<int[]> pay, String item) {
        if (com.aoe2mod.game.DefeatData.isDefeated(server, id)) return "message.aoe2.surrender.defeated";
        if (queue.size() >= MAX_QUEUE) return "message.aoe2.train.full";
        com.aoe2mod.tech.PlayerTechData td = com.aoe2mod.tech.PlayerTechData.get(server);
        int age = td.age(id);
        String civId = civ == null ? "" : civ.id;
        int[] cost;
        com.aoe2mod.tech.Tech tech = com.aoe2mod.tech.QueueItems.tech(item);
        if (tech != null) {
            if (tech.building() != getKind()) return "message.aoe2.train.invalid";
            if (civ != null && !civ.has(tech.id())) return "message.aoe2.civ.unavailable";
            if (tech.isAge()) {
                if (age >= tech.toAge()) return "message.aoe2.tech.done";
                if (age < tech.toAge() - 1) return "message.aoe2.tech.age";
                for (String q : queue) {
                    com.aoe2mod.tech.Tech other = com.aoe2mod.tech.QueueItems.tech(q);
                    if (other != null && other.isAge()) return "message.aoe2.tech.queued";
                }
                if (!creative && !com.aoe2mod.tech.Techs.hasBuildings(
                        com.aoe2mod.economy.AreaRegistry.countByOwner(lvl, id), tech.toAge())) {
                    return "message.aoe2.tech.buildings";
                }
            } else {
                if (td.has(id, tech.id())) return "message.aoe2.tech.done";
                if (queue.contains(item)) return "message.aoe2.tech.queued";
                if (age < tech.minAge() && !creative) return "message.aoe2.tech.age";
                if (tech.requires() != null && !td.has(id, tech.requires())) return "message.aoe2.tech.requires";
            }
            cost = com.aoe2mod.tech.MilTech.cost(item, td.techs(id), civId, age);      // Chinese: công nghệ rẻ hơn theo Age
        } else {
            com.aoe2mod.economy.TrainRecipe r = com.aoe2mod.economy.TrainRecipe.byId(getKind(), item);
            if (r == null) return "message.aoe2.train.invalid";
            if (civ != null && !civ.has(r.id())) return "message.aoe2.civ.unavailable";
            boolean sandbox = com.aoe2mod.game.MatchControl.sandbox(server);                    // v943: Sandbox mở khoá mọi lính
            if (!sandbox && com.aoe2mod.economy.TrainRecipe.needsTech(getKind(), r.id(), td.techs(id))) return "message.aoe2.civ.unavailable";   // Huskarl ở Barracks cần Anarchy
            if (com.aoe2mod.economy.TrainRecipe.civBlocked(getKind(), r.id(), civId)) return "message.aoe2.civ.unavailable";
            if (!creative && !sandbox && com.aoe2mod.economy.TrainRecipe.needsBuilding(getKind(), r.id(), com.aoe2mod.economy.AreaRegistry.countByOwner(lvl, id)))
                return "message.aoe2.train.needs_" + com.aoe2mod.economy.TrainRecipe.requiredBuilding(getKind(), r.id()).name().toLowerCase();
            if (age < r.minAge() && !creative) return "message.aoe2.train.age";
            int capMax = com.aoe2mod.economy.TrainRecipe.maxAlive(r.id());
            if (capMax > 0) {                                                  // v433: giới hạn số lượng (Scara tối đa 6, tính cả hàng đợi)
                int have = 0;
                for (String q : queue) if (q.equals(r.id())) have++;
                for (net.minecraft.world.entity.Entity en : lvl.getAllEntities())
                    if (en instanceof com.aoe2mod.entity.AoeUnitEntity au && au.isAlive() && au.getUnit().id.equals(r.id()) && au.getOwnerUUID().map(id::equals).orElse(false)) have++;
                if (have >= capMax) return "message.aoe2.train.limit";
            }
            cost = com.aoe2mod.tech.MilTech.cost(item, td.techs(id), civId, age);   // Supplies + Goths: bộ binh rẻ hơn
        }
        if (cost == null) return "message.aoe2.train.invalid";
        if (!pay.test(cost)) return "message.aoe2.train.cost";
        queue.add(item);
        setChanged();
        syncGlobalQueue();
        return null;
    }

    /** Hủy một mục trong hàng đợi, hoàn đủ tiền. */
    public void cancel(net.minecraft.server.level.ServerPlayer player, int index) {
        if (index < 0 || index >= queue.size()) return;
        com.aoe2mod.civ.Civ cancelCiv = com.aoe2mod.civ.CivData.getCiv(player);
        com.aoe2mod.tech.PlayerTechData cancelTd = com.aoe2mod.tech.PlayerTechData.get(player.server);
        int[] c = com.aoe2mod.tech.MilTech.cost(queue.remove(index), cancelTd.techs(player.getUUID()), cancelCiv == null ? "" : cancelCiv.id, cancelTd.age(player.getUUID()));
        if (c != null) {
            com.aoe2mod.economy.ResourceData.add(player, com.aoe2mod.economy.ResourceType.FOOD, c[0]);
            com.aoe2mod.economy.ResourceData.add(player, com.aoe2mod.economy.ResourceType.WOOD, c[1]);
            com.aoe2mod.economy.ResourceData.add(player, com.aoe2mod.economy.ResourceType.GOLD, c[2]);
            com.aoe2mod.economy.ResourceData.add(player, com.aoe2mod.economy.ResourceType.STONE, c[3]);
        }
        if (index == 0) progress = 0;
        setChanged();
        syncGlobalQueue();
    }

    private static boolean isMilitaryKind(com.aoe2mod.economy.AreaKind k) {
        return k == com.aoe2mod.economy.AreaKind.BARRACKS || k == com.aoe2mod.economy.AreaKind.STABLE
                || k == com.aoe2mod.economy.AreaKind.SIEGE_WORKSHOP || k == com.aoe2mod.economy.AreaKind.WITCH_HUT
                || k == com.aoe2mod.economy.AreaKind.CRYPT || k == com.aoe2mod.economy.AreaKind.SWAMP_NEST;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OwnedBlockEntity be) {
        if (!be.garrison.isEmpty() && level instanceof net.minecraft.server.level.ServerLevel gh && level.getGameTime() % 20L == 7L) com.aoe2mod.building.Garrison.tick(gh, be);
        if ((be.getKind().defends() || com.aoe2mod.building.Garrison.bonePit(be)) && level instanceof net.minecraft.server.level.ServerLevel dl) com.aoe2mod.building.BuildingDefense.tick(dl, be);
        if (level instanceof net.minecraft.server.level.ServerLevel el && level.getGameTime() % 10 == (be.getBlockPos().getX() & 7)) com.aoe2mod.building.BuildingHealth.damageEffects(el, be);
        if (be.getKind().isGate() && level instanceof net.minecraft.server.level.ServerLevel gl) com.aoe2mod.building.GateLogic.tick(gl, be);
        if (!be.stored.isEmpty() && be.owner != null && level instanceof net.minecraft.server.level.ServerLevel stl && level.getGameTime() % 20L == 11L) be.releaseStored(stl, pos);
        if (be.queue.isEmpty() || be.owner == null || !(level instanceof net.minecraft.server.level.ServerLevel sl)) return;
        if (com.aoe2mod.play.PlayStyleData.current(level) != com.aoe2mod.play.PlayStyle.RTS) return;
        net.minecraft.server.level.ServerPlayer owner = sl.getServer().getPlayerList().getPlayer(be.owner);
        boolean ai = owner == null && com.aoe2mod.game.ai.AiPlayers.isAi(sl.getServer(), be.owner);   // người chơi máy: không cần online
        if (owner == null && !ai) return;                     // chủ offline: tạm dừng
        String item = be.queue.get(0);
        int[] c = com.aoe2mod.tech.QueueItems.cost(item);
        if (c == null) { be.queue.remove(0); be.progress = 0; be.setChanged(); return; }
        int add = com.aoe2mod.tech.CheatData.aegis(level) ? c[4] : com.aoe2mod.tech.CheatData.speed(level);   // aegis: xong ngay
        if (be.getKind() == com.aoe2mod.economy.AreaKind.STABLE && !com.aoe2mod.tech.QueueItems.isTech(item)
                && level.getGameTime() % 5 < 2 && com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).has(be.owner, "chivalry")) add *= 2;   // Chivalry: Stable nhanh hơn 40%
        if (be.getKind() == com.aoe2mod.economy.AreaKind.STABLE && !com.aoe2mod.tech.QueueItems.isTech(item)
                && level.getGameTime() % 10 == 0 && com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).has(be.owner, "yam_network")) add *= 2;   // Yam Network (Mongols): Stable nhanh hơn ~10%
        if (be.getKind() == com.aoe2mod.economy.AreaKind.BARRACKS && !com.aoe2mod.tech.QueueItems.isTech(item)
                && com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).has(be.owner, "perfusion")) add *= 2;   // Perfusion (Goths): Barracks nhanh gấp đôi
        if (level.getGameTime() % 5 == 0 && !com.aoe2mod.tech.QueueItems.isTech(item)) {                      // bonus đồng đội: toà huấn luyện nhanh hơn 20%
            String teamCiv = com.aoe2mod.civ.TeamBonus.fasterBuildingCiv(be.getKind());
            if (teamCiv != null && com.aoe2mod.civ.TeamBonus.has(sl.getServer(), be.owner, teamCiv)) add *= 2;
        }
        if (level.getGameTime() % 3 == 0 && !com.aoe2mod.tech.QueueItems.isTech(item) && isMilitaryKind(be.getKind())
                && false) add += 0;
        be.progress += add;
        if (owner != null && level.getGameTime() % 20 == 3) be.syncGlobalQueue();
        if (owner != null && level.getGameTime() % 20 == 0 && be.progress < c[4]) com.aoe2mod.network.ModNetwork.refreshTrainMenu(owner, pos, be);
        if (be.progress < c[4]) return;
        com.aoe2mod.tech.Tech tech = com.aoe2mod.tech.QueueItems.tech(item);
        int need = tech == null ? com.aoe2mod.unit.UnitPop.of(item) : 0;      // v539: đơn vị chiếm nhiều chỗ ở
        if (tech == null && (owner != null ? com.aoe2mod.pop.PopData.capped(owner, need) : com.aoe2mod.pop.PopData.capped(sl.getServer(), be.owner, need))) {
            if (be.getKind() == com.aoe2mod.economy.AreaKind.BARRACKS && be.stored.size() < MAX_STORED
                    && com.aoe2mod.tech.PlayerTechData.get(sl.getServer()).has(be.owner, "mass_burial")) {      // v810: Mass Burials: cất lại, hàng đợi chạy tiếp
                be.stored.add(item);
                be.progress = 0;
                be.queue.remove(0);
                be.setChanged();
                be.syncGlobalQueue();
                return;
            }
            be.progress = c[4];                               // đã huấn luyện xong nhưng hết chỗ ở: giữ nguyên, chờ xây thêm nhà
            if (owner != null && level.getGameTime() % 100 == 0) {
                owner.displayClientMessage(Component.translatable("message.aoe2.pop.full"), true);
                com.aoe2mod.network.ModNetwork.refreshTrainMenu(owner, pos, be);
            }
            return;
        }
        be.progress = 0;
        be.queue.remove(0);
        be.setChanged();
        if (owner == null) {                                  // người chơi máy
            if (tech != null) finishTechFor(sl, be.owner, tech);
            else { spawnTrainedFor(sl, pos, be.owner, item, new net.minecraft.world.entity.Mob[1]); com.aoe2mod.game.MatchStats.unit(be.owner, item); }
            return;
        }
        if (tech != null) {
            finishTech(sl, owner, tech);
        } else {
            String made = spawnTrained(sl, pos, owner, item);
            com.aoe2mod.game.MatchStats.unit(owner.getUUID(), item);
            owner.displayClientMessage(Component.translatable("message.aoe2.train.done",
                    com.aoe2mod.unit.UnitNames.of(made, com.aoe2mod.civ.TeamBonus.civOf(sl.getServer(), owner.getUUID()))), true);
        }
        com.aoe2mod.network.ModNetwork.refreshTrainMenu(owner, pos, be);
        be.syncGlobalQueue();
    }

    /** Nghiên cứu xong: lên Age, hoặc ghi nhận nâng cấp rồi đổi lính hiện có. */
    public static void finishTech(net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer owner,
                                  com.aoe2mod.tech.Tech tech) {
        net.minecraft.server.MinecraftServer server = level.getServer();
        com.aoe2mod.tech.PlayerTechData.complete(server, owner.getUUID(), tech);
        if (tech.isAge()) {
            owner.displayClientMessage(Component.translatable("message.aoe2.age.reached",
                    Component.translatable("age.aoe2." + com.aoe2mod.tech.Age.byOrdinal(tech.toAge()).key)), false);
        } else {
            if (tech.isUpgrade()) com.aoe2mod.tech.UnitUpgrades.convertAll(server, owner.getUUID(), tech.from());
            else com.aoe2mod.tech.UnitUpgrades.refreshAll(server, owner.getUUID());
            owner.displayClientMessage(Component.translatable("message.aoe2.tech.researched",
                    com.aoe2mod.tech.QueueItems.techName(tech)), false);
        }
        level.playSound(null, owner.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    /** Người chơi máy nghiên cứu xong: ghi nhận, đổi / làm mới lính (không thông báo). */
    public static void finishTechFor(net.minecraft.server.level.ServerLevel level, java.util.UUID owner, com.aoe2mod.tech.Tech tech) {
        net.minecraft.server.MinecraftServer server = level.getServer();
        com.aoe2mod.tech.PlayerTechData.complete(server, owner, tech);
        if (tech.isAge()) return;
        if (tech.isUpgrade()) com.aoe2mod.tech.UnitUpgrades.convertAll(server, owner, tech.from());
        else com.aoe2mod.tech.UnitUpgrades.refreshAll(server, owner);
    }

    /** Người chơi máy: sinh đơn vị ở cửa công trình, rồi đưa tới điểm tập hợp như người chơi. */
    public static String spawnTrainedFor(net.minecraft.server.level.ServerLevel level, BlockPos core, java.util.UUID owner, String id,
                                         net.minecraft.world.entity.Mob[] made) {
        String resolved = spawnAtFor(level, findExit(level, core), owner, id, made);
        if (made[0] != null && level.getBlockEntity(core) instanceof OwnedBlockEntity be && be.rally != null && !be.rally.equals(core)) applyRally(level, made[0], be.rally);
        return resolved;
    }

    /** Như spawnAt nhưng chủ là UUID (người chơi máy / chủ ảo): civ và màu lấy theo Owners. Xe buôn không hỗ trợ. */
    public static String spawnAtFor(net.minecraft.server.level.ServerLevel level, BlockPos at, java.util.UUID owner, String id,
                                    @Nullable net.minecraft.world.entity.Mob[] out) {
        net.minecraft.server.MinecraftServer server = level.getServer();
        com.aoe2mod.civ.Civ civ = com.aoe2mod.civ.Owners.civ(server, owner);
        com.aoe2mod.civ.PlayerColor color = com.aoe2mod.civ.Owners.color(server, owner);
        net.minecraft.world.entity.Mob mob;
        if (id.equals("villager")) {
            com.aoe2mod.entity.VillagerUnit v = com.aoe2mod.registry.ModEntities.VILLAGER.get().create(level);
            if (v == null) return id;
            v.adoptScenario(owner, civ, color);
            mob = v;
        } else {
            id = com.aoe2mod.tech.Techs.resolve(com.aoe2mod.tech.PlayerTechData.get(server).techs(owner), id);
            com.aoe2mod.unit.UnitType type;
            try { type = com.aoe2mod.unit.UnitType.byId(id); } catch (IllegalArgumentException ex) { return id; }
            com.aoe2mod.entity.AoeUnitEntity u = com.aoe2mod.registry.ModEntities.UNITS.get(type).get().create(level);
            if (u == null) return id;
            u.adoptScenario(owner, civ, color);
            u.setCommand(com.aoe2mod.unit.UnitCommand.IDLE);
            u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);
            mob = u;
        }
        mob.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
        if (mob instanceof com.aoe2mod.entity.AoeUnitEntity u) u.adoptScenario(owner, civ, color);       // nhuộm giáp vừa trang bị theo màu đội
        level.addFreshEntity(mob);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, mob.getX(), mob.getY() + 0.5D, mob.getZ(), 35, 0.4D, 0.5D, 0.4D, 0.1D);      // v756 như RoN: 35 hạt POOF khi spawn
        if (out != null && out.length > 0) out[0] = mob;
        return id;
    }

    /** Tạo đơn vị mới ở chỗ trống ngoài trời gần lõi (ra khỏi sảnh qua cửa). Trả về id đơn vị thật sự (sau nâng cấp). */
    public static String spawnTrained(net.minecraft.server.level.ServerLevel level, BlockPos core,
                                       net.minecraft.server.level.ServerPlayer owner, String id) {
        net.minecraft.world.entity.Mob[] made = new net.minecraft.world.entity.Mob[1];
        return spawnTrainedMob(level, core, owner, id, made);
    }

    /** Như spawnTrained, và out[0] là thực thể vừa tạo (GameTest dùng để theo dõi lính ra theo điểm tập hợp). */
    public static String spawnTrainedMob(net.minecraft.server.level.ServerLevel level, BlockPos core,
                                          net.minecraft.server.level.ServerPlayer owner, String id, net.minecraft.world.entity.Mob[] made) {
        String resolved = spawnAt(level, findExit(level, core), owner, id, made);
        if (made[0] instanceof com.aoe2mod.entity.TradeCartEntity cart) cart.setHome(core);
        if (made[0] != null && level.getBlockEntity(core) instanceof OwnedBlockEntity be && be.rally != null) {
            if (be.rally.equals(core)) com.aoe2mod.building.Garrison.enter(level, be, made[0]);          // điểm tập hợp đặt lên chính công trình: lính mới vào đồn trú (nhà quân sự 10 chỗ)
            else applyRally(level, made[0], be.rally);
        }
        return resolved;
    }

    /** Đưa đơn vị mới ra tới điểm tập hợp: lính đi tới đó; dân làng làm việc nếu đó là tài nguyên, không thì đi tới đó. */
    public static void applyRally(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Mob mob, BlockPos rally) {
        if (mob instanceof com.aoe2mod.entity.AoeUnitEntity u) {
            u.setTarget(null);
            u.setRally(rally);
            u.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
        } else if (mob instanceof com.aoe2mod.entity.VillagerUnit v) {
            var w = com.aoe2mod.network.ModNetwork.GroupOrder.workFor(level, rally, -1);
            if (w != null) {
                v.setProfession(w.prof());
                v.setWorkSite(w.site());
            } else {
                v.getNavigation().moveTo(rally.getX() + 0.5D, rally.getY(), rally.getZ() + 0.5D, 1.0D);
            }
        }
    }

    /** Tạo đơn vị `id` (đã áp dụng nâng cấp của chủ) tại `at`, thuộc về `owner`, đứng yên chờ lệnh. */
    public static String spawnAt(net.minecraft.server.level.ServerLevel level, BlockPos at,
                                 net.minecraft.server.level.ServerPlayer owner, String id) {
        return spawnAt(level, at, owner, id, null);
    }

    /** Như trên; nếu `out` khác null thì out[0] là thực thể vừa tạo. */
    public static String spawnAt(net.minecraft.server.level.ServerLevel level, BlockPos at,
                                 net.minecraft.server.level.ServerPlayer owner, String id, @Nullable net.minecraft.world.entity.Mob[] out) {
        net.minecraft.world.entity.Mob mob;
        if (id.equals("villager")) {
            com.aoe2mod.entity.VillagerUnit v = com.aoe2mod.registry.ModEntities.VILLAGER.get().create(level);
            if (v == null) return id;
            v.setOwner(owner);
            mob = v;
        } else if (id.equals("trade_cart")) {
            com.aoe2mod.entity.TradeCartEntity c = com.aoe2mod.registry.ModEntities.TRADE_CART.get().create(level);
            if (c == null) return id;
            c.setOwner(owner);
            mob = c;
        } else {
            id = com.aoe2mod.tech.Techs.resolve(com.aoe2mod.tech.PlayerTechData.get(level.getServer()).techs(owner.getUUID()), id);
            com.aoe2mod.entity.AoeUnitEntity u = com.aoe2mod.registry.ModEntities.UNITS.get(com.aoe2mod.unit.UnitType.byId(id)).get().create(level);
            if (u == null) return id;
            u.setOwner(owner);
            u.setCommand(com.aoe2mod.unit.UnitCommand.IDLE);       // RTS: lính đứng chờ lệnh nhưng tự tìm / đuổi địch
            u.setStance(com.aoe2mod.unit.UnitStance.AGGRESSIVE);   // RTS: mặc định thế Aggressive
            mob = u;
        }
        mob.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
        level.addFreshEntity(mob);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, mob.getX(), mob.getY() + 0.5D, mob.getZ(), 35, 0.4D, 0.5D, 0.4D, 0.1D);      // v756 như RoN: 35 hạt POOF khi spawn
        if (out != null && out.length > 0) out[0] = mob;
        return id;
    }

    /** Chỗ sinh lính: ngoài trời, bên ngoài vùng chiếm của công trình (không sinh bên trong nhà). */
    private static BlockPos findExit(Level level, BlockPos core) {
        AreaKind kind = level.getBlockEntity(core) instanceof OwnedBlockEntity be ? be.getKind() : AreaKind.TOWN_CENTER;
        return com.aoe2mod.building.BuildingExits.exitFor(level, core, kind);
    }
}
