package com.aoe2mod.client;

import com.aoe2mod.ability.UnitAbilities;
import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * v815: RoN ability buttons for the selected units (one row above the command grid). Left click casts (or arms a targeted ability: then left click
 * on the ground, right click cancels), right click toggles autocast where RoN allows it. Cooldown is drawn as a dark overlay, autocast as a green
 * frame, an active mode / raised shield as a yellow frame.
 */
public final class AbilityBar {
    private AbilityBar() {}

    public static final int SIZE = 18, GAP = 2;
    /** Targeted ability waiting for a ground click (null = none). */
    public static String armed;
    private static int[] armedIds = new int[0];

    public record Slot(UnitAbilities.Ab ab, long cdUntil, boolean auto, boolean active) {}

    /** Abilities of the selected units (research done), merged: the soonest-ready cooldown, autocast/active of any unit. */
    public static List<Slot> slots(Collection<Integer> selected) {
        Minecraft mc = Minecraft.getInstance();
        Map<String, Slot> out = new LinkedHashMap<>();
        if (mc.level == null) return List.of();
        for (int id : selected) {
            if (!(mc.level.getEntity(id) instanceof AoeUnitEntity u)) continue;
            Map<String, long[]> st = parse(u.getAbilitySync());
            for (UnitAbilities.Ab a : UnitAbilities.of(u.getUnit().id)) {
                if (!UnitAbilities.available(a, com.aoe2mod.tech.ClientTech.techs)) continue;
                long[] s = st.getOrDefault(a.id(), new long[]{0, a.autoDefault() ? 1 : 0, a.id().equals("fangs_line") ? 1 : 0});
                Slot prev = out.get(a.id());
                long cd = prev == null ? s[0] : Math.min(prev.cdUntil, s[0]);
                out.put(a.id(), new Slot(a, cd, (prev != null && prev.auto) || s[1] == 1, (prev != null && prev.active) || s[2] == 1));
            }
        }
        return new ArrayList<>(out.values());
    }

    private static Map<String, long[]> parse(String s) {
        Map<String, long[]> m = new LinkedHashMap<>();
        if (s == null || s.isEmpty()) return m;
        for (String part : s.split(";")) {
            String[] f = part.split(":");
            if (f.length < 4) continue;
            try { m.put(f[0], new long[]{Long.parseLong(f[1]), Long.parseLong(f[2]), Long.parseLong(f[3])}); } catch (NumberFormatException ignored) {}
        }
        return m;
    }

    public static int width(int n) { return n * (SIZE + GAP); }

    /** Draws the bar; returns the tooltip of the hovered slot or null. */
    public static List<Component> draw(GuiGraphics g, Font font, List<Slot> slots, int x, int y, int mx, int my) {
        Minecraft mc = Minecraft.getInstance();
        long now = mc.level == null ? 0 : mc.level.getGameTime();
        List<Component> tip = null;
        for (int i = 0; i < slots.size(); i++) {
            Slot s = slots.get(i);
            int bx = x + i * (SIZE + GAP);
            boolean hover = mx >= bx && mx < bx + SIZE && my >= y && my < y + SIZE;
            g.fill(bx, y, bx + SIZE, y + SIZE, hover ? 0xE0404850 : 0xE0202428);
            g.renderItem(new ItemStack(s.ab().icon()), bx + 1, y + 1);
            long left = s.cdUntil() - now;
            if (left > 0 && s.ab().cd() > 0) {
                int h = (int) Math.ceil(SIZE * Math.min(1.0D, (double) left / s.ab().cd()));
                g.fill(bx, y + SIZE - h, bx + SIZE, y + SIZE, 0xA0000000);
                String sec = String.valueOf((left + 19) / 20);
                g.drawString(font, sec, bx + SIZE - font.width(sec) - 1, y + SIZE - 9, 0xFFFFFFFF, true);
            }
            int frame = armed != null && armed.equals(s.ab().id()) ? 0xFFFF4040 : s.active() ? 0xFFFFD040 : s.auto() ? 0xFF40E040 : 0xFF000000;
            g.renderOutline(bx, y, SIZE, SIZE, frame);
            if (hover) {
                tip = new ArrayList<>();
                tip.add(Component.translatable("ability.aoe2." + s.ab().id()));
                tip.add(Component.translatable("ability.aoe2." + s.ab().id() + ".desc").withStyle(net.minecraft.ChatFormatting.GRAY));
                if (s.ab().cd() > 0) tip.add(Component.translatable("gui.aoe2.ability.cooldown", s.ab().cd() / 20).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
                if (s.ab().canAuto()) tip.add(Component.translatable(s.auto() ? "gui.aoe2.ability.auto_on" : "gui.aoe2.ability.auto_off").withStyle(net.minecraft.ChatFormatting.GREEN));
            }
        }
        return tip;
    }

    public static int slotAt(List<Slot> slots, int x, int y, double mx, double my) {
        if (my < y || my >= y + SIZE || mx < x) return -1;
        int i = (int) ((mx - x) / (SIZE + GAP));
        if (i >= slots.size() || mx - x - i * (SIZE + GAP) >= SIZE) return -1;
        return i;
    }

    /** Click on slot i of the bar. */
    public static void click(Slot s, int[] ids, int button) {
        if (button == 1) {
            if (s.ab().canAuto()) ModNetwork.CHANNEL.sendToServer(new ModNetwork.UseAbility(ids, s.ab().id(), BlockPos.ZERO, false, true));
            return;
        }
        if (s.ab().target() == UnitAbilities.Target.POINT) {
            armed = s.ab().id();
            armedIds = ids;
            Minecraft.getInstance().player.displayClientMessage(Component.translatable("gui.aoe2.ability.target", Component.translatable("ability.aoe2." + armed)), true);
            return;
        }
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.UseAbility(ids, s.ab().id(), BlockPos.ZERO, false, false));
    }

    /** Ground click while a targeted ability is armed. */
    public static void fire(BlockPos at) {
        if (armed == null) return;
        ModNetwork.CHANNEL.sendToServer(new ModNetwork.UseAbility(armedIds, armed, at, true, false));
        armed = null;
    }

    public static void cancel() { armed = null; }
}
