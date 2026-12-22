package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.interfaces.ShieldStanceUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Predicate;

import static com.solegendary.reignofnether.unit.UnitClientEvents.sendUnitCommand;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

public class ToggleShield extends Ability {

    private static final int CD_MAX_SECONDS = 0;

    public static final float MOVESPEED_MULTIPLIER = 0.5f;
    public static final float PROJECTILE_DAMAGE_RESIST = 0.66f;

    public ToggleShield() {
        super(
                UnitAction.TOGGLE_SHIELD_RAISE,
                CD_MAX_SECONDS * ResourceCost.TICKS_PER_SECOND,
                0,
                0,
                false
        );
    }

    private final static Predicate<LivingEntity> TOGGLE_CHECK = le ->
            HudClientEvents.hudSelectedEntity instanceof ShieldStanceUnit hudUnit &&
            le instanceof ShieldStanceUnit unit &&
            hudUnit.isHoldingUpShield() == unit.isHoldingUpShield();

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        if (!(unit instanceof ShieldStanceUnit shieldUnit))
            return null;
        return new AbilityButton(
                "Shield Stance",
                ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/items/shield.png"),
                hotkey,
                shieldUnit::isHoldingUpShield,
                () -> !shieldUnit.canUseShieldStance(),
                () -> true,
                () -> sendUnitCommand(UnitAction.TOGGLE_SHIELD_RAISE, TOGGLE_CHECK),
                null,
                List.of(
                        fcs(I18n.get("abilities.reignofnether.shield_stance"), true),
                        fcs(""),
                        fcs(I18n.get("abilities.reignofnether.shield_stance.tooltip1")),
                        fcs(I18n.get("abilities.reignofnether.shield_stance.tooltip2")),
                        fcs(I18n.get("abilities.reignofnether.shield_stance.tooltip3"))
                ),
                this,
                unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (!(unitUsing instanceof ShieldStanceUnit shieldUnit))
            return;
        shieldUnit.toggleShield();
        unitUsing.updateAbilityButtons();
    }

    @Override
    public boolean shouldResetBehaviours() { return false; }
}
