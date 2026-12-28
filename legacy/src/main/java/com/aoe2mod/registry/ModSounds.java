package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** The mod's own sounds (assets/aoe2/sounds.json + sounds/*.ogg). */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Aoe2Mod.MODID);

    /** Under attack horn (Reign of Nether's `under_attack` sound, GPL-3.0; see CREDITS). */
    public static final RegistryObject<SoundEvent> ALERT = SOUNDS.register("alert",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "alert")));

    /** v815: dawn / dusk (dawn_rooster, dusk_wolf of Reign of Nether, GPL-3.0; see CREDITS). */
    public static final RegistryObject<SoundEvent> DAWN_ROOSTER = SOUNDS.register("dawn_rooster",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "dawn_rooster")));
    public static final RegistryObject<SoundEvent> DUSK_WOLF = SOUNDS.register("dusk_wolf",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "dusk_wolf")));

    /** Victory / defeat sounds (from Reign of Nether, GPL-3.0; see CREDITS). */
    public static final RegistryObject<SoundEvent> VICTORY = SOUNDS.register("victory",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "victory")));
    public static final RegistryObject<SoundEvent> DEFEAT = SOUNDS.register("defeat",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "defeat")));

    /** Gunfire (ewewukek's MusketMod, MIT; base sound CC0, see CREDITS.md). */
    public static final RegistryObject<SoundEvent> MUSKET_FIRE = SOUNDS.register("musket_fire",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "musket_fire")));
    public static final RegistryObject<SoundEvent> BLUNDERBUSS_FIRE = SOUNDS.register("blunderbuss_fire",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "blunderbuss_fire")));

    /** v885: RoN sounds: alliance / war / message / trade (ally, enemy, chat, sell_item from Reign of Nether, GPL-3.0; see CREDITS). */
    public static final RegistryObject<SoundEvent> ALLY = SOUNDS.register("ally",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "ally")));
    public static final RegistryObject<SoundEvent> ENEMY = SOUNDS.register("enemy",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "enemy")));
    public static final RegistryObject<SoundEvent> CHAT = SOUNDS.register("chat",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "chat")));
    public static final RegistryObject<SoundEvent> SELL_ITEM = SOUNDS.register("sell_item",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Aoe2Mod.MODID, "sell_item")));

    /** Gunshot by unit: Rocket Soldier = blunderbuss, others = musket. */
    public static SoundEvent gunFire(String unitId) {
        return (unitId.equals("rocket_soldier") ? BLUNDERBUSS_FIRE : MUSKET_FIRE).get();
    }

    private ModSounds() {}
}
