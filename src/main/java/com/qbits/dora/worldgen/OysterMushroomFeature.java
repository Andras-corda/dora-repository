package com.qbits.dora.worldgen;

import com.mojang.serialization.Codec;
import com.qbits.dora.Dora;
import com.qbits.dora.block.OysterMushroomBlock;
import com.qbits.dora.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OysterMushroomFeature extends Feature<NoneFeatureConfiguration> {
    public static final TagKey<Block> GROWS_ON = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Dora.MODID, "oyster_mushroom_grows_on"));
    private static final int TRIES = 48;
    private static final int RADIUS = 7;
    private static final int MAX_PLACED = 4;

    public OysterMushroomFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int placed = 0;
        for (int i = 0; i < TRIES && placed < MAX_PLACED; i++) {
            BlockPos log = origin.offset(random.nextInt(RADIUS * 2 + 1) - RADIUS, 1 + random.nextInt(6), random.nextInt(RADIUS * 2 + 1) - RADIUS);
            if (!level.getBlockState(log).is(GROWS_ON)) {
                continue;
            }
            Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos pos = log.relative(facing);
            BlockState state = ModBlocks.OYSTER_MUSHROOM.get().defaultBlockState().setValue(OysterMushroomBlock.FACING, facing);
            if (level.isEmptyBlock(pos) && state.canSurvive(level, pos)) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                placed++;
                BlockPos above = pos.above();
                if (random.nextBoolean() && level.isEmptyBlock(above) && state.canSurvive(level, above)) {
                    level.setBlock(above, state, Block.UPDATE_CLIENTS);
                }
            }
        }
        return placed > 0;
    }
}
