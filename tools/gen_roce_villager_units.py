#!/usr/bin/env python3
"""ROCE: generate Villager faction soldiers based on RoceVillagerSoldier (RoN's Militia body) and register everywhere needed.
Rerunnable (each step inserts only if missing; Unit / Prod classes always rewritten from the UNITS table below).
Use: python3 tools/gen_roce_villager_units.py
Stats (health, speed, damage, attack rate, range, armour, price) from legacy/src/main/java/com/aoe2mod/unit/Balance.java:
  attack rate = 20 / cd (ticks); armour = armorPoints (LIGHT/UNARMORED 0, MEDIUM 2, HEAVY 6, FORTIFIED 10, +2 per point);
  ranged resistance = HEAVY 0.15, FORTIFIED 0.30; price = (0 food, wood, gold -> RoN's ore slot, seconds, population)."""
import os, re

R = 'src/main/java/com/solegendary/reignofnether/'
LANG = 'src/main/resources/assets/reignofnether/lang/en_us.json'


def arm(kind, pts):
    return {'L': 0, 'U': 0, 'M': 2, 'H': 6, 'F': 10}[kind] + 2 * pts


def rres(kind):
    return {'H': 0.15, 'F': 0.30}.get(kind, 0.0)


# name, entity id, display, profession, ranged, main, off, hp, speed, dmg, cd, range, armKind, armPts, food, gold, wood, pop, sec,
# building icon, extra body, requirement (Buildings.X or None), siege building damage (None = cannot shell), size (w,h) or None
U = []


def unit(**k):
    U.append(k)


unit(cls='Swordman', id='swordman', name='Swordman', prof='WEAPONSMITH', ranged=False, main='Items.IRON_SWORD', off='Items.SHIELD',
     hp=30, speed=0.27, dmg=2.4, cd=27, range=0, ak='H', ap=2, food=80, gold=20, wood=20, pop=2, sec=20,
     icon='textures/mobheads/roce_swordman.png', req=None,
     tip1='Villager heavy infantry with sword and plate.', tip2='Holds the line and cuts down lightly protected troops.')
unit(cls='Ashigaru', id='ashigaru', name='Musketeer', prof='FLETCHER', ranged=True, main='ItemRegistrar.MUSKET.get()', off=None,
     hp=32, speed=0.27, dmg=4.0, cd=30, range=20, ak='M', ap=0, food=60, gold=80, wood=45, pop=3, sec=26,
     icon='textures/mobheads/roce_musketeer.png', req='BLACKSMITH',
     tip1='Musket infantry: slow, hard-hitting pierce shot.', tip2='Requires a Blacksmith.',
     shot='musket')
unit(cls='FieldMedic', id='field_medic', name='Field Medic', prof='CLERIC', ranged=False, main='Items.GOLDEN_CARROT', off=None,
     hp=22, speed=0.25, dmg=1.6, cd=40, range=0, ak='U', ap=0, food=40, gold=50, wood=10, pop=2, sec=28,
     icon='textures/mobheads/roce_field_medic.png', req='LIBRARY',
     tip1='Support unit: heals wounded allies nearby. Weak attack that still hurts heavy armor.', tip2='Requires an Academy.',
     extra='medic')
unit(cls='Knight', id='knight', name='Knight', prof='ARMORER', ranged=False, main='Items.IRON_SWORD', off='Items.SHIELD',
     hp=46, speed=0.32, dmg=4.6, cd=28, range=0, ak='H', ap=4, food=75, gold=80, wood=60, pop=4, sec=30,
     icon='textures/mobheads/roce_knight.png', req='CASTLE',
     tip1='Villager Knight: fast, heavily armored rider. Best Villager unit for breaking ranged lines.', tip2='Requires a Castle.',
     extra='horse')
unit(cls='Wizard', id='wizard', name='Wizard', prof=None, ranged=True, main='ItemRegistrar.WIZARD_STAFF.get()', off=None,
     hp=28, speed=0.26, dmg=3.2, cd=50, range=20, ak='U', ap=0, food=35, gold=70, wood=40, pop=3, sec=32,
     icon='textures/mobheads/roce_wizard.png', req=None,
     tip1='Villager spellcaster: throws fire bolts from range that set targets ablaze.',
     tip2='Every 2 seconds cleanses harmful effects from itself and allies within 7 blocks. Frail.',
     shot='firebolt', extra='dispel', size=(0.65, 2.2))
unit(cls='RocketSoldier', id='rocket_soldier', name='Rocket Soldier', prof='TOOLSMITH', ranged=True, main='ItemRegistrar.ROCKET_LAUNCHER.get()', off=None,
     hp=22, speed=0.26, dmg=7.5, cd=70, range=26, ak='M', ap=0, food=45, gold=70, wood=80, pop=3, sec=30,
     icon='textures/mobheads/roce_rocket_soldier.png', req=None,
     tip1='Rocket Soldier: slow siege rockets with very high damage, good against buildings.', tip2='',
     shot='rocket', siege=7.5)
unit(cls='BombardCannon', id='bombard_cannon', name='Cannon', prof=None, ranged=True, main='ItemRegistrar.HAND_BOMBARD.get()', off=None,
     hp=44, speed=0.20, dmg=12.0, cd=90, range=28, ak='F', ap=2, food=0, gold=145, wood=70, pop=3, sec=45,
     icon='textures/mobheads/roce_cannon.png', req='CASTLE',
     tip1='Villager Cannon: long-range shot that crushes buildings and siege.', tip2='Requires a Castle.',
     shot='cannonball', siege=12.0, size=(1.5, 1.4))
unit(cls='BoomhandGunner', id='boomhand_gunner', name='Boomhand Gunner', prof=None, ranged=True, main='ItemRegistrar.HAND_BOMBARD.get()', off=None,
     hp=42, speed=0.27, dmg=2.3, cd=90, range=10, ak='H', ap=1, food=60, gold=150, wood=110, pop=4, sec=45,
     icon='textures/mobheads/roce_boomhand_gunner.png', req=None, limit=3,
     tip1='A guild blacksmith with a hand-held bombard: close up it fires five fire charges that set the target alight.',
     tip2='Shells buildings from mid range. Limited to 3 at a time.',
     shot='burst', siege=10.0, size=(1.0, 2.6))

SHOTS = {
    'musket': '''
    @Override
    public void performUnitRangedAttack(LivingEntity pTarget, float velocity) {
        super.performUnitRangedAttack(pTarget, velocity);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 0.6F, 1.6F);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.SMOKE, getX(), getEyeY() - 0.2, getZ(), 6, 0.15, 0.1, 0.15, 0.01);
    }
''',
    'firebolt': '''
    @Override
    public void performUnitRangedAttack(LivingEntity pTarget, float velocity) {
        double x = pTarget.getX() - this.getX();
        double y = pTarget.getY(0.5) - this.getY(0.5);
        double z = pTarget.getZ() - this.getZ();
        BlazeUnitFireball fireball = new BlazeUnitFireball(this.level(), this, x, y, z, false);
        fireball.setPos(fireball.getX(), this.getY(0.5) + 0.5, fireball.getZ());
        this.playSound(SoundEvents.BLAZE_SHOOT, 2.0F, 1.2F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        this.level().addFreshEntity(fireball);
        if (!level().isClientSide() && pTarget instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }
''',
    'rocket': '''
    @Override
    public void performUnitRangedAttack(LivingEntity pTarget, float velocity) {
        shootShell(pTarget.getX(), pTarget.getY(0.4), pTarget.getZ(), new ItemStack(Items.FIREWORK_ROCKET), 1.0F);
        if (!level().isClientSide() && pTarget instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) {
        shootShell(x, y, z, new ItemStack(Items.FIREWORK_ROCKET), 1.0F);
    }
''',
    'cannonball': '''
    @Override
    public void performUnitRangedAttack(LivingEntity pTarget, float velocity) {
        shootShell(pTarget.getX(), pTarget.getY(0.4), pTarget.getZ(), new ItemStack(ItemRegistrar.CANNONBALL.get()), 2.0F);
        if (!level().isClientSide() && pTarget instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) {
        shootShell(x, y, z, new ItemStack(ItemRegistrar.CANNONBALL.get()), 2.0F);
    }
''',
    'burst': '''
    // 5 fire charges in a spread (damage per pellet = attack damage), like the old mod's Boomhand blast
    @Override
    public void performUnitRangedAttack(LivingEntity pTarget, float velocity) {
        double x = pTarget.getX() - this.getX();
        double y = pTarget.getY(0.5) - this.getY(0.5);
        double z = pTarget.getZ() - this.getZ();
        for (int i = 0; i < 5; i++) {
            BlazeUnitFireball fireball = new BlazeUnitFireball(this.level(), this,
                    this.getRandom().triangle(x, 1.2), y, this.getRandom().triangle(z, 1.2), false);
            fireball.setPos(fireball.getX(), this.getY(0.5) + 0.4, fireball.getZ());
            this.level().addFreshEntity(fireball);
        }
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.3F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (!level().isClientSide() && pTarget instanceof Unit unit)
            FogOfWarClientboundPacket.revealRangedUnit(unit.getOwnerName(), this.getId());
    }

    @Override
    public void performUnitRangedAttack(double x, double y, double z, float velocity) {
        shootShell(x, y, z, new ItemStack(Items.FIRE_CHARGE), 1.5F);
    }
''',
}

SHELL = '''
    private void shootShell(double tx, double ty, double tz, ItemStack look, float radius) {
        if (level().isClientSide()) return;
        RoceShell shell = new RoceShell(level(), this, look, radius);
        shell.setPos(getX(), getEyeY() - 0.1, getZ());
        double dx = tx - shell.getX(), dy = ty - shell.getY(), dz = tz - shell.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        shell.shoot(dx, dy + flat * 0.16, dz, 1.6F, 1.0F);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 0.8F, 1.5F);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getEyeY(), getZ(), 4, 0.2, 0.1, 0.2, 0.01);
        level().addFreshEntity(shell);
    }

    @Override public float getBuildingDamage() { return %sf; }
'''

EXTRA = {
    'medic': '''
    // heals the most wounded friendly unit within 6 blocks by 1.5 HP every second (old mod: MonkHealGoal); does not take over movement
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isAlive() && tickCount % 20 == 0) {
            LivingEntity best = null;
            for (LivingEntity le : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.0),
                    e -> e != this && e.isAlive() && e.getHealth() < e.getMaxHealth() && e instanceof Unit u
                            && UnitServerEvents.getUnitToEntityRelationship(this, e) == Relationship.FRIENDLY)) {
                if (best == null || le.getHealth() / le.getMaxHealth() < best.getHealth() / best.getMaxHealth())
                    best = le;
            }
            if (best != null && level() instanceof ServerLevel sl) {
                best.heal(1.5F);
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, best.getX(), best.getY() + best.getBbHeight() * 0.6, best.getZ(), 4, 0.3, 0.4, 0.3, 0.0);
                if (tickCount % 60 == 0)
                    sl.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.6F, 1.2F);
            }
        }
    }
''',
    'dispel': '''
    // every 2 seconds cleanses harmful effects and fire from itself and friendly units within 7 blocks (old mod: wizardDispel)
    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isAlive() && tickCount % 40 == 5) {
            int cleaned = 0;
            for (LivingEntity m : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7.0),
                    x -> x.isAlive() && (x == this || (x instanceof Unit && UnitServerEvents.getUnitToEntityRelationship(this, x) == Relationship.FRIENDLY)))) {
                boolean fixed = m.isOnFire();
                for (MobEffectInstance e : new ArrayList<>(m.getActiveEffects())) {
                    if (e.getEffect().getCategory() == MobEffectCategory.HARMFUL) { m.removeEffect(e.getEffect()); fixed = true; }
                }
                if (fixed) {
                    m.clearFire();
                    cleaned++;
                    if (level() instanceof ServerLevel sl)
                        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 6, 0.3, 0.4, 0.3, 0.0);
                }
            }
            if (cleaned > 0) playSound(SoundEvents.EVOKER_CAST_SPELL, 0.5F, 1.4F);
        }
    }
''',
    'horse': '''
    // rides a saddled, iron-armoured horse spawned with it (old mod: AoeUnitEntity.spawnMount). The rider is the RoN unit:
    // a Mob passenger uses its vehicle's navigation, so RoN's move / attack goals drive the horse. The horse cannot be hurt
    // and is removed with its rider.
    private boolean horseSpawned = false;

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && isAlive() && !horseSpawned && tickCount > 1) {
            horseSpawned = true;
            if (getVehicle() == null) spawnHorse();
        }
    }

    private void spawnHorse() {
        Horse horse = EntityType.HORSE.create(level());
        if (horse == null) return;
        horse.moveTo(getX(), getY(), getZ(), getYRot(), 0.0F);
        horse.setTamed(true);
        horse.setInvulnerable(true);
        AttributeInstance spd = horse.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(movementSpeed * 1.05);
        AttributeInstance fr = horse.getAttribute(Attributes.FOLLOW_RANGE);
        if (fr != null) fr.setBaseValue(64.0);
        CompoundTag ht = horse.saveWithoutId(new CompoundTag());
        ht.putInt("Variant", getRandom().nextInt(7) | (getRandom().nextInt(5) << 8));
        ht.put("SaddleItem", new ItemStack(Items.SADDLE).save(new CompoundTag()));
        ht.put("ArmorItem", new ItemStack(Items.IRON_HORSE_ARMOR).save(new CompoundTag()));
        horse.load(ht);
        horse.setPersistenceRequired();
        horse.getPersistentData().putBoolean("roce_mount", true);
        level().addFreshEntity(horse);
        this.startRiding(horse, true);
    }

    @Override
    public void remove(net.minecraft.world.entity.Entity.RemovalReason reason) {
        if (!level().isClientSide() && getVehicle() instanceof Horse horse && horse.getPersistentData().getBoolean("roce_mount"))
            horse.discard();
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("roceHorseSpawned", horseSpawned);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        horseSpawned = tag.getBoolean("roceHorseSpawned");
    }
''',
}

UNIT_TPL = '''package com.solegendary.reignofnether.unit.units.villagers;

import com.solegendary.reignofnether.entities.BlazeUnitFireball;
import com.solegendary.reignofnether.entities.RoceShell;
import com.solegendary.reignofnether.fogofwar.FogOfWarClientboundPacket;
import com.solegendary.reignofnether.registrars.ItemRegistrar;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.Relationship;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.RoceSiegeUnit;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

/** ROCE (Villager): %(name)s. Generated by tools/gen_roce_villager_units.py; stats from the old mod's Balance table. */
public class %(cls)sUnit extends RoceVillagerSoldier%(impl)s {

    final static public float maxHealth = %(hp)sf;
    final static public float movementSpeed = %(speed)sf;
    final static public float attackDamage = %(dmg)sf;
    final static public float attacksPerSecond = %(aps)sf;
    final static public float attackRange = %(range)sf;
    final static public float armorValue = %(armor)sf;
    final static public float rangedDamageResist = %(rres)sf;

    public %(cls)sUnit(EntityType<? extends Vindicator> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return roceAttributes(maxHealth, movementSpeed, attackDamage, attacksPerSecond, attackRange, armorValue, rangedDamageResist);
    }

    @Override protected VillagerProfession profession() { return %(prof)s; }
    @Override protected boolean ranged() { return %(ranged)s; }
    @Override protected ItemStack mainHandItem() { return new ItemStack(%(main)s); }
    @Override protected ItemStack offHandItem() { return %(off)s; }
    @Override protected float roceDamage() { return attackDamage; }
    @Override protected float roceAttacksPerSecond() { return attacksPerSecond; }
    @Override protected float roceSpeed() { return movementSpeed; }
    @Override protected float roceArmor() { return armorValue; }
    @Override protected boolean canShellBuildings() { return %(siegeb)s; }
    @Override public ResourceCost getCost() { return ResourceCosts.%(UP)s; }
%(body)s}
'''

PROD_TPL = '''package com.solegendary.reignofnether.unit.units.villagers;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.building.BuildingClientEvents;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.building.BuildingServerEvents;
import com.solegendary.reignofnether.building.Buildings;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.building.production.ActiveProduction;
import com.solegendary.reignofnether.building.production.IUnitProductionItem;
import com.solegendary.reignofnether.building.production.ProductionItem;
import com.solegendary.reignofnether.building.production.StartProductionButton;
import com.solegendary.reignofnether.building.production.StopProductionButton;
import com.solegendary.reignofnether.hud.buttons.UnitSpawnButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.unit.UnitServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Villager): production item for the %(name)s. Generated by tools/gen_roce_villager_units.py. */
public class %(cls)sProd extends ProductionItem implements IUnitProductionItem {

    public final static String itemName = "%(name)s";
    public final static ResourceCost cost = ResourceCosts.%(UP)s;
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "%(icon)s");

    public %(cls)sProd() {
        super(cost);
        this.onComplete = (Level level, ProductionPlacement placement) -> {
            if (!level.isClientSide())
                placement.produceUnit((ServerLevel) level, EntityRegistrar.%(UP)s_UNIT.get(), placement.ownerName, true);
        };
    }

    public String getItemName() {
        return %(cls)sProd.itemName;
    }
%(limit)s
    private List<FormattedCharSequence> tooltip(boolean withCost) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(Component.translatable("entity.reignofnether.%(id)s_unit").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText());
        if (withCost) {
            lines.add(ResourceCosts.getFormattedCost(cost));
            lines.add(ResourceCosts.getFormattedPopAndTime(cost));
        } else {
            lines.add(FormattedCharSequence.EMPTY);
        }
        lines.add(fcs(""));
        lines.add(Component.translatable("entity.reignofnether.%(id)s_unit.tooltip1").getVisualOrderText());
        lines.add(Component.translatable("entity.reignofnether.%(id)s_unit.tooltip2").getVisualOrderText());
        return lines;
    }

    public UnitSpawnButton getPlaceButton() {
        return new UnitSpawnButton(itemName, ICON, tooltip(false));
    }

    public StartProductionButton getStartButton(ProductionPlacement prodBuilding, Keybinding hotkey) {
        return new StartProductionButton(
            %(cls)sProd.itemName,
            ICON,
            hotkey,
            () -> false,
            () -> %(enabled)s,
            tooltip(true),
            this
        );
    }

    public StopProductionButton getCancelButton(ProductionPlacement prodBuilding, boolean first) {
        return new StopProductionButton(%(cls)sProd.itemName, ICON, prodBuilding, this, first);
    }
}
'''

LIMIT = '''
    public static final int MAX_OWNED = %(n)d;

    // old mod: TrainRecipe.maxAlive (alive + queued)
    @Override
    @Nullable
    public String getProduceErrorMsg(ProductionPlacement pp) {
        if (pp.level.isClientSide()) return null;
        int count = 0;
        for (LivingEntity le : UnitServerEvents.getAllUnits())
            if (le.getType() == EntityRegistrar.%(UP)s_UNIT.get() && le instanceof Unit u && u.getOwnerName().equals(pp.ownerName))
                count++;
        for (BuildingPlacement b : BuildingServerEvents.getBuildings())
            if (b instanceof ProductionPlacement p && p.ownerName.equals(pp.ownerName))
                for (ActiveProduction ap : p.productionQueue)
                    if (ap.item == this) count++;
        return count >= MAX_OWNED ? "hud.reignofnether.error.roce_unit_limit" : null;
    }
'''


def up(cls):
    return re.sub(r'(?<!^)(?=[A-Z])', '_', cls).upper()


def rd(p): return open(R + p, encoding='utf-8').read()
def wr(p, s): open(R + p, 'w', encoding='utf-8').write(s)


def ins_after(p, anchor, text, once_check):
    s = rd(p)
    if once_check in s: return
    i = s.index(anchor); j = s.index('\n', i) + 1
    wr(p, s[:j] + text + s[j:])


def fmt(v): return '%g' % v


lang_add = {}
for u in U:
    cls, UP = u['cls'], up(u['cls'])
    siege = u.get('siege')
    shot = u.get('shot')
    body = ''
    if shot: body += SHOTS[shot]
    if siege is not None: body += SHELL % siege
    if u.get('extra'): body += EXTRA[u['extra']]
    d = dict(cls=cls, name=u['name'], UP=UP, id=u['id'], hp=fmt(u['hp']), speed=fmt(u['speed']), dmg=fmt(u['dmg']),
             aps=fmt(round(20.0 / u['cd'], 3)), range=fmt(u['range'] or 2), armor=fmt(arm(u['ak'], u['ap'])), rres=fmt(rres(u['ak'])),
             prof='VillagerProfession.' + u['prof'] if u['prof'] else 'null', ranged='true' if u['ranged'] else 'false',
             main=u['main'], off='new ItemStack(%s)' % u['off'] if u['off'] else 'ItemStack.EMPTY',
             siegeb='true' if siege is not None else 'false', impl=' implements RoceSiegeUnit' if siege is not None else '', body=body,
             icon=u['icon'])
    wr(f'unit/units/villagers/{cls}Unit.java', UNIT_TPL % d)
    d['enabled'] = ('BuildingClientEvents.hasFinishedBuilding(Buildings.%s) || ResearchClient.hasCheat("modifythephasevariance")' % u['req']) if u['req'] else 'true'
    d['limit'] = LIMIT % dict(n=u['limit'], UP=UP) if u.get('limit') else ''
    wr(f'unit/units/villagers/{cls}Prod.java', PROD_TPL % d)
    # entity type
    w, h = u.get('size') or (None, None)
    size = ('%sF, %sF' % (w, h)) if w else 'EntityType.VINDICATOR.getWidth(), EntityType.VINDICATOR.getHeight()'
    s = rd('registrars/EntityRegistrar.java')
    reg = re.search(r'    public static final RegistryObject<EntityType<%sUnit>> %s_UNIT = .*?build\([^;]*;\n' % (cls, UP), s, re.S)
    new = ('    public static final RegistryObject<EntityType<%sUnit>> %s_UNIT = ENTITIES.register("%s_unit",\n'
           '            () -> EntityType.Builder.of(%sUnit::new, MobCategory.CREATURE)\n'
           '                    .sized(%s)\n'
           '                    .clientTrackingRange(UNIT_CLIENT_TRACKING_RANGE)\n'
           '                    .build(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "%s_unit").toString()));\n') % (cls, UP, u['id'], cls, size, u['id'])
    if reg: s = s.replace(reg.group(0), new)
    else:
        a = '    public static final RegistryObject<EntityType<MilitiaUnit>> MILITIA_UNIT'
        s = s.replace(a, new + '\n' + a, 1)
    if f'case {cls}Prod.itemName' not in s:
        a = '            case "Militia" -> EntityRegistrar.MILITIA_UNIT.get();\n'
        s = s.replace(a, a + f'            case {cls}Prod.itemName -> EntityRegistrar.{UP}_UNIT.get();\n', 1)
    wr('registrars/EntityRegistrar.java', s)
    ins_after('CommonModEvents.java', 'evt.put(EntityRegistrar.MILITIA_UNIT.get()', f'        evt.put(EntityRegistrar.{UP}_UNIT.get(), {cls}Unit.createAttributes().build());\n', f'EntityRegistrar.{UP}_UNIT.get(), {cls}Unit')
    # renderer: villager body (Militia renderer) unless a custom one is registered by hand (Wizard, Cannon, Boomhand)
    s = rd('ClientModEvents.java')
    s = re.sub(r'        evt\.registerEntityRenderer\(EntityRegistrar\.%s_UNIT\.get\(\), [A-Za-z]+UnitRenderer::new\);\n' % UP, '', s)
    if f'EntityRegistrar.{UP}_UNIT.get()' not in s:
        a = '        evt.registerEntityRenderer(EntityRegistrar.MILITIA_UNIT.get(), VillagerUnitRenderer::new);\n'
        rend = {'Wizard': 'ctx -> new RoceBbRenderer<>(ctx, new RoceBbModel<>("wizard", RoceBbModel.Kind.WIZARD), "wizard", 0.82F, 0.6F, false)',
                'BoomhandGunner': 'ctx -> new RoceBbRenderer<>(ctx, new RoceBbModel<>("boomhand_gunner", RoceBbModel.Kind.BOOMHAND), "boomhand_gunner", 1.7F, 0.9F, true)',
                'BombardCannon': 'RoceCannonRenderer::new'}.get(cls, 'VillagerUnitRenderer::new')
        s = s.replace(a, a + f'        evt.registerEntityRenderer(EntityRegistrar.{UP}_UNIT.get(), {rend});\n', 1)
    wr('ClientModEvents.java', s)
    # cost (food, wood, gold -> ore, seconds, pop)
    ins_after('resources/ResourceCosts.java', 'public static final ResourceCost MILITIA = ', f'    public static final ResourceCost {UP} = new ResourceCost(ID, "{UP}");\n', f'ResourceCost {UP} =')
    ins_after('resources/ResourceCosts.java', 'MILITIA.bakeValues(', f'        {UP}.bakeValues(ReignOfNetherCommonConfigs.UnitCosts.{UP});\n', f'{UP}.bakeValues')
    ins_after('config/ReignOfNetherCommonConfigs.java', 'UnitCosts.MILITIA.define(BUILDER);', f'        UnitCosts.{UP}.define(BUILDER);\n', f'UnitCosts.{UP}.define')
    s = rd('config/ReignOfNetherCommonConfigs.java')
    line = f'        public static final ResourceCostConfigEntry {UP} = ResourceCostConfigEntry.Unit({u["food"]},{u["wood"]},{u["gold"]},{u["sec"]},{u["pop"]}, ResourceCosts.{UP}, "{u["name"]} Config");\n'
    pat = r'        public static final ResourceCostConfigEntry %s = .*\n' % UP
    if re.search(pat, s):
        s2 = re.sub(pat, line, s, count=1)
    else:
        a = s.index('        public static final ResourceCostConfigEntry MILITIA = ')
        s2 = s[:a] + line + s[a:]
    wr('config/ReignOfNetherCommonConfigs.java', s2)
    ins_after('building/production/ProductionItems.java', 'public static final MilitiaProd MILITIA = ', f'    public static final {cls}Prod {UP} = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "{u["id"]}"), new {cls}Prod());\n', f'{cls}Prod {UP} =')
    ins_after('building/production/ProductionItems.java', '        MILITIA,\n', f'        {UP},\n', f'        {UP},\n')
    ins_after('faction/Factions.java', 'registerEntity(VILLAGERS, EntityRegistrar.MILITIA_UNIT.get()', f'\t\tregisterEntity(VILLAGERS, EntityRegistrar.{UP}_UNIT.get(), ProductionItems.{UP});\n', f'EntityRegistrar.{UP}_UNIT.get()')
    lang_add[f'entity.reignofnether.{u["id"]}_unit'] = u['name']
    lang_add[f'entity.reignofnether.{u["id"]}_unit.tooltip1'] = u['tip1']
    lang_add[f'entity.reignofnether.{u["id"]}_unit.tooltip2'] = u['tip2']
    old_r = R + f'unit/modelling/renderers/{cls}UnitRenderer.java'
    if os.path.exists(old_r): os.remove(old_r)

lang_add['hud.reignofnether.error.roce_unit_limit'] = 'You already have the maximum number of this unit.'
# lang: replace or add each key
s = open(LANG, encoding='utf-8').read()
import json
for k, v in lang_add.items():
    vv = json.dumps(v, ensure_ascii=False)
    pat = re.compile(r'^    "%s": .*?,?$' % re.escape(k), re.M)
    if pat.search(s):
        s = pat.sub(lambda m: '    "%s": %s%s' % (k, vv, ',' if m.group(0).rstrip().endswith(',') else ''), s, 1)
    else:
        i = s.rindex('}')
        j = s.rstrip()[:i].rstrip()
        s = j + ',\n    "%s": %s\n}\n' % (k, vv)
open(LANG, 'w', encoding='utf-8').write(s)
json.loads(s)
print('ok', len(U))
