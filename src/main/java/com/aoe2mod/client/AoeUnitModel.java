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
                || style == com.aoe2mod.unit.UnitType.Style.CROSSBOW;
        // v404: cung / nỏ tự nhiên hơn.
        //  - Nỏ: lúc nghỉ / đi bộ ôm nỏ thấp ngang hông bằng hai tay; chỉ nâng lên vai khi giao chiến, lên dây khi nạp (chuyển mượt).
        //  - Cung: đứng nghiêng người (vai cầm cung đưa ra trước), tay kéo dây lùi dần theo độ căng rồi bật về khi thả tên.
        if (launcher && !unit.getMainHandItem().isEmpty()) {
            boolean xbow = style == com.aoe2mod.unit.UnitType.Style.CROSSBOW;
            boolean engaged = unit.isAggressive() || unit.isUsingItem();
            float aimK = AnimBlend.step(unit, 0, engaged, age, 5.0F);
            this.rightArmPose = ArmPose.ITEM;
            this.leftArmPose = unit.getOffhandItem().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
            super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
            float walkL = Math.min(1.0F, limbSwingAmount);
            if (!this.riding) this.body.yRot += Mth.sin(limbSwing * 0.6662F) * 0.05F * walkL;
            float breath = Mth.sin(age * 0.09F) * 0.02F;
            if (xbow) {                                        // ôm nỏ thấp, tay trái đỡ thân nỏ
                this.rightArm.xRot = -0.85F + breath + Mth.cos(limbSwing * 0.6662F) * 0.08F * walkL;
                this.rightArm.yRot = -0.35F;
                this.rightArm.zRot = 0.0F;
                this.leftArm.xRot = -0.8F + breath + Mth.cos(limbSwing * 0.6662F) * 0.08F * walkL;
                this.leftArm.yRot = 0.7F;
                this.leftArm.zRot = 0.0F;
            } else {
                this.rightArm.xRot += breath;
                this.leftArm.xRot -= breath;
            }
            if (aimK > 0.0F) {
                float[] ra = AnimBlend.save(this.rightArm), la = AnimBlend.save(this.leftArm), bo = AnimBlend.save(this.body);
                if (xbow) {
                    boolean charging = unit.isUsingItem() && !net.minecraft.world.item.CrossbowItem.isCharged(unit.getMainHandItem());
                    this.rightArmPose = charging ? ArmPose.CROSSBOW_CHARGE : ArmPose.CROSSBOW_HOLD;
                    super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
                } else {
                    this.rightArmPose = ArmPose.BOW_AND_ARROW;
                    super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
                    float draw = unit.isUsingItem() ? Mth.clamp((unit.getTicksUsingItem() + 1.0F) / 18.0F, 0.0F, 1.0F) : 0.15F;
                    draw = draw * draw * (3.0F - 2.0F * draw);
                    this.body.yRot = -(0.22F + 0.33F * draw);                    // vai phải (cầm cung) đưa ra trước, vai trái lùi theo độ căng
                    this.rightArm.yRot += 0.12F;                                   // tay cầm cung vẫn chỉ thẳng vào mục tiêu
                    this.leftArm.yRot += 0.15F + 0.3F * draw;                      // bàn tay kéo dây giữ trên đường dây cung khi vai lùi
                    this.leftArm.xRot += Mth.sin(age * 0.5F) * 0.02F * draw;      // dây căng rung nhẹ
                }
                AnimBlend.mix(this.rightArm, ra, aimK);
                AnimBlend.mix(this.leftArm, la, aimK);
                AnimBlend.mix(this.body, bo, aimK);
            }
            if (this.body.yRot != 0.0F) {                     // vai xoay theo thân (như đòn vung tay của vanilla)
                this.rightArm.z = Mth.sin(this.body.yRot) * 5.0F;
                this.rightArm.x = -Mth.cos(this.body.yRot) * 5.0F;
                this.leftArm.z = -Mth.sin(this.body.yRot) * 5.0F;
                this.leftArm.x = Mth.cos(this.body.yRot) * 5.0F;
            }
            this.rightArmPose = restRight;
            return;
        }
        float aim = AnimBlend.step(unit, 0, ranged && unit.isAggressive(), age, 5.0F);
        float guard = AnimBlend.step(unit, 1, !ranged && unit.isAggressive() && this.attackTime <= 0.0F, age, 6.0F);

        // 1) tư thế nghỉ / đi bộ
        this.rightArmPose = restRight;
        super.setupAnim(unit, limbSwing, limbSwingAmount, age, yaw, pitch);
        float walk = Math.min(1.0F, limbSwingAmount);
        if (!this.riding) this.body.yRot += Mth.sin(limbSwing * 0.6662F) * 0.05F * walk;
        if (launcher && !unit.getMainHandItem().isEmpty() && aim <= 0.0F) {
            // nghỉ: cung/nỏ cầm thả lỏng bên hông (tư thế ITEM của vanilla), tay còn lại buông tự nhiên; chỉ thêm nhịp thở nhẹ
            this.rightArm.xRot += Mth.sin(age * 0.09F) * 0.02F;
            this.leftArm.xRot -= Mth.sin(age * 0.09F) * 0.02F;
        }
        // đòn cận chiến theo vũ khí (Better Combat kiểu): kiếm chém ngang, rìu bổ từ trên, thương đâm; đòn kế tiếp vung đối xứng
        String mk = unit.getUnit().id.equals("smoke_bomber") ? "throw" : com.aoe2mod.combat.MeleeStyle.kind(unit);
        float[] sw = SWING.computeIfAbsent(unit, u -> new float[]{0.0F, 1.0F});
        if (this.attackTime > 0.0F && sw[0] <= 0.0F) sw[1] = -sw[1];   // đòn mới bắt đầu: đảo chiều vung
        sw[0] = this.attackTime;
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
