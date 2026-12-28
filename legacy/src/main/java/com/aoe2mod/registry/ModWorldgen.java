package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.world.ArabiaChunkGenerator;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** The mod's world generators (chosen on the world creation screen, World Type). */
public final class ModWorldgen {
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, Aoe2Mod.MODID);

    public static final RegistryObject<Codec<? extends ChunkGenerator>> ARABIA =
            CHUNK_GENERATORS.register("arabia", () -> ArabiaChunkGenerator.CODEC);

    private ModWorldgen() {}
}
