package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.cursor.CursorClientEvents;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.piglins.PiglinDoctorUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;
import static com.solegendary.reignofnether.util.MiscUtil.fcsIcons;

/** ROCE (Nether): Piglin Doctor -> Healing Ward */
public class PlaceHealingWard extends Ability {
    public static final int CD_SECONDS = 8;
    public static final int COST_WOOD = 15, COST_ORE = 10;

    public PlaceHealingWard() {
        super(UnitAction.PLACE_HEALING_WARD, CD_SECONDS * ResourceCost.TICKS_PER_SECOND, 0, 0, false, true);
    }

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        return new AbilityButton(
            "Healing Ward",
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/abilities/roce_healing_ward.png"),
            hotkey,
            () -> CursorClientEvents.getLeftClickAction() == UnitAction.PLACE_HEALING_WARD,
            () -> false,
            () -> true,
            () -> CursorClientEvents.setLeftClickAction(UnitAction.PLACE_HEALING_WARD),
            null,
            List.of(
                fcs(I18n.get("abilities.reignofnether.place_healing_ward"), true),
                fcsIcons("\uE004  " + CD_SECONDS + "s    " + COST_WOOD + " wood, " + COST_ORE + " gold"),
                fcs(""),
                fcs(I18n.get("abilities.reignofnether.place_healing_ward.tooltip1")),
                fcs(I18n.get("abilities.reignofnether.place_healing_ward.tooltip2"))
            ),
            this,
            unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (level.isClientSide() || !(unitUsing instanceof PiglinDoctorUnit doctor)) return;
        doctor.requestPlace(this, targetBp);
    }
}
