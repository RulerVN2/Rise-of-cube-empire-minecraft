package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.ability.AbilityClientboundPacket;
import com.solegendary.reignofnether.cursor.CursorClientEvents;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;
import static com.solegendary.reignofnether.util.MiscUtil.fcsIcons;

/** ROCE (Villager): Cannon -> Greatbolt. One huge iron-tipped bolt: twice the blast radius and twice the damage of a cannonball, once a minute. */
public class Greatbolt extends Ability {

    public static final int CD_MAX_SECONDS = 60;
    public static final int RANGE = (int) BombardCannonUnit.attackRange;
    public static final float BLAST_RADIUS = 4.0F;   // a cannonball is 2.0
    public static final float DAMAGE_MULT = 2.0F;    // building damage; unit damage grows with the blast radius

    public Greatbolt() {
        super(UnitAction.SHOOT_GREATBOLT, CD_MAX_SECONDS * ResourceCost.TICKS_PER_SECOND, RANGE, BLAST_RADIUS, true, true);
        this.showRangeLine = false;
        this.showRadiusCircle = true;
        this.showRangeCircle = true;
    }

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        return new AbilityButton("Greatbolt",
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/abilities/roce_greatbolt.png"),
            hotkey,
            () -> CursorClientEvents.getLeftClickAction() == UnitAction.SHOOT_GREATBOLT,
            () -> false,
            () -> true,
            () -> CursorClientEvents.setLeftClickAction(UnitAction.SHOOT_GREATBOLT),
            null,
            List.of(
                fcs(I18n.get("abilities.reignofnether.greatbolt"), true),
                fcsIcons(I18n.get("abilities.reignofnether.greatbolt.tooltip1", CD_MAX_SECONDS) + RANGE),
                fcs(""),
                fcs(I18n.get("abilities.reignofnether.greatbolt.tooltip2")),
                fcs(I18n.get("abilities.reignofnether.greatbolt.tooltip3"))
            ),
            this,
            unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, LivingEntity targetEntity) {
        use(level, unitUsing, targetEntity.getOnPos());
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (level.isClientSide() || !(unitUsing instanceof BombardCannonUnit cannon)) return;
        if (!cannon.startGreatbolt(targetBp)) return;
        this.setToMaxCooldown(unitUsing);
        AbilityClientboundPacket.sendSetCooldownPacket(cannon.getId(), this.action, this.cooldownMax);
    }
}
