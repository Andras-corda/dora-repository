package com.qbits.dora.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.NotNull;

public class IceAxeItem extends Item {
    private static final int MAX_DURATION_TICKS = 100; // 5s
    private static final int MAX_DISTANCE = 3;

    private boolean isClimbing;
    private boolean isNoGravity;
    private Player holder;

    public IceAxeItem(int durability, Properties properties) {
        super(properties.durability(durability));
        isClimbing = false;
    }

    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand interactionHand) {
        ItemStack itemStack = player.getItemInHand(interactionHand);
        BlockHitResult povHitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);

        if (povHitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.fail(itemStack);
        }

        BlockPos blockPos = povHitResult.getBlockPos();
        BlockState state = level.getBlockState(blockPos);

        if (isClimbing || player.onGround() || !isPlantable(state) || !isReachable(player.position(), blockPos)) {
            return InteractionResultHolder.fail(itemStack);
        }

        isClimbing = true;
        isNoGravity = player.isNoGravity();
        holder = player;
        player.sendSystemMessage(Component.literal("beep"));
        player.setNoGravity(true);

        player.startUsingItem(interactionHand);
        return InteractionResultHolder.consume(itemStack);
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return MAX_DURATION_TICKS;
    }

    public ItemStack finishUsingItem(@NotNull ItemStack itemStack, @NotNull Level level, @NotNull LivingEntity entity) {
        if (entity instanceof Player player) {
            endHang(player, itemStack);
        }
        return itemStack;
    }

    public void releaseUsing(@NotNull ItemStack itemStack, @NotNull Level level, @NotNull LivingEntity entity, int n) {
        if (entity instanceof Player player) {
            endHang(player, itemStack);
        }
    }

    @SubscribeEvent
    public void onDamage(LivingDamageEvent event) {
        if (event.getEntity() instanceof Player player) {
            endHang(player,player.getItemInHand(player.getUsedItemHand()));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player != holder) {
            return;
        }
        holder.setDeltaMovement(Vec3.ZERO);
    }

    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player) {
            endHang(player,player.getItemInHand(player.getUsedItemHand()));
        }
    }

    private void endHang(Player player, ItemStack itemStack) {
        isClimbing = false;
        player.setNoGravity(isNoGravity);
        player.setDeltaMovement(Vec3.ZERO);

        itemStack.hurtAndBreak(1, player, (holder) -> {
            holder.broadcastBreakEvent(player.getUsedItemHand());
        });
    }

    private boolean isReachable(Vec3 playerPos, BlockPos blockPos) {
        return blockPos.getCenter().distanceTo(playerPos) <= MAX_DISTANCE;
    }

    private boolean isPlantable(BlockState state) {
        return state.is(Blocks.ICE)
                ||  state.is(Blocks.BLUE_ICE)
                ||  state.is(Blocks.PACKED_ICE)
                ||  state.is(Blocks.FROSTED_ICE);
    }
}
