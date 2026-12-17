package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.roce.WarWagon;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.UnitClientEvents;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Illager): War Wagon -> Mini War Camp. */
public class DeployWarWagon extends Ability {
    public DeployWarWagon() {
        super(UnitAction.DEPLOY_WAR_WAGON, 0, 0, 0, false);
    }

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        return new AbilityButton(
            "Deploy War Camp",
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/roce_war_wagon.png"),
            hotkey,
            () -> false,
            () -> false,
            () -> true,
            () -> UnitClientEvents.sendUnitCommand(UnitAction.DEPLOY_WAR_WAGON),
            null,
            List.of(
                fcs(I18n.get("abilities.reignofnether.deploy_war_wagon"), true),
                fcs(""),
                fcs(I18n.get("abilities.reignofnether.deploy_war_wagon.tooltip1")),
                fcs(I18n.get("abilities.reignofnether.deploy_war_wagon.tooltip2"))
            ),
            this,
            unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (level.isClientSide() || !(unitUsing instanceof WarWagonUnit wagon)) return;
        WarWagon.deploy(wagon);
    }
}
