package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Predicate;

import static com.solegendary.reignofnether.unit.UnitClientEvents.sendUnitCommand;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE: switches the Nether Golem between throwing boulders and slamming. The button shows the stance it is in. */
public class GolemStance extends Ability {

    public GolemStance() {
        super(UnitAction.TOGGLE_GOLEM_STANCE, 0, 0, 0, false);
    }

    /** every selected golem in the same stance as the one shown switches with it */
    private final static Predicate<LivingEntity> TOGGLE_CHECK = le ->
            HudClientEvents.hudSelectedEntity instanceof NetherGolemUnit shown &&
            le instanceof NetherGolemUnit golem &&
            shown.isSlamStance() == golem.isSlamStance();

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        if (!(unit instanceof NetherGolemUnit golem))
            return null;
        String stance = golem.isSlamStance() ? "slam" : "boulder";
        return new AbilityButton(
                golem.isSlamStance() ? "Slam Stance" : "Boulder Stance",
                golem.isSlamStance()
                        ? ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/iron_sword.png")
                        : ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/blackstone.png"),
                hotkey,
                () -> false,
                () -> false,
                () -> true,
                () -> sendUnitCommand(UnitAction.TOGGLE_GOLEM_STANCE, TOGGLE_CHECK),
                null,
                List.of(
                        fcs(I18n.get("abilities.reignofnether.golem_" + stance), true),
                        fcs(""),
                        fcs(I18n.get("abilities.reignofnether.golem_" + stance + ".tooltip1")),
                        fcs(I18n.get("abilities.reignofnether.golem_" + stance + ".tooltip2")),
                        fcs(I18n.get("abilities.reignofnether.golem_stance.switch"))
                ),
                this,
                unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (!(unitUsing instanceof NetherGolemUnit golem))
            return;
        golem.setSlamStance(!golem.isSlamStance());
        unitUsing.updateAbilityButtons();
    }

    @Override
    public boolean shouldResetBehaviours() { return false; }
}
