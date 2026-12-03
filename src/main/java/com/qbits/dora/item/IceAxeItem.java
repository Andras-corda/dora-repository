package com.qbits.dora.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class IceAxeItem extends Item {
    public IceAxeItem(int durability, Properties properties) {
        super(properties.durability(durability));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockState state = context.getLevel().getBlockState(context.getClickedPos());
        if (isPlantable(state)) {
            context.getPlayer().sendSystemMessage(Component.literal("Ice Axe planted"));
            context.getItemInHand().hurtAndBreak(1,context.getPlayer(), player ->  player.broadcastBreakEvent(player.getUsedItemHand()));

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    private boolean isPlantable(BlockState state) {
        return state.is(Blocks.ICE)
                ||  state.is(Blocks.BLUE_ICE)
                ||  state.is(Blocks.PACKED_ICE)
                ||  state.is(Blocks.FROSTED_ICE);
    }
}
