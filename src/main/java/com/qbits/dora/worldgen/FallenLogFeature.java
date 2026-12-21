package com.qbits.dora.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;

public class FallenLogFeature extends Feature<SimpleBlockConfiguration> {
    private static final float STUMP_CHANCE = 0.5F;
    private static final float MOSS_CHANCE = 0.3F;
    private static final float MUSHROOM_CHANCE = 0.15F;

    public FallenLogFeature(Codec<SimpleBlockConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SimpleBlockConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        boolean stump = random.nextFloat() < STUMP_CHANCE;
        int start = stump ? 2 : 0;
        int end = start + 3 + random.nextInt(4);
        if (stump && !free(level, origin)) {
            return false;
        }
        for (int i = start; i < end; i++) {
            if (!free(level, origin.relative(dir, i))) {
                return false;
            }
        }
        BlockState base = context.config().toPlace().getState(random, origin);
        if (stump) {
            level.setBlock(origin, axis(base, Direction.Axis.Y), Block.UPDATE_CLIENTS);
        }
        BlockState log = axis(base, dir.getAxis());
        for (int i = start; i < end; i++) {
            BlockPos pos = origin.relative(dir, i);
            level.setBlock(pos, log, Block.UPDATE_CLIENTS);
            BlockPos top = pos.above();
            if (!level.isEmptyBlock(top)) {
                continue;
            }
            float roll = random.nextFloat();
            if (roll < MOSS_CHANCE) {
                level.setBlock(top, Blocks.MOSS_CARPET.defaultBlockState(), Block.UPDATE_CLIENTS);
            } else if (roll < MOSS_CHANCE + MUSHROOM_CHANCE) {
                level.setBlock(top, (random.nextInt(3) == 0 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM).defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }

    private static boolean free(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).canBeReplaced() && level.getFluidState(pos).isEmpty() && level.getBlockState(pos.below()).isSolid();
    }

    private static BlockState axis(BlockState state, Direction.Axis axis) {
        return state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, axis) : state;
    }
}
