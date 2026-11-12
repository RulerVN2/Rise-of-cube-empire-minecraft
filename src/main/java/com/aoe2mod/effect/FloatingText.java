package com.aoe2mod.effect;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Chữ nổi bay lên rồi tan ("+10 Wood" khi dân làng nộp tài nguyên...). Dùng thực thể TextDisplay của vanilla, tự xóa sau ~1,5 giây.
 */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class FloatingText {
    private static final int LIFE = 30;

    private record Live(Entity entity, double x, double y, double z, int[] age) {}

    private static final List<Live> LIVE = new ArrayList<>();

    private FloatingText() {}

    public static void spawn(ServerLevel level, double x, double y, double z, Component text) {
        Entity e = EntityType.TEXT_DISPLAY.create(level);
        if (e == null) return;
        CompoundTag tag = e.saveWithoutId(new CompoundTag());
        tag.put("text", StringTag.valueOf(Component.Serializer.toJson(text)));
        tag.putString("billboard", "center");
        tag.putInt("background", 0);
        tag.putByte("shadow", (byte) 1);
        tag.putInt("line_width", 200);
        tag.putFloat("view_range", 0.5F);
        e.load(tag);
        e.setPos(x, y, z);
        e.setNoGravity(true);
        level.addFreshEntity(e);
        synchronized (LIVE) {
            LIVE.add(new Live(e, x, y, z, new int[]{0}));
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        synchronized (LIVE) {
            Iterator<Live> it = LIVE.iterator();
            while (it.hasNext()) {
                Live l = it.next();
                if (l.entity().isRemoved()) { it.remove(); continue; }
                int a = ++l.age()[0];
                if (a >= LIFE) {
                    l.entity().discard();
                    it.remove();
                } else {
                    l.entity().setPos(l.x(), l.y() + a * 0.045D, l.z());
                }
            }
        }
    }
}
