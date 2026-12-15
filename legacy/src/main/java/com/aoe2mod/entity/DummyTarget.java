package com.aoe2mod.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/**
 * Dummy Target: bia tập để thử hiệu ứng lính / tháp / công thành khi test một mình. Tính là kẻ địch (Enemy) của mọi lính và công trình
 * của người chơi, đứng im, không đánh trả, không đẩy lùi, máu rất lớn và tự hồi đầy sau 5 giây không bị đánh. Tên hiện sát thương của đòn vừa trúng.
 */
public class DummyTarget extends Mob implements Enemy {
    private static final int RESET_TICKS = 100;
    private int sinceHit = RESET_TICKS;

    public DummyTarget(EntityType<? extends DummyTarget> type, Level level) {
        super(type, level);
        this.noCulling = true;   // không bị cắt theo khối nhìn (camera RTS làm đơn vị nhấp nháy lúc mất lúc có)
        setPersistenceRequired();
        setCustomName(Component.translatable("entity.aoe2.dummy_target"));
        setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2000.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 0.0D);
    }

    @Override protected void registerGoals() {}
    @Override public boolean isPushable() { return false; }
    @Override public boolean removeWhenFarAway(double dist) { return false; }
    @Override public void knockback(double strength, double dx, double dz) {}

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        float before = getHealth();
        super.actuallyHurt(source, amount);
        float dealt = before - getHealth();
        sinceHit = 0;
        setCustomName(Component.literal(String.format("-%.1f", dealt)));
        this.invulnerableTime = 0;                                            // mọi đòn đều tính, kể cả đòn dồn dập
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        if (sinceHit < RESET_TICKS && ++sinceHit == RESET_TICKS) setHealth(getMaxHealth());
        if (sinceHit >= RESET_TICKS && tickCount % 4 == 0) {                     // không có đòn nào trong 5 giây: hiện trạng thái (bom khói) hoặc tên mặc định
            var smoke = getEffect(com.aoe2mod.registry.ModEffects.SMOKED.get());
            setCustomName(smoke != null ? Component.translatable("entity.aoe2.dummy_target.smoked", String.format("%.1f", smoke.getDuration() / 20.0F))
                    : Component.translatable("entity.aoe2.dummy_target"));
        }
    }
}
