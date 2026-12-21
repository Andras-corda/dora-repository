package com.qbits.dora.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class BoulderFeature extends Feature<NoneFeatureConfiguration> {
    private static final float MOSSY_CHANCE = 0.55F;
    private static final float CARPET_CHANCE = 0.4F;

    public BoulderFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!level.getFluidState(origin).isEmpty() || !isGrassOrDirt(level, origin.below())) {
            return false;
        }
        BlockPos center = origin.below();
        int blobs = 2 + random.nextInt(2);
        for (int b = 0; b < blobs; b++) {
            int rx = 1 + random.nextInt(2);
            int ry = 1 + random.nextInt(2);
            int rz = 1 + random.nextInt(2);
            float r = (rx + ry + rz) / 3.0F + 0.5F;
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-rx, -ry, -rz), center.offset(rx, ry, rz))) {
                if (pos.distSqr(center) <= r * r) {
                    level.setBlock(pos, (random.nextFloat() < MOSSY_CHANCE ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
            center = center.offset(random.nextInt(3) - 1, random.nextInt(2) - 1, random.nextInt(3) - 1);
        }
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-3, 0, -3), origin.offset(3, 4, 3))) {
            if (level.isEmptyBlock(pos) && level.getBlockState(pos.below()).is(Blocks.MOSSY_COBBLESTONE) && random.nextFloat() < CARPET_CHANCE) {
                level.setBlock(pos, Blocks.MOSS_CARPET.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }
}
