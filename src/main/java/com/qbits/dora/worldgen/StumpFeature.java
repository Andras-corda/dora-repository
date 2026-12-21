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

public class StumpFeature extends Feature<SimpleBlockConfiguration> {
    private static final float TALL_CHANCE = 0.4F;
    private static final float MOSS_CHANCE = 0.35F;
    private static final float MUSHROOM_CHANCE = 0.3F;

    public StumpFeature(Codec<SimpleBlockConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SimpleBlockConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin).canBeReplaced() || !level.getFluidState(origin).isEmpty() || !isGrassOrDirt(level, origin.below())) {
            return false;
        }
        BlockState log = context.config().toPlace().getState(random, origin);
        if (log.hasProperty(RotatedPillarBlock.AXIS)) {
            log = log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        int height = random.nextFloat() < TALL_CHANCE ? 2 : 1;
        for (int dy = 0; dy < height; dy++) {
            level.setBlock(origin.above(dy), log, Block.UPDATE_CLIENTS);
        }
        BlockPos top = origin.above(height);
        if (random.nextFloat() < MOSS_CHANCE && level.isEmptyBlock(top)) {
            level.setBlock(top, Blocks.MOSS_CARPET.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        if (random.nextFloat() < MUSHROOM_CHANCE) {
            BlockPos side = origin.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
            BlockState mushroom = (random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM).defaultBlockState();
            if (level.isEmptyBlock(side) && mushroom.canSurvive(level, side)) {
                level.setBlock(side, mushroom, Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }
}
