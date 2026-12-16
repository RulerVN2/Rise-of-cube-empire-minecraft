package com.solegendary.reignofnether.building;

import com.solegendary.reignofnether.ReignOfNether;
import com.solegendary.reignofnether.blocks.BlockUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// a class for static functions related to reading building NBT data (as created by Structure Blocks)

public class BuildingBlockData {

    public static ArrayList<BuildingBlock> getBuildingBlocksFromNbt(String structureName, LevelAccessor level) {
        ResourceManager resourceManager;
        if (level.isClientSide())
            resourceManager = Minecraft.getInstance().getResourceManager();
        else
            resourceManager = level.getServer().getResourceManager();

        CompoundTag nbt = getBuildingNbt(structureName, resourceManager);

        ArrayList<BuildingBlock> blocks = getBuildingBlocksFromNbt(nbt);
        // ROCE structures from the old mod carry an underground foundation row at y=-1 (a patch of cobblestone / coarse dirt meant to
        // replace the ground). Placed with RoN's +1 offset that row lands IN the ground, so the placement check saw it clipping into the
        // grass ("ground not flat" on perfectly flat ground). Drop it: the building then rests on the ground like every RoN building.
        if (structureName.startsWith("roce_")) {
            blocks.removeIf(b -> b.getBlockPos().getY() < 0);
            fillCentreHole(structureName, nbt, blocks);
        }
        return blocks;
    }

    /** The old mod kept a "core" marker block in the middle of the floor; the import turned it into air, leaving a one-block hole
     *  surrounded by floor. Fill it with the floor block around it (centre of the ground layer only; portals keep their own centre). */
    private static void fillCentreHole(String structureName, CompoundTag nbt, ArrayList<BuildingBlock> blocks) {
        if (structureName.contains("portal") || nbt == null || !nbt.contains("size")) return;
        ListTag size = nbt.getList("size", 3);
        BlockPos centre = new BlockPos(size.getInt(0) / 2, 0, size.getInt(2) / 2);
        Map<BlockPos, BlockState> at = new java.util.HashMap<>();
        for (BuildingBlock b : blocks) if (b.getBlockPos().getY() == 0) at.put(b.getBlockPos(), b.getBlockState());
        BlockState here = at.get(centre);
        if (here != null && !here.isAir()) return;
        Map<BlockState, Integer> votes = new java.util.HashMap<>();
        for (BlockPos n : new BlockPos[]{centre.east(), centre.west(), centre.north(), centre.south()}) {
            BlockState st = at.get(n);
            if (st == null || st.isAir() || !st.isSolid()) return;     // not an enclosed hole in a solid floor
            votes.merge(st, 1, Integer::sum);
        }
        BlockState fill = java.util.Collections.max(votes.entrySet(), Map.Entry.comparingByValue()).getKey();
        blocks.removeIf(b -> b.getBlockPos().equals(centre));
        blocks.add(new BuildingBlock(centre, fill, null));
    }

    public static ArrayList<BuildingBlock> getBuildingBlocksFromNbt(CompoundTag nbt) {
        ArrayList<BuildingBlock> blocks = new ArrayList<>();

        // load in blocks (list of blockPos and their palette index)
        ListTag blocksNbt = nbt.getList("blocks", 10);

        ArrayList<BlockState> palette = getBuildingPalette(nbt);

        for(int i = 0; i < blocksNbt.size(); i++) {
            CompoundTag blockNbt = blocksNbt.getCompound(i);
            ListTag blockPosNbt = blockNbt.getList("pos", 3);

            BlockPos bp = new BlockPos(
                    blockPosNbt.getInt(0),
                    blockPosNbt.getInt(1),
                    blockPosNbt.getInt(2)
            );
            BlockState bs = palette.get(blockNbt.getInt("state"));
            CompoundTag bNbt = null;
            if (blockNbt.contains("nbt")) {
                bNbt = blockNbt.getCompound("nbt");
            }
            if (BlockUtils.isFallingLogBlock(bs))
                bs = BlockUtils.getNonFallingLog(bs);

            if (bs.getBlock() != Blocks.WATER || bs.getFluidState().isSource())
                blocks.add(new BuildingBlock(bp, bs, bNbt));
        }
        return blocks;
    }

    // structures ship in the mod jar, so parsed NBT is cached per structure name
    // callers get a copy since block sub-tags can be mutated (eg. by BlockEntity.loadStatic)
    private static final Map<String, CompoundTag> nbtCache = new ConcurrentHashMap<>();

    public static CompoundTag getBuildingNbt(String structureName, ResourceManager resManager) {
        CompoundTag cached = nbtCache.computeIfAbsent(structureName, name -> readBuildingNbt(name, resManager));
        return cached != null ? cached.copy() : null;
    }

    private static CompoundTag readBuildingNbt(String structureName, ResourceManager resManager) {
        ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("reignofnether", "structures/" + structureName + ".nbt");
        Optional<Resource> rs = resManager.getResource(rl);
        if (rs.isEmpty()) return null;
        try (InputStream is = rs.get().open()) {
            return NbtIo.readCompressed(is);
        } catch (IOException e) {
            ReignOfNether.LOGGER.error(e.getMessage(), e);
            return null;
        }
    }

    public static ArrayList<BlockState> getBuildingPalette(CompoundTag nbt) {
        ArrayList<BlockState> palette = new ArrayList<>();
        // load in palette (list of unique block states)
        ListTag paletteNbt = nbt.getList("palette", 10);
        for(int i = 0; i < paletteNbt.size(); i++) {
            palette.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), paletteNbt.getCompound(i)));
        }
        return palette;
    }
}
