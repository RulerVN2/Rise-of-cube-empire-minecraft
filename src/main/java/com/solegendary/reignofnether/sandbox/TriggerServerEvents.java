package com.solegendary.reignofnether.sandbox;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.alliance.AlliancesServerEvents;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.scenario.ScenarioUtils;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.registrars.PacketHandler;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.AttackerUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/**
 * ROCE: keeps the campaign triggers of a world and runs them as a test from the sandbox. The player who starts the test
 * is "our side", everyone not allied with them is the enemy (see PlayerSlots).
 */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class TriggerServerEvents {
    public static final int MAX_TRIGGERS = 30, MAX_UNITS = 30, MAX_TEXT = 120;

    private static class Store extends SavedData {
        final List<Trigger> triggers = new ArrayList<>();

        static Store load(CompoundTag tag) {
            Store store = new Store();
            for (Tag t : tag.getList("triggers", Tag.TAG_COMPOUND)) store.triggers.add(Trigger.load((CompoundTag) t));
            return store;
        }

        @Override public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            triggers.forEach(t -> list.add(t.save()));
            tag.put("triggers", list);
            return tag;
        }
    }

    private static Store store(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Store::load, Store::new, "roce-triggers");
    }

    public static List<Trigger> triggers(ServerLevel level) { return store(level).triggers; }

    // ---- the running test ----
    private static String side = null;                        // null: not running
    private static ServerLevel world = null;
    private static int ticks = 0;
    private static final Map<Integer, Integer> fired = new HashMap<>();   // index -> tick it fired at
    private static final java.util.Map<Integer, Integer> lastRun = new java.util.HashMap<>();
    private static final List<String[]> allied = new ArrayList<>();
    private static final int MAX_QUEUE = 20, MAX_BROUGHT = 200;
    private static final Set<Integer> seenEnemy = new HashSet<>();        // CLEARED areas that have held an enemy
    private static boolean hadUnits = false;
    private static boolean finished = false;                 // won or lost: waiting to be stopped
    private static boolean wasFrozen = false;                // go back to standing still on stop
    private static CampaignSnapshot before = null;           // the pieces as they were when the test began
    private static final List<Entity> brought = new ArrayList<>();

    private static Trigger.Action lastEnd = null;                        // how the last test ended

    public static Trigger.Action lastEnd() { return lastEnd; }
    public static boolean running() { return side != null; }
    public static boolean finished() { return finished; }
    public static boolean hasFired(int index) { return fired.containsKey(index); }
    public static List<Entity> brought() { return brought; }

    public static void add(ServerLevel level, Trigger t) {
        Store s = store(level);
        if (running() || s.triggers.size() >= MAX_TRIGGERS) return;
        s.triggers.add(sanitise(s.triggers, s.triggers.size(), t));
        changed(level);
    }

    public static void update(ServerLevel level, int index, Trigger t) {
        Store s = store(level);
        if (running() || index < 0 || index >= s.triggers.size()) return;
        s.triggers.set(index, sanitise(s.triggers, index, t));
        changed(level);
    }

    /** triggers that waited for the removed one wait for whatever it waited for */
    public static void remove(ServerLevel level, int index) {
        Store s = store(level);
        if (running() || index < 0 || index >= s.triggers.size()) return;
        int earlier = s.triggers.remove(index).after();
        int heir = earlier > index ? earlier - 1 : earlier;
        s.triggers.replaceAll(t -> t.after() == index ? t.withAfter(heir) : t.after() > index ? t.withAfter(t.after() - 1) : t);
        changed(level);
    }

    /** swaps a trigger with its neighbour, keeping who waits for whom */
    public static void move(ServerLevel level, int index, int by) {
        Store s = store(level);
        int other = index + by;
        if (running() || Math.abs(by) != 1 || index < 0 || index >= s.triggers.size() || other < 0 || other >= s.triggers.size()) return;
        Collections.swap(s.triggers, index, other);
        s.triggers.replaceAll(t -> t.after() == index ? t.withAfter(other) : t.after() == other ? t.withAfter(index) : t);
        changed(level);
    }

    private static Trigger sanitise(List<Trigger> list, int index, Trigger t) {
        int after = t.after();
        if (after < 0 || after >= list.size() || after == index) after = -1;
        for (int i = after, steps = 0; i >= 0 && i < list.size(); i = list.get(i).after())       // no waiting in a circle
            if (i == index || ++steps > list.size()) {
                after = -1;
                break;
            }
        return new Trigger(t.condition(), t.area(), Math.max(1, Math.min(t.value(), 3600)), t.action(), t.point(), t.unit(),
                Math.max(1, Math.min(t.amount(), t.action().needsPoint() ? MAX_UNITS : 100_000)), after, clip(t.text()),
                clip(t.name()), t.enabled(), Math.max(1, Math.min(t.player(), PlayerSlots.COUNT - 1)),
                Math.max(0, Math.min(t.repeat(), 3600)), clip(t.product()));
    }

    public static void clear(ServerLevel level) {
        if (running()) return;
        store(level).triggers.clear();
        changed(level);
    }

    public static boolean setText(ServerLevel level, int index, String text) {
        Store s = store(level);
        if (index < 0 || index >= s.triggers.size()) return false;
        s.triggers.set(index, s.triggers.get(index).withText(clip(text)));
        changed(level);
        return true;
    }

    /** written at once, as RoN does with scenario roles: an author's work must not depend on a clean shutdown */
    private static void changed(ServerLevel level) {
        store(level).setDirty();
        level.getServer().overworld().getDataStorage().save();
    }

    private static String clip(String s) { return s.length() > MAX_TEXT ? s.substring(0, MAX_TEXT) : s; }

    public static void start(ServerLevel level, String player) {
        stop();
        if (triggers(level).stream().noneMatch(Trigger::enabled) || triggers(level).stream().anyMatch(t -> t.enabled() && t.incomplete()))
            return;                                                         // the menu says which one lacks a place
        lastEnd = null;
        side = player;
        world = level;
        before = CampaignSnapshot.take(level, player);
        allyTeams(player);
        wasFrozen = CampaignFreeze.frozen();
        if (wasFrozen) CampaignFreeze.set(level.getServer(), false, null);
    }

    /** ends the test: every unit and the player's resources go back to how they were, and time stops again */
    public static void stop() {
        for (String[] pair : allied) AlliancesServerEvents.removeAlliance(pair[0], pair[1]);
        if (before != null) {
            before.restore(world);
            if (wasFrozen) CampaignFreeze.set(world.getServer(), true, side);
        }
        forget();
    }

    private static void forget() {
        brought.clear();
        fired.clear();
        lastRun.clear();
        allied.clear();
        seenEnemy.clear();
        hadUnits = false;
        finished = false;
        wasFrozen = false;
        before = null;
        CampaignSnapshot.forgetRecording();
        ticks = 0;
        side = null;
        world = null;
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent evt) { forget(); }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || side == null || finished || CampaignFreeze.frozen() || ++ticks % 10 != 0) return;
        List<Trigger> list = triggers(world);
        for (int i = 0; i < list.size() && !finished; i++) {
            Trigger t = list.get(i);
            if (!t.enabled()) continue;
            if (fired.containsKey(i)) {                 // done once already: again, if it repeats
                if (t.repeat() > 0 && ticks - lastRun.get(i) >= t.repeat() * 20) {
                    lastRun.put(i, ticks);
                    run(t, false);
                }
                continue;
            }
            if (t.after() >= 0 && !fired.containsKey(t.after())) continue;
            if (holds(i, t)) {
                fired.put(i, ticks);
                lastRun.put(i, ticks);
                run(t, true);
                if (world != null) world.getServer().getPlayerList().getPlayers().forEach(TriggerServerEvents::sync);
            }
        }
    }

    private static boolean holds(int index, Trigger t) {
        return switch (t.condition()) {
            // a timer counts from the start of the test, or from the trigger it waits for
            case TIMER -> ticks - (t.after() >= 0 ? fired.get(t.after()) : 0) >= t.value() * 20;
            case ENTER -> ourUnits().stream().anyMatch(u -> near(u.blockPosition(), t.area(), t.value()));
            case CLEARED -> {
                boolean enemy = enemyIn(t.area(), t.value());
                if (enemy) seenEnemy.add(index);
                yield !enemy && seenEnemy.contains(index);
            }
            case LOST -> {
                boolean none = ourUnits().isEmpty();
                if (!none) hadUnits = true;
                yield none && hadUnits;
            }
        };
    }

    private static List<LivingEntity> ourUnits() {
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity e : UnitServerEvents.getAllUnits())
            if (e.isAlive() && e instanceof Unit u && u.getOwnerName().equals(side)) out.add(e);
        return out;
    }

    private static boolean hostile(String owner) {
        return !owner.isEmpty() && !AlliancesServerEvents.isAlliedOrOwned(side, owner);
    }

    private static boolean enemyIn(BlockPos area, int radius) {
        for (LivingEntity e : UnitServerEvents.getAllUnits())
            if (e.isAlive() && e instanceof Unit u && hostile(u.getOwnerName()) && near(e.blockPosition(), area, radius)) return true;
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (hostile(b.ownerName) && near(b.centrePos, area, radius)) return true;
        return false;
    }

    private static boolean near(BlockPos a, BlockPos b, int radius) {
        long dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz <= (long) radius * radius;
    }

    /** the teams set for the scenario roles hold in a test too */
    private static void allyTeams(String author) {
        for (int i = 0; i < PlayerSlots.COUNT; i++)
            for (int j = i + 1; j < PlayerSlots.COUNT; j++) {
                var a = ScenarioUtils.getScenarioRole(false, i);
                var b = ScenarioUtils.getScenarioRole(false, j);
                if (a == null || b == null || a.teamNumber != b.teamNumber) continue;
                String first = PlayerSlots.owner(false, i, author), second = PlayerSlots.owner(false, j, author);
                if (AlliancesServerEvents.isAllied(first, second)) continue;
                AlliancesServerEvents.addAlliance(first, second);
                allied.add(new String[] { first, second });
            }
    }

    /** queues a player's own buildings; destroy them and the order cannot be filled */
    private static void train(Trigger t) {
        String owner = PlayerSlots.roleName(false, t.player());
        List<ProductionPlacement> places = new ArrayList<>();
        ProductionItem item = null;
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (b instanceof ProductionPlacement place && place.isBuilt && place.ownerName.equals(owner)
                    && place.getBuilding() instanceof ProductionBuilding kind)
                for (ProductionItem made : kind.productions.get())
                    if (made.getItemName().equals(t.product())) {
                        item = made;
                        places.add(place);
                        break;
                    }
        if (places.isEmpty()) {
            for (ServerPlayer p : world.getServer().getPlayerList().getPlayers())
                p.sendSystemMessage(Component.translatable("sandbox.reignofnether.trigger.say.no_building", owner, t.product()));
            return;
        }
        BlockPos march = t.point().equals(BlockPos.ZERO) ? null : t.point();
        for (int i = 0; i < t.amount(); i++) {
            ProductionPlacement place = places.get(i % places.size());
            if (place.productionQueue.size() < MAX_QUEUE) place.queueScripted(item, march);
        }
    }

    private static void run(Trigger t, boolean first) {
        switch (t.action()) {
            case MESSAGE -> announce(t, "sandbox.reignofnether.trigger.say.message");
            case TRAIN -> {
                if (first && !t.text().isEmpty()) announce(t, "");
                train(t);
            }
            case ATTACK_WAVE -> {
                if (first) announce(t, "sandbox.reignofnether.trigger.say.attack");
                if (brought.stream().filter(Entity::isAlive).count() < MAX_BROUGHT)
                    bring(t, PlayerSlots.roleName(false, t.player()), t.condition().needsArea() ? t.area() : nearestOfOurs(t.point()));
            }
            case REINFORCE -> {
                if (first) announce(t, "sandbox.reignofnether.trigger.say.reinforce");
                bring(t, side, null);
            }
            case RESOURCES -> {
                if (first) announce(t, "sandbox.reignofnether.trigger.say.resources");
                ResourcesServerEvents.addSubtractResources(new Resources(side, t.amount(), t.amount(), t.amount()));
            }
            case VICTORY, DEFEAT -> {
                announce(t, t.action() == Trigger.Action.VICTORY ? "sandbox.reignofnether.trigger.say.victory"
                        : "sandbox.reignofnether.trigger.say.defeat");
                // the match is over: the field stays as it is, time stopped if it was before, until the author presses stop
                lastEnd = t.action();
                finished = true;
                if (wasFrozen) CampaignFreeze.set(world.getServer(), true, side);
            }
        }
    }

    private static BlockPos nearestOfOurs(BlockPos from) {
        BlockPos best = null;
        for (LivingEntity e : ourUnits())
            if (best == null || e.blockPosition().distSqr(from) < best.distSqr(from)) best = e.blockPosition();
        return best;
    }

    private static void bring(Trigger t, String owner, BlockPos march) {
        @SuppressWarnings("unchecked")          // every name in Trigger.UNITS is one of the mod's mobs
        var type = (EntityType<? extends Mob>) ForgeRegistries.ENTITY_TYPES.getValue(
                ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, t.unitName()));
        if (type == null || !world.hasChunkAt(t.point())) return;
        for (int i = 0; i < t.amount(); i++) {
            int x = t.point().getX() + i % 5 - 2, z = t.point().getZ() + i / 5;
            Entity e = UnitServerEvents.spawnMob(type, world, new BlockPos(x, TerrainEdit.ground(world, x, z), z), owner);
            if (e == null) continue;
            brought.add(e);
            if (march != null && e instanceof AttackerUnit attacker) attacker.setAttackMoveTarget(march);
        }
    }

    private static void announce(Trigger t, String key) {
        Component line = t.text().isEmpty() ? Component.translatable(key) : Component.literal(t.text());
        boolean end = t.action() == Trigger.Action.VICTORY || t.action() == Trigger.Action.DEFEAT;
        for (ServerPlayer p : world.getServer().getPlayerList().getPlayers()) {
            p.sendSystemMessage(line);
            if (end) {
                p.connection.send(new ClientboundSetSubtitleTextPacket(line));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(t.action() == Trigger.Action.VICTORY
                        ? "sandbox.reignofnether.trigger.victory" : "sandbox.reignofnether.trigger.defeat")));
            }
        }
    }

    // ---- client copy and commands ----

    public static void sync(ServerPlayer player) {
        PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player),
                new TriggerSyncPacket(running(), finished, CampaignFreeze.frozen(), new ArrayList<>(triggers(player.serverLevel())), new ArrayList<>(fired.keySet())));
    }

    /** /roce-trigger text <number> <message>: the author's own words for a trigger */
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent evt) {
        evt.getDispatcher().register(Commands.literal("roce-trigger").requires(s -> s.hasPermission(2))
                .then(Commands.literal("text").then(Commands.argument("number", IntegerArgumentType.integer(1, MAX_TRIGGERS))
                        .then(Commands.argument("message", StringArgumentType.greedyString()).executes(c -> {
                            ServerLevel level = c.getSource().getServer().overworld();
                            int n = IntegerArgumentType.getInteger(c, "number");
                            if (!setText(level, n - 1, StringArgumentType.getString(c, "message"))) {
                                c.getSource().sendFailure(Component.translatable("sandbox.reignofnether.trigger.no_such", n));
                                return 0;
                            }
                            c.getSource().sendSuccess(() -> Component.translatable("sandbox.reignofnether.trigger.text_set", n), false);
                            if (c.getSource().getEntity() instanceof ServerPlayer p) sync(p);
                            return 1;
                        })))));
    }
}
