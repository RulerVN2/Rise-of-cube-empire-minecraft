package com.solegendary.reignofnether.roce;

import com.solegendary.reignofnether.building.production.IUnitProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.registrars.AttributeRegistrar;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.research.ResearchServerEvents;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceName;
import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.illagers.*;
import com.solegendary.reignofnether.unit.units.villagers.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.UUID;

/**
 * ROCE: effects of the old mod's technologies (legacy tech/Techs.java, lang tech.aoe2.*), researched with RoN's research
 * system ({@link com.solegendary.reignofnether.research.researchItems.RoceResearch}). Stat bonuses are attribute modifiers
 * kept in sync once a second; the rest hook into RoN where it already decides the value (gather speed, carry size,
 * population, production cost and time, building damage of shells) or into damage / death events.
 * Armour: 1 armour point of the old mod = 2 vanilla armour (legacy Balance.armorPoints).
 */
@Mod.EventBusSubscriber(modid = "reignofnether")
public final class RoceTech {
    private RoceTech() {}

    public static boolean has(String owner, @Nullable ProductionItem research, boolean client) {
        if (research == null || owner == null || owner.isEmpty()) return false;
        return client ? ResearchClient.hasResearch(research) : ResearchServerEvents.playerHasResearch(owner, research);
    }

    private static boolean has(Unit u, ProductionItem research) {
        return has(u.getOwnerName(), research, ((Entity) u).level().isClientSide());
    }

    // ------------------------------------------------------------------ unit groups (old mod Balance tags)

    static boolean isSlave(Object e) { return e instanceof SlaveUnit; }
    static boolean isVillagerWorker(Object e) { return e instanceof VillagerUnit && !(e instanceof SlaveUnit); }
    static boolean isPlainMilitia(Object e) { return e instanceof MilitiaUnit && !(e instanceof RoceVillagerSoldier); }

    public static boolean isCavalry(Object e) {
        return e instanceof KnightUnit || e instanceof CamelRiderUnit || e instanceof MountedCrossbowmanUnit || e instanceof RavagerUnit
                || e instanceof WarBearUnit || e instanceof com.solegendary.reignofnether.unit.units.neutral.VillagerLlamaUnit || e instanceof com.solegendary.reignofnether.unit.units.villagers.SteamChariotUnit;
    }

    static boolean isSiege(Object e) {
        return e instanceof com.solegendary.reignofnether.unit.units.piglins.PiglinMortarUnit || e instanceof BombardCannonUnit || e instanceof MountedCatapultUnit || e instanceof AirshipUnit
                || (e instanceof com.solegendary.reignofnether.unit.units.piglins.GyrodyneUnit
                    && !(e instanceof com.solegendary.reignofnether.unit.units.monsters.PhantomUnit));
    }

    /** wooden or iron engines and flying machines of every faction: nothing on them can be poisoned or hooked */
    public static boolean isMachine(Object e) {
        return isSiege(e) || e instanceof com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit || e instanceof com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit
                || e instanceof com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit
                || e instanceof com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit || e instanceof com.solegendary.reignofnether.unit.units.monsters.AcidThrowerUnit
                || e instanceof com.solegendary.reignofnether.unit.units.piglins.GildedTuskerUnit || e instanceof com.solegendary.reignofnether.unit.units.piglins.LavaTankUnit;
    }

    /** foot soldiers (infantry): not a worker, not cavalry, not siege */
    static boolean isInfantry(Object e) {
        return e instanceof Unit && !(e instanceof VillagerUnit) && !isCavalry(e) && !isSiege(e)
                && (e instanceof MilitiaUnit || e instanceof VindicatorUnit || e instanceof PillagerUnit || e instanceof RaiderUnit
                || e instanceof EvokerUnit || e instanceof WindcallerUnit);
    }

    static boolean hordeMelee(Object e) {
        return e instanceof com.solegendary.reignofnether.unit.units.monsters.ZombieUnit || e instanceof com.solegendary.reignofnether.unit.units.monsters.HuskUnit
                || e instanceof com.solegendary.reignofnether.unit.units.monsters.DrownedUnit || e instanceof com.solegendary.reignofnether.unit.units.monsters.SpiderUnit
                || e instanceof com.solegendary.reignofnether.unit.units.monsters.SkeletonVanguardUnit;
    }
    static boolean hordeRanged(Object e) {
        return e instanceof com.solegendary.reignofnether.unit.units.monsters.SkeletonUnit || e instanceof com.solegendary.reignofnether.unit.units.monsters.StrayUnit
                || e instanceof com.solegendary.reignofnether.unit.units.monsters.BoggedUnit
                || e instanceof com.solegendary.reignofnether.unit.units.monsters.PhantomUnit;
    }
    static boolean hordeInfantry(Object e) {
        return e instanceof com.solegendary.reignofnether.unit.units.monsters.ZombieUnit || e instanceof com.solegendary.reignofnether.unit.units.monsters.HuskUnit
                || e instanceof com.solegendary.reignofnether.unit.units.monsters.DrownedUnit || e instanceof com.solegendary.reignofnether.unit.units.monsters.SkeletonVanguardUnit || hordeRanged(e);
    }

    static boolean isMelee(Object e) {
        return e instanceof SwordmanUnit || isPlainMilitia(e) || e instanceof KnightUnit || e instanceof VindicatorUnit
                || e instanceof RaiderUnit || e instanceof RavagerUnit || e instanceof WarBearUnit
                || e instanceof com.solegendary.reignofnether.unit.units.neutral.VillagerLlamaUnit;
    }

    // ------------------------------------------------------------------ stat bonuses (attribute modifiers)

    private record Bonus(String name, Attribute attr, double amount, AttributeModifier.Operation op) {
        UUID uuid() { return UUID.nameUUIDFromBytes(("roce_tech_" + name).getBytes(StandardCharsets.UTF_8)); }
    }

    private static final AttributeModifier.Operation ADD = AttributeModifier.Operation.ADDITION;
    private static final AttributeModifier.Operation MUL = AttributeModifier.Operation.MULTIPLY_TOTAL;

    /** which bonuses this unit should have right now, given its owner's researches */
    private static ArrayList<Bonus> wanted(LivingEntity e, Unit u) {
        ArrayList<Bonus> b = new ArrayList<>();
        Attribute dmg = AttributeRegistrar.ATTACK_DAMAGE.get(), aps = AttributeRegistrar.ATTACKS_PER_SECOND.get(), range = AttributeRegistrar.ATTACK_RANGE.get();
        // Villager
        if (isMelee(e) && has(u, ProductionItems.RESEARCH_ROCE_BLADES)) b.add(new Bonus("blades", dmg, 1, ADD));
        if (isInfantry(e) && has(u, ProductionItems.RESEARCH_ROCE_PLATING)) b.add(new Bonus("plating", Attributes.ARMOR, 2, ADD));
        if ((e instanceof AshigaruUnit || e instanceof RocketSoldierUnit || e instanceof BoomhandGunnerUnit) && has(u, ProductionItems.RESEARCH_ROCE_GUNPOWDER))
            b.add(new Bonus("gunpowder", dmg, 0.5, ADD));
        if (e instanceof AshigaruUnit && has(u, ProductionItems.RESEARCH_ROCE_IMBUED_GUNPOWDER)) b.add(new Bonus("imbued_gunpowder", dmg, 1.5, ADD));
        if (e instanceof AshigaruUnit && has(u, ProductionItems.RESEARCH_ROCE_PRESSURE_GAUGE)) b.add(new Bonus("pressure_gauge", range, 4, ADD));
        if (e instanceof BombardCannonUnit && has(u, ProductionItems.RESEARCH_ROCE_REINFORCED_FRAME)) b.add(new Bonus("reinforced_frame", Attributes.MAX_HEALTH, 0.25, MUL));
        if (isVillagerWorker(e) && has(u, ProductionItems.RESEARCH_ROCE_CIVIL_GUARD)) {
            b.add(new Bonus("civil_guard_hp", Attributes.MAX_HEALTH, 12, ADD));
            b.add(new Bonus("civil_guard_armor", Attributes.ARMOR, 2, ADD));
        }
        if (isPlainMilitia(e) && has(u, ProductionItems.RESEARCH_ROCE_DRILL_TRAINING)) {
            b.add(new Bonus("drill_training_hp", Attributes.MAX_HEALTH, 12, ADD));
            b.add(new Bonus("drill_training_armor", Attributes.ARMOR, 2, ADD));
        }
        if (e instanceof WizardUnit && has(u, ProductionItems.RESEARCH_ROCE_ARCANE_FOCUS)) b.add(new Bonus("arcane_focus", aps, 0.25, MUL));
        if (e instanceof WizardUnit && has(u, ProductionItems.RESEARCH_ROCE_ARCANE_SURGE)) b.add(new Bonus("arcane_surge", dmg, 0.25, MUL));
        // The Horde (Bone Pit)
        if (hordeMelee(e) && has(u, ProductionItems.RESEARCH_ROCE_SERRATED_BONES)) b.add(new Bonus("serrated_bones", dmg, 1, ADD));
        if (hordeInfantry(e) && has(u, ProductionItems.RESEARCH_ROCE_BONE_PLATING)) b.add(new Bonus("bone_plating", Attributes.ARMOR, 2, ADD));
        if (hordeRanged(e) && has(u, ProductionItems.RESEARCH_ROCE_BONE_ARROWHEADS)) {
            b.add(new Bonus("bone_arrowheads_dmg", dmg, 0.5, ADD));
            b.add(new Bonus("bone_arrowheads_range", range, 2, ADD));
        }
        // Nether (Bastion)
        if ((e instanceof com.solegendary.reignofnether.unit.units.piglins.BruteUnit || e instanceof com.solegendary.reignofnether.unit.units.piglins.MarauderUnit || e instanceof com.solegendary.reignofnether.unit.units.piglins.HoglinUnit
                || e instanceof com.solegendary.reignofnether.unit.units.piglins.PiglinTarkanUnit || e instanceof com.solegendary.reignofnether.unit.units.piglins.WitherSkeletonUnit) && has(u, ProductionItems.RESEARCH_ROCE_NETHERITE_FORGING)) {
            b.add(new Bonus("netherite_forging_dmg", dmg, 1, ADD));
            b.add(new Bonus("netherite_forging_armor", Attributes.ARMOR, 2, ADD));
        }
        if (e instanceof com.solegendary.reignofnether.unit.units.piglins.BlazeUnit && has(u, ProductionItems.RESEARCH_ROCE_MAGIC_FIRE)) b.add(new Bonus("magic_fire", dmg, 2, ADD));   // its fireballs burn already
        // Illager
        if (isMelee(e) && has(u, ProductionItems.RESEARCH_ROCE_HONED_AXES)) b.add(new Bonus("honed_axes", dmg, 1, ADD));
        if (isInfantry(e) && has(u, ProductionItems.RESEARCH_ROCE_HIDE_ARMOR)) b.add(new Bonus("hide_armor", Attributes.ARMOR, 2, ADD));
        if (isCavalry(e) && has(u, ProductionItems.RESEARCH_ROCE_BEAST_PLATING)) b.add(new Bonus("beast_plating", Attributes.ARMOR, 2, ADD));
        if (e instanceof PillagerUnit && has(u, ProductionItems.RESEARCH_ROCE_BOLT_TIPS)) {
            b.add(new Bonus("bolt_tips_dmg", dmg, 0.5, ADD));
            b.add(new Bonus("bolt_tips_range", range, 2, ADD));
        }
        if (e instanceof PillagerUnit && has(u, ProductionItems.RESEARCH_ROCE_QUICK_CHARGE)) b.add(new Bonus("quick_charge", aps, 0.15, MUL));
        if ((e instanceof EvokerUnit || e instanceof WindcallerUnit) && has(u, ProductionItems.RESEARCH_ROCE_VIGOR)) b.add(new Bonus("vigor", aps, 0.25, MUL));
        if ((e instanceof EvokerUnit || e instanceof WindcallerUnit) && has(u, ProductionItems.RESEARCH_ROCE_ZEAL)) b.add(new Bonus("zeal", dmg, 0.25, MUL));
        if (e instanceof MountedCatapultUnit && has(u, ProductionItems.RESEARCH_ROCE_IRON_BINDINGS)) b.add(new Bonus("iron_bindings", Attributes.MAX_HEALTH, 0.25, MUL));
        if (e instanceof com.solegendary.reignofnether.unit.units.piglins.HoglinUnit && has(u, ProductionItems.RESEARCH_ROCE_FUNGUS_FEED)) b.add(new Bonus("fungus_feed", Attributes.MAX_HEALTH, 15, ADD));
        if (isSlave(e) && has(u, ProductionItems.RESEARCH_ROCE_SWIFT_LEGS)) b.add(new Bonus("swift_legs", Attributes.MOVEMENT_SPEED, 0.10, MUL));
        ancientBonuses(e, u, b);
        return b;
    }

    // ------------------------------------------------------------------ Ancient upgrades

    public static final float ANCIENT_MASONRY = 1.2f, ANCIENT_PASTURE_DISCOUNT = 0.9f, ANCIENT_NOMAD_DISCOUNT = 0.8f, ANCIENT_AXES = 1.15f;

    static boolean ancientMelee(Object e) {
        return e instanceof com.solegendary.reignofnether.unit.units.ancient.DarkFootmanUnit || e instanceof com.solegendary.reignofnether.unit.units.ancient.GladiatorUnit
                || e instanceof com.solegendary.reignofnether.unit.units.ancient.CataphractUnit || e instanceof com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit;
    }
    static boolean ancientMounted(Object e) {
        return e instanceof com.solegendary.reignofnether.unit.units.ancient.CataphractUnit || e instanceof com.solegendary.reignofnether.unit.units.ancient.KipchackUnit
                || e instanceof com.solegendary.reignofnether.unit.units.ancient.StormRocUnit;
    }

    /** what the Ancient military upgrades add to a unit */
    private static void ancientBonuses(LivingEntity e, Unit u, ArrayList<Bonus> b) {
        Attribute dmg = AttributeRegistrar.ATTACK_DAMAGE.get();
        if (ancientMelee(e)) {
            if (has(u, ProductionItems.RESEARCH_ANCIENT_MELEE_DEFENSE_1)) b.add(new Bonus("ancient_melee_1", Attributes.ARMOR, 1, ADD));
            if (has(u, ProductionItems.RESEARCH_ANCIENT_MELEE_DEFENSE_2)) b.add(new Bonus("ancient_melee_2", Attributes.ARMOR, 1, ADD));
        }
        double perTier = e instanceof com.solegendary.reignofnether.unit.units.ancient.ShieldArcherUnit ? 1
                : e instanceof com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit immortal && immortal.isBow() ? 1
                : e instanceof com.solegendary.reignofnether.unit.units.ancient.KipchackUnit ? 0.5 : 0;   // the Kipchack looses several arrows
        if (perTier > 0) {
            if (has(u, ProductionItems.RESEARCH_ANCIENT_ARCHER_ATTACK_1)) b.add(new Bonus("ancient_arrows_1", dmg, perTier, ADD));
            if (has(u, ProductionItems.RESEARCH_ANCIENT_ARCHER_ATTACK_2)) b.add(new Bonus("ancient_arrows_2", dmg, perTier, ADD));
        }
        if (ancientMounted(e) && has(u, ProductionItems.RESEARCH_ANCIENT_MOUNTED_ARMOR)) b.add(new Bonus("ancient_barding", Attributes.ARMOR, 2, ADD));
        if ((e instanceof com.solegendary.reignofnether.unit.units.ancient.DemolisherUnit || e instanceof com.solegendary.reignofnether.unit.units.ancient.OrganBallistaUnit)
                && has(u, ProductionItems.RESEARCH_ANCIENT_SIEGE_RANGE))
            b.add(new Bonus("ancient_siege_range", AttributeRegistrar.ATTACK_RANGE.get(), 3, ADD));
    }

    /** Reinforced Masonry: every building of the Ancient faction has 20% more health */
    public static float buildingHealthMultiplier(com.solegendary.reignofnether.building.Building building, com.solegendary.reignofnether.building.BuildingPlacement placement) {
        if (placement == null || placement.ownerName == null || placement.level == null) return 1f;
        if (!com.solegendary.reignofnether.building.Buildings.ancientFaction().contains(building)) return 1f;
        if (placement.level.isClientSide() && !ResearchClient.isLocalPlayer(placement.ownerName)) return 1f;   // the client only knows its own researches
        return has(placement.ownerName, ProductionItems.RESEARCH_ANCIENT_BUILDING_HEALTH, placement.level.isClientSide()) ? ANCIENT_MASONRY : 1f;
    }

    /** the price of a building for this owner: Efficient Pastures */
    public static ResourceCost buildingCost(com.solegendary.reignofnether.building.Building building, String owner, boolean client) {
        ResourceCost cost = building.cost;
        if (building != com.solegendary.reignofnether.building.Buildings.ANCIENT_PASTURE || owner == null
                || !has(owner, ProductionItems.RESEARCH_ANCIENT_PASTURE_DISCOUNT, client)) return cost;
        ResourceCost c = ResourceCost.Unit(Math.round(cost.food * ANCIENT_PASTURE_DISCOUNT), Math.round(cost.wood * ANCIENT_PASTURE_DISCOUNT),
                Math.round(cost.ore * ANCIENT_PASTURE_DISCOUNT), 0, cost.population);
        c.ticks = cost.ticks;
        c.emerald = cost.emerald;
        c.id = cost.id;
        return c;
    }

    private static final String[] ALL_BONUSES = {"ancient_melee_1", "ancient_melee_2", "ancient_arrows_1", "ancient_arrows_2", "ancient_barding", "ancient_siege_range","blades", "plating", "gunpowder", "imbued_gunpowder", "pressure_gauge", "reinforced_frame", "civil_guard_hp", "civil_guard_armor",
            "drill_training_hp", "drill_training_armor", "arcane_focus", "arcane_surge", "honed_axes", "hide_armor", "beast_plating",
            "bolt_tips_dmg", "bolt_tips_range", "quick_charge", "vigor", "zeal", "iron_bindings", "swift_legs",
            "fungus_feed", "netherite_forging_dmg", "netherite_forging_armor", "magic_fire", "serrated_bones", "bone_plating", "bone_arrowheads_dmg", "bone_arrowheads_range"};

    /** adds the modifiers the unit should have and removes the ones it should not (research lost, e.g. a reset) */
    public static void syncBonuses(LivingEntity e) {
        if (!(e instanceof Unit u) || e.level().isClientSide() || !e.isAlive()) return;
        ArrayList<Bonus> want = wanted(e, u);
        for (Bonus b : want) {
            AttributeInstance ai = e.getAttribute(b.attr());
            if (ai == null || ai.getModifier(b.uuid()) != null) continue;
            float before = e.getMaxHealth();
            ai.addPermanentModifier(new AttributeModifier(b.uuid(), "roce_tech_" + b.name(), b.amount(), b.op()));
            if (b.attr() == Attributes.MAX_HEALTH) e.heal(e.getMaxHealth() - before);
        }
        outer:
        for (String name : ALL_BONUSES) {
            for (Bonus b : want) if (b.name().equals(name)) continue outer;
            UUID id = UUID.nameUUIDFromBytes(("roce_tech_" + name).getBytes(StandardCharsets.UTF_8));
            for (Attribute a : new Attribute[]{Attributes.ARMOR, Attributes.MAX_HEALTH, Attributes.MOVEMENT_SPEED, AttributeRegistrar.ATTACK_DAMAGE.get(),
                    AttributeRegistrar.ATTACKS_PER_SECOND.get(), AttributeRegistrar.ATTACK_RANGE.get()}) {
                AttributeInstance ai = e.getAttribute(a);
                if (ai != null && ai.getModifier(id) != null) ai.removeModifier(id);
            }
        }
        if (e.getHealth() > e.getMaxHealth()) e.setHealth(e.getMaxHealth());
        // Heavy Satchels (Villager workers carry 50% more), on top of RoN's Resource Capacity
        if (isVillagerWorker(e) && e instanceof VillagerUnit v) {
            int base = ResearchServerEvents.playerHasResearch(u.getOwnerName(), ProductionItems.RESEARCH_RESOURCE_CAPACITY) ? 200 : 100;
            v.maxResources = has(u, ProductionItems.RESEARCH_ROCE_HEAVY_SATCHELS) ? base * 3 / 2 : base;
        }
        // Fortifying (Villager): soldiers slowly gain absorption, up to 6
        if (!(e instanceof VillagerUnit) && e.tickCount % 100 < 20 && has(u, ProductionItems.RESEARCH_ROCE_FORTIFYING) && e.getAbsorptionAmount() < 6)
            e.setAbsorptionAmount(Math.min(6f, e.getAbsorptionAmount() + 1f));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || evt.getServer().getTickCount() % 20 != 0) return;
        for (LivingEntity e : new ArrayList<>(UnitServerEvents.getAllUnits())) syncBonuses(e);
    }

    // ------------------------------------------------------------------ hooks called from RoN code

    /** gather speed multiplier (GatherResourcesGoal): Sharpened Axes / Deep Picks (Villager), Tribal Axes / Tribal Picks (Slave) */
    public static float gatherMultiplier(LivingEntity worker, ResourceName res) {
        if (!(worker instanceof Unit u) || worker.level().isClientSide()) return 1f;
        float governor = RoceBuildingPerks.governorSpeed(worker); // Governor Center: Villagers nearby work 15% faster
        return governor * techGatherMultiplier(worker, u, res);
    }

    private static float techGatherMultiplier(LivingEntity worker, Unit u, ResourceName res) {
        boolean slave = isSlave(worker);
        if (res == ResourceName.WOOD && has(u, slave ? ProductionItems.RESEARCH_ROCE_TRIBAL_AXES : ProductionItems.RESEARCH_ROCE_SHARPENED_AXES)) return 1.25f;
        if (res == ResourceName.ORE && has(u, slave ? ProductionItems.RESEARCH_ROCE_TRIBAL_PICKS : ProductionItems.RESEARCH_ROCE_DEEP_PICKS)) return 1.25f;
        boolean zombieWorker = worker instanceof com.solegendary.reignofnether.unit.units.monsters.ZombieVillagerUnit;
        if (zombieWorker && res == ResourceName.WOOD && has(u, ProductionItems.RESEARCH_ROCE_ROTWOOD_AXES)) return 1.2f;
        if (res == ResourceName.WOOD && worker instanceof com.solegendary.reignofnether.unit.units.ancient.PeasantUnit
                && has(u, ProductionItems.RESEARCH_ANCIENT_WOODCUTTING_SPEED)) return ANCIENT_AXES;
        boolean grunt = worker instanceof com.solegendary.reignofnether.unit.units.piglins.GruntUnit;
        if (grunt && res == ResourceName.WOOD && has(u, ProductionItems.RESEARCH_ROCE_CHARRED_AXES)) return 1.25f;
        if (grunt && res == ResourceName.ORE && has(u, ProductionItems.RESEARCH_ROCE_GILDED_PICKS)) return 1.25f;
        return 1f;
    }

    /** extra population supply (BuildingServerEvents / BuildingClientEvents): Tent Expansion */
    public static int popBonus(String owner, boolean client) {
        return (has(owner, ProductionItems.RESEARCH_ROCE_TENT_EXPANSION, client) ? 10 : 0)
                + (has(owner, ProductionItems.RESEARCH_ROCE_BONE_HOUSING, client) ? 10 : 0)
                + (has(owner, ProductionItems.RESEARCH_ROCE_NETHER_HOUSING, client) ? 10 : 0);
    }

    /** extra building damage of a shell (BuildingServerEvents.onExplosion): Siege Ordnance, Heavy Stones */
    public static float siegeBonus(Entity shooter) {
        if (!(shooter instanceof Unit u)) return 0f;
        float b = 0f;
        if (shooter instanceof BombardCannonUnit && has(u, ProductionItems.RESEARCH_ROCE_SIEGE_ORDNANCE)) b += 3f;
        if (shooter instanceof MountedCatapultUnit && has(u, ProductionItems.RESEARCH_ROCE_HEAVY_STONES)) b += 2f;
        return b;
    }

    /** Fire Pots: Mounted Catapult boulders set what they hit on fire */
    public static boolean firePots(Entity shooter) {
        return shooter instanceof MountedCatapultUnit && shooter instanceof Unit u && has(u, ProductionItems.RESEARCH_ROCE_FIRE_POTS);
    }

    /** Pressure Gauge (War Workshop): the flak guns of the Steam Tank work */
    public static boolean flakGuns(Entity shooter) {
        return shooter instanceof Unit u && has(u, ProductionItems.RESEARCH_ROCE_PRESSURE_GAUGE);
    }

    /** Fire Arrows (Rider Pen): Mounted Crossbowman bolts burn units and hit buildings 50% harder */
    public static boolean fireArrows(Entity shooter) {
        return shooter instanceof MountedCrossbowmanUnit && shooter instanceof Unit u && has(u, ProductionItems.RESEARCH_ROCE_FIRE_ARROWS);
    }

    /** client: which training discounts the owner has right now (changes make the production tooltips stale) */
    public static int costSignature(String owner) {
        return (has(owner, ProductionItems.RESEARCH_ROCE_LIGHT_PACKS, true) ? 1 : 0)
                | (has(owner, ProductionItems.RESEARCH_ROCE_RAPID_TRAINING, true) ? 2 : 0)
                | (RoceBuildingPerks.hasDepot(owner, true) ? 4 : 0)
                | (has(owner, ProductionItems.RESEARCH_ANCIENT_KIPCHACK_DISCOUNT, true) ? 8 : 0);
    }

    /** ProductionItem.getCost: Light Packs (Illager units cost 10% less), Rapid Training (Villager units train 20% faster) */
    public static ResourceCost adjustCost(ProductionItem item, ResourceCost cost, boolean client, String owner) {
        if (!(item instanceof IUnitProductionItem) || cost == null || owner == null) return cost;
        boolean light = has(owner, ProductionItems.RESEARCH_ROCE_LIGHT_PACKS, client);
        boolean rapid = has(owner, ProductionItems.RESEARCH_ROCE_RAPID_TRAINING, client);
        boolean depot = RoceBuildingPerks.depotApplies(item) && RoceBuildingPerks.hasDepot(owner, client);   // Nether War Depot: infantry 15% cheaper
        boolean nomad = item == ProductionItems.KIPCHACK && has(owner, ProductionItems.RESEARCH_ANCIENT_KIPCHACK_DISCOUNT, client);
        if (!light && !rapid && !depot && !nomad) return cost;
        ResourceCost c = ResourceCost.Unit(cost.food, cost.wood, cost.ore, 0, cost.population);
        c.ticks = cost.ticks;
        c.id = cost.id;
        if (light) { c.food = Math.round(c.food * 0.9f); c.wood = Math.round(c.wood * 0.9f); c.ore = Math.round(c.ore * 0.9f); }
        if (depot) { c.food = Math.round(c.food * RoceBuildingPerks.DEPOT_DISCOUNT); c.wood = Math.round(c.wood * RoceBuildingPerks.DEPOT_DISCOUNT); c.ore = Math.round(c.ore * RoceBuildingPerks.DEPOT_DISCOUNT); }
        if (rapid) c.ticks = Math.round(c.ticks * 0.8f);
        if (nomad) { c.food = Math.round(c.food * ANCIENT_NOMAD_DISCOUNT); c.wood = Math.round(c.wood * ANCIENT_NOMAD_DISCOUNT); c.ore = Math.round(c.ore * ANCIENT_NOMAD_DISCOUNT); }
        return c;
    }

    // ------------------------------------------------------------------ combat events

    public static final int MAGIC_FIRE_SECONDS = 3;
    private static final String BREACHED = "roce_breached_until";

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onHurt(LivingHurtEvent evt) {
        LivingEntity target = evt.getEntity();
        if (target.level().isClientSide()) return;
        long now = target.level().getGameTime();
        if (target.getPersistentData().getLong(BREACHED) > now) evt.setAmount(evt.getAmount() * 1.2f);
        Entity src = evt.getSource().getEntity();
        // Magic Fire (Nether): spears, fireballs and siege shells set enemies on fire
        if ((src instanceof com.solegendary.reignofnether.unit.units.piglins.HeadhunterUnit || src instanceof com.solegendary.reignofnether.unit.units.piglins.GhastUnit || src instanceof com.solegendary.reignofnether.unit.units.piglins.GildedTuskerUnit)
                && has((Unit) src, ProductionItems.RESEARCH_ROCE_MAGIC_FIRE)
                && UnitServerEvents.getUnitToEntityRelationship((Unit) src, target) != com.solegendary.reignofnether.unit.Relationship.FRIENDLY)
            target.setSecondsOnFire(MAGIC_FIRE_SECONDS);
        boolean melee = src != null && src == evt.getSource().getDirectEntity();
        // Chemistry (Ancient): whatever a ranged unit of the owner throws or shoots sets enemies on fire
        if (src instanceof Unit shooter && (!melee || src instanceof com.solegendary.reignofnether.unit.units.ancient.PlagueDoctorUnit)
                && has(shooter, ProductionItems.RESEARCH_ANCIENT_CHEMISTRY)
                && UnitServerEvents.getUnitToEntityRelationship(shooter, target) != com.solegendary.reignofnether.unit.Relationship.FRIENDLY)
            target.setSecondsOnFire(MAGIC_FIRE_SECONDS);
        if (!(src instanceof Unit u) || !melee) return;
        // Breaching (Villager): melee hits weaken the target's armour: it takes 20% more damage for 5 s
        if (has(u, ProductionItems.RESEARCH_ROCE_BREACHING)) target.getPersistentData().putLong(BREACHED, now + 100);
        // Maiming (Illager): Vindicators and Raiders slow what they hit for 3 s
        if ((src instanceof VindicatorUnit || src instanceof RaiderUnit) && has(u, ProductionItems.RESEARCH_ROCE_MAIMING))
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
    }

    /** Plunder (Illager): killing an enemy unit earns 3 gold */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent evt) {
        LivingEntity dead = evt.getEntity();
        if (dead.level().isClientSide() || !(dead instanceof Unit victim)) return;
        if (evt.getSource().getEntity() instanceof Unit killer && !killer.getOwnerName().isEmpty()
                && !killer.getOwnerName().equals(victim.getOwnerName()) && has(killer, ProductionItems.RESEARCH_ROCE_PLUNDER))
            ResourcesServerEvents.addSubtractResources(new Resources(killer.getOwnerName(), 0, 0, 3));
        if (dead.level() instanceof ServerLevel) dead.getPersistentData().remove(BREACHED);
    }
}
