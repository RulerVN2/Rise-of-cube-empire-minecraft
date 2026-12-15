package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.civ.CivData;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.item.BuildingItem;
import com.aoe2mod.tech.Age;
import com.aoe2mod.tech.CheatData;
import com.aoe2mod.tech.PlayerTechData;
import com.aoe2mod.tech.Tech;
import com.aoe2mod.tech.Techs;
import com.aoe2mod.tech.UnitUpgrades;
import com.aoe2mod.unit.UnitType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Lệnh cheat để thử mod (cần quyền 2, tức bật "Allow Cheats"):
 * /aoe2 cheat resources [số] | age &lt;tên&gt; | research &lt;id|all&gt; | finish | aegis [true|false] | pop [số|reset] | fast &lt;true|false&gt; | spawn &lt;đơn vị&gt; [số] | build &lt;công trình&gt; | reset
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class CheatEvents {
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> cheat = Commands.literal("cheat")
                .requires(s -> Aoe2Mod.DEV_CHEATS && s.hasPermission(2) && com.aoe2mod.game.MatchControl.cheatsAllowed(s.getServer())
                        || com.aoe2mod.game.MatchControl.sandbox(s.getServer()));       // v943: Sandbox mở lệnh cheat cho mọi người trong phòng   // phòng chờ có thể tắt cheat

        cheat.then(Commands.literal("resources").executes(c -> resources(c.getSource(), 1000))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 100000))
                        .executes(c -> resources(c.getSource(), IntegerArgumentType.getInteger(c, "amount")))));

        // v807: đã bỏ lệnh cheat Age (không còn hệ Age)

        List<String> techIds = new ArrayList<>();
        for (Tech t : Techs.ALL) techIds.add(t.id());
        techIds.add("all");
        cheat.then(Commands.literal("research").then(Commands.argument("tech", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(techIds, b))
                .executes(c -> research(c.getSource(), StringArgumentType.getString(c, "tech")))));

        cheat.then(Commands.literal("fast").then(Commands.argument("on", BoolArgumentType.bool())
                .executes(c -> fast(c.getSource(), BoolArgumentType.getBool(c, "on")))));

        List<String> unitIds = new ArrayList<>();
        unitIds.add("villager");
        for (UnitType u : UnitType.values()) unitIds.add(u.id);
        cheat.then(Commands.literal("spawn").then(Commands.argument("unit", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(unitIds, b))
                .executes(c -> spawn(c.getSource(), StringArgumentType.getString(c, "unit"), 1, 0))
                .then(Commands.argument("count", IntegerArgumentType.integer(1, 50))
                        .executes(c -> spawn(c.getSource(), StringArgumentType.getString(c, "unit"), IntegerArgumentType.getInteger(c, "count"), 0))
                        .then(Commands.argument("slot", IntegerArgumentType.integer(1, 8))        // v947: thả cho ô (phe) khác, kể cả AI, tại chỗ bạn đang đứng
                                .executes(c -> spawn(c.getSource(), StringArgumentType.getString(c, "unit"), IntegerArgumentType.getInteger(c, "count"), IntegerArgumentType.getInteger(c, "slot")))))));

        cheat.then(Commands.literal("spawnall").executes(c -> spawnAll(c.getSource())));   // v573: mỗi loại lính một con, để chụp chân dung (/aoe2chandung)

        List<String> buildingIds = new ArrayList<>();
        for (Building b : Building.values()) buildingIds.add(b.id);
        cheat.then(Commands.literal("build").then(Commands.argument("building", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(buildingIds, b))
                .executes(c -> build(c.getSource(), StringArgumentType.getString(c, "building"), 0))
                .then(Commands.argument("slot", IntegerArgumentType.integer(1, 8))               // v947: xây cho ô khác (kể cả AI)
                        .executes(c -> build(c.getSource(), StringArgumentType.getString(c, "building"), IntegerArgumentType.getInteger(c, "slot"))))));

        cheat.then(Commands.literal("dummy").executes(c -> dummy(c.getSource())));

        cheat.then(Commands.literal("pop").executes(c -> popCap(c.getSource(), 200))
                .then(Commands.literal("reset").executes(c -> popCap(c.getSource(), 0)))
                .then(Commands.argument("max", IntegerArgumentType.integer(1, 1000))
                        .executes(c -> popCap(c.getSource(), IntegerArgumentType.getInteger(c, "max")))));

        cheat.then(Commands.literal("aegis").executes(c -> aegis(c.getSource(), null))
                .then(Commands.argument("on", BoolArgumentType.bool()).executes(c -> aegis(c.getSource(), BoolArgumentType.getBool(c, "on")))));

        cheat.then(Commands.literal("revive").executes(c -> revive(c.getSource())));
        cheat.then(Commands.literal("rematch").executes(c -> rematch(c.getSource())));

        cheat.then(Commands.literal("finish").executes(c -> finish(c.getSource())));

        cheat.then(Commands.literal("reset").executes(c -> reset(c.getSource())));

        event.getDispatcher().register(Commands.literal("aoe2").then(cheat)
                .then(Commands.literal("unstick").executes(c -> unstick(c.getSource())))
                .then(Commands.literal("surrender").executes(c -> surrender(c.getSource())))
                .then(Commands.literal("pop").executes(c -> popInfo(c.getSource()))
                        .then(Commands.literal("recount").requires(s -> s.hasPermission(2)).executes(c -> popRecount(c.getSource())))));
    }

    private static int resources(CommandSourceStack src, int amount) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        for (ResourceType t : ResourceType.values()) ResourceData.add(p, t, amount);
        src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.resources", amount), true);
        return 1;
    }

    private static int setAge(CommandSourceStack src, Age a) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        PlayerTechData.setAge(src.getServer(), p.getUUID(), a.ordinal());
        src.sendSuccess(() -> Component.translatable("message.aoe2.age.reached", Component.translatable("age.aoe2." + a.key)), true);
        return 1;
    }

    private static int research(CommandSourceStack src, String id) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        var server = src.getServer();
        if (id.equals("all")) {
            PlayerTechData.setAge(server, p.getUUID(), Age.CASTLE.ordinal());
            for (Tech t : Techs.ALL) if (!t.isAge()) PlayerTechData.addTech(server, p.getUUID(), t.id());
            for (Tech t : Techs.ALL) if (t.isUpgrade()) UnitUpgrades.convertAll(server, p.getUUID(), t.from());
            UnitUpgrades.refreshAll(server, p.getUUID());
            src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.research_all"), true);
            return 1;
        }
        Tech t = Techs.byId(id);
        if (t == null) {
            src.sendFailure(Component.translatable("message.aoe2.cheat.unknown", id));
            return 0;
        }
        PlayerTechData.complete(server, p.getUUID(), t);
        if (t.isUpgrade()) UnitUpgrades.convertAll(server, p.getUUID(), t.from());
        else if (t.isSmith()) UnitUpgrades.refreshAll(server, p.getUUID());
        src.sendSuccess(() -> Component.translatable("message.aoe2.tech.researched", com.aoe2mod.tech.QueueItems.techName(t)), true);
        return 1;
    }

    private static int fast(CommandSourceStack src, boolean on) {
        CheatData.get(src.getServer()).setFast(on);
        src.sendSuccess(() -> Component.translatable(on ? "message.aoe2.cheat.fast_on" : "message.aoe2.cheat.fast_off", CheatData.FAST_FACTOR), true);
        return 1;
    }

    /** v947: chủ của ô `slot` (1..8): người chơi hoặc chủ ảo của AI; null nếu ô trống. */
    @javax.annotation.Nullable
    private static java.util.UUID slotOwner(CommandSourceStack src, int slot) {
        var d = com.aoe2mod.game.MatchData.get(src.getServer());
        if (slot < 1 || slot > d.slots.length) return null;
        return d.slots[slot - 1].player;
    }

    private static int spawn(CommandSourceStack src, String id, int count, int slot) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        boolean ok = id.equals("villager");
        for (UnitType u : UnitType.values()) if (u.id.equals(id)) ok = true;
        if (!ok) {
            src.sendFailure(Component.translatable("message.aoe2.cheat.unknown", id));
            return 0;
        }
        ServerLevel level = p.serverLevel();
        java.util.UUID other = slot > 0 ? slotOwner(src, slot) : null;
        if (slot > 0 && other == null) {
            src.sendFailure(Component.translatable("message.aoe2.cheat.slot_empty", slot));
            return 0;
        }
        for (int i = 0; i < count; i++) {
            BlockPos at = p.blockPosition().offset(level.random.nextInt(7) - 3, 0, level.random.nextInt(7) - 3);
            if (other != null) com.aoe2mod.block.OwnedBlockEntity.spawnAtFor(level, at, other, id, null);
            else com.aoe2mod.block.OwnedBlockEntity.spawnAt(level, at, p, id);
        }
        src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.spawned", count, Component.translatable("entity.aoe2." + id)), true);
        return count;
    }

    private static int spawnAll(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        List<String> ids = new ArrayList<>();
        ids.add("villager");
        for (UnitType u : UnitType.values()) ids.add(u.id);
        int i = 0;
        for (String id : ids) {
            BlockPos at = p.blockPosition().offset(3 + (i % 8) * 2, 0, -8 + (i / 8) * 2);
            com.aoe2mod.block.OwnedBlockEntity.spawnAt(level, at, p, id);
            i++;
        }
        int total = i;
        src.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Created " + total + " units. Wait a few seconds, then type /aoe2chandung"), true);
        return total;
    }

    /** Bia tập (Dummy Target) đặt tại điểm trên đất mà người chơi đang nhắm (như /aoe2 cheat build). */
    private static int dummy(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        HitResult hit = p.pick(60.0D, 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            src.sendFailure(Component.translatable("message.aoe2.cheat.aim"));
            return 0;
        }
        ServerLevel level = p.serverLevel();
        BlockPos at = ((BlockHitResult) hit).getBlockPos().above();
        com.aoe2mod.entity.DummyTarget d = com.aoe2mod.registry.ModEntities.DUMMY_TARGET.get().create(level);
        if (d == null) return 0;
        d.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, p.getYRot() + 180.0F, 0.0F);
        level.addFreshEntity(d);
        com.aoe2mod.game.DummyCarry.start(p, d);            // v449: bia bám theo con trỏ chuột, bấm lần nữa để đặt
        com.aoe2mod.network.ModNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new com.aoe2mod.network.ModNetwork.DummyCarry(true));
        src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.dummy"), true);
        return 1;
    }

    private static int build(CommandSourceStack src, String id, int slot) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        Building b = null;
        for (Building x : Building.values()) if (x.id.equals(id)) b = x;
        if (b == null) {
            src.sendFailure(Component.translatable("message.aoe2.cheat.unknown", id));
            return 0;
        }
        HitResult hit = p.pick(60.0D, 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            src.sendFailure(Component.translatable("message.aoe2.cheat.aim"));
            return 0;
        }
        ServerLevel level = p.serverLevel();
        java.util.UUID owner = slot > 0 ? slotOwner(src, slot) : p.getUUID();
        if (owner == null) {
            src.sendFailure(Component.translatable("message.aoe2.cheat.slot_empty", slot));
            return 0;
        }
        BlockPos origin = BuildingItem.originFor(level, ((BlockHitResult) hit).getBlockPos(), b, com.aoe2mod.building.BuildingTemplate.variantOf(level.getServer(), owner));
        Rotation rot = BuildingPlacement.rotationFor(p.getDirection());
        String err = BuildingPlacement.check(level, origin, b, com.aoe2mod.building.BuildingTemplate.variantOf(level.getServer(), owner), rot);
        if (err != null) {
            src.sendFailure(Component.translatable("message.aoe2.building." + err));
            return 0;
        }
        int colorIdx = slot > 0 ? com.aoe2mod.civ.Owners.color(level.getServer(), owner).ordinal() : CivData.getColor(p).ordinal();
        BuildingPlacement.buildInstantly(level, origin, b, rot, owner, colorIdx);
        PlayerTechData.sync(p);
        src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.built", Component.translatable("item.aoe2." + id)), true);
        return 1;
    }

    /** /aoe2 cheat pop [n|reset]: đặt ngay giới hạn dân số (mặc định 200, bỏ qua nhà và trần config); reset trả về tính theo nhà. */
    private static int popCap(CommandSourceStack src, int n) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        com.aoe2mod.pop.PopData.setCapOverride(src.getServer(), p.getUUID(), n);
        if (n > 0) src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.pop", n), true);
        else src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.pop_reset"), true);
        return Math.max(n, 0);
    }

    /** /aoe2 surrender (như /rts-surrender của Reign of Nether): đầu hàng ngay, mất hết lính + công trình, thành Spectator. */
    private static int surrender(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        if (com.aoe2mod.play.PlayStyleData.current(p.level()) != com.aoe2mod.play.PlayStyle.RTS) {
            src.sendFailure(Component.translatable("message.aoe2.surrender.not_rts"));
            return 0;
        }
        if (!com.aoe2mod.game.DefeatData.defeat(p, true)) {
            src.sendFailure(Component.translatable("message.aoe2.surrender.already"));
            return 0;
        }
        return 1;
    }

    /** /aoe2 cheat rematch: mọi người đã thua trở lại, xóa cờ kết thúc ván (không trả lại đồ đã mất). */
    private static int rematch(CommandSourceStack src) {
        int n = com.aoe2mod.game.DefeatData.rematch(src.getServer());
        src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.rematch", n), true);
        return n;
    }

    /** /aoe2 cheat revive: xóa trạng thái đã thua của mình (không trả lại đơn vị / công trình đã mất). */
    private static int revive(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        boolean ok = com.aoe2mod.game.DefeatData.revive(src.getServer(), p.getUUID());
        if (ok) src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.revive"), true);
        else src.sendFailure(Component.translatable("message.aoe2.cheat.revive_none"));
        return ok ? 1 : 0;
    }

    /** /aoe2 cheat aegis [on|off]: như mã aegis của AoE2, xây / huấn luyện / nghiên cứu xong ngay (không tham số = đảo trạng thái). */
    private static int aegis(CommandSourceStack src, Boolean on) {
        CheatData d = CheatData.get(src.getServer());
        boolean v = on != null ? on : !d.isAegis();
        d.setAegis(v);
        src.sendSuccess(() -> Component.translatable(v ? "message.aoe2.cheat.aegis_on" : "message.aoe2.cheat.aegis_off"), true);
        return v ? 1 : 0;
    }

    /** /aoe2 cheat finish: mọi công nghệ đang nghiên cứu của mình xong ngay lập tức. */
    private static int finish(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        int n = 0;
        for (var be : com.aoe2mod.economy.AreaRegistry.coresOf(p.serverLevel(), p.getUUID())) if (be.finishResearchNow()) n++;
        int done = n;
        if (n == 0) src.sendFailure(Component.translatable("message.aoe2.cheat.finish_none"));
        else src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.finish", done), true);
        return n;
    }

    /** /aoe2 pop: dân số hiện có / giới hạn của mình. */
    private static int popInfo(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        com.aoe2mod.pop.PopData d = com.aoe2mod.pop.PopData.get(src.getServer());
        src.sendSuccess(() -> Component.translatable("message.aoe2.pop.info", d.count(p.getUUID()), d.cap(p.getUUID()),
                d.rawCap(p.getUUID()), com.aoe2mod.ModConfig.MAX_POP.get()), false);
        return d.count(p.getUUID());
    }

    /** /aoe2 pop recount (quyền 2): dựng lại bộ đếm dân số từ các đơn vị đang nạp. */
    private static int popRecount(CommandSourceStack src) {
        int n = com.aoe2mod.pop.PopData.recount(src.getServer());
        src.sendSuccess(() -> Component.translatable("message.aoe2.pop.recount", n), true);
        return n;
    }

    /** Đưa lính/dân làng của mình đang kẹt trong công trình ra ngoài (mọi người chơi dùng được). */
    private static int unstick(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        int n = com.aoe2mod.building.BuildingExits.evict(p.serverLevel(), p.getUUID());
        src.sendSuccess(() -> Component.translatable("message.aoe2.unstick", n), false);
        return n;
    }

    private static int reset(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        PlayerTechData.clear(src.getServer(), p.getUUID());
        src.sendSuccess(() -> Component.translatable("message.aoe2.cheat.reset"), true);
        return 1;
    }
}
