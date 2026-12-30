package com.solegendary.reignofnether.ability.abilities;

import com.solegendary.reignofnether.ability.Ability;
import com.solegendary.reignofnether.hud.HudClientEvents;
import com.solegendary.reignofnether.hud.buttons.AbilityButton;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.roce.ShipPrototype;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Predicate;

import static com.solegendary.reignofnether.unit.UnitClientEvents.sendUnitCommand;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE: the Steam Submarine dives or surfaces, the Witch Destroyer changes ammunition. The button shows what the ship is doing now. */
public class ShipMode extends Ability {

    public ShipMode() {
        super(UnitAction.TOGGLE_SHIP_MODE, 0, 0, 0, false);
    }

    /** every selected ship of the same kind and mode switches with the one shown */
    private final static Predicate<LivingEntity> TOGGLE_CHECK = le ->
            HudClientEvents.hudSelectedEntity instanceof ShipPrototype shown && le instanceof ShipPrototype ship
                    && shown.hull() == ship.hull() && shown.mode() == ship.mode();

    @Override
    public AbilityButton getButton(Keybinding hotkey, Unit unit) {
        if (!(unit instanceof ShipPrototype ship))
            return null;
        boolean submarine = ship.hull() == ShipPrototype.Hull.STEAM_SUBMARINE;
        String key = submarine
                ? (ship.mode() == ShipPrototype.SURFACE || ship.mode() == ShipPrototype.SURFACING ? "ship_dive" : "ship_surface")
                : (ship.mode() == ShipPrototype.ACID ? "ship_acid" : "ship_magic");
        String icon = switch (key) {
            case "ship_dive" -> "textures/item/water_bucket.png";
            case "ship_surface" -> "textures/item/bucket.png";
            case "ship_acid" -> "textures/item/slime_ball.png";
            default -> "textures/item/ender_pearl.png";
        };
        return new AbilityButton(
                I18n.get("abilities.reignofnether." + key),
                ResourceLocation.fromNamespaceAndPath("minecraft", icon),
                hotkey,
                () -> false,
                () -> false,
                () -> true,
                () -> sendUnitCommand(UnitAction.TOGGLE_SHIP_MODE, TOGGLE_CHECK),
                null,
                List.of(
                        fcs(I18n.get("abilities.reignofnether." + key), true),
                        fcs(""),
                        fcs(I18n.get("abilities.reignofnether." + key + ".tooltip1")),
                        fcs(I18n.get("abilities.reignofnether." + key + ".tooltip2"))
                ),
                this,
                unit
        );
    }

    @Override
    public void use(Level level, Unit unitUsing, BlockPos targetBp) {
        if (unitUsing instanceof ShipPrototype ship)
            ship.toggleMode();
    }

    @Override
    public boolean shouldResetBehaviours() { return false; }
}
