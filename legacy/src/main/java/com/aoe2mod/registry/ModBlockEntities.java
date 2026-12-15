package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.DepositBlockEntity;
import com.aoe2mod.block.OwnedBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Aoe2Mod.MODID);

    public static final RegistryObject<BlockEntityType<OwnedBlockEntity>> OWNED = BLOCK_ENTITIES.register("owned",
            () -> BlockEntityType.Builder.of(OwnedBlockEntity::new,
                    ModBlocks.AREAS.values().stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<DepositBlockEntity>> DEPOSIT = BLOCK_ENTITIES.register("deposit",
            () -> BlockEntityType.Builder.of(DepositBlockEntity::new,
                    ModBlocks.DEPOSITS.values().stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));

    public static final RegistryObject<BlockEntityType<com.aoe2mod.block.ConstructionSiteBlockEntity>> SITE = BLOCK_ENTITIES.register("construction_site",
            () -> BlockEntityType.Builder.of(com.aoe2mod.block.ConstructionSiteBlockEntity::new,
                    ModBlocks.CONSTRUCTION_SITE.get()).build(null));
}
