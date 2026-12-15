package com.aoe2mod.client;

import com.aoe2mod.entity.AoeUnitEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * v939: Mounted Catapult của Illager = "Rook" (model Blockbench do GPT vẽ, tools/art_nomad/mounted_catapult_rook/Rook.bbmodel, đã bỏ ngựa mẫu và vệt bay của đá):
 * thân xe + cần ném (sweep) + đá (stone, biến mất lúc ném) + hai bánh + bụi và mảnh vụn lúc bắn. Clip: idle (lặp), move (lặp, theo quãng đường đi), attack (1,8 s, một lần).
 * Ngựa kéo là con ngựa vanilla vẽ riêng bởi {@link MountedCatapultRenderer}.
 */
public class MountedCatapultModel extends BbEntityModel {
    /** Lúc bắt đầu clip attack của từng xe (tuổi thực thể tính bằng tick, có phần lẻ). */
    private static final Map<AoeUnitEntity, Float> ATTACK_START = new WeakHashMap<>();

    public MountedCatapultModel() { super("mounted_catapult_rook"); }

    @Override
    protected void animate(AoeUnitEntity e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float atkLen = len("attack");
        Float st = ATTACK_START.get(e);
        if (this.attackTime > 0.0F && (st == null || ageInTicks - st >= atkLen * 20.0F || ageInTicks < st)) { ATTACK_START.put(e, ageInTicks); st = ageInTicks; }
        if (st != null && ageInTicks >= st && ageInTicks - st < atkLen * 20.0F) play("attack", (ageInTicks - st) / 20.0F);          // đá rời gàu ở 0,45 s, lúc server tạo đạn
        else if (limbSwingAmount > 0.05F) play("move", limbSwing / 9.4F * len("move"));
        else play("idle", (ageInTicks / 20.0F) % len("idle"));
    }
}
