package com.qbits.dora.worldgen.nest;

import com.qbits.dora.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

final class NestBlocks {
    private NestBlocks() {
    }

    static float noise(long seed, int x, int y, int z) {
        long h = Mth.getSeed(x, y, z) ^ seed;
        h = h * 6364136223846793005L + 1442695040888963407L;
        h ^= h >>> 29;
        return ((h >>> 40) & 0xFFFFFF) / (float) 0x1000000;
    }

    static BlockState wall(long seed, BlockPos pos) {
        float n = noise(seed, pos.getX(), pos.getY(), pos.getZ());
        if (n < 0.5F) {
            return ModBlocks.PACKED_DIRT.get().defaultBlockState();
        }
        if (n < 0.7F) {
            return Blocks.COARSE_DIRT.defaultBlockState();
        }
        if (n < 0.9F) {
            return Blocks.DIRT.defaultBlockState();
        }
        return Blocks.ROOTED_DIRT.defaultBlockState();
    }

    static BlockState floor(long seed, BlockPos pos) {
        return noise(seed + 1, pos.getX(), pos.getY(), pos.getZ()) < 0.7F ? ModBlocks.PACKED_DIRT.get().defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
    }

    static void carve(WorldGenLevel level, long seed, BlockPos pos) {
        if (level.getFluidState(pos).isEmpty()) {
            level.setBlock(pos, Blocks.CAVE_AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        } else {
            level.setBlock(pos, wall(seed, pos), Block.UPDATE_CLIENTS);
        }
    }

    static void shell(WorldGenLevel level, long seed, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.isAir() && !state.is(Blocks.BEDROCK) && (state.isSolid() || !state.getFluidState().isEmpty())) {
            level.setBlock(pos, wall(seed, pos), Block.UPDATE_CLIENTS);
        }
    }

    @Nullable
    static BoundingBox intersect(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX());
        int minY = Math.max(a.minY(), b.minY());
        int minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX());
        int maxY = Math.min(a.maxY(), b.maxY());
        int maxZ = Math.min(a.maxZ(), b.maxZ());
        return minX > maxX || minY > maxY || minZ > maxZ ? null : new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
