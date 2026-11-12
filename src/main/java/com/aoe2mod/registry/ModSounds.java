package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Âm thanh riêng của mod (assets/aoe2/sounds.json + sounds/*.ogg). */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Aoe2Mod.MODID);

    /** Tiếng tù và báo đang bị tấn công (tự tổng hợp, không dùng âm thanh của AoE2). */
    public static final RegistryObject<SoundEvent> ALERT = SOUNDS.register("alert",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "alert")));

    /** Nhạc mở đầu khi ván bắt đầu (file do người dùng cung cấp, stream từ đĩa). */
    public static final RegistryObject<SoundEvent> MATCH_START = SOUNDS.register("match_start",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "match_start")));

    private ModSounds() {}
}
