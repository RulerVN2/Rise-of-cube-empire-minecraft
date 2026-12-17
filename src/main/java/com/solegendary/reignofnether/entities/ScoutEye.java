package com.solegendary.reignofnether.entities;

import com.solegendary.reignofnether.alliance.AlliancesClient;
import com.solegendary.reignofnether.alliance.AlliancesServerEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.monsters.AbstractTotem;
import com.solegendary.reignofnether.util.MiscUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** ROCE (Nether): Scout Eye, planted by the Piglin Doctor. Gives its owner sight in a radius of 12 blocks for 2 minutes.
 *  It can be destroyed (8 HP). Enemies only see it when a unit walks within 4 blocks; the owner and allies always see it (ghostly). */
public class ScoutEye extends AbstractTotem {
    public static final int LIFETIME_SECONDS = 120;
    public static final int SIGHT_BLOCKS = 12;
    public static final float REVEAL_RANGE = 4f;
    public static final float MAX_HEALTH_EYE = 8f;
    public static final int MAX_PER_PLAYER = 3;

    private static final EntityDataAccessor<Boolean> HIDDEN = SynchedEntityData.defineId(ScoutEye.class, EntityDataSerializers.BOOLEAN);

    public ScoutEye(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        this.lifeTimeTicks = LIFETIME_SECONDS * 20;
        this.auraDurationTicks = 130;
    }

    public static AttributeSupplier.Builder createEyeAttributes() {
        return AbstractTotem.createAttributes().add(Attributes.MAX_HEALTH, MAX_HEALTH_EYE);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HIDDEN, true);
    }

    public boolean isHiddenFromEnemies() { return this.entityData.get(HIDDEN); }

    @Override public int getSightRange() { return SIGHT_BLOCKS; }

    /** Enemies see the eye only while `HIDDEN` is false; its owner and allies always do. */
    @Override
    public boolean isInvisibleTo(Player player) {
        if (!isInvisible()) return false;
        String name = player.getName().getString();
        boolean friend = level().isClientSide() ? AlliancesClient.isAlliedOrOwned(name, getOwnerName())
                                                 : AlliancesServerEvents.isAlliedOrOwned(name, getOwnerName());
        return !friend;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isDeadOrDying()) return;
        if (tickCount % 5 == 0) {
            boolean enemyNear = false;
            for (Mob mob : MiscUtil.getEntitiesWithinRange(position(), REVEAL_RANGE, Mob.class, level())) {
                if (mob instanceof Unit u && !(mob instanceof AbstractTotem) && mob.isAlive()
                        && !AlliancesServerEvents.isAlliedOrOwned(u.getOwnerName(), getOwnerName())) { enemyNear = true; break; }
            }
            this.entityData.set(HIDDEN, !enemyNear);
            this.setInvisible(!enemyNear);
        }
    }
}
