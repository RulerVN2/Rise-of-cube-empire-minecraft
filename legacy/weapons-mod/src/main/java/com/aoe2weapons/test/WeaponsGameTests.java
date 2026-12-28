package com.aoe2weapons.test;

import com.aoe2weapons.WeaponList;
import com.aoe2weapons.WeaponsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** GameTest for the weapons mod (runs on CI: cd weapons-mod && ../gradlew runGameTestServer). */
@GameTestHolder(WeaponsMod.MODID)
@PrefixGameTestTemplate(false)
public class WeaponsGameTests {
    private static final String EMPTY = "empty";

    /** Every listed item (weapons, shields, armour) is registered, and the mod has NOTHING outside the list (no soldiers, buildings...). */
    @GameTest(template = EMPTY)
    public static void onlyWeaponsAreRegistered(GameTestHelper h) {
        java.util.Set<String> want = new java.util.HashSet<>(java.util.Arrays.asList(WeaponList.IDS));
        for (String id : want)
            h.assertTrue(ForgeRegistries.ITEMS.containsKey(new ResourceLocation(WeaponsMod.MODID, id)), "thiếu món " + id);
        for (var e : ForgeRegistries.ITEMS.getEntries())
            if (e.getKey().location().getNamespace().equals(WeaponsMod.MODID))
                h.assertTrue(want.contains(e.getKey().location().getPath()), "có món ngoài danh sách: " + e.getKey().location());
        h.assertTrue(want.size() > 200, "quá ít món: " + want.size());
        h.succeed();
    }

    /** Spears / camels counter cavalry: damage to horses multiplied by the table factor. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void spearsHurtMountedMore(GameTestHelper h) {
        var player = h.makeMockPlayer();
        for (var entry : WeaponList.VS_MOUNTED.entrySet()) {
            var horse = h.spawn(EntityType.HORSE, new BlockPos(2, 2, 2));
            horse.setNoAi(true);
            horse.setHealth(horse.getMaxHealth());
            player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(WeaponsMod.MODID, entry.getKey()))));
            float before = horse.getHealth();
            horse.hurt(h.getLevel().damageSources().playerAttack(player), 4.0F);
            float lost = before - horse.getHealth();
            float want = 4.0F * entry.getValue();
            h.assertTrue(Math.abs(lost - want) < 0.6F, entry.getKey() + ": mất " + lost + " máu, đáng lẽ ~" + want);
            horse.discard();
        }
        h.succeed();
    }

    /** Bows with a factor: fired arrows get the multiplier. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bowArrowsAreBoosted(GameTestHelper h) {
        var player = h.makeMockPlayer();
        var bow = ForgeRegistries.ITEMS.getValue(new ResourceLocation(WeaponsMod.MODID, "archer_bow"));
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(bow));
        var arrow = new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), player);
        double base = arrow.getBaseDamage();
        h.getLevel().addFreshEntity(arrow);
        h.assertTrue(arrow.getBaseDamage() > base + 0.01D, "mũi tên không được nhân sát thương: " + arrow.getBaseDamage() + " vs " + base);
        h.succeed();
    }

    /** Javelins can be thrown and are the weapons mod's entity. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void javelinCanBeThrown(GameTestHelper h) {
        var player = h.makeMockPlayer();
        var jav = ForgeRegistries.ITEMS.getValue(new ResourceLocation(WeaponsMod.MODID, "skirmisher_javelin"));
        var stack = new ItemStack(jav, 2);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        jav.use(h.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
        h.assertTrue(stack.getCount() == 1, "lao không bị trừ sau khi ném: " + stack.getCount());
        h.succeed();
    }

    /** Dyeable armour: default colour when undyed, dye colour when dyed. Shields too. */
    @GameTest(template = EMPTY)
    public static void armorAndShieldsAreDyeable(GameTestHelper h) {
        var helmet = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(WeaponsMod.MODID, "militia_helmet")));
        var shield = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(WeaponsMod.MODID, "militia_shield")));
        for (var st : new ItemStack[]{helmet, shield}) {
            var dye = (net.minecraft.world.item.DyeableLeatherItem) st.getItem();
            h.assertTrue(dye.getColor(st) == 0x3D63B8, st.getItem() + " không có màu mặc định: " + Integer.toHexString(dye.getColor(st)));
            dye.setColor(st, 0x112233);
            h.assertTrue(dye.getColor(st) == 0x112233, st.getItem() + " không nhận màu nhuộm");
        }
        h.succeed();
    }

    /** The Knight set has all 4 pieces and armour adds up by material (3+6+5+2). */
    @GameTest(template = EMPTY)
    public static void armorSetGivesArmorPoints(GameTestHelper h) {
        int total = 0;
        for (String part : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(WeaponsMod.MODID, "knight_" + part));
            h.assertTrue(item instanceof net.minecraft.world.item.ArmorItem, "knight_" + part + " không phải giáp");
            total += ((net.minecraft.world.item.ArmorItem) item).getDefense();
        }
        h.assertTrue(total == 16, "bộ giáp Knight cho " + total + " giáp, đáng lẽ 16");
        h.succeed();
    }
}
