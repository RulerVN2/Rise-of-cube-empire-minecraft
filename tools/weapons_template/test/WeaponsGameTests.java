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

    /** Mọi vũ khí trong danh sách đã đăng ký, và mod KHÔNG có thứ gì ngoài vũ khí. */
    @GameTest(template = EMPTY)
    public static void onlyWeaponsAreRegistered(GameTestHelper h) {
        java.util.Set<String> want = new java.util.HashSet<>(java.util.Arrays.asList(WeaponList.IDS));
        for (String id : want)
            h.assertTrue(ForgeRegistries.ITEMS.containsKey(new ResourceLocation(WeaponsMod.MODID, id)), "thiếu vũ khí " + id);
        for (var e : ForgeRegistries.ITEMS.getEntries())
            if (e.getKey().location().getNamespace().equals(WeaponsMod.MODID))
                h.assertTrue(want.contains(e.getKey().location().getPath()), "có món không phải vũ khí: " + e.getKey().location());
        h.assertTrue(want.size() > 50, "quá ít vũ khí: " + want.size());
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
}
