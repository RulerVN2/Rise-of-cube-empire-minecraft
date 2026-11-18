package com.aoe2mod.world;

import com.aoe2mod.economy.DepositKind;
import com.aoe2mod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.NoiseColumn;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Map Arabia cho RTS: đất khô gần phẳng với đồi thoải, ao nhỏ, rừng thành cụm, mỏ vàng/đá rải đều,
 * mỗi người một khu xuất phát phẳng ở góc map (đối xứng). Ngoài biên là biển. Không hang, không cấu trúc.
 */
public class ArabiaChunkGenerator extends ChunkGenerator {
    public static final Codec<ArabiaChunkGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource),
            Codec.intRange(128, 1024).fieldOf("size").forGetter(g -> g.layout.size),
            Codec.intRange(1, 8).fieldOf("players").forGetter(g -> g.layout.players)
    ).apply(i, i.stable(ArabiaChunkGenerator::new)));

    private final ArabiaLayout layout;

    public ArabiaChunkGenerator(BiomeSource biomeSource, int size, int players) {
        super(biomeSource);
        this.layout = new ArabiaLayout(size, players);
    }

    public ArabiaLayout layout() { return layout; }

    @Override
    protected Codec<? extends ChunkGenerator> codec() { return CODEC; }

    private static double clamp(double v) { return Math.max(-1.5, Math.min(1.5, v)); }

    private int heightAt(RandomState rs, int x, int z) {
        if (layout.ron) return RonMap.get().ground(x, z);
        NormalNoise n = rs.getOrCreateNoise(Noises.SURFACE);
        return layout.height(x, z,
                (px, pz) -> clamp(n.getValue(px * 0.6, 0, pz * 0.6)),
                (px, pz) -> clamp(n.getValue(px * 2.3 + 1000, 0, pz * 2.3 + 1000)));
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState rs, BiomeManager biomes,
                             StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState rs, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        ChunkPos cp = region.getCenter();
        Holder<Biome> biome = region.getBiome(cp.getWorldPosition().atY(region.getMaxBuildHeight() - 1));
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
        random.setDecorationSeed(region.getSeed(), cp.getMinBlockX(), cp.getMinBlockZ());
        NaturalSpawner.spawnMobsForChunkGeneration(region, biome, cp, random);
    }

    @Override
    public int getGenDepth() { return ArabiaLayout.GEN_DEPTH; }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState rs,
                                                        StructureManager structures, ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockState stone = Blocks.STONE.defaultBlockState(), dirt = Blocks.DIRT.defaultBlockState();
        BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState(), sand = Blocks.SAND.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = cp.getMinBlockX() + lx, z = cp.getMinBlockZ() + lz;
                int h = heightAt(rs, x, z);
                boolean beach = !layout.ron && h <= ArabiaLayout.SEA + 1;
                int ronTop = layout.ron ? RonMap.get().surface(x, z) : -1;           // RoN Arabia: 0 cát, 1 cỏ, 2 đất
                chunk.setBlockState(mp.set(x, ArabiaLayout.MIN_Y, z), Blocks.BEDROCK.defaultBlockState(), false);
                for (int y = ArabiaLayout.MIN_Y + 1; y <= h - 4; y++) chunk.setBlockState(mp.set(x, y, z), stone, false);
                for (int y = Math.max(ArabiaLayout.MIN_Y + 1, h - 3); y < h; y++) chunk.setBlockState(mp.set(x, y, z), beach || ronTop == 0 ? sand : dirt, false);
                BlockState top = ronTop >= 0 ? (ronTop == 0 ? sand : ronTop == 1 ? grass : dirt) : beach ? sand : grass;
                chunk.setBlockState(mp.set(x, h, z), top, false);
                oceanFloor.update(lx, h, lz, top);
                surface.update(lx, h, lz, top);
                if (h < ArabiaLayout.SEA) {
                    for (int y = h + 1; y <= ArabiaLayout.SEA; y++) chunk.setBlockState(mp.set(x, y, z), water, false);
                    surface.update(lx, ArabiaLayout.SEA, lz, water);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    /** Sau khi có địa hình: đặt mỏ, bụi quả và cây theo bố cục (chỉ vật có gốc nằm trong chunk này). */
    @Override
    public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        super.applyBiomeDecoration(level, chunk, structures);
        if (layout.ron) { placeRon(level, chunk); return; }
        ChunkPos cp = chunk.getPos();
        int minX = cp.getMinBlockX(), minZ = cp.getMinBlockZ();
        List<ArabiaLayout.Spot> spots = layout.spots(level.getSeed(), minX, minZ, minX + 15, minZ + 15);
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setDecorationSeed(level.getSeed(), minX, minZ);
        Registry<ConfiguredFeature<?, ?>> features = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        ConfiguredFeature<?, ?> oak = features.get(TreeFeatures.OAK), acacia = features.get(TreeFeatures.ACACIA);
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        // mỏ và bụi quả trước, cây sau (cây sẽ tự né ô đã có khối)
        for (ArabiaLayout.Spot s : spots) {
            if (s.kind() == ArabiaLayout.TREE) continue;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, s.x(), s.z());
            mp.set(s.x(), y, s.z());
            if (!level.getBlockState(mp).isAir() || !level.getBlockState(mp.below()).is(Blocks.GRASS_BLOCK)) continue;
            DepositKind kind = switch (s.kind()) {
                case ArabiaLayout.GOLD -> DepositKind.GOLD;
                case ArabiaLayout.STONE -> DepositKind.STONE;
                default -> DepositKind.BERRIES;
            };
            level.setBlock(mp, ModBlocks.DEPOSITS.get(kind).get().defaultBlockState(), 2);
        }
        List<BlockPos> trunks = new java.util.ArrayList<>();
        List<Boolean> trunkAcacia = new java.util.ArrayList<>();
        for (ArabiaLayout.Spot s : spots) {
            if (s.kind() != ArabiaLayout.TREE) continue;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, s.x(), s.z());
            mp.set(s.x(), y, s.z());
            if (!level.getBlockState(mp).isAir() || !level.getBlockState(mp.below()).is(Blocks.GRASS_BLOCK)) continue;
            boolean useAcacia = random.nextInt(100) < 55;
            ConfiguredFeature<?, ?> tree = useAcacia ? acacia : oak;
            if (tree != null && tree.place(level, this, random, mp.immutable()) && level.getBlockState(mp).is(net.minecraft.tags.BlockTags.LOGS)) {
                trunks.add(mp.immutable());
                trunkAcacia.add(useAcacia);
            }
        }
        // sau khi mọi cây đã mọc mới bao lá quanh gốc (nếu bao trước, lá của cây này sẽ chiếm chỗ của cây kế bên)
        for (int i = 0; i < trunks.size(); i++) ForestHalo.surround(level, trunks.get(i), trunkAcacia.get(i));
    }

    /** RoN Arabia: đặt cây vân sam, bãi bí ngô, cỏ, mỏ vàng / đá đã nướng sẵn cho các cột thuộc chunk này, rồi bao lá chặn đường quanh gốc cây. */
    private void placeRon(WorldGenLevel level, ChunkAccess chunk) {
        ChunkPos cp = chunk.getPos();
        RonMap map = RonMap.get();
        BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
        BlockState leaf = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, false);
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        List<BlockPos> trunks = new java.util.ArrayList<>();
        for (RonMap.Obj o : map.inChunk(cp.x, cp.z)) {
            switch (o.type()) {
                case RonMap.LOG -> {
                    level.setBlock(mp.set(o.x(), o.y(), o.z()), log, 2);
                    if (o.y() == map.ground(o.x(), o.z()) + 1) trunks.add(mp.immutable());
                }
                case RonMap.LEAF -> level.setBlock(mp.set(o.x(), o.y(), o.z()),
                        leaf.setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, Math.max(1, Math.min(7, o.aux()))), 2);
                case RonMap.PUMPKIN -> level.setBlock(mp.set(o.x(), o.y(), o.z()), Blocks.PUMPKIN.defaultBlockState(), 2);
                case RonMap.GRASS -> {
                    mp.set(o.x(), map.ground(o.x(), o.z()) + 1, o.z());
                    if (level.getBlockState(mp).isAir()) level.setBlock(mp, Blocks.GRASS.defaultBlockState(), 2);
                }
                case RonMap.GOLD, RonMap.STONE -> level.setBlock(mp.set(o.x(), map.ground(o.x(), o.z()) + 1, o.z()),
                        ModBlocks.DEPOSITS.get(o.type() == RonMap.GOLD ? DepositKind.GOLD : DepositKind.STONE).get().defaultBlockState(), 2);
                default -> { }
            }
        }
        for (BlockPos t : trunks) ForestHalo.surround(level, t, Blocks.SPRUCE_LEAVES);
    }

    @Override
    public int getSeaLevel() { return ArabiaLayout.SEA; }

    @Override
    public int getMinY() { return ArabiaLayout.MIN_Y; }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor accessor, RandomState rs) {
        int h = heightAt(rs, x, z);
        return switch (type) {
            case WORLD_SURFACE, WORLD_SURFACE_WG, MOTION_BLOCKING, MOTION_BLOCKING_NO_LEAVES -> Math.max(h, ArabiaLayout.SEA) + 1;
            default -> h + 1;
        };
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor accessor, RandomState rs) {
        int h = heightAt(rs, x, z);
        BlockState[] column = new BlockState[ArabiaLayout.GEN_DEPTH];
        for (int i = 0; i < column.length; i++) {
            int y = ArabiaLayout.MIN_Y + i;
            column[i] = y <= h ? Blocks.STONE.defaultBlockState()
                    : y <= ArabiaLayout.SEA ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        }
        return new NoiseColumn(ArabiaLayout.MIN_Y, column);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState rs, BlockPos pos) {
        info.add("Arabia " + layout.size + " / " + layout.players + "p");
    }
}
