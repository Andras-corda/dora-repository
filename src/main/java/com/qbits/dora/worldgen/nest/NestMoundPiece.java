package com.qbits.dora.worldgen.nest;

import com.qbits.dora.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class NestMoundPiece extends StructurePiece {
    private static final int RADIUS = 5;
    private static final int HEIGHT = 3;

    private final BlockPos top;
    private final long seed;

    public NestMoundPiece(BlockPos top, long seed) {
        super(ModStructures.NEST_MOUND.get(), 0, new BoundingBox(top.getX() - RADIUS, top.getY() - 4, top.getZ() - RADIUS,
                top.getX() + RADIUS, top.getY() + HEIGHT + 4, top.getZ() + RADIUS));
        this.top = top;
        this.seed = seed;
    }

    public NestMoundPiece(CompoundTag tag) {
        super(ModStructures.NEST_MOUND.get(), tag);
        this.top = NbtUtils.readBlockPos(tag.getCompound("Top"));
        this.seed = tag.getLong("Seed");
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.put("Top", NbtUtils.writeBlockPos(top));
        tag.putLong("Seed", seed);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                float d = Mth.sqrt(dx * dx + dz * dz) / RADIUS;
                if (d > 1.0F) {
                    continue;
                }
                int x = top.getX() + dx;
                int z = top.getZ() + dz;
                int ground = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                int height = Math.round((1.0F - d) * HEIGHT + NestBlocks.noise(seed, x, 0, z) * 0.8F);
                for (int y = 0; y < height; y++) {
                    pos.set(x, ground + y, z);
                    if (chunkBox.isInside(pos) && level.getBlockState(pos).canBeReplaced() && level.getFluidState(pos).isEmpty()) {
                        level.setBlock(pos, y == height - 1 ? Blocks.COARSE_DIRT.defaultBlockState() : NestBlocks.wall(seed, pos), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }
}
