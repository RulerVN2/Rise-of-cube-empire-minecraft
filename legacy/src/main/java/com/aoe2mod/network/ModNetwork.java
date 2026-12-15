package com.aoe2mod.network;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.civ.Civ;
import com.aoe2mod.civ.CivData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/** Gói tin cho bảng chọn nền văn minh. */
public final class ModNetwork {
    private static final String VERSION = "19";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Aoe2Mod.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, OpenCivScreen.class, OpenCivScreen::encode, OpenCivScreen::decode, OpenCivScreen::handle);
        CHANNEL.registerMessage(id++, DropText.class, DropText::encode, DropText::decode, DropText::handle);
        CHANNEL.registerMessage(id++, SelectCiv.class, SelectCiv::encode, SelectCiv::decode, SelectCiv::handle);
        CHANNEL.registerMessage(id++, SyncResources.class, SyncResources::encode, SyncResources::decode, SyncResources::handle);
        CHANNEL.registerMessage(id++, OpenVillagerMenu.class, OpenVillagerMenu::encode, OpenVillagerMenu::decode, OpenVillagerMenu::handle);
        CHANNEL.registerMessage(id++, VillagerOrder.class, VillagerOrder::encode, VillagerOrder::decode, VillagerOrder::handle);
        CHANNEL.registerMessage(id++, OpenUnitMenu.class, OpenUnitMenu::encode, OpenUnitMenu::decode, OpenUnitMenu::handle);
        CHANNEL.registerMessage(id++, UnitOrder.class, UnitOrder::encode, UnitOrder::decode, UnitOrder::handle);
        CHANNEL.registerMessage(id++, RequestUnitMenu.class, RequestUnitMenu::encode, RequestUnitMenu::decode, RequestUnitMenu::handle);
        CHANNEL.registerMessage(id++, RequestCivScreen.class, RequestCivScreen::encode, RequestCivScreen::decode, RequestCivScreen::handle);
        CHANNEL.registerMessage(id++, GroupOrder.class, GroupOrder::encode, GroupOrder::decode, GroupOrder::handle);
        CHANNEL.registerMessage(id++, SyncPlayStyle.class, SyncPlayStyle::encode, SyncPlayStyle::decode, SyncPlayStyle::handle);
        CHANNEL.registerMessage(id++, OpenTrainMenu.class, OpenTrainMenu::encode, OpenTrainMenu::decode, OpenTrainMenu::handle);
        CHANNEL.registerMessage(id++, TrainOrder.class, TrainOrder::encode, TrainOrder::decode, TrainOrder::handle);
        CHANNEL.registerMessage(id++, SyncTech.class, SyncTech::encode, SyncTech::decode, SyncTech::handle);
        CHANNEL.registerMessage(id++, RtsRecenter.class, RtsRecenter::encode, RtsRecenter::decode, RtsRecenter::handle);
        CHANNEL.registerMessage(id++, RtsUse.class, RtsUse::encode, RtsUse::decode, RtsUse::handle);
        CHANNEL.registerMessage(id++, RtsPlace.class, RtsPlace::encode, RtsPlace::decode, RtsPlace::handle);
        CHANNEL.registerMessage(id++, RtsFarm.class, RtsFarm::encode, RtsFarm::decode, RtsFarm::handle);
        CHANNEL.registerMessage(id++, SetRally.class, SetRally::encode, SetRally::decode, SetRally::handle);
        CHANNEL.registerMessage(id++, TowerFocus.class, TowerFocus::encode, TowerFocus::decode, TowerFocus::handle);
        CHANNEL.registerMessage(id++, GateMode.class, GateMode::encode, GateMode::decode, GateMode::handle);
        CHANNEL.registerMessage(id++, SyncPop.class, SyncPop::encode, SyncPop::decode, SyncPop::handle);
        CHANNEL.registerMessage(id++, SyncAllyVision.class, SyncAllyVision::encode, SyncAllyVision::decode, SyncAllyVision::handle);
        CHANNEL.registerMessage(id++, HitboxSync.Msg.class, HitboxSync.Msg::encode, HitboxSync.Msg::decode, HitboxSync.Msg::handle);
        CHANNEL.registerMessage(id++, GloomSync.Msg.class, GloomSync.Msg::encode, GloomSync.Msg::decode, GloomSync.Msg::handle);   // v651
        CHANNEL.registerMessage(id++, LobbyFill.Msg.class, LobbyFill.Msg::encode, LobbyFill.Msg::decode, LobbyFill.Msg::handle);   // v945: ảnh nền xem trước Custom map
        CHANNEL.registerMessage(id++, SyncMarket.class, SyncMarket::encode, SyncMarket::decode, SyncMarket::handle);
        CHANNEL.registerMessage(id++, DiplomacyAction.class, DiplomacyAction::encode, DiplomacyAction::decode, DiplomacyAction::handle);
        CHANNEL.registerMessage(id++, DiplomacyState.class, DiplomacyState::encode, DiplomacyState::decode, DiplomacyState::handle);
        CHANNEL.registerMessage(id++, RtsWall.class, RtsWall::encode, RtsWall::decode, RtsWall::handle);
        CHANNEL.registerMessage(id++, SyncOwnFar.class, SyncOwnFar::encode, SyncOwnFar::decode, SyncOwnFar::handle);
        CHANNEL.registerMessage(id++, SyncMatch.class, SyncMatch::encode, SyncMatch::decode, SyncMatch::handle);
        CHANNEL.registerMessage(id++, LobbyAction.class, LobbyAction::encode, LobbyAction::decode, LobbyAction::handle);
        CHANNEL.registerMessage(id++, AttackAlert.class, AttackAlert::encode, AttackAlert::decode, AttackAlert::handle);
        CHANNEL.registerMessage(id++, DayNight.class, DayNight::encode, DayNight::decode, DayNight::handle);
        CHANNEL.registerMessage(id++, UseAbility.class, UseAbility::encode, UseAbility::decode, UseAbility::handle);
        CHANNEL.registerMessage(id++, RtsFarmAround.class, RtsFarmAround::encode, RtsFarmAround::decode, RtsFarmAround::handle);
        CHANNEL.registerMessage(id++, ResourceQuery.class, ResourceQuery::encode, ResourceQuery::decode, ResourceQuery::handle);
        CHANNEL.registerMessage(id++, ResourceReply.class, ResourceReply::encode, ResourceReply::decode, ResourceReply::handle);
        CHANNEL.registerMessage(id++, GarrisonRelease.class, GarrisonRelease::encode, GarrisonRelease::decode, GarrisonRelease::handle);
        CHANNEL.registerMessage(id++, CustomStart.class, CustomStart::encode, CustomStart::decode, CustomStart::handle);
        CHANNEL.registerMessage(id++, ScenarioObjectives.class, ScenarioObjectives::encode, ScenarioObjectives::decode, ScenarioObjectives::handle);
        CHANNEL.registerMessage(id++, ScenarioResult.class, ScenarioResult::encode, ScenarioResult::decode, ScenarioResult::handle);
        CHANNEL.registerMessage(id++, FoundCapital.class, FoundCapital::encode, FoundCapital::decode, FoundCapital::handle);
        CHANNEL.registerMessage(id++, DummyCarry.class, DummyCarry::encode, DummyCarry::decode, DummyCarry::handle);
        CHANNEL.registerMessage(id++, DummyMove.class, DummyMove::encode, DummyMove::decode, DummyMove::handle);
        CHANNEL.registerMessage(id++, MatchResultSound.class, MatchResultSound::encode, MatchResultSound::decode, MatchResultSound::handle);
        CHANNEL.registerMessage(id++, SyncStarts.class, SyncStarts::encode, SyncStarts::decode, SyncStarts::handle);
        CHANNEL.registerMessage(id++, MatchSummary.class, MatchSummary::encode, MatchSummary::decode, MatchSummary::handle);
        CHANNEL.registerMessage(id++, PortalChange.class, PortalChange::encode, PortalChange::decode, PortalChange::handle);
        CHANNEL.registerMessage(id++, QueueSync.class, QueueSync::encode, QueueSync::decode, QueueSync::handle);
    }

    /** Server → người chơi: mở bảng chọn civ (current = civ đang dùng, "" nếu chưa chọn). */
    public static void openCivScreen(ServerPlayer player) {
        Civ civ = CivData.getCiv(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenCivScreen(civ == null ? "" : civ.id, CivData.getColor(player).ordinal()));
    }

    public record OpenCivScreen(String current, int color) {
        static void encode(OpenCivScreen m, FriendlyByteBuf buf) { buf.writeUtf(m.current); buf.writeVarInt(m.color); }
        static OpenCivScreen decode(FriendlyByteBuf buf) { return new OpenCivScreen(buf.readUtf(32), buf.readVarInt()); }

        static void handle(OpenCivScreen m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientHooks.openCivScreen(m.current, m.color)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server: chọn civ. */
    public record SelectCiv(String civ, int color) {
        static void encode(SelectCiv m, FriendlyByteBuf buf) { buf.writeUtf(m.civ); buf.writeVarInt(m.color); }
        static SelectCiv decode(FriendlyByteBuf buf) { return new SelectCiv(buf.readUtf(32), buf.readVarInt()); }

        static void handle(SelectCiv m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                Civ civ = Civ.byId(m.civ);
                if (player == null || civ == null) return;
                CivData.setColor(player, com.aoe2mod.civ.PlayerColor.byOrdinal(m.color));
                CivData.setCiv(player, civ);
                player.displayClientMessage(Component.translatable("message.aoe2.civ.chosen",
                        Component.translatable("civ.aoe2." + civ.id)), true);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: mở bảng ra lệnh cho một Villager (nghề hiện tại, đã có ruộng chưa). */
    public static void openVillagerMenu(ServerPlayer player, com.aoe2mod.entity.VillagerUnit v) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new OpenVillagerMenu(v.getId(), v.getProfession().ordinal(), v.hasFarm()));
    }

    public record OpenVillagerMenu(int entityId, int profession, boolean hasFarm) {
        static void encode(OpenVillagerMenu m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.entityId); buf.writeVarInt(m.profession); buf.writeBoolean(m.hasFarm);
        }
        static OpenVillagerMenu decode(FriendlyByteBuf buf) {
            return new OpenVillagerMenu(buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
        }

        static void handle(OpenVillagerMenu m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientHooks.openVillagerMenu(m.entityId, m.profession, m.hasFarm)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server: lệnh cho Villager. action 0..n = đặt nghề (Profession.ordinal), 100 = dựng ruộng. */
    public record VillagerOrder(int entityId, int action) {
        public static final int BUILD_FARM = 100;

        static void encode(VillagerOrder m, FriendlyByteBuf buf) { buf.writeVarInt(m.entityId); buf.writeVarInt(m.action); }
        static VillagerOrder decode(FriendlyByteBuf buf) { return new VillagerOrder(buf.readVarInt(), buf.readVarInt()); }

        static void handle(VillagerOrder m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (!(p.level().getEntity(m.entityId) instanceof com.aoe2mod.entity.VillagerUnit v)) return;
                if (!v.getOwnerUUID().filter(p.getUUID()::equals).isPresent() || v.distanceToSqr(p) > 1024.0D * 1024.0D) return;
                if (m.action == BUILD_FARM) {
                    v.orderFarm(p);
                } else {
                    v.setWorkSite(null);
                    v.setBuildSite(null);
                    v.setProfession(com.aoe2mod.economy.Profession.byOrdinal(m.action));
                    p.displayClientMessage(Component.translatable("message.aoe2.villager.profession",
                            Component.translatable("profession.aoe2." + v.getProfession().key())), true);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static final double GROUP_RADIUS = 32.0D;

    /** Server → người chơi: mở bảng lệnh của một đơn vị (kèm số lính cùng loại gần đó). */
    public static void openUnitMenu(ServerPlayer player, com.aoe2mod.entity.AoeUnitEntity u) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenUnitMenu(u.getId(), u.getUnit().id,
                u.getCommand().ordinal(), u.getStance().ordinal(), u.sameTypeNearby(GROUP_RADIUS).size()));
    }

    public record OpenUnitMenu(int entityId, String unitId, int command, int stance, int groupCount) {
        static void encode(OpenUnitMenu m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.entityId); buf.writeUtf(m.unitId); buf.writeVarInt(m.command);
            buf.writeVarInt(m.stance); buf.writeVarInt(m.groupCount);
        }
        static OpenUnitMenu decode(FriendlyByteBuf buf) {
            return new OpenUnitMenu(buf.readVarInt(), buf.readUtf(64), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
        }

        static void handle(OpenUnitMenu m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientHooks.openUnitMenu(m.entityId, m.unitId, m.command, m.stance, m.groupCount)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server: xin mở bảng lệnh của đơn vị đang nhìn (phím V). */
    public record RequestUnitMenu(int entityId) {
        static void encode(RequestUnitMenu m, FriendlyByteBuf buf) { buf.writeVarInt(m.entityId); }
        static RequestUnitMenu decode(FriendlyByteBuf buf) { return new RequestUnitMenu(buf.readVarInt()); }

        static void handle(RequestUnitMenu m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (p.level().getEntity(m.entityId) instanceof com.aoe2mod.entity.AoeUnitEntity u
                        && u.getOwnerUUID().filter(p.getUUID()::equals).isPresent() && u.distanceToSqr(p) < 1024.0D * 1024.0D) {
                    openUnitMenu(p, u);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * Client → server: lệnh cho lính. action 0..3 = UnitCommand (3 = MOVE tới chỗ người chơi đứng),
     * 10..12 = UnitStance, 20 = tự hủy. group = áp cho mọi lính cùng loại trong GROUP_RADIUS.
     */
    public record UnitOrder(int entityId, int action, boolean group) {
        public static final int STANCE_BASE = 10, DISBAND = 20, DETONATE = 21;

        static void encode(UnitOrder m, FriendlyByteBuf buf) { buf.writeVarInt(m.entityId); buf.writeVarInt(m.action); buf.writeBoolean(m.group); }
        static UnitOrder decode(FriendlyByteBuf buf) { return new UnitOrder(buf.readVarInt(), buf.readVarInt(), buf.readBoolean()); }

        static void handle(UnitOrder m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (!(p.level().getEntity(m.entityId) instanceof com.aoe2mod.entity.AoeUnitEntity u)) return;
                if (!u.getOwnerUUID().filter(p.getUUID()::equals).isPresent() || u.distanceToSqr(p) > 1024.0D * 1024.0D) return;
                java.util.List<com.aoe2mod.entity.AoeUnitEntity> targets = m.group ? u.sameTypeNearby(GROUP_RADIUS) : java.util.List.of(u);
                for (com.aoe2mod.entity.AoeUnitEntity t : targets) {
                    if (m.action == DISBAND) {
                        if (p.level() instanceof net.minecraft.server.level.ServerLevel sl)
                            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, t.getX(), t.getY() + 1.0, t.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
                        if (t.getVehicle() != null) t.getVehicle().discard();
                        t.discard();
                    } else if (m.action == DETONATE) {
                        com.aoe2mod.game.HordeMonsters.ignite(t);
                    } else if (m.action >= STANCE_BASE) {
                        t.setStance(com.aoe2mod.unit.UnitStance.byOrdinal(m.action - STANCE_BASE));
                    } else {
                        com.aoe2mod.unit.UnitCommand c = com.aoe2mod.unit.UnitCommand.byOrdinal(m.action);
                        if (c == com.aoe2mod.unit.UnitCommand.MOVE) t.orderMove(p.blockPosition());
                        else t.setCommand(c);
                    }
                }
                p.displayClientMessage(Component.translatable(m.action == DISBAND ? "message.aoe2.unit.disbanded"
                        : m.action == DETONATE ? "message.aoe2.unit.detonate" : "message.aoe2.unit.ordered", targets.size()), true);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * Client → server: lệnh cho một nhóm lính đang chọn (chế độ chỉ huy, phím G).
     * action: 0..2 = UnitCommand, 3 = đi tới pos (xếp đội hình), 10..12 = UnitStance, 20 = tự hủy, 30 = tấn công targetId.
     */
    public record GroupOrder(int[] ids, int action, net.minecraft.core.BlockPos pos, int targetId) {
        public static final int ATTACK = 30;
        /** Chuột phải của camera RTS: dân làng tới làm việc ở pos (hoặc săn targetId), lính chỉ đi tới pos. */
        public static final int GATHER = 31;
        /** v685: Call to Arms (dân vào Town Center gần nhất), Back to Work (thả dân ra), bật/tắt tự sửa, Shift + chuột phải công trường = xếp hàng xây. */
        public static final int CALL_TO_ARMS = 39, BACK_TO_WORK = 40, AUTOREPAIR = 41, GATHER_QUEUE = 42, MILITIA = 47;   // v863: MILITIA was 43 = MOUNT, so mounting ran the militia call
        /** Lệnh cho vũ khí công thành đánh công trình kẻ thù có lõi ở pos (lính khác chỉ đi tới gần). */
        public static final int ATTACK_BUILDING = 32;
        /** Dân làng đang chọn đem tài nguyên đang mang về kho gần nhất (RoN: D). */
        public static final int RETURN = 33;
        /** Foot archer đang chọn lên Wagon Laager (targetId) đang cắm chân (Hold). */
        public static final int BOARD = 34;
        /** Cắm Wagon Laager đang chọn xuống đất vĩnh viễn (nút Plant). */
        public static final int PLANT = 35;
        /** Garrison: lính / dân làng đang chọn vào công trình có lõi ở pos, hoặc (targetId >= 0) lên xe ram đó. */
        public static final int GARRISON = 36;
        /** Thả hết người trong xe ram đang chọn (hoặc xe ram targetId). */
        public static final int UNGARRISON = 37;
        /** v657: Creeper đang chọn tự châm ngòi nổ (nút Detonate). */
        public static final int DETONATE = 38;
        /** v732: cưỡi kiểu RoN: targetId = con thú; EJECT: thú đang chọn thả người cưỡi xuống. */
        public static final int MOUNT = 43, EJECT = 44;
        /** v733: RoN ConsumeSlime: targetId = Slime cùng chủ bị ăn. */
        public static final int CONSUME = 45;
        /** v863: RoN Attack on the ground = attack-move: walk to pos but fight every enemy met on the way. */
        public static final int ATTACK_MOVE = 46;
        /** v932: RoN Attack Ground: lính bắn xa bắn xuống điểm đất (pos). */
        public static final int ATTACK_GROUND = 48;
        private static final int MAX_UNITS = 150;

        static void encode(GroupOrder m, FriendlyByteBuf buf) {
            buf.writeVarIntArray(m.ids); buf.writeVarInt(m.action); buf.writeBlockPos(m.pos); buf.writeVarInt(m.targetId);
        }
        static GroupOrder decode(FriendlyByteBuf buf) {
            return new GroupOrder(buf.readVarIntArray(MAX_UNITS), buf.readVarInt(), buf.readBlockPos(), buf.readVarInt());
        }

        static void handle(GroupOrder m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                java.util.List<com.aoe2mod.entity.AoeUnitEntity> units = new java.util.ArrayList<>();
                java.util.List<com.aoe2mod.entity.VillagerUnit> villagers = new java.util.ArrayList<>();
                java.util.List<com.aoe2mod.entity.TradeCartEntity> carts = new java.util.ArrayList<>();
                for (int id : m.ids) {
                    net.minecraft.world.entity.Entity e = p.level().getEntity(id);
                    if (e == null || !e.isAlive() || e.distanceToSqr(p) >= 1024.0D * 1024.0D) continue;
                    if (e instanceof com.aoe2mod.entity.AoeUnitEntity u && u.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) units.add(u);
                    else if (e instanceof com.aoe2mod.entity.VillagerUnit v && v.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) villagers.add(v);
                    else if (e instanceof com.aoe2mod.entity.TradeCartEntity c && c.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) carts.add(c);
                }
                if (units.isEmpty() && villagers.isEmpty() && carts.isEmpty()) return;
                if (units.isEmpty() && villagers.isEmpty()) {                       // v303: chỉ chọn xe buôn: chỉ nhận lệnh đi tới
                    if (m.action != GATHER && m.action != com.aoe2mod.unit.UnitCommand.MOVE.ordinal()) return;
                    net.minecraft.core.BlockPos cd = m.action == GATHER ? m.pos.above() : m.pos;
                    int ci = 0;
                    for (com.aoe2mod.entity.TradeCartEntity c : carts) { c.orderMove(cd, ci++, carts.size()); }
                    p.displayClientMessage(Component.translatable("message.aoe2.trade.manual"), true);
                    return;
                }
                if (m.action == UnitOrder.DISBAND) {
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) {
                        if (p.level() instanceof net.minecraft.server.level.ServerLevel sl)
                            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, t.getX(), t.getY() + 1.0, t.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
                        if (t.getVehicle() != null) t.getVehicle().discard();
                        t.discard();
                    }
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) v.discard();
                    p.displayClientMessage(Component.translatable("message.aoe2.unit.disbanded", units.size() + villagers.size()), true);
                    return;
                }
                if (m.action == DETONATE) {
                    int n = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) if (com.aoe2mod.game.HordeMonsters.ignite(t)) n++;
                    if (n > 0) p.displayClientMessage(Component.translatable("message.aoe2.unit.detonate", n), true);
                    return;
                }
                if (m.action == PLANT) {
                    int n = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) if (t.canPlant()) { t.plant(); n++; }
                    if (n > 0) p.displayClientMessage(Component.literal("Wagon Laager planted: it can no longer be moved."), true);
                    return;
                }
                if (m.action == BOARD) {
                    if (!(p.level().getEntity(m.targetId) instanceof com.aoe2mod.entity.AoeUnitEntity w) || !w.isAlive()
                            || !w.getUnit().tags.contains("siege_wagon") || w.getOwnerUUID().filter(p.getUUID()::equals).isEmpty()) return;
                    if (!w.isPlanted()) {
                        p.displayClientMessage(Component.literal("Plant the Wagon Laager first (Plant button; it can never be moved again)."), true);
                        return;
                    }
                    int idx = 0, n = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) if (t != w && t.getUnit().tags.contains("foot_archer")) n++;
                    if (n == 0) return;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) {
                        if (t == w || !t.getUnit().tags.contains("foot_archer")) continue;
                        if (t.getVehicle() == w) continue;
                        moveTo(t, w.blockPosition(), idx++, n);
                        t.orderBoard(w.getUUID());
                    }
                    p.displayClientMessage(Component.literal("Foot archers boarding the Wagon Laager (" + Math.min(n, 4) + " seats max)."), true);
                    return;
                }
                if (m.action == GARRISON) {
                    if (!(p.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
                    int sent = 0;
                    if (m.targetId >= 0) {                                      // lên xe ram
                        if (!(sl.getEntity(m.targetId) instanceof com.aoe2mod.entity.AoeUnitEntity ram) || !ram.isAlive()
                                || ram.getOwnerUUID().filter(p.getUUID()::equals).isEmpty()) return;
                        int free = com.aoe2mod.building.Garrison.ramCapacity(ram.getUnit().id) - ram.riders.size();
                        java.util.List<net.minecraft.world.entity.Mob> riders = new java.util.ArrayList<>();
                        for (com.aoe2mod.entity.AoeUnitEntity t : units) if (t != ram && com.aoe2mod.building.Garrison.canRideOn(ram, t)) riders.add(t);
                        for (com.aoe2mod.entity.VillagerUnit v : villagers) riders.add(v);
                        for (net.minecraft.world.entity.Mob r : riders) {
                            if (sent >= free) break;
                            ((com.aoe2mod.entity.GarrisonAgent) r).orderGarrison(null, ram.getId(), r.tickCount + 600);
                            sent++;
                        }
                        p.displayClientMessage(Component.translatable(sent == 0 ? "message.aoe2.garrison.none" : "message.aoe2.garrison.ram", sent), true);
                        return;
                    }
                    com.aoe2mod.block.OwnedBlockEntity be = com.aoe2mod.building.BuildingHealth.at(sl, m.pos);
                    if (be == null || be.getOwner() == null || !be.getOwner().equals(p.getUUID()) || !com.aoe2mod.building.Garrison.enterable(be)
                            || !com.aoe2mod.building.BuildingHealth.isBuilding(be)) {
                        p.displayClientMessage(Component.translatable("message.aoe2.garrison.cant"), true);
                        return;
                    }
                    int free = com.aoe2mod.building.Garrison.capacityOf(be) - be.garrison.size();
                    if (free <= 0) { p.displayClientMessage(Component.translatable("message.aoe2.garrison.full"), true); return; }
                    java.util.List<net.minecraft.world.entity.Mob> walkers = new java.util.ArrayList<>();
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) if (com.aoe2mod.building.Garrison.canEnterBe(be, t)) walkers.add(t);
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) if (com.aoe2mod.building.Garrison.canEnterBe(be, v)) walkers.add(v);
                    for (net.minecraft.world.entity.Mob r : walkers) {
                        if (sent >= free) break;
                        ((com.aoe2mod.entity.GarrisonAgent) r).orderGarrison(be.getBlockPos(), -1, r.tickCount + 1200);
                        sent++;
                    }
                    p.displayClientMessage(Component.translatable(sent == 0 ? "message.aoe2.garrison.none" : "message.aoe2.garrison.go", sent), true);
                    return;
                }
                if (m.action == GATHER_QUEUE) {
                    if (!villagers.isEmpty()) assignBuild(p, villagers, m.pos, true);
                    return;
                }
                if (m.action == AUTOREPAIR) {
                    boolean on = !villagers.get(0).autoRepair;
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) v.autoRepair = on;
                    p.displayClientMessage(Component.translatable(on ? "message.aoe2.autorepair.on" : "message.aoe2.autorepair.off"), true);
                    return;
                }
                if (m.action == MILITIA) {                       // v786: dân làng gần Town Center thành Militia (cần Governor Center)
                    com.aoe2mod.game.MilitiaConversion.call(p, villagers);
                    return;
                }
                if (m.action == CALL_TO_ARMS || m.action == BACK_TO_WORK) {
                    if (!(p.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
                    java.util.List<com.aoe2mod.block.OwnedBlockEntity> tcs = new java.util.ArrayList<>();
                    for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.coresOf(sl, p.getUUID()))
                        if (be.getKind() == com.aoe2mod.economy.AreaKind.TOWN_CENTER && com.aoe2mod.building.BuildingHealth.isBuilding(be)) tcs.add(be);
                    if (m.action == BACK_TO_WORK) {
                        int out = 0;
                        for (com.aoe2mod.entity.AoeUnitEntity t : units) if (t.getTags().contains(com.aoe2mod.game.MilitiaConversion.TAG)) { com.aoe2mod.game.MilitiaConversion.backToVillager(sl, t, p.getUUID()); out++; }
                        for (com.aoe2mod.block.OwnedBlockEntity be : tcs) out += com.aoe2mod.building.Garrison.releaseVillagers(sl, be);
                        p.displayClientMessage(Component.translatable("message.aoe2.backtowork", out), true);
                        return;
                    }
                    java.util.Map<com.aoe2mod.block.OwnedBlockEntity, Integer> free = new java.util.HashMap<>();
                    for (com.aoe2mod.block.OwnedBlockEntity be : tcs) free.put(be, com.aoe2mod.building.Garrison.capacity(be.getKind()) - be.garrison.size());
                    int sent = 0;
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) {
                        com.aoe2mod.block.OwnedBlockEntity best = null;
                        for (com.aoe2mod.block.OwnedBlockEntity be : tcs)
                            if (free.get(be) > 0 && (best == null || be.getBlockPos().distSqr(v.blockPosition()) < best.getBlockPos().distSqr(v.blockPosition()))) best = be;
                        if (best == null) break;
                        free.merge(best, -1, Integer::sum);
                        v.orderGarrison(best.getBlockPos(), -1, v.tickCount + 1200);
                        sent++;
                    }
                    p.displayClientMessage(Component.translatable(sent == 0 ? "message.aoe2.garrison.none" : "message.aoe2.calltoarms", sent), true);
                    if (sent > 0) sl.playSound(null, villagers.get(0).blockPosition(), net.minecraft.sounds.SoundEvents.BELL_BLOCK, net.minecraft.sounds.SoundSource.NEUTRAL, 0.5F, 1.0F);   // v885 RoN: BELL
                    return;
                }
                if (m.action == UNGARRISON) {
                    if (!(p.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
                    int n = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) if (!t.riders.isEmpty()) n += com.aoe2mod.building.Garrison.releaseRiders(sl, t);
                    p.displayClientMessage(Component.translatable("message.aoe2.garrison.out", n), true);
                    return;
                }
                if (m.action == RETURN) {
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) v.forceDeliver = v.getCarried() > 0;
                    return;
                }
                if (m.action == MOUNT) {                                       // v732: như RoN MountGoal
                    if (!(p.level().getEntity(m.targetId) instanceof com.aoe2mod.entity.AoeUnitEntity mt) || !mt.isAlive()
                            || mt.getOwnerUUID().filter(p.getUUID()::equals).isEmpty()) return;
                    if (!com.aoe2mod.entity.AoeUnitEntity.mountTech(mt.getUnit().id).isEmpty() && !com.aoe2mod.tech.PlayerTechData.get(p.server).techs(p.getUUID()).contains(com.aoe2mod.entity.AoeUnitEntity.mountTech(mt.getUnit().id))) {
                        p.displayClientMessage(Component.translatable("message.aoe2.mount.tech", Component.translatable("tech.aoe2." + com.aoe2mod.entity.AoeUnitEntity.mountTech(mt.getUnit().id))), true);
                        return;
                    }
                    if (mt.isVehicle()) { p.displayClientMessage(Component.translatable("message.aoe2.mount.taken"), true); return; }
                    com.aoe2mod.entity.AoeUnitEntity best = null;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units)
                        if (mt.isMountFor(t) && !t.isPassenger() && (best == null || t.distanceToSqr(mt) < best.distanceToSqr(mt))) best = t;
                    if (best == null) { p.displayClientMessage(Component.translatable("message.aoe2.mount.none"), true); return; }
                    best.orderMount(mt.getUUID());
                    mt.getNavigation().stop();
                    p.displayClientMessage(Component.translatable("message.aoe2.mount.go"), true);
                    return;
                }
                if (m.action == CONSUME) {                                     // v733: Slime ăn Slime (RoN ConsumeSlime)
                    if (!(p.level().getEntity(m.targetId) instanceof com.aoe2mod.entity.AoeUnitEntity food) || !food.isAlive()
                            || food.getOwnerUUID().filter(p.getUUID()::equals).isEmpty() || !food.isSizedSlime()) return;
                    com.aoe2mod.entity.AoeUnitEntity best = null;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units)
                        if (t.canConsume(food) && (best == null || t.distanceToSqr(food) < best.distanceToSqr(food))) best = t;
                    if (best == null) { p.displayClientMessage(Component.translatable("message.aoe2.consume.cant"), true); return; }
                    best.orderConsume(food.getUUID());
                    food.getNavigation().stop();
                    p.displayClientMessage(Component.translatable("message.aoe2.consume.go"), true);
                    return;
                }
                if (m.action == EJECT) {
                    int n = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) {
                        com.aoe2mod.entity.AoeUnitEntity mt = t.getVehicle() instanceof com.aoe2mod.entity.AoeUnitEntity v && v.isMountFor(t) ? v : t;
                        for (net.minecraft.world.entity.Entity r : new java.util.ArrayList<>(mt.getPassengers()))
                            if (r instanceof com.aoe2mod.entity.AoeUnitEntity a && mt.isMountFor(a)) { a.stopRiding(); a.setCommand(com.aoe2mod.unit.UnitCommand.HOLD); n++; }
                    }
                    p.displayClientMessage(Component.translatable("message.aoe2.mount.ejected", n), true);
                    return;
                }
                {                                                              // v732: chọn người cưỡi = điều khiển con thú (như RoN), người cưỡi tự bắn
                    java.util.List<com.aoe2mod.entity.AoeUnitEntity> mounts = new java.util.ArrayList<>();
                    for (com.aoe2mod.entity.AoeUnitEntity t : units)
                        if (t.getVehicle() instanceof com.aoe2mod.entity.AoeUnitEntity mt && mt.isMountFor(t) && !units.contains(mt) && !mounts.contains(mt)) mounts.add(mt);
                    units.addAll(mounts);
                }
                if (m.action < UnitOrder.STANCE_BASE) {                         // v949 (RoN resetBehaviours): lệnh mới huỷ việc cũ (đồn trú, lên xe, cưỡi, ăn Slime...) trước khi nhận việc mới
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) t.resetBehaviours();
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) v.orderGarrison(null, -1, 0);
                }
                {                                                              // tiếng "Hrmm!" xác nhận lệnh (tạm dùng giọng dân làng Minecraft)
                    net.minecraft.world.entity.Entity voice = !units.isEmpty() ? units.get(0) : villagers.get(0);
                    voice.playSound(com.aoe2mod.unit.UnitVoices.ack(voice), 0.9F, (m.action == ATTACK || m.action == ATTACK_BUILDING) ? 0.8F : 1.0F);
                }
                if (m.action == ATTACK_BUILDING) {
                    if (!(p.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
                    com.aoe2mod.block.OwnedBlockEntity be = com.aoe2mod.building.BuildingHealth.at(sl, m.pos);
                    if (be == null || !com.aoe2mod.building.BuildingHealth.isEnemy(sl, p.getUUID(), be)) {
                        p.displayClientMessage(Component.translatable("message.aoe2.siege.notenemy"), true);
                        return;
                    }
                    int idx = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) {
                        if (t.isEngineer()) {                                    // War Engineer: đi tới công trình kẻ thù và đặt thuốc nổ
                            t.setTarget(null);
                            t.setCommand(com.aoe2mod.unit.UnitCommand.WANDER);
                            t.setChargeTarget(m.pos);
                            idx++;
                            continue;
                        }
                        if (t.getUnit().isSiege() || com.aoe2mod.entity.goal.UnitBuildingAttackGoal.canAttackBuildings(t)) {
                            t.setRally(null);
                            t.setTarget(null);
                            t.setCommand(com.aoe2mod.unit.UnitCommand.WANDER);
                            t.setSiegeTarget(m.pos);
                        } else {
                            net.minecraft.world.phys.Vec3 cp = com.aoe2mod.building.BuildingHealth.closestPoint(be, t.position());
                            net.minecraft.world.phys.Vec3 away = t.position().subtract(cp);
                            away = away.lengthSqr() < 1.0E-4D ? new net.minecraft.world.phys.Vec3(0.0D, 0.0D, -1.0D) : away.normalize();
                            moveTo(t, net.minecraft.core.BlockPos.containing(cp.add(away.scale(2.5D))), idx, units.size());
                        }
                        idx++;
                    }
                } else if (m.action == ATTACK) {
                    if (!(p.level().getEntity(m.targetId) instanceof net.minecraft.world.entity.LivingEntity target) || !target.isAlive()
                            || target == p || units.stream().anyMatch(u -> u == target)) return;
                    if (target instanceof com.aoe2mod.entity.AoeUnitEntity ta && ta.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) return;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) {
                        t.setRally(null);
                        t.setCommand(com.aoe2mod.unit.UnitCommand.WANDER);   // không bị kéo về chủ / đứng yên: đuổi theo mục tiêu
                        t.setSiegeTarget(null);
                        t.setTarget(target);
                    }
                } else if (m.action == ATTACK_GROUND) {
                    int n = units.size(), idx = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) {
                        if ((t.getUnit().isRanged() && !t.getUnit().isSiege()) || (t.getUnit().isSiege() && !t.getUnit().tags.contains("siege_ram") && !t.getUnit().tags.contains("siege_fork")
                                && !t.getUnit().tags.contains("siege_wagon") && !t.getUnit().tags.contains("engineer"))) {      // v955: vũ khí công thành cũng bắn xuống đất (RoN)
                            t.setRally(null);
                            t.setCommand(com.aoe2mod.unit.UnitCommand.WANDER);
                            t.setSiegeTarget(null);
                            t.setTarget(null);
                            t.groundTarget = m.pos;
                        } else moveTo(t, m.pos, idx, n);
                        idx++;
                    }
                } else if (m.action == ATTACK_MOVE) {
                    int n = units.size() + villagers.size(), idx = 0;
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) { moveTo(t, m.pos, idx++, n); t.attackMove = true; }
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) {
                        v.setWorkSite(null);
                        v.setBuildSite(null);
                        v.setProfession(com.aoe2mod.economy.Profession.IDLE);
                        v.manualMove = true;
                        v.getNavigation().moveTo(m.pos.getX() + 0.5, m.pos.getY(), m.pos.getZ() + 0.5, 1.0D);
                    }
                } else if (m.action == GATHER && !villagers.isEmpty() && m.targetId < 0 && assignRepair(p, villagers, m.pos)) {
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) moveTo(t, m.pos.above(), units.indexOf(t), units.size());
                } else if (m.action == GATHER && !villagers.isEmpty() && m.targetId < 0 && assignBuild(p, villagers, m.pos)) {
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) moveTo(t, m.pos.above(), units.indexOf(t), units.size());
                } else if (m.action == GATHER && !villagers.isEmpty() && assignWork(p, villagers, m.pos, m.targetId)) {
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) moveTo(t, m.pos.above(), units.indexOf(t), units.size());
                } else if (m.action == GATHER || m.action == com.aoe2mod.unit.UnitCommand.MOVE.ordinal()) {
                    int n = units.size() + villagers.size() + carts.size();
                    int idx = 0;
                    net.minecraft.core.BlockPos dest = m.action == GATHER ? m.pos.above() : m.pos;
                    for (com.aoe2mod.entity.TradeCartEntity c : carts) c.orderMove(dest, idx++, n);
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) moveTo(t, dest, idx++, n);
                    for (com.aoe2mod.entity.VillagerUnit v : villagers) {
                        int cols = (int) Math.ceil(Math.sqrt(n));
                        int rows = (n + cols - 1) / cols;
                        double ox = 0.0D, oz = 0.0D;                           // v456: bỏ đội hình lưới
                        idx++;
                        v.setWorkSite(null);
                        v.setBuildSite(null);
                        v.setProfession(com.aoe2mod.economy.Profession.IDLE);
                        v.manualMove = true;
                        v.getNavigation().moveTo(dest.getX() + 0.5 + ox, dest.getY(), dest.getZ() + 0.5 + oz, 1.0D);
                    }
                } else if (m.action >= UnitOrder.STANCE_BASE) {
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) t.setStance(com.aoe2mod.unit.UnitStance.byOrdinal(m.action - UnitOrder.STANCE_BASE));
                } else {
                    com.aoe2mod.unit.UnitCommand uc = com.aoe2mod.unit.UnitCommand.byOrdinal(m.action);
                    for (com.aoe2mod.entity.AoeUnitEntity t : units) {
                        if (uc == com.aoe2mod.unit.UnitCommand.IDLE || uc == com.aoe2mod.unit.UnitCommand.HOLD) {   // v863 (RoN Stop / Hold): drop the current order
                            t.setTarget(null);
                            t.setRally(null);
                            t.setSiegeTarget(null);
                            t.getNavigation().stop();
                        }
                        t.setCommand(uc);
                    }
                    if (uc == com.aoe2mod.unit.UnitCommand.IDLE) for (com.aoe2mod.entity.VillagerUnit v : villagers) {   // RoN Stop on workers: stop working
                        v.setWorkSite(null);
                        v.setBuildSite(null);
                        v.setProfession(com.aoe2mod.economy.Profession.IDLE);
                        v.getNavigation().stop();
                    }
                }
                p.displayClientMessage(Component.translatable("message.aoe2.unit.ordered", units.size() + villagers.size()), true);
            });
            ctx.get().setPacketHandled(true);
        }

        /** Lính đi tới điểm trong đội hình lưới (i / n). */
        private static void moveTo(com.aoe2mod.entity.AoeUnitEntity t, net.minecraft.core.BlockPos pos, int i, int n) {
            int cols = (int) Math.ceil(Math.sqrt(n));
            int rows = (n + cols - 1) / cols;
            double ox = 0.0D, oz = 0.0D;                                   // v456: bỏ đội hình lưới, mọi người đi thẳng tới điểm bấm
            t.resetBehaviours();
            t.setTarget(null);
            t.attackMove = false;
            t.setRally(net.minecraft.core.BlockPos.containing(pos.getX() + 0.5 + ox, pos.getY(), pos.getZ() + 0.5 + oz));
            t.setCommand(com.aoe2mod.unit.UnitCommand.MOVE);
        }

        /** Việc tìm được ở một điểm: nghề + khối/thú cần làm. */
        public record Work(com.aoe2mod.economy.Profession prof, net.minecraft.core.BlockPos site) {}

        /** Xác định nghề theo thứ nằm ở pos (cây, mỏ, bụi quả, ruộng, bãi cá) hoặc con thú targetId; null nếu không có gì để làm. */
        @javax.annotation.Nullable
        public static Work workFor(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, int targetId) {
            com.aoe2mod.economy.Profession prof = null;
            net.minecraft.core.BlockPos site = pos;
            if (targetId >= 0 && level.getEntity(targetId) instanceof net.minecraft.world.entity.LivingEntity prey && prey.isAlive()
                    && com.aoe2mod.economy.GatherRates.forKill(prey.getType()) != null) {
                prof = com.aoe2mod.economy.Profession.HUNTER;
                site = prey.blockPosition();
            } else {
                // chỉ nhận thứ nằm ngay chỗ bấm (±1 khối); đất đá tự nhiên bên dưới mặt đất không tính => bấm đất là đi tới đó
                double best = Double.MAX_VALUE;
                net.minecraft.world.level.block.state.BlockState clicked = level.getBlockState(pos);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            net.minecraft.core.BlockPos q = pos.offset(dx, dy, dz);
                            net.minecraft.world.level.block.state.BlockState st = level.getBlockState(q);
                            com.aoe2mod.economy.GatherRates.Gain g = com.aoe2mod.economy.GatherRates.forBlock(st);
                            if (g == null && (st.getBlock() instanceof com.aoe2mod.block.FieldCropBlock || st.getBlock() instanceof com.aoe2mod.block.FieldSoilBlock))
                                g = new com.aoe2mod.economy.GatherRates.Gain(com.aoe2mod.economy.ResourceType.FOOD, 8);      // ruộng: bấm lúa non hay đất ruộng đều nhận việc làm ruộng
                            if (g == null || (double) (dx * dx + dy * dy + dz * dz) >= best) continue;
                            if (com.aoe2mod.economy.GatherRates.isOre(st) ? com.aoe2mod.economy.AreaRegistry.isInsideBuildingStrict(level, q) : com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, q)) continue;
                            if (g.type() == com.aoe2mod.economy.ResourceType.STONE && !(q.equals(pos) && exposedBlock(level, q))) continue;   // đá chỉ khi bấm đúng vào khối lộ thiên
                            best = dx * dx + dy * dy + dz * dz;
                            site = q;
                            prof = professionOf(g, st);
                        }
                    }
                }
                if (prof == null && clicked.is(net.minecraft.tags.BlockTags.LEAVES)) {      // bấm vào tán lá: tìm thân cây bên dưới
                    for (int dy = 0; dy >= -9 && prof == null; dy--) {
                        for (int dx = -3; dx <= 3; dx++) {
                            for (int dz = -3; dz <= 3; dz++) {
                                net.minecraft.core.BlockPos q = pos.offset(dx, dy, dz);
                                if (level.getBlockState(q).is(net.minecraft.tags.BlockTags.LOGS) && !com.aoe2mod.economy.AreaRegistry.isInsideBuilding(level, q) && (double) (dx * dx + dz * dz) < best) {
                                    best = dx * dx + dz * dz;
                                    site = q;
                                    prof = com.aoe2mod.economy.Profession.LUMBERJACK;
                                }
                            }
                        }
                    }
                }
            }
            return prof == null ? null : new Work(prof, site);
        }

        private static boolean exposedBlock(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos p) {
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
                if (!level.getBlockState(p.relative(d)).isSolidRender(level, p.relative(d))) return true;
            }
            return false;
        }

        private static com.aoe2mod.economy.Profession professionOf(com.aoe2mod.economy.GatherRates.Gain g, net.minecraft.world.level.block.state.BlockState st) {
            boolean fish = st.getBlock() instanceof com.aoe2mod.block.DepositBlock d && d.kind == com.aoe2mod.economy.DepositKind.FISH;
            return switch (g.type()) {
                case WOOD -> com.aoe2mod.economy.Profession.LUMBERJACK;
                case GOLD -> com.aoe2mod.economy.Profession.GOLD_MINER;
                case STONE -> com.aoe2mod.economy.Profession.STONE_MINER;
                default -> fish ? com.aoe2mod.economy.Profession.FISHER : com.aoe2mod.economy.Profession.FARMER;
            };
        }

        private static boolean assignWork(ServerPlayer p, java.util.List<com.aoe2mod.entity.VillagerUnit> villagers,
                                          net.minecraft.core.BlockPos pos, int targetId) {
            Work w = workFor(p.level(), pos, targetId);
            com.mojang.logging.LogUtils.getLogger().info("[aoe2 v675] gather command at {} ({}): {}", pos, p.level().getBlockState(pos).getBlock(), w == null ? "no work" : w.prof() + " @ " + w.site());
            if (w == null) return false;
            for (com.aoe2mod.entity.VillagerUnit v : villagers) {
                v.setBuildSite(null);
                v.setProfession(w.prof());
                v.setWorkSite(w.site());
                v.huntTargetId = w.prof() == com.aoe2mod.economy.Profession.HUNTER ? targetId : -1;      // săn đúng con đã bấm
            }
            p.displayClientMessage(Component.translatable("message.aoe2.villager.profession",
                    Component.translatable("profession.aoe2." + w.prof().key())), true);
            return true;
        }

        /** Chuột phải vào công trường đang xây: dân làng đi tới xây. */
        /** v684: dân làng được chọn đi sửa công trình hư của mình (pos = lõi công trình). */
        private static boolean assignRepair(ServerPlayer p, java.util.List<com.aoe2mod.entity.VillagerUnit> villagers, net.minecraft.core.BlockPos pos) {
            if (!(p.level() instanceof net.minecraft.server.level.ServerLevel sl) || !(sl.getBlockEntity(pos) instanceof com.aoe2mod.block.OwnedBlockEntity be)) return false;
            if (!p.getUUID().equals(be.getOwner()) || !com.aoe2mod.building.BuildingHealth.needsRepair(be)) return false;
            for (com.aoe2mod.entity.VillagerUnit v : villagers) {
                v.setRepairTarget(pos);
                v.getNavigation().stop();
            }
            p.displayClientMessage(Component.translatable("message.aoe2.building.repair", villagers.size()), true);
            return true;
        }

        private static boolean assignBuild(ServerPlayer p, java.util.List<com.aoe2mod.entity.VillagerUnit> villagers, net.minecraft.core.BlockPos pos) {
            return assignBuild(p, villagers, pos, false);
        }

        /** queue = true (Shift): dân đang xây thì nhớ công trường này làm tiếp sau, không đang xây thì đi luôn. */
        private static boolean assignBuild(ServerPlayer p, java.util.List<com.aoe2mod.entity.VillagerUnit> villagers, net.minecraft.core.BlockPos pos, boolean queue) {
            net.minecraft.core.BlockPos site = com.aoe2mod.economy.AreaRegistry.siteNear(p.level(), pos, p.getUUID());
            if (site == null) return false;
            for (com.aoe2mod.entity.VillagerUnit v : villagers) {
                if (queue && v.getBuildSite() != null) {
                    if (!site.equals(v.getBuildSite()) && !v.buildQueue.contains(site) && v.buildQueue.size() < 16) v.buildQueue.add(site);
                    continue;
                }
                v.setWorkSite(null);
                v.setBuildSite(site);
                v.getNavigation().stop();
            }
            p.displayClientMessage(Component.translatable(queue ? "message.aoe2.building.queued" : "message.aoe2.building.crew", villagers.size()), true);
            return true;
        }
    }

    /** Server → client: cách chơi của thế giới. */
    public record SyncPlayStyle(int style) {
        static void encode(SyncPlayStyle m, FriendlyByteBuf buf) { buf.writeVarInt(m.style); }
        static SyncPlayStyle decode(FriendlyByteBuf buf) { return new SyncPlayStyle(buf.readVarInt()); }

        static void handle(SyncPlayStyle m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> com.aoe2mod.play.PlayStyle.client = com.aoe2mod.play.PlayStyle.byOrdinal(m.style));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → client: mở / làm mới bảng huấn luyện của một Town Center. */
    public static void openTrainMenu(ServerPlayer player, net.minecraft.core.BlockPos pos, com.aoe2mod.block.OwnedBlockEntity be) {
        openTrainMenu(player, pos, be, true);
    }

    public static void openTrainMenu(ServerPlayer player, net.minecraft.core.BlockPos pos, com.aoe2mod.block.OwnedBlockEntity be, boolean open) {
        com.aoe2mod.tech.PlayerTechData.sync(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenTrainMenu(pos, be.getKind().id, be.getKind().isGate() ? be.gateMode : be.getProgress(), new java.util.ArrayList<>(be.getQueue()), open, be.getRally()));
    }

    /** Làm mới bảng đang mở (tiến độ, hàng đợi) mà không tự mở bảng nếu người chơi không mở. */
    public static void refreshTrainMenu(ServerPlayer player, net.minecraft.core.BlockPos pos, com.aoe2mod.block.OwnedBlockEntity be) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenTrainMenu(pos, be.getKind().id, be.getKind().isGate() ? be.gateMode : be.getProgress(), new java.util.ArrayList<>(be.getQueue()), false, be.getRally()));
    }

    public record OpenTrainMenu(net.minecraft.core.BlockPos pos, String kind, int progress, java.util.List<String> queue, boolean open, @javax.annotation.Nullable net.minecraft.core.BlockPos rally) {
        static void encode(OpenTrainMenu m, FriendlyByteBuf buf) {
            buf.writeBlockPos(m.pos); buf.writeUtf(m.kind, 32); buf.writeVarInt(m.progress); buf.writeBoolean(m.open); buf.writeBoolean(m.rally != null); buf.writeBlockPos(m.rally == null ? net.minecraft.core.BlockPos.ZERO : m.rally); buf.writeVarInt(m.queue.size());
            for (String q : m.queue) buf.writeUtf(q, 32);
        }
        static OpenTrainMenu decode(FriendlyByteBuf buf) {
            net.minecraft.core.BlockPos pos = buf.readBlockPos();
            String kind = buf.readUtf(32);
            int progress = buf.readVarInt();
            boolean open = buf.readBoolean();
            boolean hasRally = buf.readBoolean();
            net.minecraft.core.BlockPos rally = buf.readBlockPos();
            int n = buf.readVarInt();
            java.util.List<String> q = new java.util.ArrayList<>();
            for (int i = 0; i < n && i < 64; i++) q.add(buf.readUtf(32));
            return new OpenTrainMenu(pos, kind, progress, q, open, hasRally ? rally : null);
        }

        static void handle(OpenTrainMenu m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientHooks.openTrainMenu(m.pos, m.kind, m.progress, m.queue, m.open, m.rally)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server: xếp món (unitId) hoặc hủy món ở vị trí cancel (>= 0) trong hàng đợi. */
    public record TrainOrder(net.minecraft.core.BlockPos pos, String unitId, int cancel) {
        static void encode(TrainOrder m, FriendlyByteBuf buf) { buf.writeBlockPos(m.pos); buf.writeUtf(m.unitId, 32); buf.writeVarInt(m.cancel + 1); }
        static TrainOrder decode(FriendlyByteBuf buf) { return new TrainOrder(buf.readBlockPos(), buf.readUtf(32), buf.readVarInt() - 1); }

        static void handle(TrainOrder m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || p.distanceToSqr(m.pos.getX() + 0.5, m.pos.getY() + 0.5, m.pos.getZ() + 0.5) > 400.0D * 400.0D) return;   // camera RTS có thể xa người chơi; quyền sở hữu mới là điều kiện chính
                if (com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                if (!p.level().hasChunkAt(m.pos)) { p.displayClientMessage(Component.translatable("message.aoe2.train.invalid"), true); return; }
                if (!(p.level().getBlockEntity(m.pos) instanceof com.aoe2mod.block.OwnedBlockEntity be)
                        || !com.aoe2mod.economy.TrainRecipe.usable(be.getKind())
                        || be.getOwner() == null || !be.getOwner().equals(p.getUUID())) return;
                if (m.cancel >= 0) {
                    be.cancel(p, m.cancel);
                } else if (m.unitId.equals("select")) {            // v805: bấm biểu tượng ở bảng hàng đợi chung => chọn công trình đó
                } else if (m.unitId.startsWith("mkt:")) {          // mua / bán / tribute ở chợ: xử lý ngay, không xếp hàng
                    String err = be.getKind() == com.aoe2mod.economy.AreaKind.MARKET ? com.aoe2mod.market.MarketData.handle(p, m.unitId) : "message.aoe2.market.bad";
                    if (err != null) p.displayClientMessage(Component.translatable(err), true);
                    else p.playNotifySound(com.aoe2mod.registry.ModSounds.SELL_ITEM.get(), net.minecraft.sounds.SoundSource.MASTER, 1.0F, 1.0F);      // v885 RoN: sell_item
                } else {
                    String err = be.enqueue(p, m.unitId);
                    if (err != null) p.displayClientMessage(Component.translatable(err), true);
                }
                openTrainMenu(p, m.pos, be);
            });
            ctx.get().setPacketHandled(true);
        }
    }


    /** v805 (RoN GlobalProductionQueue): server → client, hàng đợi của MỌI công trình của người chơi (không chỉ cái đang chọn). */
    public static void sendQueue(ServerPlayer player, net.minecraft.core.BlockPos pos, com.aoe2mod.block.OwnedBlockEntity be) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new QueueSync(pos, be.getKind().id, be.getProgress(), new java.util.ArrayList<>(be.getQueue())));
    }

    public record QueueSync(net.minecraft.core.BlockPos pos, String kind, int progress, java.util.List<String> queue) {
        static void encode(QueueSync m, FriendlyByteBuf buf) {
            buf.writeBlockPos(m.pos); buf.writeUtf(m.kind, 32); buf.writeVarInt(m.progress); buf.writeVarInt(m.queue.size());
            for (String q : m.queue) buf.writeUtf(q, 32);
        }
        static QueueSync decode(FriendlyByteBuf buf) {
            net.minecraft.core.BlockPos pos = buf.readBlockPos();
            String kind = buf.readUtf(32);
            int progress = buf.readVarInt();
            int n = buf.readVarInt();
            java.util.List<String> q = new java.util.ArrayList<>();
            for (int i = 0; i < n && i < 64; i++) q.add(buf.readUtf(32));
            return new QueueSync(pos, kind, progress, q);
        }
        static void handle(QueueSync m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.GlobalQueue.update(m.pos, m.kind, m.progress, m.queue)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → client: Age, công nghệ đã nghiên cứu và số công trình của chính người chơi. */
    public record SyncTech(int age, String techs, String buildings, String civ) {
        static void encode(SyncTech m, FriendlyByteBuf buf) { buf.writeVarInt(m.age); buf.writeUtf(m.techs, 4000); buf.writeUtf(m.buildings, 1000); buf.writeUtf(m.civ, 64); }
        static SyncTech decode(FriendlyByteBuf buf) { return new SyncTech(buf.readVarInt(), buf.readUtf(4000), buf.readUtf(1000), buf.readUtf(64)); }

        static void handle(SyncTech m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> com.aoe2mod.tech.ClientTech.set(m.age, m.techs, m.buildings, m.civ));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): dời người chơi tới (x, z) để chunk quanh camera được nạp. */
    public record RtsRecenter(int x, int z) {
        static void encode(RtsRecenter m, FriendlyByteBuf buf) { buf.writeInt(m.x); buf.writeInt(m.z); }
        static RtsRecenter decode(FriendlyByteBuf buf) { return new RtsRecenter(buf.readInt(), buf.readInt()); }

        static void handle(RtsRecenter m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) {      // v355: không còn bỏ qua trong im lặng
                    org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] recenter ignored: play style is not RTS", com.aoe2mod.Aoe2Mod.BUILD);
                    return;
                }
                net.minecraft.server.level.ServerLevel level = p.serverLevel();
                net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(m.x, 0, m.z);
                if (!level.getWorldBorder().isWithinBounds(at)) {                  // nhảy bằng minimap có thể rất xa: chỉ cần trong biên bản đồ
                    org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] recenter refused: ({}, {}) is outside the world border", com.aoe2mod.Aoe2Mod.BUILD, m.x, m.z);
                    return;
                }
                level.getChunk(m.x >> 4, m.z >> 4);                                  // nạp (hoặc sinh) chunk đích để camera không nhìn vào chỗ trống
                int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, m.x, m.z);
                org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] recenter: player -> ({}, {}, {}) from ({}, {}, {}) groundY={}", com.aoe2mod.Aoe2Mod.BUILD, m.x, y, m.z,
                        (int) p.getX(), (int) p.getY(), (int) p.getZ(), y);
                if (y <= level.getMinBuildHeight() + 1) {                            // v349: chỗ trống (không có khối nào): không đưa người chơi rơi xuống hư không
                    org.slf4j.LoggerFactory.getLogger("aoe2").warn("[aoe2 {}] recenter target ({}, {}) has no terrain (void); player stays at ({}, {}, {})", com.aoe2mod.Aoe2Mod.BUILD, m.x, m.z, (int) p.getX(), (int) p.getY(), (int) p.getZ());
                    return;
                }
                p.teleportTo(m.x + 0.5D, y, m.z + 0.5D);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): nhấp vào khối `pos`; nếu nằm trong công trình huấn luyện của mình thì mở bảng của nó. */
    public record RtsUse(net.minecraft.core.BlockPos pos) {
        static void encode(RtsUse m, FriendlyByteBuf buf) { buf.writeBlockPos(m.pos); }
        static RtsUse decode(FriendlyByteBuf buf) { return new RtsUse(buf.readBlockPos()); }

        static void handle(RtsUse m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                if (!p.level().hasChunkAt(m.pos)) return;                                  // v639: bỏ giới hạn 160 block theo người chơi (camera sát biên bản đồ không đưa được người chơi lại gần); chủ công trình vẫn được kiểm bên dưới
                net.minecraft.core.BlockPos best = null;
                double bestD = Double.MAX_VALUE;
                for (com.aoe2mod.economy.AreaKind kind : com.aoe2mod.economy.AreaKind.values()) {
                    if (!(com.aoe2mod.economy.TrainRecipe.usable(kind) || kind.defends() || kind.isGate() || kind.isWall())) continue;      // v291: tháp; v300: cổng, tường cũng chọn được
                    int radius = 9;
                    for (com.aoe2mod.building.Building b : com.aoe2mod.building.Building.values()) {
                        if (b.core == kind) radius = Math.max(b.width, b.depth) / 2 + 1;
                    }
                    net.minecraft.core.BlockPos core = com.aoe2mod.economy.AreaRegistry.nearest(p.level(), m.pos, kind, p.getUUID(), radius);
                    if (core == null) continue;
                    double d = core.distSqr(m.pos);
                    if (d < bestD) { bestD = d; best = core; }
                }
                if (best != null && p.level().getBlockEntity(best) instanceof com.aoe2mod.block.OwnedBlockEntity be
                        && p.getUUID().equals(be.getOwner())) {
                    openTrainMenu(p, best, be);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): đặt công trình `building` ở origin, xoay rot (0..3 = Rotation); `builders` = dân làng đang chọn sẽ đi xây. */
    public record RtsPlace(String building, net.minecraft.core.BlockPos origin, int rot, int[] builders) {
        static void encode(RtsPlace m, FriendlyByteBuf buf) {
            buf.writeUtf(m.building, 32); buf.writeBlockPos(m.origin); buf.writeVarInt(m.rot); buf.writeVarIntArray(m.builders);
        }
        static RtsPlace decode(FriendlyByteBuf buf) { return new RtsPlace(buf.readUtf(32), buf.readBlockPos(), buf.readVarInt(), buf.readVarIntArray(150)); }

        static void handle(RtsPlace m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                com.aoe2mod.building.Building b = com.aoe2mod.building.Building.byId(m.building);
                if (b == null || !p.level().hasChunkAt(m.origin)) return;                 // v646: bỏ giới hạn 160 block theo người chơi (như RtsUse)
                net.minecraft.world.level.block.Rotation rot = net.minecraft.world.level.block.Rotation.values()[Math.floorMod(m.rot, 4)];
                java.util.List<com.aoe2mod.entity.VillagerUnit> crew = new java.util.ArrayList<>();
                for (int id : m.builders) {
                    if (p.level().getEntity(id) instanceof com.aoe2mod.entity.VillagerUnit v && v.isAlive()
                            && v.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) crew.add(v);
                }
                boolean creative = com.aoe2mod.play.PlayStyleData.freeBuild(p);
                if (crew.isEmpty() && !creative) {          // RTS: phải chọn dân làng trước, họ sẽ đi tới xây
                    p.displayClientMessage(Component.translatable("message.aoe2.building.select_villager"), true);
                    return;
                }
                if (!com.aoe2mod.item.BuildingItem.placeAt(p, p.level(), b, m.origin, rot, !crew.isEmpty())) return;
                for (com.aoe2mod.entity.VillagerUnit v : crew) {
                    v.setWorkSite(null);
                    v.setBuildSite(m.origin);
                    v.getNavigation().stop();
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): đặt cả dãy tường (mỗi phần tử là tâm một đoạn 2x2); dân làng đang chọn chia nhau xây, xong đoạn này tự sang đoạn kế. */
    public record RtsWall(String building, long[] segments, int[] builders) {
        static void encode(RtsWall m, FriendlyByteBuf buf) { buf.writeUtf(m.building, 32); buf.writeLongArray(m.segments); buf.writeVarIntArray(m.builders); }
        static RtsWall decode(FriendlyByteBuf buf) { return new RtsWall(buf.readUtf(32), buf.readLongArray(new long[0]), buf.readVarIntArray(150)); }

        static void handle(RtsWall m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                com.aoe2mod.building.Building b = com.aoe2mod.building.Building.byId(m.building);
                if (b == null || !b.isWall() || m.segments.length == 0 || m.segments.length > 64) return;
                java.util.List<com.aoe2mod.entity.VillagerUnit> crew = new java.util.ArrayList<>();
                for (int id : m.builders) {
                    if (p.level().getEntity(id) instanceof com.aoe2mod.entity.VillagerUnit v && v.isAlive()
                            && v.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) crew.add(v);
                }
                java.util.List<com.aoe2mod.entity.AoeUnitEntity> engineers = new java.util.ArrayList<>();
                if (b.core == com.aoe2mod.economy.AreaKind.PALISADE_WALL || b.core == com.aoe2mod.economy.AreaKind.STONE_WALL) {   // War Engineer chỉ xây tường gỗ và tường đá
                    for (int id : m.builders) {
                        if (p.level().getEntity(id) instanceof com.aoe2mod.entity.AoeUnitEntity u && u.isAlive() && u.isEngineer()
                                && u.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) engineers.add(u);
                    }
                }
                boolean free = com.aoe2mod.play.PlayStyleData.freeBuild(p);
                if (crew.isEmpty() && engineers.isEmpty() && !free) {
                    p.displayClientMessage(Component.translatable("message.aoe2.building.select_villager"), true);
                    return;
                }
                java.util.List<net.minecraft.core.BlockPos> placed = new java.util.ArrayList<>();
                for (long l : m.segments) {
                    net.minecraft.core.BlockPos o = net.minecraft.core.BlockPos.of(l);
                    if (!p.level().hasChunkAt(o)) continue;
                    int[] bc = com.aoe2mod.economy.BuildCost.of(b, p);
                    if (!free && !com.aoe2mod.economy.ResourceData.has(p, bc[0], bc[1], bc[2], bc[3])) {
                        p.displayClientMessage(Component.translatable("message.aoe2.building.cost", com.aoe2mod.item.BuildingItem.costText(b, bc)), true);
                        break;                                               // hết tài nguyên: dừng ở đoạn này
                    }
                    if (com.aoe2mod.item.BuildingItem.placeAt(p, p.level(), b, o, net.minecraft.world.level.block.Rotation.NONE, !crew.isEmpty() || !engineers.isEmpty())) placed.add(o);
                }
                if (placed.isEmpty()) return;
                for (int i = 0; i < crew.size(); i++) {                       // chia thợ đều theo dãy
                    com.aoe2mod.entity.VillagerUnit v = crew.get(i);
                    v.setWorkSite(null);
                    v.setBuildSite(placed.get(Math.min(placed.size() - 1, i * placed.size() / crew.size())));
                    v.getNavigation().stop();
                }
                for (int i = 0; i < engineers.size(); i++) {
                    com.aoe2mod.entity.AoeUnitEntity u = engineers.get(i);
                    u.setCommand(com.aoe2mod.unit.UnitCommand.WANDER);
                    u.setBuildSite(placed.get(Math.min(placed.size() - 1, i * placed.size() / engineers.size())));
                    u.getNavigation().stop();
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): dựng ruộng tại (x, z) do người chơi chọn; dân làng gần nhất trong số đang chọn sẽ đi dựng. */
    public record RtsFarm(int x, int z, int[] builders) {
        static void encode(RtsFarm m, FriendlyByteBuf buf) { buf.writeInt(m.x); buf.writeInt(m.z); buf.writeVarIntArray(m.builders); }
        static RtsFarm decode(FriendlyByteBuf buf) { return new RtsFarm(buf.readInt(), buf.readInt(), buf.readVarIntArray(150)); }

        static void handle(RtsFarm m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                com.aoe2mod.entity.VillagerUnit best = null;
                double bd = Double.MAX_VALUE;
                for (int id : m.builders) {
                    if (p.level().getEntity(id) instanceof com.aoe2mod.entity.VillagerUnit v && v.isAlive() && !v.hasFarm()
                            && v.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) {
                        double d = v.distanceToSqr(m.x + 0.5D, v.getY(), m.z + 0.5D);
                        if (d < bd) { bd = d; best = v; }
                    }
                }
                if (best == null) {
                    p.displayClientMessage(Component.translatable("message.aoe2.building.select_villager"), true);
                    return;
                }
                best.orderFarmAt(p, m.x, m.z);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): đặt điểm tập hợp (waypoint) của công trình `core`; target = null để xóa. */
    /** v291: người chơi chọn tháp / Castle rồi chuột phải vào kẻ địch: công trình dồn bắn mục tiêu đó (20 giây). */
    public record TowerFocus(net.minecraft.core.BlockPos core, int entityId) {
        static void encode(TowerFocus m, FriendlyByteBuf buf) { buf.writeBlockPos(m.core); buf.writeVarInt(m.entityId); }
        static TowerFocus decode(FriendlyByteBuf buf) { return new TowerFocus(buf.readBlockPos(), buf.readVarInt()); }

        static void handle(TowerFocus m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                if (!(p.level().getBlockEntity(m.core) instanceof com.aoe2mod.block.OwnedBlockEntity be)
                        || !be.getKind().defends() || be.getOwner() == null || !be.getOwner().equals(p.getUUID())) return;
                net.minecraft.world.entity.Entity t = p.level().getEntity(m.entityId);
                if (!(t instanceof net.minecraft.world.entity.LivingEntity) || !com.aoe2mod.building.BuildingDefense.isFoe(p.server, be.getOwner(), t)) {
                    p.displayClientMessage(Component.translatable("message.aoe2.tower.nofoe"), true);
                    return;
                }
                be.focusId = m.entityId;
                be.focusUntil = p.level().getGameTime() + 400L;
                be.defCool = 0;
                p.displayClientMessage(Component.translatable("message.aoe2.tower.focus"), true);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): đặt chế độ cổng 0 = tự động, 1 = giữ mở, 2 = giữ đóng. */
    public record GateMode(net.minecraft.core.BlockPos core, int mode) {
        static void encode(GateMode m, FriendlyByteBuf buf) { buf.writeBlockPos(m.core); buf.writeVarInt(m.mode); }
        static GateMode decode(FriendlyByteBuf buf) { return new GateMode(buf.readBlockPos(), buf.readVarInt()); }

        static void handle(GateMode m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                if (!(p.level().getBlockEntity(m.core) instanceof com.aoe2mod.block.OwnedBlockEntity be)
                        || !be.getKind().isGate() || be.getOwner() == null || !be.getOwner().equals(p.getUUID())) return;
                be.gateMode = Math.floorMod(m.mode, 3);
                be.setChanged();
                if (p.level() instanceof net.minecraft.server.level.ServerLevel sl) com.aoe2mod.building.GateLogic.apply(sl, be);
                p.displayClientMessage(Component.translatable("message.aoe2.gate.mode." + be.gateMode), true);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record SetRally(net.minecraft.core.BlockPos core, boolean clear, net.minecraft.core.BlockPos target) {
        static void encode(SetRally m, FriendlyByteBuf buf) { buf.writeBlockPos(m.core); buf.writeBoolean(m.clear); buf.writeBlockPos(m.target); }
        static SetRally decode(FriendlyByteBuf buf) { return new SetRally(buf.readBlockPos(), buf.readBoolean(), buf.readBlockPos()); }

        static void handle(SetRally m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || p.distanceToSqr(m.core.getX() + 0.5, m.core.getY() + 0.5, m.core.getZ() + 0.5) > 1024.0D * 1024.0D) return;
                if (!(p.level().getBlockEntity(m.core) instanceof com.aoe2mod.block.OwnedBlockEntity be)
                        || !com.aoe2mod.economy.TrainRecipe.trains(be.getKind())
                        || be.getOwner() == null || !be.getOwner().equals(p.getUUID())) return;
                be.setRally(m.clear ? null : m.target);
                p.displayClientMessage(Component.translatable(m.clear ? "message.aoe2.rally.cleared" : "message.aoe2.rally.set"), true);
                openTrainMenu(p, m.core, be, false);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** v664: client → server: biến Portal trơn ở `core` thành Military Portal (military = true) hoặc Civilian Portal. */
    public record PortalChange(net.minecraft.core.BlockPos core, boolean military) {
        static void encode(PortalChange m, FriendlyByteBuf buf) { buf.writeBlockPos(m.core); buf.writeBoolean(m.military); }
        static PortalChange decode(FriendlyByteBuf buf) { return new PortalChange(buf.readBlockPos(), buf.readBoolean()); }

        static void handle(PortalChange m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || !p.level().hasChunkAt(m.core)) return;
                com.aoe2mod.building.Building to = m.military ? com.aoe2mod.building.Building.PORTAL_MILITARY : com.aoe2mod.building.Building.PORTAL_BLUE;
                String err = com.aoe2mod.building.PortalTransform.apply(p.serverLevel(), m.core, p.getUUID(), to);
                if ("nores".equals(err)) p.displayClientMessage(Component.translatable("message.aoe2.portal.nores", com.aoe2mod.building.PortalTransform.woodCost(to)), true);
                if (err != null) return;
                p.displayClientMessage(Component.translatable("message.aoe2.portal.transformed", Component.translatable("item.aoe2." + to.id)), true);
                if (p.level().getBlockEntity(m.core) instanceof com.aoe2mod.block.OwnedBlockEntity be) openTrainMenu(p, m.core, be, false);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server: thả hết lính đồn trú ra khỏi công trình có lõi ở `core` (nút Ungarrison / phím U). */
    public record GarrisonRelease(net.minecraft.core.BlockPos core) {
        static void encode(GarrisonRelease m, FriendlyByteBuf buf) { buf.writeBlockPos(m.core); }
        static GarrisonRelease decode(FriendlyByteBuf buf) { return new GarrisonRelease(buf.readBlockPos()); }

        static void handle(GarrisonRelease m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || !(p.level() instanceof net.minecraft.server.level.ServerLevel sl)
                        || p.distanceToSqr(m.core.getX() + 0.5, m.core.getY() + 0.5, m.core.getZ() + 0.5) > 1024.0D * 1024.0D) return;
                if (!(sl.getBlockEntity(m.core) instanceof com.aoe2mod.block.OwnedBlockEntity be) || be.getOwner() == null || !be.getOwner().equals(p.getUUID())) return;
                int n = com.aoe2mod.building.Garrison.releaseAll(sl, be);
                p.displayClientMessage(Component.translatable("message.aoe2.garrison.out", n), true);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server: xin mở bảng (phím tắt). */
    public record RequestCivScreen() {
        static void encode(RequestCivScreen m, FriendlyByteBuf buf) {}
        static RequestCivScreen decode(FriendlyByteBuf buf) { return new RequestCivScreen(); }

        static void handle(RequestCivScreen m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) openCivScreen(player);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: số dư tài nguyên (food, wood, gold, stone) để vẽ HUD. */
    public static void syncResources(ServerPlayer player, int[] values) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncResources(values));
    }

    /** v846 (như RoN showFloatingText): chủ thấy "+N" kèm icon tại chỗ nộp tài nguyên. */
    public record DropText(net.minecraft.core.BlockPos pos, int resource, int amount) {
        static void encode(DropText m, FriendlyByteBuf buf) { buf.writeBlockPos(m.pos); buf.writeVarInt(m.resource); buf.writeVarInt(m.amount); }

        static DropText decode(FriendlyByteBuf buf) { return new DropText(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt()); }

        static void handle(DropText m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.DropTextClient.add(m.pos, m.resource, m.amount)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record SyncResources(int[] values) {
        static void encode(SyncResources m, FriendlyByteBuf buf) { for (int v : m.values) buf.writeVarInt(v); }

        static SyncResources decode(FriendlyByteBuf buf) {
            int[] v = new int[4];
            for (int i = 0; i < v.length; i++) v[i] = buf.readVarInt();
            return new SyncResources(v);
        }

        static void handle(SyncResources m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientResources.set(m.values)));
            ctx.get().setPacketHandled(true);
        }
    }

    // ------------------------------------------------------------------ ngoại giao
    /** Gửi bảng ngoại giao: quan hệ với từng người chơi khác đang online, và có Market (được tribute) hay không. */
    public static void sendDiplomacy(ServerPlayer p, boolean open) {
        com.aoe2mod.diplomacy.DiplomacyData d = com.aoe2mod.diplomacy.DiplomacyData.get(p.server);
        java.util.List<DipRow> rows = new java.util.ArrayList<>();
        for (ServerPlayer o : p.server.getPlayerList().getPlayers()) {
            if (o == p) continue;
            rows.add(new DipRow(o.getUUID(), o.getGameProfile().getName(), d.stance(p.getUUID(), o.getUUID()).ordinal(), d.stance(o.getUUID(), p.getUUID()).ordinal()));
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new DiplomacyState(open, com.aoe2mod.market.MarketData.hasMarket(p),
                com.aoe2mod.market.MarketData.tributeFee(p.server, p.getUUID()), rows));
    }

    public record DipRow(java.util.UUID id, String name, int mine, int theirs) {}

    /** Client → server: action 0 = mở/làm mới (value 1 = mở), 1 = đặt thái độ với `target` (value = ordinal của Stance), 2 = tribute 100 tài nguyên (value = ordinal của ResourceType). */
    public record DiplomacyAction(int action, java.util.UUID target, int value) {
        static void encode(DiplomacyAction m, FriendlyByteBuf buf) { buf.writeVarInt(m.action); buf.writeUUID(m.target); buf.writeVarInt(m.value); }
        static DiplomacyAction decode(FriendlyByteBuf buf) { return new DiplomacyAction(buf.readVarInt(), buf.readUUID(), buf.readVarInt()); }

        static void handle(DiplomacyAction m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                ServerPlayer tp = p.server.getPlayerList().getPlayer(m.target);
                switch (m.action) {
                    case 0 -> sendDiplomacy(p, m.value == 1);
                    case 1 -> {
                        if (tp == null || tp == p) return;
                        if (com.aoe2mod.game.MatchControl.teamsLocked(p.server)) {                 // phòng chờ đã khóa đội
                            p.displayClientMessage(Component.translatable("message.aoe2.lobby.teams_locked"), true);
                            sendDiplomacy(p, false);
                            return;
                        }
                        com.aoe2mod.diplomacy.Stance s = com.aoe2mod.diplomacy.Stance.byOrdinal(m.value);
                        com.aoe2mod.diplomacy.DiplomacyData d = com.aoe2mod.diplomacy.DiplomacyData.get(p.server);
                        if (d.stance(p.getUUID(), tp.getUUID()) != s) {
                            d.set(p.getUUID(), tp.getUUID(), s);
                            var snd = s == com.aoe2mod.diplomacy.Stance.ALLY ? com.aoe2mod.registry.ModSounds.ALLY : s == com.aoe2mod.diplomacy.Stance.ENEMY ? com.aoe2mod.registry.ModSounds.ENEMY : com.aoe2mod.registry.ModSounds.CHAT;
                            p.playNotifySound(snd.get(), net.minecraft.sounds.SoundSource.MASTER, 1.0F, 1.0F);          // v885 RoN: ally / enemy / chat, chỉ hai người trong cuộc nghe
                            tp.playNotifySound(snd.get(), net.minecraft.sounds.SoundSource.MASTER, 1.0F, 1.0F);
                            tp.displayClientMessage(Component.translatable("message.aoe2.diplomacy.changed", p.getName(),
                                    Component.translatable("gui.aoe2.diplomacy.stance." + s.key)), false);
                            sendDiplomacy(tp, false);
                        }
                        sendDiplomacy(p, false);
                    }
                    case 2 -> {
                        com.aoe2mod.economy.ResourceType[] rt = com.aoe2mod.economy.ResourceType.values();
                        String err = com.aoe2mod.market.MarketData.tribute(p, tp, rt[Math.max(0, Math.min(rt.length - 1, m.value))]);
                        if (err != null) p.displayClientMessage(Component.translatable(err), true);
                        else { p.playNotifySound(com.aoe2mod.registry.ModSounds.SELL_ITEM.get(), net.minecraft.sounds.SoundSource.MASTER, 1.0F, 1.0F); tp.playNotifySound(com.aoe2mod.registry.ModSounds.SELL_ITEM.get(), net.minecraft.sounds.SoundSource.MASTER, 1.0F, 1.0F); }
                        sendDiplomacy(p, false);
                    }
                    default -> { }
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → client: danh sách người chơi khác và quan hệ hai chiều; open = mở bảng ngay. */
    public record DiplomacyState(boolean open, boolean hasMarket, int tributeFee, java.util.List<DipRow> rows) {
        static void encode(DiplomacyState m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.open); buf.writeBoolean(m.hasMarket); buf.writeVarInt(m.tributeFee); buf.writeVarInt(m.rows.size());
            for (DipRow r : m.rows) { buf.writeUUID(r.id()); buf.writeUtf(r.name(), 32); buf.writeVarInt(r.mine()); buf.writeVarInt(r.theirs()); }
        }
        static DiplomacyState decode(FriendlyByteBuf buf) {
            boolean open = buf.readBoolean(), market = buf.readBoolean();
            int fee = buf.readVarInt(), n = buf.readVarInt();
            java.util.List<DipRow> rows = new java.util.ArrayList<>();
            for (int i = 0; i < n && i < 64; i++) rows.add(new DipRow(buf.readUUID(), buf.readUtf(32), buf.readVarInt(), buf.readVarInt()));
            return new DiplomacyState(open, market, fee, rows);
        }

        static void handle(DiplomacyState m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientHooks.diplomacy(m.open, m.hasMarket, m.tributeFee, m.rows)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: giá cơ sở chợ (food, wood, stone), phí mua bán và phí tribute (%). */
    public record SyncMarket(int food, int wood, int stone, int tradeFee, int tributeFee) {
        static void encode(SyncMarket m, FriendlyByteBuf buf) { buf.writeVarInt(m.food); buf.writeVarInt(m.wood); buf.writeVarInt(m.stone); buf.writeVarInt(m.tradeFee); buf.writeVarInt(m.tributeFee); }
        static SyncMarket decode(FriendlyByteBuf buf) { return new SyncMarket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()); }

        static void handle(SyncMarket m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientMarket.set(m.food, m.wood, m.stone, m.tradeFee, m.tributeFee)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: dân số hiện có / giới hạn (HUD). enabled = false khi cơ chế không áp dụng (không phải RTS hoặc tắt trong config). */
    public record SyncPop(int count, int cap, boolean enabled) {
        static void encode(SyncPop m, FriendlyByteBuf buf) { buf.writeVarInt(m.count); buf.writeVarInt(m.cap); buf.writeBoolean(m.enabled); }
        static SyncPop decode(FriendlyByteBuf buf) { return new SyncPop(buf.readVarInt(), buf.readVarInt(), buf.readBoolean()); }

        static void handle(SyncPop m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ClientPop.set(m.count, m.cap, m.enabled)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: vị trí các nguồn nhìn của đồng minh (type 0 người chơi, 1 lính, 2 dân làng, 3 công trình) để mở sương mù chung. */
    public record SyncAllyVision(float[] xs, float[] zs, byte[] types) {
        static void encode(SyncAllyVision m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.xs.length);
            for (int i = 0; i < m.xs.length; i++) { buf.writeFloat(m.xs[i]); buf.writeFloat(m.zs[i]); buf.writeByte(m.types[i]); }
        }
        static SyncAllyVision decode(FriendlyByteBuf buf) {
            int n = Math.min(buf.readVarInt(), 2000);
            float[] xs = new float[n], zs = new float[n];
            byte[] ts = new byte[n];
            for (int i = 0; i < n; i++) { xs[i] = buf.readFloat(); zs[i] = buf.readFloat(); ts[i] = buf.readByte(); }
            return new SyncAllyVision(xs, zs, ts);
        }

        static void handle(SyncAllyVision m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.Minimap.setAllyVision(m.xs, m.zs, m.types)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi (RTS): vị trí lính / dân làng của MÌNH đang ở xa (client không có thực thể của chúng) để minimap vẽ và mở tầm nhìn. type 1 lính, 2 dân làng. */
    public record SyncOwnFar(int[] ids, float[] xs, float[] zs, byte[] types) {
        static void encode(SyncOwnFar m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.ids.length);
            for (int i = 0; i < m.ids.length; i++) { buf.writeVarInt(m.ids[i]); buf.writeFloat(m.xs[i]); buf.writeFloat(m.zs[i]); buf.writeByte(m.types[i]); }
        }
        static SyncOwnFar decode(FriendlyByteBuf buf) {
            int n = Math.min(buf.readVarInt(), 1000);
            int[] ids = new int[n];
            float[] xs = new float[n], zs = new float[n];
            byte[] ts = new byte[n];
            for (int i = 0; i < n; i++) { ids[i] = buf.readVarInt(); xs[i] = buf.readFloat(); zs[i] = buf.readFloat(); ts[i] = buf.readByte(); }
            return new SyncOwnFar(ids, xs, zs, ts);
        }

        static void handle(SyncOwnFar m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.Minimap.setOwnFar(m.ids, m.xs, m.zs, m.types)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: bạn đang bị tấn công tại (x, z): tù và + chấm đỏ nhấp nháy trên minimap. */
    /** Client → server (camera RTS): Shift+bấm Mill / Town Center khi đặt ruộng: mỗi dân làng đang chọn dựng một ruộng ở chỗ trống quanh công trình đó. */
    public record RtsFarmAround(net.minecraft.core.BlockPos pos, int[] builders) {
        static void encode(RtsFarmAround m, FriendlyByteBuf buf) { buf.writeBlockPos(m.pos); buf.writeVarIntArray(m.builders); }
        static RtsFarmAround decode(FriendlyByteBuf buf) { return new RtsFarmAround(buf.readBlockPos(), buf.readVarIntArray(150)); }

        static void handle(RtsFarmAround m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) return;
                if (!(p.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
                com.aoe2mod.block.OwnedBlockEntity host = null;
                for (com.aoe2mod.block.OwnedBlockEntity be : com.aoe2mod.economy.AreaRegistry.all(sl)) {
                    if (be.isRemoved() || !be.getKind().hostsFarms() || (be.getOwner() != null && !p.getUUID().equals(be.getOwner()))) continue;
                    var hb = be.hitbox();
                    if (hb != null && hb.inflate(1.0D, 2.0D, 1.0D).contains(m.pos.getX() + 0.5D, m.pos.getY() + 0.5D, m.pos.getZ() + 0.5D)) { host = be; break; }
                }
                if (host == null) {
                    p.displayClientMessage(Component.translatable("message.aoe2.farm.around.nohost"), true);
                    return;
                }
                var hb = host.hitbox();
                int extent = (int) Math.ceil(Math.max(hb.getXsize(), hb.getZsize()) / 2.0D);
                int ordered = 0;
                for (int id : m.builders) {
                    if (ordered >= 12) break;
                    if (!(sl.getEntity(id) instanceof com.aoe2mod.entity.VillagerUnit v) || !v.isAlive() || v.hasFarm()
                            || !v.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) continue;
                    net.minecraft.core.BlockPos site = com.aoe2mod.economy.FarmPlots.findAround(sl, host.getBlockPos(), extent);
                    if (site == null) { p.displayClientMessage(Component.translatable("message.aoe2.farm.around.nospace"), true); break; }
                    if (!v.orderFarmAt(p, site.getX(), site.getZ())) break;                 // hết gỗ / chỗ bị chiếm: dừng
                    ordered++;
                }
                if (ordered > 0) p.displayClientMessage(Component.translatable("message.aoe2.farm.around.done", ordered), true);
                else if (m.builders.length == 0) p.displayClientMessage(Component.translatable("message.aoe2.building.select_villager"), true);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Client → server (camera RTS): hỏi trữ lượng còn lại của bãi tài nguyên (vàng, đá, bụi quả, bãi cá) ở `pos`. */
    public record ResourceQuery(net.minecraft.core.BlockPos pos) {
        static void encode(ResourceQuery m, FriendlyByteBuf buf) { buf.writeBlockPos(m.pos); }
        static ResourceQuery decode(FriendlyByteBuf buf) { return new ResourceQuery(buf.readBlockPos()); }

        static void handle(ResourceQuery m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                if (p.distanceToSqr(m.pos.getX() + 0.5, m.pos.getY() + 0.5, m.pos.getZ() + 0.5) > 1024.0D * 1024.0D) return;
                var level = p.level();
                if (!level.hasChunkAt(m.pos)) return;
                if (level.getBlockEntity(m.pos) instanceof com.aoe2mod.block.DepositBlockEntity be
                        && level.getBlockState(m.pos).getBlock() instanceof com.aoe2mod.block.DepositBlock db) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new ResourceReply(m.pos, be.getAmount(), db.kind.max));
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → client: trữ lượng còn lại / tối đa của bãi tài nguyên ở `pos`. */
    public record ResourceReply(net.minecraft.core.BlockPos pos, int amount, int max) {
        static void encode(ResourceReply m, FriendlyByteBuf buf) { buf.writeBlockPos(m.pos); buf.writeVarInt(m.amount); buf.writeVarInt(m.max); }
        static ResourceReply decode(FriendlyByteBuf buf) { return new ResourceReply(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt()); }

        static void handle(ResourceReply m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.ResourceInfo.onDeposit(m.pos, m.amount, m.max)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: phát âm thắng (win) hoặc thua. */
    public record MatchResultSound(boolean win) {
        static void encode(MatchResultSound m, FriendlyByteBuf buf) { buf.writeBoolean(m.win); }
        static MatchResultSound decode(FriendlyByteBuf buf) { return new MatchResultSound(buf.readBoolean()); }

        static void handle(MatchResultSound m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.AlertClient.resultSound(m.win)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** v721: Server → mọi người chơi: bảng tổng kết cuối trận. */
    public record MatchSummary(java.util.List<Entry> rows) {
        public record Entry(String name, boolean winner, int buildings, int units, int military, int resources) {}

        static void encode(MatchSummary m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.rows.size());
            for (Entry e : m.rows) { buf.writeUtf(e.name, 64); buf.writeBoolean(e.winner); buf.writeVarInt(e.buildings); buf.writeVarInt(e.units); buf.writeVarInt(e.military); buf.writeVarInt(e.resources); }
        }
        static MatchSummary decode(FriendlyByteBuf buf) {
            int n = Math.min(64, buf.readVarInt());
            java.util.List<Entry> l = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) l.add(new Entry(buf.readUtf(64), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
            return new MatchSummary(l);
        }
        static void handle(MatchSummary m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.MatchEndScreen.open(m.rows)));
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * v815: RoN ability button. auto = toggle autocast (right click). Abilities without a target are used by every selected unit that has them;
     * a targeted ability is used by the nearest ready unit only (RoN oneClickOneUse), so a group can be ordered one cast per click.
     */
    public record UseAbility(int[] ids, String ability, net.minecraft.core.BlockPos pos, boolean hasPos, boolean auto) {
        static void encode(UseAbility m, FriendlyByteBuf buf) {
            buf.writeVarIntArray(m.ids); buf.writeUtf(m.ability, 32); buf.writeBlockPos(m.pos); buf.writeBoolean(m.hasPos); buf.writeBoolean(m.auto);
        }
        static UseAbility decode(FriendlyByteBuf buf) {
            return new UseAbility(buf.readVarIntArray(150), buf.readUtf(32), buf.readBlockPos(), buf.readBoolean(), buf.readBoolean());
        }

        static void handle(UseAbility m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null) return;
                var ab = com.aoe2mod.ability.UnitAbilities.byId(m.ability);
                if (ab == null) return;
                java.util.List<com.aoe2mod.entity.AoeUnitEntity> units = new java.util.ArrayList<>();
                for (int id : m.ids) {
                    if (p.level().getEntity(id) instanceof com.aoe2mod.entity.AoeUnitEntity u && u.isAlive() && ab.forUnit(u.getUnit().id)
                            && u.getOwnerUUID().filter(p.getUUID()::equals).isPresent()) units.add(u);
                }
                if (units.isEmpty()) return;
                net.minecraft.core.BlockPos pos = m.hasPos ? m.pos : null;
                if (!m.auto && ab.target() == com.aoe2mod.ability.UnitAbilities.Target.POINT && pos != null) {
                    final net.minecraft.world.phys.Vec3 c = net.minecraft.world.phys.Vec3.atCenterOf(pos);
                    units.sort(java.util.Comparator.comparingDouble(u -> u.distanceToSqr(c)));
                    for (var u : units) if (com.aoe2mod.ability.UnitAbilities.use(u, m.ability, pos, false)) break;
                    return;
                }
                if (m.auto) {                                        // one state for the whole group: follow the first unit's flipped value
                    boolean target = !com.aoe2mod.ability.UnitAbilities.auto(units.get(0), m.ability);
                    for (var u : units) if (com.aoe2mod.ability.UnitAbilities.auto(u, m.ability) != target) com.aoe2mod.ability.UnitAbilities.use(u, m.ability, null, true);
                    return;
                }
                if (ab.toggle()) {
                    boolean target = !com.aoe2mod.ability.UnitAbilities.on(units.get(0), m.ability);
                    for (var u : units) if (com.aoe2mod.ability.UnitAbilities.on(u, m.ability) != target) com.aoe2mod.ability.UnitAbilities.use(u, m.ability, null, false);
                    return;
                }
                for (var u : units) com.aoe2mod.ability.UnitAbilities.use(u, m.ability, pos, false);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** v815: RoN dusk / dawn announcement (message + wolf howl / rooster). */
    public record DayNight(boolean dawn) {
        static void encode(DayNight m, FriendlyByteBuf buf) { buf.writeBoolean(m.dawn); }
        static DayNight decode(FriendlyByteBuf buf) { return new DayNight(buf.readBoolean()); }

        static void handle(DayNight m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.AlertClient.dayNight(m.dawn)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record AttackAlert(float x, float z) {
        static void encode(AttackAlert m, FriendlyByteBuf buf) { buf.writeFloat(m.x); buf.writeFloat(m.z); }
        static AttackAlert decode(FriendlyByteBuf buf) { return new AttackAlert(buf.readFloat(), buf.readFloat()); }

        static void handle(AttackAlert m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.aoe2mod.client.AlertClient.alert(m.x, m.z)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi: trạng thái phòng chờ / ván (MatchControl). state 0 phòng chờ, 1 đang chơi; open = mở màn hình phòng chờ. */
    public record SyncMatch(int state, int countdown, boolean host, int mySlot, int size, int players, long seed, int[] settings,
                            String[] names, int[] civ, int[] color, int[] team, boolean[] taken, boolean[] ready, boolean[] online,
                            int[] tcs, int generation, boolean open, int[] ai) {
        static void encode(SyncMatch m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.state); buf.writeVarInt(m.countdown); buf.writeBoolean(m.host); buf.writeVarInt(m.mySlot + 1);
            buf.writeVarInt(m.size); buf.writeVarInt(m.players); buf.writeLong(m.seed); buf.writeVarIntArray(m.settings);
            buf.writeVarInt(m.names.length);
            for (int i = 0; i < m.names.length; i++) {
                buf.writeUtf(m.names[i], 32); buf.writeVarInt(m.civ[i] + 1); buf.writeVarInt(m.color[i] + 1); buf.writeVarInt(m.team[i]);
                buf.writeBoolean(m.taken[i]); buf.writeBoolean(m.ready[i]); buf.writeBoolean(m.online[i]); buf.writeVarInt(m.ai[i] + 1);
            }
            buf.writeVarIntArray(m.tcs); buf.writeVarInt(m.generation); buf.writeBoolean(m.open);
        }
        static SyncMatch decode(FriendlyByteBuf buf) {
            int state = buf.readVarInt(), countdown = buf.readVarInt();
            boolean host = buf.readBoolean();
            int mySlot = buf.readVarInt() - 1, size = buf.readVarInt(), players = buf.readVarInt();
            long seed = buf.readLong();
            int[] settings = buf.readVarIntArray(16);
            int n = Math.min(8, buf.readVarInt());
            String[] names = new String[n];
            int[] civ = new int[n], color = new int[n], team = new int[n];
            boolean[] taken = new boolean[n], ready = new boolean[n], online = new boolean[n];
            int[] ai = new int[n];
            for (int i = 0; i < n; i++) {
                names[i] = buf.readUtf(32); civ[i] = buf.readVarInt() - 1; color[i] = buf.readVarInt() - 1; team[i] = buf.readVarInt();
                taken[i] = buf.readBoolean(); ready[i] = buf.readBoolean(); online[i] = buf.readBoolean(); ai[i] = buf.readVarInt() - 1;
            }
            int[] tcs = buf.readVarIntArray(64);
            int gen = buf.readVarInt();
            boolean open = buf.readBoolean();
            return new SyncMatch(state, countdown, host, mySlot, size, players, seed, settings, names, civ, color, team, taken, ready, online, tcs, gen, open, ai);
        }

        static void handle(SyncMatch m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.ClientMatch.apply(m)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** v690: Server → client: điểm xuất phát (ô, x, z) của map RoN trong phòng chờ. */
    public record SyncStarts(int[] flat) {
        static void encode(SyncStarts m, FriendlyByteBuf buf) { buf.writeVarIntArray(m.flat); }
        static SyncStarts decode(FriendlyByteBuf buf) { return new SyncStarts(buf.readVarIntArray(64)); }
        static void handle(SyncStarts m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.ClientMatch.starts = m.flat));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Người chơi → server: thao tác trong phòng chờ (MatchControl.A_*). */
    public record LobbyAction(int action, int a, int b) {
        static void encode(LobbyAction m, FriendlyByteBuf buf) { buf.writeVarInt(m.action); buf.writeVarInt(m.a + 1); buf.writeVarInt(m.b + 1); }
        static LobbyAction decode(FriendlyByteBuf buf) { return new LobbyAction(buf.readVarInt(), buf.readVarInt() - 1, buf.readVarInt() - 1); }

        static void handle(LobbyAction m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p != null) com.aoe2mod.game.MatchControl.handle(p, m.action, m.a, m.b);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi (Custom map): true = hãy đặt Town Center khởi đầu ở bất cứ đâu; false = đã đặt xong. */
    /** Server → client: kịch bản kết thúc (hành động "result" của trigger): hiện màn Thắng / Thua. */
    public record ScenarioResult(boolean win, String text) {
        static void encode(ScenarioResult m, FriendlyByteBuf buf) { buf.writeBoolean(m.win); buf.writeUtf(m.text, 600); }
        static ScenarioResult decode(FriendlyByteBuf buf) { return new ScenarioResult(buf.readBoolean(), buf.readUtf(600)); }

        static void handle(ScenarioResult m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.campaign.CampaignEvents.onResult(m.win, m.text)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → client: danh sách mục tiêu kịch bản (text; {trạng thái, tiến độ, đích}) cho HUD. */
    public record ScenarioObjectives(java.util.List<String> texts, java.util.List<int[]> nums) {
        static void encode(ScenarioObjectives m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.texts.size());
            for (int i = 0; i < m.texts.size(); i++) { buf.writeUtf(m.texts.get(i), 300); int[] n = m.nums.get(i); buf.writeVarInt(n[0]); buf.writeVarInt(n[1]); buf.writeVarInt(n[2]); }
        }
        static ScenarioObjectives decode(FriendlyByteBuf buf) {
            int c = Math.min(buf.readVarInt(), 64);
            java.util.List<String> t = new java.util.ArrayList<>(); java.util.List<int[]> n = new java.util.ArrayList<>();
            for (int i = 0; i < c; i++) { t.add(buf.readUtf(300)); n.add(new int[]{buf.readVarInt(), buf.readVarInt(), buf.readVarInt()}); }
            return new ScenarioObjectives(t, n);
        }
        static void handle(ScenarioObjectives m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.ObjectivesHud.set(m.texts, m.nums)));
            ctx.get().setPacketHandled(true);
        }
    }

    public record CustomStart(boolean pending) {
        static void encode(CustomStart m, FriendlyByteBuf buf) { buf.writeBoolean(m.pending); }
        static CustomStart decode(FriendlyByteBuf buf) { return new CustomStart(buf.readBoolean()); }

        static void handle(CustomStart m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.ClientMatch.setPendingTc(m.pending)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Người chơi → server (Custom map): đặt Town Center khởi đầu tại origin, xoay rot (0..3). */
    public record FoundCapital(net.minecraft.core.BlockPos origin, int rot) {
        static void encode(FoundCapital m, FriendlyByteBuf buf) { buf.writeBlockPos(m.origin); buf.writeVarInt(m.rot); }
        static FoundCapital decode(FriendlyByteBuf buf) { return new FoundCapital(buf.readBlockPos(), buf.readVarInt()); }

        static void handle(FoundCapital m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || !com.aoe2mod.game.MatchControl.pendingTc(p)) return;
                if (p.distanceToSqr(m.origin.getX() + 0.5, p.getY(), m.origin.getZ() + 0.5) > 2000.0D * 2000.0D) return;
                com.aoe2mod.game.MatchControl.foundCapital(p, m.origin, net.minecraft.world.level.block.Rotation.values()[Math.floorMod(m.rot, 4)]);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** Server → người chơi (v449): bắt đầu (true) hoặc kết thúc (false) chế độ "bia tập bám theo chuột". */
    public record DummyCarry(boolean on) {
        static void encode(DummyCarry m, FriendlyByteBuf buf) { buf.writeBoolean(m.on); }
        static DummyCarry decode(FriendlyByteBuf buf) { return new DummyCarry(buf.readBoolean()); }

        static void handle(DummyCarry m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aoe2mod.client.DummyCarryClient.set(m.on)));
            ctx.get().setPacketHandled(true);
        }
    }

    /** Người chơi → server (v449): mode 0 = dời bia tập tới (x, y, z); 1 = đặt xuống; 2 = hủy (xóa bia). */
    public record DummyMove(int mode, double x, double y, double z) {
        static void encode(DummyMove m, FriendlyByteBuf buf) { buf.writeVarInt(m.mode); buf.writeDouble(m.x); buf.writeDouble(m.y); buf.writeDouble(m.z); }
        static DummyMove decode(FriendlyByteBuf buf) { return new DummyMove(buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble()); }

        static void handle(DummyMove m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p == null || !com.aoe2mod.game.DummyCarry.carrying(p)) return;       // chỉ khi đang cầm bia do lệnh cheat tạo
                if (m.mode == 0) {
                    if (Double.isFinite(m.x) && Double.isFinite(m.y) && Double.isFinite(m.z) && Math.abs(m.x) < 3.0E7 && Math.abs(m.z) < 3.0E7)
                        com.aoe2mod.game.DummyCarry.move(p, m.x, m.y, m.z);
                } else if (m.mode == 1) com.aoe2mod.game.DummyCarry.drop(p);
                else com.aoe2mod.game.DummyCarry.cancel(p);
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
