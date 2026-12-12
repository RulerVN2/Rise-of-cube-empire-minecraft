package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Mô hình người cho lính. Cung thủ giương cung khi giao chiến; chuyển giữa tư thế nghỉ và tư thế bắn mượt (AnimBlend)
 * thay vì giật ngay. Đi bộ có lắc vai nhẹ; lính cận chiến khi giao chiến hơi chùng người, giơ vũ khí sẵn sàng.
 */
public class AoeUnitModel extends HumanoidModel<AoeUnitEntity> {
    public AoeUnitModel(ModelPart root) {
        super(root);
    }

    private ArmPose restRight = ArmPose.EMPTY;

    /** Chiều vung đang dùng và tiến độ đòn gần nhất của từng lính (phía client): [tiến độ đòn trước, chiều vung]. */
    private static final java.util.Map<AoeUnitEntity, float[]> SWING = new java.util.WeakHashMap<>();

    private static float ease(float k) {
        float c = Mth.clamp(k, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    /** Tư thế đòn: sword = quét ngang (dir đổi chiều mỗi đòn), heavy = bổ từ trên xuống, spear = đâm thẳng; t = tiến độ 0..1. */
    private void meleeSwing(String kind, float dir, float t) {
        this.leftArm.xRot = -0.5F;
        this.leftArm.yRot = 0.2F;
        this.leftArm.zRot = 0.0F;
        if (kind.equals("sword")) {
            float k = t < 0.3F ? 0.0F : ease((t - 0.3F) / 0.7F);
            this.body.xRot = 0.05F;
            this.body.yRot = dir * Mth.lerp(k, -0.3F, 0.35F);
            this.rightArm.xRot = -1.35F + Mth.sin(k * Mth.PI) * 0.15F;
            this.rightArm.yRot = dir * Mth.lerp(k, 1.2F, -1.0F);
            this.rightArm.zRot = 0.0F;
        } else if (kind.equals("heavy")) {
            float x = t < 0.5F ? Mth.lerp(ease(t / 0.5F), -0.5F, -2.9F) : Mth.lerp(ease((t - 0.5F) / 0.5F), -2.9F, 0.85F);
            this.body.xRot = t < 0.5F ? -0.05F : 0.2F;
            this.body.yRot = 0.0F;
            this.rightArm.xRot = x;
            this.rightArm.yRot = -0.15F * dir;
            this.rightArm.zRot = 0.0F;
        } else if (kind.equals("throw")) {                        // ném bình gốm: giơ cao ra sau rồi vung tay ném về trước
            float x = t < 0.4F ? Mth.lerp(ease(t / 0.4F), -0.3F, -2.7F) : Mth.lerp(ease((t - 0.4F) / 0.6F), -2.7F, -0.6F);
            this.body.xRot = t < 0.4F ? -0.08F : 0.15F;
            this.body.yRot = 0.0F;
            this.rightArm.xRot = x;
            this.rightArm.yRot = -0.1F;
            this.rightArm.zRot = 0.0F;
        } else {                                                  // spear: kéo về rồi đâm thẳng
            float x = t < 0.4F ? Mth.lerp(ease(t / 0.4F), -0.9F, -0.35F) : Mth.lerp(ease((t - 0.4F) / 0.6F), -0.35F, -1.6F);
            this.body.xRot = t < 0.4F ? 0.0F : 0.12F;
            this.body.yRot = 0.0F;
            this.rightArm.xRot = x;
            this.rightArm.yRot = -0.1F;
            this.rightArm.zRot = 0.0F;
        }
    }

    private static final float[] POSE = new float[12];
    private static int swingLogs;

    /** Đặt pose lấy mẫu từ bảng keyframe (MeleeClips) lên các khớp; xử lý biến thể cưỡi và tay trái theo quy ước của bảng. */
    private void applyClip(AoeUnitEntity unit, com.aoe2mod.combat.MeleeClips.Group g, boolean mounted) {
        float[] p = POSE;
        if (mounted) com.aoe2mod.combat.MeleeClips.applyMounted(p);
        this.rightArm.xRot = p[0]; this.rightArm.yRot = p[1]; this.rightArm.zRot = p[2];
        float lx = p[3], ly = p[4], lz = p[5];
        boolean noShield = unit.getOffhandItem().isEmpty();
        if (g.offhand.equals("shield_if_equipped") && noShield) { lx = -0.38F; ly = 0.08F; lz = -0.14F; }
        if (g.offhand.equals("by_rider") && mounted) {
            String id = unit.getUnit().id;
            if (!(id.equals("knight") || id.equals("paladin"))) { lx = -0.70F; ly = 0.05F; lz = -0.12F; }
        }
        this.leftArm.xRot = lx; this.leftArm.yRot = ly; this.leftArm.zRot = lz;
        this.body.xRot = p[6]; this.body.yRot = p[7];
        this.head.xRot += p[8]; this.head.yRot += p[9];   // cộng vào hướng nhìn để vẫn ngắm theo mục tiêu
        if (!mounted) { this.rightLeg.xRot = p[10]; this.leftLeg.xRot = p[11]; }
    }

    /** Tư thế tay phải của cung thủ / nỏ thủ theo đúng logic vanilla. */
    private static ArmPose launcherPose(AoeUnitEntity unit, boolean crossbow) {
        if (crossbow) {
            net.minecraft.world.item.ItemStack st = unit.getMainHandItem();
            if (unit.isUsingItem() && !net.minecraft.world.item.CrossbowItem.isCharged(st)) return ArmPose.CROSSBOW_CHARGE;
            return ArmPose.CROSSBOW_HOLD;   // v202: giống Pillager - luôn giơ nỏ bằng hai tay, kể cả khi đứng yên / đi bộ
        }
        return unit.isAggressive() || unit.isUsingItem() ? ArmPose.BOW_AND_ARROW : ArmPose.ITEM;
    }

    @Override
    public void prepareMobModel(AoeUnitEntity unit, float limbSwing, float limbSwingAmount, float partialTick) {
        this.rightArmPose = ArmPose.EMPTY;
        this.leftArmPose = ArmPose.EMPTY;
        if (!unit.getMainHandItem().isEmpty()) this.rightArmPose = ArmPose.ITEM;
        if (!unit.getOffhandItem().isEmpty()) this.leftArmPose = ArmPose.ITEM;
        restRight = this.rightArmPose;
        super.prepareMobModel(unit, limbSwing, limbSwingAmount, partialTick);
    }

    @Override
    public void setupAnim(AoeUnitEntity unit, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
        var style = unit.getUnit().style;
        boolean ranged = unit.getUnit().isRanged();
        boolean launcher = style == com.aoe2mod.unit.UnitType.Style.BOW || style == com.aoe2mod.unit.UnitType.Style.LONGBOW
                || style == com.aoe2mod.unit.UnitType.Style.CROSSBOW || style == com.aoe2mod.unit.UnitType.Style.CANNON;
        // v498: súng (CANNON: rocket soldier, ashigaru, huo hu...) dùng tư thế nỏ của Pillager; cung dùng tư thế Skeleton.
        // v496: cung / nỏ GIỮ ĐÚNG như vanilla (bỏ các chỉnh v404 làm tư thế lệch / ngược lên).
        //  - Nỏ = Pillager: lên dây (đang dùng, chưa nạp) = CROSSBOW_CHARGE, còn lại luôn CROSSBOW_HOLD (hai tay giơ nỏ ngang vai).
        //  - Cung = Skeleton: giao chiến (hoặc đang kéo) = BOW_AND_ARROW (tay phải chĩa cung, tay trái kéo dây, cả hai theo hướng đầu); nghỉ = ITEM.
        //  Không xoay thân, không cộng thêm góc tay. Chỉ trộn mượt giữa nghỉ và bắn cho cung (hai đầu mút là tư thế vanilla nguyên bản).
        if (launcher && !unit.getMainHandItem().isEmpty()) {
            boolean xbow = style == com.aoe2mod.unit.UnitType.Style.CROSSBOW || style == com.aoe2mod.unit.UnitType.Style.CANNON;
            this.leftArmPose = unit.getOffhandItem().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
            if (xbow) {
                boolean charging = unit.isUsingItem() && !net.minecraft.world.item.CrossbowItem.isCharged(unit.getMainHandItem());
                this.rightArmPose = charging ? ArmPose.CROSSBOW_CHARGE : ArmPose.CROSSBOW_HOLD;
                super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
                this.rightArmPose = restRight;
                return;
            }
            boolean engaged = unit.isAggressive() || unit.isUsingItem();
            float aimK = AnimBlend.step(unit, 0, engaged, age, 5.0F);
            this.rightArmPose = ArmPose.ITEM;
            super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
            if (aimK > 0.0F) {
                float[] ra = AnimBlend.save(this.rightArm), la = AnimBlend.save(this.leftArm);
                this.rightArmPose = ArmPose.BOW_AND_ARROW;
                super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
                AnimBlend.mix(this.rightArm, ra, aimK);
                AnimBlend.mix(this.leftArm, la, aimK);
            }
            this.rightArmPose = restRight;
            return;
        }
        // v907: Nordic Troops with the javelin ready and a fight on: Drowned-with-a-trident pose (vanilla THROW_SPEAR: arm straight up, javelin overhead)
        if (unit.isAggressive() && unit.getMainHandItem().is(com.aoe2mod.registry.ModItems.NORDIC_JAVELIN.get())) {
            this.rightArmPose = ArmPose.THROW_SPEAR;
            super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
            this.rightArmPose = restRight;
            return;
        }
        float aim = AnimBlend.step(unit, 0, ranged && unit.isAggressive(), age, 5.0F);
        float guard = AnimBlend.step(unit, 1, !ranged && unit.isAggressive() && this.attackTime <= 0.0F, age, 6.0F);

        // 1) tư thế nghỉ / đi bộ
        this.rightArmPose = restRight;
        super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
        float walk = Math.min(1.0F, limbSwingAmount);
        String uid = unit.getUnit().id;
        if (uid.equals("husk") || uid.equals("zombie") || uid.equals("zombie_brute") || uid.equals("drowned")) {      // v676: Zombie / Husk đi như zombie vanilla: hai tay giơ trước, chân và tay đung đưa theo bước
            net.minecraft.client.model.AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, true, this.attackTime, age);
            if (!this.riding) {
                this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
                this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.4F * limbSwingAmount;
                this.rightLeg.yRot = 0.0F; this.leftLeg.yRot = 0.0F;
            }
        }
        if (!this.riding) this.body.yRot += Mth.sin(limbSwing * 0.6662F) * 0.05F * walk;
        if (launcher && !unit.getMainHandItem().isEmpty() && aim <= 0.0F) {
            // nghỉ: cung/nỏ cầm thả lỏng bên hông (tư thế ITEM của vanilla), tay còn lại buông tự nhiên; chỉ thêm nhịp thở nhẹ
            this.rightArm.xRot += Mth.sin(age * 0.09F) * 0.02F;
            this.leftArm.xRot -= Mth.sin(age * 0.09F) * 0.02F;
        }
        // đòn cận chiến theo vũ khí (Better Combat kiểu): kiếm chém ngang, rìu bổ từ trên, thương đâm; đòn kế tiếp vung đối xứng
        String mk = unit.getUnit().id.equals("smoke_bomber") ? "throw" : com.aoe2mod.combat.MeleeStyle.kind(unit);
        float[] sw = SWING.computeIfAbsent(unit, u -> new float[]{0.0F, 1.0F, 0.0F, -1000.0F});
        if (this.attackTime > 0.0F && sw[0] <= 0.0F) { sw[1] = -sw[1]; sw[2]++; sw[3] = age; }   // đòn mới bắt đầu: đảo chiều vung, tăng số nhịp combo
        sw[0] = this.attackTime;
        var grp = ranged ? null : com.aoe2mod.combat.MeleeClips.find(unit.getUnit().id, mk.equals("spear"));
        if (grp == null && !ranged) grp = com.aoe2mod.combat.MeleeClips.byKind(mk, this.riding);
        if (!ranged && this.attackTime > 0.0F && sw[3] == age && swingLogs++ < 40)       // v501: chẩn đoán - log một dòng mỗi nhát (tối đa 40 dòng)
            org.slf4j.LoggerFactory.getLogger("aoe2").info("[aoe2 {}] swing start: unit={} kind={} group={} combo={} clips={} riding={}",
                    com.aoe2mod.Aoe2Mod.BUILD, unit.getUnit().id, mk, grp == null ? "none(old)" : grp.id, (int) sw[2], grp == null ? 0 : grp.clips.size(), this.riding);
        if (grp != null && !grp.clips.isEmpty()) {
            boolean mounted = this.riding;
            var clip = grp.clips.get(Math.max(0, (int) sw[2] - 1) % grp.clips.size());
            // v500: đòn chạy theo đồng hồ riêng của clip (clip.ticks tick), không theo attackTime của vanilla (chỉ 6 tick = quá nhanh, không thấy)
            float el = age - sw[3];
            if (el >= 0.0F && el < clip.ticks) {
                com.aoe2mod.combat.MeleeClips.sample(clip, el / clip.ticks * 100.0F, POSE);
                applyClip(unit, grp, mounted);
                return;
            }
            if (guard > 0.0F) {                       // tư thế chờ = hàng đầu của nhịp đầu tiên
                float[] ra = AnimBlend.save(this.rightArm), la = AnimBlend.save(this.leftArm), bo = AnimBlend.save(this.body);
                com.aoe2mod.combat.MeleeClips.sample(grp.clips.get(0), 0.0F, POSE);
                applyClip(unit, grp, mounted);
                AnimBlend.mix(this.rightArm, ra, guard);
                AnimBlend.mix(this.leftArm, la, guard);
                AnimBlend.mix(this.body, bo, guard);
                return;
            }
        }
        if (!ranged && this.attackTime > 0.0F && !mk.equals("other")) {
            meleeSwing(mk, sw[1], this.attackTime);
            return;
        }
        if (aim <= 0.0F && guard <= 0.0F) return;
        float[] ra = AnimBlend.save(this.rightArm), la = AnimBlend.save(this.leftArm), bo = AnimBlend.save(this.body);

        // 2) tư thế giao chiến, rồi trộn với tư thế nghỉ theo hệ số
        if (aim > 0.0F) {
            // cung: tay phải giữ cung, tay trái kéo dây (vanilla BOW_AND_ARROW); nỏ: hai tay nâng nỏ ngang tầm mắt (CROSSBOW_HOLD)
            this.rightArmPose = style == com.aoe2mod.unit.UnitType.Style.CROSSBOW ? ArmPose.CROSSBOW_HOLD : ArmPose.BOW_AND_ARROW;
            super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
            if (launcher && style != com.aoe2mod.unit.UnitType.Style.CROSSBOW) {
                this.leftArm.xRot += Mth.sin(age * 0.5F) * 0.03F;      // dây cung rung nhẹ khi căng
            }
            AnimBlend.mix(this.rightArm, ra, aim);
            AnimBlend.mix(this.leftArm, la, aim);
            AnimBlend.mix(this.body, bo, aim);
            this.rightArmPose = restRight;
            return;
        }
        this.rightArm.xRot = -1.05F + Mth.sin(age * 0.15F) * 0.04F;             // vũ khí giơ sẵn, nhịp thở nhẹ
        this.rightArm.yRot = -0.2F;
        this.leftArm.xRot = -0.6F;
        this.leftArm.yRot = 0.3F;
        this.body.xRot = 0.12F;
        AnimBlend.mix(this.rightArm, ra, guard);
        AnimBlend.mix(this.leftArm, la, guard);
        AnimBlend.mix(this.body, bo, guard);
    }
}
