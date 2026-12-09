package com.aoe2mod.client;

import com.aoe2mod.economy.ResourceType;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.entity.VillagerUnit;
import com.aoe2mod.entity.WildGameEntity;
import com.aoe2mod.unit.UnitType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Chỉ số hiển thị của lính / dân làng / kẻ địch (đọc từ thuộc tính đã đồng bộ về client) và biểu tượng vật phẩm của đơn vị. */
public final class UnitStats {
    private UnitStats() {}

    /** Tốc độ thuộc tính Minecraft -> block / giây (0,1 ~ 4,3 block/s). */
    public static double blocksPerSecond(double attr) { return attr * 43.17D; }

    private static double attr(LivingEntity e, Attribute a) {
        var inst = e.getAttribute(a);
        return inst == null ? 0.0D : inst.getValue();
    }

    private static String num(double v) {
        return Math.abs(v - Math.round(v)) < 0.05D ? Integer.toString((int) Math.round(v)) : String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    public static String fmt(double v) { return num(v); }

    /** Giáp hiển thị (thuộc tính ARMOR, đã gồm công nghệ Blacksmith); giáp cung (pierce) là thuộc tính riêng: dùng pierceValue(). */
    public static double armorValue(LivingEntity e) { return attr(e, Attributes.ARMOR); }

    /** Giáp xuyên (pierce armor); thực thể không có thuộc tính này (quái vanilla, người chơi) dùng chung giá trị giáp cận chiến. */
    public static double pierceValue(LivingEntity e) {
        var inst = e.getAttribute(com.aoe2mod.registry.ModAttributes.PIERCE_ARMOR.get());
        return inst == null ? attr(e, Attributes.ARMOR) : inst.getValue();
    }

    public static double speedBps(LivingEntity e) { return blocksPerSecond(attr(e, Attributes.MOVEMENT_SPEED)); }

    public static boolean isHostile(LivingEntity e) { return e instanceof Enemy; }

    /** Cộng thêm từ công nghệ Blacksmith đã nghiên cứu, chỉ cho lính của chính người chơi (client không nhận trường riêng của server). */
    private static com.aoe2mod.tech.SmithBonuses.Total smith(LivingEntity e) {
        var me = net.minecraft.client.Minecraft.getInstance().player;
        if (me != null && e instanceof AoeUnitEntity u && u.getOwnerUUID().map(me.getUUID()::equals).orElse(false)) {
            return com.aoe2mod.tech.SmithBonuses.total(com.aoe2mod.tech.ClientTech.techs, u.getUnit().tags);
        }
        return com.aoe2mod.tech.SmithBonuses.Total.NONE;
    }

    /** Bonus nền văn minh của chủ (chỉ cho lính của chính người chơi): {sát thương %, tầm bắn}. Client không nhận các trường này từ server. */
    private static double[] civBonus(AoeUnitEntity u) {
        var me = net.minecraft.client.Minecraft.getInstance().player;
        double dmg = 0.0D, rng = 0.0D;
        com.aoe2mod.civ.Civ c = com.aoe2mod.civ.Civ.byId(com.aoe2mod.tech.ClientTech.civ);
        if (c != null && me != null && u.getOwnerUUID().map(me.getUUID()::equals).orElse(false)) {
            for (com.aoe2mod.civ.Civ.UnitBonus b : c.units) {
                if (!b.matches(u.getUnit().tags)) continue;
                dmg += b.dmg();
                rng += b.range();
            }
        }
        return new double[]{dmg, rng};
    }

    /** Sát thương một đòn: bắn xa -> sát thương đạn; cận chiến -> thuộc tính tấn công (đã gồm vũ khí). */
    public static double attack(LivingEntity e) {
        if (e instanceof AoeUnitEntity u && u.getUnit().isRanged()) return u.getUnit().projDamage + smith(e).proj();
        if (e instanceof AoeUnitEntity u) {
            // v306: ATTACK_DAMAGE không đồng bộ xuống client (client luôn thấy 1): tự tính = nền + sát thương vũ khí cầm tay + Blacksmith
            var inst = u.getAttribute(Attributes.ATTACK_DAMAGE);
            double v = inst == null ? 1.0D : inst.getBaseValue();
            for (var mod : u.getMainHandItem().getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) {
                if (mod.getOperation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION) v += mod.getAmount();
            }
            return (v + smith(e).melee()) * (1.0D + civBonus(u)[0]);
        }
        return attr(e, Attributes.ATTACK_DAMAGE);
    }

    /** Tầm đánh (block); 0 = cận chiến. */
    public static double range(LivingEntity e) {
        return e instanceof AoeUnitEntity u && u.getUnit().isRanged() ? com.aoe2mod.unit.Balance.range(u.getUnit()) + smith(e).range() + civBonus(u)[1] : 0.0D;
    }

    /** Bốn dòng gọn cho ô thông tin ở thanh dưới: máu / tấn công + giáp / tốc độ + tầm / việc đang làm. */
    public static List<String> compact(LivingEntity e) {
        List<String> out = new ArrayList<>();
        out.add(Component.translatable("gui.aoe2.stat.hp").getString() + " " + num(e.getHealth()) + "/" + num(e.getMaxHealth()));
        String atk = Component.translatable("gui.aoe2.stat.atk").getString(), arm = Component.translatable("gui.aoe2.stat.arm").getString();
        out.add(atk + " " + num(attack(e)) + "  " + arm + " " + num(attr(e, Attributes.ARMOR)) + "  " + Component.translatable("gui.aoe2.stat.parm").getString() + " " + num(pierceValue(e)));
        String spd = Component.translatable("gui.aoe2.stat.spd").getString(), rng = Component.translatable("gui.aoe2.stat.rng").getString();
        out.add(spd + " " + num(blocksPerSecond(attr(e, Attributes.MOVEMENT_SPEED))) + (range(e) > 0 ? "  " + rng + " " + num(range(e)) : ""));
        if (e instanceof VillagerUnit v) {
            ResourceType t = v.shownCarriedType();
            out.add(t != null ? Component.translatable("gui.aoe2.stat.carry", v.shownCarried(), Component.translatable("resource.aoe2." + t.key())).getString()
                    : Component.translatable("profession.aoe2." + v.getProfession().key()).getString());
        }
        return out;
    }

    /** Chú thích đầy đủ khi rê chuột qua một đơn vị. */
    public static List<Component> tooltip(LivingEntity e, boolean mine) {
        List<Component> t = new ArrayList<>();
        t.add(e.getName().copy().withStyle(mine ? ChatFormatting.GOLD : isHostile(e) ? ChatFormatting.RED : ChatFormatting.YELLOW));
        t.add(Component.translatable("gui.aoe2.stat.line.hp", num(e.getHealth()), num(e.getMaxHealth())).withStyle(ChatFormatting.GREEN));
        double a = attack(e);
        if (a > 0) {
            t.add(Component.translatable(range(e) > 0 ? "gui.aoe2.stat.line.atk_ranged" : "gui.aoe2.stat.line.atk", num(a), num(range(e))).withStyle(ChatFormatting.GRAY));
        }
        double arm = attr(e, Attributes.ARMOR);
        double parm = pierceValue(e);
        if (arm > 0 || parm > 0) {
            t.add(Component.translatable("gui.aoe2.stat.line.arm", num(arm)).withStyle(ChatFormatting.GRAY));
            t.add(Component.translatable("gui.aoe2.stat.line.parm", num(parm)).withStyle(ChatFormatting.GRAY));
        }
        t.add(Component.translatable("gui.aoe2.stat.line.spd", num(blocksPerSecond(attr(e, Attributes.MOVEMENT_SPEED)))).withStyle(ChatFormatting.GRAY));
        if (e instanceof VillagerUnit v) {
            t.add(Component.translatable("gui.aoe2.stat.line.job", Component.translatable("profession.aoe2." + v.getProfession().key())).withStyle(ChatFormatting.AQUA));
            ResourceType ct = v.shownCarriedType();
            if (ct != null) {
                t.add(Component.translatable("gui.aoe2.stat.carry", v.shownCarried(), Component.translatable("resource.aoe2." + ct.key())).withStyle(ChatFormatting.AQUA));
            }
        }
        if (e instanceof WildGameEntity) t.add(Component.translatable("gui.aoe2.stat.line.game").withStyle(ChatFormatting.DARK_GREEN));
        t.addAll(info(infoId(e)));
        return t;
    }

    /** Id mô tả của một thực thể (lính -> id UnitType, dân làng -> "villager"); null nếu không có mô tả. */
    public static String infoId(LivingEntity e) {
        if (e instanceof VillagerUnit) return "villager";
        if (e instanceof AoeUnitEntity u) return u.getUnit().id;
        return null;
    }

    private static void wrap(List<Component> out, Component text, int width) {
        var font = net.minecraft.client.Minecraft.getInstance().font;
        for (net.minecraft.network.chat.FormattedText line : font.getSplitter().splitLines(text, width, text.getStyle())) {
            out.add(Component.literal(line.getString()).withStyle(text.getStyle()));
        }
    }

    /** Mô tả kiểu AoE2: đoạn mô tả, mạnh vs, yếu vs, chuỗi nâng cấp (tự xuống dòng). Rỗng nếu không có. */
    public static List<Component> info(String unitId) {
        List<Component> out = new ArrayList<>();
        if (unitId == null) return out;
        String k = "unit.aoe2.info." + com.aoe2mod.unit.UnitNames.key(unitId, com.aoe2mod.tech.ClientTech.civ);   // v546: dân làng mỗi phe một mô tả
        if (!net.minecraft.client.resources.language.I18n.exists(k + ".desc")) k = "unit.aoe2.info." + unitId;
        if (!net.minecraft.client.resources.language.I18n.exists(k + ".desc")) return out;
        wrap(out, Component.translatable(k + ".desc").withStyle(ChatFormatting.WHITE), 190);
        out.add(ScrollTip.DIV);                                                   // v628: đường kẻ giữa mô tả và khối mạnh / yếu
        wrap(out, Component.translatable("gui.aoe2.info.strong", Component.translatable(k + ".strong")).withStyle(ChatFormatting.GREEN), 190);
        wrap(out, Component.translatable("gui.aoe2.info.weak", Component.translatable(k + ".weak")).withStyle(ChatFormatting.RED), 190);
        String up = net.minecraft.client.resources.language.I18n.get(k + ".up");
        if (!up.equals("Does not upgrade.")) wrap(out, Component.translatable("gui.aoe2.info.up", up).withStyle(ChatFormatting.DARK_AQUA), 190);   // bỏ dòng thừa "Does not upgrade."
        if (net.minecraft.client.resources.language.I18n.exists(k + ".credit")) out.add(ScrollTip.DIV);
        if (net.minecraft.client.resources.language.I18n.exists(k + ".credit")) wrap(out, Component.translatable("gui.aoe2.info.credit", Component.translatable(k + ".credit")).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), 190);   // v620: nguồn model / texture / skin
        return out;
    }

    /** v620: mô tả + nguồn (credit) của công trình, hiện trong tooltip menu xây. */
    public static List<Component> buildingInfo(String id) {
        List<Component> out = new ArrayList<>();
        String civKey = "building.aoe2.desc." + id + "." + com.aoe2mod.tech.ClientTech.civ;      // v843: faction-specific text first (The Horde's Mausoleum, Stronghold...), so factions do not read each other's notes
        String key = net.minecraft.client.resources.language.I18n.exists(civKey) ? civKey : "building.aoe2.desc." + id;
        if (net.minecraft.client.resources.language.I18n.exists(key)) wrap(out, Component.translatable(key).withStyle(ChatFormatting.WHITE), 190);
        if (!out.isEmpty() && net.minecraft.client.resources.language.I18n.exists("building.aoe2.credit." + id)) out.add(ScrollTip.DIV);
        if (net.minecraft.client.resources.language.I18n.exists("building.aoe2.credit." + id)) wrap(out, Component.translatable("gui.aoe2.info.credit", Component.translatable("building.aoe2.credit." + id)).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), 190);
        return out;
    }

    /** Có biểu tượng 32x32 cho đơn vị này không (dân làng + mọi UnitType). */
    public static boolean hasIcon(String id) { return id != null && (id.equals("villager") || unitType(id) != null); }

    /** Vẽ biểu tượng đơn vị (textures/gui/unit/<id>.png) hoặc công nghệ (id dạng "tech/<id>" -> textures/gui/tech/<id>.png), 32x32, thu/phóng về size x size. */
    public static void drawIcon(net.minecraft.client.gui.GuiGraphics g, String id, int x, int y, int size) {
        if (!id.startsWith("tech/") && VanillaIcons.drawUnit(g, id, x, y, size)) return;                 // v523: icon đơn vị Human / Nomad lấy từ vật phẩm vanilla
        if (id.startsWith("tech/") && VanillaIcons.drawTech(g, id.substring(5), x, y, size)) return;   // v514: công nghệ Human/Nomad dùng vật phẩm vanilla
        String path = id.startsWith("tech/") ? "textures/gui/" + id + ".png" : "textures/gui/unit/" + id + ".png";
        ResourceLocation tex = new ResourceLocation("aoe2", path);
        if (!id.startsWith("tech/") && !hasTexture(tex)) {                                      // v798: no icon file: weapon item (or sword) instead of the magenta missing-texture square
            ItemStack st = iconOfUnit(id);
            VanillaIcons.item(g, st.isEmpty() ? new ItemStack(net.minecraft.world.item.Items.IRON_SWORD) : st, x, y, size, 0.0F);
            return;
        }
        g.blit(tex, x, y, size, size, 0, 0, 32, 32, 32, 32);
    }

    private static final java.util.Map<ResourceLocation, Boolean> TEX_OK = new java.util.HashMap<>();

    private static boolean hasTexture(ResourceLocation tex) {
        return TEX_OK.computeIfAbsent(tex, t -> net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(t).isPresent());
    }

    /** Có biểu tượng pixel cho công nghệ này không (mọi công nghệ trong Techs đều có). */
    public static boolean hasTechIcon(String techId) { return com.aoe2mod.tech.Techs.byId(techId) != null; }

    /** Tìm UnitType theo id; null nếu không có. */
    public static UnitType unitType(String id) {
        for (UnitType u : UnitType.values()) if (u.id.equals(id)) return u;
        return null;
    }

    /** Biểu tượng vật phẩm của mod (aoe2:<name>); rỗng nếu chưa đăng ký. */
    public static ItemStack modItem(String name) {
        var item = ForgeRegistries.ITEMS.getValue(name.indexOf(':') >= 0 ? new ResourceLocation(name) : new ResourceLocation("aoe2", name));
        return item == null || item == net.minecraft.world.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    /** Biểu tượng của một đơn vị huấn luyện được: vũ khí của nó (dân làng: cuốc sắt). */
    public static ItemStack iconOfUnit(String id) {
        if (id.equals("villager")) return new ItemStack(net.minecraft.world.item.Items.IRON_HOE);
        if (id.equals("trade_cart")) return new ItemStack(net.minecraft.world.item.Items.MINECART);
        UnitType u = unitType(id);
        if (u == null) return ItemStack.EMPTY;
        ItemStack s = modItem(u.weapon);
        return s.isEmpty() ? new ItemStack(net.minecraft.world.item.Items.IRON_SWORD) : s;
    }

    /** Chú thích chỉ số cho một món huấn luyện (HP, tốc độ, sát thương xa, tầm). */
    public static List<Component> recipeStats(String unitId) {
        List<Component> out = new ArrayList<>();
        if (unitId.equals("villager")) {
            out.add(Component.translatable("gui.aoe2.stat.line.hp", "20", "20").withStyle(ChatFormatting.GREEN));
            out.add(Component.translatable("gui.aoe2.stat.line.spd", num(blocksPerSecond(0.26D))).withStyle(ChatFormatting.GRAY));
            out.addAll(info(unitId));
            return out;
        }
        UnitType u = unitType(unitId);
        if (u == null) return out;
        out.add(Component.translatable("gui.aoe2.stat.line.hp", num(u.health), num(u.health)).withStyle(ChatFormatting.GREEN));
        if (u.isRanged()) {
            var sm = com.aoe2mod.tech.SmithBonuses.total(com.aoe2mod.tech.ClientTech.techs, u.tags);
            out.add(Component.translatable("gui.aoe2.stat.line.atk_ranged", num(u.projDamage + sm.proj()), num(u.style.range + sm.range())).withStyle(ChatFormatting.GRAY));
        }
        out.add(Component.translatable("gui.aoe2.stat.line.spd", num(blocksPerSecond(u.speed))).withStyle(ChatFormatting.GRAY));
        out.addAll(info(unitId));
        return out;
    }
}
