package com.aoe2mod.registry;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.DepositBlock;
import com.aoe2mod.block.OwnedBlock;
import com.aoe2mod.economy.DepositKind;
import com.aoe2mod.economy.AreaKind;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Aoe2Mod.MODID);

    public static final Map<AreaKind, RegistryObject<Block>> AREAS = new EnumMap<>(AreaKind.class);

    public static final Map<DepositKind, RegistryObject<Block>> DEPOSITS = new EnumMap<>(DepositKind.class);

    static {
        for (DepositKind kind : DepositKind.values()) {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of().strength(2.5F, 6.0F).noLootTable();
            switch (kind) {
                case BERRIES -> props = props.sound(SoundType.SWEET_BERRY_BUSH).strength(0.5F).noOcclusion().noCollission().isSuffocating((st, g, p) -> false).isViewBlocking((st, g, p) -> false);
                case FISH -> props = props.sound(SoundType.WET_GRASS).strength(0.5F).noOcclusion().noCollission().isSuffocating((st, g, p) -> false).isViewBlocking((st, g, p) -> false);
                default -> props = props.sound(SoundType.STONE);
            }
            BlockBehaviour.Properties finalProps = props;
            DEPOSITS.put(kind, BLOCKS.register(kind.id, () -> new DepositBlock(kind, finalProps)));
        }
    }

    static {
        for (AreaKind kind : AreaKind.values()) {
            AREAS.put(kind, BLOCKS.register(kind.id, () -> {
                BlockBehaviour.Properties props = BlockBehaviour.Properties.of().strength(2.0F, 6.0F).sound(SoundType.WOOD);
                if (!kind.placeable) props = props.noLootTable();
                if (kind.isGate()) props = props.noCollission().noOcclusion();        // the gate core sits in the passage: passable
                return new OwnedBlock(kind, props);
            }));
        }
    }

    /** v824: RoN walkable magma floor left by big Magma Cubes (no item). */
    public static final RegistryObject<Block> WALKABLE_MAGMA = BLOCKS.register("walkable_magma_block",
            () -> new com.aoe2mod.block.WalkableMagmaBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)));
    public static final RegistryObject<Block> CONSTRUCTION_SITE = BLOCKS.register("construction_site",
            () -> new com.aoe2mod.block.ConstructionSiteBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F).sound(SoundType.SCAFFOLDING).noLootTable().noOcclusion()));

    public static final RegistryObject<Block> FIELD_SOIL = BLOCKS.register("field_soil",
            () -> new com.aoe2mod.block.FieldSoilBlock(BlockBehaviour.Properties.of()
                    .strength(0.6F).sound(SoundType.GRAVEL).noLootTable().isViewBlocking((s, l, p) -> true).isSuffocating((s, l, p) -> true)));

    public static final RegistryObject<Block> FIELD_CROP = BLOCKS.register("field_crop",
            () -> new com.aoe2mod.block.FieldCropBlock(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.WHEAT).noLootTable()));

    /** v663: decorative glowing portal of Nether buildings (see NetherGateBlock). */
    public static final RegistryObject<Block> NETHER_GATE = BLOCKS.register("nether_gate",
            () -> new com.aoe2mod.block.NetherGateBlock(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.NETHER_PORTAL).noLootTable()));
}
