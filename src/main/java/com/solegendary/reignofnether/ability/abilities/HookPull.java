package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.cursor.CursorClientEvents;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

import static com.solegendary.reignofnether.util.MiscUtil.fcs;
import static com.solegendary.reignofnether.util.MiscUtil.fcsIcons;

/** ROCE (The Horde): Chainhook Brute -> Hook Pull. Throws the hook at one enemy unit and drags it to the Brute; the work is done in {@link ZombieBruteUnit}. */
public class HookPull extends Ability {

    public static final int CD_MAX_SECONDS = 20;
    public static final int RANGE = 7;

    public HookPull() {
        super(UnitAction.HOOK_PULL, CD_MAX_SECONDS * ResourceCost.TICKS_PER_SECOND, RANGE, 0, true, true);
        this.autocastEnableAction = UnitAction.HOOK_PULL_AUTOCAST_ENABLE;
        this.autocastDisableAction = UnitAction.HOOK_PULL_AUTOCAST_DISABLE;
    }

    @Override
    public boolean isCasting(Unit unit) { return unit instanceof ZombieBruteUnit b && b.isBusyWithHook(); }

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        return new AbilityButton("Hook Pull",
            ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "textures/icons/abilities/roce_hook_pull.png"),
            hotkey,
            () -> CursorClientEvents.getLeftClickAction() == UnitAction.HOOK_PULL || isAutocasting(unit),
            () -> false,
            () -> true,
            () -> CursorClientEvents.setLeftClickAction(UnitAction.HOOK_PULL),
            () -> toggleAutocast(unit),
            List.of(
                fcs(I18n.get("abilities.reignofnether.hook_pull"), true),
                fcsIcons("\uE004  " + CD_MAX_SECONDS + "s  \uE005  " + RANGE),
                fcs(I18n.get("abilities.reignofnether.hook_pull.tooltip1")),
                fcs(I18n.get("abilities.reignofnether.hook_pull.tooltip2")),
                fcs(""),
                fcs(I18n.get("abilities.reignofnether.autocast"))
            ),
            this,
            unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, LivingEntity targetEntity) {
        if (!(unitUsing instanceof ZombieBruteUnit brute) || !isOffCooldown(unitUsing)) return;
        if (level.isClientSide()) {
            if (!ZombieBruteUnit.isHookable(targetEntity)) HudClientEvents.showTemporaryMessage(I18n.get("abilities.reignofnether.hook_pull.error1"));
            return;
        }
        brute.orderHook(targetEntity);
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (level.isClientSide()) HudClientEvents.showTemporaryMessage(I18n.get("abilities.reignofnether.hook_pull.error1"));
    }
}
