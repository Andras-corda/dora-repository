package com.qbits.dora.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.qbits.dora.block.WisteriaVinesBlock;
import com.qbits.dora.Dora;
import com.qbits.dora.init.ModFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraftforge.registries.ForgeRegistries;

public class HangingWisteriaDecorator extends TreeDecorator {
    private static final ResourceLocation DEFAULT_BLOCK = ResourceLocation.fromNamespaceAndPath(Dora.MODID, "wisteria_vines");
    public static final Codec<HangingWisteriaDecorator> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0, 1).fieldOf("probability").forGetter(decorator -> decorator.probability),
            ExtraCodecs.POSITIVE_INT.fieldOf("max_length").forGetter(decorator -> decorator.maxLength),
            ResourceLocation.CODEC.optionalFieldOf("block", DEFAULT_BLOCK).forGetter(decorator -> decorator.block)
    ).apply(instance, HangingWisteriaDecorator::new));

    private final float probability;
    private final int maxLength;
    private final ResourceLocation block;

    public HangingWisteriaDecorator(float probability, int maxLength, ResourceLocation block) {
        this.block = block;
        this.probability = probability;
        this.maxLength = maxLength;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return ModFeatures.HANGING_WISTERIA.get();
    }

    @Override
    public void place(Context context) {
        RandomSource random = context.random();
        Block vines = ForgeRegistries.BLOCKS.getValue(block);
        if (!(vines instanceof WisteriaVinesBlock)) {
            return;
        }
        for (BlockPos leaf : context.leaves()) {
            if (random.nextFloat() >= probability || !context.isAir(leaf.below())) {
                continue;
            }
            int length = 1 + random.nextInt(maxLength);
            BlockPos pos = leaf.below();
            int placed = 0;
            while (placed < length && context.isAir(pos)) {
                placed++;
                pos = pos.below();
            }
            for (int i = 1; i <= placed; i++) {
                context.setBlock(leaf.below(i), vines.defaultBlockState().setValue(WisteriaVinesBlock.TIP, i == placed));
            }
        }
    }
}
