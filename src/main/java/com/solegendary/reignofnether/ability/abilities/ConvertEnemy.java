package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.cursor.CursorClientEvents;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.ancient.PriestUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Ancient): the Priest takes one enemy unit over to his side. */
public class ConvertEnemy extends Ability {

    public ConvertEnemy() {
        super(UnitAction.CONVERT_ENEMY, PriestUnit.CONVERT_COOLDOWN, PriestUnit.CONVERT_RANGE, 0, true, true);
    }

    /** only the Priest who casts drops what he was doing (another Priest of the selection may be casting) */
    @Override
    public boolean shouldResetBehaviours() { return false; }

    @Override
    public boolean isCasting(Unit unit) { return unit instanceof PriestUnit priest && priest.isConverting(); }

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        if (!(unit instanceof PriestUnit priest))
            return null;
        return new AbilityButton(
                "Convert",
                ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/abilities/possess.png"),
                hotkey,
                () -> CursorClientEvents.getLeftClickAction() == UnitAction.CONVERT_ENEMY,
                () -> false,
                () -> priest.getMana() >= PriestUnit.CONVERT_MANA,
                () -> CursorClientEvents.setLeftClickAction(UnitAction.CONVERT_ENEMY),
                null,
                List.of(
                        fcs(I18n.get("abilities.reignofnether.convert_enemy"), true),
                        fcs(I18n.get("abilities.reignofnether.convert_enemy.mana", priest.getMana(), PriestUnit.MAX_MANA, PriestUnit.CONVERT_MANA)),
                        fcs(""),
                        fcs(I18n.get("abilities.reignofnether.convert_enemy.tooltip1")),
                        fcs(I18n.get("abilities.reignofnether.convert_enemy.tooltip2"))
                ),
                this,
                unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, LivingEntity targetEntity) {
        if (!(unitUsing instanceof PriestUnit priest))
            return;
        if (!priest.isConvertible(targetEntity)) {
            if (level.isClientSide())
                HudClientEvents.showTemporaryMessage(I18n.get("abilities.reignofnether.convert_enemy.error"));
            return;
        }
        priest.orderConvert(targetEntity);
    }
}
