package com.qbits.dora.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class FairyRingFeature extends Feature<NoneFeatureConfiguration> {
    private static final float GAP_CHANCE = 0.2F;
    private static final float RED_CHANCE = 0.3F;

    public FairyRingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!isGrassOrDirt(level, origin.below())) {
            return false;
        }
        float radius = 3.0F + random.nextFloat() * 2.0F;
        int count = Mth.ceil(radius * Mth.TWO_PI);
        boolean red = random.nextFloat() < RED_CHANCE;
        int placed = 0;
        for (int i = 0; i < count; i++) {
            if (random.nextFloat() < GAP_CHANCE) {
                continue;
            }
            float angle = i * Mth.TWO_PI / count;
            int x = origin.getX() + Math.round(Mth.cos(angle) * radius);
            int z = origin.getZ() + Math.round(Mth.sin(angle) * radius);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
            if (Math.abs(pos.getY() - origin.getY()) > 2 || !level.isEmptyBlock(pos) || !isGrassOrDirt(level, pos.below())) {
                continue;
            }
            level.setBlock(pos.below(), Blocks.PODZOL.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(pos, (red ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM).defaultBlockState(), Block.UPDATE_CLIENTS);
            placed++;
        }
        return placed > 0;
    }
}
