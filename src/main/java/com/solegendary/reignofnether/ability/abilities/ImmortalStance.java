package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.ancient.ImmortalUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Predicate;

import static com.solegendary.reignofnether.unit.UnitClientEvents.sendUnitCommand;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Ancient): the Immortal swaps between spear and shield, and bow. The button shows what it holds. */
public class ImmortalStance extends Ability {

    public ImmortalStance() {
        super(UnitAction.TOGGLE_IMMORTAL_BOW, 0, 0, 0, false);
    }

    /** every selected Immortal holding the same as the one shown swaps with it */
    private final static Predicate<LivingEntity> TOGGLE_CHECK = le ->
            HudClientEvents.hudSelectedEntity instanceof ImmortalUnit shown &&
            le instanceof ImmortalUnit immortal &&
            shown.isBow() == immortal.isBow();

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        if (!(unit instanceof ImmortalUnit immortal))
            return null;
        String stance = immortal.isBow() ? "bow" : "spear";
        return new AbilityButton(
                immortal.isBow() ? "Bow" : "Spear",
                ResourceLocation.fromNamespaceAndPath("minecraft", immortal.isBow() ? "textures/item/bow.png" : "textures/item/iron_sword.png"),
                hotkey,
                () -> false,
                () -> false,
                () -> true,
                () -> sendUnitCommand(UnitAction.TOGGLE_IMMORTAL_BOW, TOGGLE_CHECK),
                null,
                List.of(
                        fcs(I18n.get("abilities.reignofnether.immortal_" + stance), true),
                        fcs(""),
                        fcs(I18n.get("abilities.reignofnether.immortal_" + stance + ".tooltip1")),
                        fcs(I18n.get("abilities.reignofnether.immortal_stance.switch"))
                ),
                this,
                unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (!(unitUsing instanceof ImmortalUnit immortal))
            return;
        immortal.setBow(!immortal.isBow());
        unitUsing.updateAbilityButtons();
    }

    @Override
    public boolean shouldResetBehaviours() { return false; }
}
