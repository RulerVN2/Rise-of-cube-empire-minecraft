package com.aoe2mod.building;

import com.aoe2mod.block.OwnedBlockEntity;
import com.aoe2mod.diplomacy.DiplomacyData;
import com.aoe2mod.economy.AreaKind;
import com.aoe2mod.economy.AreaRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Building health (stored in the core, OwnedBlockEntity) and demolition: siege weapons hit the hitbox, at zero it collapses
 * (removes every block in the footprint, then the core). Only player buildings whose owner the attacker marked ENEMY (diplomacy menu) are attacked.
 * Health per AoE2 (DE) data.json.
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = com.aoe2mod.Aoe2Mod.MODID)
public final class BuildingHealth {
    private BuildingHealth() {}

    public static int maxHp(AreaKind k) {
        return switch (k) {
            case TOWN_CENTER -> 2400;
            case HOUSE -> 550;
            case LUMBER_CAMP, MINING_CAMP, MILL -> 600;
            case BARRACKS -> 1200;
            case WITCH_HUT, SWAMP_NEST -> 700;                 // The Horde: weak defences
            case CRYPT -> 900;
            case STABLE, SIEGE_WORKSHOP -> 1500;
            case BLACKSMITH, MARKET -> 1800;
            case UNIVERSITY -> 2100;
            case WATCH_TOWER -> 1500;      // v634: the single tower, as tough as the old Guard Tower
            case GUARD_TOWER -> 1500;
            case KEEP -> 2250;
            case DARK_TOWER -> 1800;
            case PALISADE_WALL -> 250;
            case BRIDGE -> 600;
            case PORTAL -> 1200;
            case PORTAL_MILITARY -> 1800;
            case FORTRESS -> 3000;
            case HOGLIN_STABLE -> 1500;
            case BASTION -> 2000;
            case WITHER_SHRINE, BASALT_SPRINGS -> 1200;
            case FLAME_SPIRE -> 1200;
            case NETHER_HOUSE -> 1800;
            case STONE_WALL -> 1800;
            case FORTIFIED_WALL -> 3000;
            case PALISADE_GATE -> 240;                       // theo aoe2techtree data.json (v128)
            case STONE_GATE -> 1650;
            default -> 1000;
        };
    }

    /** Kind of building hit: melee (minus melee armour), arrow / pierce (minus pierce armour), siege (ignores armour). */
    public enum Hit { MELEE, PIERCE, SIEGE }

    /**
     * Building melee / pierce armour, exactly AoE2 DE stats (aoe2techtree data.json), with Masonry +1/+1 and Architecture +1/+1.
     * Order: {melee, pierce}. Houses have melee armour -2 (easier to damage).
     */
    public static int[] armor(AreaKind k, java.util.Set<String> techs) {
        int m, p;
        switch (k) {
            case TOWN_CENTER -> { m = 3; p = 5; }
            case HOUSE -> { m = -2; p = 7; }
            case LUMBER_CAMP, MINING_CAMP, MILL, BARRACKS, BLACKSMITH, WITCH_HUT, CRYPT, SWAMP_NEST -> { m = 0; p = 7; }
            case STABLE, SIEGE_WORKSHOP, MARKET -> { m = 1; p = 8; }
            case UNIVERSITY -> { m = 2; p = 9; }
            case WATCH_TOWER -> { m = 2; p = 8; }
            case GUARD_TOWER -> { m = 2; p = 8; }
            case KEEP -> { m = 3; p = 9; }
            case DARK_TOWER -> { m = 3; p = 8; }
            case PALISADE_WALL -> { m = 2; p = 5; }
            case STONE_WALL -> { m = 8; p = 10; }
            case FORTIFIED_WALL -> { m = 12; p = 12; }
            default -> { m = 0; p = 0; }                    // gates (data.json: 0 / 0) and other cores
        }
        return new int[]{m, p};
    }

    /** Damage after armour. Mod soldier health is about 1/3 of AoE2 so armour is divided by 3; at least 10% of the base hit always remains. */
    public static float afterArmor(float amount, Hit kind, int armor) {
        if (kind == Hit.SIEGE) return amount;
        return Math.max(amount * 0.1F, amount - armor / 3.0F);
    }

    /** Byzantines: buildings +10% / +20% / +30% / +40% health in Dark / Feudal / Castle / Imperial (age 0..3). */
    public static float civMul(String civId, int age) {
        return "byzantines".equals(civId) ? 1.0F + 0.10F * (Math.max(0, Math.min(3, age)) + 1) : 1.0F;
    }

    /** Max health with the owner's University techs: Masonry +10%, Architecture +10% (AoE2: added to every building except walls / farms). */
    public static float maxHp(AreaKind k, java.util.Set<String> techs) {
        float mul = 1.0F;
        if (techs.contains("great_wall") && (k.isWall() || k.isGate() || k == AreaKind.WATCH_TOWER || k == AreaKind.GUARD_TOWER
                || k == AreaKind.KEEP)) mul += 0.30F;       // Great Wall (Chinese): walls + towers +30% health
        return maxHp(k) * mul;
    }

    /** Whether this core is a real building (has a hitbox) and not a Work Area / Drop-off. */
    public static boolean isBuilding(OwnedBlockEntity be) {
        return !be.isRemoved() && be.getBuilding() != null && be.getOwner() != null;
    }

    /** Whether building `be` belongs to an enemy of `attackerOwner` (they marked the owner ENEMY). */
    public static boolean isEnemy(ServerLevel level, @Nullable UUID attackerOwner, OwnedBlockEntity be) {
        UUID o = be.getOwner();
        return attackerOwner != null && o != null && !o.equals(attackerOwner)
                && DiplomacyData.get(level.getServer()).stance(attackerOwner, o) == com.aoe2mod.diplomacy.Stance.ENEMY;
    }

    /** Distance from point `p` to the building's nearest hitbox (0 if inside). */
    public static double distanceTo(OwnedBlockEntity be, Vec3 p) {
        AABB b = be.hitbox();
        if (b == null) return Double.MAX_VALUE;
        double dx = Math.max(Math.max(b.minX - p.x, 0.0D), p.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - p.y, 0.0D), p.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - p.z, 0.0D), p.z - b.maxZ);
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Point on the hitbox nearest `p` (to walk to / aim at). */
    public static Vec3 closestPoint(OwnedBlockEntity be, Vec3 p) {
        AABB b = be.hitbox();
        if (b == null) return Vec3.atCenterOf(be.getBlockPos());
        return new Vec3(Math.max(b.minX, Math.min(p.x, b.maxX)), Math.max(b.minY, Math.min(p.y, b.maxY)), Math.max(b.minZ, Math.min(p.z, b.maxZ)));
    }

    /** Enemy building nearest `from` within `range` (measured to the hitbox), or null. */
    @Nullable
    public static OwnedBlockEntity nearestEnemy(ServerLevel level, UUID attackerOwner, Vec3 from, double range) {
        OwnedBlockEntity best = null;
        double bestD = range;
        for (OwnedBlockEntity be : AreaRegistry.all(level)) {
            if (!isBuilding(be) || !isEnemy(level, attackerOwner, be)) continue;
            double d = distanceTo(be, from);
            if (d <= bestD) {
                bestD = d;
                best = be;
            }
        }
        return best;
    }

    /** Building at core position `core` (if a real loaded building). */
    @Nullable
    public static OwnedBlockEntity at(ServerLevel level, BlockPos core) {
        return level.getBlockEntity(core) instanceof OwnedBlockEntity be && isBuilding(be) ? be : null;
    }

    /** Take `amount` health from the building; returns true if it just collapsed. */
    public static boolean damage(ServerLevel level, OwnedBlockEntity be, float amount, @Nullable UUID attackerOwner) {
        return damage(level, be, amount, attackerOwner, null);
    }

    /** As above; `from` = where the attacker stands (so debris flies off the hit face), null = building centre. */
    public static boolean damage(ServerLevel level, OwnedBlockEntity be, float amount, @Nullable UUID attackerOwner, @Nullable Vec3 from) {
        return damage(level, be, amount, attackerOwner, from, Hit.SIEGE);
    }

    public static boolean damage(ServerLevel level, OwnedBlockEntity be, float amount, @Nullable UUID attackerOwner, @Nullable Vec3 from, Hit kind) {
        if (!isBuilding(be) || amount <= 0F) return false;
        if (kind != Hit.SIEGE && be.getOwner() != null) {
            int[] ar = armor(be.getKind(), com.aoe2mod.tech.PlayerTechData.get(level.getServer()).techs(be.getOwner()));
            amount = afterArmor(amount, kind, kind == Hit.MELEE ? ar[0] : ar[1]);
        }
        float hp = be.getHp() - amount;
        com.aoe2mod.network.HitboxSync.markDirty(level);
        if (be.getOwner() != null && attackerOwner != null && level.random.nextFloat() < 0.1F
                && com.aoe2mod.tech.PlayerTechData.get(level.getServer()).techs(be.getOwner()).contains("silverfish")) {     // v815 RoN Silverfish research: 10% per hit
            AABB sb = be.hitbox();
            BlockPos at = sb != null ? BlockPos.containing(sb.getCenter().x, sb.minY, sb.maxZ + 1.0D) : be.getBlockPos();
            com.aoe2mod.block.OwnedBlockEntity.spawnAtFor(level, at, be.getOwner(), "silverfish", new net.minecraft.world.entity.Mob[1]);
        }
        if (be.getOwner() != null && attackerOwner != null) {                    // alert the building owner
            AABB bx = be.hitbox();
            net.minecraft.world.phys.Vec3 ac = bx != null ? bx.getCenter() : net.minecraft.world.phys.Vec3.atCenterOf(be.getBlockPos());
            com.aoe2mod.event.AlertEvents.notify(level.getServer(), be.getOwner(), attackerOwner, false, ac.x, ac.z);
        }
        AABB box = be.hitbox();
        BlockState hitState = Blocks.OAK_PLANKS.defaultBlockState();
        if (box != null) {
            Vec3 c = box.getCenter();
            Vec3 at = from != null ? closestPoint(be, from) : new Vec3(c.x, box.minY + 1.5D, c.z);
            if (from != null) at = new Vec3(at.x, Math.max(box.minY + 0.6D, Math.min(at.y + 0.8D, box.maxY - 0.4D)), at.z);
            BlockPos probe = BlockPos.containing(at);                              // take the block type at the hit spot (wood / stone...)
            for (int dx = -1; dx <= 1 && hitState.is(Blocks.OAK_PLANKS); dx++) for (int dz = -1; dz <= 1; dz++) {
                BlockState st = level.getBlockState(probe.offset(dx, 0, dz));
                if (!st.isAir() && st.getFluidState().isEmpty() && !(st.getBlock() instanceof com.aoe2mod.block.OwnedBlock)) { hitState = st; break; }
            }
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, hitState), at.x, at.y, at.z, 14, 0.35D, 0.35D, 0.35D, 0.08D);
            level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 2, 0.25D, 0.25D, 0.25D, 0.02D);
            if (level.random.nextInt(3) == 0) level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 4, 0.2D, 0.2D, 0.2D, 0.3D);
        }
        level.playSound(null, be.getBlockPos(), hitState.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.8F, 0.7F + level.random.nextFloat() * 0.3F);
        if (hp > 0F && box != null && !be.getKind().isWall() && !be.getKind().isGate() && level.random.nextFloat() < 0.3F) {          // v933 (RoN onBlockBreak explodeChance 0.3): a hit may explode at the impact point, with fire under 75% health
            Vec3 c0 = box.getCenter();
            Vec3 hp0 = from != null ? closestPoint(be, from) : new Vec3(c0.x, box.minY + 1.5D, c0.z);
            blast(level, hp0.x, Math.max(box.minY + 1.0D, Math.min(hp0.y + 0.8D, box.maxY - 0.5D)), hp0.z, 2.0F, hp / Math.max(1F, be.getMaxHp()) < 0.75F);
        }
        if (hp <= 0F) {
            collapse(level, be);
            return true;
        }
        crumble(level, be, amount);
        be.setHp(hp);
        return false;
    }

    /** Maximum share of body blocks broken when health reaches 0 (RoN: a building collapses with about half its blocks left). */
    private static final float CRUMBLE_MAX = 0.55F;

    /**
     * v683 (like RoN destroyRandomBlocks): losing health breaks random outer blocks one by one, in proportion to health lost,
     * so the building visibly falls apart before collapsing. Walls / gates stay whole (collapse once).
     */
    private static void crumble(ServerLevel level, OwnedBlockEntity be, float amount) {
        if (be.getKind().isWall() || be.getKind().isGate()) return;
        AABB box = be.hitbox();
        if (box == null) return;
        BlockPos core = be.getBlockPos();
        if (be.blockTotal <= 0) {
            int n = 0;
            BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
            for (int x = (int) Math.floor(box.minX); x < box.maxX; x++) for (int y = (int) Math.floor(box.minY); y < box.maxY; y++)
                for (int z = (int) Math.floor(box.minZ); z < box.maxZ; z++) if (crumbly(level.getBlockState(q.set(x, y, z)), q, core)) n++;
            be.blockTotal = Math.max(1, n);
        }
        be.blockDebt += CRUMBLE_MAX * be.blockTotal * amount / Math.max(1F, be.getMaxHp());
        int k = (int) be.blockDebt;
        if (k <= 0) return;
        be.blockDebt -= k;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int removed = 0, blastsLeft = 2;      // at most 2 explosions per hit so the machine doesn't stutter under siege
        for (int tries = 0; tries < k * 40 + 40 && removed < k; tries++) {
            int x = (int) Math.floor(box.minX + level.random.nextDouble() * box.getXsize());
            int z = (int) Math.floor(box.minZ + level.random.nextDouble() * box.getZsize());
            int y = (int) Math.floor(box.maxY - 1 - Math.pow(level.random.nextDouble(), 2.0D) * box.getYsize());      // prefer upper parts (roofs, tall walls)
            p.set(x, y, z);
            BlockState st = level.getBlockState(p);
            if (!crumbly(st, p, core) || !exposed(level, p)) continue;
            if (level.random.nextInt(3) == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x + 0.5D, y + 0.5D, z + 0.5D, 6, 0.3D, 0.3D, 0.3D, 0.08D);
            if (be.lostPos.size() < 4000) { be.lostPos.add(p.immutable()); be.lostState.add(st); }      // v684: remember so villagers repair by rebuilding
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            removed++;
            if (blastsLeft > 0 && level.random.nextFloat() < 0.2F) {      // RoN explodeChance 0.2, radius 2.0, fire under 75%
                blastsLeft--;
                blast(level, x + 0.5D, y + 0.5D, z + 0.5D, 2.0F, be.getHp() / Math.max(1F, be.getMaxHp()) < 0.75F);
            }
        }
    }

    /** Inside an explosion caused by a building (explode runs synchronously, Detonate fires within the call). */
    private static boolean inBuildingBlast = false;

    /**
     * v757 (like RoN onBlockBreak / destroy): REAL explosion (particles, sound, fire) but no causer, no terrain damage
     * (Explosion.BlockInteraction NONE) and onBuildingBlast clears the affected entity list so nobody is hurt / knocked back.
     */
    private static void blast(ServerLevel level, double x, double y, double z, float radius, boolean fire) {
        inBuildingBlast = true;
        try {
            level.explode(null, null, null, x, y, z, radius, fire, net.minecraft.world.level.Level.ExplosionInteraction.NONE);
        } finally {
            inBuildingBlast = false;
        }
        // v933: a player reported no explosion when buildings were hit / collapsed: the game's explosion packet may not arrive (or be too small), so send clear particles + sound ourselves
        level.sendParticles(radius >= 2.0F ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.3D, z, 8, 0.4D * radius, 0.3D, 0.4D * radius, 0.02D);
        if (fire) level.sendParticles(ParticleTypes.FLAME, x, y, z, 10, 0.4D * radius, 0.3D, 0.4D * radius, 0.04D);
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.9F + 0.3F * radius, 0.85F + level.random.nextFloat() * 0.3F);
    }

    /** Building explosion: remove all entities (soldiers, items...) from the affected list, like RoN BuildingServerEvents.onExplosion. */
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onBuildingBlast(net.minecraftforge.event.level.ExplosionEvent.Detonate evt) {
        if (inBuildingBlast) {
            evt.getAffectedEntities().clear();
            evt.getAffectedBlocks().clear();
        }
    }

    /** A building with missing blocks or not at full health can be repaired. */
    public static boolean needsRepair(OwnedBlockEntity be) {
        return isBuilding(be) && (!be.lostPos.isEmpty() || be.getHp() < be.getMaxHp() - 0.5F);
    }

    /**
     * v684 (like RoN BuildRepairGoal): one villager repair step: rebuild one lost block (health returns by exactly what that block's loss took), or restore a bit of health if
     * the building is damaged without lost blocks (walls / gates). Free like RoN. Returns true if there is still work.
     */
    public static boolean repairStep(ServerLevel level, OwnedBlockEntity be) {
        if (!needsRepair(be)) return false;
        float max = be.getMaxHp();
        float heal = max * 0.02F;
        while (!be.lostPos.isEmpty()) {
            int i = be.lostPos.size() - 1;
            BlockPos p = be.lostPos.remove(i);
            BlockState st = be.lostState.remove(i);
            if (!level.getBlockState(p).isAir()) continue;                          // another block is there now: skip
            level.setBlock(p, st, 2 | 16);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, 5, 0.25D, 0.25D, 0.25D, 0.03D);
            heal = max / Math.max(1.0F, CRUMBLE_MAX * Math.max(1, be.blockTotal));
            break;
        }
        float hp = Math.min(max, be.getHp() + heal);
        if (be.lostPos.isEmpty() && hp >= max - 0.5F) hp = max;
        be.setHp(hp);
        com.aoe2mod.network.HitboxSync.markDirty(level);
        return needsRepair(be);
    }

    private static boolean crumbly(BlockState st, BlockPos p, BlockPos core) {
        return !st.isAir() && !p.equals(core) && !st.is(Blocks.BEDROCK) && !st.is(Blocks.BARRIER) && !(st.getBlock() instanceof com.aoe2mod.block.OwnedBlock)
                && st.getFluidState().isEmpty();
    }

    private static boolean exposed(ServerLevel level, BlockPos p) {
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            BlockPos n = p.relative(d);
            if (!level.getBlockState(n).isSolidRender(level, n)) return true;
        }
        return false;
    }

    /**
     * A damaged building smokes / burns (RoN style), called every 10 ticks from the core: under 75% health smoke, under 50% fire, under 25% fierce fire and falling debris.
     */
    public static void damageEffects(ServerLevel level, OwnedBlockEntity be) {
        if (!isBuilding(be)) return;
        float max = be.getMaxHp(), hp = be.getHp();
        float r = hp / Math.max(1.0F, max);
        if (r >= 0.75F) return;
        AABB box = be.hitbox();
        if (box == null) return;
        int n = r < 0.25F ? 4 : r < 0.5F ? 3 : 2;
        for (int i = 0; i < n; i++) {
            double x = box.minX + level.random.nextDouble() * box.getXsize();
            double z = box.minZ + level.random.nextDouble() * box.getZsize();
            double y = box.minY + box.getYsize() * (0.35D + level.random.nextDouble() * 0.6D);
            level.sendParticles(r < 0.5F ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 1, 0.1D, 0.3D, 0.1D, 0.01D);
            if (r < 0.5F) level.sendParticles(ParticleTypes.FLAME, x, y - 0.3D, z, r < 0.25F ? 3 : 1, 0.2D, 0.15D, 0.2D, 0.01D);
            if (r < 0.25F && level.random.nextInt(3) == 0) level.sendParticles(ParticleTypes.LAVA, x, y, z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        if (r < 0.5F && level.random.nextInt(8) == 0) level.playSound(null, be.getBlockPos(), SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
    }

    /** Explosive hit at `pos` with radius `radius`: damages every enemy building whose hitbox touches the area. */
    public static boolean damageAt(ServerLevel level, Vec3 pos, double radius, float amount, @Nullable UUID attackerOwner) {
        return damageAt(level, pos, radius, amount, attackerOwner, Hit.SIEGE);
    }

    /** Returns true if the hit struck at least one enemy building. v956: debris / explosion bursts from the face the shell hit (before, always from the building's middle). */
    public static boolean damageAt(ServerLevel level, Vec3 pos, double radius, float amount, @Nullable UUID attackerOwner, Hit kind) {
        boolean any = false;
        for (OwnedBlockEntity be : AreaRegistry.all(level)) {
            if (!isBuilding(be) || !isEnemy(level, attackerOwner, be)) continue;
            AABB b = be.hitbox();
            if (b != null && b.inflate(radius).contains(pos)) { damage(level, be, amount, attackerOwner, pos, kind); any = true; }
        }
        return any;
    }

    /** v956: a certain (not random) explosion where a siege shell hits a building. */
    public static void siegeBlast(ServerLevel level, Vec3 p, float radius) { blast(level, p.x, p.y, p.z, radius, true); }

    /** Building collapse: clear every block in the footprint (no item drops), explosion effect, then remove the core (free housing, remove hitbox). */
    public static void collapse(ServerLevel level, OwnedBlockEntity be) {
        com.aoe2mod.building.Garrison.releaseAll(level, be);                 // garrisoned soldiers come out before the building collapses
        be.refundQueue();                                                    // v805 (RoN): refund the queue
        AABB box = be.hitbox();
        BlockPos core = be.getBlockPos();
        UUID owner = be.getOwner();
        Building b = be.getBuilding();
        if (box != null) {
            BlockState air = Blocks.AIR.defaultBlockState();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            int blasts = 0;
            for (int x = (int) Math.floor(box.minX); x < box.maxX; x++) {
                for (int y = (int) Math.floor(box.minY); y < box.maxY; y++) {
                    for (int z = (int) Math.floor(box.minZ); z < box.maxZ; z++) {
                        p.set(x, y, z);
                        BlockState st = level.getBlockState(p);
                        if (st.isAir() || st.is(Blocks.BEDROCK) || p.equals(core)) continue;
                        if (blasts < 6 && (x & 1) == 0 && (z & 1) == 1 && level.random.nextInt(18) == 0) {      // v756 like RoN: explosions spread over the frame (x even, z odd)
                            blast(level, x + 0.5D, y + 0.5D, z + 0.5D, 1.0F, false);
                            blasts++;
                        }
                        if (level.random.nextInt(14) == 0) {
                            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x + 0.5D, y + 0.5D, z + 0.5D, 4, 0.3D, 0.3D, 0.3D, 0.1D);
                        }
                        level.setBlock(p, air, 2 | 16);
                    }
                }
            }
            Vec3 c = box.getCenter();
            for (int k = 0; k < 10; k++)                                                   // v933: explosions spread evenly over the building (the scan above clusters toward small x)
                blast(level, box.minX + level.random.nextDouble() * box.getXsize(), box.minY + 1.0D + level.random.nextDouble() * Math.max(1.0D, box.getYsize() - 2.0D),
                        box.minZ + level.random.nextDouble() * box.getZsize(), 1.0F + level.random.nextInt(2), false);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, box.minY + 2.0D, c.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.POOF, c.x, box.minY + 1.0D, c.z, 40, box.getXsize() * 0.3D, 1.0D, box.getZsize() * 0.3D, 0.05D);
            level.playSound(null, core, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 2.0F, 0.6F);
        }
        level.setBlock(core, Blocks.AIR.defaultBlockState(), 3);                 // OwnedBlock.onRemove: free housing, remove leftover barriers, tell the client
        ServerPlayer sp = owner == null || b == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        if (sp != null) {
            sp.displayClientMessage(Component.translatable("message.aoe2.building.destroyed", BuildingNames.of(b.id, com.aoe2mod.civ.CivData.getCiv(sp) == null ? "" : com.aoe2mod.civ.CivData.getCiv(sp).id)), false);
        }
    }
}
