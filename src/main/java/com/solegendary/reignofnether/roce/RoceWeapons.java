package com.solegendary.reignofnether.roce;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

/** Melee weapons of units. A melee hit deals the unit's attack damage PLUS the attack damage of the item in its hand (AttackerUnit.getWeaponDamageModifier),
 *  so a plain vanilla iron axe silently adds 8. RoN gives its own soldiers items with that bonus set to 0; use these for every new melee unit too. */
public final class RoceWeapons {
    private RoceWeapons() {}

    /** a weapon that is only for looks: the unit deals exactly its own attack damage */
    public static ItemStack looksOnly(ItemStack stack) { return withBonus(stack, 0); }

    /** a weapon that adds exactly this much to melee hits (not to projectiles or building damage) */
    public static ItemStack withBonus(ItemStack stack, double bonus) {
        stack.addAttributeModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier("roce_weapon", bonus, AttributeModifier.Operation.ADDITION), EquipmentSlot.MAINHAND);
        return stack;
    }
}
