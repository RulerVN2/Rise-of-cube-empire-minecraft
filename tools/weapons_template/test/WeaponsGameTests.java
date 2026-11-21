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

/** GameTest cho mod vũ khí (chạy trên CI: cd weapons-mod && ../gradlew runGameTestServer). */
@GameTestHolder(WeaponsMod.MODID)
@PrefixGameTestTemplate(false)
public class WeaponsGameTests {
    private static final String EMPTY = "empty";

    /** Mọi món trong danh sách (vũ khí, khiên, giáp) đã đăng ký, và mod KHÔNG có thứ gì ngoài danh sách (không lính, công trình...). */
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

    /** Giáo / lạc đà khắc kỵ binh: sát thương lên ngựa nhân đúng hệ số trong bảng. */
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

    /** Cung có hệ số: mũi tên bắn ra nhân sát thương. */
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

    /** Lao ném ra được và là thực thể của mod vũ khí. */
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

    /** Giáp nhuộm được: chưa nhuộm thì có màu mặc định, nhuộm rồi thì lấy màu nhuộm. Khiên cũng vậy. */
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

    /** Mặc đủ bộ giáp thì có chỉ số giáp > 0. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void armorSetGivesArmorPoints(GameTestHelper h) {
        var player = h.makeMockPlayer();
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            String part = switch (slot) { case HEAD -> "helmet"; case CHEST -> "chestplate"; case LEGS -> "leggings"; default -> "boots"; };
            player.setItemSlot(slot, new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(WeaponsMod.MODID, "knight_" + part))));
        }
        h.runAfterDelay(5, () -> {                       // thuộc tính giáp chỉ cập nhật sau vài tick
            h.assertTrue(player.getArmorValue() >= 10, "bộ giáp Knight chỉ cho " + player.getArmorValue() + " giáp");
            h.succeed();
        });
    }
}
