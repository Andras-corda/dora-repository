package com.qbits.dora.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class AloeVeraItem extends ItemNameBlockItem {
    public AloeVeraItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        entity.clearFire();
        return super.finishUsingItem(stack, level, entity);
    }
}
