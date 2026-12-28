package com.aoe2mod.building;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.pop.PopData;
import com.aoe2mod.tech.PlayerTechData;
import com.aoe2mod.unit.UnitCommand;
import com.aoe2mod.unit.UnitType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

/**
 * Garrison, per the AoE2 table:
 * <ul>
 *   <li>Town Center 15 (villagers, infantry, foot archers, Monks), Castle 20 (plus cavalry / cavalry archers), Watch / Guard Tower / Keep 5 (like the Town Center).</li>
 *   <li>Military buildings (Barracks, Archery Range, Stable, Siege Workshop) 10: only soldiers just trained in that building, when the rally point is on the building itself.</li>
 *   <li>Rams (Battering 4, Capped 5, Siege 6; Fork Cart 4, Heavy 5): infantry / villagers / foot archers; each infantryman or villager +10% speed and +10 damage to buildings.</li>
 *   <li>Extra arrows: count = floor(total ranged DPS inside / damage of one building arrow); villagers count 2.5 DPS. Town Center at most 10 arrows, Castle 20, towers at most 4 extra.</li>
 *   <li>Healing: towers 0.1 health/s, Castle 0.2 (converted to the mod's health scale), x6 with Herbal Medicine; Town Center doesn't heal.</li>
 * </ul>
 * Not in the mod yet: Monastery (no Relics), the Khmer House, Folwark, Harbor, transport ships, Siege Tower.
 */
public final class Garrison {
    private Garrison() {}

    public static final UUID RAM_BOOST = UUID.fromString("a2e2c1f4-6b0d-4a79-9d5e-3c1b7f2e8a41");
    public static final double VILLAGER_DPS = 2.5D;
    /** AoE2 health -> mod health (mod soldiers ~ 0.55 of AoE2 health). */
    private static final double HP_SCALE = 0.55D;
    public static final String MAX_KEY = "aoe2_max";

    // ------------------------------------------------------------------ rule
    public static int capacity(AreaKind k) {
        return switch (k) {
            case TOWN_CENTER -> 15;
            case WATCH_TOWER, GUARD_TOWER, KEEP, DARK_TOWER -> 5;
            case BARRACKS, STABLE, SIEGE_WORKSHOP, WITCH_HUT, CRYPT, SWAMP_NEST -> 10;
            default -> 0;
        };
    }

    /** v939: Bone Pit (The Horde's Blacksmith) is a bunker: holds exactly 1 Skeleton Archer, shoots 1 arrow per volley, no healing. When the building collapses the soldier comes out unharmed (releaseAll runs before collapse). */
    public static boolean bonePit(@Nullable net.minecraft.world.level.block.entity.BlockEntity e) {
        return e instanceof OwnedBlockEntity be && be.getKind() == AreaKind.BLACKSMITH && "horde".equals(be.getBuildingVariant());
    }

    /** Capacity of a specific building (Bone Pit included). */
    public static int capacityOf(OwnedBlockEntity be) { return bonePit(be) ? 1 : capacity(be.getKind()); }

    /** Whether the player may order soldiers into a specific building (Bone Pit included). */
    public static boolean enterable(OwnedBlockEntity be) { return bonePit(be) || playerEnterable(be.getKind()); }

    /** Whether `e` may enter the specific building `be` (Bone Pit takes only Skeleton Archers; capacity not checked). */
    public static boolean canEnterBe(OwnedBlockEntity be, Entity e) {
        if (bonePit(be)) return e instanceof AoeUnitEntity u && u.getUnit().id.equals("skeleton_archer");
        return canEnter(be.getKind(), e);
    }

    /** Buildings the player may order soldiers into (military buildings only take newly trained soldiers). */
    public static boolean playerEnterable(AreaKind k) {
        return k == AreaKind.TOWN_CENTER || k == AreaKind.WATCH_TOWER || k == AreaKind.GUARD_TOWER || k == AreaKind.KEEP || k == AreaKind.DARK_TOWER;
    }

    /** Whether unit `e` may enter building type `k` (capacity not checked). */
    public static boolean canEnter(AreaKind k, Entity e) {
        if (!playerEnterable(k)) return false;
        if (e instanceof VillagerUnit) return true;
        if (k == AreaKind.TOWN_CENTER) return false;                          // v740: Town Center holds villagers only; military don't enter
        if (e instanceof AoeUnitEntity u) {
            UnitType t = u.getUnit();
            if (t.isSiege() || t.tags.contains("siege_wagon")) return false;
            return !t.mounted;
        }
        return false;
    }

    public static int ramCapacity(String unitId) {
        return switch (unitId) {
            case "battering_ram" -> 4;
            case "capped_ram" -> 5;
            case "siege_ram" -> 6;
            case "transport_ship" -> 20;
            default -> 0;
        };
    }

    /** May board a ram: villagers, infantry, foot archers (skirmishers, cannoneers too). */
    public static boolean canRide(Entity e) {
        if (e instanceof VillagerUnit) return true;
        if (e instanceof AoeUnitEntity u) {
            UnitType t = u.getUnit();
            if (t.isSiege() || t.mounted) return false;
            return t.tags.contains("infantry") || t.tags.contains("foot_archer") || t.tags.contains("skirmisher") || t.tags.contains("cannoneer");
        }
        return false;
    }

    /** May board a Transport Ship: villagers and every soldier (cavalry, Monks too), except siege engines and ships. */
    public static boolean canRideShip(Entity e) {
        if (e instanceof VillagerUnit) return true;
        if (e instanceof AoeUnitEntity u) {
            UnitType t = u.getUnit();
            return !t.isSiege() && !t.tags.contains("ship") && !t.tags.contains("siege_wagon");
        }
        return false;
    }

    /** Whether `t` may board vehicle `ram` (rams: canRide; Transport Ship: canRideShip). */
    public static boolean canRideOn(AoeUnitEntity ram, Entity t) {
        return ram.isShip() ? canRideShip(t) : canRide(t);
    }

    /** Riders make a ram faster and stronger: villagers and infantry (foot archers are only sheltered). */
    public static boolean boostsRam(CompoundTag t) {
        String id = idOf(t);
        if (id.equals("villager")) return true;
        try {
            UnitType u = UnitType.byId(id);
            return u.tags.contains("infantry");
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    // ------------------------------------------------------------------ enter / leave
    private static String idOf(CompoundTag t) {
        ResourceLocation rl = ResourceLocation.tryParse(t.getString("id"));
        return rl == null ? "" : rl.getPath();
    }

    private static CompoundTag pack(Mob m) {
        CompoundTag t = new CompoundTag();
        m.saveWithoutId(t);
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(m.getType());
        t.putString("id", key == null ? "" : key.toString());
        t.putFloat(MAX_KEY, m.getMaxHealth());
        t.remove("Passengers");
        return t;
    }

    /** Remove the soldier from the world but still count them in population (inside a building / ram). */
    private static void removeFromWorld(ServerLevel level, Mob m, UUID owner) {
        UUID id = m.getUUID();
        Entity v = m.getVehicle();
        if (v != null) {
            m.stopRiding();
            if (v.getPersistentData().getBoolean(AoeUnitEntity.MOUNT_TAG)) v.discard();
        }
        m.discard();
        PopData.track(level.getServer(), owner, id);          // discard() frees housing; garrisoned units still occupy it
    }

    @Nullable
    private static Mob unpack(ServerLevel level, CompoundTag t, Vec3 pos) {
        Optional<EntityType<?>> type = EntityType.by(t);
        if (type.isEmpty()) return null;
        Entity e = type.get().create(level);
        if (!(e instanceof Mob m)) return null;
        m.load(t);
        m.moveTo(pos.x, pos.y, pos.z, level.random.nextFloat() * 360.0F, 0.0F);
        m.setDeltaMovement(Vec3.ZERO);
        if (m instanceof AoeUnitEntity u) {
            u.setTarget(null);
            u.setRally(null);
            u.setSiegeTarget(null);
            u.setCommand(UnitCommand.IDLE);
            u.orderGarrison(null, -1, 0);
            u.resetMount();                                     // cavalry get their horse back when leaving
        } else if (m instanceof VillagerUnit v) {
            v.setWorkSite(null);
            v.setBuildSite(null);
            v.setProfession(com.aoe2mod.economy.Profession.IDLE);
            v.orderGarrison(null, -1, 0);
        }
        level.addFreshEntity(m);
        return m;
    }

    /** Put `m` into building `be`. Returns false if full / not valid. */
    public static boolean enter(ServerLevel level, OwnedBlockEntity be, Mob m) {
        AreaKind k = be.getKind();
        UUID owner = be.getOwner();
        if (owner == null || !m.isAlive() || !BuildingHealth.isBuilding(be) || be.garrison.size() >= capacityOf(be)) return false;
        if (bonePit(be) && !canEnterBe(be, m)) return false;
        if (!owner.equals(DiplomacyData.ownerOf(m))) return false;
        be.garrison.list().add(pack(m));
        removeFromWorld(level, m, owner);
        be.garrisonChanged();
        level.playSound(null, be.getBlockPos(), SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 1.1F);
        return true;
    }

    /** Release all soldiers out of the building. Returns the number released. */
    public static int releaseAll(ServerLevel level, OwnedBlockEntity be) {
        if (be.garrison.isEmpty()) return 0;
        int n = 0;
        for (CompoundTag t : new ArrayList<>(be.garrison.list())) {
            BlockPos at = BuildingExits.exitFor(level, be.getBlockPos(), be.getKind());
            if (unpack(level, t, Vec3.atBottomCenterOf(at)) != null) n++;
        }
        be.garrison.list().clear();
        be.garrisonChanged();
        if (n > 0) level.playSound(null, be.getBlockPos(), SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 0.6F, 1.0F);
        return n;
    }

    /** v685 (Back to Work): release villagers only, soldiers stay; villagers resume their old job since job data is saved with them. */
    public static int releaseVillagers(ServerLevel level, OwnedBlockEntity be) {
        int n = 0;
        for (CompoundTag t : new ArrayList<>(be.garrison.list())) {
            if (!t.getString("id").endsWith(":villager")) continue;
            BlockPos at = BuildingExits.exitFor(level, be.getBlockPos(), be.getKind());
            if (unpack(level, t, Vec3.atBottomCenterOf(at)) != null) { n++; be.garrison.list().remove(t); }
        }
        if (n > 0) { be.garrisonChanged(); level.playSound(null, be.getBlockPos(), SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 0.6F, 1.0F); }
        return n;
    }

    /** Put `m` on the ram `ram`. */
    public static boolean board(ServerLevel level, AoeUnitEntity ram, Mob m) {
        int cap = ramCapacity(ram.getUnit().id);
        UUID owner = DiplomacyData.ownerOf(ram);
        if (cap <= 0 || owner == null || !m.isAlive() || ram.riders.size() >= cap || !owner.equals(DiplomacyData.ownerOf(m))) return false;
        ram.riders.list().add(pack(m));
        removeFromWorld(level, m, owner);
        ram.onRidersChanged();
        level.playSound(null, ram.blockPosition(), SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.NEUTRAL, 0.6F, 1.0F);
        return true;
    }

    /** Landing spot: a standable place (solid ground, two clear cells above, no water) nearest `from` within 16 blocks, scanning widening rings from angle `start`. */
    @Nullable
    private static Vec3 shore(ServerLevel level, Vec3 from, double start) {
        BlockPos c = BlockPos.containing(from);
        for (int r = 2; r <= 16; r++) {
            int steps = Math.max(12, r * 6);
            for (int k = 0; k < steps; k++) {
                double a = start + Math.PI * 2.0D * k / steps;
                int x = c.getX() + (int) Math.round(Math.cos(a) * r), z = c.getZ() + (int) Math.round(Math.sin(a) * r);
                for (int y = c.getY() + 3; y >= c.getY() - 3; y--) {
                    BlockPos p = new BlockPos(x, y, z);
                    var below = level.getBlockState(p.below());
                    if (below.getCollisionShape(level, p.below()).isEmpty() || !below.getFluidState().isEmpty()) continue;
                    if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getBlockState(p).getFluidState().isEmpty()) continue;
                    if (!level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() || !level.getBlockState(p.above()).getFluidState().isEmpty()) continue;
                    return new Vec3(x + 0.5D, y, z + 0.5D);
                }
            }
        }
        return null;
    }

    /** Ship sunk: the passengers die with it (population housing freed). */
    public static void sinkRiders(ServerLevel level, AoeUnitEntity ship) {
        UUID owner = DiplomacyData.ownerOf(ship);
        for (CompoundTag t : ship.riders.list()) {
            if (owner != null && t.hasUUID("UUID")) PopData.untrack(level.getServer(), owner, t.getUUID("UUID"));
        }
        ship.riders.list().clear();
    }

    /** Release riders around the ram; Transport Ship: land on the nearest shore (no shore within 16 blocks: stay aboard). */
    public static int releaseRiders(ServerLevel level, AoeUnitEntity ram) {
        if (ram.riders.isEmpty()) return 0;
        int n = 0, total = ram.riders.size(), i = 0;
        boolean ship = ram.isShip();
        for (CompoundTag t : new ArrayList<>(ram.riders.list())) {
            double a = (Math.PI * 2.0D) * (i++) / Math.max(1, total);
            Vec3 p = ram.position().add(Math.cos(a) * 1.9D, 0.0D, Math.sin(a) * 1.9D);
            if (ship) {
                p = shore(level, ram.position(), a);
                if (p == null) break;
            }
            if (unpack(level, t, p) != null) n++;
            ram.riders.list().remove(t);
        }
        ram.onRidersChanged();
        return n;
    }

    // ------------------------------------------------------------------ effects
    /** Called every second: heals soldiers in towers / Castle. */
    public static void tick(ServerLevel level, OwnedBlockEntity be) {
        if (GarrisonDisplay.towerLike(be.getKind()) && be.garrisonDisplay.size() != GarrisonDisplay.wanted(be)) GarrisonDisplay.sync(level, be);     // v712: world reload: rebuild the display soldiers
        double rate = switch (be.getKind()) {
            case WATCH_TOWER, GUARD_TOWER, KEEP, DARK_TOWER -> 0.1D;
            default -> 0.0D;
        };
        if (rate <= 0.0D || be.garrison.isEmpty()) return;
        UUID owner = be.getOwner();
        if (owner != null && PlayerTechData.get(level.getServer()).techs(owner).contains("herbal_medicine")) rate *= 6.0D;     // Herbal Medicine: x6
        float heal = (float) (rate * HP_SCALE);
        for (CompoundTag t : be.garrison.list()) {
            float max = t.getFloat(MAX_KEY), h = t.getFloat("Health");
            if (max > 0.0F && h < max) t.putFloat("Health", Math.min(max, h + heal));
        }
        if (level.getGameTime() % 200L == 0L) be.setChanged();
    }

    /** Ranged DPS (AoE2 scale) of a stored soldier: villager 2.5; shooter = (damage x projectile speed / 0.75) / reload seconds. */
    private static double dpsOf(CompoundTag t) {
        String id = idOf(t);
        if (id.equals("villager")) return VILLAGER_DPS;
        try {
            UnitType u = UnitType.byId(id);
            if (u.shootInterval <= 0 || u.projDamage <= 0.0D || u.isSiege()) return 0.0D;
            return (u.projDamage * u.projSpeed / 0.75D) / (u.shootInterval / 20.0D);
        } catch (IllegalArgumentException ex) {
            return 0.0D;
        }
    }

    /** Extra arrows from soldiers inside: floor(total DPS / damage of one building arrow). */
    public static int extraArrows(OwnedBlockEntity be, double shotDamage) { return extraArrows(be, shotDamage, true); }

    /** v634: withVillagers = false (tower): villagers inside don't count, only ranged soldiers shoot. */
    public static int extraArrows(OwnedBlockEntity be, double shotDamage, boolean withVillagers) {
        if (be.garrison.isEmpty() || shotDamage <= 0.0D) return 0;
        if (!withVillagers) {                                    // tower (RoN style): each ranged soldier inside fires one arrow, villagers don't count
            int n = 0;
            for (CompoundTag t : be.garrison.list()) if (!idOf(t).equals("villager") && dpsOf(t) > 0.0D) n++;
            return n;
        }
        double dps = 0.0D;
        for (CompoundTag t : be.garrison.list()) dps += dpsOf(t);
        return (int) Math.floor(dps / shotDamage);
    }

    /** Most arrows per volley: Town Center 10, Castle 20, tower = base arrows + 4. */
    public static int arrowCap(AreaKind k, int base) {
        return switch (k) {
            case TOWN_CENTER -> 10;
            case WATCH_TOWER, DARK_TOWER -> 5;                  // v634: at most 5 ranged soldiers = 5 arrows
            default -> base + 4;
        };
    }
}
