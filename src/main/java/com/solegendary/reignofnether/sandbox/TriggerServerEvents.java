package com.solegendary.reignofnether.sandbox;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.alliance.AlliancesServerEvents;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.player.PlayerServerEvents;
import com.solegendary.reignofnether.registrars.GameRuleRegistrar;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.scenario.ScenarioUtils;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.orthoview.CameraClientboundPacket;
import com.solegendary.reignofnether.research.ResearchServerEvents;
import com.solegendary.reignofnether.sounds.SoundAction;
import com.solegendary.reignofnether.sounds.SoundClientboundPacket;
import com.solegendary.reignofnether.unit.UnitAction;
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
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/**
 * ROCE: keeps the campaign triggers of a world and runs them, either as a test from the sandbox (put back as it was on
 * stop) or in a scenario match (kept with the world until the match is reset). The player who starts is "our side",
 * everyone not allied with them is the enemy (see PlayerSlots).
 */
@Mod.EventBusSubscriber(modid = ReignOfNether.MOD_ID)
public class TriggerServerEvents {
    public static final int MAX_TRIGGERS = 30, MAX_UNITS = 30, MAX_TEXT = 120;

    private static class Store extends SavedData {
        final List<Trigger> triggers = new ArrayList<>();
        CompoundTag match = null;                              // where a scenario match has got to

        static Store load(CompoundTag tag) {
            Store store = new Store();
            for (Tag t : tag.getList("triggers", Tag.TAG_COMPOUND)) store.triggers.add(Trigger.load((CompoundTag) t));
            if (tag.contains("match")) store.match = tag.getCompound("match");
            return store;
        }

        @Override public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            triggers.forEach(t -> list.add(t.save()));
            tag.put("triggers", list);
            if (match != null) tag.put("match", match);
            return tag;
        }
    }

    private static Store store(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Store::load, Store::new, "roce-triggers");
    }

    public static List<Trigger> triggers(ServerLevel level) { return store(level).triggers; }

    // ---- the running test ----
    private static final int MAX_QUEUE = 20, MAX_BROUGHT = 200;
    private static String side = null;                        // null: not running
    private static ServerLevel world = null;
    private static int ticks = 0;
    private static final Map<Integer, Integer> fired = new HashMap<>();    // index -> tick of its last run; gone when re-armed
    private static final Map<Integer, Integer> firstFired = new HashMap<>();  // for "after": it has happened
    private static final Map<Integer, Integer> armed = new HashMap<>();    // index -> tick it was switched on at
    private static final Map<Integer, Boolean> switched = new HashMap<>(); // switched on or off by a trigger
    private static final Set<String> seen = new HashSet<>();               // conditions that need to have been true of something once
    private static final List<Alliance> alliances = new ArrayList<>();     // to undo
    private static int countdownEnd = 0;
    private static String countdownLabel = "";
    private static boolean finished = false;                 // won or lost: waiting to be stopped
    private static boolean wasFrozen = false;                // go back to standing still on stop
    private static CampaignSnapshot before = null;           // the pieces as they were when the test began
    private static final List<Entity> brought = new ArrayList<>();
    private static final Set<UUID> broughtBefore = new HashSet<>();        // brought before the world was last closed
    private static boolean match = false;                    // a scenario match, not a test
    private static boolean resumeChecked = false;

    private static final String[] names = new String[PlayerSlots.COUNT];    // roles do not change during a test
    private static final List<String> accounts = new ArrayList<>();         // resource records made for the test

    private static final Set<String> locked = new HashSet<>();             // "slot id" of what may not be produced

    private record Alliance(String first, String second, boolean were) {}

    private static TriggerEffect.Type lastEnd = null;        // how the last test ended

    public static TriggerEffect.Type lastEnd() { return lastEnd; }
    public static boolean running() { return side != null; }
    public static boolean inMatch() { return match; }
    public static boolean finished() { return finished; }
    public static boolean hasFired(int index) { return firstFired.containsKey(index); }
    public static List<Entity> brought() { return brought; }
    /** what the player is shown: every objective trigger that is switched on, ticked once it has fired */
    public static List<TriggerHudPacket.Objective> objectives() {
        List<TriggerHudPacket.Objective> out = new ArrayList<>();
        if (side == null) return out;
        List<Trigger> list = triggers(world);
        for (int i = 0; i < list.size(); i++) {
            Trigger t = list.get(i);
            if (!t.goal().shown() || !switched.getOrDefault(i, t.enabled())) continue;
            out.add(new TriggerHudPacket.Objective(t.goal().header(), !t.goal().header() && fired.containsKey(i),
                    t.goal().onScreen(), t.goal().onHud(), t.goal().onPanel()));
        }
        return out;
    }
    public static int countdownSeconds() { return Math.max(0, (countdownEnd - ticks + 19) / 20); }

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

    /** gives every "after" and every switch-on or -off the new number of the trigger it means (-1: gone) */
    private static void renumber(List<Trigger> list, java.util.function.IntUnaryOperator to) {
        list.replaceAll(t -> t.withAfter(t.after() < 0 ? t.after() : to.applyAsInt(t.after()))
                .withEffects(e -> e.type().aboutTrigger() && e.amount() >= 0 ? e.withAmount(to.applyAsInt(e.amount())) : e));
    }

    /** triggers that waited for the removed one wait for whatever it waited for */
    public static void remove(ServerLevel level, int index) {
        Store s = store(level);
        if (running() || index < 0 || index >= s.triggers.size()) return;
        int earlier = s.triggers.remove(index).after();
        int heir = earlier > index ? earlier - 1 : earlier;
        List<Trigger> list = s.triggers;
        list.replaceAll(t -> t.after() == index ? t.withAfter(-2) : t);             // marked, to be given the heir
        renumber(list, i -> i == index ? -1 : i > index ? i - 1 : i);
        list.replaceAll(t -> t.after() == -2 ? t.withAfter(heir) : t);
        changed(level);
    }

    /** swaps a trigger with its neighbour, keeping who waits for whom */
    public static void move(ServerLevel level, int index, int by) {
        Store s = store(level);
        int other = index + by;
        if (running() || Math.abs(by) != 1 || index < 0 || index >= s.triggers.size() || other < 0 || other >= s.triggers.size()) return;
        Collections.swap(s.triggers, index, other);
        renumber(s.triggers, i -> i == index ? other : i == other ? index : i);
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
        return t.clean(after);
    }

    public static void clear(ServerLevel level) {
        if (running()) return;
        store(level).triggers.clear();
        changed(level);
    }

    public static boolean setText(ServerLevel level, int index, String text) {
        Store s = store(level);
        if (index < 0 || index >= s.triggers.size()) return false;
        s.triggers.set(index, s.triggers.get(index).withText(Trigger.clip(text)));
        changed(level);
        return true;
    }

    /** written at once, as RoN does with scenario roles: an author's work must not depend on a clean shutdown */
    private static void changed(ServerLevel level) {
        store(level).setDirty();
        level.getServer().overworld().getDataStorage().save();
    }

    /** something switched on, or that a trigger can switch on, still lacks a place or a choice */
    public static boolean ready(List<Trigger> list) {
        if (list.stream().noneMatch(Trigger::enabled)) return false;
        Set<Integer> wanted = new HashSet<>();
        for (Trigger t : list)
            for (TriggerEffect e : t.effects())
                if (e.type() == TriggerEffect.Type.ENABLE) wanted.add(e.amount());
        for (int i = 0; i < list.size(); i++)
            if ((list.get(i).enabled() || wanted.contains(i)) && list.get(i).incomplete()) return false;
        return true;
    }

    public static void start(ServerLevel level, String player) {
        stop();
        if (!ready(triggers(level))) return;                    // the menu says which one lacks something
        lastEnd = null;
        side = player;
        world = level;
        before = CampaignSnapshot.take(level, player);
        for (int i = 0; i < PlayerSlots.COUNT; i++) names[i] = PlayerSlots.owner(false, i, player);
        allyTeams();
        wasFrozen = CampaignFreeze.frozen();
        if (wasFrozen) CampaignFreeze.set(level.getServer(), false, null);
        sendHud();
    }

    /**
     * a player has taken a role in a scenario map: the first one starts the triggers, later ones only take their slot.
     * Nothing is put back afterwards, only the units the triggers brought are taken away.
     */
    public static void joinMatch(ServerLevel level, String player) {
        if (match) {
            matchNames();
            sendHud();
            return;
        }
        stop();
        List<Trigger> list = triggers(level);
        if (list.isEmpty()) return;
        if (!ready(list)) {
            ReignOfNether.LOGGER.warn("[roce] the triggers of this scenario are unfinished and will not run");
            return;
        }
        lastEnd = null;
        side = player;
        world = level;
        match = true;
        matchNames();
        if (CampaignFreeze.frozen()) CampaignFreeze.set(level.getServer(), false, null);
        writeMatch();
        sendHud();
    }

    /** a slot belongs to whoever took its role, else it goes by the role's name */
    private static void matchNames() {
        for (int i = 0; i < PlayerSlots.COUNT; i++) names[i] = PlayerSlots.roleName(false, i);
        for (var p : PlayerServerEvents.rtsPlayers)
            if (p.scenarioRoleIndex >= 0 && p.scenarioRoleIndex < PlayerSlots.COUNT) names[p.scenarioRoleIndex] = p.name;
    }

    private static void writeMatch() {
        if (!match || side == null) return;
        CompoundTag tag = new CompoundTag();
        tag.putString("side", side);
        tag.putInt("ticks", ticks);
        tag.put("fired", numbers(fired));
        tag.put("first", numbers(firstFired));
        tag.put("armed", numbers(armed));
        CompoundTag flags = new CompoundTag();
        switched.forEach((k, v) -> flags.putBoolean(String.valueOf(k), v));
        tag.put("switched", flags);
        CompoundTag kept = new CompoundTag();
        seen.forEach(k -> kept.putBoolean(k, true));
        tag.put("seen", kept);
        CompoundTag off = new CompoundTag();
        locked.forEach(k -> off.putBoolean(k, true));
        tag.put("locked", off);
        tag.putInt("countdownEnd", countdownEnd);
        tag.putString("countdownLabel", countdownLabel);
        tag.putBoolean("finished", finished);
        Set<UUID> ids = new HashSet<>(broughtBefore);
        brought.removeIf(e -> !e.isAlive());                    // the dead need not be remembered
        brought.forEach(e -> ids.add(e.getUUID()));
        ListTag units = new ListTag();
        ids.forEach(id -> units.add(net.minecraft.nbt.NbtUtils.createUUID(id)));
        tag.put("brought", units);
        tag.put("squads", TriggerSquads.save());
        Store s = store(world);
        s.match = tag;
        s.setDirty();
    }

    private static CompoundTag numbers(Map<Integer, Integer> map) {
        CompoundTag tag = new CompoundTag();
        map.forEach((k, v) -> tag.putInt(String.valueOf(k), v));
        return tag;
    }

    private static void numbers(CompoundTag tag, Map<Integer, Integer> map) {
        for (String key : tag.getAllKeys()) map.put(Integer.parseInt(key), tag.getInt(key));
    }

    /** takes up a scenario match again after the world was closed; public for tests */
    public static void resume(ServerLevel level) {
        Store s = store(level);
        if (running() || s.match == null) return;
        if (PlayerServerEvents.rtsPlayers.isEmpty() || !level.getGameRules().getRule(GameRuleRegistrar.SCENARIO_MODE).get()) return;
        CompoundTag tag = s.match;
        side = tag.getString("side");
        world = level;
        match = true;
        ticks = tag.getInt("ticks");
        numbers(tag.getCompound("fired"), fired);
        numbers(tag.getCompound("first"), firstFired);
        numbers(tag.getCompound("armed"), armed);
        for (String key : tag.getCompound("switched").getAllKeys())
            switched.put(Integer.parseInt(key), tag.getCompound("switched").getBoolean(key));
        seen.addAll(tag.getCompound("seen").getAllKeys());
        locked.addAll(tag.getCompound("locked").getAllKeys());
        countdownEnd = tag.getInt("countdownEnd");
        countdownLabel = tag.getString("countdownLabel");
        finished = tag.getBoolean("finished");
        for (Tag id : tag.getList("brought", Tag.TAG_INT_ARRAY)) broughtBefore.add(net.minecraft.nbt.NbtUtils.loadUUID(id));
        TriggerSquads.load(tag.getList("squads", Tag.TAG_COMPOUND));
        matchNames();
        sendHud();
    }

    /** ends the test: every unit and the player's resources go back to how they were, and time stops again */
    public static void stop() {
        for (int i = alliances.size() - 1; i >= 0; i--) {
            Alliance a = alliances.get(i);
            if (a.were) AlliancesServerEvents.addAlliance(a.first, a.second);
            else AlliancesServerEvents.removeAlliance(a.first, a.second);
        }
        boolean was = running();
        if (match && world != null) {                          // the map stays as played, without what was sent in
            Set<Entity> sent = new HashSet<>(brought);
            for (UUID id : broughtBefore) {
                Entity e = world.getEntity(id);
                if (e != null) sent.add(e);
            }
            sent.forEach(Entity::discard);
            sent.forEach(e -> UnitServerEvents.getAllUnits().remove(e));
            Store s = store(world);
            s.match = null;
            s.setDirty();
        }
        if (before != null) {
            before.restore(world);
            ResourcesServerEvents.resourcesList.removeIf(r -> accounts.contains(r.ownerName));
            if (wasFrozen) CampaignFreeze.set(world.getServer(), true, side);
        }
        forget();
        if (was) sendHud();
    }

    private static void forget() {
        brought.clear();
        broughtBefore.clear();
        match = false;
        fired.clear();
        firstFired.clear();
        armed.clear();
        switched.clear();
        seen.clear();
        locked.clear();
        alliances.clear();
        accounts.clear();
        countdownEnd = 0;
        countdownLabel = "";
        TriggerSquads.clear();
        finished = false;
        wasFrozen = false;
        before = null;
        CampaignSnapshot.forgetRecording();
        ticks = 0;
        side = null;
        world = null;
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent evt) {
        if (running()) sendHud();
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent evt) {
        suspend();
        resumeChecked = false;
    }

    /** the world is closing: a match is written down before it is saved, to be resumed; public for tests */
    public static void suspend() {
        writeMatch();
        forget();
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END) return;
        if (!resumeChecked) {                                  // the match's players are loaded by now
            resumeChecked = true;
            resume(evt.getServer().overworld());
        }
        if (side == null || finished || CampaignFreeze.frozen()) return;
        if (match && !PlayerServerEvents.isRTSPlayer(side)) {      // beaten, or gone: nothing more happens
            finished = true;
            writeMatch();
            return;
        }
        ticks++;
        if (countdownEnd > 0 && (countdownEnd - ticks) % 20 == 0) {
            sendHud();
            if (ticks >= countdownEnd) countdownEnd = 0;
        }
        if (ticks % 20 == 5) TriggerSquads.tick(world);
        if (ticks % 10 == 0) {
            evaluate(world.getServer());
            writeMatch();
        }
    }

    /** one look at every trigger; public so that its cost can be measured */
    public static void evaluate(net.minecraft.server.MinecraftServer server) {
        if (side == null) return;
        List<Trigger> list = triggers(world);
        boolean news = false;
        Field field = new Field();
        for (int i = 0; i < list.size() && side != null && !finished; i++) {
            Trigger t = list.get(i);
            if (!switched.getOrDefault(i, t.enabled()) || t.heading()) continue;
            if (fired.containsKey(i)) {                 // done once already: again, if it repeats
                if (t.repeat() > 0 && ticks - fired.get(i) >= t.repeat() * 20) {
                    fired.put(i, ticks);
                    run(i, t, false);
                    field = new Field();
                }
                continue;
            }
            if (t.after() >= 0 && !firstFired.containsKey(t.after())) continue;
            if (holds(i, t, field)) {
                fired.put(i, ticks);
                firstFired.putIfAbsent(i, ticks);
                if (t.goal().shown()) {
                    tell("completed", t);
                    sendHud();
                }
                run(i, t, true);
                field = new Field();                    // the effects may have changed what there is
                news = true;
            }
        }
        if (news && world != null) server.getPlayerList().getPlayers().forEach(TriggerServerEvents::sync);
    }

    // ---- conditions ----

    /** the units on the field, gathered once for all the conditions of one look */
    private static class Field {
        final List<LivingEntity> units = new ArrayList<>();

        Field() {
            for (LivingEntity e : UnitServerEvents.getAllUnits())
                if (e.isAlive() && e instanceof Unit) units.add(e);
        }
    }

    private static boolean holds(int index, Trigger t, Field field) {
        if (t.conditions().isEmpty()) return true;
        boolean all = true, any = false;
        for (int c = 0; c < t.conditions().size(); c++) {       // every one is asked, so that each keeps its memory
            boolean yes = holds(index + ":" + c, index, t, t.conditions().get(c), field);
            all &= yes;
            any |= yes;
        }
        return t.any() ? any : all;
    }

    private static boolean holds(String key, int index, Trigger t, TriggerCondition c, Field field) {
        return switch (c.type()) {
            // a timer counts from the start of the test, from the trigger it waits for, or from being switched on
            case TIMER -> ticks - Math.max(armed.getOrDefault(index, 0), t.after() >= 0 ? firstFired.getOrDefault(t.after(), 0) : 0)
                    >= c.value() * 20;
            case UNITS_IN_AREA -> field.units.stream().filter(u -> owns(c.player(), owner(u))
                    && near(u.blockPosition(), c.pos(), c.value())).count() >= c.count();
            case AREA_CLEARED -> {
                boolean enemy = enemyIn(field, c.pos(), c.value());
                if (enemy) seen.add(key);
                yield !enemy && seen.contains(key);
            }
            case ALL_LOST -> {
                boolean none = field.units.stream().noneMatch(u -> owns(c.player(), owner(u)));
                if (!none) seen.add(key);
                yield none && seen.contains(key);
            }
            case OWN_AT_LEAST -> count(c, field) >= c.count();
            case OWN_FEWER -> count(c, field) < c.count();
            case DESTROYED -> {
                boolean there = c.detail().isEmpty() ? building(c.pos()) != null : unit(field, c.detail()) != null;
                if (there) seen.add(key);
                yield !there && seen.contains(key);
            }
            case HEALTH_BELOW -> {
                if (c.detail().isEmpty()) {
                    BuildingPlacement b = building(c.pos());
                    if (b != null && b.isBuilt) seen.add(key);
                    yield seen.contains(key) && (b == null || b.getHealth() * 100 < b.getMaxHealth() * c.value());
                }
                LivingEntity u = unit(field, c.detail());
                if (u != null) seen.add(key);
                yield seen.contains(key) && (u == null || u.getHealth() * 100 < u.getMaxHealth() * c.value());
            }
            case CAPTURED -> {
                BuildingPlacement b = c.detail().isEmpty() ? building(c.pos()) : null;
                LivingEntity u = c.detail().isEmpty() ? null : unit(field, c.detail());
                yield b != null && owns(c.player(), b.ownerName) || u != null && owns(c.player(), owner(u));
            }
            case RESOURCE -> ResourcesServerEvents.resourcesList.stream().anyMatch(r -> owns(c.player(), r.ownerName)
                    && (c.detail().equals("food") ? r.food : c.detail().equals("wood") ? r.wood : r.ore) >= c.count());
            case RESEARCHED -> {
                ResourceLocation item = ResourceLocation.tryParse(c.detail());
                yield item != null && ResearchServerEvents.playerHasResearch(name(c.player()), item);
            }
        };
    }

    /** how many of what a player holds: every unit, every finished building, or one kind of either */
    private static long count(TriggerCondition c, Field field) {
        if (c.detail().equals("buildings") || c.detail().startsWith("b:"))
            return BuildingServerEvents.getBuildings().stream().filter(b -> b.isBuilt && owns(c.player(), b.ownerName)
                    && (c.detail().equals("buildings") || b.getBuilding().name.equals(c.detail().substring(2)))).count();
        return field.units.stream().filter(u -> u.isAlive() && owns(c.player(), owner(u))
                && (c.detail().equals("units") || c.detail().equals("u:" + u.getType().getDescriptionId()))).count();
    }

    private static BuildingPlacement building(BlockPos origin) {
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (b.originPos.equals(origin)) return b;
        return null;
    }

    private static LivingEntity unit(Field field, String id) {
        for (LivingEntity u : field.units)
            if (u.isAlive() && u.getStringUUID().equals(id)) return u;
        return null;
    }

    private static String owner(LivingEntity unit) { return ((Unit) unit).getOwnerName(); }

    /** the name a player's things are held under in this test */
    private static String name(int slot) { return names[slot]; }

    /** one look at the units kept to their orders (for tests) */
    public static void tickSquads() { TriggerSquads.tick(world); }

    static boolean owns(int slot, String owner) {
        return owner.equals(name(slot)) || slot == 1 && owner.equals("Enemy");
    }

    private static boolean hostile(String owner) {
        return !owner.isEmpty() && !AlliancesServerEvents.isAlliedOrOwned(side, owner);
    }

    private static boolean enemyIn(Field field, BlockPos area, int radius) {
        for (LivingEntity u : field.units)
            if (u.isAlive() && hostile(owner(u)) && near(u.blockPosition(), area, radius)) return true;
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (hostile(b.ownerName) && near(b.centrePos, area, radius)) return true;
        return false;
    }

    private static boolean near(BlockPos a, BlockPos b, int radius) {
        long dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz <= (long) radius * radius;
    }

    // ---- effects ----

    private static void run(int index, Trigger t, boolean first) {
        for (TriggerEffect e : t.effects()) {
            if (side == null || finished) return;
            run(e, first);
        }
    }

    private static void run(TriggerEffect e, boolean first) {
        switch (e.type()) {
            case MESSAGE -> say(e.text().isEmpty() ? Component.translatable(KEY + "say.message") : Component.literal(e.text()));
            case SPAWN -> {
                lines(e, first);
                spawn(e);
            }
            case TRAIN -> {
                lines(e, first);
                train(e);
            }
            case ORDER -> {
                lines(e, first);
                order(e);
            }
            case GIVE -> {
                lines(e, first);
                give(e);
            }
            case DAMAGE, HEAL -> {
                lines(e, first);
                harm(e);
            }
            case REMOVE -> {
                lines(e, first);
                for (LivingEntity u : inArea(e)) u.discard();
            }
            case TELEPORT -> {
                lines(e, first);
                int i = 0;
                for (LivingEntity u : inArea(e)) {
                    u.stopRiding();
                    int x = e.to().getX() + i % 5 - 2, z = e.to().getZ() + i / 5 % 8;
                    i++;
                    u.teleportTo(x + 0.5, TerrainEdit.ground(world, x, z) + 1, z + 0.5);
                    Unit.fullResetBehaviours((Unit) u);
                    TriggerSquads.leave(List.of(u));
                }
            }
            case RESOURCES -> {
                lines(e, first);
                boolean all = e.detail().equals("all");
                if (ResourcesServerEvents.resourcesList.stream().noneMatch(r -> r.ownerName.equals(name(e.player())))) {
                    ResourcesServerEvents.resourcesList.add(new Resources(name(e.player()), 0, 0, 0));
                    accounts.add(name(e.player()));
                }
                ResourcesServerEvents.addSubtractResources(new Resources(name(e.player()),
                        all || e.detail().equals("food") ? e.amount() : 0, all || e.detail().equals("wood") ? e.amount() : 0,
                        all || e.detail().equals("ore") ? e.amount() : 0));
            }
            case ALLIANCE -> {
                lines(e, first);
                String one = name(e.player()), two = name(Math.max(0, e.other()));
                if (one.equals(two)) return;
                boolean ally = e.detail().equals("ally");
                if (AlliancesServerEvents.isAllied(one, two) == ally) return;
                alliances.add(new Alliance(one, two, !ally));
                if (ally) AlliancesServerEvents.addAlliance(one, two);
                else AlliancesServerEvents.removeAlliance(one, two);
            }
            case CAMERA -> {
                lines(e, first);
                for (ServerPlayer p : world.getServer().getPlayerList().getPlayers())
                    CameraClientboundPacket.forceMoveCam(p, e.pos(), 30, 30, 30);
            }
            case SOUND -> SoundClientboundPacket.playSoundForAllPlayers(Trigger.named(SoundAction.class, e.detail(), SoundAction.BELL));
            case COUNTDOWN -> {
                countdownEnd = ticks + e.amount() * 20;
                countdownLabel = e.text();
                sendHud();
            }
            case ENABLE, DISABLE -> {
                lines(e, first);
                if (e.amount() < 0) return;
                boolean on = e.type() == TriggerEffect.Type.ENABLE;
                List<Trigger> list = triggers(world);
                if (e.amount() >= list.size()) return;
                Trigger other = list.get(e.amount());
                boolean was = switched.getOrDefault(e.amount(), other.enabled());
                switched.put(e.amount(), on);
                if (on) {                                   // armed afresh: it can fire again, its timer starts now
                    fired.remove(e.amount());
                    armed.put(e.amount(), ticks);
                    seen.removeIf(key -> key.startsWith(e.amount() + ":"));
                    if (!was && other.goal().shown() && !other.goal().header()) tell("new", other);
                }
                if (other.goal().shown()) sendHud();
            }
            case LOCK_TRAIN, UNLOCK_TRAIN, LOCK_TECH, UNLOCK_TECH -> {
                lines(e, first);
                var items = e.detail().equals(ProductionLocks.ALL)
                        ? ProductionLocks.catalogue(e.type().aboutUnits()).keySet() : Set.of(e.detail());
                for (String id : items) {
                    if (e.type().locks()) locked.add(e.player() + " " + id);
                    else locked.remove(e.player() + " " + id);
                }
                sendHud();
            }
            case VICTORY, DEFEAT -> {
                boolean won = e.type() == TriggerEffect.Type.VICTORY;
                Component line = e.text().isEmpty() ? Component.translatable(KEY + (won ? "say.victory" : "say.defeat")) : Component.literal(e.text());
                say(line);
                for (ServerPlayer p : world.getServer().getPlayerList().getPlayers()) {
                    p.connection.send(new ClientboundSetSubtitleTextPacket(line));
                    p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(KEY + (won ? "victory" : "defeat"))));
                }
                // the match is over: the field stays as it is, time stopped if it was before, until the author presses stop
                lastEnd = e.type();
                finished = true;
                countdownEnd = 0;
                sendHud();
                if (wasFrozen) CampaignFreeze.set(world.getServer(), true, side);
                if (match) {
                    writeMatch();
                    endMatch(won);
                }
            }
        }
    }

    /** the match itself is decided too: RoN's own defeat for the losers, which also names the winner */
    private static void endMatch(boolean won) {
        String ours = side;
        List<String> losers = new ArrayList<>();
        for (var p : PlayerServerEvents.rtsPlayers)
            if (won != AlliancesServerEvents.isAlliedOrOwned(ours, p.name)) losers.add(p.name);
        String reason = Component.translatable(KEY + "say." + (won ? "victory" : "defeat")).getString();
        losers.forEach(name -> PlayerServerEvents.defeat(name, reason));
    }

    private static final String KEY = "sandbox.reignofnether.trigger.";

    /** an objective has appeared or been met */
    private static void tell(String what, Trigger t) {
        say(Component.translatable(KEY + "say.objective_" + what, t.goal().onHud()));
        SoundClientboundPacket.playSoundForAllPlayers(what.equals("new") ? SoundAction.BELL : SoundAction.LEVEL_UP);
    }

    private static void say(Component line) {
        for (ServerPlayer p : world.getServer().getPlayerList().getPlayers()) p.sendSystemMessage(line);
    }

    /** the author's line that goes with an effect, said the first time only */
    private static void lines(TriggerEffect e, boolean first) {
        if (first && !e.text().isEmpty()) say(Component.literal(e.text()));
    }

    /** a player's living units in the effect's circle */
    private static List<LivingEntity> inArea(TriggerEffect e) {
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity u : new Field().units)
            if (owns(e.player(), owner(u)) && near(u.blockPosition(), e.pos(), e.radius())) out.add(u);
        return out;
    }

    private static List<BuildingPlacement> buildingsInArea(TriggerEffect e) {
        List<BuildingPlacement> out = new ArrayList<>();
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (owns(e.player(), b.ownerName) && near(b.centrePos, e.pos(), e.radius())) out.add(b);
        return out;
    }

    private static void spawn(TriggerEffect e) {
        @SuppressWarnings("unchecked")          // only the mod's units are taken
        var type = (EntityType<? extends Mob>) ForgeRegistries.ENTITY_TYPES.getValue(
                ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, e.detail().endsWith("_unit") ? e.detail() : "vindicator_unit"));
        if (type == null || !world.hasChunkAt(e.pos()) || brought.stream().filter(Entity::isAlive).count() >= MAX_BROUGHT) return;
        String owner = name(e.player());
        // told nothing else, an enemy wave goes for whoever is nearest
        boolean plain = e.mode().equals("attack") && e.to().equals(BlockPos.ZERO);
        BlockPos march = plain && hostile(owner) ? nearest(side, e.pos()) : null;
        List<Entity> made = new ArrayList<>();
        for (int i = 0; i < e.amount(); i++) {
            int x = e.pos().getX() + i % 5 - 2, z = e.pos().getZ() + i / 5;
            Entity unit = UnitServerEvents.spawnMob(type, world, new BlockPos(x, TerrainEdit.ground(world, x, z), z), owner);
            if (unit == null) continue;
            brought.add(unit);
            made.add(unit);
            if (match && unit instanceof Unit sent) sent.setScenarioRoleIndex(e.player());
            if (march != null && unit instanceof AttackerUnit attacker) attacker.setAttackMoveTarget(march);
        }
        if (!plain) TriggerSquads.join(e, made);
    }

    private static BlockPos nearest(String owner, BlockPos from) {
        BlockPos best = null;
        for (LivingEntity u : new Field().units)
            if (owner(u).equals(owner) && (best == null || u.blockPosition().distSqr(from) < best.distSqr(from))) best = u.blockPosition();
        return best;
    }

    /** queues a player's own buildings; destroy them and the order cannot be filled */
    private static void train(TriggerEffect e) {
        List<ProductionPlacement> places = new ArrayList<>();
        ProductionItem item = null;
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (b instanceof ProductionPlacement place && place.isBuilt && owns(e.player(), place.ownerName)
                    && place.getBuilding() instanceof ProductionBuilding kind)
                for (ProductionItem made : kind.productions.get())
                    if (made.getItemName().equals(e.detail())) {
                        item = made;
                        places.add(place);
                        break;
                    }
        if (places.isEmpty()) {
            say(Component.translatable(KEY + "say.no_building", name(e.player()), e.detail()));
            return;
        }
        java.util.function.Consumer<Entity> orders = e.mode().equals("attack") && e.to().equals(BlockPos.ZERO) ? null
                : unit -> { if (side != null) TriggerSquads.join(e, List.of(unit)); };
        for (int i = 0; i < e.amount(); i++) {
            ProductionPlacement place = places.get(i % places.size());
            if (place.productionQueue.size() < MAX_QUEUE) place.queueScripted(item, orders);
        }
    }

    private static void order(TriggerEffect e) {
        List<LivingEntity> units = inArea(e);
        UnitAction action = switch (e.mode()) {
            case "move" -> UnitAction.MOVE;
            case "hold" -> UnitAction.HOLD;
            case "stop" -> UnitAction.STOP;
            default -> null;                        // the rest are kept at it by their group
        };
        if (action == null) {
            TriggerSquads.join(e, units);
            return;
        }
        TriggerSquads.leave(units);
        Map<String, List<Integer>> byOwner = new HashMap<>();       // an order is only taken from the unit's own owner
        for (LivingEntity u : units) byOwner.computeIfAbsent(owner(u), k -> new ArrayList<>()).add(u.getId());
        BlockPos at = action == UnitAction.MOVE ? e.to() : BlockPos.ZERO;
        byOwner.forEach((owner, ids) -> UnitServerEvents.addActionItem(owner, action, -1,
                ids.stream().mapToInt(Integer::intValue).toArray(), at, BlockPos.ZERO));
    }

    private static void give(TriggerEffect e) {
        String to = e.other() < 0 ? "" : name(e.other());
        List<LivingEntity> units = inArea(e);
        for (BuildingPlacement b : buildingsInArea(e))
            SandboxServer.setBuildingOwner(b.originPos, to);
        if (!units.isEmpty()) {
            units.forEach(u -> Unit.fullResetBehaviours((Unit) u));
            TriggerSquads.leave(units);
            SandboxServer.setUnitOwner(units.stream().mapToInt(Entity::getId).toArray(), to);
        }
    }

    private static void harm(TriggerEffect e) {
        for (LivingEntity u : inArea(e))
            if (e.type() == TriggerEffect.Type.HEAL) u.heal(e.amount());
            else u.hurt(world.damageSources().magic(), e.amount());
        if (e.type() == TriggerEffect.Type.DAMAGE)
            for (BuildingPlacement b : buildingsInArea(e)) b.destroyRandomBlocks(e.amount());
    }

    /** the teams set for the scenario roles hold in a test too */
    private static void allyTeams() {
        for (int i = 0; i < PlayerSlots.COUNT; i++)
            for (int j = i + 1; j < PlayerSlots.COUNT; j++) {
                var a = ScenarioUtils.getScenarioRole(false, i);
                var b = ScenarioUtils.getScenarioRole(false, j);
                if (a == null || b == null || a.teamNumber != b.teamNumber) continue;
                String first = name(i), second = name(j);
                if (AlliancesServerEvents.isAllied(first, second)) continue;
                AlliancesServerEvents.addAlliance(first, second);
                alliances.add(new Alliance(first, second, false));
            }
    }

    // ---- client copy and commands ----

    /** may the scenario's running triggers keep this player from producing this? Scripted training is not asked. */
    public static boolean isLocked(String owner, ProductionItem item) {
        if (side == null || locked.isEmpty()) return false;
        String id = ProductionLocks.id(item);
        for (int slot = 0; slot < PlayerSlots.COUNT; slot++)
            if (locked.contains(slot + " " + id) && owns(slot, owner)) return true;
        return false;
    }

    private static List<String> lockedFor(String owner) {
        List<String> out = new ArrayList<>();
        if (side == null) return out;
        for (String key : locked) {
            int space = key.indexOf(' ');
            if (owns(Integer.parseInt(key.substring(0, space)), owner)) out.add(key.substring(space + 1));
        }
        return out;
    }

    private static void sendHud() {
        var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        List<TriggerHudPacket.Objective> shown = objectives();
        int seconds = countdownEnd > 0 ? countdownSeconds() : 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers())
            PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player),
                    new TriggerHudPacket(shown, seconds, countdownLabel, lockedFor(player.getGameProfile().getName())));
    }

    public static void sync(ServerPlayer player) {
        PacketHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player),
                new TriggerSyncPacket(running(), finished, CampaignFreeze.frozen(), new ArrayList<>(triggers(player.serverLevel())), new ArrayList<>(firstFired.keySet())));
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
