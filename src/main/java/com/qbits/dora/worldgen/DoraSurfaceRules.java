package com.qbits.dora.worldgen;

import com.qbits.dora.init.ModBiomes;
import com.qbits.dora.init.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;

public final class DoraSurfaceRules {
    private static final double PODZOL_ABOVE = 0.25;
    private static final double COARSE_BELOW = -0.31;

    private DoraSurfaceRules() {
    }

    public static SurfaceRules.RuleSource overworld() {
        return SurfaceRules.sequence(mapleForest(), outback());
    }

    private static SurfaceRules.RuleSource band(double min, double max, BlockState state) {
        return SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, min, max), SurfaceRules.state(state));
    }

    private static SurfaceRules.RuleSource outback() {
        BlockState baked = ModBlocks.SUN_BAKED_DIRT.get().defaultBlockState();
        SurfaceRules.RuleSource top = SurfaceRules.sequence(
                band(-Double.MAX_VALUE, -0.3, Blocks.SAND.defaultBlockState()),
                band(-0.3, -0.05, baked),
                band(-0.05, 0.15, Blocks.RED_SAND.defaultBlockState()),
                band(0.15, 0.35, baked),
                SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState()));
        return SurfaceRules.ifTrue(SurfaceRules.isBiome(ModBiomes.SUNBURNT_OUTBACK),
                SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, top),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.state(baked)))));
    }

    private static SurfaceRules.RuleSource mapleForest() {
        SurfaceRules.RuleSource podzol = SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, PODZOL_ABOVE, Double.MAX_VALUE),
                SurfaceRules.state(Blocks.PODZOL.defaultBlockState()));
        SurfaceRules.RuleSource coarse = SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -Double.MAX_VALUE, COARSE_BELOW),
                SurfaceRules.state(Blocks.COARSE_DIRT.defaultBlockState()));
        return SurfaceRules.ifTrue(SurfaceRules.isBiome(ModBiomes.MAPLE_FOREST),
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR,
                        SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0),
                                SurfaceRules.sequence(podzol, coarse))));
    }
}
