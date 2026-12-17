package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.building.BuildingPlacement;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.roce.WarWagon;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.UnitClientEvents;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Illager): Mini War Camp -> War Wagon. */
public class PackUpWarCamp extends Ability {
    public PackUpWarCamp() {
        super(UnitAction.PACK_UP_WAR_CAMP, 0, 0, 0, false, false);
    }

    @Override
    public AbilityButton getButton(Keybinding hotkey, BuildingPlacement placement) {
        return new AbilityButton(
            "Pack Up",
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/mobheads/roce_war_wagon.png"),
            hotkey,
            () -> false,
            () -> false,
            () -> true,
            () -> UnitClientEvents.sendUnitCommand(UnitAction.PACK_UP_WAR_CAMP),
            null,
            List.of(
                fcs(I18n.get("abilities.reignofnether.pack_up_war_camp"), true),
                fcs(""),
                fcs(I18n.get("abilities.reignofnether.pack_up_war_camp.tooltip1")),
                fcs(I18n.get("abilities.reignofnether.pack_up_war_camp.tooltip2"))
            ),
            this,
            placement
        );
    }

    @Override
    public void use(Level level, BuildingPlacement buildingUsing, BlockPos targetBp) {
        if (level.isClientSide()) return;
        WarWagon.requestPack(buildingUsing);
    }
}
